package io.github.pt9912.openiam.iam.connector.keycloak

import com.sun.net.httpserver.HttpServer
import com.sun.net.httpserver.HttpsConfigurator
import com.sun.net.httpserver.HttpsServer
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.FoundBy
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.time.Duration
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLParameters
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager

/**
 * Klassifikation der Antworten, Reihenfolge der Aufrufe, Transport und Zeitgrenzen; der Server steht in
 * [TargetTestBase].
 */
class KeycloakTargetTest : TargetTestBase() {
    /**
     * @spec SPEC-220 Nr. 6 a)
     * @spec SPEC-220 Nr. 2 Teiltreffer scheiden aus
     * @spec SPEC-220 Nr. 3 Vergleich ohne Groß-/Kleinschreibung
     */
    @Test
    fun `Lesen ohne Treffer, mit Treffer und Differenzen, ohne die Standard-Rolle`() {
        answer(users, 200, "[]")
        assertTrue(connector.readState(ref, obj()).matches.isEmpty())

        answer(users, 200, """[{"id":"u-1","username":"ADA@example.org","enabled":true},{"id":"u-2","username":"ada@example.org.x"}]""")
        answer("GET /admin/realms/ziel/users/u-1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer(
            "GET /admin/realms/ziel/users/u-1/role-mappings/realm",
            200,
            """[{"id":"r-e","name":"editor"},{"id":"r-d","name":"default-roles-ziel"},{"id":"r-x","name":"fremd"}]""",
        )
        val match = connector.readState(ref, obj()).matches.single()
        assertEquals(FoundBy.MATCH_VALUE, match.foundBy)
        assertEquals(listOf("editor", "fremd"), match.assignments.map { it.name })
        assertEquals(listOf(DifferenceKind.REVOKE to "editor", DifferenceKind.ASSIGN to "viewer"), match.differences.map { it.kind to it.name })
    }

    /** Antworten für das Lesen des Benutzers [id] mit den Realm-Rollen [roles]; Gruppen liefert der Server leer. */
    private fun readable(id: String, username: String, roles: String = "[]") {
        answer("GET /admin/realms/ziel/users/$id", 200, """{"id":"$id","username":"$username","enabled":true}""")
        answer("GET /admin/realms/ziel/users/$id/role-mappings/realm", 200, roles)
    }

    /**
     * Die Suche über das Abgleichsmerkmal findet zwei, dann drei Benutzer, deren `username` dem Abgleichswert ohne
     * Groß-/Kleinschreibung gleicht. `readState` liest jeden mit seinen Zuordnungen und liefert alle in `matches`, in der
     * Reihenfolge der Suche; `failure` bleibt leer. Den Ausgang `MATCH_AMBIGUOUS` des Auftrags bildet das Framework aus
     * der Zahl der Treffer; der Fall prüft ihn nicht.
     *
     * @spec SPEC-450 Nr. 5 mehr als ein Treffer, alle vollständig gelesen in matches, ohne failure
     * @spec SPEC-220 Nr. 4 mehr als ein Benutzer über das Abgleichsmerkmal, readState liefert jeden als Treffer ohne failure
     */
    @Test
    fun `zwei und drei Benutzer mit demselben Abgleichsmerkmal liefert readState alle als Treffer ohne failure`() {
        answer(users, 200, """[{"id":"u-1","username":"ada@example.org"},{"id":"u-2","username":"Ada@Example.org"}]""")
        readable("u-1", "ada@example.org", """[{"id":"r-v","name":"viewer"}]""")
        readable("u-2", "Ada@Example.org", """[{"id":"r-e","name":"editor"}]""")

        val two = connector.readState(ref, obj())

        assertEquals(null, two.failure)
        assertEquals(listOf("u-1", "u-2"), two.matches.map { it.externalId })
        assertEquals(listOf(listOf("viewer"), listOf("editor")), two.matches.map { match -> match.assignments.map { it.name } })
        assertTrue(two.matches.all { it.foundBy == FoundBy.MATCH_VALUE })

        answer(
            users,
            200,
            """[{"id":"u-1","username":"ada@example.org"},{"id":"u-2","username":"Ada@Example.org"},{"id":"u-3","username":"ADA@example.org"}]""",
        )
        listOf("u-1", "u-2", "u-3").forEach { readable(it, "ada@example.org") }

        val three = connector.readState(ref, obj())

        assertEquals(null, three.failure)
        assertEquals(listOf("u-1", "u-2", "u-3"), three.matches.map { it.externalId })
    }

