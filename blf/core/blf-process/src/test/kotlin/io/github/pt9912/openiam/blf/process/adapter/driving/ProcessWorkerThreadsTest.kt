package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.ProcessDefinition
import io.github.pt9912.openiam.blf.model.Step
import io.github.pt9912.openiam.blf.model.Trigger
import io.github.pt9912.openiam.blf.model.WorkFailure
import io.github.pt9912.openiam.blf.model.WorkerErrors
import io.github.pt9912.openiam.blf.process.settleBranches
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

/** Zwei Fäden des Workers auf der gestellten [ManualWorkerTime]; ein hängender Fall endet nach zehn Sekunden. */
@Timeout(10)
class ProcessWorkerThreadsTest {
    private val time = ManualWorkerTime()
    private val origin = time.nanoTime()

    /** @spec SPEC-486 Nr. 5 c) BRANCH entscheidet ohne eigenen Versuch im Übergang des vorherigen Schritts. */
    @Test
    fun `die Verzweigung erbt die Zählung des vorherigen Schritts nicht`() {
        val branch = Step.Branch("wahl", "regel", "END", "END")
        val definition = ProcessDefinition("test", Trigger("ObjectChanged.v2", "identity", "CREATED"),
            listOf(Step.EvaluateRule("regel", "wahl", "r"), branch), 2, null)
        val results = object : Map<String, Boolean> by emptyMap() {
            override fun get(key: String): Boolean = throw LinkageError()
        }
        val errors = WorkerErrors()
        val work = BackgroundWork.PROCESS_STEP.name
        errors.run(work, { error("VM-Fehler") }) {
            WorkFailure.counted {
                settleBranches(definition, branch.stepId, results)
                WorkResult(1, false)
            }
        }
        assertFalse(errors.allowed(work))
    }

    /** @spec SPEC-486 Nr. 5 b) Die andere laufende Arbeit hält den zweiten Faden belegt. */
    @Test
    fun `der Ersatz übernimmt den Schritt erst nach dem Abstand und nach dem Ende des Vorgängers`() {
        val held = CountDownLatch(1)
        val release = CountDownLatch(1)
        val old = CompletableFuture<Thread>()
        val next = CompletableFuture<Thread>()
        val worker = worker { work, _ ->
            when (work) {
                BackgroundWork.PROCESS_ABORT -> {
                    held.countDown()
                    release.await()
                }
                BackgroundWork.PROCESS_STEP -> {
                    held.await()
                    if (old.complete(Thread.currentThread())) WorkFailure.counted<Unit> { throw LinkageError() }
                    next.complete(Thread.currentThread())
                }
                else -> Unit
            }
            WorkResult(0, false)
        }.start()
        try {
            val first = old.get()
            time.awaitWaiting(1)
            assertTrue(first.isAlive)
            time.advance(HOUR.minusNanos(1))
            time.awaitWaiting(1)
            assertFalse(next.isDone)
            time.advance(Duration.ofNanos(1))
            assertTrue(first !== next.get())
            assertFalse(first.isAlive)
        } finally {
            release.countDown()
            worker.close()
        }
    }

    private fun worker(withAdapter: Boolean = false, port: BackgroundWorkPort) =
        ProcessWorker(port, HOUR, withAdapter, HOUR, threads = 2, time) { Duration.ofSeconds(it) }

