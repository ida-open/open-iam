package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WaitingProcesses
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.ActivityBarrier
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.LoadRejections
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import io.github.pt9912.openiam.blf.model.TenantRun
import io.github.pt9912.openiam.blf.model.provisioningBackoff
import io.github.pt9912.openiam.blf.model.loadRejection
import io.github.pt9912.openiam.blf.model.loadRejectionAuditUnavailable
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

/**
 * `EVENT_PROCESSING` ohne Messaging-Adapter (SPEC-492 Nr. 3 a), Nr. 5, Nr. 6): Je offener Zeile der Outbox setzt eine
 * eigene Transaktion `handledAt` und ruft [waiting]; ohne Prozesskern setzt sie allein `handledAt`. Ist [brokerBound]
 * wahr, hat die Arbeit keine Wirkung.
 *
 * Die Transaktion sperrt den Rechtezähler geteilt, dann den Mandantensatz geteilt (SPEC-386 Nr. 6). `markHandled` ist
 * ihr Compare-and-Set und steht vor [waiting]: Liefert es `false`, hat ein anderer Lauf die Zeile verarbeitet, und
 * dieser wirkt nicht.
 *
 * Scheitert eine Zeile, bleibt sie offen; dieses Replikat versucht sie nach dem Backoff nach SPEC-166 erneut und
 * verarbeitet die übrigen weiter. Der Vermerk steht allein im Speicher: Nach einem Neustart ist die Zeile sofort
 * fällig. Eine Ausnahme der Datenhaltung ohne Konflikt endet dagegen für den Mandanten mit `PERSISTENCE_UNAVAILABLE`.
 */
