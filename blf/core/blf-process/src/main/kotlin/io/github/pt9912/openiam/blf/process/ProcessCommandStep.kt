package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UndeterminedAttributeRead
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import java.util.UUID

/**
 * Endgültiges `EVALUATION_ERROR` ohne Wirkung bei fehlender Herkunft (SPEC-401 Nr. 4 g)); [reason] ohne Werte.
 * [events] enthält die mitgegebene Abweisung und das Auswahlereignis für den Commit von `FAILED` (SPEC-123).
 */
internal class FinalWithoutEffect(
    val reason: String,
    event: AuditEventDraft,
    val followUp: ProcessStandwahl.Folgegrundlage? = null,
    rejection: AuditEventDraft? = null,
) : RuntimeException(reason) {
    val events = listOfNotNull(rejection, event)
}

/** Der Befehl verlangt einen anderen Modus des Rechtezählers als den gehaltenen. */
internal class ChangeRightsMode(val mode: CounterMode) : RuntimeException()

/** Eingaben eines Schritts mit der geprüften Urheberausgabe desselben Aufrufs. */
internal class BoundStepInputs(val inputs: StepInputs, val reads: ReadBinding)

/** Legt eine Instanz an; die Felder nennt der Kern. */
internal fun interface InstanceInsert {
    fun insert(start: ProcessStart)
}

/**
 * Fälliger `APPLY_COMMAND` des Kerns. Unter `ObjectChanged.v2` endet ein frischer Befehl einer Instanz ohne
 * Ereignisversion mit fehlender Herkunft (SPEC-401 Nr. 4 g)), mit und ohne [standwahl]. Mit Ereignisversion endet er
 * ohne [standwahl] oder ohne [ProcessCandidateCommandHandler] auf dem `EVALUATION_ERROR`-Pfad ohne gebundenen Handler
 * (SPEC-401 Nr. 3 b)). Bei einem anderen Auslöser wertet er die Felder am Stand beim Schritt aus und ruft `execute`
 * mit den Urhebern der Instanz, der gelesenen Stände und der Regelresultate jedes `BRANCH` auf dem gelaufenen Weg
 * (SPEC-402 Nr. 7 e)).
 * Sonst wählt [ProcessStandwahl] den Kandidaten (SPEC-401 Nr. 4 c)); der Schritt sperrt danach die Instanz
 * `EXCLUSIVE`, bereitet den gewählten Kandidaten vor und wendet ihn an. Eine `BlfException` oder `CommandRejected`
 * aus Wahl, Vorbereitung und Anwendung erreicht den Kern als [StepSourceFailure]. Weist die Vorbereitung von N mit
 * `OWN_ADVANTAGE_REJECTED` ab, bereitet er O mit dessen Urhebern vor (d)). Wählt die Wahl O wegen einer
 * hinzugekommenen Identität, legt derselbe Commit die Folgeinstanz an (f)). Fehlende Herkunft (g)) endet mit
 * [FinalWithoutEffect].
 *
 * Führt der gewählte Kandidat, auch O nach dem Rückgriff, einen anderen Weg als den gelaufenen, wechselt der Schritt
 * den Weg ohne Befehl und Command-Eintrag ([Wegwechsel], e)). Die Instanz setzt am Ziel des ersten
 * abweichenden `BRANCH` fort. Beim Entzug im Zweifel prüft die Vorbereitung auch vor dem Wegwechsel,
 * ob die Zuweisung oder Relation besteht. Erst der fällige Schritt wendet den Entzug an.
 *
 * Wirkt N wegen einer Fremdänderung, O nach dem Rückgriff, wegen einer hinzugekommenen Identität oder wegen der
 * Rückwechselgrenze, oder wechselt der Weg, schreibt derselbe Commit genau ein `PROCESS_STEP_SELECTION` mit `EXECUTED`
 * (SPEC-123): Ereignisversion, gesperrte Version, Kandidat, Grund, beim Wegwechsel der Branch und bei der hier
 * angelegten Folgeinstanz ihre Kennung. Ein Wegwechsel bei gleichem Weg und gleichen Feldern beider Kandidaten nennt
 * `BRANCH_CHANGE`. Wirkt O bei gleichem Weg und gleichen Feldern ohne Wegwechsel, entsteht keines.
 *
 * Ein `UPDATE_OBJECT` einer Instanz mit `originalState` liefert deren neue Einträge ([OriginalStateRecording]): Sie
 * liegen vor der Anwendung des Befehls bereit, sein Ergebnis bestimmt allein die Version nach dem Schritt. Ein
 * Wegwechsel und ein Replay liefern keine.
 */
