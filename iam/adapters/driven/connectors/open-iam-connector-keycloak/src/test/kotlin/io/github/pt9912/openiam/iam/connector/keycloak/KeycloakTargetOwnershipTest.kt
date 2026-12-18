package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Eigentumsnachweis der Anlage: Der Connector wählt das Kennzeichen, meldet es vor dem Senden und
 * schreibt es mit der Anlage als Benutzerattribut des Felds `ownershipMarker` der Abbildung; das Lesen meldet es zurück.
 */
class KeycloakTargetOwnershipTest : TargetTestBase() {
    private val create = "POST /admin/realms/ziel/users"

    private fun created() {
        answer(create, 201)
        answer("GET /admin/realms/ziel/users/u-neu", 200, """{"id":"u-neu","username":"ada@example.org","enabled":true}""")
        answer("GET /admin/realms/ziel/users/u-neu/role-mappings/realm", 200, "[]")
    }

    private fun noGrants() = answer("GET /admin/realms/ziel/users/u-1/role-mappings/realm", 200, "[]")

    private fun attributes(body: String) = (JsonReader.read(body) as Map<*, *>)["attributes"] as Map<*, *>

    /** @spec SPEC-365 Nr. 3 c) */
    @Test
    fun `die Anlage meldet ein Kennzeichen mit 128 Bit vor dem Senden und schreibt es als Benutzerattribut`() {
        created()
        val session = Session()

        connector.apply(command(obj(roles = emptyList())), session)

        val proof = session.creations.single()
        assertTrue(Regex("[0-9a-f]{32}").matches(proof.marker), proof.marker)
        assertEquals(listOf("recordCreation", "beforeWrite"), session.order.take(2), "der Nachweis steht fest, bevor der Aufruf geht")
        assertEquals(listOf(proof.marker), attributes(bodies.first())["openiam_owner"])
        assertEquals(setOf("username", "enabled", "attributes"), (JsonReader.read(bodies.first()) as Map<*, *>).keys)
        assertEquals(setOf("openiam_owner"), attributes(bodies.first()).keys, "kein weiteres Attribut der Abbildung")
    }

    /**
     * Zwei Anlagen wählen verschiedene Kennzeichen. Verschiedenheit zweier Werte ist für einen Zufallswert notwendig,
     * nicht hinreichend; die Länge von 128 Bit prüft der Fall davor.
     *
     * @spec SPEC-365 Nr. 3 c) zwei Anlagen, zwei verschiedene Kennzeichen
     */
    @Test
    fun `jede Anlage wählt ein anderes Kennzeichen`() {
        created()
        val first = Session().also { connector.apply(command(obj(roles = emptyList())), it) }
        created()
        val second = Session().also { connector.apply(command(obj(roles = emptyList())), it) }

        assertTrue(first.creations.single().marker != second.creations.single().marker)
    }

    /** @spec SPEC-450 Nr. 6 c) */
    @Test
    fun `mit gespeichertem Nachweis schreibt die Anlage dasselbe Kennzeichen und meldet keinen neuen`() {
        created()
        val session = Session()

        connector.apply(command(obj(roles = emptyList()).copy(creation = listOf(CreationProof("gespeichert")))), session)

        assertTrue(session.creations.isEmpty())
        assertEquals(listOf("gespeichert"), attributes(bodies.first())["openiam_owner"])
    }

    private fun marker(field: String?) =
        ref.copy(mapping = ref.mapping.copy(objects = ref.mapping.objects.map { it.copy(ownershipMarker = field) }))

