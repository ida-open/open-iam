package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.model.storedObjectAfterWrite
import io.github.pt9912.openiam.blf.model.requireStoredObjectWrite
import io.github.pt9912.openiam.blf.model.requireStoredObjectValues
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectStoreDeletions
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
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
import java.sql.SQLException
import java.util.UUID

/** Objektwerte und Zustandshistorie auf dem Schema derselben registrierten Snapshots (SPEC-256). */
class PostgresRegisteredObjectStore internal constructor(
    snapshots: Collection<SchemaSnapshot>,
    private val openAccess: (Transaction, TenantId) -> RegisteredObjectAccess,
) : ObjectStore, ObjectVersionProvenanceStore, ObjectStoreDeletions by PostgresObjectDeletionLog() {
    constructor(snapshots: Collection<SchemaSnapshot>) :
        this(snapshots, { tx, tenantId -> JdbcRegisteredObjectAccess(tx, tx.jdbc(tenantId)) })

    private val layouts = snapshots.map(::RegisteredObjectLayout).associateBy { it.typeId }.toSortedMap()

    val registeredTypeIds: Set<String> get() = layouts.keys.toSet()

    init {
        require(layouts.size == snapshots.size) { "registrierte Objekttypen sind mehrdeutig" }
    }

    override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? =
        tx.reading { ReplayCatalogReader(accessFor(tx, tenantId).sql).typeOf(tenantId, objectId) }

    override fun find(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
    ): ObjectInstance? {
        val database = accessFor(tx, tenantId).sql
        val layout = layout(typeId)
        val lock = if (forUpdate) " FOR UPDATE" else ""
        val sql = "SELECT * FROM ${layout.table} WHERE tenant_id = ? AND id = ?$lock"
        return tx.reading {
            database.query(sql, objectKey(tenantId, objectId)) { rows ->
                if (rows.next()) layout.live(rows, tenantId) else null
            }
        }
    }

    override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID): List<ObjectInstance> {
        val database = accessFor(tx, tenantId).sql
        val layout = layout(typeId)
        val where = "WHERE tenant_id = ? AND id = ? ORDER BY version"
        return database.query("SELECT * FROM ${layout.history} $where", objectKey(tenantId, objectId)) { rows ->
            buildList { while (rows.next()) add(layout.historical(rows, tenantId)) }
        }
    }

    override fun read(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long, throughVersion: Long,
    ): List<ObjectVersionWithProvenance> {
        val connection = tx.jdbc(tenantId)
        val layout = layouts[typeId] ?: return emptyList()
        return PostgresObjectVersionProvenance.read(connection, layout.history, tenantId, objectId,
            fromVersion, throughVersion) { rows -> layout.historical(JdbcRecordRows(rows), tenantId) }
    }

    override fun record(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
        provenance: ObjectVersionProvenance,
    ) = PostgresObjectVersionProvenance.record(
        tx, WrittenObjectVersion(tenantId, typeId, objectId, version), provenance,
    ) { layout(typeId).history }

    override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int): List<ObjectEntry> {
        val database = accessFor(tx, tenantId).sql
        return tx.reading { page(database, tenantId, layout(typeId), after, limit, Selection("", emptyList())) }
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
        val database = accessFor(tx, tenantId).sql
        val layout = layout(typeId)
        val property = layout.byAttribute[attributeId]
        requireSearchForms(property?.tokenized == true, match, values)
        if (property == null) return emptyList()
        val selection = when (match) {
            ValueMatch.COLUMN -> columnSelection(tenantId, property, values)
            ValueMatch.FORM_TABLE -> formSelection(property, values)
        } ?: return emptyList()
        return tx.reading { page(database, tenantId, layout, after, limit, selection) }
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
        database: RecordSql,
        tenantId: TenantId,
        layout: RegisteredObjectLayout,
        after: UUID?,
        limit: Int,
        selection: Selection,
    ): List<ObjectEntry> {
        val cursor = if (after != null) " AND o.id > ?" else ""
        val sql = "SELECT o.id, o.version FROM ${layout.table} o WHERE o.tenant_id = ?" +
            selection.predicate + cursor + " ORDER BY o.id LIMIT ?"
        val parameters = listOf(tenantId.value) + selection.values.map(::recordParameter) + listOfNotNull(after) + limit
        return database.query(sql, parameters) { rows ->
            buildList {
                while (rows.next()) {
                    add(ObjectEntry(checkNotNull(rows.value(1, UUID::class.java)), rows.integer(2) ?: 0L))
                }
            }
        }
    }

    override fun insert(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>>,
        causes: StandCauses,
    ) {
        requireObjectCreation(tx, tenantId, instance, causes)
        val layout = layout(instance.typeId)
        val fields = layout.parameters(instance)
        val forms = layout.writtenForms(instance, equalityForms)
        val access = accessFor(tx, tenantId)
        uniqueViolations(layout) {
            val columns = listOf("tenant_id", "id", "schema_version", "version") + layout.valueColumns
            val sql = "INSERT INTO ${layout.table} (${columns.joinToString()}) VALUES (${placeholders(columns.size)})"
            val parameters = objectKey(tenantId, instance.id) +
                listOf(instance.schemaVersion, instance.version) + fields
            access.sql.update(sql, parameters)
            writeVersion(access.sql, layout, instance, forms)
            access.initializeStandCauses(instance, causes)
            access.trackWrittenVersion(instance)
        }
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        expectedVersion: Long,
        equalityForms: Map<String, List<EqualityForm>>,
        writtenProperties: Map<String, ObjectValue?>,
        causes: StandCauses,
    ): Boolean {
        requireObjectWriteScope(tx, tenantId, instance)
        requireStoredObjectValues(instance.properties.values)
        requireStoredObjectValues(writtenProperties.values)
        val layout = layout(instance.typeId)
        layout.parameters(instance)
        require(writtenProperties.keys.all { it in layout.byAttribute }) { "Nicht registrierte Schreibposition" }
        layout.parameters(instance.copy(properties = writtenProperties.mapNotNull { (key, value) ->
            value?.let { key to it }
        }.toMap()))
        requireStoredObjectWrite(instance, writtenProperties, causes)
        val forms = layout.writtenForms(instance, equalityForms)
        val access = accessFor(tx, tenantId)
        val key = objectKey(tenantId, instance.id)
        val lockSql = "SELECT * FROM ${layout.table} WHERE tenant_id = ? AND id = ? FOR UPDATE"
        val stored = access.sql.query(lockSql, key) { rows ->
            if (rows.next()) layout.live(rows, tenantId) else null
        } ?: return false
        if (stored.version != expectedVersion) return false
        val next = storedObjectAfterWrite(stored, instance, writtenProperties)
        return uniqueViolations(layout) {
            val columns = listOf("schema_version", "version") + layout.valueColumns
            val sql = "UPDATE ${layout.table} SET ${columns.joinToString { "$it = ?" }} " +
                "WHERE tenant_id = ? AND id = ? AND version = ?"
            val parameters = listOf(next.schemaVersion, next.version) + layout.parameters(next) + key + expectedVersion
            if (access.sql.update(sql, parameters) == 0) false else {
                writeVersion(access.sql, layout, next, forms)
                access.uniteStandCauses(next, causes)
                access.trackWrittenVersion(next)
                true
            }
        }
    }

    private fun writeVersion(
        database: RecordSql,
        layout: RegisteredObjectLayout,
        instance: ObjectInstance,
        writtenForms: List<WrittenForms>,
    ) {
        val sql = "INSERT INTO ${layout.history} (tenant_id, id, schema_version, version, state) VALUES (?, ?, ?, ?, ?)"
        val state = instance.properties.mapValues { (_, value) -> objectHistoryValue(value) }
        val parameters = objectKey(instance.tenantId, instance.id) +
            listOf(instance.schemaVersion, instance.version, recordParameter(RecordValue.Json(recordJson(state))))
        database.update(sql, parameters)
        for (written in writtenForms) {
            deleteStored(database, written.table, instance.tenantId, instance.id)
            if (written.forms.isNotEmpty()) insertForms(database, instance, written)
        }
    }

    /** Ersetzt ist allein der geltende Stand; unter der Ablageform vorhandene Zeilen bleiben (SPEC-256 Nr. 9 e)). */
    private fun insertForms(database: RecordSql, instance: ObjectInstance, written: WrittenForms) {
        val key = objectKey(instance.tenantId, instance.id)
        val sql = "INSERT INTO ${written.table} (tenant_id, id, key_id, form) VALUES (?, ?, ?, ?)"
        database.updateEach(sql, written.forms.map { key + listOf(it.keyId, it.form) })
        val valueSql = "INSERT INTO ${written.valueTable} (tenant_id, id, value_form, key_id, form) " +
            "VALUES (?, ?, ?, ?, ?) ON CONFLICT (tenant_id, id, value_form, key_id) DO NOTHING"
        database.updateEach(valueSql, written.forms.map { key + listOf(written.valueForm, it.keyId, it.form) })
    }

    override fun delete(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long,
    ): Boolean {
        val access = accessFor(tx, tenantId)
        val layout = layout(typeId)
        val sql = "SELECT 1 FROM ${layout.table} WHERE tenant_id = ? AND id = ? AND version = ? FOR UPDATE"
        val locked = access.sql.query(sql, objectKey(tenantId, objectId) + expectedVersion, RecordRows::next)
        if (!locked) return false
        eraseObject(access, layout, tenantId, objectId)
        return true
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val access = accessFor(tx, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        var removed = 0
        for (layout in layouts.values) {
            if (removed == limit) break
            val sql = "SELECT id FROM ${layout.table} WHERE tenant_id = ? ORDER BY id LIMIT ? FOR UPDATE"
            val batch = access.sql.query(sql, listOf(tenantId.value, limit - removed)) { rows ->
                buildList { while (rows.next()) add(checkNotNull(rows.value(1, UUID::class.java))) }
            }
            batch.forEach { eraseObject(access, layout, tenantId, it) }
            removed += batch.size
        }
        return removed
    }

    /**
     * Gespeicherte Gleichheitsformen des Werts von [attributeId], aufsteigend nach `keyId` (SPEC-388 Nr. 7 b)); ein
     * unbekannter Typ und ein Attribut ohne Formtabelle ergeben die leere Liste. Die Formen werden nicht gefiltert.
     */
    internal fun equalityForms(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, attributeId: String,
    ): List<EqualityForm> = tx.reading {
        val forms = layouts[typeId]?.byAttribute?.get(attributeId)?.forms ?: return emptyList()
        val sql = "SELECT key_id, form FROM $forms WHERE tenant_id = ? AND id = ? ORDER BY key_id COLLATE \"C\""
        accessFor(tx, tenantId).sql.query(sql, objectKey(tenantId, objectId)) { rows ->
            buildList {
                while (rows.next()) add(EqualityForm(checkNotNull(rows.text(1)), checkNotNull(rows.text(2))))
            }
        }
    }

    /**
     * Unter [valueForm] abgelegte Gleichheitsformen von [attributeId], aufsteigend nach `keyId` (SPEC-388 Nr. 7 b)).
     * Objekt und Formen stammen aus einer Anweisung: Ohne Objektzeile ist das Ergebnis `null`, ohne Formzeile und bei
     * einem Attribut ohne Formtabelle die leere Liste. Die Formen werden nicht gefiltert.
     */
    internal fun valueEqualityForms(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, attributeId: String, valueForm: String,
    ): List<EqualityForm>? = tx.reading {
        val database = accessFor(tx, tenantId).sql
        val layout = layout(typeId)
        val key = objectKey(tenantId, objectId)
        val forms = layout.byAttribute[attributeId]?.valueForms
            ?: return database.query("SELECT 1 FROM ${layout.table} WHERE tenant_id = ? AND id = ?", key) { rows ->
                if (rows.next()) emptyList() else null
            }
        val sql = "SELECT f.key_id, f.form FROM ${layout.table} o LEFT JOIN $forms f " +
            "ON f.tenant_id = o.tenant_id AND f.id = o.id AND f.value_form = ? " +
            "WHERE o.tenant_id = ? AND o.id = ? ORDER BY f.key_id COLLATE \"C\""
        database.query(sql, listOf(valueForm) + key) { rows ->
            if (!rows.next()) null else buildList {
                do rows.text(1)?.let { add(EqualityForm(it, checkNotNull(rows.text(2)))) } while (rows.next())
            }
        }
    }

    override fun removeForms(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        keyId: String,
        limit: Int,
    ): Int {
        val database = accessFor(tx, tenantId).sql
        require(limit > 0) { "limit muss positiv sein" }
        val property = layout(typeId).byAttribute[attributeId] ?: return 0
        val current = property.forms ?: return 0
        val selection = listOf(tenantId.value, keyId)
        val removed = removeKeyForms(database, current, "tenant_id, id, key_id", "id", selection + limit)
        if (removed == limit) return removed
        val values = checkNotNull(property.valueForms)
        val key = "tenant_id, id, value_form, key_id"
        return removed + removeKeyForms(database, values, key, "id, value_form", selection + (limit - removed))
    }

    private fun removeKeyForms(
        database: RecordSql, table: String, key: String, order: String, parameters: List<Any>,
    ): Int {
        val sql = """
            WITH batch AS MATERIALIZED (
                SELECT $key FROM $table WHERE tenant_id = ? AND key_id = ?
                ORDER BY $order LIMIT ? FOR UPDATE
            ) DELETE FROM $table WHERE ($key) IN (SELECT $key FROM batch)
        """.trimIndent()
        return database.update(sql, parameters)
    }

    private fun eraseObject(
        access: RegisteredObjectAccess, layout: RegisteredObjectLayout, tenantId: TenantId, id: UUID,
    ) {
        layout.formTables.forEach { deleteStored(access.sql, it, tenantId, id) }
        try {
            check(deleteStored(access.sql, layout.table, tenantId, id) == 1) { "gesperrtes Objekt fehlt" }
        } catch (failure: SQLException) {
            if (failure.sqlState in references) throw StoreViolation(StoreViolationCode.OBJECT_REFERENCED, layout.typeId)
            throw failure
        }
        access.removeRecalculationStands(tenantId, id)
        access.removeStandCauses(tenantId, layout.typeId, id)
        deleteStored(access.sql, layout.history, tenantId, id)
    }

    private fun deleteStored(database: RecordSql, table: String, tenantId: TenantId, id: UUID): Int =
        database.update("DELETE FROM $table WHERE tenant_id = ? AND id = ?", objectKey(tenantId, id))

    private fun accessFor(tx: Transaction, tenantId: TenantId): RegisteredObjectAccess {
        tx.scope.requireTenant(tenantId)
        return openAccess(tx, tenantId)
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

/** Objektanweisungen, Herkunftsschlüssel und Neuberechnungsmarker gehören zur selben Transaktion. */
internal interface RegisteredObjectAccess {
    val sql: RecordSql
    fun trackWrittenVersion(instance: ObjectInstance)
    fun removeRecalculationStands(tenantId: TenantId, id: UUID)
    fun removeStandCauses(tenantId: TenantId, typeId: String, id: UUID)
    fun initializeStandCauses(instance: ObjectInstance, causes: StandCauses)
    fun uniteStandCauses(instance: ObjectInstance, causes: StandCauses)
}

private class JdbcRegisteredObjectAccess(private val tx: Transaction, private val connection: Connection) :
    RegisteredObjectAccess {
    override val sql: RecordSql = JdbcRecordSql(connection)
    override fun trackWrittenVersion(instance: ObjectInstance) = tx.trackWrittenVersion(instance)
    override fun removeRecalculationStands(tenantId: TenantId, id: UUID) =
        connection.removeRecalculationStands(tenantId, id)
    override fun removeStandCauses(tenantId: TenantId, typeId: String, id: UUID) =
        JdbcStandCauses(connection, tenantId).removeObject(typeId, id)
    override fun initializeStandCauses(instance: ObjectInstance, causes: StandCauses) =
        try {
            JdbcStandCauses(connection, instance.tenantId).initialize(instance, causes)
        } catch (failure: TransactionFailed) {
            throw tx.aborting(failure)
        }

    override fun uniteStandCauses(instance: ObjectInstance, causes: StandCauses) =
        JdbcStandCauses(connection, instance.tenantId).unitePositions(instance, causes)
}

private fun objectKey(tenantId: TenantId, id: UUID): List<Any> = listOf(tenantId.value, id)

private fun placeholders(size: Int): String = List(size) { "?" }.joinToString()
