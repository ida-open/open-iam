package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.ProcessBranchProvenance
import io.github.pt9912.openiam.blf.api.ProcessDecisionProvenance
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessPositionRead
import io.github.pt9912.openiam.blf.api.ProvenanceRuleState
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step

/** Bindet die Abhängigkeiten eines ausgewerteten Befehlsfelds an die Entscheidungen seines Kandidatenwegs. */
internal class ProcessFieldEvidence(
    private val current: ProcessInstance,
    private val definition: ProcessDefinition,
    private val way: ProcessStandwahl.Weg,
    private val rules: Map<String, CandidateDependencies>,
    private val fields: Map<String, CandidateDependencies>,
    private val lockedVersion: Long,
) {
    private val results = way.results.associateBy { it.stepId }

    fun properties(step: Step.ApplyCommand): List<ProcessFieldProvenance> =
        step.fields.keys.filter { it.startsWith("properties.") }.map { name ->
            Field().proof(name, listOf("typeId", "objectId", name).filter { it in step.fields })
        }

    private inner class Field {
        private val reads = linkedSetOf<ProcessPositionRead>()
        private val decisions = linkedMapOf<String, ProcessDecisionProvenance>()

        fun proof(name: String, inputs: List<String>): ProcessFieldProvenance {
            val branches = way.abzweige.map { visit ->
                val branch = definition.step(visit.branchId) as Step.Branch
                val result = decision(branch.on)
                ProcessBranchProvenance(
                    branch.stepId, current.pathChanges, visit.target, result.ruleState, result.decisionId,
                )
            }
            inputs.forEach { include(fields[it] ?: missing(it)) }
            return ProcessFieldProvenance(
                name.removePrefix("properties."), reads.toList(), decisions.values.toList(), branches,
            )
        }

        private fun decision(id: String): ProcessDecisionProvenance {
            decisions[id]?.let { return it }
            val result = results[id]
            if (result == null && (id in way.path ||
                definition.steps.none { it is Step.EvaluateRule && it.stepId == id })) missing(id)
            val state = when (result?.takeIf { it.decisionId != null }?.matched) {
                true -> ProvenanceRuleState.MATCHED
                false -> ProvenanceRuleState.NOT_MATCHED
                null -> ProvenanceRuleState.NOT_EVALUATED
            }
            val proof = ProcessDecisionProvenance(id, state, result?.decisionId)
            decisions[id] = proof
            if (result?.decisionId != null) include(rules[id] ?: missing(id))
            return proof
        }

        private fun include(dependencies: CandidateDependencies) {
            for (read in dependencies.reads) {
                reads += ProcessPositionRead(read.typeId, read.objectId, read.version, read.attributeId)
            }
            dependencies.resultSteps.forEach { decision(it) }
        }
    }

    private fun missing(id: String): Nothing =
        throw ProcessStandwahl.ProvenanceMissing("fehlender Beleg für $id", lockedVersion)
}
