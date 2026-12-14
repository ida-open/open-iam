package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue

class ProcessWorkerTest {
    /**
     * @spec SPEC-454 Nr. 4
     * @spec SPEC-454 Nr. 7
     * @spec SPEC-486 Nr. 1 a)
     */
    @Test
    fun `Worker waehlt Arbeit fuer beide Adapterbindungen`() {
        for ((bound, expected) in listOf(false to BackgroundWork.PROCESS_STEP, true to BackgroundWork.PROCESS_WAKE)) {
            val began = CountDownLatch(1)
            val observed = AtomicReference<Pair<BackgroundWork, WorkScope>>()
            val port = BackgroundWorkPort { work, scope ->
                if (work != BackgroundWork.PROCESS_CLEANUP) {
                    observed.compareAndSet(null, work to scope)
                    began.countDown()
                }
                WorkResult(0, false)
            }
            ProcessWorker(port, withAdapter = bound).start().use {
                assertTrue(began.await(2, TimeUnit.SECONDS))
                assertEquals(expected to WorkScope.AllTenants, observed.get())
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
        val processed = CountDownLatch(1)
        val failure = BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        val port = BackgroundWorkPort { work, scope ->
            assertEquals(WorkScope.AllTenants, scope)
            if (work == BackgroundWork.PROCESS_CLEANUP) throw failure
            assertEquals(activity, work)
            processed.countDown()
            WorkResult(1, false)
        }
        ProcessWorker(port, Duration.ofMillis(10), withAdapter).start().use { worker ->
            assertTrue(processed.await(2, TimeUnit.SECONDS))
            assertSame(failure, worker.lastFailure.get())
        }
    }
}
