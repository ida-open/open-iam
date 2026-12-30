package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Sperrfolge jeder ändernden Transaktion von `PROVISIONING_ORDER`, des Überholens und des Löschens (SPEC-386 Nr. 6),
 * aufgezeichnet mit [Sperrprotokoll]. Nach jedem Fall gilt für alle aufgezeichneten Transaktionen des Workers, dass die
 * erste Anweisung den Rechtezähler sperrt. Grenze: Dass ein Lauf an diesen Sperren wartet, belegen die Fälle gegen
 * PostgreSQL.
 */
class SperrfolgeTest : ProvisioningFixture() {
    private val log = Sperrprotokoll(records)
    private val tenants = activeTenants(tenant)
    private val loggedRecorder = recorder(binding)
    private val run = processor()

    private fun processor(vararg bound: ProvisioningTargetBinding = arrayOf(binding)) =
        OrderProcessor(
            log.wrap(uow), log.wrapRecords(), log.wrap(objects), log.wrap(relations), bound.toList(), clock,
            log.wrap(audit), log.wrap(tenants), log.wrap(counters), random = NO_JITTER,
            standCauses = objects.standCauses,
        )

    private fun recorder(vararg bound: ProvisioningTargetBinding) = DesiredStateRecorder(
        log.wrap(objects), log.wrap(relations), log.wrapRecords(), directory, bound.toList(), clock, log.wrap(audit),
    )

    @AfterEach
    fun `der Rechtezähler steht in jeder ändernden Transaktion des Workers zuerst`() {
        log.changing.filter { it !in others }.forEach {
            assertTrue(it.steps.first().startsWith("+rights "), "${it.steps}")
            assertEquals("+tenant SHARED", it.steps[1])
            assertEquals(tenant, it.tenantId)
        }
    }

    /** Die Transaktionen der Befehle, deren Rechtezähler die Engine vor dem Teilnehmer sperrt. */
    private val others = mutableListOf<Ablauf>()

    /** Eine Transaktion eines Befehls: [work] läuft nach dessen Rechtezähler. */
    private fun command(work: (Transaction) -> Unit): Ablauf {
        log.wrap(uow).execute(TransactionScope.Tenant(tenant), work)
        return log.transactions.last().also { others += it }
    }

