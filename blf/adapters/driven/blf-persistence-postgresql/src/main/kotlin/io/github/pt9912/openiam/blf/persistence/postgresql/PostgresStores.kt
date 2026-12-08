package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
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
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Timestamp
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
class PostgresObjectStore : ObjectStore {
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
            it.executeQuery().use { rows -> buildList { while (rows.next()) add(instance(typeId, rows)) } }
        }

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
        values: List<TypedValue>,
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

    private fun instance(typeId: String, rows: ResultSet): ObjectInstance {
        val meta = rows.metaData
        val properties = (1..meta.columnCount)
            .map { meta.getColumnName(it) to it }
            .filter { (name, _) -> name !in FRAMEWORK_COLUMNS }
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
 * Outbox in `blf_outbox` (SPEC-441 Nr. 5); der Speicher ändert den Inhalt einer Zeile nie. `trace` nennt `eventId`,
 * `occurredAt`, `causes` und `messageDigest` einer Zeile, ohne `causes` bei einem Text, der kein gültiges `CauseSet`
 * ergibt; `eraseTenant` entfernt höchstens `limit` Zeilen des Mandanten.
 *
 * Grenze: `unsent`, `unhandled`, `markHandled`, `markSent` und `purgeSent` sind nicht umgesetzt und enden mit
 * [UnsupportedOperationException] nach der Prüfung des Geltungsraums: Das Schema des Durchstichs führt weder
 * `handled_at` noch `sent_at` noch `trace_context`, und `body` ist `NOT NULL`, sodass der Versand den Inhalt nicht
 * entfernen kann. `append` schreibt `traceContext` und `handledAt` nicht, `trace` nennt kein `sentAt`. Auflösung:
 * Träger ist die Zeile `wave-003-persistenz` der Roadmap.
 */
class PostgresOutboxStore : OutboxStore {
    private fun unsupported(tx: Transaction, tenantId: TenantId, operation: String): Nothing {
        tx.jdbc(tenantId)
        throw UnsupportedOperationException("$operation: nicht umgesetzt im Adapter des Durchstichs")
    }

    override fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
        tx.jdbc(tenantId).prepareStatement(
            "INSERT INTO blf_outbox (tenant_id, event_id, aggregate_id, occurred_at, type, message_key, headers, " +
                "body, message_digest, causes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
        ).use {
            it.setString(1, tenantId.value)
            it.setObject(2, entry.eventId)
            it.setObject(3, entry.aggregateId)
            it.setTimestamp(4, Timestamp.from(entry.occurredAt))
            it.setString(5, entry.type)
            it.setString(6, entry.key)
            it.setString(7, entry.headers.toSortedMap().entries.joinToString("\n") { (k, v) -> "$k=$v" })
            it.setBytes(8, entry.body)
            it.setString(9, entry.messageDigest)
            it.setString(10, CauseSetCodec.write(entry.causes))
            it.executeUpdate()
        }
    }

    override fun unsent(tx: Transaction, tenantId: TenantId, after: OutboxPosition?, limit: Int): List<OutboxEntry> =
        unsupported(tx, tenantId, "unsent")

    override fun unhandled(tx: Transaction, tenantId: TenantId, limit: Int): List<OutboxEntry> =
        unsupported(tx, tenantId, "unhandled")

    override fun markHandled(tx: Transaction, tenantId: TenantId, eventId: UUID, handledAt: Instant): Boolean =
        unsupported(tx, tenantId, "markHandled")

    override fun markSent(tx: Transaction, tenantId: TenantId, eventId: UUID, sentAt: Instant): Boolean =
        unsupported(tx, tenantId, "markSent")

    override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID): OutboxTrace? =
        tx.jdbc(tenantId).prepareStatement(
            "SELECT occurred_at, causes, message_digest FROM blf_outbox WHERE tenant_id = ? AND event_id = ?",
        ).use {
            it.setString(1, tenantId.value)
            it.setObject(2, eventId)
            it.executeQuery().use { rows ->
                if (!rows.next()) null
                else OutboxTrace(
                    eventId, rows.getTimestamp(1).toInstant(), validCauses(rows.getString(2)), null, rows.getString(3),
                )
            }
        }

    override fun purgeSent(tx: Transaction, tenantId: TenantId, sentUntil: Instant, limit: Int): Int =
        unsupported(tx, tenantId, "purgeSent")

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        tx.jdbc(tenantId).prepareStatement(
            "DELETE FROM blf_outbox WHERE ctid IN (SELECT ctid FROM blf_outbox WHERE tenant_id = ? LIMIT ?)",
        ).use {
            it.setString(1, tenantId.value)
            it.setInt(2, limit)
            it.executeUpdate()
        }

    private fun validCauses(text: String): CauseSet? = try {
        CauseSetCodec.read(text)
    } catch (_: BlfException) {
        null
    }
}

