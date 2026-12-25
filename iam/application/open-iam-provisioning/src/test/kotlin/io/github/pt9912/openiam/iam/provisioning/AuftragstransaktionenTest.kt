package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.blf.api.WorkScope
import java.time.Duration
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Art der Sperre des Rechtezählers, Neubeginn, Wiederholung, Uhr und Mandantensatz der Transaktionen von
 * `PROVISIONING_ORDER` an Doubles. Grenze: Ein Double lässt nichts warten; das Warten steht hier als Hook der Sperre,
 * gegen PostgreSQL belegen es die Fälle der Referenzanwendung.
 */
class AuftragstransaktionenTest : ProvisioningFixture() {
    private val log = Sperrprotokoll(records)
    private val registry = MemoryTenantRegistry(Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
    private val behind = TenantId("t-2")
    private val viewer = TargetGrant("REALM_ROLE", "viewer")

    /** Zahl der Ausführungen einer Transaktion mit diesem Schritt, die noch mit `CONFLICT` enden. */
    private var conflicts = 0
    private var conflictOn = "=order kc@1#1 IN_PROGRESS"
    private val logged = log.wrap(uow)
    private val conflicting = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T = uowOf(scope, work)

        private fun <T> uowOf(scope: TransactionScope, work: (Transaction) -> T): T =
            logged.execute(scope) { tx ->
                work(tx).also {
                    if (scope is TransactionScope.Tenant && conflicts > 0 &&
                        log.transactions.last().steps.contains(conflictOn)) {
                        conflicts--
                        throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
                    }
                }
            }
    }

    private fun processor(vararg bound: ProvisioningTargetBinding) = OrderProcessor(
        conflicting, log.wrapRecords(), log.wrap(objects), log.wrap(relations), bound.toList(), clock, log.wrap(audit),
        log.wrap(registry), log.wrap(counters), random = NO_JITTER, standCauses = objects.standCauses,
    )

    private val run = processor(binding, binding.copy(tenantId = behind))

    private fun order(subject: UUID = identity, tenantId: TenantId = tenant): ProvisioningOrder {
        val desired = TargetObject(subject, "user", TypedValue.Text("ada@example.org"),
            state = TargetObjectState.ACTIVE, assignments = listOf(viewer))
        return pendingOrder(subject, desired).copy(tenantId = tenantId)
    }

    private fun store(order: ProvisioningOrder) = uow.execute(TransactionScope.Tenant(order.tenantId)) { tx ->
        records.insert(tx, order.tenantId, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(order))
    }

    private fun storePair(subject: UUID, tenantId: TenantId = tenant) =
        uow.execute(TransactionScope.Tenant(tenantId)) { tx ->
            records.insert(tx, tenantId, ProvisioningRecords.PAIR_TABLE,
                ProvisioningRecords.record(TargetPair("kc", subject, "fake", 1, null, 1)))
        }

    /** Das Zielkonto trägt den Sollzustand; der Lauf liest es und schreibt `VERIFIED`. */
    private fun reached() {
        target.users["u-1"] = FakeTarget.User("u-1", "ada@example.org", true, mutableSetOf("viewer"))
        pairOf("u-1", desiredVersion = 1)
        store(order())
    }

    private fun verifying() = log.transactions.filter { "=order kc@1#1 VERIFIED" in it.steps }

    private fun assertVerifiedUnder(mode: CounterMode) {
        assertEquals(OrderState.VERIFIED, orders().single().state, orders().single().lastReasonCode)
        assertEquals("+rights $mode", verifying().single().steps.first())
        assertEquals(if (mode == CounterMode.ADVANCE) 1L else 0L, counters.rights(tenant))
    }

    /** @spec SPEC-386 Nr. 6 Erhöhung, wenn `account` und `account_of` entstehen */
    @Test
    fun `VERIFIED mit neuem Konto erhöht den Rechtezähler`() {
        reached()

        run.runProvisioning(tenant)

        assertVerifiedUnder(CounterMode.ADVANCE)
        assertEquals(identity, accountRelations().single().targetId)
    }