    /**
     * @spec SPEC-135
     * @spec LH-FA-25 Negative fehlende Adminrechte
     */
    @Test
    fun `lesender 5xx und 429 sind ohne Zielwirkung, 403 ist dauerhaft`() {
        answer(users, 503)
        assertEquals(ErrorClass.RETRYABLE, connector.readState(ref, obj()).failure!!.errorClass)
        answer(users, 429)
        assertEquals(ErrorClass.RETRYABLE, connector.readState(ref, obj()).failure!!.errorClass)
        answer(users, 403)
        val forbidden = connector.readState(ref, obj()).failure!!
        assertEquals(ErrorClass.PERMANENT, forbidden.errorClass)
        assertEquals("INSUFFICIENT_RIGHTS", forbidden.reasonCode)
    }

    /** @spec SPEC-135 */
    @Test
    fun `401 erneuert das Token einmal, danach ist es CREDENTIALS_INVALID`() {
        answer(users, 401)
        answer(users, 401)
        val failure = connector.readState(ref, obj()).failure!!
        assertEquals("CREDENTIALS_INVALID", failure.reasonCode)
        assertEquals(2, tokens)
        assertEquals(2, calls.size)
    }

    /**
     * @spec SPEC-135
     * @spec SPEC-450 Nr. 6 a)
     */
    @Test
    fun `schreibender 5xx hat unbekannten Ausgang, 409 bei der Anlage ist ALREADY_PRESENT`() {
        answer("POST /admin/realms/ziel/users", 500)
        assertEquals(ErrorClass.OUTCOME_UNKNOWN, connector.apply(command(obj()), Session()).failure!!.errorClass)
        answer("POST /admin/realms/ziel/users", 409)
        assertEquals(Outcome.ALREADY_PRESENT, connector.apply(command(obj()), Session()).outcome)
    }

    /**
     * @spec SPEC-450 Nr. 6 c)
     * @spec SPEC-450 Nr. 6 f)
     */
    @Test
    fun `Anlage meldet die Kennung vor dem nächsten Aufruf, Entzüge vor neuen Zuordnungen`() {
        answer("POST /admin/realms/ziel/users", 201)
        answer("GET /admin/realms/ziel/users/u-neu", 200, """{"id":"u-neu","username":"ada@example.org","enabled":true}""")
        answer("GET /admin/realms/ziel/users/u-neu/role-mappings/realm", 200, """[{"id":"r-e","name":"editor"}]""")
        answer("DELETE /admin/realms/ziel/users/u-neu/role-mappings/realm", 204)
        answer("GET /admin/realms/ziel/users/u-neu/role-mappings/realm/available", 200, """[{"id":"r-v","name":"viewer"}]""")
        answer("POST /admin/realms/ziel/users/u-neu/role-mappings/realm", 204)
        val session = Session()

        val result = connector.apply(command(obj()), session)

        assertEquals(Outcome.ACCEPTED, result.outcome)
        assertEquals("u-neu", result.externalId)
        assertEquals(listOf("u-neu"), session.delivered)
        assertEquals(3, session.writes)
        assertEquals(
            listOf(
                "POST /admin/realms/ziel/users",
                "GET /admin/realms/ziel/users/u-neu",
                "GET /admin/realms/ziel/users/u-neu/role-mappings/realm",
                "GET /admin/realms/ziel/users/u-neu/groups",
                "DELETE /admin/realms/ziel/users/u-neu/role-mappings/realm",
                "GET /admin/realms/ziel/users/u-neu/role-mappings/realm/available",
                "POST /admin/realms/ziel/users/u-neu/role-mappings/realm",
            ),
            calls,
        )
    }