/**
 * Kette des Audits in `blf_audit` mit Kopf in `blf_audit_head` (SPEC-441 Nr. 7): `append` sperrt den Kopf des Mandanten
 * bis zum Ende der Transaktion; die Reihenfolge der Kette ist die der Commits. Den Hash bildet allein `seal`.
 * `governance` und `drift` stehen als kanonisches JSON ([AuditJson]) in ihren Spalten, ohne Felder ohne Wert; jedes
 * Feld mit Wert, auch ein geschachteltes, kommt unverändert zurück, ein leeres optionales Objekt und eine leere
 * optionale Liste fehlen (SPEC-123 a) (2), SPEC-441 Nr. 7). `occurred_at` trägt den Zeitpunkt in der Form, die in den
 * Hash eingeht (SPEC-268, Millisekunden).
 */
class PostgresAuditLog : AuditLog {
    override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord {
        val tenantId =
            (scope as? TransactionScope.Tenant ?: error("das Audit der Installation führt dieser Weg nicht")).tenantId
        val connection = tx.jdbc(tenantId)
        ensureHead(connection, tenantId)
        val (sequence, head) = lockHead(connection, tenantId)
        val record = seal(head)
        check(record.event.draft.tenantId == tenantId) { "Ereignis eines anderen Mandanten" }
        insert(connection, tenantId, sequence + 1, record)
        advanceHead(connection, tenantId, sequence + 1, record.event)
        return record
    }

    private fun ensureHead(connection: Connection, tenantId: TenantId) {
        connection.prepareStatement(
            "INSERT INTO blf_audit_head (tenant_id, sequence) VALUES (?, 0) ON CONFLICT (tenant_id) DO NOTHING",
        ).use {
            it.setString(1, tenantId.value)
            it.executeUpdate()
        }
    }

    private fun lockHead(connection: Connection, tenantId: TenantId): Pair<Long, AuditHead> =
        connection.prepareStatement(
            "SELECT sequence, audit_id, event_hash FROM blf_audit_head WHERE tenant_id = ? FOR UPDATE",
        ).use {
            it.setString(1, tenantId.value)
            it.executeQuery().use { rows ->
                check(rows.next()) { "Kettenkopf fehlt" }
                rows.getLong(1) to AuditHead(rows.getObject(2, UUID::class.java), rows.getString(3))
            }
        }

    private fun insert(connection: Connection, tenantId: TenantId, sequence: Long, record: AuditRecord) {
        val event = record.event
        connection.prepareStatement(
            "INSERT INTO blf_audit (tenant_id, sequence, audit_id, actor_issuer, actor_principal_id, action, " +
                "object_kind, object_type_id, object_id, object_version, occurred_at, correlation_id, outcome, " +
                "reason_code, previous_hash, event_hash, appended_at, rule_package_id, rule_package_version, " +
                "governance, drift) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
        ).use {
            val draft = event.draft
            it.setString(1, tenantId.value)
            it.setLong(2, sequence)
            it.setObject(3, draft.auditId)
            it.setString(4, draft.actor.issuer)
            it.setString(5, draft.actor.principalId)
            it.setString(6, draft.action)
            it.setString(7, draft.objectRef.kind)
            it.setString(8, draft.objectRef.typeId)
            it.setString(9, draft.objectRef.id)
            draft.objectRef.version?.let { version -> it.setLong(10, version) } ?: it.setNull(10, Types.BIGINT)
            it.setString(11, AuditJson.timestamp(draft.occurredAt))
            it.setString(12, draft.correlationId)
            it.setString(13, draft.outcome)
            it.setString(14, draft.reasonCode)
            it.setString(15, event.previousHash)
            it.setString(16, event.eventHash)
            it.setTimestamp(17, Timestamp.from(record.appendedAt))
            it.setString(18, draft.rulePackageId)
            it.setString(19, draft.rulePackageVersion)
            it.setString(20, AuditJson.governanceText(draft.governance))
            it.setString(21, AuditJson.driftText(draft.drift))
            it.executeUpdate()
        }
    }

    private fun advanceHead(connection: Connection, tenantId: TenantId, sequence: Long, event: AuditEvent) {
        connection.prepareStatement(
            "UPDATE blf_audit_head SET sequence = ?, audit_id = ?, event_hash = ? WHERE tenant_id = ?",
        ).use {
            it.setLong(1, sequence)
            it.setObject(2, event.draft.auditId)
            it.setString(3, event.eventHash)
            it.setString(4, tenantId.value)
            it.executeUpdate()
        }
    }
}

