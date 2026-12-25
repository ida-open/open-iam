package io.github.pt9912.openiam.referenzanwendung.komposition

import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AbschaltenTest {
    /**
     * F4: Drei Worker teilen sich eine Frist von 30 Sekunden auf gestellter Zeit. Der zweite erhält den Rest nach dem
     * ersten, der dritte nach Ablauf 0; die laufenden Aufrufe aller drei zählen zusammen.
     *
     * @spec SPEC-428 Nr. 7 Ende mit der Frist
     */
    @Test
    fun `mehrere Worker teilen sich eine Frist`() {
        var now = -7L
        val timeouts = mutableListOf<Duration>()
        fun worker(seconds: Long, running: Int): (Duration) -> Int = { timeout ->
            timeouts += timeout
            now += Duration.ofSeconds(seconds).toNanos()
            running
        }
        assertEquals(6, closeWithin(Duration.ofSeconds(30), { now }, listOf(worker(20, 1), worker(15, 2), worker(0, 3))))
        assertEquals(listOf(30L, 10L, 0L).map(Duration::ofSeconds), timeouts)
    }
}
