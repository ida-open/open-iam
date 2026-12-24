package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.testing.ContractClock
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetState
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTimeoutPreemptively
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.InetAddress
import java.net.ServerSocket
import java.time.Duration
import javax.net.ssl.SSLSocket
import kotlin.concurrent.thread

/**
 * Zeitgrenze je Aufruf über Kopfzeilen und Text (SPEC-163), Ausgang nach dem Status ohne Warten auf den Text (SPEC-135)
 * und Schreibentscheid vor dem zweiten Senden nach 401 (SPEC-450 Nr. 6 b)). [short] hat eine Zeitgrenze von drei
 * Sekunden, [connector] die der Spezifikation von 30 s; jeder Fall endet innerhalb von [LIMIT].
 */
class KeycloakTargetDeadlineTest : TargetKindsBase() {
    private val short = KeycloakTarget(
        { _ -> SecretValue.ClientCredentials("c", "s") },
        anchors(LOCAL),
        TargetTimeouts(request = Duration.ofSeconds(3)),
    )
    private val readUser = "GET $u1"
    private val retryable = ConnectorFailure(ErrorClass.RETRYABLE)
    private val held = Answer(200, flow = Flow.HELD)

    private fun <T> within(work: () -> T): T = assertTimeoutPreemptively(LIMIT, work)

    private fun KeycloakTarget.read(): TargetState = within { readState(kinds, want()) }

    private fun fresh() {
        answers.clear()
        calls.clear()
        trace.clear()
        ports.clear()
        tokens = 0
    }

    /** Aufbau eines `apply` mit Deaktivieren, zwei Entzügen und neuer Zuordnung; der erste Entzug endet mit [first]. */
    private fun revoking(vararg first: Answer, deactivated: Int = 204) {
        fresh()
        holding()
        viewerDefined()
        answer(deactivate, deactivated)
        first.forEach { answer(revokeRealm, it) }
        answer(revokeGroup, 204)
        answer(assignRealm, 204)
    }

    private fun assertRetryable(state: TargetState, what: String) {
        assertEquals(retryable, state.failure, what)
        assertEquals(emptyList<Any>(), state.matches, what)
    }

    /**
     * Ein Entzug mit 200, dessen Text ausbleibt, ist angenommen, lange vor der Zeitgrenze; die neue Zuordnung folgt.
     *
     * @spec SPEC-135 Klasse nach dem Status, ohne Warten auf den Text
     */
    @Test
    fun `ein Entzug mit 200 wartet nicht auf den Text`() {
        revoking(held)

        val result = within { disablingAll() }

        assertEquals(Outcome.ACCEPTED to null, result.outcome to result.failure)
        assertEquals(listOf(deactivate, revokeRealm, revokeGroup, assignRealm), writes())
    }

    /**
     * Beim Lesen folgt je ein Byte in kurzen Abständen ohne Ende: Die Zeitgrenze gilt für den ganzen Text.
     *
     * @spec SPEC-163 samt Text
     * @spec SPEC-135 Timeout beim Lesen
     */
    @Test
    fun `ein tröpfelnder Text verlängert die Zeitgrenze nicht`() {
        answer(readUser, Answer(200, flow = Flow.DRIPPING))

        assertRetryable(short.read(), "tröpfelnder Text")
        assertEquals(listOf(readUser), calls)
    }

    /**
     * Bleibt der Text einer 2xx beim Lesen aus, endet der Aufruf an der Zeitgrenze vorübergehend: beim Benutzer, bei
     * den Zuordnungen und beim ersten Aufruf des Selbsttests; `apply` schreibt danach nicht.
     *
     * @spec SPEC-163 samt Text
     * @spec SPEC-135 Timeout beim Lesen
     * @spec SPEC-220 Nr. 9 g) Selbsttest ohne vollständigen Text
     */
    @Test
    fun `bleibt der Text beim Lesen aus, endet der Aufruf an der Zeitgrenze vorübergehend`() {
        for (key in listOf(readUser, "$readUser/role-mappings/realm", selfTest.first())) {
            fresh()
            answer(key, held)
            holding()
            assertRetryable(short.read(), key)
            assertEquals(key, trace.last())

            fresh()
            answer(key, held)
            holding(enabled = false)
            val session = Session()
            val result = within { disablingAll(short, session) }
            assertEquals(Outcome.FAILED to retryable, result.outcome to result.failure, key)
            assertEquals(0 to emptyList<String>(), session.writes to writes(), key)
        }
    }

