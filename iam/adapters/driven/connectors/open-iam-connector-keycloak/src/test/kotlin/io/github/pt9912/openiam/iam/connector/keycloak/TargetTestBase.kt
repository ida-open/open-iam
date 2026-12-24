package io.github.pt9912.openiam.iam.connector.keycloak

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpsConfigurator
import com.sun.net.httpserver.HttpsServer
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractClock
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
import java.io.IOException
import java.io.InputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.security.KeyStore
import java.time.Duration
import java.util.Collections
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import javax.net.ssl.SSLSocket

/**
 * Klassifikation der Antworten nach SPEC-135, Reihenfolge der Aufrufe nach SPEC-450 Nr. 6 und Transport nach SPEC-141
 * Nr. 3 und SPEC-267 Nr. 7, gegen einen lokalen HTTPS-Server, der die Admin-API nachstellt. Seine Zertifikate erzeugt
 * `keytool` der Test-JDK je Lauf; der Connector erhält allein das für `127.0.0.1` als Vertrauensanker. Jede Antwort legt
 * der Fall fest; der Server zeichnet die Aufrufe auf.
 * Die drei Aufrufe des Selbsttests (SPEC-220 Nr. 9 f)) beantwortet der Server in jedem Realm mit der Pflichtmenge für
 * den Service-Account `service-account-c`, solange der Fall sie nicht selbst beantwortet; er führt sie allein in
 * [trace], nicht in [calls].
 */
abstract class TargetTestBase {
    /** Die Aufrufe der Admin-API außer denen des Selbsttests, in Reihenfolge. */
    protected val calls: MutableList<String> = Collections.synchronizedList(mutableListOf())

    /** Jeder Aufruf der Admin-API und des Token-Endpunkts (`TOKEN`), in Reihenfolge. */
    protected val trace: MutableList<String> = Collections.synchronizedList(mutableListOf())
    protected val bodies: MutableList<String> = Collections.synchronizedList(mutableListOf())
    internal val answers = ConcurrentHashMap<String, ArrayDeque<Answer>>()

    /** Der Ort (`Location`), den die Antwort auf den Schlüssel einer Weiterleitung trägt. */
    protected val locations = ConcurrentHashMap<String, String>()

    /** Ist er gesetzt, antwortet der Token-Endpunkt mit 302 auf diesen Ort. */
    @Volatile
    protected var tokenRedirect: String? = null

    /** Die nächsten Antworten des Token-Endpunkts; danach stellt er wieder Token aus. */
    internal val tokenAnswers = ArrayDeque<Answer>()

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

    /** Das Tempo des Servers; der Connector misst seine Frist auf der Wanduhr. */
    private val clock = ContractClock.wall()
    private val held = CountDownLatch(1)
    private val probing = CountDownLatch(1)
    private val closed = CountDownLatch(1)

    /** Der Port des Clients je Aufruf der Admin-API: gleich auf derselben Verbindung. */
    protected val ports = ConcurrentHashMap<String, Int>()

