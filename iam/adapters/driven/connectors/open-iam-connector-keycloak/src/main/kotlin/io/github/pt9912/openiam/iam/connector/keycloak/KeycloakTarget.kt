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
import io.github.pt9912.openiam.iam.api.MatchKeyResult
import io.github.pt9912.openiam.iam.api.ObjectMapping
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
import java.text.Normalizer
import java.time.Duration
import java.util.HexFormat
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLException
import javax.net.ssl.SSLParameters

/**
 * Keycloak als Provisionierungsziel (SPEC-220) über die Admin-REST-API, in der Teilmenge des Wegs: Benutzer suchen,
 * lesen, anlegen, aktivieren bzw. deaktivieren; Realm-Rollen, Client-Rollen und Gruppen eines Benutzers lesen, zuordnen
 * und entziehen (Arten nach SPEC-452 Nr. 3; Aufrufe in [UserGrants]). Die
 * Zugangsdaten löst er je Aufruf von `readState` und `apply` über [SecretProvider] auf und hält sie nicht darüber
 * hinaus (SPEC-095 f)). Antworten klassifiziert er nach SPEC-135; eine 2xx-Antwort ist kein Erfolgsnachweis.
 * Transport (SPEC-141 Nr. 3): allein `https` mit TLS 1.3 oder 1.2. Kette, Rückrufstatus und Servernamen prüft der
 * Trust-Manager `PKIX`, den der Connector aus [trustAnchors] baut, ohne Angabe aus den Ankern der Plattform;
 * Servernamen nach RFC 6125 über die Kennung `HTTPS` (SPEC-267 Nr. 7). Den Rückrufstatus jedes Zertifikats im Pfad
 * ermittelt der `PKIXRevocationChecker` der Plattform (gestapelte OCSP-Antwort, dann OCSP, dann Sperrliste); ist er
 * nicht ermittelbar, gilt die Gegenstelle als nicht abgesichert. [revocation] ist `REQUIRE` (SPEC-293); mit `OFF`
 * entfällt allein der Rückruf. Einen Trust-Manager, Kontext oder eine Socket-Fabrik nimmt er nicht entgegen
 * (SPEC-267 Nr. 11 e)). Ein anderes Schema und jeder TLS-Fehler (`SSLException`, auch eine Gegenstelle ohne TLS) enden
 * dauerhaft mit `TRANSPORT_NOT_SECURED`, bevor ein Geheimnis gesendet ist. Einer Weiterleitung (3xx) folgt er nie,
 * auch nicht beim Token: Ein Ort, dessen Server nicht als dieser feststeht (Host, bei `https` Port), ergibt dauerhaft
 * `SCOPE_VIOLATION`, auch bei zugleich niedrigerer Transportsicherheit, ein Ort ohne `https` auf demselben Host
 * `TRANSPORT_NOT_SECURED`, ein Ort am selben Server, ohne Autorität oder ohne `Location` `OPERATION_REJECTED`
 * (SPEC-141 Nr. 5).
 * Zeitgrenzen des Verbindungsaufbaus und je Aufruf nennt [timeouts]; ein Ablauf zählt wie ein Verbindungsabbruch.
 * Kopplung: Die Bindung des Ziels übernimmt [timeouts] für das Schreibbudget der Provisionierung.
 * Grenze: Cipher-Suites, Gruppen und Signaturverfahren des Profils (SPEC-267 Nr. 3 bis 6) stellt er nicht ein. Ein
 * Zertifikat, das selbst Vertrauensanker ist, prüft die Plattform ohne Pfad und damit ohne Rückruf.
 * Die Abfragen der Statusdienste laufen im Handshake und zählen zu [timeouts]: Läuft eine Zeitgrenze ab, bevor ein
 * Status vorliegt, endet ein lesender Aufruf als `RETRYABLE`, ein schreibender als `OUTCOME_UNKNOWN` (`transmit`), je
 * ohne dass ein Geheimnis gesendet ist; die Fälle prüfen den lesenden Aufruf. Die Plattform wartet je
 * Abfrage 15 s; bleibt ein Statusdienst darüber hinaus ohne Antwort und lassen [timeouts] es zu, ist es
 * `TRANSPORT_NOT_SECURED`.
 * Die Keycloak-E2E (`make keycloak-e2e-embedded`) üben die Rückrufprüfung nicht aus: Die Testinstanz ist
 * selbstsigniert und zugleich Anker. Die Namensprüfung führt der `HttpClient` der Plattform aus,
 * unabhängig von [revocation]; kein Fall hält sie allein über `endpointIdentificationAlgorithm`.
 * Grenze: `OFF` am Konstruktor ist ohne Begründung, Audit-Ereignis und Eintrag in `tlsDeviations` setzbar; den Weg
 * nach SPEC-267 Nr. 11 b) bis f) trägt der Connector nicht (Träger: `wave-006-adapter`). Eine gestapelte OCSP-Antwort
 * wertet die Plattform, kein Fall hält es (Trigger: ein Ziel mit Stapling ist im Einsatz oder der erste Pflichtfall
 * dazu). Ein Anker-Speicher ohne Zertifikat und eine Plattform ohne Anker lassen den Konstruktor bei `REQUIRE` mit
 * `InvalidAlgorithmParameterException` enden (fail-closed beim Bauen), bei `OFF` baut er; die Spezifikation legt keine
 * Meldung fest (Trigger: ein Betreiber braucht eine Konfigurationsmeldung statt der JDK-Ausnahme, dann eine Zeile in
 * der Spezifikation).
 * Eine vorhandene Zuordnung außerhalb der Positivliste liest er und entzieht sie nie.
 * Kopplung: Eine verlangte Zuordnung außerhalb der Positivliste ordnet er zu; die Rechtegrenze (SPEC-137 Nr. 8) prüft
 * der Aufrufer vor `apply`. Eine verlangte Zuordnung der Positivliste in einer Art, die das Ziel nicht kennt, und die
 * Standard-Rolle ordnet er nie zu (SPEC-220 Nr. 6 a)): Nach den Entzügen endet der Aufruf mit `MAPPING_VIOLATION`, ohne
 * Entzug schon das Lesen. Standard-Rolle ist jede Realm-Rolle unter `default-roles-` und einer Kleinschreibung des
 * Realms ohne Sprache, unter Türkisch oder unter Litauisch; gehalten liefert er sie nicht und entzieht sie nie.
 * Name des Realms (SPEC-220 Nr. 1 c)): Angenommen ist genau ein Name, den [realmName] zulässt. Einen Namen, den
 * [realmName] nicht zulässt, darunter jeden, dessen Vergleichsform sich als `master` lesen lässt (Nr. 1 a), Nr. 1 c)
 * (1)), und keinen oder mehr als einen Namen weisen `readState` und `apply` dauerhaft mit `MAPPING_VIOLATION` ab, ohne
 * Aufruf am Ziel und ohne Token. Admin API und Token-Endpunkt erreicht er unter dem Segment aus [pathSegment].
 * Grenze: [readsAsMaster].
 * Konten von Programmen: Einen Benutzer, dessen Abgleichswert mit `service-account-` beginnt (ohne
 * Groß-/Kleinschreibung), legt er nie an (SPEC-220 Nr. 8 c)); `apply` endet vor jedem Aufruf mit `MAPPING_VIOLATION`.
 * Ist der Abgleichswert ohne Groß-/Kleinschreibung `service-account-` und die `clientId` der Zugangsdaten dieses
 * Aufrufs, endet `apply` mit `PRIVILEGE_EXCEEDED`, ohne Token und ohne Aufruf (Nr. 8 f), Nr. 9 h)).
 * Ohne `externalId` und mit einem Abgleichswert, der kein Text ist, endet `readState` dauerhaft mit
 * `MAPPING_VIOLATION`, ohne Token und ohne Aufruf (Nr. 9 h)); `apply` ebenso über die Anlage.
 * Selbsttest (SPEC-220 Nr. 9): In jedem Aufruf von `readState` und `apply` liest er nach dem Token und vor jedem
 * anderen Aufruf am Ziel, vor `beforeWrite` und `recordCreation` ([Call.selfTest]): (1) den Client `realm-management`
 * über die Suche nach `clientId`, (2) seinen Service-Account über die exakte Suche nach `service-account-` und der
 * `clientId`, mit der er das Token erhielt, (3) dessen effektive Rollen an diesem Client. Besteht er nicht — Client
 * oder Benutzer nicht genau einmal gefunden, Menge der Rollennamen nicht genau `query-clients`, `query-groups`,
 * `query-users`, `view-users`, ein 404 oder eine 2xx, die er nicht liest —, endet der Aufruf dauerhaft mit
 * `INSUFFICIENT_RIGHTS` ohne weiteren Aufruf: `readState` ohne Treffer, `apply` `FAILED` ohne Deaktivieren, Entzug
 * und Anlage. Jede andere Antwort gilt wie bei einem lesenden Aufruf. Das Ergebnis gilt allein für diesen Aufruf und
 * die `clientId` seines ersten Tokens; liefert eine Erneuerung eine andere, endet er mit `INSUFFICIENT_RIGHTS`, ohne
 * ein neues Token anzufordern.
 * Grenze: Dass der gefundene Service-Account der Inhaber des Tokens ist, prüft er nicht; er folgt der Benennung durch
 * Keycloak (Nr. 8 a)). Ob `query-groups` und `query-users` unmittelbar zugewiesen sind oder allein aus `view-users`
 * folgen, Rollen außerhalb von `realm-management`, Berechtigungen nach SPEC-212 und die geschützte Gruppe prüft er
 * nicht (Nr. 9 e)).
 * Eigentumsnachweis (SPEC-365 Nr. 3 c)): Vor dem Anlegen wählt er ein Kennzeichen mit 128 Bit Zufall, meldet es mit
 * `recordCreation`, schreibt es als Benutzerattribut in das Feld `ownershipMarker` der Abbildung und liest es in
 * `ObservedObject.marker`. Das Feld muss im User Profile des Realms stehen (Betreiberpflicht). Fehlt `ownershipMarker`
 * oder ist es `NONE`, legt `apply` nichts an und endet dauerhaft mit `MAPPING_VIOLATION`, vor jedem Aufruf am Ziel und
 * ohne `recordCreation` (SPEC-220 Nr. 1 b)).
 * Mehrere Treffer der Suche liefert `readState` alle, ohne `failure` (SPEC-220 Nr. 4). Der Benutzername ist im Ziel
 * zwingend: Ein Treffer ohne ihn trägt `matchValueUndetermined` (SPEC-450 Nr. 5).
 * Grenze: Attribute der Abbildung, Löschen (auch den Vorrang des Löschauftrags vor dem Token, Nr. 5 und Nr. 8 e)),
 * Konten von Programmen über das Verbot der Anlage und den eigenen Service-Account hinaus und Seiten der Suche über die
 * erste hinaus führt er nicht.
 */
