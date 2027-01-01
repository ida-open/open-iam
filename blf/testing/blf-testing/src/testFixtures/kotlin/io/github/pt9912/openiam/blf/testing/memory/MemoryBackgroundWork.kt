package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.BackgroundWork.ISSUER_REJECTION_SUMMARY
import io.github.pt9912.openiam.blf.api.BackgroundWork.PSEUDONYMIZATION_RUN
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.testing.ContractClock
import io.github.pt9912.openiam.blf.testing.IssuerRejectionSummaryFixture
import io.github.pt9912.openiam.blf.testing.ProcessedUnit
import io.github.pt9912.openiam.blf.testing.ProcessingHold
import io.github.pt9912.openiam.blf.testing.PseudonymKeyReconciliationFixture
import java.time.Duration

private const val GROUP_SIZE = 3
private val HOLD: Duration = Duration.ofSeconds(20)

/**
 * `BackgroundWorkPort` im Speicher mit der Fixture dahinter (SPEC-486). Das Double führt [ownedWork]; eine Einheit ist
 * ein Eintrag, den ein Aufruf bearbeitet. Im gesperrten Mandanten ruhen Neuberechnung, Prozesse, die Verarbeitung
 * wartender Instanzen und die Läufe der Pseudonymisierung (SPEC-301 Nr. 6 a), SPEC-492 Nr. 5). Zustellung, Entfernen und der fällige Schlüsselabgleich laufen weiter.
 */
