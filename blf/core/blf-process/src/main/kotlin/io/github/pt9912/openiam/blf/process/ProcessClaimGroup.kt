package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.model.ExpiredLeaseSlot
import io.github.pt9912.openiam.blf.process.ProcessActivation.Decision
import java.time.Instant
import java.util.UUID

/** Die Fälligkeit bestimmt die Gruppe, die Kennung danach die Sperrfolge (SPEC-486 Nr. 5 e)). */
internal class ProcessClaimGroup(
    private val activation: ProcessActivation,
    private val tx: Transaction,
    private val now: Instant,
    private val query: RecordQuery,
    private val slot: ExpiredLeaseSlot.Attempt,
    private val verify: (ProcessClaimPlan) -> Boolean,
) {
    private val decisions = mutableMapOf<ProcessInstance, Decision>()
    private val candidates = mutableMapOf<UUID, ProcessClaim>()
    private var single = false

    /** Wahr hinter einer Instanz, die nach diesem Aufruf weiterläuft. Eine beendete steht keiner Einzelgruppe im Weg. */
    private var continued = false
    private val marked = mutableSetOf<UUID>()

    /** Wahr, wenn hinter der ausgewählten Gruppe bearbeitbare Instanzen folgen. */
    fun select(
        tenant: TenantId, records: RecordStore, instances: ProcessInstances,
        plan: (ProcessInstance, Decision) -> ProcessClaim,
    ): Boolean {
        for (current in dueRows(tenant, records, instances)) {
            val elapsed = current.leaseUntil?.let { it <= now } == true
            if (elapsed && slot.blockedByOther()) continue
            if (single || decisions.size == query.limit) return true
            if (boundary(current, elapsed, plan)) return true
        }
        return false
    }

    private fun dueRows(
        tenant: TenantId, records: RecordStore, instances: ProcessInstances,
    ): Sequence<ProcessInstance> = sequence {
        var page = records.find(tx, tenant, ProcessKernel.TABLE, query)
        while (true) {
            for (record in page.records) yield(instances.decode(tenant, record))
            val next = page.next ?: break
            page = records.find(tx, tenant, ProcessKernel.TABLE, query.copy(after = next))
        }
    }

    /** Übernimmt die Entscheidung, lässt einen belegten Platz aus oder meldet die Grenze. */
    private fun boundary(
        current: ProcessInstance, elapsed: Boolean, plan: (ProcessInstance, Decision) -> ProcessClaim,
    ): Boolean {
        val decision = activation.abortFor(tx, current)
        if (decision is Decision.Marked) {
            marked += current.instanceId
        } else {
            val candidate = plan(current, decision)
            if (candidate is ProcessClaimPlan && candidate.exhausted) {
                if (elapsed && !checked(candidate)) return false
            } else if (candidate is ProcessClaimPlan && candidate.counted) {
                single = elapsed || candidate.lastAttempt
                if (single && continued) return true
                if (elapsed && !slot.reserve(now.plus(candidate.definition.stepTimeout()))) {
                    single = false
                    return false
                }
            }
            if (!candidate.terminal) continued = true
            candidates[current.instanceId] = candidate
        }
        decisions[current] = decision
        return false
    }

    /** Nach gelungener Leseprobe ist der Platz für die nächste abgelaufene Lease frei. */
    private fun checked(candidate: ProcessClaimPlan): Boolean = verify(candidate).also { if (it) slot.release() }

    fun book(
        tenantId: TenantId, more: Boolean, booking: ProcessClaimBooking,
        clearCommands: (Transaction, ProcessInstance) -> Unit,
        lockPackage: (Transaction, TenantId, String) -> ProcessAuthority.Package,
        finishAbort: (ProcessAuthority.Package, ProcessInstance) -> AuditEventDraft,
    ): Due {
        val ordered = decisions.keys.sortedBy { it.instanceId.toString() }
        ordered.filter { it.instanceId in marked || candidates[it.instanceId]?.terminal == true }
            .forEach { clearCommands(tx, it) }
        val holds = ordered.map { it.packageId }.distinct().sorted().associateWith { lockPackage(tx, tenantId, it) }
        val claimed = mutableListOf<ProcessInstance>()
        val deferred = mutableListOf<ClaimDeferral>()
        val audits = mutableListOf<AuditEventDraft>()
        var progressed = 0
        for (current in ordered) {
            val hold = holds.getValue(current.packageId)
            val decision = activation.abortFor(hold.tx, current)
            if (decision is Decision.Marked) {
                if (current.instanceId !in marked) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                audits += finishAbort(hold, current)
                progressed++
            } else {
                val candidate = candidates[current.instanceId]
                if (candidate == null || decision != decisions.getValue(current)) {
                    throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                }
                if (candidate is ClaimDeferral) {
                    booking.defer(hold, candidate, now)
                    deferred += candidate
                } else if (candidate is ProcessClaimPlan) {
                    val taken = booking.claim(hold, candidate, now)
                    if (taken != null) claimed += taken
                    else if (candidate.waitChanges != null || candidate.invalidCauses) progressed++
                }
            }
        }
        booking.append(tx, tenantId, audits, deferred)
        val taken = claimed.associateBy { it.instanceId }
        val byDue = decisions.keys.mapNotNull { taken[it.instanceId] }
        return Due(byDue, progressed + deferred.size, more, deferred)
    }
}

internal data class Due(
    val claimed: List<ProcessInstance>, val progressed: Int, val more: Boolean,
    val deferred: List<ClaimDeferral> = emptyList(),
)
