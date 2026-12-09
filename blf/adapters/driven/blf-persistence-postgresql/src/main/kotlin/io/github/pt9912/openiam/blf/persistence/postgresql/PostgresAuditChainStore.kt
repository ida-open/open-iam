package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditCursorNotFound
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditVerificationCheckpoint
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.sql.ResultSet
import java.sql.Timestamp
import java.sql.Types
import java.time.temporal.ChronoUnit
import java.util.UUID

/** Die Kettenfolge liest beide Bestände im selben SQL-Lesebild. Änderungen halten den Audit-Kopf gesperrt. */
class PostgresAuditChainStore(private val installationId: String? = null) : AuditChainStore {
    override fun lockHead(tx: Transaction, scope: TransactionScope): AuditHead =
        postgresAuditChain(tx, scope, installationId).lockHead().second

    override fun readHead(tx: Transaction, scope: TransactionScope): AuditHead =
        postgresAuditChain(tx, scope, installationId).readHead()

    override fun records(tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int): List<AuditRecord> =
        recordPage(tx, scope, after, limit, ResultSet::readAuditRecord)

    override fun verificationRecords(
        tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int,
    ): List<AuditVerificationRecord> = recordPage(tx, scope, after, limit, ResultSet::readAuditVerificationRecord)

    private fun <T> recordPage(
        tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int,
        decode: (ResultSet, PostgresAuditChain) -> T,
    ): List<T> {
        val chain = postgresAuditChain(tx, scope, installationId)
        require(limit >= 0) { "Die Seitengröße ist negativ" }
        chain.verifyInstallation()
        return chain.connection.prepareStatement(
            """
            WITH requested AS (
                SELECT CAST(? AS uuid) AS after_id, CAST(? AS text) AS owner_id
            ), cursor_position AS (
                SELECT owner_id,
                       CASE WHEN after_id IS NULL THEN 0 ELSE (
                           SELECT sequence FROM ${chain.eventTable}
                           WHERE ${chain.eventKey} = owner_id AND audit_id = after_id
                       ) END AS cursor_sequence
                FROM requested
            )
            SELECT cursor_sequence, page.*
            FROM cursor_position
            LEFT JOIN LATERAL (
                SELECT * FROM ${chain.eventTable}
                WHERE ${chain.eventKey} = owner_id AND sequence > cursor_sequence
                ORDER BY sequence
                LIMIT ?
            ) page ON TRUE
            ORDER BY page.sequence
            """.trimIndent(),
        ).use {
            it.setObject(1, after, Types.OTHER)
            it.setString(2, chain.eventOwner)
            it.setInt(3, limit)
            it.executeQuery().use { rows ->
                buildList {
                    while (rows.next()) {
                        if (rows.getObject("cursor_sequence") == null) throw AuditCursorNotFound()
                        if (rows.getObject("audit_id") != null) add(decode(rows, chain))
                    }
                }
            }
        }
    }

    override fun checkpoints(tx: Transaction, scope: TransactionScope): List<AuditCheckpoint> =
        checkpointRows(tx, scope, ResultSet::readAuditCheckpoint)

    override fun verificationCheckpoints(tx: Transaction, scope: TransactionScope): List<AuditVerificationCheckpoint> =
        checkpointRows(tx, scope, ResultSet::readAuditVerificationCheckpoint)

    private fun <T> checkpointRows(
        tx: Transaction, scope: TransactionScope, decode: (ResultSet, PostgresAuditChain) -> T,
    ): List<T> {
        val chain = postgresAuditChain(tx, scope, installationId)
        if (chain.tenantId == null) return readInstallationCheckpoints(chain, decode)
        return chain.connection.prepareStatement(
            "SELECT * FROM blf_audit_checkpoint WHERE tenant_id = ? ORDER BY sequence",
        ).use {
            chain.bindTenant(it, 1)
            it.executeQuery().use { rows -> buildList { while (rows.next()) add(decode(rows, chain)) } }
        }
    }

