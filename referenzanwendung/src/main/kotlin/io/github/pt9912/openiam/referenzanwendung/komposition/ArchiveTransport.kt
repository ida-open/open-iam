package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.DeletionArchiveDelivery
import io.github.pt9912.openiam.iam.identity.MarkArchiveDelivery
import java.time.Duration
import java.time.Instant
import kotlin.random.Random

/**
 * Der Start liest den vollständigen Rückstand; der lokale Worker liefert nach READY unabhängig vom Anlass. Zwischen zwei
 * Läufen wartet er mit [pause], das eine Unterbrechung als `InterruptedException` meldet.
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
    private var running: Thread? = null
    private var registration: Registration? = null

    @Volatile
    private var stopped = false

    /** Zählt im gemeinsamen Lesestand auch ausstehende Löschprotokolleinträge beendeter Mandanten. */
    fun pendingCount(): Long = work.execute(TransactionScope.Installation) { tx ->
        tenants.list(tx, null).fold(0L) { total, tenant ->
            Math.addExact(total, Math.addExact(deletion.count(tx, tenant.tenantId), marks.count(tx, tenant.tenantId)))
        }
    }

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

    /** Je begrenzter Seite wird pro Mandant mindestens einmal versucht; kein Fehler entfernt den unerledigten Eintrag. */
    private fun cycle(): Cycle {
        val ids = work.execute(TransactionScope.Installation) { tx -> tenants.list(tx, null).map { it.tenantId } }
        var delivered = false
        var failed = false
        for (tenantId in ids) {
            if (stopped) break
            val deletionResult = runCatching { deletion.deliver(tenantId, PAGE_SIZE) }
            val markResult = runCatching { marks.deliver(tenantId, PAGE_SIZE) }
            failed = failed || deletionResult.isFailure || markResult.isFailure
            delivered = delivered || deletionResult.getOrDefault(false) || markResult.getOrDefault(false)
        }
        return Cycle(delivered, failed)
    }

    private fun loop() {
        var attempts = 0
        while (!stopped) {
            val outcome = try {
                cycle()
            } catch (failure: RuntimeException) {
                Cycle(delivered = false, failed = true)
            }
            val delay = if (outcome.failed) {
                attempts = minOf(attempts + 1, BACKOFF_EXPONENT_LIMIT)
                reportBacklog()
                backoff(attempts)
            } else {
                attempts = 0
                if (outcome.delivered) continue
                IDLE_WAIT
            }
            try {
                pause(delay)
            } catch (interrupted: InterruptedException) {
                Thread.currentThread().interrupt()
                return
            }
        }
    }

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

    @Synchronized
    override fun close() {
        stopped = true
        running?.interrupt()
        running?.join()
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
        val INITIAL_BACKOFF = Duration.ofSeconds(2)
        val MAX_BACKOFF = Duration.ofSeconds(300)

        fun age(at: Instant?, now: Instant): Double {
            val duration = at?.let { Duration.between(it, now) } ?: Duration.ZERO
            return maxOf(0.0, duration.seconds + duration.nano / 1_000_000_000.0)
        }
    }
}
