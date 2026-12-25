package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import java.nio.file.Path
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.FutureTask
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import jdk.jfr.Recording
import jdk.jfr.consumer.RecordingFile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

@Timeout(10)
internal class RecalculationWorkerTest {
    private data class Call(val binding: BackgroundWork, val work: BackgroundWork, val scope: WorkScope)

    /**
     * Jede Arbeitsart erreicht ihre gebundene Umsetzung mit ALL_TENANTS. Nach einem einmaligen Ausfall der
     * Neuberechnung führt derselbe Faden einen weiteren Aufruf aus und der Worker hält den Fehlercode fest.
     *
     * @spec SPEC-486 Nr. 1 a) Arbeitsart und Geltungsraum des Worker-Aufrufs
     * @spec SPEC-492 Nr. 6 `EVENT_PROCESSING` im Worker
     */
    @Test
    fun `Worker ruft die Arbeitsarten fuer alle Mandanten ab und setzt nach Ausfall fort`() {
        val calls = mutableListOf<Call>()
        val continued = CountDownLatch(1)
        val failure = BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        var attempts = 0
        val runner = BackgroundWorkPort { work, scope ->
            calls += Call(BackgroundWork.RECALCULATION, work, scope)
            if (attempts++ == 0) throw failure
            continued.countDown()
            WorkResult(0, false)
        }
        fun auxiliary(binding: BackgroundWork) = BackgroundWorkPort { work, scope ->
            calls += Call(binding, work, scope)
            WorkResult(0, false)
        }
        val worker = RecalculationWorker(
            runner, idleWait = Duration.ofMillis(1),
            activation = auxiliary(BackgroundWork.RULE_ACTIVATION),
            catchup = auxiliary(BackgroundWork.RECALCULATION_CATCHUP),
            events = auxiliary(BackgroundWork.EVENT_PROCESSING),
        )

        worker.use {
            it.start()
            continued.await()
        }
        assertEquals(
            setOf(BackgroundWork.RULE_ACTIVATION, BackgroundWork.RECALCULATION_CATCHUP,
                BackgroundWork.EVENT_PROCESSING, BackgroundWork.RECALCULATION)
                .map { Call(it, it, WorkScope.AllTenants) }.toSet(),
            calls.toSet(),
        )
        assertTrue(calls.count { it.binding == BackgroundWork.RECALCULATION } >= 2)
        assertEquals(failure.code, (worker.lastFailure.get() as? BlfException)?.code)
    }

    /**
     * Bei Antworten ohne Rest auf jeder Arbeitsart wartet der Faden nach dem Durchlauf. Meldet eine beliebige gebundene Arbeit Rest,
     * beginnt er den nächsten Durchlauf noch vor dem Leerlauf.
     *
     * @spec SPEC-004 j) Leerlauf bei fehlender fälliger Arbeit
     */
    @Test
    fun `Nur fehlender Rest auf allen Arbeitsarten fuehrt zum Leerlauf`() {
        val workKinds = listOf(BackgroundWork.RULE_ACTIVATION, BackgroundWork.RECALCULATION_CATCHUP,
            BackgroundWork.EVENT_PROCESSING, BackgroundWork.RECALCULATION)
        for (withMore in listOf(null) + workKinds) {
            val first = CountDownLatch(1)
            val release = CountDownLatch(1)
            val rounds = AtomicInteger()
            val thread = AtomicReference<Thread>()
            val runner = BackgroundWorkPort { _, _ ->
                thread.set(Thread.currentThread())
                if (rounds.incrementAndGet() == 1) first.countDown() else release.awaitUntilReleased()
                WorkResult(0, withMore == BackgroundWork.RECALCULATION)
            }
            val activation = BackgroundWorkPort { _, _ -> WorkResult(0, withMore == BackgroundWork.RULE_ACTIVATION) }
            val catchup = BackgroundWorkPort { _, _ -> WorkResult(0, withMore == BackgroundWork.RECALCULATION_CATCHUP) }
            val events = BackgroundWorkPort { _, _ -> WorkResult(0, withMore == BackgroundWork.EVENT_PROCESSING) }

            RecalculationWorker(
                runner, idleWait = Duration.ofMinutes(1), activation = activation, catchup = catchup, events = events,
            ).use {
                try {
                    it.start()
                    first.await()
                    val running = thread.get()
                    while (running.state != Thread.State.TIMED_WAITING && rounds.get() < 2 && running.isAlive) {
                        if (Thread.interrupted()) throw InterruptedException()
                        Thread.yield()
                    }
                    if (withMore == null) {
                        assertEquals(1, rounds.get())
                        assertEquals(Thread.State.TIMED_WAITING, running.state)
                    } else {
                        assertEquals(2, rounds.get(), "Rest bei $withMore")
                    }
                } finally {
                    release.countDown()
                }
            }
        }
    }

