package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Takt der Arbeiten mit gestellter Zeit: Jede Runde beginnt, wenn die vorige es nennt. */
class WorkRoundsTest {
    /** Beginn jeder Runde je Arbeit, in Sekunden seit [ORIGIN]. */
    private val calls = mutableMapOf<BackgroundWork, MutableList<Long>>()

    /** Backoff des Falls: 2 s, 4 s, 8 s und so fort ohne Grenze. */
    private fun rounds(
        intervals: Map<BackgroundWork, Duration>, run: (BackgroundWork, Int) -> Boolean?,
    ): Pair<WorkRounds, () -> Long> {
        var now = ORIGIN
        val rounds = WorkRounds(intervals, { Duration.ofSeconds(1L shl it.toInt()) }) { work ->
            val seen = calls.getOrPut(work) { mutableListOf() }
            seen += Duration.ofNanos(now - ORIGIN).toSeconds()
            run(work, seen.size)
        }
        return rounds to {
            now += rounds.round(now)
            Duration.ofNanos(now - ORIGIN).toSeconds()
        }
    }

    /**
     * M15: Mandant A scheitert in jedem Aufruf der ersten vier, B hat dabei vier Gruppen; danach ist A gesund. B ist
     * nach 14 s fertig, der Abstand beträgt eine Stunde. Die beiden anderen Arbeiten laufen in ihrem Takt.
     *
     * @spec SPEC-486 Nr. 1 b) Backoff statt Abstand nach einem gescheiterten Aufruf
     * @spec SPEC-166
     */
    @Test
    fun `eine gescheiterte Arbeit wartet das Backoff und danach wieder ihren Abstand`() {
        for (failing in listOf(BackgroundWork.PROCESS_CLEANUP, BackgroundWork.PROCESS_STEP)) {
            calls.clear()
            var groups = 4
            val (_, next) = rounds(ALL.associateWith { Duration.ofHours(1) }) { work, call ->
                when {
                    work != failing -> false
                    call <= 4 -> null.also { groups-- }
                    else -> false
                }
            }
            while (next() < 3 * HOUR) continue

            assertEquals(0, groups)
            assertEquals(listOf(0L, 2, 6, 14, 30, 30 + HOUR, 30 + 2 * HOUR), calls.getValue(failing), "$failing")
            for (other in ALL - failing) assertEquals(listOf(0L, HOUR, 2 * HOUR), calls.getValue(other), "$other")
        }
    }

    /** @spec SPEC-486 Nr. 1 b) spätestens nach seinem Abstand; ein Erfolg beginnt das Backoff neu */
    @Test
    fun `das Backoff bleibt unter dem Abstand und beginnt nach einem Erfolg neu`() {
        val failed = setOf(1, 2, 3, 5)
        val (_, next) = rounds(mapOf(BackgroundWork.PROCESS_STEP to Duration.ofSeconds(5))) { _, call ->
            if (call in failed) null else false
        }
        while (next() < 25) continue
        assertEquals(listOf(0L, 2, 6, 11, 16, 18, 23), calls.getValue(BackgroundWork.PROCESS_STEP))
    }

    /** @spec SPEC-486 Nr. 1 `more` */
    @Test
    fun `ein Rest ist sofort wieder fällig und ändert den Takt der übrigen nicht`() {
        val (rounds, next) = rounds(ALL.associateWith { Duration.ofSeconds(10) }) { work, call ->
            work == BackgroundWork.PROCESS_STEP && call < 3
        }
        assertEquals(0, rounds.round(ORIGIN))
        assertEquals(0, next())
        assertEquals(10, next())
        assertEquals(listOf(0L, 0, 0), calls.getValue(BackgroundWork.PROCESS_STEP))
        assertEquals(listOf(0L), calls.getValue(BackgroundWork.PROCESS_ABORT))
    }

    private companion object {
        /** Nahe am Überlauf von `System.nanoTime`. */
        const val ORIGIN = Long.MAX_VALUE - 1_000_000_000L
        const val HOUR = 3600L
        val ALL = listOf(BackgroundWork.PROCESS_CLEANUP, BackgroundWork.PROCESS_ABORT, BackgroundWork.PROCESS_STEP)
    }
}
