package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.CreationProof
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

/**
 * Eigentumsnachweis der Anlage: Ein Objekt, das das Abgleichsmerkmal findet, ist
 * verwaltet, wenn sein Kennzeichen dem gespeicherten Nachweis gleicht, auch wenn die Antwort der Anlage verloren ging;
 * Übereinstimmung des Abgleichsmerkmals ist nie ein Nachweis.
 */
class EigentumsnachweisTest : ProvisioningFixture() {
    private fun creation(): String? = records.all(tenant, ProvisioningRecords.CREATION_TABLE)
        .singleOrNull()?.let { (it.fields.getValue("marker") as TypedValue.Text?)?.value }

    /**
     * @spec SPEC-365 Nr. 2 b) und Nr. 3 c)
     */
    @Test
    fun `eine Anlage mit verlorener Antwort erkennt der nächste Versuch als eigene`() {
        target.loseCreateAnswer = true
        assign()
        worker.runOnce()
        val lost = orders().single()
        assertEquals(OrderState.RECONCILING, lost.state)
        assertTrue(lost.outcomeUnknown)
        assertEquals(null, lost.externalId, "die Kennung erreichte den Aufrufer nie")
        assertEquals(1, target.users.size)
        assertEquals(creation(), target.users.values.single().marker, "das Kennzeichen steht vor dem Senden fest")

        clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
        worker.runOnce()

        val done = orders().single()
        assertEquals(OrderState.VERIFIED, done.state, done.lastReasonCode)
        assertEquals(1, target.users.size, "kein zweiter Benutzer")
        assertEquals(setOf("viewer"), roles())
        assertEquals(TypedValue.Text(target.users.values.single().id), account()!!.properties["external_id"])
        assertEquals(null, creation(), "der Satz entfällt mit dem account")
    }

    /**
     * @spec SPEC-365 Nr. 3 c)
     */
    @Test
    fun `zeigt das Lesen nach der Anlage das Kennzeichen nicht, endet der Auftrag mit TARGET_DEFINITION_MISSING`() {
        target.dropsMarker = true
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.TARGET_DEFINITION_MISSING, order.lastReasonCode)
        assertEquals(OrderStateMachine.CONNECTOR_PERMANENT_FAILURE, order.lastErrorCode)
        assertEquals(null, account(), "ohne Nachweis im Ziel ist das Objekt nicht verwaltet")
        assertEquals(target.users.size, records.all(tenant, ProvisioningRecords.CREATION_TABLE).size, "ohne account bleibt der Satz")
    }

    /**
     * @spec SPEC-365 Nr. 3 c) das Kennzeichen gilt nach einer beantworteten Anlage
     */
    @Test
    fun `ein späterer Auftrag zu einem bestehenden Konto prüft das Kennzeichen nicht, nur die Anlage schuldet es`() {
        managed()
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            Accounts(objects, relations, records, clock, standCauses = objects.standCauses).recordCreation(tx, tenant, "kc", identity, CreationProof("gespeichert"))
        }
        target.users.getValue("u-1").let { target.users["u-1"] = it.copy(marker = "wechselt") }
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.VERIFIED, order.state, order.lastReasonCode)
        assertEquals(setOf("viewer"), roles())
    }

    /**
     * @spec SPEC-365 Nr. 3 und Nr. 2 e)
     */
    @Test
    fun `ein Benutzer mit anderem Kennzeichen ist trotz gleichem Abgleichsmerkmal nicht verwaltet`() {
        target.users["fremd"] = FakeTarget.User("fremd", "ada@example.org", true, mutableSetOf(), marker = "fremdes-kennzeichen")
        target.loseCreateAnswer = false
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.SCOPE_VIOLATION, order.lastReasonCode)
        assertEquals(0, target.writes)
    }

    /**
     * @spec SPEC-365 Nr. 3 und Nr. 2 e)
     */
    @Test
    fun `ohne gemeldetes Kennzeichen bleibt ein Objekt nach verlorener Antwort nicht verwaltet`() {
        target.ignoresMarker = true
        target.loseCreateAnswer = true
        assign()
        worker.runOnce()
        assertEquals(null, creation(), "der Connector meldete keinen Nachweis")

        clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.SCOPE_VIOLATION, order.lastReasonCode)
        assertEquals(1, target.users.size, "es entsteht kein zweites Objekt")
    }

    /**
     * @spec SPEC-365 Nr. 2 b)
     */
    @Test
    fun `meldet das Ziel bereits erreicht, führt der Nachweis den Auftrag weiter statt in SCOPE_VIOLATION`() {
        target.loseCreateAnswer = true
        assign()
        worker.runOnce()
        clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
        target.hideNextRead = true

        worker.runOnce()

        assertEquals(OrderState.RECONCILING, orders().single().state, "der Nachweis gilt, der nächste Lauf liest das Objekt")
        clock.advance(ProvisioningLimits.backoff(1, NO_JITTER))
        worker.runOnce()
        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(1, target.users.size)
    }

    /**
     * @spec SPEC-365 Nr. 2 e)
     */
    @Test
    fun `meldet das Ziel bereits erreicht und das Objekt trägt kein Kennzeichen des Paars, endet der Auftrag mit SCOPE_VIOLATION`() {
        target.users["fremd"] = FakeTarget.User("fremd", "ada@example.org", true, mutableSetOf(), marker = "fremdes-kennzeichen")
        target.hideNextRead = true
        assign()

        worker.runOnce()

        assertEquals(OrderStateMachine.SCOPE_VIOLATION, orders().single().lastReasonCode)
        assertEquals(0, target.writes)
    }

    /**
     * @spec SPEC-365 Nr. 3 der Nachweis der Anlage gilt je Paar, nicht je Auftrag
     */
    @Test
    fun `der Nachweis der Anlage bleibt je Paar, ein anderer wird nie ersetzt`() {
        val accounts = Accounts(objects, relations, records, clock, standCauses = objects.standCauses)
        val subject = UUID.randomUUID()
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            accounts.recordCreation(tx, tenant, "kc", subject, CreationProof("a"))
            accounts.recordCreation(tx, tenant, "kc", subject, CreationProof("a"))
            assertEquals(listOf(CreationProof("a")), accounts.creations(tx, tenant, "kc", subject))
        }

        assertThrows<IllegalStateException> {
            uow.execute(TransactionScope.Tenant(tenant)) { tx -> accounts.recordCreation(tx, tenant, "kc", subject, CreationProof("b")) }
        }

        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertEquals(listOf(CreationProof("a")), accounts.creations(tx, tenant, "kc", subject))
            assertTrue(accounts.creations(tx, tenant, "kc", UUID.randomUUID()).isEmpty(), "je Paar")
            assertNotNull(records.get(tx, tenant, ProvisioningRecords.CREATION_TABLE, ProvisioningRecords.pairKey("kc", subject), LockMode.NONE))
        }
    }
}