    /**
     * Bleibt der Text am Token aus, endet der Aufruf an der Zeitgrenze vorübergehend: beim ersten Token ohne Aufruf der
     * Admin API, bei der Erneuerung nach 401 auf einen Entzug ohne dessen zweites Senden.
     *
     * @spec SPEC-163 samt Text
     * @spec SPEC-135 Token wie ein lesender Aufruf
     */
    @Test
    fun `bleibt der Text am Token aus, endet der Aufruf an der Zeitgrenze vorübergehend`() {
        tokenAnswers += held
        assertRetryable(short.read(), "erstes Token")
        assertEquals(listOf(TOKEN), trace)

        revoking(Answer(401), Answer(204))
        val session = Session(asked = { if (tokenAnswers.isEmpty()) tokenAnswers += held })
        val result = within { disablingAll(short, session) }
        assertEquals(Outcome.FAILED to retryable, result.outcome to result.failure)
        assertEquals(listOf(deactivate, revokeRealm, revokeGroup), writes(), "kein zweites Senden, kein neues Recht")
    }

    private fun failure(status: Int, write: Boolean): ConnectorFailure = when (status) {
        403 -> permanent("INSUFFICIENT_RIGHTS")
        429 -> ConnectorFailure(ErrorClass.RETRYABLE, retryAfter = Duration.ofSeconds(40))
        else -> ConnectorFailure(
            if (write) ErrorClass.OUTCOME_UNKNOWN else ErrorClass.RETRYABLE,
            retryAfter = Duration.ofSeconds(40),
        )
    }

    /**
     * 401, 403, 429 und 503 ohne Text, auf einen Entzug und beim Lesen: Die Klasse folgt dem Status, 429 und 503 mit
     * ihrem `Retry-After`, lange vor der Zeitgrenze.
     *
     * @spec SPEC-135 Klasse nach dem Status, ohne Warten auf den Text
     * @spec SPEC-166 Retry-After jeder Antwort
     */
    @Test
    fun `ohne Text bestimmt der Status den Ausgang`() {
        for (status in listOf(403, 429, 503)) {
            val reply = Answer(status, retryAfter = 40L.takeIf { status != 403 }, flow = Flow.HELD)
            revoking(reply)
            val result = within { disablingAll() }
            val expectedFailure = failure(status, write = true)
            assertEquals(Outcome.FAILED to expectedFailure, result.outcome to result.failure, "Entzug $status")
            val rejected = result.rejectedRevocations!!.map { Triple(it.kind, it.grant, it.reasonCode) }
            val expected = Triple(DifferenceKind.REVOKE, realmEditor, "INSUFFICIENT_RIGHTS").takeIf { status == 403 }
            assertEquals(listOfNotNull(expected), rejected, "Entzug $status")
            assertEquals(listOf(deactivate, revokeRealm, revokeGroup), writes(), "Entzug $status")

            fresh()
            answer(readUser, reply)
            assertEquals(failure(status, write = false), connector.read().failure, "Lesen $status")
        }
        revoking(Answer(401, flow = Flow.HELD), Answer(204))
        assertEquals(Outcome.ACCEPTED, within { disablingAll() }.outcome)
        assertEquals(2 to 2, tokens to writes().count { it == revokeRealm }, "Entzug 401")

        fresh()
        answer(readUser, Answer(401, flow = Flow.HELD))
        holding()
        assertEquals(listOf("u-1"), connector.read().matches.map { it.externalId }, "Lesen 401")
        assertEquals(2, tokens, "Lesen 401")
    }

