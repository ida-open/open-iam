package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step

/**
 * Der Graph der möglichen Entzüge ohne ausstehende Wirkung. [OpenRoutes] liefert die Kanten und einmalig
 * ausgewertete Regeln und Felder. Bei der Auswahl werden weder Werte noch Urheber neu gelesen.
 */
internal class OpenRevocations(
    private val definition: ProcessDefinition,
    private val current: ProcessInstance,
    private val subject: CandidateSubject,
    private val executed: List<String>,
) {
    private class Route(
        val path: List<String>,
        val branches: List<ProcessStandwahl.Abzweig>,
        val answers: Map<String, Boolean>,
    )

    private class Visit(val id: String, val previous: Visit?, val prefix: Int)

    private val edges = linkedMapOf<String, List<String>>()
    private val evaluations = mutableMapOf<String, BoundCandidateEvaluation>()
    private val openReads = mutableMapOf<String, Set<String>>()
    private val carriers = mutableMapOf<String, List<CauseSet>>()
    private val recorded = RecordedCauses(current.originalState.orEmpty())

    fun evaluated(id: String, call: BoundCandidateEvaluation) {
        evaluations[id] = call
    }

    fun open(id: String, positions: Set<String>, causes: List<CauseSet>) {
        openReads[id] = positions
        carriers[id] = causes
    }

    /** Die topologische Suche liefert je Schritt genau eine Kantenmenge. Eine ausstehende Meldung beendet den Weg. */
    fun extend(step: Step, destinations: Set<String>) {
        if (step is Step.EmitEvent && step.stepId !in executed) return
        edges[step.stepId] = destinations.filter { it != ProcessDefinition.END }
    }

    /** Die Rückwärtssuche lässt nur Schritte stehen, von denen noch ein ungeprüftes Ziel erreichbar ist. */
    private fun reachable(commands: Set<String>): Set<String> {
        val needed = commands.toMutableSet()
        for ((id, targets) in edges.entries.toList().asReversed()) {
            if (targets.any { it in needed }) needed += id
        }
        return needed
    }

    /** Ohne Ergebnis gilt otherwise. Bei offener Regel bindet die erste unterscheidende Verzweigung das Ergebnis. */
    private fun answer(visit: Visit, on: String): Boolean? {
        var next = visit
        while (true) {
            val prior = next.previous ?: return false
            if (prior.id == on) return evaluations[on]?.evaluated?.inputs?.result?.matched
            val branch = definition.step(prior.id) as? Step.Branch
            if (branch?.on == on && branch.then != branch.otherwise) return branch.then == next.id
            next = prior
        }
    }

    private fun route(end: Visit): Route {
        val path = mutableListOf<String>()
        val branches = mutableListOf<ProcessStandwahl.Abzweig>()
        val answers = mutableMapOf<String, Boolean>()
        for (next in generateSequence(end) { it.previous }.toList().asReversed().drop(1)) {
            val step = definition.step(checkNotNull(next.previous).id)
            if (step is Step.Branch) {
                branches += ProcessStandwahl.Abzweig(step.stepId, next.id, path.size)
                if (step.then != step.otherwise) answers[step.on] = step.then == next.id
            } else path += step.stepId
        }
        return Route(path, branches, answers)
    }

    /** Nur der gelaufene Anfang passiert bestätigte Wirkungen. Die Verzweigung selbst steht nicht im Schrittpfad. */
    private fun successors(visit: Visit): List<Visit> {
        val step = definition.step(visit.id)
        val targets = edges[visit.id].orEmpty()
        if (step is Step.Branch) {
            val decision = answer(visit, step.on)
            return targets.filter { step.then == step.otherwise || decision == null || decision == (it == step.then) }
                .map { Visit(it, visit, visit.prefix) }
        }
        val follows = visit.prefix >= 0 && executed.getOrNull(visit.prefix) == visit.id
        if (!follows && (step is Step.EmitEvent || step is Step.ApplyCommand)) return emptyList()
        return targets.map { Visit(it, visit, if (follows) visit.prefix + 1 else -1) }
    }

    /**
     * Die Kanten stehen in der Reihenfolge then, otherwise. Der Stapel hält nur die offenen Alternativen des
     * aktuellen Wegs mit gemeinsamem Anfang. Erst am Befehl entsteht ein vollständiger Weg, je Ziel einmal.
     */
    fun candidates(
        n: CheckedProcessCandidate, commands: Map<String, OpenRoutes.Fields>,
    ): Sequence<ProcessStandwahl.Kandidat> = sequence {
        val remaining = commands.keys.filterTo(mutableSetOf()) { id ->
            commands.getValue(id).uncertain.isEmpty() &&
                (definition.step(id) as Step.ApplyCommand).commandType in ProcessStandwahl.REVOCATIONS
        }
        var needed = reachable(remaining)
        val stack = ArrayDeque<Visit>()
        stack.addLast(Visit(definition.steps.first().stepId, null, 0))
        while (stack.isNotEmpty() && remaining.isNotEmpty()) {
            val visit = stack.removeLast()
            if (visit.id !in needed) continue
            if (remaining.remove(visit.id)) {
                yield(original(visit.id, route(visit), n))
                needed = reachable(remaining)
            } else {
                stack.addAll(successors(visit).asReversed())
            }
        }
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
                .filter { it.attributeId in openReads[key].orEmpty() }.map { it.causes } +
                carriers.getValue(key) + n.causes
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
