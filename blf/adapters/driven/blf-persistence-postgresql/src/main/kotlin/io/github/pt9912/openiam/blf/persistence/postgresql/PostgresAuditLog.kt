package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.sql.PreparedStatement
import java.sql.Timestamp
import java.sql.Types
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * Append sperrt den gewählten Kettenkopf bis zum Transaktionsende und speichert das von `seal` versiegelte Glied
 * mit dem neuen Kopf. Gehört das Ereignis aus `seal` nicht zur Kette, endet Append mit [ScopeViolation], bevor es
 * schreibt (SPEC-441 Nr. 7). Die einzige Kopfzeile der Installation bindet Kennung und Wurzel nach SPEC-354.
 * Audit-Gruppen und Installations-Payload tragen kanonischen JSON-Text nach SPEC-470 Nr. 4.
 */
class PostgresAuditLog internal constructor(
    private val installationId: String?,
    private val openAccess: (Transaction, TransactionScope, String?) -> AuditAppendAccess,
) : AuditLog {
    constructor(installationId: String? = null) : this(
        installationId, { tx, scope, id -> JdbcAuditAppendAccess(postgresAuditChain(tx, scope, id)) },
    )

    constructor() : this(null)

    override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord {
        val chain = openAccess(tx, scope, installationId)
        val (previousSequence, head) = chain.lockHead()
        val record = seal(head)
        val draft = record.event.draft
        if (draft.tenantId != chain.tenantId || draft.installationId != chain.installationId) throw ScopeViolation()
        AuditJson.requireAppendable(draft)
        val sequence = previousSequence + 1
        val tenantValues = chain.tenantId?.let { tenantValues(draft) }
        val payload = if (tenantValues != null) AuditJson.storedTenantSupplement(draft)
        else CanonicalJson.write(AuditJson.storedInstallationPayload(draft))
        chain.insert(AuditAppendValues(sequence, record, AuditJson.timestamp(draft.occurredAt), payload, tenantValues))
        chain.advanceHead(sequence, AuditHead(draft.auditId, record.event.eventHash))
        return record
    }

    private fun tenantValues(draft: AuditEventDraft): AuditTenantAppendValues {
        val encodeIds = '\u0000' in draft.actor.principalId || '\u0000' in draft.objectRef.id
        return AuditTenantAppendValues(
            encodeAuditId(draft.actor.principalId, encodeIds),
            encodeAuditId(draft.objectRef.id, encodeIds),
            encodeIds,
            AuditJson.storedGovernanceText(draft.governance),
            AuditJson.driftText(draft.drift),
            AuditJson.policyChangeText(draft.policyChange),
        )
    }

    private fun encodeAuditId(value: String, encode: Boolean): String =
        if (encode) CanonicalJson.write(value) else value
}

internal interface AuditAppendAccess {
    val tenantId: TenantId?
    val installationId: String?
    fun lockHead(): Pair<Long, AuditHead>
    fun insert(values: AuditAppendValues)
    fun advanceHead(sequence: Long, head: AuditHead)
}

internal data class AuditAppendValues(
    val sequence: Long,
    val record: AuditRecord,
    val occurredAtColumn: String,
    val payload: String?,
    val tenantValues: AuditTenantAppendValues?,
)

internal data class AuditTenantAppendValues(
    val actorPrincipalId: String,
    val objectId: String,
    val idsAreJson: Boolean,
    val governance: String?,
    val drift: String?,
    val policyChange: String?,
)

private class JdbcAuditAppendAccess(private val chain: PostgresAuditChain) : AuditAppendAccess {
    override val tenantId: TenantId? get() = chain.tenantId
    override val installationId: String? get() = chain.installationId

    override fun lockHead(): Pair<Long, AuditHead> = chain.lockHead()

    override fun insert(values: AuditAppendValues) {
        val tenant = tenantId
        if (tenant != null) insertTenant(tenant.value, values)
        else insertInstallation(requireNotNull(installationId), values)
    }