    /** Die Installationsbindung und ihre Prüfpunkte stammen aus demselben SQL-Lesebild. */
    private fun <T> readInstallationCheckpoints(
        chain: PostgresAuditChain, decode: (ResultSet, PostgresAuditChain) -> T,
    ): List<T> =
        chain.connection.prepareStatement(
            """
            SELECT head.installation_id AS bound_id, head.root_hash AS bound_root, cp.*
            FROM (VALUES (TRUE)) AS lookup(singleton)
            LEFT JOIN blf_installation_audit_head head USING (singleton)
            LEFT JOIN blf_installation_audit_checkpoint cp ON head.installation_id = ? AND head.root_hash = ?
            ORDER BY cp.sequence
            """.trimIndent(),
        ).use {
            chain.bindInstallation(it)
            it.executeQuery().use { rows ->
                buildList {
                    while (rows.next()) {
                        val boundId = rows.getString("bound_id") ?: break
                        chain.requireInstallationBinding(boundId, rows.getString("bound_root"))
                        if (rows.getObject("sequence") != null) add(decode(rows, chain))
                    }
                }
            }
        }

    override fun saveCheckpoint(tx: Transaction, scope: TransactionScope, checkpoint: AuditCheckpoint) {
        val chain = postgresAuditChain(tx, scope, installationId)
        if (checkpoint.tenantId != chain.tenantId) throw ScopeViolation()
        chain.lockHead()
        val tenantColumn = if (chain.tenantId != null) ", tenant_id" else ""
        val tenantValue = if (chain.tenantId != null) ", ?" else ""
        chain.connection.prepareStatement(
            "INSERT INTO ${chain.checkpointTable} (sequence, head_audit_id, head_hash, anchor_hash, " +
                "signed_at, key_id, gap, signature, signed_at_submicro$tenantColumn) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?$tenantValue)",
        ).use {
            it.setLong(1, checkpoint.sequence)
            it.setObject(2, checkpoint.headAuditId)
            it.setString(3, checkpoint.headHash)
            it.setString(4, checkpoint.anchorHash)
            it.setTimestamp(5, Timestamp.from(checkpoint.signedAt.truncatedTo(ChronoUnit.MICROS)))
            it.setString(6, checkpoint.keyId)
            it.setObject(7, checkpoint.gap?.let(::encodeAuditGap), Types.OTHER)
            it.setString(8, checkpoint.signature)
            it.bindAuditTimeRemainder(9, checkpoint.signedAt, 1_000)
            chain.bindTenant(it, 10)
            it.executeUpdate()
        }
    }

    override fun removeCheckpoints(tx: Transaction, scope: TransactionScope) {
        val chain = postgresAuditChain(tx, scope, installationId)
        chain.lockHead()
        chain.connection.prepareStatement("DELETE FROM ${chain.checkpointTable}${chain.checkpointFilter}").use {
            chain.bindTenant(it, 1)
            it.executeUpdate()
        }
    }

    override fun archive(tx: Transaction, scope: TransactionScope, throughAuditId: UUID) {
        val chain = postgresAuditChain(tx, scope, installationId)
        val sequence = chain.lockAt(throughAuditId)
        chain.connection.prepareStatement(
            "UPDATE ${chain.headTable} SET archived_through = ? WHERE ${chain.headKey} " +
                "AND (archived_through IS NULL OR archived_through < ?)",
        ).use {
            it.setLong(1, sequence)
            chain.bindTenant(it, 2)
            it.setLong(if (chain.tenantId != null) 3 else 2, sequence)
            it.executeUpdate()
        }
    }

    override fun remove(tx: Transaction, scope: TransactionScope, throughAuditId: UUID) {
        val chain = postgresAuditChain(tx, scope, installationId)
        val sequence = chain.lockAt(throughAuditId)
        chain.connection.prepareStatement(
            "DELETE FROM ${chain.eventTable} WHERE ${chain.eventKey} = ? AND sequence <= ?",
        ).use {
            it.setString(1, chain.eventOwner)
            it.setLong(2, sequence)
            it.executeUpdate()
        }
    }

    private fun PostgresAuditChain.lockAt(auditId: UUID): Long {
        require(lockExistingHead() != null) { "Das Ereignis gehört nicht zum vorhandenen Kettenbestand" }
        return connection.prepareStatement(
            "SELECT sequence FROM $eventTable WHERE $eventKey = ? AND audit_id = ?",
        ).use {
            it.setString(1, eventOwner)
            it.setObject(2, auditId)
            it.executeQuery().use { rows ->
                require(rows.next()) { "Das Ereignis gehört nicht zum vorhandenen Kettenbestand" }
                rows.getLong(1)
            }
        }
    }
}
