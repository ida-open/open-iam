package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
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

    /**
     * Grenze 1, Policy der Rechtequelle nicht verfügbar: Eine abgelaufene letzte Lease bleibt unverändert und zählt
     * weder zur Gruppe noch als Rest, ohne Nachfolger meldet der Aufruf `WorkResult(0, false)`. Mit fälligem Nachfolger
     * liest die Übernahme hinter ihr weiter und übernimmt ihn; seine Vorbereitung scheitert an der Rechtequelle, er geht
     * ohne gezählten Versuch mit Backoff nach `PENDING` zurück, der Aufruf meldet `WorkResult(1, false)`, ein
     * sofortiger zweiter `WorkResult(0, false)`. Ist die Policy wieder verfügbar, schreibt die Übernahme die Lease nach
     * `QUARANTINED`; sie zählt zur Gruppe, der fällige Nachfolger ist Rest und wird im nächsten Aufruf abgeschlossen.
     *
     * @spec SPEC-004 j) gelesener, unverändert gelassener Auftrag zählt nicht zur Gruppe
     * @spec SPEC-486 Nr. 1 Restmeldung bei unverändert zurückgestellter letzter Lease und fälligem Nachfolger
     */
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
        assertEquals(WorkResult(1, false), worker.runDue(BackgroundWork.RECALCULATION, scope))
        val retried = jobsOf(a).single { it.jobId == waiting.jobId }
        assertEquals(waiting.copy(leaseVersion = 1, nextRunAt = retried.nextRunAt), retried)
        assertTrue(retried.nextRunAt >= now.plusMillis(1_600) && retried.nextRunAt <= now.plusMillis(2_400)) {
            "Backoff nach dem ersten Versuch: ${retried.nextRunAt}"
        }
        assertEquals(taken, jobsOf(a).single { it.jobId == taken.jobId })
        assertEquals(WorkResult(0, false), worker.runDue(BackgroundWork.RECALCULATION, scope))

        modelUnavailable = false
        now = retried.nextRunAt
        assertEquals(WorkResult(0, true), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(RecalculationStatus.QUARANTINED, jobsOf(a).single { it.jobId == taken.jobId }.status)
        assertEquals(WorkResult(1, false), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(RecalculationStatus.COMPLETED, jobsOf(a).single { it.jobId == waiting.jobId }.status)
    }

    /**
     * Grenze 1, Policy der Rechtequelle nicht verfügbar: Zwei unverändert zurückgestellte letzte Leases stehen vor zwei
     * fälligen Nachfolgern. Der erste Aufruf liest an beiden vorbei, übernimmt den ersten Nachfolger und meldet den
     * zweiten als Rest; der nächste übernimmt den zweiten und meldet keinen Rest. Die Leases bleiben unverändert.
     *
     * @spec SPEC-004 j) Übernahme liest hinter gelesenen, unverändert gelassenen Aufträgen weiter
     * @spec SPEC-486 Nr. 1 Rest hinter mehreren zurückgestellten letzten Leases
     */
    @Test
    fun `Uebernahme liest an zwei zurueckgestellten letzten Leases vorbei`() {
        catalog.activate(a, anzeige)
        create(commandId = "erste-berechnung")
        create(commandId = "zweite-berechnung")
        var modelUnavailable = false
        val rights = RecalculationRightsSource { tx, tenant ->
            if (modelUnavailable) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            noRights.current(tx, tenant)
        }
        val worker = runner(maxAttempts = 1, claimSize = 1, rights = rights)
        val held = List(2) { requireNotNull(worker.claim(a)).single() }
        now = held.maxOf { requireNotNull(it.leaseUntil) }
        modelUnavailable = true
        val successors = listOf("dritte-berechnung", "vierte-berechnung").map { commandId ->
            val created = create(commandId = commandId)
            jobsOf(a).single { it.objectId == created.objectId }
        }
        val scope = WorkScope.Tenant(a)

        assertEquals(WorkResult(1, true), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(listOf(successors[1]), jobsOf(a).filter { it.status == RecalculationStatus.PENDING &&
            it.nextRunAt <= now })
        assertEquals(WorkResult(1, false), worker.runDue(BackgroundWork.RECALCULATION, scope))
        assertEquals(held.toSet(), jobsOf(a).filter { it.status == RecalculationStatus.IN_PROGRESS }.toSet())
        assertTrue(successors.all { s -> jobsOf(a).single { it.jobId == s.jobId }.nextRunAt > now })
    }

    /**
     * Die Restprobe nimmt die Rechtezählersperre `SHARED`, bevor sie den Mandanten liest: Nach einer Gruppe mit einem
     * Auftrag sind die beiden letzten Ereignisse des Laufs die Sperre und das Lesen des Mandanten.
     *
     * @spec SPEC-486 Nr. 1 Restprobe unter der Rechtezählersperre wie die Übernahme
     */
    @Test
    fun `Restprobe sperrt den Rechtezaehler vor dem Lesen des Mandanten`() {
        catalog.activate(a, anzeige)
        create(commandId = "erste-berechnung")
        val events = mutableListOf<String>()
        val counter = object : CounterStore by SharedCounter {
            override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode,
                expected: Long?): Long {
                events += "lock $mode"
                return SharedCounter.lock(tx, tenantId, counter, mode, expected)
            }
        }
        val worker = runner(counter = counter) { events += "find" }

        assertEquals(WorkResult(1, false), worker.runDue(BackgroundWork.RECALCULATION, WorkScope.Tenant(a)))
        assertEquals(listOf("lock SHARED", "find"), events.takeLast(2))
        assertEquals(listOf("lock SHARED", "find"), events.take(2))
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

    /**
     * Wirft das Lesen des Objekts in der Vorbereitung eines Versuchs eine Abweisung beim Laden, die kein Ladevertrag
     * geworfen hat, eine `BlfException` oder eine `IllegalArgumentException`, ist das ein gescheiterter Versuch nach dem
     * Code: Er zählt, der Auftrag geht nach `PENDING` zurück, und kein Ereignis `RULE_PACKAGE_CHANGE` entsteht.
     *
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     * @spec SPEC-004 j) gezählter Versuch ohne Prüfung beim Laden
     */
    @Test
    fun `Ausnahme eines anderen Vertrags im Versuch zaehlt ohne Ladeaudit`() {
        catalog.activate(a, anzeige)
        val worker = runner(claimSize = 1)
        for ((index, failure) in foreignFailures().withIndex()) {
            create(commandId = "fremd-$index")
            val job = requireNotNull(worker.claim(a)).single()
            objectFindFailure = failure
            assertEquals(JobOutcome.RETRY, worker.process(job), "${failure::class.simpleName}")
            objectFindFailure = null
            val after = jobsOf(a).single { it.jobId == job.jobId }
            assertEquals(RecalculationStatus.PENDING to 1, after.status to after.attempts, "${failure::class.simpleName}")
        }
        assertTrue(state.audit.none { it.action == "RULE_PACKAGE_CHANGE" })
    }

    /**
     * Wirft das Lesen des Objekts in der Prüfung einer abgelaufenen letzten Lease eine Abweisung beim Laden, die kein
     * Ladevertrag geworfen hat, scheitert die Übernahme mit ihrem Code ohne Stand; eine `IllegalArgumentException`
     * erreicht den Aufrufer unverändert. Die Lease bleibt, kein Ereignis `RULE_PACKAGE_CHANGE` entsteht.
     *
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     * @spec SPEC-004 j) Prüfung des letzten Versuchs
     */
    @Test
    fun `Ausnahme eines anderen Vertrags in der Pruefung der letzten Lease traegt keinen Stand`() {
        catalog.activate(a, anzeige)
        create()
        val worker = runner(maxAttempts = 1)
        val taken = requireNotNull(worker.claim(a)).single()
        now = now.plusSeconds(31)
        val recovery = runner(maxAttempts = 1)
        for (failure in foreignFailures().filterIsInstance<BlfException>()) {
            objectFindFailure = failure
            val thrown = assertThrows<BlfException> { recovery.claim(a) }
            objectFindFailure = null
            assertEquals(failure.code to BlfException::class, thrown.code to thrown::class, "${failure::class.simpleName}")
            assertEquals(taken, jobsOf(a).single())
        }
        val unreadable = IllegalArgumentException("Objekt unlesbar")
        objectFindFailure = unreadable
        assertSame(unreadable, assertThrows<IllegalArgumentException> { recovery.claim(a) })
        objectFindFailure = null
        assertEquals(taken, jobsOf(a).single())
        assertTrue(state.audit.none { it.action == "RULE_PACKAGE_CHANGE" })
    }

    private fun foreignFailures(): List<RuntimeException> {
        val foreign = RejectedStand("fremd", "9", "sha256:" + "1".repeat(64))
        return listOf(
            RejectedRulePackageLoad(foreign, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            RejectedModelLoad(foreign, ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            BlfException(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED),
            IllegalArgumentException("Objekt unlesbar"),
        )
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