/**
 * Datensätze der Module in ihren Tabellen (SPEC-446 Nr. 3); Spalten nennt der Datensatz. Der Speicher liest
 * Primärschlüssel und Indizes aus dem Datenbankkatalog. Bei Mandantentabellen bindet jede Abfrage `tenant_id`
 * (SPEC-300 Nr. 5). Schlüssel und Indexvergleiche der Aufrufer beziehen sich auf die fachlichen Spalten.
 * Ein Schreiben, das Primärschlüssel, einen eindeutigen
 * Index, einen Fremdschlüssel oder `required` verletzt (SQLSTATE 23505, 23503, 23502), ist eine [RecordViolation]; für
 * `check` (23514) bildet der Speicher sie ebenso, kein Test fährt sie. `insertIfAbsent` liefert bei belegtem
 * Primärschlüssel `false`. Ein `insert` mit belegtem
 * Primärschlüssel ist `CONFLICT` (die `UnitOfWork` klassifiziert SQLSTATE 23505), keine [RecordViolation] mit
 * `primary_key`: Der Speicher unterscheidet das gleichzeitige Anlegen desselben Schlüssels, das SPEC-441 Nr. 2 d) als
 * `CONFLICT` führt, nicht von einem zweiten `insert` desselben Schlüssels in einer Transaktion. `find` ordnet mit
 * `NULLS LAST` aufsteigend und mit `NULLS FIRST` absteigend; `next` steht, wenn nach dem letzten Datensatz der Seite
 * ein weiterer folgt.
 *
 * Der Installationspfad nimmt allein Tabellen der gebundenen Modulressourcen an. Der Mandantenpfad liest Tabellen
 * und Schlüssel aus dem Datenbankkatalog. `eraseTenant` wirft nach der Prüfung des Geltungsraums
 * `UnsupportedOperationException`.
 * `get` mit Sperre auf einen Schlüssel ohne Datensatz sperrt in PostgreSQL nichts (`SELECT … FOR
 * UPDATE` trifft keine Zeile), das Port-KDoc von `get` sagt es zu; Constraint und Spalte einer Verletzung liest er aus
 * den Feldern der Servermeldung des Treibers (per Reflexion), kein Test fährt einen Server mit anderer Sprache; fehlt
 * der Name des Constraints, geht die `SQLException` weiter (SQLSTATE 23505 ist dann `CONFLICT`, die übrigen bleiben
 * roh); Werte außer `TEXT`, `BIGINTEGER` und `BOOLEAN` führt `TypedValue` nicht; nach einer [RecordViolation]
 * verweigert PostgreSQL jede weitere Abfrage der Transaktion, der Speicher fügt dem nichts hinzu.
 */
class PostgresRecordStore private constructor(private val installationTables: Set<String>) : RecordStore {
    /** Speicher für die vorhandenen Mandantentabellen. */
    constructor() : this(emptySet())

    /** Die Schemaressourcen der gebundenen Module geben die operablen Installationstabellen vor. */
    constructor(classLoader: ClassLoader, resourceArtifacts: Collection<String>) :
        this(PostgresSchema.installationModuleTables(classLoader, resourceArtifacts))

    private val keys = ConcurrentHashMap<String, List<String>>()
    private val primaryKeys = ConcurrentHashMap<String, String>()

    override fun get(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<TypedValue>,
        lock: LockMode,
    ): Record? {
        val connection = connectionFor(tx, tenantId, table)
        val columns = keyColumns(connection, table)
        require(key.size == columns.size) { "Schlüssel passt nicht zur Tabelle" }
        val where = columns.joinToString("") { " AND $it = ?" }
        val sql = "SELECT * FROM ${identifier(table)} ${wherePrefix(tenantId)}$where${lockSuffix(lock)}"
        return connection.prepareStatement(sql).use {
            bindAll(it, 1, tenantId, key)
            it.executeQuery().use { rows -> if (rows.next()) record(rows) else null }
        }
    }

