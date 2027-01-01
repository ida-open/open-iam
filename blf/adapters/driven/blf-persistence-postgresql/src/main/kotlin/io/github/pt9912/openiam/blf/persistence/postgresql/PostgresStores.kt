package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.model.storedObjectAfterWrite
import io.github.pt9912.openiam.blf.model.requireStoredObjectWrite
import io.github.pt9912.openiam.blf.model.requireStoredObjectValues
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Types
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Mandantensätze in `blf_tenant` (SPEC-441 Nr. 3). Die Advisory-Sperre erhält die Reihenfolge der wartenden
 * Zugriffe des Adapters. Die Zeilensperre hält den gelesenen Satz bis zum Ende der Transaktion.
 * `locks` steht in der Spalte `locks` als Text: je Eintrag `from|until` (ISO-8601, `until` leer, solange die Sperre
 * gilt), Einträge durch `;` getrennt. Die Übergangs- und Löschzeitpunkte stehen als genauer ISO-UTC-Text, die
 * geordneten Schlüsselkennungen als JSON-Array. Der Lesepfad nimmt auch gespeicherte `timestamptz`-Werte an.
 * Die vorhandene SQL-Array-Spalte für Schlüsselkennungen bleibt les- und schreibbar. Ein fehlendes Feld steht
 * als SQL-NULL.
 */
class PostgresTenantRegistry : TenantRegistry {
    override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
        val suffix = when (lock) {
            LockMode.NONE -> ""
            LockMode.SHARED -> " FOR SHARE"
            LockMode.EXCLUSIVE -> " FOR UPDATE"
        }
        val connection = tx.jdbc(tenantId)
        if (lock != LockMode.NONE) connection.lockTenant(tenantId, shared = lock == LockMode.SHARED)
        return connection.prepareStatement("SELECT $READ_COLUMNS FROM blf_tenant WHERE tenant_id = ?$suffix").use {
            it.setString(1, tenantId.value)
            it.executeQuery().use { rows -> if (rows.next()) tenant(rows) else null }
        }
    }

    override fun insert(tx: Transaction, tenant: Tenant) {
        val connection = tx.jdbc(tenant.tenantId)
        connection.lockTenant(tenant.tenantId, shared = false)
        connection.prepareStatement(
            "INSERT INTO blf_tenant ($COLUMNS) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
        ).use {
            it.setString(1, tenant.tenantId.value)
            bindFields(connection, it, 2, tenant)
            tx.conflictOnDuplicate { it.executeUpdate() }
        }
    }

    override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long): Boolean {
        val connection = tx.jdbc(tenant.tenantId)
        connection.lockTenant(tenant.tenantId, shared = false)
        return connection.prepareStatement(
            "UPDATE blf_tenant SET state = ?, version = ?, locks = ?, since = ?, deletion_due_at = ?, " +
                "erasure_started_at = ?, key_destruction_pending = ?, recorded_destroyed_keys = ? " +
                "WHERE tenant_id = ? AND version = ?",
        ).use {
            bindFields(connection, it, 1, tenant)
            it.setString(9, tenant.tenantId.value)
            it.setLong(10, expectedVersion)
            it.executeUpdate() == 1
        }
    }

    private fun Connection.lockTenant(tenantId: TenantId, shared: Boolean) {
        val key = AdvisoryLockKeys.tenant(tenantId)
        val function = if (shared) "pg_advisory_xact_lock_shared" else "pg_advisory_xact_lock"
        prepareStatement("SELECT $function(?)").use { statement ->
            statement.setLong(1, key)
            statement.execute()
        }
    }

    /** Bindet die acht Felder ohne `tenant_id` ab [first] in der Reihenfolge von [COLUMNS]. */
    private fun bindFields(connection: Connection, statement: PreparedStatement, first: Int, tenant: Tenant) {
        statement.setString(first, tenant.state.name)
        statement.setLong(first + 1, tenant.version)
        statement.setString(first + 2, TenantLockText.encode(tenant.locks))
        statement.setObject(first + 3, tenant.since.toString(), Types.OTHER)
        statement.setObject(first + 4, tenant.deletionDueAt?.toString(), Types.OTHER)
        statement.setObject(first + 5, tenant.erasureStartedAt?.toString(), Types.OTHER)
        statement.setObject(first + 6, tenant.keyDestructionPending, Types.BOOLEAN)
        bindKeys(connection, statement, first + 7, tenant.recordedDestroyedKeys)
    }

    private fun bindKeys(connection: Connection, statement: PreparedStatement, index: Int, keys: List<String>?) {
        when {
            keys == null -> statement.setNull(index, Types.OTHER)
            statement.parameterMetaData.getParameterType(index) == Types.ARRAY ->
                statement.setArray(index, connection.createArrayOf("text", keys.toTypedArray()))
            else -> statement.setObject(index, CanonicalJson.write(keys), Types.OTHER)
        }
    }

    /** `list` läuft allein im Geltungsraum der Installation (SPEC-441 Nr. 3 f)), sonst [ScopeViolation]. */
    override fun list(tx: Transaction, state: TenantState?): List<Tenant> {
        if (tx.scope != TransactionScope.Installation) throw ScopeViolation()
        return tx.jdbc(null).prepareStatement(
            "SELECT $READ_COLUMNS FROM blf_tenant" +
                (if (state == null) "" else " WHERE state = ?") + " ORDER BY convert_to(tenant_id, 'UTF8')",
        ).use {
            state?.let { wanted -> it.setString(1, wanted.name) }
            it.executeQuery().use { rows -> buildList { while (rows.next()) add(tenant(rows)) } }
        }
    }

    private fun tenant(rows: ResultSet): Tenant {
        val pending = rows.getBoolean(8).takeUnless { rows.wasNull() }
        val keys = rows.getString(9)?.let { json -> (JsonReader.read(json) as List<*>).map { it as String } }
        return Tenant(
            TenantId(rows.getString(1)),
            TenantState.valueOf(rows.getString(2)),
            rows.getLong(3),
            checkNotNull(rows.instantAt(5)) { "Mandantensatz ohne since" },
            TenantLockText.decode(rows.getString(4)),
            rows.instantAt(6),
            rows.instantAt(7),
            pending,
            keys,
        )
    }

    private fun ResultSet.instantAt(index: Int): Instant? = when (metaData.getColumnType(index)) {
        Types.VARCHAR -> getString(index)?.let(Instant::parse)
        else -> getObject(index, OffsetDateTime::class.java)?.toInstant()
    }

    private companion object {
        const val TENANT_FIELDS = "tenant_id, state, version, locks, since, deletion_due_at, erasure_started_at, " +
            "key_destruction_pending"
        const val COLUMNS = "$TENANT_FIELDS, recorded_destroyed_keys"
        const val READ_COLUMNS = "$TENANT_FIELDS, to_jsonb(recorded_destroyed_keys)"
    }
}