    /**
     * Die Anlage mit 201, deren Text ausbleibt, meldet die Kennung aus `Location` und legt nicht noch einmal an.
     *
     * @spec SPEC-135 Klasse nach dem Status, ohne Warten auf den Text
     * @spec SPEC-450 Nr. 6 c)
     */
    @Test
    fun `die Anlage meldet die Kennung ohne Text`() {
        val post = "POST /admin/realms/ziel/users"
        answer(post, Answer(201, flow = Flow.HELD))
        val created = """{"id":"u-neu","username":"ada@example.org","enabled":true}"""
        answer("GET /admin/realms/ziel/users/u-neu", 200, created)
        answer("GET /admin/realms/ziel/users/u-neu/role-mappings/realm", 200, "[]")
        val session = Session()

        val result = within { connector.apply(command(obj(roles = emptyList())), session) }

        assertEquals(Triple(Outcome.ACCEPTED, "u-neu", null), Triple(result.outcome, result.externalId, result.failure))
        assertEquals(listOf("u-neu") to 1, session.delivered to calls.count { it == post })
    }

    /**
     * Kopfzeilen und Text brauchen je mehr als die halbe Zeitgrenze: Zusammen läuft sie ab. Die Gegenprobe mit
     * denselben Verzögerungen liegt innerhalb einer größeren Zeitgrenze und liest den Benutzer.
     *
     * @spec SPEC-163 samt Text
     */
    @Test
    fun `Kopfzeilen und Text teilen sich eine Zeitgrenze`() {
        val part = Duration.ofMillis(1800)
        fun late() {
            fresh()
            val user = """{"id":"u-1","username":"ada@example.org","enabled":true}"""
            answer(readUser, Answer(200, user, headersAfter = part, textAfter = part))
            holding()
        }
        late()
        assertRetryable(short.read(), "beide Teile zusammen über der Zeitgrenze")
        late()
        assertEquals(listOf("u-1"), connector.read().matches.map { it.externalId })
    }

    /**
     * Nach dem Ablauf beim Lesen und nach einem Entzug, auf dessen Text der Connector nicht wartet, ist die Verbindung
     * geschlossen, und der nächste Aufruf gelingt.
     *
     * @spec SPEC-163 Ende des Aufrufs
     */
    @Test
    fun `nach dem Ablauf ist die Verbindung geschlossen und der nächste Aufruf gelingt`() {
        answer(readUser, held)
        assertRetryable(short.read(), "Text bleibt aus")
        within { awaitClosed() }
        holding()
        assertEquals(listOf("u-1"), short.read().matches.map { it.externalId })
    }

    /** @spec SPEC-163 Ende des Aufrufs */
    @Test
    fun `nach einem Entzug ohne Text ist die Verbindung geschlossen und der nächste Aufruf gelingt`() {
        revoking(held)
        assertEquals(Outcome.ACCEPTED, within { disablingAll() }.outcome)
        within { awaitClosed() }
        fresh()
        holding()
        assertEquals(listOf("u-1"), connector.read().matches.map { it.externalId })
    }

    /**
     * Eine Unterbrechung, während beim Lesen der Text aussteht, beendet den Aufruf sofort vorübergehend und bleibt
     * gesetzt.
     *
     * @spec SPEC-135 Verbindungsabbruch beim Lesen
     */
    @Test
    fun `eine Unterbrechung beim Warten auf den Text beendet den Aufruf und bleibt gesetzt`() {
        answer(readUser, held)
        var seen: Pair<TargetState, Boolean>? = null
        val reader = thread { seen = connector.readState(kinds, want()) to Thread.currentThread().isInterrupted }
        within {
            awaitHeld()
            reader.interrupt()
            reader.join()
        }
        assertRetryable(checkNotNull(seen).first, "Unterbrechung")
        assertTrue(checkNotNull(seen).second, "die Unterbrechung bleibt gesetzt")
        within { awaitClosed() }
    }

