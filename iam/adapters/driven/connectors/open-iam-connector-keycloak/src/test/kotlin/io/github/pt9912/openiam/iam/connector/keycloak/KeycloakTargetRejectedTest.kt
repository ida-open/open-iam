package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.RejectedRevocation
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.util.UUID

/** Das Ergebnis von `apply` nennt die abgewiesenen Entzüge; der Server steht in [TargetTestBase]. */
class KeycloakTargetRejectedTest : TargetTestBase() {
    private val realmViewer = TargetGrant("REALM_ROLE", "viewer")
    private val realmEditor = TargetGrant("REALM_ROLE", "editor")
    private val teamA = TargetGrant("GROUP", "/team/a")
    private val kinds = ref.copy(mapping = ref.mapping.copy(positiveList = listOf(realmViewer, TargetGrant("REALM_ROLE", "editor"), teamA)))
    private val u1 = "/admin/realms/ziel/users/u-1"
    private val deactivate = "PUT $u1"
    private val revokeRealm = "DELETE $u1/role-mappings/realm"
    private val revokeGroup = "DELETE $u1/groups/g-1"
    private val editorRow = """{"id":"r-e","name":"editor"}"""
    private val viewerRow = """{"id":"r-v","name":"viewer"}"""
    private val teamARow = """[{"id":"g-1","path":"/team/a"}]"""

    /** Konto `u-1`, das [realm] und die Gruppe `/team/a` trägt. */
    private fun holding(realm: String = "[$editorRow]", enabled: Boolean = true) {
        answer("GET $u1", 200, """{"id":"u-1","username":"ada@example.org","enabled":$enabled}""")
        answer("GET $u1/role-mappings/realm", 200, realm)
        answer("GET $u1/groups", 200, teamARow)
    }

    /** `apply` mit dem Deaktivieren und dem Entzug beider Zuordnungen. */
    private fun disabling(): io.github.pt9912.openiam.iam.api.ProvisioningResult {
        val goal = TargetObject(UUID.randomUUID(), "user", TypedValue.Text("ada@example.org"), externalId = "u-1", state = TargetObjectState.DISABLED, assignments = emptyList())
        return connector.apply(ProvisioningCommand("cmd", "corr", kinds, goal), Session())
    }

    /**
     * Ein Ziel weist einen Entzug ab und nimmt einen anderen an: Das Ergebnis nennt den abgewiesenen mit `kind`, `name` und `reasonCode`.
     *
     * @spec TGT-CT-14 sechster Fall
     * @spec SPEC-450 Nr. 2 h)
     */
    @Test
    fun `TGT-CT-14 weist das Ziel einen Entzug ab und nimmt einen anderen an, nennt das Ergebnis den abgewiesenen`() {
        holding(enabled = false)
        answer(revokeRealm, 403)
        answer(revokeGroup, 204)

        val result = disabling()

        assertEquals(Outcome.FAILED, result.outcome)
        assertEquals(listOf(RejectedRevocation(DifferenceKind.REVOKE, "editor", "INSUFFICIENT_RIGHTS", realmEditor)), result.rejectedRevocations)
    }

    /**
     * Jeder abgewiesene Entzug trägt den `reasonCode` seiner Antwort, in der Reihenfolge der Entzüge: Deaktivieren, Realm-Rollen, Gruppen.
     *
     * @spec TGT-CT-14 sechster Fall
     * @spec SPEC-450 Nr. 2 h)
     */
    @Test
    fun `TGT-CT-14 trägt jeder abgewiesene Entzug den reasonCode seiner Antwort, in der Reihenfolge der Entzüge`() {
        holding()
        answer(deactivate, 403)
        answer(revokeRealm, 400)
        answer(revokeGroup, 403)

        val result = disabling()

        assertEquals(
            listOf(
                RejectedRevocation(DifferenceKind.DEACTIVATE, "enabled", "INSUFFICIENT_RIGHTS"),
                RejectedRevocation(DifferenceKind.REVOKE, "editor", "OPERATION_REJECTED", realmEditor),
                RejectedRevocation(DifferenceKind.REVOKE, "/team/a", "INSUFFICIENT_RIGHTS", teamA),
            ),
            result.rejectedRevocations,
        )
    }

