package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.TargetGrant
import java.net.URLEncoder
import java.util.Locale

/** Fehler des Ziels als Wert; die Meldung nennt keinen Inhalt der Antwort. */
internal class Failed(val failure: ConnectorFailure) : RuntimeException(failure.errorClass.name, null, false, false)

internal fun permanent(reasonCode: String) = ConnectorFailure(ErrorClass.PERMANENT, reasonCode)

private val ID = Regex("[A-Za-z0-9-]{1,64}")

/** Kennung als Pfadsegment; eine andere Form ruft das Ziel nie. */
internal fun segment(id: String): String {
    if (!ID.matches(id)) throw Failed(permanent("OPERATION_REJECTED"))
    return id
}

/**
 * Ein Aufruf der Admin-API im Realm eines Aufrufs von `readState` oder `apply`; `missingIsNull` liefert bei 404 `null`.
 */
internal interface Admin {
    val realm: String

    fun send(method: String, path: String, write: Boolean, body: String? = null, missingIsNull: Boolean = false): Any?
}

/** Eine Zuordnung, die der Benutzer trägt, mit dem, was das Ziel zum Entziehen braucht: die Rolle bzw. die Kennung. */
internal class Held(val grant: TargetGrant, val role: Map<*, *>?, val targetId: String?)

/** Zuordnungen des Benutzers und die genannten Clients, die das Ziel nicht führt. */
internal class Snapshot(val held: List<Held>, val missingClients: List<String>)

/**
 * Ein schreibender Aufruf der Admin-API; [revokes] sind die Entzüge, die er deckt (SPEC-450 Nr. 2 h)), leer bei einem
 * anderen Aufruf.
 */
internal class Write(
    val method: String,
    val path: String,
    val body: String?,
    val revokes: List<Difference> = emptyList(),
)

/**
 * Differenz der Zuordnungen nach SPEC-138 Nr. 7. [blocked] ist der Grund, aus dem der Teil ohne Entzüge nicht gelingt
 * (eine Art, die das Ziel nicht kennt; die Standard-Rolle des Realms; ein genannter Client, den es nicht führt):
 * Entzüge gehen vorher, dann endet der Aufruf mit ihm.
 */
internal class GrantPlan(val revokes: List<Held>, val assigns: List<TargetGrant>, val blocked: Failed?) {
    val differences: List<Difference>
        get() = revokes.map { Difference(DifferenceKind.REVOKE, it.grant.name, it.grant) } +
            assigns.filter { blocked == null }.map { Difference(DifferenceKind.ASSIGN, it.name, it) }
}

/**
 * Zuordnungen eines Benutzers in den drei Arten `REALM_ROLE`, `CLIENT_ROLE` (Rollenname; Client) und `GROUP` (Pfad)
 * nach SPEC-452 Nr. 3, über die unmittelbaren Abrufe nach SPEC-220 Nr. 10. Verglichen wird die Art, bei Rollen der
 * Name, bei Client-Rollen zusätzlich der Client, bei Gruppen der Pfad, je mit Groß-/Kleinschreibung
 * (SPEC-220 Nr. 6 b)). Grenze: Gruppenpfade tragen weder `/` im Namen noch Sonderzeichen jenseits der Kodierung je
 * Segment; die Liste der Gruppen des Benutzers liest er in einem Aufruf, ohne Seiten.
 */
internal class UserGrants(private val admin: Admin, userId: String) {
    private val user = "/users/${segment(userId)}"
    private val clients = mutableMapOf<String, String?>()

    private fun get(path: String): List<Map<*, *>> =
        (admin.send("GET", path, write = false, body = null, missingIsNull = false) as List<*>).map { it as Map<*, *> }

    fun read(clientIds: Collection<String>): Snapshot {
        val held = mutableListOf<Held>()
        get("$user/role-mappings/realm").filter { !standardRole(admin.realm, it["name"] as? String) }
            .forEach { held += Held(TargetGrant(KeycloakTarget.REALM_ROLE, name(it)), it, null) }
        val missing = mutableListOf<String>()
        for (clientId in clientIds) {
            val uuid = clientUuid(clientId)
            if (uuid == null) {
                missing += clientId
            } else {
                get("$user/role-mappings/clients/$uuid")
                    .forEach { held += Held(TargetGrant(KeycloakTarget.CLIENT_ROLE, name(it), clientId), it, uuid) }
            }
        }
        get("$user/groups").forEach {
            val path = it["path"] as? String ?: throw Failed(permanent("OPERATION_REJECTED"))
            held += Held(TargetGrant(KeycloakTarget.GROUP, path), null, segment(it["id"] as? String ?: ""))
        }
        return Snapshot(held, missing)
    }

