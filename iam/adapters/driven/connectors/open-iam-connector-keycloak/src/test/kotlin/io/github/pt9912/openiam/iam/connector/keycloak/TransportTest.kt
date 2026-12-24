package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.IOException
import java.net.Authenticator
import java.net.CookieHandler
import java.net.ProxySelector
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpHeaders
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.net.http.HttpResponse.BodyHandler
import java.net.http.HttpResponse.PushPromiseHandler
import java.nio.ByteBuffer
import java.time.Duration
import java.util.Optional
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor
import java.util.concurrent.Flow
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLEngine
import javax.net.ssl.SSLEngineResult.HandshakeStatus
import javax.net.ssl.SSLException
import javax.net.ssl.SSLParameters

/**
 * Das Ende eines Aufrufs ohne Netz, mit einem gestellten `HttpClient`: Er scheitert vor den Kopfzeilen, oder er meldet
 * sie, und das Ergebnis folgt nie oder scheitert. Dazu die Meldung der `SSLEngine`, an der [Transport] eine Gegenstelle
 * ohne TLS erkennt.
 */
class TransportTest {
    private val request = HttpRequest.newBuilder(URI("https://127.0.0.1/")).build()

    /** Ein `HttpClient`, von dem allein `sendAsync` gerufen wird. */
    private abstract class StagedClient : HttpClient() {
        override fun <T> sendAsync(request: HttpRequest, handler: BodyHandler<T>, push: PushPromiseHandler<T>?) =
            sendAsync(request, handler)

        override fun <T> send(request: HttpRequest, handler: BodyHandler<T>): HttpResponse<T> = error("nicht gerufen")
        override fun cookieHandler(): Optional<CookieHandler> = Optional.empty()
        override fun connectTimeout(): Optional<Duration> = Optional.empty()
        override fun followRedirects() = Redirect.NEVER
        override fun proxy(): Optional<ProxySelector> = Optional.empty()
        override fun sslContext(): SSLContext = SSLContext.getDefault()
        override fun sslParameters() = SSLParameters()
        override fun authenticator(): Optional<Authenticator> = Optional.empty()
        override fun version() = Version.HTTP_1_1
        override fun executor(): Optional<Executor> = Optional.empty()

        /** Kopfzeilen mit [status], der Länge [length] und `Retry-After: 40`. */
        protected fun head(status: Int, length: Int) = object : HttpResponse.ResponseInfo {
            override fun statusCode() = status
            override fun version() = Version.HTTP_1_1
            override fun headers(): HttpHeaders =
                HttpHeaders.of(mapOf("Content-Length" to listOf("$length"), "Retry-After" to listOf("40"))) { _, _ -> true }
        }
    }

    /** Meldet dem Empfänger [status] ohne Text; [failure] ist der Fehler danach, ohne ihn bleibt das Ergebnis aus. */
    private class Headed(private val status: Int, private val failure: IOException?) : StagedClient() {
        override fun <T> sendAsync(request: HttpRequest, handler: BodyHandler<T>): CompletableFuture<HttpResponse<T>> {
            handler.apply(head(status, 0))
            return failure?.let { CompletableFuture.failedFuture(it) } ?: CompletableFuture()
        }
    }

    /** Scheitert mit [failure] vor den Kopfzeilen. */
    private class Unanswered(private val failure: IOException) : StagedClient() {
        override fun <T> sendAsync(request: HttpRequest, handler: BodyHandler<T>): CompletableFuture<HttpResponse<T>> =
            CompletableFuture.failedFuture(failure)
    }

    /** Meldet 200 mit Text und bricht ihn mit [failure] ab; das Ergebnis ist der Fehler des Empfängers. */
    private class Torn(private val failure: IOException) : StagedClient() {
        override fun <T> sendAsync(request: HttpRequest, handler: BodyHandler<T>): CompletableFuture<HttpResponse<T>> {
            val receiver = handler.apply(head(200, 10))
            receiver.onSubscribe(object : Flow.Subscription {
                override fun request(n: Long) = Unit
                override fun cancel() = Unit
            })
            receiver.onError(failure)
            return receiver.body.toCompletableFuture().thenApply { error("der Text ist abgerissen") }
        }
    }

    /**
     * Schreibend mit 200 und 429 und lesend mit 403 liefert der Aufruf Status und `Retry-After`; lesend mit 200 fehlt
     * der Text, und er endet vorübergehend. [before] läuft vor jedem Aufruf, [after] danach.
     */
    private fun assertStatusCounts(
        limit: Duration = Duration.ofSeconds(30),
        failure: IOException? = null,
        before: () -> Unit = {},
        after: () -> Unit = {},
    ) {
        for ((status, write) in listOf(200 to true, 429 to true, 403 to false)) {
            before()
            val response = Transport(Headed(status, failure), limit).send(request, write)
            after()
            assertEquals(status to Duration.ofSeconds(40), response.status to response.retryAfter)
        }
        before()
        val lost = assertThrows(Failed::class.java) { Transport(Headed(200, failure), limit).send(request, false) }
        after()
        assertEquals(ConnectorFailure(ErrorClass.RETRYABLE), lost.failure)
    }

    /** @spec SPEC-135 Klasse nach dem Status, ohne Warten auf den Text */
    @Test
    fun `läuft die Zeitgrenze nach den Kopfzeilen ab, gilt der Status`() =
        assertStatusCounts(limit = Duration.ofMillis(50))

    /**
     * Die Unterbrechung bleibt dabei gesetzt.
     *
     * @spec SPEC-135 Klasse nach dem Status, ohne Warten auf den Text
     */
    @Test
    fun `bei einer Unterbrechung nach den Kopfzeilen gilt der Status`() = assertStatusCounts(
        before = { Thread.currentThread().interrupt() },
        after = { assertTrue(Thread.interrupted(), "die Unterbrechung bleibt gesetzt") },
    )

