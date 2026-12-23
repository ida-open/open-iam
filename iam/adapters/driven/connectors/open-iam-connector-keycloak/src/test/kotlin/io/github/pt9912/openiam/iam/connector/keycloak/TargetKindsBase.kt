package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import java.util.UUID

/**
 * Gemeinsamer Aufbau der Fälle zu Zuordnungen verschiedener Art und zu mehreren Entzügen in einem `apply`: Zuordnungen,
 * Positivliste und die Antworten des Servers aus [TargetTestBase] für den Benutzer `u-1`.
 */
abstract class TargetKindsBase : TargetTestBase() {
    // Arten der Zuordnung: Client-Rolle (Rollenname; Client) und Gruppe (Pfad).

    protected val viewerOfApp = TargetGrant("CLIENT_ROLE", "viewer", "app")
    protected val viewerOfOther = TargetGrant("CLIENT_ROLE", "viewer", "other")
    protected val teamA = TargetGrant("GROUP", "/team/a")
    protected val teamB = TargetGrant("GROUP", "/team/b")
    protected val realmViewer = TargetGrant("REALM_ROLE", "viewer")
    protected val realmEditor = TargetGrant("REALM_ROLE", "editor")
    protected val kinds = ref.copy(
        mapping = ref.mapping.copy(positiveList = listOf(realmViewer, realmEditor, viewerOfApp, viewerOfOther, teamA, teamB)),
    )
    protected val u1 = "/admin/realms/ziel/users/u-1"
    protected val clientsApp = "GET /admin/realms/ziel/clients?clientId=app&first=0&max=100"
    protected val clientsOther = "GET /admin/realms/ziel/clients?clientId=other&first=0&max=100"

    /**
     * Antworten für ein Lesen von Benutzer `u-1`: Realm-Rollen, Rollen des Clients `app` (Kennung `c-1`) bzw. des Clients
     * `other` (`c-2`), Gruppen. Ohne [other] führt das Ziel den Client `other` nicht, ohne [app] nicht `app`.
     */
    protected fun stage(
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

    protected fun want(vararg grants: TargetGrant, state: TargetObjectState? = TargetObjectState.ACTIVE) =
        TargetObject(UUID.randomUUID(), "user", TypedValue.Text("ada@example.org"), externalId = "u-1", state = state, assignments = grants.toList())

    protected fun kindsCommand(obj: TargetObject) = ProvisioningCommand("cmd", "corr", kinds, obj)

    protected val appRole = """[{"id":"r-v","name":"viewer"}]"""
    protected val teamARow = """[{"id":"g-1","path":"/team/a"}]"""

    protected val editorRow = """[{"id":"r-e","name":"editor"}]"""
    protected val deactivate = "PUT $u1"
    protected val revokeRealm = "DELETE $u1/role-mappings/realm"
    protected val revokeGroup = "DELETE $u1/groups/g-1"
    protected val definition = "GET $u1/role-mappings/realm/available"
    protected val assignRealm = "POST $u1/role-mappings/realm"

    /** Konto mit der Realm-Rolle `editor` und der Gruppe `/team/a`; [enabled] sagt, ob es aktiv ist. */
    protected fun holding(enabled: Boolean = true) = stage(realm = editorRow, groups = teamARow, enabled = enabled)

    protected fun viewerDefined() = answer(definition, 200, """[{"id":"r-v","name":"viewer"}]""")

    protected fun writes() = calls.filter { it.startsWith("PUT") || it.startsWith("DELETE") || it.startsWith("POST") }

    /**
     * `apply` mit dem Deaktivieren, zwei weiteren Entzügen (Realm-Rolle `editor`, Gruppe `/team/a`) und der neuen Zuordnung
     * der Realm-Rolle `viewer` (TGT-CT-14).
     */
    internal fun disablingAll(target: KeycloakTarget = connector, session: Session = Session()) =
        target.apply(kindsCommand(want(realmViewer, state = TargetObjectState.DISABLED)), session)

    /** Der Aufruf, der die Antworten der Wiederholung stellt: das Ziel zeigt [enabled], [realm] und [groups]. */
    protected fun again(enabled: Boolean, realm: String = "[]", groups: String = "[]") {
        calls.clear()
        stage(realm = realm, groups = groups, enabled = enabled)
    }
}