    private fun connectionFor(tx: Transaction, tenantId: TenantId?, table: String): Connection {
        if (table.startsWith(INSTALLATION_TABLE_PREFIX) != (tenantId == null)) throw ScopeViolation()
        if (tenantId == null && table !in installationTables) throw ScopeViolation()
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

    private fun lockSuffix(lock: LockMode) = when (lock) {
        LockMode.NONE -> ""
        LockMode.SHARED -> " FOR SHARE"
        LockMode.EXCLUSIVE -> " FOR UPDATE"
    }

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
        val names = tenantColumns(tenantId) + record.fields.keys.map(::recordColumn)
        return connection.prepareStatement(
            "INSERT INTO ${identifier(table)} (${names.joinToString(", ")}) VALUES " +
                "(${names.joinToString(", ") { "?" }})$tail",
        ).use {
            val first = bindTenant(it, 1, tenantId)
            record.fields.values.forEachIndexed { index, value -> bind(it, first + index, value) }
            it.executeUpdate()
        }
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<TypedValue>,
        expected: Record,
        changes: Record,
    ): Boolean {
        val connection = connectionFor(tx, tenantId, table)
        val columns = keyColumns(connection, table)
        require(key.size == columns.size) { "Schlüssel passt nicht zur Tabelle" }
        require(changes.fields.isNotEmpty() && changes.fields.keys.none { it in columns }) { "Änderung am Schlüssel" }
        val assignments = changes.fields.keys.joinToString(", ") { "${recordColumn(it)} = ?" }
        val sql = "UPDATE ${identifier(table)} SET $assignments ${wherePrefix(tenantId)}" +
            conditions(columns, expected).joinToString("") { " AND $it" }
        return guarded(table, primaryKeyName(connection, table)) {
            connection.prepareStatement(sql).use {
                var index = 1
                changes.fields.values.forEach { value -> bind(it, index++, value) }
                index = bindTenant(it, index, tenantId)
                key.forEach { value -> bind(it, index++, value) }
                expected.fields.values.filterNotNull().forEach { value -> bind(it, index++, value) }
                it.executeUpdate() == 1
            }
        }
    }

