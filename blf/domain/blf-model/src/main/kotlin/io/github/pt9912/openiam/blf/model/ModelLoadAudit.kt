package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantId
import java.time.Instant
import java.util.UUID

/** Integritätsabweisung beim Laden eines regulären Regelpakets mit Bezug für das Audit nach SPEC-041 i). */
class RejectedRulePackageLoad(val rejectedStand: RejectedStand, code: ErrorCode) : BlfException(code) {
    constructor(stand: RuleStand, code: ErrorCode) : this(
        RejectedStand(stand.packageId, stand.version, stand.digest), code,
    )
}

/** Ereignis, das der Transaktionseigner nach fehlgeschlagenem Laden schreibt (SPEC-041 i), SPEC-442). */
fun RejectedStand.loadRejection(caller: Caller, reason: ErrorCode, occurredAt: Instant, auditId: UUID) =
    loadRejection(caller.tenantId, caller.call.correlationId, reason, occurredAt, auditId)

fun RejectedStand.loadRejection(
    tenant: TenantId, correlation: String, reason: ErrorCode, occurredAt: Instant, auditId: UUID,
) = AuditEventDraft(
    tenantId = tenant, auditId = auditId, actor = Actor("system", "catalog"),
    action = "RULE_PACKAGE_CHANGE", objectRef = ObjectRef("RULE_PACKAGE", null, packageId, null),
    occurredAt = occurredAt, correlationId = correlation, outcome = "REJECTED",
    reasonCode = reason.name, ruleApproval = RuleApprovalChange(RuleApprovalTransition.LOADED, version, digest),
)

/** Die Diagnose einer gescheiterten Audit-Transaktion führt den Code der Ladeabweisung. */
fun loadRejectionAuditUnavailable(code: ErrorCode): Nothing {
    loadAuditLog.log(System.Logger.Level.WARNING, "Audit der Ladeabweisung unverfügbar: {0}", code)
    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
}

private val loadAuditLog = System.getLogger("open-iam.rule-load")