    /** Die Kennung des Clients nach seiner `clientId` (exakte Suche), `null`, wenn das Ziel ihn nicht führt. */
    private fun clientUuid(clientId: String): String? = clients.getOrPut(clientId) {
        val query = "clientId=${URLEncoder.encode(clientId, Charsets.UTF_8)}&first=0&max=${KeycloakTarget.PAGE_SIZE}"
        val hits = get("/clients?$query").filter { it["clientId"] == clientId }
        if (hits.size > 1) throw Failed(permanent("OPERATION_REJECTED"))
        hits.singleOrNull()?.let { segment(it["id"] as? String ?: "") }
    }

    /** Entzüge: eine Anfrage für alle Realm-Rollen, eine je Client, eine je Gruppe. */
    fun revokeWrites(revokes: List<Held>): List<Write> {
        val realm = revokes.filter { it.grant.kind == KeycloakTarget.REALM_ROLE }
        val byClient = revokes.filter { it.grant.kind == KeycloakTarget.CLIENT_ROLE }.groupBy { it.targetId }
        val groups = revokes.filter { it.grant.kind == KeycloakTarget.GROUP }
        return listOfNotNull(
            realm.takeIf { it.isNotEmpty() }
                ?.let { Write("DELETE", "$user/role-mappings/realm", roles(it.map(::pair)), revoked(it)) },
        ) +
            byClient.map { (uuid, held) ->
                Write("DELETE", "$user/role-mappings/clients/$uuid", roles(held.map(::pair)), revoked(held))
            } +
            groups.map { Write("DELETE", "$user/groups/${it.targetId}", null, revoked(listOf(it))) }
    }

    private fun revoked(held: List<Held>): List<Difference> = held.map {
        Difference(DifferenceKind.REVOKE, it.grant.name, it.grant)
    }

    /**
     * Zuordnungen: löst Rollen und Gruppen im Ziel auf (lesend); eine, die das Ziel nicht führt, ist
     * `TARGET_DEFINITION_MISSING`.
     */
    fun assignWrites(assigns: List<TargetGrant>): List<Write> {
        val realm = assigns.filter { it.kind == KeycloakTarget.REALM_ROLE }
        val byClient = assigns.filter { it.kind == KeycloakTarget.CLIENT_ROLE }.groupBy { it.qualifier!! }
        val groups = assigns.filter { it.kind == KeycloakTarget.GROUP }
        val writes = mutableListOf<Write>()
        if (realm.isNotEmpty()) writes += rolesWrite("$user/role-mappings/realm", realm)
        byClient.forEach { (clientId, grants) ->
            val uuid = clientUuid(clientId) ?: throw Failed(permanent("TARGET_DEFINITION_MISSING"))
            writes += rolesWrite("$user/role-mappings/clients/$uuid", grants)
        }
        groups.forEach { writes += Write("PUT", "$user/groups/${groupId(it.name)}", null) }
        return writes
    }

    /** Löst jede Rolle aus den zuweisbaren nach ihrem genauen Namen auf (SPEC-220 Nr. 2 und Nr. 6 b)). */
    private fun rolesWrite(base: String, grants: List<TargetGrant>): Write {
        val available = get("$base/available").associateBy { (it["name"] as? String).orEmpty() }
        val wanted = grants.map { grant ->
            available[grant.name] ?: throw Failed(permanent("TARGET_DEFINITION_MISSING"))
        }
        return Write("POST", base, roles(wanted.map { (it["name"] as String) to it }))
    }

    private fun groupId(path: String): String {
        val encoded =
            path.split('/').drop(1).joinToString("/") { URLEncoder.encode(it, Charsets.UTF_8).replace("+", "%20") }
        val group =
            admin.send("GET", "/group-by-path/$encoded", write = false, body = null, missingIsNull = false) as Map<*, *>
        if (group["path"] != path) throw Failed(permanent("TARGET_DEFINITION_MISSING"))
        return segment(group["id"] as? String ?: "")
    }

    private fun name(role: Map<*, *>): String = role["name"] as? String ?: throw Failed(permanent("OPERATION_REJECTED"))

    private fun pair(held: Held): Pair<String, Map<*, *>> = held.grant.name to held.role!!

    private fun roles(roles: List<Pair<String, Map<*, *>>>): String =
        CanonicalJson.write(roles.map { (name, role) -> mapOf("id" to (role["id"] as? String), "name" to name) })

