package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Der Eigentumsnachweis hängt an zwei Quellen: dem Nachweis der Anlage (SPEC-365 Nr. 3) und dem Objekt `account`, das die
 * Kennung für den nächsten Versuch liefert (SPEC-253 Nr. 10 c)). Ein `account` bei einem Paar ohne `everManaged` führt den
 * Auftrag auf kein fremdes Objekt (LH-FA-05 k)); bei einem verwalteten Paar befolgt der Auftrag dessen `external_id`
 * (Grenze, letzter Fall).
 */
class KontoEigentumTest : ProvisioningFixture() {
    private val foreign = FakeTarget.User("fremd", "grace@example.org", true, mutableSetOf())

    @Test
    fun `ein account ohne verwaltetes Paar führt den Auftrag nicht auf ein fremdes Objekt, der Auftrag legt sein eigenes an`() {
        target.users["fremd"] = foreign
        account("fremd")
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.VERIFIED, order.state, order.lastReasonCode)
        assertNotEquals("fremd", order.verification!!.externalId)
        assertEquals(emptySet<String>(), foreign.roles, "das fremde Objekt bleibt unberührt")
        assertEquals(2, target.users.size)
        assertEquals(setOf("viewer"), roles())
    }

    private fun accountsOf() = uow.execute(io.github.pt9912.openiam.blf.api.TransactionScope.Tenant(tenant)) { tx ->
        relations.byTarget(tx, tenant, "account_of", identity, 10)
    }

    @Test
    fun `ein vorhandenes account wird mit dem Auftrag verwaltet, die Umbenennung führt auf dasselbe Zielobjekt`() {
        target.users["fremd"] = foreign
        account("fremd")
        assign()

        worker.runOnce()

        assertEquals(TypedValue.Text(target.user("ada@example.org")!!.id), account()!!.properties["external_id"])
        assertTrue(pair().everManaged, "everManaged wird mit dem Konto wahr, auch bei vorhandenem account")
        assertEquals(1, accountsOf().size, "account_of fehlt nicht")
        val created = target.user("ada@example.org")!!.id

        objects.put(ObjectInstance("identity", identity, 2, mapOf("email" to TypedValue.Text("ada2@example.org"))))
        reportChange("corr-2")
        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().last().state)
        assertEquals(created, orders().last().verification!!.externalId, "dasselbe Zielobjekt")
        assertEquals(2, target.users.size, "das fremde und das eigene, kein zweites eigenes")
    }

    @Test
    fun `ein account ohne verwaltetes Paar vor einem fremden Objekt mit gleichem Abgleichsmerkmal endet mit SCOPE_VIOLATION ohne Schreiben`() {
        target.users["fremd"] = foreign.copy(username = "ada@example.org")
        account("fremd")
        assign()

        worker.runOnce()

        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.SCOPE_VIOLATION, order.lastReasonCode)
        assertEquals(0, target.writes)
        assertEquals(emptySet<String>(), target.users.getValue("fremd").roles)
    }

    @Test
    fun `ein account eines verwalteten Paars liefert die Kennung weiter`() {
        managed()
        assign()

        worker.runOnce()

        assertEquals("u-1", orders().single().verification!!.externalId)
        assertEquals(setOf("viewer"), target.users.getValue("u-1").roles)
        assertEquals(1, target.users.size)
    }

    @Test
    fun `Grenze bis MANAGED_TYPE_WRITE_REJECTED gebaut ist - ein geänderter external_id eines verwalteten Kontos wird befolgt`() {
        managed()
        target.users["fremd"] = foreign
        account("fremd")
        assign()

        worker.runOnce()

        assertEquals(setOf("viewer"), foreign.roles, "der Auftrag folgt dem account; das Paar ist verwaltet")
        assertTrue(target.users.getValue("u-1").roles.isEmpty())
    }
}
