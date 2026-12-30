package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OpenConditionReads
import io.github.pt9912.openiam.blf.api.StepReadCauses
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.attributeNodes

/** Eine gelesene offene Position auf O, getrennt vom fehlenden Beleg nach g). */
internal class OpenRead(val position: String) : RuntimeException(), OpenConditionReads {
    private var received: StepReadCauses? = null

    override fun record(causes: StepReadCauses) {
        check(received == null)
        received = causes
    }

    fun binding(definition: ProcessDefinition, step: Step.EvaluateRule) =
        ReadBinding(definition, step, received ?: causesMissing(step.stepId))
}

/** Der gemeinsame Anfang und die Suche teilen sich je Schritt die Auswertung oder die offene Lesung. */
internal class RouteEvaluations {
    private val values = mutableMapOf<String, BoundCandidateEvaluation>()
    private val unavailable = mutableMapOf<String, OpenRead>()

    fun read(step: Step, evaluate: () -> BoundCandidateEvaluation): BoundCandidateEvaluation {
        val id = step.stepId
        unavailable[id]?.let { throw it }
        return values.getOrPut(id) {
            try {
                evaluate()
            } catch (read: OpenRead) {
                unavailable[id] = read
                throw read
            }
        }
    }
}

/**
 * Mögliche Wege nach SPEC-401 Nr. 4 a) (5). Die Vorgängerzahl gilt für den Definitionsgraphen. Auch ein
 * ausgeschiedener Zweig gibt seine Kanten frei, trägt aber nichts zur Eingabe seines Nachfolgers bei.
 * Die Vereinigung am Zusammenlauf kennzeichnet auch ein Ergebnis, das auf einem der Wege fehlt.
 */