    /**
     * Die Entzüge der Realm-Rollen gehen in einem Aufruf: Weist das Ziel ihn ab, steht jede seiner Rollen in der Liste.
     *
     * @spec TGT-CT-14 sechster Fall
     * @spec SPEC-450 Nr. 2 h)
     */
    @Test
    fun `TGT-CT-14 weist das Ziel den gemeinsamen Aufruf der Realm-Rollen ab, nennt das Ergebnis jede Rolle`() {
        holding(realm = "[$editorRow,$viewerRow]", enabled = false)
        answer(revokeRealm, 403)
        answer(revokeGroup, 204)

        val result = disabling()

        assertEquals(
            listOf(
                RejectedRevocation(DifferenceKind.REVOKE, "editor", "INSUFFICIENT_RIGHTS", realmEditor),
                RejectedRevocation(DifferenceKind.REVOKE, "viewer", "INSUFFICIENT_RIGHTS", realmViewer),
            ),
            result.rejectedRevocations,
        )
    }

    /**
     * Ein vorübergehend ausgegangener Entzug ist keine Abweisung und steht nicht in der Liste.
     *
     * @spec SPEC-450 Nr. 2 h) allein dauerhaft abgewiesene Entzüge
     */
    @Test
    fun `TGT-CT-14 geht ein Entzug vorübergehend aus, steht allein der abgewiesene in der Liste`() {
        holding(enabled = false)
        answer(revokeRealm, 429)
        answer(revokeGroup, 403)

        val result = disabling()

        assertEquals(ErrorClass.RETRYABLE, result.failure!!.errorClass)
        assertEquals(listOf(RejectedRevocation(DifferenceKind.REVOKE, "/team/a", "INSUFFICIENT_RIGHTS", teamA)), result.rejectedRevocations)
    }

    /**
     * Ein Ziel ohne abgewiesenen Entzug liefert die leere Liste, nicht `null`: bei Annahme und bei einem Fehler an anderer Stelle.
     *
     * @spec TGT-CT-14 sechster Fall
     * @spec SPEC-450 Nr. 2 h)
     */
    @Test
    fun `TGT-CT-14 ohne abgewiesenen Entzug nennt das Ergebnis die leere Liste`() {
        holding(enabled = false)
        answer(revokeRealm, 204)
        answer(revokeGroup, 204)
        assertEquals(emptyList<RejectedRevocation>(), disabling().rejectedRevocations)

        holding(enabled = false)
        answer(revokeRealm, 204)
        answer(revokeGroup, 204)
        val grant = TargetObject(UUID.randomUUID(), "user", TypedValue.Text("ada@example.org"), externalId = "u-1", state = TargetObjectState.DISABLED, assignments = listOf(realmViewer))
        answer("GET $u1/role-mappings/realm/available", 200, "[]")

        val failed = connector.apply(ProvisioningCommand("cmd", "corr", kinds, grant), Session())

        assertEquals("TARGET_DEFINITION_MISSING", failed.failure!!.reasonCode)
        assertEquals(emptyList<RejectedRevocation>(), failed.rejectedRevocations)
    }

    /**
     * Kann ein Ziel den `reasonCode` eines abgewiesenen Entzugs nicht nennen, liefert es `null` für die ganze Liste; der Connector
     * nennt ihn stets, die Sammlung prüft den Fall unmittelbar.
     *
     * @spec SPEC-450 Nr. 2 h) ohne reasonCode null
     */
    @Test
    fun `TGT-CT-14 nennt eine Abweisung keinen reasonCode, ist die ganze Liste null`() {
        val named = Collected()
        named.attempt(listOf(Difference(DifferenceKind.REVOKE, "editor", realmEditor))) { throw Failed(permanent("INSUFFICIENT_RIGHTS")) }
        assertEquals(listOf(RejectedRevocation(DifferenceKind.REVOKE, "editor", "INSUFFICIENT_RIGHTS", realmEditor)), named.rejected())

        named.attempt(listOf(Difference(DifferenceKind.REVOKE, "viewer", realmViewer))) { throw Failed(ConnectorFailure(ErrorClass.PERMANENT)) }
        assertNull(named.rejected())
    }

    /**
     * Nennt ein abgewiesener `REVOKE` seine Zuordnung nicht, liefert das Ziel `null` für die ganze Liste.
     *
     * @spec TGT-CT-14 sechster Fall
     * @spec SPEC-450 Nr. 2 h)
     */
    @Test
    fun `TGT-CT-14 nennt ein abgewiesener REVOKE kein grant, ist die ganze Liste null`() {
        val collected = Collected()
        collected.attempt(listOf(Difference(DifferenceKind.DEACTIVATE, "enabled"))) { throw Failed(permanent("INSUFFICIENT_RIGHTS")) }
        assertEquals(listOf(RejectedRevocation(DifferenceKind.DEACTIVATE, "enabled", "INSUFFICIENT_RIGHTS")), collected.rejected(), "das Deaktivieren trägt kein grant")

        collected.attempt(listOf(Difference(DifferenceKind.REVOKE, "editor"))) { throw Failed(permanent("INSUFFICIENT_RIGHTS")) }
        assertNull(collected.rejected())
    }

