package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditCursorNotFound
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditVerificationCheckpoint
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.sql.Timestamp
import java.sql.Types
import java.time.temporal.ChronoUnit
import java.util.UUID

/** Die Kettenfolge liest beide Bestände im selben SQL-Lesebild. Änderungen halten den Audit-Kopf gesperrt. */
class PostgresAuditChainStore internal constructor(
    private val installationId: String?,
    private val unboundHead: (Transaction) -> AuditHead? = ::unboundInstallationHead,
    private val openAccess: (Transaction, TransactionScope, String?) -> AuditStoreAccess,
) : AuditChainStore {
    constructor(installationId: String? = null) : this(
        installationId, openAccess = { tx, scope, id -> JdbcAuditStoreAccess(postgresAuditChain(tx, scope, id)) },
    )

    constructor() : this(null)

    override fun chainTenantIds(tx: Transaction): List<String> =
        openAccess(tx, TransactionScope.Installation, installationId).chainTenantIds()

    override fun lockHead(tx: Transaction, scope: TransactionScope): AuditHead =
        openAccess(tx, scope, installationId).lockHead()

    /** Ohne `INSTALLATION_ID` nennt der Kopf der Installation, ob ihre Kette besteht; nichts anderes liest sie so. */
    override fun readHead(tx: Transaction, scope: TransactionScope): AuditHead {
        val unbound = scope == TransactionScope.Installation && installationId == null
        val head = if (unbound) unboundHead(tx) else openAccess(tx, scope, installationId).readHead()
        return head ?: AuditHead(null, null)
    }

    override fun records(tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int): List<AuditRecord> =
        recordPage(tx, scope, after, limit, false, AuditRow::readAuditRecord)

    override fun verificationRecords(
        tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int,
    ): List<AuditVerificationRecord> = recordPage(tx, scope, after, limit, true, AuditRow::readAuditVerificationRecord)

    private fun <T> recordPage(
        tx: Transaction, scope: TransactionScope, after: UUID?, limit: Int,
        verification: Boolean, decode: (AuditRow, TenantId?) -> T,
    ): List<T> {
        val chain = openAccess(tx, scope, installationId)
        require(limit >= 0) { "Die Seitengröße ist negativ" }
        return buildList {
            chain.eventRows(after, limit, verification) { row ->
                if (after != null && row.raw("cursor_sequence") == null) throw AuditCursorNotFound()
                if (row.raw("audit_id") != null) add(decode(row, chain.tenantId))
            }
        }
    }

    override fun checkpoints(tx: Transaction, scope: TransactionScope): List<AuditCheckpoint> =
        checkpointRows(tx, scope, AuditRow::readAuditCheckpoint)

    override fun verificationCheckpoints(tx: Transaction, scope: TransactionScope): List<AuditVerificationCheckpoint> =
        checkpointRows(tx, scope, AuditRow::readAuditVerificationCheckpoint)

    private fun <T> checkpointRows(
        tx: Transaction, scope: TransactionScope, decode: (AuditRow, TenantId?) -> T,
    ): List<T> {
        val chain = openAccess(tx, scope, installationId)
        return buildList { chain.checkpointRows { add(decode(it, chain.tenantId)) } }
    }

    override fun saveCheckpoint(tx: Transaction, scope: TransactionScope, checkpoint: AuditCheckpoint) {
        val chain = openAccess(tx, scope, installationId)
        if (checkpoint.tenantId != chain.tenantId) throw ScopeViolation()
        chain.lockHead()
        chain.saveCheckpoint(checkpoint)
    }

    override fun removeCheckpoints(tx: Transaction, scope: TransactionScope) {
        val chain = openAccess(tx, scope, installationId)
        chain.lockHead()
        chain.removeCheckpoints()
    }

    override fun archive(tx: Transaction, scope: TransactionScope, throughAuditId: UUID) {
        val chain = openAccess(tx, scope, installationId)
        chain.archiveThrough(chain.lockAt(throughAuditId))
    }

    override fun remove(tx: Transaction, scope: TransactionScope, throughAuditId: UUID) {
        val chain = openAccess(tx, scope, installationId)
        chain.removeThrough(chain.lockAt(throughAuditId))
    }

    private fun AuditStoreAccess.lockAt(auditId: UUID): Long {
        require(lockExistingHead()) { "Das Ereignis gehört nicht zum vorhandenen Kettenbestand" }
        return requireNotNull(sequenceFor(auditId)) { "Das Ereignis gehört nicht zum vorhandenen Kettenbestand" }
    }
}