    override fun advanceHead(sequence: Long, head: AuditHead) {
        chain.connection.prepareStatement(
            "UPDATE ${chain.headTable} SET sequence = ?, audit_id = ?, event_hash = ? WHERE ${chain.headKey}",
        ).use {
            it.setLong(1, sequence)
            it.setObject(2, head.auditId)
            it.setString(3, head.eventHash)
            chain.bindTenant(it, 4)
            messmarke(PostgresMarke.AUDIT_HEAD_UPDATE) { it.executeUpdate() }
        }
    }

    private fun insertTenant(tenant: String, values: AuditAppendValues) {
        val tenantValues = requireNotNull(values.tenantValues)
        chain.connection.prepareStatement(
            "INSERT INTO blf_audit (tenant_id, sequence, audit_id, actor_issuer, actor_principal_id, action, " +
                "object_kind, object_type_id, object_id, object_version, occurred_at, correlation_id, outcome, " +
                "reason_code, previous_hash, event_hash, appended_at, rule_package_id, rule_package_version, " +
                "governance, drift, policy_change, payload, occurred_at_submillis, appended_at_submicro, " +
                "ids_are_json) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
        ).use {
            val record = values.record
            val event = record.event
            val draft = event.draft
            it.setString(1, tenant)
            it.setLong(2, values.sequence)
            it.setObject(3, draft.auditId)
            it.setString(4, draft.actor.issuer)
            it.setString(5, tenantValues.actorPrincipalId)
            it.setString(6, draft.action)
            it.setString(7, draft.objectRef.kind)
            it.setString(8, draft.objectRef.typeId)
            it.setString(9, tenantValues.objectId)
            draft.objectRef.version?.let { version -> it.setLong(10, version) } ?: it.setNull(10, Types.BIGINT)
            it.bindSchemaText(11, values.occurredAtColumn)
            it.setString(12, draft.correlationId)
            it.setString(13, draft.outcome)
            it.setString(14, draft.reasonCode)
            it.setString(15, event.previousHash)
            it.setString(16, event.eventHash)
            it.setTimestamp(17, Timestamp.from(record.appendedAt.truncatedTo(ChronoUnit.MICROS)))
            it.setString(18, draft.rulePackageId)
            it.setString(19, draft.rulePackageVersion)
            it.bindSchemaText(20, tenantValues.governance)
            it.bindSchemaText(21, tenantValues.drift)
            it.bindSchemaText(22, tenantValues.policyChange)
            it.bindSchemaText(23, values.payload)
            it.bindExactTimes(24, record)
            if (tenantValues.idsAreJson) it.setBoolean(26, true) else it.setNull(26, Types.BOOLEAN)
            messmarke(PostgresMarke.AUDIT_INSERT) { it.executeUpdate() }
        }
    }

    private fun insertInstallation(id: String, values: AuditAppendValues) {
        chain.connection.prepareStatement(
            "INSERT INTO blf_installation_audit_event (installation_id, sequence, audit_id, action, occurred_at, " +
                "correlation_id, outcome, previous_hash, event_hash, appended_at, payload, " +
                "occurred_at_submillis, appended_at_submicro) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
        ).use {
            val record = values.record
            val event = record.event
            val draft = event.draft
            it.setString(1, id)
            it.setLong(2, values.sequence)
            it.setObject(3, draft.auditId)
            it.setString(4, draft.action)
            it.bindSchemaText(5, values.occurredAtColumn)
            it.setString(6, draft.correlationId)
            it.setString(7, draft.outcome)
            it.setString(8, event.previousHash)
            it.setString(9, event.eventHash)
            it.setTimestamp(10, Timestamp.from(record.appendedAt.truncatedTo(ChronoUnit.MICROS)))
            it.bindSchemaText(11, values.payload)
            it.bindExactTimes(12, record)
            messmarke(PostgresMarke.AUDIT_INSERT) { it.executeUpdate() }
        }
    }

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
