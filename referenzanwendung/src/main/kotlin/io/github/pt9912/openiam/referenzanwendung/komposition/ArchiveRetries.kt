package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.TenantId
import java.time.Duration
import java.time.Instant

/** Art der Ablage mit eigenem Rückstand. */
internal enum class ArchiveKind { DELETION, MARK }

/** Ein eigener Rückstand: Mandant und Art; ohne [tenantId] die Einträge der Installation (SPEC-411 Nr. 1 und 2). */
internal data class ArchiveQueue(val tenantId: TenantId?, val kind: ArchiveKind)

/**
 * Backoff je [ArchiveQueue] (SPEC-411 Nr. 2): Ein Fehlschlag verschiebt allein die nächste Wiederholung seines
 * Rückstands, ein Erfolg setzt allein den eigenen zurück. [backoff] nennt die Wartezeit des n-ten Fehlschlags in Folge.
 */
internal class ArchiveRetries(private val backoff: (Int) -> Duration) {
    private class Retry(val attempts: Int, val at: Instant)

    private val retries = mutableMapOf<ArchiveQueue, Retry>()

    fun due(queue: ArchiveQueue, now: Instant): Boolean = retries[queue]?.at?.isAfter(now) != true

    fun failed(queue: ArchiveQueue, now: Instant) {
        val attempts = minOf((retries[queue]?.attempts ?: 0) + 1, MAX_COUNTED_ATTEMPTS)
        retries[queue] = Retry(attempts, now.plus(backoff(attempts)))
    }

    fun succeeded(queue: ArchiveQueue) {
        retries -= queue
    }

    /** Vergisst Rückstände, die nicht mehr geführt sind. */
    fun retain(queues: Collection<ArchiveQueue>) {
        retries.keys.retainAll(queues.toSet())
    }

    /** Zeit bis zur nächsten Wiederholung; `null` ohne wartenden Rückstand. */
    fun untilNext(now: Instant): Duration? = retries.values.minOfOrNull { it.at }?.let { Duration.between(now, it) }

    private companion object {
        const val MAX_COUNTED_ATTEMPTS = 30
    }
}
