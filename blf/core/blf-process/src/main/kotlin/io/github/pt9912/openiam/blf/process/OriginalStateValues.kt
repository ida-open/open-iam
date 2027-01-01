package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.RecordedFieldInputs
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.AttributeNode
import io.github.pt9912.openiam.blf.model.ResultNode
import io.github.pt9912.openiam.blf.model.inputNodes

/** Wert eines Eintrags in `originalState` auf O. */
internal sealed interface RecordedValue {
    data class Known(val value: ObjectValue?, val evaluated: Boolean = false) : RecordedValue

    /** Die Position ist bei der Lesung auf O offen nach SPEC-401 Nr. 4 a) (5). */
    data object Open : RecordedValue
}

/**
 * Bildet die Werte der Einträge in `originalState` auf O (SPEC-401 Nr. 4 a) (2)), je Eintrag einmal in der Reihenfolge
 * der Liste. Ein Eintrag mit Version nimmt den Wert der Position aus dieser Version des auslösenden Objekts [own].
 * Einer mit Eingaben wertet den Feldausdruck seines Schritts in [definition] auf genau ihnen aus: direkte Positionen aus
 * [own], frühere Einträge aus dieser Bildung, Endobjekte eines Pfads in ihrer gespeicherten Version. Relationen und
 * heutige Werte liest er nicht.
 *
 * Aus [versions] kommt keine Version eines anderen Mandanten; sie fehlt wie die eines gelöschten Objekts.
 *
 * [RecordedValue.Open] ist ein Eintrag, dessen Eingaben fehlen, selbst offen sind oder nicht je `attr`-Knoten genau
 * einen Eintrag nennen (SPEC-124), und einer, dessen Auswertung mit einem Code aus [FAILED] scheitert. Jeder andere
 * Fehler reicht durch, auch ein fehlender oder nicht nachgewiesener Regelstand (SPEC-401 Nr. 4 a) (5)).
 */
internal class OriginalStateValues(
    private val tx: Transaction,
    private val current: ProcessInstance,
    private val definition: ProcessDefinition,
    private val event: ObjectInstance,
    private val own: Map<Long, ObjectInstance>,
    private val versions: ObjectVersionProvenanceStore,
    private val evaluation: ProcessCandidateCauseEvaluation,
) {
    private class Unreadable : RuntimeException(null, null, false, false)

    private val known = mutableMapOf<OriginalRead.Entry, RecordedValue>()

    fun of(entry: OriginalStateEntry, source: OriginalValue): RecordedValue {
        val value = try {
            when (source) {
                is OriginalValue.Version ->
                    RecordedValue.Known(ownVersion(source.version).properties[entry.attributeId])
                is OriginalValue.Inputs -> RecordedValue.Known(evaluated(entry, source.inputs), evaluated = true)
                OriginalValue.Open -> RecordedValue.Open
            }
        } catch (_: Unreadable) {
            RecordedValue.Open
        } catch (failure: BlfException) {
            if (failure.code !in FAILED) throw failure
            RecordedValue.Open
        }
        known[OriginalRead.Entry(entry.commandId, entry.attributeId)] = value
        return value
    }

    private fun evaluated(entry: OriginalStateEntry, inputs: List<OriginalInput>): ObjectValue {
        val stepId = entry.commandId.removePrefix("${current.instanceId}:").substringBeforeLast(':')
        val step = definition.steps.firstOrNull { it.stepId == stepId } as? Step.ApplyCommand ?: unreadable()
        val field = PROPERTIES + entry.attributeId
        val required = step.fields[field]?.inputNodes() ?: unreadable()
        val nodes = required.filterIsInstance<AttributeNode>()
        val expressions = inputs.filterIsInstance<OriginalInput.Expression>()
        val results = inputs.filterIsInstance<OriginalInput.Result>()
        if (expressions.map { it.expressionPath }.sorted() != nodes.map { it.expressionPath }.sorted() ||
            results.map { it.stepId } != required.filterIsInstance<ResultNode>().map { it.stepId }
        ) unreadable()
        val attributes = nodes.associate { it.expressionPath to it.attr }
        val direct = mutableMapOf<String, OriginalRead>()
        val paths = mutableMapOf<List<String>, List<ObjectInstance>>()
        for (expression in expressions) {
            val attribute = attributes.getValue(expression.expressionPath)
            if (expression.reads.any { it.attributeId != attribute.name }) unreadable()
            if (attribute.path.isEmpty()) {
                direct.once(attribute.name, expression.reads.singleOrNull() ?: unreadable())
            } else {
                paths.once(attribute.path, expression.reads.map(::target))
            }
        }
        val resolved = direct.mapValues { directValue(it.value) }
        val properties = resolved.mapNotNull { (name, known) -> known.value?.let { name to it } }.toMap()
        return evaluation.evaluateRecorded(
            tx, current.tenantId, current.stepRef(stepId), field,
            RecordedFieldInputs(
                event.copy(properties = properties), paths,
                results.mapNotNull { result -> result.matched?.let { result.stepId to it } }.toMap(),
                resolved.filterValues { it.evaluated }.keys,
            ),
        )
    }

    /** Zwei Knoten derselben Lesung nennen dieselben Eingaben. */
    private fun <K, V> MutableMap<K, V>.once(key: K, value: V) {
        if (getOrPut(key) { value } != value) unreadable()
    }

    private fun directValue(read: OriginalRead): RecordedValue.Known = when (read) {
        is OriginalRead.Entry -> known[read] as? RecordedValue.Known ?: unreadable()
        is OriginalRead.Position -> {
            if (!isOwn(read)) unreadable()
            val version = ownVersion(read.version)
            RecordedValue.Known(if (read.attributeId == Expr.Attr.ID) null else version.properties[read.attributeId])
        }
    }

    private fun target(read: OriginalRead): ObjectInstance {
        if (read !is OriginalRead.Position) unreadable()
        own[read.version]?.takeIf { isOwn(read) }?.let { return it }
        return versions.read(tx, current.tenantId, read.typeId, read.objectId, read.version, read.version)
            .singleOrNull()?.instance ?: unreadable()
    }

    private fun isOwn(read: OriginalRead.Position) = read.typeId == event.typeId && read.objectId == event.id

    private fun ownVersion(version: Long): ObjectInstance = own[version] ?: unreadable()

    private fun unreadable(): Nothing = throw Unreadable()

    companion object {
        const val PROPERTIES = "properties."
        private val FAILED = setOf(
            ErrorCode.EVALUATION_ERROR, ErrorCode.EVALUATION_BASIS_DORMANT, ErrorCode.EVALUATION_BUDGET_EXCEEDED,
            ErrorCode.EVALUATION_TIMEOUT,
        )
    }
}