    /** `apply` mit verlangter Anlage endet dauerhaft mit `MAPPING_VIOLATION`, ohne Aufruf, Token und Nachweis. */
    private fun assertNothingCreated(unmarked: TargetRef) {
        val session = Session()

        val result = connector.apply(command(obj()).copy(target = unmarked), session)

        assertEquals(Outcome.FAILED, result.outcome)
        assertEquals(ErrorClass.PERMANENT, result.failure!!.errorClass)
        assertEquals("MAPPING_VIOLATION", result.failure!!.reasonCode)
        assertTrue(session.order.isEmpty() && session.creations.isEmpty(), "weder recordCreation noch beforeWrite: ${session.order}")
        assertTrue(calls.isEmpty(), "kein Aufruf am Ziel: $calls")
        assertEquals(0, tokens)
    }

    /**
     * Grenze: Die Abweisung in `checkMapping` prüft der Fall nicht, der Port führt `checkMapping` nicht; Träger: slice-247.
     *
     * @spec SPEC-220 Nr. 1 b) ownershipMarker fehlt: apply mit verlangter Anlage dauerhaft MAPPING_VIOLATION, vor jedem Aufruf am Ziel und ohne recordCreation
     */
    @Test
    fun `ohne Feld für das Kennzeichen in der Abbildung legt der Connector nichts an`() {
        assertNothingCreated(marker(null))
    }

    /**
     * `ownershipMarker = NONE`: `apply` legt nichts an und schreibt kein Attribut `NONE`; ein gelesener Benutzer mit einem
     * Attribut `NONE` hat kein Kennzeichen.
     *
     * @spec SPEC-220 Nr. 1 b) ownershipMarker ist NONE: apply mit verlangter Anlage dauerhaft MAPPING_VIOLATION, vor jedem Aufruf am Ziel und ohne recordCreation; NONE ist nie der Name eines Attributs
     */
    @Test
    fun `mit NONE als Feld für das Kennzeichen legt der Connector nichts an und liest kein Attribut NONE`() {
        assertNothingCreated(marker("NONE"))

        noGrants()
        answer(
            "GET /admin/realms/ziel/users/u-1",
            200,
            """{"id":"u-1","username":"ada@example.org","enabled":true,"attributes":{"NONE":["abc"]}}""",
        )

        assertNull(connector.readState(marker("NONE"), obj(externalId = "u-1")).matches.single().marker)
    }

    /** @spec SPEC-365 Nr. 3 c) Lesen zeigt das Kennzeichen */
    @Test
    fun `das Lesen meldet das Kennzeichen des gefundenen Benutzers`() {
        answer(users, 200, """[{"id":"u-1","username":"ada@example.org"}]""")
        noGrants()
        answer(
            "GET /admin/realms/ziel/users/u-1",
            200,
            """{"id":"u-1","username":"ada@example.org","enabled":true,"attributes":{"openiam_owner":["abc"],"anderes":["x"]}}""",
        )

        val match = connector.readState(ref, obj()).matches.single()

        assertEquals("abc", match.marker)
    }

    /** @spec SPEC-365 Nr. 3 c) Lesen zeigt das Kennzeichen */
    @Test
    fun `ein Benutzer ohne das Attribut hat kein Kennzeichen, auch über die Kennung gelesen`() {
        answer("GET /admin/realms/ziel/users/u-1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        noGrants()
        assertNull(connector.readState(ref, obj(externalId = "u-1")).matches.single().marker)
        noGrants()
        answer(
            "GET /admin/realms/ziel/users/u-1",
            200,
            """{"id":"u-1","username":"ada@example.org","enabled":true,"attributes":{"openiam_owner":["xyz"]}}""",
        )
        assertEquals("xyz", connector.readState(ref, obj(externalId = "u-1")).matches.single().marker)
    }

    /** @spec SPEC-450 Nr. 6 schreibt die Differenz zur Zielvorgabe */
    @Test
    fun `die Zielvorgabe der Anlage trägt weiter den Sollzustand`() {
        created()

        connector.apply(command(obj(roles = emptyList()).copy(state = TargetObjectState.DISABLED)), Session())

        assertEquals(false, (JsonReader.read(bodies.first()) as Map<*, *>)["enabled"])
    }
}