    /** @spec SPEC-386 Nr. 6 Erhöhung, wenn sich allein ein Attribut des `account` ändert */
    @Test
    fun `VERIFIED mit geändertem Attribut des Kontos erhöht den Rechtezähler`() {
        reached()
        account("u-1", state = "DISABLED")
        accountOf()

        run.runProvisioning(tenant)

        assertVerifiedUnder(CounterMode.ADVANCE)
        assertEquals(TypedValue.Text("ACTIVE"), account()!!.properties["state"])
    }

    /** @spec SPEC-386 Nr. 6 Erhöhung, wenn allein `account_of` entsteht */
    @Test
    fun `VERIFIED mit ersetzter Relation account_of erhöht den Rechtezähler`() {
        reached()
        account("u-1")
        accountOf(role)

        run.runProvisioning(tenant)

        assertVerifiedUnder(CounterMode.ADVANCE)
        assertEquals(identity, accountRelations().single().targetId)
    }

    /** @spec SPEC-386 Nr. 6 geteilt, wenn das Konto gleich bleibt */
    @Test
    fun `VERIFIED am unveränderten Konto sperrt den Rechtezähler geteilt`() {
        reached()
        account("u-1")
        accountOf()

        run.runProvisioning(tenant)

        assertVerifiedUnder(CounterMode.SHARED)
        assertTrue(log.transactions.flatMap(Ablauf::locks).none { it == "rights ADVANCE" })
    }

    /** @spec SPEC-386 Nr. 6 der Stand nach den Sperren entscheidet über die Erhöhung */
    @Test
    fun `ändert sich das Konto nach der Lesung vorab, beginnt VERIFIED mit erhöhender Sperre neu`() {
        reached()
        account("u-1")
        accountOf()
        val claimed = log.transactions.size
        counters.onLock = {
            // Die Sperre von VERIFIED ist die erste nach der Übernahme.
            if (log.transactions.size > claimed && orders().single().state == OrderState.IN_PROGRESS) {
                counters.onLock = {}
                account("u-1", state = "DISABLED")
            }
        }

        run.runProvisioning(tenant)

        assertVerifiedUnder(CounterMode.ADVANCE)
        assertEquals(TypedValue.Text("ACTIVE"), account()!!.properties["state"])
        val shared = log.transactions.last { it.locks.firstOrNull() == "rights SHARED" }
        assertTrue("object account EXCLUSIVE" in shared.locks, "erst der gesperrte Stand zeigt die Änderung")
        assertEquals(emptyList<String>(), shared.writes)
    }

    /** @spec SPEC-441 Nr. 2 e) Wiederholung der Übernahme bei CONFLICT */
    @Test
    fun `ein CONFLICT in der Übernahme wiederholt sie im selben Lauf`() {
        reached()
        conflicts = 1

        assertEquals(1, run.runProvisioning(tenant).processed)

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(1L, orders().single().leaseVersion)
    }

    /** @spec SPEC-441 Nr. 2 e) Höchstzahl der Ausführungen der Übernahme */
    @Test
    fun `bei der Höchstzahl bleibt der Auftrag unverändert, der nächste läuft, und der nächste Lauf übernimmt ihn`() {
        reached()
        val other = UUID.fromString("00000000-0000-0000-0000-000000000002")
        storePair(other)
        store(order(other))
        val before = orders().first { it.subjectId == identity }
        conflicts = OrderProcessor.TRANSACTION_MAX_ATTEMPTS

        assertEquals(1, run.runProvisioning(tenant).processed)

        assertEquals(0, conflicts, "jede Ausführung lief")
        assertEquals(before, orders().first { it.subjectId == identity })
        assertTrue(orders().first { it.subjectId == other }.leaseVersion > 0, "der nächste Auftrag lief")
        run.runProvisioning(tenant)
        assertEquals(OrderState.VERIFIED, orders().first { it.subjectId == identity }.state)
    }

    /** @spec SPEC-441 Nr. 2 e) Wiederholung der Freigabe bei CONFLICT */
    @Test
    fun `ein CONFLICT in der Freigabe eines ungebundenen Ziels wiederholt sie im selben Lauf`() {
        reached()
        conflicts = 1
        conflictOn = "=order kc@1#1 RETRYABLE"

        processor().runProvisioning(tenant)

        assertEquals(OrderState.RETRYABLE, orders().single().state)
        assertEquals(1, orders().single().readRetries)
    }

