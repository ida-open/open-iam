package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecalculationJobFilter
import io.github.pt9912.openiam.blf.api.RecalculationJobPage
import io.github.pt9912.openiam.blf.api.RecalculationJobPort
import io.github.pt9912.openiam.blf.api.RecalculationJobView
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.testing.RecalculationJobFixture
import java.time.Instant
import java.util.UUID

private const val RESUME = "recalculation.resume"
private const val READ = "object.read"
private const val DEFAULT_LIMIT = 100
private const val MAX_LIMIT = 1000
private const val MAX_COMMAND_ID = 128
private val COMMAND_ID = Regex("[A-Za-z0-9_.:-]+")

/**
 * `RecalculationJobPort` im Speicher mit der Fixture dahinter (SPEC-489, SPEC-443). Die Rechte eines Principals trägt
 * sein Sicherheitskontext als `recalculation.resume:<objectId>` und `object.read:<objectId>`. Die Auftragsansicht
 * hält den Zustand, den `list` und `statusOf` lesen.
 */
class MemoryRecalculationJobs(private val defect: EntryDefect?) : RecalculationJobPort, RecalculationJobFixture {
    private class Stored(val tenantId: TenantId, var view: RecalculationJobView)

    private class Command(val jobId: UUID)

    private val jobs = ArrayList<Stored>()
    private val staleListRows = HashSet<RecalculationJobView>()
    private val states = HashMap<TenantId, TenantState>()
    private var ready = true
    private val commands = HashMap<List<String>, Command>()

    @Synchronized
    override fun seed(tenantId: TenantId, job: RecalculationJobView) {
        jobs += Stored(tenantId, job)
    }

    @Synchronized
    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    @Synchronized
    override fun setTenantState(tenantId: TenantId, state: TenantState) {
        states[tenantId] = state
    }

    /** Die Prüfungen vor der Berechtigung: Initialisierung, Mandantenkontext, Zustand des Mandanten. */
    private fun admit(context: SecurityContext, forList: Boolean = false): TenantId {
        if (!ready && defect != EntryDefect.JOB_READY_UNCHECKED && defect != EntryDefect.JOB_READY_AFTER_PERMISSION) {
            throw BlfException(ErrorCode.NOT_INITIALIZED)
        }
        if (!forList) refuseActivity()
        val tenantId = tenantOf(context)
        if (defect == EntryDefect.JOB_SUSPENDED_AFTER_PERMISSION && context.permissions.isEmpty()) {
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        if (!ready && defect == EntryDefect.JOB_READY_AFTER_PERMISSION && context.permissions.isEmpty()) {
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
        requireActive(tenantId, forList)
        return tenantId
    }

    private fun requireActive(tenantId: TenantId, forList: Boolean) {
        val state = states[tenantId] ?: TenantState.ACTIVE
        val allowed = defect == EntryDefect.JOB_SUSPENDED_ALLOWED ||
            (forList && defect == EntryDefect.JOB_SUSPENDED_LIST_ALLOWED)
        when {
            state == TenantState.ACTIVE -> Unit
            state == TenantState.DELETED -> throw BlfException(deletedCode())
            !allowed -> throw BlfException(ErrorCode.TENANT_SUSPENDED)
        }
    }

    private fun deletedCode() =
        if (defect == EntryDefect.JOB_DELETED_AS_SUSPENDED) ErrorCode.TENANT_SUSPENDED else ErrorCode.TENANT_UNKNOWN

    @Synchronized
    override fun statusOf(tenantId: TenantId, jobId: UUID): String? =
        jobs.firstOrNull { it.tenantId == tenantId && it.view.jobId == jobId }?.view?.status?.name

    override fun principal(
        tenantId: TenantId,
        principalId: String,
        resumeOn: Set<UUID>,
        readOn: Set<UUID>,
        issuer: String,
    ) = SecurityContext(
        principalId, "USER", issuer, tenantId.value, null,
        resumeOn.map { "$RESUME:$it" }.toSet() + readOn.map { "$READ:$it" }.toSet(), Instant.EPOCH, "corr",
    )

    private fun tenantOf(context: SecurityContext) =
        TenantId(context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING))

    private fun allowed(
        context: SecurityContext,
        objectId: UUID,
        forList: Boolean = false,
        activeDefect: EntryDefect? = defect,
    ): Boolean {
        val resume = "$RESUME:$objectId" in context.permissions ||
            (!forList && activeDefect == EntryDefect.JOB_ACT_RIGHT_AT_ANY_OBJECT && context.permissions.any { RESUME in it })
        val read = "$READ:$objectId" in context.permissions ||
            (!forList && activeDefect == EntryDefect.JOB_ACT_RIGHT_AT_ANY_OBJECT && context.permissions.any { READ in it })
        val onlyResume = if (forList) activeDefect == EntryDefect.JOB_LIST_RESUME_RIGHT_ONLY
        else activeDefect == EntryDefect.JOB_ACT_RESUME_RIGHT_ONLY
        val onlyRead = if (forList) activeDefect == EntryDefect.JOB_LIST_READ_RIGHT_ONLY
        else activeDefect == EntryDefect.JOB_ACT_READ_RIGHT_ONLY
        return when {
            onlyResume -> resume
            onlyRead -> read
            else -> resume && read
        }
    }

    private val jobOrder: Comparator<UUID> =
        if (defect == EntryDefect.JOB_LIST_SIGNED_ORDER) Comparator.naturalOrder() else unsignedUuidOrder

    private fun cursorOf(cursor: String): UUID =
        runCatching { UUID.fromString(cursor) }.getOrNull() ?: throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)

