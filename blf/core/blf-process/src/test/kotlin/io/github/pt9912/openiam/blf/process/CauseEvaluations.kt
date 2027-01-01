package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateNodeReads
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateStepInputsWithCauses
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ExpressionReadCauses
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObservedProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.ProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.RecordedFieldInputs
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
import io.github.pt9912.openiam.blf.model.attributeNodes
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

/** Lesungen der `attr`-Knoten je Feld eines Befehls [step] am Kandidaten; [paths] nennt die Endobjekte eines Pfads. */
internal fun nodeReads(
    step: Step, candidate: CandidateSubject, paths: (List<String>) -> List<ObjectInstance> = { emptyList() },
): Map<String, List<CandidateNodeReads>> = (step as? Step.ApplyCommand)?.fields.orEmpty().mapValues { (_, expr) ->
    expr.attributeNodes().map { (path, attr) ->
        val instance = candidate.instance
        CandidateNodeReads(path, if (attr.path.isNotEmpty()) {
            paths(attr.path).map { CandidateRead(it.typeId, it.id, it.version, attr.name) }
        } else listOf(CandidateRead(
            instance.typeId, instance.id, candidate.positionVersions[attr.name] ?: candidate.inputObjectVersion, attr.name,
        )))
    }
}

/** Erneute Auswertung eines Felds auf gespeicherten Eingaben. */
internal typealias RecordedEvaluation = (StepRef, String, RecordedFieldInputs) -> ObjectValue

/** Eingänge berechneter Attribute nach den aktiven Ständen. */
internal typealias CalculationInputs = (Transaction, TenantId, String, Set<String>) -> Set<String>

/**
 * [evaluation] eines Kandidaten mit der Urheberausgabe [reads]; mit Positionsbeobachtung steht allein `observed`.
 * [nodes] nennt die Lesungen je Knoten, [recorded] wertet gespeicherte Eingaben aus. [calculated] nennt die Eingänge
 * berechneter Attribute, ohne Angabe wie ein Graph ohne Regeln.
 */
internal fun withCandidateCauses(
    evaluation: ProcessCandidateEvaluation,
    nodes: (StepRef, CandidateSubject) -> Map<String, List<CandidateNodeReads>> = { _, _ -> emptyMap() },
    recorded: RecordedEvaluation = { _, _, _ -> error("nicht gebraucht") },
    calculated: CalculationInputs = { _, _, _, attributeIds -> attributeIds },
    reads: (StepRef, CandidateStepInputs) -> StepReadCauses,
): ProcessCandidateCauseEvaluation = if (evaluation is ObservedProcessCandidateEvaluation) {
    object : ProcessCandidateCauseEvaluation, ObservedProcessCandidateEvaluation by evaluation {
        override fun evaluateWithCauses(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): CandidateStepInputsWithCauses {
            val observed = evaluation.evaluateObserved(tx, tenantId, step, subject, results, correlationId)
            return CandidateStepInputsWithCauses(
                null, observed, reads(step, observed.inputs), nodes(step, subject),
            )
        }

        override fun evaluateRecorded(
            tx: Transaction, tenantId: TenantId, step: StepRef, field: String, inputs: RecordedFieldInputs,
        ) = recorded(step, field, inputs)

        override fun calculationInputs(
            tx: Transaction, tenantId: TenantId, typeId: String, attributeIds: Set<String>,
        ) = calculated(tx, tenantId, typeId, attributeIds)
    }
} else {
    object : ProcessCandidateCauseEvaluation, ProcessCandidateEvaluation by evaluation {
        override fun evaluateWithCauses(
            tx: Transaction, tenantId: TenantId, step: StepRef, subject: CandidateSubject,
            results: Map<String, Boolean>, correlationId: String,
        ): CandidateStepInputsWithCauses {
            val inputs = evaluation.evaluate(tx, tenantId, step, subject, results, correlationId)
            return CandidateStepInputsWithCauses(inputs, null, reads(step, inputs), nodes(step, subject))
        }

        override fun evaluateRecorded(
            tx: Transaction, tenantId: TenantId, step: StepRef, field: String, inputs: RecordedFieldInputs,
        ) = recorded(step, field, inputs)

        override fun calculationInputs(
            tx: Transaction, tenantId: TenantId, typeId: String, attributeIds: Set<String>,
        ) = calculated(tx, tenantId, typeId, attributeIds)
    }
}
