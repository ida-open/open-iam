package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.PreparedProcessCommand
import io.github.pt9912.openiam.blf.api.ProcessCandidateCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessRef
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.StepInputs
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import java.util.UUID

/**
 * Ausnahme aus Definition, Auswertung oder Befehl des Schritts (SPEC-041 i), SPEC-401 Nr. 3 e)); allein sie trägt
 * eine Ladeabweisung oder einen Code in die Fehlerbehandlung des Kerns.
 */
internal class StepSourceFailure(val failure: RuntimeException) : RuntimeException(failure)

internal fun <T> stepSource(block: () -> T): T = try {
    block()
} catch (failure: BlfException) {
    throw StepSourceFailure(failure)
} catch (failure: CommandRejected) {
    throw StepSourceFailure(failure)
}

/** Endgültiges `EVALUATION_ERROR` ohne Wirkung und ohne Ereignis (SPEC-401 Nr. 4 g), R-47); [reason] ohne Werte. */
internal class FinalWithoutEffect(val reason: String) : RuntimeException(reason)

/** Der Befehl verlangt einen anderen Modus des Rechtezählers als den gehaltenen. */
internal class ChangeRightsMode(val mode: CounterMode) : RuntimeException()

/** Legt eine Instanz an; die Felder nennt der Kern. */
internal fun interface InstanceInsert {
    fun insert(
        tx: Transaction,
        tenantId: TenantId,
        instanceId: UUID,
        bound: ProcessRef,
        digest: String,
        definition: ProcessDefinition,
        event: EventTrigger,
        startKey: String,
        extra: Map<String, RecordValue?>,
    )
}

/**
 * Fälliger `APPLY_COMMAND` des Kerns. Ohne [standwahl], ohne Ereignisversion der Instanz oder ohne
 * [ProcessCandidateCommandHandler] wertet er die Felder am Stand beim Schritt aus und ruft `execute`. Sonst wählt
 * [ProcessStandwahl] den Kandidaten (SPEC-401 Nr. 4 c)); der Schritt sperrt danach die Instanz `EXCLUSIVE`, bereitet den
 * gewählten Kandidaten vor und wendet ihn an. Weist die Vorbereitung von N mit `OWN_ADVANTAGE_REJECTED` ab, bereitet er
 * O mit dessen Urhebern vor (d)). Wählt die Wahl O wegen einer hinzugekommenen Identität, legt derselbe Commit die
 * Folgeinstanz an (f)). Fehlende Herkunft (g)) und ein gewählter Weg, der vom gelaufenen abweicht ([CO-008] R-47),
 * enden mit [FinalWithoutEffect].
 */
