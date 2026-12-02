package io.github.pt9912.openiam.iam.connector.keycloak

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import com.sun.net.httpserver.HttpsConfigurator
import com.sun.net.httpserver.HttpsServer
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import io.github.pt9912.openiam.iam.api.Correlation
import io.github.pt9912.openiam.iam.api.DifferenceKind
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.FoundBy
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult.Outcome
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import io.github.pt9912.openiam.iam.api.WriteDecision
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.nio.file.Files
import java.security.KeyStore
import java.time.Duration
import java.util.Collections
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLParameters
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager

/**
 * Klassifikation der Antworten nach SPEC-135, Reihenfolge der Aufrufe nach SPEC-450 Nr. 6 und Transport nach SPEC-141
 * Nr. 3 und SPEC-267 Nr. 7, gegen einen lokalen HTTPS-Server, der die Admin-API nachstellt. Seine Zertifikate erzeugt
 * `keytool` der Test-JDK je Lauf; der Connector erhält allein das für `127.0.0.1` als Vertrauensanker. Jede Antwort legt
 * der Fall fest; der Server zeichnet die Aufrufe auf.
 */
class KeycloakTargetTest {
    private val calls: MutableList<String> = Collections.synchronizedList(mutableListOf())
    private val bodies: MutableList<String> = Collections.synchronizedList(mutableListOf())
    private val answers = ConcurrentHashMap<String, ArrayDeque<Pair<Int, String>>>()
    @Volatile
    private var tokens = 0
    private var plainCalls = 0
    /** Threads der Testserver; ein Handler, der wartet, hält die übrigen nicht auf. */
    private val workers = Executors.newCachedThreadPool()
    private val server = https(LOCAL)

