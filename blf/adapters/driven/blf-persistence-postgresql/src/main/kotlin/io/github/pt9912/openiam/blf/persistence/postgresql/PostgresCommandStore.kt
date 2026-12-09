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
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.UUID

/**
 * Aufzeichnungen der commandId nach SPEC-441 Nr. 8. Die Advisory-Sperre gehört dem vollständigen Schlüssel
 * und bleibt bis zum Transaktionsende auch ohne Zeile bestehen. Erst nach Sperrerwerb liest dieselbe
 * Transaktion die Aufzeichnung im Stand nach dem vorigen Commit. Die Zeile selbst wird erst beim Schreiben gesperrt,
 * damit der Digest-Entzug unter der Objektzeilensperre mit einem wartenden Wertbefehl vereinbar ist (SPEC-386 Nr. 6).
 */
class PostgresCommandStore : CommandStore {
    override fun lock(tx: Transaction, tenantId: TenantId, key: CommandKey): CommandRecord? {
        checkTenant(tenantId, key)
        val connection = tx.jdbc(tenantId)
        val caller = encodeCaller(key.caller)
        acquire(connection, key, caller)
        return connection.prepareStatement(
            "SELECT created_at, $SUBMICRO_OR_ZERO AS created_at_submicro, " +
                "digest, mac_key_id, questions, result, subjects FROM blf_command " +
                "WHERE tenant_id = ? AND caller = ? AND operation = ? AND command_id = ?",
        ).use { statement ->
            statement.bindKey(key, caller)
            statement.executeQuery().use { rows -> if (rows.next()) rows.record(key) else null }
        }
    }

    override fun put(tx: Transaction, tenantId: TenantId, record: CommandRecord) {
        checkTenant(tenantId, record.key)
        val connection = tx.jdbc(tenantId)
        val caller = encodeCaller(record.key.caller)
        acquire(connection, record.key, caller)
        connection.prepareStatement(
            "INSERT INTO blf_command (tenant_id, caller, operation, command_id, created_at, created_at_submicro, " +
                "digest, mac_key_id, questions, result, subjects) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS json), ?, CAST(? AS json)) " +
                "ON CONFLICT (tenant_id, caller, operation, command_id) DO UPDATE SET " +
                "created_at = EXCLUDED.created_at, created_at_submicro = EXCLUDED.created_at_submicro, " +
                "digest = EXCLUDED.digest, mac_key_id = EXCLUDED.mac_key_id, " +
                "questions = EXCLUDED.questions, result = EXCLUDED.result, subjects = EXCLUDED.subjects",
        ).use { statement ->
            statement.bindKey(record.key, caller)
            statement.bindInstant(5, record.createdAt)
            statement.setString(7, record.digest)
            statement.setString(8, record.macKeyId)
            statement.setString(9, CommandRecordJson.questions(record.questions))
            statement.setString(10, record.result)
            statement.setString(11, CommandRecordJson.subjects(record.subjects))
            statement.executeUpdate()
        }
    }

    override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) {
        tx.jdbc(tenantId).prepareStatement(
            "UPDATE blf_command SET digest = NULL, mac_key_id = NULL WHERE tenant_id = ? " +
                "AND (digest IS NOT NULL OR mac_key_id IS NOT NULL) AND subjects::jsonb @> CAST(? AS jsonb)",
        ).use { statement ->
            statement.setString(1, tenantId.value)
            statement.setString(2, CommandRecordJson.subjects(listOf(objectId)))
            statement.executeUpdate()
        }
    }

    override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) {
        tx.jdbc(tenantId).prepareStatement("DELETE FROM blf_command WHERE tenant_id = ? AND caller = ?").use {
            it.setString(1, tenantId.value)
            it.setString(2, encodeCaller(caller))
            it.executeUpdate()
        }
    }

    override fun purge(tx: Transaction, tenantId: TenantId, createdUntil: Instant, limit: Int): Int =
        deleteBatch(
            tx.jdbc(tenantId), tenantId, limit, "AND caller LIKE 'P%' AND (created_at, $SUBMICRO_OR_ZERO) < (?, ?)",
        ) {
            it.bindInstant(2, createdUntil)
            it.setInt(4, limit)
        }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        deleteBatch(tx.jdbc(tenantId), tenantId, limit, "") { it.setInt(2, limit) }

    private fun deleteBatch(
        connection: Connection,
        tenantId: TenantId,
        limit: Int,
        filter: String,
        bind: (PreparedStatement) -> Unit,
    ): Int {
        require(limit > 0) { "limit muss positiv sein" }
        return connection.prepareStatement(
            "DELETE FROM blf_command WHERE (tenant_id, caller, operation, command_id) IN (" +
                "SELECT tenant_id, caller, operation, command_id FROM blf_command WHERE tenant_id = ? $filter " +
                "ORDER BY created_at, $SUBMICRO_OR_ZERO, caller, operation, command_id LIMIT ? FOR UPDATE)",
        ).use { statement ->
            statement.setString(1, tenantId.value)
            bind(statement)
            statement.executeUpdate()
        }
    }

    private fun acquire(connection: Connection, key: CommandKey, caller: String) {
        val lockKey = CanonicalJson.write(
            listOf("open-iam/command-lock/v1", key.tenantId.value, caller, key.operation, key.commandId),
        )
        connection.prepareStatement("SELECT pg_advisory_xact_lock(?)").use { statement ->
            statement.setLong(1, Sha256.hex(lockKey).take(16).toULong(16).toLong())
            statement.execute()
        }
    }

    private fun checkTenant(tenantId: TenantId, key: CommandKey) {
        if (key.tenantId != tenantId) throw ScopeViolation()
    }

    private fun PreparedStatement.bindKey(key: CommandKey, caller: String) {
        setString(1, key.tenantId.value)
        setString(2, caller)
        setString(3, key.operation)
        setString(4, key.commandId)
    }

    private fun PreparedStatement.bindInstant(start: Int, instant: Instant) {
        setObject(start, instant.truncatedTo(ChronoUnit.MICROS).atOffset(ZoneOffset.UTC))
        setLong(start + 1, (instant.nano % NANOS_PER_MICROSECOND).toLong())
    }

    private fun ResultSet.record(key: CommandKey) = CommandRecord(
        key,
        getObject("created_at", OffsetDateTime::class.java).toInstant().plusNanos(getLong("created_at_submicro")),
        getString("digest"),
        getString("mac_key_id"),
        CommandRecordJson.readQuestions(getString("questions")),
        getString("result"),
        CommandRecordJson.readSubjects(getString("subjects")),
    )

    private fun encodeCaller(caller: CommandCaller): String = when (caller) {
        is CommandCaller.Principal -> "P" + CanonicalJson.write(listOf(caller.issuer, caller.principalId))
        is CommandCaller.Process -> "I${caller.instanceId}"
        is CommandCaller.SourceRun -> "S${caller.runId}"
    }

    private companion object {
        const val NANOS_PER_MICROSECOND = 1_000
        // Bereits gespeicherte Mikrosekundenwerte haben den Nanosekundenrest 0.
        const val SUBMICRO_OR_ZERO = "COALESCE(created_at_submicro, 0)"
    }
}
