package io.github.pt9912.openiam.blf.persistence.postgresql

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
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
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
            it.executeUpdate()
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
        val key = Sha256.hex("open-iam/tenant-registry/v1\u0000${tenantId.value}").take(16).toULong(16).toLong()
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
        statement.setString(first + 2, encodeLocks(tenant.locks))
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
            decodeLocks(rows.getString(4)),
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

    private fun encodeLocks(locks: List<TenantLock>): String =
        locks.joinToString(";") { "${it.from}|${it.until ?: ""}" }

    private fun decodeLocks(text: String?): List<TenantLock> =
        if (text.isNullOrEmpty()) emptyList() else text.split(";").map { entry ->
            val (from, until) = entry.split("|")
            TenantLock(Instant.parse(from), until.takeIf { it.isNotEmpty() }?.let(Instant::parse))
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
 * Grenze: `typeOf`, `pageByValue`, `removeForms`, `eraseTenant`, das Löschprotokoll (`recordDeletion`,
 * `pendingDeletions`, `confirmArchived`) und nicht leere Gleichheitsformen sind nicht umgesetzt und enden mit
 * [UnsupportedOperationException] nach der Prüfung des Geltungsraums: Das Schema des Durchstichs führt keinen Katalog
 * der Typen, keine Formtabellen und kein Löschprotokoll. `insert` und `update` melden eine verletzte Eindeutigkeit
 * (`@Unique` auf der Spalte, SQLSTATE 23505) nicht als [StoreViolationCode.UNIQUENESS_VIOLATED], sondern als
 * `SQLException`: Die Tabellen des Durchstichs führen keinen eindeutigen Index auf einem Attribut, und der Aufbau der
 * Meldung mit Typ und Attribut folgt der Schemadatei (SPEC-256 Nr. 4). `OBJECT_REFERENCED` meldet `delete` bei jedem
 * Fremdschlüssel auf das Objekt, auch bei dem der Quelle einer Relation. Auflösung: Träger ist die Zeile
 * `wave-003-persistenz` der Roadmap.
 */
class PostgresObjectStore : ObjectStore, ObjectVersionProvenanceStore {
    private val columns = ConcurrentHashMap<String, List<String>>()

    private fun unsupported(operation: String): Nothing =
        throw UnsupportedOperationException("$operation: nicht umgesetzt im Adapter des Durchstichs")

    /** Listen ohne Form sind zulässig: ohne Formtabelle gibt es nichts zu ersetzen oder zu entfernen. */
    private fun requireNoForms(equalityForms: Map<String, List<EqualityForm>>) {
        if (equalityForms.values.any { it.isNotEmpty() }) unsupported("Gleichheitsformen")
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
        return tx.jdbc(tenantId).prepareStatement("SELECT * FROM $table WHERE tenant_id = ? AND id = ?$lock").use {
            it.setString(1, tenantId.value)
            it.setObject(2, objectId)
            it.executeQuery().use { rows -> if (rows.next()) instance(typeId, rows) else null }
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
        requireNoForms(equalityForms)
        val table = table(instance.typeId)
        val attributes = attributeColumns(connection, table)
        write(connection, "INSERT INTO $table", tenantId, instance, attributes)
        write(connection, "INSERT INTO ${table}_history", tenantId, instance, attributes)
        tx.trackWrittenVersion(instance)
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
        requireNoForms(equalityForms)
        val table = table(instance.typeId)
        val attributes = attributeColumns(connection, table)
        unknown(instance, attributes)
        val assignments = (listOf("schema_version", "version") + attributes).joinToString(", ") { "$it = ?" }
        val updated = connection.prepareStatement(
            "UPDATE $table SET $assignments WHERE tenant_id = ? AND id = ? AND version = ?",
        ).use {
            it.setString(1, instance.schemaVersion)
            it.setLong(2, instance.version)
            attributes.forEachIndexed { index, column -> bind(it, index + 3, instance.properties[column]) }
            var next = attributes.size + 3
            it.setString(next++, tenantId.value)
            it.setObject(next++, instance.id)
            it.setLong(next, expectedVersion)
            it.executeUpdate()
        }
        if (updated == 0) return false
        write(connection, "INSERT INTO ${table}_history", tenantId, instance, attributes)
        tx.trackWrittenVersion(instance)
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
        val connection = tx.jdbc(tenantId)
        val table = table(typeId)
        val removed = try {
            connection.prepareStatement("DELETE FROM $table WHERE tenant_id = ? AND id = ? AND version = ?").use {
                it.setString(1, tenantId.value)
                it.setObject(2, objectId)
                it.setLong(3, expectedVersion)
                it.executeUpdate()
            }
        } catch (failure: SQLException) {
            if (failure.sqlState in REFERENCED_STATES) {
                throw StoreViolation(StoreViolationCode.OBJECT_REFERENCED, typeId)
            }
            throw failure
        }
        if (removed == 0) return false
        connection.removeRecalculationStands(tenantId, objectId)
        connection.prepareStatement("DELETE FROM ${table}_history WHERE tenant_id = ? AND id = ?").use {
            it.setString(1, tenantId.value)
            it.setObject(2, objectId)
            it.executeUpdate()
        }
        return true
    }

    override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID): List<ObjectInstance> =
        tx.jdbc(tenantId).prepareStatement(
            "SELECT * FROM ${table(typeId)}_history WHERE tenant_id = ? AND id = ? ORDER BY version",
        ).use {
            it.setString(1, tenantId.value)
            it.setObject(2, objectId)
            it.executeQuery().use { rows ->
                buildList { while (rows.next()) add(instance(typeId, rows, historical = true)) }
            }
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
    ): List<ObjectEntry> =
        tx.jdbc(tenantId).prepareStatement(
            "SELECT id, version FROM ${table(typeId)} WHERE tenant_id = ?" +
                (if (after == null) "" else " AND id > ?") + " ORDER BY id LIMIT ?",
        ).use {
            it.setString(1, tenantId.value)
            if (after != null) it.setObject(2, after)
            it.setInt(if (after == null) 2 else 3, limit)
            it.executeQuery().use { rows ->
                buildList { while (rows.next()) add(ObjectEntry(rows.getObject(1, UUID::class.java), rows.getLong(2))) }
            }
        }

    override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? {
        tx.jdbc(tenantId)
        unsupported("typeOf")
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
        tx.jdbc(tenantId)
        unsupported("pageByValue")
    }

    override fun removeForms(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        keyId: String,
        limit: Int,
    ): Int {
        tx.jdbc(tenantId)
        unsupported("removeForms")
    }

    override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
        tx.jdbc(tenantId)
        unsupported("recordDeletion")
    }

    override fun pendingDeletions(tx: Transaction, tenantId: TenantId, limit: Int): List<DeletionEntry> {
        tx.jdbc(tenantId)
        unsupported("pendingDeletions")
    }

    override fun confirmArchived(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
        tx.jdbc(tenantId)
        unsupported("confirmArchived")
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        tx.jdbc(tenantId)
        unsupported("eraseTenant")
    }

    private fun write(
        connection: Connection,
        insert: String,
        tenantId: TenantId,
        instance: ObjectInstance,
        attributes: List<String>,
    ) {
        unknown(instance, attributes)
        val names = listOf("tenant_id", "id", "schema_version", "version") + attributes
        connection.prepareStatement(
            "$insert (${names.joinToString(", ")}) VALUES (${names.joinToString(", ") { "?" }})",
        ).use {
            it.setString(1, tenantId.value)
            it.setObject(2, instance.id)
            it.setString(3, instance.schemaVersion)
            it.setLong(4, instance.version)
            attributes.forEachIndexed { index, column -> bind(it, index + 5, instance.properties[column]) }
            it.executeUpdate()
        }
    }

    private fun unknown(instance: ObjectInstance, attributes: List<String>) {
        val missing = instance.properties.keys - attributes.toSet()
        require(missing.isEmpty()) { "die Tabelle des Typs ${instance.typeId} führt nicht alle Attribute" }
    }

    private fun instance(typeId: String, rows: ResultSet, historical: Boolean = false): ObjectInstance {
        val meta = rows.metaData
        val properties = (1..meta.columnCount)
            .map { meta.getColumnName(it) to it }
            .filter { (name, _) -> name !in FRAMEWORK_COLUMNS && (!historical || name != "provenance") }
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

    private fun attributeColumns(connection: Connection, table: String): List<String> = columns.getOrPut(table) {
        connection.prepareStatement(
            "SELECT column_name FROM information_schema.columns WHERE table_schema = current_schema() AND table_name " +
                "= ? ORDER BY ordinal_position",
        ).use {
            it.setString(1, table)
            it.executeQuery().use { rows ->
                buildList { while (rows.next()) add(rows.getString(1)) }
            }
        }.filter { it !in FRAMEWORK_COLUMNS }
    }

    private fun table(typeId: String): String = identifier("obj_$typeId")

    private companion object {
        val FRAMEWORK_COLUMNS = setOf("tenant_id", "id", "schema_version", "version")
        val REFERENCED_STATES = setOf("23001", "23503")
    }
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
class PostgresRecordStore private constructor(
    private val installationTables: Set<String>,
    private val tenantTables: Set<String>?,
    private val erasure: RecordErasure?,
) : RecordStore {
    /** Speicher für die Mandantentabellen des Datenbankkatalogs, ohne Installationstabellen. */
    constructor() : this(emptySet(), null, null)

    private constructor(moduleTables: Map<String, SchemaTable>) : this(
        moduleTables.keys.filterTo(HashSet()) { it.startsWith(INSTALLATION_TABLE_PREFIX) },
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
    ): Record? {
        val connection = connectionFor(tx, tenantId, table)
        val columns = keyColumns(connection, table)
        checkKey(connection, table, columns, key)
        RecordLocks(connection, tenantId, table).acquire(key, lock)
        val where = columns.joinToString("") { " AND $it = ?" }
        val sql = "SELECT * FROM ${identifier(table)} ${wherePrefix(tenantId)}$where"
        return connection.prepareStatement(sql).use {
            bindAll(it, 1, tenantId, key)
            it.executeQuery().use { rows -> if (rows.next()) record(connection, table, rows) else null }
        }
    }

    private fun connectionFor(tx: Transaction, tenantId: TenantId?, table: String): Connection {
        if (table.startsWith(INSTALLATION_TABLE_PREFIX) != (tenantId == null)) throw ScopeViolation()
        if (tenantId == null && table !in installationTables) throw ScopeViolation()
        require(tenantId == null || tenantTables?.contains(table) != false) { "Tabelle ist nicht deklariert: $table" }
        return tx.jdbc(tenantId)
    }

    private fun wherePrefix(tenantId: TenantId?): String =
        if (tenantId == null) "WHERE TRUE" else "WHERE tenant_id = ?"

    private fun tenantColumns(tenantId: TenantId?) = if (tenantId == null) emptyList() else listOf("tenant_id")

    private fun bindTenant(statement: PreparedStatement, first: Int, tenantId: TenantId?): Int {
        if (tenantId == null) return first
        statement.setString(first, tenantId.value)
        return first + 1
    }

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

    private fun checkKey(connection: Connection, table: String, names: List<String>, key: List<RecordValue>) {
        require(key.size == names.size) { "Schlüssel passt nicht zur Tabelle" }
        val fields = columnTypes(connection, table)
        names.zip(key).forEach { (name, value) -> fields.getValue(name).check(value) }
    }

    private fun checkFields(connection: Connection, table: String, record: Record) {
        val fields = columnTypes(connection, table)
        record.fields.forEach { (name, value) ->
            recordColumn(name)
            requireNotNull(fields[name]) { "Spalte gehört nicht zur Tabelle" }.check(value)
        }
    }

    private fun columnTypes(connection: Connection, table: String): Map<String, RecordColumn> =
        columns.getOrPut(table) { RecordColumn.columns(connection, table) }

    override fun insert(tx: Transaction, tenantId: TenantId?, table: String, record: Record) {
        val connection = connectionFor(tx, tenantId, table)
        guarded(table, primaryKeyName(connection, table)) { insertRow(connection, tenantId, table, record, "") }
    }

    override fun insertIfAbsent(tx: Transaction, tenantId: TenantId?, table: String, record: Record): Boolean {
        val connection = connectionFor(tx, tenantId, table)
        val columns = (tenantColumns(tenantId) + keyColumns(connection, table)).joinToString(", ")
        val inserted = guarded(table, primaryKeyName(connection, table)) {
            insertRow(connection, tenantId, table, record, " ON CONFLICT ($columns) DO NOTHING")
        }
        return inserted == 1
    }

    private fun insertRow(
        connection: Connection,
        tenantId: TenantId?,
        table: String,
        record: Record,
        tail: String,
    ): Int {
        checkFields(connection, table, record)
        val keys = keyColumns(connection, table)
        val key = keys.mapNotNull(record.fields::get)
        if (key.size == keys.size) RecordLocks(connection, tenantId, table).acquire(key, LockMode.EXCLUSIVE)
        val names = tenantColumns(tenantId) + record.fields.keys.map(::recordColumn)
        return connection.prepareStatement(
            "INSERT INTO ${identifier(table)} (${names.joinToString(", ")}) VALUES " +
                "(${names.joinToString(", ") { "?" }})$tail",
        ).use {
            val first = bindTenant(it, 1, tenantId)
            record.fields.values.forEachIndexed { index, value -> it.bindRecord(first + index, value) }
            it.executeUpdate()
        }
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<RecordValue>,
        expected: Record,
        changes: Record,
    ): Boolean {
        val connection = connectionFor(tx, tenantId, table)
        val columns = keyColumns(connection, table)
        checkKey(connection, table, columns, key)
        checkFields(connection, table, expected)
        checkFields(connection, table, changes)
        require(changes.fields.isNotEmpty() && changes.fields.keys.none { it in columns }) { "Änderung am Schlüssel" }
        RecordLocks(connection, tenantId, table).acquire(key, LockMode.EXCLUSIVE)
        val assignments = changes.fields.keys.joinToString(", ") { "${recordColumn(it)} = ?" }
        val sql = "UPDATE ${identifier(table)} SET $assignments ${wherePrefix(tenantId)}" +
            conditions(columns, expected).joinToString("") { " AND $it" }
        return guarded(table, primaryKeyName(connection, table)) {
            connection.prepareStatement(sql).use {
                var index = 1
                changes.fields.values.forEach { value -> it.bindRecord(index++, value) }
                index = bindTenant(it, index, tenantId)
                key.forEach { value -> it.bindRecord(index++, value) }
                expected.fields.values.filterNotNull().forEach { value -> it.bindRecord(index++, value) }
                it.executeUpdate() == 1
            }
        }
    }

    override fun delete(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<RecordValue>,
        expected: Record,
    ): Boolean {
        val connection = connectionFor(tx, tenantId, table)
        val columns = keyColumns(connection, table)
        checkKey(connection, table, columns, key)
        checkFields(connection, table, expected)
        RecordLocks(connection, tenantId, table).acquire(key, LockMode.EXCLUSIVE)
        val sql = "DELETE FROM ${identifier(table)} ${wherePrefix(tenantId)}" +
            conditions(columns, expected).joinToString("") { " AND $it" }
        return guarded(table, primaryKeyName(connection, table)) {
            connection.prepareStatement(sql).use {
                var index = 1
                index = bindTenant(it, index, tenantId)
                key.forEach { value -> it.bindRecord(index++, value) }
                expected.fields.values.filterNotNull().forEach { value -> it.bindRecord(index++, value) }
                it.executeUpdate() == 1
            }
        }
    }

    /** Die Bedingungen auf den Schlüssel und auf jede Spalte von `expected`; ein fehlender Wert gleicht `NULL`. */
    private fun conditions(keyColumns: List<String>, expected: Record): List<String> =
        keyColumns.map { "$it = ?" } + expected.fields.map { (column, value) ->
            if (value == null) "${recordColumn(column)} IS NULL" else "${recordColumn(column)} = ?"
        }

    override fun find(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): RecordPage {
        val connection = connectionFor(tx, tenantId, table)
        val columns = queryColumns(connection, table, query)
        val keys = keyColumns(connection, table)
        val order = (columns.drop(query.equals.size) + keys).distinct()
        val filter = filter(columns, query)
        val behind = query.after?.let { cursor ->
            checkCursor(connection, table, order, cursor)
            after(order, cursor, query.descending)
        }
        val direction = if (query.descending) "DESC NULLS FIRST" else "ASC NULLS LAST"
        // Ohne Spalte der Ordnung (Schlüssel allein aus tenant_id, ohne Index) gibt es höchstens einen Satz.
        val ordered = if (order.isEmpty()) "" else " ORDER BY ${order.joinToString(", ") { "$it $direction" }}"
        val sql = "SELECT * FROM ${identifier(table)} ${wherePrefix(tenantId)}${filter.sql}${behind?.sql.orEmpty()}" +
            "$ordered LIMIT ?"
        val records = RecordLocks(connection, tenantId, table).page(query.lock, keys) {
            connection.prepareStatement(sql).use {
                val next = bindAll(it, 1, tenantId, filter.values + behind?.values.orEmpty())
                it.setInt(next, query.limit)
                it.executeQuery().use { rows -> buildList { while (rows.next()) add(record(connection, table, rows)) } }
            }
        }
        val last = records.lastOrNull()?.takeIf { records.size == query.limit }
        val cursor = last?.let { RecordCursor(order.map { column -> it.fields[column] }) }
        val more = cursor != null && followedBy(connection, table, tenantId, filter, order, cursor, query.descending)
        return RecordPage(records, cursor.takeIf { more })
    }

    private fun bindAll(statement: PreparedStatement, first: Int, tenantId: TenantId?, values: List<RecordValue>): Int {
        var index = bindTenant(statement, first, tenantId)
        values.forEach { value -> statement.bindRecord(index++, value) }
        return index
    }

    /** Wahr, wenn hinter [cursor] ein Datensatz folgt; die Abfrage sperrt nichts. */
    private fun followedBy(
        connection: Connection,
        table: String,
        tenantId: TenantId?,
        filter: Condition,
        order: List<String>,
        cursor: RecordCursor,
        descending: Boolean,
    ): Boolean {
        val behind = after(order, cursor, descending)
        val sql = "SELECT 1 FROM ${identifier(table)} ${wherePrefix(tenantId)}${filter.sql}${behind.sql} LIMIT 1"
        return connection.prepareStatement(sql).use {
            bindAll(it, 1, tenantId, filter.values + behind.values)
            it.executeQuery().use { rows -> rows.next() }
        }
    }

    override fun count(tx: Transaction, tenantId: TenantId?, table: String, query: RecordQuery): Long {
        val connection = connectionFor(tx, tenantId, table)
        val filter = filter(queryColumns(connection, table, query), query)
        val sql = "SELECT count(*) FROM ${identifier(table)} ${wherePrefix(tenantId)}${filter.sql}"
        return connection.prepareStatement(sql).use {
            bindAll(it, 1, tenantId, filter.values)
            it.executeQuery().use { rows -> rows.next(); rows.getLong(1) }
        }
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val connection = tx.jdbc(tenantId)
        val declared = erasure
            ?: throw UnsupportedOperationException("RecordStore.eraseTenant: die deklarierten Tabellen sind unbekannt")
        return declared.erase(connection, tenantId, limit)
    }

    /** Ein Teil einer `WHERE`-Bedingung mit den Werten, die er bindet, in der Reihenfolge der Platzhalter. */
    private class Condition(val sql: String, val values: List<RecordValue>)

    /** Die Spalten des Index der Abfrage, ohne Angabe die des Primärschlüssels, ohne `tenant_id`. */
    private fun queryColumns(connection: Connection, table: String, query: RecordQuery): List<String> {
        val columns = query.index?.let { indexColumns(connection, table, it) } ?: keyColumns(connection, table)
        val bounded = query.equals.size + (if (query.from != null || query.to != null) 1 else 0)
        require(bounded <= columns.size) { "Abfrage nennt mehr Spalten als der Index" }
        val types = columnTypes(connection, table)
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
    private fun checkCursor(connection: Connection, table: String, order: List<String>, cursor: RecordCursor) {
        require(cursor.position.size == order.size) { "Cursor gehört zu einer anderen Abfrage" }
        val types = columnTypes(connection, table)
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
    private fun primaryKeyName(connection: Connection, table: String): String = primaryKeys.getOrPut(table) {
        connection.prepareStatement(
            "SELECT conname FROM pg_constraint WHERE conrelid = to_regclass(?) AND contype = 'p'",
        ).use {
            it.setString(1, identifier(table))
            it.executeQuery().use { rows -> if (rows.next()) rows.getString(1) else "" }
        }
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
        connection: Connection,
        table: String,
        index: String,
    ): List<String> = keys.getOrPut("$table/$index") {
        connection.prepareStatement(
            "SELECT a.attname FROM pg_index i JOIN pg_class c ON c.oid = i.indexrelid " +
                "JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = ANY(i.indkey) " +
                "WHERE i.indrelid = to_regclass(?) AND c.relname = ? ORDER BY array_position(i.indkey::int2[], " +
                "a.attnum)",
        ).use {
            it.setString(1, identifier(table))
            it.setString(2, identifier(index))
            it.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }.let { columns -> recordColumns(table, columns) }
    }

    private fun record(connection: Connection, table: String, rows: ResultSet): Record {
        val meta = rows.metaData
        val types = columnTypes(connection, table)
        return Record(
            (1..meta.columnCount)
                .filter { meta.getColumnName(it) != "tenant_id" }
                .associate { index ->
                    val name = meta.getColumnName(index)
                    name to types.getValue(name).read(rows, index)
                },
        )
    }

    /** Spalten des Primärschlüssels ohne `tenant_id`, in dessen Reihenfolge. */
    private fun keyColumns(connection: Connection, table: String): List<String> = keys.getOrPut(table) {
        connection.prepareStatement(
            "SELECT a.attname FROM pg_index i JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = " +
                "ANY(i.indkey) WHERE i.indrelid = to_regclass(?) AND i.indisprimary ORDER BY " +
                "array_position(i.indkey::int2[], a.attnum)",
        ).use {
            it.setString(1, identifier(table))
            it.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }.let { columns -> recordColumns(table, columns) }
    }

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
class PostgresRelationStore(snapshots: Collection<SchemaSnapshot>? = null) : RelationStore {
    private val relations: Map<String, RelationDefinition>? =
        snapshots?.flatMap { it.relationDefinitions }?.associateBy { it.relationId }?.toSortedMap()

    internal fun count(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, nodeId: UUID, end: RelationEnd,
    ): Long {
        val column = when (end) {
            RelationEnd.SOURCE -> "source_id"
            RelationEnd.TARGET -> "target_id"
        }
        val sql = "SELECT count(*) FROM ${table(relationTypeId)} WHERE tenant_id = ? AND $column = ?"
        return tx.jdbc(tenantId).prepareStatement(sql).use { statement ->
            statement.setString(1, tenantId.value)
            statement.setObject(2, nodeId)
            statement.executeQuery().use { rows ->
                check(rows.next())
                rows.getLong(1)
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
    ): RelationInstance? = tx.jdbc(tenantId).prepareStatement(
        "SELECT $COLUMNS FROM ${table(relationTypeId)} WHERE tenant_id = ? AND source_id = ? AND target_id = ? " +
            "ORDER BY relation_id LIMIT 1",
    ).use {
        it.setString(1, tenantId.value)
        it.setObject(2, sourceId)
        it.setObject(3, targetId)
        it.executeQuery().use { rows -> relations(rows, tenantId, relationTypeId).firstOrNull() }
    }

    override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance) {
        val connection = tx.jdbc(tenantId)
        if (relation.tenantId != tenantId) throw ScopeViolation()
        val relationTable = table(relation.relationTypeId)
        val maxOne = maxOneIndexes(connection, relation.relationTypeId, relationTable)
        try {
            connection.prepareStatement(
                "INSERT INTO $relationTable (tenant_id, relation_id, source_id, target_id, " +
                    "version) VALUES (?, ?, ?, ?, ?)",
            ).use {
                it.setString(1, tenantId.value)
                it.setObject(2, relation.relationId)
                it.setObject(3, relation.sourceId)
                it.setObject(4, relation.targetId)
                it.setLong(5, relation.version)
                it.executeUpdate()
            }
        } catch (failure: SQLException) {
            if (isInvalidRelation(failure, maxOne)) {
                throw StoreViolation(StoreViolationCode.RELATION_INVALID, relationTypeId = relation.relationTypeId)
            }
            if (relations != null && failure.sqlState == UNIQUE_VIOLATION) {
                throw StoreViolation(StoreViolationCode.UNIQUENESS_VIOLATED, relationTypeId = relation.relationTypeId)
            }
            throw failure
        }
    }

    private fun maxOneIndexes(connection: Connection, relationId: String, table: String): Set<String> {
        val definition = relations?.getValue(relationId) ?: return uniqueSourceIndexes(connection, table)
        return if (definition.max == 1) setOf(RegisteredTableNames.index(table, "source_id", true)) else emptySet()
    }

    /**
     * Die Namen der eindeutigen Indizes auf genau `[tenant_id, source_id]`, gelesen vor dem Schreiben: Nach einem
     * Fehler lässt die Transaktion keine Abfrage mehr zu.
     */
    private fun uniqueSourceIndexes(connection: Connection, table: String): Set<String> =
        connection.prepareStatement(
            "SELECT c.relname FROM pg_index i JOIN pg_class c ON c.oid = i.indexrelid WHERE i.indrelid = " +
                "to_regclass(?) AND i.indisunique AND NOT i.indisprimary AND i.indnatts = 2 AND " +
                "(SELECT array_agg(a.attname::text ORDER BY k.position) FROM unnest(i.indkey::int2[]) WITH " +
                "ORDINALITY AS k(attnum, position) JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = " +
                "k.attnum) = ARRAY['tenant_id', 'source_id']",
        ).use {
            it.setString(1, table)
            it.executeQuery().use { rows -> buildSet { while (rows.next()) add(rows.getString(1)) } }
        }

    private fun isInvalidRelation(failure: SQLException, maxOne: Set<String>): Boolean =
        failure.sqlState in FOREIGN_KEY_VIOLATIONS ||
            (failure.sqlState == UNIQUE_VIOLATION && failure.serverField("getConstraint") in maxOne)

    override fun delete(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        relationId: UUID,
        expectedVersion: Long,
    ): Boolean =
        tx.jdbc(tenantId).prepareStatement(
            "DELETE FROM ${table(relationTypeId)} WHERE tenant_id = ? AND relation_id = ? AND version = ?",
        ).use {
            it.setString(1, tenantId.value)
            it.setObject(2, relationId)
            it.setLong(3, expectedVersion)
            it.executeUpdate() == 1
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
        val connection = tx.jdbc(tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val tables = relations?.keys?.map(::table) ?: legacyTables(connection)
        var removed = 0
        for (table in tables) {
            if (removed >= limit) break
            val sql = """
                WITH batch AS MATERIALIZED (
                    SELECT tenant_id, relation_id FROM $table WHERE tenant_id = ?
                    ORDER BY relation_id LIMIT ? FOR UPDATE
                ) DELETE FROM $table WHERE (tenant_id, relation_id) IN (SELECT tenant_id, relation_id FROM batch)
            """.trimIndent()
            removed += connection.prepareStatement(sql).use {
                it.setString(1, tenantId.value)
                it.setInt(2, limit - removed)
                it.executeUpdate()
            }
        }
        return removed
    }

    private fun legacyTables(connection: Connection): List<String> = connection.prepareStatement(
        "SELECT table_name FROM information_schema.tables WHERE table_schema = current_schema() AND " +
            "table_name LIKE 'rel\\_%' ORDER BY table_name",
    ).use { it.executeQuery().use { rows -> buildList { while (rows.next()) add(identifier(rows.getString(1))) } } }

    /** Relationen mit `column` gleich [value], aufsteigend nach `relation_id`; für `relation_id` höchstens eine. */
    private fun select(
        tx: Transaction,
        tenantId: TenantId,
        relationTypeId: String,
        column: String,
        value: UUID,
        after: UUID?,
        limit: Int,
    ): List<RelationInstance> = tx.jdbc(tenantId).prepareStatement(
        "SELECT $COLUMNS FROM ${table(relationTypeId)} WHERE tenant_id = ? AND $column = ?" +
            (if (after == null) "" else " AND relation_id > ?") + " ORDER BY relation_id LIMIT ?",
    ).use {
        it.setString(1, tenantId.value)
        it.setObject(2, value)
        if (after != null) it.setObject(3, after)
        it.setInt(if (after == null) 3 else 4, limit)
        it.executeQuery().use { rows -> relations(rows, tenantId, relationTypeId) }
    }

    private fun relations(rows: ResultSet, tenantId: TenantId, relationTypeId: String) = buildList {
        while (rows.next()) {
            add(
                RelationInstance(
                    tenantId,
                    rows.getObject(1, UUID::class.java),
                    relationTypeId,
                    rows.getObject(2, UUID::class.java),
                    rows.getObject(3, UUID::class.java),
                    rows.getLong(4),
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
        val FOREIGN_KEY_VIOLATIONS = setOf("23001", "23503")
        const val UNIQUE_VIOLATION = "23505"
    }
}

internal fun bind(statement: PreparedStatement, index: Int, value: ObjectValue?) {
    when (value) {
        null -> statement.setNull(index, Types.NULL)
        is TypedValue.Text -> statement.setString(index, value.value)
        is TypedValue.Bool -> statement.setBoolean(index, value.value)
        is TypedValue.Integer -> statement.setLong(index, value.value)
        else -> throw IllegalArgumentException(
            "${value::class.simpleName} hat in den Spalten dieses Wegs keine Speicherform",
        )
    }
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
