package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStoreJobs
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import java.time.Instant
import java.util.UUID

/** Schlüssel eines offenen Urhebers: `changeId` und die geänderte Eingabe (Lesart der Spezifikation). */
internal data class OpenCauseKey(
    val changeId: UUID,
    val objectId: UUID,
    val attributeId: String?,
    val relationTypeId: String?,
    val targetId: UUID?,
)

internal fun OpenInputCause.key(defect: Defect? = null) = OpenCauseKey(
    if (defect == Defect.OPEN_CAUSE_KEY_WITHOUT_CHANGE) UUID(0, 0) else changeId,
    if (defect == Defect.OPEN_CAUSE_KEY_WITHOUT_OBJECT) UUID(0, 0) else objectId,
    attributeId.takeUnless { defect == Defect.OPEN_CAUSE_KEY_WITHOUT_ATTRIBUTE },
    relationTypeId.takeUnless { defect == Defect.OPEN_CAUSE_KEY_WITHOUT_RELATION },
    targetId.takeUnless { defect == Defect.OPEN_CAUSE_KEY_WITHOUT_TARGET },
)

/** Der Mandant eines Schlüssels `kind` im Speicher, `null` bei fremdem Schlüssel. */
internal fun Key.tenantMatches(tenantId: TenantId, ignoreTenant: Boolean) = ignoreTenant || tenant == tenantId.value

/** Aufträge, `list`, Zählungen und `completeJob` des `RecalculationStore` im Speicher. */
class MemoryRecalculationStoreJobs(private val defect: Defect?) : RecalculationStoreJobs {
    private data class CauseKey(
        val objectId: UUID,
        val ruleVersion: RuleVersion,
        val cause: RecalculationCause,
        val causeVersion: Long,
    )

    private fun RecalculationJob.causeKey() = CauseKey(objectId, ruleVersion, cause, causeVersion)

    private fun key(tenantId: TenantId, jobId: UUID) = Key("job", tenantId.value, jobId)

    private fun jobs(tx: Transaction) = tx.memory().entries("job").values.map { it as RecalculationJob }

    private fun jobsOf(tx: Transaction, tenantId: TenantId, ignoreTenant: Boolean) =
        jobs(tx).filter { ignoreTenant || it.tenantId == tenantId }

    override fun find(tx: Transaction, tenantId: TenantId, jobId: UUID, forUpdate: Boolean): RecalculationJob? {
        tx.checkScope(defect, tenantId)
        fun read() = if (defect == Defect.IGNORES_TENANT_READ) jobs(tx).firstOrNull { it.jobId == jobId }
        else tx.memory().get(key(tenantId, jobId)) as RecalculationJob?
        val seen = read()
        if (!forUpdate || seen == null || defect == Defect.FOR_UPDATE_NOT_LOCKED) return seen
        tx.memory().lock(key(seen.tenantId, jobId), LockMode.EXCLUSIVE)
        return if (defect == Defect.FOR_UPDATE_READS_BEFORE_LOCK) seen else read()
    }

    override fun findByCause(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        ruleVersion: RuleVersion,
        causeId: UUID,
        causeVersion: Long,
        forUpdate: Boolean,
    ): RecalculationJob? {
        tx.checkScope(defect, tenantId)
        val cause = CauseKey(objectId, ruleVersion, RecalculationCause.Change(causeId), causeVersion)
        return jobsOf(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION).firstOrNull { it.causeKey() == cause }
    }