class EventProcessing(
    private val unitOfWork: UnitOfWork,
    private val tenants: TenantRegistry,
    private val counters: CounterStore,
    private val outbox: OutboxStore,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val initialized: () -> Boolean,
    private val brokerBound: Boolean,
    private val waiting: WaitingProcesses?,
    private val groupSize: Int = RuleActivationWork.DEFAULT_GROUP_SIZE,
    private val random: Random = Random.Default,
    observability: ObservabilityPort? = null,
) : BackgroundWorkPort {
    private val frameworkLog = FrameworkLog(observability, clock, EventProcessing::class.java.name)
    private val barrier = ActivityBarrier(frameworkLog)
    private val tenantRun = TenantRun(frameworkLog, clock, "blf.work.tenant.failed")

    private class Failure(val attempts: Int, val retryAt: Instant)

    private val failures = ConcurrentHashMap<TenantId, ConcurrentHashMap<UUID, Failure>>()

    init {
        RuleActivationWork.validateGroupSize(groupSize)
    }

    override fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        barrier.check(work.name, scope)
        if (work != BackgroundWork.EVENT_PROCESSING) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Arbeit $work")
        }
        if (scope == WorkScope.Installation) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Geltungsraum INSTALLATION")
        }
        if (brokerBound) return NOTHING
        return if (scope is WorkScope.Tenant) {
            tenantRun.one("EVENT_PROCESSING", scope.tenantId) { available { runTenant(it, unknownIsError = true) } }
        } else allTenants()
    }

    private fun allTenants(): WorkResult {
        val listed = available { execute(TransactionScope.Installation) { tenants.list(it, TenantState.ACTIVE) } }
        return tenantRun.all("EVENT_PROCESSING", listed.map { it.tenantId }) { tenantId ->
            available { runTenant(tenantId, unknownIsError = false) }
        }
    }

    private fun runTenant(tenantId: TenantId, unknownIsError: Boolean): WorkResult {
        val failed = failures.getOrPut(tenantId) { ConcurrentHashMap() }
        val due = due(tenantId, failed, unknownIsError) ?: return NOTHING
        var processed = 0
        for (entry in due.take(groupSize)) {
            if (!initialized()) return WorkResult(processed, false)
            when (attempt(tenantId, entry, failed)) {
                Outcome.HANDLED -> processed++
                Outcome.WITHOUT_EFFECT -> Unit
                Outcome.RESTING -> return WorkResult(processed, false)
            }
        }
        return WorkResult(processed, due.size > groupSize)
    }

    /**
     * Die fälligen offenen Zeilen, älteste zuerst, höchstens eine über der Gruppe; `null`, wenn der Mandant ruht. Die
     * Lesung ist um die Zahl der gescheiterten Zeilen größer, damit sie spätere Zeilen nicht verdecken.
     */
    private fun due(
        tenantId: TenantId, failed: ConcurrentHashMap<UUID, Failure>, unknownIsError: Boolean,
    ): List<OutboxEntry>? {
        val limit = (groupSize.toLong() + failed.size + 1).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        val open = execute(TransactionScope.Tenant(tenantId)) { tx ->
            val state = tenants.find(tx, tenantId, LockMode.NONE)?.state
            if (unknownIsError && (state == null || state == TenantState.DELETED)) {
                throw BlfException(ErrorCode.TENANT_UNKNOWN)
            }
            if (state == TenantState.ACTIVE) outbox.unhandled(tx, tenantId, limit) else null
        } ?: return null
        if (open.size < limit) failed.keys.retainAll(open.mapTo(HashSet()) { it.eventId })
        val now = clock.now()
        return open.filter { entry -> failed[entry.eventId]?.let { now >= it.retryAt } ?: true }.take(groupSize + 1)
    }

    private enum class Outcome { HANDLED, WITHOUT_EFFECT, RESTING }

    private fun attempt(
        tenantId: TenantId, entry: OutboxEntry, failed: ConcurrentHashMap<UUID, Failure>,
    ): Outcome = LoadRejections.within {
        try {
            handle(tenantId, entry).also { failed.remove(entry.eventId) }
        } catch (failure: TransactionFailed) {
            if (failure.kind != TransactionFailed.Kind.CONFLICT) throw failure
            postpone(tenantId, entry, failed, failure)
        } catch (failure: RuntimeException) {
            postpone(tenantId, entry, failed, failure)
            if (failure is RejectedRulePackageLoad && LoadRejections.noted(failure)) {
                auditRejection(tenantId, entry, failure)
            }
            Outcome.WITHOUT_EFFECT
        }
    }

    private fun handle(tenantId: TenantId, entry: OutboxEntry): Outcome =
        execute(TransactionScope.Tenant(tenantId)) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            when {
                tenants.find(tx, tenantId, LockMode.SHARED)?.state != TenantState.ACTIVE -> Outcome.RESTING
                !outbox.markHandled(tx, tenantId, entry.eventId, clock.now()) -> Outcome.WITHOUT_EFFECT
                else -> {
                    waiting?.process(tx, tenantId, entry)
                    Outcome.HANDLED
                }
            }
        }

    private fun postpone(
        tenantId: TenantId, entry: OutboxEntry, failed: ConcurrentHashMap<UUID, Failure>, cause: RuntimeException,
    ): Outcome {
        val attempts = (failed[entry.eventId]?.attempts ?: 0) + 1
        failed[entry.eventId] = Failure(attempts, clock.now().plus(provisioningBackoff(attempts, random)))
        val reason = (cause as? BlfException)?.code?.name ?: cause.javaClass.simpleName
        LOG.log(System.Logger.Level.WARNING, "Ereignis {0} des Mandanten {1} nicht verarbeitet, Versuch {2}: {3}",
            entry.eventId.toString(), tenantId.value, attempts.toString(), reason)
        return Outcome.WITHOUT_EFFECT
    }

    /** `RULE_PACKAGE_CHANGE` mit `REJECTED` je gescheitertem Versuch, in eigener Transaktion (SPEC-041 i)). */
    private fun auditRejection(tenantId: TenantId, entry: OutboxEntry, failure: RejectedRulePackageLoad) {
        val scope = TransactionScope.Tenant(tenantId)
        val correlation = (JsonReader.read(entry.body.decodeToString()) as Map<*, *>)["correlationId"] as String
        val event = failure.rejectedStand.loadRejection(
            tenantId, correlation, failure.code, clock.now(), UUID.randomUUID(),
        )
        try {
            execute(scope) { tx ->
                counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
                audit.append(tx, scope, listOf(event))
            }
        } catch (_: RuntimeException) {
            loadRejectionAuditUnavailable(failure.code)
        }
    }

    private fun <T> available(work: () -> T): T = try {
        work()
    } catch (_: TransactionFailed) {
        throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
    }

    private fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        repeat(ObjectComponent.TRANSACTION_MAX_ATTEMPTS - 1) {
            try {
                return unitOfWork.execute(scope, work)
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT) throw failure
            }
        }
        return unitOfWork.execute(scope, work)
    }

    private companion object {
        val NOTHING = WorkResult(0, false)
        val LOG: System.Logger = System.getLogger(EventProcessing::class.java.name)
    }
}