/**
 * Objekte in `obj_<typeId>` mit Historie in `obj_<typeId>_history` (Tabellenform nach SPEC-256 Nr. 2): Spalten
 * `tenant_id`, `id`, `schema_version`, `version` und je Attribut eine Spalte gleichen Namens. Jede Abfrage nennt
 * `tenant_id` (SPEC-300 Nr. 5). Die Spaltenarten liest der Speicher aus der Datenbank: Text, Boolean und Ganzzahl.
 *
 * Grenze: `pageByValue`, `removeForms`, `eraseTenant`, `recordDeletion`, `confirmArchived` und nicht leere
 * Gleichheitsformen sind nicht umgesetzt und enden mit [UnsupportedOperationException] nach der Prüfung des
 * Geltungsraums: Das Schema des Durchstichs führt keine Formtabellen und kein Löschprotokoll. Ohne die Tabelle
 * `blf_deletion_log` steht keine Löschung zur Übergabe aus; führt das Schema sie, enden auch `pendingDeletions` und
 * `countPendingDeletions` mit [UnsupportedOperationException]. `insert` und `update` melden eine verletzte
 * Eindeutigkeit (`@Unique` auf der Spalte, SQLSTATE 23505) nicht als [StoreViolationCode.UNIQUENESS_VIOLATED], sondern
 * als `SQLException`: Die Tabellen des Durchstichs führen keinen eindeutigen Index auf einem Attribut, und der Aufbau
 * der Meldung mit Typ und Attribut folgt der Schemadatei (SPEC-256 Nr. 4). `OBJECT_REFERENCED` meldet `delete` bei
 * jedem Fremdschlüssel auf das Objekt, auch bei dem der Quelle einer Relation. Auflösung: Träger ist die Zeile
 * `wave-003-persistenz` der Roadmap.
 */
class PostgresObjectStore internal constructor(
    private val openAccess: (Transaction, TenantId) -> LegacyObjectAccess,
) : ObjectStore, ObjectVersionProvenanceStore {
    constructor() : this({ tx, tenantId -> JdbcLegacyObjectAccess(tx, tx.jdbc(tenantId)) })

    private val columns = ConcurrentHashMap<String, List<String>>()

    private fun unsupported(operation: String) =
        UnsupportedOperationException("$operation: nicht umgesetzt im Adapter des Durchstichs")

    /** Listen ohne Form sind zulässig: ohne Formtabelle gibt es nichts zu ersetzen oder zu entfernen. */
    private fun requireNoForms(equalityForms: Map<String, List<EqualityForm>>) {
        if (equalityForms.values.any { it.isNotEmpty() }) throw unsupported("Gleichheitsformen")
    }

    override fun find(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        objectId: UUID,
        forUpdate: Boolean,
    ): ObjectInstance? {
        val table = table(typeId)
        val lock = if (forUpdate) " FOR UPDATE" else ""
        val query = "SELECT * FROM $table WHERE tenant_id = ? AND id = ?$lock"
        return tx.reading { openAccess(tx, tenantId).find(query, tenantId, objectId, typeId) }
    }

    override fun insert(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>>,
        causes: StandCauses,
    ) {
        requireObjectCreation(tx, tenantId, instance, causes)
        requireNoForms(equalityForms)
        instance.properties.values.forEach(::legacyObjectParameter)
        val database = openAccess(tx, tenantId)
        val table = table(instance.typeId)
        val attributes = attributeColumns(database.sql, table)
        write(database.sql, table, tenantId, instance, attributes)
        write(database.sql, "${table}_history", tenantId, instance, attributes)
        database.initializeStandCauses(instance, causes)
        database.trackWrittenVersion(instance)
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
        requireNoForms(equalityForms)
        instance.properties.values.forEach(::legacyObjectParameter)
        writtenProperties.values.forEach(::legacyObjectParameter)
        requireStoredObjectWrite(instance, writtenProperties, causes)
        val database = openAccess(tx, tenantId)
        val table = table(instance.typeId)
        val stored = database.find("SELECT * FROM $table WHERE tenant_id = ? AND id = ? FOR UPDATE",
            tenantId, instance.id, instance.typeId) ?: return false
        if (stored.version != expectedVersion) return false
        val next = storedObjectAfterWrite(stored, instance, writtenProperties)
        val attributes = attributeColumns(database.sql, table)
        unknown(next, attributes)
        require(writtenProperties.keys.all { it in attributes }) { "Nicht registrierte Schreibposition" }
        val assignments = (listOf("schema_version", "version") + attributes).joinToString(", ") { "$it = ?" }
        val fields = attributes.map { legacyObjectParameter(next.properties[it]) }
        val key = listOf(tenantId.value, next.id, expectedVersion)
        val updated = database.sql.update(
            "UPDATE $table SET $assignments WHERE tenant_id = ? AND id = ? AND version = ?",
            listOf(next.schemaVersion, next.version) + fields + key,
        )
        if (updated == 0) return false
        write(database.sql, "${table}_history", tenantId, next, attributes)
        database.uniteStandCauses(next, causes)
        database.trackWrittenVersion(next)
        return true
    }

    /**
     * Entfernt Objekt und Historie allein bei gespeicherter Version = [expectedVersion]; der Fremdschlüssel einer
     * Relation (SQLSTATE 23001 und 23503, SPEC-256 Nr. 3) ist `OBJECT_REFERENCED`.
     */
    override fun delete(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        objectId: UUID,
        expectedVersion: Long,
    ): Boolean {
        val database = openAccess(tx, tenantId)
        val table = table(typeId)
        val key = listOf(tenantId.value, objectId)
        val removed = try {
            database.sql.update(
                "DELETE FROM $table WHERE tenant_id = ? AND id = ? AND version = ?", key + expectedVersion,
            )
        } catch (failure: SQLException) {
            if (failure.sqlState in REFERENCED_STATES) {
                throw StoreViolation(StoreViolationCode.OBJECT_REFERENCED, typeId)
            }
            throw failure
        }
        if (removed == 0) return false
        database.removeRecalculationStands(tenantId, objectId)
        database.removeStandCauses(tenantId, typeId, objectId)
        database.sql.update("DELETE FROM ${table}_history WHERE tenant_id = ? AND id = ?", key)
        return true
    }

    override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID): List<ObjectInstance> {
        val database = openAccess(tx, tenantId)
        val query = "SELECT * FROM ${table(typeId)}_history WHERE tenant_id = ? AND id = ? ORDER BY version"
        return database.versions(query, tenantId, objectId, typeId)
    }

    override fun read(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long, throughVersion: Long,
    ): List<ObjectVersionWithProvenance> =
        PostgresObjectVersionProvenance.read(tx.jdbc(tenantId), "${table(typeId)}_history", tenantId, objectId,
            fromVersion, throughVersion) { rows -> instance(typeId, rows, historical = true) }

    override fun record(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
        provenance: ObjectVersionProvenance,
    ) = PostgresObjectVersionProvenance.record(
        tx, WrittenObjectVersion(tenantId, typeId, objectId, version), provenance,
    ) { "${table(typeId)}_history" }

    /** Aufsteigend nach Kennung; `uuid` ordnet in PostgreSQL nach der vorzeichenlosen Bytefolge (SPEC-441 Nr. 4 e)). */
    override fun page(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        after: UUID?,
        limit: Int,
    ): List<ObjectEntry> {
        val database = openAccess(tx, tenantId).sql
        val cursor = if (after == null) "" else " AND id > ?"
        val query = "SELECT id, version FROM ${table(typeId)} WHERE tenant_id = ?$cursor ORDER BY id LIMIT ?"
        return tx.reading {
            database.query(query, listOfNotNull(tenantId.value, after, limit)) { rows ->
                buildList {
                    while (rows.next()) {
                        add(ObjectEntry(checkNotNull(rows.value(1, UUID::class.java)), rows.integer(2) ?: 0L))
                    }
                }
            }
        }
    }

    override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? =
        tx.reading { ReplayCatalogReader(openAccess(tx, tenantId).sql).typeOf(tenantId, objectId) }

    override fun lockReplaySubject(tx: Transaction, tenantId: TenantId, objectId: UUID): ReplaySubject? =
        ReplayCatalogReader(openAccess(tx, tenantId).sql).locked(tenantId, objectId)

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
        openAccess(tx, tenantId)
        throw unsupported("pageByValue")
    }

    override fun removeForms(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        keyId: String,
        limit: Int,
    ): Int {
        openAccess(tx, tenantId)
        throw unsupported("removeForms")
    }

    override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
        openAccess(tx, tenantId)
        throw unsupported("recordDeletion")
    }

    override fun pendingDeletions(tx: Transaction, tenantId: TenantId, limit: Int): List<DeletionEntry> {
        requireNoDeletionLog(openAccess(tx, tenantId).sql, "pendingDeletions")
        return emptyList()
    }

    override fun countPendingDeletions(tx: Transaction, tenantId: TenantId): Long {
        requireNoDeletionLog(openAccess(tx, tenantId).sql, "countPendingDeletions")
        return 0
    }

    private fun requireNoDeletionLog(sql: RecordSql, operation: String) {
        val present = sql.query("SELECT to_regclass('blf_deletion_log') IS NOT NULL", emptyList()) { rows ->
            check(rows.next())
            checkNotNull(rows.boolean(1))
        }
        if (present) throw unsupported(operation)
    }

    override fun confirmArchived(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
        openAccess(tx, tenantId)
        throw unsupported("confirmArchived")
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        openAccess(tx, tenantId)
        throw unsupported("eraseTenant")
    }

    private fun write(
        database: RecordSql,
        table: String,
        tenantId: TenantId,
        instance: ObjectInstance,
        attributes: List<String>,
    ) {
        unknown(instance, attributes)
        val names = listOf("tenant_id", "id", "schema_version", "version") + attributes
        val values = listOf(tenantId.value, instance.id, instance.schemaVersion, instance.version) +
            attributes.map { legacyObjectParameter(instance.properties[it]) }
        database.update(
            "INSERT INTO $table (${names.joinToString(", ")}) VALUES (${names.joinToString(", ") { "?" }})",
            values,
        )
    }

    private fun unknown(instance: ObjectInstance, attributes: List<String>) {
        val missing = instance.properties.keys - attributes.toSet()
        require(missing.isEmpty()) { "die Tabelle des Typs ${instance.typeId} führt nicht alle Attribute" }
    }

    private fun attributeColumns(database: RecordSql, table: String): List<String> = columns.getOrPut(table) {
        database.query(
            "SELECT column_name FROM information_schema.columns WHERE table_schema = current_schema() AND table_name " +
                "= ? ORDER BY ordinal_position",
            listOf(table),
        ) { rows ->
            buildList { while (rows.next()) add(checkNotNull(rows.text(1))) }
        }.filter { it !in LEGACY_OBJECT_FRAMEWORK_COLUMNS }
    }

    private fun table(typeId: String): String = identifier("obj_$typeId")

    private companion object {
        val REFERENCED_STATES = setOf("23001", "23503")
    }
}

