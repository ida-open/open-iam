package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.testing.CalculatedSeed
import io.github.pt9912.openiam.blf.testing.ModelSeed

/**
 * Die Kennungen, aus denen `rightsRelevant` besteht, vor Sortierung und Doppeln (SPEC-386 Nr. 1, SPEC-387 Nr. 10 i)):
 * was die Regeln nennen, `owners` und `roleOwner` beim Schritt `roleOwner`, `reviewer` beim Schritt `reviewer` und die
 * transitive Hülle der berechneten Attribute, die eine Regel liest. Mit einer [PolicyQueryAnswerDefect] der Gruppe
 * `RIGHTS_*` bricht sie genau eine dieser Zusagen.
 */
internal class RightsSources(val attributeIds: List<String>, val relationTypeIds: List<String>) {
    companion object {
        fun of(model: ModelSeed, defect: PolicyQueryAnswerDefect?): RightsSources {
            val rules = model.rules
            val attributes = rules.flatMap { it.attributeIds }.toMutableList()
            val relations = rules.flatMap { it.relationTypeIds }.toMutableList()
            if (rules.any { it.roleOwner }) {
                if (defect != PolicyQueryAnswerDefect.RIGHTS_OWNERS_MISSING) attributes += "owners"
                if (defect != PolicyQueryAnswerDefect.RIGHTS_ROLE_OWNER_MISSING) relations += "roleOwner"
            }
            if (rules.any { it.reviewer }) {
                if (defect != PolicyQueryAnswerDefect.RIGHTS_REVIEWER_MISSING) relations += "reviewer"
                if (defect == PolicyQueryAnswerDefect.RIGHTS_REVIEWER_AS_ATTRIBUTE) attributes += "reviewer"
            }
            val sources = RightsSources(attributes, relations)
            return sources.withCalculated(model.calculated, rules.flatMap { it.attributeIds }, defect)
        }
    }

    private fun withCalculated(
        calculated: List<CalculatedSeed>,
        named: List<String>,
        defect: PolicyQueryAnswerDefect?,
    ): RightsSources {
        if (defect == PolicyQueryAnswerDefect.RIGHTS_CALCULATED_MISSING) return this
        val byId = calculated.associateBy { it.attributeId }
        val start = if (defect == PolicyQueryAnswerDefect.RIGHTS_UNREAD_CALCULATED) byId.keys.toList() else named
        val attributes = attributeIds.toMutableList()
        val relations = relationTypeIds.toMutableList()
        val seen = HashSet<String>()
        val queue = ArrayDeque(start.filter { it in byId })
        while (queue.isNotEmpty()) {
            val seed = byId.getValue(queue.removeFirst())
            if (!seen.add(seed.attributeId)) continue
            attributes += seed.readsAttributeIds
            relations += seed.readsRelationTypeIds
            if (defect != PolicyQueryAnswerDefect.RIGHTS_CALCULATED_DIRECT_ONLY) {
                queue.addAll(seed.readsAttributeIds.filter { it in byId })
            }
        }
        return RightsSources(attributes, relations)
    }
}
