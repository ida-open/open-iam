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
import java.time.Duration
import java.util.Optional
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLParameters

/**
 * Das Ende eines Aufrufs zwischen den vollständigen Kopfzeilen und dem Abschluss durch die Plattform, ohne Netz: Der
 * gestellte `HttpClient` meldet die Kopfzeilen mit der Länge 0 und `Retry-After: 40`, das Ergebnis folgt nie oder
 * scheitert.
 */
class TransportTest {
    private val request = HttpRequest.newBuilder(URI("https://127.0.0.1/")).build()

    /** Meldet dem Empfänger [status]; [failure] ist der Fehler danach, ohne ihn bleibt das Ergebnis aus. */
    private class Headed(private val status: Int, private val failure: IOException?) : HttpClient() {
        override fun <T> sendAsync(request: HttpRequest, handler: BodyHandler<T>): CompletableFuture<HttpResponse<T>> {
            handler.apply(object : HttpResponse.ResponseInfo {
                override fun statusCode() = status
                override fun version() = Version.HTTP_1_1
                override fun headers(): HttpHeaders =
                    HttpHeaders.of(mapOf("Content-Length" to listOf("0"), "Retry-After" to listOf("40"))) { _, _ -> true }
            })
            return failure?.let { CompletableFuture.failedFuture(it) } ?: CompletableFuture()
        }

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
}
