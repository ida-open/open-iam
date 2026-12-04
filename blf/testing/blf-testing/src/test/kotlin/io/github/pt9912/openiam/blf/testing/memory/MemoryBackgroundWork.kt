package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.testing.BackgroundWorkFixture
import io.github.pt9912.openiam.blf.testing.ProcessedUnit

private const val GROUP_SIZE = 3
private const val RACE_WINDOW_MILLIS = 150L

/**
 * `BackgroundWorkPort` im Speicher mit der Fixture dahinter (SPEC-486). Das Double führt die Arbeit des Kerns außer
 * den Arbeiten der Prozess-Engine (`blf-process`); eine Einheit ist ein Eintrag, den ein Aufruf bearbeitet. Im
 * gesperrten Mandanten ruhen die Neuberechnung, ihr Nachholen und die Aktivierung (SPEC-301 Nr. 6 a)).
 */
class MemoryBackgroundWork(private val defect: EntryDefect?) : BackgroundWorkPort, BackgroundWorkFixture {
    override val ownedWork: Set<BackgroundWork> = setOf(
        BackgroundWork.RECALCULATION, BackgroundWork.RECALCULATION_CATCHUP, BackgroundWork.RULE_ACTIVATION,
        BackgroundWork.CLEANUP, BackgroundWork.EVENT_PROCESSING, BackgroundWork.EVENT_DELIVERY,
        BackgroundWork.AUDIT_CHECKPOINT, BackgroundWork.PSEUDONYMIZATION_RUN,
    )

    private val resting = setOf(
        BackgroundWork.RECALCULATION, BackgroundWork.RECALCULATION_CATCHUP, BackgroundWork.RULE_ACTIVATION,
    )
    private val tenants = LinkedHashMap<TenantId, TenantState>()
    private val units = HashMap<Pair<BackgroundWork, TenantId>, MutableList<String>>()
    private val done = HashMap<BackgroundWork, MutableList<ProcessedUnit>>()
    private val unavailable = HashSet<TenantId>()
    private var ready = true
    private var numbering = 0

    override fun groupSize(work: BackgroundWork): Int = GROUP_SIZE

    @Synchronized
    override fun tenant(tenantId: TenantId, state: TenantState) {
        tenants[tenantId] = state
    }

    @Synchronized
    override fun makeDue(work: BackgroundWork, tenantId: TenantId, count: Int) {
        repeat(count) { units.getOrPut(work to tenantId) { ArrayList() } += "unit-${numbering++}" }
    }

    @Synchronized
    override fun due(work: BackgroundWork, tenantId: TenantId): Int = units[work to tenantId]?.size ?: 0

    @Synchronized
    override fun processed(work: BackgroundWork): List<ProcessedUnit> = done[work].orEmpty().toList()

    @Synchronized
    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    @Synchronized
    override fun setUnavailable(tenantId: TenantId, unavailable: Boolean) {
        if (unavailable) this.unavailable += tenantId else this.unavailable -= tenantId
    }

    private fun refuse(code: ErrorCode): Nothing = throw BlfException(code)

    override fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult {
        val stateIsChecked = defect != EntryDefect.WORK_READY_UNCHECKED
        if (defect == EntryDefect.WORK_READY_AFTER_TENANT) checkTenant(scope)
        if (defect == EntryDefect.WORK_READY_AFTER_WORK) checkWork(work, scope)?.let { return it }
        if (stateIsChecked && !ready) refuse(ErrorCode.NOT_INITIALIZED)
        checkWork(work, scope)?.let { return it }
        return when (scope) {
            is WorkScope.Tenant -> tenantGroup(work, scope.tenantId)
            WorkScope.AllTenants -> allTenants(work)
            WorkScope.Installation -> WorkResult(0, false)
        }
    }