    /**
     * Schließt der Server mitten im Text einer 2xx, ist es beim Lesen, im Selbsttest und am Token vorübergehend.
     *
     * @spec SPEC-135 Verbindungsabbruch beim Lesen
     * @spec SPEC-220 Nr. 9 g) Selbsttest ohne vollständigen Text
     */
    @Test
    fun `reißt der Text ab, ist der Fehler vorübergehend`() {
        for (key in listOf(readUser, selfTest.first())) {
            fresh()
            answer(key, Answer(200, """[{"id":"rm-1","clientId":"realm-management"}]""", flow = Flow.TORN))
            assertRetryable(connector.read(), key)
        }
        fresh()
        tokenAnswers += Answer(200, """{"access_token":"t-abgerissen"}""", flow = Flow.TORN)
        assertRetryable(connector.read(), "Token")
        assertEquals(listOf(TOKEN), trace)
    }

    /**
     * Nimmt am [listener] eine Verbindung an, sendet auf die Anfrage 200 mit [begin], der Kopfzeile zur Länge und dem
     * Anfang des Texts, und danach einen ungültigen TLS-Satz. Hält die Verbindung, bis der Client sie schließt.
     */
    private fun breakTls(listener: ServerSocket, begin: String) = listener.accept().use { plain ->
        val tls = serverTls(LOCAL).socketFactory.createSocket(plain, null, plain.port, false) as SSLSocket
        tls.useClientMode = false
        generateSequence(tls.inputStream.bufferedReader()::readLine).first { it.isEmpty() }
        tls.outputStream.write("HTTP/1.1 200 OK\r\n$begin".toByteArray())
        tls.outputStream.flush()
        ContractClock.wall().sleep(Duration.ofMillis(200))
        plain.outputStream.write(byteArrayOf(0x17, 3, 3, 0, 0x20) + ByteArray(0x20))
        runCatching { plain.inputStream.readAllBytes() }
    }

    /**
     * Ein Fehler der TLS-Schicht mitten im Text einer 2xx ist ein Abbruch der Verbindung, nicht
     * `TRANSPORT_NOT_SECURED`: mit angekündigter Länge, in Stücken und bis zum Ende der Verbindung.
     *
     * @spec SPEC-135 Verbindungsabbruch beim Lesen
     */
    @Test
    fun `ein TLS-Fehler mitten im Text ist vorübergehend`() {
        val begins = listOf("Content-Length: 100\r\n\r\n{", "Transfer-Encoding: chunked\r\n\r\n1\r\n{\r\n", "\r\n{")
        val seen = begins.map { begin ->
            ServerSocket(0, 1, InetAddress.getByName("127.0.0.1")).use { listener ->
                thread(isDaemon = true) { breakTls(listener, begin) }
                val endpoint = Endpoint("https", "127.0.0.1", listener.localPort)
                val target = kinds.copy(access = kinds.access.copy(endpoints = listOf(endpoint)))
                within { connector.readState(target, want()) }.failure
            }
        }
        assertEquals(begins.map { retryable }, seen)
    }

    /**
     * Einen Text über der Grenze von 4 MiB holt der Connector nicht weiter: Er schließt die Verbindung.
     *
     * @spec SPEC-135 Text der Antwort
     */
    @Test
    fun `einen zu langen Text holt der Connector nicht weiter`() {
        answer(readUser, Answer(200, flow = Flow.FLOODING))
        assertEquals(permanent("OPERATION_REJECTED"), connector.read().failure)
        within { awaitClosed() }
    }

    /**
     * Der schreibende Aufruf [key] erhält 401, der Ruf von `beforeWrite` vor dem zweiten Senden liefert `STOP`: Er
     * kommt nach dem neuen Token, danach folgt kein Aufruf.
     */
    private fun stopsBefore(key: String, asks: Int, obj: TargetObject): ProvisioningResult {
        answer(key, 401)
        val seen = mutableListOf<List<String>>()
        val session = Session(stopAt = asks, asked = { seen += trace.toList() })

        val result = within { connector.apply(kindsCommand(obj), session) }

        assertEquals(Outcome.STOPPED, result.outcome, key)
        assertEquals(asks + 1, session.writes, key)
        assertEquals(listOf(key, TOKEN), seen.last().takeLast(2), "401, neues Token, beforeWrite")
        assertEquals(seen.last(), trace, "kein Aufruf nach STOP")
        assertEquals(emptyList<Any>(), result.rejectedRevocations, key)
        return result
    }

