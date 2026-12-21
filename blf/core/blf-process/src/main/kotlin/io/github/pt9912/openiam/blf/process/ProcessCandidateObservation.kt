package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ObservedCandidateStepInputs
import io.github.pt9912.openiam.blf.api.ObservedProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.Step

/** Lokaler Befund der tatsächlich beobachteten direkten Lesung (SPEC-457 Nr. 5 d)). */
enum class CandidateObservationStatus { CONSISTENT, DIFFERENT, UNAVAILABLE }

/** Aufruflokale technische Diagnose und unabhängig beobachtete Attributkennungen. */
class CandidatePositionObservation(val status: CandidateObservationStatus, attributes: Set<String>) {
    val attributes: Set<String> = java.util.Set.copyOf(attributes)
}

class CandidateEvaluationResult(val inputs: CandidateStepInputs, val observation: CandidatePositionObservation)

/**
 * Tatsächlicher gebundener Auswertungsaufruf im Transaktionszusammenhang des Aufrufers. Die lokale Diagnose
 * prüft die technische Zuordnung; das reguläre Auswertungsergebnis behält seine bisherige Bedeutung.
 */
fun evaluateCandidateWithObservation(
    evaluation: ProcessCandidateEvaluation,
    tx: Transaction,
    tenantId: TenantId,
    reference: StepRef,
    boundStep: Step,
    subject: CandidateSubject,
    results: Map<String, Boolean>,
    correlationId: String,
): CandidateEvaluationResult {
    if (evaluation !is ObservedProcessCandidateEvaluation) {
        return CandidateEvaluationResult(
            evaluation.evaluate(tx, tenantId, reference, subject, results, correlationId),
            CandidatePositionObservation(CandidateObservationStatus.UNAVAILABLE, emptySet()),
        )
    }
    val observed = evaluation.evaluateObserved(tx, tenantId, reference, subject, results, correlationId)
    val consistent = reference.stepId == boundStep.stepId && subject.instance.tenantId == tenantId &&
        positionsAgree(boundStep, subject, observed)
    val status = if (consistent) CandidateObservationStatus.CONSISTENT else CandidateObservationStatus.DIFFERENT
    val attributes = buildSet {
        observed.ruleReads.orEmpty().mapTo(this) { it.attributeId }
        observed.fieldReads.values.forEach { reads -> reads.mapTo(this) { it.attributeId } }
    }
    return CandidateEvaluationResult(observed.inputs, CandidatePositionObservation(status, attributes))
}

private fun positionsAgree(step: Step, subject: CandidateSubject, observed: ObservedCandidateStepInputs): Boolean =
    when (step) {
        is Step.EvaluateRule -> observed.inputs.fieldDependencies.isEmpty() && observed.fieldReads.isEmpty() &&
            readsAgree(subject, observed.inputs.ruleDependencies, observed.ruleReads)
        is Step.ApplyCommand -> fieldsAgree(step, subject, observed)
        else -> false
    }

private fun fieldsAgree(
    step: Step.ApplyCommand, subject: CandidateSubject, observed: ObservedCandidateStepInputs,
): Boolean {
    val dependencies = observed.inputs.fieldDependencies
    val fields = observed.fieldReads
    return observed.inputs.ruleDependencies == null && observed.ruleReads == null &&
        dependencies.keys == step.fields.keys && fields.keys == step.fields.keys && step.fields.keys.all { field ->
            readsAgree(subject, dependencies[field], fields[field])
        }
}

private fun readsAgree(
    subject: CandidateSubject, declared: CandidateDependencies?, observed: List<CandidateRead>?,
): Boolean {
    if (declared == null || observed == null ||
        observed.map { it.attributeId }.toSet().size != observed.size) return false
    return observed.all { read ->
        read.attributeId != Expr.Attr.ID && read.typeId == subject.instance.typeId &&
            read.objectId == subject.instance.id &&
            read.version == (subject.positionVersions[read.attributeId] ?: subject.inputObjectVersion)
    } && declared.reads.toSet() == observed.toSet()
}

/** Die Diagnose fasst die tatsächlich ausgeführten Auswertungen eines Kandidaten zusammen. */
internal class CandidateObservationAccumulator {
    private var seen = false
    private var different = false
    private var unavailable = false
    private var directProfile = true
    private val attributes = mutableSetOf<String>()

    fun include(evaluated: CandidateEvaluationResult) {
        seen = true
        different = different || evaluated.observation.status == CandidateObservationStatus.DIFFERENT
        unavailable = unavailable || evaluated.observation.status == CandidateObservationStatus.UNAVAILABLE
        directProfile = directProfile && evaluated.inputs.ruleDependencies?.resultSteps.orEmpty().isEmpty() &&
            evaluated.inputs.fieldDependencies.values.all { it.resultSteps.isEmpty() }
        attributes += evaluated.observation.attributes
    }

    fun complete(reads: Set<String>): CandidatePositionObservation {
        val status = when {
            !seen || !directProfile -> CandidateObservationStatus.UNAVAILABLE
            different -> CandidateObservationStatus.DIFFERENT
            unavailable -> CandidateObservationStatus.UNAVAILABLE
            attributes != reads -> CandidateObservationStatus.DIFFERENT
            else -> CandidateObservationStatus.CONSISTENT
        }
        return CandidatePositionObservation(status, attributes)
    }
}
