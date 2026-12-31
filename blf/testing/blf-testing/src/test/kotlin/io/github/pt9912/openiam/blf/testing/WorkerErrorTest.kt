package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.blf.model.WorkFailure
import io.github.pt9912.openiam.blf.process.adapter.driving.ProcessWorker
import io.github.pt9912.openiam.blf.security.adapter.driving.IssuerRejectionWorker
import io.github.pt9912.openiam.blf.security.adapter.driving.PseudonymizationRunWorker
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout

@Timeout(30)
internal class WorkerErrorTest {
    private val recalculation = BackgroundWork.RECALCULATION
    private val process = BackgroundWork.PROCESS_STEP
    private val issuer = BackgroundWork.ISSUER_REJECTION_SUMMARY
    private val keys = BackgroundWork.PSEUDONYMIZATION_RUN
    private val workers = listOf(recalculation, process, keys, issuer)
    private val delay = Duration.ofMillis(60)
    private val done = WorkResult(0, false)

    private fun start(
        type: BackgroundWork, port: BackgroundWorkPort, signals: WorkerSignals, threads: Int = 1,
        pause: Duration = delay, callback: ((VirtualMachineError) -> Unit)? = null,
    ): AutoCloseable = when (type) {
        process, BackgroundWork.PROCESS_ABORT, BackgroundWork.PROCESS_WAKE, BackgroundWork.PROCESS_CLEANUP ->
            ProcessWorker(port, delay, withAdapter = type == BackgroundWork.PROCESS_WAKE, threads = 2)
                .also { signals.bind(it.errors, callback) }.start()
        keys -> PseudonymizationRunWorker(port, pause).also { signals.bind(it.errors, callback) }.start()
        issuer -> IssuerRejectionWorker(port).also { signals.bind(it.errors, callback) }.start()
        else -> RecalculationWorker(port, threads, pause, port, port, Duration.ofSeconds(1), port)
            .also { signals.bind(it.errors, callback) }.start()
    }

    private fun WorkerSignals.checkLine(work: BackgroundWork, kind: String) {
        val line = lines.single()
        assertEquals(LogLevel.ERROR, line.level)
        assertEquals(mapOf("operation" to work.name, "error" to kind), line.fields)
        assertEquals("Hintergrundarbeit mit Fehler beendet", line.message)
    }

    /** @spec SPEC-486 Nr. 5 a) und d) Ohne Rückruf endet allein der Worker. */
    @Test
    fun `jeder Worker endet mit und ohne Rückruf nach beiden VM Fehlern ohne Fehlerdaten im Log`() {
        for (type in workers) for (bound in listOf(true, false)) {
            for (fatal in listOf(OutOfMemoryError("Probe"), StackOverflowError("Probe"))) {
                fatal.initCause(IllegalStateException("geheim"))
                val signals = WorkerSignals()
                val reported = CopyOnWriteArrayList<Error>()
                val callback: ((VirtualMachineError) -> Unit)? = if (bound) ({ reported += it }) else null
                val calls = CopyOnWriteArrayList<Thread>()
                val port = BackgroundWorkPort { work, _ ->
                    if (work == type) {
                        calls += Thread.currentThread()
                        throw fatal
                    }
                    done
                }
                start(type, port, signals, callback = callback).use {
                    signals.reported.await()
                    signals.checkLine(type, "VIRTUAL_MACHINE_ERROR")
                    calls.first().join()
                    assertTrue(signals.values().isEmpty())
                }
                assertEquals(1, calls.size)
                if (bound) assertSame(fatal, reported.single()) else assertTrue(reported.isEmpty())
            }
        }
    }

    /** @spec SPEC-486 Nr. 5 c) und d) Auch vor der ersten Übernahme fehlt die Zählung. */
    @Test
    fun `nur die betroffene Arbeit hält an und verliert beim Schließen ihren Momentwert`() {
        val single = setOf(keys, issuer)
        val kinds = workers + listOf(BackgroundWork.RULE_ACTIVATION, BackgroundWork.EVENT_PROCESSING,
            BackgroundWork.RECALCULATION_CATCHUP, BackgroundWork.PROCESS_ABORT, BackgroundWork.PROCESS_CLEANUP,
            BackgroundWork.PROCESS_WAKE)
        for (kind in kinds) {
            val signals = WorkerSignals()
            val calls = CopyOnWriteArrayList<Thread>()
            val other = CountDownLatch(3)
            val port = BackgroundWorkPort { work, _ ->
                if (work == kind) {
                    calls += Thread.currentThread()
                    throw LinkageError("Probe", IllegalArgumentException("geheim"))
                }
                if (signals.reported.count == 0L) other.countDown()
                done
            }
            start(kind, port, signals).use {
                signals.reported.await()
                if (kind in single) calls.single().join()
                else other.await()
                assertEquals(1, calls.size)
                signals.checkLine(kind, "ERROR")
                assertEquals(listOf("blf.work.halted" to Sample(1.0, mapOf("work" to kind.name))), signals.values())
            }
            assertTrue(signals.values().isEmpty())
        }
    }

    /** @spec SPEC-486 Nr. 5 b) und d) Nach der Wartezeit arbeitet ein neuer Faden. */
    @Test
    fun `eine gezählte Einheit setzt allein der nächste Faden nach der Wartezeit fort`() {
        for (kind in listOf(recalculation, keys)) {
            val signals = WorkerSignals()
            val calls = CopyOnWriteArrayList<Thread>()
            val times = CopyOnWriteArrayList<Long>()
            val second = CountDownLatch(1)
            val port = BackgroundWorkPort { work, _ ->
                if (work == kind) {
                    times += System.nanoTime()
                    calls += Thread.currentThread()
                    if (calls.size == 1) WorkFailure.counted<Unit> { throw LinkageError("Probe") }
                    second.countDown()
                }
                done
            }
            start(kind, port, signals).use {
                second.await()
                assertTrue(signals.values().isEmpty())
            }
            assertFalse(calls.first().isAlive)
            assertTrue(calls.first() !== calls[1])
            assertTrue(times[1] - times[0] >= delay.toNanos())
            signals.checkLine(kind, "ERROR")
        }
    }

