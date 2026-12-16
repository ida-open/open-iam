package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditVerificationCheckpoint
import io.github.pt9912.openiam.blf.api.AuditVerificationRecord
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Timestamp
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

internal interface AuditRow {
    fun raw(column: String): Any?
    fun text(column: String): String?
    fun integer(column: String): Long
    fun flag(column: String): Boolean
    fun <T : Any> value(column: String, type: Class<T>): T?
}

internal class JdbcAuditRow(private val rows: ResultSet) : AuditRow {
    override fun raw(column: String): Any? = rows.getObject(column)
    override fun text(column: String): String? = rows.getString(column)
    override fun integer(column: String): Long = rows.getLong(column)
    override fun flag(column: String): Boolean = rows.getBoolean(column)
    override fun <T : Any> value(column: String, type: Class<T>): T? = rows.getObject(column, type)
}

internal fun AuditRow.readAuditRecord(tenantId: TenantId?): AuditRecord = decodeAuditRow {
    decodeAuditRecord(tenantId, auditId("audit_id"))
}

internal fun AuditRow.readAuditVerificationRecord(tenantId: TenantId?): AuditVerificationRecord {
    val auditId = auditId("audit_id")
    return try {
        AuditVerificationRecord.Readable(decodeAuditRecord(tenantId, auditId))
    } catch (_: RuntimeException) {
        AuditVerificationRecord.Damaged(auditId)
    }
}

private fun AuditRow.decodeAuditRecord(tenantId: TenantId?, auditId: UUID): AuditRecord {
    val header = AuditJson.StoredHeader(
        tenantId = tenantId,
        installationId = if (tenantId == null) text("installation_id") else null,
        auditId = auditId,
        action = requiredText("action"),
        occurredAt = readTime("occurred_at", "occurred_at_submillis", 1_000_000),
        correlationId = requiredText("correlation_id"),
        outcome = requiredText("outcome"),
    )
    val payload = requiredText("payload")
    val draft = if (tenantId != null) AuditJson.readTenantDraft(header, readTenantBody(), payload)
    else AuditJson.readInstallationDraft(header, payload)
    return AuditRecord(
        AuditEvent(draft, requiredText("previous_hash"), requiredText("event_hash")),
        readTime("appended_at", "appended_at_submicro", 1_000),
    )
}

private fun AuditRow.readTenantBody(): AuditJson.InstallationPayload {
    val encodedIds = flag("ids_are_json")
    return AuditJson.InstallationPayload(
        actor = Actor(requiredText("actor_issuer"), readAuditId("actor_principal_id", encodedIds)),
        objectRef = ObjectRef(
            requiredText("object_kind"), text("object_type_id"), readAuditId("object_id", encodedIds),
            value("object_version", Long::class.javaObjectType),
        ),
        reasonCode = text("reason_code"),
        rulePackageId = text("rule_package_id"),
        rulePackageVersion = text("rule_package_version"),
        governance = AuditJson.readGovernance(text("governance")),
        drift = AuditJson.readDrift(text("drift")),
        policyChange = AuditJson.readPolicyChange(text("policy_change")),
    )
}

private fun AuditRow.requiredText(column: String): String = checkNotNull(text(column))

private fun AuditRow.auditId(column: String): UUID = checkNotNull(value(column, UUID::class.java))

private fun AuditRow.readAuditId(column: String, encoded: Boolean): String =
    requiredText(column).let { if (encoded) JsonReader.read(it) as String else it }

private fun AuditRow.readTime(column: String, remainderColumn: String, precisionNanos: Long): Instant {
    val time = when (val value = raw(column)) {
        is Timestamp -> value.toInstant()
        is OffsetDateTime -> value.toInstant()
        is String -> Instant.parse(value)
        else -> error("Der Audit-Zeitpunkt fehlt")
    }
    val remainder = integer(remainderColumn)
    require(remainder in 0 until precisionNanos) { "Die Audit-Zeitpräzision ist ungültig" }
    return time.plusNanos(remainder)
}

internal fun AuditRow.readAuditCheckpoint(tenantId: TenantId?): AuditCheckpoint = decodeAuditRow {
    decodeAuditCheckpoint(tenantId, integer("sequence"))
}

internal fun AuditRow.readAuditVerificationCheckpoint(tenantId: TenantId?): AuditVerificationCheckpoint {
    val sequence = integer("sequence")
    return try {
        AuditVerificationCheckpoint.Readable(decodeAuditCheckpoint(tenantId, sequence))
    } catch (_: RuntimeException) {
        AuditVerificationCheckpoint.Damaged(sequence)
    }
}

private fun AuditRow.decodeAuditCheckpoint(tenantId: TenantId?, sequence: Long): AuditCheckpoint =
    AuditCheckpoint(
        tenantId, sequence, auditId("head_audit_id"), requiredText("head_hash"),
        requiredText("anchor_hash"), readTime("signed_at", "signed_at_submicro", 1_000), requiredText("key_id"),
        text("gap")?.let(::readAuditGap), requiredText("signature"),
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
