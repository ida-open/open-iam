package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditAccountRelease
import io.github.pt9912.openiam.blf.api.AuditAccountSearchValue
import io.github.pt9912.openiam.blf.api.AuditBindingChange
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditInventory
import io.github.pt9912.openiam.blf.api.AuditReleasedField
import io.github.pt9912.openiam.blf.api.AuditSingleHolderChange
import io.github.pt9912.openiam.blf.api.AuditSourceChange
import io.github.pt9912.openiam.blf.api.AuditSourceHoldReason
import io.github.pt9912.openiam.blf.api.AuditSourceRun
import io.github.pt9912.openiam.blf.api.AuditTargetChange
import io.github.pt9912.openiam.blf.api.AuditTargetSetting
import java.util.Base64

internal fun sourceTargetAuditSupplement(draft: AuditEventDraft, stored: Boolean): Map<String, Any> = auditFields(
    "source" to draft.source?.let(::sourceFields),
    "sourceRun" to draft.sourceRun?.let { sourceRunFields(it, stored) },
    "inventory" to draft.inventory?.let(::inventoryFields),
    "targetSetting" to draft.targetSetting?.let { mapOf("enabled" to it.enabled) },
    "targetChange" to draft.targetChange?.let(::targetChangeFields),
    "bindingChange" to draft.bindingChange?.let(::bindingChangeFields),
    "accountRelease" to draft.accountRelease?.let { mapOf("targetIds" to it.targetIds) },
)

private fun sourceFields(value: AuditSourceChange) = auditFields(
    "sourceId" to value.sourceId.toString(), "runId" to value.runId.toString(),
    "releasedBy" to value.releasedBy?.let { mapOf("issuer" to it.issuer, "principalId" to it.principalId) },
)

internal fun readSource(value: Any) = readAuditFields(value) {
    AuditSourceChange(uuid("sourceId"), uuid("runId"), optional("releasedBy", ::readSourceActor))
}

private fun readSourceActor(value: Any) = readAuditFields(value) { Actor(text("issuer"), text("principalId")) }

private fun sourceRunFields(value: AuditSourceRun, stored: Boolean) = auditFields(
    "transition" to value.transition, "state" to value.state.name,
    "holdReasons" to auditOptionalList(value.holdReasons, stored)?.map(::holdReasonFields),
    "counts" to value.counts?.takeIf { stored || it.isNotEmpty() },
)

private fun holdReasonFields(value: AuditSourceHoldReason) = mapOf(
    "reason" to value.reason.name, "affected" to value.affected, "base" to value.base,
    "percent" to value.percent, "minimum" to value.minimum,
)

internal fun readSourceRun(value: Any) = readAuditFields(value) {
    AuditSourceRun(
        text("transition"), code("state"), optionalList("holdReasons", ::readHoldReason),
        optional("counts") { auditObject(it).mapValues { (_, count) -> count as Long } },
    )
}

private fun readHoldReason(value: Any) = readAuditFields(value) {
    AuditSourceHoldReason(code("reason"), number("affected"), number("base"),
        Math.toIntExact(number("percent")), Math.toIntExact(number("minimum")))
}

private fun inventoryFields(value: AuditInventory) = auditFields(
    "transition" to value.transition, "targetId" to value.targetId, "identityId" to value.identityId?.toString(),
    "exemptionId" to value.exemptionId?.toString(), "accountRef" to value.accountRef?.let(::accountRefText),
)

private fun accountRefText(value: AuditAccountSearchValue): String =
    Base64.getUrlEncoder().withoutPadding().encodeToString(value.toByteArray())

private fun readAccountRef(value: Any): AuditAccountSearchValue {
    val text = value as String
    val accountRef = AuditAccountSearchValue(Base64.getUrlDecoder().decode(text))
    require(accountRefText(accountRef) == text) { "Audit-Suchwert hat keine kanonische Form" }
    return accountRef
}

internal fun readInventory(value: Any) = readAuditFields(value) {
    AuditInventory(text("transition"), text("targetId"), optionalUuid("identityId"), optionalUuid("exemptionId"),
        optional("accountRef", ::readAccountRef))
}

internal fun readTargetSetting(value: Any) = readAuditFields(value) { AuditTargetSetting(flag("enabled")) }

private fun targetChangeFields(value: AuditTargetChange) = auditFields(
    "transition" to value.transition, "changeId" to value.changeId?.toString(),
    "derivationId" to value.derivationId?.toString(), "subjectId" to value.subjectId?.toString(),
    "state" to value.state,
    "releasedFields" to value.releasedFields?.map { mapOf("sourceTypeId" to it.sourceTypeId, "field" to it.field) },
)

internal fun readTargetChange(value: Any) = readAuditFields(value) {
    AuditTargetChange(text("transition"), optionalUuid("changeId"), optionalUuid("derivationId"),
        optionalUuid("subjectId"), optionalText("state"), optionalList("releasedFields", ::readReleasedField))
}

private fun readReleasedField(value: Any) =
    readAuditFields(value) { AuditReleasedField(text("sourceTypeId"), text("field")) }

private fun bindingChangeFields(value: AuditBindingChange) = mapOf(
    "added" to value.added, "removed" to value.removed, "changed" to value.changed,
    "singleHolder" to value.singleHolder.map(::singleHolderFields),
)

private fun singleHolderFields(value: AuditSingleHolderChange) = auditFields(
    "bindingId" to value.bindingId, "targetId" to value.targetId, "objectClass" to value.objectClass,
    "change" to value.change.name, "justification" to value.justification,
)

internal fun readBindingChange(value: Any) = readAuditFields(value) {
    AuditBindingChange(texts("added"), texts("removed"), texts("changed"), list("singleHolder", ::readSingleHolder))
}

private fun readSingleHolder(value: Any) = readAuditFields(value) {
    AuditSingleHolderChange(text("bindingId"), text("targetId"), text("objectClass"), code("change"),
        optionalText("justification"))
}

internal fun readAccountRelease(value: Any) = readAuditFields(value) { AuditAccountRelease(texts("targetIds")) }
