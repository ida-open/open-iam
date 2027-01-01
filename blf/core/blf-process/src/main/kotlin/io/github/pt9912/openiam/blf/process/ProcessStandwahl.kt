package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateDependencies
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ProcessCandidateCauseEvaluation
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedAttributeRead
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.StoreAnswers
import io.github.pt9912.openiam.blf.model.checked
import java.util.UUID

/**
 * Standwahl eines fälligen `APPLY_COMMAND` (SPEC-401 Nr. 4) für eine Instanz mit Ereignisversion. Sie sperrt
 * das auslösende Objekt `EXCLUSIVE` vor der Versionslesung (SPEC-386 Nr. 6), liest die Versionen von der
 * Ereignisversion bis zur gesperrten und überlagert die Ereignisversion für O je Eintrag in `originalState`; die
 * Urheber der Einträge zählen für O, sobald es ihre Position liest (Nr. 4 a) (3)). Führt die Instanz keine Liste,
 * überlagert O je belegter Eigenwirkung (Nr. 4 a) (6)). Für einen `UPDATE_OBJECT` trägt die Wahl die Bildung der neuen
 * Einträge ([Wahl.recording]).
 * N liest den gesperrten Stand (Nr. 4 a), b)).
 * Jeder Kandidat geht den Regel- und Verzweigungsweg vom ersten Schritt neu; erreicht er den fälligen Schritt, wertet
 * er dessen Felder aus.
 *
 * Die Wahl folgt c): Bei gleichem Weg und gleichen Feldern O; sonst O, wenn ein Befehl von O oder N mit
 * `identityId`, `objectId`, `sourceId`, `targetId` oder `previousTargetId` eine hinzugekommene Identität nennt
 * ([Grund.ADDED_IDENTITY]), sonst O, wenn der N-Zweig nach e) gesperrt ist ([Grund.RETURN_LIMIT]), sonst N.
 * Hinzugekommen ist eine `identityId` oder `personId` eines Urhebers einer relevanten Fremdänderung, die kein
 * Urheber des Auslöseereignisses trägt. Zu den relevanten Ursprüngen zählen die gelesenen Versionen einer
 * Eigenkopie. Die Urheber von O sind die der Instanz, die von N zusätzlich die der relevanten Fremdänderungen; zu
 * beiden kommen die Mengen der Stände, die der Kandidat für seine Felder und die `BRANCH` seines Wegs gelesen hat
 * (SPEC-402 Nr. 7 e)). Sie gehen nicht in die hinzugekommenen Identitäten ein.
 *
 * Gesperrt ist der N-Zweig, wenn N an einem `BRANCH` das Ziel nimmt, das `branchReturns` der Instanz für diesen
 * Branch als verlassen nennt, und keine Version nach der dort genannten gesperrten Version ein Attribut ändert, das
 * die Regel dieses Branch für N liest (e)).
 *
 * Bei offener Lesung auf O hat N Vorrang nach a) (5). Sonst oder bei Abweisung prüft der Schritt die möglichen
 * Entzüge auf O in der Reihenfolge der Verzweigungen mit den Urhebern beider Kandidaten.
 *
 * Liest N auf seinem Weg oder in einem Feld ein unbestimmtes Attribut, hat es keinen Befehl, und c) gilt nicht
 * (a) (7)): O wirkt, wenn sein nächster Befehl ein Entzug ist, mit [Grund.ADDED_IDENTITY] bei einer betroffenen
 * hinzugekommenen Identität, sonst mit [Grund.UNDETERMINED_ATTRIBUTE]. Dasselbe gilt für einen Regelschritt
 * ([decide]). Ohne Entzug bleibt es beim Fehler von N. Beide Kandidaten sind vor der ersten Schreibung der Transaktion
 * ausgewertet.
 *
 * Ein gesperrtes Objekt und eine Version eines anderen Mandanten gelten als fehlend (SPEC-300 Nr. 5); ein gesperrtes
 * Objekt anderer Kennung oder anderen Typs ist `PERSISTENCE_UNAVAILABLE` (SPEC-441 Nr. 1 a)).
 * Fehlt die Ereignisversion in der Historie, ist das `EVALUATION_ERROR` (g), bisheriger Pfad).
 * [ProvenanceMissing] folgt, wenn die Herkunft der Ereignisversion oder einer relevanten Version fehlt, wenn eine
 * Version zwischen beiden in der Historie fehlt oder ein erforderlicher Feld- oder Wegbeleg fehlt (g)).
 *
 * Grenze: Die Zuordnung weiterer Identitäten einer Person nach SPEC-348 liegt in IAM und fehlt hier (slice-061).
 */