    companion object {
        /**
         * Die Arten, die das Ziel führt (SPEC-452 Nr. 3), und ihre Form: Client-Rolle mit Client, Gruppe als absoluter
         * Pfad.
         */
        fun known(grant: TargetGrant): Boolean = when (grant.kind) {
            KeycloakTarget.REALM_ROLE -> grant.qualifier == null && grant.name.isNotBlank()
            KeycloakTarget.CLIENT_ROLE -> !grant.qualifier.isNullOrBlank() && grant.name.isNotBlank()
            KeycloakTarget.GROUP -> grant.qualifier == null && grant.name.length > 1 && grant.name.startsWith("/") &&
                !grant.name.endsWith("/") && "//" !in grant.name
            else -> false
        }

        /**
         * Gleich sind zwei Zuordnungen bei gleicher Art, gleichem Client und gleichem Namen, bei Gruppen dem Pfad, je
         * mit Groß-/Kleinschreibung (SPEC-220 Nr. 6 b)).
         */
        fun sameGrant(a: TargetGrant, b: TargetGrant): Boolean = key(a) == key(b)

        private fun key(grant: TargetGrant): Triple<String, String?, String> =
            Triple(grant.kind, grant.qualifier, grant.name)

        /**
         * Die Sprachumgebungen, deren Kleinschreibung die Namen der Standard-Rolle ergibt (SPEC-220 Nr. 6 a)): ohne
         * Sprache, Türkisch (gleich Aserbaidschanisch) und Litauisch, je nach den Regeln von `SpecialCasing.txt`.
         */
        private val CASINGS = listOf(Locale.ROOT, Locale.forLanguageTag("tr"), Locale.forLanguageTag("lt"))

        /**
         * Die Namen der Standard-Rolle von [realm] (SPEC-220 Nr. 6 a)): `default-roles-` und je eine Kleinschreibung
         * des Realms aus [CASINGS], höchstens drei.
         */
        internal fun standardRoleNames(realm: String): Set<String> =
            CASINGS.mapTo(LinkedHashSet()) { "default-roles-" + realm.lowercase(it) }

        /**
         * Die Standard-Rolle: [name] gleicht genau, mit Groß-/Kleinschreibung, einem Namen aus [standardRoleNames];
         * eine Realm-Rolle, die sich von jedem allein in der Schreibweise unterscheidet, ist keine.
         */
        private fun standardRole(realm: String, name: String?): Boolean = name in standardRoleNames(realm)

        private fun standardRole(realm: String, grant: TargetGrant): Boolean =
            grant.kind == KeycloakTarget.REALM_ROLE && grant.qualifier == null && standardRole(realm, grant.name)

        /** Die Clients, die die Positivliste nennt (SPEC-220 Nr. 10 b)). */
        fun clients(positive: List<TargetGrant>): List<String> =
            positive.filter { it.kind == KeycloakTarget.CLIENT_ROLE && known(it) }
                .mapNotNull { it.qualifier }
                .distinct()

        /**
         * Entzüge: getragene Zuordnungen der Positivliste, die die Vorgabe nicht verlangt; Zuordnungen: verlangte, die
         * der Benutzer nicht trägt. `desired` ohne Wert heißt: nicht vergleichen. Verlangt die Vorgabe die
         * Standard-Rolle von [realm], ist das wie eine unbekannte Art [GrantPlan.blocked]: Sie wird nie zugeordnet.
         */
        fun plan(
            realm: String,
            positive: List<TargetGrant>,
            desired: List<TargetGrant>?,
            snapshot: Snapshot,
        ): GrantPlan {
            val unknown = desired.orEmpty().any { standardRole(realm, it) || it in positive && !known(it) }
            val blocked = when {
                unknown -> Failed(permanent("MAPPING_VIOLATION"))
                snapshot.missingClients.isNotEmpty() -> Failed(permanent("TARGET_DEFINITION_MISSING"))
                else -> null
            }
            if (desired == null) return GrantPlan(emptyList(), emptyList(), blocked)
            val allowed = positive.filter(::known).map(::key).toSet()
            val want = desired.filter(::known).associateBy(::key)
            val have = snapshot.held.associateBy { key(it.grant) }
            val order = compareBy<TargetGrant>({ it.kind }, { it.qualifier.orEmpty() }, { it.name })
            return GrantPlan(
                revokes = have.filter { (k, _) -> k in allowed && k !in want }
                    .values.sortedWith(compareBy(order) { it.grant }),
                assigns = want.filter { (k, _) -> k !in have }.values.sortedWith(order),
                blocked = blocked,
            )
        }
    }
}
