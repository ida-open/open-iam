package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.Clock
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
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.WorkResult
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** Führt offene Adapteraufrufe außerhalb der Datenbanktransaktion aus und räumt allein die gelesene Generation ab. */
internal class ProcessDispatch(
    private val unitOfWork: UnitOfWork,
    private val records: RecordStore,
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
        calls.forEach { call -> complete(scope, call, invoke(call)) }
        return WorkResult(calls.size, more)
    }

    private fun invoke(call: Pending): Boolean = try {
        if (call.kind == CANCEL) execution.cancel(call.ref) else execution.wake(call.ref)
        true
    } catch (failure: RuntimeException) {
        false
    }

    private fun complete(scope: TransactionScope.Tenant, call: Pending, ok: Boolean) {
        val expected = Record(mapOf(
            "execution_generation" to call.generation,
            "execution_attempts" to TypedValue.Integer(call.attempts),
        ))
        val changes = if (ok) mapOf(
            "execution_pending" to null, "execution_generation" to null,
            "execution_attempts" to null, "execution_retry_at" to null,
        ) else mapOf(
            "execution_attempts" to TypedValue.Integer(call.attempts + 1),
            "execution_retry_at" to RecordValue.DateTime(clock.now().plus(backoff(call.attempts + 1))),
        )
        unitOfWork.execute(scope) { tx ->
            records.update(tx, call.ref.tenantId, ProcessKernel.TABLE, listOf(RecordValue.Uuid(call.ref.instanceId)),
                expected, Record(changes))
        }
    }

    fun restore() {
        val installed = unitOfWork.execute(TransactionScope.Installation) { tenants.list(it, null) }
        installed.filter { it.state != TenantState.DELETED }.forEach { restoreTenant(it.tenantId) }
    }

    private fun restoreTenant(tenantId: TenantId) {
        var query = RecordQuery(limit = batchSize)
        do {
            val page = unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
                val found = records.find(tx, tenantId, ProcessKernel.TABLE, query)
                val now = clock.now()
                found.records.forEach { row ->
                    if ((row.fields["status"] as TypedValue.Text).value == ProcessKernel.RUNNING) {
                        val key = listOf(requireNotNull(row.fields["instance_id"]))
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
    ) {
        companion object {
            fun from(tenantId: TenantId, kind: String, row: Record) = Pending(
                ProcessExecutionRef(tenantId, (row.fields["instance_id"] as RecordValue.Uuid).value,
                    (row.fields["correlation_id"] as TypedValue.Text).value),
                kind, row.fields["execution_generation"] as RecordValue.Uuid,
                (row.fields["execution_attempts"] as TypedValue.Integer).value,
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
