package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.security.adapter.driving.PseudonymizationRunWorker
import java.time.Duration
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

@Timeout(10)
internal class PseudonymizationRunWorkerTest {

    /** @spec SPEC-486 Nr. 1 b) Das Backoff ersetzt die Stunde, danach gilt wieder die Stunde. */
    @Test
    fun `nach Fehler erfolgt ein neuer Abgleich vor dem Leerlauf`() {
        val calls = mutableListOf<Long>()
        val resumed = CountDownLatch(1)
        val port = BackgroundWorkPort { _, _ ->
            calls += System.nanoTime()
            if (calls.size == 1) error("Abgleich gescheitert")
            resumed.countDown()
            WorkResult(0, false)
        }
        PseudonymizationRunWorker(port, Duration.ofHours(1)).use {
            it.start()
            resumed.await()
        }
        assertEquals(2, calls.size)
        assertTrue(calls[1] - calls[0] >= Duration.ofMillis(1600).toNanos())
    }

    /**
     * Der Faden ruft allein `PSEUDONYMIZATION_RUN` für alle Mandanten auf, setzt nach einem Ausfall fort und hält
     * dessen Fehlercode fest. Nach `close` ist er beendet.
     *
     * @spec SPEC-486 Nr. 1 a)
     */
    @Test
    fun `Worker ruft den Abgleich für alle Mandanten ab und setzt nach Ausfall fort`() {
        val calls = CopyOnWriteArrayList<Pair<BackgroundWork, WorkScope>>()
        val thread = AtomicReference<Thread>()
        val continued = CountDownLatch(3)
        val port = BackgroundWorkPort { work, scope ->
            calls += work to scope
            thread.set(Thread.currentThread())
            continued.countDown()
            if (calls.size == 1) throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
            WorkResult(0, false)
        }
        val worker = PseudonymizationRunWorker(port, Duration.ofMillis(1))
        worker.use {
            it.start()
            assertThrows<IllegalStateException> { it.start() }
            continued.await()
        }
        assertFalse(thread.get().isAlive)
        assertEquals(setOf(BackgroundWork.PSEUDONYMIZATION_RUN to WorkScope.AllTenants), calls.toSet())
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, (worker.lastFailure.get() as? BlfException)?.code)
    }

    /**
     * Ohne Rest wartet der Faden nach einem Aufruf, auch wenn dieser Arbeit bearbeitet hat; mit Rest ruft er ohne
     * Leerlauf erneut auf.
     *
     * @spec SPEC-486 Nr. 1
     */
    @Test
    fun `allein ein gemeldeter Rest überspringt den Leerlauf`() {
        for (more in listOf(false, true)) {
            val rounds = AtomicInteger()
            val thread = AtomicReference<Thread>()
            val entered = CountDownLatch(1)
            val port = BackgroundWorkPort { _, _ ->
                thread.set(Thread.currentThread())
                val round = rounds.incrementAndGet()
                entered.countDown()
                WorkResult(1, more && round == 1)
            }
            PseudonymizationRunWorker(port, Duration.ofMinutes(1)).use {
                it.start()
                entered.await()
                while (thread.get().state != Thread.State.TIMED_WAITING) {
                    if (Thread.interrupted()) throw InterruptedException("kein Leerlauf")
                    Thread.onSpinWait()
                }
                assertEquals(if (more) 2 else 1, rounds.get(), "Rest $more")
            }
        }
    }

    @Test
    fun `eine Wartezeit von 0 oder weniger weist der Bau ab`() {
        val port = BackgroundWorkPort { _, _ -> WorkResult(0, false) }
        for (idle in listOf(Duration.ZERO, Duration.ofNanos(-1))) {
            assertThrows<IllegalArgumentException> { PseudonymizationRunWorker(port, idle) }
        }
    }
}
