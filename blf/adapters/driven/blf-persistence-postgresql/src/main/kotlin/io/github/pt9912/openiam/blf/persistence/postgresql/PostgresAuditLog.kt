package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.Timestamp
import java.sql.Types
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * Append sperrt den gewählten Kettenkopf bis zum Transaktionsende und speichert das von `seal` versiegelte Glied
 * mit dem neuen Kopf. Die einzige Kopfzeile der Installation bindet Kennung und Wurzel nach SPEC-354.
 * Audit-Gruppen und Installations-Payload tragen kanonischen JSON-Text nach SPEC-470 Nr. 4.
 */
class PostgresAuditLog(private val installationId: String? = null) : AuditLog {
    override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord {
        val chain = postgresAuditChain(tx, scope, installationId)
        val head = chain.lockHead()
        val record = seal(head.second)
        val draft = record.event.draft
        check(draft.tenantId == chain.tenantId && draft.installationId == chain.installationId) {
            "Ereignis gehört nicht zur Kette"
        }
        AuditJson.requireAppendable(draft)
        val sequence = head.first + 1
        val tenant = chain.tenantId
        if (tenant != null) {
            insertTenant(chain.connection, tenant.value, sequence, record)
        } else {
            insertInstallation(chain.connection, requireNotNull(chain.installationId), sequence, record)
        }
        chain.connection.prepareStatement(
            "UPDATE ${chain.headTable} SET sequence = ?, audit_id = ?, event_hash = ? WHERE ${chain.headKey}",
        ).use {
            it.bindHead(sequence, record)
            tenant?.let { tenantId -> it.setString(4, tenantId.value) }
            messmarke(PostgresMarke.AUDIT_HEAD_UPDATE) { it.executeUpdate() }
        }
        return record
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
                "governance, drift, policy_change, payload, occurred_at_submillis, appended_at_submicro, " +
                "ids_are_json) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
        ).use {
            val event = record.event
            val draft = event.draft
            it.setString(1, tenant)
            it.setLong(2, sequence)
            it.setObject(3, draft.auditId)
            it.setString(4, draft.actor.issuer)
            val encodeIds = '\u0000' in draft.actor.principalId || '\u0000' in draft.objectRef.id
            it.setString(5, encodeAuditId(draft.actor.principalId, encodeIds))
            it.setString(6, draft.action)
            it.setString(7, draft.objectRef.kind)
            it.setString(8, draft.objectRef.typeId)
            it.setString(9, encodeAuditId(draft.objectRef.id, encodeIds))
            draft.objectRef.version?.let { version -> it.setLong(10, version) } ?: it.setNull(10, Types.BIGINT)
            it.bindSchemaText(11, AuditJson.timestamp(draft.occurredAt))
            it.setString(12, draft.correlationId)
            it.setString(13, draft.outcome)
            it.setString(14, draft.reasonCode)
            it.setString(15, event.previousHash)
            it.setString(16, event.eventHash)
            it.setTimestamp(17, Timestamp.from(record.appendedAt.truncatedTo(ChronoUnit.MICROS)))
            it.setString(18, draft.rulePackageId)
            it.setString(19, draft.rulePackageVersion)
            it.bindSchemaText(20, AuditJson.storedGovernanceText(draft.governance))
            it.bindSchemaText(21, AuditJson.driftText(draft.drift))
            it.bindSchemaText(22, AuditJson.policyChangeText(draft.policyChange))
            it.bindSchemaText(23, AuditJson.storedTenantSupplement(draft))
            it.bindExactTimes(24, record)
            if (encodeIds) it.setBoolean(26, true) else it.setNull(26, Types.BOOLEAN)
            messmarke(PostgresMarke.AUDIT_INSERT) { it.executeUpdate() }
        }
    }

    private fun insertInstallation(connection: Connection, id: String, sequence: Long, record: AuditRecord) {
        connection.prepareStatement(
            "INSERT INTO blf_installation_audit_event (installation_id, sequence, audit_id, action, occurred_at, " +
                "correlation_id, outcome, previous_hash, event_hash, appended_at, payload, " +
                "occurred_at_submillis, appended_at_submicro) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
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
            it.setTimestamp(10, Timestamp.from(record.appendedAt.truncatedTo(ChronoUnit.MICROS)))
            it.bindSchemaText(11, CanonicalJson.write(AuditJson.storedInstallationPayload(draft)))
            it.bindExactTimes(12, record)
            messmarke(PostgresMarke.AUDIT_INSERT) { it.executeUpdate() }
        }
    }

    private fun encodeAuditId(value: String, encode: Boolean): String =
        if (encode) CanonicalJson.write(value) else value

    private fun PreparedStatement.bindExactTimes(index: Int, record: AuditRecord) {
        bindAuditTimeRemainder(index, record.event.draft.occurredAt, 1_000_000)
        bindAuditTimeRemainder(index + 1, record.appendedAt, 1_000)
    }

    /** PostgreSQL leitet den Parametertyp aus der Zielspalte ab: Text, JSONB oder TIMESTAMPTZ. */
    private fun PreparedStatement.bindSchemaText(index: Int, value: String?) = setObject(index, value, Types.OTHER)
}

internal fun PreparedStatement.bindAuditTimeRemainder(index: Int, time: Instant, precisionNanos: Int) {
    val remainder = time.nano % precisionNanos
    if (remainder == 0) setNull(index, Types.BIGINT) else setLong(index, remainder.toLong())
}