    /**
     * Ohne Verbindung oder Anmeldung bricht `apply` ab: Das ist keine Abweisung eines Entzugs.
     *
     * @spec SPEC-137 Nr. 11 d) keine Anmeldung
     */
    @Test
    fun `TGT-CT-14 bricht eine fehlende Anmeldung den Aufruf ab, ist sie keine Abweisung`() {
        val collected = Collected()

        assertThrows(Failed::class.java) {
            collected.attempt(listOf(Difference(DifferenceKind.REVOKE, "editor", realmEditor))) { throw Failed(permanent("CREDENTIALS_INVALID")) }
        }
        assertEquals(emptyList<RejectedRevocation>(), collected.rejected())
    }

    private val opsRealm = TargetGrant("REALM_ROLE", "Ops")
    private val opsClient = TargetGrant("CLIENT_ROLE", "Ops", "app")
    private val teamUpper = TargetGrant("GROUP", "/Team/A")
    private val naming = ref.copy(mapping = ref.mapping.copy(positiveList = listOf(opsRealm, opsClient, teamUpper)))
    private val namingGoal = TargetObject(
        UUID.randomUUID(), "user", TypedValue.Text("ada@example.org"), externalId = "u-1", state = TargetObjectState.DISABLED, assignments = emptyList(),
    )

