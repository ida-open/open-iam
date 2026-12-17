package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class RecalculationLoadAuditTest : RecalculationFixture() {
    @Test
    fun `falscher Digest verwirft die Mutation und erfasst den Stand mit der Korrelationskennung`() {
        val stand = catalog.activate(a, anzeige)
        damageCanonical()
        val caller = context(a)
        val command = ObjectCreation("c-1", "identity", names("Ada", "Lovelace"))
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
            assertThrows<BlfException> { component.create(caller, command) }.code)

        assertTrue(state.objects.isEmpty() && state.outbox.isEmpty() && state.commands.isEmpty())
        assertLoadRejection(stand, caller.correlationId)
    }

    @Test
    fun `Neuberechnung mit falschem Digest belaesst den Wert und erfasst den fehlgeschlagenen Stand`() {
        val stand = catalog.activate(a, anzeige)
        val created = create()
        damageCanonical()
        val worker = runner(ruleStands = RuleStands(catalog, ProcessDeclarations(emptyList())))
        val job = checkNotNull(worker.claim(a)).single()

        assertEquals(JobOutcome.RETRY, worker.process(job))
        assertEquals(1L, stored(created).version)
        assertEquals(RecalculationStatus.PENDING, jobsOf(a).single().status)
        assertLoadRejection(stand, job.jobId.toString())
    }

    @Test
    fun `abgelaufene letzte Lease holt das Ladeaudit mit dem Quarantaenestatus atomar nach`() {
        val stand = catalog.activate(a, anzeige)
        val created = create()
        damageCanonical()
        val noAudit = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        val worker = runner(maxAttempts = 1, ruleStands = RuleStands(catalog, ProcessDeclarations(emptyList())))
        val taken = checkNotNull(worker.claim(a)).single()
        val before = state.outbox.toList()
        audit.failWith = noAudit

        assertEquals(JobOutcome.DISCARDED, worker.process(taken))
        assertEquals(taken, jobsOf(a).single())
        assertTrue(state.audit.none { it.action == "RULE_PACKAGE_CHANGE" })

        now = now.plusSeconds(31)
        val recovery = runner(maxAttempts = 1, ruleStands = RuleStands(catalog, ProcessDeclarations(emptyList())))
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { recovery.claim(a) }.code)
        assertEquals(taken, jobsOf(a).single())
        assertTrue(state.audit.none { it.action == "RULE_PACKAGE_CHANGE" })

        audit.failWith = null
        assertEquals(emptyList<RecalculationJob>(), recovery.claim(a))
        assertEquals(taken.copy(status = RecalculationStatus.QUARANTINED, leaseUntil = null), jobsOf(a).single())
        assertEquals(JobOutcome.DISCARDED, worker.process(taken))
        assertEquals(emptyList<RecalculationJob>(), recovery.claim(a))
        assertLoadRejection(stand, taken.jobId.toString())
        assertEquals(1L, stored(created).version)
        assertEquals(before, state.outbox)
    }

    @Test
    fun `abgelaufene letzte Lease wiederholt ein Modell-Ladeaudit ohne Verbrauch des Versuchs`() {
        catalog.activate(a, anzeige)
        val created = create()
        val model = RuleStand("berechtigungen", "2.0.0", "sha256:" + "a".repeat(64), 9)
        val rejected = RejectedModelLoad(
            RejectedStand(model.packageId, model.version, model.digest), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED,
        )
        val unavailable = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        var readFailure: RuntimeException? = rejected
        val rights = RecalculationRightsSource { tx, tenant ->
            readFailure?.let { throw it }
            noRights.current(tx, tenant)
        }
        val worker = runner(maxAttempts = 1, rights = rights)
        val taken = requireNotNull(worker.claim(a)).single()
        val before = state.outbox.toList()
        audit.failWith = unavailable
        assertEquals(JobOutcome.DISCARDED, worker.process(taken))
        assertEquals(taken, jobsOf(a).single())

        now = now.plusSeconds(31)
        val recovery = runner(maxAttempts = 1, rights = rights)
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { recovery.claim(a) }.code)
        assertEquals(taken, jobsOf(a).single())
        audit.failWith = null
        readFailure = unavailable
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> { recovery.claim(a) }.code)
        assertEquals(taken, jobsOf(a).single())
        readFailure = BlfException(ErrorCode.POLICY_UNAVAILABLE)
        assertEquals(emptyList<RecalculationJob>(), recovery.claim(a))
        assertEquals(taken, jobsOf(a).single())
        assertTrue(state.audit.none { it.action == "RULE_PACKAGE_CHANGE" })

        readFailure = rejected
        assertEquals(emptyList<RecalculationJob>(), recovery.claim(a))
        val retry = jobsOf(a).single()
        assertEquals(RecalculationStatus.PENDING, retry.status)
        assertEquals(taken.leaseVersion, retry.leaseVersion)
        assertEquals(0, retry.attempts)
        assertTrue(retry.nextRunAt.isAfter(now))
        assertNull(retry.leaseUntil)
        assertEquals(1L, stored(created).version)
        assertEquals(before, state.outbox)
        assertLoadRejection(model, taken.jobId.toString())

        now = retry.nextRunAt
        readFailure = null
        assertEquals(WorkResult(1, more = false), recovery.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a)))
        assertEquals(RecalculationStatus.COMPLETED, jobsOf(a).single().status)
        assertEquals(2L, stored(created).version)
        assertLoadRejection(model, taken.jobId.toString())
    }

    /** @spec SPEC-486 Nr. 1 Restmeldung bei unverändert zurückgestellter letzter Lease und fälligem Nachfolger */
    @Test
    fun `Rest hinter zurueckgestellter letzter Lease haengt vom faelligen Nachfolger ab`() {
        catalog.activate(a, anzeige)
        create(commandId = "erste-berechnung")
        var modelUnavailable = false
        val rights = RecalculationRightsSource { tx, tenant ->
            if (modelUnavailable) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            noRights.current(tx, tenant)
        }
        val worker = runner(maxAttempts = 1, claimSize = 1, rights = rights)
        val taken = requireNotNull(worker.claim(a)).single()
        now = requireNotNull(taken.leaseUntil)
        modelUnavailable = true
        val scope = WorkScope.Tenant(a)

        assertEquals(WorkResult(0, false), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(listOf(taken), jobsOf(a))

        val next = create(commandId = "zweite-berechnung")
        val waiting = jobsOf(a).single { it.objectId == next.objectId }
        assertEquals(WorkResult(0, true), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(setOf(taken, waiting), jobsOf(a).toSet())

        modelUnavailable = false
        assertEquals(WorkResult(0, true), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(WorkResult(1, false), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(RecalculationStatus.COMPLETED, jobsOf(a).single { it.jobId == waiting.jobId }.status)
    }

    /**
     * Zwei fällige Aufträge, Übernahmegrenze 1: Nach dem Abschluss des ersten ruht der Mandant, bevor die Restprobe
     * ihn liest. Der Aufruf meldet `WorkResult(1, false)`, der zweite Auftrag bleibt `PENDING`. Ist der Mandant
     * wieder aktiv, bearbeitet der nächste Aufruf ihn und meldet keinen Rest.
     *
     * @spec SPEC-486 Nr. 1 ruhende Arbeit zählt nicht als Rest
     */
    @Test
    fun `Mandant ruht nach der Gruppe und die Restprobe meldet keinen Rest`() {
        catalog.activate(a, anzeige)
        create(commandId = "erste-berechnung")
        create(commandId = "zweite-berechnung")
        var suspend = true
        val worker = runner(claimSize = 1) { tenant ->
            if (suspend && tenant == a && jobsOf(a).any { it.status == RecalculationStatus.COMPLETED }) {
                tenantStates[a] = TenantState.SUSPENDED
                suspend = false
            }
        }
        val scope = WorkScope.Tenant(a)

        assertEquals(WorkResult(1, false), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(TenantState.SUSPENDED, tenantStates[a])
        val waiting = jobsOf(a).single { it.status != RecalculationStatus.COMPLETED }
        assertEquals(RecalculationStatus.PENDING, waiting.status)

        tenantStates[a] = TenantState.ACTIVE
        assertEquals(WorkResult(1, false), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(RecalculationStatus.COMPLETED, jobsOf(a).single { it.jobId == waiting.jobId }.status)
    }

    @Test
    fun `abgelaufene letzte Lease belastet das Versuchsbudget auch beim Laeuferabsturz`() {
        catalog.activate(a, anzeige)
        val created = create()
        val worker = runner(maxAttempts = 1)
        val taken = checkNotNull(worker.claim(a)).single()

        now = now.plusSeconds(31)
        assertEquals(emptyList<RecalculationJob>(), runner(maxAttempts = 1).claim(a))
        assertEquals(taken.copy(status = RecalculationStatus.QUARANTINED, leaseUntil = null), jobsOf(a).single())
        assertEquals(JobOutcome.DISCARDED, worker.process(taken))
        assertEquals(1L, stored(created).version)
        assertTrue(state.audit.none { it.action == "RULE_PACKAGE_CHANGE" })
    }

    private fun damageCanonical() {
        val active = catalog.active.getValue(a)
        active[0] = active[0].copy(canonical = active[0].canonical.replace("\" \"", "\"-\""))
    }

    private fun assertLoadRejection(stand: RuleStand, correlationId: String) {
        val event = state.audit.filter { it.action == "RULE_PACKAGE_CHANGE" }.single()
        assertEquals("REJECTED", event.outcome)
        assertEquals(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED.name, event.reasonCode)
        assertEquals("system" to "catalog", event.actor.issuer to event.actor.principalId)
        assertEquals(stand.packageId, event.objectRef.id)
        assertEquals(correlationId, event.correlationId)
        val approval = checkNotNull(event.ruleApproval)
        assertEquals(RuleApprovalTransition.LOADED, approval.transition)
        assertEquals(stand.version to stand.digest, approval.version to approval.digest)
        assertNull(approval.author)
        assertNull(approval.approver)
    }
}