internal class ProcessStandwahl(
    private val objects: LockedObjects,
    versions: ObjectVersionProvenanceStore,
    private val evaluation: ProcessCandidateCauseEvaluation,
    private val ledger: CommandLedger,
    private val pseudonyms: ProcessPseudonymComparison? = null,
    private val historicalDefinition: (Transaction, TenantId, UUID) -> ProcessDefinition?,
) {
    private val versions = versions.checked()

    enum class Grund {
        FOREIGN_CHANGE, ADDED_IDENTITY, RETURN_LIMIT, UNDETERMINED_ATTRIBUTE, REVOKED_IN_DOUBT, REJECTED_FALLBACK,
    }

    /**
     * Ein Kandidat: Weg bis zum fälligen Schritt oder bis `END`, die dabei genommenen Branches, Regelergebnisse,
     * Felder, Urheber der Instanz und in [stands] die Mengen, von denen Wirkung und Erreichen abhängen.
     */
    data class Kandidat(
        val kind: ProcessDecisionBasis.Candidate,
        val weg: Weg,
        val values: Map<String, ObjectValue>?,
        val causes: CauseSet,
        val inputObjectVersion: Long,
        val fieldProvenance: List<ProcessFieldProvenance>,
        val reads: Set<String>,
        val positionVersions: Map<String, Long>,
        val observation: CandidatePositionObservation,
        val stands: List<CauseSet> = emptyList(),
        val fieldInputs: Map<String, FieldInputs> = emptyMap(),
        val adopted: List<CauseSet> = emptyList(),
    ) {
        val path: List<String> get() = weg.path
        val results: List<ProcessInstance.StepResult> get() = weg.results

        fun basis(stepId: String, lockedVersion: Long): ProcessDecisionBasis {
            val overlays = weg.ruleReads[stepId].orEmpty().filter { it in positionVersions }
                .groupBy { positionVersions.getValue(it) }.toSortedMap().map { (version, attributes) ->
                    ProcessDecisionBasis.OwnOverlay(version, attributes.sorted())
                }
            return ProcessDecisionBasis(kind, inputObjectVersion, overlays, lockedVersion)
        }
    }

    /**
     * Ausgang der Wahl; [grund] fehlt, wenn O wegen gleichem Weg und gleichen Feldern wirkt. [recording] steht bei
     * einem `UPDATE_OBJECT` einer Instanz mit `originalState`.
     */
    class Wahl(
        val gewaehlt: CheckedProcessCandidate,
        private val original: CheckedProcessCandidate?,
        val grund: Grund?,
        val gelaufen: Weg,
        val eventVersion: Long,
        val lockedVersion: Long,
        val folge: Folgegrundlage?,
        val recording: OriginalStateRecording? = null,
        val onRejection: Folgegrundlage? = null,
        val revocations: Sequence<CheckedProcessCandidate> = emptySequence(),
        val onlyRevocations: Boolean = false,
        val affected: Boolean = false,
        val rejection: ProcessRejection? = null,
    ) {
        val open get() = original == null
        val o get() = checkNotNull(original)
    }

    /**
     * Ein am Branch [branchId] genommenes Ziel [target]; [position] ist die Zahl der Schritte des Wegs davor.
     */
    class Abzweig(val branchId: String, val target: String, val position: Int)

    /**
     * Weg vom ersten Schritt bis zum gesuchten Schritt oder bis `END`: Schritte ohne `BRANCH`, Regelergebnisse, die
     * genommenen Branches und je Regelschritt die Attribute, die seine Auswertung liest.
     */
    class Weg(
        val path: List<String>,
        val results: List<ProcessInstance.StepResult>,
        val reached: Boolean,
        val abzweige: List<Abzweig>,
        val ruleReads: Map<String, Set<String>> = emptyMap(),
    ) {
        /** Die Mengen der Regelresultate, über die die genommenen `BRANCH` entscheiden (SPEC-402 Nr. 7 e)). */
        fun branchCauses(definition: ProcessDefinition): List<CauseSet> = abzweige
            .map { (definition.step(it.branchId) as Step.Branch).on }.distinct()
            .mapNotNull { rule -> results.firstOrNull { it.stepId == rule }?.causeSet() }
    }

    /** Auslöser einer Folgeinstanz nach f): Ereignis der gesperrten Version und Urheber der Versionen danach. */
    class Folgegrundlage(val locked: ObjectVersionWithProvenance, val causes: CauseSet)

    /** Fehlende Herkunft nach g); [lockedVersion] ist die gesperrte Version des auslösenden Objekts. */
    class ProvenanceMissing(
        message: String, val lockedVersion: Long, val followUp: Folgegrundlage? = null,
    ) : RuntimeException(message)

    /**
     * [conditions] nennt je `ruleId` die Bedingung der Regeln, die [definition] auswertet. Scheitert O, gilt sein
     * Fehler vor dem von N; allein ein Entzug nach a) (7) geht ihm vor, dessen Weg am nächsten Befehl endet.
     */
    fun chooseCommand(
        tx: Transaction,
        current: ProcessInstance,
        definition: ProcessDefinition,
        step: Step.ApplyCommand,
        conditions: Map<String, Expr> = emptyMap(),
    ): Wahl {
        val bound = Gebunden(definition, conditions)
        val ground = ground(tx, current, bound, step, lock(tx, current, definition, step))
        val versions = ground.versions
        val locked = versions.locked
        val preview = definition.preview(ground.gelaufen, step, current, ground.history.values)
        var failed: BlfException? = null
        val o = try {
            originalCandidate(tx, current, bound, ground, until = preview)
        } catch (_: OpenRead) {
            null
        } catch (failure: BlfException) {
            failed = failure
            null
        }
        val reads = mutableSetOf<String>()
        val visited = mutableListOf<Step>()
        val walked = try {
            candidate(tx, current, definition, ProcessDecisionBasis.Candidate.N,
                CandidateSubject(locked, locked.version, evaluatedAttributes = emptySet()), locked.version,
                reads = reads, visited = visited, until = preview).also {
                if (it.values.orEmpty().containsValue(UndeterminedValue)) {
                    throw UndeterminedAttributeRead(ErrorCode.EVALUATION_BASIS_DORMANT)
                }
            }
        } catch (read: UndeterminedAttributeRead) {
            return revocation(tx, current, bound, ground, reads + read.attributes()) ?: throw failed ?: read
        } catch (failure: BlfException) {
            if (failed != null) throw failed
            if (!ProcessRejection.evaluation(failure)) throw failure
            val positions = reads + (visited + step).flatMap { it.namedPositions(bound.conditions) }
            if (o == null) {
                if (!versions.readOmitted(current, positions)) throw failure
                return choose(tx, current, bound, ground, step, null, null, positions)
            }
            val retry = failedEvaluation(current, bound, step, ground, o, positions, failure)
            val recording = recording(current, step, o, null, versions, OriginalFieldEquality(tx, pseudonyms))
            return ground.wahl(o, o, Grund.REJECTED_FALLBACK, recording, retry)
        }
        if (failed != null) throw failed
        return choose(tx, current, bound, ground, step, o, walked)
    }

    /**
     * Gemeinsame Bindung von N für die Wahl am Befehl und an der offenen Regel (SPEC-401 Nr. 4 i)).
     * Nach einem Fehler an der ausgelassenen Position zählt allein die Herkunft für den Entzug im Zweifel.
     */
    private fun choose(
        tx: Transaction, current: ProcessInstance, bound: Gebunden, ground: Grundlage, step: Step,
        o: CheckedProcessCandidate?, evaluated: Kandidat?, failedReads: Set<String> = emptySet(),
    ): Wahl {
        val versions = ground.versions
        val changes = if (evaluated == null) versions.foreignChanges(failedReads) else emptyList()
        val basis = evaluated ?: Kandidat(ProcessDecisionBasis.Candidate.N, ground.gelaufen, null, current.causes,
            versions.locked.version, emptyList(), failedReads, emptyMap(),
            CandidateObservationAccumulator().complete(failedReads), stands = changes)
        val n = CheckedProcessCandidate.locked(tx, current, step.stepId, basis, versions)
        if (o == null) return chooseOpen(tx, current, bound, ground, step, n, changes)
        return resolved(tx, current, bound.definition, ground, step as Step.ApplyCommand, o, n)
    }

    private fun resolved(
        tx: Transaction, current: ProcessInstance, definition: ProcessDefinition, ground: Grundlage,
        step: Step.ApplyCommand, o: CheckedProcessCandidate, n: CheckedProcessCandidate,
    ): Wahl {
        val versions = ground.versions
        val grund = reason(current, definition, ground, o, n)
        val omitted = grund == Grund.FOREIGN_CHANGE && versions.readOmitted(current, n.reads)
        val limited = grund == Grund.RETURN_LIMIT &&
            limits(current, definition, ground.gelaufen, n, versions).any { it.afterRejection }
        val rejection = ProcessRejection.route(definition, step, o, ground.gelaufen, n.causes,
            omittedRead = omitted, afterRejection = limited)
        val gewaehlt = if (grund == Grund.FOREIGN_CHANGE && !omitted) n else o
        val recording = recording(current, step, o, n, versions, OriginalFieldEquality(tx, pseudonyms))
        return ground.wahl(gewaehlt, o, if (omitted) Grund.REJECTED_FALLBACK else grund, recording, rejection)
    }

    private fun failedEvaluation(
        current: ProcessInstance, bound: Gebunden, step: Step, ground: Grundlage, o: CheckedProcessCandidate,
        positions: Set<String>, failure: BlfException, inputs: Set<String> = positions,
    ): ProcessRejection {
        val foreign = ground.versions.foreignChanges(positions)
        val causes = union(current.triggerCauses ?: current.causes, foreign)
        val omitted = ground.versions.readOmitted(current, inputs)
        val route = ProcessRejection.route(bound.definition, step, o, ground.gelaufen, causes,
            failure, foreign, omittedRead = omitted)
        if (!route.pending && !omitted) throw failure
        return route
    }

    /** Vorrang von N und mögliche Entzüge auf O bei offener Position nach SPEC-401 Nr. 4 a) (5). */
    private fun chooseOpen(
        tx: Transaction, current: ProcessInstance, bound: Gebunden, ground: Grundlage, step: Step,
        n: CheckedProcessCandidate, changes: List<CauseSet>,
    ): Wahl {
        val versions = ground.versions
        val definition = bound.definition
        val subject = checkNotNull(versions.overlay)
        val paths = OpenRoutes(definition, current, ground.gelaufen.path, subject, versions.open,
            bound.conditions, recorded(tx, current, subject)) { node, results ->
            ground.evaluations.read(node) {
                evaluateCandidateWithCauses(evaluation, tx, definition, current, node, subject, results)
            }
        }
        paths.search()
        val added = added(n.changeAuthors + changes, current.triggerCauses ?: current.causes)
        val affected = affects(n.values, added) || paths.commands.values.any { command ->
            affects(command.values, added) || added.isNotEmpty() && command.uncertain.any { it in SUBJECT_FIELDS }
        }
        val blocked = limits(current, definition, ground.gelaufen, n, versions).isNotEmpty()
        val onlyRevocations = step !is Step.ApplyCommand || versions.readOmitted(current, n.reads) ||
            (affected || blocked) && (n.values == null || step.commandType !in REVOCATIONS)
        val revocations = paths.possibleRevocations(n).map { originalCandidate(tx, current, bound, ground, it) }
            .iterator()
        if (onlyRevocations && !revocations.hasNext()) {
            throw ProvenanceMissing(
                "offene Position", versions.locked.version,
                if (affected) ground.trigger() else null,
            )
        }
        val o = paths.commands[step.stepId]
        val equality = OriginalFieldEquality(tx, pseudonyms)
        val recording = (step as? Step.ApplyCommand)?.let {
            recording(current, it, null, n, versions, equality, o?.uncertain.orEmpty(), o, subject, paths)
        }
        return Wahl(n, null, Grund.FOREIGN_CHANGE, ground.gelaufen, versions.event.version,
            versions.locked.version, null, recording, if (affected) ground.trigger() else null,
            revocations.asSequence(), onlyRevocations, affected)
    }

    /** Grund der Wahl nach c); `null` bei gleichem Weg und gleichen Feldern. */
    private fun reason(
        current: ProcessInstance, definition: ProcessDefinition, ground: Grundlage,
        o: CheckedProcessCandidate, n: CheckedProcessCandidate,
    ): Grund? {
        val added = added(n.changeAuthors, current.triggerCauses ?: current.causes)
        return when {
            o.path == n.path && o.values == n.values -> null
            affects(o.values, added) || affects(n.values, added) -> Grund.ADDED_IDENTITY
            limits(current, definition, ground.gelaufen, n, ground.versions).isNotEmpty() -> Grund.RETURN_LIMIT
            else -> Grund.FOREIGN_CHANGE
        }
    }

    /** Ergebnis des Regelschritts unter der Objektsperre. */
    sealed interface Regelwahl {
        /** N hat unter der Objektsperre ein Ergebnis. */
        class Ergebnis(val result: ProcessInstance.StepResult) : Regelwahl

        /** Der Schritt setzt mit O fort. */
        class Entzug(val wahl: Wahl) : Regelwahl
    }

    /**
     * Wertet den fälligen Regelschritt [step] unter der Objektsperre auf N aus. Liest N ein unbestimmtes Attribut,
     * entscheidet O nach a) (7). Bei einem Auswertungsfehler oder einer ausgelassenen Position gilt k) (4).
     */
    fun decide(
        tx: Transaction, current: ProcessInstance, definition: ProcessDefinition, step: Step.EvaluateRule,
        conditions: Map<String, Expr>,
    ): Regelwahl {
        val locked = lock(tx, current, definition, step)
        val bound = Gebunden(definition, conditions)
        val n = try {
            evaluateCandidateWithCauses(evaluation, tx, definition, current, step,
                CandidateSubject(locked, locked.version, evaluatedAttributes = emptySet()), current.matched())
        } catch (read: UndeterminedAttributeRead) {
            val ground = ground(tx, current, bound, step, locked)
            return Regelwahl.Entzug(revocation(tx, current, bound, ground, read.attributes()) ?: throw read)
        } catch (failure: BlfException) {
            if (!ProcessRejection.evaluation(failure)) throw failure
            val ground = ground(tx, current, bound, step, locked)
            return ruleFallback(tx, current, bound, step, ground, failure, null)
        }
        val inputs = n.evaluated.inputs.result
        if (current.originalState.orEmpty().any { it.omitted }) {
            val reads = n.evaluated.inputs.ruleDependencies?.reads.orEmpty().mapTo(mutableSetOf()) { it.attributeId }
            val ground = ground(tx, current, bound, step, locked)
            val positions = reads + ground.gelaufen.ruleInputs(definition, step, conditions)
            if (ground.versions.readOmitted(current, positions)) {
                val observation = CandidateObservationAccumulator()
                observation.include(n.evaluated)
                val attempt = Kandidat(ProcessDecisionBasis.Candidate.N, ground.gelaufen, null, current.causes,
                    locked.version, emptyList(), positions, emptyMap(), observation.complete(reads),
                    stands = n.reads.contributions(current.results) + ground.gelaufen.branchCauses(definition))
                return ruleFallback(tx, current, bound, step, ground, null, attempt)
            }
        }
        return Regelwahl.Ergebnis(ProcessInstance.StepResult(
            step.stepId, inputs.matched == true, checkNotNull(inputs.decisionId),
            causes = n.reads.resultCauses(current.results),
        ))
    }

    private fun ruleFallback(
        tx: Transaction, current: ProcessInstance, bound: Gebunden, step: Step.EvaluateRule, ground: Grundlage,
        failure: BlfException?, locked: Kandidat?,
    ): Regelwahl {
        val positions = ground.gelaufen.path.flatMapTo(mutableSetOf()) {
            bound.definition.step(it).namedPositions(bound.conditions)
        }
        val inputs = ground.gelaufen.ruleInputs(bound.definition, step, bound.conditions)
        val o = try {
            val preview = bound.definition.preview(ground.gelaufen, step, current, ground.history.values)
            originalCandidate(tx, current, bound, ground, until = preview)
        } catch (_: OpenRead) {
            if (locked == null && !ground.versions.readOmitted(current, inputs)) {
                throw ProvenanceMissing("offene Position", ground.versions.locked.version)
            }
            return Regelwahl.Entzug(choose(tx, current, bound, ground, step, null, locked, positions))
        }
        val route = if (failure != null) {
            failedEvaluation(current, bound, step, ground, o, positions, failure, inputs)
        } else {
            val n = checkNotNull(locked)
            val causes = union(current.causes, n.stands + ground.versions.foreign(n.reads))
            ProcessRejection.route(bound.definition, step, o, ground.gelaufen, causes,
                omittedRead = true)
        }
        return Regelwahl.Entzug(ground.wahl(o, o, Grund.REJECTED_FALLBACK, rejection = route))
    }

    /**
     * Wahl von O, wenn N an den Positionen [reads] ein unbestimmtes Attribut las (a) (7)): O wirkt, wenn sein nächster
     * Befehl nach dem gemeinsamen Weg ein Entzug ist, auch hinter Warteschritten. Der Weg von O endet dort und an einem
     * nicht ausgeführten `EMIT_EVENT`, das selbst die nächste Wirkung ist. `null`, wenn kein Entzug folgt oder die
     * Instanz keine leere Liste `originalState` führt (a) (6)).
     *
     * Grenze: Ein Eintrag in `originalState` schließt die Wahl aus, auch wenn er nicht in das Attribut eingeht
     * (slice-643).
     */
    private fun revocation(
        tx: Transaction, current: ProcessInstance, bound: Gebunden, ground: Grundlage, reads: Set<String>,
    ): Wahl? {
        if (current.originalState?.isEmpty() != true) return null
        val definition = bound.definition
        val run = ground.gelaufen.path
        val o = originalCandidate(tx, current, bound, ground) { path, id ->
            val executed = id != current.currentStep && run.take(path.size + 1) == path + id
            !executed && definition.step(id).let { it is Step.ApplyCommand || it is Step.EmitEvent }
        }
        val next = o.path.lastOrNull()?.takeIf { o.weg.reached }?.let(definition::step) as? Step.ApplyCommand
        if (next?.commandType !in REVOCATIONS) return null
        val foreign = ground.versions.checkedForeign(reads).contributions
        val affected = affects(o.values, added(foreign, current.triggerCauses ?: current.causes))
        return ground.wahl(o, o, if (affected) Grund.ADDED_IDENTITY else Grund.UNDETERMINED_ATTRIBUTE)
    }

    private fun lock(
        tx: Transaction, current: ProcessInstance, definition: ProcessDefinition, step: Step,
    ): ObjectInstance {
        val typeId = checkNotNull(definition.trigger.typeId)
        val objectId = checkNotNull(current.subjectId)
        val found = objects.lock(tx, current.tenantId, typeId, objectId)
        return StoreAnswers.ownObject(current.tenantId, typeId, objectId, found)
            ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "${step.stepId}: auslösendes Objekt fehlt")
    }

    /** Belegte Versionen vom Ereignis bis zum gesperrten Stand und der gelaufene Weg. */
    private inner class Grundlage(
        val history: Map<Long, ObjectVersionWithProvenance>, val versions: ProcessVersionHistory, val gelaufen: Weg,
    ) {
        val evaluations = RouteEvaluations()

        fun trigger(): Folgegrundlage? {
            val locked = versions.locked.version
            val event = versions.event.version
            if (event == locked || history[locked]?.provenance?.objectEvent == null) return null
            return followUp(history, event, locked)
        }

        fun wahl(
            gewaehlt: CheckedProcessCandidate, o: CheckedProcessCandidate, grund: Grund?,
            recording: OriginalStateRecording? = null,
            rejection: ProcessRejection? = null,
        ): Wahl {
            val event = versions.event.version
            val locked = versions.locked.version
            val folge = if (grund == Grund.ADDED_IDENTITY) followUp(history, event, locked) else null
            return Wahl(gewaehlt, o, grund, gelaufen, event, locked, folge, recording, rejection = rejection)
        }
    }

    private fun ground(
        tx: Transaction, current: ProcessInstance, bound: Gebunden, step: Step, locked: ObjectInstance,
    ): Grundlage {
        val definition = bound.definition
        val eventVersion = checkNotNull(current.triggerObjectVersion)
        val history = versions.read(tx, current.tenantId, locked.typeId, locked.id, eventVersion, locked.version)
            .associateBy { it.instance.version }
        val event = history[eventVersion]
            ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "${step.stepId}: Ereignisversion gelöscht")
        if (event.provenance == null) {
            throw ProvenanceMissing("${step.stepId}: Herkunft der Ereignisversion", locked.version)
        }
        val definitions = mutableMapOf(current.instanceId to definition)
        val versions = ProcessVersionHistory(history, event.instance, locked, current.instanceId,
            legacyFields(tx, current, definition, history.values)) { write ->
            val source = definitions[write.instanceId] ?: lookupWriter(tx, current.tenantId, write.instanceId)
                ?.also { definitions[write.instanceId] = it }
            source?.writtenFields(write, locked.typeId)
        }
        return Grundlage(history, versions, taken(definition, current))
    }

    /** O bis zum fälligen Schritt, mit [until] bis zu dem Schritt, für den es zutrifft, oder bis `END`. */
    private fun originalCandidate(
        tx: Transaction, current: ProcessInstance, bound: Gebunden, ground: Grundlage,
        possible: Kandidat? = null,
        until: (List<String>, String) -> Boolean = { _, id -> id == current.currentStep },
    ): CheckedProcessCandidate {
        val versions = ground.versions
        val o = possible ?: original(tx, current, bound, ground.history, versions).let { subject ->
            candidate(tx, current, bound.definition, ProcessDecisionBasis.Candidate.O, subject, versions.locked.version,
                recorded(tx, current, subject), evaluatedSteps = ground.evaluations, until = until)
        }
        return CheckedProcessCandidate.original(tx, current, possible?.path?.last() ?: current.currentStep, o, versions)
    }

    /** Urheber der Einträge für O; die Eingänge nennt [evaluation] (SPEC-457 Nr. 6 i)). */
    private fun recorded(tx: Transaction, current: ProcessInstance, subject: CandidateSubject) =
        RecordedCauses(current.originalState.orEmpty(), current.causes) { reads ->
            calculationInputs { evaluation.calculationInputs(tx, current.tenantId, subject.instance.typeId, reads) }
        }

    private fun recording(
        current: ProcessInstance, step: Step.ApplyCommand, o: CheckedProcessCandidate?, n: CheckedProcessCandidate?,
        versions: ProcessVersionHistory, equality: OriginalFieldEquality, uncertain: Set<String> = emptySet(),
        possible: OpenRoutes.Fields? = null, subject: CandidateSubject? = null, paths: OpenRoutes? = null,
    ): OriginalStateRecording? =
        if (current.originalState == null || step.commandType != UPDATE_OBJECT) null
        else OriginalStateRecording(current, step, versions.event, versions.locked, o, n, versions,
            uncertain, possible, subject, paths, equality)

    /** Grundlage O: aus `originalState`, ohne Liste aus den belegten Eigenwirkungen (Nr. 4 a) (6)). */
    private fun original(
        tx: Transaction, current: ProcessInstance, bound: Gebunden,
        history: Map<Long, ObjectVersionWithProvenance>, versions: ProcessVersionHistory,
    ): CandidateSubject {
        val entries = current.originalState
            ?: return versions.original { own, previousO, previousN, after, unproven ->
                checkedPositions(tx, current, bound, own, previousO,
                    CandidateSubject(previousN, previousN.version, evaluatedAttributes = emptySet()),
                    after, unproven, versions.locked.version)
            }
        val values = OriginalStateValues(tx, current, bound.definition, versions.event,
            history.mapValues { it.value.instance }, this.versions, evaluation)
        return versions.recorded(entries, values::of)
    }

    /**
     * Der N-Zweig ist nach e) gesperrt: N nimmt an einem Branch das in `branchReturns` verlassene Ziel, der
     * [gelaufen]e Weg dort ein anderes. Seit der Grenze fehlt eine relevante Fremdänderung an den für N
     * gelesenen Attributen.
     */
    private fun limits(
        current: ProcessInstance,
        definition: ProcessDefinition,
        gelaufen: Weg,
        n: CheckedProcessCandidate,
        versions: ProcessVersionHistory,
    ): List<ProcessInstance.BranchReturn> = n.weg.abzweige.mapNotNull { abzweig ->
        val limit = current.branchReturns.firstOrNull { it.branchId == abzweig.branchId }
            ?: return@mapNotNull null
        if (limit.fromTarget != abzweig.target) return@mapNotNull null
        if (gelaufen.abzweige.none { it.branchId == abzweig.branchId && it.target != abzweig.target }) {
            return@mapNotNull null
        }
        val rule = (definition.step(abzweig.branchId) as Step.Branch).on
        val branchReads = n.weg.ruleReads[rule].orEmpty()
        limit.takeUnless { versions.foreignSince(it.throughObjectVersion, branchReads) }
    }

    internal fun candidate(
        tx: Transaction,
        current: ProcessInstance,
        definition: ProcessDefinition,
        kind: ProcessDecisionBasis.Candidate,
        subject: CandidateSubject,
        lockedVersion: Long,
        recorded: RecordedCauses = RecordedCauses.none(current.causes),
        reads: MutableSet<String> = mutableSetOf(),
        visited: MutableList<Step>? = null,
        evaluatedSteps: RouteEvaluations = RouteEvaluations(),
        until: (List<String>, String) -> Boolean = { _, id -> id == current.currentStep },
    ): Kandidat {
        val observations = CandidateObservationAccumulator()
        val rules = linkedMapOf<String, CandidateDependencies>()
        val rulePositions = mutableMapOf<String, Set<String>>()
        var fields = emptyMap<String, CandidateDependencies>()
        var fieldInputs = emptyMap<String, FieldInputs>()
        val matched = mutableMapOf<String, Boolean>()
        val decided = mutableListOf<ProcessInstance.StepResult>()
        val stands = mutableListOf<CauseSet>()
        val weg = walk(definition, until) { rule ->
            visited?.add(rule)
            val bound = evaluatedSteps.read(rule) {
                evaluateCandidateWithCauses(evaluation, tx, definition, current, rule, subject, matched.toMap())
            }
            val evaluated = bound.evaluated
            observations.include(evaluated)
            val inputs = evaluated.inputs
            inputs.ruleDependencies?.let { rules[rule.stepId] = it }
            val dependencies = inputs.ruleDependencies
            val ruleReads = buildSet {
                dependencies?.reads.orEmpty().mapTo(this) { it.attributeId }
                dependencies?.resultSteps.orEmpty().forEach { addAll(rulePositions[it].orEmpty()) }
            }
            rulePositions[rule.stepId] = ruleReads
            reads += ruleReads
            val matchedNow = inputs.result.matched == true
            matched[rule.stepId] = matchedNow
            val result = ProcessInstance.StepResult(
                rule.stepId, matchedNow, inputs.result.decisionId
                    ?: throw ProvenanceMissing("fehlende Entscheidung für ${rule.stepId}", lockedVersion),
                causes = bound.reads.resultCauses(decided, recorded.of(listOfNotNull(dependencies).attributes())),
            )
            decided += result
            result to ruleReads
        }
        val command = definition.step(current.currentStep) as? Step.ApplyCommand
        val due = command?.takeIf { weg.reached && weg.path.last() == it.stepId }
        val values = if (due == null) null else {
            val bound = evaluatedSteps.read(due) {
                evaluateCandidateWithCauses(evaluation, tx, definition, current, due, subject, matched.toMap())
            }
            stands += bound.reads.contributions(decided)
            val evaluated = bound.evaluated
            observations.include(evaluated)
            val inputs = evaluated.inputs
            fields = inputs.fieldDependencies
            stands += recorded.of(fields.values.attributes())
            fieldInputs = bound.fieldInputs()
            fields.values.flatMap { it.reads }.forEach { reads += it.attributeId }
            inputs.result.values
        }
        val proofs = if (due == null) emptyList() else
            ProcessFieldEvidence(current, definition, weg, rules, fields, lockedVersion).properties(due)
        return Kandidat(
            kind, weg, values, current.causes, subject.inputObjectVersion, proofs, reads, subject.positionVersions,
            observations.complete(reads), weg.branchCauses(definition) + stands, fieldInputs,
        )
    }

    private class Gebunden(val definition: ProcessDefinition, val conditions: Map<String, Expr>)

    /**
     * Prüft den gebundenen Schreibschritt an seinen beiden damaligen Eingängen, ohne den Befehl anzuwenden. Liest die
     * Definition einen Relationspfad, gilt allein der gespeicherte Beleg ([ProcessPathWrite]); nennt er die Wirkung auf
     * O nicht, bleibt die Position ungeklärt. Ohne Pfad bestätigt die Auswertung beider Eingänge.
     */
    private fun checkedPositions(
        tx: Transaction, current: ProcessInstance, bound: Gebunden, write: ProcessWriteProvenance,
        original: CandidateSubject, previous: CandidateSubject, after: ObjectInstance,
        unproven: Set<String>, lockedVersion: Long,
    ): Map<String, Boolean> {
        val definition = bound.definition
        val step = definition.steps.filterIsInstance<Step.ApplyCommand>().firstOrNull { it.stepId == write.stepId }
            ?: return emptyMap()
        val pathChanges = write.commandId.substringAfterLast(':').toLongOrNull() ?: return emptyMap()
        if (pathChanges !in 0..current.pathChanges || step.commandType != UPDATE_OBJECT ||
            write.commandId != "${current.instanceId}:${step.stepId}:$pathChanges") return emptyMap()
        val historical = current.copy(currentStep = step.stepId, pathChanges = pathChanges)
        if (!ProcessPathWrite.concerns(definition, bound.conditions)) {
            val preview = definition.preview(historical, step, write.fields) ?: return emptyMap()
            val o = candidate(tx, historical, definition, ProcessDecisionBasis.Candidate.O, original,
                lockedVersion, until = preview)
            val n = candidate(tx, historical, definition, ProcessDecisionBasis.Candidate.N, previous,
                lockedVersion, until = preview)
            return ProcessHistoricalWrite(after, o, n, unproven).overlays(write.fields)
        }
        val recorded = ProcessPathWrite(definition, historical, bound.conditions, original, previous, after,
            lockedVersion) { evaluatedStep, subject, results ->
            withoutValue {
                evaluateCandidateWithCauses(evaluation, tx, definition, historical, evaluatedStep, subject, results)
                    .evaluated.inputs.result
            }
        }
        return write.fields.mapNotNull { proof ->
            recorded.overlay(proof, unproven)?.let { proof.attributeId to it }
        }.toMap()
    }

    /** `null`, wenn die Auswertung am heutigen Relationsstand keinen Wert ergibt. */
    private fun <T> withoutValue(evaluate: () -> T): T? = try {
        evaluate()
    } catch (failure: BlfException) {
        if (failure.code !in WITHOUT_VALUE) throw failure
        null
    }

    /**
     * Eine bestehende aktive Instanz kann einen Objektbefehl vor Einführung der Positionsbelege ausgeführt haben.
     * Der Ergebniseintrag hält APPLIED und das Ziel fest. Der unveränderliche Beleg einer neuen Eigenversion trägt
     * dieselbe Befehlskennung. Die Differenz nennt Felder mit zweifelhaftem Bezug zu einer älteren Version. Eine
     * Instanz mit `originalState` hat keine solchen Befehle.
     */
    private fun legacyFields(
        tx: Transaction, current: ProcessInstance, definition: ProcessDefinition,
        history: Collection<ObjectVersionWithProvenance>,
    ): Set<String> {
        val start = checkNotNull(current.triggerObjectVersion)
        val complete = history.none { it.instance.version > start && it.provenance?.processWrite == null }
        if (current.originalState != null || complete) {
            return emptySet()
        }
        val recorded = history.mapNotNull { it.provenance?.processWrite?.commandId }.toSet()
        val updates = definition.steps.filterIsInstance<Step.ApplyCommand>().filter {
            it.commandType == UPDATE_OBJECT &&
                (it.fields["typeId"] as? Expr.Literal)?.value == definition.trigger.typeId?.let(TypedValue::Text)
        }
        return buildSet {
            for (step in updates) {
                for (visit in 0..current.pathChanges) {
                    val id = "${current.instanceId}:${step.stepId}:$visit"
                    if (id in recorded) continue
                    val key = CommandKey(
                        current.tenantId, CommandCaller.Process(current.instanceId), "ProcessCommands.execute", id,
                    )
                    val replay = ledger.lookup(tx, key) ?: continue
                    val result = JsonReader.read(replay.result) as Map<*, *>
                    if (result["outcome"] == "APPLIED" && result["resourceId"] == current.subjectId.toString()) {
                        addAll(step.writtenFields())
                        break
                    }
                }
            }
        }
    }

    /** Fehlt das gebundene Regelpaket, ist die Herkunft ungeklärt. Fehler der Datenhaltung bleiben wiederholbar. */
    private fun lookupWriter(tx: Transaction, tenant: TenantId, id: UUID): ProcessDefinition? = try {
        historicalDefinition(tx, tenant, id)
    } catch (failure: BlfException) {
        if (failure.code != ErrorCode.RULE_SNAPSHOT_UNAVAILABLE) throw failure
        null
    }

    private fun ProcessDefinition.writtenFields(write: ProcessWriteProvenance, type: String): Set<String>? {
        val step = steps.firstOrNull { it.stepId == write.stepId } as? Step.ApplyCommand ?: return null
        val visit = write.commandId.substringAfterLast(':').toLongOrNull() ?: return null
        if (visit < 0 || write.commandId != "${write.instanceId}:${write.stepId}:$visit" ||
            step.commandType != UPDATE_OBJECT ||
            (step.fields["typeId"] as? Expr.Literal)?.value != TypedValue.Text(type)) {
            return null
        }
        return step.writtenFields()
    }

    private fun Step.ApplyCommand.writtenFields(): Set<String> = fields.keys
        .filter { it.startsWith("properties.") }.mapTo(mutableSetOf()) { it.removePrefix("properties.") }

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

    companion object {
        private const val UPDATE_OBJECT = "UPDATE_OBJECT"
        val REVOCATIONS = setOf("END_ASSIGNMENT", "DELETE_RELATION")
        private val WITHOUT_VALUE = setOf(ErrorCode.EVALUATION_ERROR, ErrorCode.EVALUATION_BASIS_DORMANT)
        private val SUBJECT_FIELDS = listOf("identityId", "objectId", "sourceId", "targetId", "previousTargetId")

        /**
         * Weg vom ersten Schritt bis zu dem Schritt, für den [until] nach dem Weg davor zutrifft, oder bis `END`;
         * [decide] liefert je Regelschritt das Ergebnis und die gelesenen Attribute.
         */
        fun walk(
            definition: ProcessDefinition,
            until: (List<String>, String) -> Boolean,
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
            while (id != ProcessDefinition.END && !until(path, id) && id !in path) {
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
            val reached = id != ProcessDefinition.END && until(path, id)
            return Weg(if (reached) path + id else path, results, reached, abzweige, ruleReads)
        }

        /** Weg bis zum fälligen Schritt von [current] oder bis `END`. */
        fun walk(
            definition: ProcessDefinition,
            current: ProcessInstance,
            decide: (Step.EvaluateRule) -> Pair<ProcessInstance.StepResult?, Set<String>>,
        ): Weg = walk(definition, { _, id -> id == current.currentStep }, decide)

        /** Der gelaufene Weg der Instanz aus ihren gespeicherten Resultaten. */
        fun taken(definition: ProcessDefinition, current: ProcessInstance): Weg = walk(definition, current) { rule ->
            current.results.firstOrNull { it.stepId == rule.stepId } to emptySet()
        }

        fun union(first: CauseSet, others: List<CauseSet>): CauseSet = others.fold(first, ::union)

        fun union(first: CauseSet, second: CauseSet): CauseSet = CauseSet.of(
            first.origins + second.origins, first.actors + second.actors, first.unknown || second.unknown,
        )
    }
}

private fun UndeterminedAttributeRead.attributes() = reads.mapTo(mutableSetOf()) { it.attributeId }

/** Der ausdrücklich genannte Nachfolger eines Schritts; `BRANCH` nennt keinen. */
internal fun next(step: Step): String? = when (step) {
    is Step.EvaluateRule -> step.next
    is Step.WaitForEvent -> step.next
    is Step.WaitForTimer -> step.next
    is Step.ApplyCommand -> step.next
    is Step.EmitEvent -> step.next
    is Step.Branch -> null
}
