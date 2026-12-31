package io.github.pt9912.openiam.blf.process.adapter.driving

import io.github.pt9912.openiam.blf.api.BackgroundWork
import java.time.Duration

/**
 * Takt der Arbeiten eines Workers für alle seine Fäden, je Arbeit mit ihrem Abstand aus [intervals] ab dem Beginn ihres
 * letzten Aufrufs. Eine Arbeit in [parallel] beginnt nach ihrem Abstand auch neben ihren laufenden Aufrufen, jede
 * andere erst nach dem Ende des laufenden. Mit Rest ist eine Arbeit sofort wieder fällig, nach dem n-ten Scheitern in
 * Folge nach [backoff] von n ab dem Ende des Aufrufs, höchstens nach ihrem Abstand (SPEC-486 Nr. 1 b)). Keine Arbeit
 * ändert die Fälligkeit einer anderen; unter mehreren fälligen beginnt die, deren letzter Aufruf am längsten
 * zurückliegt.
 *
 * Ein Aufruf, der vor einem Scheitern derselben Arbeit begann, verkürzt mit seinem Erfolg die Wartezeit nicht und zählt
 * mit seinem eigenen Scheitern nicht als weitere Wiederholung.
 *
 * Kopplung: [WorkThreads] ruft jede Funktion unter seiner Sperre. Zeitpunkte sind Werte von `System.nanoTime`.
 */
internal class WorkRounds(
    intervals: Map<BackgroundWork, Duration>,
    private val parallel: Set<BackgroundWork>,
    private val allowed: (BackgroundWork) -> Boolean = { true },
    private val backoff: (Long) -> Duration,
) {
    /** Ein begonnener Aufruf; [sequence] ordnet ihn unter allen begonnenen. */
    class Call(val work: BackgroundWork, val sequence: Long)

    private class Pace(val interval: Duration) {
        /** Zeitpunkt der nächsten Fälligkeit; `null` vor dem ersten Aufruf. */
        var due: Long? = null
        var replacement: Long? = null
        var running = 0
        var lastCall = 0L
        var failures = 0L

        /** Letzter Aufruf aller Arbeiten, der beim letzten Scheitern dieser schon begonnen hatte. */
        var begunAtFailure = 0L

        fun left(now: Long): Long = due?.let { it - now } ?: 0
    }

    private val paces = intervals.mapValues { Pace(it.value) }
    private var sequence = 0L

    /** Beginnt zum Zeitpunkt [now] die nächste fällige Arbeit; `null`, wenn keine beginnen kann. */
    fun begin(now: Long): Call? {
        val (work, pace) = paces.entries.filter { free(it.key, it.value) && it.value.left(now) <= 0 }
            .minByOrNull { it.value.lastCall } ?: return null
        pace.replacement = null
        pace.running++
        pace.lastCall = ++sequence
        pace.due = now + pace.interval.toNanos()
        return Call(work, sequence)
    }

    /** Bucht das Ende von [call] zum Zeitpunkt [now]: ob ein Rest bleibt, `null` nach einem gescheiterten Aufruf. */
    fun finish(call: Call, rest: Boolean?, now: Long, replace: Boolean = false) {
        val pace = paces.getValue(call.work)
        pace.running--
        val sinceFailure = call.sequence > pace.begunAtFailure
        if (rest == null) {
            if (sinceFailure) pace.failures++
            pace.begunAtFailure = sequence
            val delay = if (replace) pace.interval else minOf(backoff(pace.failures), pace.interval)
            if (replace) pace.replacement = now + pace.interval.toNanos()
            pace.due = now + maxOf(delay.toNanos(), pace.replacement?.minus(now) ?: 0L)
        } else if (sinceFailure) {
            pace.failures = 0
            if (rest) pace.due = now
        }
    }

    /** Nanosekunden ab [now], bis ohne das Ende eines laufenden Aufrufs die nächste Arbeit beginnen kann. */
    fun wait(now: Long): Long =
        paces.entries.filter { free(it.key, it.value) }.minOfOrNull { it.value.left(now) } ?: Long.MAX_VALUE

    private fun free(work: BackgroundWork, pace: Pace) = allowed(work) && (pace.running == 0 || work in parallel)
}
