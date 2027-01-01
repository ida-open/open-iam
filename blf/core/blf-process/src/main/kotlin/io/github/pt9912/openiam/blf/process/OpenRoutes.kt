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

    fun binding(definition: ProcessDefinition, step: Step) =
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
 * [OpenRevocations] bestimmt die erreichbaren Kanten auch für Befehle hinter einer Meldung.
 */
internal class OpenRoutes(
    private val definition: ProcessDefinition,
    private val current: ProcessInstance,
    private val executed: List<String>,
    private val subject: CandidateSubject,
    private val positions: Set<String>,
    private val conditions: Map<String, Expr>,
    private val recorded: RecordedCauses,
    private val evaluate: (Step, Map<String, Boolean>) -> BoundCandidateEvaluation,
) {
    private val revocations = OpenRevocations(definition, current, subject, executed, recorded)
    val commands = mutableMapOf<String, Fields>()
    val contributions = mutableListOf<CauseSet>()
    private val evaluated = linkedMapOf<String, ProcessInstance.StepResult>()

    /** Ergebnisse auf Wegen zum fälligen Befehl für die Aufzeichnung in originalState. */
    var results: Map<String, ProcessInstance.StepResult> = emptyMap()
        private set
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
        var remaining = steps.size
        while (ready.isNotEmpty()) {
            val id = ready.removeFirst()
            val step = steps.getValue(id)
            val targets = successors.getValue(id)
            remaining--
            if (revocations.reaches(id)) visit(step, targets)
            for (target in targets - ProcessDefinition.END) {
                val count = counts.getValue(target) - 1
                counts[target] = count
                if (count == 0) ready.addLast(target)
            }
        }
        check(remaining == 0) { "Zyklus in gebundener Definition" }
    }

    private fun successors(step: Step, following: String) = when (step) {
        is Step.Branch -> setOf(step.then, step.otherwise)
        else -> setOf(next(step) ?: following)
    }

    private fun visit(step: Step, targets: Set<String>) {
        val id = step.stepId
        if (step is Step.ApplyCommand && (id == current.currentStep || id !in executed)) {
            val before = evaluated.filterKeys { revocations.visible(id, it) }
            if (id == current.currentStep) results = before else bypass = true
            commands[id] = command(step, before)
            revocations.reached(step)
            return
        }
        if (step is Step.EvaluateRule) decide(step, evaluated.filterKeys { revocations.visible(id, it) })
        if (revocations.extend(step, targets)) bypass = true
    }

    private fun decide(step: Step.EvaluateRule, before: Map<String, ProcessInstance.StepResult>) {
        val call = try {
            evaluate(step, before.mapValues { it.value.matched })
        } catch (read: OpenRead) {
            val direct = listOfNotNull(conditions[step.ruleId]).direct() + read.position
            contributions += recorded.of(direct)
            val actual = read.binding(definition, step).contributions(before.values.toList())
            contributions += actual
            revocations.open(step.stepId, direct, actual)
            return
        }
        revocations.evaluated(step.stepId, call)
        val inputs = call.evaluated.inputs
        val reads = inputs.ruleDependencies
        contributions += recorded.of(listOfNotNull(reads).attributes())
        val causes = call.reads.resultCauses(before.values.toList())
        contributions.add(causes.causes)
        evaluated[step.stepId] = ProcessInstance.StepResult(
            step.stepId, inputs.result.matched == true, inputs.result.decisionId, causes = causes,
        )
    }

    fun possibleRevocations(n: CheckedProcessCandidate) = revocations.candidates(n, commands)

    private fun command(step: Step.ApplyCommand, before: Map<String, ProcessInstance.StepResult>): Fields {
        val call = try {
            evaluate(step, before.mapValues { it.value.matched })
        } catch (read: OpenRead) {
            contributions += recorded.of(step.fields.values.direct() + read.position)
            contributions += read.binding(definition, step).contributions(before.values.toList())
            return fixedFields(step)
        }
        revocations.evaluated(step.stepId, call)
        contributions += call.reads.contributions(before.values.toList())
        val inputs = call.evaluated.inputs
        contributions += recorded.of(inputs.fieldDependencies.values.attributes())
        val uncertain = inputs.fieldDependencies.filterValues { reads ->
            reads.resultSteps.any { revocations.uncertain(step.stepId, it) }
        }.keys
        return Fields(inputs.result.values, uncertain, call.fieldInputs())
    }

    /** Direkt gelesene Attribute des auslösenden Objekts nach den Ausdrücken. */
    private fun Collection<Expr>.direct(): Set<String> = flatMap { it.attributeNodes() }.map { it.attr }
        .filter { it.path.isEmpty() && it.name != Expr.Attr.ID }.mapTo(mutableSetOf()) { it.name }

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
