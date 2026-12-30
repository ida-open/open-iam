package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ExpressionReadCauses
import io.github.pt9912.openiam.blf.api.StandReadContribution
import io.github.pt9912.openiam.blf.api.StepReadCauses
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.resultStepIds

/** Urheber eines gespeicherten Regelresultats (`results[].causes`, SPEC-124). */
sealed interface ResultCauses {
    data class Known(val causes: CauseSet) : ResultCauses

    /** Resultat ohne Menge; es gilt `unknown` (SPEC-402 Nr. 7 i)). */
    data object Missing : ResultCauses

    /** Die gespeicherte Menge ist kein gültiges `CauseSet`; die Instanz endet bei ihrer Weiterverarbeitung. */
    data object Invalid : ResultCauses
}

private val UNKNOWN = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)

/** Menge des Resultats, ohne Angabe `unknown`; eine ungültige Angabe ist `CAUSES_MISSING` (SPEC-457 Nr. 6 e)). */
internal fun ProcessInstance.StepResult.causeSet(): CauseSet = when (val stored = causes) {
    is ResultCauses.Known -> stored.causes
    ResultCauses.Missing -> UNKNOWN
    ResultCauses.Invalid -> causesMissing("$stepId: gespeicherte Ursachen")
}

/** Alle gespeicherten Resultate tragen eine lesbare oder keine Menge. */
internal fun ProcessInstance.requireResultCauses() = results.forEach { it.causeSet() }

/**
 * Die Urheberausgabe [read] einer Auswertung von [step] in ihrer geprüften Form (SPEC-457 Nr. 6 b), c) und e)): bei
 * `EVALUATE_RULE` die Regel ohne Felder mit der Menge des auslösenden Objekts, bei `APPLY_COMMAND` je Feld genau ein
 * Eintrag, mit der Menge des auslösenden Objekts, wenn ein Feld es liest. `resultSteps` nennt allein frühere
 * `EVALUATE_RULE`, je einmal. Im Feld entspricht die Liste den Bezügen in der Reihenfolge ihres ersten Auftretens.
 * Jede Abweichung ist `CAUSES_MISSING`.
 */
internal class ReadBinding(definition: ProcessDefinition, step: Step, private val read: StepReadCauses) {
    private val expressions: List<ExpressionReadCauses> = listOfNotNull(read.rule) + read.fields.values

    init {
        val complete = when (step) {
            is Step.EvaluateRule ->
                read.rule != null && read.fields.isEmpty() && read.subject is StandReadContribution.Causes
            is Step.ApplyCommand -> read.rule == null && read.fields.keys == step.fields.keys &&
                step.fields.all { (name, expr) -> read.fields[name]?.resultSteps == expr.resultStepIds() } &&
                (read.subject is StandReadContribution.Causes || step.fields.values.none(::readsSubject))
            is Step.Branch, is Step.WaitForEvent, is Step.WaitForTimer, is Step.EmitEvent -> false
        }
        val earlier = definition.steps.takeWhile { it.stepId != step.stepId }
            .filterIsInstance<Step.EvaluateRule>().mapTo(mutableSetOf()) { it.stepId }
        val bound = expressions.map { it.resultSteps }
            .all { steps -> steps.toSet().size == steps.size && earlier.containsAll(steps) }
        if (!complete || !bound) causesMissing("${step.stepId}: Form der Auswertung")
    }

    /** Die `resultSteps` stimmen je Regel und Feld mit den Bezügen des Kandidaten überein. */
    fun requireDependencies(inputs: CandidateStepInputs) {
        fun agree(dependencies: CandidateDependencies?, expression: ExpressionReadCauses?) =
            dependencies?.resultSteps.orEmpty() == expression?.resultSteps.orEmpty()
        val names = read.fields.keys + inputs.fieldDependencies.keys
        if (!agree(inputs.ruleDependencies, read.rule) ||
            names.any { !agree(inputs.fieldDependencies[it], read.fields[it]) }
        ) causesMissing("Ergebnisbezüge des Kandidaten")
    }

    /**
     * Die Mengen des auslösenden Objekts, der gelesenen Stände und der dabei gelesenen früheren [results]. Eine frühere
     * Regel ohne Resultat trägt nichts bei.
     */
    fun contributions(results: List<ProcessInstance.StepResult>): List<CauseSet> =
        (listOf(read.subject) + expressions.map { it.stands })
            .mapNotNull { (it as? StandReadContribution.Causes)?.causes } +
            expressions.flatMap { it.resultSteps }.distinct()
                .mapNotNull { id -> results.firstOrNull { it.stepId == id }?.causeSet() }

    /** `results[].causes` eines `EVALUATE_RULE` (SPEC-124), mit [recorded] aus den Einträgen gelesener Positionen. */
    fun resultCauses(
        results: List<ProcessInstance.StepResult>, recorded: List<CauseSet> = emptyList(),
    ): ResultCauses.Known {
        val all = contributions(results) + recorded
        return ResultCauses.Known(ProcessStandwahl.union(all.first(), all.drop(1)).immutableSnapshot())
    }
}

private fun readsSubject(expr: Expr): Boolean = when (expr) {
    is Expr.Attr -> true
    is Expr.Call -> expr.args.any(::readsSubject)
    else -> false
}

internal fun causesMissing(what: String): Nothing = throw BlfException(ErrorCode.CAUSES_MISSING, what)