    private fun https(keys: KeyStore): HttpsServer = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        httpsConfigurator = HttpsConfigurator(serverTls(keys))
        executor = workers
        createContext("/") { exchange -> handle(exchange) }
        start()
    }

    @AfterEach
    fun stop() {
        server.stop(0)
        workers.shutdownNow()
    }

    /**
     * Liest die Anfrage ganz, bevor er antwortet.
     * Grenze: Der HTTPS-Server der JDK übersieht eine Anfrage, deren TLS-Satz er beim Lesen des Rests der vorigen schon
     * vom Socket geholt hat (`SSLStreams`, `isDataBuffered`); sie bliebe bis zur Zeitgrenze des Clients liegen. Antwortet
     * ein Handler vor dem Lesen, sendet der Client den Rest erst danach, unmittelbar vor der nächsten Anfrage.
     */
    private fun handle(exchange: HttpExchange) {
        val path = exchange.requestURI.rawPath + (exchange.requestURI.rawQuery?.let { "?$it" } ?: "")
        val key = "${exchange.requestMethod} $path"
        val request = exchange.requestBody.use { String(it.readAllBytes()) }
        val (status, body) = if (path.endsWith("/openid-connect/token")) {
            tokens++
            200 to """{"access_token":"t$tokens"}"""
        } else {
            calls += key
            bodies += request
            answers[key]?.removeFirstOrNull() ?: if (key.startsWith("GET ") && path.endsWith("/groups")) 200 to "[]" else 404 to ""
        }
        if (status == 201) exchange.responseHeaders.add("Location", "http://x/admin/realms/ziel/users/u-neu")
        val bytes = body.toByteArray()
        exchange.sendResponseHeaders(status, if (bytes.isEmpty()) -1 else bytes.size.toLong())
        if (bytes.isNotEmpty()) exchange.responseBody.use { it.write(bytes) }
        exchange.close()
    }

    private fun answer(key: String, status: Int, body: String = "") {
        answers.getOrPut(key) { ArrayDeque() }.add(status to body)
    }

    private val connector = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") }, anchors(LOCAL))
    private val ref = TargetRef(
        TenantId("t-1"),
        "kc",
        1,
        TargetMapping(
            scope = mapOf("realm" to listOf("ziel")),
            objects = listOf(ObjectMapping("identity", "user", AccountRule(AccountRule.Mode.ENTITLED), Correlation("username", "email"))),
            entitlements = emptyList(),
            positiveList = listOf(TargetGrant("REALM_ROLE", "viewer"), TargetGrant("REALM_ROLE", "editor")),
        ),
        TargetAccess("b", listOf(Endpoint("https", "127.0.0.1", server.address.port)), listOf(SecretRef("s", "kc"))),
    )
    private val users = "GET /admin/realms/ziel/users?username=ada%40example.org&exact=true&first=0&max=100"

    private fun obj(externalId: String? = null, roles: List<String> = listOf("viewer")) = TargetObject(
        UUID.randomUUID(),
        "user",
        TypedValue.Text("ada@example.org"),
        externalId = externalId,
        state = TargetObjectState.ACTIVE,
        assignments = roles.map { TargetGrant("REALM_ROLE", it) },
    )

    private class Session(private val stopAt: Int = Int.MAX_VALUE) : ApplySession {
        var writes = 0
        val delivered = mutableListOf<String>()

        override fun beforeWrite(): WriteDecision = if (++writes > stopAt) WriteDecision.STOP else WriteDecision.PROCEED

        override fun recordDelivered(externalId: String) {
            delivered += externalId
        }
    }

    private fun command(obj: TargetObject) = ProvisioningCommand("cmd", "corr", ref, obj)

    @Test
    fun `Lesen ohne Treffer, mit Treffer und Differenzen, ohne die Standard-Rolle`() {
        answer(users, 200, "[]")
        assertTrue(connector.readState(ref, obj()).matches.isEmpty())

        answer(users, 200, """[{"id":"u-1","username":"ADA@example.org","enabled":true},{"id":"u-2","username":"ada@example.org.x"}]""")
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

    @Test
    fun `zwei Benutzer mit demselben Abgleichsmerkmal sind mehrdeutig`() {
        answer(users, 200, """[{"id":"u-1","username":"ada@example.org"},{"id":"u-2","username":"Ada@Example.org"}]""")
        assertEquals(ErrorClass.AMBIGUOUS, connector.readState(ref, obj()).failure!!.errorClass)
    }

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

    @Test
    fun `401 erneuert das Token einmal, danach ist es CREDENTIALS_INVALID`() {
        answer(users, 401)
        answer(users, 401)
        val failure = connector.readState(ref, obj()).failure!!
        assertEquals("CREDENTIALS_INVALID", failure.reasonCode)
        assertEquals(2, tokens)
        assertEquals(2, calls.size)
    }

    @Test
    fun `schreibender 5xx hat unbekannten Ausgang, 409 bei der Anlage ist ALREADY_PRESENT`() {
        answer("POST /admin/realms/ziel/users", 500)
        assertEquals(ErrorClass.OUTCOME_UNKNOWN, connector.apply(command(obj()), Session()).failure!!.errorClass)
        answer("POST /admin/realms/ziel/users", 409)
        assertEquals(Outcome.ALREADY_PRESENT, connector.apply(command(obj()), Session()).outcome)
    }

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

    @Test
    fun `nach STOP folgt kein schreibender Aufruf`() {
        assertEquals(Outcome.STOPPED, connector.apply(command(obj()), Session(stopAt = 0)).outcome)
        assertTrue(calls.isEmpty())
    }

    @Test
    fun `eine verlangte Rolle, die das Ziel nicht führt, ist TARGET_DEFINITION_MISSING`() {
        answer("GET /admin/realms/ziel/users/u-1", 200, """{"id":"u-1","username":"ada@example.org","enabled":true}""")
        answer("GET /admin/realms/ziel/users/u-1/role-mappings/realm", 200, "[]")
        answer("GET /admin/realms/ziel/users/u-1/role-mappings/realm/available", 200, "[]")
        val failure = connector.apply(command(obj(externalId = "u-1")), Session()).failure!!
        assertEquals("TARGET_DEFINITION_MISSING", failure.reasonCode)
        assertTrue(calls.none { it.startsWith("POST") })
    }

    @Test
    fun `Realm master ist kein Ziel`() {
        val master = ref.copy(mapping = ref.mapping.copy(scope = mapOf("realm" to listOf("Master"))))
        assertEquals("MAPPING_VIOLATION", connector.readState(master, obj()).failure!!.reasonCode)
        assertEquals(0, tokens)
    }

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

    @Test
    fun `ohne Anker gelten die der Plattform, ein selbst signiertes Zertifikat ist TRANSPORT_NOT_SECURED`() {
        val platform = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") })
        val failure = platform.readState(ref, obj()).failure!!
        assertEquals("TRANSPORT_NOT_SECURED", failure.reasonCode)
        assertEquals(0, tokens)
    }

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

    /** Server, der jede Antwort der Admin-API um 10 s verzögert, mit [slowToken] auch die des Token-Aufrufs. */
    private fun <T> slow(slowToken: Boolean, work: (Endpoint) -> T): T {
        val workers = Executors.newCachedThreadPool()
        val slow = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
            httpsConfigurator = HttpsConfigurator(serverTls(LOCAL))
            executor = workers
            createContext("/") { exchange ->
                val token = exchange.requestURI.rawPath.endsWith("/openid-connect/token")
                exchange.requestBody.use { it.readAllBytes() }
                if (!token || slowToken) Thread.sleep(10_000)
                val body = if (token) """{"access_token":"t"}""".toByteArray() else "[]".toByteArray()
                exchange.sendResponseHeaders(if (token) 200 else 201, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            }
            start()
        }
        try {
            return work(Endpoint("https", "127.0.0.1", slow.address.port))
        } finally {
            slow.stop(0)
            workers.shutdownNow()
        }
    }

    private val shortRequest = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") }, anchors(LOCAL), TargetTimeouts(request = Duration.ofMillis(300)))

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

    @Test
    fun `weist Keycloak den Entzug der Rollen mit 403 ab, ist das Konto dennoch deaktiviert und kein Recht vergeben`() {
        assertEquals(Outcome.FAILED to "INSUFFICIENT_RIGHTS", disableRevocations(put = 204, delete = 403))

        assertTrue("PUT /admin/realms/ziel/users/u-1" in calls, calls.toString())
        assertEquals("""{"enabled":false}""", bodies[calls.indexOf("PUT /admin/realms/ziel/users/u-1")])
        assertTrue(calls.none { it.startsWith("POST") || it.endsWith("/available") }, calls.toString())
    }

    @Test
    fun `jede dauerhafte Abweisung des Deaktivierens hält den Entzug nicht auf, hier 400`() {
        assertEquals(Outcome.FAILED to "OPERATION_REJECTED", disableRevocations(put = 400, delete = 204))

        assertTrue("DELETE /admin/realms/ziel/users/u-1/role-mappings/realm" in calls, calls.toString())
        assertTrue(calls.none { it.startsWith("POST") || it.endsWith("/available") }, calls.toString())
    }

    @Test
    fun `ohne Anmeldung ist das Deaktivieren nicht abgewiesen, und kein Entzug folgt`() {
        answer("PUT /admin/realms/ziel/users/u-1", 401)
        assertEquals(Outcome.FAILED to "CREDENTIALS_INVALID", disableRevocations(put = 401, delete = 204))

        assertTrue(calls.none { it.startsWith("DELETE") }, calls.toString())
    }

    @Test
    fun `weist Keycloak das Deaktivieren mit 403 ab, gehen die Entzüge dennoch und kein Recht danach`() {
        assertEquals(Outcome.FAILED to "INSUFFICIENT_RIGHTS", disableRevocations(put = 403, delete = 204))

        assertTrue("DELETE /admin/realms/ziel/users/u-1/role-mappings/realm" in calls, calls.toString())
        assertTrue(calls.none { it.startsWith("POST") || it.endsWith("/available") }, calls.toString())
        assertEquals(1, calls.count { it.startsWith("PUT") }, "kein zweites Deaktivieren und kein Aktivieren")
    }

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
    fun `bei 429 hört der Connector auf, kein Entzug folgt`() {
        assertEquals(Outcome.FAILED to "RETRYABLE", disabling(put = 429))

        assertTrue(calls.none { it.startsWith("DELETE") }, calls.toString())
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

    private companion object {
        val PASSWORD: String = UUID.randomUUID().toString()

        /** Schlüssel und selbstsigniertes Zertifikat mit dem Namen [san], je Lauf mit `keytool` der laufenden JDK erzeugt. */
        fun keystore(san: String): KeyStore {
            val dir = Files.createTempDirectory("keycloak-target-test")
            val file = dir.resolve("server.p12")
            val keytool = ProcessBuilder(
                "${System.getProperty("java.home")}/bin/keytool", "-genkeypair", "-alias", "server", "-keyalg", "EC",
                "-groupname", "secp256r1", "-sigalg", "SHA256withECDSA", "-dname", "CN=localhost",
                "-ext", "SAN=$san", "-validity", "1", "-storetype", "PKCS12", "-keystore", file.toString(),
                "-storepass", PASSWORD, "-keypass", PASSWORD,
            ).redirectErrorStream(true).start()
            check(keytool.waitFor(60, TimeUnit.SECONDS) && keytool.exitValue() == 0) { "keytool scheiterte" }
            return KeyStore.getInstance("PKCS12").apply { Files.newInputStream(file).use { load(it, PASSWORD.toCharArray()) } }
                .also { Files.delete(file); Files.delete(dir) }
        }

        /** Für `127.0.0.1`. */
        val LOCAL: KeyStore = keystore("ip:127.0.0.1")

        /** Für einen anderen Namen. */
        val OTHER: KeyStore = keystore("dns:anders.example")

        fun serverTls(keys: KeyStore): SSLContext = SSLContext.getInstance("TLS").apply {
            val managers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).apply { init(keys, PASSWORD.toCharArray()) }
            init(managers.keyManagers, null, null)
        }

        /** Vertrauensanker: allein das Zertifikat aus [keys]. */
        fun anchors(keys: KeyStore): KeyStore = KeyStore.getInstance("PKCS12").apply {
            load(null, null)
            setCertificateEntry("server", keys.getCertificate("server"))
        }
    }
}
