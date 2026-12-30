package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step

/**
 * Der erste Weg ohne ausstehende Wirkung je Schritt der topologischen Suche [OpenRoutes]. Am Zusammenlauf
 * entscheidet die erste unterschiedliche Verzweigung, unabhängig davon, welcher Vorgänger zuerst fertig ist.
 */
internal class OpenRevocations(
    private val definition: ProcessDefinition,
    private val current: ProcessInstance,
    private val subject: CandidateSubject,
    private val executed: List<String>,
) {
    private class Route(
        val order: String,
        val path: List<String>,
        val branches: List<ProcessStandwahl.Abzweig>,
    )

    private val routes = mutableMapOf(definition.steps.first().stepId to Route("", emptyList(), emptyList()))
    private val evaluations = mutableMapOf<String, BoundCandidateEvaluation>()
    private val openReads = mutableMapOf<String, String>()
    private val recorded = RecordedCauses(current.originalState.orEmpty())

    fun evaluated(id: String, call: BoundCandidateEvaluation) {
        evaluations[id] = call
    }

    fun open(id: String, position: String) {
        openReads[id] = position
    }

    fun extend(step: Step, destinations: Set<String>) {
        val route = routes[step.stepId] ?: return
        if ((step is Step.EmitEvent || step is Step.ApplyCommand) &&
            executed.take(route.path.size + 1) != route.path + step.stepId
        ) return
        for (target in destinations - ProcessDefinition.END) {
            val next = if (step is Step.Branch) {
                val branch = ProcessStandwahl.Abzweig(step.stepId, target, route.path.size)
                Route(route.order + if (target == step.then) "0" else "1", route.path, route.branches + branch)
            } else Route(route.order, route.path + step.stepId, route.branches)
            val previous = routes[target]
            if (previous == null || next.order < previous.order) routes[target] = next
        }
    }

    /** Die Felder stammen aus dem Aufruf der Suche. Keine Regel und kein Feld wird erneut ausgewertet. */
    fun candidates(
        n: CheckedProcessCandidate, commands: Map<String, OpenRoutes.Fields>, unknown: Set<String>,
    ): Sequence<ProcessStandwahl.Kandidat> = commands.keys.asSequence().filter { id ->
        id in routes && commands.getValue(id).uncertain.isEmpty() &&
            (definition.step(id) as Step.ApplyCommand).commandType in ProcessStandwahl.REVOCATIONS
    }.sortedBy { routes.getValue(it).order }.map { id ->
        original(id, routes.getValue(id), n, unknown)
    }

    private fun original(
        id: String, route: Route, n: CheckedProcessCandidate, unknown: Set<String>,
    ): ProcessStandwahl.Kandidat {
        val rules = route.path.mapNotNull { definition.step(it) as? Step.EvaluateRule }
        val command = evaluations.getValue(id)
        val fields = command.evaluated.inputs.fieldDependencies.values
        val facts = rules.associate { rule ->
            val key = rule.stepId
            val dependencies = evaluations[key]?.evaluated?.inputs?.ruleDependencies
            key to (dependencies?.reads.orEmpty().map { it.attributeId } + listOfNotNull(openReads[key])).toSet()
        }
        val reads = facts.values.flatten().toSet() + fields.flatMap { it.reads }.map { it.attributeId }
        val observation = CandidateObservationAccumulator()
        val results = mutableListOf<ProcessInstance.StepResult>()
        val branches = route.branches.associateBy { (definition.step(it.branchId) as Step.Branch).on }
        for (rule in rules) {
            val key = rule.stepId
            val call = evaluations[key]
            val contributions = mutableListOf(n.causes)
            if (call != null) {
                observation.include(call.evaluated)
                val dependencies = call.evaluated.inputs.ruleDependencies
                val result = call.reads.resultCauses(results, recorded.of(listOfNotNull(dependencies)))
                contributions += result.causes
                val value = call.evaluated.inputs.result
                if (key !in unknown) {
                    results += ProcessInstance.StepResult(key, value.matched == true, value.decisionId
                        ?: throw ProcessStandwahl.ProvenanceMissing("fehlende Entscheidung", n.inputObjectVersion),
                        causes = result)
                    continue
                }
            }
            contributions += current.originalState.orEmpty().filter { it.attributeId == openReads[key] }.map { it.causes }
            val chosen = branches[key]
            val matched = chosen != null && (definition.step(chosen.branchId) as Step.Branch).then == chosen.target
            results += ProcessInstance.StepResult(key, matched, null,
                causes = ResultCauses.Known(ProcessStandwahl.union(current.causes, contributions)))
        }
        observation.include(command.evaluated)
        val way = ProcessStandwahl.Weg(route.path + id, results, true, route.branches, facts)
        return ProcessStandwahl.Kandidat(
            ProcessDecisionBasis.Candidate.O, way, command.evaluated.inputs.result.values, current.causes,
            subject.inputObjectVersion, emptyList(), reads, subject.positionVersions, observation.complete(reads),
            stands = way.branchCauses(definition) + n.causes + command.reads.contributions(results) + recorded.of(fields),
            fieldInputs = command.fieldInputs(),
        )
    }
}
