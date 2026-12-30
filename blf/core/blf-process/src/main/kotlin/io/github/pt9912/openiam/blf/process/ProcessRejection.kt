package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.UndeterminedAttributeRead
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.attributeNodes
import io.github.pt9912.openiam.blf.model.resultStepIds

/** Voraussetzungen und Urheber der Fortsetzung auf O (SPEC-401 Nr. 4 k)). */
internal class ProcessRejection(
    val lockedCauses: CauseSet,
    val pending: Boolean,
    val later: Boolean,
    val failed: BlfException? = null,
    val contributions: List<CauseSet> = emptyList(),
    val omittedRead: Boolean = false,
    val afterRejection: Boolean = false,
) {
    val resume get() = failed != null || omittedRead || afterRejection

    /** Nur die Auswahl lässt den Code bei k) (5) weg. Für die Zählung bleibt der Fehler nach k) (6) erhalten. */
    fun rejectedCode(failure: RuntimeException? = failed): String? =
        if (omittedRead) null else (failure as? CommandRejected)?.reasonCode ?: (failure as? BlfException)?.code?.name

    companion object {
        const val REPLACE = "REPLACE_RELATION"

        fun evaluation(failure: RuntimeException) = failure is BlfException &&
            failure !is UndeterminedAttributeRead && failure.code in EVALUATION

        private val EVALUATION = setOf(ErrorCode.EVALUATION_ERROR, ErrorCode.EVALUATION_BUDGET_EXCEEDED)
        private val WITHDRAWALS = ProcessStandwahl.REVOCATIONS + REPLACE

        /** Suche ab dem fälligen Schritt oder dem abweichenden Ziel von O. Unentschiedene Zweige zählen beide. */
        fun route(
            definition: ProcessDefinition, due: Step, original: CheckedProcessCandidate,
            taken: ProcessStandwahl.Weg, lockedCauses: CauseSet,
            failed: BlfException? = null, contributions: List<CauseSet> = emptyList(),
            omittedRead: Boolean = false, afterRejection: Boolean = false,
        ): ProcessRejection {
            val common = original.weg.abzweige.zip(taken.abzweige)
                .takeWhile { (o, past) -> o.branchId == past.branchId && o.target == past.target }
            val change = original.weg.abzweige.getOrNull(common.size)?.takeIf { common.size < taken.abzweige.size }
            val known = if (change == null) original.path else original.path.take(change.position)
            val results = original.results.filter { it.stepId in known }.associate { it.stepId to it.matched }
            val start = change?.target ?: next(due) ?: definition.following(due)
            val later = reaches(definition, start, results)
            val here = change == null && due is Step.ApplyCommand && due.commandType in WITHDRAWALS
            return ProcessRejection(lockedCauses, here || later, later, failed, contributions,
                omittedRead, afterRejection)
        }

        private fun reaches(definition: ProcessDefinition, start: String, known: Map<String, Boolean>): Boolean {
            val visited = mutableSetOf<String>()
            val queue = ArrayDeque(listOf(start))
            while (queue.isNotEmpty()) {
                val id = queue.removeFirst()
                if (id == ProcessDefinition.END || !visited.add(id)) continue
                val step = definition.step(id)
                if (step is Step.ApplyCommand && step.commandType in WITHDRAWALS) return true
                if (step is Step.Branch) {
                    if (known[step.on] != false) queue.addLast(step.then)
                    if (known[step.on] != true) queue.addLast(step.otherwise)
                } else queue.addLast(next(step) ?: definition.following(step))
            }
            return false
        }
    }
}

/**
 * Eine noch ausstehende Wirkung begrenzt die Vorschau. Ein anderer Regelweg zum selben Schritt zählt ebenso wie
 * eine belegte eigene Schreibung, auch wenn der gespeicherte Weg der Bestandsinstanz sie nicht mehr nennt.
 */
internal fun ProcessDefinition.preview(
    run: ProcessStandwahl.Weg, due: Step, current: ProcessInstance, history: Collection<ObjectVersionWithProvenance>,
): (List<String>, String) -> Boolean {
    val known = run.path.toMutableSet()
    known += due.stepId
    for (version in history) {
        val write = version.provenance?.processWrite
        if (write?.instanceId == current.instanceId) known += write.stepId
    }
    val incoming = mutableMapOf<String, MutableList<String>>()
    for ((index, node) in steps.withIndex()) {
        val targets = when (node) {
            is Step.Branch -> listOf(node.then, node.otherwise)
            is Step.EvaluateRule -> listOf(node.next ?: steps.getOrNull(index + 1)?.stepId ?: ProcessDefinition.END)
            else -> emptyList()
        }
        targets.forEach { incoming.getOrPut(it) { mutableListOf() } += node.stepId }
    }
    val queue = ArrayDeque(known)
    while (queue.isNotEmpty()) {
        for (id in incoming[queue.removeFirst()].orEmpty()) {
            if (known.add(id)) queue.addLast(id)
        }
    }
    return { path, id ->
        id !in known || if (due is Step.EvaluateRule) due.stepId in path else id == due.stepId
    }
}

/** Nur die fällige Regel, die Weichen und die von ihnen verwendeten Regelresultate lesen für k) (5). */
internal fun ProcessStandwahl.Weg.ruleInputs(
    definition: ProcessDefinition, due: Step.EvaluateRule, conditions: Map<String, Expr>,
): Set<String> {
    val needed = abzweige.mapTo(mutableSetOf(due.stepId)) { (definition.step(it.branchId) as Step.Branch).on }
    val positions = mutableSetOf<String>()
    for (id in path.asReversed()) {
        if (id !in needed) continue
        val rule = definition.step(id) as Step.EvaluateRule
        positions += rule.namedPositions(conditions)
        needed += conditions[rule.ruleId]?.resultStepIds().orEmpty()
    }
    return positions
}

/** Wenn N vor Ausgabe seiner Lesungen scheitert, zählen auch die direkt genannten Eingaben des Wegs. */
internal fun Step.namedPositions(conditions: Map<String, Expr>): Set<String> {
    val expressions = when (this) {
        is Step.EvaluateRule -> listOfNotNull(conditions[ruleId])
        is Step.ApplyCommand -> fields.values
        else -> emptyList()
    }
    return expressions.flatMap { it.attributeNodes() }.map { it.attr }
        .filter { it.path.isEmpty() && it.name != Expr.Attr.ID }.mapTo(mutableSetOf()) { it.name }
}

/** Nach einer jüngeren Fremdnennung gilt wieder die gewöhnliche Wahl (SPEC-401 Nr. 4 k) (5)). */
internal fun ProcessVersionHistory.readOmitted(current: ProcessInstance, reads: Set<String>) =
    current.originalState.orEmpty().associateBy { it.attributeId }.values.any {
        it.omitted && it.attributeId in reads && !foreignSince(it.version, setOf(it.attributeId))
    }
