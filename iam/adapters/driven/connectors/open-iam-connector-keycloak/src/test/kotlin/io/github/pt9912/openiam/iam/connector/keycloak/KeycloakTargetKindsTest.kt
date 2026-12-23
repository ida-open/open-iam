package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.RejectedRevocation
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration
import java.util.UUID

/** Arten der Zuordnung und der Entzug nach einem Fehler; der Server steht in [TargetTestBase]. */
class KeycloakTargetKindsTest : TargetTestBase() {
    // Arten der Zuordnung: Client-Rolle (Rollenname; Client) und Gruppe (Pfad).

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

    /**
     * @spec SPEC-452 Nr. 3 Art und Name der Zuordnung
     * @spec SPEC-138 Nr. 7 gleichnamige Zuordnungen verschiedener Art
     */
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

    /**
     * @spec SPEC-452 Nr. 3 Client als qualifier
     * @spec SPEC-138 Nr. 7 verschiedene Clients
     */
    @Test
    fun `Client-Rollen gleichen Namens zweier Clients sind verschieden`() {
        stage(client = appRole)

        val match = connector.readState(kinds, want(viewerOfOther)).matches.single()

        assertEquals(listOf(DifferenceKind.REVOKE to "viewer", DifferenceKind.ASSIGN to "viewer"), match.differences.map { it.kind to it.name })
    }

    /**
     * @spec SPEC-452 Nr. 3 Gruppe nach Pfad
     * @spec SPEC-452 Nr. 2 e) Gleichheit nach dem Pfad
     */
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

    /**
     * @spec SPEC-452 Nr. 3 Gruppe nach Pfad
     * @spec SPEC-452 Nr. 2 e) Gleichheit nach dem Pfad
     * @spec SPEC-220 Nr. 6 b) der Pfad einer Gruppe gilt genau; eine Gruppe, die sich allein in der Schreibweise unterscheidet, liegt außerhalb der Positivliste, in den Differenzen ohne Entzug
     */
    @Test
    fun `der Gruppenpfad gilt genau, eine Gruppe, die sich nur in der Schreibweise unterscheidet, bleibt unberührt`() {
        stage(groups = """[{"id":"g-7","path":"/Team/A"}]""")
        val differences = connector.readState(kinds, want(teamA)).matches.single().differences

        assertEquals(listOf(DifferenceKind.ASSIGN to "/team/a"), differences.map { it.kind to it.name }, "/Team/A wird nicht entzogen")

        stage(groups = """[{"id":"g-7","path":"/Team/A"}]""")
        assertTrue(connector.readState(kinds, want()).matches.single().differences.isEmpty(), "ohne Vorgabe bleibt die fremde Schreibweise")
    }

    /**
     * Die Suche nach dem Client `app` liefert allein einen Client `App`. Der Connector nimmt ihn nicht als `app`: Er liest
     * keine Rolle von `App`, und das Lesen ohne möglichen Entzug scheitert dauerhaft mit `TARGET_DEFINITION_MISSING`.
     *
     * @spec SPEC-220 Nr. 6 b) die clientId als qualifier einer Client-Rolle gilt beim Auflösen des Clients genau
     * @spec SPEC-220 Nr. 10 b) einen genannten Client, den er nicht findet, wertet er nicht aus; das Lesen scheitert mit TARGET_DEFINITION_MISSING
     */
    @Test
    fun `ein Client, dessen clientId sich allein in der Schreibweise unterscheidet, ist nicht der genannte`() {
        stage(app = false)
        answers.remove(clientsApp)
        answer(clientsApp, 200, """[{"id":"c-1","clientId":"App"}]""")
        answer("GET $u1/role-mappings/clients/c-1", 200, appRole)

        val state = connector.readState(kinds, want())

        assertEquals(ErrorClass.PERMANENT, state.failure!!.errorClass)
        assertEquals("TARGET_DEFINITION_MISSING", state.failure!!.reasonCode)
        assertTrue(state.matches.isEmpty())
        assertTrue(calls.none { it.contains("/clients/c-1") }, "keine Rolle des Clients App gelesen: $calls")
    }

    /**
     * Verlangt ist die Gruppe `/team/a`; das Ziel unterscheidet die Schreibweise nicht und liefert auf `group-by-path`
     * die Gruppe `/Team/A`. Der Connector nimmt sie nicht als `/team/a`: `apply` endet dauerhaft mit
     * `TARGET_DEFINITION_MISSING`, und keine Gruppe wird zugeordnet.
     *
     * @spec SPEC-220 Nr. 6 b) der Pfad einer Gruppe gilt beim Auflösen genau; eine in anderer Schreibweise verlangte Zuordnung endet mit TARGET_DEFINITION_MISSING
     */
    @Test
    fun `liefert das Ziel zum Pfad eine Gruppe in anderer Schreibweise, wird sie nicht zugeordnet`() {
        stage()
        answer("GET /admin/realms/ziel/group-by-path/team/a", 200, """{"id":"g-7","path":"/Team/A"}""")
        answer("PUT $u1/groups/g-7", 204)

        val failure = connector.apply(kindsCommand(want(teamA)), Session()).failure!!

        assertEquals(ErrorClass.PERMANENT, failure.errorClass)
        assertEquals("TARGET_DEFINITION_MISSING", failure.reasonCode)
        assertTrue(calls.none { it.startsWith("PUT") || it.startsWith("POST") }, "keine Zuordnung: $calls")
    }

