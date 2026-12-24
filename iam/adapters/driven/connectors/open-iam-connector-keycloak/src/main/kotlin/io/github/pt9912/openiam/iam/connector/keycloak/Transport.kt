package io.github.pt9912.openiam.iam.connector.keycloak

import io.github.pt9912.openiam.iam.api.ConnectorFailure
import io.github.pt9912.openiam.iam.api.ConnectorFailure.ErrorClass
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.http.HttpClient
import java.net.http.HttpHeaders
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.net.http.HttpResponse.BodySubscriber
import java.nio.ByteBuffer
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import java.util.concurrent.CompletionStage
import java.util.concurrent.ExecutionException
import java.util.concurrent.Flow
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicReference
import javax.net.ssl.SSLException
import kotlin.concurrent.thread

/**
 * Antwort des Ziels. [body] ist der Text einer 2xx auf einen lesenden Aufruf mit höchstens [MAX_BODY] Bytes; [oversize]
 * ist eine längere. Sonst ist er leer.
 */
internal class Response(
    val status: Int,
    val body: String,
    val location: String?,
    val retryAfter: Duration?,
    val oversize: Boolean,
)

/** Die längste Antwort in Bytes, die der Connector liest. */
private const val MAX_BODY = 4 * 1024 * 1024
private val SUCCESS = 200..299

/**
 * Meldung der Plattform, wenn die Gegenstelle statt eines ersten TLS-Satzes etwas anderes schickt. Bis dahin ist keine
 * Anfrage gesendet; nach einem gültigen Satz fällt sie nicht mehr.
 */
internal const val WITHOUT_TLS = "Unrecognized SSL message, plaintext connection?"

/**
 * Ein HTTP-Aufruf mit der Frist [limit] vom Aufruf von [send] bis zum letzten Byte, das er braucht; Namensauflösung,
 * Verbindungsaufbau und TLS-Handshake zählen mit (SPEC-163). Die Frist hält er selbst; [http] trägt allein die Grenze
 * des Verbindungsaufbaus. Mit vollständigen Kopfzeilen steht das Ergebnis fest, außer bei einer 2xx auf einen lesenden
 * Aufruf: Allein sie braucht ihren Text (SPEC-135).
 */
internal class Transport(private val http: HttpClient, private val limit: Duration) {
    /**
     * Steht das Ergebnis mit den Kopfzeilen fest, liefert er es auch nach Ablauf, Verbindungsabbruch und Unterbrechung.
     * Ohne vollständige Kopfzeilen (Ablauf, Verbindungsabbruch, Unterbrechung) ist der Ausgang eines schreibenden
     * Aufrufs unbekannt, sonst vorübergehend; ebenso vorübergehend ist ein Text, der ausbleibt oder abreißt. Ablauf und
     * Unterbrechung brechen den Aufruf ab und schließen seine Verbindung; die Unterbrechung bleibt gesetzt.
     * Kommt die gesicherte Verbindung nicht zustande, ist es `TRANSPORT_NOT_SECURED`; reißt sie nach dem Senden, gilt
     * der Abbruch wie oben. Grenze: Der `HttpClient` verpackt einen TLS-Fehler gelegentlich. Dann ist es nur bei einer
     * Gegenstelle ohne TLS `TRANSPORT_NOT_SECURED`, sonst ein Abbruch.
     */
    fun send(request: HttpRequest, write: Boolean): Response {
        val settled = AtomicReference<HttpResponse.ResponseInfo>()
        val call = http.sendAsync(request) { head ->
            if (!write && head.statusCode() in SUCCESS) {
                NeededText()
            } else {
                settled.set(head)
                UnneededText(announcesText(head))
            }
        }
        val lost = try {
            val response = call.get(TimeUnit.NANOSECONDS.convert(limit), TimeUnit.NANOSECONDS)
            return response(response.statusCode(), response.headers(), response.body())
        } catch (failure: TimeoutException) {
            abort(call)
            broken(write)
        } catch (failure: InterruptedException) {
            abort(call)
            Thread.currentThread().interrupt()
            broken(write)
        } catch (failure: ExecutionException) {
            classified(failure, write)
        }
        val head = settled.get()
        if (head == null || lost !is Failed) throw lost
        return response(head.statusCode(), head.headers(), ByteArray(0))
    }

