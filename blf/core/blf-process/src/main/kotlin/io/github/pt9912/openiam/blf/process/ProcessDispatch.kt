package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Übernimmt fällige Adapteraufrufe per CAS. Die Fälligkeit hält die Lease und die Versuchsnummer schützt die Quittung.
 * Der idempotente Adapteraufruf läuft nach dem Commit der Übernahme.
 *
 * Jede schreibende Transaktion sperrt den Rechtezähler geteilt als erste Anweisung und liest die Instanz vor dem
 * Schreiben `EXCLUSIVE` (SPEC-386 Nr. 6, SPEC-454 Nr. 11); Übernahme und Vormerkung beim Start lesen davor den
 * Mandantensatz.
 */
internal class ProcessDispatch(
    private val unitOfWork: UnitOfWork,
    private val records: RecordStore,
    private val counters: CounterStore,
    private val tenants: TenantRegistry,
    private val clock: Clock,
    private val execution: ProcessExecution,
    private val batchSize: Int,
    private val backoff: (Long) -> Duration,
) {
    fun run(tenantId: TenantId): WorkResult {
        val scope = TransactionScope.Tenant(tenantId)
        val (calls, more) = unitOfWork.execute(scope) { tx ->
            if (tenants.find(tx, tenantId, LockMode.SHARED)?.state != TenantState.ACTIVE) {
                return@execute emptyList<Pending>() to false
            }
            val candidates = mutableListOf<Pending>()
            var more = false
            val now = clock.now()
            for (kind in listOf(CANCEL, WAKE)) {
                val remaining = batchSize - candidates.size
                val page = records.find(tx, tenantId, ProcessKernel.TABLE, RecordQuery(
                    "blf_process_instance_pending", listOf(TypedValue.Text(kind)),
                    to = Bound(RecordValue.DateTime(now), true), limit = maxOf(1, remaining),
                ))
                candidates += page.records.take(remaining).map { Pending.from(tenantId, kind, it) }
                more = more || page.next != null || page.records.size > remaining
            }
            candidates to more
        }
        val processed = calls.count { call ->
            val claimed = claim(scope, call) ?: return@count false
            complete(scope, claimed, invoke(claimed))
            true
        }
        return WorkResult(processed, more)
    }

    private fun claim(scope: TransactionScope.Tenant, call: Pending): Pending? = unitOfWork.execute(scope) { tx ->
        counters.lock(tx, call.ref.tenantId, CounterKey.Rights, CounterMode.SHARED)
        if (tenants.find(tx, call.ref.tenantId, LockMode.SHARED)?.state != TenantState.ACTIVE) {
            return@execute null
        }
        val now = clock.now()
        if (call.dueAt > now) return@execute null
        lock(tx, call.ref.tenantId, call.key)
        val claimed = call.copy(attempts = call.attempts + 1, dueAt = now.plus(ProcessKernel.STEP_TIMEOUT))
        val updated = records.update(
            tx, call.ref.tenantId, ProcessKernel.TABLE, call.key, call.dueFence(), Record(mapOf(
                "execution_attempts" to TypedValue.Integer(claimed.attempts),
                "execution_retry_at" to RecordValue.DateTime(claimed.dueAt),
            )),
        )
        claimed.takeIf { updated }
    }

    private fun invoke(call: Pending): Boolean = try {
        if (call.kind == CANCEL) execution.cancel(call.ref) else execution.wake(call.ref)
        true
    } catch (failure: RuntimeException) {
        false
    }

    private fun complete(scope: TransactionScope.Tenant, call: Pending, ok: Boolean) {
        val changes = if (ok) mapOf(
            "execution_pending" to null, "execution_generation" to null,
            "execution_attempts" to null, "execution_retry_at" to null,
        ) else mapOf(
            "execution_retry_at" to RecordValue.DateTime(clock.now().plus(backoff(call.attempts))),
        )
        unitOfWork.execute(scope) { tx ->
            counters.lock(tx, call.ref.tenantId, CounterKey.Rights, CounterMode.SHARED)
            lock(tx, call.ref.tenantId, call.key)
            records.update(tx, call.ref.tenantId, ProcessKernel.TABLE, call.key, call.fence(), Record(changes))
        }
    }

    private fun lock(tx: Transaction, tenantId: TenantId, key: List<RecordValue>) {
        records.get(tx, tenantId, ProcessKernel.TABLE, key, LockMode.EXCLUSIVE)
    }

    fun restore() {
        val installed = unitOfWork.execute(TransactionScope.Installation) { tenants.list(it, null) }
        installed.filter { it.state != TenantState.DELETED }.forEach { restoreTenant(it.tenantId) }
    }

    private fun restoreTenant(tenantId: TenantId) {
        var query = RecordQuery(limit = batchSize)
        do {
            val page = unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
                counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
                val found = records.find(tx, tenantId, ProcessKernel.TABLE, query)
                val now = clock.now()
                found.records.forEach { row ->
                    if ((row.fields["status"] as TypedValue.Text).value == ProcessKernel.RUNNING &&
                        row.fields["execution_pending"] == null
                    ) {
                        val key = listOf(requireNotNull(row.fields["instance_id"]))
                        lock(tx, tenantId, key)
                        records.update(tx, tenantId, ProcessKernel.TABLE, key,
                            Record(mapOf("status" to TypedValue.Text(ProcessKernel.RUNNING),
                                "execution_generation" to row.fields["execution_generation"])),
                            Record(pending(WAKE, now)))
                    }
                }
                found
            }
            query = query.copy(after = page.next)
        } while (query.after != null)
    }

    private data class Pending(
        val ref: ProcessExecutionRef,
        val kind: String,
        val generation: RecordValue.Uuid,
        val attempts: Long,
        val dueAt: Instant,
    ) {
        val key get() = listOf(RecordValue.Uuid(ref.instanceId))

        fun fence() = Record(mapOf(
            "execution_generation" to generation,
            "execution_attempts" to TypedValue.Integer(attempts),
        ))

        fun dueFence() = Record(fence().fields + ("execution_retry_at" to RecordValue.DateTime(dueAt)))

        companion object {
            fun from(tenantId: TenantId, kind: String, row: Record) = Pending(
                ProcessExecutionRef(tenantId, (row.fields["instance_id"] as RecordValue.Uuid).value,
                    (row.fields["correlation_id"] as TypedValue.Text).value),
                kind, row.fields["execution_generation"] as RecordValue.Uuid,
                (row.fields["execution_attempts"] as TypedValue.Integer).value,
                (row.fields["execution_retry_at"] as RecordValue.DateTime).value,
            )
        }
    }

    companion object {
        const val WAKE = "WAKE"
        const val CANCEL = "CANCEL"

        fun pending(kind: String, now: Instant): Map<String, RecordValue?> = mapOf(
            "execution_pending" to TypedValue.Text(kind),
            "execution_generation" to RecordValue.Uuid(UUID.randomUUID()),
            "execution_attempts" to TypedValue.Integer(0),
            "execution_retry_at" to RecordValue.DateTime(now),
        )
    }
}
