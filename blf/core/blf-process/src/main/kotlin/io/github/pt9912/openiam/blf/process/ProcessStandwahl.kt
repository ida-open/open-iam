package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ProcessCandidateEvaluation
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import java.util.UUID

/**
 * Standwahl eines fälligen `APPLY_COMMAND` (SPEC-401 Nr. 4) für eine Instanz mit Ereignisversion. Sie sperrt
 * das auslösende Objekt `EXCLUSIVE` vor der Versionslesung (SPEC-386 Nr. 6), liest die Versionen von der
 * Ereignisversion bis zur gesperrten und bildet O auf der Ereignisversion und N auf der gesperrten (Nr. 4 a), b)).
 * Jeder Kandidat geht den Regel- und Verzweigungsweg vom ersten Schritt neu; erreicht er den fälligen Schritt, wertet
 * er dessen Felder aus.
 *
 * Die Wahl folgt c): Bei gleichem Weg und gleichen Feldern O; sonst O, wenn ein Befehl von O oder N mit
 * `identityId`, `objectId`, `sourceId`, `targetId` oder `previousTargetId` eine hinzugekommene Identität nennt, sonst
 * N. Hinzugekommen ist eine `identityId` oder `personId` eines Urhebers einer relevanten Fremdänderung, die kein
 * Urheber des Auslöseereignisses trägt. Relevant ist eine Version nach der Ereignisversion, die ein Attribut ändert,
 * das N auf seinem Weg oder in seinen Feldern liest. Die Urheber von O sind die der Instanz, die von N zusätzlich die
 * der relevanten Fremdänderungen.
 *
 * Fehlt die Ereignisversion in der Historie, ist das `EVALUATION_ERROR` (g), bisheriger Pfad).
 * [ProvenanceMissing] folgt, wenn die Herkunft der Ereignisversion oder einer relevanten Version fehlt, wenn eine
 * Version zwischen beiden in der Historie fehlt oder wenn eine relevante Version aus dieser Instanz stammt (g)).
 *
 * Grenze: Die Zuordnung weiterer Identitäten einer Person nach SPEC-348 liegt in IAM und fehlt hier (slice-061). Eine
 * eigene Version mit Positionsbeleg gehört zu Nr. 4 a) und endet hier ebenfalls mit [ProvenanceMissing] (slice-545).
 */
