package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.WriteDecision
import java.time.Duration
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

class AuftragsunterbrechungTest : ProvisioningFixture() {
    enum class Halt { VOR_LESEN, VOR_SCHREIBEN, ZWISCHEN, NACH_SCHREIBEN, VOR_ERGEBNIS }

    private val tenants = activeTenants(tenant)
    private val log = Sperrprotokoll(records)
    private val run = OrderProcessor(
        log.wrap(uow), records, objects, relations, listOf(binding), clock, audit, log.wrap(tenants),
        log.wrap(counters), random = NO_JITTER, standCauses = objects.standCauses,
    )

    private fun change(state: TenantState) {
        uow.execute(TransactionScope.Installation) { tx ->
            val old = checkNotNull(tenants.find(tx, tenant, LockMode.NONE))
            val locks = if (state == TenantState.ACTIVE)
                old.locks.dropLast(1) + old.locks.last().copy(until = clock.now)
                else old.locks + TenantLock(clock.now)
            check(tenants.update(tx, old.copy(
                state = state, locks = locks, since = clock.now, version = old.version + 1,
            ), old.version))
        }
    }

    private fun resume() {
        clock.advance(Duration.ofSeconds(1))
        change(TenantState.ACTIVE)
        assertEquals(0, run.runProvisioning(tenant).processed)
        clock.advance(ProvisioningLimits.LEASE)
    }

    private fun prepare(revoke: Boolean) {
        managedGrants(true, if (revoke) setOf("viewer", "editor") else emptySet(), emptySet(),
            TargetObjectState.ACTIVE, if (revoke) emptyList() else mapping.positiveList)
    }

