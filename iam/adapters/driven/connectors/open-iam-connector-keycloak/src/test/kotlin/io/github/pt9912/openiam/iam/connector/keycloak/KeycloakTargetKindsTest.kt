package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

/** Arten der Zuordnung nach SPEC-452 Nr. 3 und der Entzug nach einem Fehler (SPEC-137 Nr. 11 c)); der Server steht in [TargetTestBase]. */
class KeycloakTargetKindsTest : TargetTestBase() {
    // Arten der Zuordnung nach SPEC-452 Nr. 3: Client-Rolle (Rollenname; Client) und Gruppe (Pfad).

    private val viewerOfApp = TargetGrant("CLIENT_ROLE", "viewer", "app")
    private val viewerOfOther = TargetGrant("CLIENT_ROLE", "viewer", "other")
    private val teamA = TargetGrant("GROUP", "/team/a")
    private val teamB = TargetGrant("GROUP", "/team/b")
    private val realmViewer = TargetGrant("REALM_ROLE", "viewer")
    private val realmEditor = TargetGrant("REALM_ROLE", "editor")
    private val kinds = ref.copy(
        mapping = ref.mapping.copy(positiveList = listOf(realmViewer, realmEditor, viewerOfApp, viewerOfOther, teamA, teamB)),
    )
    private val u1 = "/admin/realms/ziel/users/u-1"
    private val clientsApp = "GET /admin/realms/ziel/clients?clientId=app&first=0&max=100"
    private val clientsOther = "GET /admin/realms/ziel/clients?clientId=other&first=0&max=100"

    /**
     * Antworten für ein Lesen von Benutzer `u-1`: Realm-Rollen, Rollen des Clients `app` (Kennung `c-1`) bzw. des Clients
     * `other` (`c-2`), Gruppen. Ohne [other] führt das Ziel den Client `other` nicht, ohne [app] nicht `app`.
     */
    private fun stage(
        realm: String = "[]",
        client: String = "[]",
        groups: String = "[]",
        enabled: Boolean = true,
        app: Boolean = true,
        other: Boolean = true,
        otherRoles: String = "[]",
    ) {
        answer("GET $u1", 200, """{"id":"u-1","username":"ada@example.org","enabled":$enabled}""")
        answer("GET $u1/role-mappings/realm", 200, realm)
        answer(clientsApp, 200, if (app) """[{"id":"c-1","clientId":"app"}]""" else "[]")
        if (app) answer("GET $u1/role-mappings/clients/c-1", 200, client)
        answer(clientsOther, 200, if (other) """[{"id":"c-2","clientId":"other"}]""" else "[]")
        if (other) answer("GET $u1/role-mappings/clients/c-2", 200, otherRoles)
        answer("GET $u1/groups", 200, groups)
    }

    private fun want(vararg grants: TargetGrant, state: TargetObjectState? = TargetObjectState.ACTIVE) =
        TargetObject(UUID.randomUUID(), "user", TypedValue.Text("ada@example.org"), externalId = "u-1", state = state, assignments = grants.toList())

    private fun kindsCommand(obj: TargetObject) = ProvisioningCommand("cmd", "corr", kinds, obj)

    private val appRole = """[{"id":"r-v","name":"viewer"}]"""
    private val teamARow = """[{"id":"g-1","path":"/team/a"}]"""

    @Test
    fun `Lesen führt Client-Rollen und Gruppen, verglichen wird die Art, nicht der Name`() {
        stage(client = appRole, groups = """[{"id":"g-1","path":"/team/a"},{"id":"g-9","path":"/fremd"}]""")

        val match = connector.readState(kinds, want(realmViewer, teamA)).matches.single()

        assertEquals(setOf(viewerOfApp, teamA, TargetGrant("GROUP", "/fremd")), match.assignments.toSet())
        assertEquals(
            listOf(DifferenceKind.REVOKE to "viewer", DifferenceKind.ASSIGN to "viewer"),
            match.differences.map { it.kind to it.name },
            "die Client-Rolle viewer wird entzogen, die Realm-Rolle viewer zugeordnet; die Gruppe außerhalb bleibt",
        )
    }