internal interface LegacyObjectAccess {
    val sql: RecordSql
    fun find(query: String, tenantId: TenantId, objectId: UUID, typeId: String): ObjectInstance?
    fun versions(query: String, tenantId: TenantId, objectId: UUID, typeId: String): List<ObjectInstance>
    fun trackWrittenVersion(instance: ObjectInstance)
    fun removeRecalculationStands(tenantId: TenantId, objectId: UUID)
    fun removeStandCauses(tenantId: TenantId, typeId: String, objectId: UUID)
    fun initializeStandCauses(instance: ObjectInstance, causes: StandCauses)
    fun uniteStandCauses(instance: ObjectInstance, causes: StandCauses)
}

private class JdbcLegacyObjectAccess(private val tx: Transaction, private val connection: Connection) :
    LegacyObjectAccess {
    override val sql: RecordSql = JdbcRecordSql(connection)

    override fun find(query: String, tenantId: TenantId, objectId: UUID, typeId: String): ObjectInstance? =
        read(query, tenantId, objectId) { rows -> if (rows.next()) instance(typeId, rows) else null }

    override fun versions(query: String, tenantId: TenantId, objectId: UUID, typeId: String): List<ObjectInstance> =
        read(query, tenantId, objectId) { rows ->
            buildList { while (rows.next()) add(instance(typeId, rows, historical = true)) }
        }

    override fun trackWrittenVersion(instance: ObjectInstance) = tx.trackWrittenVersion(instance)

    override fun removeRecalculationStands(tenantId: TenantId, objectId: UUID) =
        connection.removeRecalculationStands(tenantId, objectId)

    override fun removeStandCauses(tenantId: TenantId, typeId: String, objectId: UUID) =
        JdbcStandCauses(connection, tenantId).removeObject(typeId, objectId)

    override fun initializeStandCauses(instance: ObjectInstance, causes: StandCauses) =
        try {
            JdbcStandCauses(connection, instance.tenantId).initialize(instance, causes)
        } catch (failure: TransactionFailed) {
            throw tx.aborting(failure)
        }

    override fun uniteStandCauses(instance: ObjectInstance, causes: StandCauses) =
        JdbcStandCauses(connection, instance.tenantId).unitePositions(instance, causes)

    private fun <T> read(query: String, tenantId: TenantId, objectId: UUID, map: (ResultSet) -> T): T =
        connection.prepareStatement(query).use {
            it.setString(1, tenantId.value)
            it.setObject(2, objectId)
            it.executeQuery().use(map)
        }
}

/** Geltungsraumprüfung vor dem Öffnen des Speicherzugriffs. */
internal fun requireObjectWriteScope(tx: Transaction, tenantId: TenantId, instance: ObjectInstance) {
    val scope = tx.scope
    if (instance.tenantId != tenantId || scope is TransactionScope.Tenant && scope.tenantId != tenantId) {
        throw ScopeViolation()
    }
}

/** Die Urheberschlüssel und die portable Wertform der Anlage werden vor dem Speicherzugriff geprüft. */
internal fun requireObjectCreation(tx: Transaction, tenantId: TenantId, instance: ObjectInstance, causes: StandCauses) {
    requireObjectWriteScope(tx, tenantId, instance)
    require(causes.keys == instance.properties.keys + "\$id") { "Urheberzuordnung der Objektanlage fehlt oder weicht ab" }
    requireStoredObjectValues(instance.properties.values)
}

private val LEGACY_OBJECT_FRAMEWORK_COLUMNS = setOf("tenant_id", "id", "schema_version", "version")

