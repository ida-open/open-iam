package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.testing.OutboxReader
import java.time.Instant
import java.util.UUID

internal fun Transaction.memory() = this as MemoryTransaction

private class OutboxRow(val tenantId: TenantId, val entry: OutboxEntry)

/** `OutboxStore` im Speicher. */
class MemoryOutboxStore(private val database: MemoryDatabase) : OutboxStore {
    override fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
        tx.requireScope(tenantId)
        val shared = database.defect == Defect.IGNORES_TENANT_WRITE
        val stored = if (database.defect == Defect.CHANGES_VALUE) {
            entry.withBody(entry.body.copyOf(entry.body.size - 1))
        } else {
            entry
        }
        tx.memory().put(Key("outbox", if (shared) null else tenantId.value, entry.eventId), OutboxRow(tenantId, stored))
    }

    private fun OutboxEntry.withBody(body: ByteArray) = OutboxEntry(
        eventId, aggregateId, occurredAt, type, key, headers, body, messageDigest, causes,
    )

    /** Lesemittel des Aufrufers: die festgeschriebenen Zeilen je Mandant. */
    val reader = OutboxReader { tenantId ->
        database.committedEntries("outbox").values.map { it as OutboxRow }.filter { it.tenantId == tenantId }
            .map { it.entry }
    }
}

/** `RecalculationStore` im Speicher. */
class MemoryRecalculationStore(private val defect: Defect?) : RecalculationStore {
    private fun key(tenantId: TenantId, jobId: UUID) = Key("job", tenantId.value, jobId)

    private fun jobs(tx: Transaction) = tx.memory().entries("job").values.map { it as RecalculationJob }

    override fun find(tx: Transaction, tenantId: TenantId, jobId: UUID, forUpdate: Boolean): RecalculationJob? {
        tx.requireScope(tenantId)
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
        tx.requireScope(tenantId)
        return jobs(tx).firstOrNull {
            (defect == Defect.IGNORES_TENANT_SELECTION || it.tenantId == tenantId) && it.objectId == objectId &&
                it.ruleVersion == ruleVersion && it.causeId == causeId && it.causeVersion == causeVersion
        }
    }

    override fun insert(tx: Transaction, tenantId: TenantId, job: RecalculationJob) {
        tx.requireScope(tenantId)
        tx.memory().put(key(tenantId, job.jobId), job)
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        job: RecalculationJob,
        expectedLeaseVersion: Long,
    ): Boolean {
        tx.requireScope(tenantId)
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

    override fun due(tx: Transaction, tenantId: TenantId, now: Instant, limit: Int): List<RecalculationJob> {
        tx.requireScope(tenantId)
        val candidates = jobs(tx).filter { defect == Defect.DUE_IGNORES_TENANT || it.tenantId == tenantId }
            .filter { isDue(it, now) }.sortedWith(dueOrder())
        val own = tx.memory()
        val delivered = mutableListOf<RecalculationJob>()
        for (job in candidates) {
            if (defect != Defect.DUE_IGNORES_LIMIT && delivered.size >= limit) break
            val free = defect == Defect.DUE_IGNORES_LOCKS ||
                own.database.locks.tryAcquireExclusive(own, key(job.tenantId, job.jobId))
            if (free) delivered += job
        }
        return delivered
    }
}
