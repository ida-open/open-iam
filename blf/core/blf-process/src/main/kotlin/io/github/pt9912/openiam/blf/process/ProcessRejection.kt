package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.UndeterminedAttributeRead
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.attributeNodes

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