class MemoryBackgroundWork(
    private val defect: EntryDefect?,
    override val ownedWork: Set<BackgroundWork> = KERNEL_WORK,
    private val clock: ContractClock = ContractClock.wall(),
) : BackgroundWorkPort, IssuerRejectionSummaryFixture, PseudonymKeyReconciliationFixture {
    private val issuerSummaries = MemoryIssuerSummaries(GROUP_SIZE, defect)
    private class Hold(val work: BackgroundWork, private val clock: ContractClock) : ProcessingHold {
        @Volatile
        override var reached = false

        @Volatile
        var released = false

        override fun release() {
            released = true
            clock.changed()
        }
    }

    private var hold: Hold? = null
    private val resting = setOf(
        BackgroundWork.RECALCULATION, BackgroundWork.RECALCULATION_CATCHUP, BackgroundWork.RULE_ACTIVATION,
        BackgroundWork.EVENT_PROCESSING, BackgroundWork.PROCESS_STEP, BackgroundWork.PROCESS_WAKE, BackgroundWork.PROCESS_ABORT,
        BackgroundWork.PSEUDONYMIZATION_RUN,
    )
    private val tenants = LinkedHashMap<TenantId, TenantState>()
    private val units = HashMap<Pair<BackgroundWork, TenantId>, MutableList<String>>()
    private val done = HashMap<BackgroundWork, MutableList<ProcessedUnit>>()
    private val pendingReconciliations = HashSet<TenantId>()
    private val completedReconciliations = HashMap<TenantId, Int>()
    private val unavailable = HashMap<TenantId, RuntimeException>()
    private var ready = true
    private var numbering = 0

    override fun groupSize(work: BackgroundWork): Int = GROUP_SIZE

    override fun makeIssuerSummariesDue(count: Int) = issuerSummaries.makeDue(count)

    override fun dueIssuerSummaries() = issuerSummaries.due()

    override fun processedIssuerSummaries() = issuerSummaries.processed()

    @Synchronized
    override fun tenant(tenantId: TenantId, state: TenantState) {
        tenants[tenantId] = state
    }

    @Synchronized
    override fun makeDue(work: BackgroundWork, tenantId: TenantId, count: Int) {
        repeat(count) { units.getOrPut(work to tenantId) { ArrayList() } += "unit-${numbering++}" }
    }

    @Synchronized
    override fun makeKeyReconciliationDue(tenantId: TenantId) {
        pendingReconciliations += tenantId
    }

    @Synchronized
    override fun keyReconciliationDue(tenantId: TenantId): Boolean = tenantId in pendingReconciliations

    @Synchronized
    override fun completedKeyReconciliations(tenantId: TenantId): Int = completedReconciliations[tenantId] ?: 0

    @Synchronized
    override fun due(work: BackgroundWork, tenantId: TenantId): Int = units[work to tenantId]?.size ?: 0

    @Synchronized
    override fun processed(work: BackgroundWork): List<ProcessedUnit> = done[work].orEmpty().toList()

    @Synchronized
    override fun holdNextProcessing(work: BackgroundWork): ProcessingHold = Hold(work, clock).also { hold = it }

    @Synchronized
    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    @Synchronized
    override fun setUnavailable(tenantId: TenantId, unavailable: Boolean) {
        if (unavailable) failGroup(tenantId, BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE))
        else this.unavailable.remove(tenantId)
    }

    @Synchronized
    override fun failGroup(tenantId: TenantId, failure: RuntimeException) {
        unavailable[tenantId] = failure
    }

    private fun refuse(code: ErrorCode): Nothing = throw BlfException(code)

    override fun runDue(work: BackgroundWork, scope: WorkScope): WorkResult {
        val stateIsChecked = defect != EntryDefect.WORK_READY_UNCHECKED
        if (defect == EntryDefect.WORK_READY_AFTER_TENANT) checkTenant(scope)
        if (defect == EntryDefect.WORK_READY_AFTER_WORK) checkWork(work, scope)?.let { return it }
        if (stateIsChecked && !ready) refuse(ErrorCode.NOT_INITIALIZED)
        refuseActivity()
        checkWork(work, scope)?.let { return it }
        if (work == ISSUER_REJECTION_SUMMARY) return runIssuerSummaries()
        return when (scope) {
            is WorkScope.Tenant -> tenantGroup(work, scope.tenantId)
            WorkScope.AllTenants -> allTenants(work)
            WorkScope.Installation -> WorkResult(0, false)
        }
    }

    private fun checkWork(work: BackgroundWork, scope: WorkScope): WorkResult? {
        if (work !in ownedWork) return foreignWork(work, scope)
        if (work == ISSUER_REJECTION_SUMMARY) {
            checkIssuerScope(scope)
            return null
        }
        val installationWork = work == BackgroundWork.AUDIT_CHECKPOINT
        val installationAllowed = if (defect == EntryDefect.WORK_SCOPE_UNCHECKED) true else installationWork
        val installationRefused = installationWork && defect == EntryDefect.WORK_INSTALLATION_REFUSED
        if (scope == WorkScope.Installation && (!installationAllowed || installationRefused)) {
            refuse(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        return null
    }

    private fun runIssuerSummaries(): WorkResult {
        if (defect == EntryDefect.WORK_ISSUER_REQUIRES_TENANT && tenants.isEmpty()) {
            refuse(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        return issuerSummaries.run()
    }

    private fun foreignWork(work: BackgroundWork, scope: WorkScope): WorkResult {
        val unownedInstallation = defect == EntryDefect.WORK_ISSUER_UNOWNED_INSTALLATION &&
            work == ISSUER_REJECTION_SUMMARY && scope == WorkScope.Installation
        if (defect == EntryDefect.WORK_FOREIGN_ACCEPTED || unownedInstallation) return WorkResult(0, false)
        refuse(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    private fun checkIssuerScope(scope: WorkScope) {
        val accepted = when (scope) {
            WorkScope.Installation -> true
            is WorkScope.Tenant -> defect == EntryDefect.WORK_ISSUER_ACCEPTS_TENANT
            WorkScope.AllTenants -> defect == EntryDefect.WORK_ISSUER_ACCEPTS_ALL_TENANTS
        }
        if (accepted) return
        if (defect == EntryDefect.WORK_ISSUER_REJECTS_AFTER_PROCESSING) issuerSummaries.run()
        refuse(ErrorCode.SCHEMA_VALIDATION_FAILED)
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
        return try {
            group(work, tenantId, tenantId)
        } catch (failure: RuntimeException) {
            if (defect == EntryDefect.WORK_SINGLE_LEAKS_FAILURE) throw failure
            refuse(ErrorCode.PERSISTENCE_UNAVAILABLE)
        }
    }

    private fun suspendedState(state: TenantState?) = state == TenantState.SUSPENDED ||
        (state == TenantState.DELETION_PENDING && defect != EntryDefect.WORK_DELETION_PENDING_PROCESSES)

    private class Claim(val taken: List<String>, val more: Boolean, val reconciliation: Boolean)

    private fun group(work: BackgroundWork, tenantId: TenantId, context: TenantId): WorkResult {
        val claim = claim(work, tenantId) ?: return WorkResult(0, false)
        pause(work)
        val reconciliationCount = if (claim.reconciliation) 1 else 0
        val leaked = synchronized(this) {
            if (claim.reconciliation) completedReconciliations.merge(tenantId, 1, Int::plus)
            finish(work, tenantId, context, claim.taken, reconciliationCount)
        }
        return WorkResult(claim.taken.size + reconciliationCount + leaked, claim.more)
    }

    private fun pause(work: BackgroundWork) {
        val held = synchronized(this) { hold?.takeIf { it.work == work }?.also { hold = null } } ?: return
        held.reached = true
        clock.changed()
        clock.awaitUntil(HOLD) { held.released }
    }

    /** Übernimmt höchstens eine Gruppe einschließlich eines fälligen Schlüsselabgleichs. */
    private fun claim(work: BackgroundWork, tenantId: TenantId): Claim? = synchronized(this) {
        unavailable[tenantId]?.let { throw it }
        val resting = rests(work, tenants[tenantId])
        val reconciliation = work == PSEUDONYMIZATION_RUN &&
            defect != EntryDefect.WORK_SKIPS_KEY_RECONCILIATION && pendingReconciliations.remove(tenantId)
        if (resting) {
            if (reconciliation) return Claim(emptyList(), false, true)
            if (defect == EntryDefect.WORK_RESTING_REPORTS_MORE && due(work, tenantId) > 0) {
                return Claim(emptyList(), true, false)
            }
            return null
        }
        val list = units.getOrPut(work to tenantId) { ArrayList() }
        val reconciliationCount = if (reconciliation) 1 else 0
        val taken = list.take(groupLimit() - reconciliationCount)
        val leased = defect != EntryDefect.WORK_NO_LEASE
        if (leased) list.removeAll(taken.toSet())
        val remaining = list.size - if (leased) 0 else taken.size
        Claim(taken, moreAfter(remaining, taken.size + reconciliationCount), reconciliation)
    }

    private fun rests(work: BackgroundWork, state: TenantState?): Boolean {
        if (!suspendedState(state)) return false
        if (defect == EntryDefect.WORK_SUSPENDED_THROWS) refuse(ErrorCode.TENANT_SUSPENDED)
        val resting = defect == EntryDefect.WORK_SUSPENDED_STOPS_ALL || work in this.resting
        return resting && defect != EntryDefect.WORK_SUSPENDED_PROCESSES &&
            (defect == null || defect != runsInSuspended(work))
    }

    /** Die Verletzung, die allein [work] im gesperrten Mandanten laufen lässt. */
    private fun runsInSuspended(work: BackgroundWork): EntryDefect? = when (work) {
        BackgroundWork.RECALCULATION_CATCHUP -> EntryDefect.WORK_SUSPENDED_CATCHUP_RUNS
        BackgroundWork.RULE_ACTIVATION -> EntryDefect.WORK_SUSPENDED_ACTIVATION_RUNS
        BackgroundWork.EVENT_PROCESSING -> EntryDefect.WORK_SUSPENDED_EVENTS_RUN
        BackgroundWork.PSEUDONYMIZATION_RUN -> EntryDefect.WORK_SUSPENDED_PSEUDONYMIZATION_RUNS
        else -> null
    }

    private fun groupLimit() = when (defect) {
        EntryDefect.WORK_PROCESSES_ALL -> Int.MAX_VALUE
        EntryDefect.WORK_GROUP_SHORT -> GROUP_SIZE - 1
        EntryDefect.WORK_GROUP_PLUS_ONE -> GROUP_SIZE + 1
        else -> GROUP_SIZE
    }

    /** Schließt ab und liefert die Zahl der Einheiten anderer Mandanten, die `WORK_TENANT_SCOPE_LEAKS` bearbeitet. */
    private fun finish(
        work: BackgroundWork, tenantId: TenantId, context: TenantId, taken: List<String>, reconciliationCount: Int,
    ): Int {
        if (defect == EntryDefect.WORK_NO_LEASE) units[work to tenantId]?.removeAll(taken.toSet())
        done.getOrPut(work) { ArrayList() } += taken.map { ProcessedUnit(context, tenantId, it) }
        val processed = taken.size + reconciliationCount
        return if (defect == EntryDefect.WORK_TENANT_SCOPE_LEAKS) leak(work, tenantId, processed) else 0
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
            if (failure is RuntimeException) {
                if (defect == EntryDefect.WORK_ALL_ONLY_PERSISTENCE &&
                    (failure as? BlfException)?.code != ErrorCode.PERSISTENCE_UNAVAILABLE
                ) throw failure
                if (defect == EntryDefect.WORK_ALL_STOPS_AT_FAILURE) throw failure
                totals.failure = BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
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

    companion object {
        /** Die Arbeit von `blf-engine` und `blf-security` (SPEC-486, Spalte „Umsetzung“). */
        val KERNEL_WORK: Set<BackgroundWork> = setOf(
            BackgroundWork.RECALCULATION, BackgroundWork.RECALCULATION_CATCHUP, BackgroundWork.RULE_ACTIVATION,
            BackgroundWork.CLEANUP, BackgroundWork.EVENT_PROCESSING, BackgroundWork.EVENT_DELIVERY,
            BackgroundWork.AUDIT_CHECKPOINT, BackgroundWork.PSEUDONYMIZATION_RUN, ISSUER_REJECTION_SUMMARY,
        )

        /** Die Arbeit von `blf-process`. */
        val PROCESS_WORK: Set<BackgroundWork> = setOf(
            BackgroundWork.PROCESS_STEP, BackgroundWork.PROCESS_WAKE, BackgroundWork.PROCESS_ABORT,
            BackgroundWork.PROCESS_CLEANUP,
        )

        /** Die Arbeit von `blf-security`. */
        val SECURITY_WORK: Set<BackgroundWork> =
            setOf(BackgroundWork.AUDIT_CHECKPOINT, BackgroundWork.PSEUDONYMIZATION_RUN, ISSUER_REJECTION_SUMMARY)
    }
}
