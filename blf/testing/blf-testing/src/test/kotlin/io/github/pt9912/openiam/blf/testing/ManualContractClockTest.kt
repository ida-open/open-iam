package io.github.pt9912.openiam.blf.testing

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTimeoutPreemptively
import org.junit.jupiter.api.Assertions.assertTrue
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.Timeout.ThreadMode
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicBoolean
import org.opentest4j.AssertionFailedError

/**
 * Die manuelle Uhr der Fälle: Vorstellen über die Fristen der Fäden und die Wandzeit-Schranke gegen Hänger. Jeder Fall
 * läuft in einem eigenen Faden und scheitert nach [CASE_LIMIT_SECONDS] oder seiner eigenen Vorgabe, auch wenn die
 * Schranke der Uhr fehlt.
 */
@Timeout(value = ManualContractClockTest.CASE_LIMIT_SECONDS, threadMode = ThreadMode.SEPARATE_THREAD)
class ManualContractClockTest {
    /** @spec SPEC-087 */
    @Test
    fun `ein wartender Faden wacht an seiner Frist auf, ohne Wandzeit`() {
        val clock = ManualContractClock()
        val woke = CountDownLatch(1)
        var at = -1L
        clock.start("frist") {
            clock.sleep(Duration.ofHours(1))
            at = clock.nanoTime()
            woke.countDown()
        }
        val started = System.nanoTime()
        clock.advance(Duration.ofHours(2))
        woke.await()
        assertEquals(Duration.ofHours(1).toNanos(), at)
        assertEquals(Duration.ofHours(2).toNanos(), clock.nanoTime())
        assertTrue(Duration.ofNanos(System.nanoTime() - started) < Duration.ofSeconds(1)) { "Wandzeit" }
    }

    /** @spec SPEC-087 */
    @Test
    fun `ein Faden, der ausserhalb der Uhr blockiert, endet als ContractError`() {
        val clock = ManualContractClock(LIMIT)
        val release = CountDownLatch(1)
        clock.start("blockiert") { release.await() }
        try {
            val error = assertThrows(ContractError::class.java) { clock.advance(Duration.ofSeconds(1)) }
            assertTrue("blockiert" in error.message.orEmpty()) { error.message }
        } finally {
            release.countDown()
        }
    }

    /** @spec SPEC-087 */
    @Test
    fun `ein Faden, der ohne Warten auf der Uhr kreist, endet als ContractError`() {
        val clock = ManualContractClock(LIMIT)
        val stop = AtomicBoolean()
        clock.start("kreist") { while (!stop.get()) clock.changed() }
        try {
            assertThrows(ContractError::class.java) { clock.awaitUntil(Duration.ofSeconds(1)) { false } }
        } finally {
            stop.set(true)
        }
    }

    /**
     * Das Warten eines über die Uhr gestarteten Fadens hat keine eigene Schranke: Ohne fremden Faden, der vorstellt,
     * endet es nicht, und der Fall endet an der Zeitvorgabe ([assertTimeoutPreemptively] steht für die des Testlaufs).
     * Ein fremder Faden, der danach vorstellt, beendet es.
     *
     * @spec SPEC-087
     */
    @Test
    @Timeout(value = STARTED_CASE_LIMIT_SECONDS, threadMode = ThreadMode.SEPARATE_THREAD)
    fun `ein gestarteter Faden, der ohne Vorstellen wartet, endet an der Zeitvorgabe des Falls`() {
        val clock = ManualContractClock(LIMIT)
        val woke = CountDownLatch(1)
        clock.start("wartet") {
            clock.sleep(Duration.ofDays(1))
            woke.countDown()
        }
        assertThrows(AssertionFailedError::class.java) {
            assertTimeoutPreemptively(LIMIT) { woke.await() }
        }
        clock.advance(Duration.ofDays(1))
        woke.await()
        assertEquals(Duration.ofDays(1).toNanos(), clock.nanoTime())
    }

    /** @spec SPEC-087 */
    @Test
    fun `ein Double, das nie liefert, endet nach wenigen Sekunden mit ERROR`() {
        val release = CountDownLatch(1)
        val started = System.nanoTime()
        val report = try {
            ProcessExecutionContract.run("haengt") { _ -> hangingSubject(release) }
        } finally {
            release.countDown()
        }
        val took = Duration.ofNanos(System.nanoTime() - started)
        assertEquals(Verdict.ERROR, report.cases.single { it.fixtureId == "PRC-CT-01" }.verdict)
        assertTrue(took < Duration.ofSeconds(HANG_BUDGET_SECONDS)) { "nach $took" }
    }

    /** Eine Engine, deren Worker nach `wake` außerhalb der Uhr blockiert und `advance` nie ruft. */
    private fun hangingSubject(release: CountDownLatch): ProcessExecutionSubject {
        val clock = ManualContractClock(Duration.ofMillis(HANG_LIMIT_MILLIS))
        val execution = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) {
                clock.start("haengender-worker") { release.await() }
            }

            override fun cancel(execution: ProcessExecutionRef) = Unit
        }
        val engine = object : ProcessEngineFixture {
            override fun restart() = Unit

            override fun setReachable(reachable: Boolean) = Unit
        }
        return ProcessExecutionSubject(execution, engine, ContractTiming(clock = clock))
    }

    companion object {
        const val CASE_LIMIT_SECONDS = 60L
        const val STARTED_CASE_LIMIT_SECONDS = 10L

        private val LIMIT: Duration = Duration.ofMillis(300)

        /** Sechs Fälle, je höchstens [HANG_LIMIT_MILLIS] Wandzeit am Hänger, mit Spielraum für eine belastete Maschine. */
        private const val HANG_BUDGET_SECONDS = 30L
        private const val HANG_LIMIT_MILLIS = 500L
    }
}