    @Synchronized
    override fun list(
        context: SecurityContext,
        filter: RecalculationJobFilter,
        cursor: String?,
        limit: Int?,
    ): RecalculationJobPage {
        val tenantId = admit(context, forList = true)
        val defaultLimit = if (defect == EntryDefect.JOB_LIST_DEFAULT_LIMIT_WRONG) DEFAULT_LIMIT / 2 else DEFAULT_LIMIT
        val size = limit ?: defaultLimit
        if (size !in limitRange() && defect != EntryDefect.JOB_LIST_LIMIT_UNCHECKED) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        val listDefect = listDefect(filter)
        val visible = matchingJobs(tenantId, filter, listDefect)
        val sorted = if (defect == EntryDefect.JOB_LIST_UNSORTED) visible else visible.sortedWith { left, right ->
            jobOrder.compare(left.jobId, right.jobId)
        }
        val after = cursor?.let(::cursorOf)
        val inclusive = defect == EntryDefect.JOB_LIST_CURSOR_INCLUSIVE
        val rest = if (after == null) sorted else sorted.filter {
            jobOrder.compare(it.jobId, after).let { order -> if (inclusive) order >= 0 else order > 0 }
        }
        val pageSize = if (defect == EntryDefect.JOB_LIST_IGNORES_LIMIT) rest.size else size
        val result = page(context, rest, pageSize, listDefect)
        if (staleListRows.isEmpty()) return result
        val stale = result.items.map { view ->
            if (view in staleListRows) view.copy(status = RecalculationStatus.QUARANTINED) else view
        }
        return result.copy(items = stale)
    }

    private fun listDefect(filter: RecalculationJobFilter): EntryDefect? {
        if (filter.status != RecalculationStatus.DISCARDED) return defect
        return when (defect) {
            EntryDefect.JOB_LIST_DISCARDED_IGNORES_TENANT -> EntryDefect.JOB_LIST_IGNORES_TENANT
            EntryDefect.JOB_LIST_DISCARDED_RESUME_RIGHT_ONLY -> EntryDefect.JOB_LIST_RESUME_RIGHT_ONLY
            EntryDefect.JOB_LIST_DISCARDED_READ_RIGHT_ONLY -> EntryDefect.JOB_LIST_READ_RIGHT_ONLY
            else -> defect
        }
    }

    private fun matchingJobs(
        tenantId: TenantId,
        filter: RecalculationJobFilter,
        listDefect: EntryDefect?,
    ): List<RecalculationJobView> {
        val omitDiscarded = when (defect) {
            EntryDefect.JOB_LIST_OMITS_DISCARDED_WITHOUT_STATUS -> filter.status == null
            EntryDefect.JOB_LIST_OMITS_DISCARDED_WITH_STATUS -> filter.status == RecalculationStatus.DISCARDED
            else -> false
        }
        return jobs.filter { listDefect == EntryDefect.JOB_LIST_IGNORES_TENANT || it.tenantId == tenantId }
            .map { it.view }.filter { !omitDiscarded || it.status != RecalculationStatus.DISCARDED }
            .filter { matches(filter, it) }
    }

