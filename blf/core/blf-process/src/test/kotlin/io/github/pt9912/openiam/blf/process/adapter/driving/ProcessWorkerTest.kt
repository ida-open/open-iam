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
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue

/** Ein Fall, dessen Worker die erwarteten Aufrufe nicht erreicht, endet an der Grenze von zehn Sekunden. */
@Timeout(10)
class ProcessWorkerTest {
    /**
     * Der Faden der Prozessarbeit endet durch seine Unterbrechung an der Leerlaufkante. Im ersten Durchlauf ruft der
     * Worker jede Arbeit einmal, alle über alle Mandanten; der nächste begänne nach einer Stunde.
     *
     * @spec SPEC-454 Nr. 4
     * @spec SPEC-454 Nr. 7
     * @spec SPEC-486 Nr. 1 a)
     */
    @Test
    fun `Worker waehlt Arbeit fuer beide Adapterbindungen`() {
        for ((bound, expected) in listOf(false to BackgroundWork.PROCESS_STEP, true to BackgroundWork.PROCESS_WAKE)) {
            val running = CompletableFuture<Thread>()
            val calls = ConcurrentLinkedQueue<Pair<BackgroundWork, WorkScope>>()
            val begun = CountDownLatch(2)
            val port = BackgroundWorkPort { work, scope ->
                if (work != BackgroundWork.PROCESS_CLEANUP) {
                    calls += work to scope
                    begun.countDown()
                    val workerThread = Thread.currentThread()
                    if (work == expected && running.complete(workerThread)) workerThread.interrupt()
                }
                WorkResult(0, false)
            }
            ProcessWorker(port, Duration.ofHours(1), withAdapter = bound).start().use {
                begun.await()
                val workerThread = running.get()
                workerThread.join()
                assertFalse(workerThread.isAlive)
                assertEquals(2, calls.size)
                assertEquals(setOf(BackgroundWork.PROCESS_ABORT, expected), calls.map { it.first }.toSet())
                assertEquals(setOf(WorkScope.AllTenants), calls.map { it.second }.toSet())
            }
        }
    }

    /**
     * Scheitert jedes Entfernen, läuft `PROCESS_STEP` ohne Adapter in jedem Durchlauf weiter, und der Worker ruft
     * das Entfernen erneut, in den ersten [WINDOW] Durchläufen in weniger als der Hälfte.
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
     * Entfernen erneut, in den ersten [WINDOW] Durchläufen in weniger als der Hälfte.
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
     * Arbeit im nächsten Durchlauf erneut und das Entfernen erneut, in den ersten [WINDOW] Durchläufen in weniger als
     * der Hälfte.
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
     * M15: Der erste Aufruf je Arbeit scheitert; ihr Abstand ist eine Stunde, das Backoff eine Millisekunde. Der zweite
     * Aufruf meldet einen Rest, der dritte keinen.
     *
     * @spec SPEC-486 Nr. 1 b) Backoff statt Abstand nach einem gescheiterten Aufruf
     */
    @Test
    fun `nach einem gescheiterten Aufruf wartet der Worker nicht seinen Abstand`() {
        val works = listOf(BackgroundWork.PROCESS_CLEANUP, BackgroundWork.PROCESS_ABORT, BackgroundWork.PROCESS_STEP)
        val calls = works.associateWith { CountDownLatch(3) }
        val port = BackgroundWorkPort { work, _ ->
            val latch = calls.getValue(work)
            val before = latch.count
            latch.countDown()
            if (before == 3L) throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
            WorkResult(1, before == 2L)
        }
        val hour = Duration.ofHours(1)
        val worker = ProcessWorker(port, hour, withAdapter = false, hour, threads = 2, SystemWorkerTime) {
            Duration.ofMillis(it)
        }
        worker.start().use {
            calls.values.forEach { it.await() }
        }
    }

    /**
     * Jeder Aufruf von [failing] scheitert; der Worker mit Abstand des Entfernens von einer Sekunde ruft [activity]
     * mindestens [WINDOW]-mal und `PROCESS_CLEANUP` mindestens zweimal, alle über alle Mandanten, und hält den Fehler
     * in `lastFailure`.
     * In den ersten [WINDOW] Durchläufen meldet die nicht scheiternde Prozessarbeit weitere Arbeit, der Worker wartet
     * dort also nicht; bis zum letzten von ihnen ruft er das Entfernen in weniger als der Hälfte der Durchläufe.
     * [activity] läuft erst weiter, wenn das erste Entfernen den Port erreicht hat: Ohne Adapter nimmt ein zweiter Faden
     * sie, während der erste das Entfernen schon genommen, aber noch nicht gerufen hat.
     * Grenze: Dauern diese Durchläufe zusammen mehr als `WINDOW / 2 - 1` Abstände, wird der Fall rot, ohne dass der
     * Worker den Abstand verfehlt.
     */
    private fun keepsWorkingAfterFailure(failing: BackgroundWork, activity: BackgroundWork, withAdapter: Boolean) {
        val failure = BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        val firstCleanup = CountDownLatch(1)
        val cleanups = CountDownLatch(2)
        val activities = CountDownLatch(WINDOW)
        val calls = ConcurrentLinkedQueue<Pair<BackgroundWork, WorkScope>>()
        var cleanupCalls = 0
        var activityCalls = 0
        var cleanupsInWindow = -1
        val port = BackgroundWorkPort { work, scope ->
            calls += work to scope
            if (work == activity) firstCleanup.await()
            synchronized(cleanups) {
                if (work == BackgroundWork.PROCESS_CLEANUP) {
                    cleanupCalls++
                    firstCleanup.countDown()
                    cleanups.countDown()
                } else if (work == activity) {
                    if (++activityCalls == WINDOW) cleanupsInWindow = cleanupCalls
                    activities.countDown()
                }
                if (work == failing) throw failure
                WorkResult(1, work == activity && activityCalls < WINDOW)
            }
        }
        ProcessWorker(port, Duration.ofMillis(10), withAdapter, Duration.ofSeconds(1)).start().use { worker ->
            cleanups.await()
            activities.await()
            assertSame(failure, worker.lastFailure.get())
        }
        assertTrue(cleanupsInWindow < WINDOW / 2, "Entfernen in $WINDOW Durchläufen: $cleanupsInWindow")
        val expected = setOf(BackgroundWork.PROCESS_CLEANUP to WorkScope.AllTenants,
            BackgroundWork.PROCESS_ABORT to WorkScope.AllTenants, activity to WorkScope.AllTenants)
        assertEquals(expected, calls.toSet())
    }

    private companion object {
        /** Zahl der ersten Durchläufe, in denen der Fall die Aufrufe des Entfernens zählt. */
        const val WINDOW = 20
    }
}