    /**
     * @spec SPEC-220 Nr. 2 Client suchen, Rolle auflösen, Zuordnung hinzufügen
     * @spec SPEC-452 Nr. 3 Client-Rolle
     */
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

    /**
     * @spec SPEC-220 Nr. 2 Rollen-Zuordnung entfernen
     * @spec SPEC-452 Nr. 3 Client-Rolle
     */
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

    /** @spec SPEC-220 Nr. 2 Gruppenzugehörigkeit entfernen und hinzufügen */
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

    /**
     * @spec SPEC-135 404 auf Rolle oder Gruppe der Abbildung
     * @spec SPEC-220 Nr. 2 Rolle in keinem von beiden
     * @spec LH-FA-25 Negative nicht vorhandene Rolle oder Gruppe
     */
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

    /**
     * @spec SPEC-450 Nr. 6 f)
     * @spec SPEC-137 Nr. 11 b)
     */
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

    /**
     * @spec SPEC-135 Zuordnung ohne bekannte Art
     * @spec SPEC-220 Nr. 5 b)
     */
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

    /** @spec SPEC-220 Nr. 5 b) */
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

    /** @spec SPEC-135 Art oder Form außerhalb von SPEC-452 Nr. 3 */
    @Test
    fun `eine Client-Rolle ohne Client und eine Gruppe ohne Pfad sind keine bekannte Art`() {
        val malformed = listOf(TargetGrant("CLIENT_ROLE", "viewer"), TargetGrant("GROUP", "team"), TargetGrant("GROUP", "/a", "q"), TargetGrant("REALM_ROLE", "viewer", "q"))
        malformed.forEach { grant ->
            stage()
            val target = kinds.copy(mapping = kinds.mapping.copy(positiveList = kinds.mapping.positiveList + grant))
            assertEquals("MAPPING_VIOLATION", connector.readState(target, want(grant)).failure!!.reasonCode, grant.toString())
        }
    }

    /** @spec SPEC-220 Nr. 10 b) */
    @Test
    fun `ein genannter Client, den das Ziel nicht führt, hält das Lesen an, TARGET_DEFINITION_MISSING`() {
        stage(app = false)

        val read = connector.readState(kinds, want(realmViewer))

        assertEquals("TARGET_DEFINITION_MISSING", read.failure!!.reasonCode)
        assertTrue(read.matches.isEmpty(), "kein Zustand gilt als gelesen")
    }

    /**
     * @spec SPEC-220 Nr. 10 b)
     * @spec SPEC-220 Nr. 5 b)
     */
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

    /**
     * @spec SPEC-137 Nr. 11 c) (2)
     * @spec SPEC-220 Nr. 5 c)
     */
    @Test
    fun `ging das Deaktivieren mit unbekanntem Ausgang aus, geht der Entzug im selben Aufruf raus, ohne neues Recht`() {
        assertEquals(Outcome.FAILED to "OUTCOME_UNKNOWN", disabling(put = 500))

        assertEquals(1, calls.count { it == "DELETE $u1/groups/g-1" }, calls.toString())
        assertTrue(calls.none { it.startsWith("POST") || it.endsWith("/available") })
    }

    /** @spec SPEC-137 Nr. 11 c) (2) über beforeWrite */
    @Test
    fun `nach einem fehlgeschlagenen Deaktivieren geht der Entzug nur, wenn beforeWrite es zulässt`() {
        assertEquals(Outcome.STOPPED to "OUTCOME_UNKNOWN", disabling(put = 500, session = Session(stopAt = 1)))

        assertTrue(calls.none { it.startsWith("DELETE") }, calls.toString())
    }

    /** @spec SPEC-137 Nr. 11 c) (3) */
    @Test
    fun `eine Abweisung zuerst und ein Entzug mit unbekanntem Ausgang danach ergeben den Fehler, der wiederholt`() {
        assertEquals(Outcome.FAILED to "OUTCOME_UNKNOWN", disabling(put = 403, delete = 500))
    }

    /**
     * @spec SPEC-220 Nr. 5 c)
     * @spec SPEC-137 Nr. 11 c) (2)
     */
    @Test
    fun `bei 429 gehen die übrigen Entzüge dennoch raus, der Auftrag bleibt offen`() {
        assertEquals(Outcome.FAILED to "RETRYABLE", disabling(put = 429))

        assertEquals(1, calls.count { it == "DELETE $u1/groups/g-1" }, calls.toString())
        assertTrue(calls.none { it.startsWith("POST") || it.endsWith("/available") })
    }

    /** @spec SPEC-137 Nr. 11 c) (3) */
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

    /**
     * @spec SPEC-220 Nr. 5 a)
     * @spec SPEC-137 Nr. 11 c) (3)
     */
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

    /** @spec SPEC-138 Nr. 7 gleichnamige Zuordnungen verschiedener Art */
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

    /** @spec SPEC-450 Nr. 6 schreibt allein die Differenz */
    @Test
    fun `ist das Konto schon deaktiviert und die Gruppe entzogen, folgt kein Schreiben`() {
        stage(groups = "[]", enabled = false)
        val session = Session()

        val result = connector.apply(kindsCommand(want(state = TargetObjectState.DISABLED)), session)

        assertEquals(Outcome.ACCEPTED, result.outcome)
        assertEquals(0, session.writes)
        assertTrue(calls.none { it.startsWith("PUT") || it.startsWith("DELETE") }, calls.toString())
    }

