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
import io.github.pt9912.openiam.blf.api.ObjectValue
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
 * `identityId`, `objectId`, `sourceId`, `targetId` oder `previousTargetId` eine hinzugekommene Identität nennt
 * ([Grund.ADDED_IDENTITY]), sonst O, wenn der N-Zweig nach e) gesperrt ist ([Grund.RETURN_LIMIT]), sonst N.
 * Hinzugekommen ist eine `identityId` oder `personId` eines Urhebers einer relevanten Fremdänderung, die kein
 * Urheber des Auslöseereignisses trägt. Relevant ist eine Version nach der Ereignisversion, die ein Attribut ändert,
 * das N auf seinem Weg oder in seinen Feldern liest. Die Urheber von O sind die der Instanz, die von N zusätzlich die
 * der relevanten Fremdänderungen.
 *
 * Gesperrt ist der N-Zweig, wenn N an einem `BRANCH` das Ziel nimmt, das `branchReturns` der Instanz für diesen
 * Branch als verlassen nennt, und keine Version nach der dort genannten gesperrten Version ein Attribut ändert, das
 * die Regel dieses Branch für N liest (e)).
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
    enum class Grund { FOREIGN_CHANGE, ADDED_IDENTITY, RETURN_LIMIT }

    /**
     * Ein Kandidat: Weg bis zum fälligen Schritt oder bis `END`, die dabei genommenen Branches, Regelergebnisse,
     * Felder und Urheber.
     */
    class Kandidat(
        val kind: ProcessDecisionBasis.Candidate,
        val weg: Weg,
        val values: Map<String, ObjectValue>?,
        val causes: CauseSet,
        val inputObjectVersion: Long,
    ) {
        val path: List<String> get() = weg.path
        val results: List<ProcessInstance.StepResult> get() = weg.results
    }

    /** Ausgang der Wahl; [grund] fehlt, wenn O wegen gleichem Weg und gleichen Feldern wirkt. */
    class Wahl(
        val gewaehlt: Kandidat,
        val o: Kandidat,
        val grund: Grund?,
        val gelaufen: Weg,
        val eventVersion: Long,
        val lockedVersion: Long,
        val folge: Folgegrundlage?,
    )

    /**
     * Ein am Branch [branchId] genommenes Ziel [target]; [position] ist die Zahl der Schritte des Wegs davor.
     */
    class Abzweig(val branchId: String, val target: String, val position: Int)

    /**
     * Weg vom ersten Schritt bis zum fälligen Schritt oder bis `END`: Schritte ohne `BRANCH`, Regelergebnisse, die
     * genommenen Branches und je Regelschritt die Attribute, die seine Auswertung liest.
     */
    class Weg(
        val path: List<String>,
        val results: List<ProcessInstance.StepResult>,
        val reached: Boolean,
        val abzweige: List<Abzweig>,
        val ruleReads: Map<String, Set<String>> = emptyMap(),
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
        val gelaufen = walk(definition, current) { rule ->
            current.results.firstOrNull { it.stepId == rule.stepId } to emptySet()
        }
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
            returnLimited(current, definition, gelaufen, n, history, locked.version) -> Grund.RETURN_LIMIT
            else -> Grund.FOREIGN_CHANGE
        }
        val folge = if (grund == Grund.ADDED_IDENTITY) followUp(history, eventVersion, locked.version) else null
        val gewaehlt = if (grund == Grund.FOREIGN_CHANGE) n else o
        return Wahl(gewaehlt, o, grund, gelaufen, eventVersion, locked.version, folge)
    }

    private fun Kandidat.withCauses(causes: CauseSet) = Kandidat(kind, weg, values, causes, inputObjectVersion)

    /**
     * Der N-Zweig ist nach e) gesperrt: N nimmt an einem Branch das in `branchReturns` verlassene Ziel, der
     * [gelaufen]e Weg dort ein anderes, und keine Version nach der dort gesperrten bis [lockedVersion] ändert ein
     * Attribut, das die Regel des Branch für N liest.
     */
    private fun returnLimited(
        current: ProcessInstance,
        definition: ProcessDefinition,
        gelaufen: Weg,
        n: Kandidat,
        history: Map<Long, ObjectVersionWithProvenance>,
        lockedVersion: Long,
    ): Boolean = n.weg.abzweige.any { abzweig ->
        val limit = current.branchReturns.firstOrNull { it.branchId == abzweig.branchId }
            ?: return@any false
        if (limit.fromTarget != abzweig.target) return@any false
        if (gelaufen.abzweige.none { it.branchId == abzweig.branchId && it.target != abzweig.target }) return@any false
        val rule = (definition.step(abzweig.branchId) as Step.Branch).on
        val branchReads = n.weg.ruleReads[rule].orEmpty()
        (limit.throughObjectVersion + 1..lockedVersion).none { version ->
            changed(history[version - 1], history[version]).any { it in branchReads }
        }
    }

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
            val ruleReads = inputs.ruleDependencies?.reads.orEmpty().map { it.attributeId }.toSet()
            reads += ruleReads
            val matchedNow = inputs.result.matched == true
            matched[rule.stepId] = matchedNow
            ProcessInstance.StepResult(rule.stepId, matchedNow, checkNotNull(inputs.result.decisionId)) to ruleReads
        }
        val values = if (!weg.reached) null else {
            val inputs = evaluation.evaluate(
                tx, current.tenantId, current.stepRef(current.currentStep), subject, matched.toMap(),
                current.correlationId,
            )
            inputs.fieldDependencies.values.flatMap { it.reads }.forEach { reads += it.attributeId }
            inputs.result.values
        }
        return Kandidat(kind, weg, values, causes, instance.version)
    }

    /**
     * Weg vom ersten Schritt bis zum fälligen Schritt oder bis `END`; [decide] liefert je Regelschritt das Ergebnis
     * und die gelesenen Attribute.
     */
    private fun walk(
        definition: ProcessDefinition,
        current: ProcessInstance,
        decide: (Step.EvaluateRule) -> Pair<ProcessInstance.StepResult?, Set<String>>,
    ): Weg {
        val path = mutableListOf<String>()
        val results = mutableListOf<ProcessInstance.StepResult>()
        val matched = mutableMapOf<String, Boolean>()
        val abzweige = mutableListOf<Abzweig>()
        val ruleReads = mutableMapOf<String, Set<String>>()
        fun settle(from: String): String {
            var id = from
            while (id != ProcessDefinition.END) {
                val branch = definition.step(id) as? Step.Branch ?: return id
                id = if (matched[branch.on] == true) branch.then else branch.otherwise
                abzweige += Abzweig(branch.stepId, id, path.size)
            }
            return id
        }
        var id = settle(definition.steps.first().stepId)
        while (id != ProcessDefinition.END && id != current.currentStep && id !in path) {
            path += id
            val step = definition.step(id)
            if (step is Step.EvaluateRule) {
                val (result, read) = decide(step)
                matched[step.stepId] = result?.matched == true
                result?.let { results += it }
                ruleReads[step.stepId] = read
            }
            id = settle(next(step) ?: definition.following(step))
        }
        val reached = id == current.currentStep
        return Weg(if (reached) path + id else path, results, reached, abzweige, ruleReads)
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
        if (changed(before, after).none { it in reads }) return@mapNotNull null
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

    private fun affects(values: Map<String, ObjectValue>?, added: Set<UUID>): Boolean =
        values != null && SUBJECT_FIELDS.any { name ->
            val text = (values[name] as? TypedValue.Text)?.value ?: return@any false
            runCatching { UUID.fromString(text) }.getOrNull() in added
        }

    /** Attribute, deren Wert sich von [before] zu [after] unterscheidet; fehlt eine der Versionen, keine. */
    private fun changed(before: ObjectVersionWithProvenance?, after: ObjectVersionWithProvenance?): List<String> {
        if (before == null || after == null) return emptyList()
        return (before.instance.properties.keys + after.instance.properties.keys)
            .filter { before.instance.properties[it] != after.instance.properties[it] }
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
