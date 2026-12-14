package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import java.time.Duration
import java.util.concurrent.CompletableFuture
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame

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
    @Timeout(10)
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
     * Dass der Fehler einer Bereinigung die übrige Arbeit nicht aufhält, gilt so im Code; die Spezifikation
     * nennt den Worker und seine Arbeiten, nicht den Ausfall einer davon.
     *
     * @spec SPEC-454 Nr. 7
     * @spec SPEC-462 Nr. 6 e)
     */
    @Test
    fun `Bereinigungsfehler hält den lokalen Prozessschritt nicht auf`() {
        runsRegularWorkAfterCleanupFailure(BackgroundWork.PROCESS_STEP, withAdapter = false)
    }

    /**
     * Dass der Fehler einer Bereinigung die übrige Arbeit nicht aufhält, gilt so im Code; die Spezifikation
     * nennt den Worker und seine Arbeiten, nicht den Ausfall einer davon.
     *
     * @spec SPEC-454 Nr. 4
     * @spec SPEC-462 Nr. 6 e)
     */
    @Test
    fun `Bereinigungsfehler hält den Adapteraufruf nicht auf`() {
        runsRegularWorkAfterCleanupFailure(BackgroundWork.PROCESS_WAKE, withAdapter = true)
    }

    private fun runsRegularWorkAfterCleanupFailure(activity: BackgroundWork, withAdapter: Boolean) {
        val processed = CompletableFuture<Pair<BackgroundWork, WorkScope>>()
        val failure = BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        val port = BackgroundWorkPort { work, scope ->
            if (work == BackgroundWork.PROCESS_CLEANUP) throw failure
            processed.complete(work to scope)
            WorkResult(1, false)
        }
        ProcessWorker(port, Duration.ofMillis(10), withAdapter).start().use { worker ->
            assertEquals(activity to WorkScope.AllTenants, processed.get())
            assertSame(failure, worker.lastFailure.get())
        }
    }
}