    /** @spec SPEC-441 Nr. 2 e) Höchstzahl der Ausführungen der Freigabe */
    @Test
    fun `bei der Höchstzahl der Freigabe bleibt die Lease, und nach ihrem Ablauf ist der Auftrag wieder fällig`() {
        reached()
        conflicts = OrderProcessor.TRANSACTION_MAX_ATTEMPTS
        conflictOn = "=order kc@1#1 RETRYABLE"

        processor().runProvisioning(tenant)

        assertEquals(0, conflicts, "jede Ausführung lief")
        assertEquals(OrderState.IN_PROGRESS, orders().single().state)
        clock.advance(ProvisioningLimits.LEASE.plusSeconds(1))
        run.runProvisioning(tenant)
        assertEquals(OrderState.VERIFIED, orders().single().state)
    }

    /** Setzt den Mandanten nach der Auswahl der fälligen Aufträge, vor der Übernahme, in [state]. */
    private fun suspendAfterSelection(state: TenantState) {
        uow.committed = {
            if (log.transactions.any { it.tenantId == tenant && it.steps.any { step -> step.startsWith("?page") } }) {
                uow.committed = {}
                tenantIn(state)
            }
        }
    }

    private fun tenantIn(state: TenantState) = uow.execute(TransactionScope.Installation) { tx ->
        val current = checkNotNull(registry.find(tx, tenant, LockMode.NONE))
        check(registry.update(tx, current.copy(state = state, version = current.version + 1), current.version))
    }