    private fun matches(filter: RecalculationJobFilter, view: RecalculationJobView): Boolean {
        val byStatus = filter.status == null || defect == EntryDefect.JOB_LIST_IGNORES_STATUS ||
            view.status == filter.status
        val byObject = filter.objectId == null || defect == EntryDefect.JOB_LIST_IGNORES_OBJECT_FILTER ||
            view.objectId == filter.objectId
        val either = filter.status != null && filter.objectId != null &&
            (view.status == filter.status || view.objectId == filter.objectId)
        return if (defect == EntryDefect.JOB_LIST_FILTER_EITHER && either) true else byStatus && byObject
    }

    private fun page(
        context: SecurityContext,
        rest: List<RecalculationJobView>,
        size: Int,
        listDefect: EntryDefect?,
    ): RecalculationJobPage {
        val shown = listDefect == EntryDefect.JOB_LIST_SHOWS_FORBIDDEN
        fun visible(view: RecalculationJobView) =
            shown || allowed(context, view.objectId, forList = true, activeDefect = listDefect)
        val items = ArrayList<RecalculationJobView>()
        var traversed = 0
        var skipped = false
        for (view in rest) {
            if (items.size == size) break
            traversed++
            if (visible(view)) items += view else skipped = true
        }
        val tail = rest.drop(traversed)
        val withCursor = items.isNotEmpty() && cursorFollows(tail.any(::visible), tail.isNotEmpty())
        val restricted = when (defect) {
            EntryDefect.JOB_LIST_RESTRICTED_NEVER -> false
            EntryDefect.JOB_LIST_RESTRICTED_ALWAYS -> true
            else -> skipped
        }
        return RecalculationJobPage(items, if (withCursor) items.last().jobId.toString() else null, restricted)
    }

    private fun cursorFollows(allowedFollows: Boolean, anyFollows: Boolean) = when (defect) {
        EntryDefect.JOB_LIST_CURSOR_ALWAYS -> true
        EntryDefect.JOB_LIST_CURSOR_FOR_FORBIDDEN -> anyFollows
        else -> allowedFollows
    }

    override fun resume(context: SecurityContext, jobId: UUID, commandId: String) =
        act("resume", context, jobId, commandId) { stored ->
            val status = stored.view.status
            val resumable = status == RecalculationStatus.QUARANTINED || defect == EntryDefect.JOB_RESUME_ANY_STATE ||
                (status == RecalculationStatus.DISCARDED && defect == EntryDefect.JOB_RESUME_DISCARDED)
            if (!resumable) throw BlfException(ErrorCode.RECALCULATION_JOB_STATE_INVALID)
            val attempts = if (defect == EntryDefect.JOB_RESUME_KEEPS_ATTEMPTS) stored.view.attempts else 0
            stored.view = stored.view.copy(status = RecalculationStatus.PENDING, attempts = attempts)
        }

    override fun discard(context: SecurityContext, jobId: UUID, commandId: String) =
        act("discard", context, jobId, commandId) { stored ->
            val status = stored.view.status
            val discardable = status == RecalculationStatus.QUARANTINED || defect == EntryDefect.JOB_DISCARD_ANY_STATE ||
                (status == RecalculationStatus.DISCARDED && defect == EntryDefect.JOB_DISCARD_DISCARDED_SUCCEEDS)
            if (!discardable) throw BlfException(ErrorCode.RECALCULATION_JOB_STATE_INVALID)
            if (defect != EntryDefect.JOB_DISCARD_NOT_APPLIED) {
                stored.view = stored.view.copy(status = RecalculationStatus.DISCARDED)
                if (defect == EntryDefect.JOB_LIST_RETURNS_OLD_DISCARDED_STATUS) staleListRows += stored.view
            }
        }