    private val editorRow = """[{"id":"r-e","name":"editor"}]"""
    private val deactivate = "PUT $u1"
    private val revokeRealm = "DELETE $u1/role-mappings/realm"
    private val revokeGroup = "DELETE $u1/groups/g-1"
    private val definition = "GET $u1/role-mappings/realm/available"
    private val assignRealm = "POST $u1/role-mappings/realm"
    private val withTimeout = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") }, anchors(LOCAL), TargetTimeouts(request = Duration.ofMillis(500)))

    /** Konto mit der Realm-Rolle `editor` und der Gruppe `/team/a`; [enabled] sagt, ob es aktiv ist. */
    private fun holding(enabled: Boolean = true) = stage(realm = editorRow, groups = teamARow, enabled = enabled)

    private fun viewerDefined() = answer(definition, 200, """[{"id":"r-v","name":"viewer"}]""")

    private fun writes() = calls.filter { it.startsWith("PUT") || it.startsWith("DELETE") || it.startsWith("POST") }

    /**
     * `apply` mit dem Deaktivieren, zwei weiteren Entzügen (Realm-Rolle `editor`, Gruppe `/team/a`) und der neuen Zuordnung
     * der Realm-Rolle `viewer` (TGT-CT-14).
     */
    private fun disablingAll(target: KeycloakTarget = connector, session: Session = Session()) =
        target.apply(kindsCommand(want(realmViewer, state = TargetObjectState.DISABLED)), session)

    /** Der Aufruf, der die Antworten der Wiederholung stellt: das Ziel zeigt [enabled], [realm] und [groups]. */
    private fun again(enabled: Boolean, realm: String = "[]", groups: String = "[]") {
        calls.clear()
        stage(realm = realm, groups = groups, enabled = enabled)
    }

    /**
     * TGT-CT-14, erster Fall: Das Deaktivieren geht vorübergehend aus (429, ohne Zielwirkung). Beide Entzüge gehen dennoch
     * raus, keine neue Zuordnung; die Wiederholung sendet das Deaktivieren und, weil nun alle Entzüge stehen, die Zuordnung,
     * keinen Entzug ein zweites Mal.
     *
     * @spec TGT-CT-14 erster Fall
     */
    @Test
    fun `TGT-CT-14 geht das Deaktivieren vorübergehend aus, gehen beide Entzüge raus, die Wiederholung sendet keinen zweimal`() {
        holding()
        answer(deactivate, 429)
        answer(revokeRealm, 204)
        answer(revokeGroup, 204)

        val first = disablingAll()

        assertEquals(Outcome.FAILED, first.outcome)
        assertEquals(ErrorClass.RETRYABLE, first.failure!!.errorClass)
        assertEquals(listOf(deactivate, revokeRealm, revokeGroup), writes(), "keine neue Zuordnung")

        again(enabled = true)
        viewerDefined()
        answer(deactivate, 204)
        answer(assignRealm, 204)

        assertEquals(Outcome.ACCEPTED, disablingAll().outcome)
        assertEquals(listOf(deactivate, assignRealm), writes(), "allein, was noch fehlt")
    }

    /**
     * TGT-CT-14, zweiter Fall: Das Deaktivieren geht mit unbekanntem Ausgang und Zielwirkung aus (Antwort verloren, die
     * Zeitgrenze läuft ab). Beide Entzüge gehen raus; die Wiederholung liest zuerst, sendet das Deaktivieren nicht noch
     * einmal und keinen der Entzüge.
     *
     * @spec TGT-CT-14 zweiter Fall
     */
    @Test
    fun `TGT-CT-14 ging das Deaktivieren mit Wirkung in die Zeitgrenze, gehen beide Entzüge raus, die Wiederholung sendet es nicht noch einmal`() {
        holding()
        hang(deactivate)
        answer(revokeRealm, 204)
        answer(revokeGroup, 204)

        val first = disablingAll(withTimeout)

        assertEquals(Outcome.FAILED, first.outcome)
        assertEquals(ErrorClass.OUTCOME_UNKNOWN, first.failure!!.errorClass)
        assertEquals(listOf(deactivate, revokeRealm, revokeGroup), writes(), "keine neue Zuordnung")

        again(enabled = false)
        viewerDefined()
        answer(assignRealm, 204)

        assertEquals(Outcome.ACCEPTED, disablingAll().outcome)
        assertEquals(listOf(assignRealm), writes(), "weder Deaktivieren noch ein Entzug ein zweites Mal")
    }

    private fun transientAndRejected(realm: Int, group: Int, again: Pair<Int, Int>, retried: String) {
        holding()
        answer(deactivate, 204)
        answer(revokeRealm, realm)
        answer(revokeGroup, group)

        val first = disablingAll()

        assertEquals(Outcome.FAILED, first.outcome)
        assertEquals(ErrorClass.RETRYABLE, first.failure!!.errorClass, "der Fehler, der nicht dauerhaft war, vor der Abweisung")
        assertEquals(listOf(deactivate, revokeRealm, revokeGroup), writes(), "beide Entzüge gesendet, keine neue Zuordnung")

        again(enabled = false, realm = editorRow, groups = teamARow)
        answer(revokeRealm, again.first)
        answer(revokeGroup, again.second)

        val second = disablingAll()

        assertEquals(retried, second.failure!!.reasonCode, "ohne vorübergehenden Fehler die Abweisung")
        assertEquals(listOf(revokeRealm, revokeGroup), writes(), "kein Deaktivieren, keine neue Zuordnung")
    }