    /** @spec SPEC-450 Nr. 6 b) */
    @Test
    fun `nach STOP folgt kein schreibender Aufruf`() {
        assertEquals(Outcome.STOPPED, connector.apply(command(obj()), Session(stopAt = 0)).outcome)
        assertTrue(calls.isEmpty())
    }

    /**
     * @spec SPEC-220 Nr. 2 Rolle in keinem von beiden
     * @spec SPEC-135 404 auf Rolle der Abbildung
     * @spec LH-FA-25 Negative nicht vorhandene Rolle oder Gruppe
     */
    @Test
    fun `eine verlangte Rolle, die das Ziel nicht führt, ist TARGET_DEFINITION_MISSING`() {
        answer("GET /admin/realms/ziel/users/u-1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer("GET /admin/realms/ziel/users/u-1/role-mappings/realm", 200, "[]")
        answer("GET /admin/realms/ziel/users/u-1/role-mappings/realm/available", 200, "[]")
        val failure = connector.apply(command(obj(externalId = "u-1")), Session()).failure!!
        assertEquals("TARGET_DEFINITION_MISSING", failure.reasonCode)
        assertTrue(calls.none { it.startsWith("POST") })
    }

    /**
     * Eine Abbildung mit dem Realm `master` erreicht den Connector: `readState` in den Schreibweisen `master`, `Master`
     * und `MASTER` und `apply` in denselben drei enden dauerhaft mit `MAPPING_VIOLATION`, ohne Aufruf am Ziel, ohne Token und
     * ohne `beforeWrite`. Grenze: Die Abweisung in `checkMapping`, beim Vorlegen und beim Freigeben prüft der Fall nicht,
     * der Port führt `checkMapping` nicht; Träger: slice-247.
     *
     * @spec SPEC-220 Nr. 1 a) readState und apply mit dem Realm master in jeder Schreibweise dauerhaft MAPPING_VIOLATION, ohne Aufruf am Ziel und ohne Token
     */
    @Test
    fun `Realm master ist kein Ziel`() {
        fun master(realm: String) = ref.copy(mapping = ref.mapping.copy(scope = mapOf("realm" to listOf(realm))))
        listOf("master", "Master", "MASTER").forEach { realm ->
            val failure = connector.readState(master(realm), obj()).failure!!
            assertEquals(ErrorClass.PERMANENT to "MAPPING_VIOLATION", failure.errorClass to failure.reasonCode, realm)
        }
        listOf("master", "Master", "MASTER").forEach { realm ->
            val session = Session()

            val applied = connector.apply(command(obj()).copy(target = master(realm)), session)

            assertEquals(Outcome.FAILED, applied.outcome, realm)
            assertEquals(ErrorClass.PERMANENT to "MAPPING_VIOLATION", applied.failure!!.errorClass to applied.failure!!.reasonCode, realm)
            assertTrue(session.order.isEmpty(), "kein beforeWrite und kein Kennzeichen: $realm ${session.order}")
        }
        assertEquals(0, tokens)
        assertTrue(calls.isEmpty(), calls.toString())
    }

    /**
     * @spec SPEC-141 Nr. 3 b)
     * @spec LH-FA-25 Negative Verbindung ohne Transportabsicherung
     */
    @Test
    fun `ohne https keine Verbindung und kein Geheimnis, TRANSPORT_NOT_SECURED`() {
        val plain = ref.copy(access = ref.access.copy(endpoints = listOf(Endpoint("http", "127.0.0.1", server.address.port))))
        val read = connector.readState(plain, obj()).failure!!
        assertEquals(ErrorClass.PERMANENT, read.errorClass)
        assertEquals("TRANSPORT_NOT_SECURED", read.reasonCode)
        val apply = connector.apply(ProvisioningCommand("cmd", "corr", plain, obj()), Session())
        assertEquals("TRANSPORT_NOT_SECURED", apply.failure!!.reasonCode)
        assertEquals(0, tokens)
        assertTrue(calls.isEmpty())
    }

    /**
     * @spec SPEC-267 Nr. 7 Vertrauensanker der Plattform
     * @spec SPEC-141 Nr. 3 b)
     */
    @Test
    fun `ohne Anker gelten die der Plattform, ein selbst signiertes Zertifikat ist TRANSPORT_NOT_SECURED`() {
        val platform = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") })
        val failure = platform.readState(ref, obj()).failure!!
        assertEquals("TRANSPORT_NOT_SECURED", failure.reasonCode)
        assertEquals(0, tokens)
    }

    /**
     * @spec SPEC-267 Nr. 7 Pfad bis zu einem Vertrauensanker
     * @spec SPEC-141 Nr. 3 b)
     */
    @Test
    fun `ein Zertifikat, das nicht zum Anker führt, ist TRANSPORT_NOT_SECURED, ohne dass das Geheimnis ankommt`() {
        val foreign = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") }, anchors(OTHER))
        val read = foreign.readState(ref, obj()).failure!!
        assertEquals(ErrorClass.PERMANENT, read.errorClass)
        assertEquals("TRANSPORT_NOT_SECURED", read.reasonCode)
        assertEquals("TRANSPORT_NOT_SECURED", foreign.apply(command(obj()), Session()).failure!!.reasonCode)
        assertEquals(0, tokens)
        assertTrue(calls.isEmpty())
    }

    /** @spec SPEC-267 Nr. 7 Servername nach RFC 6125 */
    @Test
    fun `ein Zertifikat vom Anker mit anderem Servernamen ist TRANSPORT_NOT_SECURED`() {
        val named = https(OTHER)
        try {
            val trusting = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") }, anchors(OTHER))
            val target = ref.copy(access = ref.access.copy(endpoints = listOf(Endpoint("https", "127.0.0.1", named.address.port))))
            assertEquals("TRANSPORT_NOT_SECURED", trusting.readState(target, obj()).failure!!.reasonCode)
            assertEquals(0, tokens)
        } finally {
            named.stop(0)
        }
    }

    /**
     * @spec SPEC-267 Nr. 7 Prüfung nicht abschaltbar
     * @spec SPEC-141 Nr. 3 b)
     */
    @Test
    fun `die Eigenschaft der JDK gegen die Prüfung des Servernamens wirkt nicht`() {
        val probe = ProcessBuilder(
            "${System.getProperty("java.home")}/bin/java", "-Djdk.internal.httpclient.disableHostnameVerification=true",
            "-cp", System.getProperty("java.class.path"), ServernameProbe::class.java.name,
        ).redirectErrorStream(true).start()
        val finished = probe.waitFor(120, TimeUnit.SECONDS)
        if (!finished) probe.destroyForcibly()
        val output = probe.inputStream.bufferedReader().use { it.readText() }
        assertTrue(finished, output)
        assertEquals("TRANSPORT_NOT_SECURED", output.trim().lines().last(), output)
    }

    /**
     * Eigener Prozess mit der Eigenschaft, die der HTTP-Client der JDK einmal je Prozess liest: Server mit dem Zertifikat
     * für einen anderen Namen, Connector mit ihm als Anker; meldet den `reasonCode` des Lesens oder `ohne Fehler`.
     */
    object ServernameProbe {
        @JvmStatic
        fun main(args: Array<String>) {
            val server = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
                httpsConfigurator = HttpsConfigurator(serverTls(OTHER))
                createContext("/") { exchange ->
                    exchange.requestBody.use { it.readAllBytes() }
                    val body = """{"access_token":"t"}""".toByteArray()
                    exchange.sendResponseHeaders(200, body.size.toLong())
                    exchange.responseBody.use { it.write(body) }
                }
                start()
            }
            try {
                val target = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") }, anchors(OTHER))
                val ref = TargetRef(
                    TenantId("t-1"), "kc", 1,
                    TargetMapping(scope = mapOf("realm" to listOf("ziel")), objects = emptyList(), entitlements = emptyList(), positiveList = emptyList()),
                    TargetAccess("b", listOf(Endpoint("https", "127.0.0.1", server.address.port)), listOf(SecretRef("s", "kc"))),
                )
                val obj = TargetObject(UUID.randomUUID(), "user", TypedValue.Text("ada@example.org"), externalId = "u-1")
                println(target.readState(ref, obj).failure?.reasonCode ?: "ohne Fehler")
            } finally {
                server.stop(0)
            }
        }
    }