    @Test
    fun `Client-Rollen gleichen Namens zweier Clients sind verschieden`() {
        stage(client = appRole)

        val match = connector.readState(kinds, want(viewerOfOther)).matches.single()

        assertEquals(listOf(DifferenceKind.REVOKE to "viewer", DifferenceKind.ASSIGN to "viewer"), match.differences.map { it.kind to it.name })
    }

    @Test
    fun `eine Gruppe wird nach dem Pfad verglichen, entzogen oder zugeordnet`() {
        stage(groups = teamARow)
        assertEquals(listOf(DifferenceKind.REVOKE to "/team/a"), connector.readState(kinds, want()).matches.single().differences.map { it.kind to it.name })

        stage(groups = teamARow)
        assertEquals(
            listOf(DifferenceKind.REVOKE to "/team/a", DifferenceKind.ASSIGN to "/team/b"),
            connector.readState(kinds, want(teamB)).matches.single().differences.map { it.kind to it.name },
        )
        stage(groups = teamARow)
        assertTrue(connector.readState(kinds, want(teamA)).matches.single().differences.isEmpty())
    }

    @Test
    fun `der Gruppenpfad gilt genau, eine Gruppe, die sich nur in der Schreibweise unterscheidet, bleibt unberührt`() {
        stage(groups = """[{"id":"g-7","path":"/Team/A"}]""")
        val differences = connector.readState(kinds, want(teamA)).matches.single().differences

        assertEquals(listOf(DifferenceKind.ASSIGN to "/team/a"), differences.map { it.kind to it.name }, "/Team/A wird nicht entzogen")

        stage(groups = """[{"id":"g-7","path":"/Team/A"}]""")
        assertTrue(connector.readState(kinds, want()).matches.single().differences.isEmpty(), "ohne Vorgabe bleibt die fremde Schreibweise")
    }

    @Test
    fun `die Zuordnung einer Client-Rolle sucht den Client, löst die Rolle auf und ordnet sie zu`() {
        stage()
        answer("GET $u1/role-mappings/clients/c-1/available", 200, appRole)
        answer("POST $u1/role-mappings/clients/c-1", 204)

        val result = connector.apply(kindsCommand(want(viewerOfApp)), Session())

        assertEquals(Outcome.ACCEPTED, result.outcome)
        assertEquals(
            listOf(
                "GET $u1", "GET $u1/role-mappings/realm", clientsApp, "GET $u1/role-mappings/clients/c-1",
                clientsOther, "GET $u1/role-mappings/clients/c-2", "GET $u1/groups",
                "GET $u1/role-mappings/clients/c-1/available", "POST $u1/role-mappings/clients/c-1",
            ),
            calls,
        )
        assertEquals("""[{"id":"r-v","name":"viewer"}]""", bodies.last())
    }

    @Test
    fun `der Entzug einer Client-Rolle trifft den Client der Rolle, danach zeigt das Lesen sie nicht mehr`() {
        stage(client = appRole)
        answer("DELETE $u1/role-mappings/clients/c-1", 204)

        assertEquals(Outcome.ACCEPTED, connector.apply(kindsCommand(want()), Session()).outcome)

        assertEquals("""[{"id":"r-v","name":"viewer"}]""", bodies.last())
        assertEquals(1, calls.count { it.startsWith("DELETE") })
        stage()
        val after = connector.readState(kinds, want()).matches.single()
        assertTrue(after.differences.isEmpty())
        assertTrue(after.assignments.none { it.kind == "CLIENT_ROLE" })
    }

    @Test
    fun `der Entzug einer Gruppe ruft DELETE mit ihrer Kennung, die Zuordnung PUT, nachdem der Pfad aufgelöst ist`() {
        stage(groups = teamARow)
        answer("DELETE $u1/groups/g-1", 204)
        assertEquals(Outcome.ACCEPTED, connector.apply(kindsCommand(want()), Session()).outcome)
        assertTrue("DELETE $u1/groups/g-1" in calls, calls.toString())

        calls.clear()
        stage()
        answer("GET /admin/realms/ziel/group-by-path/team/b", 200, """{"id":"g-2","path":"/team/b"}""")
        answer("PUT $u1/groups/g-2", 204)
        assertEquals(Outcome.ACCEPTED, connector.apply(kindsCommand(want(teamB)), Session()).outcome)
        assertEquals(listOf("GET /admin/realms/ziel/group-by-path/team/b", "PUT $u1/groups/g-2"), calls.takeLast(2))
    }

