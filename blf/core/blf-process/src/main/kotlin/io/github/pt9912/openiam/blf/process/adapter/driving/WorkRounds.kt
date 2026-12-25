package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import java.time.Duration

/**
 * Takt der Arbeiten eines Workers, je Arbeit mit ihrem Abstand aus [intervals]. [run] nennt, ob ein Rest bleibt, und
 * `null` nach einem gescheiterten Aufruf. Mit Rest ist die Arbeit sofort wieder fällig, ohne ihn nach ihrem Abstand,
 * nach dem n-ten Scheitern in Folge nach [backoff] von n, höchstens nach ihrem Abstand (SPEC-486 Nr. 1 b)). Keine
 * Arbeit ändert die Fälligkeit einer anderen.
 */
internal class WorkRounds(
    private val intervals: Map<BackgroundWork, Duration>,
    private val backoff: (Long) -> Duration,
    private val run: (BackgroundWork) -> Boolean?,
) {
    private val waits = mutableMapOf<BackgroundWork, Wait>()

    /** Wartezeit ab dem Beginn der Runde [since] und Zahl der gescheiterten Aufrufe in Folge. */
    private class Wait(val since: Long, val nanos: Long, val failures: Long) {
        fun left(now: Long): Long = nanos - (now - since)
    }

    /**
     * Führt zum Zeitpunkt [now] (`System.nanoTime`) die fälligen Arbeiten aus und nennt die Nanosekunden bis zur
     * nächsten.
     */
    fun round(now: Long): Long {
        for ((work, interval) in intervals) {
            val waiting = waits[work]
            if (waiting != null && waiting.left(now) > 0) continue
            waits[work] = when (run(work)) {
                true -> Wait(now, 0, 0)
                false -> Wait(now, interval.toNanos(), 0)
                null -> {
                    val failures = (waiting?.failures ?: 0) + 1
                    Wait(now, minOf(backoff(failures), interval).toNanos(), failures)
                }
            }
        }
        return waits.values.minOf { it.left(now) }
    }
}
