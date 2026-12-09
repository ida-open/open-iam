package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ObjectStoreDeletions
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.SQLException
import java.util.UUID

/** Objektwerte und Zustandshistorie auf dem Schema derselben registrierten Snapshots (SPEC-256). */
class PostgresRegisteredObjectStore(snapshots: Collection<SchemaSnapshot>) :
    ObjectStore, ObjectVersionProvenanceStore, ObjectStoreDeletions by PostgresObjectDeletionLog() {
    private val layouts = snapshots.map(::RegisteredObjectLayout).associateBy { it.typeId }.toSortedMap()

    init {
        require(layouts.size == snapshots.size) { "registrierte Objekttypen sind mehrdeutig" }
    }

    override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? {
        val connection = tx.jdbc(tenantId)
        val found = layouts.values.asSequence().filter { layout ->
            connection.prepareStatement("SELECT 1 FROM ${layout.table} WHERE tenant_id = ? AND id = ?").use {
                it.bindObject(tenantId, objectId)
                it.executeQuery().use { rows -> rows.next() }
            }
        }.take(2).toList()
        check(found.size <= 1) { "Objektkennung ist im Mandanten mehrdeutig" }
        return found.singleOrNull()?.typeId
    }

    override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean): ObjectInstance? {
        val connection = tx.jdbc(tenantId)
        val layout = layout(typeId)
        val lock = if (forUpdate) " FOR UPDATE" else ""
        return connection.prepareStatement("SELECT * FROM ${layout.table} WHERE tenant_id = ? AND id = ?$lock").use {
            it.bindObject(tenantId, objectId)
            it.executeQuery().use { rows -> if (rows.next()) layout.live(rows, tenantId) else null }
        }
    }

    override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID): List<ObjectInstance> {
        val connection = tx.jdbc(tenantId)
        val layout = layout(typeId)
        val where = "WHERE tenant_id = ? AND id = ? ORDER BY version"
        return connection.prepareStatement("SELECT * FROM ${layout.history} $where").use {
            it.bindObject(tenantId, objectId)
            it.executeQuery().use { rows -> buildList { while (rows.next()) add(layout.historical(rows, tenantId)) } }
        }
    }

    override fun read(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long, throughVersion: Long,
    ): List<ObjectVersionWithProvenance> {
        val connection = tx.jdbc(tenantId)
        val layout = layouts[typeId] ?: return emptyList()
        return PostgresObjectVersionProvenance.read(connection, layout.history, tenantId, objectId,
            fromVersion, throughVersion) { rows -> layout.historical(rows, tenantId) }
    }

    override fun record(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
        provenance: ObjectVersionProvenance,
    ) = PostgresObjectVersionProvenance.record(
        tx, WrittenObjectVersion(tenantId, typeId, objectId, version), provenance,
    ) { layout(typeId).history }

    override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int): List<ObjectEntry> {
        val connection = tx.jdbc(tenantId)
        return page(connection, tenantId, layout(typeId), after, limit, Selection("", emptyList()))
    }

    override fun pageByValue(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        match: ValueMatch,
        values: List<ObjectValue>,
        after: UUID?,
        limit: Int,
    ): List<ObjectEntry> {
        val connection = tx.jdbc(tenantId)
        val layout = layout(typeId)
        val property = layout.byAttribute[attributeId] ?: return emptyList()
        val selection = when (match) {
            ValueMatch.COLUMN -> columnSelection(tenantId, property, values)
            ValueMatch.FORM_TABLE -> formSelection(property, values)
        } ?: return emptyList()
        return page(connection, tenantId, layout, after, limit, selection)
    }

    private data class Selection(val predicate: String, val values: List<RecordValue>)

    private fun columnSelection(
        tenantId: TenantId,
        property: RegisteredObjectProperty,
        candidates: List<ObjectValue>,
    ): Selection? {
        val values = candidates.mapNotNull(property::searchable).distinct()
        if (values.isEmpty()) return null
        val column = "o.${property.column}"
        if (!property.equalityIndex) return Selection(" AND $column IN (${placeholders(values.size)})", values)

        // Ausdruck und Prädikat entsprechen der PostgreSQL-Regel für den neutralen Gleichheitsindex.
        val key = "JSON_ARRAY(o.tenant_id, $column NULL ON NULL RETURNING jsonb)"
        val matches = values.joinToString(" OR ") { "$key = ?" }
        val keys = values.map { value ->
            val json = (value as RecordValue.Json).value
            RecordValue.Json(recordJson(listOf(tenantId.value, JsonReader.read(json))))
        }
        return Selection(" AND o.tenant_id IS NOT NULL AND $column IS NOT NULL AND ($matches)", keys)
    }

    private fun formSelection(property: RegisteredObjectProperty, candidates: List<ObjectValue>): Selection? {
        val forms = property.forms ?: return null
        val values = candidates.mapNotNull {
            when (it) {
                is TypedValue.Text -> it
                is PseudonymizedValue -> TypedValue.Text(it.form)
                else -> null
            }
        }.distinct()
        if (values.isEmpty()) return null
        return Selection(" AND EXISTS (SELECT 1 FROM $forms f WHERE f.tenant_id = o.tenant_id AND f.id = o.id " +
            "AND f.form IN (${placeholders(values.size)}))", values)
    }

    private fun page(
        connection: Connection,
        tenantId: TenantId,
        layout: RegisteredObjectLayout,
        after: UUID?,
        limit: Int,
        selection: Selection,
    ): List<ObjectEntry> {
        val cursor = if (after != null) " AND o.id > ?" else ""
        val sql = "SELECT o.id, o.version FROM ${layout.table} o WHERE o.tenant_id = ?" +
            selection.predicate + cursor + " ORDER BY o.id LIMIT ?"
        return connection.prepareStatement(sql).use { statement ->
            statement.setString(1, tenantId.value)
            selection.values.forEachIndexed { index, value -> statement.bindRecord(index + 2, value) }
            var next = selection.values.size + 2
            if (after != null) statement.setObject(next++, after)
            statement.setInt(next, limit)
            statement.entries()
        }
    }

    override fun insert(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>>,
    ) {
        val connection = tx.jdbc(tenantId)
        if (instance.tenantId != tenantId) throw ScopeViolation()
        val layout = layout(instance.typeId)
        uniqueViolations(layout) {
            val columns = listOf("tenant_id", "id", "schema_version", "version") + layout.valueColumns
            val sql = "INSERT INTO ${layout.table} (${columns.joinToString()}) VALUES (${placeholders(columns.size)})"
            connection.prepareStatement(sql).use {
                it.bindObject(tenantId, instance.id)
                it.setString(3, instance.schemaVersion)
                it.setLong(4, instance.version)
                layout.bindValues(it, 5, instance)
                it.executeUpdate()
            }
            writeVersion(connection, layout, instance, equalityForms)
            tx.trackWrittenVersion(instance)
        }
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        expectedVersion: Long,
        equalityForms: Map<String, List<EqualityForm>>,
    ): Boolean {
        val connection = tx.jdbc(tenantId)
        if (instance.tenantId != tenantId) throw ScopeViolation()
        val layout = layout(instance.typeId)
        return uniqueViolations(layout) {
            val columns = listOf("schema_version", "version") + layout.valueColumns
            val sql = "UPDATE ${layout.table} SET ${columns.joinToString { "$it = ?" }} " +
                "WHERE tenant_id = ? AND id = ? AND version = ?"
            val count = connection.prepareStatement(sql).use {
                it.setString(1, instance.schemaVersion)
                it.setLong(2, instance.version)
                val next = layout.bindValues(it, 3, instance)
                it.setString(next, tenantId.value)
                it.setObject(next + 1, instance.id)
                it.setLong(next + 2, expectedVersion)
                it.executeUpdate()
            }
            if (count == 0) false else {
                writeVersion(connection, layout, instance, equalityForms)
                tx.trackWrittenVersion(instance)
                true
            }
        }
    }

    private fun writeVersion(
        connection: Connection,
        layout: RegisteredObjectLayout,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>>,
    ) {
        val sql = "INSERT INTO ${layout.history} (tenant_id, id, schema_version, version, state) VALUES (?, ?, ?, ?, ?)"
        connection.prepareStatement(sql).use {
            it.bindObject(instance.tenantId, instance.id)
            it.setString(3, instance.schemaVersion)
            it.setLong(4, instance.version)
            val state = instance.properties.mapValues { (_, value) -> objectHistoryValue(value) }
            it.bindRecord(5, RecordValue.Json(recordJson(state)))
            it.executeUpdate()
        }
        for ((attribute, forms) in equalityForms) {
            val table = requireNotNull(layout.byAttribute[attribute]?.forms) { "Attribut trägt keine Gleichheitsformen" }
            deleteStored(connection, table, instance.tenantId, instance.id)
            if (forms.isNotEmpty()) insertForms(connection, table, instance, forms)
        }
    }

    private fun insertForms(connection: Connection, table: String, instance: ObjectInstance, forms: List<EqualityForm>) {
        connection.prepareStatement("INSERT INTO $table (tenant_id, id, key_id, form) VALUES (?, ?, ?, ?)").use {
            it.bindObject(instance.tenantId, instance.id)
            for (form in forms) {
                it.setString(3, form.keyId)
                it.setString(4, form.form)
                it.executeUpdate()
            }
        }
    }

    override fun delete(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long): Boolean {
        val connection = tx.jdbc(tenantId)
        val layout = layout(typeId)
        val sql = "SELECT 1 FROM ${layout.table} WHERE tenant_id = ? AND id = ? AND version = ? FOR UPDATE"
        val locked = connection.prepareStatement(sql).use {
            it.bindObject(tenantId, objectId)
            it.setLong(3, expectedVersion)
            it.executeQuery().use { rows -> rows.next() }
        }
        if (!locked) return false
        eraseObject(connection, layout, tenantId, objectId)
        return true
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val connection = tx.jdbc(tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        var removed = 0
        for (layout in layouts.values) {
            if (removed == limit) break
            val batch = connection.prepareStatement(
                "SELECT id FROM ${layout.table} WHERE tenant_id = ? ORDER BY id LIMIT ? FOR UPDATE",
            ).use {
                it.setString(1, tenantId.value)
                it.setInt(2, limit - removed)
                it.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getObject(1, UUID::class.java)) } }
            }
            batch.forEach { eraseObject(connection, layout, tenantId, it) }
            removed += batch.size
        }
        return removed
    }

    override fun removeForms(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        keyId: String,
        limit: Int,
    ): Int {
        val connection = tx.jdbc(tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val forms = layout(typeId).byAttribute[attributeId]?.forms ?: return 0
        val sql = """
            WITH batch AS MATERIALIZED (
                SELECT tenant_id, id, key_id FROM $forms WHERE tenant_id = ? AND key_id = ?
                ORDER BY id LIMIT ? FOR UPDATE
            ) DELETE FROM $forms WHERE (tenant_id, id, key_id) IN (SELECT tenant_id, id, key_id FROM batch)
        """.trimIndent()
        return connection.prepareStatement(sql).use {
            it.setString(1, tenantId.value)
            it.setString(2, keyId)
            it.setInt(3, limit)
            it.executeUpdate()
        }
    }

    private fun eraseObject(connection: Connection, layout: RegisteredObjectLayout, tenantId: TenantId, id: UUID) {
        layout.formTables.forEach { deleteStored(connection, it, tenantId, id) }
        try {
            check(deleteStored(connection, layout.table, tenantId, id) == 1) { "gesperrtes Objekt fehlt" }
        } catch (failure: SQLException) {
            if (failure.sqlState in references) throw StoreViolation(StoreViolationCode.OBJECT_REFERENCED, layout.typeId)
            throw failure
        }
        connection.removeRecalculationStands(tenantId, id)
        deleteStored(connection, layout.history, tenantId, id)
    }

    private fun deleteStored(connection: Connection, table: String, tenantId: TenantId, id: UUID): Int =
        connection.prepareStatement("DELETE FROM $table WHERE tenant_id = ? AND id = ?").use {
            it.bindObject(tenantId, id)
            it.executeUpdate()
        }

    private inline fun <T> uniqueViolations(layout: RegisteredObjectLayout, work: () -> T): T = try {
        work()
    } catch (failure: SQLException) {
        val attribute = when (failure.sqlState) {
            "23505" -> layout.uniqueAttributes[failure.serverField("getConstraint")]
            "23P01" -> layout.textExclusions[failure.serverField("getConstraint")] ?: throw failure
            else -> throw failure
        }
        throw StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, layout.typeId, attribute)
    }

    private fun layout(typeId: String): RegisteredObjectLayout =
        requireNotNull(layouts[typeId]) { "nicht registrierter Objekttyp" }

    private companion object {
        val references = setOf("23001", "23503")
    }
}

private fun PreparedStatement.bindObject(tenantId: TenantId, id: UUID) {
    setString(1, tenantId.value)
    setObject(2, id)
}

private fun PreparedStatement.entries(): List<ObjectEntry> = executeQuery().use { rows ->
    buildList { while (rows.next()) add(ObjectEntry(rows.getObject(1, UUID::class.java), rows.getLong(2))) }
}

private fun placeholders(size: Int): String = List(size) { "?" }.joinToString()
