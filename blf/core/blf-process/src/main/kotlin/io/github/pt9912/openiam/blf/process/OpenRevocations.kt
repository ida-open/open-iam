package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step

/**
 * Wege ohne ausstehende Wirkung in der topologischen Suche [OpenRoutes]. Bei gleicher Fortsetzung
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
        val answers: Map<String, Boolean?>,
    )

    private val first = Route("", emptyList(), emptyList(), emptyMap())
    private val routes = mutableMapOf(definition.steps.first().stepId to mutableListOf(first))
    private val remaining = definition.steps.filterIsInstance<Step.Branch>()
        .groupingBy { it.on }.eachCount().toMutableMap()
    private val evaluations = mutableMapOf<String, BoundCandidateEvaluation>()
    private val openReads = mutableMapOf<String, Set<String>>()
    private val recorded = RecordedCauses(current.originalState.orEmpty())

    fun evaluated(id: String, call: BoundCandidateEvaluation) {
        evaluations[id] = call
    }

    fun open(id: String, positions: Set<String>) {
        openReads[id] = positions
    }

    /** Nach der letzten Verzweigung beeinflusst das Ergebnis keine weitere Wegwahl. */
    fun passed(step: Step) {
        if (step is Step.Branch) {
            val left = remaining.getValue(step.on) - 1
            if (left == 0) remaining.remove(step.on) else remaining[step.on] = left
        }
    }

    /** Gleiche Fortsetzungen teilen den ersten Weg. Nur der gelaufene Anfang passiert bestätigte Wirkungen. */
    fun extend(step: Step, destinations: Set<String>) {
        val arrivals = routes.remove(step.stepId) ?: return
        val paths = arrivals.sortedBy { it.order }.distinctBy { route ->
            (executed.take(route.path.size) == route.path) to route.answers.filterKeys { it in remaining }
        }
        for (route in paths) {
            if ((step is Step.EmitEvent || step is Step.ApplyCommand) &&
                executed.take(route.path.size + 1) != route.path + step.stepId
            ) continue
            for (target in destinations - ProcessDefinition.END) {
                val next = advance(route, step, target) ?: continue
                routes.getOrPut(target) { mutableListOf() } += next
            }
        }
    }

    /** Ohne Ergebnis gilt otherwise. Bei offener Regel bindet die erste unterscheidende Verzweigung das Ergebnis. */
    private fun advance(route: Route, step: Step, target: String): Route? {
        var answers = route.answers
        if (step is Step.Branch) {
            val matched = target == step.then
            if (step.then != step.otherwise) {
                val result = answers.getOrDefault(step.on, false)
                if (result != null && result != matched) return null
                answers = answers + (step.on to matched)
            }
            val branch = ProcessStandwahl.Abzweig(step.stepId, target, route.path.size)
            return Route(route.order + if (matched) "0" else "1", route.path, route.branches + branch, answers)
        }
        if (step is Step.EvaluateRule) {
            val result = evaluations[step.stepId]?.evaluated?.inputs?.result?.matched
            answers = answers + (step.stepId to result)
        }
        return Route(route.order, route.path + step.stepId, route.branches, answers)
    }

    /** Die Felder stammen aus dem Aufruf der Suche. Keine Regel und kein Feld wird erneut ausgewertet. */
    fun candidates(
        n: CheckedProcessCandidate, commands: Map<String, OpenRoutes.Fields>,
    ): Sequence<ProcessStandwahl.Kandidat> = commands.keys.asSequence().filter { id ->
        id in routes && commands.getValue(id).uncertain.isEmpty() &&
            (definition.step(id) as Step.ApplyCommand).commandType in ProcessStandwahl.REVOCATIONS
    }.map { id ->
        id to routes.getValue(id).minBy { it.order }
    }.sortedBy { it.second.order }.map { (id, route) ->
        original(id, route, n)
    }

    private fun original(
        id: String, route: Route, n: CheckedProcessCandidate,
    ): ProcessStandwahl.Kandidat {
        val rules = route.path.mapNotNull { definition.step(it) as? Step.EvaluateRule }
        val command = evaluations.getValue(id)
        val fields = command.evaluated.inputs.fieldDependencies.values
        val facts = rules.associate { rule ->
            val key = rule.stepId
            val dependencies = evaluations[key]?.evaluated?.inputs?.ruleDependencies
            key to (dependencies?.reads.orEmpty().map { it.attributeId } + openReads[key].orEmpty()).toSet()
        }
        val reads = facts.values.flatten().toSet() + fields.flatMap { it.reads }.map { it.attributeId }
        val observation = CandidateObservationAccumulator()
        val results = mutableListOf<ProcessInstance.StepResult>()
        for (rule in rules) {
            val key = rule.stepId
            val call = evaluations[key]
            if (call != null) {
                observation.include(call.evaluated)
                val dependencies = call.evaluated.inputs.ruleDependencies
                val result = call.reads.resultCauses(results, recorded.of(listOfNotNull(dependencies)))
                val value = call.evaluated.inputs.result
                results += ProcessInstance.StepResult(key, value.matched == true, value.decisionId
                    ?: throw ProcessStandwahl.ProvenanceMissing("fehlende Entscheidung", n.inputObjectVersion),
                    causes = result)
                continue
            }
            val contributions = current.originalState.orEmpty()
                .filter { it.attributeId in openReads[key].orEmpty() }.map { it.causes } + n.causes
            val matched = route.answers[key] == true
            results += ProcessInstance.StepResult(key, matched, null,
                causes = ResultCauses.Known(ProcessStandwahl.union(current.causes, contributions)))
        }
        observation.include(command.evaluated)
        val way = ProcessStandwahl.Weg(route.path + id, results, true, route.branches, facts)
        return ProcessStandwahl.Kandidat(
            ProcessDecisionBasis.Candidate.O, way, command.evaluated.inputs.result.values, current.causes,
            subject.inputObjectVersion, emptyList(), reads, subject.positionVersions, observation.complete(reads),
            stands = way.branchCauses(definition) + n.causes +
                command.reads.contributions(results) + recorded.of(fields),
            fieldInputs = command.fieldInputs(),
        )
    }
}