    protected fun https(keys: KeyStore): HttpsServer = HttpsServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        httpsConfigurator = HttpsConfigurator(serverTls(keys))
        executor = workers
        createContext("/") { exchange -> handle(exchange) }
        start()
    }

    @AfterEach
    fun stop() {
        released.countDown()
        probing.countDown()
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
        val reply = if (path.endsWith("/openid-connect/token")) tokenReply(path) else recordedReply(key, path, request)
        val answered = reply.status
        if (answered == DROP) {
            exchange.close()
            return
        }
        val status = if (answered == HANG) {
            released.await()
            204
        } else {
            answered
        }
        if (status == 201) exchange.responseHeaders.add("Location", "http://x/admin/realms/ziel/users/u-neu")
        if (status in 300..399) reply.location?.let { exchange.responseHeaders.add("Location", it) }
        reply.retryAfter?.let { exchange.responseHeaders.add("Retry-After", it.toString()) }
        ports[key] = exchange.remoteAddress.port
        reply.headersAfter?.let(clock::sleep)
        deliver(exchange, status, reply)
        exchange.close()
    }

    /** Sendet Kopfzeilen und Text nach [Answer.flow]. */
    private fun deliver(exchange: HttpExchange, status: Int, reply: Answer) {
        val bytes = reply.body.toByteArray()
        if (reply.flow == Flow.WHOLE) {
            exchange.sendResponseHeaders(status, if (bytes.isEmpty()) -1 else bytes.size.toLong())
            exchange.responseBody.flush()
            reply.textAfter?.let(clock::sleep)
            if (bytes.isNotEmpty()) exchange.responseBody.use { it.write(bytes) }
            return
        }
        val torn = reply.flow == Flow.TORN
        exchange.sendResponseHeaders(status, if (torn) bytes.size.toLong() else ENDLESS)
        exchange.responseBody.flush()
        held.countDown()
        if (torn) {
            exchange.responseBody.write(bytes, 0, bytes.size / 2)
            exchange.responseBody.flush()
            return
        }
        if (reply.flow == Flow.HELD) probing.await()
        try {
            while (reply.flow == Flow.FLOODING) exchange.responseBody.write(ByteArray(CHUNK) { ' '.code.toByte() })
            while (true) {
                exchange.responseBody.write(' '.code)
                exchange.responseBody.flush()
                clock.sleep(DRIP)
            }
        } catch (gone: IOException) {
            closed.countDown()
        }
    }

    /** Wartet, bis der Server die Kopfzeilen einer Antwort ohne vollständigen Text gesendet hat. */
    protected fun awaitHeld() = held.await()

    /**
     * Wartet, bis der Client die Verbindung einer Antwort ohne Ende ([Flow.HELD], [Flow.DRIPPING],
     * [Flow.FLOODING]) geschlossen hat: Der Server sendet darauf Bytes, bis es scheitert.
     */
    protected fun awaitClosed() {
        probing.countDown()
        closed.await()
    }

    /**
     * Ein zweiter HTTPS-Endpunkt mit dem Zertifikat für `127.0.0.1`: Auf den Aufruf [key] sendet er wörtlich [reply]
     * und danach nichts mehr; jeden anderen Aufruf zeichnet er auf und beantwortet ihn mit Status und Text der
     * festgelegten Antwort, ohne weitere Kopfzeilen und ohne ihren Verlauf. [close] schließt auch die angenommenen
     * Verbindungen.
     */
    internal inner class VerbatimServer(private val key: String, private val reply: String) : AutoCloseable {
        private val listener = ServerSocket(0, 0, InetAddress.getByName("127.0.0.1"))
        private val accepted = ConcurrentLinkedQueue<Socket>()
        private val gone = CountDownLatch(1)
        val endpoint = Endpoint("https", "127.0.0.1", listener.localPort)

        init {
            workers.execute {
                generateSequence { runCatching(listener::accept).getOrNull() }.forEach { plain ->
                    accepted += plain
                    workers.execute { plain.use { runCatching { serve(it) } } }
                }
            }
        }

        /** Wartet, bis der Client die Verbindung geschlossen hat, über die [reply] ging. */
        fun awaitClosed() = gone.await()

        override fun close() {
            listener.close()
            accepted.forEach(Socket::close)
        }

        private fun line(input: InputStream): String =
            generateSequence { input.read().takeIf { it >= 0 && it != '\n'.code }?.toChar() }.joinToString("").trimEnd('\r')

        private fun serve(plain: Socket) {
            val tls = serverTls(LOCAL).socketFactory.createSocket(plain, null, plain.port, false) as SSLSocket
            tls.useClientMode = false
            val input = tls.inputStream.buffered()
            while (true) {
                val request = line(input).substringBeforeLast(' ')
                if (request.isEmpty()) return
                val length = generateSequence { line(input).takeIf(String::isNotEmpty) }.toList()
                    .firstOrNull { it.startsWith("Content-Length:", ignoreCase = true) }?.substringAfter(':')?.trim()
                val body = String(input.readNBytes(length?.toInt() ?: 0))
                val path = request.substringAfter(' ')
                val answer =
                    if (path.endsWith("/openid-connect/token")) tokenReply(path) else recordedReply(request, path, body)
                val text = "HTTP/1.1 ${answer.status} -\r\nContent-Length: ${answer.body.length}\r\n\r\n${answer.body}"
                tls.outputStream.write((if (request == key) reply else text).toByteArray())
                tls.outputStream.flush()
                if (request == key) {
                    runCatching { input.readAllBytes() }
                    gone.countDown()
                    return
                }
            }
        }
    }

    /** Antwort des Token-Endpunkts; mit [tokenRedirect] eine Weiterleitung dorthin. */
    private fun tokenReply(path: String): Answer {
        tokens++
        tokenPaths += path
        trace += TOKEN
        tokenAnswers.removeFirstOrNull()?.let { return it }
        return tokenRedirect?.let { Answer(302, location = it) } ?: Answer(200, """{"access_token":"t$tokens"}""")
    }

    /**
     * Zeichnet den Aufruf auf und antwortet, wie der Fall es festgelegt hat; einen Aufruf des Selbsttests ohne
     * festgelegte Antwort mit der Pflichtmenge.
     */
    private fun recordedReply(key: String, path: String, request: String): Answer {
        if (answers[key]?.firstOrNull()?.status == DROP) {
            if (trace.lastOrNull() != key) trace += key
            return Answer(DROP)
        }
        trace += key
        val selfTest = selfTestAnswer(key)
        if (selfTest == null) {
            calls += key
            bodies += request
        }
        val answer = answers[key]?.removeFirstOrNull()
            ?: selfTest?.let { Answer(it.first, it.second) }
            ?: if (key.startsWith("GET ") && path.endsWith("/groups")) Answer(200, "[]") else Answer(404)
        return answer.copy(location = locations[key])
    }

    /** Die Antwort der Pflichteinrichtung auf einen Aufruf des Selbsttests in einem beliebigen Realm, sonst `null`. */
    protected fun selfTestAnswer(key: String): Pair<Int, String>? {
        val rest = SELF_TEST_KEY.matchEntire(key)?.groupValues?.get(1) ?: return null
        return when (rest) {
            CLIENT_SEARCH -> 200 to """[{"id":"rm-1","clientId":"realm-management"}]"""
            ACCOUNT_SEARCH -> 200 to """[{"id":"sa-c","username":"service-account-c"}]"""
            ROLES -> 200 to REQUIRED
            else -> null
        }
    }

    /** Die drei Aufrufe des Selbsttests mit der Pflichteinrichtung im Realm `ziel`. */
    protected val selfTest = listOf(
        "GET /admin/realms/ziel$CLIENT_SEARCH",
        "GET /admin/realms/ziel$ACCOUNT_SEARCH",
        "GET /admin/realms/ziel$ROLES",
    )

    /**
     * Der Server hält die Verbindung offen und antwortet auf [key] erst am Ende des Tests mit Erfolg (204). Allein die
     * Zeitgrenze des Clients beendet den Aufruf.
     */
    protected fun hang(key: String) = answer(key, HANG)

    /**
     * Der Server schließt jede Verbindung auf [key], ohne zu antworten. [trace] führt den Aufruf einmal, auch wenn der
     * Client der JDK eine Anfrage mit `GET` nach dem Abbruch wiederholt; [calls] führt ihn nicht.
     */
    protected fun drop(key: String) = answer(key, DROP)

    /** Der Server antwortet auf [key] einmal mit [status] und dem Ort [location]. */
    protected fun redirect(key: String, status: Int, location: String) {
        locations[key] = location
        answer(key, status)
    }

    /** Wie [answer], mit dem Verlauf aus [reply]. */
    internal fun answer(key: String, reply: Answer) {
        answers.getOrPut(key) { ArrayDeque() }.add(reply)
    }

    /** Die nächste noch nicht festgelegte Antwort auf [key]; [retryAfter] ist ihr `Retry-After` in Sekunden. */
    protected fun answer(key: String, status: Int, body: String = "", retryAfter: Long? = null) {
        answers.getOrPut(key) { ArrayDeque() }.add(Answer(status, body, retryAfter))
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

/**
 * Eine Antwort des Testservers; [retryAfter] ist ihr `Retry-After` in Sekunden, [location] ihr Ort, den sie allein als
 * Weiterleitung trägt. [flow] sagt, wie ihr Text folgt; [headersAfter] und [textAfter] verzögern die Kopfzeilen und
 * danach den Text einer vollständigen Antwort.
 */
internal data class Answer(
    val status: Int,
    val body: String = "",
    val retryAfter: Long? = null,
    val location: String? = null,
    val flow: Flow = Flow.WHOLE,
    val headersAfter: Duration? = null,
    val textAfter: Duration? = null,
)

/** Der Text nach den Kopfzeilen. */
internal enum class Flow {
    WHOLE,

    /** Angekündigt, aber es folgt keiner. */
    HELD,

    /** Je ein Byte in kurzen Abständen, ohne Ende. */
    DRIPPING,

    /** Große Stücke ohne Pause, ohne Ende. */
    FLOODING,

    /** Die Hälfte, dann schließt der Server die Verbindung. */
    TORN,
}

/** Angekündigte Länge eines Texts, der nie vollständig wird. */
private const val ENDLESS = 1L shl 40
private const val CHUNK = 64 * 1024
private val DRIP = Duration.ofMillis(20)

private const val HANG = -1
private const val DROP = -2

/** Eintrag des Token-Endpunkts in [TargetTestBase.trace]. */
internal const val TOKEN = "TOKEN"
internal const val CLIENT_SEARCH = "/clients?clientId=realm-management&first=0&max=100"
internal const val ACCOUNT_SEARCH = "/users?username=service-account-c&exact=true&first=0&max=100"
internal const val ROLES = "/users/sa-c/role-mappings/clients/rm-1/composite"

/** Die Pflichtmenge als Antwort auf die Rollenabfrage des Selbsttests. */
internal const val REQUIRED =
    """[{"id":"r1","name":"query-clients"},{"id":"r2","name":"query-groups"},""" +
        """{"id":"r3","name":"query-users"},{"id":"r4","name":"view-users"}]"""
private val SELF_TEST_KEY = Regex("GET /admin/realms/[^/?]+(/.*)")

/** `STOP` ab dem Ruf nach [stopAt] Rufen von `beforeWrite`; [asked] läuft bei jedem Ruf. */
internal class Session(private val stopAt: Int = Int.MAX_VALUE, private val asked: () -> Unit = {}) : ApplySession {
    var writes = 0
    val delivered = mutableListOf<String>()
    val creations = mutableListOf<CreationProof>()
    val order = mutableListOf<String>()

    override fun beforeWrite(): WriteDecision {
        order += "beforeWrite"
        asked()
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
