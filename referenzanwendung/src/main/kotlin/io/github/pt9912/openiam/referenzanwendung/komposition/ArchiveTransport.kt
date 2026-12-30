package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.DeletionArchiveDelivery
import io.github.pt9912.openiam.iam.identity.MarkArchiveDelivery
import java.time.Duration
import java.time.Instant
import kotlin.random.Random

/** Liest die vollständigen Rückstände einschließlich gelöschter Mandanten auch ohne angebundene Ablage. */
internal fun pendingArchiveCount(
    work: UnitOfWork,
    tenants: TenantRegistry,
    deletions: (Transaction, TenantId) -> Long,
    marks: (Transaction, TenantId) -> Long,
): Long = work.execute(TransactionScope.Installation) { tx ->
    tenants.list(tx, null).fold(0L) { total, tenant ->
        Math.addExact(total, Math.addExact(deletions(tx, tenant.tenantId), marks(tx, tenant.tenantId)))
    }
}

/**
 * Der Start liest den vollständigen Rückstand; der lokale Worker liefert nach READY unabhängig vom Anlass. Zwischen
 * zwei Läufen wartet er mit [pause], das eine Unterbrechung als `InterruptedException` meldet.
 */
internal class ArchiveTransport(
    private val work: UnitOfWork,
    private val tenants: TenantRegistry,
    private val deletion: DeletionArchiveDelivery,
    private val marks: MarkArchiveDelivery,
    private val clock: Clock,
    private val observer: ObservabilityPort?,
    private val random: Random = Random.Default,
    private val pause: (Duration) -> Unit = { Thread.sleep(it) },
) : AutoCloseable {
    private val retries = ArchiveRetries(::backoff)
    private var running: Thread? = null
    private var registration: Registration? = null

    @Volatile
    private var stopped = false

    /** Zählt im gemeinsamen Lesestand auch ausstehende Löschprotokolleinträge beendeter Mandanten. */
    fun pendingCount(): Long = pendingArchiveCount(work, tenants, deletion::count, marks::count)

    /** Der Abruf liest die ältesten Einträge unabhängig vom Zustand des Transportworkers. */
    fun pendingAges(): List<Sample> = work.execute(TransactionScope.Installation) { tx ->
        val ids = tenants.list(tx, null).map { it.tenantId }
        val now = clock.now()
        listOf(Sample(age(ids.mapNotNull { deletion.oldest(tx, it) }.minOrNull(), now), mapOf("kind" to "deletion")),
            Sample(age(ids.mapNotNull { marks.oldest(tx, it) }.minOrNull(), now), mapOf("kind" to "mark")))
    }

    @Synchronized
    fun start() {
        check(running == null)
        stopped = false
        registration = observer?.gauge("blf.archive.pending.age", ::pendingAges)
        running = Thread(::loop, "archive-delivery").apply {
            isDaemon = true
            start()
        }
    }

    /**
     * Versucht jeden fälligen Rückstand einmal mit einer begrenzten Seite. Ein Fehler lässt den Eintrag stehen und
     * verschiebt allein die Wiederholung seines Rückstands.
     */
    private fun cycle(): Cycle {
        val ids = work.execute(TransactionScope.Installation) { tx -> tenants.list(tx, null).map { it.tenantId } }
        val queues = ids.flatMap { id -> ArchiveKind.entries.map { ArchiveQueue(id, it) to id } }
        retries.retain(queues.map { it.first })
        var delivered = false
        var failed = false
        for ((queue, tenantId) in queues) {
            if (stopped) break
            if (!retries.due(queue, clock.now())) continue
            runCatching { deliver(queue.kind, tenantId) }.onSuccess {
                retries.succeeded(queue)
                delivered = delivered || it
            }.onFailure {
                retries.failed(queue, clock.now())
                failed = true
            }
        }
        return Cycle(delivered, failed)
    }

    private fun deliver(kind: ArchiveKind, tenantId: TenantId): Boolean = when (kind) {
        ArchiveKind.DELETION -> deletion.deliver(tenantId, PAGE_SIZE)
        ArchiveKind.MARK -> marks.deliver(tenantId, PAGE_SIZE)
    }

    /** Ohne lesbare Mandantenliste wartet der ganze Lauf; sonst endet das Warten spätestens mit dem Leerlauf. */
    private fun loop() {
        var unreadable = 0
        while (!stopped) {
            val outcome = try {
                cycle().also { unreadable = 0 }
            } catch (failure: RuntimeException) {
                unreadable = minOf(unreadable + 1, BACKOFF_EXPONENT_LIMIT)
                null
            }
            if (outcome == null || outcome.failed) reportBacklog()
            if (outcome?.delivered == true) continue
            try {
                pause(if (outcome == null) backoff(unreadable) else idle())
            } catch (interrupted: InterruptedException) {
                Thread.currentThread().interrupt()
                return
            }
        }
    }

    private fun idle(): Duration =
        minOf(IDLE_WAIT, retries.untilNext(clock.now()) ?: IDLE_WAIT).coerceAtLeast(SHORTEST_WAIT)

    private fun reportBacklog() {
        val port = observer ?: return
        val samples = runCatching { pendingAges() }.getOrNull().orEmpty()
        if (samples.any { it.value > WARNING_AGE_SECONDS }) {
            port.log(LogEntry(LogLevel.WARN, clock.now(), "Archive delivery pending"))
        }
    }

    internal fun backoff(attempt: Int): Duration {
        val base = (INITIAL_BACKOFF.toMillis() * (1L shl (attempt - 1).coerceIn(0, BACKOFF_EXPONENT_LIMIT)))
            .coerceAtMost(MAX_BACKOFF.toMillis())
        val jittered = (base * (1.0 + random.nextDouble(-0.2, 0.2))).toLong()
        return Duration.ofMillis(jittered.coerceAtMost(MAX_BACKOFF.toMillis()))
    }

    /** Beginnt keine weitere Lieferung; eine laufende endet ohne Unterbrechung, spätestens mit [close]. */
    fun stopAccepting() {
        stopped = true
    }

    /**
     * Beendet den Transport und wartet auf seinen Faden. Eine Unterbrechung des aufrufenden Fadens beendet allein das
     * Warten; sein Unterbrechungszeichen bleibt gesetzt.
     */
    @Synchronized
    override fun close() {
        stopped = true
        running?.interrupt()
        try {
            running?.join()
        } catch (interrupted: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        running = null
        registration?.unregister()
        registration = null
    }

    private data class Cycle(val delivered: Boolean, val failed: Boolean)

    private companion object {
        const val PAGE_SIZE = 200
        const val WARNING_AGE_SECONDS = 300.0
        const val BACKOFF_EXPONENT_LIMIT = 30
        val IDLE_WAIT = Duration.ofSeconds(1)
        val SHORTEST_WAIT = Duration.ofMillis(1)
        val INITIAL_BACKOFF = Duration.ofSeconds(2)
        val MAX_BACKOFF = Duration.ofSeconds(300)

        fun age(at: Instant?, now: Instant): Double {
            val duration = at?.let { Duration.between(it, now) } ?: Duration.ZERO
            return maxOf(0.0, duration.seconds + duration.nano / 1_000_000_000.0)
        }
    }
}