    @Synchronized
    private fun act(
        operation: String,
        context: SecurityContext,
        jobId: UUID,
        commandId: String,
        apply: (Stored) -> Unit,
    ) {
        val tenantId = admit(context)
        requireForm(commandId)
        val key = commandKey(operation, tenantId, context, commandId)
        if (repeats(key, jobId)) return
        if (defect == EntryDefect.JOB_CMD_RECORDS_REJECTION) commands[key] = Command(jobId)
        val stored = find(context, tenantId, jobId)
        if (defect == EntryDefect.JOB_ACT_STATE_BEFORE_PERMISSION && stored != null &&
            stored.view.status != RecalculationStatus.QUARANTINED
        ) {
            throw BlfException(ErrorCode.RECALCULATION_JOB_STATE_INVALID)
        }
        requireAllowed(context, stored)
        apply(stored!!)
        commands[key] = Command(jobId)
    }

    private fun limitRange(): IntRange {
        val low = when (defect) {
            EntryDefect.JOB_LIST_LIMIT_ONE_REJECTED -> 2
            EntryDefect.JOB_LIST_LIMIT_ZERO_ACCEPTED -> 0
            else -> 1
        }
        val high = when (defect) {
            EntryDefect.JOB_LIST_LIMIT_MAX_EXCLUSIVE -> MAX_LIMIT - 1
            EntryDefect.JOB_LIST_LIMIT_ABOVE_MAX_ACCEPTED -> MAX_LIMIT + 1
            else -> MAX_LIMIT
        }
        return low..high
    }

    private fun requireForm(commandId: String) {
        val empty = commandId.isEmpty() && defect == EntryDefect.JOB_CMD_EMPTY_ACCEPTED
        val minLength = if (defect == EntryDefect.JOB_CMD_MIN_LENGTH_2) 2 else 1
        val valid = empty || (commandId.length in minLength..maxLength() && COMMAND_ID.matches(commandId))
        if (!valid && defect != EntryDefect.JOB_CMD_FORM_UNCHECKED) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
    }

    /** Wahr bei der Wiederholung desselben Aufrufs; dieselbe `commandId` für einen anderen Auftrag ist ein Konflikt. */
    private fun repeats(key: List<String>, jobId: UUID): Boolean {
        val recorded = commands[key]
        if (recorded == null || defect == EntryDefect.JOB_CMD_NOT_RECORDED) return false
        if (recorded.jobId == jobId) return true
        if (defect == EntryDefect.JOB_CMD_CONFLICT_IGNORED) return false
        throw BlfException(ErrorCode.COMMAND_ID_CONFLICT)
    }

    private fun requireAllowed(context: SecurityContext, stored: Stored?) {
        if (stored == null) {
            val unknown = defect == EntryDefect.JOB_ACT_UNKNOWN_IS_NOT_FOUND
            throw denied(if (unknown) ErrorCode.OBJECT_NOT_FOUND else ErrorCode.ACCESS_DENIED, "unbekannt oder fremd")
        }
        if (!allowed(context, stored.view.objectId)) throw denied(ErrorCode.ACCESS_DENIED, "nicht erlaubt")
    }

    private fun denied(code: ErrorCode, reason: String) =
        if (defect == EntryDefect.JOB_ACT_MESSAGE_REVEALS_REASON) BlfException(code, "$code: $reason")
        else BlfException(code)

    private fun maxLength() = when (defect) {
        EntryDefect.JOB_CMD_LENGTH_127 -> MAX_COMMAND_ID - 1
        EntryDefect.JOB_CMD_LENGTH_129 -> MAX_COMMAND_ID + 1
        else -> MAX_COMMAND_ID
    }

    private val sharedAcrossIssuers =
        defect == EntryDefect.JOB_CMD_SHARED_ACROSS_PRINCIPALS || defect == EntryDefect.JOB_CMD_IGNORES_ISSUER

    private fun commandKey(operation: String, tenantId: TenantId, context: SecurityContext, commandId: String) =
        listOf(
            if (defect == EntryDefect.JOB_CMD_IGNORES_TENANT) "" else tenantId.value,
            if (sharedAcrossIssuers) "" else context.issuer,
            if (defect == EntryDefect.JOB_CMD_SHARED_ACROSS_PRINCIPALS) "" else context.principalId,
            if (defect == EntryDefect.JOB_CMD_SHARED_ACROSS_OPERATIONS) "" else operation,
            commandId,
        )

    private fun find(context: SecurityContext, tenantId: TenantId, jobId: UUID): Stored? =
        jobs.firstOrNull {
            it.view.jobId == jobId && (defect == EntryDefect.JOB_ACT_IGNORES_TENANT || it.tenantId == tenantId)
        }
}
