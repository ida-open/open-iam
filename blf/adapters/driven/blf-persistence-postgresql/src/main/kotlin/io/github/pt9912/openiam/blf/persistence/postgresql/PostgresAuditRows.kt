package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditVerificationCheckpoint
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Timestamp
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

internal fun ResultSet.readAuditRecord(chain: PostgresAuditChain): AuditRecord = decodeAuditRow {
    decodeAuditRecord(chain, getObject("audit_id", UUID::class.java))
}

internal fun ResultSet.readAuditVerificationRecord(chain: PostgresAuditChain): AuditVerificationRecord {
    val auditId = getObject("audit_id", UUID::class.java)
    return try {
        AuditVerificationRecord.Readable(decodeAuditRecord(chain, auditId))
    } catch (_: RuntimeException) {
        AuditVerificationRecord.Damaged(auditId)
    }
}

private fun ResultSet.decodeAuditRecord(chain: PostgresAuditChain, auditId: UUID): AuditRecord {
    val tenantId = chain.tenantId
    val header = AuditJson.StoredHeader(
        tenantId = tenantId,
        installationId = if (tenantId == null) getString("installation_id") else null,
        auditId = auditId,
        action = getString("action"),
        occurredAt = readTime("occurred_at", "occurred_at_submillis", 1_000_000),
        correlationId = getString("correlation_id"),
        outcome = getString("outcome"),
    )
    val payload = getString("payload")
    val draft = if (tenantId != null) AuditJson.readTenantDraft(header, readTenantBody(), payload)
    else AuditJson.readInstallationDraft(header, payload)
    return AuditRecord(
        AuditEvent(draft, getString("previous_hash"), getString("event_hash")),
        readTime("appended_at", "appended_at_submicro", 1_000),
    )
}

private fun ResultSet.readTenantBody(): AuditJson.InstallationPayload {
    val encodedIds = getBoolean("ids_are_json")
    return AuditJson.InstallationPayload(
        actor = Actor(getString("actor_issuer"), readAuditId("actor_principal_id", encodedIds)),
        objectRef = ObjectRef(
            getString("object_kind"), getString("object_type_id"), readAuditId("object_id", encodedIds),
            getObject("object_version", Long::class.javaObjectType),
        ),
        reasonCode = getString("reason_code"),
        rulePackageId = getString("rule_package_id"),
        rulePackageVersion = getString("rule_package_version"),
        governance = AuditJson.readGovernance(getString("governance")),
        drift = AuditJson.readDrift(getString("drift")),
        policyChange = AuditJson.readPolicyChange(getString("policy_change")),
    )
}

private fun ResultSet.readAuditId(column: String, encoded: Boolean): String =
    getString(column).let { if (encoded) JsonReader.read(it) as String else it }

private fun ResultSet.readTime(column: String, remainderColumn: String, precisionNanos: Long): Instant {
    val time = when (val value = getObject(column)) {
        is Timestamp -> value.toInstant()
        is OffsetDateTime -> value.toInstant()
        is String -> Instant.parse(value)
        else -> error("Der Audit-Zeitpunkt fehlt")
    }
    val remainder = getLong(remainderColumn)
    require(remainder in 0 until precisionNanos) { "Die Audit-Zeitpräzision ist ungültig" }
    return time.plusNanos(remainder)
}

internal fun ResultSet.readAuditCheckpoint(chain: PostgresAuditChain): AuditCheckpoint = decodeAuditRow {
    decodeAuditCheckpoint(chain, getLong("sequence"))
}

internal fun ResultSet.readAuditVerificationCheckpoint(chain: PostgresAuditChain): AuditVerificationCheckpoint {
    val sequence = getLong("sequence")
    return try {
        AuditVerificationCheckpoint.Readable(decodeAuditCheckpoint(chain, sequence))
    } catch (_: RuntimeException) {
        AuditVerificationCheckpoint.Damaged(sequence)
    }
}

private fun ResultSet.decodeAuditCheckpoint(chain: PostgresAuditChain, sequence: Long): AuditCheckpoint =
    AuditCheckpoint(
        chain.tenantId, sequence, getObject("head_audit_id", UUID::class.java), getString("head_hash"),
        getString("anchor_hash"), readTime("signed_at", "signed_at_submicro", 1_000), getString("key_id"),
        getString("gap")?.let(::readAuditGap),
        getString("signature"),
    )

internal fun encodeAuditGap(gap: AuditGap): String = CanonicalJson.write(
    mapOf("fromSequence" to gap.fromSequence, "toSequence" to gap.toSequence,
        "from" to gap.from.toString(), "to" to gap.to.toString()),
)

private fun readAuditGap(text: String): AuditGap {
    val fields = JsonReader.read(text) as Map<*, *>
    return AuditGap(fields["fromSequence"] as Long, fields["toSequence"] as Long,
        Instant.parse(fields["from"] as String), Instant.parse(fields["to"] as String))
}

private inline fun <T> decodeAuditRow(decode: () -> T): T = try {
    decode()
} catch (_: RuntimeException) {
    throw SQLException("Die Audit-Zeile ist nicht lesbar")
}
