package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditOrganisationChange
import io.github.pt9912.openiam.blf.api.AuditPrincipalLink
import io.github.pt9912.openiam.blf.api.AuditPrincipalOpening
import io.github.pt9912.openiam.blf.api.AuditPseudonymizationRun
import io.github.pt9912.openiam.blf.api.AuditReferenceRemoval
import io.github.pt9912.openiam.blf.api.AuditReferenceRemovalEntry
import io.github.pt9912.openiam.blf.api.AuditReidentification
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.AuditZoneChange
import java.time.ZoneId

internal fun identityAuditSupplement(draft: AuditEventDraft, stored: Boolean): Map<String, Any> = auditFields(
    "organisation" to draft.organisation?.let(::organisationFields),
    "zoneChange" to draft.zoneChange?.let { mapOf("from" to it.from.id, "to" to it.to.id) },
    "principalLink" to draft.principalLink?.let { principalLinkFields(it, stored) },
    "principalOpening" to draft.principalOpening?.let { principalOpeningFields(it, stored) },
    "reidentification" to draft.reidentification?.let(::reidentificationFields),
    "pseudonymizationRun" to draft.pseudonymizationRun?.let(::pseudonymizationRunFields),
    "rightsChange" to draft.rightsChange?.let {
        mapOf("attributeIds" to it.attributeIds, "relationTypeIds" to it.relationTypeIds)
    },
    "referenceRemoval" to draft.referenceRemoval?.let { referenceRemovalFields(it, stored) },
)

private fun organisationFields(value: AuditOrganisationChange) = auditFields(
    "transition" to value.transition, "identityId" to value.identityId?.toString(),
    "unitId" to value.unitId?.toString(),
    "parentUnitId" to value.parentUnitId?.toString(), "previousParentUnitId" to value.previousParentUnitId?.toString(),
    "managerId" to value.managerId?.toString(), "previousManagerId" to value.previousManagerId?.toString(),
    "responsibleId" to value.responsibleId?.toString(),
    "previousResponsibleId" to value.previousResponsibleId?.toString(),
    "linkKind" to value.linkKind?.name, "relationTypeId" to value.relationTypeId,
    "linkSourceId" to value.linkSourceId?.toString(), "linkTargetId" to value.linkTargetId?.toString(),
    "sourceId" to value.sourceId?.toString(), "linkRef" to value.linkRef,
)

internal fun readOrganisation(value: Any) = readAuditFields(value) {
    AuditOrganisationChange(
        transition = text("transition"), identityId = optionalUuid("identityId"), unitId = optionalUuid("unitId"),
        parentUnitId = optionalUuid("parentUnitId"), previousParentUnitId = optionalUuid("previousParentUnitId"),
        managerId = optionalUuid("managerId"), previousManagerId = optionalUuid("previousManagerId"),
        responsibleId = optionalUuid("responsibleId"), previousResponsibleId = optionalUuid("previousResponsibleId"),
        linkKind = optionalCode("linkKind"), relationTypeId = optionalText("relationTypeId"),
        linkSourceId = optionalUuid("linkSourceId"), linkTargetId = optionalUuid("linkTargetId"),
        sourceId = optionalUuid("sourceId"), linkRef = optionalText("linkRef"),
    )
}

internal fun readZoneChange(value: Any) = readAuditFields(value) {
    AuditZoneChange(ZoneId.of(text("from")), ZoneId.of(text("to")))
}

private fun principalLinkFields(value: AuditPrincipalLink, stored: Boolean): Map<String, Any>? = when (value) {
    is AuditPrincipalLink.Change -> auditFields(
        "transition" to value.transition.name, "linkId" to value.linkId?.toString(),
        "requestId" to value.requestId?.toString(), "issuer" to value.issuer, "principalId" to value.principalId,
        "identityId" to value.identityId?.toString(), "previousIdentityId" to value.previousIdentityId?.toString(),
        "reopened" to value.reopened, "openingUntil" to value.openingUntil?.let { auditTime(it, stored) },
    )
    is AuditPrincipalLink.ContextRejected -> auditFields("identityId" to value.identityId?.toString())
        .takeIf { stored || it.isNotEmpty() }
}

internal fun readPrincipalLink(value: Any, action: String): AuditPrincipalLink = readAuditFields(value) {
    if (action == "IDENTITY_CONTEXT_REJECTED") {
        AuditPrincipalLink.ContextRejected(optionalUuid("identityId"))
    } else {
        AuditPrincipalLink.Change(
            code("transition"), optionalUuid("linkId"), optionalUuid("requestId"), optionalText("issuer"),
            optionalText("principalId"), optionalUuid("identityId"), optionalUuid("previousIdentityId"),
            optionalFlag("reopened"), optionalTime("openingUntil"),
        )
    }
}

private fun principalOpeningFields(value: AuditPrincipalOpening, stored: Boolean) = mapOf(
    "transition" to value.transition.name, "openingId" to value.openingId, "until" to auditTime(value.until, stored),
)

internal fun readPrincipalOpening(value: Any) = readAuditFields(value) {
    AuditPrincipalOpening(code("transition"), text("openingId"), time("until"))
}

private fun reidentificationFields(value: AuditReidentification) = auditFields(
    "phase" to value.phase.name, "purpose" to value.purpose.name, "attributeIds" to value.attributeIds,
    "grantId" to value.grantId?.toString(), "objectCount" to value.objectCount,
)

internal fun readReidentification(value: Any) = readAuditFields(value) {
    AuditReidentification(
        code("phase"), code("purpose"), texts("attributeIds"), optionalUuid("grantId"), optionalNumber("objectCount"),
    )
}

private fun pseudonymizationRunFields(value: AuditPseudonymizationRun) = auditFields(
    "runId" to value.runId.toString(), "processed" to value.processed, "total" to value.total,
    "unreadable" to value.unreadable,
)

internal fun readPseudonymizationRun(value: Any) = readAuditFields(value) {
    AuditPseudonymizationRun(uuid("runId"), number("processed"), optionalNumber("total"), optionalNumber("unreadable"))
}

internal fun readRightsChange(value: Any) = readAuditFields(value) {
    AuditRightsChange(texts("attributeIds"), texts("relationTypeIds"))
}

private fun referenceRemovalFields(value: AuditReferenceRemoval, stored: Boolean) = auditFields(
    "targetId" to value.targetId, "count" to value.count, "includeHeld" to value.includeHeld,
    "phase" to value.phase?.name, "keyId" to value.keyId, "accountRef" to value.accountRef,
    "references" to auditOptionalList(value.references, stored)?.map(::referenceRemovalEntryFields),
)

private fun referenceRemovalEntryFields(value: AuditReferenceRemovalEntry) = auditFields(
    "entryRef" to value.entryRef, "valueRef" to value.valueRef, "attribute" to value.attribute,
    "outcome" to value.outcome?.name,
)

internal fun readReferenceRemoval(value: Any) = readAuditFields(value) {
    AuditReferenceRemoval(
        text("targetId"), number("count"), flag("includeHeld"), optionalCode("phase"),
        optionalText("keyId"), optionalText("accountRef"), optionalList("references", ::readReferenceRemovalEntry),
    )
}

private fun readReferenceRemovalEntry(value: Any) = readAuditFields(value) {
    AuditReferenceRemovalEntry(text("entryRef"), text("valueRef"), optionalText("attribute"), optionalCode("outcome"))
}