    private fun assertNoClaim(state: TenantState) {
        reached()
        uow.execute(TransactionScope.Installation) { tx ->
            registry.insert(tx, Tenant(behind, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        storePair(identity, behind)
        store(order(tenantId = behind))
        val before = orders()
        suspendAfterSelection(state)

        val result = run.runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.AllTenants)

        assertEquals(1, result.processed, "allein der Auftrag des Mandanten dahinter")
        assertEquals(before, orders())
        assertTrue(target.refs.isNotEmpty() && target.refs.none { it.tenantId == tenant })
        assertTrue("+tenant SHARED" in log.transactions.last { it.tenantId == tenant }.steps)
        tenantIn(TenantState.ACTIVE)
        assertEquals(1, run.runProvisioning(tenant).processed)
        assertEquals(OrderState.VERIFIED, orders().single().state)
    }

    /** @spec SPEC-301 Nr. 6 a) Sperre nach der Auswahl, vor der Übernahme */
    @Test
    fun `im nach der Auswahl gesperrten Mandanten beginnt keine Übernahme`() = assertNoClaim(TenantState.SUSPENDED)

    /** @spec SPEC-301 Nr. 6 a) Löschung beginnt nach der Auswahl, vor der Übernahme */
    @Test
    fun `im nach der Auswahl zu löschenden Mandanten beginnt keine Übernahme`() =
        assertNoClaim(TenantState.DELETION_PENDING)

    /** @spec SPEC-119 Nr. 3 Lease der Übernahme ab dem Zeitpunkt nach der Sperre des Rechtezählers */
    @Test
    fun `die Lease der Übernahme zählt ab dem Ende der Wartezeit am Rechtezähler`() {
        reached()
        val waited = Duration.ofSeconds(20)
        counters.onLock = {
            counters.onLock = {}
            clock.advance(waited)
        }
        var lease: Instant? = null
        target.onRead = { lease = orders().single().leaseUntil }
        val start = clock.now

        run.runProvisioning(tenant)

        assertEquals(start.plus(waited).plus(ProvisioningLimits.LEASE), lease)
    }

    /** Ein Auftrag mit einer Zuordnung; an der Sperre ihrer Freigabe wartet der Lauf [waited]. */
    private fun waitBeforeWrite(waited: Duration): Instant {
        managedGrants(true, emptySet(), emptySet(), TargetObjectState.ACTIVE, listOf(viewer))
        target.onApply = {
            counters.onLock = {
                counters.onLock = {}
                clock.advance(waited)
            }
        }
        return clock.now
    }

    /** @spec SPEC-119 Nr. 3 der Rest der Lease reicht nach der Wartezeit gerade */
    @Test
    fun `reicht der Rest der Lease nach dem Warten gerade, folgt der Aufruf mit neuer Lease`() {
        val waited = ProvisioningLimits.LEASE.minus(binding.timeouts.writeBudget)
        val start = waitBeforeWrite(waited)
        var lease: Instant? = null
        target.afterWrite = { lease = orders().single().leaseUntil }

        run.runProvisioning(tenant)

        assertEquals(setOf("viewer"), roles())
        assertEquals(start.plus(waited).plus(ProvisioningLimits.LEASE), lease)
    }

    /** @spec SPEC-119 Nr. 3 der Rest der Lease reicht nach der Wartezeit nicht: STOP vor dem ersten Aufruf */
    @Test
    fun `reicht der Rest der Lease nach dem Warten nicht, folgt kein Aufruf`() {
        waitBeforeWrite(ProvisioningLimits.LEASE.minus(binding.timeouts.writeBudget).plusNanos(1_000))

        run.runProvisioning(tenant)

        assertEquals(0, target.writes)
        assertEquals(OrderState.RETRYABLE, orders().single().state)
        assertFalse(orders().single().outcomeUnknown)
    }

    /** @spec SPEC-441 Nr. 2 f) kein Aufruf des Ziels in einer Transaktion; das Überholen schreibt währenddessen fest */
    @Test
    fun `das Überholen schreibt während des Lesens fest, danach verwirft der Lauf seinen Auftrag`() = supersededIn {
        target.onRead = it
    }

    /** @spec SPEC-441 Nr. 2 f) kein Aufruf des Ziels in einer Transaktion, angehalten zu Beginn von apply */
    @Test
    fun `das Überholen schreibt während apply fest, danach folgt kein schreibender Aufruf`() = supersededIn {
        target.onApply = it
    }

    /** Hält den Lauf im Zielaufruf an, an den [at] den Schritt bindet, und überholt dort seinen Auftrag. */
    private fun supersededIn(at: (() -> Unit) -> Unit) {
        managedGrants(true, emptySet(), emptySet(), TargetObjectState.ACTIVE, listOf(viewer))
        var halted = 0
        at {
            assertFalse(log.open, "keine offene Transaktion des Laufs")
            if (halted++ == 0) {
                directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)
                reportChange()
                assertEquals(2, orders().size, "das Überholen ist festgeschrieben, der Zielaufruf läuft noch")
            }
        }

        run.runProvisioning(tenant)

        assertTrue(halted > 0)
        assertEquals(0, target.writes)
        repeat(2) { run.runProvisioning(tenant) }
        assertEquals(listOf(OrderState.DISCARDED, OrderState.VERIFIED), orders().map { it.state })
        assertFalse(target.calls.any { it.startsWith("write:assign") }, "der überholte Sollzustand erreicht das Ziel nie")
    }

    /** @spec SPEC-441 Nr. 2 f) angehalten nach dem Schreiben im Ziel, vor seiner Antwort */
    @Test
    fun `das Überholen vor der Antwort des Ziels schreibt fest, der Lauf verwirft sein Ergebnis`() {
        managedGrants(true, emptySet(), emptySet(), TargetObjectState.ACTIVE, listOf(viewer))
        target.afterWrite = {
            target.afterWrite = {}
            assertFalse(log.open, "keine offene Transaktion des Laufs")
            directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)
            reportChange()
            assertEquals(2, orders().size)
        }

        run.runProvisioning(tenant)
        run.runProvisioning(tenant)

        assertEquals(1, target.calls.count { it.startsWith("write:assign") })
        assertTrue(orders().first().state in setOf(OrderState.DISCARDED, OrderState.VERIFIED), "${orders().first()}")
        assertEquals(OrderState.VERIFIED, orders().last().state)
        assertFalse(target.users.getValue("u-1").enabled, "der jüngste Sollzustand gilt")
    }
}
