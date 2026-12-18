package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue

class ProcessWorkerTest {
    /**
     * Der Faden endet durch seine Unterbrechung an der Leerlaufkante. Die Liste enthält alle regulären Aufrufe
     * des Durchlaufs bis zum Fadenende.
     *
     * @spec SPEC-454 Nr. 4
     * @spec SPEC-454 Nr. 7
     * @spec SPEC-486 Nr. 1 a)
     */
    @Test
    fun `Worker waehlt Arbeit fuer beide Adapterbindungen`() {
        for ((bound, expected) in listOf(false to BackgroundWork.PROCESS_STEP, true to BackgroundWork.PROCESS_WAKE)) {
            val running = CompletableFuture<Thread>()
            val calls = mutableListOf<Pair<BackgroundWork, WorkScope>>()
            val port = BackgroundWorkPort { work, scope ->
                if (work != BackgroundWork.PROCESS_CLEANUP) {
                    calls += work to scope
                    val workerThread = Thread.currentThread()
                    if (running.complete(workerThread)) workerThread.interrupt()
                }
                WorkResult(0, false)
            }
            ProcessWorker(port, withAdapter = bound).start().use {
                val workerThread = running.get()
                workerThread.join()
                assertFalse(workerThread.isAlive)
                assertEquals(listOf(expected to WorkScope.AllTenants), calls)
            }
        }
    }

    /**
     * Scheitert jedes Entfernen, läuft `PROCESS_STEP` ohne Adapter in jedem Durchlauf weiter, und der Worker ruft
     * das Entfernen nach dem Abstand erneut.
     *
     * @spec SPEC-454 Nr. 7
     * @spec SPEC-462 Nr. 6 e)
     */
    @Test
    fun `Bereinigungsfehler hält den lokalen Prozessschritt nicht auf`() {
        keepsWorkingAfterFailure(BackgroundWork.PROCESS_CLEANUP, BackgroundWork.PROCESS_STEP, withAdapter = false)
    }

    /**
     * Scheitert jedes Entfernen, läuft `PROCESS_WAKE` mit Adapter in jedem Durchlauf weiter, und der Worker ruft das
     * Entfernen nach dem Abstand erneut.
     *
     * @spec SPEC-454 Nr. 4
     * @spec SPEC-462 Nr. 6 e)
     */
    @Test
    fun `Bereinigungsfehler hält den Adapteraufruf nicht auf`() {
        keepsWorkingAfterFailure(BackgroundWork.PROCESS_CLEANUP, BackgroundWork.PROCESS_WAKE, withAdapter = true)
    }

    /**
     * Scheitert jeder Aufruf von `PROCESS_STEP` ohne Adapter bzw. `PROCESS_WAKE` mit Adapter, ruft der Worker diese
     * Arbeit im nächsten Durchlauf erneut und das Entfernen nach dem Abstand erneut.
     *
     * @spec SPEC-454 Nr. 4
     * @spec SPEC-454 Nr. 7
     * @spec SPEC-462 Nr. 6 e)
     */
    @Test
    fun `ein Fehler der Prozessarbeit hält das Entfernen nicht auf`() {
        for ((activity, withAdapter) in listOf(BackgroundWork.PROCESS_STEP to false, BackgroundWork.PROCESS_WAKE to true)) {
            keepsWorkingAfterFailure(activity, activity, withAdapter)
        }
    }

    /**
     * Jeder Aufruf von [failing] scheitert; der Worker mit Abstand des Entfernens von einer Sekunde ruft [activity]
     * und `PROCESS_CLEANUP` je mindestens zweimal, alle über alle Mandanten, und hält den Fehler in `lastFailure`.
     */
    private fun keepsWorkingAfterFailure(failing: BackgroundWork, activity: BackgroundWork, withAdapter: Boolean) {
        val failure = BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        val cleanups = CountDownLatch(2)
        val activities = CountDownLatch(2)
        val calls = ConcurrentLinkedQueue<Pair<BackgroundWork, WorkScope>>()
        val port = BackgroundWorkPort { work, scope ->
            calls += work to scope
            if (work == BackgroundWork.PROCESS_CLEANUP) cleanups.countDown() else activities.countDown()
            if (work == failing) throw failure
            WorkResult(1, false)
        }
        ProcessWorker(port, Duration.ofMillis(10), withAdapter, Duration.ofSeconds(1)).start().use { worker ->
            assertTrue(cleanups.await(WAIT_SECONDS, TimeUnit.SECONDS), "Entfernen nach dem Abstand erneut")
            assertTrue(activities.await(WAIT_SECONDS, TimeUnit.SECONDS), "$activity im nächsten Durchlauf erneut")
            assertSame(failure, worker.lastFailure.get())
        }
        val expected = setOf(BackgroundWork.PROCESS_CLEANUP to WorkScope.AllTenants, activity to WorkScope.AllTenants)
        assertEquals(expected, calls.toSet())
    }

    private companion object {
        const val WAIT_SECONDS = 10L
    }
}
