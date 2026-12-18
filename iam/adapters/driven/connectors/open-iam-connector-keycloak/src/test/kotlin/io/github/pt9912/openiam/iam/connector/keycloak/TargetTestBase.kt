package io.github.pt9912.openiam.iam.connector.keycloak

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpsConfigurator
import com.sun.net.httpserver.HttpsServer
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.Correlation
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.WriteDecision
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import java.net.InetSocketAddress
import java.security.KeyStore
import java.util.Collections
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

/**
 * Klassifikation der Antworten nach SPEC-135, Reihenfolge der Aufrufe nach SPEC-450 Nr. 6 und Transport nach SPEC-141
 * Nr. 3 und SPEC-267 Nr. 7, gegen einen lokalen HTTPS-Server, der die Admin-API nachstellt. Seine Zertifikate erzeugt
 * `keytool` der Test-JDK je Lauf; der Connector erhält allein das für `127.0.0.1` als Vertrauensanker. Jede Antwort legt
 * der Fall fest; der Server zeichnet die Aufrufe auf.
 */
abstract class TargetTestBase {
    protected val calls: MutableList<String> = Collections.synchronizedList(mutableListOf())
    protected val bodies: MutableList<String> = Collections.synchronizedList(mutableListOf())
    protected val answers = ConcurrentHashMap<String, ArrayDeque<Pair<Int, String>>>()
    /** Der Ort (`Location`), den die Antwort auf den Schlüssel einer Weiterleitung trägt. */
    protected val locations = ConcurrentHashMap<String, String>()

    /** Ist er gesetzt, antwortet der Token-Endpunkt mit 302 auf diesen Ort. */
    @Volatile
    protected var tokenRedirect: String? = null

    @Volatile
    protected var tokens = 0

    /** Die Pfade der Aufrufe des Token-Endpunkts, kodiert, wie sie den Server erreichen. */
    protected val tokenPaths: MutableList<String> = Collections.synchronizedList(mutableListOf())
    protected var plainCalls = 0
    /** Threads der Testserver; ein Handler, der wartet, hält die übrigen nicht auf. */
    protected val workers = Executors.newCachedThreadPool()
    protected val server = https(LOCAL)

    /** Gibt die Antworten frei, die [hang] hält; das Ende des Tests gibt sie frei. */
    private val released = CountDownLatch(1)

    protected fun https(keys: KeyStore): HttpsServer = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        httpsConfigurator = HttpsConfigurator(serverTls(keys))
        executor = workers
        createContext("/") { exchange -> handle(exchange) }
        start()
    }

    @AfterEach
    fun stop() {
        released.countDown()
        server.stop(0)
        workers.shutdownNow()
    }

    /**
     * Liest die Anfrage ganz, bevor er antwortet.
     * Grenze: Der HTTPS-Server der JDK übersieht eine Anfrage, deren TLS-Satz er beim Lesen des Rests der vorigen schon
     * vom Socket geholt hat (`SSLStreams`, `isDataBuffered`); sie bliebe bis zur Zeitgrenze des Clients liegen. Antwortet
     * ein Handler vor dem Lesen, sendet der Client den Rest erst danach, unmittelbar vor der nächsten Anfrage.
     */
    protected fun handle(exchange: HttpExchange) {
        val path = exchange.requestURI.rawPath + (exchange.requestURI.rawQuery?.let { "?$it" } ?: "")
        val key = "${exchange.requestMethod} $path"
        val request = exchange.requestBody.use { String(it.readAllBytes()) }
        val (answered, body, location) = if (path.endsWith("/openid-connect/token")) tokenReply(path) else recordedReply(key, path, request)
        val status = if (answered == HANG) {
            released.await()
            204
        } else {
            answered
        }
        if (status == 201) exchange.responseHeaders.add("Location", "http://x/admin/realms/ziel/users/u-neu")
        if (status in 300..399) location?.let { exchange.responseHeaders.add("Location", it) }
        val bytes = body.toByteArray()
        exchange.sendResponseHeaders(status, if (bytes.isEmpty()) -1 else bytes.size.toLong())
        if (bytes.isNotEmpty()) exchange.responseBody.use { it.write(bytes) }
        exchange.close()
    }

    /** Antwort, Rumpf und Ort einer Weiterleitung des Token-Endpunkts. */
    private fun tokenReply(path: String): Triple<Int, String, String?> {
        tokens++
        tokenPaths += path
        val location = tokenRedirect
        return if (location != null) Triple(302, "", location) else Triple(200, """{"access_token":"t$tokens"}""", null)
    }

    /** Zeichnet den Aufruf auf und antwortet, wie der Fall es festgelegt hat. */
    private fun recordedReply(key: String, path: String, request: String): Triple<Int, String, String?> {
        calls += key
        bodies += request
        val (status, body) = answers[key]?.removeFirstOrNull() ?: if (key.startsWith("GET ") && path.endsWith("/groups")) 200 to "[]" else 404 to ""
        return Triple(status, body, locations[key])
    }

    /**
     * Der Server hält die Verbindung offen und antwortet auf [key] erst am Ende des Tests mit Erfolg (204). Allein die
     * Zeitgrenze des Clients beendet den Aufruf.
     */
    protected fun hang(key: String) = answer(key, HANG)

    /** Der Server antwortet auf [key] einmal mit [status] und dem Ort [location]. */
    protected fun redirect(key: String, status: Int, location: String) {
        locations[key] = location
        answer(key, status)
    }

    protected fun answer(key: String, status: Int, body: String = "") {
        answers.getOrPut(key) { ArrayDeque() }.add(status to body)
    }

    protected val connector = KeycloakTarget({ _ -> SecretValue.ClientCredentials("c", "s") }, anchors(LOCAL))
    protected val ref = TargetRef(
        TenantId("t-1"),
        "kc",
        1,
        TargetMapping(
            scope = mapOf("realm" to listOf("ziel")),
            objects = listOf(
                ObjectMapping("identity", "user", AccountRule(AccountRule.Mode.ENTITLED), Correlation("username", "email"), ownershipMarker = "openiam_owner"),
            ),
            entitlements = emptyList(),
            positiveList = listOf(TargetGrant("REALM_ROLE", "viewer"), TargetGrant("REALM_ROLE", "editor")),
        ),
        TargetAccess("b", listOf(Endpoint("https", "127.0.0.1", server.address.port)), listOf(SecretRef("s", "kc"))),
    )
    protected val users = "GET /admin/realms/ziel/users?username=ada%40example.org&exact=true&first=0&max=100"

    protected fun obj(externalId: String? = null, roles: List<String> = listOf("viewer")) = TargetObject(
        UUID.randomUUID(),
        "user",
        TypedValue.Text("ada@example.org"),
        externalId = externalId,
        state = TargetObjectState.ACTIVE,
        assignments = roles.map { TargetGrant("REALM_ROLE", it) },
    )


    protected fun command(obj: TargetObject) = ProvisioningCommand("cmd", "corr", ref, obj)
}

private const val HANG = -1

internal class Session(private val stopAt: Int = Int.MAX_VALUE) : ApplySession {
    var writes = 0
    val delivered = mutableListOf<String>()
    val creations = mutableListOf<CreationProof>()
    val order = mutableListOf<String>()

    override fun beforeWrite(): WriteDecision {
        order += "beforeWrite"
        return if (++writes > stopAt) WriteDecision.STOP else WriteDecision.PROCEED
    }

    override fun recordDelivered(externalId: String) {
        delivered += externalId
    }

    override fun recordCreation(proof: CreationProof) {
        order += "recordCreation"
        creations += proof
    }
}
