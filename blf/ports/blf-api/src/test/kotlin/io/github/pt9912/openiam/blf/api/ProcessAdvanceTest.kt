package io.github.pt9912.openiam.blf.api

import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

/** `delay` ist eine Dauer von mindestens 0 mit der Auflösung einer Millisekunde (SPEC-454 Nr. 1). */
class ProcessAdvanceTest {
    @Test
    fun `delay null, ein und mehrere Millisekunden und fehlend sind gueltig`() {
        assertEquals(Duration.ZERO, ProcessAdvance(ProcessNext.WAIT, Duration.ZERO).delay)
        assertEquals(Duration.ofMillis(1), ProcessAdvance(ProcessNext.WAIT, Duration.ofMillis(1)).delay)
        assertNull(ProcessAdvance(ProcessNext.WAIT).delay)
    }

    @Test
    fun `eine negative Dauer ist ungueltig`() {
        assertThrows(IllegalArgumentException::class.java) {
            ProcessAdvance(ProcessNext.WAIT, Duration.ofMillis(-1))
        }
    }

    @Test
    fun `eine Dauer unter einer Millisekunde ist ungueltig`() {
        assertThrows(IllegalArgumentException::class.java) {
            ProcessAdvance(ProcessNext.WAIT, Duration.ofNanos(1_500_000))
        }
    }
}