    /**
     * Das Laufzeitereignis hält die angeforderte Schlafdauer für 1 ns, einen Wert knapp unter 1 ms und ganze
     * Millisekunden fest, nachdem alle gebundenen Arbeiten keinen Rest gemeldet haben.
     *
     * @spec SPEC-512 konfigurierte Leerlaufwartezeit
     */
    @Test
    fun `Leerlauf verwendet die konfigurierte Wartezeit`(@TempDir temporary: Path) {
        val path = temporary.resolve("leerlauf.jfr")
        val expected = Recording().use { recording ->
            recording.enable("jdk.ThreadSleep").withThreshold(Duration.ZERO)
            recording.start()
            val byThread = listOf(
                Duration.ofNanos(1), Duration.ofNanos(999_999), Duration.ofMillis(1), Duration.ofMillis(37),
            ).associateBy(::runThroughSleep)
            recording.stop()
            recording.dump(path)
            byThread
        }
        val sleepDurations = RecordingFile.readAllEvents(path)
            .filter { it.eventType.name == "jdk.ThreadSleep" }
            .groupBy({ it.thread.javaThreadId }, { it.getDuration("time") })
        for ((id, duration) in expected) {
            assertEquals(setOf(duration), sleepDurations[id].orEmpty().toSet())
        }
    }

    private fun runThroughSleep(idle: Duration): Long {
        val completedSleep = CompletableFuture<Long>()
        val stopped = CountDownLatch(1)
        var attempts = 0
        val port = BackgroundWorkPort { _, _ ->
            if (++attempts == 2) {
                completedSleep.complete(Thread.currentThread().threadId())
                stopped.awaitUntilReleased()
            }
            WorkResult(0, false)
        }
        val empty = BackgroundWorkPort { _, _ -> WorkResult(0, false) }
        return RecalculationWorker(port, idleWait = idle, activation = empty, catchup = empty).use {
            it.start()
            completedSleep.get()
        }
    }

    /**
     * Genau zwei konfigurierte Fäden starten und übernehmen je einen Aufruf. Konfigurationen mit null Fäden oder
     * einer nichtpositiven Leerlaufwartezeit werden beim Aufbau abgewiesen.
     *
     * @spec SPEC-511 konfigurierte Fadenzahl und Mindestwert
     * @spec SPEC-512 positive Leerlaufwartezeit
     */
    @Test
    fun `Worker fuehrt die konfigurierte Anzahl Faeden mit positiver Wartezeit`() {
        val entered = CountDownLatch(2)
        val release = CountDownLatch(1)
        val port = BackgroundWorkPort { _, _ ->
            entered.countDown()
            release.awaitUntilReleased()
            WorkResult(0, false)
        }

        assertThrows<IllegalArgumentException> { RecalculationWorker(port, threads = 0) }
        assertThrows<IllegalArgumentException> { RecalculationWorker(port, idleWait = Duration.ZERO) }
        assertThrows<IllegalArgumentException> { RecalculationWorker(port, idleWait = Duration.ofNanos(-1)) }
        RecalculationWorker(port, threads = 1, idleWait = Duration.ofNanos(1)).close()

        RecalculationWorker(port, threads = 2).use { worker ->
            val group = ThreadGroup("recalculation-worker-test")
            val start = FutureTask { worker.start() }
            val launcher = Thread(group, start, "worker-test-launcher")
            try {
                launcher.start()
                launcher.join()
                start.get()
                assertEquals(2, Thread.getAllStackTraces().keys.count { it.threadGroup === group })
                entered.await()
            } finally {
                release.countDown()
                launcher.join()
            }
        }
    }

    private fun CountDownLatch.awaitUntilReleased() {
        try {
            await()
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
    }
}
