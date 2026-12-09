package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ProcessInstanceFilter
import io.github.pt9912.openiam.blf.api.ProcessInstancePage
import io.github.pt9912.openiam.blf.api.ProcessInstanceQueryPort
import io.github.pt9912.openiam.blf.api.ProcessInstanceView
import io.github.pt9912.openiam.blf.api.ProcessStatus
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.util.UUID

/** Instanzsicht im autorisierten Mandanten, mit eigener Objektleseentscheidung für das auslösende Objekt. */
class ProcessInstanceQueries(
    private val unitOfWork: UnitOfWork,
    private val records: RecordStore,
    private val objects: ObjectStoreReads,
    private val authorization: AuthorizationStep,
    private val counters: CounterStore,
    private val initialized: () -> Boolean,
) : ProcessInstanceQueryPort {
    override fun get(context: SecurityContext, instanceId: UUID): ProcessInstanceView = read(context) { tx, caller ->
        val key = listOf(RecordValue.Uuid(instanceId))
        val row = records.get(tx, caller.tenantId, ProcessKernel.TABLE, key, LockMode.NONE)
            ?: throw BlfException(ErrorCode.ACCESS_DENIED)
        view(tx, caller, row)
    }

    override fun list(
        context: SecurityContext,
        filter: ProcessInstanceFilter,
        cursor: String?,
        limit: Int?,
    ): ProcessInstancePage = read(context) { tx, caller ->
        val size = limit ?: DEFAULT_LIMIT
        if (size !in 1..MAX_LIMIT) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        page(tx, caller, filter, ProcessPageCursor(caller.tenantId, filter), cursor, size)
    }

    private fun page(
        tx: Transaction,
        caller: Caller,
        filter: ProcessInstanceFilter,
        cursor: ProcessPageCursor,
        after: String?,
        size: Int,
    ): ProcessInstancePage {
        val accepted = mutableListOf<Record>()
        var lower = cursor.decode(after)
        do {
            val result = records.find(tx, caller.tenantId, ProcessKernel.TABLE, RecordQuery(
                from = lower?.let { Bound(RecordValue.Uuid(it), inclusive = false) },
                limit = SCAN_SIZE,
            ))
            for (record in result.records) {
                if (!matches(record, filter)) continue
                if (accepted.size == size) {
                    val nextCursor = cursor.encode(id(accepted.last()))
                    return ProcessInstancePage(accepted.map { view(tx, caller, it) }, nextCursor)
                }
                accepted += record
            }
            lower = if (result.next == null) null else id(result.records.last())
        } while (lower != null)
        return ProcessInstancePage(accepted.map { view(tx, caller, it) }, null)
    }

    private fun matches(record: Record, filter: ProcessInstanceFilter): Boolean =
        (filter.status?.let { field(record, "status") == it.name } ?: true) &&
            (filter.definitionId == null || field(record, "definition_id") == filter.definitionId) &&
            (filter.correlationId == null || field(record, "correlation_id") == filter.correlationId)

    private fun view(tx: Transaction, caller: Caller, record: Record): ProcessInstanceView = ProcessInstanceView(
        instanceId = id(record),
        packageId = field(record, "package_id"),
        definitionId = field(record, "definition_id"),
        definitionVersion = field(record, "definition_version"),
        status = ProcessStatus.valueOf(field(record, "status")),
        currentStep = field(record, "current_step"),
        correlationId = field(record, "correlation_id"),
        subjectId = (record.fields["subject_id"] as? RecordValue.Uuid)?.value?.takeIf { canRead(tx, caller, it) },
        stepAttempts = (record.fields["step_attempts"] as TypedValue.Integer).value.toInt(),
        nextRunAt = (record.fields["next_run_at"] as? RecordValue.DateTime)?.value
            ?.takeIf { field(record, "status") == ProcessStatus.RUNNING.name },
        waitUntil = (record.fields["wait_until"] as? RecordValue.DateTime)?.value,
    )

    private fun canRead(tx: Transaction, caller: Caller, id: UUID): Boolean {
        val type = objects.typeOf(tx, caller.tenantId, id) ?: return false
        return try {
            val question = Question("object.read", Resource(ResourceKind.OBJECT, type, id))
            authorization.authorize(tx, caller, listOf(question))
            true
        } catch (rejected: BlfException) {
            if (rejected.code != ErrorCode.ACCESS_DENIED) throw rejected
            false
        }
    }

    private fun <T> read(context: SecurityContext, query: (Transaction, Caller) -> T): T {
        if (!initialized()) throw BlfException(ErrorCode.NOT_INITIALIZED)
        val id = context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING)
        if (!TenantId.isValid(id)) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        val tenantId = TenantId(id)
        return try {
            unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
                counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
                val caller = authorization.resolve(tx, context, LockMode.SHARED)
                val question = Question("process.read", Resource(ResourceKind.TENANT, null))
                authorization.authorize(tx, caller, listOf(question))
                query(tx, caller)
            }
        } catch (failed: TransactionFailed) {
            throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)
        }
    }

    private fun field(record: Record, name: String) = (record.fields[name] as TypedValue.Text).value

    private fun id(record: Record) = (record.fields["instance_id"] as RecordValue.Uuid).value

    private companion object {
        const val DEFAULT_LIMIT = 100
        const val MAX_LIMIT = 1000
        const val SCAN_SIZE = 256
    }
}

/** Bindet die Position an Mandant und unveränderte Filter; der Aufrufer wird bei jeder Seite erneut autorisiert. */
private class ProcessPageCursor(tenantId: TenantId, filter: ProcessInstanceFilter) {
    private val fingerprint = Sha256.hex(CanonicalJson.bytes(
        listOf(tenantId.value, filter.status?.name, filter.definitionId, filter.correlationId),
    ))

    fun encode(id: UUID): String = "$id.$fingerprint"

    fun decode(encoded: String?): UUID? {
        if (encoded == null) return null
        val id = encoded.substringBefore('.')
        val parsed = runCatching { UUID.fromString(id) }.getOrNull()
        if (parsed == null || encode(parsed) != encoded) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        return parsed
    }
}