    /**
     * TGT-CT-14, dritter Fall, erste Reihenfolge: Der Entzug der Rolle geht vorübergehend aus, der der Gruppe wird abgewiesen.
     *
     * @spec TGT-CT-14 dritter Fall, erste Reihenfolge
     */
    @Test
    fun `TGT-CT-14 geht erst ein Entzug vorübergehend aus und wird danach einer abgewiesen, ist das Ergebnis der vorübergehende Fehler`() {
        transientAndRejected(realm = 429, group = 403, again = 204 to 403, retried = "INSUFFICIENT_RIGHTS")
    }

    /**
     * TGT-CT-14, dritter Fall, zweite Reihenfolge: Der Entzug der Rolle wird abgewiesen, der der Gruppe geht vorübergehend aus.
     *
     * @spec TGT-CT-14 dritter Fall, zweite Reihenfolge
     */
    @Test
    fun `TGT-CT-14 wird erst ein Entzug abgewiesen und geht danach einer vorübergehend aus, ist das Ergebnis der vorübergehende Fehler`() {
        transientAndRejected(realm = 403, group = 429, again = 403 to 204, retried = "INSUFFICIENT_RIGHTS")
    }

    /**
     * TGT-CT-14, dritter Fall, ohne vorübergehenden Fehler: Das Ergebnis ist die erste Abweisung, in beiden Reihenfolgen.
     *
     * @spec TGT-CT-14 dritter Fall, ohne vorübergehenden Fehler
     */
    @Test
    fun `TGT-CT-14 ohne vorübergehenden Fehler ist das Ergebnis die erste Abweisung`() {
        holding()
        answer(deactivate, 204)
        answer(revokeRealm, 403)
        answer(revokeGroup, 400)
        assertEquals("INSUFFICIENT_RIGHTS", disablingAll().failure!!.reasonCode)
        assertEquals(listOf(deactivate, revokeRealm, revokeGroup), writes())

        again(enabled = false, realm = editorRow, groups = teamARow)
        answer(revokeRealm, 400)
        answer(revokeGroup, 403)
        assertEquals("OPERATION_REJECTED", disablingAll().failure!!.reasonCode)
        assertEquals(listOf(revokeRealm, revokeGroup), writes())
    }

    /**
     * TGT-CT-14, vierter Fall: Nach dem Fehler liefert `beforeWrite` `STOP`; kein schreibender Aufruf folgt, `apply` endet
     * mit `STOPPED`. Die Wiederholung sendet, was fehlt: die Entzüge und die Zuordnung, das wirksame Deaktivieren nicht.
     *
     * @spec TGT-CT-14 vierter Fall
     */
    @Test
    fun `TGT-CT-14 liefert beforeWrite nach dem Fehler STOP, folgt kein schreibender Aufruf, die Wiederholung sendet den Rest`() {
        holding()
        answer(deactivate, 500)

        val stopped = disablingAll(session = Session(stopAt = 1))

        assertEquals(Outcome.STOPPED, stopped.outcome)
        assertEquals(ErrorClass.OUTCOME_UNKNOWN, stopped.failure?.errorClass, "der Ausgang des Deaktivierens")
        assertEquals(listOf(deactivate), writes(), "nach STOP kein weiterer schreibender Aufruf")

        again(enabled = false, realm = editorRow, groups = teamARow)
        viewerDefined()
        answer(revokeRealm, 204)
        answer(revokeGroup, 204)
        answer(assignRealm, 204)

        assertEquals(Outcome.ACCEPTED, disablingAll().outcome)
        assertEquals(listOf(revokeRealm, revokeGroup, assignRealm), writes())
    }

