package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CandidateNodeReads
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.attributeNodes

/** Eingaben eines Befehlsfelds eines Kandidaten: die Lesungen je `attr`-Knoten und die gelesenen Regelschritte. */
internal class FieldInputs(nodes: List<CandidateNodeReads>, resultSteps: List<String>) {
    val nodes: List<CandidateNodeReads> = java.util.List.copyOf(nodes)
    val resultSteps: List<String> = java.util.List.copyOf(resultSteps)
}

/**
 * Bildet die Einträge in `originalState` für einen `UPDATE_OBJECT` (SPEC-401 Nr. 4 a) (1) bis (3), SPEC-124) aus den
 * geprüften Kandidaten [o] und [n] derselben Standwahl. [prepare] liest vor der Schreibung alles, was die Einträge
 * nennen; [Prepared.committed] fügt danach allein das Ergebnis des Befehls hinzu und wertet nichts aus (SPEC-457 Nr. 5
 * a)).
 *
 * Ein Eintrag entsteht je Attributposition, die der Befehl von O oder N am auslösenden Objekt nennt. Sein Wert fehlt,
 * wenn O den Schritt nicht erreicht oder ein anderes Objekt nennt. Seine Urheber sind die von O für diesen Befehl, ohne
 * erreichten Schritt die seines Wegs.
 */
internal class OriginalStateRecording(
    private val current: ProcessInstance,
    private val step: Step.ApplyCommand,
    private val event: ObjectInstance,
    private val locked: ObjectInstance,
    private val o: CheckedProcessCandidate,
    private val n: CheckedProcessCandidate,
    private val history: ProcessVersionHistory,
) {
    private val entries = current.originalState.orEmpty()

    /** Der Eintrag, aus dem O eine Position hat. */
    private val sources = entries.filter { it.value != null }.associateBy { it.attributeId }

    /** Einträge für den Fall, dass [chosen] wirkt. */
    fun prepare(chosen: CheckedProcessCandidate, commandId: String): Prepared {
        val fields = if (names(o) || names(n)) step.fields.keys.filter { it.startsWith(PROPERTIES) } else emptyList()
        val drafts = fields.map { field ->
            val attributeId = field.removePrefix(PROPERTIES)
            val origin = if (names(o)) origin(field, attributeId, chosen) else Origin.None
            Draft(attributeId, origin, adopted(attributeId, chosen))
        }
        return Prepared(commandId, drafts, names(chosen))
    }

    inner class Prepared internal constructor(
        private val commandId: String, private val drafts: List<Draft>, private val subjectNamed: Boolean,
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
                    commandId, draft.attributeId, version, value, o.causes, draft.adopted.takeUnless { applied },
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

    private fun names(candidate: CheckedProcessCandidate): Boolean =
        candidate.values?.get("objectId") == TypedValue.Text(locked.id.toString()) &&
            candidate.values?.get("typeId") == TypedValue.Text(locked.typeId)

    /**
     * Herkunft des Werts, den O schrieb. Was nach dem Schritt an der Position steht, folgt aus dem wirkenden Befehl,
     * sonst aus dem gesperrten Stand. Den Wert eines pseudonymisierten Attributs vergleicht das an den beiden
     * berechneten Werten; mit einer gespeicherten Form ist er ungleich.
     */
    private fun origin(field: String, attributeId: String, chosen: CheckedProcessCandidate): Origin {
        val value: ObjectValue? = o.values?.get(field)
        val after = if (names(chosen)) chosen.values?.get(field) else locked.properties[attributeId]
        return when {
            sameEffect(value, after) -> Origin.AfterStep
            sameEffect(value, event.properties[attributeId]) -> Origin.Fixed(OriginalValue.Version(event.version))
            else -> Origin.Fixed(OriginalValue.Inputs(inputs(field)))
        }
    }

    /**
     * Die Eingaben von O für [field]. Nennt die Auswertung nicht jeden Knoten einmal oder passt eine Lesung nicht zu
     * ihrem Knoten ([fits]), ist das `CAUSES_MISSING` (SPEC-457 Nr. 6 g)).
     */
    private fun inputs(field: String): List<OriginalInput> {
        val read = o.fieldInputs[field]
        val nodes = step.fields.getValue(field).attributeNodes()
        if (read == null || read.nodes.map { it.expressionPath } != nodes.map { it.expressionPath } ||
            nodes.zip(read.nodes).any { (node, reads) -> !fits(node.attr, reads.reads) }
        ) causesMissing("${step.stepId}: Lesungen des Felds $field")
        return nodes.zip(read.nodes) { node, reads ->
            OriginalInput.Expression(node.expressionPath, reads.reads.map { position ->
                val source = if (node.attr.path.isEmpty()) sources[position.attributeId] else null
                source?.let { OriginalRead.Entry(it.commandId, it.attributeId) } ?: OriginalRead.Position(
                    position.typeId, position.objectId, position.version, position.attributeId,
                )
            })
        } + read.resultSteps.map { id ->
            OriginalInput.Result(id, o.results.firstOrNull { it.stepId == id }?.matched)
        }
    }

    /**
     * Eine direkte Lesung nennt genau die Position des auslösenden Objekts in der Version, in der O sie trägt (SPEC-457
     * Nr. 5 a)), eine über Relationen je Weg das Attribut des Knotens.
     */
    private fun fits(attr: Expr.Attr, reads: List<CandidateRead>): Boolean =
        if (attr.path.isNotEmpty()) reads.all { it.attributeId == attr.name }
        else reads == listOf(CandidateRead(
            event.typeId, event.id, o.positionVersions[attr.name] ?: o.inputObjectVersion, attr.name,
        ))

    /**
     * `adoptedCauses` für den Fall `NO_EFFECT`: die Urheber der fremden Änderungen, die [n] für den Feldwert oder den
     * Weg zum Befehl las, auch über frühere Einträge. `null`, wenn O wirkt oder N nichts Fremdes las.
     */
    private fun adopted(attributeId: String, chosen: CheckedProcessCandidate) =
        if (chosen.kind != ProcessDecisionBasis.Candidate.N) null else {
            val reads = n.fieldProvenance.single { it.attributeId == attributeId }.reads.mapTo(mutableSetOf()) {
                it.attributeId
            }
            history.adopted(reads, entries).reduceOrNull(ProcessStandwahl::union)
        }

    private companion object {
        const val PROPERTIES = OriginalStateValues.PROPERTIES
    }
}
