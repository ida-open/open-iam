package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.Difference
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.FoundBy
import io.github.pt9912.openiam.iam.api.ObservedObject
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetState
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import io.github.pt9912.openiam.iam.api.WriteDecision
import java.io.IOException
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.security.KeyStore
import java.time.Duration
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLException
import javax.net.ssl.SSLParameters
import javax.net.ssl.TrustManagerFactory

/**
 * Keycloak als Provisionierungsziel (SPEC-220) über die Admin-REST-API, in der Teilmenge des Wegs: Benutzer suchen,
 * lesen, anlegen, aktivieren bzw. deaktivieren; Realm-Rollen eines Benutzers lesen, zuordnen und entziehen. Die
 * Zugangsdaten löst er je Aufruf von `readState` und `apply` über [SecretProvider] auf und hält sie nicht darüber hinaus
 * (SPEC-095 f)). Antworten klassifiziert er nach SPEC-135; eine 2xx-Antwort ist kein Erfolgsnachweis.
 * Transport (SPEC-141 Nr. 3): allein `https` mit TLS 1.3 oder 1.2. Kette und Servernamen prüft der Trust-Manager `PKIX`,
 * den der Connector aus [trustAnchors] baut, ohne Angabe aus den Ankern der Plattform; Servernamen nach RFC 6125 über
 * die Kennung `HTTPS` (SPEC-267 Nr. 7). Einen Trust-Manager, Kontext oder eine Socket-Fabrik nimmt er nicht entgegen
 * (SPEC-267 Nr. 11 e)). Ein anderes Schema und jeder TLS-Fehler (`SSLException`, auch eine Gegenstelle ohne TLS) enden
 * dauerhaft mit `TRANSPORT_NOT_SECURED`, bevor ein Geheimnis gesendet ist.
 * Zeitgrenzen des Verbindungsaufbaus und je Aufruf nennt [timeouts]; ein Ablauf zählt wie ein Verbindungsabbruch.
 * Kopplung: Die Bindung des Ziels übernimmt [timeouts] für das Schreibbudget der Provisionierung.
 * Grenze: Den Rückrufstatus (SPEC-267 Nr. 7 a)), Cipher-Suites, Gruppen und Signaturverfahren des Profils (Nr. 3 bis 6)
 * prüft bzw. stellt er nicht ein.
 * Eine vorhandene Zuordnung außerhalb der Positivliste liest er und entzieht sie nie.
 * Kopplung: Eine verlangte Zuordnung außerhalb der Positivliste ordnet er zu; die Rechtegrenze (SPEC-137 Nr. 8) prüft
 * der Aufrufer vor `apply`.
 * Grenze: Client-Rollen, Gruppen, Attribute der Abbildung, Löschen, Konten von Programmen, Selbsttest und Seiten der
 * Suche über die erste hinaus führt er nicht.
 */