internal class ProcessCommandStep(
    private val handlers: Map<String, ProcessCommandHandler>,
    private val standwahl: ProcessStandwahl?,
    private val commandModes: ProcessCommandModes,
    private val ledger: CommandLedger,
    private val instances: ProcessInstances,
    private val awaiting: ProcessAwaiting,
    private val records: RecordStore,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val evaluate: (Transaction, ProcessInstance, ProcessDefinition, Step) -> BoundStepInputs,
    private val insert: InstanceInsert,
) {
    /** Ausgang der Standwahl ([Gewaehlt]); ohne Standwahl und beim Replay `null`. */
    fun execute(continuation: ContinueProcess, key: CommandKey, replay: CommandReplay?, held: CounterMode): Gewaehlt? {
        if (replay != null) return null
        val tx = continuation.tx
        val current = continuation.current
        val definition = continuation.definition
        val step = definition.step(current.currentStep) as Step.ApplyCommand
        val chooser = standwahl
        val candidateHandler = handlers[step.commandType] as? ProcessCandidateCommandHandler
        val underStandwahl = definition.trigger.eventType == EventTrigger.OBJECT_CHANGED
        if (underStandwahl && current.triggerObjectVersion == null) throw provenanceMissing(current, step, null)
        val handler = if (underStandwahl && (chooser == null || candidateHandler == null)) {
            null
        } else {
            handlers[step.commandType]
        }
        if (chooser != null && underStandwahl && candidateHandler != null) {
            return candidate(continuation, key, held, chooser, candidateHandler)
        }
        val evaluated = stepSource { evaluate(tx, current, definition, step) }
        val inputs = evaluated.inputs
        handler ?: throw StepSourceFailure(
            BlfException(ErrorCode.EVALUATION_ERROR, "${step.commandType}: kein Handler gebunden"),
        )
        checkMode(tx, current, step, inputs.values, held)
        val result = stepSource { executeHandler(continuation, handler, evaluated) }
        checkEnding(step, result.outcome == CommandResult.Outcome.APPLIED, held)
        record(tx, key, result)
        return null
    }

    private fun executeHandler(
        continuation: ContinueProcess, handler: ProcessCommandHandler, evaluated: BoundStepInputs,
    ): CommandResult {
        val current = continuation.current
        val definition = continuation.definition
        val path = ProcessStandwahl.taken(definition, current)
        val stands = path.branchCauses(definition) + evaluated.reads.contributions(current.results)
        val context = commandContext(continuation, path.results, ProcessStandwahl.union(current.causes, stands))
        return handler.execute(continuation.tx, context, evaluated.inputs.values)
    }

    private fun applyPrepared(
        continuation: ContinueProcess, handler: ProcessCandidateCommandHandler, prepared: PreparedProcessCommand,
    ): CommandResult = handler.apply(continuation.tx, prepared)

    /**
     * Sperre des Rechtezählers für `END_ASSIGNMENT` nach SPEC-386 Nr. 6: `ADVANCE`, wenn der Versuch eine Zuweisung
     * beendet ([ends]), sonst `SHARED`. Weicht sie vom gehaltenen Modus ab, beginnt der Schritt nach dem Rollback mit
     * ihr neu.
     */
    private fun checkEnding(step: Step.ApplyCommand, ends: Boolean, held: CounterMode) {
        if (step.commandType != END_ASSIGNMENT) return
        val required = if (ends) CounterMode.ADVANCE else CounterMode.SHARED
        if (required != held) throw ChangeRightsMode(required)
    }

    private fun checkMode(
        tx: Transaction, current: ProcessInstance, step: Step.ApplyCommand, values: Map<String, ObjectValue>,
        held: CounterMode,
    ) {
        if (step.commandType == END_ASSIGNMENT) return
        val required = stepSource { commandModes.mode(tx, current.tenantId, step.commandType, values) }
            ?: CounterMode.SHARED
        if (required != held) throw ChangeRightsMode(required)
    }

    private fun record(tx: Transaction, key: CommandKey, result: CommandResult) {
        val stored = CanonicalJson.write(buildMap {
            put("outcome", result.outcome.name)
            result.resourceId?.let { put("resourceId", it.toString()) }
        })
        ledger.record(tx, key, null, CommandReplay(emptyList(), stored), emptyList())
    }

    private fun candidate(
        continuation: ContinueProcess, key: CommandKey, held: CounterMode,
        chooser: ProcessStandwahl, handler: ProcessCandidateCommandHandler,
    ): Gewaehlt {
        val tx = continuation.tx
        val current = continuation.current
        val definition = continuation.definition
        val step = definition.step(current.currentStep) as Step.ApplyCommand
        val initial = proven(current, step) {
            chooser.choose(tx, current, definition, step, continuation.loaded.conditions)
        }
        lockInstance(tx, current, initial.folge ?: initial.onRejection)
        var wahl = initial
        var chosen = initial.gewaehlt
        var reason = initial.reason()
        if (!initial.onlyRevocations && chosen.path != initial.gelaufen.path) {
            return pathChange(continuation, initial, chosen, reason, held)
        }
        var attempted = initialAttempt(continuation, step, initial, held, handler)
        if (attempted == null && !initial.open) {
            chosen = initial.o
            reason = AuditProcessSelection.Reason.OWN_ADVANTAGE_FALLBACK
            if (chosen.path != initial.gelaufen.path) {
                return pathChange(continuation, initial, chosen, reason, held)
            }
            attempted = stepSource { prepare(continuation, step, chosen, held, handler) }
        }
        val prepared = attempted ?: run {
            val revocation = proven(current, step) { revoke(continuation, initial) }
            chosen = revocation.first
            wahl = ProcessStandwahl.Wahl(chosen, chosen, ProcessStandwahl.Grund.REVOKED_IN_DOUBT,
                initial.gelaufen, initial.eventVersion, initial.lockedVersion, initial.onRejection)
            reason = wahl.reason()
            if (chosen.path != initial.gelaufen.path) {
                return pathChange(continuation, wahl, chosen, reason, held)
            }
            checkMode(tx, current, step, checkNotNull(chosen.values), held)
            revocation.second
        }
        checkEnding(step, prepared.outcome == CommandResult.Outcome.APPLIED, held)
        val recording = stepSource { wahl.recording?.prepare(chosen, key.commandId) }
        val result = stepSource {
            try {
                applyPrepared(continuation, handler, prepared)
            } catch (rejection: CommandRejected) {
                if (rejection.reasonCode == AuditProcessSelection.Reason.PROVENANCE_MISSING.name) {
                    throw provenanceMissing(current, step, wahl.lockedVersion, wahl.onRejection)
                }
                throw rejection
            }
        }
        record(tx, key, result)
        val followUp = wahl.folge?.let { insertFollowUp(continuation, it) }
        reason?.let { select(tx, current, step, wahl, chosen, it, followUp = followUp) }
        return Gewaehlt(current.resultsWith(wahl.based(chosen)), recorded = recording?.committed(result).orEmpty())
    }

    /** Fehlende Vorbereitung führt zum Rückgriff auf O. Auf offenem Weg steht der Zählermodus erst nach Erfolg fest. */
    private fun initialAttempt(
        continuation: ContinueProcess, step: Step.ApplyCommand, initial: ProcessStandwahl.Wahl,
        held: CounterMode, handler: ProcessCandidateCommandHandler,
    ): PreparedProcessCommand? {
        if (initial.onlyRevocations) return null
        val chosen = initial.gewaehlt
        val attempted = try {
            stepSource { prepare(continuation, step, chosen, if (initial.open) null else held, handler) }
        } catch (source: StepSourceFailure) {
            val rejected = source.failure as? CommandRejected ?: throw source
            if (StepFailure(source).deferral != null) throw source
            if (initial.open || chosen.kind == ProcessDecisionBasis.Candidate.N &&
                rejected.reasonCode == ErrorCode.OWN_ADVANTAGE_REJECTED.name
            ) return null
            throw source
        }
        if (initial.open) checkMode(continuation.tx, continuation.current, step, checkNotNull(chosen.values), held)
        return attempted
    }

    /** Erster vorbereiteter Entzug mit bestehendem Ziel. Eine Abweisung beendet die Suche (SPEC-401 Nr. 4 a) (5)). */
    private fun revoke(
        continuation: ContinueProcess, initial: ProcessStandwahl.Wahl,
    ): Pair<CheckedProcessCandidate, PreparedProcessCommand> {
        val current = continuation.current
        val definition = continuation.definition
        val due = definition.step(current.currentStep)
        for (candidate in initial.revocations) {
            val step = definition.step(candidate.path.last()) as Step.ApplyCommand
            val handler = handlers[step.commandType] as? ProcessCandidateCommandHandler
                ?: throw BlfException(ErrorCode.EVALUATION_ERROR, "${step.commandType}: kein Handler gebunden")
            val command = try {
                prepare(continuation, step, candidate, null, handler)
            } catch (rejection: CommandRejected) {
                if (StepFailure(StepSourceFailure(rejection)).deferral != null) throw rejection
                throw provenanceMissing(current, due, initial.lockedVersion, initial.onRejection, rejection.event)
            }
            if (command.outcome == CommandResult.Outcome.NO_EFFECT) continue
            if (initial.affected && initial.onRejection == null) {
                throw provenanceMissing(current, due, initial.lockedVersion)
            }
            return candidate to command
        }
        throw provenanceMissing(current, due, initial.lockedVersion, initial.onRejection)
    }

    /**
     * Fälliger `EVALUATE_RULE`, dessen Auswertung am gespeicherten Objekt mit [failure] endete (SPEC-401 Nr. 4 a) (7)).
     * Las sie ein unbestimmtes Attribut, wertet [ProcessStandwahl.decide] unter der Objektsperre aus: Ein Ergebnis
     * von N gilt ohne Entscheidungsgrundlage. Führt O als nächstem Befehl zu einem Entzug, hält der Schritt die
     * Regelresultate von O bis zu ihm fest oder wechselt den Weg, mit `PROCESS_STEP_SELECTION`. Sonst bleibt es bei
     * einem Fehler, auch ohne Standwahl, bei einem anderen Auslöser als `ObjectChanged.v2` und ohne leere Liste
     * `originalState`.
     */
    fun undetermined(continuation: ContinueProcess, failure: StepSourceFailure, held: CounterMode): Gewaehlt {
        val tx = continuation.tx
        val current = continuation.current
        val definition = continuation.definition
        val step = definition.step(current.currentStep) as Step.EvaluateRule
        if (failure.failure !is UndeterminedAttributeRead || standwahl == null ||
            definition.trigger.eventType != EventTrigger.OBJECT_CHANGED || current.originalState?.isEmpty() != true
        ) throw failure
        if (current.triggerObjectVersion == null) throw provenanceMissing(current, step, null)
        val decided = proven(current, step) {
            standwahl.decide(tx, current, definition, step, continuation.loaded.conditions)
        }
        val wahl = when (decided) {
            is ProcessStandwahl.Regelwahl.Ergebnis -> return Gewaehlt(current.resultsWith(listOf(decided.result)))
            is ProcessStandwahl.Regelwahl.Entzug -> decided.wahl
        }
        lockInstance(tx, current, wahl.folge)
        val o = wahl.gewaehlt
        val run = wahl.gelaufen.path
        val reason = wahl.reason()
        if (o.path.take(run.size) != run) return pathChange(continuation, wahl, o, reason, held)
        select(tx, current, step, wahl, o, checkNotNull(reason))
        return Gewaehlt(current.resultsWith(wahl.based(o).filter { it.stepId in run }))
    }

    /**
     * Sperrt die Korrelation der Instanz [current] und die der Folgeinstanz aus [wahl] aufsteigend, danach die Instanz
     * (SPEC-462 Nr. 6 d), SPEC-386 Nr. 6). Der Befehl des Schritts und die Folgeanlage legen Instanzen unter diesen
     * Sperren an.
     */
    fun lockInstance(tx: Transaction, current: ProcessInstance, folge: ProcessStandwahl.Folgegrundlage?) {
        listOfNotNull(current.correlationId, folge?.locked?.provenance?.objectEvent?.correlationId)
            .distinct().sorted().forEach { awaiting.lock(tx, current.tenantId, it) }
        instances.lockUnchanged(tx, current)
    }

    private fun <T> proven(current: ProcessInstance, step: Step, choose: () -> T): T = try {
        stepSource(choose)
    } catch (missing: ProcessStandwahl.ProvenanceMissing) {
        throw provenanceMissing(current, step, missing.lockedVersion, missing.followUp)
    }

    /**
     * Wegwechsel nach SPEC-401 Nr. 4 e) ohne Befehl und ohne Command-Eintrag: Derselbe Commit legt
     * bei der Wahl von O wegen einer hinzugekommenen Identität die Folgeinstanz an (f)) und schreibt
     * `PROCESS_STEP_SELECTION` mit dem Grund der Wahl, bei gleichem Weg und gleichen Feldern beider Kandidaten mit
     * `BRANCH_CHANGE`, und dem Branch. Ein `END_ASSIGNMENT` beendet dabei nichts und hält den Rechtezähler geteilt.
     */
    private fun pathChange(
        continuation: ContinueProcess,
        wahl: ProcessStandwahl.Wahl,
        chosen: CheckedProcessCandidate,
        reason: AuditProcessSelection.Reason?,
        held: CounterMode,
    ): Gewaehlt {
        val tx = continuation.tx
        val current = continuation.current
        val step = continuation.definition.step(current.currentStep)
        if (step is Step.ApplyCommand) checkEnding(step, ends = false, held)
        val wechsel = Wegwechsel.of(current, wahl, chosen)
        val followUp = wahl.folge?.let { insertFollowUp(continuation, it) }
        select(
            tx, current, step, wahl, chosen, reason ?: AuditProcessSelection.Reason.BRANCH_CHANGE, wechsel.branchId,
            followUp,
        )
        return wechsel.gewaehlt
    }

    private fun select(
        tx: Transaction,
        current: ProcessInstance,
        step: Step,
        wahl: ProcessStandwahl.Wahl,
        chosen: CheckedProcessCandidate,
        reason: AuditProcessSelection.Reason,
        branchStepId: String? = null,
        followUp: UUID? = null,
    ) {
        val selection = AuditProcessSelection(
            step.stepId, reason, wahl.eventVersion, wahl.lockedVersion, chosen.kind, branchStepId, followUp,
        )
        audit.append(tx, TransactionScope.Tenant(current.tenantId), listOf(selectionEvent(current, selection)))
    }

    private fun prepare(
        continuation: ContinueProcess,
        step: Step.ApplyCommand,
        chosen: CheckedProcessCandidate,
        held: CounterMode?,
        handler: ProcessCandidateCommandHandler,
    ): PreparedProcessCommand {
        val tx = continuation.tx
        val current = continuation.current
        chosen.requireBinding(tx, current, step.stepId)
        val values = checkNotNull(chosen.values)
        if (held != null) checkMode(tx, current, step, values, held)
        val context = commandContext(continuation, chosen.results, chosen.causes, step)
        return handler.prepare(tx, context, values, chosen.fieldProvenance)
    }

    /**
     * Ausgang der fehlenden Herkunft nach SPEC-401 Nr. 4 g): `PROCESS_STEP_SELECTION` mit `REJECTED`, `EVALUATION_ERROR`
     * und `PROVENANCE_MISSING`, ohne Kandidaten; eine Version steht nur, wenn sie bekannt ist.
     */
    private fun provenanceMissing(
        current: ProcessInstance, step: Step, lockedVersion: Long?, followUp: ProcessStandwahl.Folgegrundlage? = null,
        rejection: AuditEventDraft? = null,
    ) =
        FinalWithoutEffect(
            "PROVENANCE_MISSING",
            selectionEvent(
                current,
                AuditProcessSelection(
                    step.stepId, AuditProcessSelection.Reason.PROVENANCE_MISSING, current.triggerObjectVersion,
                    lockedVersion,
                ),
                ErrorCode.EVALUATION_ERROR.name,
            ),
            followUp, rejection,
        )

    /** `PROCESS_STEP_SELECTION` der Instanz (SPEC-123); mit [reasonCode] `REJECTED`, sonst `EXECUTED`. */
    private fun selectionEvent(
        current: ProcessInstance,
        selection: AuditProcessSelection,
        reasonCode: String? = null,
    ) = AuditEventDraft(
        tenantId = current.tenantId,
        auditId = UUID.randomUUID(),
        actor = PROCESS_ACTOR,
        action = PROCESS_STEP_SELECTION,
        objectRef = ObjectRef("PROCESS_INSTANCE", null, current.instanceId.toString(), null),
        occurredAt = clock.now(),
        correlationId = current.correlationId,
        outcome = if (reasonCode == null) "EXECUTED" else "REJECTED",
        reasonCode = reasonCode,
        rulePackageId = current.packageId,
        rulePackageVersion = current.definitionVersion,
        processSelection = selection,
    )

    /**
     * Folgeinstanz nach SPEC-401 Nr. 4 f) und SPEC-124 mit dem Schlüssel `followUp` aus der Elterninstanz und der
     * Ereigniskennung der gesperrten Version; die Sperre der Korrelation nimmt [lockInstance] vor der Instanz.
     * Ob sie besteht, liest `find` am eindeutigen Index über `start_key` ohne Sperre (SPEC-454 Nr. 11); die Kennung
     * einer neuen Instanz leitet sich aus Mandant und Schlüssel ab. Liefert die Kennung der hier angelegten Instanz;
     * besteht eine mit diesem Schlüssel, `null`.
     */
    fun insertFollowUp(parent: ContinueProcess, folge: ProcessStandwahl.Folgegrundlage): UUID? {
        val start = ProcessStart.FollowUp.of(parent, folge)
        val existing = records.find(start.tx, start.tenantId, ProcessKernel.TABLE,
            RecordQuery(ProcessKernel.START_INDEX, listOf(TypedValue.Text(start.startKey)), limit = 1))
        if (existing.records.isNotEmpty()) return null
        insert.insert(start)
        return start.instanceId
    }

    companion object {
        const val END_ASSIGNMENT = "END_ASSIGNMENT"
        const val PROCESS_STEP_SELECTION = "PROCESS_STEP_SELECTION"

        /** Handelnder eines Prozessschritts (SPEC-348 Nr. 11). */
        val PROCESS_ACTOR = Actor("system", "process")
    }
}

private fun ProcessStandwahl.Wahl.reason() = grund?.let { AuditProcessSelection.Reason.valueOf(it.name) }

/** Die Regelresultate von [chosen] mit ihrer Entscheidungsgrundlage. */
private fun ProcessStandwahl.Wahl.based(chosen: CheckedProcessCandidate) =
    chosen.results.map {
        if (it.decisionId == null) it else it.copy(processBasis = chosen.basis(it.stepId, lockedVersion))
    }

/** Die Resultate der Instanz, je Schritt ersetzt durch das aus [chosen]. */
private fun ProcessInstance.resultsWith(chosen: List<ProcessInstance.StepResult>) =
    results.filter { old -> chosen.none { it.stepId == old.stepId } } + chosen
