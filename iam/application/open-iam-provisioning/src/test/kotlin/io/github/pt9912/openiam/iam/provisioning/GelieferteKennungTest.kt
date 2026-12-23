package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Die Antwort einer Anlage trifft ein, nachdem die Lease des anlegenden Workers endete und ein zweiter den Auftrag
 * übernahm. Das Ziel führt kein Kennzeichen: Allein die gelieferte Kennung belegt das Eigentum.
 */
class GelieferteKennungTest : ProvisioningFixture() {
    private lateinit var answer: () -> Unit

    init {
        target.ignoresMarker = true
    }

    /** Legt das Konto an und lässt den zweiten Worker laufen, bevor der erste die Antwort sieht. */
    private fun takeover(arrange: () -> Unit) {
        target.delayedAnswer = { deliver ->
            answer = deliver
            clock.advance(ProvisioningLimits.LEASE.plusSeconds(1))
            arrange()
            worker.runOnce()
        }
        assign()
        worker.runOnce()
    }

    /** Die Antwort trifft ein, sobald die Übernahme bestätigt ist und bevor der zweite Worker liest. */
    private fun answerAfterClaim() {
        uow.committed = {
            if (orders().single().leaseVersion == 2L) {
                uow.committed = {}
                answer()
            }
        }
    }

    /** Die Sicherheitssperre schreibt den Sollzustand `DISABLED`. */
    private fun hold() {
        directory.set(identity, DirectoryState.DISABLED, DirectoryReason.SECURITY_HOLD)
        reportChange()
    }

    private fun assertVerifiedAtOwnAccount() {
        val order = orders().last()
        assertEquals(OrderState.VERIFIED, order.state, order.lastReasonCode)
        val own = target.users.values.single()
        assertEquals(own.id, pair().externalId)
        assertEquals(TypedValue.Text(own.id), account()!!.properties["external_id"])
    }

    /** @spec SPEC-365 Nr. 3 a) Antwort nach der Übernahme vor dem ersten Lesen */
    @Test
    fun `K-1 die Antwort nach der Übernahme belegt das Konto für den zweiten Worker`() {
        takeover(::answerAfterClaim)

        assertVerifiedAtOwnAccount()
        assertEquals(setOf("viewer"), roles())
    }

    /** @spec SPEC-365 Nr. 3 a) Antwort während des Lesens des zweiten Workers */
    @Test
    fun `K-2 die Antwort während des ersten Lesens belegt das Konto`() {
        takeover {
            target.onRead = {
                target.onRead = {}
                answer()
            }
        }

        assertVerifiedAtOwnAccount()
    }

    /** @spec SPEC-365 Nr. 3 a) Antwort nach dem Ende des zweiten Auftrags */
    @Test
    fun `K-3 nach dem Ende des zweiten Auftrags wirkt die Sperre am eigenen Konto`() {
        takeover {}
        assertEquals(OrderStateMachine.SCOPE_VIOLATION, orders().single().lastReasonCode, "ohne Antwort kein Nachweis")
        answer()

        hold()
        worker.runOnce()

        assertVerifiedAtOwnAccount()
        assertFalse(target.users.values.single().enabled)
    }

    /** @spec SPEC-319 Nr. 6 das erste Aktivieren steht ab der gemeldeten Anlage aus, auch nach der Übernahme */
    @Test
    fun `K-4 an Active Directory bleibt das erste Aktivieren nach der späten Antwort offen`() {
        target.targetType = ACTIVE_DIRECTORY

        var before = 0
        takeover {
            before = target.read.size
            answerAfterClaim()
        }

        assertTrue(pair().activationPending)
        assertEquals(true, target.read[before].activationPending, "schon das erste Lesen des zweiten Workers")
        assertTrue(target.read.drop(before).all { it.activationPending == true })
        assertVerifiedAtOwnAccount()
        assertFalse(target.users.values.single().enabled, "der Auftrag aktiviert nicht")
        assertEquals(TypedValue.Bool(true), account()!!.properties["activation_pending"])
    }

    /** @spec SPEC-319 Nr. 6 a) Ende mit dem verifizierten Deaktivieren, auch vor einer weiteren Meldung der Anlage */
    @Test
    fun `K-5 das verifizierte Deaktivieren beendet das ausstehende Aktivieren dauerhaft`() {
        target.targetType = ACTIVE_DIRECTORY
        takeover(::answerAfterClaim)
        hold()
        worker.runOnce()
        assertVerifiedAtOwnAccount()
        assertFalse(pair().activationPending)
        assertEquals(TypedValue.Bool(false), account()!!.properties["activation_pending"])

        assertEquals(emptyList<Record>(), creations(), "das account führt das Konto")

        answer()

        assertFalse(pair().activationPending)
        assertEquals(emptyList<Record>(), creations(), "die späte Antwort legt keinen Satz an")
    }