class KeycloakTarget(
    private val secrets: SecretProvider,
    trustAnchors: KeyStore? = null,
    val timeouts: TargetTimeouts = TargetTimeouts(),
) : ProvisioningTarget {
    override val targetType: String = "keycloak"

    private val http: HttpClient = HttpClient.newBuilder()
        .connectTimeout(timeouts.connect)
        .followRedirects(HttpClient.Redirect.NEVER)
        .version(HttpClient.Version.HTTP_1_1)
        .sslContext(tls(trustAnchors))
        .sslParameters(
            SSLParameters().apply {
                protocols = TLS_PROTOCOLS
                endpointIdentificationAlgorithm = "HTTPS"
            },
        )
        .build()

    override fun readState(target: TargetRef, obj: TargetObject): TargetState = try {
        val call = Call(target)
        val user = find(call, obj)
        if (user == null) {
            TargetState(emptyList())
        } else {
            TargetState(listOf(observe(call, target, obj, user)))
        }
    } catch (failure: Failed) {
        TargetState(emptyList(), failure.failure)
    }

    override fun apply(command: ProvisioningCommand, session: ApplySession): ProvisioningResult = try {
        val call = Call(command.target)
        val obj = command.obj
        val externalId = when (val created = obj.externalId?.let(Created::Id) ?: create(call, obj, session)) {
            is Created.Id -> created.id
            Created.Present -> return ProvisioningResult(ProvisioningResult.Outcome.ALREADY_PRESENT)
            Created.Stopped -> return ProvisioningResult(ProvisioningResult.Outcome.STOPPED)
        }
        if (change(call, command.target, obj, externalId, session)) {
            ProvisioningResult(ProvisioningResult.Outcome.ACCEPTED, externalId)
        } else {
            ProvisioningResult(ProvisioningResult.Outcome.STOPPED, externalId)
        }
    } catch (failure: Failed) {
        ProvisioningResult(ProvisioningResult.Outcome.FAILED, failure = failure.failure)
    }

    /** Sucht über die externe Kennung, ohne Treffer über das Abgleichsmerkmal `username` (SPEC-220 Nr. 3, SPEC-450 Nr. 5). */
    private fun find(call: Call, obj: TargetObject): Found? {
        obj.externalId?.let { id ->
            val response = call.send("GET", "/users/${segment(id)}", write = false, missingIsNull = true)
            if (response != null) return Found(response as Map<*, *>, FoundBy.EXTERNAL_ID)
        }
        val username = (obj.matchValue as? TypedValue.Text)?.value ?: throw Failed(permanent("MAPPING_VIOLATION"))
        val query = "username=${URLEncoder.encode(username, Charsets.UTF_8)}&exact=true&first=0&max=$PAGE_SIZE"
        val hits = (call.send("GET", "/users?$query", write = false) as List<*>)
            .map { it as Map<*, *> }
            .filter { (it["username"] as? String).equals(username, ignoreCase = true) }
        if (hits.size > 1) throw Failed(ConnectorFailure(ErrorClass.AMBIGUOUS, "MATCH_AMBIGUOUS"))
        return hits.singleOrNull()?.let { Found(it, FoundBy.MATCH_VALUE) }
    }

    private fun observe(call: Call, target: TargetRef, obj: TargetObject, found: Found): ObservedObject {
        val id = found.user["id"] as? String ?: throw Failed(permanent("OPERATION_REJECTED"))
        val roles = realmRoles(call, id).keys.map { TargetGrant(REALM_ROLE, it) }
        val enabled = found.user["enabled"] == true
        val state = if (enabled) TargetObjectState.ACTIVE else TargetObjectState.DISABLED
        return ObservedObject(
            externalId = id,
            matchValue = (found.user["username"] as? String)?.let(TypedValue::Text),
            foundBy = found.by,
            state = state,
            assignments = roles,
            differences = differences(target, obj, state, roles),
        )
    }

    /** Differenz nach SPEC-138 Nr. 7, allein für das, was die Vorgabe verlangt, und für Zuordnungen der Positivliste. */
    private fun differences(target: TargetRef, obj: TargetObject, state: TargetObjectState, present: List<TargetGrant>): List<Difference> {
        val result = mutableListOf<Difference>()
        when (obj.state) {
            TargetObjectState.ACTIVE -> if (state != TargetObjectState.ACTIVE) result += Difference(DifferenceKind.ACTIVATE, "enabled")
            TargetObjectState.DISABLED -> if (state != TargetObjectState.DISABLED) result += Difference(DifferenceKind.DEACTIVATE, "enabled")
            else -> Unit
        }
        val desired = obj.assignments ?: return result
        val positive = target.mapping.positiveList.filter { it.kind == REALM_ROLE }.map { it.name.lowercase() }.toSet()
        val have = present.map { it.name.lowercase() }.toSet()
        val want = desired.filter { it.kind == REALM_ROLE }.map { it.name.lowercase() }.toSet()
        (have intersect positive).filter { it !in want }.sorted().forEach { result += Difference(DifferenceKind.REVOKE, it) }
        want.filter { it !in have }.sorted().forEach { result += Difference(DifferenceKind.ASSIGN, it) }
        return result
    }

    private sealed interface Created {
        data class Id(val id: String) : Created

        data object Present : Created

        data object Stopped : Created
    }

    /** Legt den Benutzer an; 409 heißt, ein Benutzer mit diesem Abgleichsmerkmal besteht schon (SPEC-450 Nr. 6 a)). */
    private fun create(call: Call, obj: TargetObject, session: ApplySession): Created {
        val username = (obj.matchValue as? TypedValue.Text)?.value ?: throw Failed(permanent("MAPPING_VIOLATION"))
        if (session.beforeWrite() == WriteDecision.STOP) return Created.Stopped
        val body = CanonicalJson.write(mapOf("username" to username, "enabled" to (obj.state != TargetObjectState.DISABLED)))
        val response = call.raw("POST", "/users", body, write = true)
        if (response.status == CONFLICT) return Created.Present
        call.check(response, write = true)
        val id = response.location.orEmpty().substringAfterLast('/')
        if (!ID.matches(id)) throw Failed(ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN))
        session.recordDelivered(id)
        return Created.Id(id)
    }

    /**
     * Deaktivieren zuerst (SPEC-220 Nr. 5), dann die Entzüge, dann Aktivieren und neue Zuordnungen (SPEC-450 Nr. 6 f));
     * `false` nach `STOP`. Weist das Ziel das Deaktivieren oder den Entzug der Rollen dauerhaft ab (SPEC-135: 403, 404
     * auf eine Definition, übrige 4xx), sendet er das andere dennoch, danach kein neues Recht, und `apply` endet mit dem
     * `reasonCode` der ersten Abweisung, bei 403 `INSUFFICIENT_RIGHTS` (SPEC-450 Nr. 6 f), SPEC-220 Nr. 5 a),
     * SPEC-137 Nr. 11 c)). Ohne Verbindung oder Anmeldung (`CREDENTIALS_INVALID`, `TRANSPORT_NOT_SECURED`, SPEC-137
     * Nr. 11 d)) und bei temporärem oder unbekanntem Ausgang bricht er ab.
     * Grenze: Die Entzüge von Realm-Rollen gehen in einem Aufruf; weist das Ziel ihn ab, bleiben alle bestehen.
     */
    private fun change(call: Call, target: TargetRef, obj: TargetObject, id: String, session: ApplySession): Boolean {
        val user = call.send("GET", "/users/${segment(id)}", write = false) as Map<*, *>
        val refused = mutableListOf<Failed>()
        var state = if (user["enabled"] == true) TargetObjectState.ACTIVE else TargetObjectState.DISABLED
        if (obj.state == TargetObjectState.DISABLED && state == TargetObjectState.ACTIVE) {
            if (session.beforeWrite() == WriteDecision.STOP) return false
            refusable(refused) { call.send("PUT", "/users/${segment(id)}", body = enabled(false), write = true) }
            state = TargetObjectState.DISABLED
        }
        val mapped = realmRoles(call, id)
        val differences = differences(target, obj, state, mapped.keys.map { TargetGrant(REALM_ROLE, it) })
        val revokes = differences.filter { it.kind == DifferenceKind.REVOKE }.map { name -> mapped.entries.first { it.key.lowercase() == name.name } }
        if (revokes.isNotEmpty()) {
            if (session.beforeWrite() == WriteDecision.STOP) return false
            refusable(refused) { call.send("DELETE", "/users/${segment(id)}/role-mappings/realm", body = roles(revokes), write = true) }
        }
        refused.firstOrNull()?.let { throw it }
        if (differences.any { it.kind == DifferenceKind.ACTIVATE }) {
            if (session.beforeWrite() == WriteDecision.STOP) return false
            call.send("PUT", "/users/${segment(id)}", body = enabled(true), write = true)
        }
        val assigns = differences.filter { it.kind == DifferenceKind.ASSIGN }.map { it.name }
        if (assigns.isNotEmpty()) {
            val available = (call.send("GET", "/users/${segment(id)}/role-mappings/realm/available", write = false) as List<*>)
                .map { it as Map<*, *> }
                .associateBy { (it["name"] as? String).orEmpty().lowercase() }
            val wanted = assigns.map { name -> available[name] ?: throw Failed(permanent("TARGET_DEFINITION_MISSING")) }
            if (session.beforeWrite() == WriteDecision.STOP) return false
            call.send("POST", "/users/${segment(id)}/role-mappings/realm", body = roles(wanted.map { (it["name"] as String) to it }), write = true)
        }
        return true
    }

    /** Ein Entzug, dessen dauerhafte Abweisung durch das Ziel in [refused] landet; jeder andere Fehler bricht ab. */
    private inline fun refusable(refused: MutableList<Failed>, write: () -> Unit) {
        try {
            write()
        } catch (failure: Failed) {
            if (failure.failure.errorClass != ErrorClass.PERMANENT || failure.failure.reasonCode in NOT_REJECTIONS) throw failure
            refused += failure
        }
    }

    private fun enabled(value: Boolean): String = CanonicalJson.write(mapOf("enabled" to value))

    /** Unmittelbare Realm-Rollen des Benutzers ohne die Standard-Rolle `default-roles-<realm>` (SPEC-220 Nr. 6 a)). */
    private fun realmRoles(call: Call, id: String): Map<String, Map<*, *>> {
        val standard = "default-roles-${call.realm}".lowercase()
        return (call.send("GET", "/users/${segment(id)}/role-mappings/realm", write = false) as List<*>)
            .map { it as Map<*, *> }
            .filter { (it["name"] as? String)?.lowercase() != standard }
            .associateBy { it["name"] as? String ?: throw Failed(permanent("OPERATION_REJECTED")) }
    }

    private fun roles(roles: List<Map.Entry<String, Map<*, *>>>): String = roles(roles.map { it.key to it.value })

    @JvmName("rolePairs")
    private fun roles(roles: List<Pair<String, Map<*, *>>>): String =
        CanonicalJson.write(roles.map { (name, role) -> mapOf("id" to (role["id"] as? String), "name" to name) })

    private fun segment(id: String): String {
        if (!ID.matches(id)) throw Failed(permanent("OPERATION_REJECTED"))
        return id
    }

    private data class Found(val user: Map<*, *>, val by: FoundBy)

    /** Ein Aufruf von `readState` oder `apply`: Gegenstelle, Realm und das Token dieses Aufrufs. */
    private inner class Call(target: TargetRef) {
        val realm: String = target.mapping.scope["realm"]?.singleOrNull()?.takeIf { REALM.matches(it) && !it.equals("master", true) }
            ?: throw Failed(permanent("MAPPING_VIOLATION"))
        private val endpoint = target.access.endpoints.singleOrNull()?.also {
            if (!it.scheme.equals("https", ignoreCase = true)) throw Failed(permanent("TRANSPORT_NOT_SECURED"))
        } ?: throw Failed(permanent("MAPPING_VIOLATION"))
        private val base = URI("https://${endpoint.host}:${endpoint.port}")
        private val secretRef = target.access.secretRefs.singleOrNull() ?: throw Failed(permanent("MAPPING_VIOLATION"))
        private var token: String? = null

        /** Ruft auf und liest die Antwort als JSON; `missingIsNull` liefert bei 404 `null`. */
        fun send(method: String, path: String, write: Boolean, body: String? = null, missingIsNull: Boolean = false): Any? {
            val response = raw(method, path, body, write)
            if (missingIsNull && response.status == NOT_FOUND) return null
            check(response, write)
            return if (response.body.isBlank()) null else parse(response.body)
        }

        fun check(response: Response, write: Boolean) {
            val status = response.status
            if (status in 200..299) return
            throw Failed(
                when {
                    status == TOO_MANY_REQUESTS -> ConnectorFailure(ErrorClass.RETRYABLE, retryAfter = response.retryAfter)
                    status >= 500 -> ConnectorFailure(if (write) ErrorClass.OUTCOME_UNKNOWN else ErrorClass.RETRYABLE)
                    status == UNAUTHORIZED -> permanent("CREDENTIALS_INVALID")
                    status == FORBIDDEN -> permanent(INSUFFICIENT_RIGHTS)
                    status == NOT_FOUND -> permanent("TARGET_DEFINITION_MISSING")
                    else -> permanent("OPERATION_REJECTED")
                },
            )
        }

        /** Ein Aufruf der Admin API; bei 401 einmal mit neuem Token wiederholt (SPEC-135). */
        fun raw(method: String, path: String, body: String?, write: Boolean): Response {
            val first = exchange(method, path, body, write, token ?: fetchToken())
            if (first.status != UNAUTHORIZED) return first
            return exchange(method, path, body, write, fetchToken())
        }

        private fun exchange(method: String, path: String, body: String?, write: Boolean, bearer: String): Response {
            val request = HttpRequest.newBuilder(base.resolve("/admin/realms/$realm$path"))
                .timeout(timeouts.request)
                .header("Authorization", "Bearer $bearer")
                .header("Accept", "application/json")
                .apply {
                    if (body == null) {
                        method(method, HttpRequest.BodyPublishers.noBody())
                    } else {
                        header("Content-Type", "application/json")
                        method(method, HttpRequest.BodyPublishers.ofString(body))
                    }
                }
                .build()
            return transmit(request, write)
        }

        private fun fetchToken(): String {
            val credentials = secrets.resolve(secretRef) as? SecretValue.ClientCredentials
                ?: throw Failed(permanent("CREDENTIALS_INVALID"))
            val form = "grant_type=client_credentials" +
                "&client_id=${URLEncoder.encode(credentials.clientId, Charsets.UTF_8)}" +
                "&client_secret=${URLEncoder.encode(credentials.clientSecret, Charsets.UTF_8)}"
            val request = HttpRequest.newBuilder(base.resolve("/realms/$realm/protocol/openid-connect/token"))
                .timeout(timeouts.request)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build()
            val response = transmit(request, write = false)
            if (response.status == UNAUTHORIZED || response.status == BAD_REQUEST) throw Failed(permanent("CREDENTIALS_INVALID"))
            check(response, write = false)
            val issued = (parse(response.body) as? Map<*, *>)?.get("access_token") as? String
                ?: throw Failed(permanent("CREDENTIALS_INVALID"))
            token = issued
            return issued
        }

        /** Timeout und Verbindungsabbruch: bei einem schreibenden Aufruf unbekannter Ausgang, sonst ohne Zielwirkung. */
        private fun transmit(request: HttpRequest, write: Boolean): Response = try {
            val response = http.send(request, HttpResponse.BodyHandlers.ofInputStream())
            val bytes = response.body().use { it.readNBytes(MAX_BODY + 1) }
            if (bytes.size > MAX_BODY) throw Failed(permanent("OPERATION_REJECTED"))
            Response(
                response.statusCode(),
                String(bytes, Charsets.UTF_8),
                response.headers().firstValue("Location").orElse(null),
                response.headers().firstValue("Retry-After").orElse(null)
                    ?.toLongOrNull()?.takeIf { it >= 0 }?.let(Duration::ofSeconds),
            )
        } catch (failure: SSLException) {
            throw Failed(permanent("TRANSPORT_NOT_SECURED"))
        } catch (failure: IOException) {
            throw Failed(ConnectorFailure(if (write) ErrorClass.OUTCOME_UNKNOWN else ErrorClass.RETRYABLE))
        } catch (failure: InterruptedException) {
            Thread.currentThread().interrupt()
            throw Failed(ConnectorFailure(if (write) ErrorClass.OUTCOME_UNKNOWN else ErrorClass.RETRYABLE))
        }
    }

    private fun parse(text: String): Any? = try {
        JsonReader.read(text)
    } catch (failure: IllegalArgumentException) {
        throw Failed(permanent("OPERATION_REJECTED"))
    }

    /** Antwort des Ziels mit höchstens [MAX_BODY] Bytes Text. */
    private class Response(val status: Int, val body: String, val location: String?, val retryAfter: Duration?)

    /** Fehler des Ziels als Wert; die Meldung nennt keinen Inhalt der Antwort. */
    private class Failed(val failure: ConnectorFailure) : RuntimeException(failure.errorClass.name, null, false, false)

    companion object {
        const val REALM_ROLE = "REALM_ROLE"
        private const val INSUFFICIENT_RIGHTS = "INSUFFICIENT_RIGHTS"

        /** Dauerhafte Fehler, die keine Abweisung eines Entzugs durch das Ziel sind (SPEC-137 Nr. 11 d)). */
        private val NOT_REJECTIONS = setOf("CREDENTIALS_INVALID", "TRANSPORT_NOT_SECURED")

        /** `TARGET_READ_PAGE_SIZE` (SPEC-160). */
        const val PAGE_SIZE = 100

        private const val MAX_BODY = 4 * 1024 * 1024

        /** TLS 1.3 bevorzugt, TLS 1.2 als Untergrenze `TRANSPORT_TLS_MIN_VERSION` (SPEC-267 Nr. 2). */
        private val TLS_PROTOCOLS = arrayOf("TLSv1.3", "TLSv1.2")
        private const val BAD_REQUEST = 400
        private const val UNAUTHORIZED = 401
        private const val FORBIDDEN = 403
        private const val NOT_FOUND = 404
        private const val CONFLICT = 409
        private const val TOO_MANY_REQUESTS = 429
        private val ID = Regex("[A-Za-z0-9-]{1,64}")
        private val REALM = Regex("[A-Za-z0-9._-]{1,255}")

        private fun permanent(reasonCode: String) = ConnectorFailure(ErrorClass.PERMANENT, reasonCode)

        /** TLS-Kontext mit dem Trust-Manager `PKIX` über [anchors]; ohne Anker die der Plattform. */
        private fun tls(anchors: KeyStore?): SSLContext {
            val trust = TrustManagerFactory.getInstance("PKIX").apply { init(anchors) }
            return SSLContext.getInstance("TLS").apply { init(null, trust.trustManagers, null) }
        }
    }
}
