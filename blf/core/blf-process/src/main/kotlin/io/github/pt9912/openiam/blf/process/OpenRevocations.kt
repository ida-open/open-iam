package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.process.RouteConditions.Companion.ALL
import io.github.pt9912.openiam.blf.process.RouteConditions.Companion.NONE

/**
 * Die Wege auf O und der Teil davon ohne ausstehende Wirkung. [OpenRoutes] liefert die Kanten und einmalig
 * ausgewertete Regeln und Felder. Bei der Auswahl werden weder Werte noch Urheber neu gelesen.
 */
internal class OpenRevocations(
    definition: ProcessDefinition,
    private val current: ProcessInstance,
    private val subject: CandidateSubject,
    private val executed: List<String>,
) {
    private class Route(
        val path: List<String>,
        val branches: List<ProcessStandwahl.Abzweig>,
        val answers: Map<String, Boolean>,
        val rules: List<Step.EvaluateRule>,
    )

    /**
     * [possible] nennt alle Ankünfte, [eligible] die ohne ausstehende Wirkung und [prefixes] je nächstem
     * gelaufenem Schritt die noch genau passenden Anfänge.
     */
    private class Incoming(var possible: Int = NONE, var eligible: Int = possible) {
        val prefixes = mutableMapOf<String, Int>()
    }

    private class Record(val step: Step, val possible: Int, val left: Int)
    private val conditions = RouteConditions()
    private val incoming = mutableMapOf(definition.steps.first().stepId to Incoming(ALL).apply {
        executed.firstOrNull()?.let { prefixes[it] = ALL }
    })
    private val following = executed.zipWithNext().toMap()
    private val evaluatedOn = mutableMapOf<String, Int>()
    private val free = mutableMapOf<String, Int>()
    private val matched = mutableMapOf<String, Int>()
    private val records = mutableListOf<Record>()
    private val targets = mutableMapOf<String, Int>()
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

    fun reaches(id: String) = id in incoming

    /** Ein Regelschritt ist nur sichtbar, wenn einer seiner Wege hier ankommt. */
    fun visible(id: String, rule: String) =
        conditions.intersect(incoming.getValue(id).possible, evaluatedOn[rule] ?: NONE) != NONE

    /** Auf manchen Wegen fehlt das Ergebnis oder die Regel selbst liest eine offene Position. */
    fun uncertain(id: String, rule: String): Boolean {
        val arrivals = incoming.getValue(id).possible
        val present = conditions.intersect(arrivals, evaluatedOn[rule] ?: NONE)
        return present != NONE && (present != arrivals || rule in openReads)
    }

    fun reached(step: Step.ApplyCommand) {
        val eligible = incoming.getValue(step.stepId).eligible
        if (eligible != NONE && step.commandType in ProcessStandwahl.REVOCATIONS) targets[step.stepId] = eligible
    }

    /** Die topologische Suche liefert je Schritt eine Kantenmenge. Jede Kante trägt alle passenden Belegungen. */
    fun extend(step: Step, destinations: Set<String>): Boolean {
        val source = checkNotNull(incoming.remove(step.stepId))
        if (step !is Step.Branch) advance(step, source)
        val left = if (step is Step.Branch && step.then != step.otherwise) decide(step, source.possible) else NONE
        records += Record(step, source.possible, left)
        var ends = false
        for (target in destinations) {
            val ways = when {
                step !is Step.Branch || step.then == step.otherwise -> source.possible
                target == step.then -> left
                else -> conditions.intersect(source.possible, left.inv())
            }
            if (ways == NONE) continue
            if (target == ProcessDefinition.END) ends = true else merge(target, ways, source)
        }
        return ends
    }

    /** Nach einer Schreibung oder Meldung erlaubt nur der bis dahin gelaufene Anfang einen Entzug im Zweifel. */
    private fun advance(step: Step, source: Incoming) {
        val id = step.stepId
        val aligned = source.prefixes[id] ?: NONE
        source.prefixes.clear()
        if (aligned != NONE) following[id]?.let { source.prefixes[it] = aligned }
        if (step is Step.EmitEvent || step is Step.ApplyCommand) source.eligible = aligned
        if (step is Step.EvaluateRule) {
            evaluatedOn[id] = source.possible
            when (evaluations[id]?.evaluated?.inputs?.result?.matched) {
                true -> matched[id] = source.possible
                false -> Unit
                null -> free[id] = source.possible
            }
        }
    }

    /** Auf den Wegen ohne Auswertung gilt otherwise. Die erste unterscheidende Wahl bindet eine offene Regel. */
    private fun decide(branch: Step.Branch, possible: Int): Int {
        val on = branch.on
        val open = free[on] ?: NONE
        val unbound = conditions.intersect(open, possible)
        var yes = matched[on] ?: NONE
        if (unbound != NONE) {
            free[on] = conditions.intersect(open, possible.inv())
            yes = conditions.union(yes, conditions.intersect(unbound, conditions.variable()))
            matched[on] = yes
        }
        return conditions.intersect(possible, yes)
    }

    private fun merge(target: String, ways: Int, source: Incoming) {
        val next = incoming.getOrPut(target) { Incoming() }
        next.possible = conditions.union(next.possible, ways)
        next.eligible = conditions.union(next.eligible, conditions.intersect(ways, source.eligible))
        for ((id, paths) in source.prefixes) {
            val aligned = conditions.intersect(paths, ways)
            if (aligned != NONE) next.prefixes[id] = conditions.union(next.prefixes[id] ?: NONE, aligned)
        }
    }

    /** Ein fester Satz von Entscheidungen bestimmt den Weg aus den aufgezeichneten Schritten. */
    private fun route(order: String): Route {
        val holds = conditions.values(order)
        val path = mutableListOf<String>()
        val branches = mutableListOf<ProcessStandwahl.Abzweig>()
        val answers = mutableMapOf<String, Boolean>()
        val rules = mutableListOf<Step.EvaluateRule>()
        for (record in records) {
            if (!holds(record.possible)) continue
            val step = record.step
            if (step is Step.Branch) {
                val yes = holds(record.left)
                if (step.then != step.otherwise) answers[step.on] = yes else answers.putIfAbsent(step.on, false)
                val target = if (yes) step.then else step.otherwise
                branches += ProcessStandwahl.Abzweig(step.stepId, target, path.size)
            } else {
                path += step.stepId
                if (step is Step.EvaluateRule) rules += step
            }
        }
        return Route(path, branches, answers, rules)
    }

    /** Je erreichbarem Entzug steht die erste Belegung fest. Nur angeforderte Kandidaten bekommen einen Wegbeleg. */
    fun candidates(
        n: CheckedProcessCandidate, commands: Map<String, OpenRoutes.Fields>,
    ): Sequence<ProcessStandwahl.Kandidat> = targets.asSequence().filter { (id, _) ->
        commands.getValue(id).uncertain.isEmpty()
    }.map { (id, possible) -> id to conditions.first(possible) }
        .sortedBy { it.second }.map { (id, order) -> original(id, route(order), n) }

    private fun original(
        id: String, route: Route, n: CheckedProcessCandidate,
    ): ProcessStandwahl.Kandidat {
        val rules = route.rules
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
            stands = results.filter { it.stepId in route.answers }.map { it.causeSet() } + n.causes +
                command.reads.contributions(results) + recorded.of(fields),
            fieldInputs = command.fieldInputs(),
        )
    }
}