    @Test
    fun `eine Gruppe oder Client-Rolle, die das Ziel nicht führt, wird nicht zugeordnet, TARGET_DEFINITION_MISSING`() {
        stage()
        val group = connector.apply(kindsCommand(want(teamB)), Session()).failure!!
        assertEquals("TARGET_DEFINITION_MISSING", group.reasonCode)
        assertTrue(calls.none { it.startsWith("PUT") || it.startsWith("POST") }, calls.toString())

        stage()
        answer("GET $u1/role-mappings/clients/c-1/available", 200, "[]")
        val role = connector.apply(kindsCommand(want(viewerOfApp)), Session()).failure!!
        assertEquals("TARGET_DEFINITION_MISSING", role.reasonCode)
        assertTrue(calls.none { it.startsWith("PUT") || it.startsWith("POST") }, calls.toString())
    }

    @Test
    fun `alle Entzüge gehen vor jeder Zuordnung, gleich in welcher Art`() {
        stage(realm = """[{"id":"r-e","name":"editor"}]""", client = appRole, groups = teamARow)
        answer("DELETE $u1/role-mappings/realm", 204)
        answer("DELETE $u1/role-mappings/clients/c-1", 204)
        answer("DELETE $u1/groups/g-1", 204)
        answer("GET $u1/role-mappings/realm/available", 200, """[{"id":"r-v","name":"viewer"}]""")
        answer("GET $u1/role-mappings/clients/c-2/available", 200, appRole)
        answer("POST $u1/role-mappings/realm", 204)
        answer("POST $u1/role-mappings/clients/c-2", 204)

        assertEquals(Outcome.ACCEPTED, connector.apply(kindsCommand(want(realmViewer, viewerOfOther)), Session()).outcome)

        val writes = calls.filter { it.startsWith("DELETE") || it.startsWith("POST") || it.startsWith("PUT") }
        assertEquals(
            listOf(
                "DELETE $u1/role-mappings/realm", "DELETE $u1/role-mappings/clients/c-1", "DELETE $u1/groups/g-1",
                "POST $u1/role-mappings/realm", "POST $u1/role-mappings/clients/c-2",
            ),
            writes,
        )
    }

    private val unknownKind = TargetGrant("MANAGED_POLICY", "p")
    private val withUnknown = kinds.copy(mapping = kinds.mapping.copy(positiveList = kinds.mapping.positiveList + unknownKind))

    @Test
    fun `eine Art, die das Ziel nicht kennt, endet nie verifiziert, ohne Entzug schon beim Lesen`() {
        stage()
        val read = connector.readState(withUnknown, want(realmViewer, unknownKind))
        assertEquals(ErrorClass.PERMANENT, read.failure!!.errorClass)
        assertEquals("MAPPING_VIOLATION", read.failure!!.reasonCode)
        assertTrue(read.matches.isEmpty())

        stage()
        val apply = connector.apply(ProvisioningCommand("cmd", "corr", withUnknown, want(realmViewer, unknownKind)), Session())
        assertEquals(Outcome.ACCEPTED, apply.outcome, "nichts zu entziehen: das Lesen danach sagt den Grund")
        assertTrue(calls.none { it.startsWith("POST") }, "auch das, was bekannt ist, wird nicht zugeordnet")
    }