private fun instance(typeId: String, rows: ResultSet, historical: Boolean = false): ObjectInstance {
    val meta = rows.metaData
    val properties = (1..meta.columnCount)
        .map { meta.getColumnName(it) to it }
        .filter { (name, _) -> name !in LEGACY_OBJECT_FRAMEWORK_COLUMNS && (!historical || name != "provenance") }
        .mapNotNull { (name, index) -> read(rows, index, meta.getColumnType(index))?.let { name to it } }
        .toMap()
    return ObjectInstance(
        TenantId(rows.getString("tenant_id")),
        rows.getObject("id", UUID::class.java),
        typeId,
        rows.getString("schema_version"),
        rows.getLong("version"),
        properties,
    )
}

/**
 * Datensätze der Module in ihren Tabellen (SPEC-446 Nr. 3); Spalten nennt der Datensatz. Der Speicher liest
 * Primärschlüssel und Indizes aus dem Datenbankkatalog. Bei Mandantentabellen bindet jede Abfrage `tenant_id`
 * (SPEC-300 Nr. 5). Schlüssel und Indexvergleiche der Aufrufer beziehen sich auf die fachlichen Spalten.
 * Schreibverletzungen an Primär- und Fremdschlüsseln, eindeutigen Indizes, `check` und `required` melden
 * [RecordViolation]. Die Primärschlüsselverletzung trägt `primary_key`; `insertIfAbsent` liefert bei belegtem
 * Primärschlüssel `false`. `find` ordnet mit `NULLS LAST` aufsteigend und mit `NULLS FIRST` absteigend; `next` steht,
 * wenn nach dem letzten Datensatz der Seite ein weiterer folgt.
 *
 * Mit Modulressourcen nehmen Installations- und Mandantenpfad allein Tabellen dieser Ressourcen an; eine andere
 * Mandantentabelle weist jede Operation vor dem Zugriff auf die Datenbank mit einer `IllegalArgumentException` ab,
 * die keine [ScopeViolation] ist. Ohne Modulressourcen nimmt der Installationspfad keine Tabelle an, und der
 * Mandantenpfad nimmt jede Tabelle des Datenbankkatalogs an. Schlüssel und Spalten liest der Speicher aus dem
 * Datenbankkatalog. `eraseTenant` leert nach der Prüfung des Geltungsraums die Mandantentabellen
 * der gebundenen Modulressourcen in der Reihenfolge ihrer deklarierten Verweise ([RecordErasure]); ohne Modulressourcen
 * wirft es `UnsupportedOperationException`. Deklarieren die Modulressourcen einen Zyklus unter diesen Verweisen,
 * scheitert schon der Bau des Speichers.
 * `get`, `find`, `insert`, `insertIfAbsent`, `update` und `delete` sperren den vollständigen Schlüssel mit
 * transaktionsgebundenen PostgreSQL-Sperren. `eraseTenant` nimmt keine Schlüsselsperren: Die Sperren des Löschlaufs
 * nach SPEC-301 Nr. 5 b) hält der Aufrufer, und die Zusage zur Reihenfolge gilt unter ihnen.
 * `get` sperrt auch fehlende Schlüssel. Die physischen Spaltentypen bestimmen Bindung und Rückgabe der Werte.
 * Constraint und Spalte einer Verletzung stehen in den Feldern der Servermeldung. Fehlt der Name des Constraints,
 * reicht der Speicher die `SQLException` weiter. Nach einer [RecordViolation] muss die Transaktion zurückrollen.
 */