    /** @spec SPEC-486 Nr. 5 a) und c) Die Entscheidung gilt je Worker über beide Fäden. */
    @Test
    fun `zwei gleichzeitige Fehler führen zu einem Rückruf oder einer Sperre`() {
        for (kind in listOf(process, recalculation)) for (fatal in listOf(true, false)) {
            val signals = WorkerSignals(expectedLines = 2)
            val calls = AtomicInteger()
            val both = CountDownLatch(2)
            val other = CountDownLatch(2)
            val callbacks = AtomicInteger()
            val port = BackgroundWorkPort { work, _ ->
                if (kind != work) {
                    if (signals.reported.count == 0L) other.countDown()
                    done
                } else {
                    calls.incrementAndGet()
                    both.countDown()
                    both.await()
                    if (fatal) throw OutOfMemoryError() else throw LinkageError()
                }
            }
            start(kind, port, signals, threads = 2) { callbacks.incrementAndGet() }.use {
                signals.reported.await()
                if (!fatal) {
                    other.await()
                    assertEquals(1, signals.values().size)
                }
            }
            assertEquals(2, calls.get())
            assertEquals(2, signals.lines.size)
            assertEquals(if (fatal) 1 else 0, callbacks.get())
        }
    }

    /** @spec SPEC-486 Nr. 5 a) Ein anderer laufender Aufruf verzögert den Rückruf nicht. */
    @Test
    fun `der Rückruf wartet nicht auf laufende Arbeit`() {
        for (kind in listOf(process, recalculation)) {
            val signals = WorkerSignals()
            val held = CountDownLatch(1)
            val release = CountDownLatch(1)
            val callback = CountDownLatch(1)
            val calls = AtomicInteger()
            val port = BackgroundWorkPort { work, _ ->
                if (work == kind) {
                    if (calls.incrementAndGet() == 1) {
                        held.countDown()
                        release.await()
                    } else {
                        held.await()
                        throw OutOfMemoryError()
                    }
                }
                done
            }
            start(kind, port, signals, threads = 2) { callback.countDown() }.use {
                try {
                    callback.await()
                } finally {
                    release.countDown()
                }
            }
            assertEquals(2, calls.get())
        }
    }

    /** @spec SPEC-486 Nr. 5 a) Die Logzeile verhindert den Rückruf nicht, auch bei erneutem Schließen. */
    @Test
    fun `der Rückruf kann auch nach Logfehler selbst schließen oder werfen`() {
        for (type in workers) for (closes in listOf(true, false)) {
            val signals = WorkerSignals("worker", LinkageError())
            val bound = CountDownLatch(1)
            val finished = CountDownLatch(1)
            val hold = AtomicReference<AutoCloseable>()
            val failed = CompletableFuture<Thread>()
            val port = BackgroundWorkPort { work, _ ->
                if (work == type) {
                    bound.await()
                    failed.complete(Thread.currentThread())
                    throw OutOfMemoryError()
                }
                done
            }
            val worker = start(type, port, signals) {
                if (closes) hold.get().close()
                finished.countDown()
                if (!closes) throw IllegalStateException()
            }
            hold.set(worker)
            bound.countDown()
            worker.use {
                failed.get().join()
                assertEquals(0L, finished.count)
            }
        }
    }

    /** @spec SPEC-486 Nr. 5 c) Zwei verschiedene Arbeiten ergeben zwei getrennte Momentwerte. */
    @Test
    fun `der Momentwert nennt jede angehaltene Arbeit und verschwindet beim Schließen`() {
        val signals = WorkerSignals()
        val held = setOf(recalculation, BackgroundWork.EVENT_PROCESSING)
        val both = CountDownLatch(1)
        val port = BackgroundWorkPort { work, _ ->
            if (work in held) throw LinkageError()
            if (signals.lines.size == 2) both.countDown()
            done
        }
        assertTrue(signals.values().isEmpty())
        start(recalculation, port, signals).use {
            both.await()
            val expected = held.mapTo(mutableSetOf()) { "blf.work.halted" to Sample(1.0, mapOf("work" to it.name)) }
            assertEquals(expected, signals.values().toSet())
        }
        assertTrue(signals.values().isEmpty())
    }

    /** @spec SPEC-486 Nr. 5 b) Schließen oder Unterbrechung während der Wartezeit beendet den Lauf. */
    @Test
    fun `kein Nachfolger nach Schließen oder Abbruch`() {
        for (kind in listOf(recalculation, keys)) for (interrupt in listOf(true, false)) {
            val signals = WorkerSignals()
            val calls = CopyOnWriteArrayList<Thread>()
            val port = BackgroundWorkPort { work, _ ->
                if (work == kind) {
                    calls += Thread.currentThread()
                    WorkFailure.counted<Unit> { throw LinkageError() }
                }
                done
            }
            val worker = start(kind, port, signals, pause = Duration.ofHours(1))
            try {
                signals.reported.await()
                val waiting = calls.single()
                while (waiting.state != Thread.State.TIMED_WAITING) {
                    assertTrue(waiting.isAlive)
                    check(!Thread.currentThread().isInterrupted)
                    Thread.onSpinWait()
                }
                if (interrupt) waiting.interrupt() else worker.close()
                waiting.join()
                assertFalse(calls.single().isAlive)
            } finally {
                worker.close()
            }
        }
    }
}
