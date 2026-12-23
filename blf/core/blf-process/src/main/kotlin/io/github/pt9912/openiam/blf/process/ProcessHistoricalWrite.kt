package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProvenanceRuleState
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.temporal.ChronoUnit

/**
 * Prüft bei einer Eigenversion je Position den gespeicherten Beleg und ihre Wirkung auf dem damaligen O. Das gilt allein
 * für eine Instanz ohne `originalState` (SPEC-401 Nr. 4 a) (6)); sonst nennt ihr Eintrag die Wirkung.
 */
internal class ProcessHistoricalWrite(
    private val after: ObjectInstance,
    private val original: ProcessStandwahl.Kandidat,
    current: ProcessStandwahl.Kandidat,
    private val unproven: Set<String>,
) {
    private val possible = listOf(original, current).filter(::targetsObject)

    /** Ein fehlender Schlüssel bezeichnet einen ungeklärten Beleg. Bei false ist die Wirkung auf O ausgeschlossen. */
    fun overlays(fields: List<ProcessFieldProvenance>): Map<String, Boolean> = buildMap {
        for (proof in fields) {
            val name = "properties.${proof.attributeId}"
            val input = original.fieldProvenance.singleOrNull { it.attributeId == proof.attributeId }
            val read = input?.reads?.map { it.attributeId } ?: original.weg.ruleReads.values.flatten()
            if (read.any { it in unproven }) continue
            val actual = possible.firstOrNull { candidate ->
                val expected = candidate.fieldProvenance.singleOrNull { it.attributeId == proof.attributeId }
                expected != null && sameEvidence(expected, proof) &&
                    after.storedEffect(candidate.values?.get(name), proof.attributeId)
            } ?: continue
            put(proof.attributeId, targetsObject(original) && reached(original, proof) &&
                sameEffect(original.values?.get(name), actual.values?.get(name)))
        }
    }

    private fun targetsObject(candidate: ProcessStandwahl.Kandidat): Boolean =
        candidate.values?.get("objectId") == TypedValue.Text(after.id.toString()) &&
            candidate.values["typeId"] == TypedValue.Text(after.typeId)

    private fun reached(candidate: ProcessStandwahl.Kandidat, proof: ProcessFieldProvenance): Boolean {
        val route = candidate.weg.abzweige.map { it.branchId to it.target }
        if (route != proof.branches.map { it.stepId to it.targetStepId }) return false
        return proof.decisions.all { decision ->
            val matched = candidate.results.firstOrNull { it.stepId == decision.stepId }?.matched
            matched == when (decision.ruleState) {
                ProvenanceRuleState.MATCHED -> true
                ProvenanceRuleState.NOT_MATCHED -> false
                ProvenanceRuleState.NOT_EVALUATED -> null
            }
        }
    }
}

/** Die Vorschau erzeugt eigene Entscheidungskennungen. Jeder Branch bindet die zugehörige Entscheidung. */
internal fun sameEvidence(expected: ProcessFieldProvenance, actual: ProcessFieldProvenance): Boolean {
    val ids = actual.decisions.associateBy { it.stepId }
    val states = expected.decisions.associate { it.stepId to it.ruleState }
    if (actual.decisions.size != ids.size || states != ids.mapValues { it.value.ruleState }) return false
    if (expected.reads.toSet() != actual.reads.toSet() ||
        expected.branches.size != actual.branches.size) return false
    val expectedIds = expected.decisions.associate { it.decisionId to it.stepId }
    return expected.branches.zip(actual.branches).all { (left, right) ->
        val id = left.decisionId?.let { ids[expectedIds[it]]?.decisionId }
        left.copy(decisionId = id) == right
    }
}

/** Der Writer bildet das Pseudonym. Die Standwahl vergleicht die berechneten Klarwirkungen. */
internal fun ObjectInstance.storedEffect(proposed: ObjectValue?, attribute: String): Boolean {
    val stored = properties[attribute]
    return if (stored is PseudonymizedValue) proposed is TypedValue.Text else sameEffect(proposed, stored)
}

internal fun sameEffect(left: ObjectValue?, right: ObjectValue?): Boolean = when {
    left is ObjectValue.DateTime && right is ObjectValue.DateTime ->
        left.value.truncatedTo(ChronoUnit.MICROS) == right.value.truncatedTo(ChronoUnit.MICROS)
    left is ObjectValue.Decimal && right is TypedValue.Integer ->
        left.value.compareTo(right.value.toBigDecimal()) == 0
    right is ObjectValue.Decimal && left is TypedValue.Integer ->
        right.value.compareTo(left.value.toBigDecimal()) == 0
    else -> left == right
}