    override fun insert(tx: Transaction, tenantId: TenantId, job: RecalculationJob) {
        tx.checkScope(defect, tenantId)
        checkArgumentTenant(defect, tenantId, job.tenantId)
        val own = tx.memory()
        val jobKey = key(tenantId, job.jobId)
        val cause = job.causeKey()
        own.lock(jobKey, LockMode.EXCLUSIVE)
        own.lock(Key("job-cause", tenantId.value, cause), LockMode.EXCLUSIVE)
        val stored = own.get(jobKey) as RecalculationJob?
        if (stored != null && stored.causeKey() != cause) {
            if (defect != Defect.JOB_ID_OVERWRITES_CAUSE) {
                throw tx.aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT))
            }
        } else if (defect != Defect.JOB_REPLAY_DUPLICATES && jobsOf(tx, tenantId, false).any { it.causeKey() == cause }) {
            return
        }
        own.put(jobKey, job)
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        job: RecalculationJob,
        expectedLeaseVersion: Long,
    ): Boolean {
        tx.checkScope(defect, tenantId)
        checkArgumentTenant(defect, tenantId, job.tenantId)
        val stored = (if (defect == Defect.IGNORES_TENANT_WRITE) jobs(tx).firstOrNull { it.jobId == job.jobId }
        else tx.memory().get(key(tenantId, job.jobId)) as RecalculationJob?) ?: return false
        if (stored.leaseVersion != expectedLeaseVersion && defect != Defect.STALE_VERSION_ACCEPTED) return false
        tx.memory().put(key(stored.tenantId, job.jobId), job)
        return true
    }

    private fun isDue(job: RecalculationJob, now: Instant) = when (job.status) {
        RecalculationStatus.PENDING -> defect == Defect.DUE_IGNORES_NEXT_RUN || !job.nextRunAt.isAfter(now)
        RecalculationStatus.IN_PROGRESS -> defect != Defect.DUE_IGNORES_LEASE && !job.leaseUntil!!.isAfter(now)
        else -> false
    }

    /** Ordnung von `due`: aufsteigend nach `nextRunAt`, bei Gleichstand nach der Kennung (SPEC-441 Nr. 6). */
    private fun dueOrder(): Comparator<RecalculationJob> = when (defect) {
        Defect.DUE_ORDER_BY_JOB_ID -> Comparator { left, right -> unsignedUuidOrder.compare(left.jobId, right.jobId) }
        Defect.DUE_TIE_BY_SIGNED_ID -> compareBy({ it.nextRunAt }, { it.jobId })
        else -> Comparator { left, right ->
            val byTime = left.nextRunAt.compareTo(right.nextRunAt)
            if (byTime != 0) byTime else unsignedUuidOrder.compare(left.jobId, right.jobId)
        }
    }

    /** Liefert den Auftrag, wie er nach der Sperre gilt, und nur, wenn er dann noch fällig ist. */
    override fun due(tx: Transaction, tenantId: TenantId, now: Instant, limit: Int): List<RecalculationJob> {
        tx.checkScope(defect, tenantId)
        val candidates = jobs(tx).filter { defect == Defect.DUE_IGNORES_TENANT || it.tenantId == tenantId }
            .filter { isDue(it, now) }.sortedWith(dueOrder())
        val own = tx.memory()
        val delivered = mutableListOf<RecalculationJob>()
        for (job in candidates) {
            if (defect != Defect.DUE_IGNORES_LIMIT && delivered.size >= limit) break
            if (defect == Defect.DUE_IGNORES_LOCKS) {
                delivered += job
            } else if (own.database.locks.tryAcquireExclusive(own, key(job.tenantId, job.jobId))) {
                (own.get(key(job.tenantId, job.jobId)) as RecalculationJob?)?.takeIf { isDue(it, now) }
                    ?.let { delivered += it }
            }
        }
        return delivered
    }

    private fun count(
        tx: Transaction,
        tenantId: TenantId,
        merge: Defect,
        counts: (RecalculationStatus) -> Boolean,
    ): Map<RuleVersion, Long> {
        tx.checkScope(defect, tenantId)
        val merged = defect == merge
        return jobsOf(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION).filter { counts(it.status) }
            .groupingBy { if (merged) RuleVersion("", "") else it.ruleVersion }.eachCount()
            .mapValues { it.value.toLong() }
    }

    override fun countPending(tx: Transaction, tenantId: TenantId) =
        count(tx, tenantId, Defect.COUNT_PENDING_MERGES_RULE_VERSIONS) {
            defect == Defect.COUNT_PENDING_COUNTS_ALL || it == RecalculationStatus.PENDING ||
                (defect == Defect.COUNT_PENDING_COUNTS_IN_PROGRESS && it == RecalculationStatus.IN_PROGRESS)
        }

    override fun countQuarantined(tx: Transaction, tenantId: TenantId) =
        count(tx, tenantId, Defect.COUNT_QUARANTINED_MERGES_RULE_VERSIONS) {
            defect == Defect.COUNT_QUARANTINED_COUNTS_ALL || it == RecalculationStatus.QUARANTINED
        }

    override fun unfinished(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<RecalculationJob> {
        tx.checkScope(defect, tenantId)
        val wanted = if (defect == Defect.UNFINISHED_FIRST_OBJECT_ONLY) objectIds.take(1) else objectIds
        val open = setOfNotNull(
            RecalculationStatus.PENDING,
            RecalculationStatus.IN_PROGRESS.takeUnless { defect == Defect.UNFINISHED_EXCLUDES_IN_PROGRESS },
            RecalculationStatus.QUARANTINED.takeUnless { defect == Defect.UNFINISHED_EXCLUDES_QUARANTINED },
            RecalculationStatus.COMPLETED.takeIf { defect == Defect.UNFINISHED_INCLUDES_COMPLETED },
            RecalculationStatus.DISCARDED.takeIf { defect == Defect.UNFINISHED_INCLUDES_DISCARDED },
        )
        return jobsOf(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION)
            .filter { it.status in open && (defect == Defect.UNFINISHED_IGNORES_OBJECTS || it.objectId in wanted) }
            .sortedWith { left, right -> unsignedUuidOrder.compare(left.jobId, right.jobId) }
    }

    override fun list(
        tx: Transaction,
        tenantId: TenantId,
        status: RecalculationStatus?,
        objectId: UUID?,
        after: UUID?,
        limit: Int,
    ): List<RecalculationJob> {
        tx.checkScope(defect, tenantId)
        return jobsOf(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION)
            .filter { defect == Defect.LIST_IGNORES_STATUS || status == null || it.status == status }
            .filter { shown(status, it.status) }
            .filter { defect == Defect.LIST_IGNORES_OBJECT || objectId == null || it.objectId == objectId }
            .pageAfter(RecalculationJob::jobId, uuidOrder(defect), after, limit, defect)
    }

    private fun shown(status: RecalculationStatus?, actual: RecalculationStatus) = status != null ||
        defect != Defect.LIST_HIDES_FINISHED ||
        (actual != RecalculationStatus.COMPLETED && actual != RecalculationStatus.DISCARDED)

    private fun finish(tx: Transaction, tenantId: TenantId, jobId: UUID) {
        val stored = jobsOf(tx, tenantId, false).firstOrNull { it.jobId == jobId } ?: return
        when (defect) {
            Defect.COMPLETE_JOB_SETS_COMPLETED ->
                tx.memory().put(key(tenantId, jobId), stored.copy(status = RecalculationStatus.COMPLETED))
            Defect.COMPLETE_JOB_REMOVES_JOB -> tx.memory().remove(key(tenantId, jobId))
            else -> Unit
        }
    }

    override fun completeJob(tx: Transaction, tenantId: TenantId, jobId: UUID) {
        tx.checkScope(defect, tenantId)
        finish(tx, tenantId, jobId)
        val holders = tx.memory().entries("opencause").entries
            .filter { it.key.tenantMatches(tenantId, defect == Defect.IGNORES_TENANT_WRITE) }
            .map { it.key to it.value as OpenInputCause }.filter { jobId in it.second.jobs.orEmpty() }
            .sortedWith { left, right -> unsignedUuidOrder.compare(left.second.changeId, right.second.changeId) }
        val changed = if (defect == Defect.COMPLETE_JOB_FIRST_ENTRY_ONLY) holders.take(1) else holders
        for ((key, cause) in changed) {
            val rest = if (defect == Defect.COMPLETE_JOB_REMOVES_OTHER_JOBS) emptyList() else cause.jobs!! - jobId
            if (rest.isEmpty() && defect != Defect.COMPLETE_JOB_KEEPS_EMPTY_ENTRY) tx.memory().remove(key)
            else tx.memory().put(key, cause.copy(jobs = rest))
        }
    }
}