    /** Konto `u-1`, das die Realm-Rolle `Ops`, die Client-Rolle `Ops` des Clients `app` und die Gruppe `/Team/A` trägt. */
    private fun holdingNamed() {
        answer("GET $u1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer("GET $u1/role-mappings/realm", 200, """[{"id":"r-1","name":"Ops"}]""")
        answer("GET /admin/realms/ziel/clients?clientId=app&first=0&max=100", 200, """[{"id":"c-1","clientId":"app"}]""")
        answer("GET $u1/role-mappings/clients/c-1", 200, """[{"id":"r-2","name":"Ops"}]""")
        answer("GET $u1/groups", 200, """[{"id":"g-1","path":"/Team/A"}]""")
    }

    private fun named(entries: Iterable<Pair<DifferenceKind, String>>) = entries.map { "${it.first}:${it.second}" }.sorted()

    /**
     * `apply` und `readState` nennen denselben Entzug unter demselben Namen: Das Deaktivieren, die Realm-Rolle, die Client-Rolle und
     * die Gruppe, in der Schreibweise des Ziels (Großbuchstaben). Das Ziel weist jeden Aufruf ab; was `apply` als abgewiesen nennt, ist das, was
     * das Lesen als Entzug zeigt; nur dann gilt ein abgewiesener Entzug nicht als ausstehend.
     *
     * @spec SPEC-138 Nr. 7 gleiches Maß für Differenz und abgewiesenen Entzug
     */
    @Test
    fun `TGT-CT-14 nennen apply und das Lesen jeden Entzug unter demselben Namen`() {
        holdingNamed()
        answer(deactivate, 403)
        answer(revokeRealm, 403)
        answer("DELETE $u1/role-mappings/clients/c-1", 403)
        answer("DELETE $u1/groups/g-1", 403)
        val applied = connector.apply(ProvisioningCommand("cmd", "corr", naming, namingGoal), Session())

        holdingNamed()
        val observed = connector.readState(naming, namingGoal).matches.single().differences

        assertEquals(4, applied.rejectedRevocations!!.size, "Deaktivieren, Realm-Rolle, Client-Rolle, Gruppe")
        assertEquals(
            named(observed.map { it.kind to it.name }),
            named(applied.rejectedRevocations!!.map { it.kind to it.name }),
        )
        assertEquals(
            observed.filter { it.kind == DifferenceKind.REVOKE }.map { it.grant }.toSet(),
            applied.rejectedRevocations!!.filter { it.kind == DifferenceKind.REVOKE }.map { it.grant }.toSet(),
            "Art, Client und Name der Zuordnung stimmen überein",
        )
        assertEquals(setOf(opsRealm, opsClient, teamUpper), observed.mapNotNull { it.grant }.toSet())
        assertNull(observed.single { it.kind == DifferenceKind.DEACTIVATE }.grant, "das Deaktivieren trägt keine Zuordnung")
    }

    /**
     * Der Pfad `ALREADY_PRESENT` und der Pfad `STOPPED` vor jedem Entzug nennen die Liste, angegeben und leer.
     *
     * @spec SPEC-450 Nr. 2 h) leere Liste auch angegeben
     */
    @Test
    fun `TGT-CT-14 nennen die Pfade ALREADY_PRESENT und STOPPED die leere Liste`() {
        val creating = TargetObject(UUID.randomUUID(), "user", TypedValue.Text("ada@example.org"), state = TargetObjectState.ACTIVE, assignments = emptyList())
        answer("POST /admin/realms/ziel/users", 409)

        val present = connector.apply(ProvisioningCommand("cmd", "corr", ref, creating), Session())
        val stopped = connector.apply(ProvisioningCommand("cmd", "corr", ref, creating), Session(stopAt = 0))

        assertEquals(Outcome.ALREADY_PRESENT, present.outcome)
        assertEquals(emptyList<RejectedRevocation>(), present.rejectedRevocations)
        assertEquals(Outcome.STOPPED, stopped.outcome)
        assertEquals(emptyList<RejectedRevocation>(), stopped.rejectedRevocations)
    }

    /**
     * Eine Weiterleitung auf `http` ist `TRANSPORT_NOT_SECURED`, keine Abweisung: `apply` bricht ab und nennt keinen abgewiesenen Entzug.
     *
     * @spec SPEC-137 Nr. 11 d) TRANSPORT_NOT_SECURED
     */
    @Test
    fun `TGT-CT-14 bricht eine Weiterleitung auf http beim Deaktivieren den Aufruf ab, ist sie keine Abweisung`() {
        holding()
        redirect(deactivate, 302, "http://127.0.0.1:1/x")
        answer(revokeRealm, 204)
        answer(revokeGroup, 204)

        val result = disabling()

        assertEquals("TRANSPORT_NOT_SECURED", result.failure!!.reasonCode)
        assertEquals(emptyList<RejectedRevocation>(), result.rejectedRevocations)
        assertEquals(listOf(deactivate), calls.filter { it.startsWith("PUT") || it.startsWith("DELETE") }, "kein weiterer Entzug nach dem Abbruch")
    }

    /**
     * `ASSIGN` einer Client-Rolle nennt `grant` mit dem Client als `qualifier`.
     *
     * @spec SPEC-450 Nr. 5
     */
    @Test
    fun `TGT-CT-14 nennt das Lesen bei ASSIGN einer Client-Rolle den Client im grant`() {
        answer("GET $u1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer("GET $u1/role-mappings/realm", 200, "[]")
        answer("GET /admin/realms/ziel/clients?clientId=app&first=0&max=100", 200, """[{"id":"c-1","clientId":"app"}]""")
        answer("GET $u1/role-mappings/clients/c-1", 200, "[]")
        answer("GET $u1/groups", 200, "[]")
        val goal = TargetObject(UUID.randomUUID(), "user", TypedValue.Text("ada@example.org"), externalId = "u-1", state = TargetObjectState.ACTIVE, assignments = listOf(opsClient))

        val assign = connector.readState(naming, goal).matches.single().differences.single()

        assertEquals(DifferenceKind.ASSIGN, assign.kind)
        assertEquals(opsClient, assign.grant)
    }

    /**
     * `readState` führt bei `ASSIGN` und `REVOKE` die Zuordnung in `grant`, bei `ACTIVATE` fehlt es.
     *
     * @spec SPEC-450 Nr. 5
     */
    @Test
    fun `TGT-CT-14 führt das Lesen bei ASSIGN und REVOKE den grant, bei ACTIVATE keinen`() {
        holding(enabled = false)
        val goal = TargetObject(UUID.randomUUID(), "user", TypedValue.Text("ada@example.org"), externalId = "u-1", state = TargetObjectState.ACTIVE, assignments = listOf(realmViewer))

        val differences = connector.readState(kinds, goal).matches.single().differences

        assertEquals(
            setOf(DifferenceKind.REVOKE to realmEditor, DifferenceKind.REVOKE to teamA, DifferenceKind.ASSIGN to realmViewer),
            differences.filter { it.grant != null }.map { it.kind to it.grant }.toSet(),
        )
        assertNull(differences.single { it.kind == DifferenceKind.ACTIVATE }.grant)
    }
}
