package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.ActivityBarrier
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.StoreAnswers
import io.github.pt9912.openiam.blf.model.TenantRun
import io.github.pt9912.openiam.blf.model.checked
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** Holt Änderungen nach, deren Outbox-Ereignis nicht mehr wirken kann (SPEC-402 Nr. 3 c), SPEC-486). */
class RecalculationCatchup(
    private val unitOfWork: UnitOfWork,
    private val tenants: TenantRegistry,
    private val counters: CounterStore,
    jobs: RecalculationStore,
    private val outbox: OutboxStore,
    objects: ObjectStoreReads,
    private val scheduler: RecalculationScheduler,
    private val clock: Clock,
    private val initialized: () -> Boolean,
    private val retention: Duration,
    private val groupSize: Int = RuleActivationWork.DEFAULT_GROUP_SIZE,
    private val objectType: (Transaction, TenantId, UUID) -> String? = objects::typeOf,
    observability: ObservabilityPort? = null,
) : BackgroundWorkPort {
    private val frameworkLog = FrameworkLog(observability, clock, RecalculationCatchup::class.java.name)
    private val barrier = ActivityBarrier(frameworkLog)
    private val tenantRun = TenantRun(frameworkLog, clock, "blf.work.tenant.failed")

    private val jobs = jobs.checked()
    private val objects = objects.checked()

    init {
        RuleActivationWork.validateGroupSize(groupSize)
    }

    override fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        barrier.check(work.name, scope)
        if (work != BackgroundWork.RECALCULATION_CATCHUP) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Arbeit $work")
        }
        return when (scope) {
            is WorkScope.Tenant -> tenantRun.one("RECALCULATION_CATCHUP", scope.tenantId) {
                runTenant(it, unknownIsError = true)
            }
            WorkScope.AllTenants -> allTenants()
            WorkScope.Installation ->
                throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED, "Geltungsraum INSTALLATION")
        }
    }

    private fun allTenants(): WorkResult {
        val listed = execute(TransactionScope.Installation) { tenants.list(it, TenantState.ACTIVE) }
        return tenantRun.all("RECALCULATION_CATCHUP", listed.map { it.tenantId }) { tenantId ->
            runTenant(tenantId, unknownIsError = false)
        }
    }

    private fun runTenant(tenantId: TenantId, unknownIsError: Boolean): WorkResult =
        execute(TransactionScope.Tenant(tenantId)) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            // Der Mandantensatz serialisiert die Gruppe auch für offene Ursachen ohne Quellzeile.
            val tenant = tenants.find(tx, tenantId, LockMode.EXCLUSIVE)
            if (unknownIsError && (tenant == null || tenant.state == TenantState.DELETED)) {
                throw BlfException(ErrorCode.TENANT_UNKNOWN)
            }
            if (tenant?.state != TenantState.ACTIVE) return@execute WorkResult(0, false)
            val due = select(tx, tenantId, clock.now())
            val candidates = due.take(groupSize).map { input ->
                input to scheduler.catchupSourceType(tx, tenantId, input, objectType)
            }
            val processed = candidates
                .sortedWith(compareBy({ it.second }, { it.first.objectId.toString() }))
                .count { (input, type) -> scheduler.catchUp(tx, tenantId, input, objects, type) }
            WorkResult(processed, due.size > groupSize)
        }

    /**
     * Ein Arbeitselement bindet alle Eingaben derselben Änderung in einem Commit. Eine Seite, die zu einem Cursor
     * zurückkehrt, ist vertragswidrig (SPEC-441 Nr. 1 a)).
     */
    private fun select(tx: Transaction, tenantId: TenantId, now: Instant): List<OpenInputCause> {
        val due = mutableListOf<OpenInputCause>()
        var after: OpenInputCause? = null
        val cursors = hashSetOf(after)
        var previous: UUID? = null
        do {
            val page = jobs.unattachedCauses(tx, tenantId, after, groupSize)
            for (input in page) {
                if (input.changeId == previous) continue
                previous = input.changeId
                if (expired(tx, tenantId, input.eventId, now)) {
                    due += input
                    if (due.size > groupSize) return due
                }
            }
            after = page.lastOrNull()
            StoreAnswers.require(after == null || cursors.add(after))
        } while (page.size == groupSize)
        return due
    }

    private fun expired(tx: Transaction, tenantId: TenantId, eventId: UUID?, now: Instant): Boolean {
        val trace = eventId?.let { outbox.trace(tx, tenantId, it) } ?: return true
        return trace.sentAt?.let { now >= it.plus(retention) } ?: false
    }

    private fun <T> execute(scope: TransactionScope, action: (Transaction) -> T): T {
        val maximum = ObjectComponent.TRANSACTION_MAX_ATTEMPTS
        repeat(maximum) { attempt ->
            try {
                return unitOfWork.execute(scope, action)
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT || attempt + 1 == maximum) {
                    throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
                }
            }
        }
        error("Die Anzahl der Transaktionsversuche ist positiv")
    }
}
