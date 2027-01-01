package io.github.pt9912.openiam.blf.security.rejection

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.IssuerRejectionPort
import io.github.pt9912.openiam.blf.api.IssuerRejectionSummary
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.ActivityBarrier
import io.github.pt9912.openiam.blf.model.FrameworkLog
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** Installationsweite Einstellungen nach SPEC-533 und SPEC-534. */
data class RejectionLimits(val limit: Long, val window: Duration = Duration.ofHours(1)) {
    constructor(limit: Int = 100, window: Duration = Duration.ofHours(1)) : this(limit.toLong(), window)

    init {
        if (limit < 1) invalid("ISSUER_REJECTION_LIMIT")
        if (window <= Duration.ZERO) invalid("ISSUER_REJECTION_WINDOW")
    }

    private fun invalid(name: String): Nothing =
        throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = name)
}

/**
 * Erfassung und Sammelarbeit nach SPEC-352 Nr. 7. Die Transaktion sperrt zuerst den Aussteller und beim Anfügen
 * zuletzt den Kettenkopf. Die Metrik zählt die Abweisung nach erfolgreichem Commit.
 */
class IssuerRejections(
    private val unit: UnitOfWork,
    records: RecordStore,
    private val audit: AuditWriter,
    private val installationId: String?,
    private val clock: Clock,
    private val initialized: () -> Boolean,
    private val limits: RejectionLimits = RejectionLimits(),
    private val groupSize: Int = 500,
    observability: ObservabilityPort? = null,
) : IssuerRejectionPort, BackgroundWorkPort {
    private val counters = RejectionCounters(records)
    private val log = FrameworkLog(observability, clock, IssuerRejections::class.java.name)
    private val barrier = ActivityBarrier(log)
    private val installation = TransactionScope.Installation

    init {
        if (groupSize < 1) {
            throw InitializationFailed(
                ErrorCode.EVENT_CONFIGURATION_INVALID, parameter = "EVENT_CAUSES_CLEANUP_BATCH_SIZE",
            )
        }
    }

    override fun record(issuer: String, principalId: String, tenantId: TenantId?, correlationId: String) {
        requireReady()
        barrier.check("IssuerRejectionPort.record", installation)
        capture(issuer, "ISSUER") { id, now ->
            AuditEventDraft(
                tenantId = null, installationId = id, auditId = UUID.randomUUID(), actor = Actor(issuer, principalId),
                action = "ISSUER_TENANT_REJECTED",
                objectRef = ObjectRef("TENANT", null, tenantId?.value.orEmpty(), null),
                occurredAt = now, correlationId = correlationId, outcome = "REJECTED",
                reasonCode = ErrorCode.ACCESS_DENIED.name,
            )
        }
    }

    /** Der Weg bestimmt die Metrik, der Aussteller den gemeinsamen Zähler. */
    internal fun capture(issuer: String, path: String, event: (String, Instant) -> AuditEventDraft) {
        val id = ready()
        execute { tx ->
            val previous = counters.lock(tx, issuer)
            val now = clock.now()
            val active = previous?.takeIf { !it.closed && now < it.end }
            val next = (active ?: newWindow(previous, now)).increment(now)
            val events = buildList {
                if (active == null) previous?.excess?.let { add(summary(id, issuer, now, it)) }
                if (next.excess == null) add(event(id, now))
            }
            counters.save(tx, issuer, next, insert = previous == null)
            if (events.isNotEmpty()) audit.append(tx, installation, events)
        }
        log.count("blf.issuer.rejections", mapOf("issuer" to issuer, "path" to path))
    }

    private fun newWindow(previous: RejectionCounter?, now: Instant): RejectionCounter {
        val start = maxOf(now, previous?.end ?: now)
        return RejectionCounter(start, start.plus(limits.window), limits.limit)
    }

    override fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult {
        requireReady()
        barrier.check(work.name, scope)
        val id = ready()
        if (work != BackgroundWork.ISSUER_REJECTION_SUMMARY || scope != WorkScope.Installation) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        val candidates = execute { counters.due(it, clock.now(), groupSize) }
        val processed = candidates.count { issuer -> execute { tx -> collect(tx, id, issuer) } }
        return WorkResult(processed, execute { counters.due(it, clock.now(), 1).isNotEmpty() })
    }

    private fun collect(tx: Transaction, id: String, issuer: String): Boolean {
        val counter = counters.lock(tx, issuer) ?: return false
        val now = clock.now()
        val excess = counter.excess ?: return false
        if (now < counter.end) return false
        counters.save(tx, issuer, counter.copy(excess = null), insert = false)
        audit.append(tx, installation, listOf(summary(id, issuer, now, excess)))
        return true
    }

    private fun summary(id: String, issuer: String, now: Instant, excess: IssuerRejectionSummary) = AuditEventDraft(
        tenantId = null, installationId = id, auditId = UUID.randomUUID(),
        actor = Actor("system", "issuer-rejection-summary"), action = "ISSUER_REJECTION_SUMMARY",
        objectRef = ObjectRef("ISSUER", null, issuer, null), occurredAt = now,
        correlationId = UUID.randomUUID().toString(),
        outcome = "REJECTED", rejectionSummary = excess,
    )

    private fun requireReady() {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
    }

    private fun ready(): String {
        requireReady()
        return installationId ?: throw BlfException(ErrorCode.INSTALLATION_CONFIGURATION_INVALID)
    }

    private fun unavailable(failure: RuntimeException): Nothing {
        val code = ErrorCode.PERSISTENCE_UNAVAILABLE
        log.log(
            LogLevel.ERROR, "Ausstellerabweisung konnte nicht erfasst werden",
            FrameworkLog.scopeFields(installation) + ("code" to code.name),
        )
        throw BlfException(code).also { it.initCause(failure) }
    }

    private fun <T> execute(work: (Transaction) -> T): T {
        repeat(TRANSACTION_MAX_ATTEMPTS) { attempt ->
            try {
                return unit.execute(installation, work)
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT || attempt + 1 == TRANSACTION_MAX_ATTEMPTS) {
                    unavailable(failure)
                }
            } catch (failure: RuntimeException) {
                unavailable(failure)
            }
        }
        error("Keine Transaktionsversuche")
    }

    private companion object {
        const val TRANSACTION_MAX_ATTEMPTS = 5
    }
}