    @Test
    fun `neben einer unbekannten Art geht der Entzug raus, das Lesen danach scheitert mit MAPPING_VIOLATION`() {
        stage(realm = """[{"id":"r-e","name":"editor"}]""")
        val read = connector.readState(withUnknown, want(realmViewer, unknownKind)).matches.single()
        assertEquals(listOf(DifferenceKind.REVOKE to "editor"), read.differences.map { it.kind to it.name })

        stage(realm = """[{"id":"r-e","name":"editor"}]""")
        answer("DELETE $u1/role-mappings/realm", 204)
        val apply = connector.apply(ProvisioningCommand("cmd", "corr", withUnknown, want(realmViewer, unknownKind)), Session())

        assertEquals(Outcome.ACCEPTED, apply.outcome)
        assertTrue("DELETE $u1/role-mappings/realm" in calls)
        assertTrue(calls.none { it.startsWith("POST") })

        stage()
        val after = connector.readState(withUnknown, want(realmViewer, unknownKind))
        assertEquals("MAPPING_VIOLATION", after.failure!!.reasonCode, "nie verifiziert")
    }

    @Test
    fun `eine Client-Rolle ohne Client und eine Gruppe ohne Pfad sind keine bekannte Art`() {
        val malformed = listOf(TargetGrant("CLIENT_ROLE", "viewer"), TargetGrant("GROUP", "team"), TargetGrant("GROUP", "/a", "q"), TargetGrant("REALM_ROLE", "viewer", "q"))
        malformed.forEach { grant ->
            stage()
            val target = kinds.copy(mapping = kinds.mapping.copy(positiveList = kinds.mapping.positiveList + grant))
            assertEquals("MAPPING_VIOLATION", connector.readState(target, want(grant)).failure!!.reasonCode, grant.toString())
        }
    }

    @Test
    fun `ein genannter Client, den das Ziel nicht führt, hält das Lesen an, TARGET_DEFINITION_MISSING`() {
        stage(app = false)

        val read = connector.readState(kinds, want(realmViewer))

        assertEquals("TARGET_DEFINITION_MISSING", read.failure!!.reasonCode)
        assertTrue(read.matches.isEmpty(), "kein Zustand gilt als gelesen")
    }

    @Test
    fun `fehlt ein Client, gehen die Entzüge ohne ihn raus, das Lesen danach scheitert mit TARGET_DEFINITION_MISSING`() {
        stage(realm = """[{"id":"r-e","name":"editor"}]""", app = false, enabled = true)
        val read = connector.readState(kinds, want(realmViewer, viewerOfApp, state = TargetObjectState.DISABLED)).matches.single()
        assertEquals(listOf(DifferenceKind.DEACTIVATE to "enabled", DifferenceKind.REVOKE to "editor"), read.differences.map { it.kind to it.name })

        stage(realm = """[{"id":"r-e","name":"editor"}]""", app = false, enabled = true)
        answer("PUT $u1", 204)
        answer("DELETE $u1/role-mappings/realm", 204)
        val apply = connector.apply(kindsCommand(want(realmViewer, viewerOfApp, state = TargetObjectState.DISABLED)), Session())

        assertEquals(Outcome.ACCEPTED, apply.outcome)
        assertEquals(listOf("PUT $u1", "DELETE $u1/role-mappings/realm"), calls.filter { it.startsWith("PUT") || it.startsWith("DELETE") })
        assertTrue(calls.none { it.startsWith("POST") })

        stage(app = false, enabled = false)
        val after = connector.readState(kinds, want(realmViewer, viewerOfApp, state = TargetObjectState.DISABLED))
        assertEquals("TARGET_DEFINITION_MISSING", after.failure!!.reasonCode, "nie verifiziert")
    }

    private fun disabling(put: Int, delete: Int = 204, session: Session = Session()): Pair<Outcome, String?> {
        stage(groups = teamARow)
        answer("PUT $u1", put)
        answer("DELETE $u1/groups/g-1", delete)
        val result = connector.apply(kindsCommand(want(state = TargetObjectState.DISABLED)), session)
        return result.outcome to (result.failure?.reasonCode ?: result.failure?.errorClass?.name)
    }

    @Test
    fun `ging das Deaktivieren mit unbekanntem Ausgang aus, geht der Entzug im selben Aufruf raus, ohne neues Recht`() {
        assertEquals(Outcome.FAILED to "OUTCOME_UNKNOWN", disabling(put = 500))

        assertEquals(1, calls.count { it == "DELETE $u1/groups/g-1" }, calls.toString())
        assertTrue(calls.none { it.startsWith("POST") || it.endsWith("/available") })
    }

