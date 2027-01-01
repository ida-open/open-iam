package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CandidateNodeReads
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.AttributeNode
import io.github.pt9912.openiam.blf.model.ResultNode
import io.github.pt9912.openiam.blf.model.inputNodes

/** Vergleich mit dem neuen Feldwert für SPEC-401 Nr. 4 a) (8). Für gewöhnliche Attribute gilt `null`. */
fun interface ProcessPseudonymComparison {
    fun same(
        tx: Transaction, resource: ObjectInstance, attribute: String, previous: ObjectValue, evaluated: Boolean,
        proposed: ObjectValue,
    ): Boolean?
}

internal class OriginalFieldEquality(private val tx: Transaction, private val pseudonyms: ProcessPseudonymComparison?) {
    fun same(
        resource: ObjectInstance, attribute: String, proposed: ObjectValue?,
        previous: ObjectValue? = resource.properties[attribute], evaluated: Boolean = false,
    ): Boolean {
        if (previous == null || proposed == null) return previous == proposed
        return pseudonyms?.same(tx, resource, attribute, previous, evaluated, proposed)
            ?: sameEffect(previous, proposed)
    }
}

/** Eingaben eines Befehlsfelds eines Kandidaten: die Lesungen je `attr`-Knoten und die gelesenen Regelschritte. */
internal class FieldInputs(nodes: List<CandidateNodeReads>, resultSteps: List<String>) {
    val nodes: List<CandidateNodeReads> = java.util.List.copyOf(nodes)
    val resultSteps: List<String> = java.util.List.copyOf(resultSteps)
}

/**
 * Bildet die Einträge in `originalState` für einen `UPDATE_OBJECT` (SPEC-401 Nr. 4 a) (1) bis (3), SPEC-124) aus den
 * geprüften Kandidaten [original] und [n] derselben Standwahl. [prepare] liest vor der Schreibung alles, was die Einträge
 * nennen; [Prepared.committed] fügt danach allein das Ergebnis des Befehls hinzu und wertet nichts aus (SPEC-457 Nr. 5
 * a)).
 *
 * Ein Eintrag entsteht je Attributposition, die der Befehl von O oder N am auslösenden Objekt nennt. Sein Wert fehlt,
 * wenn O den Schritt auf keinem Weg erreicht oder stets ein anderes Objekt nennt. Ist das Ziel
 * ungewiss, trägt er `open`. Seine Urheber sind die von O für diesen Befehl, ohne
 * erreichten Schritt die seines Wegs.
 */