    private fun response(status: Int, headers: HttpHeaders, bytes: ByteArray): Response {
        val oversize = bytes.size > MAX_BODY
        return Response(
            status,
            if (oversize) "" else String(bytes, Charsets.UTF_8),
            headers.firstValue("Location").orElse(null),
            headers.firstValue("Retry-After").orElse(null)
                ?.toLongOrNull()?.takeIf { it >= 0 }?.let(Duration::ofSeconds),
            oversize,
        )
    }

    /**
     * Bricht den Aufruf ab und schließt seine Verbindung, in einem eigenen Thread: Das Schließen wartet auf eine
     * laufende Prüfung im TLS-Handshake, auch auf die Abfrage eines Statusdienstes, und der Aufrufer wartet nicht mit.
     */
    private fun abort(call: Future<*>) {
        thread(isDaemon = true, name = "keycloak-abort") { call.cancel(true) }
    }

    /** 204 behandelt die Plattform selbst und lässt die Verbindung offen. */
    private fun announcesText(head: HttpResponse.ResponseInfo): Boolean =
        head.headers().firstValue("Content-Length").orElse(null) != "0"

    private fun broken(write: Boolean) =
        Failed(ConnectorFailure(if (write) ErrorClass.OUTCOME_UNKNOWN else ErrorClass.RETRYABLE))

    private fun classified(failure: Throwable, write: Boolean): Throwable = when (failure) {
        is ExecutionException, is CompletionException -> failure.cause?.let { classified(it, write) } ?: failure
        is SSLException -> Failed(permanent("TRANSPORT_NOT_SECURED"))
        is IOException -> if (withoutTls(failure)) Failed(permanent("TRANSPORT_NOT_SECURED")) else broken(write)
        else -> failure
    }

    /**
     * Die Gegenstelle antwortet ohne TLS, und der `HttpClient` hat den Fehler verpackt.
     * Abgrenzung: Es zählt allein die Meldung [WITHOUT_TLS] an der direkten Ursache. Andere `SSLException` verpackt er
     * ebenso, auch nach dem Senden der Anfrage; sie bleiben ein Abbruch der Verbindung.
     */
    private fun withoutTls(failure: IOException): Boolean =
        failure.cause.let { it is SSLException && it.message == WITHOUT_TLS }
}

/** Sammelt den Text, bis er vollständig ist oder [MAX_BODY] überschreitet; danach nimmt er nichts mehr an. */
private class NeededText : BodySubscriber<ByteArray> {
    private val text = CompletableFuture<ByteArray>()
    private val bytes = ByteArrayOutputStream()
    private lateinit var source: Flow.Subscription

    override fun getBody(): CompletionStage<ByteArray> = text

    override fun onSubscribe(subscription: Flow.Subscription) {
        source = subscription
        subscription.request(Long.MAX_VALUE)
    }

    override fun onNext(items: List<ByteBuffer>) {
        if (text.isDone) return
        for (item in items) bytes.write(ByteArray(item.remaining()).also(item::get))
        if (bytes.size() > MAX_BODY) {
            text.complete(bytes.toByteArray())
            source.cancel()
        }
    }

    /** Die Kopfzeilen liegen vor: Auch ein Fehler der TLS-Schicht ist hier ein Abbruch der Verbindung. */
    override fun onError(failure: Throwable) {
        text.completeExceptionally(IOException(failure))
    }

    override fun onComplete() {
        text.complete(bytes.toByteArray())
    }
}

/**
 * Der Text einer Antwort, den der Aufruf nicht braucht; das Ergebnis ist leer. Einen angekündigten ([announced]) bricht
 * er mit den Kopfzeilen ab, das schließt die Verbindung. Ohne einen endet er mit dem Abschluss durch die Plattform oder
 * mit einem Fehler, der den Status nicht ändert.
 * Kopplung: Die Plattform legt die Verbindung vor dem Abschluss für den nächsten Aufruf zurück. Das ist ihr Verhalten,
 * keine dokumentierte Zusage.
 */
internal class UnneededText(private val announced: Boolean) : BodySubscriber<ByteArray> {
    private val end = CompletableFuture<ByteArray>()

    init {
        if (announced) finish()
    }

    private fun finish() {
        end.complete(ByteArray(0))
    }

    override fun getBody(): CompletionStage<ByteArray> = end

    override fun onSubscribe(subscription: Flow.Subscription) {
        if (announced) subscription.cancel() else subscription.request(Long.MAX_VALUE)
    }

    override fun onNext(items: List<ByteBuffer>) = Unit

    override fun onError(failure: Throwable) = finish()

    override fun onComplete() = finish()
}
