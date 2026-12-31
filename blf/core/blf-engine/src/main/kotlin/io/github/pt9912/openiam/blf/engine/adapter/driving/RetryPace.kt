package io.github.pt9912.openiam.blf.engine.adapter.driving

import io.github.pt9912.openiam.blf.model.provisioningBackoff
import java.time.Duration
import kotlin.random.Random

/**
 * Wartezeit einer Arbeit über alle Fäden (SPEC-486 Nr. 1 b)). Aufrufe, die vor einem Fehler begannen,
 * verkürzen dessen Wartezeit nicht. Nur das Nachholen hat auch im Erfolgsfall einen festen Abstand.
 */
internal class RetryPace(
    private val interval: Duration,
    private val now: () -> Long = System::nanoTime,
    private val random: Random = Random.Default,
) {
    private var sequence = 0L
    private var begunAtFailure = 0L
    private var failures = 0
    private var due: Long? = null
    private var replacement: Long? = null

    /** [RecalculationWorker.start] setzt den Takt vor dem ersten Faden zurück. */
    fun reset() {
        failures = 0
        due = null
        replacement = null
    }

    /** Liefert die Nummer des Aufrufs, wenn er jetzt beginnen darf. */
    @Synchronized
    fun begin(periodic: Boolean): Long? {
        val start = now()
        if (due?.let { it - start > 0 } == true) return null
        replacement = null
        due = if (periodic) start + interval.toNanos() else null
        return ++sequence
    }

    /** Ein fehlendes Ergebnis setzt den nächsten Versuch ab Aufrufende an, bei Fadenwechsel nach dem Abstand. */
    @Synchronized
    fun finish(call: Long, more: Boolean?, replace: Boolean = false) {
        if (more == null) {
            if (call > begunAtFailure) failures++
            begunAtFailure = sequence
            val delay = if (replace) interval else minOf(interval, provisioningBackoff(failures, random))
            val end = now()
            if (replace) replacement = end + interval.toNanos()
            due = end + maxOf(delay.toNanos(), replacement?.minus(end) ?: 0L)
        } else if (call > begunAtFailure) {
            failures = 0
            if (more) due = null
        }
    }

    /** Verkürzt den Leerlauf auf die Zeit bis zur Wiederholung. */
    @Synchronized
    fun shorten(wait: Duration): Duration {
        if (failures == 0) return wait
        val left = due?.minus(now()) ?: return wait
        return minOf(wait, Duration.ofNanos(left.coerceAtLeast(0)))
    }
}
