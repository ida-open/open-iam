package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CommandStore
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

/**
 * Aufzeichnungen der commandId nach SPEC-441 Nr. 8. Die Advisory-Sperre gehört dem vollständigen Schlüssel
 * und bleibt bis zum Transaktionsende auch ohne Zeile bestehen. Erst nach Sperrerwerb liest dieselbe
 * Transaktion die Aufzeichnung im Stand nach dem vorigen Commit. Die Zeile selbst wird erst beim Schreiben gesperrt,
 * damit der Digest-Entzug unter der Objektzeilensperre mit einem wartenden Wertbefehl vereinbar ist (SPEC-386 Nr. 6).
 */
class PostgresCommandStore internal constructor(
    private val openSql: (Transaction, TenantId) -> RecordSql = { tx, tenantId -> JdbcRecordSql(tx.jdbc(tenantId)) },
    private val openBatch: (Transaction, TenantId) -> CommandBatch,
) : CommandStore {
    constructor() : this(openBatch = { tx, tenantId -> JdbcCommandBatch(tx.jdbc(tenantId)) })

    override fun lock(tx: Transaction, tenantId: TenantId, key: CommandKey): CommandRecord? {
        checkTenant(tenantId, key)
        val database = openSql(tx, tenantId)
        val caller = encodeCaller(key.caller)
        val parameters = commandKey(key, caller)
        acquire(database, parameters)
        return database.query(
            "SELECT created_at, $COMMAND_SUBMICRO_OR_ZERO AS created_at_submicro, " +
                "digest, mac_key_id, questions, result, subjects FROM blf_command " +
                "WHERE tenant_id = ? AND caller = ? AND operation = ? AND command_id = ?",
            parameters,
        ) { rows -> if (rows.next()) record(rows, key) else null }
    }

    override fun put(tx: Transaction, tenantId: TenantId, record: CommandRecord) {
        checkTenant(tenantId, record.key)
        val database = openSql(tx, tenantId)
        val caller = encodeCaller(record.key.caller)
        val parameters = commandKey(record.key, caller)
        acquire(database, parameters)
        val timestamp = record.createdAt.postgresTimestamp()
        tx.conflictOnDuplicate {
            database.update(
                "INSERT INTO blf_command (tenant_id, caller, operation, command_id, created_at, created_at_submicro, " +
                    "digest, mac_key_id, questions, result, subjects) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS json), ?, CAST(? AS json)) " +
                    "ON CONFLICT (tenant_id, caller, operation, command_id) DO UPDATE SET " +
                    "created_at = EXCLUDED.created_at, created_at_submicro = EXCLUDED.created_at_submicro, " +
                    "digest = EXCLUDED.digest, mac_key_id = EXCLUDED.mac_key_id, " +
                    "questions = EXCLUDED.questions, result = EXCLUDED.result, subjects = EXCLUDED.subjects",
                parameters + listOf(
                    timestamp.utcMicros, timestamp.submicroNanos, record.digest, record.macKeyId,
                    CommandRecordJson.questions(record.questions), record.result,
                    CommandRecordJson.subjects(record.subjects),
                ),
            )
        }
    }

    override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) {
        openSql(tx, tenantId).update(
            "UPDATE blf_command SET digest = NULL, mac_key_id = NULL WHERE tenant_id = ? " +
                "AND (digest IS NOT NULL OR mac_key_id IS NOT NULL) AND subjects::jsonb @> CAST(? AS jsonb)",
            listOf(tenantId.value, CommandRecordJson.subjects(listOf(objectId))),
        )
    }

    override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) {
        openSql(tx, tenantId).update(
            "DELETE FROM blf_command WHERE tenant_id = ? AND caller = ?",
            listOf(tenantId.value, encodeCaller(caller)),
        )
    }

    override fun purge(tx: Transaction, tenantId: TenantId, createdUntil: Instant, limit: Int): Int =
        deletionBatch(tx, tenantId, limit).purge(tenantId, createdUntil.postgresTimestamp(), limit)

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        deletionBatch(tx, tenantId, limit).eraseTenant(tenantId, limit)

    private fun deletionBatch(tx: Transaction, tenantId: TenantId, limit: Int): CommandBatch {
        val batch = openBatch(tx, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        return batch
    }

    private fun acquire(database: RecordSql, parameters: List<String>) {
        val lockKey = CanonicalJson.write(listOf("open-iam/command-lock/v1") + parameters)
        database.execute("SELECT pg_advisory_xact_lock(?)", listOf(Sha256.hex(lockKey).take(16).toULong(16).toLong()))
    }

    private fun checkTenant(tenantId: TenantId, key: CommandKey) {
        if (key.tenantId != tenantId) throw ScopeViolation()
    }

    private fun commandKey(key: CommandKey, caller: String): List<String> =
        listOf(key.tenantId.value, caller, key.operation, key.commandId)

    private fun record(rows: RecordRows, key: CommandKey): CommandRecord {
        val time = checkNotNull(rows.value(rows.index("created_at"), OffsetDateTime::class.java))
        val nanos = rows.integer(rows.index("created_at_submicro")) ?: 0L
        return CommandRecord(
            key,
            time.toInstant().plusNanos(nanos),
            rows.text(rows.index("digest")),
            rows.text(rows.index("mac_key_id")),
            CommandRecordJson.readQuestions(checkNotNull(rows.text(rows.index("questions")))),
            checkNotNull(rows.text(rows.index("result"))),
            CommandRecordJson.readSubjects(checkNotNull(rows.text(rows.index("subjects")))),
        )
    }

    private fun encodeCaller(caller: CommandCaller): String = when (caller) {
        is CommandCaller.Principal -> "P" + CanonicalJson.write(listOf(caller.issuer, caller.principalId))
        is CommandCaller.Process -> "I${caller.instanceId}"
        is CommandCaller.SourceRun -> "S${caller.runId}"
    }
}