    /** @spec SPEC-319 Nr. 6 allein Active Directory führt das ausstehende Aktivieren */
    @Test
    fun `K-6 ein anderes Ziel führt kein ausstehendes Aktivieren`() {
        takeover(::answerAfterClaim)

        assertFalse(pair().activationPending)
        assertTrue(target.read.all { it.activationPending == null })
        assertVerifiedAtOwnAccount()
        assertNull(account()!!.properties["activation_pending"])
    }

    /** @spec SPEC-365 Nr. 3 a) der Nachweis gilt allein dem Objekt mit der gelieferten Kennung */
    @Test
    fun `K-7 ein fremdes Konto mit gleichem Abgleichswert ist durch die gelieferte Kennung nicht belegt`() {
        takeover {
            answerAfterClaim()
            val own = target.users.values.single()
            target.users.clear()
            target.users["fremd"] = own.copy(id = "fremd")
        }

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.SCOPE_VIOLATION, order.lastReasonCode)
        assertNull(account())
    }

    /** @spec SPEC-319 Nr. 6 ein Paar des Bestands ohne Angabe führt kein ausstehendes Aktivieren */
    @Test
    fun `K-8 ein Paar ohne Angabe gilt als nicht ausstehend`() {
        val pair = TargetPair("ziel", identity, ACTIVE_DIRECTORY, 1, "id", 1)
        val stored = ProvisioningRecords.record(pair)

        val read = ProvisioningRecords.pair(Record(stored.fields + ("activation_pending" to null)))

        assertEquals(pair, read)
    }

    /** @spec SPEC-365 Nr. 3 a) eine seit dem Aufruf eingetragene andere Kennung bleibt ohne gültige Lease bestehen */
    @Test
    fun `L-9 die späte Antwort überschreibt keine andere gelieferte Kennung`() {
        takeover {}
        deliveredId("andere")
        val before = orders()

        answer()

        assertEquals("andere", deliveredId())
        assertEquals(before, orders(), "das weitere Ergebnis des überholten Laufs entfällt")
    }

    /** @spec SPEC-365 Nr. 3 a) die Lease gilt für die Kennung bis zur Übernahme, auch nach ihrem Ablauf */
    @Test
    fun `M-3 nach Ablauf der Lease ohne Übernahme gilt die Kennung der eigenen Anlage`() {
        target.delayedAnswer = { deliver ->
            deliveredId("andere")
            clock.advance(ProvisioningLimits.LEASE.plusSeconds(1))
            deliver()
            assertEquals(target.users.values.single().id, deliveredId())
        }
        assign()

        worker.runOnce()

        assertEquals(target.users.values.single().id, deliveredId())
    }

    /** @spec SPEC-365 Nr. 3 a) mit gültiger Lease gilt die Kennung der eigenen Anlage */
    @Test
    fun `L-9 mit Lease ersetzt die eigene Antwort eine andere gelieferte Kennung`() {
        target.delayedAnswer = { deliver ->
            deliveredId("andere")
            deliver()
            assertEquals(target.users.values.single().id, deliveredId())
        }
        assign()

        worker.runOnce()

        assertVerifiedAtOwnAccount()
    }

    /** @spec SPEC-365 Nr. 3 a) die beim Aufruf schon eingetragene Kennung weicht auch ohne Lease der gelieferten */
    @Test
    fun `L-16 die späte Antwort ersetzt die schon vor der Anlage eingetragene Kennung`() {
        insertCreation("alt")
        takeover {}
        assertEquals("alt", deliveredId())

        answer()

        assertEquals(target.users.values.single().id, deliveredId())
        hold()
        worker.runOnce()
        assertVerifiedAtOwnAccount()
    }

    /** @spec SPEC-365 Nr. 3 der Satz entfällt allein mit dem `account`, das das angelegte Objekt führt */
    @Test
    fun `L-17 ein an einem anderen Objekt erfüllter Auftrag lässt den Satz der Anlage bestehen`() {
        managed()
        insertCreation("andere")
        assign()

        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals("u-1", pair().externalId)
        assertEquals("andere", deliveredId())
    }

    /** @spec SPEC-319 Nr. 6 der Fund in der Konfliktantwort hält das ausstehende Aktivieren vor dem Ende des Laufs fest */
    @Test
    fun `L-18 meldet das Ziel das eigene Konto als bestehend, steht das erste Aktivieren aus`() {
        lostAnswer()
        target.hideNextRead = true

        worker.runOnce()

        assertEquals(OrderState.RECONCILING, orders().single().state)
        assertTrue(pair().activationPending)
    }

    /** @spec SPEC-365 Nr. 3 der Satz `AccountCreation` entsteht allein vor einer Anlage */
    @Test
    fun `L-19 ein Schreiben am bestehenden Konto legt keinen Satz der Anlage an`() {
        managed()
        target.failOn["assign:REALM_ROLE:viewer"] = ConnectorFailure(ConnectorFailure.ErrorClass.PERMANENT, "MAPPING_VIOLATION")
        assign()

        worker.runOnce()

        assertEquals(OrderState.QUARANTINED, orders().single().state)
        assertTrue(target.calls.any { it != "read" }, "ein schreibender Aufruf lief")
        assertEquals(emptyList<Record>(), creations())
    }

    /** @spec SPEC-319 Nr. 6 ein Objekt zur Kennung des Paars weist nicht erst das Kennzeichen nach */
    @Test
    fun `L-20 am schon geführten Konto beginnt mit dem Kennzeichen kein ausstehendes Aktivieren`() {
        target.targetType = ACTIVE_DIRECTORY
        managed()
        target.users["u-1"] = target.users.getValue("u-1").copy(marker = "eigenes")
        insertCreation(null, "eigenes")
        assign()

        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertFalse(pair().activationPending)
        assertTrue(target.read.all { it.activationPending == null })
    }

    /** @spec SPEC-319 Nr. 6 ein fremdes Konto mit gleichem Abgleichswert beginnt kein ausstehendes Aktivieren */
    @Test
    fun `L-21 der Fund eines Kontos ohne Kennzeichen des Paars hält nichts fest`() {
        target.targetType = ACTIVE_DIRECTORY
        target.users["fremd"] = FakeTarget.User("fremd", "ada@example.org", true, mutableSetOf(), marker = "fremdes")
        insertCreation(null, "eigenes")
        assign()

        worker.runOnce()

        assertEquals(OrderStateMachine.SCOPE_VIOLATION, orders().single().lastReasonCode)
        assertFalse(pair().activationPending)
    }

    /** @spec SPEC-365 Nr. 2 f) (1) die gelieferte Kennung belegt kein Objekt mit anderer `stableId` als der des Paars */
    @Test
    fun `L-22 die gelieferte Kennung mit anderer stabiler Kennung ist nicht verwaltet`() {
        target.users["u-1"] = FakeTarget.User("u-1", "ada@example.org", true, mutableSetOf(), stableId = "S2")
        ownAccount("u-1", "S1")
        insertCreation("u-1")
        assign()

        worker.runOnce()

        assertEquals(OrderState.QUARANTINED, orders().single().state)
        assertEquals(OrderStateMachine.SCOPE_VIOLATION, orders().single().lastReasonCode)
        assertEquals(0, target.writes)
    }

    /** @spec SPEC-365 Nr. 3 a) der Auftrag liest das Konto mit der gelieferten Kennung, auch wenn sein Abgleichswert wechselte */
    @Test
    fun `L-23 die gelieferte Kennung findet das im Ziel umbenannte eigene Konto`() {
        takeover {}
        answer()
        val own = target.users.values.single()
        target.users[own.id] = own.copy(username = "umbenannt")

        hold()
        worker.runOnce()

        assertEquals(own.id, pair().externalId)
        assertEquals(setOf(own.id), target.users.keys, "kein zweites Konto")
    }

    /** @spec SPEC-319 Nr. 6 das Lesen nach der eigenen Anlage nennt das ausstehende Aktivieren */
    @Test
    fun `L-25 nach der beantworteten Anlage nennt das Lesen das ausstehende Aktivieren`() {
        target.targetType = ACTIVE_DIRECTORY
        assign()

        worker.runOnce()

        assertVerifiedAtOwnAccount()
        assertEquals(true, target.read.last().activationPending)
    }

    /** @spec SPEC-365 Nr. 3 ohne Objekt in der Verifikation bleibt der Satz der Anlage */
    @Test
    fun `L-26 ein ohne Objekt erfüllter Auftrag lässt den Satz der Anlage bestehen`() {
        managed()
        target.users.clear()
        insertCreation(null, "eigenes")
        hold()

        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(TypedValue.Text("eigenes"), creations().single().fields["marker"])
    }

    private fun insertCreation(delivered: String?, marker: String? = null) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        records.insert(tx, tenant, ProvisioningRecords.CREATION_TABLE, Record(mapOf(
            "target_id" to TypedValue.Text("kc"), "object_id" to TypedValue.Text(identity.toString()),
            "marker" to marker?.let(TypedValue::Text), "delivered_id" to delivered?.let(TypedValue::Text), "created_at" to null)))
    }

    /** @spec SPEC-119 Nr. 3 Fencing der Transaktion, die das Kennzeichen speichert */
    @Test
    fun `L-10 nach Verlust der Lease speichert recordCreation kein Kennzeichen und es folgt keine Anlage`() {
        target.ignoresMarker = false
        target.onApply = {
            target.onApply = {}
            bumpLease()
        }
        assign()

        worker.runOnce()

        assertEquals(emptyList<Record>(), creations())
        assertEquals(emptyMap<String, FakeTarget.User>(), target.users)
        assertEquals(OrderState.IN_PROGRESS, orders().single().state, "der überholte Lauf schreibt nichts")
    }

    /** Die Antwort der Anlage ging verloren; der nächste Lauf findet das Konto über das Kennzeichen. */
    private fun lostAnswer() {
        target.ignoresMarker = false
        target.targetType = ACTIVE_DIRECTORY
        target.loseCreateAnswer = true
        assign()
        worker.runOnce()
        assertFalse(pair().activationPending, "ohne Antwort hält der erste Lauf nichts fest")
        clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
    }

    /** @spec SPEC-319 Nr. 6 der Fund über das Kennzeichen hält das ausstehende Aktivieren vor dem Schreiben fest */
    @Test
    fun `L-11 der Fund über das Kennzeichen hält das ausstehende Aktivieren vor dem nächsten Aufruf fest`() {
        lostAnswer()
        var atApply: Boolean? = null
        target.onApply = { atApply = pair().activationPending }

        worker.runOnce()

        assertEquals(true, atApply)
        assertEquals(true, target.applied.last().activationPending)
        assertVerifiedAtOwnAccount()
        assertFalse(target.users.values.single().enabled, "der Auftrag aktiviert nicht")
        assertTrue(pair().activationPending)
        assertEquals(TypedValue.Bool(true), account()!!.properties["activation_pending"])
    }

    /** @spec SPEC-319 Nr. 6 der Fund hält es auch vor dem Verwerfen eines überholten Auftrags fest */
    @Test
    fun `L-11 ein überholter Auftrag hält den Fund vor seinem Ende fest`() {
        lostAnswer()
        hold()

        processor.runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenant))

        assertEquals(OrderState.DISCARDED, orders().first().state)
        assertTrue(pair().activationPending)
    }

    /** @spec SPEC-119 Nr. 3 Fencing der Transaktion, die `activationPending` nach dem Fund festhält */
    @Test
    fun `L-12 ohne Lease hält der Fund über das Kennzeichen nichts fest`() {
        lostAnswer()
        val writes = target.writes
        target.onRead = {
            target.onRead = {}
            bumpLease()
        }

        worker.runOnce()

        assertFalse(pair().activationPending)
        assertEquals(writes, target.writes)
        assertNull(account())
    }

    private fun creations() = records.all(tenant, ProvisioningRecords.CREATION_TABLE)

    private fun deliveredId() = (creations().single().fields["delivered_id"] as TypedValue.Text?)?.value

    private fun deliveredId(value: String) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        check(records.update(tx, tenant, ProvisioningRecords.CREATION_TABLE, ProvisioningRecords.pairKey("kc", identity),
            Record(emptyMap()), Record(mapOf("delivered_id" to TypedValue.Text(value)))))
    }

    /** Ein anderer Worker führt den Auftrag. */
    private fun bumpLease() = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
        val order = orders().last()
        check(records.update(tx, tenant, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.orderKey(order.orderId),
            Record(emptyMap()), Record(mapOf("lease_version" to TypedValue.Integer(order.leaseVersion + 1)))))
    }

    private companion object {
        const val ACTIVE_DIRECTORY = "active-directory"
    }
}
