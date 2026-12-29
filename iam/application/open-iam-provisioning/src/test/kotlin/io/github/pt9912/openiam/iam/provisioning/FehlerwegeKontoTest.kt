package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import java.time.Duration
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Fehlerwege im Schreiben von Konto und Zuweisung: der nicht lesbare Istzustand im Sichtbarkeitsfenster, das Konto, das
 * nicht geschrieben werden kann, der Lauf, den ein anderer überholt, `permissions` und die Zahl der Zuweisungen der
 * Meldung und der Entzug, den die Vorgabe nicht führen kann.
 */
class FehlerwegeKontoTest : ProvisioningFixture() {
    private val window = Duration.ofSeconds(300)
    private val delayedWorker = ProvisioningWorker(
        OrderProcessor(uow, records, objects, relations, listOf(binding.copy(visibilityWindow = window)), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, standCauses = objects.standCauses),
    )

    /** Die schreibenden Aufrufe eines Auftrags, der das Konto anlegt und die Rolle zuordnet. */
    private companion object {
        const val CREATE_AND_ASSIGN = 2
    }

    private fun roleAssignments() = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        relations.byTarget(tx, tenant, "role_assignment", identity, null, 2 * DesiredStateRecorder.MAX_ASSIGNMENTS)
    }


    /**
     * @spec SPEC-210
     * @spec SPEC-138 Nr. 5
     * @spec SPEC-166
     */
    @Test
    fun `ein nicht lesbarer Istzustand im Sichtbarkeitsfenster zählt als lesende Wiederholung und wartet auf das Retry-After des Ziels`() {
        managed()
        target.readFailureAfterApply = ConnectorFailure(ConnectorFailure.ErrorClass.RETRYABLE, retryAfter = Duration.ofSeconds(60))
        assign()
        val start = clock.now

        delayedWorker.runOnce()

        val order = orders().single()
        assertEquals(start.plus(window), order.visibleUntil, "das Fenster läuft")
        assertEquals(OrderState.RECONCILING, order.state)
        assertTrue(order.outcomeUnknown)
        assertEquals(1, order.attempts)
        assertEquals(1, order.readRetries, "der nicht lesbare Istzustand zählt gegen PROVISIONING_MAX_READ_RETRIES")
        assertEquals(start.plusSeconds(60), order.nextRunAt, "Retry-After des Ziels, nicht der Backoff des Fensters")
    }

    // Ein Konto, das sich nicht schreiben lässt, lässt den Auftrag nicht in IN_PROGRESS stehen.

    /**
     * @spec SPEC-253 Nr. 10 c) nach Zielschreiben zählt die lesende Wiederholung in RECONCILING
     * @spec SPEC-210
     */
    @Test
    fun `eine andere Ausnahme als TransactionFailed beim Schreiben des Kontos zählt als lesende Wiederholung, der nächste Lauf holt das Konto nach`() {
        assign()
        objects.failNextInsert = IllegalStateException("Konto nicht schreibbar")

        worker.runOnce()

        assertNull(worker.lastFailure.get(), "der Lauf fängt die Ausnahme, sie erreicht den Worker nicht")
        val failed = orders().single()
        assertEquals(OrderState.RECONCILING, failed.state)
        assertEquals(1, failed.readRetries)
        assertEquals(1, failed.attempts)
        assertTrue(failed.outcomeUnknown, "der gesendete Aufruf ist bis zum Lesen nicht geklärt")
        assertNull(account())
        assertFalse(pair().everManaged)
        assertEquals(CREATE_AND_ASSIGN, target.writes)
        val reads = target.calls.count { it == "read" }

        clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
        worker.runOnce()

        assertTrue(target.calls.count { it == "read" } > reads)
        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertNotNull(account())
        assertTrue(pair().everManaged)
        assertEquals(CREATE_AND_ASSIGN, target.writes, "kein zweites Schreiben im Ziel")
        assertEquals(1, target.users.size)
    }

    /** Das Schreiben von `VERIFIED` scheitert mit [failure]: Der Auftrag zählt, das Log trägt Auftrag, Mandant und Ausnahme. */
    private fun verifiedFailsWith(failure: RuntimeException) {
        val logger = RecordingLogger()
        val own = ProvisioningWorker(OrderProcessor(uow, records, objects, relations, listOf(binding), clock, audit, activeTenants(tenant), counters, random = NO_JITTER, log = logger, standCauses = objects.standCauses))
        assign()
        objects.failNextInsert = failure

        own.runOnce()

        val order = orders().single()
        assertEquals(OrderState.RECONCILING, order.state, failure.toString())
        assertEquals(1, order.readRetries)
        val entry = logger.entries.single()
        assertEquals(System.Logger.Level.ERROR, entry.level)
        assertTrue(entry.message.contains(order.orderId.toString()) && entry.message.contains(tenant.value), entry.message)
        assertEquals(failure, entry.thrown)
    }

    /**
     * @spec SPEC-253 Nr. 10 c) nach Zielschreiben zählt die lesende Wiederholung in RECONCILING
     * @spec SPEC-210
     */
    @Test
    fun `eine IllegalArgumentException beim Schreiben von VERIFIED zählt, das Log trägt Auftrag, Mandant und die Ausnahme`() =
        verifiedFailsWith(IllegalArgumentException("ungültig"))

    /**
     * @spec SPEC-253 Nr. 10 c) nach Zielschreiben zählt die lesende Wiederholung in RECONCILING
     * @spec SPEC-210
     */
    @Test
    fun `eine ClassCastException beim Schreiben von VERIFIED zählt, das Log trägt Auftrag, Mandant und die Ausnahme`() =
        verifiedFailsWith(ClassCastException("Typ"))

    @Test
    fun `eine Ausnahme beim Schreiben eines anderen Übergangs als VERIFIED verlässt runDue`() {
        target.unavailable = true
        assign()
        records.failUpdateWhen = { changes ->
            IllegalStateException("Übergang nicht schreibbar").takeIf { changes.fields["state"] == TypedValue.Text("RETRYABLE") }
        }

        worker.runOnce()

        val failure = worker.lastFailure.get() as BlfException
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals("Übergang nicht schreibbar", failure.cause?.message)
        assertEquals(OrderState.IN_PROGRESS, orders().single().state, "der Übergang steht nicht")
    }

    /**
     * @spec SPEC-253 Nr. 10 c) nach Erschöpfung der lesenden Wiederholungen QUARANTINED, bis dahin RECONCILING
     * @spec SPEC-210
     */
    @Test
    fun `ein dauerhafter Fehler beim Schreiben des Kontos endet nach den lesenden Wiederholungen in der Quarantäne`() {
        assign()
        objects.failInserts = IllegalStateException("Konto nicht schreibbar")

        repeat(ProvisioningLimits.MAX_READ_RETRIES) { previousRetries ->
            val reads = target.calls.count { it == "read" }
            worker.runOnce()
            val retry = orders().single()
            assertEquals(OrderState.RECONCILING, retry.state)
            assertEquals(previousRetries + 1, retry.readRetries)
            assertEquals(1, retry.attempts)
            assertEquals(CREATE_AND_ASSIGN, target.writes)
            assertTrue(target.calls.count { it == "read" } > reads)
            clock.advance(Duration.ofSeconds(300))
        }
        assertEquals(ProvisioningLimits.MAX_READ_RETRIES, orders().single().readRetries)
        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.RETRIES_EXHAUSTED, order.lastReasonCode)
        assertEquals(ProvisioningLimits.MAX_READ_RETRIES + 1, order.readRetries)
        assertEquals(CREATE_AND_ASSIGN, target.writes)
        assertNull(account())
        clock.advance(Duration.ofSeconds(300))
        assertEquals(0, worker.runOnce(), "ein Auftrag in der Quarantäne ist nicht fällig")
    }

    /**
     * @spec SPEC-253 Nr. 10 c)
     * @spec SPEC-119 Nr. 3
     * @spec SPEC-210
     * @spec SPEC-441 Nr. 2 d) und e) UNAVAILABLE mit bestätigtem Rollback meldet PERSISTENCE_UNAVAILABLE.
     */
    @Test
    fun `ein bestätigter Rollback beim Schreiben des Kontos zählt mit gültiger Lease als lesende Wiederholung`() {
        assign()
        objects.failNextInsert = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        assertEquals(0, worker.runOnce())
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, (worker.lastFailure.get() as BlfException).code)

        val failed = orders().single()
        assertEquals(OrderState.RECONCILING, failed.state)
        assertEquals(1, failed.readRetries)
        assertEquals(1, failed.attempts)
        assertNull(failed.leaseUntil)
        assertNull(account())
        assertFalse(pair().everManaged)
        assertEquals(CREATE_AND_ASSIGN, target.writes)

        clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
        worker.runOnce()
        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertNotNull(account())
        assertEquals(CREATE_AND_ASSIGN, target.writes)
    }

    /**
     * @spec SPEC-253 Nr. 10 c)
     * @spec SPEC-119 Nr. 3
     * @spec SPEC-210
     */
    @Test
    fun `passt das Ziel bereits bleibt ein gescheitertes VERIFIED ohne Zielschreiben wiederholbar`() {
        managedGrants(true, emptySet(), emptySet(), TargetObjectState.ACTIVE, emptyList())
        val original = account()
        assertNotNull(original)
        records.failUpdateWhen = { changes ->
            IllegalStateException("Status nicht schreibbar").takeIf { changes.fields["state"] == TypedValue.Text("VERIFIED") }
        }
        worker.runOnce()

        val failed = orders().single()
        assertEquals(OrderState.RETRYABLE, failed.state)
        assertEquals(1, failed.readRetries)
        assertEquals(0, failed.attempts)
        assertEquals(original, account())
        assertEquals(listOf("read"), target.calls)

        records.failUpdateWhen = { null }
        clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
        worker.runOnce()
        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(0, orders().single().attempts)
        assertEquals(listOf("read", "read"), target.calls)
    }

    /**
     * @spec SPEC-441 Nr. 2 d) und e)
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `ein unbestätigter Commit von VERIFIED erzeugt keinen weiteren Übergang`() {
        assign()
        val uncertain = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
                val result = uow.execute(scope, work)
                if (orders().single().state == OrderState.VERIFIED) {
                    throw TransactionFailed(TransactionFailed.Kind.OUTCOME_UNKNOWN)
                }
                return result
            }
        }
        val own = ProvisioningWorker(OrderProcessor(
            uncertain, records, objects, relations, listOf(binding), clock, audit, activeTenants(tenant), counters, random = NO_JITTER,
            standCauses = objects.standCauses,
        ))

        assertEquals(0, own.runOnce())
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, (own.lastFailure.get() as BlfException).code)
        val committed = orders().single()
        assertEquals(OrderState.VERIFIED, committed.state)
        assertEquals(0, committed.readRetries)
        assertNotNull(account())
        assertEquals(CREATE_AND_ASSIGN, target.writes)
    }

    // Ein überholter Lauf speichert keinen Nachweis, sendet nichts und macht kein fremdes Objekt verwaltet.

    /** Ein anderer Worker übernimmt die Lease des laufenden Auftrags, einmal, zu Beginn des `apply`. */
    private fun overtakeOnce() {
        target.onApply = {
            target.onApply = {}
            val claimed = orders().single()
            uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                val takeover = mapOf(
                    "lease_version" to TypedValue.Integer(claimed.leaseVersion + 1),
                    "version" to TypedValue.Integer(claimed.version + 1),
                )
                check(records.update(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.orderKey(claimed.orderId), Record(emptyMap()), Record(takeover)))
            }
        }
    }

    private fun proofs() = records.all(tenant, ProvisioningRecords.CREATION_TABLE).map { (it.fields.getValue("marker") as TypedValue.Text).value }

    /**
     * @spec SPEC-119 Nr. 3
     * @spec SPEC-365 Nr. 3 c)
     */
    @Test
    fun `ein überholter Lauf speichert keinen Nachweis, der nächste Lauf legt das Objekt mit eigenem an`() {
        overtakeOnce()
        assign()

        worker.runOnce()

        assertEquals(0, target.writes, "ein überholter Lauf sendet nichts")
        assertTrue(target.users.isEmpty())
        assertTrue(proofs().isEmpty(), "ohne Lease kein Nachweis")
        assertEquals(0, orders().single().attempts)
        assertEquals(2, orders().single().leaseVersion, "der Stand des übernehmenden Workers bleibt")

        clock.advance(ProvisioningLimits.LEASE.plusSeconds(1))
        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertNotNull(target.users.values.single().marker, "das Objekt trägt das Kennzeichen seines Nachweises")
        assertNotNull(account())
        assertEquals(CREATE_AND_ASSIGN, target.writes)
    }

    /**
     * @spec SPEC-365 Nr. 3 und Nr. 2 e)
     */
    @Test
    fun `nach einem überholten Lauf wird ein fremdes Objekt mit gleichem Abgleichsmerkmal nicht verwaltet`() {
        overtakeOnce()
        assign()
        worker.runOnce()
        target.users["fremd"] = FakeTarget.User("fremd", "ada@example.org", true, mutableSetOf(), marker = "fremdes-kennzeichen")

        clock.advance(ProvisioningLimits.LEASE.plusSeconds(1))
        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.SCOPE_VIOLATION, order.lastReasonCode)
        assertEquals(0, target.writes)
        assertNull(account())
        assertFalse(pair().everManaged)
    }

    // permissions und die Zahl der Zuweisungen brechen die Meldung, sie schneiden nichts ab.

    /** @spec SPEC-308 Nr. 1 a) · allein die Liste von Texten ist ein Wert von `permissions` */
    @Test
    fun `permissions, das keine Liste von Texten ist, bricht die Zuweisung, nichts wird abgeschnitten`() {
        listOf(
            TypedValue.Text("[\"reports.read\"]"), TypedValue.Text("reports.read"), TypedValue.Bool(true),
            ObjectValue.IntegerList(listOf(1)), UndeterminedValue,
        ).forEach { value ->
            objects.put(ObjectInstance(tenant, role, "role", "", 1, mapOf("permissions" to value)))

            assertThrows<IllegalStateException>("$value") { assign() }

            assertTrue(orders().isEmpty(), "$value")
            assertTrue(roleAssignments().isEmpty(), "die Zuweisung der Meldung bleibt nicht stehen: $value")
            assertTrue(target.users.isEmpty(), "$value")
        }
    }

    private fun assignOthers(count: Int) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        repeat(count) {
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", UUID.randomUUID(), identity, 1), fixtureOperationCauses)
        }
    }

    @Test
    fun `ein defektes permissions einer anderen zugewiesenen Rolle blockiert auch den Entzug`() {
        val other = UUID.fromString("00000000-0000-0000-0000-00000000000b")
        objects.put(
            ObjectInstance(
                tenant, other, "role", "", 1,
                mapOf("permissions" to ObjectValue.TextList(listOf("anderes.recht"))),
            ),
        )
        assign()
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", other, identity, 1), fixtureOperationCauses)
        }
        objects.put(ObjectInstance(tenant, other, "role", "", 2, mapOf("permissions" to TypedValue.Text("kein json"))))

        assertThrows<RuntimeException> { end() }

        assertEquals(2, roleAssignments().size, "beide Zuweisungen bleiben")
        assertEquals(1, orders().size, "kein Auftrag zum Entzug")
    }

    @Test
    fun `ab MAX_ASSIGNMENTS Zuweisungen scheitert auch der Entzug einer einzelnen`() {
        assign()
        assignOthers(DesiredStateRecorder.MAX_ASSIGNMENTS)

        assertThrows<IllegalStateException> { end() }

        assertEquals(DesiredStateRecorder.MAX_ASSIGNMENTS + 1, roleAssignments().size, "der Entzug bleibt aus, die Zuweisung steht")
    }

    @Test
    fun `eine Zuweisung unterhalb von MAX_ASSIGNMENTS gelingt`() {
        assignOthers(DesiredStateRecorder.MAX_ASSIGNMENTS - 2)

        assign()

        assertEquals(1, orders().size)
        assertEquals(DesiredStateRecorder.MAX_ASSIGNMENTS - 1, roleAssignments().size)
    }

    @Test
    fun `ab MAX_ASSIGNMENTS Zuweisungen scheitert die Meldung, nichts wird abgeschnitten`() {
        assignOthers(DesiredStateRecorder.MAX_ASSIGNMENTS - 1)

        assertThrows<IllegalStateException> { assign() }

        assertTrue(orders().isEmpty())
        assertEquals(DesiredStateRecorder.MAX_ASSIGNMENTS - 1, roleAssignments().size, "die Zuweisung der Meldung bleibt nicht stehen")
    }

    /**
     * @spec SPEC-119 Nr. 3
     * @spec SPEC-253 Nr. 10 c)
     */
    @Test
    fun `verliert der Lauf die Lease vor dem Schreiben von VERIFIED, entsteht kein Konto`() {
        target.afterWrite = {
            target.afterWrite = {}
            val claimed = orders().single()
            uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                val takeover = mapOf(
                    "lease_version" to TypedValue.Integer(claimed.leaseVersion + 1),
                    "version" to TypedValue.Integer(claimed.version + 1),
                )
                check(records.update(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.orderKey(claimed.orderId), Record(emptyMap()), Record(takeover)))
            }
        }
        assign()

        worker.runOnce()

        assertTrue(orders().single().state != OrderState.VERIFIED, "der Übergang steht nicht")
        assertNull(account(), "ohne den Übergang kein Konto")
        assertFalse(pair().everManaged)
    }

    // pending zählt das Entfernen eines Werts aus einem Feld nicht, outstanding zählt es.

    @Test
    fun `Grenze - ein Wert, der aus einem Feld fällt, hält den Auftrag nach einer verbotenen Zuordnung nicht offen`() {
        managedGrants(true, emptySet(), emptySet(), TargetObjectState.ACTIVE, listOf(TargetGrant("REALM_ROLE", "admin")))
        target.extraDifferences = listOf(
            Difference(DifferenceKind.ATTRIBUTE, "groups", old = listOf("a", "b").map(TypedValue::Text), new = listOf(TypedValue.Text("a"))),
        )

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, order.lastReasonCode)
        assertTrue(target.applied.isEmpty(), "kein apply: die Vorgabe der Entzüge trägt keine Felder")
    }
}
