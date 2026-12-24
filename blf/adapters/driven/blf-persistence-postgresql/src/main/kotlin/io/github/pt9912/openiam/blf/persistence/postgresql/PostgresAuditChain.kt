package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
import java.sql.Connection
import java.sql.PreparedStatement
import java.util.UUID

/** Die Prüfung des Geltungsraums liegt vor jedem Zugriff auf die zugehörigen Audit-Tabellen. */
internal fun postgresAuditChain(tx: Transaction, scope: TransactionScope, installationId: String?): PostgresAuditChain {
    if (tx.scope != TransactionScope.Installation && tx.scope != scope) throw ScopeViolation()
    return when (scope) {
        is TransactionScope.Tenant -> PostgresAuditChain(tx.jdbc(scope.tenantId), scope.tenantId, null)
        TransactionScope.Installation -> PostgresAuditChain(
            tx.jdbc(null),
            null,
            installationId ?: throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID),
        )
    }
}

/**
 * Kettenkopf der Installation ohne `INSTALLATION_ID`: nennt, ob die Kette ein Ereignis führte, und hält keine Bindung
 * an eine Kennung (SPEC-222 Nr. 5 (a)). Jeder andere Zugriff verlangt die Kennung.
 */
internal fun unboundInstallationHead(tx: Transaction): AuditHead? {
    if (tx.scope != TransactionScope.Installation) throw ScopeViolation()
    return PostgresAuditChain(tx.jdbc(null), null, null).readHead()
}

internal class PostgresAuditChain(
    val connection: Connection,
    val tenantId: TenantId?,
    val installationId: String?,
) {
    val eventTable = if (tenantId != null) "blf_audit" else "blf_installation_audit_event"
    val eventKey = if (tenantId != null) "tenant_id" else "installation_id"
    val eventOwner: String get() = tenantId?.value ?: requireNotNull(installationId)
    val headTable = if (tenantId != null) "blf_audit_head" else "blf_installation_audit_head"
    val headKey = if (tenantId != null) "tenant_id = ?" else "singleton = TRUE"
    val checkpointTable = if (tenantId != null) "blf_audit_checkpoint" else "blf_installation_audit_checkpoint"
    val checkpointFilter = if (tenantId != null) " WHERE tenant_id = ?" else ""
    private val rootHash = installationId?.let(AuditJson::installationRoot)

    private val head = PostgresAuditHead(JdbcAuditHeadAccess(this, rootHash), installationId, rootHash)

    /** Alle Änderungen am Bestand und am Kopf benutzen dieselbe Zeilensperre bis zum Transaktionsende. */
    fun lockHead(): Pair<Long, AuditHead> = head.lockHead()

    /** Leerer Bestand lässt sich ohne Anlage eines Kopfes abweisen. */
    fun lockExistingHead(): Pair<Long, AuditHead>? = head.lockExistingHead()

    fun readHead(): AuditHead? = head.readHead()

    fun verifyInstallation() = head.verifyInstallation()

    fun requireInstallationBinding(boundId: String, boundRoot: String) =
        head.requireInstallationBinding(boundId, boundRoot)

    fun bindInstallation(statement: PreparedStatement) {
        statement.setString(1, requireNotNull(installationId))
        statement.setString(2, requireNotNull(rootHash))
    }

    fun bindTenant(statement: PreparedStatement, index: Int) {
        tenantId?.let { statement.setString(index, it.value) }
    }
}

internal interface AuditHeadAccess {
    fun ensure()
    fun <T> read(lock: Boolean, project: (AuditRow) -> T): T?
}

internal class PostgresAuditHead(
    private val access: AuditHeadAccess,
    private val installationId: String?,
    private val rootHash: String?,
) {
    fun lockHead(): Pair<Long, AuditHead> {
        access.ensure()
        return checkNotNull(lockExistingHead()) { "Kettenkopf fehlt" }
    }

    fun lockExistingHead(): Pair<Long, AuditHead>? = readHead(lock = true)

    fun readHead(): AuditHead? = readHead(lock = false)?.second

    fun verifyInstallation() {
        if (installationId != null) readHead(lock = false)
    }

    private fun readHead(lock: Boolean): Pair<Long, AuditHead>? = access.read(lock) { row ->
        if (installationId != null) {
            requireInstallationBinding(row.text("installation_id")!!, row.text("root_hash")!!)
        }
        row.integer("sequence") to AuditHead(row.value("audit_id", UUID::class.java), row.text("event_hash"))
    }

    fun requireInstallationBinding(boundId: String, boundRoot: String) {
        if (boundId != installationId || boundRoot != rootHash) {
            throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
        }
    }
}

private class JdbcAuditHeadAccess(
    private val chain: PostgresAuditChain,
    private val rootHash: String?,
) : AuditHeadAccess {
    override fun <T> read(lock: Boolean, project: (AuditRow) -> T): T? {
        val columns = if (chain.tenantId != null) "" else ", installation_id, root_hash"
        val lockingClause = if (lock) " FOR UPDATE" else ""
        return chain.connection.prepareStatement(
            "SELECT sequence, audit_id, event_hash$columns FROM ${chain.headTable} WHERE ${chain.headKey}$lockingClause",
        ).use {
            chain.bindTenant(it, 1)
            val result = if (lock) messmarke(PostgresMarke.AUDIT_HEAD_LOCK) { it.executeQuery() } else it.executeQuery()
            result.use { rows -> if (rows.next()) project(JdbcAuditRow(rows)) else null }
        }
    }

    override fun ensure() {
        val tenantId = chain.tenantId
        if (tenantId != null) {
            chain.connection.prepareStatement(
                "INSERT INTO blf_audit_head (tenant_id, sequence) VALUES (?, 0) ON CONFLICT (tenant_id) DO NOTHING",
            ).use {
                it.setString(1, tenantId.value)
                it.executeUpdate()
            }
        } else {
            chain.connection.prepareStatement(
                "INSERT INTO blf_installation_audit_head (singleton, installation_id, root_hash, sequence) " +
                    "VALUES (TRUE, ?, ?, 0) ON CONFLICT (singleton) DO NOTHING",
            ).use {
                it.setString(1, chain.installationId)
                it.setString(2, rootHash)
                it.executeUpdate()
            }
        }
    }
}
