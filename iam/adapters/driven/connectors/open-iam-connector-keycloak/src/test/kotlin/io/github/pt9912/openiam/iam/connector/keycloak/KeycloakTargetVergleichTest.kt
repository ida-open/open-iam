package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.iam.api.TargetGrant
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Gleichheit zweier Zuordnungen nach den Vergleichsregeln des Ziels. */
class KeycloakTargetVergleichTest : TargetTestBase() {
    private fun same(a: TargetGrant, b: TargetGrant) = connector.sameGrant(a, b)

    /**
     * SPEC-220 Nr. 6 verweist für den Vergleich der Zuordnungen auf SPEC-138 Nr. 7, und dieser überlässt die
     * Groß-/Kleinschreibung dem Standard der Familie. Für Keycloak nennt SPEC-220 sie beim Benutzernamen (Nr. 3), beim
     * Realm `master` (Nr. 1 a)) und bei der Standard-Rolle (Nr. 6 a)), nicht bei anderen Rollennamen. Der Fall hält das
     * Ist für Realm- und Client-Rollen fest.
     *
     * @spec SPEC-138 Nr. 7 Groß-/Kleinschreibung von Rollennamen, die SPEC-220 für Keycloak nicht nennt
     */
    @Test
    fun `Rollennamen gelten ohne Groß-Kleinschreibung, in beiden Arten`() {
        assertTrue(same(TargetGrant("REALM_ROLE", "Viewer"), TargetGrant("REALM_ROLE", "viewer")))
        assertTrue(same(TargetGrant("CLIENT_ROLE", "Viewer", "app"), TargetGrant("CLIENT_ROLE", "viewer", "app")))
    }

    /**
     * @spec SPEC-138 Nr. 7 Art und Client, ohne die Schreibweise des Clients
     * @spec SPEC-452 Nr. 2 e)
     */
    @Test
    fun `Art und Client unterscheiden gleichnamige Zuordnungen`() {
        assertFalse(same(TargetGrant("REALM_ROLE", "ops"), TargetGrant("CLIENT_ROLE", "ops", "app")))
        assertFalse(same(TargetGrant("CLIENT_ROLE", "ops", "app"), TargetGrant("CLIENT_ROLE", "ops", "other")))
        assertFalse(same(TargetGrant("CLIENT_ROLE", "ops", "app"), TargetGrant("CLIENT_ROLE", "ops", "App")))
    }

    /** @spec SPEC-452 Nr. 2 e) Gruppe nach Pfad, die Schreibweise legt die Festlegung nicht fest, der Fall hält das Ist fest */
    @Test
    fun `der Pfad einer Gruppe gilt genau`() {
        assertTrue(same(TargetGrant("GROUP", "/team/a"), TargetGrant("GROUP", "/team/a")))
        assertFalse(same(TargetGrant("GROUP", "/team/a"), TargetGrant("GROUP", "/Team/a")))
    }
}