    private fun addSecond() {
        val subject = UUID.randomUUID()
        val command = ProvisioningOrder.commandId("unbound", subject, 1)
        val second = pendingOrder(subject, orders().single().desired!!.copy(
            subjectId = subject, matchValue = TypedValue.Text("grace@example.org"),
        )).copy(commandId = command, orderId = ProvisioningOrder.orderId(command), targetId = "unbound",
            nextRunAt = clock.now.plusSeconds(1))
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            records.insert(tx, tenant, ProvisioningRecords.PAIR_TABLE,
                ProvisioningRecords.record(TargetPair("unbound", subject, "fake", 1, null, 1)))
            records.insert(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(second))
        }
        clock.advance(Duration.ofSeconds(1))
    }

    private fun current() = orders().single { it.subjectId == identity }

    private fun stopAt(point: Halt, stop: () -> Unit) {
        when (point) {
            Halt.VOR_LESEN -> uow.committed = {
                if (current().leaseVersion > 0) {
                    uow.committed = {}
                    stop()
                }
            }
            Halt.VOR_SCHREIBEN -> target.onApply = stop
            Halt.ZWISCHEN -> target.afterWrite = stop
            Halt.NACH_SCHREIBEN -> target.afterWrite = { if (target.writes == 2) stop() }
            Halt.VOR_ERGEBNIS -> counters.onLock = {
                if (target.read.size == 2) {
                    counters.onLock = {}
                    stop()
                }
            }
        }
    }

    private fun snapshot() = listOf(
        orders(), records.all(tenant, ProvisioningRecords.PAIR_TABLE), account(), accountRelations(), audit.events,
        counters.rights(tenant),
        target.calls.toList(), roles().toSet(),
    )

    private fun interrupted(point: Halt, state: TenantState, revoke: Boolean) {
        prepare(revoke)
        if (point == Halt.VOR_ERGEBNIS) account("u-1", state = "DISABLED")
        addSecond()
        val second = orders().single { it.subjectId != identity }
        val allowed = mutableListOf<List<String>>()
        target.onRead = { allowed += log.transactions.last().locks }
        lateinit var before: List<Any?>
        stopAt(point) {
            check(tenantsActive())
            before = snapshot()
            change(state)
        }
        assertEquals(1, run.runProvisioning(tenant).processed)
        assertEquals(before, snapshot())
        assertEquals(second, orders().single { it.subjectId != identity })
        if (point == Halt.VOR_SCHREIBEN || point == Halt.ZWISCHEN) {
            assertEquals(WriteDecision.STOP, target.decisions.last())
        }
        assertEquals(0, run.runProvisioning(tenant).processed)
        assertEquals(before, snapshot())
        target.onApply = {}
        target.afterWrite = {}
        counters.onLock = {}
        val calls = target.calls.size
        clock.advance(ProvisioningLimits.LEASE)
        change(TenantState.ACTIVE)
        assertEquals(2, run.runProvisioning(tenant).processed)
        assertEquals("read", target.calls[calls])
        assertEquals(OrderState.VERIFIED, current().state)
        assertEquals(2, target.writes)
        assertEquals(2, target.calls.filter { it.startsWith("write:") }.distinct().size)
        assertEquals(if (revoke) emptySet() else setOf("viewer", "editor"), roles())
        assertEquals(List(target.read.size) { listOf("tenant SHARED") }, allowed)
    }

    private fun tenantsActive() = uow.execute(TransactionScope.Installation) { tx ->
        tenants.find(tx, tenant, LockMode.NONE)?.state == TenantState.ACTIVE
    }

    /**
     * @spec SPEC-301 Nr. 6 a) (1) Unterbrechung und Fortsetzung eines Entzugs
     * @spec SEC-31 (c) Auftrag und Zielaufrufe bei einem gesperrten Mandanten
     * @spec LH-FA-37 Boundary der zweite Entzug wartet auf das Aufheben
     */
    @ParameterizedTest
    @EnumSource(Halt::class)
    fun `der Entzug hält bei jeder Freigabe und vor dem Ergebnis an`(point: Halt) {
        for (state in listOf(TenantState.SUSPENDED, TenantState.DELETION_PENDING)) {
            AuftragsunterbrechungTest().interrupted(point, state, revoke = true)
        }
    }

    /**
     * @spec SPEC-301 Nr. 6 a) (1) Unterbrechung und Fortsetzung einer Erweiterung
     * @spec SEC-31 (c) Auftrag und Zielaufrufe bei einem gesperrten Mandanten
     */
    @ParameterizedTest
    @EnumSource(Halt::class)
    fun `die Erweiterung hält bei jeder Freigabe und vor dem Ergebnis an`(point: Halt) {
        for (state in listOf(TenantState.SUSPENDED, TenantState.DELETION_PENDING)) {
            AuftragsunterbrechungTest().interrupted(point, state, revoke = false)
        }
    }

    /**
     * @spec SPEC-301 Nr. 6 a) (1) die Sperre beendet den Versuch auch in der Wiederholung nach CONFLICT
     * @spec SEC-31 (c) Aufheben vor Rückgabe von STOPPED lässt den Auftrag unverändert
     */
    @Test
    fun `nach einem Konflikt beendet die Sperre den Versuch auch bei sofortigem Aufheben`() {
        prepare(revoke = true)
        lateinit var before: ProvisioningOrder
        target.onApply = {
            before = current()
            records.failUpdateWhen = {
                records.failUpdateWhen = { null }
                change(TenantState.SUSPENDED)
                TransactionFailed(TransactionFailed.Kind.CONFLICT)
            }
        }
        target.afterStop = { change(TenantState.ACTIVE) }

        run.runProvisioning(tenant)

        assertEquals(listOf(WriteDecision.STOP), target.decisions)
        assertTrue(tenantsActive())
        assertEquals(before, current())
        assertEquals(listOf("read"), target.calls)
        assertTrue(audit.events.isEmpty())
        target.onApply = {}
        clock.advance(ProvisioningLimits.LEASE)
        run.runProvisioning(tenant)
        assertEquals(OrderState.VERIFIED, current().state)
    }

    private fun delivered(state: TenantState, ad: Boolean) {
        if (ad) target.targetType = "active-directory" else target.ignoresMarker = true
        assign()
        lateinit var before: ProvisioningOrder
        val events = audit.events
        target.delayedAnswer = { deliver ->
            before = current()
            change(state)
            deliver()
        }
        run.runProvisioning(tenant)
        assertEquals(before, current())
        assertEquals(events, audit.events)
        assertNull(account())
        val id = target.users.keys.single()
        val proof = records.all(tenant, ProvisioningRecords.CREATION_TABLE).single()
        assertEquals(TypedValue.Text(id), proof.fields["delivered_id"])
        assertEquals(ad, pair().activationPending)
        assertEquals(listOf("read", "create"), target.calls)
        resume()
        run.runProvisioning(tenant)
        assertEquals(OrderState.VERIFIED, current().state)
        assertEquals(id, target.read[1].externalId)
        assertEquals(true.takeIf { ad }, target.read[1].activationPending)
        assertEquals(id, pair().externalId)
        assertEquals(id, target.users.keys.single())
        assertEquals(1, target.calls.count { it == "create" })
        assertEquals(setOf("viewer"), roles())
    }

    /**
     * @spec SPEC-301 Nr. 6 a) (2) Anlage ohne Kennzeichen und mit Active Directory
     * @spec LH-FA-37 Boundary das Ziel bestätigt während der Sperre die Anlage
     * @spec SEC-31 (c) allein der Nachweis und das Paar ändern sich
     */
    @ParameterizedTest
    @EnumSource(TenantState::class, names = ["SUSPENDED", "DELETION_PENDING"])
    fun `die Antwort belegt das eigene Konto für die Fortsetzung`(state: TenantState) {
        delivered(state, ad = false)
        AuftragsunterbrechungTest().delivered(state, ad = true)
    }

    private fun budget(attempts: Int, reads: Int) {
        val order = current()
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            check(records.update(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.orderKey(order.orderId),
                Record(emptyMap()), Record(ProvisioningRecords.mutable(order.copy(attempts = attempts, readRetries = reads)))))
        }
    }

    /**
     * @spec SPEC-210 kein Verbrauch trotz abgelaufener Lease vor dem Schreiben
     * @spec SPEC-301 Nr. 6 a) (1) Unterbrechung bei ausgeschöpften lesenden Wiederholungen
     */
    @Test
    fun `die Sperre vor dem Schreiben verbraucht keine weitere lesende Wiederholung`() {
        prepare(revoke = false)
        budget(0, ProvisioningLimits.MAX_READ_RETRIES)
        target.onApply = { change(TenantState.SUSPENDED) }
        run.runProvisioning(tenant)
        target.onApply = {}
        resume()
        run.runProvisioning(tenant)
        assertEquals(OrderState.VERIFIED, current().state)
        assertEquals(ProvisioningLimits.MAX_READ_RETRIES, current().readRetries)
    }

    /**
     * @spec SPEC-119 Nr. 3 a) der wirksame letzte Versuch bleibt auch nach rein lesender Fortsetzung gezählt
     * @spec SPEC-301 Nr. 6 a) (1) Unterbrechung vor dem Verifikationslesen oder vor dessen Commit
     */
    @ParameterizedTest
    @EnumSource(Halt::class, names = ["NACH_SCHREIBEN", "VOR_ERGEBNIS"])
    fun `der wirksame letzte Versuch bleibt bei Übernahme und Verifikation gezählt`(point: Halt) {
        prepare(revoke = true)
        val last = ProvisioningLimits.MAX_ATTEMPTS
        budget(last - 1, 0)
        stopAt(point) { change(TenantState.SUSPENDED) }
        run.runProvisioning(tenant)
        assertEquals(OrderState.IN_PROGRESS, current().state)
        assertEquals(last, current().attempts)
        assertTrue(roles().isEmpty())
        assertEquals(2, target.writes)
        target.afterWrite = {}
        resume()
        val claimed = mutableListOf<Int>()
        target.onRead = { claimed += current().attempts }
        run.runProvisioning(tenant)
        assertEquals(OrderState.VERIFIED, current().state)
        assertEquals(last, current().attempts)
        assertEquals(false, current().retryAfterSuspension)
        assertEquals(listOf(last), claimed)
        assertEquals(2, target.writes)
    }

    /**
     * @spec SPEC-119 Nr. 3 a) der erste Schreibaufruf nach dem Lesefehler verbraucht den weiteren Versuch
     * @spec SPEC-210 das vorübergehend nicht erreichbare Ziel kostet nur eine lesende Wiederholung
     * @spec SPEC-451 Nr. 5 die Freigabe überdauert die Übergabe an den nächsten Worker
     */
    @Test
    fun `der weitere Versuch bleibt nach einem Lesefehler bis zum zweiten Entzug verfügbar`() {
        prepare(revoke = true)
        val last = ProvisioningLimits.MAX_ATTEMPTS
        budget(last - 1, 0)
        target.afterWrite = { change(TenantState.DELETION_PENDING) }
        run.runProvisioning(tenant)
        target.afterWrite = {}
        resume()
        target.unavailable = true
        run.runProvisioning(tenant)
        assertTrue(current().retryAfterSuspension)
        assertEquals(last, current().attempts)
        assertEquals(1, current().readRetries)
        target.unavailable = false
        clock.advance(ProvisioningLimits.LEASE)
        var sent: ProvisioningOrder? = null
        target.afterWrite = { sent = current() }
        run.runProvisioning(tenant)
        assertEquals(2, target.writes)
        assertEquals(last + 1, sent?.attempts)
        assertEquals(false, sent?.retryAfterSuspension)
        assertEquals(OrderState.VERIFIED, current().state)
        assertEquals(last + 1, current().attempts)
    }

    /**
     * @spec SPEC-301 Nr. 6 a) (1) mehrere Sperren einer Lease berechtigen zu genau einem weiteren Versuch
     * @spec SPEC-165 die erneute Unterbrechung eines weiteren Versuchs berechtigt erneut
     * @spec SPEC-119 Nr. 3 c) ein gewöhnliches Scheitern des zusätzlichen Versuchs führt zur Quarantäne
     */
    @Test
    fun `jede unterbrochene schreibende Lease erlaubt genau einen weiteren Versuch`() {
        prepare(revoke = true)
        val last = ProvisioningLimits.MAX_ATTEMPTS
        val order = current().copy(attempts = last - 1)
        val start = clock.now
        val end = start.plus(ProvisioningLimits.LEASE)
        val locks = listOf(TenantLock(start, start.plusSeconds(1)), TenantLock(start.plusSeconds(2), end))
        val eighth = OrderStateMachine.renewed(OrderStateMachine.writeStarted(order), start)
        val ninth = OrderStateMachine.claim(eighth, end, locks)
        assertTrue(ninth.retryAfterSuspension)
        val writing = OrderStateMachine.writeStarted(ninth)
        assertEquals(last + 1, writing.attempts)
        assertEquals(false, writing.retryAfterSuspension)
        val failed = OrderStateMachine.mismatch(writing, true, end, NO_JITTER)
        assertEquals(OrderState.QUARANTINED, failed.state)
        assertEquals(OrderStateMachine.VERIFICATION_MISMATCH, failed.lastReasonCode)
        val secondEnd = end.plus(ProvisioningLimits.LEASE)
        val second = locks + TenantLock(end.plusSeconds(1), secondEnd)
        val tenth = OrderStateMachine.claim(writing, secondEnd, second)
        assertTrue(tenth.retryAfterSuspension)
        assertEquals(last + 2, OrderStateMachine.writeStarted(tenth).attempts)
        assertEquals(false, OrderStateMachine.discard(tenth).retryAfterSuspension)
    }

    /**
     * @spec SPEC-210 Absturz beim erneuten Lesen zählt auch bei unbekanntem Ausgang des vorigen Versuchs
     * @spec SPEC-301 Nr. 6 a) (1) Unterbrechung beim bloßen Lesen erzeugt keine weitere Schreibfreigabe
     */
    @Test
    fun `eine abgelaufene Leselease wahrt den weiteren Versuch bis zur Lesegrenze`() {
        prepare(revoke = true)
        val last = ProvisioningLimits.MAX_ATTEMPTS
        val start = clock.now
        val end = start.plus(ProvisioningLimits.LEASE)
        val locks = listOf(TenantLock(start.plusSeconds(1), end))
        val reading = current().copy(state = OrderState.RECONCILING, attempts = last, outcomeUnknown = true,
            leaseUntil = end, nextRunAt = end, readRetries = ProvisioningLimits.MAX_READ_RETRIES - 1)
        val interrupted = OrderStateMachine.claim(reading, end, locks)
        assertEquals(false, interrupted.retryAfterSuspension)
        assertEquals(reading.readRetries, interrupted.readRetries)
        val resumed = OrderStateMachine.claim(reading.copy(retryAfterSuspension = true), end)
        assertTrue(resumed.retryAfterSuspension)
        assertEquals(ProvisioningLimits.MAX_READ_RETRIES, resumed.readRetries)
        val failed = OrderStateMachine.claim(resumed, resumed.nextRunAt)
        assertEquals(OrderState.QUARANTINED, failed.state)
        assertEquals(OrderStateMachine.RETRIES_EXHAUSTED, failed.lastReasonCode)
        assertEquals(false, failed.retryAfterSuspension)
    }

    /** @spec SPEC-451 Nr. 5 und Nr. 7 leeres und fehlendes Merkmal am Bestand gelten als falsch */
    @Test
    fun `der Satz eines Auftrags führt die Möglichkeit zum weiteren Versuch`() {
        prepare(revoke = true)
        val original = current()
        val fields = ProvisioningRecords.record(original.copy(retryAfterSuspension = true)).fields
        assertTrue(ProvisioningRecords.order(tenant, Record(fields)).retryAfterSuspension)
        val missing = fields - "retry_after_suspension"
        assertEquals(original, ProvisioningRecords.order(tenant, Record(missing)))
        assertEquals(original, ProvisioningRecords.order(tenant, Record(missing + ("retry_after_suspension" to null))))
    }

    /** @spec SPEC-301 Nr. 6 a) (1) letzter Versuch mit noch ausstehendem zweitem Entzug */
    @Test
    fun `nach der Sperre kann der letzte Versuch den zweiten Entzug nachholen`() {
        prepare(revoke = true)
        budget(ProvisioningLimits.MAX_ATTEMPTS - 1, 0)
        target.afterWrite = { change(TenantState.SUSPENDED) }
        run.runProvisioning(tenant)
        assertEquals(ProvisioningLimits.MAX_ATTEMPTS, current().attempts)
        assertEquals(1, roles().size)
        target.afterWrite = {}
        resume()
        run.runProvisioning(tenant)
        assertEquals(OrderState.VERIFIED, current().state)
        assertTrue(roles().isEmpty())
        assertEquals(ProvisioningLimits.MAX_ATTEMPTS + 1, current().attempts)
        assertEquals(2, target.writes)
    }

    /**
     * @spec SPEC-210 Höchstzahl nach einem Absturz ohne Schreibaufruf
     * @spec SPEC-301 Nr. 1 f) eine längst aufgehobene Sperre vor der Übernahme
     */
    @Test
    fun `eine frühere Sperre befreit einen späteren Absturz nicht von der Zählung`() {
        prepare(revoke = true)
        budget(0, ProvisioningLimits.MAX_READ_RETRIES)
        change(TenantState.SUSPENDED)
        clock.advance(Duration.ofSeconds(1))
        change(TenantState.ACTIVE)
        clock.advance(Duration.ofSeconds(1))
        uow.committed = {
            if (current().leaseVersion > 0) {
                uow.committed = {}
                error("Absturz nach der Übernahme")
            }
        }
        assertThrows(BlfException::class.java) { run.runProvisioning(tenant) }
        assertEquals(OrderState.IN_PROGRESS, current().state)
        clock.advance(ProvisioningLimits.LEASE)
        run.runProvisioning(tenant)
        assertEquals(OrderState.QUARANTINED, current().state)
        assertEquals(OrderStateMachine.RETRIES_EXHAUSTED, current().lastReasonCode)
        assertTrue(target.calls.isEmpty())
    }

    /**
     * @spec SPEC-119 Nr. 3 c) Abweichung nach dem letzten Versuch ohne Unterbrechung durch eine Sperre
     * @spec SPEC-301 Nr. 6 a) (1) keine zusätzliche Freigabe bei einer Sperre ab Leaseende
     */
    @Test
    fun `eine nach der Lease begonnene Sperre gibt keinen weiteren Schreibversuch frei`() {
        prepare(revoke = true)
        budget(ProvisioningLimits.MAX_ATTEMPTS - 1, 0)
        target.afterWrite = {
            clock.advance(ProvisioningLimits.LEASE)
            change(TenantState.SUSPENDED)
        }
        run.runProvisioning(tenant)
        target.afterWrite = {}
        change(TenantState.ACTIVE)
        run.runProvisioning(tenant)
        assertEquals(OrderState.QUARANTINED, current().state)
        assertEquals(OrderStateMachine.VERIFICATION_MISMATCH, current().lastReasonCode)
        assertEquals(1, target.writes)
        assertEquals("read", target.calls.last())
    }

    /**
     * @spec SPEC-301 Nr. 1 f) Sperrbeginn innerhalb der Lease
     * @spec SPEC-210 vor der Lease und ab ihrem Ende gilt die Höchstzahl
     */
    @Test
    fun `die Sperre zählt ab Leasebeginn und bis ausschließlich Leaseende`() {
        prepare(revoke = true)
        val start = clock.now
        val end = start.plus(ProvisioningLimits.LEASE)
        val order = current().copy(state = OrderState.IN_PROGRESS, leaseUntil = end, nextRunAt = end,
            readRetries = ProvisioningLimits.MAX_READ_RETRIES)
        for (from in listOf(start, start.plusNanos(1), end.minusNanos(1))) {
            val result = OrderStateMachine.claim(order, end.plusSeconds(1), listOf(TenantLock(from, end)))
            assertEquals(OrderState.RECONCILING, result.state)
            assertEquals(order.readRetries, result.readRetries)
        }
        for (from in listOf(start.minusNanos(2), end, end.plusNanos(1))) {
            val locks = listOf(TenantLock(from, from.plusNanos(1)))
            val result = OrderStateMachine.claim(order, end.plusSeconds(1), locks)
            assertEquals(OrderState.QUARANTINED, result.state)
            assertEquals(OrderStateMachine.RETRIES_EXHAUSTED, result.lastReasonCode)
        }
    }
}