    override fun delete(
        tx: Transaction,
        tenantId: TenantId?,
        table: String,
        key: List<TypedValue>,
        expected: Record,
    ): Boolean {
        val connection = connectionFor(tx, tenantId, table)
        val columns = keyColumns(connection, table)
        require(key.size == columns.size) { "Schlüssel passt nicht zur Tabelle" }
        val sql = "DELETE FROM ${identifier(table)} ${wherePrefix(tenantId)}" +
            conditions(columns, expected).joinToString("") { " AND $it" }
        return guarded(table, primaryKeyName(connection, table)) {
            connection.prepareStatement(sql).use {
                var index = 1
                index = bindTenant(it, index, tenantId)
                key.forEach { value -> bind(it, index++, value) }
                expected.fields.values.filterNotNull().forEach { value -> bind(it, index++, value) }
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
        val order = (columns.drop(query.equals.size) + keyColumns(connection, table)).distinct()
        val filter = filter(columns, query)
        val behind = query.after?.let { cursor -> after(order, cursor, query.descending) }
        val direction = if (query.descending) "DESC NULLS FIRST" else "ASC NULLS LAST"
        val sql = "SELECT * FROM ${identifier(table)} ${wherePrefix(tenantId)}${filter.sql}${behind?.sql.orEmpty()} " +
            "ORDER BY ${order.joinToString(", ") { "$it $direction" }} LIMIT ?${lockSuffix(query.lock)}"
        val records = connection.prepareStatement(sql).use {
            val next = bindAll(it, 1, tenantId, filter.values + behind?.values.orEmpty())
            it.setInt(next, query.limit)
            it.executeQuery().use { rows -> buildList { while (rows.next()) add(record(rows)) } }
        }
        val last = records.lastOrNull()?.takeIf { records.size == query.limit }
        val cursor = last?.let { RecordCursor(order.map { column -> it.fields[column] }) }
        val more = cursor != null && followedBy(connection, table, tenantId, filter, order, cursor, query.descending)
        return RecordPage(records, cursor.takeIf { more })
    }

    private fun bindAll(statement: PreparedStatement, first: Int, tenantId: TenantId?, values: List<TypedValue>): Int {
        var index = bindTenant(statement, first, tenantId)
        values.forEach { value -> bind(statement, index++, value) }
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
        tx.jdbc(tenantId)
        throw UnsupportedOperationException("RecordStore.eraseTenant: die deklarierten Tabellen sind unbekannt")
    }

    /** Ein Teil einer `WHERE`-Bedingung mit den Werten, die er bindet, in der Reihenfolge der Platzhalter. */
    private class Condition(val sql: String, val values: List<TypedValue>)

    /** Die Spalten des Index der Abfrage, ohne Angabe die des Primärschlüssels, ohne `tenant_id`. */
    private fun queryColumns(connection: Connection, table: String, query: RecordQuery): List<String> {
        val columns = query.index?.let { indexColumns(connection, table, it) } ?: keyColumns(connection, table)
        val bounded = query.equals.size + (if (query.from != null || query.to != null) 1 else 0)
        require(bounded <= columns.size) { "Abfrage nennt mehr Spalten als der Index" }
        return columns
    }

    /** `equals` auf die ersten Spalten, `from` und `to` auf die nächste; ein fehlender Wert liegt außerhalb. */
    private fun filter(columns: List<String>, query: RecordQuery): Condition {
        val parts = ArrayList<String>()
        val values = ArrayList<TypedValue>()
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
    private fun after(order: List<String>, cursor: RecordCursor, descending: Boolean): Condition {
        require(cursor.position.size == order.size) { "Cursor gehört zu einer anderen Abfrage" }
        val values = ArrayList<TypedValue>()
        val alternatives = order.indices.mapNotNull { index ->
            val equal = (0 until index).map { earlier ->
                val value = cursor.position[earlier]
                if (value == null) "${order[earlier]} IS NULL" else "${order[earlier]} = ?".also { values += value }
            }
            val value = cursor.position[index]
            val next = if (value == null) {
                if (descending) "${order[index]} IS NOT NULL" else return@mapNotNull null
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
            UNIQUE_VIOLATION_STATE -> serverField(failure, "getConstraint")?.takeUnless { it == primaryKey }
            FOREIGN_KEY_VIOLATION_STATE, CHECK_VIOLATION_STATE -> serverField(failure, "getConstraint")
            NOT_NULL_VIOLATION_STATE -> serverField(failure, "getColumn")
            else -> null
        }
        return constraint?.let { RecordViolation(table, it) }
    }

    private fun serverField(failure: SQLException, getter: String): String? = runCatching {
        val message = failure.javaClass.getMethod("getServerErrorMessage").invoke(failure)
        message?.javaClass?.getMethod(getter)?.invoke(message) as String?
    }.getOrNull()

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

    private fun record(rows: ResultSet): Record {
        val meta = rows.metaData
        return Record(
            (1..meta.columnCount)
                .filter { meta.getColumnName(it) != "tenant_id" }
                .associate { meta.getColumnName(it) to read(rows, it, meta.getColumnType(it)) },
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
class PostgresRelationStore : RelationStore {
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
        val maxOne = uniqueSourceIndexes(connection, table(relation.relationTypeId))
        try {
            connection.prepareStatement(
                "INSERT INTO ${table(relation.relationTypeId)} (tenant_id, relation_id, source_id, target_id, " +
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
            throw failure
        }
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

    /**
     * Der Name des verletzten Index steht in Anführungszeichen in der Meldung des Servers, in jeder Sprache; der
     * Treiber liegt allein zur Laufzeit im Klassenpfad.
     */
    private fun isInvalidRelation(failure: SQLException, maxOne: Set<String>): Boolean =
        failure.sqlState == FOREIGN_KEY_VIOLATION ||
            (failure.sqlState == UNIQUE_VIOLATION && maxOne.any { "\"$it\"" in failure.message.orEmpty() })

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

    /**
     * Entfernt höchstens [limit] Relationen des Mandanten aus allen Tabellen `rel_*` und nennt ihre Zahl. Die Tabellen
     * nennt der Katalog der Datenbank.
     */
    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val connection = tx.jdbc(tenantId)
        val tables = connection.prepareStatement(
            "SELECT table_name FROM information_schema.tables WHERE table_schema = current_schema() AND " +
                "table_name LIKE 'rel\\_%' ORDER BY table_name",
        ).use { it.executeQuery().use { rows -> buildList { while (rows.next()) add(identifier(rows.getString(1))) } } }
        var removed = 0
        for (table in tables) {
            if (removed >= limit) break
            removed += connection.prepareStatement(
                "DELETE FROM $table WHERE ctid IN (SELECT ctid FROM $table WHERE tenant_id = ? LIMIT ?)",
            ).use {
                it.setString(1, tenantId.value)
                it.setInt(2, limit - removed)
                it.executeUpdate()
            }
        }
        return removed
    }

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

    private fun table(relationTypeId: String): String = identifier("rel_$relationTypeId")

    private companion object {
        const val COLUMNS = "relation_id, source_id, target_id, version"
        const val FOREIGN_KEY_VIOLATION = "23503"
        const val UNIQUE_VIOLATION = "23505"
    }
}

internal fun bind(statement: PreparedStatement, index: Int, value: TypedValue?) {
    when (value) {
        null -> statement.setNull(index, Types.NULL)
        is TypedValue.Text -> statement.setString(index, value.value)
        is TypedValue.Bool -> statement.setBoolean(index, value.value)
        is TypedValue.Integer -> statement.setLong(index, value.value)
        is UndeterminedValue, is PseudonymizedValue -> throw IllegalArgumentException(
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
