package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import java.time.Instant
import java.util.UUID

/** Ereignis, das der Transaktionseigner nach fehlgeschlagenem Modellladen schreibt (SPEC-041 i), SPEC-442). */
fun RejectedStand.loadRejection(caller: Caller, reason: ErrorCode, occurredAt: Instant, auditId: UUID) = AuditEventDraft(
    tenantId = caller.tenantId, auditId = auditId, actor = Actor("system", "catalog"),
    action = "RULE_PACKAGE_CHANGE", objectRef = ObjectRef("RULE_PACKAGE", null, packageId, null),
    occurredAt = occurredAt, correlationId = caller.call.correlationId, outcome = "REJECTED",
    reasonCode = reason.name, ruleApproval = RuleApprovalChange(RuleApprovalTransition.LOADED, version, digest),
)
