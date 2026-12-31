package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditProcessSelection

/** `processSelection` im Ergänzungsteil (SPEC-123); ohne Feld entfällt der Schlüssel, ein fehlendes Teilfeld ebenso. */
internal fun processAuditSupplement(draft: AuditEventDraft): Map<String, Any> = auditFields(
    "processSelection" to draft.processSelection?.let(::processSelectionFields),
)

private fun processSelectionFields(value: AuditProcessSelection) = auditFields(
    "stepId" to value.stepId,
    "eventObjectVersion" to value.eventObjectVersion,
    "lockedObjectVersion" to value.lockedObjectVersion,
    "candidate" to value.candidate?.name,
    "branchStepId" to value.branchStepId,
    "followUpInstanceId" to value.followUpInstanceId?.toString(),
    "basisReason" to value.basisReason.name,
    "rejectedCode" to value.rejectedCode,
    "omitted" to true.takeIf { value.omitted },
)

internal fun readProcessSelection(value: Any) = readAuditFields(value) {
    AuditProcessSelection(
        text("stepId"), code("basisReason"), optionalNumber("eventObjectVersion"),
        optionalNumber("lockedObjectVersion"), optionalCode("candidate"), optionalText("branchStepId"),
        optionalUuid("followUpInstanceId"), optionalText("rejectedCode"),
        optionalFlag("omitted")?.also { require(it) } ?: false,
    )
}