internal class ProcessStandwahl(
    private val objects: LockedObjects,
    private val versions: ObjectVersionProvenanceStore,
    private val evaluation: ProcessCandidateEvaluation,
) {
    enum class Grund { FOREIGN_CHANGE, ADDED_IDENTITY }

    /** Ein Kandidat: Weg bis zum fälligen Schritt oder bis `END`, Regelergebnisse, Felder und Urheber. */
    class Kandidat(
        val kind: ProcessDecisionBasis.Candidate,
        val path: List<String>,
        val results: List<ProcessInstance.StepResult>,
        val values: Map<String, TypedValue>?,
        val causes: CauseSet,
        val inputObjectVersion: Long,
    )

    /** Ausgang der Wahl; [grund] fehlt, wenn O wegen gleichem Weg und gleichen Feldern wirkt. */
    class Wahl(
        val gewaehlt: Kandidat,
        val o: Kandidat,
        val grund: Grund?,
        val gelaufen: List<String>,
        val eventVersion: Long,
        val lockedVersion: Long,
        val folge: Folgegrundlage?,
    )

    /** Auslöser einer Folgeinstanz nach f): Ereignis der gesperrten Version und Urheber der Versionen danach. */
    class Folgegrundlage(val locked: ObjectVersionWithProvenance, val causes: CauseSet)

    /** Fehlende Herkunft nach g); [lockedVersion] ist die gesperrte Version des auslösenden Objekts. */
    class ProvenanceMissing(message: String, val lockedVersion: Long) : RuntimeException(message)

    fun choose(
        tx: Transaction,
        current: ProcessInstance,
        definition: ProcessDefinition,
        step: Step.ApplyCommand,
    ): Wahl {
        val eventVersion = checkNotNull(current.triggerObjectVersion)
        val subjectId = checkNotNull(current.subjectId)
        val locked = objects.lock(tx, current.tenantId, definition.trigger.typeId, subjectId)
            ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "${step.stepId}: auslösendes Objekt fehlt")
        val history = versions.read(tx, current.tenantId, locked.typeId, locked.id, eventVersion, locked.version)
            .associateBy { it.instance.version }
        val event = history[eventVersion]
            ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "${step.stepId}: Ereignisversion gelöscht")
        if (event.provenance == null) {
            throw ProvenanceMissing("${step.stepId}: Herkunft der Ereignisversion", locked.version)
        }
        val gelaufen = walk(definition, current) { rule -> current.results.firstOrNull { it.stepId == rule.stepId } }
        val o = candidate(tx, current, definition, ProcessDecisionBasis.Candidate.O, event.instance, current.causes)
        val reads = mutableSetOf<String>()
        val nWithoutForeign = candidate(
            tx, current, definition, ProcessDecisionBasis.Candidate.N, locked, current.causes, reads,
        )
        val foreign = foreign(current, history, eventVersion, locked.version, reads)
        val n = nWithoutForeign.withCauses(union(current.causes, foreign))
        val added = added(foreign, current.triggerCauses ?: current.causes)
        val sameWay = o.path == n.path && o.values == n.values
        val grund = when {
            sameWay -> null
            affects(o.values, added) || affects(n.values, added) -> Grund.ADDED_IDENTITY
            else -> Grund.FOREIGN_CHANGE
        }
        val folge = if (grund == Grund.ADDED_IDENTITY) followUp(history, eventVersion, locked.version) else null
        val gewaehlt = if (grund == Grund.FOREIGN_CHANGE) n else o
        return Wahl(gewaehlt, o, grund, gelaufen.path, eventVersion, locked.version, folge)
    }

    private fun Kandidat.withCauses(causes: CauseSet) =
        Kandidat(kind, path, results, values, causes, inputObjectVersion)

    private fun candidate(
        tx: Transaction,
        current: ProcessInstance,
        definition: ProcessDefinition,
        kind: ProcessDecisionBasis.Candidate,
        instance: ObjectInstance,
        causes: CauseSet,
        reads: MutableSet<String> = mutableSetOf(),
    ): Kandidat {
        val subject = CandidateSubject(instance, instance.version)
        val matched = mutableMapOf<String, Boolean>()
        val weg = walk(definition, current) { rule ->
            val inputs = evaluation.evaluate(
                tx, current.tenantId, current.stepRef(rule.stepId), subject, matched.toMap(), current.correlationId,
            )
            inputs.ruleDependencies?.reads?.forEach { reads += it.attributeId }
            val matchedNow = inputs.result.matched == true
            matched[rule.stepId] = matchedNow
            ProcessInstance.StepResult(rule.stepId, matchedNow, checkNotNull(inputs.result.decisionId))
        }
        val values = if (!weg.reached) null else {
            val inputs = evaluation.evaluate(
                tx, current.tenantId, current.stepRef(current.currentStep), subject, matched.toMap(),
                current.correlationId,
            )
            inputs.fieldDependencies.values.flatMap { it.reads }.forEach { reads += it.attributeId }
            inputs.result.values
        }
        return Kandidat(kind, weg.path, weg.results, values, causes, instance.version)
    }

    private class Weg(val path: List<String>, val results: List<ProcessInstance.StepResult>, val reached: Boolean)

    /**
     * Weg vom ersten Schritt bis zum fälligen Schritt oder bis `END`; [decide] liefert je Regelschritt das Ergebnis.
     */
    private fun walk(
        definition: ProcessDefinition,
        current: ProcessInstance,
        decide: (Step.EvaluateRule) -> ProcessInstance.StepResult?,
    ): Weg {
        val path = mutableListOf<String>()
        val results = mutableListOf<ProcessInstance.StepResult>()
        val matched = mutableMapOf<String, Boolean>()
        var id = settleBranches(definition, definition.steps.first().stepId, matched)
        while (id != ProcessDefinition.END && id != current.currentStep && id !in path) {
            path += id
            val step = definition.step(id)
            if (step is Step.EvaluateRule) {
                val result = decide(step)
                matched[step.stepId] = result?.matched == true
                result?.let { results += it }
            }
            id = settleBranches(definition, next(step) ?: definition.following(step), matched)
        }
        val reached = id == current.currentStep
        return Weg(if (reached) path + id else path, results, reached)
    }

    /** Urheber der relevanten Fremdänderungen zwischen Ereignisversion und gesperrter Version. */
    private fun foreign(
        current: ProcessInstance,
        history: Map<Long, ObjectVersionWithProvenance>,
        eventVersion: Long,
        lockedVersion: Long,
        reads: Set<String>,
    ): List<CauseSet> = (eventVersion + 1..lockedVersion).mapNotNull { version ->
        val before = history[version - 1]
        val after = history[version]
        if (before == null || after == null) {
            throw ProvenanceMissing("Version $version fehlt in der Historie", lockedVersion)
        }
        val changed = (before.instance.properties.keys + after.instance.properties.keys)
            .filter { before.instance.properties[it] != after.instance.properties[it] }
        if (changed.none { it in reads }) return@mapNotNull null
        val provenance = after.provenance ?: throw ProvenanceMissing("Herkunft der Version $version", lockedVersion)
        if (provenance.processWrite?.instanceId == current.instanceId) {
            throw ProvenanceMissing("eigene Schreibung in Version $version ohne Positionsbeleg", lockedVersion)
        }
        provenance.causes
    }

    private fun followUp(
        history: Map<Long, ObjectVersionWithProvenance>,
        eventVersion: Long,
        lockedVersion: Long,
    ): Folgegrundlage {
        val locked = checkNotNull(history[lockedVersion])
        if (locked.provenance?.objectEvent == null) throw ProvenanceMissing("Auslöser der Folgeinstanz", lockedVersion)
        val causes = (eventVersion + 1..lockedVersion).map {
            history[it]?.provenance?.causes ?: throw ProvenanceMissing("Herkunft der Version $it", lockedVersion)
        }
        return Folgegrundlage(locked, causes.reduce(::union))
    }

    private fun added(foreign: List<CauseSet>, trigger: CauseSet): Set<UUID> {
        val known = trigger.actors.flatMap { listOfNotNull(it.identityId, it.personId) }.toSet()
        return foreign.flatMap { set -> set.actors.flatMap { listOfNotNull(it.identityId, it.personId) } }
            .filter { it !in known }.toSet()
    }

    private fun affects(values: Map<String, TypedValue>?, added: Set<UUID>): Boolean =
        values != null && SUBJECT_FIELDS.any { name ->
            val text = (values[name] as? TypedValue.Text)?.value ?: return@any false
            runCatching { UUID.fromString(text) }.getOrNull() in added
        }

    companion object {
        private val SUBJECT_FIELDS = listOf("identityId", "objectId", "sourceId", "targetId", "previousTargetId")

        fun union(first: CauseSet, others: List<CauseSet>): CauseSet = others.fold(first, ::union)

        fun union(first: CauseSet, second: CauseSet): CauseSet = CauseSet.of(
            first.origins + second.origins, first.actors + second.actors, first.unknown || second.unknown,
        )
    }
}

/** Der ausdrücklich genannte Nachfolger eines Schritts; `BRANCH` nennt keinen. */
private fun next(step: Step): String? = when (step) {
    is Step.EvaluateRule -> step.next
    is Step.WaitForEvent -> step.next
    is Step.WaitForTimer -> step.next
    is Step.ApplyCommand -> step.next
    is Step.Branch -> null
}