internal class OriginalStateRecording(
    private val current: ProcessInstance,
    private val step: Step.ApplyCommand,
    private val event: ObjectInstance,
    private val locked: ObjectInstance,
    private val original: CheckedProcessCandidate?,
    private val n: CheckedProcessCandidate?,
    private val history: ProcessVersionHistory,
    private val uncertain: Set<String>,
    private val possible: OpenRoutes.Fields?,
    private val subject: CandidateSubject?,
    private val paths: OpenRoutes?,
    private val equality: OriginalFieldEquality,
) {
    private val entries = current.originalState.orEmpty()
    private val values = original?.values ?: possible?.values
    private val causes = original?.causes ?: ProcessStandwahl.union(current.causes, checkNotNull(paths).contributions)

    /** Der Eintrag, aus dem O eine Position hat. */
    private val sources = entries.filter { it.value != null }.associateBy { it.attributeId }

    /** Einträge für den Fall, dass [chosen] wirkt. */
    fun prepare(
        chosen: CheckedProcessCandidate, commandId: String, omitted: Boolean,
        failedContributions: List<CauseSet>,
    ): Prepared {
        val openTarget = "objectId" in uncertain &&
            ("typeId" in uncertain || values?.get("typeId") == TypedValue.Text(locked.typeId))
        val fields = if (names(values) || names(n?.values) || openTarget) {
            step.fields.keys.filter { it.startsWith(PROPERTIES) }
        } else emptyList()
        val drafts = fields.map { field ->
            val attributeId = field.removePrefix(PROPERTIES)
            val origin = when {
                openTarget -> Origin.Fixed(OriginalValue.Open)
                !names(values) -> Origin.None
                field in uncertain || paths?.uncertainOnBypass(attributeId, values?.get(field), equality) == true ->
                    Origin.Fixed(OriginalValue.Open)
                else -> origin(field, attributeId, chosen.takeUnless { omitted })
            }
            val adopted = when {
                n == null -> failedContributions.reduceOrNull(ProcessStandwahl::union)
                omitted || chosen.kind == ProcessDecisionBasis.Candidate.N -> adopted(attributeId, n)
                else -> null
            }
            Draft(attributeId, origin, adopted)
        }
        return Prepared(commandId, drafts, names(chosen.values), omitted)
    }

    inner class Prepared internal constructor(
        private val commandId: String, private val drafts: List<Draft>, private val subjectNamed: Boolean,
        private val omitted: Boolean,
    ) {
        /** Die Einträge nach dem Ergebnis [result] des Befehls, das die Version nach dem Schritt bestimmt. */
        fun committed(result: CommandResult): List<OriginalStateEntry> {
            val applied = result.outcome == CommandResult.Outcome.APPLIED
            val version = if (applied && subjectNamed) locked.version + 1 else locked.version
            return drafts.map { draft ->
                val value = when (val origin = draft.origin) {
                    Origin.None -> null
                    Origin.AfterStep -> OriginalValue.Version(version)
                    is Origin.Fixed -> origin.value
                }
                OriginalStateEntry(
                    commandId, draft.attributeId, version, value, causes, draft.adopted.takeUnless { applied },
                    omitted,
                )
            }
        }
    }

    internal class Draft(val attributeId: String, val origin: Origin, val adopted: CauseSet?)

    internal sealed interface Origin {
        data object None : Origin

        /** Die Version nach dem Schritt trägt den Wert von O. */
        data object AfterStep : Origin

        class Fixed(val value: OriginalValue) : Origin
    }

    private fun names(fields: Map<String, ObjectValue>?): Boolean =
        fields?.get("objectId") == TypedValue.Text(locked.id.toString()) &&
            fields["typeId"] == TypedValue.Text(locked.typeId)

    /**
     * Die Position nach dem Schritt stammt aus dem wirkenden Befehl oder dem gesperrten Stand. Ist ihr Wert oder
     * der Ereigniswert gleich dem von O, genügt der Versionsverweis (SPEC-401 Nr. 4 a) (2), (8)).
     */
    private fun origin(field: String, attributeId: String, chosen: CheckedProcessCandidate?): Origin {
        val value = values?.get(field)
        val applied = names(chosen?.values)
        val after = if (applied) chosen?.values?.get(field) else locked.properties[attributeId]
        return when {
            equality.same(locked, attributeId, value, after, applied) -> Origin.AfterStep
            equality.same(event, attributeId, value) -> Origin.Fixed(OriginalValue.Version(event.version))
            original != null || field in possible?.inputs.orEmpty() -> Origin.Fixed(OriginalValue.Inputs(inputs(field)))
            step.fields[field] is Expr.Literal -> Origin.Fixed(OriginalValue.Inputs(emptyList()))
            else -> Origin.Fixed(OriginalValue.Open)
        }
    }

    /**
     * Die Eingaben von O für [field]. Nennt die Auswertung nicht jeden Knoten einmal oder passt eine Lesung nicht zu
     * ihrem Knoten ([fits]), ist das `CAUSES_MISSING` (SPEC-457 Nr. 6 g)).
     */
    private fun inputs(field: String): List<OriginalInput> {
        val read = original?.fieldInputs?.get(field) ?: possible?.inputs?.get(field)
        val inputs = step.fields.getValue(field).inputNodes()
        val nodes = inputs.filterIsInstance<AttributeNode>()
        if (read == null || read.nodes.map { it.expressionPath } != nodes.map { it.expressionPath } ||
            read.resultSteps != inputs.filterIsInstance<ResultNode>().map { it.stepId } ||
            nodes.zip(read.nodes).any { (node, reads) -> !fits(node.attr, reads.reads) }
        ) causesMissing("${step.stepId}: Lesungen des Felds $field")
        val attributes = read.nodes.iterator()
        return inputs.map { node ->
            when (node) {
                is AttributeNode -> OriginalInput.Expression(node.expressionPath, attributes.next().reads.map { pos ->
                    val source = if (node.attr.path.isEmpty()) sources[pos.attributeId] else null
                    source?.let { OriginalRead.Entry(it.commandId, it.attributeId) } ?: OriginalRead.Position(
                        pos.typeId, pos.objectId, pos.version, pos.attributeId,
                    )
                })
                is ResultNode -> {
                    val id = node.stepId
                    val result = original?.results?.firstOrNull { it.stepId == id } ?: paths?.results?.get(id)
                    OriginalInput.Result(id, result?.matched)
                }
            }
        }
    }

    /**
     * Eine direkte Lesung nennt genau die Position des auslösenden Objekts in der Version, in der O sie trägt (SPEC-457
     * Nr. 5 a)), eine über Relationen je Weg das Attribut des Knotens.
     */
    private fun fits(attr: Expr.Attr, reads: List<CandidateRead>): Boolean =
        if (attr.path.isNotEmpty()) reads.all { it.attributeId == attr.name }
        else reads == listOf(CandidateRead(
            event.typeId, event.id, original?.positionVersions?.get(attr.name)
                ?: subject?.positionVersions?.get(attr.name) ?: event.version, attr.name,
        ))

    /**
     * Urheber fremder Änderungen am Feldwert oder Weg von N bei NO_EFFECT und beim Auslassen (SPEC-124).
     */
    private fun adopted(attributeId: String, candidate: CheckedProcessCandidate): CauseSet? {
        val field = candidate.fieldProvenance.singleOrNull { it.attributeId == attributeId }
        val reads = field?.reads?.mapTo(mutableSetOf()) { it.attributeId } ?: candidate.reads
        return history.adopted(reads, entries).reduceOrNull(ProcessStandwahl::union)
    }

    private companion object {
        const val PROPERTIES = OriginalStateValues.PROPERTIES
    }
}
