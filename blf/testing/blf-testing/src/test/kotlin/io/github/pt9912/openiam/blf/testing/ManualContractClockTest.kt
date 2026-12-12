package io.github.pt9912.openiam.blf.testing

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicBoolean

/** Die manuelle Uhr der Fälle: Vorstellen über die Fristen der Fäden und die Wandzeit-Schranke gegen Hänger. */
class ManualContractClockTest {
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

    private companion object {
        val LIMIT: Duration = Duration.ofMillis(300)
    }
}