internal class ProcessCommandStep(
    private val handlers: Map<String, ProcessCommandHandler>,
    private val standwahl: ProcessStandwahl?,
    private val commandModes: ProcessCommandModes,
    private val ledger: CommandLedger,
    private val instances: ProcessInstances,
    private val awaiting: ProcessAwaiting,
    private val records: RecordStore,
    private val evaluate: (Transaction, ProcessInstance, StepRef) -> StepInputs,
    private val context: (ProcessInstance, Step) -> ProcessCommandContext,
    private val insert: InstanceInsert,
) {
    /** Regelergebnisse des gewählten Kandidaten bei der Standwahl; ohne Standwahl und beim Replay `null`. */
    fun execute(
        tx: Transaction,
        current: ProcessInstance,
        definition: ProcessDefinition,
        step: Step.ApplyCommand,
        ref: StepRef,
        key: CommandKey,
        replay: CommandReplay?,
        held: CounterMode,
    ): List<ProcessInstance.StepResult>? {
        if (replay != null) return null
        val handler = handlers[step.commandType]
        val chooser = standwahl
        if (chooser != null && current.triggerObjectVersion != null && handler is ProcessCandidateCommandHandler) {
            return candidate(tx, current, definition, step, key, held, chooser, handler)
        }
        val inputs = stepSource { evaluate(tx, current, ref) }
        handler ?: throw StepSourceFailure(
            BlfException(ErrorCode.EVALUATION_ERROR, "${step.commandType}: kein Handler gebunden"),
        )
        checkMode(tx, current, step, inputs.values, held)
        record(tx, key, stepSource { handler.execute(tx, context(current, step), inputs.values) })
        return null
    }

    private fun checkMode(
        tx: Transaction, current: ProcessInstance, step: Step.ApplyCommand, values: Map<String, TypedValue>,
        held: CounterMode,
    ) {
        if (step.commandType == END_ASSIGNMENT) return
        val required = commandModes.mode(tx, current.tenantId, step.commandType, values) ?: CounterMode.SHARED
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
        tx: Transaction,
        current: ProcessInstance,
        definition: ProcessDefinition,
        step: Step.ApplyCommand,
        key: CommandKey,
        held: CounterMode,
        chooser: ProcessStandwahl,
        handler: ProcessCandidateCommandHandler,
    ): List<ProcessInstance.StepResult> {
        val wahl = try {
            stepSource { chooser.choose(tx, current, definition, step) }
        } catch (missing: ProcessStandwahl.ProvenanceMissing) {
            throw FinalWithoutEffect("PROVENANCE_MISSING")
        }
        wahl.folge?.locked?.provenance?.objectEvent?.let { awaiting.lock(tx, current.tenantId, it.correlationId) }
        instances.lockUnchanged(tx, current)
        var chosen = wahl.gewaehlt
        if (chosen.path != wahl.gelaufen) throw FinalWithoutEffect("Weg weicht ab")
        val prepared = try {
            prepare(tx, current, step, chosen, held, handler)
        } catch (rejected: CommandRejected) {
            val fallback = chosen.kind == ProcessDecisionBasis.Candidate.N &&
                rejected.reasonCode == ErrorCode.OWN_ADVANTAGE_REJECTED.name
            if (!fallback) throw StepSourceFailure(rejected)
            chosen = wahl.o
            if (chosen.path != wahl.gelaufen) throw FinalWithoutEffect("Weg weicht ab")
            stepSource { prepare(tx, current, step, chosen, held, handler) }
        }
        record(tx, key, stepSource { handler.apply(tx, prepared) })
        wahl.folge?.let { insertFollowUp(tx, current, definition, step, it) }
        val basis = ProcessDecisionBasis(chosen.kind, chosen.inputObjectVersion, emptyList(), wahl.lockedVersion)
        val chosenResults = chosen.results.map { it.copy(processBasis = basis) }
        return current.results.filter { old -> chosenResults.none { it.stepId == old.stepId } } + chosenResults
    }

    private fun prepare(
        tx: Transaction,
        current: ProcessInstance,
        step: Step.ApplyCommand,
        chosen: ProcessStandwahl.Kandidat,
        held: CounterMode,
        handler: ProcessCandidateCommandHandler,
    ): PreparedProcessCommand {
        val values = checkNotNull(chosen.values)
        checkMode(tx, current, step, values, held)
        val context = context(current, step).copy(
            causes = chosen.causes,
            decisionId = chosen.results.lastOrNull()?.decisionId,
        )
        return handler.prepare(tx, context, values, emptyList())
    }

    /**
     * Folgeinstanz nach SPEC-401 Nr. 4 f) und SPEC-124 mit dem Schlüssel `followUp`; die Sperre der Korrelation nimmt
     * [candidate] vor der Instanzsperre.
     */
    private fun insertFollowUp(
        tx: Transaction,
        parent: ProcessInstance,
        definition: ProcessDefinition,
        step: Step.ApplyCommand,
        folge: ProcessStandwahl.Folgegrundlage,
    ) {
        val event = checkNotNull(folge.locked.provenance?.objectEvent)
        val startKey = StartKey.followUp(parent.instanceId, step.stepId)
        val instanceId = UUID.nameUUIDFromBytes("${parent.tenantId}|$startKey".toByteArray())
        val table = ProcessKernel.TABLE
        if (records.get(tx, parent.tenantId, table, listOf(RecordValue.Uuid(instanceId)), LockMode.NONE) != null) return
        val locked = folge.locked.instance
        val trigger = EventTrigger(
            event.eventId, EventTrigger.OBJECT_CHANGED, locked.typeId, null, locked.id, event.occurredAt,
            event.correlationId, folge.causes, locked.version,
        )
        val bound = ProcessRef(parent.packageId, definition.id, parent.definitionVersion)
        val followUpOf = ProcessInstance.FollowUpOf(parent.instanceId, step.stepId)
        insert.insert(
            tx, parent.tenantId, instanceId, bound, parent.packageDigest, definition, trigger, startKey,
            mapOf("follow_up_of" to ProcessInstances.encodeFollowUpOf(followUpOf)),
        )
    }

    companion object {
        const val END_ASSIGNMENT = "END_ASSIGNMENT"
    }
}