    private fun checkWork(work: BackgroundWork, scope: WorkScope): WorkResult? {
        if (work !in ownedWork) {
            if (defect == EntryDefect.WORK_FOREIGN_ACCEPTED) return WorkResult(0, false)
            refuse(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        val installationWork = work == BackgroundWork.AUDIT_CHECKPOINT
        val installationAllowed = if (defect == EntryDefect.WORK_SCOPE_UNCHECKED) true else installationWork
        val installationRefused = installationWork && defect == EntryDefect.WORK_INSTALLATION_REFUSED
        if (scope == WorkScope.Installation && (!installationAllowed || installationRefused)) {
            refuse(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        return null
    }

    @Synchronized
    private fun checkTenant(scope: WorkScope) {
        if (scope !is WorkScope.Tenant) return
        val state = tenants[scope.tenantId]
        val silent = (state == null && defect == EntryDefect.WORK_UNKNOWN_TENANT_SILENT) ||
            (state == TenantState.DELETED && defect == EntryDefect.WORK_DELETED_TENANT_SILENT)
        if (!silent && (state == null || state == TenantState.DELETED)) refuse(ErrorCode.TENANT_UNKNOWN)
    }

    private fun tenantGroup(work: BackgroundWork, tenantId: TenantId): WorkResult {
        checkTenant(WorkScope.Tenant(tenantId))
        return group(work, tenantId, tenantId)
    }

    private fun suspendedState(state: TenantState?) = state == TenantState.SUSPENDED ||
        (state == TenantState.DELETION_PENDING && defect != EntryDefect.WORK_DELETION_PENDING_PROCESSES)

    private fun group(work: BackgroundWork, tenantId: TenantId, context: TenantId): WorkResult {
        val taken: List<String>
        val more: Boolean
        synchronized(this) {
            if (tenantId in unavailable) refuse(ErrorCode.PERSISTENCE_UNAVAILABLE)
            val state = tenants[tenantId]
            if (suspendedState(state) && defect == EntryDefect.WORK_SUSPENDED_THROWS) refuse(ErrorCode.TENANT_SUSPENDED)
            val rests = defect == EntryDefect.WORK_SUSPENDED_STOPS_ALL || work in resting
            if (suspendedState(state) && rests && defect != EntryDefect.WORK_SUSPENDED_PROCESSES) {
                return WorkResult(0, false)
            }
            val list = units.getOrPut(work to tenantId) { ArrayList() }
            val size = when (defect) {
                EntryDefect.WORK_PROCESSES_ALL -> Int.MAX_VALUE
                EntryDefect.WORK_GROUP_SHORT -> GROUP_SIZE - 1
                EntryDefect.WORK_GROUP_PLUS_ONE -> GROUP_SIZE + 1
                else -> GROUP_SIZE
            }
            taken = list.take(size)
            if (defect != EntryDefect.WORK_NO_LEASE) list.removeAll(taken.toSet())
            more = moreAfter(list.size - if (defect == EntryDefect.WORK_NO_LEASE) taken.size else 0, taken.size)
        }
        if (defect == EntryDefect.WORK_NO_LEASE) Thread.sleep(RACE_WINDOW_MILLIS)
        var leaked = 0
        synchronized(this) {
            if (defect == EntryDefect.WORK_NO_LEASE) units[work to tenantId]?.removeAll(taken.toSet())
            done.getOrPut(work) { ArrayList() } += taken.map { ProcessedUnit(context, tenantId, it) }
            if (defect == EntryDefect.WORK_TENANT_SCOPE_LEAKS) leaked = leak(work, tenantId, taken.size)
        }
        return WorkResult(taken.size + leaked, more)
    }

    private fun moreAfter(left: Int, takenCount: Int): Boolean = when (defect) {
        EntryDefect.WORK_MORE_ALWAYS -> true
        EntryDefect.WORK_MORE_NEVER -> false
        EntryDefect.WORK_MORE_AT_EXACT_GROUP -> left > 0 || takenCount >= GROUP_SIZE
        else -> left > 0
    }

    /** Verletzung `WORK_TENANT_SCOPE_LEAKS`: bearbeitet bis zur Gruppengröße weitere Einheiten anderer Mandanten. */
    private fun leak(work: BackgroundWork, tenantId: TenantId, already: Int): Int {
        var leaked = 0
        for ((key, list) in units) {
            if (key.first != work || key.second == tenantId) continue
            while (list.isNotEmpty() && already + leaked < GROUP_SIZE) {
                done.getOrPut(work) { ArrayList() } += ProcessedUnit(tenantId, key.second, list.removeAt(0))
                leaked++
            }
        }
        return leaked
    }

    private class Totals(var processed: Int = 0, var more: Boolean = false, var failure: BlfException? = null)

    private fun tenantOrder(): List<Map.Entry<TenantId, TenantState>> = synchronized(this) {
        if (defect == EntryDefect.WORK_ALL_UNORDERED) tenants.entries.toList()
        else tenants.entries.sortedBy { it.key.value }
    }

    private fun allTenants(work: BackgroundWork): WorkResult {
        val totals = Totals()
        var context: TenantId? = null
        for ((id, state) in tenantOrder()) {
            if (state == TenantState.DELETED && defect != EntryDefect.WORK_ALL_PROCESSES_DELETED) continue
            val first = context ?: id
            context = first
            val outcome = processInAll(work, id, state, first)
            val failure = outcome.exceptionOrNull()
            if (failure is BlfException && failure.code == ErrorCode.PERSISTENCE_UNAVAILABLE) {
                if (defect == EntryDefect.WORK_ALL_STOPS_AT_FAILURE) throw failure
                totals.failure = failure
            } else if (add(totals, outcome.getOrThrow())) {
                break
            }
        }
        totals.failure?.takeIf { defect != EntryDefect.WORK_ALL_SWALLOWS_FAILURE }?.let { throw it }
        return WorkResult(totals.processed, totals.more)
    }

    private fun processInAll(
        work: BackgroundWork,
        id: TenantId,
        state: TenantState,
        first: TenantId,
    ): Result<WorkResult> {
        val unsuspend = suspendedState(state) && defect == EntryDefect.WORK_ALL_PROCESSES_SUSPENDED
        if (unsuspend) tenant(id, TenantState.ACTIVE)
        val outcome = runCatching {
            group(work, id, if (defect == EntryDefect.WORK_ALL_MIXES_TENANTS) first else id)
        }
        if (unsuspend) tenant(id, state)
        return outcome
    }

    /** Fügt [result] zu [totals]; wahr, wenn `ALL_TENANTS` nach diesem Mandanten endet. */
    private fun add(totals: Totals, result: WorkResult): Boolean {
        if (defect == EntryDefect.WORK_ALL_PROCESSED_LAST_ONLY) totals.processed = 0
        totals.processed += result.processed
        totals.more = if (defect == EntryDefect.WORK_ALL_MORE_LAST_ONLY) result.more else totals.more || result.more
        return defect == EntryDefect.WORK_ALL_ONE_GROUP_TOTAL && result.processed > 0
    }
}
