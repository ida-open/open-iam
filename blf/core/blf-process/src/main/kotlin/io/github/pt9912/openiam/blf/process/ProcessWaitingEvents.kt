package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.process.ProcessActivation.Decision
import java.time.Instant
import java.util.UUID

/**
 * Hält ein Ereignis fest und setzt die Instanzen fort, die darauf warten oder warten werden (SPEC-462 Nr. 6 a), c)).
 * Einen festgelegten Abbruch führt sie statt der Fortsetzung aus (SPEC-005 Nr. 4 c)). Eine Instanz legt sie nicht an.
 */
internal class ProcessWaitingEvents(
    private val records: RecordStore,
    private val activation: ProcessActivation,
    private val instances: ProcessInstances,
    private val awaiting: ProcessAwaiting,
    private val clock: Clock,
    private val claimSize: Int,
    private val definition: (Transaction, ProcessInstance) -> LoadedProcessDefinition,
    private val dispatchFields: (String, Instant) -> DispatchMaintenance.Begin?,
    private val clearCommands: (Transaction, ProcessInstance) -> Unit,
    private val finishAbort: (AbortProcess) -> AuditEventDraft,
) {
    /**
     * Die Audits der ausgeführten Abbrüche; der Aufrufer hängt sie als letzte Sperre an. `null`, wenn das Ereignis
     * schon festgehalten ist; dann wirkt der Aufruf nicht.
     */
    fun advance(authority: ProcessAuthority.Event, event: EventTrigger): List<AuditEventDraft>? {
        val tx = authority.tx
        val tenantId = authority.tenantId
        val prepared = prepareEventAborts(tx, tenantId, event)
        awaiting.lock(tx, tenantId, event.correlationId)
        if (!awaiting.record(tx, tenantId, event)) {
            if (prepared.isNotEmpty()) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            return null
        }
        return markWaiting(authority, event, prepared)
    }

    /** Bereitet die Ledger-Entfernung für persistierte Abbrüche vor Korrelation und Instanzsperren vor. */
    private fun prepareEventAborts(tx: Transaction, tenantId: TenantId, input: EventTrigger): Set<UUID> {
        if (activation.pending(tx, tenantId) == null || awaiting.recorded(tx, tenantId, input.eventId)) {
            return emptySet()
        }
        var query = correlated(input.correlationId)
        val affected = mutableListOf<ProcessInstance>()
        do {
            val page = records.find(tx, tenantId, ProcessKernel.TABLE, query)
            affected += page.records.map { instances.decode(tenantId, it) }
                .filter { activation.abortFor(tx, it) is Decision.Marked }
            query = query.copy(after = page.next)
        } while (query.after != null)
        affected.sortedBy { it.instanceId.toString() }.forEach { clearCommands(tx, it) }
        return affected.mapTo(mutableSetOf()) { it.instanceId }
    }

    private fun correlated(correlationId: String) = RecordQuery(
        "blf_process_instance_correlation",
        listOf(TypedValue.Text(correlationId), TypedValue.Text(ProcessKernel.RUNNING)), limit = claimSize,
    )

    private fun markWaiting(
        authority: ProcessAuthority.Event, input: EventTrigger, prepared: Set<UUID>,
    ): List<AuditEventDraft> {
        val tx = authority.tx
        val tenantId = authority.tenantId
        val audits = mutableListOf<AuditEventDraft>()
        var query = correlated(input.correlationId)
        do {
            val page = records.find(tx, tenantId, ProcessKernel.TABLE, query)
            for (record in page.records) {
                val key = listOf(requireNotNull(record.fields["instance_id"]))
                val current = records.get(tx, tenantId, ProcessKernel.TABLE, key, LockMode.EXCLUSIVE)
                    ?.let { instances.decode(tenantId, it) } ?: continue
                if (current.status != ProcessKernel.RUNNING) continue
                val awaited = AwaitedEvent.from(input, clock.now())
                when (activation.abortFor(tx, current)) {
                    is Decision.Marked -> {
                        if (current.instanceId !in prepared) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                        audits += finishAbort(AbortProcess.checked(activation, authority, current))
                    }
                    Decision.Clear -> markOne(authority, current, awaited, sequenceKnown = true)
                    Decision.Unresolved -> markOne(authority, current, awaited, sequenceKnown = false)
                }
            }
            query = query.copy(after = page.next)
        } while (query.after != null)
        return audits
    }

    private fun markOne(
        authority: ProcessAuthority.Event, current: ProcessInstance, event: AwaitedEvent, sequenceKnown: Boolean,
    ) {
        if (current.status != ProcessKernel.RUNNING || event.eventId == current.triggerEventId ||
            event.occurredAt < current.triggerOccurredAt || current.awaited.any { it.eventId == event.eventId }
        ) return
        val loaded = definition(authority.tx, current)
        val remaining = loaded.definition.steps.dropWhile { it.stepId != current.currentStep }
        if (remaining.filterIsInstance<Step.WaitForEvent>().none(event::matches)) return
        if (!sequenceKnown) throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
        val continuation = ContinueProcess.checked(activation, authority, current, loaded)
        val currentStep = remaining.firstOrNull() as? Step.WaitForEvent
        val resume = currentStep != null && current.waitUntil != null && event.matches(currentStep) &&
            event.markedAt < current.waitUntil
        val wake = if (resume) dispatchFields(ProcessDispatch.WAKE, event.markedAt) else null
        if (!instances.write(InstanceTransition.EventProgress(continuation, event, resume, wake))) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
    }
}
