package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows

@Timeout(10)
internal class RecalculationWorkerTest {
    /**
     * Die drei Arbeitsarten laufen mit ALL_TENANTS. Nach einem einmaligen Ausfall der Neuberechnung führt derselbe
     * Faden einen weiteren Aufruf aus.
     *
     * @spec SPEC-486 Nr. 1 a) und Nr. 3
     * @spec SPEC-004 j)
     */
    @Test
    fun `Worker ruft die Arbeitsarten fuer alle Mandanten ab und setzt nach Ausfall fort`() {
        val calls = mutableListOf<Pair<BackgroundWork, WorkScope>>()
        val continued = CountDownLatch(1)
        val failure = BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        var attempts = 0
        val runner = BackgroundWorkPort { work, scope ->
            calls += work to scope
            if (attempts++ == 0) throw failure
            continued.countDown()
            WorkResult(0, false)
        }
        val auxiliary = BackgroundWorkPort { work, scope ->
            calls += work to scope
            WorkResult(0, false)
        }
        val worker = RecalculationWorker(runner, idleWait = Duration.ofMillis(1), activation = auxiliary, catchup = auxiliary)

        worker.use {
            it.start()
            continued.await()
        }
        assertEquals(
            setOf(BackgroundWork.RULE_ACTIVATION, BackgroundWork.RECALCULATION_CATCHUP, BackgroundWork.RECALCULATION),
            calls.map { it.first }.toSet(),
        )
        assertTrue(calls.all { it.second == WorkScope.AllTenants })
        assertTrue(calls.count { it.first == BackgroundWork.RECALCULATION } >= 2)
        assertSame(failure, worker.lastFailure.get())
    }

    /**
     * Bei drei Antworten ohne Rest wartet der Faden nach dem Durchlauf. Meldet eine beliebige Arbeitsart Rest,
     * beginnt er den nächsten Durchlauf noch vor dem Leerlauf.
     *
     * @spec SPEC-004 j)
     * @spec SPEC-512
     * @spec LH-FA-03.a Nr. 4 und 5
     */
    @Test
    fun `Nur fehlender Rest auf allen Arbeitsarten fuehrt zum Leerlauf`() {
        val workKinds = listOf(BackgroundWork.RULE_ACTIVATION, BackgroundWork.RECALCULATION_CATCHUP,
            BackgroundWork.RECALCULATION)
        for (withMore in listOf(null) + workKinds) {
            val first = CountDownLatch(1)
            val release = CountDownLatch(1)
            val rounds = AtomicInteger()
            val thread = AtomicReference<Thread>()
            val port = BackgroundWorkPort { work, _ ->
                if (work == BackgroundWork.RECALCULATION) {
                    thread.set(Thread.currentThread())
                    if (rounds.incrementAndGet() == 1) {
                        first.countDown()
                    } else {
                        try {
                            release.await()
                        } catch (_: InterruptedException) {
                            Thread.currentThread().interrupt()
                        }
                    }
                }
                WorkResult(0, work == withMore)
            }

            RecalculationWorker(port, idleWait = Duration.ofMinutes(1), activation = port, catchup = port).use {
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
     * Zwei konfigurierte Fäden können gleichzeitig je einen Aufruf übernehmen. Eine Konfiguration mit null Fäden
     * oder nichtpositivem Leerlaufintervall weist der Aufbau ab.
     *
     * @spec SPEC-511
     * @spec SPEC-512
     */
    @Test
    fun `Worker fuehrt die konfigurierte Anzahl Faeden mit positiver Wartezeit`() {
        val started = LinkedBlockingQueue<Thread>()
        val release = CountDownLatch(1)
        val port = BackgroundWorkPort { _, _ ->
            started.add(Thread.currentThread())
            try {
                release.await()
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            }
            WorkResult(0, false)
        }

        assertThrows<IllegalArgumentException> { RecalculationWorker(port, threads = 0) }
        assertThrows<IllegalArgumentException> { RecalculationWorker(port, idleWait = Duration.ZERO) }
        assertThrows<IllegalArgumentException> { RecalculationWorker(port, idleWait = Duration.ofNanos(-1)) }
        RecalculationWorker(port, threads = 1, idleWait = Duration.ofNanos(1)).close()

        RecalculationWorker(port, threads = 2).use {
            try {
                it.start()
                assertEquals(2, setOf(started.take(), started.take()).size)
            } finally {
                release.countDown()
            }
        }
    }
}
