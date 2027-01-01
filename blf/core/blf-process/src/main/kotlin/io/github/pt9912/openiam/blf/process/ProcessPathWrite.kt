package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProvenanceRuleState
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step

/**
 * Prüft eine Eigenversion, deren Definition Relationspfade liest, an ihrem gespeicherten Beleg. Das gilt
 * allein für eine Instanz ohne `originalState` (SPEC-401 Nr. 4 a) (6)); sonst nennt ihr Eintrag die Wirkung.
 *
 * Ein Pfadwert ist beim eigenen Schritt für O und N derselbe (SPEC-457 Nr. 5 a)). Regel und Feld mit Pfad ergaben auf O
 * deshalb das Gespeicherte, wenn O ihre direkten Lesungen mit denselben Werten trägt; der heutige Pfadwert zählt
 * nicht.
 * Regel und Feld ohne Pfad wertet [evaluate] auf dem damaligen Eingang und auf O aus; `null` heißt, dass der Schritt
 * heute keine Feldwerte ergibt.
 *
 * Grenze: Weicht eine direkte Lesung einer Regel oder eines Felds mit Pfad auf O ab, nennt der Beleg die Wirkung auf O
 * nicht (SPEC-441 Nr. 4 f)); die Position bleibt ungeklärt.
 */
internal class ProcessPathWrite(
    private val definition: ProcessDefinition,
    private val write: ProcessInstance,
    private val conditions: Map<String, Expr>,
    private val original: CandidateSubject,
    private val previous: CandidateSubject,
    private val after: ObjectInstance,
    private val lockedVersion: Long,
    private val evaluate: (Step, CandidateSubject, Map<String, Boolean>) -> StepInputs?,
) {
    private enum class Effect { SAME, DIFFERENT, UNKNOWN, INVALID }

    private val step = definition.step(write.currentStep) as Step.ApplyCommand

    /** Wirkung des Belegs auf O; `null`, wenn der Beleg nicht zur Definition passt oder die Wirkung nicht nennt. */
    fun overlay(proof: ProcessFieldProvenance, unproven: Set<String>): Boolean? {
        if (proof.reads.any { it.attributeId in unproven }) return null
        val decided = proof.decisions.filter { it.ruleState != ProvenanceRuleState.NOT_EVALUATED }
            .associate { it.stepId to (it.ruleState == ProvenanceRuleState.MATCHED) }
        val source = listOf(original, previous).firstOrNull { sameEvidence(expected(proof, it) ?: return null, proof) }
            ?: return null
        val inputs = Inputs(source, decided)
        val names = listOf("typeId", "objectId", "properties.${proof.attributeId}")
        val effects = decided.keys.map(inputs::rule) + names.filter { it in step.fields }.map(inputs::field)
        return when {
            Effect.INVALID in effects -> null
            Effect.DIFFERENT in effects -> false
            Effect.UNKNOWN in effects -> null
            else -> true
        }
    }

    /** Beleg, den der Weg der gespeicherten Entscheidungen auf [subject] ergibt; `null` ohne erreichten Schritt. */
    private fun expected(proof: ProcessFieldProvenance, subject: CandidateSubject): ProcessFieldProvenance? {
        val way = definition.recordedPath(write, proof)
        if (!way.reached) return null
        val rules = way.results.associate { it.stepId to dependencies(condition(it.stepId), subject) }
        val fields = step.fields.mapValues { (_, expr) -> dependencies(expr, subject) }
        return try {
            ProcessFieldEvidence(write, definition, way, rules, fields, lockedVersion).properties(step)
                .singleOrNull { it.attributeId == proof.attributeId }
        } catch (_: ProcessStandwahl.ProvenanceMissing) {
            null
        }
    }

    private fun condition(stepId: String): Expr? = conditions[(definition.step(stepId) as Step.EvaluateRule).ruleId]

    private fun dependencies(expr: Expr?, subject: CandidateSubject) = CandidateDependencies(
        expr.directReads().map { name ->
            val version = subject.positionVersions[name] ?: subject.inputObjectVersion
            CandidateRead(subject.instance.typeId, subject.instance.id, version, name)
        },
    )

    /** Vergleich je Regel und Feld zwischen dem damaligen Eingang [source] und O. */
    private inner class Inputs(private val source: CandidateSubject, private val decided: Map<String, Boolean>) {
        private val written by lazy { evaluate(step, source, decided)?.values }
        private val onOriginal by lazy {
            if (source === original) written else evaluate(step, original, decided)?.values
        }

        fun rule(stepId: String): Effect {
            val condition = condition(stepId)
            if (condition.readsPath()) return bySameReads(condition)
            val rule = definition.step(stepId)
            fun matched(subject: CandidateSubject) = evaluate(rule, subject, decided)?.matched == true
            return when (decided.getValue(stepId)) {
                !matched(source) -> Effect.INVALID
                matched(original) -> Effect.SAME
                else -> Effect.DIFFERENT
            }
        }

        fun field(name: String): Effect {
            val expr = step.fields.getValue(name)
            val before = written
            val now = onOriginal
            if (expr.readsPath() || before == null || now == null) return bySameReads(expr)
            val stored = when (name) {
                "typeId" -> before[name] == TypedValue.Text(after.typeId)
                "objectId" -> before[name] == TypedValue.Text(after.id.toString())
                else -> after.storedEffect(before[name], name.removePrefix("properties."))
            }
            return when {
                !stored -> Effect.INVALID
                sameEffect(before[name], now[name]) -> Effect.SAME
                else -> Effect.DIFFERENT
            }
        }

        private fun bySameReads(expr: Expr?): Effect {
            val same = expr.directReads().all { source.instance.properties[it] == original.instance.properties[it] }
            return if (same) Effect.SAME else Effect.UNKNOWN
        }
    }

    companion object {
        /** Liest ein Feld eines Befehls oder eine Regelbedingung der [definition] einen Relationspfad? */
        fun concerns(definition: ProcessDefinition, conditions: Map<String, Expr>): Boolean =
            definition.steps.any { step ->
                when (step) {
                    is Step.EvaluateRule -> conditions[step.ruleId].readsPath()
                    is Step.ApplyCommand -> step.fields.values.any { it.readsPath() }
                    is Step.Branch, is Step.WaitForEvent, is Step.WaitForTimer, is Step.EmitEvent -> false
                }
            }
    }
}