class KeycloakTarget(
    private val secrets: SecretProvider,
    trustAnchors: KeyStore? = null,
    val timeouts: TargetTimeouts = TargetTimeouts(),
    val revocation: RevocationCheck = RevocationCheck.REQUIRE,
) : ProvisioningTarget {
    override val targetType: String = "keycloak"

    override fun sameGrant(a: TargetGrant, b: TargetGrant): Boolean = UserGrants.sameGrant(a, b)

    override fun matchKey(target: TargetRef, objectMapping: ObjectMapping, matchValue: TypedValue?): MatchKeyResult =
        UsernameComparison.matchKey(targetType, target, objectMapping, matchValue)

    private val http: HttpClient = HttpClient.newBuilder()
        .connectTimeout(timeouts.connect)
        .followRedirects(HttpClient.Redirect.NEVER)
        .version(HttpClient.Version.HTTP_1_1)
        .sslContext(tls(trustAnchors, revocation))
        .sslParameters(
            SSLParameters().apply {
                protocols = TLS_PROTOCOLS
                endpointIdentificationAlgorithm = "HTTPS"
            },
        )
        .build()

    override fun readState(target: TargetRef, obj: TargetObject): TargetState = try {
        val call = Call(target)
        if (obj.externalId == null && obj.matchValue !is TypedValue.Text) throw Failed(permanent("MAPPING_VIOLATION"))
        call.selfTest()
        TargetState(find(call, obj).map { observe(call, target, obj, it) })
    } catch (failure: Failed) {
        TargetState(emptyList(), failure.failure)
    }

    override fun apply(command: ProvisioningCommand, session: ApplySession): ProvisioningResult {
        val failures = Collected()
        return try {
            val call = Call(command.target)
            val obj = command.obj
            if (call.isOwnAccount(obj.matchValue)) throw Failed(permanent("PRIVILEGE_EXCEEDED"))
            val existing = obj.externalId
            val planned = if (existing == null) planCreation(command.target, obj) else null
            call.selfTest()
            val created = planned?.let { create(call, it, obj, session) } ?: Created.Id(checkNotNull(existing))
            val externalId =
                when (created) {
                    is Created.Id -> created.id
                    Created.Present -> return result(ProvisioningResult.Outcome.ALREADY_PRESENT, failures)
                    Created.Stopped -> return result(ProvisioningResult.Outcome.STOPPED, failures)
                }
            if (change(call, command.target, obj, externalId, session, failures)) {
                result(ProvisioningResult.Outcome.ACCEPTED, failures, externalId)
            } else {
                result(ProvisioningResult.Outcome.STOPPED, failures, externalId, failures.unknown())
            }
        } catch (failure: Failed) {
            result(ProvisioningResult.Outcome.FAILED, failures, failure = failure.failure)
        }
    }

    /** Das Ergebnis von `apply` mit den abgewiesenen Entzügen aus [failures] (SPEC-450 Nr. 2 h)). */
    private fun result(
        outcome: ProvisioningResult.Outcome,
        failures: Collected,
        externalId: String? = null,
        failure: ConnectorFailure? = null,
    ) =
        ProvisioningResult(outcome, externalId, failure, failures.rejected())

    /**
     * Sucht über die externe Kennung, ohne Treffer über das Abgleichsmerkmal `username` (SPEC-220 Nr. 3, SPEC-450 Nr.
     * 5), und liest jeden Treffer der Suche einzeln; mehr als ein Treffer ist kein Fehler (SPEC-220 Nr. 4).
     */
    private fun find(call: Call, obj: TargetObject): List<Found> {
        obj.externalId?.let { id ->
            val response = call.send("GET", "/users/${segment(id)}", write = false, missingIsNull = true)
            if (response != null) return listOf(Found(response as Map<*, *>, FoundBy.EXTERNAL_ID))
        }
        val username = (obj.matchValue as? TypedValue.Text)?.value ?: throw Failed(permanent("MAPPING_VIOLATION"))
        val query = "username=${URLEncoder.encode(username, Charsets.UTF_8)}&exact=true&first=0&max=$PAGE_SIZE"
        return (call.send("GET", "/users?$query", write = false) as List<*>)
            .map { it as Map<*, *> }
            .filter { (it["username"] as? String).equals(username, ignoreCase = true) }
            .map { hit ->
                val id = hit["id"] as? String ?: throw Failed(permanent("OPERATION_REJECTED"))
                Found(call.send("GET", "/users/${segment(id)}", write = false) as Map<*, *>, FoundBy.MATCH_VALUE)
            }
    }

    private fun observe(call: Call, target: TargetRef, obj: TargetObject, found: Found): ObservedObject {
        val id = found.user["id"] as? String ?: throw Failed(permanent("OPERATION_REJECTED"))
        val snapshot = UserGrants(call, id).read(UserGrants.clients(target.mapping.positiveList))
        val enabled = found.user["enabled"] == true
        val state = if (enabled) TargetObjectState.ACTIVE else TargetObjectState.DISABLED
        val differences =
            differences(obj, state, UserGrants.plan(call.realm, target.mapping.positiveList, obj.assignments, snapshot))
        val username = (found.user["username"] as? String)?.takeIf { it.isNotEmpty() }
        return ObservedObject(
            externalId = id,
            matchValue = username?.let(TypedValue::Text),
            foundBy = found.by,
            state = state,
            assignments = snapshot.held.map { it.grant },
            differences = differences,
            marker = markerField(target)?.let { field -> (found.user["attributes"] as? Map<*, *>)?.get(field) }
                ?.let { (it as? List<*>)?.firstOrNull() as? String },
            matchValueUndetermined = username == null,
        )
    }

    /** Das Feld des Kennzeichens aus der Abbildung (SPEC-452 Nr. 2 c)); `NONE` nennt keines (SPEC-220 Nr. 1 b)). */
    private fun markerField(target: TargetRef): String? =
        target.mapping.objects.firstOrNull()?.ownershipMarker?.takeIf { it != NO_MARKER }

    /**
     * Differenz nach SPEC-138 Nr. 7, allein für das, was die Vorgabe verlangt, und für Zuordnungen der Positivliste.
     * Gibt es einen Grund, aus dem der Teil ohne Entzüge nicht gelingt ([GrantPlan.blocked]), nennt sie allein die
     * Entzüge, damit `apply` sie ausführt (SPEC-220 Nr. 5 b)); gibt es keinen, scheitert das Lesen mit diesem Grund.
     */
    private fun differences(obj: TargetObject, state: TargetObjectState, plan: GrantPlan): List<Difference> {
        val result = mutableListOf<Difference>()
        when (obj.state) {
            TargetObjectState.ACTIVE ->
                if (state != TargetObjectState.ACTIVE && plan.blocked == null)
                    result += Difference(DifferenceKind.ACTIVATE, "enabled")
            TargetObjectState.DISABLED ->
                if (state != TargetObjectState.DISABLED) result += Difference(DifferenceKind.DEACTIVATE, "enabled")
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

    /** Abgleichswert und Feld des Kennzeichens einer Anlage, entschieden ohne Aufruf am Ziel. */
    private class Planned(val username: String, val field: String)

    /**
     * Die Anlage, wie Auftrag und Abbildung sie zulassen, vor dem Token (SPEC-220 Nr. 9 h)): Ein Abgleichswert ohne
     * Text, einer mit `service-account-` (Nr. 8 c)) und eine Abbildung ohne Kennzeichen (Nr. 1 b)) enden mit
     * `MAPPING_VIOLATION`.
     */
    private fun planCreation(target: TargetRef, obj: TargetObject): Planned {
        val username = (obj.matchValue as? TypedValue.Text)?.value ?: throw Failed(permanent("MAPPING_VIOLATION"))
        if (username.startsWith(SERVICE_ACCOUNT_PREFIX, ignoreCase = true)) throw Failed(permanent("MAPPING_VIOLATION"))
        val field = markerField(target) ?: throw Failed(permanent("MAPPING_VIOLATION"))
        return Planned(username, field)
    }

    /**
     * Legt den Benutzer an; 409 heißt, ein Benutzer mit diesem Abgleichsmerkmal besteht schon (SPEC-450 Nr. 6 a)). Das
     * Kennzeichen ist das des Nachweises, den das Framework aus einem früheren Versuch zurückgibt, sonst ein neues.
     */
    private fun create(call: Call, planned: Planned, obj: TargetObject, session: ApplySession): Created {
        val username = planned.username
        val field = planned.field
        val marker = obj.creation.firstOrNull()?.marker
            ?: newMarker().also { session.recordCreation(CreationProof(it)) }
        if (session.beforeWrite() == WriteDecision.STOP) return Created.Stopped
        val body = CanonicalJson.write(
            mapOf(
                "username" to username,
                "enabled" to (obj.state != TargetObjectState.DISABLED),
                "attributes" to mapOf(field to listOf(marker)),
            ),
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
     * `false` nach `STOP`; ein unbekannter Ausgang davor steht in [failures] und im Ergebnis `STOPPED` (SPEC-450 Nr. 6
     * b)). Jeder schreibende Aufruf geht über `beforeWrite`, auch der Entzug nach einem Fehler. Weist das Ziel das
     * Deaktivieren oder einen Entzug dauerhaft ab (SPEC-135: 403, 404 auf eine Definition, übrige 4xx), geht er
     * vorübergehend (429) oder mit unbekanntem Ausgang aus (5xx, Zeitüberschreitung, Verbindungsabbruch, SPEC-220 Nr. 5
     * c)), sendet er die übrigen Entzüge dennoch, danach kein neues Recht, und `apply` endet mit dem ersten unbekannten
     * Ausgang, sonst mit dem ersten vorübergehenden Fehler, sonst mit dem `reasonCode` der ersten Abweisung, bei 403
     * `INSUFFICIENT_RIGHTS` (SPEC-450 Nr. 6 f), SPEC-220 Nr. 5 a), SPEC-137 Nr. 11 c)). Ohne Verbindung oder Anmeldung
     * (`CREDENTIALS_INVALID`, `TRANSPORT_NOT_SECURED`, SPEC-137 Nr. 11 d)) bricht er ab; ein unbekannter oder
     * vorübergehender Ausgang davor bleibt das Ergebnis. Im selben Rang steht ein Fehler beim Lesen der Zuordnungen
     * nach dem Deaktivieren ([Collected.outcome]). Hindert die Vorgabe ein Grund außer den
     * Entzügen ([GrantPlan.blocked]), endet er nach den Entzügen mit `ACCEPTED`: das Lesen danach zeigt die Entzüge und
     * scheitert dann mit diesem Grund. Das Ergebnis nennt die abgewiesenen Entzüge in der Reihenfolge der Entzüge, je
     * mit `reasonCode` (SPEC-450 Nr. 2 h)). Grenze: Die Entzüge von Realm-Rollen und die je Client gehen in einem
     * Aufruf; weist das Ziel ihn ab, bleiben alle bestehen, und jeder Entzug des Aufrufs steht in der Liste. Hat ein
     * Entzug unbekannten Ausgang, liest erst der nächste Versuch.
     */
    private fun change(
        call: Call,
        target: TargetRef,
        obj: TargetObject,
        id: String,
        session: ApplySession,
        failures: Collected,
    ): Boolean {
        val user = call.send("GET", "/users/${segment(id)}", write = false) as Map<*, *>
        var state = if (user["enabled"] == true) TargetObjectState.ACTIVE else TargetObjectState.DISABLED
        if (obj.state == TargetObjectState.DISABLED && state == TargetObjectState.ACTIVE) {
            if (session.beforeWrite() == WriteDecision.STOP) return false
            failures.attempt(listOf(Difference(DifferenceKind.DEACTIVATE, "enabled"))) {
                call.send("PUT", "/users/${segment(id)}", body = enabled(false), write = true)
            }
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
            failures.attempt(revoke.revokes) { call.send(revoke.method, revoke.path, body = revoke.body, write = true) }
        }
        failures.outcome()?.let { throw it }
        return plan.blocked != null || grow(
            call,
            grants,
            plan,
            id,
            obj.state == TargetObjectState.ACTIVE && state != TargetObjectState.ACTIVE,
            session,
        )
    }

    /** Das Aktivieren und die neuen Zuordnungen, erst nach allen Entzügen (SPEC-137 Nr. 11 e)); `false` nach `STOP`. */
    private fun grow(
        call: Call,
        grants: UserGrants,
        plan: GrantPlan,
        id: String,
        activate: Boolean,
        session: ApplySession,
    ): Boolean {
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

    private fun enabled(value: Boolean): String = CanonicalJson.write(mapOf("enabled" to value))

    private data class Found(val user: Map<*, *>, val by: FoundBy)

    /**
     * Ein Aufruf von `readState` oder `apply`: Gegenstelle, Realm, das Token dieses Aufrufs, die `clientId`, an die es
     * gebunden ist, und ob der Selbsttest dieses Aufrufs bestanden ist. Den Realm nimmt er nach [realmName] an, sonst
     * endet der Bau mit `MAPPING_VIOLATION` vor jeder Verbindung (SPEC-220 Nr. 1 c)); in den Adressen steht er als
     * [pathSegment].
     */
    private inner class Call(target: TargetRef) : Admin {
        override val realm: String =
            realmName(target.mapping.scope["realm"]) ?: throw Failed(permanent("MAPPING_VIOLATION"))
        private val realmPath = pathSegment(realm)
        private val endpoint = target.access.endpoints.singleOrNull()?.also {
            if (!it.scheme.equals("https", ignoreCase = true)) throw Failed(permanent("TRANSPORT_NOT_SECURED"))
        } ?: throw Failed(permanent("MAPPING_VIOLATION"))
        private val base = URI("https://${endpoint.host}:${endpoint.port}")
        private val secretRef = target.access.secretRefs.singleOrNull() ?: throw Failed(permanent("MAPPING_VIOLATION"))
        private var token: String? = null

        /** Die Zugangsdaten für das erste Token, einmal aufgelöst. */
        private var initial: SecretValue.ClientCredentials? = null

        /** Die `clientId`, mit der das erste Token dieses Aufrufs geholt wurde (SPEC-220 Nr. 9 g)). */
        private var boundClientId: String? = null
        private var passed = false

        private fun initialCredentials(): SecretValue.ClientCredentials? =
            initial ?: (secrets.resolve(secretRef) as? SecretValue.ClientCredentials)?.also { initial = it }

        /**
         * Ob [matchValue] ohne Groß-/Kleinschreibung `service-account-` und die `clientId` der Zugangsdaten dieses
         * Aufrufs ist (SPEC-220 Nr. 8 f), Nr. 9 h)); die Zugangsdaten löst er allein bei diesem Namensanfang auf.
         */
        fun isOwnAccount(matchValue: TypedValue?): Boolean {
            val value = (matchValue as? TypedValue.Text)?.value ?: return false
            if (!value.startsWith(SERVICE_ACCOUNT_PREFIX, ignoreCase = true)) return false
            val clientId = initialCredentials()?.clientId ?: return false
            return value.equals(SERVICE_ACCOUNT_PREFIX + clientId, ignoreCase = true)
        }

        /**
         * Der Selbsttest nach SPEC-220 Nr. 9 f) und g), einmal je Aufruf: (1) Client `realm-management`, (2) eigener
         * Service-Account, (3) dessen effektive Rollen an diesem Client, je allein nach dem Fund im vorigen. Er endet
         * mit `INSUFFICIENT_RIGHTS`, wenn (1) oder (2) nicht genau einen Eintrag findet oder dessen `id` kein Segment
         * ist, die Menge aus (3) nicht [REQUIRED_ROLES] ist, ein Aufruf 404 liefert oder eine 2xx, die er nicht liest;
         * jede andere Antwort nach [check]. Fund und `id` prüft er an der Antwort, vor dem nächsten Aufruf.
         */
        fun selfTest() {
            if (passed) return
            val client = idSegment(single(selfRead(CLIENT_SEARCH), "clientId") { it == REALM_MANAGEMENT })
            val account = SERVICE_ACCOUNT_PREFIX + checkNotNull(boundClientId)
            val query = "username=${pathSegment(account)}&exact=true&first=0&max=$PAGE_SIZE"
            val found = single(selfRead("/users?$query"), "username") { it.equals(account, ignoreCase = true) }
            val user = idSegment(found)
            val roles = "/users/$user/role-mappings/clients/$client/composite"
            val names = entries(selfRead(roles)).map { text(it, "name") }.toSet()
            if (names != REQUIRED_ROLES) throw insufficient()
            passed = true
        }

        /** Ein lesender Aufruf des Selbsttests als JSON; 404 und eine 2xx, die er nicht liest, sind abgewiesen. */
        private fun selfRead(path: String): Any? {
            val response = request("GET", path, null, write = false)
            if (response.status == NOT_FOUND || response.status in OK_RANGE && response.oversize) throw insufficient()
            check(response, write = false)
            return try {
                JsonReader.read(response.body)
            } catch (failure: IllegalArgumentException) {
                throw insufficient()
            }
        }

        private fun entries(json: Any?): List<Map<*, *>> =
            (json as? List<*>)?.map { it as? Map<*, *> ?: throw insufficient() } ?: throw insufficient()

        private fun text(entry: Map<*, *>, field: String): String = entry[field] as? String ?: throw insufficient()

        /** Der eine Eintrag, dessen [field] [matches]; jeder Eintrag führt [field] als Text. */
        private fun single(json: Any?, field: String, matches: (String) -> Boolean): Map<*, *> =
            entries(json).filter { matches(text(it, field)) }.singleOrNull() ?: throw insufficient()

        /** Die Kennung eines Eintrags als ein Pfadsegment (SEC-16); leer, `.` und `..` sind keines. */
        private fun idSegment(entry: Map<*, *>): String {
            val id = text(entry, "id")
            if (id.isEmpty() || id == "." || id == "..") throw insufficient()
            return pathSegment(id)
        }

        private fun insufficient() = Failed(permanent(INSUFFICIENT_RIGHTS))

        /**
         * Ruft auf und wertet den Status. Allein bei 2xx auf einen lesenden Aufruf liest er den Text ([json]); ein
         * schreibender liefert `null`. `missingIsNull` liefert bei 404 `null`.
         */
        override fun send(method: String, path: String, write: Boolean, body: String?, missingIsNull: Boolean): Any? {
            val response = raw(method, path, body, write)
            if (missingIsNull && response.status == NOT_FOUND) return null
            check(response, write)
            return if (write) null else json(response)
        }

        /** Der Text einer 2xx als JSON, leer `null`; über [MAX_BODY] und kein JSON ist `OPERATION_REJECTED`. */
        private fun json(response: Response): Any? = when {
            response.oversize -> throw Failed(permanent("OPERATION_REJECTED"))
            response.body.isBlank() -> null
            else -> parse(response.body)
        }

        fun check(response: Response, write: Boolean) {
            val status = response.status
            if (status in 200..299) return
            throw Failed(
                when {
                    status in REDIRECTS -> permanent(redirectReason(response.location))
                    status == TOO_MANY_REQUESTS ->
                        ConnectorFailure(ErrorClass.RETRYABLE, retryAfter = response.retryAfter)
                    status >= 500 -> ConnectorFailure(
                        if (write) ErrorClass.OUTCOME_UNKNOWN else ErrorClass.RETRYABLE,
                        retryAfter = response.retryAfter,
                    )
                    status == UNAUTHORIZED -> permanent("CREDENTIALS_INVALID")
                    status == FORBIDDEN -> permanent(INSUFFICIENT_RIGHTS)
                    status == NOT_FOUND -> permanent("TARGET_DEFINITION_MISSING")
                    else -> permanent("OPERATION_REJECTED")
                },
            )
        }

        /**
         * Grund-Code einer Weiterleitung nach [location] (SPEC-141 Nr. 5), die der Connector nie folgt. Der Server des
         * Ortes ist die Autorität nach `//`, im Text gelesen: Ein Ort, dessen Autorität nicht als dieser Server
         * feststeht (anderer Host, bei `https` anderer Port, Port ohne Zahl; Userinfo bis zum letzten `@` zählt nicht
         * zum Host), ist `SCOPE_VIOLATION`; ein Ort ohne `https` auf demselben Host `TRANSPORT_NOT_SECURED`. Ein Ort
         * ohne Autorität (relativ, ohne `Location`, ohne Host) und ein Ort am selben Server ergeben
         * `OPERATION_REJECTED`.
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

        /**
         * Die Autorität [authority] nennt den Host dieses Aufrufs und, wenn [secure], dessen Port (`https` ohne Port:
         * 443).
         */
        private fun sameServer(authority: String, secure: Boolean): Boolean {
            val hostPort = authority.substringAfterLast('@')
            val closing = hostPort.indexOf(']')
            val split =
                if (hostPort.startsWith("[") && closing > 0) closing + 1
                else hostPort.lastIndexOf(':').takeIf { it >= 0 } ?: hostPort.length
            val host = hostPort.substring(0, split).removeSurrounding("[", "]").trimEnd('.')
            val port =
                hostPort.substring(split).removePrefix(":").let { if (it.isEmpty()) HTTPS_PORT else it.toIntOrNull() }
            return host.equals(endpoint.host.removeSurrounding("[", "]").trimEnd('.'), ignoreCase = true) &&
                (!secure || port == endpoint.port)
        }

        /**
         * Ein Aufruf der Admin API nach bestandenem Selbsttest; bei 401 einmal mit neuem Token wiederholt (SPEC-135).
         * Der Aufrufer wertet zuerst den Status ([check]), auch bei einem Text über [MAX_BODY].
         */
        fun raw(method: String, path: String, body: String?, write: Boolean): Response {
            selfTest()
            return request(method, path, body, write)
        }

        private fun request(method: String, path: String, body: String?, write: Boolean): Response {
            val first = exchange(method, path, body, write, token ?: fetchToken())
            if (first.status != UNAUTHORIZED) return first
            return exchange(method, path, body, write, fetchToken())
        }

        private fun exchange(
            method: String,
            path: String,
            body: String?,
            write: Boolean,
            bearer: String,
        ): Response {
            val request = HttpRequest.newBuilder(base.resolve("/admin/realms/$realmPath$path"))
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

        /**
         * Ein Token für die Zugangsdaten dieses Aufrufs. Das erste nimmt die einmal aufgelösten ([initialCredentials])
         * und bindet ihre `clientId`; eine Erneuerung löst neu auf und endet bei einer anderen `clientId` mit
         * `INSUFFICIENT_RIGHTS`, bevor sie ein Token anfordert (SPEC-220 Nr. 9 g)).
         */
        private fun fetchToken(): String {
            val bound = boundClientId
            val credentials = (if (bound == null) initialCredentials() else secrets.resolve(secretRef))
                as? SecretValue.ClientCredentials ?: throw Failed(permanent("CREDENTIALS_INVALID"))
            if (bound != null && credentials.clientId != bound) throw insufficient()
            boundClientId = credentials.clientId
            val form = "grant_type=client_credentials" +
                "&client_id=${URLEncoder.encode(credentials.clientId, Charsets.UTF_8)}" +
                "&client_secret=${URLEncoder.encode(credentials.clientSecret, Charsets.UTF_8)}"
            val request = HttpRequest.newBuilder(base.resolve("/realms/$realmPath/protocol/openid-connect/token"))
                .timeout(timeouts.request)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build()
            val response = transmit(request, write = false)
            if (response.status == UNAUTHORIZED || response.status == BAD_REQUEST)
                throw Failed(permanent("CREDENTIALS_INVALID"))
            check(response, write = false)
            val issued = (json(response) as? Map<*, *>)?.get("access_token") as? String
                ?: throw Failed(permanent("CREDENTIALS_INVALID"))
            token = issued
            return issued
        }

        /**
         * Timeout und Verbindungsabbruch: bei einem schreibenden Aufruf unbekannter Ausgang, sonst ohne Zielwirkung.
         */
        private fun transmit(request: HttpRequest, write: Boolean): Response = try {
            val response = http.send(request, HttpResponse.BodyHandlers.ofInputStream())
            val bytes = response.body().use { it.readNBytes(MAX_BODY + 1) }
            val oversize = bytes.size > MAX_BODY
            Response(
                response.statusCode(),
                if (oversize) "" else String(bytes, Charsets.UTF_8),
                response.headers().firstValue("Location").orElse(null),
                response.headers().firstValue("Retry-After").orElse(null)
                    ?.toLongOrNull()?.takeIf { it >= 0 }?.let(Duration::ofSeconds),
                oversize,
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

    /** Antwort des Ziels mit höchstens [MAX_BODY] Bytes Text; [oversize] ist eine längere, ihr Text ist leer. */
    private class Response(
        val status: Int,
        val body: String,
        val location: String?,
        val retryAfter: Duration?,
        val oversize: Boolean,
    )

    companion object {
        const val REALM_ROLE = "REALM_ROLE"
        const val CLIENT_ROLE = "CLIENT_ROLE"
        const val GROUP = "GROUP"
        private const val INSUFFICIENT_RIGHTS = "INSUFFICIENT_RIGHTS"

        /** `TARGET_READ_PAGE_SIZE` (SPEC-160). */
        const val PAGE_SIZE = 100

        private const val MAX_BODY = 4 * 1024 * 1024

        /** 128 Bit Zufall für das Kennzeichen der Anlage (SPEC-365 Nr. 3 c)). */
        private const val MARKER_BYTES = 16
        private val random = SecureRandom()

        /** `ownershipMarker` ohne Feld (SPEC-452 Nr. 2 c)). */
        private const val NO_MARKER = "NONE"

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

        /** Der Client, an dem der Selbsttest die Rollen liest (SPEC-220 Nr. 9). */
        private const val REALM_MANAGEMENT = "realm-management"

        /** Aufruf (1) des Selbsttests: die Suche nach Nr. 10 b) mit der `clientId` `realm-management`. */
        private const val CLIENT_SEARCH = "/clients?clientId=$REALM_MANAGEMENT&first=0&max=$PAGE_SIZE"

        /** Die Menge der Rollennamen, die der Selbsttest verlangt (SPEC-220 Nr. 9). */
        private val REQUIRED_ROLES = setOf("query-clients", "query-groups", "query-users", "view-users")
        private val OK_RANGE = 200..299
        private const val TOO_MANY_REQUESTS = 429
        private val ID = Regex("[A-Za-z0-9-]{1,64}")

        /** Höchstzahl der Codepunkte im Namen des Realms (SPEC-220 Nr. 1 c)). */
        private const val MAX_REALM_CODE_POINTS = 255

        /** Zeichen, die kein Name eines Realms enthält (SPEC-220 Nr. 1 c)). */
        private const val RESERVED = ":/?#@!$&()*+,;=[]\\"

        /** Zeichen, die im Pfadsegment des Realms unkodiert stehen (RFC 3986 `unreserved`). */
        private const val UNRESERVED = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~"

        /** Zeichen aus ASCII, die die Vergleichsform eines Namens behält (SPEC-220 Nr. 1 c) (1)). */
        private const val ASCII_ALNUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"

        /** Erster Codepunkt außerhalb von ASCII. */
        private const val ASCII_END = 0x80

        /** Der Name des Verwaltungs-Realms (SPEC-220 Nr. 1 a)). */
        private const val MASTER = "master"

        /**
         * Der Name des Realms aus `scope.realm` (SPEC-220 Nr. 1 c)), `null` bei keinem oder mehr als einem Namen und
         * bei einem Namen, der leer ist, mit Leerraum nach `Character.isWhitespace` beginnt oder endet, ein einzelnes
         * Surrogat enthält, mehr als 255 Codepunkte hat, ein Zeichen aus [RESERVED] enthält, `.` oder `..` ist oder
         * dessen [comparisonForm] sich nach [readsAsMaster] als `master` lesen lässt (Nr. 1 a), Nr. 1 c) (1)).
         */
        internal fun realmName(names: List<String>?): String? = names?.singleOrNull()?.takeUnless { name ->
            name.isEmpty() ||
                Character.isWhitespace(name.codePointAt(0)) ||
                Character.isWhitespace(name.codePointBefore(name.length)) ||
                name.codePoints().anyMatch { it in Character.MIN_SURROGATE.code..Character.MAX_SURROGATE.code } ||
                name.codePointCount(0, name.length) > MAX_REALM_CODE_POINTS ||
                name.any { it in RESERVED } ||
                name == "." || name == ".." ||
                readsAsMaster(comparisonForm(name))
        }

        /**
         * Die Vergleichsform eines Namens (SPEC-220 Nr. 1 c) (1)): nach NFKD zerlegt, ohne jedes Zeichen außer `A`–`Z`,
         * `a`–`z`, `0`–`9` und den übrigen Buchstaben der lateinischen Schrift, mit `A`–`Z` kleingeschrieben; in
         * Codepunkten.
         */
        internal fun comparisonForm(name: String): List<Int> =
            Normalizer.normalize(name, Normalizer.Form.NFKD).codePoints().toArray()
                .filter { it < ASCII_END && it.toChar() in ASCII_ALNUM || latinLetter(it) }
                .map { if (it in 'A'.code..'Z'.code) it + ('a' - 'A') else it }

        private fun latinLetter(codePoint: Int): Boolean =
            Character.isLetter(codePoint) && Character.UnicodeScript.of(codePoint) == Character.UnicodeScript.LATIN

        /**
         * Ob sich eine [comparisonForm] als `master` lesen lässt (SPEC-220 Nr. 1 c) (1)): sechs Zeichen, jedes der
         * Buchstabe von `master` an seiner Stelle oder ein lateinischer Buchstabe außerhalb von ASCII.
         * Grenze (Nr. 1 c) (2)): Liest die Kollation der Datenbank von Keycloak `master` aus einem Namen, dessen
         * Vergleichsform sich nicht so lesen lässt (ein Buchstabe einer anderen Schrift, ein lateinischer Buchstabe als
         * zwei von `master`), erkennt der Connector das nicht. Ein Token erhält der Aufruf dann nur, wenn die
         * Zugangsdaten im Verwaltungs-Realm gelten, sonst endet er mit `CREDENTIALS_INVALID`; erhält er eines, findet
         * der Selbsttest dort den Client `realm-management` nicht, und der Aufruf endet nach Nr. 9 a) mit
         * `INSUFFICIENT_RIGHTS`, ohne weiteren Aufruf.
         */
        internal fun readsAsMaster(form: List<Int>): Boolean =
            form.size == MASTER.length &&
                form.withIndex().all { (i, codePoint) -> codePoint == MASTER[i].code || codePoint >= ASCII_END }

        /**
         * [name] als ein Pfadsegment (SPEC-220 Nr. 1 c)): in UTF-8, jedes Byte außerhalb von [UNRESERVED] als `%` und
         * zwei Hex-Ziffern in Großschreibung (RFC 3986).
         * Kopplung: [realmName] nimmt keinen Namen mit einem einzelnen Surrogat an; dadurch hat jeder angenommene Name
         * eine UTF-8-Form, und zwei Namen ergeben nie dasselbe Segment.
         */
        internal fun pathSegment(name: String): String = buildString {
            for (byte in name.toByteArray(Charsets.UTF_8)) {
                val char = byte.toUByte().toInt().toChar()
                if (char in UNRESERVED) append(char) else append("%%%02X".format(byte))
            }
        }

        /**
         * TLS-Kontext mit dem Trust-Manager `PKIX` über [anchors] (ohne Anker die der Plattform) und dem Rückruf nach
         * [revocation].
         */
        private fun tls(anchors: KeyStore?, revocation: RevocationCheck): SSLContext =
            SSLContext.getInstance("TLS").apply { init(null, revocation.trustManagers(anchors), null) }
    }
}