internal class OpenRoutes(
    private val definition: ProcessDefinition,
    private val current: ProcessInstance,
    private val executed: List<String>,
    private val subject: CandidateSubject,
    private val positions: Set<String>,
    private val conditions: Map<String, Expr>,
    private val evaluate: (Step, Map<String, Boolean>) -> BoundCandidateEvaluation,
) {
    private val revocations = OpenRevocations(definition, current, subject, executed)
    val commands = mutableMapOf<String, Fields>()
    val contributions = mutableListOf<CauseSet>()
    private val recorded = RecordedCauses(current.originalState.orEmpty())
    val results = linkedMapOf<String, ProcessInstance.StepResult>()
    private val unknown = mutableSetOf<String>()
    private val incoming = mutableMapOf<String, Set<String>>()
    private val visited = linkedSetOf<String>()
    var bypass = false
        private set

    class Fields(val values: Map<String, ObjectValue>, val uncertain: Set<String>, val inputs: Map<String, FieldInputs>)

    /** Fehlt der Schritt auf einem Weg, bleibt dort der Wert vor dem Schritt stehen. */
    fun uncertainOnBypass(id: String, value: ObjectValue?, equality: OriginalFieldEquality): Boolean =
        bypass && (id in positions || !equality.same(subject.instance, id, value,
            evaluated = id in subject.evaluatedAttributes))

    fun search() {
        val steps = definition.steps.associateBy { it.stepId }
        val successors = definition.steps.mapIndexed { index, step ->
            val following = definition.steps.getOrNull(index + 1)?.stepId ?: ProcessDefinition.END
            step.stepId to successors(step, following)
        }.toMap()
        val counts = successors.values.flatten().groupingBy { it }.eachCount().toMutableMap()
        val ready = ArrayDeque(steps.keys.filter { it !in counts })
        incoming[definition.steps.first().stepId] = emptySet()
        while (ready.isNotEmpty()) {
            val id = ready.removeFirst()
            val step = steps.getValue(id)
            val targets = successors.getValue(id)
            incoming[id]?.let { visit(step, it, targets) }
            for (target in targets - ProcessDefinition.END) {
                val count = counts.getValue(target) - 1
                counts[target] = count
                if (count == 0) ready.addLast(target)
            }
        }
        check(visited.containsAll(incoming.keys)) { "Zyklus in gebundener Definition" }
    }

    private fun successors(step: Step, following: String) = when (step) {
        is Step.Branch -> setOf(step.then, step.otherwise)
        else -> setOf(next(step) ?: following)
    }

    private fun visit(step: Step, before: Set<String>, targets: Set<String>) {
        val id = step.stepId
        check(visited.add(id))
        if (step is Step.ApplyCommand && (id == current.currentStep || id !in executed)) {
            if (id != current.currentStep) bypass = true
            commands[id] = command(step, before)
            revocations.reached(step)
            return
        }
        val after = if (step is Step.EvaluateRule) {
            decide(step, before)
            before + id
        } else before
        val destinations = if (step is Step.Branch && step.on !in unknown) {
            setOf(if (results[step.on]?.matched == true) step.then else step.otherwise)
        } else targets
        revocations.extend(step, destinations)
        if (ProcessDefinition.END in destinations) bypass = true
        for (target in destinations - ProcessDefinition.END) {
            val prior = incoming[target]
            if (prior != null) unknown += (prior - after) + (after - prior)
            incoming[target] = prior.orEmpty() + after
        }
    }

    private fun decide(step: Step.EvaluateRule, before: Set<String>) {
        val call = try {
            evaluate(step, matched(before))
        } catch (read: OpenRead) {
            val direct = conditions[step.ruleId]?.attributeNodes().orEmpty().map { it.attr }
                .filter { it.path.isEmpty() && it.name != Expr.Attr.ID }.map { it.name }.toSet() + read.position
            contributions += current.originalState.orEmpty().filter { it.attributeId in direct }.map { it.causes }
            val actual = read.binding(definition, step).contributions(results.values.toList())
            contributions += actual
            revocations.open(step.stepId, direct, actual)
            unknown.add(step.stepId)
            return
        }
        revocations.evaluated(step.stepId, call)
        val inputs = call.evaluated.inputs
        val reads = inputs.ruleDependencies
        contributions += recorded.of(listOfNotNull(reads))
        val causes = call.reads.resultCauses(results.values.toList())
        contributions.add(causes.causes)
        if (reads?.resultSteps.orEmpty().any { it in unknown }) unknown.add(step.stepId)
        results[step.stepId] = ProcessInstance.StepResult(
            step.stepId, inputs.result.matched == true, inputs.result.decisionId, causes = causes,
        )
    }

    fun possibleRevocations(n: CheckedProcessCandidate) = revocations.candidates(n, commands)

    private fun matched(before: Set<String>) = results.filterKeys { it in before }.mapValues { it.value.matched }

    private fun command(step: Step.ApplyCommand, before: Set<String>): Fields {
        val call = try {
            evaluate(step, matched(before))
        } catch (read: OpenRead) {
            contributions += current.originalState.orEmpty().filter { it.attributeId == read.position }.map { it.causes }
            return fixedFields(step)
        }
        revocations.evaluated(step.stepId, call)
        contributions += call.reads.contributions(results.values.toList())
        val inputs = call.evaluated.inputs
        contributions += recorded.of(inputs.fieldDependencies.values)
        val uncertain = inputs.fieldDependencies.filterValues { reads ->
            reads.resultSteps.any { it in unknown }
        }.keys
        return Fields(inputs.result.values, uncertain, call.fieldInputs())
    }

    /** Auch bei offenem Feld bleiben die Literale und die direkten bekannten Positionen entscheidbar. */
    private fun fixedFields(step: Step.ApplyCommand): Fields {
        val known = mutableMapOf<String, ObjectValue>()
        for ((key, expr) in step.fields) {
            val value = when (expr) {
                is Expr.Literal -> expr.value
                is Expr.Attr -> when {
                    expr.path.isNotEmpty() || expr.name in positions -> null
                    expr.name == Expr.Attr.ID -> TypedValue.Text(subject.instance.id.toString())
                    else -> subject.instance.properties[expr.name]
                }
                else -> null
            }
            if (value != null) known[key] = value
        }
        return Fields(known, step.fields.keys - known.keys, emptyMap())
    }
}