    private fun elapsed(work: () -> Unit): Duration {
        val start = System.nanoTime()
        work()
        return Duration.ofNanos(System.nanoTime() - start)
    }

    /**
     * Server, der jede Antwort der Admin-API außer denen des Selbsttests (Pflichtmenge, sofort) bis zum Ende von
     * [work] zurückhält, mit [slowToken] auch die des Token-Aufrufs.
     */
    private fun <T> slow(slowToken: Boolean, work: (Endpoint) -> T): T {
        val workers = Executors.newCachedThreadPool()
        val released = CountDownLatch(1)
        val slow = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
            httpsConfigurator = HttpsConfigurator(serverTls(LOCAL))
            executor = workers
            createContext("/") { exchange ->
                val token = exchange.requestURI.rawPath.endsWith("/openid-connect/token")
                val query = exchange.requestURI.rawQuery?.let { "?$it" } ?: ""
                val selfTest = selfTestAnswer("${exchange.requestMethod} ${exchange.requestURI.rawPath}$query")
                exchange.requestBody.use { it.readAllBytes() }
                if (selfTest == null && (!token || slowToken)) released.await()
                val body = selfTest?.second?.toByteArray()
                    ?: if (token) """{"access_token":"t"}""".toByteArray() else "[]".toByteArray()
                exchange.sendResponseHeaders(selfTest?.first ?: if (token) 200 else 201, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            }
            start()
        }
        try {
            return work(Endpoint("https", "127.0.0.1", slow.address.port))
        } finally {
            released.countDown()
            slow.stop(0)
            workers.shutdownNow()
        }
    }

