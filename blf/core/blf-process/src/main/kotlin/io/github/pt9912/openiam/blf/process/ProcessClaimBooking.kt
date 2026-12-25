package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.loadRejection
import io.github.pt9912.openiam.blf.model.loadRejectionAuditUnavailable
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Bucht eine geplante Übernahme unter der Paketsperre des Aufrufers, der den Abbruch dort erneut geprüft hat:
 * Lease, Warteschritt oder Ende mit [claim], die Wiederholung ohne Versuch mit [defer], die Audits mit [append].
 */
internal class ProcessClaimBooking(
    private val activation: ProcessActivation,
    private val instances: ProcessInstances,
    private val audit: ProcessStepAudit,
    private val clock: Clock,
    private val backoff: (Long) -> Duration,
) {
    /**
     * Sperrt die Instanz `EXCLUSIVE` (SPEC-454 Nr. 11), bevor einer der Wege schreibt; weicht der gesperrte Stand
     * vom gelesenen ab, ist das ein Konflikt.
     */
    fun claim(hold: ProcessAuthority.Package, plan: ProcessClaimPlan, now: Instant): ProcessInstance? {
        val current = plan.current
        instances.lockUnchanged(hold.tx, current)
        if (plan.exhausted) {
            if (!instances.write(InstanceTransition.ExpiredBudget(hold, current))) {
                throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
            return null
        }
        if (plan.invalidCauses) {
            if (!instances.write(InstanceTransition.InvalidCauses(hold, current))) {
                throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
            return null
        }
        val continuation = ContinueProcess.checked(activation, hold, current, plan.loaded)
        if (plan.waitChanges != null) {
            if (!instances.write(InstanceTransition.WaitProgress(continuation, plan.waitChanges))) {
                throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
            return null
        }
        val timeout = continuation.definition.stepTimeoutSeconds?.let(Duration::ofSeconds) ?: ProcessKernel.STEP_TIMEOUT
        val leaseUntil = now.plus(timeout)
        val claim = InstanceTransition.Claim(continuation, leaseUntil)
        if (!instances.write(claim)) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        return claim.taken
    }

    /** Bucht unter der Paketsperre die Wiederholung ohne Versuch und nennt ihre Wartezeit (SPEC-124). */
    fun defer(hold: ProcessAuthority.Package, deferral: ClaimDeferral, now: Instant): Duration {
        val current = deferral.current
        val delay = backoff(current.stepDeferrals + 1)
        instances.lockUnchanged(hold.tx, current)
        if (!instances.write(InstanceTransition.DeferredClaim(hold, current, now.plus(delay)))) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        return delay
    }

    /**
     * Audits der Übernahme als letzte Sperre: [audits] der Abbrüche und je Ladeabweisung mit Stand ihr Ereignis
     * (SPEC-041 i)). Lässt sich das einer Abweisung nicht schreiben, ist auch keine Wiederholung gebucht.
     */
    fun append(
        tx: Transaction, tenantId: TenantId, audits: List<AuditEventDraft>, deferred: List<ClaimDeferral>,
    ) {
        val rejected = deferred.filter { it.stand != null }
        val events = audits + rejected.map { checkNotNull(it.stand).loadRejection(it.current, it.code, clock.now()) }
        if (events.isEmpty()) return
        try {
            audit.append(tx, TransactionScope.Tenant(tenantId), events)
        } catch (failure: RuntimeException) {
            if (failure is TransactionFailed && failure.kind == TransactionFailed.Kind.CONFLICT) throw failure
            rejected.firstOrNull()?.let { loadRejectionAuditUnavailable(it.code) }
            throw failure
        }
    }
}

/** `RULE_PACKAGE_CHANGE` mit `REJECTED` zur Ladeabweisung dieses Stands an [instance] (SPEC-041 i)). */
internal fun RejectedStand.loadRejection(instance: ProcessInstance, code: ErrorCode, at: Instant): AuditEventDraft =
    loadRejection(instance.tenantId, instance.correlationId, code, at, UUID.randomUUID())
