package io.github.pt9912.openiam.blf.api

import java.util.UUID

/**
 * `processSelection` eines `PROCESS_STEP_SELECTION` (SPEC-123, „Auswahl eines Prozessschritts“): Kennungen, Versionen
 * und Grund der Auswahl, ohne Attributwerte, Urheberlisten oder gelesene Bedingungen.
 */
data class AuditProcessSelection @JvmOverloads constructor(
    val stepId: String,
    val basisReason: Reason,
    val eventObjectVersion: Long? = null,
    val lockedObjectVersion: Long? = null,
    val candidate: ProcessDecisionBasis.Candidate? = null,
    val branchStepId: String? = null,
    val followUpInstanceId: UUID? = null,
    val rejectedCode: String? = null,
    val omitted: Boolean = false,
) {
    enum class Reason {
        FOREIGN_CHANGE, ADDED_IDENTITY, OWN_ADVANTAGE_FALLBACK, RETURN_LIMIT, BRANCH_CHANGE, PROVENANCE_MISSING,
        UNDETERMINED_ATTRIBUTE, REVOKED_IN_DOUBT, REJECTED_FALLBACK,
    }
}

/**
 * `processSelection` steht allein bei `PROCESS_STEP_SELECTION` in der Kette des Mandanten, mit `objectRef` der Art
 * `PROCESS_INSTANCE`. `EXECUTED` nennt beide Versionen und den Kandidaten; `REJECTED` nennt `EVALUATION_ERROR` mit
 * `PROVENANCE_MISSING` und keinen Kandidaten. `UNDETERMINED_ATTRIBUTE` und `REVOKED_IN_DOUBT` nennen
 * allein eine Wahl von O.
 */
internal fun AuditEventDraft.checkProcessSelection() {
    val selection = processSelection ?: return
    require(action == PROCESS_STEP_SELECTION) { "processSelection gehört zu PROCESS_STEP_SELECTION" }
    val missing = selection.basisReason == AuditProcessSelection.Reason.PROVENANCE_MISSING
    require(tenantId != null && objectRef.kind == "PROCESS_INSTANCE") {
        "PROCESS_STEP_SELECTION bezeichnet eine Prozessinstanz des Mandanten"
    }
    require(
        selection.basisReason !in setOf(AuditProcessSelection.Reason.UNDETERMINED_ATTRIBUTE,
            AuditProcessSelection.Reason.REVOKED_IN_DOUBT) ||
            selection.candidate == ProcessDecisionBasis.Candidate.O,
    ) { "${selection.basisReason} nennt eine Wahl von O" }
    selection.checkRejection()
    when (outcome) {
        "EXECUTED" -> require(
            selection.eventObjectVersion != null && selection.lockedObjectVersion != null &&
                selection.candidate != null && !missing,
        ) { "Eine bestätigte Auswahl nennt beide Versionen und den Kandidaten" }
        "REJECTED" -> require(
            reasonCode == ErrorCode.EVALUATION_ERROR.name && selection.candidate == null && missing,
        ) { "Fehlende Herkunft nennt EVALUATION_ERROR, PROVENANCE_MISSING und keinen Kandidaten" }
        else -> throw IllegalArgumentException("PROCESS_STEP_SELECTION ist EXECUTED oder REJECTED")
    }
}

private fun AuditProcessSelection.checkRejection() {
    val fallback = basisReason == AuditProcessSelection.Reason.REJECTED_FALLBACK
    require(!fallback || candidate == ProcessDecisionBasis.Candidate.O)
    require(fallback || rejectedCode == null)
    require(!omitted || fallback || basisReason == AuditProcessSelection.Reason.RETURN_LIMIT &&
        candidate == ProcessDecisionBasis.Candidate.O)
}

private const val PROCESS_STEP_SELECTION = "PROCESS_STEP_SELECTION"
