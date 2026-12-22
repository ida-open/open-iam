package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.MatchKeyResult
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.TargetGrant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Gleichheit zweier Zuordnungen nach den Vergleichsregeln des Ziels und das Auflösen einer Rolle nach ihrem Namen. */
class KeycloakTargetVergleichTest : TargetTestBase() {
    private fun same(a: TargetGrant, b: TargetGrant) = connector.sameGrant(a, b)

    private val u1 = "/admin/realms/ziel/users/u-1"

    /** Antworten für ein Lesen von Benutzer `u-1` mit den Realm-Rollen [roles]; Gruppen liefert der Server leer. */
    private fun holds(roles: String) {
        answer("GET $u1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer("GET $u1/role-mappings/realm", 200, roles)
    }

    private val mapping = ref.mapping.objects.single()

    /** `matchKey` am gebundenen Abgleichsmerkmal; die Hülle hält fest, dass kein Aufruf und keine Referenz anfiel. */
    private fun matchKey(value: TypedValue?, by: ObjectMapping = mapping): MatchKeyResult =
        connector.matchKey(ref, by, value).also { assertEquals(emptyList<String>(), calls.toList()) }

    /**
     * Benutzernamen gelten in NFC und Kleinschreibung ohne Sprache, die Vergleichskennung ist fest: Sie steht in
     * gespeicherten Ausnehmungen. Ohne Wert bleibt sie bekannt.
     *
     * @spec SPEC-450 Nr. 1 a) und b) · SPEC-220 Nr. 3
     */
    @Test
    fun `der Benutzername hat eine feste Vergleichsform ohne Aufruf am Ziel`() {
        val id = "10421257d2175ff14ab9fed18d5568009c01e9d26f76990e6fb02b993b6e3d4a"
        assertEquals(MatchKeyResult.Known(id, null), matchKey(null))
        mapOf("Ada@Example.org" to "ada@example.org", "E\u0301va" to "\u00e9va", "ISMAIL" to "ismail",
            " ada" to " ada").forEach { (given, form) ->
            assertEquals(MatchKeyResult.Known(id, TypedValue.Text(form)), matchKey(TypedValue.Text(given)))
        }
    }

    /** @spec SPEC-450 Nr. 1 c) ein anderes Merkmal, eine fremde Abbildung und ein unzulässiger Wert haben keine Form */
    @Test
    fun `ohne belegte Regel und mit unzulässigem Wert gibt es keine Vergleichsform`() {
        fun failure(code: String) = MatchKeyResult.Unavailable(ConnectorFailure(ErrorClass.PERMANENT, code))
        val email = mapping.copy(correlation = mapping.correlation.copy(target = "email"))
        val bound = ref.copy(mapping = ref.mapping.copy(objects = listOf(email)))

        assertEquals(failure("OPERATION_UNSUPPORTED"), connector.matchKey(bound, email, TypedValue.Text("ada")))
        assertEquals(failure("MAPPING_VIOLATION"), matchKey(TypedValue.Text("ada"), by = email))
        listOf(TypedValue.Text(""), TypedValue.Bool(true), TypedValue.Text("\uD800")).forEach { value ->
            assertEquals(failure("MAPPING_VIOLATION"), matchKey(value), "$value")
        }
        assertEquals(emptyList<String>(), calls.toList())
    }

    /**
     * Ein über seine Kennung gelesener Benutzer ohne lesbaren `username` ist ein Treffer mit nicht bestimmbarem
     * Abgleichswert, kein Fehler: Keycloak führt ihn jedem Benutzer.
     *
     * @spec SPEC-450 Nr. 1 matchValueUndetermined, fehlender zwingender Wert
     */
    @Test
    fun `ein Benutzer ohne lesbaren Namen hat einen nicht bestimmbaren Abgleichswert`() {
        mapOf("" to true, ""","username":"" """ to true, ""","username":7""" to true,
            ""","username":"ada@example.org"""" to false).forEach { (name, undetermined) ->
            answer("GET $u1", 200, """{"id":"u-1"$name,"enabled":true}""")
            answer("GET $u1/role-mappings/realm", 200, "[]")
            val state = connector.readState(ref, obj(externalId = "u-1"))
            assertEquals(null, state.failure, name)
            assertEquals(undetermined, state.matches.single().matchValueUndetermined, name)
            assertEquals(undetermined, state.matches.single().matchValue == null, name)
        }
    }

    /** @spec SPEC-220 Nr. 6 b) Rollennamen beider Arten gelten in sameGrant genau, mit Groß-/Kleinschreibung */
    @Test
    fun `Rollennamen gelten mit Groß-Kleinschreibung, in beiden Arten`() {
        assertFalse(same(TargetGrant("REALM_ROLE", "Viewer"), TargetGrant("REALM_ROLE", "viewer")))
        assertFalse(same(TargetGrant("CLIENT_ROLE", "Viewer", "app"), TargetGrant("CLIENT_ROLE", "viewer", "app")))
        assertTrue(same(TargetGrant("REALM_ROLE", "viewer"), TargetGrant("REALM_ROLE", "viewer")))
        assertTrue(same(TargetGrant("CLIENT_ROLE", "viewer", "app"), TargetGrant("CLIENT_ROLE", "viewer", "app")))
    }

    /**
     * @spec SPEC-138 Nr. 7 Art und Client
     * @spec SPEC-452 Nr. 2 e)
     * @spec SPEC-220 Nr. 6 b) die clientId als qualifier einer Client-Rolle gilt in sameGrant genau
     */
    @Test
    fun `Art und Client unterscheiden gleichnamige Zuordnungen`() {
        assertFalse(same(TargetGrant("REALM_ROLE", "ops"), TargetGrant("CLIENT_ROLE", "ops", "app")))
        assertFalse(same(TargetGrant("CLIENT_ROLE", "ops", "app"), TargetGrant("CLIENT_ROLE", "ops", "other")))
        assertFalse(same(TargetGrant("CLIENT_ROLE", "ops", "app"), TargetGrant("CLIENT_ROLE", "ops", "App")))
    }

    /**
     * @spec SPEC-452 Nr. 2 e) Gruppe nach Pfad
     * @spec SPEC-220 Nr. 6 b) der Pfad einer Gruppe gilt in sameGrant genau
     */
    @Test
    fun `der Pfad einer Gruppe gilt genau`() {
        assertTrue(same(TargetGrant("GROUP", "/team/a"), TargetGrant("GROUP", "/team/a")))
        assertFalse(same(TargetGrant("GROUP", "/team/a"), TargetGrant("GROUP", "/Team/a")))
    }

    /**
     * Die Positivliste nennt `viewer` und `editor`; der Benutzer trägt die Realm-Rolle `Viewer`. Verlangt ist `viewer`:
     * `Viewer` zählt nicht als gehalten, die Differenz ist allein die Zuordnung von `viewer`. Verlangt ist keine Rolle:
     * `Viewer` liegt außerhalb der Positivliste, keine Differenz, und `apply` sendet keinen Entzug.
     *
     * @spec SPEC-220 Nr. 6 b) eine Zuordnung, die sich von einer der Positivliste allein in der Schreibweise unterscheidet, liegt außerhalb der Positivliste, in den Differenzen und beim Entziehen
     */
    @Test
    fun `eine gehaltene Rolle Viewer ist nicht viewer der Positivliste, sie zählt nicht als gehalten und wird nicht entzogen`() {
        val foreign = """[{"id":"r-V","name":"Viewer"}]"""
        holds(foreign)
        val wanted = connector.readState(ref, obj(externalId = "u-1", roles = listOf("viewer"))).matches.single()

        assertEquals(listOf("Viewer"), wanted.assignments.map { it.name })
        assertEquals(listOf(DifferenceKind.ASSIGN to "viewer"), wanted.differences.map { it.kind to it.name })

        holds(foreign)
        assertTrue(connector.readState(ref, obj(externalId = "u-1", roles = emptyList())).matches.single().differences.isEmpty())

        holds(foreign)
        assertEquals(Outcome.ACCEPTED, connector.apply(command(obj(externalId = "u-1", roles = emptyList())), Session()).outcome)
        assertTrue(calls.none { !it.startsWith("GET ") }, "kein schreibender Aufruf: $calls")
    }

    /**
     * Das Ziel führt die zuweisbaren Realm-Rollen `Viewer` und `viewer`, in beiden Reihenfolgen der Antwort; verlangt ist
     * `viewer`. Der schreibende Aufruf ordnet genau `viewer` mit seiner Kennung zu. Führt das Ziel allein `Viewer`, endet
     * die Zuordnung mit `TARGET_DEFINITION_MISSING` ohne schreibenden Aufruf.
     *
     * @spec SPEC-220 Nr. 6 b) beim Auflösen einer Rolle aus den zuweisbaren Rollen gilt der Name genau
     * @spec SPEC-220 Nr. 2 Rolle aus den zuweisbaren Rollen auflösen; steht sie in keinem von beiden, TARGET_DEFINITION_MISSING
     */
    @Test
    fun `beim Zuordnen gilt der genaue Rollenname, Viewer ist nicht viewer`() {
        listOf(
            """[{"id":"r-V","name":"Viewer"},{"id":"r-v","name":"viewer"}]""",
            """[{"id":"r-v","name":"viewer"},{"id":"r-V","name":"Viewer"}]""",
        ).forEach { available ->
            bodies.clear()
            holds("[]")
            answer("GET $u1/role-mappings/realm/available", 200, available)
            answer("POST $u1/role-mappings/realm", 204)

            val result = connector.apply(command(obj(externalId = "u-1", roles = listOf("viewer"))), Session())

            assertEquals(Outcome.ACCEPTED, result.outcome, available)
            assertEquals("""[{"id":"r-v","name":"viewer"}]""", bodies.last(), available)
        }
        calls.clear()
        holds("[]")
        answer("GET $u1/role-mappings/realm/available", 200, """[{"id":"r-V","name":"Viewer"}]""")

        val missing = connector.apply(command(obj(externalId = "u-1", roles = listOf("viewer"))), Session())

        assertEquals("TARGET_DEFINITION_MISSING", missing.failure!!.reasonCode)
        assertTrue(calls.none { !it.startsWith("GET ") }, "kein schreibender Aufruf: $calls")
    }
}