    private val shortRequest = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") }, anchors(LOCAL), TargetTimeouts(request = Duration.ofMillis(300)))

    /**
     * @spec SPEC-163 Budget je Aufruf
     * @spec SPEC-135 Timeout bei lesendem Aufruf
     */
    @Test
    fun `die Zeitgrenze je Aufruf folgt TargetTimeouts, auch beim Token`() {
        slow(slowToken = true) { endpoint ->
            val target = ref.copy(access = ref.access.copy(endpoints = listOf(endpoint)))
            var failure: ConnectorFailure? = null
            val took = elapsed { failure = shortRequest.readState(target, obj()).failure }
            assertEquals(ErrorClass.RETRYABLE, failure!!.errorClass)
            assertTrue(took < Duration.ofSeconds(4), "nach $took")
        }
    }

    /**
     * @spec SPEC-163 Budget je Aufruf
     * @spec SPEC-135 Timeout bei schreibendem Aufruf
     */
    @Test
    fun `die Zeitgrenze des Schreibaufrufs folgt TargetTimeouts, der Ausgang ist unbekannt`() {
        slow(slowToken = false) { endpoint ->
            val target = ref.copy(access = ref.access.copy(endpoints = listOf(endpoint)))
            var failure: ConnectorFailure? = null
            val took = elapsed { failure = shortRequest.apply(ProvisioningCommand("cmd", "corr", target, obj()), Session()).failure }
            assertEquals(ErrorClass.OUTCOME_UNKNOWN, failure!!.errorClass)
            assertTrue(took < Duration.ofSeconds(4), "nach $took")
        }
    }