internal interface AuditStoreAccess {
    fun chainTenantIds(): List<String>
    val tenantId: TenantId?
    fun lockHead(): AuditHead
    fun readHead(): AuditHead?
    fun lockExistingHead(): Boolean
    fun eventRows(after: UUID?, limit: Int, verification: Boolean, read: (AuditRow) -> Unit)
    fun checkpointRows(read: (AuditRow) -> Unit)
    fun saveCheckpoint(checkpoint: AuditCheckpoint)
    fun removeCheckpoints()
    fun sequenceFor(auditId: UUID): Long?
    fun archiveThrough(sequence: Long)
    fun removeThrough(sequence: Long)
}

private class JdbcAuditStoreAccess(private val chain: PostgresAuditChain) : AuditStoreAccess {
    override val tenantId: TenantId? get() = chain.tenantId

    override fun chainTenantIds(): List<String> {
        val sql = """
            WITH RECURSIVE events AS (
                (SELECT tenant_id FROM blf_audit ORDER BY tenant_id LIMIT 1)
                UNION ALL
                SELECT next_id.* FROM events e CROSS JOIN LATERAL (
                    SELECT tenant_id FROM blf_audit WHERE tenant_id > e.tenant_id ORDER BY tenant_id LIMIT 1
                ) next_id
            ), checkpoints AS (
                (SELECT tenant_id FROM blf_audit_checkpoint ORDER BY tenant_id LIMIT 1)
                UNION ALL
                SELECT next_id.* FROM checkpoints c CROSS JOIN LATERAL (
                    SELECT tenant_id FROM blf_audit_checkpoint WHERE tenant_id > c.tenant_id ORDER BY tenant_id LIMIT 1
                ) next_id
            ), ids AS (
                SELECT tenant_id FROM events
                UNION SELECT tenant_id FROM checkpoints
                UNION SELECT tenant_id FROM blf_audit_head WHERE audit_id IS NOT NULL
            )
            SELECT tenant_id FROM ids ORDER BY convert_to(tenant_id, 'UTF8')
        """.trimIndent()
        return chain.connection.prepareStatement(sql).use { statement ->
            statement.executeQuery().use { rows ->
                buildList { while (rows.next()) add(rows.getString(1)) }
            }
        }
    }

    override fun lockHead(): AuditHead = chain.lockHead().second

    override fun readHead(): AuditHead? = chain.readHead()

    override fun lockExistingHead(): Boolean = chain.lockExistingHead() != null

    override fun eventRows(after: UUID?, limit: Int, verification: Boolean, read: (AuditRow) -> Unit) {
        chain.verifyInstallation()
        val allInstallations = verification && tenantId == null
        val owner = if (allInstallations) "" else "AND ${chain.eventKey} = owner_id"
        val rows = if (allInstallations) installationPage(after) else ownPage(after)
        chain.connection.prepareStatement(
            """
            WITH requested AS (
                SELECT CAST(? AS uuid) AS after_id, CAST(? AS text) AS owner_id, CAST(? AS int) AS page_limit
            ), cursor_position AS (
                SELECT owner_id, page_limit, sequence AS cursor_sequence, ${chain.eventKey} AS cursor_owner
                FROM requested
                LEFT JOIN ${chain.eventTable} ON audit_id = after_id $owner
            )
            SELECT cursor_sequence, page.*
            FROM cursor_position
            LEFT JOIN LATERAL (
                $rows
            ) page ON TRUE
            ORDER BY page.sequence, page.${chain.eventKey}
            """.trimIndent(),
        ).use {
            it.setObject(1, after, Types.OTHER)
            it.setString(2, chain.eventOwner)
            it.setInt(3, limit)
            it.executeQuery().use { result -> while (result.next()) read(JdbcAuditRow(result)) }
        }
    }

