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

internal class PostgresAuditChain(
    val connection: Connection,
    val tenantId: TenantId?,
    val installationId: String?,
) {
    val eventTable = if (tenantId != null) "blf_audit" else "blf_installation_audit_event"
    val eventKey = if (tenantId != null) "tenant_id" else "installation_id"
    val eventOwner = tenantId?.value ?: requireNotNull(installationId)
    val headTable = if (tenantId != null) "blf_audit_head" else "blf_installation_audit_head"
    val headKey = if (tenantId != null) "tenant_id = ?" else "singleton = TRUE"
    val checkpointTable = if (tenantId != null) "blf_audit_checkpoint" else "blf_installation_audit_checkpoint"
    val checkpointFilter = if (tenantId != null) " WHERE tenant_id = ?" else ""
    private val rootHash = installationId?.let(AuditJson::installationRoot)

    /** Alle Änderungen am Bestand und am Kopf benutzen dieselbe Zeilensperre bis zum Transaktionsende. */
    fun lockHead(): Pair<Long, AuditHead> {
        ensureHead()
        return checkNotNull(lockExistingHead()) { "Kettenkopf fehlt" }
    }

    /** Leerer Bestand lässt sich ohne Anlage eines Kopfes abweisen. */
    fun lockExistingHead(): Pair<Long, AuditHead>? = readHead(lock = true)

    fun readHead(): AuditHead = readHead(lock = false)?.second ?: AuditHead(null, null)

    fun verifyInstallation() {
        if (installationId != null) readHead(lock = false)
    }

    private fun readHead(lock: Boolean): Pair<Long, AuditHead>? {
        val columns = if (tenantId != null) "" else ", installation_id, root_hash"
        val lockingClause = if (lock) " FOR UPDATE" else ""
        return connection.prepareStatement(
            "SELECT sequence, audit_id, event_hash$columns FROM $headTable WHERE $headKey$lockingClause",
        ).use {
            bindTenant(it, 1)
            val result = if (lock) messmarke(PostgresMarke.AUDIT_HEAD_LOCK) { it.executeQuery() } else it.executeQuery()
            result.use readRows@{ rows ->
                if (!rows.next()) return@readRows null
                if (installationId != null) {
                    requireInstallationBinding(rows.getString("installation_id"), rows.getString("root_hash"))
                }
                rows.getLong("sequence") to AuditHead(
                    rows.getObject("audit_id", UUID::class.java), rows.getString("event_hash"),
                )
            }
        }
    }

    fun requireInstallationBinding(boundId: String, boundRoot: String) {
        if (boundId != installationId || boundRoot != rootHash) {
            throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
        }
    }

    fun bindInstallation(statement: PreparedStatement) {
        statement.setString(1, requireNotNull(installationId))
        statement.setString(2, requireNotNull(rootHash))
    }

    fun bindTenant(statement: PreparedStatement, index: Int) {
        tenantId?.let { statement.setString(index, it.value) }
    }

    private fun ensureHead() {
        if (tenantId != null) {
            connection.prepareStatement(
                "INSERT INTO blf_audit_head (tenant_id, sequence) VALUES (?, 0) ON CONFLICT (tenant_id) DO NOTHING",
            ).use {
                it.setString(1, tenantId.value)
                it.executeUpdate()
            }
        } else {
            connection.prepareStatement(
                "INSERT INTO blf_installation_audit_head (singleton, installation_id, root_hash, sequence) " +
                    "VALUES (TRUE, ?, ?, 0) ON CONFLICT (singleton) DO NOTHING",
            ).use {
                it.setString(1, installationId)
                it.setString(2, rootHash)
                it.executeUpdate()
            }
        }
    }
}
