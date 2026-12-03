package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.iam.api.TargetGrant
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Gleichheit zweier Zuordnungen nach den Vergleichsregeln des Ziels (SPEC-138 Nr. 7, SPEC-452 Nr. 2 e)). */
class KeycloakTargetVergleichTest : TargetTestBase() {
    private fun same(a: TargetGrant, b: TargetGrant) = connector.sameGrant(a, b)

    @Test
    fun `Rollennamen gelten ohne Groß-Kleinschreibung, in beiden Arten`() {
        assertTrue(same(TargetGrant("REALM_ROLE", "Viewer"), TargetGrant("REALM_ROLE", "viewer")))
        assertTrue(same(TargetGrant("CLIENT_ROLE", "Viewer", "app"), TargetGrant("CLIENT_ROLE", "viewer", "app")))
    }

    @Test
    fun `Art und Client unterscheiden gleichnamige Zuordnungen`() {
        assertFalse(same(TargetGrant("REALM_ROLE", "ops"), TargetGrant("CLIENT_ROLE", "ops", "app")))
        assertFalse(same(TargetGrant("CLIENT_ROLE", "ops", "app"), TargetGrant("CLIENT_ROLE", "ops", "other")))
        assertFalse(same(TargetGrant("CLIENT_ROLE", "ops", "app"), TargetGrant("CLIENT_ROLE", "ops", "App")))
    }

    @Test
    fun `der Pfad einer Gruppe gilt genau`() {
        assertTrue(same(TargetGrant("GROUP", "/team/a"), TargetGrant("GROUP", "/team/a")))
        assertFalse(same(TargetGrant("GROUP", "/team/a"), TargetGrant("GROUP", "/Team/a")))
    }
}
