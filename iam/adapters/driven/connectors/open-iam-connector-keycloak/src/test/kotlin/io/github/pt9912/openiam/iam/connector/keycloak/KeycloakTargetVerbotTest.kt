package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

/**
 * Verbote des Connectors, die kein Ziel zurücknimmt: ein Konto eines Programms entsteht nie (SPEC-220 Nr. 8 c), LH-FA-25
 * f)), die Standard-Rolle des Realms wird nie zugeordnet (SPEC-220 Nr. 6 a)), und eine Weiterleitung endet mit dem
 * Grund-Code der Spezifikation, ohne dass der Connector ihr folgt (SPEC-141 Nr. 5). Der Server steht in [TargetTestBase].
 */
class KeycloakTargetVerbotTest : TargetTestBase() {
    private val create = "POST /admin/realms/ziel/users"
    private val port get() = server.address.port

    private fun named(username: String) = TargetObject(
        UUID.randomUUID(),
        "user",
        TypedValue.Text(username),
        state = TargetObjectState.ACTIVE,
        assignments = listOf(TargetGrant("REALM_ROLE", "viewer")),
    )

    private fun search(username: String) =
        "GET /admin/realms/ziel/users?username=${username.replace("@", "%40")}&exact=true&first=0&max=100"

    private fun assertPermanent(reasonCode: String, failure: ConnectorFailure?) {
        assertEquals(ErrorClass.PERMANENT, failure!!.errorClass)
        assertEquals(reasonCode, failure.reasonCode)
    }

    @Test
    fun `ein Abgleichswert mit service-account- wird vor jedem Aufruf abgewiesen, in beliebiger Schreibweise`() {
        listOf("service-account-robot", "Service-Account-Robot", "SERVICE-ACCOUNT-x").forEach { username ->
            val session = Session()

            val result = connector.apply(command(named(username)), session)

            assertEquals(Outcome.FAILED, result.outcome)
            assertPermanent("MAPPING_VIOLATION", result.failure)
            assertTrue(calls.isEmpty(), "kein Aufruf an Keycloak für $username: $calls")
            assertEquals(0, tokens, "kein Token, damit kein Geheimnis aufgelöst")
            assertTrue(session.order.isEmpty() && session.creations.isEmpty(), "weder Kennzeichen noch schreibende Zusage")
        }
    }

    @Test
    fun `der Vorab-Abgleich liest ohne Treffer, danach endet apply ohne Anlage`() {
        answer(search("service-account-robot"), 200, "[]")

        val state = connector.readState(ref, named("service-account-robot"))
        val result = connector.apply(command(named("service-account-robot")), Session())

        assertTrue(state.matches.isEmpty() && state.failure == null)
        assertPermanent("MAPPING_VIOLATION", result.failure)
        assertEquals(listOf(search("service-account-robot")), calls)
    }

    @Test
    fun `ein Abgleichswert, der nicht mit service-account- beginnt, wird angelegt`() {
        listOf("service-accounts@example.org", "ada@service-account-x.org", "xservice-account-1", "service-account").forEach { username ->
            calls.clear()
            answer(create, 409)

            val result = connector.apply(command(named(username)), Session())

            assertEquals(Outcome.ALREADY_PRESENT, result.outcome, username)
            assertEquals(listOf(create), calls, username)
        }
    }

    private val standard = TargetGrant("REALM_ROLE", "default-roles-ziel")
    private val withStandard: TargetRef = ref.copy(mapping = ref.mapping.copy(positiveList = ref.mapping.positiveList + standard))

    private fun holdsNothing() {
        answer("GET /admin/realms/ziel/users/u-1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer("GET /admin/realms/ziel/users/u-1/role-mappings/realm", 200, "[]")
    }

    private fun assertNeverAssigned(target: TargetRef, role: String) {
        val wanted = obj(externalId = "u-1", roles = listOf(role))
        holdsNothing()
        holdsNothing()

        val read = connector.readState(target, wanted)
        val written = connector.apply(ProvisioningCommand("cmd", "corr", target, wanted), Session())

        assertPermanent("MAPPING_VIOLATION", read.failure)
        assertEquals(Outcome.ACCEPTED, written.outcome)
        assertTrue(calls.none { !it.startsWith("GET ") }, "kein schreibender Aufruf: $calls")
        assertTrue(calls.none { it.contains("available") }, "keine Rolle als zuweisbar gesucht: $calls")
    }

    @Test
    fun `die Standard-Rolle des Realms wird nie zugeordnet, auch wenn die Positivliste sie nennt`() {
        assertNeverAssigned(withStandard, "default-roles-ziel")
    }

    @Test
    fun `die Standard-Rolle des Realms wird nie zugeordnet, auch außerhalb der Positivliste und in anderer Schreibweise`() {
        assertNeverAssigned(ref, "Default-Roles-Ziel")
    }

    private fun readRedirect(status: Int, location: String): ConnectorFailure {
        calls.clear()
        redirect(users, status, location)
        val failure = connector.readState(ref, obj()).failure!!
        assertEquals(listOf(users), calls, "ein Aufruf, nie ein zweiter: $location")
        return failure
    }

    @Test
    fun `eine Weiterleitung auf einen anderen Server endet dauerhaft mit SCOPE_VIOLATION, ohne ihr zu folgen`() {
        listOf(301, 302, 303, 307, 308).forEach { status ->
            assertPermanent("SCOPE_VIOLATION", readRedirect(status, "https://other.invalid:$port/admin"))
        }
        assertPermanent("SCOPE_VIOLATION", readRedirect(302, "https://127.0.0.1:${port + 1}/admin"))
        assertPermanent("SCOPE_VIOLATION", readRedirect(302, "//other.invalid/admin"))
        assertPermanent("SCOPE_VIOLATION", readRedirect(302, "https://other.invalid/admin"))
    }

    @Test
    fun `eine Weiterleitung auf niedrigere Transportsicherheit endet dauerhaft mit TRANSPORT_NOT_SECURED`() {
        assertPermanent("TRANSPORT_NOT_SECURED", readRedirect(302, "http://127.0.0.1:$port/admin"))
        assertPermanent("TRANSPORT_NOT_SECURED", readRedirect(302, "http://127.0.0.1/admin"))
    }

    @Test
    fun `eine Weiterleitung am selben Server wird nicht verfolgt`() {
        assertEquals(ErrorClass.PERMANENT, readRedirect(302, "https://127.0.0.1:$port/admin/andere").errorClass)
        assertEquals(ErrorClass.PERMANENT, readRedirect(302, "/admin/andere").errorClass)
        assertEquals(ErrorClass.PERMANENT, readRedirect(302, "").errorClass)
    }

    @Test
    fun `eine Weiterleitung auf eine schreibende Anfrage ist dauerhaft abgewiesen, nicht von unbekanntem Ausgang`() {
        redirect(create, 307, "https://other.invalid/admin/realms/ziel/users")

        val result = connector.apply(command(obj()), Session())

        assertEquals(Outcome.FAILED, result.outcome)
        assertPermanent("SCOPE_VIOLATION", result.failure)
        assertEquals(listOf(create), calls)
    }

    @Test
    fun `eine Weiterleitung des Token-Endpunkts auf einen anderen Server sendet das Geheimnis nicht weiter`() {
        tokenRedirect = "https://other.invalid/realms/ziel/protocol/openid-connect/token"

        val failure = connector.readState(ref, obj()).failure

        assertPermanent("SCOPE_VIOLATION", failure)
        assertEquals(1, tokens, "ein Aufruf des Token-Endpunkts, nie ein zweiter")
        assertTrue(calls.isEmpty())
    }
}