/** Die Nachprüfung kennt den Weg der Eigenschreibung aus ihrem Beleg, auch nach einem späteren Wegwechsel. */
internal fun ProcessDefinition.preview(
    write: ProcessInstance, step: Step.ApplyCommand, fields: List<ProcessFieldProvenance>,
): ((List<String>, String) -> Boolean)? {
    val way = fields.firstNotNullOfOrNull { field -> recordedPath(write, field).takeIf { it.reached } } ?: return null
    return preview(way, step, write, emptyList())
}

/** Die aufgezeichneten Entscheidungen bestimmen den damaligen Weg, die Prüfung der Feldbelege folgt je Position. */
private fun ProcessDefinition.recordedPath(
    write: ProcessInstance, proof: ProcessFieldProvenance,
): ProcessStandwahl.Weg {
    val recorded = proof.decisions.associateBy { it.stepId }
    return ProcessStandwahl.walk(this, write) { rule ->
        val decision = recorded[rule.stepId]
        val matched = decision?.ruleState?.takeIf { it != ProvenanceRuleState.NOT_EVALUATED }
        decision?.decisionId?.takeIf { matched != null }?.let {
            ProcessInstance.StepResult(rule.stepId, matched == ProvenanceRuleState.MATCHED, it)
        } to emptySet()
    }
}

private fun Expr?.attributes(): Sequence<Expr.Attr> = when (this) {
    is Expr.Attr -> sequenceOf(this)
    is Expr.Call -> args.asSequence().flatMap { it.attributes() }
    else -> emptySequence()
}

private fun Expr?.readsPath(): Boolean = attributes().any { it.path.isNotEmpty() }

/** Attribute, die der Ausdruck am auslösenden Objekt selbst liest; die Kennung ist unveränderlich. */
private fun Expr?.directReads(): Set<String> =
    attributes().filter { it.path.isEmpty() && it.name != Expr.Attr.ID }.mapTo(linkedSetOf()) { it.name }