/**
 * Urheber der Einträge je Attributposition: die Vereinigung aller Einträge der Position, auch der ohne Wert (SPEC-402
 * Nr. 7 d)). Sie zählen für O, sobald O die Position liest oder ein daraus berechnetes Attribut (SPEC-401 Nr. 4 a)
 * (3)). [inputs] nennt zu gelesenen Attributen die Eingänge nach den aktiven Ständen und endet ohne Antwort mit
 * [CalculationInputsUnavailable].
 */
internal class RecordedCauses(
    entries: List<OriginalStateEntry>, private val instance: CauseSet, private val inputs: (Set<String>) -> Set<String>,
) {
    private val positions = entries.groupBy({ it.attributeId }, { it.causes })
        .mapValues { (_, causes) -> ProcessStandwahl.union(causes.first(), causes.drop(1)) }

    /**
     * Urheber der Einträge, die in eine Menge mit den gelesenen Attributen [reads] eingehen: einer Regel oder aller
     * Felder eines Befehls. [inputs] ist nur gefragt, wenn ein Eintrag an einer anderen Position diese Menge neben den
     * Urhebern der Instanz änderte (SPEC-457 Nr. 6 i) (1)).
     */
    fun of(reads: Set<String>): List<CauseSet> {
        val direct = positions.filterKeys { it in reads }
        val known = ProcessStandwahl.union(instance, direct.values.toList())
        val decisive = (positions - direct.keys).any { (_, causes) -> ProcessStandwahl.union(known, causes) != known }
        if (reads.isEmpty() || !decisive) return direct.values.toList()
        val names = inputs(reads)
        return positions.filterKeys { it in names }.values.toList()
    }

    companion object {
        /** N zählt keine Einträge. */
        fun none(instance: CauseSet) = RecordedCauses(emptyList(), instance) { it }
    }
}

/** Direkt gelesene Attribute des auslösenden Objekts. */
internal fun Collection<CandidateDependencies>.attributes(): Set<String> =
    flatMap { it.reads }.mapTo(mutableSetOf()) { it.attributeId }