class PostgresRecordStore internal constructor(
    private val installationTables: Set<String>,
    private val tenantTables: Set<String>?,
    private val erasure: RecordErasure?,
    private val openErasure: (Transaction, TenantId) -> TableErasure = { tx, tenantId ->
        JdbcTableErasure(tx.jdbc(tenantId))
    },
    private val openSql: (Transaction) -> RecordSql = { JdbcRecordSql(it.jdbc(null)) },
) : RecordStore {
    /** Speicher für die Mandantentabellen des Datenbankkatalogs, ohne Installationstabellen. */
    constructor() : this(emptySet(), null, null)

    private constructor(moduleTables: Map<String, SchemaTable>) : this(
        moduleTables.keys.filterTo(HashSet()) { it.startsWith(INSTALLATION_TABLE_PREFIX) && it !in ManifestTables.reserved },
        moduleTables.keys.filterNotTo(HashSet()) { it.startsWith(INSTALLATION_TABLE_PREFIX) },
        RecordErasure.of(moduleTables),
    )

    /**
     * Die Schemaressourcen der gebundenen Module geben die operablen Installations- und Mandantentabellen und die
     * Tabellen von `eraseTenant` vor.
     */
    constructor(classLoader: ClassLoader, resourceArtifacts: Collection<String>) :
        this(PostgresSchema.recordModuleTables(classLoader, resourceArtifacts))

    private val keys = ConcurrentHashMap<String, List<String>>()
    private val primaryKeys = ConcurrentHashMap<String, String>()
    private val columns = ConcurrentHashMap<String, Map<String, RecordColumn>>()

    override fun get(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<RecordValue>,
        lock: LockMode,
    ): Record? = tx.reading {
        val database = sqlFor(tx, tenantId, table)
        val columns = keyColumns(database, table)
        checkKey(database, table, columns, key)
        RecordLocks(database, tenantId, table).acquire(key, lock)
        val where = columns.joinToString("") { " AND $it = ?" }
        // Die Schlüsselsperre gilt auch bei fehlender Zeile. Im Rechtesnapshot meldet die Zeilensperre eine
        // Fortschreibung seit dem Snapshot als Serialisierungskonflikt (SPEC-402 Nr. 7 d)).
        val rowLock = if ((tx as? JdbcTransaction)?.prelockedRights == true && lock != LockMode.NONE) " FOR SHARE" else ""
        val sql = "SELECT * FROM ${identifier(table)} ${wherePrefix(tenantId)}$where$rowLock"
        database.query(sql, tenantParameters(tenantId) + key.map(::recordParameter)) { rows ->
            if (rows.next()) record(database, table, rows) else null
        }
    }

    private fun sqlFor(tx: Transaction, tenantId: TenantId?, table: String): RecordSql {
        if (table.startsWith(INSTALLATION_TABLE_PREFIX) != (tenantId == null)) throw ScopeViolation()
        if (tenantId == null && table !in installationTables) throw ScopeViolation()
        require(tenantId == null || tenantTables?.contains(table) != false) { "Tabelle ist nicht deklariert: $table" }
        tx.scope.requireTenant(tenantId)
        return openSql(tx)
    }

    private fun wherePrefix(tenantId: TenantId?): String =
        if (tenantId == null) "WHERE TRUE" else "WHERE tenant_id = ?"

    private fun tenantColumns(tenantId: TenantId?) = if (tenantId == null) emptyList() else listOf("tenant_id")

    private fun tenantParameters(tenantId: TenantId?): List<String> = listOfNotNull(tenantId?.value)

    private fun recordColumn(name: String): String {
        require(name != "tenant_id") { "tenant_id gehört zum Geltungsraum" }
        return identifier(name)
    }

    private fun recordColumns(table: String, columns: List<String>): List<String> {
        if (table.startsWith(INSTALLATION_TABLE_PREFIX)) {
            require(columns.isNotEmpty() && "tenant_id" !in columns) { "Ungültiger Schlüssel der Installation" }
            return columns.map(::identifier)
        }
        require(columns.firstOrNull() == "tenant_id") { "Schlüssel beginnt nicht mit tenant_id" }
        return columns.drop(1).map(::identifier)
    }

    private fun checkKey(database: RecordSql, table: String, names: List<String>, key: List<RecordValue>) {
        require(key.size == names.size) { "Schlüssel passt nicht zur Tabelle" }
        val fields = columnTypes(database, table)
        names.zip(key).forEach { (name, value) -> fields.getValue(name).check(value) }
    }

    private fun checkFields(database: RecordSql, table: String, record: Record) {
        val fields = columnTypes(database, table)
        record.fields.forEach { (name, value) ->
            recordColumn(name)
            requireNotNull(fields[name]) { "Spalte gehört nicht zur Tabelle" }.check(value)
        }
    }

    private fun columnTypes(database: RecordSql, table: String): Map<String, RecordColumn> =
        columns.getOrPut(table) { RecordColumn.columns(database, table) }

    override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
        val database = sqlFor(tx, tenantId, table)
        guarded(table, primaryKeyName(database, table)) { insertRow(database, tenantId, table, record, "") }
    }

    override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean {
        val database = sqlFor(tx, tenantId, table)
        val columns = (tenantColumns(tenantId) + keyColumns(database, table)).joinToString(", ")
        val inserted = guarded(table, primaryKeyName(database, table)) {
            insertRow(database, tenantId, table, record, " ON CONFLICT ($columns) DO NOTHING")
        }
        return inserted == 1
    }

    private fun insertRow(
        database: RecordSql,
        tenantId: TenantId?,
        table: String,
        record: Record,
        tail: String,
    ): Int {
        checkFields(database, table, record)
        val keys = keyColumns(database, table)
        val key = keys.mapNotNull(record.fields::get)
        if (key.size == keys.size) RecordLocks(database, tenantId, table).acquire(key, LockMode.EXCLUSIVE)
        val names = tenantColumns(tenantId) + record.fields.keys.map(::recordColumn)
        val sql = "INSERT INTO ${identifier(table)} (${names.joinToString(", ")}) VALUES " +
            "(${names.joinToString(", ") { "?" }})$tail"
        return database.update(sql, tenantParameters(tenantId) + record.fields.values.map(::recordParameter))
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<RecordValue>,
        expected: Record,
        changes: Record,
    ): Boolean {
        val database = sqlFor(tx, tenantId, table)
        val columns = keyColumns(database, table)
        checkKey(database, table, columns, key)
        checkFields(database, table, expected)
        checkFields(database, table, changes)
        require(changes.fields.isNotEmpty() && changes.fields.keys.none { it in columns }) { "Änderung am Schlüssel" }
        RecordLocks(database, tenantId, table).acquire(key, LockMode.EXCLUSIVE)
        val assignments = changes.fields.keys.joinToString(", ") { "${recordColumn(it)} = ?" }
        val sql = "UPDATE ${identifier(table)} SET $assignments ${wherePrefix(tenantId)}" +
            conditions(columns, expected).joinToString("") { " AND $it" }
        return guarded(table, primaryKeyName(database, table)) {
            val values = changes.fields.values.map(::recordParameter) +
                compareParameters(tenantId, key, expected)
            database.update(sql, values) == 1
        }
    }

    override fun delete(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<RecordValue>,
        expected: Record,
    ): Boolean {
        val database = sqlFor(tx, tenantId, table)
        val columns = keyColumns(database, table)
        checkKey(database, table, columns, key)
        checkFields(database, table, expected)
        RecordLocks(database, tenantId, table).acquire(key, LockMode.EXCLUSIVE)
        val sql = "DELETE FROM ${identifier(table)} ${wherePrefix(tenantId)}" +
            conditions(columns, expected).joinToString("") { " AND $it" }
        return guarded(table, primaryKeyName(database, table)) {
            database.update(sql, compareParameters(tenantId, key, expected)) == 1
        }
    }

    private fun compareParameters(tenantId: TenantId?, key: List<RecordValue>, expected: Record): List<Any?> =
        tenantParameters(tenantId) + key.map(::recordParameter) + expected.fields.values.filterNotNull()
            .map(::recordParameter)

    /** Die Bedingungen auf den Schlüssel und auf jede Spalte von `expected`; ein fehlender Wert gleicht `NULL`. */
    private fun conditions(keyColumns: List<String>, expected: Record): List<String> =
        keyColumns.map { "$it = ?" } + expected.fields.map { (column, value) ->
            if (value == null) "${recordColumn(column)} IS NULL" else "${recordColumn(column)} = ?"
        }

    override fun find(
        tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery,
    ): RecordPage = tx.reading {
        val database = sqlFor(tx, tenantId, table)
        val columns = queryColumns(database, table, query)
        val keys = keyColumns(database, table)
        val order = (columns.drop(query.equals.size) + keys).distinct()
        val filter = filter(columns, query)
        val behind = query.after?.let { cursor ->
            checkCursor(database, table, order, cursor)
            after(order, cursor, query.descending)
        }
        val direction = if (query.descending) "DESC NULLS FIRST" else "ASC NULLS LAST"
        // Ohne Spalte der Ordnung (Schlüssel allein aus tenant_id, ohne Index) gibt es höchstens einen Satz.
        val ordered = if (order.isEmpty()) "" else " ORDER BY ${order.joinToString(", ") { "$it $direction" }}"
        val sql = "SELECT * FROM ${identifier(table)} ${wherePrefix(tenantId)}${filter.sql}${behind?.sql.orEmpty()}" +
            "$ordered LIMIT ?"
        val records = try {
            RecordLocks(database, tenantId, table).page(query.lock, keys) {
                val values = filter.values + behind?.values.orEmpty()
                val parameters = tenantParameters(tenantId) + values.map(::recordParameter) + query.limit
                database.query(sql, parameters) { rows ->
                    buildList { while (rows.next()) add(record(database, table, rows)) }
                }
            }
        } catch (failure: TransactionFailed) {
            throw tx.aborting(failure)
        }
        val last = records.lastOrNull()?.takeIf { records.size == query.limit }
        val cursor = last?.let { RecordCursor(order.map { column -> it.fields[column] }) }
        val more = cursor != null && followedBy(database, table, tenantId, filter, order, cursor, query.descending)
        RecordPage(records, cursor.takeIf { more })
    }

    /** Wahr, wenn hinter [cursor] ein Datensatz folgt; die Abfrage sperrt nichts. */
    private fun followedBy(
        database: RecordSql,
        table: String,
        tenantId: TenantId?,
        filter: Condition,
        order: List<String>,
        cursor: RecordCursor,
        descending: Boolean,
    ): Boolean {
        val behind = after(order, cursor, descending)
        val sql = "SELECT 1 FROM ${identifier(table)} ${wherePrefix(tenantId)}${filter.sql}${behind.sql} LIMIT 1"
        val values = tenantParameters(tenantId) + (filter.values + behind.values).map(::recordParameter)
        return database.query(sql, values) { rows -> rows.next() }
    }

    override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long = tx.reading {
        val database = sqlFor(tx, tenantId, table)
        val filter = filter(queryColumns(database, table, query), query)
        val sql = "SELECT count(*) FROM ${identifier(table)} ${wherePrefix(tenantId)}${filter.sql}"
        val values = tenantParameters(tenantId) + filter.values.map(::recordParameter)
        database.query(sql, values) { rows ->
            check(rows.next())
            checkNotNull(rows.integer(1))
        }
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val tables = openErasure(tx, tenantId)
        val declared = erasure
            ?: throw UnsupportedOperationException("RecordStore.eraseTenant: die deklarierten Tabellen sind unbekannt")
        return declared.erase(tables, tenantId, limit)
    }

    /** Ein Teil einer `WHERE`-Bedingung mit den Werten, die er bindet, in der Reihenfolge der Platzhalter. */
    private class Condition(val sql: String, val values: List<RecordValue>)

    /** Die Spalten des Index der Abfrage, ohne Angabe die des Primärschlüssels, ohne `tenant_id`. */
    private fun queryColumns(database: RecordSql, table: String, query: RecordQuery): List<String> {
        val columns = query.index?.let { indexColumns(database, table, it) } ?: keyColumns(database, table)
        val bounded = query.equals.size + (if (query.from != null || query.to != null) 1 else 0)
        require(bounded <= columns.size) { "Abfrage nennt mehr Spalten als der Index" }
        val types = columnTypes(database, table)
        columns.zip(query.equals).forEach { (name, value) -> types.getValue(name).check(value) }
        listOfNotNull(query.from, query.to).forEach { types.getValue(columns[query.equals.size]).check(it.value) }
        return columns
    }

    /** `equals` auf die ersten Spalten, `from` und `to` auf die nächste; ein fehlender Wert liegt außerhalb. */
    private fun filter(columns: List<String>, query: RecordQuery): Condition {
        val parts = ArrayList<String>()
        val values = ArrayList<RecordValue>()
        query.equals.forEachIndexed { index, value ->
            if (value == null) {
                parts += "${columns[index]} IS NULL"
            } else {
                parts += "${columns[index]} = ?"
                values += value
            }
        }
        query.from?.let { bound ->
            parts += "${columns[query.equals.size]} ${if (bound.inclusive) ">=" else ">"} ?"
            values += bound.value
        }
        query.to?.let { bound ->
            parts += "${columns[query.equals.size]} ${if (bound.inclusive) "<=" else "<"} ?"
            values += bound.value
        }
        return Condition(parts.joinToString("") { " AND $it" }, values)
    }

    /**
     * Die Datensätze hinter [cursor] in der Ordnung `NULLS LAST` aufsteigend bzw. `NULLS FIRST` absteigend: eine
     * Spalte folgt, wenn alle vorigen den Wert des Cursors tragen und sie selbst dahinter liegt.
     */
    private fun checkCursor(database: RecordSql, table: String, order: List<String>, cursor: RecordCursor) {
        require(cursor.position.size == order.size) { "Cursor gehört zu einer anderen Abfrage" }
        val types = columnTypes(database, table)
        order.zip(cursor.position).forEach { (name, value) -> types.getValue(name).check(value) }
    }

    private fun after(order: List<String>, cursor: RecordCursor, descending: Boolean): Condition {
        val values = ArrayList<RecordValue>()
        val alternatives = order.indices.mapNotNull { index ->
            val value = cursor.position[index]
            if (value == null && !descending) return@mapNotNull null
            val equal = (0 until index).map { earlier ->
                val value = cursor.position[earlier]
                if (value == null) "${order[earlier]} IS NULL" else "${order[earlier]} = ?".also { values += value }
            }
            val next = if (value == null) {
                "${order[index]} IS NOT NULL"
            } else {
                values += value
                if (descending) "${order[index]} < ?" else "(${order[index]} > ? OR ${order[index]} IS NULL)"
            }
            "(" + (equal + next).joinToString(" AND ") + ")"
        }
        return if (alternatives.isEmpty()) Condition(" AND FALSE", emptyList()) else
            Condition(" AND (" + alternatives.joinToString(" OR ") + ")", values)
    }

    /** Der Name des Constraints des Primärschlüssels, gelesen vor dem Schreiben: danach lässt PostgreSQL nichts zu. */
    private fun primaryKeyName(database: RecordSql, table: String): String = primaryKeys.getOrPut(table) {
        val schema = catalogSchema(table)
        database.query(
            "SELECT conname FROM ${schema}pg_constraint WHERE conrelid = ${schema}to_regclass(?) AND contype = 'p'",
            listOf(identifier(table)),
        ) { rows -> if (rows.next()) checkNotNull(rows.text(1)) else "" }
    }

    private fun <T> guarded(table: String, primaryKey: String, work: () -> T): T = try {
        work()
    } catch (failure: SQLException) {
        throw violation(table, primaryKey, failure) ?: failure
    }

    /**
     * Constraint und Spalte stehen als eigene Felder in der Servermeldung des Treibers (`getConstraint`, `getColumn`),
     * in jeder Sprache. Der Treiber liegt allein zur Laufzeit im Klassenpfad, deshalb liest der Speicher sie über
     * Reflexion; fehlt das Feld, bleibt die `SQLException` unverändert.
     */
    private fun violation(table: String, primaryKey: String, failure: SQLException): RecordViolation? {
        val constraint = when (failure.sqlState) {
            UNIQUE_VIOLATION_STATE -> failure.serverField("getConstraint")?.let {
                if (it == primaryKey) "primary_key" else it
            }
            RESTRICT_VIOLATION_STATE, FOREIGN_KEY_VIOLATION_STATE, CHECK_VIOLATION_STATE, "23P01" ->
                failure.serverField("getConstraint")
            NOT_NULL_VIOLATION_STATE -> failure.serverField("getColumn")
            else -> null
        }
        return constraint?.let { RecordViolation(table, it) }
    }

    /** Spalten des Index [index] der Tabelle ohne `tenant_id`, in dessen Reihenfolge. */
    private fun indexColumns(
        database: RecordSql,
        table: String,
        index: String,
    ): List<String> = keys.getOrPut("$table/$index") {
        val sql = "SELECT a.attname FROM pg_index i JOIN pg_class c ON c.oid = i.indexrelid " +
            "JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = ANY(i.indkey) " +
            "WHERE i.indrelid = to_regclass(?) AND c.relname = ? ORDER BY array_position(i.indkey::int2[], " +
            "a.attnum)"
        val columns = database.query(sql, listOf(identifier(table), identifier(index)), ::columnNames)
        recordColumns(table, columns)
    }

    private fun record(database: RecordSql, table: String, rows: RecordRows): Record {
        val types = columnTypes(database, table)
        val fields = buildMap {
            val metadata = rows.metadata
            for (index in 1..metadata.count) {
                val name = metadata.name(index)
                if (name != "tenant_id") put(name, types.getValue(name).read(rows, index))
            }
        }
        return Record(fields)
    }

    /** Spalten des Primärschlüssels ohne `tenant_id`, in dessen Reihenfolge. */
    private fun keyColumns(database: RecordSql, table: String): List<String> = keys.getOrPut(table) {
        val schema = catalogSchema(table)
        val sql = "SELECT a.attname FROM ${schema}pg_index i JOIN ${schema}pg_attribute a ON a.attrelid = " +
            "i.indrelid AND a.attnum = ANY(i.indkey) WHERE i.indrelid = ${schema}to_regclass(?) " +
            "AND i.indisprimary ORDER BY array_position(i.indkey::int2[], a.attnum)"
        val columns = database.query(sql, listOf(identifier(table)), ::columnNames)
        recordColumns(table, columns)
    }

    /** Die Schlüsselquellen des dedizierten Verzeichnisses stammen aus dem Systemkatalog. */
    private fun catalogSchema(table: String) = if (table in ManifestTables.reserved) "pg_catalog." else ""

    private fun columnNames(rows: RecordRows): List<String> =
        buildList { while (rows.next()) add(checkNotNull(rows.text(1))) }

    private companion object {
        const val UNIQUE_VIOLATION_STATE = "23505"
        const val FOREIGN_KEY_VIOLATION_STATE = "23503"
        const val RESTRICT_VIOLATION_STATE = "23001"
        const val CHECK_VIOLATION_STATE = "23514"
        const val NOT_NULL_VIOLATION_STATE = "23502"
    }
}

