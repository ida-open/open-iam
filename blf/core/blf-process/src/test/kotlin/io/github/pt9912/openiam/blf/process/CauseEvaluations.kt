package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateStepInputsWithCauses
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ExpressionReadCauses
import io.github.pt9912.openiam.blf.api.ObservedProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.StandReadContribution
import io.github.pt9912.openiam.blf.api.StepCauseEvaluation
import io.github.pt9912.openiam.blf.api.StepEvaluation
import io.github.pt9912.openiam.blf.api.StepInputsWithCauses
import io.github.pt9912.openiam.blf.api.StepReadCauses
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.RulePackage
import io.github.pt9912.openiam.blf.model.Step
import java.util.UUID

/** Menge eines Stands ohne Handelnde. */
internal val NO_ACTOR = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())

internal fun RulePackage.stepOf(ref: StepRef): Step = processes.single { it.id == ref.definitionId }.step(ref.stepId)

/**
 * Vollständige Urheberausgabe zu [step] mit [causes] für `$id` des auslösenden Objekts, wenn der Schritt es liest; die
 * Ausdrücke lesen keinen weiteren Stand. `resultSteps` folgen [rule] und [fields].
 */
internal fun subjectReads(
    step: Step, rule: CandidateDependencies? = null, fields: Map<String, CandidateDependencies> = emptyMap(),
    causes: CauseSet = NO_ACTOR,
): StepReadCauses {
    val empty = StandReadContribution.KnownEmpty
    if (step is Step.EvaluateRule) return StepReadCauses(
        StandReadContribution.Causes(causes), ExpressionReadCauses(empty, rule?.resultSteps.orEmpty()),
    )
    val command = step as Step.ApplyCommand
    return StepReadCauses(
        if (command.fields.values.any(::reads)) StandReadContribution.Causes(causes) else empty,
        fields = command.fields.keys.associateWith { ExpressionReadCauses(empty, fields[it]?.resultSteps.orEmpty()) },
    )
}

private fun reads(expr: Expr): Boolean = expr is Expr.Attr || expr is Expr.Call && expr.args.any(::reads)

/** [evaluation] mit der Urheberausgabe [reads] je Schritt. */
internal fun withCauses(evaluation: StepEvaluation, reads: (StepRef) -> StepReadCauses): StepCauseEvaluation =
    object : StepCauseEvaluation, StepEvaluation by evaluation {
        override fun evaluateWithCauses(
            tx: Transaction, tenantId: TenantId, step: StepRef, subjectId: UUID?, results: Map<String, Boolean>,
            correlationId: String,
        ) = StepInputsWithCauses(evaluation.evaluate(tx, tenantId, step, subjectId, results, correlationId), reads(step))
    }

/** [evaluation] eines Kandidaten mit der Urheberausgabe [reads]; mit Positionsbeobachtung steht allein `observed`. */
internal fun withCandidateCauses(
    evaluation: ProcessCandidateEvaluation, reads: (StepRef, CandidateStepInputs) -> StepReadCauses,
): ProcessCandidateCauseEvaluation = if (evaluation is ObservedProcessCandidateEvaluation) {
    object : ProcessCandidateCauseEvaluation, ObservedProcessCandidateEvaluation by evaluation {
        override fun evaluateWithCauses(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): CandidateStepInputsWithCauses {
            val observed = evaluation.evaluateObserved(tx, tenantId, step, subject, results, correlationId)
            return CandidateStepInputsWithCauses(null, observed, reads(step, observed.inputs))
        }
    }
} else {
    object : ProcessCandidateCauseEvaluation, ProcessCandidateEvaluation by evaluation {
        override fun evaluateWithCauses(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): CandidateStepInputsWithCauses {
            val inputs = evaluation.evaluate(tx, tenantId, step, subject, results, correlationId)
            return CandidateStepInputsWithCauses(inputs, null, reads(step, inputs))
        }
    }
}
