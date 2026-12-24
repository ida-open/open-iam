package io.github.pt9912.openiam.iam.connector.keycloak

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.IOException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Flow

/**
 * Das Ende einer Antwort ohne angekündigten Text, unmittelbar am Empfänger [UnneededText]: Die Aufrufe der Plattform
 * stellt der Fall selbst. Die Spezifikation sagt dieses Ende nicht zu; es ist eine Eigenschaft des Connectors.
 */
class UnneededTextTest {
    private val receiver = UnneededText(announced = false)
    private val result: CompletableFuture<ByteArray> = receiver.body.toCompletableFuture()

    private object Source : Flow.Subscription {
        override fun request(count: Long) = Unit
        override fun cancel() = Unit
    }

    private fun assertEndsEmpty(end: () -> Unit) {
        receiver.onSubscribe(Source)
        assertFalse(result.isDone, "fertig vor dem Ende")
        end()
        assertTrue(result.isDone, "nicht fertig nach dem Ende")
        assertArrayEquals(ByteArray(0), result.join())
    }

    /** Das Ergebnis ist mit dem Abschluss der Plattform da, nicht mit den Kopfzeilen, und leer. */
    @Test
    fun `eine Antwort ohne Text endet erst mit dem Abschluss`() = assertEndsEmpty { receiver.onComplete() }

    /** Ein Fehler nach den Kopfzeilen beendet die Antwort ebenso leer, ohne Ausnahme. */
    @Test
    fun `ein Fehler beendet eine Antwort ohne Text ohne Ausnahme`() =
        assertEndsEmpty { receiver.onError(IOException("Verbindung abgerissen")) }
}