    /** @spec SPEC-162 Budget für den Verbindungsaufbau */
    @Test
    fun `die Zeitgrenze des Verbindungsaufbaus folgt TargetTimeouts und umfasst den Handshake`() {
        ServerSocket(0, 50, InetAddress.getByName("127.0.0.1")).use { silent ->
            val short = KeycloakTarget(
                { _ -> SecretValue.ClientCredentials("c", "s") },
                anchors(LOCAL),
                TargetTimeouts(connect = Duration.ofMillis(300), request = Duration.ofSeconds(10)),
            )
            val target = ref.copy(access = ref.access.copy(endpoints = listOf(Endpoint("https", "127.0.0.1", silent.localPort))))
            var failure: ConnectorFailure? = null
            val took = elapsed { failure = short.readState(target, obj()).failure }
            assertEquals(ErrorClass.RETRYABLE, failure!!.errorClass)
            assertTrue(took < Duration.ofSeconds(4), "nach $took")
        }
    }

    /**
     * @spec SPEC-267 Nr. 7 Prüfung nicht abschaltbar
     * @spec SPEC-141 Nr. 3 b)
     */
    @Test
    fun `die Zertifikatsprüfung ist nicht einstellbar, kein Konstruktor nimmt Kontext, Trust-Manager oder Fabrik`() {
        val forbidden = listOf(
            SSLContext::class.java, TrustManager::class.java, SSLParameters::class.java, SSLSocketFactory::class.java,
            HostnameVerifier::class.java,
        )
        val parameters = KeycloakTarget::class.java.constructors.flatMap { it.parameterTypes.toList() }
        assertTrue(parameters.isNotEmpty())
        assertTrue(parameters.none { type -> forbidden.any { it.isAssignableFrom(type) } }, parameters.toString())
    }

