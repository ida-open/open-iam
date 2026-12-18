package io.github.pt9912.openiam.blf.process

/**
 * Entscheidungsgrundlage in der JVM-Form dieses Pakets. Sie trägt die Signaturen von [ProcessInstance.StepResult] für
 * schon übersetzte Verwender; [ProcessInstance.StepResult.processBasis] führt die Grundlage als
 * [io.github.pt9912.openiam.blf.api.ProcessDecisionBasis] mit denselben Feldern.
 */
data class ProcessDecisionBasis(
    val candidate: Candidate,
    val inputObjectVersion: Long,
    val ownOverlays: List<OwnOverlay>,
    val lockedObjectVersion: Long,
) {
    enum class Candidate { O, N }

    data class OwnOverlay(val version: Long, val attributeIds: List<String>)
}

internal fun ProcessDecisionBasis.api() = io.github.pt9912.openiam.blf.api.ProcessDecisionBasis(
    io.github.pt9912.openiam.blf.api.ProcessDecisionBasis.Candidate.valueOf(candidate.name),
    inputObjectVersion,
    ownOverlays.map { io.github.pt9912.openiam.blf.api.ProcessDecisionBasis.OwnOverlay(it.version, it.attributeIds) },
    lockedObjectVersion,
)

internal fun io.github.pt9912.openiam.blf.api.ProcessDecisionBasis.paketform() = ProcessDecisionBasis(
    ProcessDecisionBasis.Candidate.valueOf(candidate.name),
    inputObjectVersion,
    ownOverlays.map { ProcessDecisionBasis.OwnOverlay(it.version, it.attributeIds) },
    lockedObjectVersion,
)