    /**
     * TGT-CT-14, fünfter Fall: Das Deaktivieren ist abgewiesen, danach scheitert das Lesen der Zuordnungen vorübergehend.
     * Das Ergebnis ist der vorübergehende Fehler, kein Entzug ist gesendet; die Wiederholung sendet beide Entzüge und endet
     * mit der Abweisung des Deaktivierens.
     *
     * @spec TGT-CT-14 fünfter Fall
     */
    @Test
    fun `TGT-CT-14 scheitert das Lesen nach dem abgewiesenen Deaktivieren vorübergehend, ist das der Fehler, die Wiederholung sendet die Entzüge`() {
        answer("GET $u1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer(deactivate, 403)
        answer("GET $u1/role-mappings/realm", 503)

        val first = disablingAll()

        assertEquals(ErrorClass.RETRYABLE, first.failure!!.errorClass)
        assertEquals(listOf(deactivate), writes(), "kein Entzug, keine neue Zuordnung")

        again(enabled = true, realm = editorRow, groups = teamARow)
        answer(deactivate, 403)
        answer(revokeRealm, 204)
        answer(revokeGroup, 204)

        val second = disablingAll()

        assertEquals("INSUFFICIENT_RIGHTS", second.failure!!.reasonCode)
        assertEquals(listOf(deactivate, revokeRealm, revokeGroup), writes(), "kein Entzug fehlt nach der Wiederholung, keine neue Zuordnung")
    }

    /** Beide Entzüge (Realm-Rolle `editor`, Gruppe `/team/a`) stehen vor jedem Aufruf der Zuordnung. */
    private fun assertRevocationsBeforeAssignment() {
        val firstAssignment = calls.indexOfFirst { it == definition || it == assignRealm }
        assertTrue(calls.indexOf(revokeRealm) in 0 until firstAssignment, calls.toString())
        assertTrue(calls.indexOf(revokeGroup) in 0 until firstAssignment, calls.toString())
    }

    /**
     * TGT-CT-12, erster Fall, nicht vorhandene Definition: `apply` mit zwei Entzügen und der Zuordnung einer Rolle, die das
     * Ziel nicht führt. Beide Entzüge gehen vor jedem Aufruf der Zuordnung raus und das Ziel nimmt sie an, die Zuordnung wird
     * nie gesendet. Die Rolle fehlt, ein abgewiesener Wert kommt im Fall nicht vor.
     *
     * @spec TGT-CT-12 erster Fall, nicht vorhandene Definition
     */
    @Test
    fun `TGT-CT-12 geht neben zwei Entzügen eine Zuordnung ohne Definition raus, stehen beide Entzüge davor`() {
        holding()
        answer(revokeRealm, 204)
        answer(revokeGroup, 204)
        answer(definition, 200, "[]")

        val result = connector.apply(kindsCommand(want(realmViewer)), Session())

        assertEquals("TARGET_DEFINITION_MISSING", result.failure!!.reasonCode)
        assertRevocationsBeforeAssignment()
        assertEquals(listOf(revokeRealm, revokeGroup), writes())
    }

    /**
     * TGT-CT-12, erster Fall, fehlende Fähigkeit: neben zwei Entzügen eine Zuordnung in einer Art, die das Ziel nicht kennt.
     * Beide Entzüge gehen raus, kein Aufruf der Zuordnung; das Lesen danach scheitert mit `MAPPING_VIOLATION`.
     *
     * @spec TGT-CT-12 erster Fall, fehlende Fähigkeit
     */
    @Test
    fun `TGT-CT-12 geht neben zwei Entzügen eine Zuordnung in unbekannter Art raus, stehen beide Entzüge davor, nie verifiziert`() {
        holding()
        answer(revokeRealm, 204)
        answer(revokeGroup, 204)

        val result = connector.apply(ProvisioningCommand("cmd", "corr", withUnknown, want(realmViewer, unknownKind)), Session())

        assertEquals(Outcome.ACCEPTED, result.outcome)
        assertEquals(listOf(revokeRealm, revokeGroup), writes(), "kein Aufruf der Zuordnung")
        assertTrue(calls.none { it == definition })

        stage()
        assertEquals("MAPPING_VIOLATION", connector.readState(withUnknown, want(realmViewer, unknownKind)).failure!!.reasonCode)
    }

    /**
     * TGT-CT-12, erster Fall, Timeout: Der Aufruf der Zuordnung läuft in die Zeitgrenze. Beide Entzüge gingen vorher raus; der
     * Ausgang ist unbekannt.
     *
     * @spec TGT-CT-12 erster Fall, Timeout
     */
    @Test
    fun `TGT-CT-12 läuft neben zwei Entzügen die Zuordnung in die Zeitgrenze, standen beide Entzüge davor`() {
        holding()
        answer(revokeRealm, 204)
        answer(revokeGroup, 204)
        viewerDefined()
        hang(assignRealm)

        val result = withTimeout.apply(kindsCommand(want(realmViewer)), Session())

        assertEquals(ErrorClass.OUTCOME_UNKNOWN, result.failure!!.errorClass)
        assertRevocationsBeforeAssignment()
        assertEquals(listOf(revokeRealm, revokeGroup, assignRealm), writes())
    }

    /**
     * TGT-CT-12, zweiter Fall: Das Ziel weist den ersten Entzug ab, die Vorgabe verlangt zugleich eine neue Zuordnung und das
     * Aktivieren. Der zweite Entzug geht trotzdem raus; keine neue Zuordnung, kein Aktivieren, `failure` trägt die
     * Abweisung.
     * Grenze: Die Vorgabe nennt kein freigeschaltetes Feld, der Teil „das Feld ungeschrieben“ (`emailVerified`) ist nicht
     * geprüft; der Connector schreibt keine Attribute der Abbildung. Träger: die Zeile `wave-006-adapter` der Roadmap.
     *
     * @spec TGT-CT-12 zweiter Fall, der zweite Entzug trotz Abweisung des ersten, keine neue Zuordnung, kein Aktivieren
     */
    @Test
    fun `TGT-CT-12 weist das Ziel den ersten Entzug ab, geht der zweite raus, ohne neue Zuordnung und ohne Aktivieren`() {
        holding(enabled = false)
        answer(revokeRealm, 403)
        answer(revokeGroup, 204)

        val result = connector.apply(kindsCommand(want(realmViewer, state = TargetObjectState.ACTIVE)), Session())

        assertEquals(Outcome.FAILED, result.outcome)
        assertEquals("INSUFFICIENT_RIGHTS", result.failure!!.reasonCode)
        assertEquals(listOf(revokeRealm, revokeGroup), writes(), "kein Aktivieren, keine neue Zuordnung")
    }

    private val redirectToHttp = "http://127.0.0.1:1/x"

    /** Ein frischer Aufbau im selben Fall: keine offene Antwort, kein aufgezeichneter Aufruf, das Konto von [holding]. */
    private fun anew() {
        answers.clear()
        calls.clear()
        holding()
    }

    private fun assertFailure(errorClass: ErrorClass, retryAfter: Long?, result: ProvisioningResult, what: String) {
        assertEquals(Outcome.FAILED, result.outcome, what)
        assertEquals(errorClass, result.failure!!.errorClass, what)
        assertEquals(retryAfter?.let(Duration::ofSeconds), result.failure!!.retryAfter, what)
    }

    /**
     * Ein Entzug endet mit 429 (ohne Zielwirkung), der andere mit 503, nachdem er gewirkt hat. Beide sind gesendet, keine
     * Zuordnung folgt, das Ergebnis ist der unbekannte Ausgang. Die Wiederholung liest zuerst und sendet allein den Entzug,
     * der nicht wirkte, und die Zuordnung.
     */
    private fun transientAndUnknown(realm: Int, group: Int) {
        holding()
        answer(deactivate, 204)
        answer(revokeRealm, realm)
        answer(revokeGroup, group)

        val first = disablingAll()

        assertFailure(ErrorClass.OUTCOME_UNKNOWN, null, first, "Rolle $realm, Gruppe $group")
        assertEquals(listOf(deactivate, revokeRealm, revokeGroup), writes(), "beide Entzüge gesendet, keine neue Zuordnung")

        val missing = if (realm == 429) revokeRealm else revokeGroup
        again(enabled = false, realm = if (realm == 429) editorRow else "[]", groups = if (group == 429) teamARow else "[]")
        viewerDefined()
        answer(missing, 204)
        answer(assignRealm, 204)

        assertEquals(Outcome.ACCEPTED, disablingAll().outcome)
        assertEquals("GET $u1", calls.first(), "die Wiederholung liest zuerst")
        assertEquals(listOf(missing, assignRealm), writes(), "allein, was noch fehlt")
    }

    /**
     * TGT-CT-14, siebter Fall, erste Reihenfolge: erst vorübergehend, dann mit unbekanntem Ausgang.
     *
     * @spec TGT-CT-14 siebter Fall, erste Reihenfolge
     * @spec SPEC-137 Nr. 11 c) (3) Rang der Ausgänge
     * @spec SPEC-137 Nr. 11 c) (4) die Wiederholung liest zuerst
     */
    @Test
    fun `TGT-CT-14 geht erst ein Entzug vorübergehend aus und danach einer unbekannt, ist das Ergebnis der unbekannte Ausgang`() {
        transientAndUnknown(realm = 429, group = 503)
    }

    /**
     * TGT-CT-14, siebter Fall, zweite Reihenfolge: erst mit unbekanntem Ausgang, dann vorübergehend.
     *
     * @spec TGT-CT-14 siebter Fall, zweite Reihenfolge
     * @spec SPEC-137 Nr. 11 c) (3) Rang der Ausgänge
     * @spec SPEC-137 Nr. 11 c) (4) die Wiederholung liest zuerst
     */
    @Test
    fun `TGT-CT-14 geht erst ein Entzug unbekannt aus und danach einer vorübergehend, ist das Ergebnis der unbekannte Ausgang`() {
        transientAndUnknown(realm = 503, group = 429)
    }

    /**
     * Das Deaktivieren und beide Entzüge enden mit 403, 429 und 503 in jeder der sechs Reihenfolgen: Alle sind gesendet, keine
     * Zuordnung folgt, das Ergebnis ist der unbekannte Ausgang, und `rejectedRevocations` nennt allein den mit 403.
     *
     * @spec TGT-CT-14 siebter Fall, mit einer Abweisung
     * @spec SPEC-137 Nr. 11 c) (3) Rang der Ausgänge
     * @spec SPEC-137 Nr. 11 e)
     */
    @Test
    fun `TGT-CT-14 bei Abweisung, vorübergehendem Fehler und unbekanntem Ausgang gilt in jeder Reihenfolge der unbekannte Ausgang`() {
        val rejection = listOf(
            RejectedRevocation(DifferenceKind.DEACTIVATE, "enabled", "INSUFFICIENT_RIGHTS"),
            RejectedRevocation(DifferenceKind.REVOKE, "editor", "INSUFFICIENT_RIGHTS", realmEditor),
            RejectedRevocation(DifferenceKind.REVOKE, "/team/a", "INSUFFICIENT_RIGHTS", teamA),
        )
        val orders = listOf(
            listOf(403, 429, 503), listOf(403, 503, 429), listOf(429, 403, 503),
            listOf(429, 503, 403), listOf(503, 403, 429), listOf(503, 429, 403),
        )
        for (order in orders) {
            anew()
            listOf(deactivate, revokeRealm, revokeGroup).zip(order).forEach { (key, status) -> answer(key, status) }

            val result = disablingAll()

            assertFailure(ErrorClass.OUTCOME_UNKNOWN, null, result, "$order")
            assertEquals(listOf(rejection[order.indexOf(403)]), result.rejectedRevocations, "$order")
            assertEquals(listOf(deactivate, revokeRealm, revokeGroup), writes(), "$order")
        }
    }

    /**
     * Zwei Entzüge derselben Klasse mit verschiedenem `Retry-After`: Es gilt der erste, gleich ob sein Wert der kleinere oder
     * der größere ist, bei 429 wie bei 503.
     *
     * @spec SPEC-137 Nr. 11 c) (3) der erste seiner Klasse, retryAfter allein des bestimmenden Fehlers
     * @spec SPEC-166 mehrere Antworten in einem apply
     */
    @Test
    fun `von zwei Entzügen derselben Klasse gilt der erste mit seinem Retry-After`() {
        val classes = listOf(429 to ErrorClass.RETRYABLE, 503 to ErrorClass.OUTCOME_UNKNOWN)
        for ((status, errorClass) in classes) for ((first, second) in listOf(30L to 60L, 60L to 30L)) {
            anew()
            answer(deactivate, 204)
            answer(revokeRealm, status, retryAfter = first)
            answer(revokeGroup, status, retryAfter = second)

            assertFailure(errorClass, first, disablingAll(), "$status mit $first s vor $second s")
        }
    }

    /**
     * Bestimmt ein 503 das Ergebnis, trägt es dessen `Retry-After`, nicht das eines 429 davor oder danach; ohne eigene Angabe
     * trägt es keine. Auch ein 503 auf das Lesen des Istzustands nennt sein `Retry-After`.
     *
     * @spec SPEC-137 Nr. 11 c) (3) retryAfter allein des bestimmenden Fehlers
     * @spec SPEC-166 Retry-After bei unbekanntem Ausgang und nicht lesbarem Istzustand
     */
    @Test
    fun `das Retry-After des Ergebnisses ist das des unbekannten Ausgangs, nicht das des vorübergehenden Fehlers`() {
        for (own in listOf(40L, null)) for (unknownFirst in listOf(true, false)) {
            anew()
            answer(deactivate, 204)
            answer(if (unknownFirst) revokeRealm else revokeGroup, 503, retryAfter = own)
            answer(if (unknownFirst) revokeGroup else revokeRealm, 429, retryAfter = 90)

            assertFailure(ErrorClass.OUTCOME_UNKNOWN, own, disablingAll(), "503 mit $own s, zuerst: $unknownFirst")
        }
        answers.clear()
        answer("GET $u1", 503, retryAfter = 45)

        val read = connector.readState(kinds, want()).failure!!

        assertEquals(ErrorClass.RETRYABLE to Duration.ofSeconds(45), read.errorClass to read.retryAfter)
    }

    /** `apply`, dessen Deaktivieren mit [status] endet und dessen Lesen der Zuordnungen danach mit [read] scheitert. */
    private fun unreadableAfter(status: Int, after: Long?, read: Int, readAfter: Long? = null): ProvisioningResult {
        answers.clear()
        calls.clear()
        answer("GET $u1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer(deactivate, status, retryAfter = after)
        answer("GET $u1/role-mappings/realm", read, retryAfter = readAfter)
        return disablingAll().also { assertEquals(listOf(deactivate), writes(), "kein Entzug, keine neue Zuordnung") }
    }

    /**
     * Nach einem Deaktivieren mit unbekanntem Ausgang scheitert das Lesen der Zuordnungen, vorübergehend (503, 429) oder
     * dauerhaft (403): Das Ergebnis bleibt der unbekannte Ausgang mit seinem `Retry-After`, kein Entzug ist gesendet.
     *
     * @spec SPEC-137 Nr. 11 c) (3) Lesefehler nach unbekanntem Ausgang
     * @spec SPEC-220 Nr. 5 c)
     */
    @Test
    fun `scheitert das Lesen nach einem unbekannten Ausgang, bleibt er das Ergebnis`() {
        for (read in listOf(503, 429, 403)) {
            assertFailure(ErrorClass.OUTCOME_UNKNOWN, 20, unreadableAfter(503, 20, read, 70), "Lesen mit $read")
            assertFailure(ErrorClass.OUTCOME_UNKNOWN, null, unreadableAfter(503, null, read, 70), "Lesen mit $read")
        }
    }

    /**
     * Nach einem Deaktivieren mit 429 und `Retry-After` 60 scheitert das Lesen der Zuordnungen, vorübergehend (503, 429 mit
     * anderem Wert) oder dauerhaft (403): Das Ergebnis bleibt das 429 mit 60 s, kein Entzug ist gesendet.
     *
     * @spec SPEC-137 Nr. 11 c) (3) Lesefehler nach früherem vorübergehendem Fehler
     * @spec SPEC-220 Nr. 5 c)
     */
    @Test
    fun `scheitert das Lesen nach einem vorübergehenden Fehler, bleibt dieser mit seinem Retry-After das Ergebnis`() {
        for (read in listOf(503, 429, 403)) for (readAfter in listOf(5L, 120L, null)) {
            assertFailure(ErrorClass.RETRYABLE, 60, unreadableAfter(429, 60, read, readAfter), "Lesen mit $read, $readAfter")
        }
    }

    /**
     * Nach einem abgewiesenen Deaktivieren geht ein vorübergehend gescheitertes Lesen vor, mit seinem `Retry-After`; ein
     * dauerhaft gescheitertes zählt wie eine Abweisung, und es bleibt bei der ersten.
     *
     * @spec TGT-CT-14 fünfter Fall
     * @spec SPEC-137 Nr. 11 c) (3) Lesefehler nach früherer Abweisung
     */
    @Test
    fun `TGT-CT-14 scheitert das Lesen nach einer Abweisung, geht es vorübergehend vor und dauerhaft nicht`() {
        assertFailure(ErrorClass.RETRYABLE, 70, unreadableAfter(403, null, 429, 70), "Lesen mit 429")
        assertFailure(ErrorClass.RETRYABLE, null, unreadableAfter(403, null, 503), "Lesen mit 503")
        assertEquals("OPERATION_REJECTED", unreadableAfter(400, null, 403).failure!!.reasonCode)
    }

    /**
     * TGT-CT-14, vierter Fall: Das Deaktivieren (503), im eigenen Lauf nach einem Deaktivieren mit 429 der Entzug der Rolle
     * (503), geht mit unbekanntem Ausgang aus, danach liefert `beforeWrite` `STOP`: `STOPPED` nennt ihn in `failure`, kein
     * weiterer schreibender Aufruf folgt.
     *
     * @spec TGT-CT-14 vierter Fall, nach unbekanntem Ausgang
     * @spec SPEC-450 Nr. 6 b) failure bei STOPPED
     */
    @Test
    fun `TGT-CT-14 liefert beforeWrite nach einem unbekannten Ausgang STOP, nennt STOPPED ihn`() {
        holding()
        answer(deactivate, 503)
        val afterDeactivation = disablingAll(session = Session(stopAt = 1))
        assertEquals(Outcome.STOPPED to ErrorClass.OUTCOME_UNKNOWN, afterDeactivation.outcome to afterDeactivation.failure?.errorClass)
        assertEquals(listOf(deactivate), writes())

        anew()
        answer(deactivate, 429, retryAfter = 60)
        answer(revokeRealm, 503)
        val afterRole = disablingAll(session = Session(stopAt = 2))
        assertEquals(Outcome.STOPPED to ErrorClass.OUTCOME_UNKNOWN, afterRole.outcome to afterRole.failure?.errorClass)
        assertEquals(listOf(deactivate, revokeRealm), writes())
    }

    /**
     * TGT-CT-14, vierter Fall ohne unbekannten Ausgang: `STOP` beim ersten Aufruf, nach einem Deaktivieren mit 429, mit 403 und
     * mit 204: `STOPPED` ohne `failure`; ein abgewiesenes Deaktivieren steht in `rejectedRevocations`.
     *
     * @spec TGT-CT-14 vierter Fall, ohne unbekannten Ausgang
     * @spec SPEC-450 Nr. 6 b) failure bei STOPPED
     */
    @Test
    fun `TGT-CT-14 liefert beforeWrite STOP ohne unbekannten Ausgang, nennt STOPPED keinen Fehler`() {
        for (status in listOf(null, 429, 403, 204)) {
            anew()
            status?.let { answer(deactivate, it) }

            val stopped = disablingAll(session = Session(stopAt = if (status == null) 0 else 1))

            assertEquals(Outcome.STOPPED to null, stopped.outcome to stopped.failure, "nach $status")
            assertEquals(if (status == 403) listOf(DifferenceKind.DEACTIVATE) else emptyList(), stopped.rejectedRevocations!!.map { it.kind })
            assertEquals(listOfNotNull(deactivate.takeIf { status != null }), writes(), "nach $status")
        }
    }

    /**
     * `apply`, dessen Deaktivieren mit [status] endet und dessen nächster Entzug danach keine Anmeldung (zweimal 401) oder,
     * wenn [redirected], keine gesicherte Verbindung (Weiterleitung auf `http`) hat; der übrige Entzug geht nicht hinaus.
     */
    private fun unconnectedAfter(status: Int, after: Long?, redirected: Boolean): ProvisioningResult {
        anew()
        answer(deactivate, status, retryAfter = after)
        if (redirected) redirect(revokeRealm, 302, redirectToHttp) else repeat(2) { answer(revokeRealm, 401) }
        val result = disablingAll()
        val sent = List(if (redirected) 1 else 2) { revokeRealm }
        assertEquals(listOf(deactivate) + sent, writes(), "kein weiterer Entzug, keine neue Zuordnung")
        return result
    }

    /**
     * Fehlt nach einem unbekannten oder vorübergehenden Ausgang die Anmeldung oder die gesicherte Verbindung, bricht der Aufruf
     * ab, und der frühere Ausgang bleibt mit seinem `Retry-After` das Ergebnis.
     *
     * @spec SPEC-137 Nr. 11 c) (3) fehlende Verbindung oder Anmeldung danach
     * @spec SPEC-137 Nr. 11 d) kein weiterer Entzug
     */
    @Test
    fun `fehlt danach die Anmeldung oder die gesicherte Verbindung, bleibt der frühere offene Ausgang das Ergebnis`() {
        for (redirected in listOf(false, true)) {
            assertFailure(ErrorClass.OUTCOME_UNKNOWN, null, unconnectedAfter(503, null, redirected), "503, Weiterleitung $redirected")
            assertFailure(ErrorClass.RETRYABLE, 60, unconnectedAfter(429, 60, redirected), "429, Weiterleitung $redirected")
        }
    }

    /**
     * Ohne früheren unbekannten oder vorübergehenden Ausgang ist die fehlende Anmeldung bzw. gesicherte Verbindung das
     * Ergebnis, nach einem angenommenen Deaktivieren.
     *
     * @spec SPEC-137 Nr. 11 d)
     */
    @Test
    fun `fehlt die Anmeldung oder die gesicherte Verbindung ohne früheren offenen Ausgang, ist sie das Ergebnis`() {
        assertEquals("CREDENTIALS_INVALID", unconnectedAfter(204, null, redirected = false).failure!!.reasonCode)
        assertEquals("TRANSPORT_NOT_SECURED", unconnectedAfter(204, null, redirected = true).failure!!.reasonCode)
    }
}