    private fun disableRevocations(put: Int, delete: Int): Pair<Outcome, String?> {
        answer("GET /admin/realms/ziel/users/u-1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer("GET /admin/realms/ziel/users/u-1/role-mappings/realm", 200, """[{"id":"r-e","name":"editor"}]""")
        answer("PUT /admin/realms/ziel/users/u-1", put)
        answer("DELETE /admin/realms/ziel/users/u-1/role-mappings/realm", delete)
        val revocations = obj(externalId = "u-1", roles = listOf("viewer")).copy(state = TargetObjectState.DISABLED)
        val result = connector.apply(command(revocations), Session())
        return result.outcome to result.failure?.reasonCode
    }

    /**
     * @spec SPEC-220 Nr. 5 Deaktivieren zuerst
     * @spec SPEC-450 Nr. 6 f)
     */
    @Test
    fun `bei DISABLED deaktiviert der Connector zuerst, dann entzieht er, dann ordnet er zu`() {
        answer("GET /admin/realms/ziel/users/u-1/role-mappings/realm/available", 200, """[{"id":"r-v","name":"viewer"}]""")
        answer("POST /admin/realms/ziel/users/u-1/role-mappings/realm", 204)

        assertEquals(Outcome.ACCEPTED to null, disableRevocations(put = 204, delete = 204))

        assertEquals(
            listOf(
                "GET /admin/realms/ziel/users/u-1",
                "PUT /admin/realms/ziel/users/u-1",
                "GET /admin/realms/ziel/users/u-1/role-mappings/realm",
                "GET /admin/realms/ziel/users/u-1/groups",
                "DELETE /admin/realms/ziel/users/u-1/role-mappings/realm",
                "GET /admin/realms/ziel/users/u-1/role-mappings/realm/available",
                "POST /admin/realms/ziel/users/u-1/role-mappings/realm",
            ),
            calls,
        )
        assertEquals("""{"enabled":false}""", bodies[1])
    }

    /**
     * @spec SPEC-137 Nr. 11 e)
     * @spec SPEC-220 Nr. 5 a)
     */
    @Test
    fun `weist Keycloak den Entzug der Rollen mit 403 ab, ist das Konto dennoch deaktiviert und kein Recht vergeben`() {
        assertEquals(Outcome.FAILED to "INSUFFICIENT_RIGHTS", disableRevocations(put = 204, delete = 403))

        assertTrue("PUT /admin/realms/ziel/users/u-1" in calls, calls.toString())
        assertEquals("""{"enabled":false}""", bodies[calls.indexOf("PUT /admin/realms/ziel/users/u-1")])
        assertTrue(calls.none { it.startsWith("POST") || it.endsWith("/available") }, calls.toString())
    }

    /**
     * @spec SPEC-137 Nr. 11 e)
     * @spec SPEC-135 übrige 4xx
     */
    @Test
    fun `jede dauerhafte Abweisung des Deaktivierens hält den Entzug nicht auf, hier 400`() {
        assertEquals(Outcome.FAILED to "OPERATION_REJECTED", disableRevocations(put = 400, delete = 204))

        assertTrue("DELETE /admin/realms/ziel/users/u-1/role-mappings/realm" in calls, calls.toString())
        assertTrue(calls.none { it.startsWith("POST") || it.endsWith("/available") }, calls.toString())
    }

    /**
     * @spec SPEC-137 Nr. 11 d) keine Anmeldung
     * @spec SPEC-135 401
     */
    @Test
    fun `ohne Anmeldung ist das Deaktivieren nicht abgewiesen, und kein Entzug folgt`() {
        answer("PUT /admin/realms/ziel/users/u-1", 401)
        assertEquals(Outcome.FAILED to "CREDENTIALS_INVALID", disableRevocations(put = 401, delete = 204))

        assertTrue(calls.none { it.startsWith("DELETE") }, calls.toString())
    }

    /** @spec SPEC-220 Nr. 5 a) */
    @Test
    fun `weist Keycloak das Deaktivieren mit 403 ab, gehen die Entzüge dennoch und kein Recht danach`() {
        assertEquals(Outcome.FAILED to "INSUFFICIENT_RIGHTS", disableRevocations(put = 403, delete = 204))

        assertTrue("DELETE /admin/realms/ziel/users/u-1/role-mappings/realm" in calls, calls.toString())
        assertTrue(calls.none { it.startsWith("POST") || it.endsWith("/available") }, calls.toString())
        assertEquals(1, calls.count { it.startsWith("PUT") }, "kein zweites Deaktivieren und kein Aktivieren")
    }

    /**
     * @spec SPEC-141 Nr. 3 b)
     * @spec LH-FA-25 Negative Verbindung ohne Transportabsicherung
     */
    @Test
    fun `eine Gegenstelle ohne TLS hinter https ist TRANSPORT_NOT_SECURED, ohne dass das Geheimnis ankommt`() {
        val plain = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
            createContext("/") { exchange -> plainCalls++; exchange.sendResponseHeaders(200, -1); exchange.close() }
            start()
        }
        try {
            val target = ref.copy(access = ref.access.copy(endpoints = listOf(Endpoint("https", "127.0.0.1", plain.address.port))))
            val read = connector.readState(target, obj()).failure!!
            assertEquals(ErrorClass.PERMANENT, read.errorClass)
            assertEquals("TRANSPORT_NOT_SECURED", read.reasonCode)
            val apply = connector.apply(ProvisioningCommand("cmd", "corr", target, obj()), Session())
            assertEquals("TRANSPORT_NOT_SECURED", apply.failure!!.reasonCode)
            assertEquals(0, plainCalls)
        } finally {
            plain.stop(0)
        }
    }
}
