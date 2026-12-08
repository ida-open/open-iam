package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.AllowlistChange
import io.github.pt9912.openiam.blf.api.AuditApprovalSigner
import io.github.pt9912.openiam.blf.api.AuditChainMaintenance
import io.github.pt9912.openiam.blf.api.AuditDecisionJustification
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditRetentionRange
import io.github.pt9912.openiam.blf.api.CalculationConfirmation
import io.github.pt9912.openiam.blf.api.IssuerRejectionSummary
import io.github.pt9912.openiam.blf.api.LifecycleChange
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.TenantChange

internal fun coreAuditSupplement(draft: AuditEventDraft, stored: Boolean): Map<String, Any> = auditFields(
    "decisionId" to draft.decisionId?.toString(),
    "evaluations" to auditOptionalList(draft.evaluations, stored)?.map(::evaluationFields),
    "lifecycle" to draft.lifecycle?.let { lifecycleFields(it, stored) },
    "tenantChange" to draft.tenantChange?.let(::tenantChangeFields),
    "allowlistChange" to draft.allowlistChange?.let(::allowlistFields),
    "ruleApproval" to draft.ruleApproval?.let(::ruleApprovalFields),
    "archiveChange" to draft.archiveChange?.let(::justificationFields),
    "messagingChange" to draft.messagingChange?.let(::justificationFields),
    "chainMaintenance" to draft.chainMaintenance?.let { chainMaintenanceFields(it, stored) },
    "rejectionSummary" to draft.rejectionSummary?.let { rejectionSummaryFields(it, stored) },
    "confirmation" to draft.confirmation?.let { mapOf("attributeId" to it.attributeId) },
)

private fun evaluationFields(value: AuditEvaluation) = auditFields(
    "packageId" to value.packageId, "rulePackageVersion" to value.rulePackageVersion,
    "decisionId" to value.decisionId?.toString(), "matchedRuleIds" to value.matchedRuleIds,
)

internal fun readEvaluation(value: Any) = readAuditFields(value) {
    AuditEvaluation(text("packageId"), text("rulePackageVersion"), optionalUuid("decisionId"), texts("matchedRuleIds"))
}

private fun lifecycleFields(value: LifecycleChange, stored: Boolean) = auditFields(
    "transition" to value.transition.name, "toState" to value.toState.name, "trigger" to value.trigger.name,
    "fromState" to value.fromState?.name, "fromReason" to value.fromReason?.name, "toReason" to value.toReason?.name,
    "returnDate" to value.returnDate?.toString(), "entryDate" to value.entryDate?.toString(),
    "exitDate" to value.exitDate?.toString(), "rejoinDate" to value.rejoinDate?.toString(),
    "deleteSkippedTargets" to auditOptionalList(value.deleteSkippedTargets, stored), "sourceId" to value.sourceId,
)

internal fun readLifecycle(value: Any) = readAuditFields(value) {
    LifecycleChange(
        transition = code("transition"), toState = code("toState"), trigger = code("trigger"),
        fromState = optionalCode("fromState"), fromReason = optionalCode("fromReason"),
        toReason = optionalCode("toReason"), returnDate = optionalDate("returnDate"),
        entryDate = optionalDate("entryDate"), exitDate = optionalDate("exitDate"),
        rejoinDate = optionalDate("rejoinDate"), deleteSkippedTargets = optionalTexts("deleteSkippedTargets"),
        sourceId = optionalText("sourceId"),
    )
}

private fun tenantChangeFields(value: TenantChange) = auditFields(
    "transition" to value.transition.name, "toState" to value.toState.name, "fromState" to value.fromState?.name,
)

internal fun readTenantChange(value: Any) = readAuditFields(value) {
    TenantChange(transition = code("transition"), toState = code("toState"), fromState = optionalCode("fromState"))
}

private fun allowlistFields(value: AllowlistChange) = mapOf(
    "addedKeyIds" to value.addedKeyIds, "removedKeyIds" to value.removedKeyIds, "changedKeyIds" to value.changedKeyIds,
)

internal fun readAllowlistChange(value: Any) = readAuditFields(value) {
    AllowlistChange(texts("addedKeyIds"), texts("removedKeyIds"), texts("changedKeyIds"))
}

private fun ruleApprovalFields(value: RuleApprovalChange) = auditFields(
    "transition" to value.transition.name, "version" to value.version, "digest" to value.digest,
    "author" to value.author?.let(::signerFields), "approver" to value.approver?.let(::signerFields),
)

private fun signerFields(value: AuditApprovalSigner) = mapOf(
    "issuer" to value.issuer, "principalId" to value.principalId, "keyId" to value.keyId,
)

internal fun readRuleApproval(value: Any) = readAuditFields(value) {
    RuleApprovalChange(
        code("transition"), text("version"), text("digest"),
        optional("author", ::readSigner), optional("approver", ::readSigner),
    )
}

private fun readSigner(value: Any) = readAuditFields(value) {
    AuditApprovalSigner(text("issuer"), text("principalId"), text("keyId"))
}

private fun justificationFields(value: AuditDecisionJustification) = mapOf("justification" to value.justification)

internal fun readJustification(value: Any) =
    readAuditFields(value) { AuditDecisionJustification(text("justification")) }

private fun chainMaintenanceFields(value: AuditChainMaintenance, stored: Boolean) = auditFields(
    "transferred" to value.transferred?.let { retentionRangeFields(it, stored) },
    "removed" to value.removed?.let { retentionRangeFields(it, stored) },
    "lastRemovedHash" to value.lastRemovedHash, "restoreId" to value.restoreId,
    "gap" to value.gap?.let { gapFields(it, stored) }, "headAuditId" to value.headAuditId?.toString(),
)

internal fun readChainMaintenance(value: Any) = readAuditFields(value) {
    AuditChainMaintenance(
        optional("transferred", ::readRetentionRange), optional("removed", ::readRetentionRange),
        optionalText("lastRemovedHash"), optionalText("restoreId"), optional("gap", ::readGap),
        optionalUuid("headAuditId"),
    )
}

private fun retentionRangeFields(value: AuditRetentionRange, stored: Boolean) = mapOf(
    "count" to value.count, "from" to auditTime(value.from, stored), "to" to auditTime(value.to, stored),
)

private fun readRetentionRange(value: Any) = readAuditFields(value) {
    AuditRetentionRange(number("count"), time("from"), time("to"))
}

private fun gapFields(value: AuditGap, stored: Boolean) = mapOf(
    "fromSequence" to value.fromSequence, "toSequence" to value.toSequence,
    "from" to auditTime(value.from, stored), "to" to auditTime(value.to, stored),
)

private fun readGap(value: Any) = readAuditFields(value) {
    AuditGap(number("fromSequence"), number("toSequence"), time("from"), time("to"))
}

private fun rejectionSummaryFields(value: IssuerRejectionSummary, stored: Boolean) = mapOf(
    "count" to value.count, "from" to auditTime(value.from, stored), "to" to auditTime(value.to, stored),
)

internal fun readRejectionSummary(value: Any) = readAuditFields(value) {
    IssuerRejectionSummary(number("count"), time("from"), time("to"))
}

internal fun readConfirmation(value: Any) = readAuditFields(value) { CalculationConfirmation(text("attributeId")) }