    /**
     * Nach 401 auf einen schreibenden Aufruf holt der Connector den Schreibentscheid erneut ein, nach dem neuen Token;
     * bei `STOP` sendet er nicht noch einmal: Entzug, Deaktivieren, Aktivieren, neue Zuordnung und Anlage.
     *
     * @spec SPEC-450 Nr. 6 b) beforeWrite vor dem zweiten Senden
     * @spec SPEC-119 Nr. 3 vor jedem schreibenden Aufruf
     */
    @Test
    fun `STOP vor dem zweiten Senden nach 401 endet mit STOPPED ohne weiteren Aufruf`() {
        val disabling = want(realmViewer, state = TargetObjectState.DISABLED)
        fresh()
        holding()
        answer(deactivate, 204)
        assertEquals(null, stopsBefore(revokeRealm, 2, disabling).failure)

        fresh()
        holding()
        assertEquals(null, stopsBefore(deactivate, 1, disabling).failure)

        fresh()
        stage(enabled = false)
        assertEquals(null, stopsBefore("PUT $u1", 1, want()).failure)

        fresh()
        stage()
        viewerDefined()
        assertEquals(null, stopsBefore(assignRealm, 1, want(realmViewer)).failure)

        fresh()
        val created = stopsBefore("POST /admin/realms/ziel/users", 1, want().copy(externalId = null))
        assertEquals(null to null, created.failure to created.externalId)
    }

    /**
     * `STOP` nach einer gelungenen Anlage, vor dem Aktivieren: `STOPPED` trägt die Kennung.
     *
     * @spec SPEC-450 Nr. 6 b) STOP nach einer Anlage
     */
    @Test
    fun `STOP nach einer gelungenen Anlage nennt die Kennung`() {
        answer("POST /admin/realms/ziel/users", 201)
        val created = """{"id":"u-neu","username":"ada@example.org","enabled":false}"""
        answer("GET /admin/realms/ziel/users/u-neu", 200, created)
        answer("GET /admin/realms/ziel/users/u-neu/role-mappings/realm", 200, "[]")
        val session = Session(stopAt = 1)

        val result = within { connector.apply(command(obj(roles = emptyList())), session) }

        assertEquals(Triple(Outcome.STOPPED, "u-neu", null), Triple(result.outcome, result.externalId, result.failure))
        assertEquals(listOf("POST /admin/realms/ziel/users"), writes())
    }

    /**
     * Wie zuvor nach einem Deaktivieren mit unbekanntem Ausgang: `STOPPED` nennt ihn.
     *
     * @spec SPEC-450 Nr. 6 b) failure bei STOPPED
     */
    @Test
    fun `STOP vor dem zweiten Senden nennt einen früheren unbekannten Ausgang`() {
        holding()
        answer(deactivate, 503)

        val stopped = stopsBefore(revokeRealm, 2, want(realmViewer, state = TargetObjectState.DISABLED))

        assertEquals(ErrorClass.OUTCOME_UNKNOWN, stopped.failure?.errorClass)
    }

    /**
     * `PROCEED` vor dem zweiten Senden: Der Entzug geht zweimal hinaus, mit je einem Ruf von `beforeWrite`; ein
     * lesender Aufruf mit 401 ruft ihn nicht.
     *
     * @spec SPEC-450 Nr. 6 b) beforeWrite vor dem zweiten Senden
     * @spec SPEC-135 401
     */
    @Test
    fun `PROCEED vor dem zweiten Senden wiederholt den Entzug, ein lesender Aufruf fragt nicht`() {
        revoking(Answer(401), Answer(204))
        val session = Session()
        assertEquals(Outcome.ACCEPTED, within { disablingAll(session = session) }.outcome)
        assertEquals(listOf(deactivate, revokeRealm, revokeRealm, revokeGroup, assignRealm), writes())
        assertEquals(writes().size, session.writes)

        fresh()
        answer(readUser, 401)
        stage()
        val reading = Session()
        assertEquals(Outcome.ACCEPTED, within { connector.apply(kindsCommand(want()), reading) }.outcome)
        assertEquals(2 to 0, tokens to reading.writes)
    }