    private fun ownPage(after: UUID?): String {
        val start = if (after == null) "" else "AND sequence > cursor_sequence"
        return "SELECT * FROM ${chain.eventTable} WHERE ${chain.eventKey} = owner_id $start " +
            "ORDER BY sequence LIMIT page_limit"
    }

    /**
     * Die eigene Seite nutzt den Primärschlüssel ab der Cursorposition. Auch bei einem generischen Plan überspringt
     * LIMIT 0 die Suche in leeren Fremdbereichen anhand der kleinsten und größten gespeicherten Kennung.
     */
    private fun installationPage(after: UUID?): String {
        val start = if (after == null) "" else "AND (sequence, installation_id) > (cursor_sequence, cursor_owner)"
        val ownStart = if (after == null) "" else "AND sequence >= cursor_sequence"
        return """
            (SELECT * FROM ${chain.eventTable}
             WHERE installation_id = owner_id $ownStart $start
             ORDER BY sequence LIMIT page_limit)
            UNION ALL
            (SELECT * FROM ${chain.eventTable} WHERE installation_id < owner_id $start
             ORDER BY sequence, installation_id
             LIMIT CASE WHEN owner_id > (SELECT MIN(installation_id) FROM ${chain.eventTable})
                        THEN page_limit ELSE 0 END)
            UNION ALL
            (SELECT * FROM ${chain.eventTable} WHERE installation_id > owner_id $start
             ORDER BY sequence, installation_id
             LIMIT CASE WHEN owner_id < (SELECT MAX(installation_id) FROM ${chain.eventTable})
                        THEN page_limit ELSE 0 END)
            ORDER BY sequence, installation_id LIMIT page_limit
        """.trimIndent()
    }

    override fun checkpointRows(read: (AuditRow) -> Unit) {
        if (tenantId == null) return readInstallationCheckpoints(read)
        chain.connection.prepareStatement(
            "SELECT * FROM blf_audit_checkpoint WHERE tenant_id = ? ORDER BY sequence",
        ).use {
            chain.bindTenant(it, 1)
            it.executeQuery().use { rows -> while (rows.next()) read(JdbcAuditRow(rows)) }
        }
    }

    /** Die Installationsbindung und ihre Prüfpunkte stammen aus demselben SQL-Lesebild. */
    private fun readInstallationCheckpoints(read: (AuditRow) -> Unit) {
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
                while (rows.next()) {
                    val boundId = rows.getString("bound_id") ?: break
                    chain.requireInstallationBinding(boundId, rows.getString("bound_root"))
                    if (rows.getObject("sequence") != null) read(JdbcAuditRow(rows))
                }
            }
        }
    }

    override fun saveCheckpoint(checkpoint: AuditCheckpoint) {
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

    override fun removeCheckpoints() {
        chain.connection.prepareStatement("DELETE FROM ${chain.checkpointTable}${chain.checkpointFilter}").use {
            chain.bindTenant(it, 1)
            it.executeUpdate()
        }
    }

    override fun archiveThrough(sequence: Long) {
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

    override fun removeThrough(sequence: Long) {
        chain.connection.prepareStatement(
            "DELETE FROM ${chain.eventTable} WHERE ${chain.eventKey} = ? AND sequence <= ?",
        ).use {
            it.setString(1, chain.eventOwner)
            it.setLong(2, sequence)
            it.executeUpdate()
        }
    }

    override fun sequenceFor(auditId: UUID): Long? = chain.connection.prepareStatement(
        "SELECT sequence FROM ${chain.eventTable} WHERE ${chain.eventKey} = ? AND audit_id = ?",
    ).use {
        it.setString(1, chain.eventOwner)
        it.setObject(2, auditId)
        it.executeQuery().use { rows -> if (rows.next()) rows.getLong(1) else null }
    }
}
