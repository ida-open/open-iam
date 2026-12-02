package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.CreationProof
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
import java.security.SecureRandom
import java.time.Duration
import java.util.HexFormat
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLException
import javax.net.ssl.SSLParameters
import javax.net.ssl.TrustManagerFactory

/**
 * Keycloak als Provisionierungsziel (SPEC-220) über die Admin-REST-API, in der Teilmenge des Wegs: Benutzer suchen,
 * lesen, anlegen, aktivieren bzw. deaktivieren; Realm-Rollen, Client-Rollen und Gruppen eines Benutzers lesen, zuordnen und
 * entziehen (Arten nach SPEC-452 Nr. 3; Aufrufe in [UserGrants]). Die
 * Zugangsdaten löst er je Aufruf von `readState` und `apply` über [SecretProvider] auf und hält sie nicht darüber hinaus
 * (SPEC-095 f)). Antworten klassifiziert er nach SPEC-135; eine 2xx-Antwort ist kein Erfolgsnachweis.
 * Transport (SPEC-141 Nr. 3): allein `https` mit TLS 1.3 oder 1.2. Kette und Servernamen prüft der Trust-Manager `PKIX`,
 * den der Connector aus [trustAnchors] baut, ohne Angabe aus den Ankern der Plattform; Servernamen nach RFC 6125 über
 * die Kennung `HTTPS` (SPEC-267 Nr. 7). Einen Trust-Manager, Kontext oder eine Socket-Fabrik nimmt er nicht entgegen
 * (SPEC-267 Nr. 11 e)). Ein anderes Schema und jeder TLS-Fehler (`SSLException`, auch eine Gegenstelle ohne TLS) enden
 * dauerhaft mit `TRANSPORT_NOT_SECURED`, bevor ein Geheimnis gesendet ist. Einer Weiterleitung (3xx) folgt er nie,
 * auch nicht beim Token: Ein Ort, dessen Server nicht als dieser feststeht (Host, bei `https` Port), ergibt dauerhaft
 * `SCOPE_VIOLATION`, auch bei zugleich niedrigerer Transportsicherheit, ein Ort ohne `https` auf demselben Host
 * `TRANSPORT_NOT_SECURED`, ein Ort am selben Server, ohne Autorität oder ohne `Location` `OPERATION_REJECTED`
 * (SPEC-141 Nr. 5).
 * Zeitgrenzen des Verbindungsaufbaus und je Aufruf nennt [timeouts]; ein Ablauf zählt wie ein Verbindungsabbruch.
 * Kopplung: Die Bindung des Ziels übernimmt [timeouts] für das Schreibbudget der Provisionierung.
 * Grenze: Den Rückrufstatus (SPEC-267 Nr. 7 a)), Cipher-Suites, Gruppen und Signaturverfahren des Profils (Nr. 3 bis 6)
 * prüft bzw. stellt er nicht ein.
 * Eine vorhandene Zuordnung außerhalb der Positivliste liest er und entzieht sie nie.
 * Kopplung: Eine verlangte Zuordnung außerhalb der Positivliste ordnet er zu; die Rechtegrenze (SPEC-137 Nr. 8) prüft
 * der Aufrufer vor `apply`. Eine verlangte Zuordnung der Positivliste in einer Art, die das Ziel nicht kennt, und die
 * Standard-Rolle `default-roles-<realm>` ordnet er nie zu (SPEC-220 Nr. 6 a)): Nach den Entzügen endet der Aufruf mit
 * `MAPPING_VIOLATION`, ohne Entzug schon das Lesen.
 * Konten von Programmen: Einen Benutzer, dessen Abgleichswert mit `service-account-` beginnt (ohne Groß-/Kleinschreibung),
 * legt er nie an (SPEC-220 Nr. 8 c)); `apply` endet vor jedem Aufruf mit `MAPPING_VIOLATION`.
 * Eigentumsnachweis (SPEC-365 Nr. 3 c)): Vor dem Anlegen wählt er ein Kennzeichen mit 128 Bit Zufall, meldet es mit
 * `recordCreation`, schreibt es als Benutzerattribut in das Feld `ownershipMarker` der Abbildung und liest es in
 * `ObservedObject.marker`. Das Feld muss im User Profile des Realms stehen (Betreiberpflicht); ohne `ownershipMarker`
 * legt er nichts an (`MAPPING_VIOLATION`).
 * Grenze: Attribute der Abbildung, Löschen, Konten von Programmen über das Verbot der Anlage hinaus, Selbsttest und Seiten
 * der Suche über die erste hinaus führt er nicht.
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
        val externalId = when (val created = obj.externalId?.let(Created::Id) ?: create(call, command.target, obj, session)) {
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
        val hit = hits.singleOrNull() ?: return null
        val id = hit["id"] as? String ?: throw Failed(permanent("OPERATION_REJECTED"))
        return Found(call.send("GET", "/users/${segment(id)}", write = false) as Map<*, *>, FoundBy.MATCH_VALUE)
    }

    private fun observe(call: Call, target: TargetRef, obj: TargetObject, found: Found): ObservedObject {
        val id = found.user["id"] as? String ?: throw Failed(permanent("OPERATION_REJECTED"))
        val snapshot = UserGrants(call, id).read(UserGrants.clients(target.mapping.positiveList))
        val enabled = found.user["enabled"] == true
        val state = if (enabled) TargetObjectState.ACTIVE else TargetObjectState.DISABLED
        val differences = differences(obj, state, UserGrants.plan(call.realm, target.mapping.positiveList, obj.assignments, snapshot))
        return ObservedObject(
            externalId = id,
            matchValue = (found.user["username"] as? String)?.let(TypedValue::Text),
            foundBy = found.by,
            state = state,
            assignments = snapshot.held.map { it.grant },
            differences = differences,
            marker = markerField(target)?.let { field -> (found.user["attributes"] as? Map<*, *>)?.get(field) }
                ?.let { (it as? List<*>)?.firstOrNull() as? String },
        )
    }

    /** Das Feld des Kennzeichens aus der Abbildung (SPEC-452 Nr. 2 c)). */
    private fun markerField(target: TargetRef): String? = target.mapping.objects.firstOrNull()?.ownershipMarker

    /**
     * Differenz nach SPEC-138 Nr. 7, allein für das, was die Vorgabe verlangt, und für Zuordnungen der Positivliste. Gibt es
     * einen Grund, aus dem der Teil ohne Entzüge nicht gelingt ([GrantPlan.blocked]), nennt sie allein die Entzüge, damit
     * `apply` sie ausführt (SPEC-220 Nr. 5 b)); gibt es keinen, scheitert das Lesen mit diesem Grund.
     */
    private fun differences(obj: TargetObject, state: TargetObjectState, plan: GrantPlan): List<Difference> {
        val result = mutableListOf<Difference>()
        when (obj.state) {
            TargetObjectState.ACTIVE -> if (state != TargetObjectState.ACTIVE && plan.blocked == null) result += Difference(DifferenceKind.ACTIVATE, "enabled")
            TargetObjectState.DISABLED -> if (state != TargetObjectState.DISABLED) result += Difference(DifferenceKind.DEACTIVATE, "enabled")
            else -> Unit
        }
        result += plan.differences
        if (plan.blocked != null && result.isEmpty()) throw plan.blocked
        return result
    }

    private sealed interface Created {
        data class Id(val id: String) : Created

        data object Present : Created

        data object Stopped : Created
    }

    /**
     * Legt den Benutzer an; 409 heißt, ein Benutzer mit diesem Abgleichsmerkmal besteht schon (SPEC-450 Nr. 6 a)). Das
     * Kennzeichen ist das des Nachweises, den das Framework aus einem früheren Versuch zurückgibt, sonst ein neues.
     */
    private fun create(call: Call, target: TargetRef, obj: TargetObject, session: ApplySession): Created {
        val username = (obj.matchValue as? TypedValue.Text)?.value ?: throw Failed(permanent("MAPPING_VIOLATION"))
        if (username.startsWith(SERVICE_ACCOUNT_PREFIX, ignoreCase = true)) throw Failed(permanent("MAPPING_VIOLATION"))
        val field = markerField(target) ?: throw Failed(permanent("MAPPING_VIOLATION"))
        val marker = obj.creation.firstOrNull()?.marker ?: newMarker().also { session.recordCreation(CreationProof(it)) }
        if (session.beforeWrite() == WriteDecision.STOP) return Created.Stopped
        val body = CanonicalJson.write(
            mapOf("username" to username, "enabled" to (obj.state != TargetObjectState.DISABLED), "attributes" to mapOf(field to listOf(marker))),
        )
        val response = call.raw("POST", "/users", body, write = true)
        if (response.status == CONFLICT) return Created.Present
        call.check(response, write = true)
        val id = response.location.orEmpty().substringAfterLast('/')
        if (!ID.matches(id)) throw Failed(ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN))
        session.recordDelivered(id)
        return Created.Id(id)
    }

    private fun newMarker(): String = HexFormat.of().formatHex(ByteArray(MARKER_BYTES).also(random::nextBytes))

    /**
     * Deaktivieren zuerst (SPEC-220 Nr. 5), dann die Entzüge, dann Aktivieren und neue Zuordnungen (SPEC-450 Nr. 6 f));
     * `false` nach `STOP`. Jeder schreibende Aufruf geht über `beforeWrite`, auch der Entzug nach einem Fehler. Weist das
     * Ziel das Deaktivieren oder einen Entzug dauerhaft ab (SPEC-135: 403, 404 auf eine Definition, übrige 4xx) oder geht
     * er mit unbekanntem Ausgang aus (5xx, Zeitüberschreitung), sendet er die übrigen Entzüge dennoch, danach kein neues
     * Recht, und `apply` endet mit dem Fehler des ersten Entzugs, der nicht dauerhaft ausging, sonst mit dem `reasonCode`
     * der ersten Abweisung, bei 403 `INSUFFICIENT_RIGHTS` (SPEC-450 Nr. 6 f), SPEC-220 Nr. 5 a), SPEC-137 Nr. 11 c)). Ohne
     * Verbindung oder Anmeldung (`CREDENTIALS_INVALID`, `TRANSPORT_NOT_SECURED`, SPEC-137 Nr. 11 d)) bricht er ab; 429
     * zählt als vorübergehend (SPEC-220 Nr. 5 c)). Scheitert das Lesen der Zuordnungen danach vorübergehend, endet er mit
     * diesem Fehler, nicht mit einer Abweisung. Hindert die Vorgabe ein Grund außer den Entzügen ([GrantPlan.blocked]), endet er nach den Entzügen mit `ACCEPTED`: das
     * Lesen danach zeigt die Entzüge und scheitert dann mit diesem Grund.
     * Grenze: Die Entzüge von Realm-Rollen und die je Client gehen in einem Aufruf; weist das Ziel ihn ab, bleiben alle
     * bestehen. Hat ein Entzug unbekannten Ausgang, liest erst der nächste Versuch.
     */
    private fun change(call: Call, target: TargetRef, obj: TargetObject, id: String, session: ApplySession): Boolean {
        val user = call.send("GET", "/users/${segment(id)}", write = false) as Map<*, *>
        val failures = Collected()
        var state = if (user["enabled"] == true) TargetObjectState.ACTIVE else TargetObjectState.DISABLED
        if (obj.state == TargetObjectState.DISABLED && state == TargetObjectState.ACTIVE) {
            if (session.beforeWrite() == WriteDecision.STOP) return false
            failures.attempt { call.send("PUT", "/users/${segment(id)}", body = enabled(false), write = true) }
            state = TargetObjectState.DISABLED
        }
        val grants = UserGrants(call, id)
        val positive = target.mapping.positiveList
        val plan = try {
            UserGrants.plan(call.realm, positive, obj.assignments, grants.read(UserGrants.clients(positive)))
        } catch (failure: Failed) {
            throw failures.outcome(failure)
        }
        for (revoke in grants.revokeWrites(plan.revokes)) {
            if (session.beforeWrite() == WriteDecision.STOP) return false
            failures.attempt { call.send(revoke.method, revoke.path, body = revoke.body, write = true) }
        }
        failures.outcome()?.let { throw it }
        return plan.blocked != null || grow(call, grants, plan, id, obj.state == TargetObjectState.ACTIVE && state != TargetObjectState.ACTIVE, session)
    }

    /** Das Aktivieren und die neuen Zuordnungen, erst nach allen Entzügen (SPEC-137 Nr. 11 e)); `false` nach `STOP`. */
    private fun grow(call: Call, grants: UserGrants, plan: GrantPlan, id: String, activate: Boolean, session: ApplySession): Boolean {
        if (activate) {
            if (session.beforeWrite() == WriteDecision.STOP) return false
            call.send("PUT", "/users/${segment(id)}", body = enabled(true), write = true)
        }
        for (assign in grants.assignWrites(plan.assigns)) {
            if (session.beforeWrite() == WriteDecision.STOP) return false
            call.send(assign.method, assign.path, body = assign.body, write = true)
        }
        return true
    }

    /**
     * Fehler der Entzüge eines Aufrufs. Eine dauerhafte Abweisung durch das Ziel und ein unbekannter Ausgang werden
     * gesammelt; jeder andere Fehler bricht ab.
     */
    private class Collected {
        private val items = mutableListOf<Failed>()

        inline fun attempt(write: () -> Unit) {
            try {
                write()
            } catch (failure: Failed) {
                val error = failure.failure
                val rejected = error.errorClass == ErrorClass.PERMANENT && error.reasonCode !in NOT_REJECTIONS
                if (!rejected && error.errorClass !in TEMPORARY) throw failure
                items += failure
            }
        }

        /** Der erste Fehler, der nicht dauerhaft war (der Auftrag wiederholt), sonst die erste Abweisung. */
        fun outcome(): Failed? = items.firstOrNull { it.failure.errorClass != ErrorClass.PERMANENT } ?: items.firstOrNull()

        /** Wie [outcome], mit [read], dem Fehler des Lesens vor den Entzügen als letztem Eintrag: Er hält einen Auftrag offen. */
        fun outcome(read: Failed): Failed {
            items += read
            return checkNotNull(outcome())
        }
    }

    private fun enabled(value: Boolean): String = CanonicalJson.write(mapOf("enabled" to value))

    private data class Found(val user: Map<*, *>, val by: FoundBy)

    /** Ein Aufruf von `readState` oder `apply`: Gegenstelle, Realm und das Token dieses Aufrufs. */
    private inner class Call(target: TargetRef) : Admin {
        override val realm: String = target.mapping.scope["realm"]?.singleOrNull()?.takeIf { REALM.matches(it) && !it.equals("master", true) }
            ?: throw Failed(permanent("MAPPING_VIOLATION"))
        private val endpoint = target.access.endpoints.singleOrNull()?.also {
            if (!it.scheme.equals("https", ignoreCase = true)) throw Failed(permanent("TRANSPORT_NOT_SECURED"))
        } ?: throw Failed(permanent("MAPPING_VIOLATION"))
        private val base = URI("https://${endpoint.host}:${endpoint.port}")
        private val secretRef = target.access.secretRefs.singleOrNull() ?: throw Failed(permanent("MAPPING_VIOLATION"))
        private var token: String? = null

        /** Ruft auf und liest die Antwort als JSON; `missingIsNull` liefert bei 404 `null`. */
        override fun send(method: String, path: String, write: Boolean, body: String?, missingIsNull: Boolean): Any? {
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
                    status in REDIRECTS -> permanent(redirectReason(response.location))
                    status == TOO_MANY_REQUESTS -> ConnectorFailure(ErrorClass.RETRYABLE, retryAfter = response.retryAfter)
                    status >= 500 -> ConnectorFailure(if (write) ErrorClass.OUTCOME_UNKNOWN else ErrorClass.RETRYABLE)
                    status == UNAUTHORIZED -> permanent("CREDENTIALS_INVALID")
                    status == FORBIDDEN -> permanent(INSUFFICIENT_RIGHTS)
                    status == NOT_FOUND -> permanent("TARGET_DEFINITION_MISSING")
                    else -> permanent("OPERATION_REJECTED")
                },
            )
        }

        /**
         * Grund-Code einer Weiterleitung nach [location] (SPEC-141 Nr. 5), die der Connector nie folgt. Der Server des Ortes
         * ist die Autorität nach `//`, im Text gelesen: Ein Ort, dessen Autorität nicht als dieser Server feststeht (anderer
         * Host, bei `https` anderer Port, Rückwärtsschrägstrich, Port ohne Zahl), ist `SCOPE_VIOLATION`; ein Ort ohne
         * `https` auf demselben Host `TRANSPORT_NOT_SECURED`. Ein Ort ohne Autorität (relativ, ohne `Location`, ohne Host)
         * und ein Ort am selben Server ergeben `OPERATION_REJECTED`.
         */
        private fun redirectReason(location: String?): String {
            val match = location?.let { LOCATION.find(it.trim()) } ?: return "OPERATION_REJECTED"
            val authority = match.groupValues[2]
            if (authority.isEmpty()) return "OPERATION_REJECTED"
            val secure = match.groupValues[1].ifEmpty { "https" }.equals("https", ignoreCase = true)
            return when {
                !sameServer(authority, secure) -> "SCOPE_VIOLATION"
                !secure -> "TRANSPORT_NOT_SECURED"
                else -> "OPERATION_REJECTED"
            }
        }

        /** Die Autorität [authority] nennt den Host dieses Aufrufs und, wenn [secure], dessen Port (`https` ohne Port: 443). */
        private fun sameServer(authority: String, secure: Boolean): Boolean {
            if ('\\' in authority) return false
            val hostPort = authority.substringAfterLast('@')
            val closing = hostPort.indexOf(']')
            val split = if (hostPort.startsWith("[") && closing > 0) closing + 1 else hostPort.lastIndexOf(':').takeIf { it >= 0 } ?: hostPort.length
            val host = hostPort.substring(0, split).removeSurrounding("[", "]").trimEnd('.')
            val port = hostPort.substring(split).removePrefix(":").let { if (it.isEmpty()) HTTPS_PORT else it.toIntOrNull() }
            return host.equals(endpoint.host.removeSurrounding("[", "]").trimEnd('.'), ignoreCase = true) &&
                (!secure || port == endpoint.port)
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

    companion object {
        const val REALM_ROLE = "REALM_ROLE"
        const val CLIENT_ROLE = "CLIENT_ROLE"
        const val GROUP = "GROUP"
        private const val INSUFFICIENT_RIGHTS = "INSUFFICIENT_RIGHTS"

        /** Dauerhafte Fehler, die keine Abweisung eines Entzugs durch das Ziel sind (SPEC-137 Nr. 11 d)). */
        private val NOT_REJECTIONS = setOf("CREDENTIALS_INVALID", "TRANSPORT_NOT_SECURED")

        /** Fehlerklassen eines schreibenden Aufrufs, nach denen die übrigen Entzüge dennoch gesendet werden (SPEC-137 Nr. 11 c) (2)). */
        private val TEMPORARY = setOf(ErrorClass.OUTCOME_UNKNOWN, ErrorClass.RETRYABLE)

        /** `TARGET_READ_PAGE_SIZE` (SPEC-160). */
        const val PAGE_SIZE = 100

        private const val MAX_BODY = 4 * 1024 * 1024

        /** 128 Bit Zufall für das Kennzeichen der Anlage (SPEC-365 Nr. 3 c)). */
        private const val MARKER_BYTES = 16
        private val random = SecureRandom()

        /** TLS 1.3 bevorzugt, TLS 1.2 als Untergrenze `TRANSPORT_TLS_MIN_VERSION` (SPEC-267 Nr. 2). */
        private val TLS_PROTOCOLS = arrayOf("TLSv1.3", "TLSv1.2")
        private const val BAD_REQUEST = 400
        private const val UNAUTHORIZED = 401
        private const val FORBIDDEN = 403
        private const val NOT_FOUND = 404
        private const val CONFLICT = 409
        private const val HTTPS_PORT = 443

        /** Schema (leer bei `//`) und Autorität eines Ortes mit Autorität. */
        private val LOCATION = Regex("^(?:([A-Za-z][A-Za-z0-9+.-]*):)?//([^/?#]*)")

        /** Die Weiterleitungen, die ein Ort im Header `Location` benennt. */
        private val REDIRECTS = setOf(301, 302, 303, 307, 308)

        /** Namensanfang eines Service-Accounts (SPEC-220 Nr. 8 a)). */
        private const val SERVICE_ACCOUNT_PREFIX = "service-account-"
        private const val TOO_MANY_REQUESTS = 429
        private val ID = Regex("[A-Za-z0-9-]{1,64}")
        private val REALM = Regex("[A-Za-z0-9._-]{1,255}")

        /** TLS-Kontext mit dem Trust-Manager `PKIX` über [anchors]; ohne Anker die der Plattform. */
        private fun tls(anchors: KeyStore?): SSLContext {
            val trust = TrustManagerFactory.getInstance("PKIX").apply { init(anchors) }
            return SSLContext.getInstance("TLS").apply { init(null, trust.trustManagers, null) }
        }
    }
}