    /**
     * Nach einer Antwort ohne angekündigten Text, 204 oder 200 mit der Länge 0, auf das Deaktivieren und den ersten
     * Entzug geht jeder Aufruf des `apply` über dieselbe Verbindung. Das ist eine Eigenschaft des Connectors; die
     * Spezifikation sagt sie nicht zu.
     */
    @Test
    fun `eine Antwort ohne Text behält die Verbindung`() {
        for (status in listOf(204, 200)) {
            revoking(Answer(status), deactivated = status)
            assertEquals(Outcome.ACCEPTED, within { disablingAll() }.outcome)
            assertEquals(1, ports.values.toSet().size, "Verbindungen mit $status: $ports")
        }
    }

    /**
     * Nach einem 404 mit der Länge 0 auf das Lesen über die Kennung geht die Suche über dieselbe Verbindung und findet
     * keinen Benutzer. Das ist eine Eigenschaft des Connectors; die Spezifikation sagt sie nicht zu.
     */
    @Test
    fun `ein Lesen mit 404 ohne Text behält die Verbindung`() {
        answer(readUser, 404)
        answer(users, 200, "[]")

        val state = connector.read()

        assertEquals(null to emptyList<Any>(), state.failure to state.matches)
        assertEquals(listOf(readUser, users), calls)
        assertEquals(1, ports.values.toSet().size, "Verbindungen: $ports")
    }

    private fun disablingAt(endpoint: Endpoint, target: KeycloakTarget): ProvisioningResult {
        val command = kindsCommand(want(realmViewer, state = TargetObjectState.DISABLED))
        val access = kinds.access.copy(endpoints = listOf(endpoint))
        return within { target.apply(command.copy(target = kinds.copy(access = access)), Session()) }
    }

    /**
     * Ein Entzug mit 200, dessen angekündigter Text ausbleibt, ist lange vor der Zeitgrenze angenommen, und der
     * Connector schließt die Verbindung: mit einer Länge größer 0, in Stücken und bis zum Ende der Verbindung.
     *
     * @spec SPEC-135 Klasse nach dem Status, ohne Warten auf den Text
     */
    @Test
    fun `einen angekündigten Text bricht der Entzug in jeder Form ab`() {
        for (length in listOf("Content-Length: 100\r\n", "Transfer-Encoding: chunked\r\n", "")) {
            revoking()
            VerbatimServer(revokeRealm, "HTTP/1.1 200 OK\r\n$length\r\n").use { server ->
                val result = disablingAt(server.endpoint, connector)

                assertEquals(Outcome.ACCEPTED to null, result.outcome to result.failure, length)
                assertEquals(listOf(deactivate, revokeRealm, revokeGroup, assignRealm), writes(), length)
                within { server.awaitClosed() }
            }
        }
    }

    /**
     * Fehlt nach 200 und der Länge 0 die Leerzeile, sind die Kopfzeilen nicht vollständig: Der Entzug endet an der
     * Zeitgrenze mit unbekanntem Ausgang, und die Verbindung ist geschlossen.
     *
     * @spec SPEC-163 Ende des Aufrufs
     * @spec SPEC-135 Timeout bei einem schreibenden Aufruf
     */
    @Test
    fun `ohne das Ende der Kopfzeilen endet ein Entzug mit der Länge 0 an der Zeitgrenze`() {
        revoking()
        VerbatimServer(revokeRealm, "HTTP/1.1 200 OK\r\nContent-Length: 0\r\n").use { server ->
            val result = disablingAt(server.endpoint, short)

            assertEquals(Outcome.FAILED to ErrorClass.OUTCOME_UNKNOWN, result.outcome to result.failure?.errorClass)
            assertEquals(listOf(deactivate, revokeRealm, revokeGroup), writes())
            within { server.awaitClosed() }
        }
    }

    private companion object {
        /** Obergrenze je Fall, weit über der Zeitgrenze von [short] und weit unter der von [connector]. */
        val LIMIT: Duration = Duration.ofSeconds(10)
    }
}