/**
 * Relationen in `rel_<relationTypeId>` (SPEC-441 Nr. 4, Tabellenform nach SPEC-256 Nr. 3); jede Abfrage nennt
 * `tenant_id`. Ein Fremdschlüssel auf ein fehlendes Ende (SQLSTATE 23503) und der eindeutige Index auf
 * `[tenant_id, source_id]` (`max` 1, SQLSTATE 23505) sind `RELATION_INVALID`. Den Index erkennt der Speicher nicht an
 * seinem Namen, den SPEC-256 Nr. 4 aus einem Hash ableitet, sondern an seinen Spalten im Katalog der Datenbank; der
 * Schlüssel der Relation (`relation_id`) ist es nicht.
 */
class PostgresRelationStore internal constructor(
    snapshots: Collection<SchemaSnapshot>?,
    private val writeCauses: (Transaction, TenantId, StandKey.Edges, CauseSet) -> Unit,
    private val openSql: (Transaction, TenantId) -> RecordSql,
) : RelationStore {
    constructor(snapshots: Collection<SchemaSnapshot>? = null) : this(snapshots,
        { tx, tenantId, stand, causes -> JdbcStandCauses(tx.jdbc(tenantId), tenantId).unite(stand, causes) },
        { tx, tenantId -> JdbcRecordSql(tx.jdbc(tenantId)) })

    constructor() : this(null)

    private val relations: Map<String, RelationDefinition>? =
        snapshots?.flatMap { it.relationDefinitions }?.associateBy { it.relationId }?.toSortedMap()

    private val sourceTypes = snapshots?.flatMap { snapshot ->
        snapshot.relationDefinitions.map { it.relationId to snapshot.typeId }
    }?.toMap()

    val registeredRelationIds: Set<String>? get() = relations?.keys?.toSet()

    internal fun count(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, nodeId: UUID, end: RelationEnd,
    ): Long {
        val column = when (end) {
            RelationEnd.SOURCE -> "source_id"
            RelationEnd.TARGET -> "target_id"
        }
        val sql = "SELECT count(*) FROM ${table(relationTypeId)} WHERE tenant_id = ? AND $column = ?"
        return tx.reading {
            openSql(tx, tenantId).query(sql, listOf(tenantId.value, nodeId)) { rows ->
                check(rows.next())
                checkNotNull(rows.integer(1))
            }
        }
    }

    override fun find(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        relationId: UUID,
    ): RelationInstance? =
        select(tx, tenantId, relationTypeId, "relation_id", relationId, null, 1).firstOrNull()

    override fun between(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        sourceId: UUID,
        targetId: UUID,
    ): RelationInstance? {
        val database = openSql(tx, tenantId)
        val sql = "SELECT $COLUMNS FROM ${table(relationTypeId)} " +
            "WHERE tenant_id = ? AND source_id = ? AND target_id = ? ORDER BY relation_id LIMIT 1"
        return tx.reading {
            database.query(sql, listOf(tenantId.value, sourceId, targetId)) { rows ->
                relations(rows, tenantId, relationTypeId).firstOrNull()
            }
        }
    }

    override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) {
        val database = openSql(tx, tenantId)
        if (relation.tenantId != tenantId) throw ScopeViolation()
        val relationTable = table(relation.relationTypeId)
        val sourceType = sourceType(database, relation.relationTypeId)
        val maxOne = maxOneIndexes(database, relation.relationTypeId, relationTable)
        try {
            database.update(
                "INSERT INTO $relationTable (tenant_id, relation_id, source_id, target_id, " +
                    "version) VALUES (?, ?, ?, ?, ?)",
                listOf(tenantId.value, relation.relationId, relation.sourceId, relation.targetId, relation.version),
            )
        } catch (failure: SQLException) {
            if (isInvalidRelation(failure, maxOne)) {
                throw StoreViolation(StoreViolationCode.RELATION_INVALID, relationTypeId = relation.relationTypeId)
            }
            if (relations != null && failure.sqlState == UNIQUE_VIOLATION) {
                throw StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, relationTypeId = relation.relationTypeId)
            }
            throw failure
        }
        writeCauses(tx, tenantId, StandKey.Edges(sourceType, relation.sourceId, relation.relationTypeId), causes)
    }

    /** In der Altform bindet der deklarierte Quellen-FK die Art an das installierte Layoutinventar. */
    private fun sourceType(database: RecordSql, relationTypeId: String): String {
        if (sourceTypes != null) return sourceTypes.getValue(relationTypeId)
        val inventory = ReplayCatalogReader(database).inventory()
        val table = checkNotNull(inventory.relations[relationTypeId]) { "Relationslayout fehlt" }
        val sources = database.query(LEGACY_SOURCE_TABLE, listOf(table)) { rows ->
            buildList { while (rows.next()) add(checkNotNull(rows.text(1))) }
        }
        val source = checkNotNull(sources.singleOrNull()) { "Quellen-Fremdschlüssel fehlt oder ist mehrdeutig" }
        return checkNotNull(inventory.objects.entries.singleOrNull { it.value == source }?.key) {
            "Quellenlayout fehlt"
        }
    }

    private fun maxOneIndexes(database: RecordSql, relationId: String, table: String): Set<String> {
        val definition = relations?.getValue(relationId) ?: return uniqueSourceIndexes(database, table)
        return if (definition.max == 1) setOf(RegisteredTableNames.index(table, "source_id", true)) else emptySet()
    }

    /**
     * Die Namen der eindeutigen Indizes auf genau `[tenant_id, source_id]`, gelesen vor dem Schreiben: Nach einem
     * Fehler lässt die Transaktion keine Abfrage mehr zu.
     */
    private fun uniqueSourceIndexes(database: RecordSql, table: String): Set<String> = database.query(
        "SELECT c.relname FROM pg_index i JOIN pg_class c ON c.oid = i.indexrelid WHERE i.indrelid = " +
            "to_regclass(?) AND i.indisunique AND NOT i.indisprimary AND i.indnatts = 2 AND " +
            "(SELECT array_agg(a.attname::text ORDER BY k.position) FROM unnest(i.indkey::int2[]) WITH " +
            "ORDINALITY AS k(attnum, position) JOIN pg_attribute a ON a.attrelid = i.indrelid AND " +
            "a.attnum = k.attnum) = ARRAY['tenant_id', 'source_id']",
        listOf(table),
    ) { rows -> buildSet { while (rows.next()) add(checkNotNull(rows.text(1))) } }

    private fun isInvalidRelation(failure: SQLException, maxOne: Set<String>): Boolean =
        failure.sqlState in FOREIGN_KEY_VIOLATIONS ||
            (failure.sqlState == UNIQUE_VIOLATION && failure.serverField("getConstraint") in maxOne)

    override fun delete(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        relationId: UUID,
        expectedVersion: Long,
        causes: CauseSet,
    ): Boolean {
        val database = openSql(tx, tenantId)
        val relationTable = table(relationTypeId)
        val sourceType = sourceType(database, relationTypeId)
        val source = database.query(
            "DELETE FROM $relationTable WHERE tenant_id = ? AND relation_id = ? AND version = ? " +
                "RETURNING source_id",
            listOf(tenantId.value, relationId, expectedVersion),
        ) { rows -> if (rows.next()) checkNotNull(rows.value(1, UUID::class.java)) else null } ?: return false
        writeCauses(tx, tenantId, StandKey.Edges(sourceType, source, relationTypeId), causes)
        return true
    }

    override fun byTarget(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        targetId: UUID,
        after: UUID?,
        limit: Int,
    ): List<RelationInstance> = select(tx, tenantId, relationTypeId, "target_id", targetId, after, limit)

    override fun bySource(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        sourceId: UUID,
        after: UUID?,
        limit: Int,
    ): List<RelationInstance> = select(tx, tenantId, relationTypeId, "source_id", sourceId, after, limit)

    /** Löscht je Tabelle eine einmal anhand des fachlichen Schlüssels ausgewählte Menge. */
    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val database = openSql(tx, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val tables = relations?.keys?.map(::table) ?: legacyTables(database)
        var removed = 0
        for (table in tables) {
            if (removed >= limit) break
            val sql = """
                WITH batch AS MATERIALIZED (
                    SELECT tenant_id, relation_id FROM $table WHERE tenant_id = ?
                    ORDER BY relation_id LIMIT ? FOR UPDATE
                ) DELETE FROM $table WHERE (tenant_id, relation_id) IN (SELECT tenant_id, relation_id FROM batch)
            """.trimIndent()
            removed += database.update(sql, listOf(tenantId.value, limit - removed))
        }
        return removed
    }

    private fun legacyTables(database: RecordSql): List<String> = database.query(
        "SELECT table_name FROM information_schema.tables WHERE table_schema = current_schema() AND " +
            "table_name LIKE 'rel\\_%' ORDER BY table_name",
        emptyList(),
    ) { rows -> buildList { while (rows.next()) add(identifier(checkNotNull(rows.text(1)))) } }

    /** Relationen mit `column` gleich [value], aufsteigend nach `relation_id`; für `relation_id` höchstens eine. */
    private fun select(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        column: String,
        value: UUID,
        after: UUID?,
        limit: Int,
    ): List<RelationInstance> {
        val database = openSql(tx, tenantId)
        val cursor = if (after == null) "" else " AND relation_id > ?"
        val sql = "SELECT $COLUMNS FROM ${table(relationTypeId)} WHERE tenant_id = ? AND $column = ?$cursor " +
            "ORDER BY relation_id LIMIT ?"
        return tx.reading {
            database.query(sql, listOfNotNull(tenantId.value, value, after, limit)) { rows ->
                relations(rows, tenantId, relationTypeId)
            }
        }
    }

    private fun relations(rows: RecordRows, tenantId: TenantId, relationTypeId: String) = buildList {
        while (rows.next()) {
            add(
                RelationInstance(
                    tenantId,
                    checkNotNull(rows.value(1, UUID::class.java)),
                    relationTypeId,
                    checkNotNull(rows.value(2, UUID::class.java)),
                    checkNotNull(rows.value(3, UUID::class.java)),
                    rows.integer(4) ?: 0L,
                ),
            )
        }
    }

    private fun table(relationTypeId: String): String {
        require(relations == null || relationTypeId in relations) { "nicht registrierter Relationstyp" }
        return RegisteredTableNames.relations(relationTypeId)
    }

    private companion object {
        const val COLUMNS = "relation_id, source_id, target_id, version"
        const val LEGACY_SOURCE_TABLE = "SELECT target.relname FROM pg_constraint c " +
            "JOIN pg_class target ON target.oid = c.confrelid WHERE c.conrelid = to_regclass(?) " +
            "AND c.contype = 'f' AND target.relnamespace = to_regnamespace(current_schema()) AND " +
            "ARRAY(SELECT a.attname::text FROM unnest(c.conkey) WITH ORDINALITY AS k(attnum, position) " +
            "JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = k.attnum ORDER BY k.position) " +
            "= ARRAY['tenant_id', 'source_id'] AND " +
            "ARRAY(SELECT a.attname::text FROM unnest(c.confkey) WITH ORDINALITY AS k(attnum, position) " +
            "JOIN pg_attribute a ON a.attrelid = c.confrelid AND a.attnum = k.attnum ORDER BY k.position) " +
            "= ARRAY['tenant_id', 'id']"
        val FOREIGN_KEY_VIOLATIONS = setOf("23001", "23503")
        const val UNIQUE_VIOLATION = "23505"
    }
}

internal fun bind(statement: PreparedStatement, index: Int, value: ObjectValue?) =
    statement.bindRecordParameter(index, legacyObjectParameter(value))

private fun legacyObjectParameter(value: ObjectValue?): Any? = when (value) {
    null -> null
    is TypedValue.Text -> value.value
    is TypedValue.Bool -> value.value
    is TypedValue.Integer -> value.value
    else -> throw IllegalArgumentException(
        "${value::class.simpleName} hat in den Spalten dieses Wegs keine Speicherform",
    )
}

private fun read(rows: ResultSet, index: Int, sqlType: Int): TypedValue? {
    val value: TypedValue = when (sqlType) {
        Types.VARCHAR, Types.CHAR, Types.LONGVARCHAR, Types.NVARCHAR ->
            TypedValue.Text(rows.getString(index) ?: return null)
        Types.BOOLEAN, Types.BIT -> rows.getBoolean(index)
            .let { if (rows.wasNull()) return null else TypedValue.Bool(it) }
        Types.BIGINT, Types.INTEGER, Types.SMALLINT -> rows.getLong(index)
            .let { if (rows.wasNull()) return null else TypedValue.Integer(it) }
        else -> error("Spaltenart $sqlType führt kein Attribut")
    }
    return value
}