    /** @spec SPEC-135 Klasse nach dem Status, ohne Warten auf den Text */
    @Test
    fun `bricht die Verbindung nach den Kopfzeilen ab, gilt der Status`() =
        assertStatusCounts(failure = IOException("Verbindung abgerissen"))

    private fun failureOf(client: HttpClient, write: Boolean): ConnectorFailure =
        assertThrows(Failed::class.java) { Transport(client, Duration.ofSeconds(30)).send(request, write) }.failure

    /** So verpackt der `HttpClient` einen Fehler der Verbindung, der vor den Kopfzeilen eintrifft. */
    private fun packed(cause: IOException) = IOException("HTTP/1.1 header parser received no bytes", cause)

    /**
     * Den Fehler einer Gegenstelle ohne TLS meldet der `HttpClient` unverpackt oder verpackt.
     *
     * @spec SPEC-141 Nr. 3 b)
     * @spec LH-FA-25 Negative Verbindung ohne Transportabsicherung
     */
    @Test
    fun `eine Gegenstelle ohne TLS ist TRANSPORT_NOT_SECURED, auch wenn der HttpClient den Fehler verpackt`() {
        val plain = SSLException("Unrecognized SSL message, plaintext connection?")
        for (failure in listOf(plain, packed(plain))) for (write in listOf(false, true)) {
            assertEquals(permanent("TRANSPORT_NOT_SECURED"), failureOf(Unanswered(failure), write), "$failure, schreibend $write")
        }
    }

    /**
     * Ein TLS-Fehler kann eintreffen, nachdem die Anfrage gesendet ist.
     *
     * @spec SPEC-135 Verbindungsabbruch bei einem schreibenden und bei einem lesenden Aufruf
     */
    @Test
    fun `ein anderer verpackter TLS-Fehler und ein Abbruch ohne TLS-Fehler sind ein Verbindungsabbruch`() {
        val broken = SSLException("(bad_record_mac) Tag mismatch")
        for (failure in listOf(packed(broken), IOException("Verbindung abgerissen"))) {
            assertEquals(ConnectorFailure(ErrorClass.RETRYABLE), failureOf(Unanswered(failure), false), "$failure, lesend")
            assertEquals(ConnectorFailure(ErrorClass.OUTCOME_UNKNOWN), failureOf(Unanswered(failure), true), "$failure, schreibend")
        }
    }

    /** @spec SPEC-135 Klasse nach dem Status, der Text einer 2xx reißt ab */
    @Test
    fun `ein TLS-Fehler im Text einer lesenden 200 ist vorübergehend`() {
        val broken = SSLException("(bad_record_mac) Tag mismatch")
        assertEquals(ConnectorFailure(ErrorClass.RETRYABLE), failureOf(Torn(broken), false))
    }

    private val clear = "HTTP/1.1 400 Bad Request\r\n\r\n".toByteArray()

    private fun clientEngine(protocol: String): SSLEngine {
        val trust = RevocationCheck.OFF.trustManagers(anchors(LOCAL))
        val context = SSLContext.getInstance("TLS").apply { init(null, trust, null) }
        return context.createSSLEngine("127.0.0.1", 443).apply {
            useClientMode = true
            enabledProtocols = arrayOf(protocol)
        }
    }

    private fun SSLEngine.packets() = ByteBuffer.allocate(4 * session.packetBufferSize)

    /** Ein Schritt des Handshakes: rechnen, dann senden nach [outgoing] oder lesen aus [incoming]. */
    private fun SSLEngine.step(incoming: ByteBuffer, outgoing: ByteBuffer) {
        generateSequence { delegatedTask }.forEach(Runnable::run)
        if (handshakeStatus == HandshakeStatus.NEED_WRAP) {
            wrap(ByteBuffer.allocate(0), outgoing)
        } else {
            incoming.flip()
            unwrap(incoming, packets())
            incoming.compact()
        }
    }

    private fun handshake(client: SSLEngine, server: SSLEngine) {
        val toClient = client.packets()
        val toServer = server.packets()
        client.beginHandshake()
        server.beginHandshake()
        repeat(50) {
            client.step(toClient, toServer)
            server.step(toServer, toClient)
        }
    }

    /**
     * Kopplung: An dieser Meldung erkennt [Transport] die Gegenstelle ohne TLS. Sie ist keine Zusage der Plattform. Nach
     * dem Handshake, wenn eine Anfrage gesendet sein kann, meldet die Plattform denselben Klartext anders.
     */
    @Test
    fun `allein als erste Antwort meldet die Plattform Klartext als Gegenstelle ohne TLS`() {
        for (protocol in listOf("TLSv1.2", "TLSv1.3")) {
            val fresh = clientEngine(protocol)
            fresh.beginHandshake()
            fresh.wrap(ByteBuffer.allocate(0), fresh.packets())
            val first = assertThrows(SSLException::class.java) { fresh.unwrap(ByteBuffer.wrap(clear), fresh.packets()) }
            assertEquals(WITHOUT_TLS, first.message, protocol)

            val client = clientEngine(protocol)
            val server = serverTls(LOCAL).createSSLEngine().apply { useClientMode = false }
            handshake(client, server)
            assertEquals(protocol, client.session.protocol)
            assertEquals(HandshakeStatus.NOT_HANDSHAKING, client.handshakeStatus, protocol)
            val record = clear + ByteArray(client.session.packetBufferSize)
            val later = runCatching { client.unwrap(ByteBuffer.wrap(record), client.packets()) }.exceptionOrNull()
            assertTrue(later?.message != WITHOUT_TLS, "$protocol: $later")
        }
    }
}