    private fun store(order: ProvisioningOrder) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        records.insert(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.record(order))
    }

    private fun order(version: Long = 1, subject: UUID = identity, targetId: String = "kc"): ProvisioningOrder {
        val desired = TargetObject(subject, "user", TypedValue.Text("ada@example.org"),
            state = TargetObjectState.ACTIVE, assignments = listOf(viewer))
        val commandId = ProvisioningOrder.commandId(targetId, subject, version)
        return pendingOrder(subject, desired).copy(orderId = ProvisioningOrder.orderId(commandId),
            commandId = commandId, targetId = targetId, desiredVersion = version)
    }

    /** Ein verwaltetes Konto, das den Sollzustand des Auftrags schon trägt: Der Lauf liest und verifiziert. */
    private fun reached() {
        target.users["u-1"] = FakeTarget.User("u-1", "ada@example.org", true, mutableSetOf("viewer"))
        ownAccount("u-1", desiredVersion = 1)
        store(order())
    }

    private fun locks(vararg names: String) = names.toList()

    private fun insertCreation(marker: String?) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        records.insert(tx, tenant, ProvisioningRecords.CREATION_TABLE, Record(mapOf(
            "target_id" to TypedValue.Text("kc"), "object_id" to TypedValue.Text(identity.toString()),
            "marker" to marker?.let(TypedValue::Text), "delivered_id" to null, "created_at" to null)))
    }

    /** @spec SPEC-386 Nr. 6 Übernahme, Nachweis, Verlängerung, gelieferte Kennung und VERIFIED einer Anlage */
    @Test
    fun `eine Anlage sperrt in jeder ihrer Transaktionen in der festgelegten Folge`() {
        assign()

        run.runProvisioning(tenant)

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(
            listOf(
                locks("rights SHARED", "tenant SHARED", "pair kc@1 SHARED", "order kc@1#1 EXCLUSIVE"),
                locks("rights SHARED", "tenant SHARED", "pair kc@1 EXCLUSIVE", "order kc@1#1 EXCLUSIVE", "creation kc@1 EXCLUSIVE"),
                locks("rights SHARED", "tenant SHARED", "order kc@1#1 EXCLUSIVE", "creation kc@1 EXCLUSIVE"),
                locks("rights SHARED", "tenant SHARED", "pair kc@1 EXCLUSIVE", "order kc@1#1 EXCLUSIVE", "creation kc@1 EXCLUSIVE"),
                locks("rights SHARED", "tenant SHARED", "order kc@1#1 EXCLUSIVE"),
                locks("rights SHARED", "tenant SHARED", "order kc@1#1 EXCLUSIVE"),
                locks("rights ADVANCE", "tenant SHARED", "object account EXCLUSIVE", "pair kc@1 EXCLUSIVE", "order kc@1#1 EXCLUSIVE",
                    "creation kc@1 EXCLUSIVE", "audit"),
            ),
            log.changing.map(Ablauf::locks),
        )
    }

    /** @spec SPEC-386 Nr. 6 Verwerfen in der Übernahme */
    @Test
    fun `das Verwerfen eines überholten Auftrags in der Übernahme`() {
        pairOf(null, everManaged = false, desiredVersion = 2)
        store(order())

        assertEquals(0, run.runProvisioning(tenant).processed)

        assertEquals(
            locks("rights SHARED", "tenant SHARED", "pair kc@1 SHARED", "order kc@1#1 EXCLUSIVE", "audit"),
            log.containing("=order kc@1#1 DISCARDED").locks,
        )
    }

    /** @spec SPEC-386 Nr. 6 Quarantäne in der Übernahme */
    @Test
    fun `die Quarantäne eines Auftrags in der Übernahme`() {
        pairOf(null, everManaged = false, desiredVersion = 1)
        store(order().copy(state = OrderState.IN_PROGRESS, readRetries = ProvisioningLimits.MAX_READ_RETRIES))

        run.runProvisioning(tenant)

        assertEquals(
            locks("rights SHARED", "tenant SHARED", "pair kc@1 SHARED", "order kc@1#1 EXCLUSIVE", "audit"),
            log.containing("=order kc@1#1 QUARANTINED").locks,
        )
    }

    /** @spec SPEC-386 Nr. 6 Warten auf den früheren Auftrag des Paars */
    @Test
    fun `die Übernahme eines Auftrags, der auf den früheren wartet`() {
        pairOf(null, everManaged = false, desiredVersion = 2)
        store(order().copy(state = OrderState.RECONCILING, nextRunAt = clock.now.plusSeconds(60)))
        store(order(version = 2))

        assertEquals(0, run.runProvisioning(tenant).processed)

        val waiting = log.changing.single()
        assertEquals(emptyList<String>(), waiting.writes)
        assertEquals(locks("rights SHARED", "tenant SHARED", "pair kc@1 SHARED", "order kc@1#2 EXCLUSIVE"),
            waiting.locks)
    }

    /** @spec SPEC-386 Nr. 6 Freigabe eines Auftrags ohne gebundenes Ziel */
    @Test
    fun `die Freigabe eines Auftrags mit ungebundenem Ziel`() {
        pairOf(null, everManaged = false, desiredVersion = 1)
        store(order())

        processor(*emptyArray()).runProvisioning(tenant)

        assertEquals(locks("rights SHARED", "tenant SHARED", "order kc@1#1 EXCLUSIVE"),
            log.containing("=order kc@1#1 RETRYABLE").locks)
    }

    /** @spec SPEC-386 Nr. 6 gelieferte Kennung ohne Lease */
    @Test
    fun `die gelieferte Kennung nach der Übernahme durch einen anderen Worker`() {
        target.ignoresMarker = true
        target.delayedAnswer = { deliver ->
            clock.advance(ProvisioningLimits.LEASE.plusSeconds(1))
            run.runProvisioning(tenant)
            log.transactions.clear()
            deliver()
        }
        assign()

        run.runProvisioning(tenant)

        val delivered = log.changing.first()
        assertEquals(locks("rights SHARED", "tenant SHARED", "pair kc@1 EXCLUSIVE", "order kc@1#1 EXCLUSIVE",
            "creation kc@1 EXCLUSIVE"), delivered.locks)
        assertEquals(listOf("creation kc@1"), delivered.writes)
    }

    /** @spec SPEC-386 Nr. 6 ausstehendes erstes Aktivieren über das Kennzeichen */
    @Test
    fun `das ausstehende erste Aktivieren nach dem Fund über das Kennzeichen`() {
        target.targetType = "active-directory"
        pairOf(null, everManaged = false, desiredVersion = 1)
        insertCreation("eigenes")
        target.users["u-1"] = FakeTarget.User("u-1", "ada@example.org", false, mutableSetOf(), marker = "eigenes")
        store(order())

        run.runProvisioning(tenant)

        assertTrue(pair().activationPending)
        val pending = log.changing.first { it.writes == listOf("pair kc@1") }
        assertEquals(locks("rights SHARED", "tenant SHARED", "pair kc@1 EXCLUSIVE", "order kc@1#1 EXCLUSIVE"), pending.locks)
    }

    /** Fährt den Auftrag eines verwalteten Kontos nach [arrange]; die Transaktion, die ihn nach [state] führt. */
    private fun outcome(state: OrderState, arrange: () -> Unit): Ablauf {
        managedGrants(true, emptySet(), emptySet(), TargetObjectState.ACTIVE, listOf(viewer))
        arrange()
        run.runProvisioning(tenant)
        return log.containing("=order kc@1#1 $state")
    }

    /** @spec SPEC-386 Nr. 6 dauerhafter Fehler */
    @Test
    fun `die Quarantäne nach einem abgewiesenen Aufruf`() {
        val end = outcome(OrderState.QUARANTINED) {
            target.rejectApply = ConnectorFailure(ErrorClass.PERMANENT, "INSUFFICIENT_RIGHTS")
        }

        assertEquals(locks("rights SHARED", "tenant SHARED", "order kc@1#1 EXCLUSIVE", "audit"), end.locks)
    }

    /** @spec SPEC-386 Nr. 6 vorübergehender Fehler */
    @Test
    fun `die Wiederholung nach einem gescheiterten Lesen`() {
        val end = outcome(OrderState.RETRYABLE) { target.unavailable = true }

        assertEquals(locks("rights SHARED", "tenant SHARED", "order kc@1#1 EXCLUSIVE"), end.locks)
    }

    /** @spec SPEC-386 Nr. 6 unbekannter Ausgang */
    @Test
    fun `der Abgleich nach einem unbekannten Ausgang`() {
        val end = outcome(OrderState.RECONCILING) { target.loseNextWriteResponse = true }

        assertEquals(locks("rights SHARED", "tenant SHARED", "order kc@1#1 EXCLUSIVE"), end.locks)
    }

    /** @spec SPEC-386 Nr. 6 überholter Auftrag während des Versuchs */
    @Test
    fun `das Verwerfen eines während des Lesens überholten Auftrags`() {
        val end = outcome(OrderState.DISCARDED) {
            target.onRead = {
                target.onRead = {}
                directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)
                reportChange()
            }
        }

        assertEquals(locks("rights SHARED", "tenant SHARED", "order kc@1#1 EXCLUSIVE", "audit"), end.locks)
    }

    /** @spec SPEC-386 Nr. 6 Folgetransaktion nach gescheitertem VERIFIED */
    @Test
    fun `die Folgetransaktion nach einem gescheiterten VERIFIED`() {
        val end = outcome(OrderState.RETRYABLE) {
            target.users.getValue("u-1").roles += "viewer"
            audit.failOn = { if (it.outcome == "VERIFIED") IllegalStateException("Anfügen") else null }
        }

        assertEquals(locks("rights SHARED", "tenant SHARED", "order kc@1#1 EXCLUSIVE"), end.locks)
        assertTrue(log.transactions.indexOf(end) > log.transactions.indexOf(log.containing("=order kc@1#1 VERIFIED")))
    }

    /** @spec SPEC-386 Nr. 6 VERIFIED ohne Änderung am Konto */
    @Test
    fun `VERIFIED am unveränderten Konto sperrt geteilt und in derselben Folge`() {
        reached()

        run.runProvisioning(tenant)

        val end = log.containing("=order kc@1#1 VERIFIED")
        assertEquals(locks("rights SHARED", "tenant SHARED", "object account EXCLUSIVE", "pair kc@1 EXCLUSIVE",
            "order kc@1#1 EXCLUSIVE", "audit"), end.locks.filter { !it.startsWith("creation") })
    }

    /** Ein zweites Ziel vor `kc`; die Konfiguration nennt es danach. */
    private val second = binding.copy(targetId = "ad")

    private fun assignOn(recorder: DesiredStateRecorder): Ablauf = command { tx ->
        relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), "role_assignment", role, identity, 1),
            CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true))
        recorder.changed(tx, tenant, listOf(identity), causes, "corr-1")
    }

    /** @spec SPEC-386 Nr. 6 Überholen an zwei Zielen, je Paar sein Auftrag, zuletzt der Kettenkopf */
    @Test
    fun `das Überholen sperrt die Ziele aufsteigend und den Kettenkopf zuletzt`() {
        val both = recorder(binding, second)
        assignOn(both)
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)

        val superseding = command { tx -> both.changed(tx, tenant, listOf(identity), causes, "corr-2") }

        assertEquals(locks("pair ad@1 EXCLUSIVE", "order ad@1#1 EXCLUSIVE", "order ad@1#2 EXCLUSIVE",
            "pair kc@1 EXCLUSIVE", "order kc@1#1 EXCLUSIVE", "order kc@1#2 EXCLUSIVE", "audit"), superseding.locks)
        assertEquals(2, superseding.writes.count { it == "audit PROVISIONING_DECISION" })
    }

    /** @spec SPEC-386 Nr. 6 mehrere Identitäten, Paare aufsteigend in Bytefolge, zuletzt einmal der Kettenkopf */
    @Test
    fun `eine Meldung mehrerer Identitäten sperrt die Paare aufsteigend nach der Bytefolge der Kennung`() {
        val high = UUID.fromString("f0000000-0000-0000-0000-00000000000f")
        objects.put(ObjectInstance(tenant, high, "identity", "", 1,
            mapOf("email" to TypedValue.Text("eva@example.org"))))

        val reported = command { tx ->
            for (id in listOf(high, identity)) relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(),
                "role_assignment", role, id, 1), causes)
            loggedRecorder.changed(tx, tenant, listOf(high, identity), causes, "corr-1")
        }

        assertEquals(locks("pair kc@1 EXCLUSIVE", "order kc@1#1 EXCLUSIVE", "pair kc@f EXCLUSIVE",
            "order kc@f#1 EXCLUSIVE"), reported.locks)

        listOf(high, identity).forEach { directory.set(it, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD) }
        val superseding = command { tx -> loggedRecorder.changed(tx, tenant, listOf(high, identity), causes, "corr-2") }

        assertEquals(locks("pair kc@1 EXCLUSIVE", "order kc@1#1 EXCLUSIVE", "order kc@1#2 EXCLUSIVE",
            "pair kc@f EXCLUSIVE", "order kc@f#1 EXCLUSIVE", "order kc@f#2 EXCLUSIVE", "audit"), superseding.locks)
        assertEquals(2, superseding.writes.count { it == "audit PROVISIONING_DECISION" })
    }

    /** @spec SPEC-386 Nr. 6 Löschen des Quellobjekts, je Paar Paar, Auftrag, Nachweis */
    @Test
    fun `das Löschen des Quellobjekts sperrt je Ziel Paar, Aufträge und Nachweis`() {
        pairOf("u-1", desiredVersion = 2)
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            records.insert(tx, tenant, ProvisioningRecords.PAIR_TABLE,
                ProvisioningRecords.record(TargetPair("ad", identity, "fake", 1, "u-2", 1)))
        }
        listOf(order(2), order(1), order(targetId = "ad")).forEach(::store)
        insertCreation("m-1")
        val participant = ProvisioningMutationParticipant(log.wrapRecords(), log.wrap(relations), CatalogView { null },
            loggedRecorder, clock, log.wrap(audit))

        val deleting = command { tx ->
            participant.replayDeletion(tx, tenant, "identity", identity, causes, "loeschung")
        }

        assertEquals(locks("pair ad@1 EXCLUSIVE", "order ad@1#1 EXCLUSIVE", "pair kc@1 EXCLUSIVE",
            "order kc@1#1 EXCLUSIVE", "order kc@1#2 EXCLUSIVE", "creation kc@1 EXCLUSIVE"), deleting.locks)
    }

    private val viewer = TargetGrant("REALM_ROLE", "viewer")
}
