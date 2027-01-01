package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PseudonymizationRunKind
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.model.WorkFailure
import java.time.Duration
import kotlin.random.Random

/** Genau eine Gruppe eines Laufs je Aufruf. Der Anspruch wird vor ihrer Arbeit festgeschrieben. */
internal class PseudonymizationGroups(
    private val unit: UnitOfWork,
    private val tenants: TenantRegistry,
    private val counters: CounterStore,
    records: RecordStore,
    private val objects: ObjectStore,
    private val events: RunEvents,
    private val clock: Clock,
    private val batchSize: Int,
    private val interval: Duration,
    private val vault: RekeyVault,
) {
    private val jobs = PseudonymizationJobs(records)

    fun run(tenant: TenantId): WorkResult {
        val scope = TransactionScope.Tenant(tenant)
        val claim = unit.execute(scope) { tx -> if (active(tx, tenant)) claim(tx, tenant) else null }
            ?: return WorkResult(0, false)
        val processed = if (claim.runView().status == PseudonymizationRunStatus.QUARANTINED) 1
        else WorkFailure.counted { perform(scope, claim) }
        val more = unit.execute(scope) { tx -> active(tx, tenant) && jobs.due(tx, tenant, clock.now()) != null }
        return WorkResult(processed, more)
    }

    private fun active(tx: Transaction, tenant: TenantId): Boolean {
        counters.lock(tx, tenant, CounterKey.Rights, CounterMode.SHARED)
        return tenants.find(tx, tenant, LockMode.SHARED)?.state == TenantState.ACTIVE
    }

    private fun claim(tx: Transaction, tenant: TenantId): Record? {
        val now = clock.now()
        val row = jobs.due(tx, tenant, now) ?: return null
        val version = row.countOf("lease_version")
        val attempts = row.countOf("attempts")
        if (attempts >= MAX_ATTEMPTS) {
            return quarantine(tx, tenant, row, "RECALCULATION_ATTEMPTS_EXHAUSTED")
        }
        val claim = mapOf(
            "status" to TypedValue.Text(PseudonymizationRunStatus.RUNNING.name),
            "attempts" to TypedValue.Integer(attempts + 1),
            "lease_version" to TypedValue.Integer(version + 1),
            "lease_until" to RecordValue.DateTime(now.plusSeconds(LEASE_SECONDS)),
        )
        if (!jobs.update(tx, tenant, row, claim)) return null
        if (version == 0L) events.worker(tx, tenant, row)
        return Record(row.fields + claim)
    }

    private fun perform(scope: TransactionScope.Tenant, claim: Record): Int = try {
        if (claim.runView().kind == PseudonymizationRunKind.REKEY_VAULT) migrate(scope, claim)
        else unit.execute(scope) { tx -> purge(tx, scope.tenantId, claim) }
    } catch (lost: LostLease) {
        0
    } catch (different: OtherActiveKey) {
        release(scope, claim)
    } catch (failure: TransactionFailed) {
        retry(scope, claim, ErrorCode.PERSISTENCE_UNAVAILABLE)
    } catch (failure: BlfException) {
        if (failure.code !in setOf(ErrorCode.PERSISTENCE_UNAVAILABLE, ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)) {
            throw failure
        }
        retry(scope, claim, failure.code)
    }

    private fun migrate(scope: TransactionScope.Tenant, claim: Record): Int {
        val tenant = scope.tenantId
        repeat(TRANSACTION_MAX_ATTEMPTS) { attempt ->
            try {
                val total = claim.runView().total ?: unit.execute(scope) { tx -> vault.count(tx, tenant, claim) }
                return unit.execute(scope) { tx ->
                    if (!active(tx, tenant)) return@execute 0
                    commit(tx, tenant, claim, vault.migrate(tx, tenant, claim, total))
                }
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT || attempt + 1 == TRANSACTION_MAX_ATTEMPTS) {
                    throw failure
                }
            }
        }
        error("Die Anzahl der Transaktionsversuche ist positiv")
    }

    private fun release(scope: TransactionScope.Tenant, claim: Record): Int = unit.execute(scope) { tx ->
        if (!active(tx, scope.tenantId)) return@execute 0
        val changes = mapOf(
            "status" to TypedValue.Text(PseudonymizationRunStatus.PENDING.name),
            "attempts" to TypedValue.Integer(claim.countOf("attempts") - 1),
            "lease_until" to null,
            "next_run_at" to RecordValue.DateTime(clock.now().plus(interval)),
        )
        if (jobs.update(tx, scope.tenantId, claim, changes)) 1 else 0
    }

    private fun purge(tx: Transaction, tenant: TenantId, claim: Record): Int {
        if (!active(tx, tenant)) return 0
        val count = objects.removeForms(
            tx, tenant, claim.text("type_id"), claim.text("attribute_id"), claim.text("destroyed_key_id"), batchSize,
        )
        val processed = TypedValue.Integer(claim.countOf("processed") + count)
        return commit(tx, tenant, claim, GroupProgress(mapOf("processed" to processed), count == 0))
    }

    private fun commit(tx: Transaction, tenant: TenantId, claim: Record, group: GroupProgress): Int {
        val status = if (group.completed) PseudonymizationRunStatus.COMPLETED else PseudonymizationRunStatus.RUNNING
        val changes = group.changes + mapOf(
            "status" to TypedValue.Text(status.name),
            "attempts" to TypedValue.Integer(0),
            "next_run_at" to RecordValue.DateTime(clock.now()),
            "lease_until" to null,
        )
        // Auch die Gruppenwirkung fällt mit dem gescheiterten Versionsvergleich zurück.
        if (!jobs.update(tx, tenant, claim, changes)) throw LostLease()
        if (group.completed) events.worker(tx, tenant, Record(claim.fields + changes))
        return 1
    }

    private fun retry(scope: TransactionScope.Tenant, claim: Record, error: ErrorCode) = unit.execute(scope) { tx ->
        val tenant = scope.tenantId
        if (!active(tx, tenant)) return@execute 0
        val attempts = claim.countOf("attempts")
        if (attempts >= MAX_ATTEMPTS) {
            if (quarantine(tx, tenant, claim, error.name) == null) 0 else 1
        } else {
            val changes = mapOf(
                "status" to TypedValue.Text(PseudonymizationRunStatus.PENDING.name),
                "lease_until" to null,
                "next_run_at" to RecordValue.DateTime(clock.now().plusMillis(backoff(attempts))),
            )
            if (jobs.update(tx, tenant, claim, changes)) 1 else 0
        }
    }

    private fun quarantine(tx: Transaction, tenant: TenantId, claim: Record, code: String): Record? {
        val changes = mapOf(
            "status" to TypedValue.Text(PseudonymizationRunStatus.QUARANTINED.name), "lease_until" to null,
        )
        if (!jobs.update(tx, tenant, claim, changes)) return null
        events.worker(tx, tenant, claim, code)
        return Record(claim.fields + changes)
    }

    private class LostLease : RuntimeException(null, null, false, false)

    private companion object {
        const val TRANSACTION_MAX_ATTEMPTS = 5
        const val LEASE_SECONDS = 300L
        const val MAX_ATTEMPTS = 8L

        /** Wartezeit nach SPEC-166 mit Streuung vor der Obergrenze. */
        fun backoff(attempt: Long): Long {
            val base = 2_000L shl (attempt.toInt() - 1)
            return minOf(300_000L, (base * Random.nextDouble(0.8, 1.2)).toLong())
        }
    }
}
