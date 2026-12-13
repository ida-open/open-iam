package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Die Standard-Rolle außerhalb der Positivliste: Das Ziel beantwortet sie wie der
 * Keycloak-Connector mit `MAPPING_VIOLATION` ([FakeTarget.violatingGrant]); der Auftrag endet nach den verlangten Entzügen
 * mit `PRIVILEGE_EXCEEDED`, und das Ziel sieht sie weder beim Lesen noch bei `apply`.
 */
class StandardRolleAusserhalbPositivlisteTest : ProvisioningFixture() {
    private val standard = TargetGrant("REALM_ROLE", "default-roles-ziel")

    private fun seen(): List<TargetObject> = target.read + target.applied

    private fun assertNeverSeen() {
        assertTrue(seen().none { standard in it.assignments.orEmpty() }, "das Ziel sah die Standard-Rolle: ${seen()}")
    }

    private fun assertEndedPrivilegeExceeded() {
        val order = orders().single()
        assertEquals(OrderState.QUARANTINED, order.state)
        assertEquals(OrderStateMachine.PRIVILEGE_EXCEEDED, order.lastReasonCode)
        assertEquals(OrderStateMachine.CONNECTOR_PERMANENT_FAILURE, order.lastErrorCode)
    }

    private fun order(roles: Set<String>, state: TargetObjectState? = null) {
        target.violatingGrant = standard
        managedGrants(true, roles, emptySet(), state, listOf(standard))
    }

    /**
     * @spec SPEC-137 Nr. 8
     * @spec SPEC-220 Nr. 6 a)
     */
    @Test
    fun `ohne Treffer endet der Auftrag mit PRIVILEGE_EXCEEDED, ohne dass das Ziel die Standard-Rolle sieht`() {
        order(emptySet())
        target.users.clear()

        worker.runOnce()

        assertEndedPrivilegeExceeded()
        assertTrue(target.read.isNotEmpty(), "das Ziel wurde gelesen")
        assertTrue(target.applied.isEmpty())
        assertEquals(0, target.writes)
        assertNeverSeen()
    }

    /**
     * @spec SPEC-137 Nr. 8
     * @spec SPEC-220 Nr. 6 a)
     */
    @Test
    fun `mit Treffer ohne ausstehenden Entzug endet der Auftrag ohne Aufruf von apply`() {
        order(setOf("default-roles-ziel"))

        worker.runOnce()

        assertEndedPrivilegeExceeded()
        assertTrue(target.applied.isEmpty())
        assertEquals(0, target.writes)
        assertNeverSeen()
    }

    /**
     * @spec SPEC-137 Nr. 8
     * @spec SPEC-220 Nr. 6 a)
     */
    @Test
    fun `mit Treffer und ausstehendem Entzug wird entzogen, apply sieht die Standard-Rolle nie`() {
        order(setOf("default-roles-ziel", "editor"))

        worker.runOnce()

        assertEndedPrivilegeExceeded()
        assertEquals(1, target.applied.size)
        assertEquals(setOf("default-roles-ziel"), roles(), "editor entzogen, die Standard-Rolle blieb unberührt")
        assertNeverSeen()
    }

    @Test
    fun `ohne Angabe zu Zuordnungen vergleicht der Auftrag sie nicht und entzieht nichts`() {
        target.violatingGrant = standard
        managedGrants(true, setOf("editor"), emptySet(), TargetObjectState.ACTIVE, null)

        worker.runOnce()

        assertEquals(OrderState.VERIFIED, orders().single().state)
        assertEquals(setOf("editor"), roles(), "ohne Angabe bleibt die Zuordnung")
        assertTrue(target.read.all { it.assignments == null }, "das Ziel erhielt keine Angabe zu Zuordnungen")
    }

    /**
     * @spec SPEC-137 Nr. 8
     * @spec SPEC-220 Nr. 6 a)
     */
    @Test
    fun `mit Treffer und verlangtem Deaktivieren wird deaktiviert, der Auftrag gilt nicht als erfolgreich`() {
        order(setOf("default-roles-ziel"), TargetObjectState.DISABLED)

        worker.runOnce()

        assertEndedPrivilegeExceeded()
        assertFalse(target.users.getValue("u-1").enabled)
        assertNeverSeen()
    }
}