    @Test
    fun `nach einem fehlgeschlagenen Deaktivieren geht der Entzug nur, wenn beforeWrite es zulässt`() {
        assertEquals(Outcome.STOPPED to null, disabling(put = 500, session = Session(stopAt = 1)))

        assertTrue(calls.none { it.startsWith("DELETE") }, calls.toString())
    }

    @Test
    fun `eine Abweisung zuerst und ein Entzug mit unbekanntem Ausgang danach ergeben den Fehler, der wiederholt`() {
        assertEquals(Outcome.FAILED to "OUTCOME_UNKNOWN", disabling(put = 403, delete = 500))
    }

    @Test
    fun `bei 429 gehen die übrigen Entzüge dennoch raus, der Auftrag bleibt offen`() {
        assertEquals(Outcome.FAILED to "RETRYABLE", disabling(put = 429))

        assertEquals(1, calls.count { it == "DELETE $u1/groups/g-1" }, calls.toString())
        assertTrue(calls.none { it.startsWith("POST") || it.endsWith("/available") })
    }

    @Test
    fun `eine Abweisung des Deaktivierens gilt nicht, wenn danach das Lesen vorübergehend scheitert, die Wiederholung entzieht`() {
        answer("GET $u1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer("PUT $u1", 403)
        answer("GET $u1/role-mappings/realm", 503)

        val first = connector.apply(kindsCommand(want(state = TargetObjectState.DISABLED)), Session()).failure!!

        assertEquals(ErrorClass.RETRYABLE, first.errorClass, "kein dauerhaftes Ende vor dem Entzug")
        assertTrue(calls.none { it.startsWith("DELETE") })

        assertEquals(Outcome.FAILED to "INSUFFICIENT_RIGHTS", disabling(put = 403))
        assertEquals(1, calls.count { it == "DELETE $u1/groups/g-1" }, "die Wiederholung sendet den Entzug")
    }

    @Test
    fun `scheitert ein Entzug, gehen die nach ihm sortierten dennoch raus, das Ergebnis ist die erste Abweisung`() {
        stage(realm = """[{"id":"r-e","name":"editor"}]""", client = appRole, groups = teamARow)
        answer("DELETE $u1/role-mappings/realm", 403)
        answer("DELETE $u1/role-mappings/clients/c-1", 204)
        answer("DELETE $u1/groups/g-1", 204)

        val result = connector.apply(kindsCommand(want()), Session())

        assertEquals(Outcome.FAILED to "INSUFFICIENT_RIGHTS", result.outcome to result.failure!!.reasonCode)
        assertEquals(
            listOf("DELETE $u1/role-mappings/realm", "DELETE $u1/role-mappings/clients/c-1", "DELETE $u1/groups/g-1"),
            calls.filter { it.startsWith("DELETE") },
        )
    }

    @Test
    fun `eine Realm-Rolle und eine Gruppe mit demselben Namen sind verschieden`() {
        val slashRole = TargetGrant("REALM_ROLE", "/team/a")
        val target = kinds.copy(mapping = kinds.mapping.copy(positiveList = kinds.mapping.positiveList + slashRole))
        stage(realm = """[{"id":"r-s","name":"/team/a"}]""")

        val match = connector.readState(target, want(teamA)).matches.single()

        assertEquals(
            listOf(DifferenceKind.REVOKE to "/team/a", DifferenceKind.ASSIGN to "/team/a"),
            match.differences.map { it.kind to it.name },
        )
    }

    @Test
    fun `ist das Konto schon deaktiviert und die Gruppe entzogen, folgt kein Schreiben`() {
        stage(groups = "[]", enabled = false)
        val session = Session()

        val result = connector.apply(kindsCommand(want(state = TargetObjectState.DISABLED)), session)

        assertEquals(Outcome.ACCEPTED, result.outcome)
        assertEquals(0, session.writes)
        assertTrue(calls.none { it.startsWith("PUT") || it.startsWith("DELETE") }, calls.toString())
    }
}
