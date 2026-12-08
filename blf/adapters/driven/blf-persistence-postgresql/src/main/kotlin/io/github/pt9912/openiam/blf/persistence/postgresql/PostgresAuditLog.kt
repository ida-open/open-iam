package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.Timestamp
import java.sql.Types
import java.util.UUID

/**
 * Append sperrt den gewählten Kettenkopf bis zum Transaktionsende und speichert das von `seal` versiegelte Glied
 * mit dem neuen Kopf. Die einzige Kopfzeile der Installation bindet Kennung und Wurzel nach SPEC-354.
 * Audit-Gruppen und Installations-Payload tragen kanonischen JSON-Text nach SPEC-470 Nr. 4.
 */
class PostgresAuditLog(private val installationId: String? = null) : AuditLog {
    override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord {
        if (tx.scope != TransactionScope.Installation && tx.scope != scope) throw ScopeViolation()
        return when (scope) {
            is TransactionScope.Tenant -> appendTenant(tx.jdbc(scope.tenantId), scope.tenantId.value, seal)
            TransactionScope.Installation -> appendInstallation(tx, seal)
        }
    }

    private fun appendTenant(connection: Connection, tenant: String, seal: (AuditHead) -> AuditRecord): AuditRecord {
        connection.prepareStatement(
            "INSERT INTO blf_audit_head (tenant_id, sequence) VALUES (?, 0) ON CONFLICT (tenant_id) DO NOTHING",
        ).use {
            it.setString(1, tenant)
            it.executeUpdate()
        }
        val head = connection.prepareStatement(
            "SELECT sequence, audit_id, event_hash FROM blf_audit_head WHERE tenant_id = ? FOR UPDATE",
        ).use {
            it.setString(1, tenant)
            it.readHead()
        }
        val record = seal(head.second)
        check(record.event.draft.tenantId?.value == tenant) { "Ereignis gehört nicht zur Kette" }
        AuditJson.requireAppendable(record.event.draft)
        val sequence = head.first + 1
        insertTenant(connection, tenant, sequence, record)
        connection.prepareStatement(
            "UPDATE blf_audit_head SET sequence = ?, audit_id = ?, event_hash = ? WHERE tenant_id = ?",
        ).use {
            it.bindHead(sequence, record)
            it.setString(4, tenant)
            it.executeUpdate()
        }
        return record
    }

    private fun appendInstallation(tx: Transaction, seal: (AuditHead) -> AuditRecord): AuditRecord {
        val id = installationId ?: throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
        val root = AuditJson.installationRoot(id)
        val connection = tx.jdbc(null)
        ensureInstallationHead(connection, id, root)
        val head = connection.prepareStatement(
            "SELECT sequence, audit_id, event_hash, installation_id, root_hash " +
                "FROM blf_installation_audit_head WHERE singleton = TRUE FOR UPDATE",
        ).use { it.readHead(id, root) }
        val record = seal(head.second)
        check(record.event.draft.installationId == id) { "Ereignis gehört nicht zur Kette" }
        AuditJson.requireAppendable(record.event.draft)
        val sequence = head.first + 1
        insertInstallation(connection, id, sequence, record)
        connection.prepareStatement(
            "UPDATE blf_installation_audit_head SET sequence = ?, audit_id = ?, event_hash = ? WHERE singleton = TRUE",
        ).use {
            it.bindHead(sequence, record)
            it.executeUpdate()
        }
        return record
    }

    private fun ensureInstallationHead(connection: Connection, id: String, root: String) {
        connection.prepareStatement(
            "INSERT INTO blf_installation_audit_head (singleton, installation_id, root_hash, sequence) " +
                "VALUES (TRUE, ?, ?, 0) ON CONFLICT (singleton) DO NOTHING",
        ).use {
            it.setString(1, id)
            it.setString(2, root)
            it.executeUpdate()
        }
    }

    private fun PreparedStatement.readHead(id: String? = null, root: String? = null): Pair<Long, AuditHead> =
        executeQuery().use { rows ->
            check(rows.next()) { "Kettenkopf fehlt" }
            if (id != null && (rows.getString("installation_id") != id || rows.getString("root_hash") != root)) {
                throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
            }
            val head = AuditHead(rows.getObject("audit_id", UUID::class.java), rows.getString("event_hash"))
            rows.getLong("sequence") to head
        }

    private fun PreparedStatement.bindHead(sequence: Long, record: AuditRecord) {
        setLong(1, sequence)
        setObject(2, record.event.draft.auditId)
        setString(3, record.event.eventHash)
    }

    private fun insertTenant(connection: Connection, tenant: String, sequence: Long, record: AuditRecord) {
        connection.prepareStatement(
            "INSERT INTO blf_audit (tenant_id, sequence, audit_id, actor_issuer, actor_principal_id, action, " +
                "object_kind, object_type_id, object_id, object_version, occurred_at, correlation_id, outcome, " +
                "reason_code, previous_hash, event_hash, appended_at, rule_package_id, rule_package_version, " +
                "governance, drift, policy_change, payload) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
                "?, ?, ?, ?, ?, ?, ?, ?, '{}')",
        ).use {
            val event = record.event
            val draft = event.draft
            it.setString(1, tenant)
            it.setLong(2, sequence)
            it.setObject(3, draft.auditId)
            it.setString(4, draft.actor.issuer)
            it.setString(5, draft.actor.principalId)
            it.setString(6, draft.action)
            it.setString(7, draft.objectRef.kind)
            it.setString(8, draft.objectRef.typeId)
            it.setString(9, draft.objectRef.id)
            draft.objectRef.version?.let { version -> it.setLong(10, version) } ?: it.setNull(10, Types.BIGINT)
            it.bindSchemaText(11, AuditJson.timestamp(draft.occurredAt))
            it.setString(12, draft.correlationId)
            it.setString(13, draft.outcome)
            it.setString(14, draft.reasonCode)
            it.setString(15, event.previousHash)
            it.setString(16, event.eventHash)
            it.setTimestamp(17, Timestamp.from(record.appendedAt))
            it.setString(18, draft.rulePackageId)
            it.setString(19, draft.rulePackageVersion)
            it.bindSchemaText(20, AuditJson.governanceText(draft.governance))
            it.bindSchemaText(21, AuditJson.driftText(draft.drift))
            it.bindSchemaText(22, AuditJson.policyChangeText(draft.policyChange))
            it.executeUpdate()
        }
    }

    private fun insertInstallation(connection: Connection, id: String, sequence: Long, record: AuditRecord) {
        connection.prepareStatement(
            "INSERT INTO blf_installation_audit_event (installation_id, sequence, audit_id, action, occurred_at, " +
                "correlation_id, outcome, previous_hash, event_hash, appended_at, payload) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
        ).use {
            val event = record.event
            val draft = event.draft
            it.setString(1, id)
            it.setLong(2, sequence)
            it.setObject(3, draft.auditId)
            it.setString(4, draft.action)
            it.bindSchemaText(5, AuditJson.timestamp(draft.occurredAt))
            it.setString(6, draft.correlationId)
            it.setString(7, draft.outcome)
            it.setString(8, event.previousHash)
            it.setString(9, event.eventHash)
            it.setTimestamp(10, Timestamp.from(record.appendedAt))
            it.bindSchemaText(11, CanonicalJson.write(AuditJson.installationPayload(draft)))
            it.executeUpdate()
        }
    }

    /** PostgreSQL leitet den Parametertyp aus der Zielspalte ab: Text, JSONB oder TIMESTAMPTZ. */
    private fun PreparedStatement.bindSchemaText(index: Int, value: String?) = setObject(index, value, Types.OTHER)
}