    /**
     * F1: Weniger als zwei Fäden weist der Bau ab, mit und ohne Adapter, zwei und mehr nimmt er an.
     *
     * @spec SPEC-1010 mindestens 2, sonst INSTALLATION_CONFIGURATION_INVALID
     */
    @Test
    fun `weniger als zwei Fäden sind eine ungültige Konfiguration`() {
        val port = BackgroundWorkPort { _, _ -> WorkResult(0, false) }
        for (threads in listOf(-1, 0, 1)) for (withAdapter in listOf(false, true)) {
            val failure = assertThrows<InitializationFailed> {
                ProcessWorker(port, withAdapter = withAdapter, threads = threads)
            }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID to "PROCESS_WORKER_THREADS",
                failure.code to failure.parameter, "$threads")
        }
        for (threads in listOf(2, 3)) ProcessWorker(port, threads = threads)
        assertEquals(2, ProcessWorker.PROCESS_WORKER_THREADS)
    }

    /**
     * F3: `PROCESS_STEP` scheitert immer, das Backoff ist n Sekunden. Zwischen zwei Aufrufen liegt es, gleich welcher
     * Faden sie ruft; `PROCESS_CLEANUP` und `PROCESS_ABORT` laufen je Abstand einmal.
     *
     * @spec SPEC-486 Nr. 1 b) Backoff nach einem gescheiterten Aufruf über mehrere Fäden
     * @spec SPEC-454 Nr. 7
     */
    @Test
    fun `Takt und Backoff gelten für beide Fäden gemeinsam`() {
        val calls = ConcurrentLinkedQueue<Pair<BackgroundWork, Long>>()
        val worker = worker { work, _ ->
            calls += work to Duration.ofNanos(time.nanoTime() - origin).toSeconds()
            if (work == BackgroundWork.PROCESS_STEP) throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
            WorkResult(0, false)
        }
        fun begun(work: BackgroundWork) = calls.filter { it.first == work }.map { it.second }
        worker.start().use {
            time.awaitWaiting(2)
            repeat(20) {
                time.advance(Duration.ofSeconds(1))
                time.awaitWaiting(2)
            }
            assertEquals(listOf(0L, 1, 3, 6, 10, 15), begun(BackgroundWork.PROCESS_STEP))
            assertEquals(listOf(0L), begun(BackgroundWork.PROCESS_CLEANUP))
            assertEquals(listOf(0L), begun(BackgroundWork.PROCESS_ABORT))
            time.advance(HOUR.minusSeconds(20))
            time.awaitWaiting(2)
            assertEquals(listOf(0L, HOUR.toSeconds()), begun(BackgroundWork.PROCESS_CLEANUP))
        }
    }

    /**
     * Mit Adapter führt der Worker einen Faden, gleich wie viele konfiguriert sind: Hält `PROCESS_WAKE` ihn an, beginnt
     * kein weiterer Aufruf.
     *
     * @spec SPEC-1010 ohne Prozess-Adapter
     */
    @Test
    fun `mit Adapter führt der Worker einen Faden`() {
        val held = Held(BackgroundWork.PROCESS_WAKE)
        val worker = worker(withAdapter = true, port = held).start()
        held.reached.await()
        val before = held.calls.get()
        time.advance(HOUR)
        assertEquals(1, worker.close(Duration.ZERO))
        assertEquals(before, held.calls.get())
        held.release.countDown()
        assertEquals(0, worker.close(HOUR))
    }

    /**
     * F4: Ein Schritt hält seinen Faden an, der andere wartet. Das Abschalten endet mit der Frist von 30 Sekunden,
     * nicht vorher, und nennt einen laufenden Aufruf. Der angehaltene Faden wird nicht unterbrochen; nach seiner
     * Rückkehr mit Rest beginnt kein weiterer Aufruf.
     *
     * @spec SPEC-428 Nr. 7 Ende mit der Frist
     * @spec SPEC-434
     */
    @Test
    fun `das Abschalten endet mit der Frist und nennt den laufenden Aufruf`() {
        val held = Held(BackgroundWork.PROCESS_STEP)
        val worker = worker(port = held).start()
        held.reached.await()
        time.awaitWaiting(1)
        val before = held.calls.get()
        val closing = closing(worker)
        time.advance(Duration.ofSeconds(30).minusNanos(1))
        time.awaitWaiting(1)
        assertFalse(closing.isDone)
        time.advance(Duration.ofNanos(1))
        assertEquals(1, closing.get())

        held.release.countDown()
        assertFalse(held.interrupted.get(), "der angehaltene Faden wurde unterbrochen")
        assertEquals(0, worker.close(HOUR))
        time.advance(HOUR)
        assertEquals(before, held.calls.get())
    }

    /**
     * F4, Gegenläufe: Endet der Schritt vor der Frist, endet das Abschalten mit ihm; ohne laufenden Aufruf endet es
     * sofort. Keine der beiden Zeiten verstreicht auf der Uhr. Kein Faden läuft danach; der Worker startet erneut.
     *
     * @spec SPEC-428 Nr. 7
     */
    @Test
    fun `das Abschalten endet mit dem letzten Aufruf oder ohne Arbeit sofort`() {
        val held = Held(BackgroundWork.PROCESS_STEP)
        val worker = worker(port = held).start()
        held.reached.await()
        time.awaitWaiting(1)
        val closing = closing(worker)
        held.release.countDown()
        assertEquals(0, closing.get())
        assertFalse(held.threads.any { it.isAlive }, "ein Faden läuft nach dem Ende")

        val before = held.calls.get()
        worker.start()
        time.awaitWaiting(2)
        assertEquals(before + 3, held.calls.get())
        assertEquals(0, worker.close(Duration.ofSeconds(30)))
        assertEquals(origin, time.nanoTime())
    }

    /**
     * F4: Ein Faden hat keinen laufenden Aufruf mehr und steht noch vor seinem Ende. Das Abschalten wartet auf ihn; danach
     * läuft er nicht mehr.
     *
     * @spec SPEC-428 Nr. 7
     */
    @Test
    fun `das Abschalten wartet auf das Ende der Fäden`() {
        val ending = CompletableFuture<Thread>()
        val release = CountDownLatch(1)
        val worker = worker { work, _ ->
            if (work == BackgroundWork.PROCESS_STEP) {
                Thread.currentThread().setUncaughtExceptionHandler { thread, _ ->
                    ending.complete(thread)
                    release.await()
                }
                throw InterruptedException("beendet den Faden")
            }
            WorkResult(0, false)
        }.start()
        val held = ending.get()
        val closed = CompletableFuture<Int>()
        val closer = Thread { closed.complete(worker.close(Duration.ofSeconds(30))) }.apply { isDaemon = true }
        closer.start()
        while (!closed.isDone && closer.state != Thread.State.TIMED_WAITING) {
            check(!Thread.currentThread().isInterrupted) { "das Abschalten wartet nicht auf den Faden" }
            Thread.onSpinWait()
        }
        assertFalse(closed.isDone, "das Abschalten endet vor dem Faden")
        release.countDown()
        assertEquals(0, closed.get())
        assertFalse(held.isAlive)
    }

    /** Beginnt das Abschalten mit 30 Sekunden Frist; danach wartet allein sein Faden auf der Uhr. */
    private fun closing(worker: ProcessWorker): CompletableFuture<Int> {
        val closed = CompletableFuture<Int>()
        val thread = Thread { closed.complete(worker.close(Duration.ofSeconds(30))) }.apply { isDaemon = true }
        thread.start()
        time.awaitOnly { it === thread }
        return closed
    }

    /** Hält den ersten Aufruf von [work] bis [release] an und meldet danach einen Rest; jeder andere tut nichts. */
    private class Held(private val work: BackgroundWork) : BackgroundWorkPort {
        val reached = CountDownLatch(1)
        val release = CountDownLatch(1)
        val calls = AtomicInteger()
        val threads: MutableSet<Thread> = ConcurrentHashMap.newKeySet()
        val interrupted = CompletableFuture<Boolean>()

        override fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult {
            calls.incrementAndGet()
            threads += Thread.currentThread()
            if (work != this.work || interrupted.isDone) return WorkResult(0, false)
            reached.countDown()
            interrupted.complete(
                try {
                    release.await()
                    Thread.currentThread().isInterrupted
                } catch (interrupted: InterruptedException) {
                    true
                },
            )
            return WorkResult(1, true)
        }
    }

    private companion object {
        val HOUR: Duration = Duration.ofHours(1)
    }
}
