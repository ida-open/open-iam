package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PseudonymizationRunPage
import io.github.pt9912.openiam.blf.api.PseudonymizationRunPort
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.PseudonymizationRunView
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.testing.PseudonymizationRunFixture
import java.time.Duration
import java.time.Instant
import java.util.UUID

private const val READ = "pseudonymization.run.read"
private const val RESUME = "pseudonymization.run.resume"
private const val DEFAULT_LIMIT = 100
private const val MAX_LIMIT = 1000

/** `PseudonymizationRunPort` im Speicher mit der Fixture dahinter (SPEC-484 Nr. 3 bis Nr. 5). */
class MemoryPseudonymizationRuns(
    private val defect: PseudonymDefect?,
    private val repetitionDefect: RepetitionDefect? = null,
    override val commandIdRetention: Duration = Duration.ofDays(7),
) : PseudonymizationRunPort, PseudonymizationRunFixture {
    private val runs = ArrayList<Pair<TenantId, PseudonymizationRunView>>()
    private var ready = true
    private var now = Instant.parse("2030-06-01T00:00:00Z")
    private val tenants = TenantStates(repetitionDefect)

    @Synchronized
    override fun seed(tenantId: TenantId, run: PseudonymizationRunView) {
        runs += tenantId to run
    }

    override fun principal(tenantId: TenantId, principalId: String, permissions: Set<String>, issuer: String) =
        SecurityContext(principalId, "USER", issuer, tenantId.value, null, permissions, Instant.EPOCH, "corr")

    @Synchronized
    override fun setReady(ready: Boolean) {
        this.ready = ready
    }

    @Synchronized
    override fun advance(by: Duration) {
        now = now.plus(by)
    }

    @Synchronized
    override fun setTenantState(tenantId: TenantId, state: TenantState) {
        if (tenants.set(tenantId, state)) commands.clear()
    }

    private val readyUnchecked = mapOf(
        "list" to PseudonymDefect.RUN_LIST_READY_UNCHECKED,
        "read" to PseudonymDefect.RUN_READ_READY_UNCHECKED,
        "resume" to PseudonymDefect.RUN_RESUME_READY_UNCHECKED,
    )

    /**
     * Die Prüfung vor jeder anderen (SPEC-428 Nr. 2 a)), danach der Mandantenzustand (SPEC-300 Nr. 3 b)); die
     * Verletzungen lassen eine andere Prüfung vorangehen oder die Operation [operation] ohne die Prüfung laufen.
     */
    private fun admit(
        context: SecurityContext,
        operation: String,
        runId: UUID? = null,
        commandId: String? = null,
        limit: Int? = null,
    ) {
        if (!ready) {
            checkBeforeReady(context, runId, commandId, limit)
            if (defect != readyUnchecked[operation]) throw BlfException(ErrorCode.NOT_INITIALIZED)
        }
        if (operation == "resume") refuseActivity()
        tenants.admit(context, operation, isRepetition = {
            commandId != null && live(recordKey(context, commandId)) != null
        }) { refusal(context, runId, commandId) }
    }

    /** Die Wirkung, die eine Verletzung der Abweisung wegen des Mandantenzustands gibt. */
    private fun refusal(context: SecurityContext, runId: UUID?, commandId: String?) {
        if (runId == null || commandId == null) return
        when (repetitionDefect) {
            RepetitionDefect.REFUSAL_RECORDED -> commands.putIfAbsent(recordKey(context, commandId), Recorded(runId, now))
            RepetitionDefect.REFUSED_RESUME_APPLIES -> runCatching { applyResume(context, runId) }
            RepetitionDefect.REFUSED_RESUME_APPLIES_AND_RECORDS -> {
                val key = recordKey(context, commandId)
                if (key !in commands) {
                    runCatching { applyResume(context, runId) }.onSuccess { commands[key] = Recorded(runId, now) }
                }
            }
            else -> Unit
        }
    }

    /** Die Prüfung, die eine Verletzung vor `NOT_INITIALIZED` stellt. */
    private fun checkBeforeReady(context: SecurityContext, runId: UUID?, commandId: String?, limit: Int?) {
        when (defect) {
            PseudonymDefect.RUN_READY_AFTER_PERMISSION -> requireAnyPermission(context)
            PseudonymDefect.RUN_READY_AFTER_TENANT -> tenantOf(context)
            PseudonymDefect.RUN_READY_AFTER_FORM -> requireForm(commandId, limit)
            PseudonymDefect.RUN_READY_AFTER_LOOKUP -> runId?.let { find(context, it) }
            else -> Unit
        }
    }

    private fun requireAnyPermission(context: SecurityContext) {
        if (READ !in context.permissions && RESUME !in context.permissions) throw BlfException(ErrorCode.ACCESS_DENIED)
    }

    private fun requireForm(commandId: String?, limit: Int?) {
        val badLimit = limit != null && (limit < 1 || limit > MAX_LIMIT)
        val badId = commandId != null && !CommandIdCheck.valid(commandId, null)
        if (badLimit || badId) throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    private fun tenantOf(context: SecurityContext) =
        TenantId(context.tenantId ?: throw BlfException(ErrorCode.TENANT_CONTEXT_MISSING))

    private fun require(context: SecurityContext, permission: String) {
        if (permission !in context.permissions) throw BlfException(ErrorCode.ACCESS_DENIED)
    }

    private fun visible(context: SecurityContext) =
        runs.filter { defect == PseudonymDefect.RUN_IGNORES_TENANT || it.first == tenantOf(context) }.map { it.second }

    private fun find(context: SecurityContext, runId: UUID) =
        visible(context).firstOrNull { it.runId == runId } ?: throw BlfException(ErrorCode.OBJECT_NOT_FOUND)

    private fun pageSize(limit: Int?): Int {
        val size = limit ?: if (defect == PseudonymDefect.RUN_DEFAULT_LIMIT_WRONG) DEFAULT_LIMIT / 2 else DEFAULT_LIMIT
        if ((size < 1 || size > MAX_LIMIT) && defect != PseudonymDefect.RUN_LIMIT_UNCHECKED) {
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        return size
    }

    private fun ordering(): Comparator<UUID> = when (defect) {
        PseudonymDefect.RUN_LIST_SIGNED_ORDER -> Comparator<UUID> { left, right -> left.compareTo(right) }
        PseudonymDefect.RUN_LIST_LOW_BITS_SIGNED -> Comparator<UUID> { left, right ->
            val high = java.lang.Long.compareUnsigned(left.mostSignificantBits, right.mostSignificantBits)
            if (high != 0) high else left.leastSignificantBits.compareTo(right.leastSignificantBits)
        }
        else -> unsignedUuidOrder
    }

    @Synchronized
    override fun list(context: SecurityContext, cursor: String?, limit: Int?): PseudonymizationRunPage {
        admit(context, "list", limit = limit)
        require(context, READ)
        val size = pageSize(limit)
        val all = visible(context)
        val order = ordering()
        val ordered = if (defect == PseudonymDefect.RUN_LIST_UNSORTED) all else all.sortedWith { left, right ->
            order.compare(left.runId, right.runId)
        }
        val rest = cursor?.let { after -> ordered.dropWhile { atOrBefore(it.runId, after) } } ?: ordered
        val items = rest.take(size)
        val more = rest.size > items.size || (defect == PseudonymDefect.RUN_CURSOR_ALWAYS && items.isNotEmpty())
        return PseudonymizationRunPage(items, if (more) items.last().runId.toString() else null)
    }

    /** Wahr, wenn [runId] vor dem Lauf liegt oder er ist, den [after] nennt. */
    private fun atOrBefore(runId: UUID, after: String) =
        if (defect == PseudonymDefect.RUN_CURSOR_SIGNED) runId <= UUID.fromString(after) else runId.toString() <= after

    @Synchronized
    override fun read(context: SecurityContext, runId: UUID): PseudonymizationRunView {
        admit(context, "read", runId)
        require(context, READ)
        return find(context, runId)
    }

    private class Recorded(val runId: UUID, var createdAt: Instant)

    private val commands = HashMap<List<String>, Recorded>()

    /** Die gültige Aufzeichnung des Schlüssels; danach gilt die Kennung als neu (SPEC-443 Nr. 7). */
    private fun live(key: List<String>): Recorded? {
        if (repetitionDefect == RepetitionDefect.RUN_RETENTION_PURGES_ALL && commands.values.any(::expired)) {
            commands.clear()
        }
        return commands[key]?.takeIf { !expired(it) }
    }

    /** Wahr, wenn die Aufzeichnung [recorded] abgelaufen ist: [commandIdRetention] ab ihrem Entstehen. */
    private fun expired(recorded: Recorded): Boolean {
        val retention = when (repetitionDefect) {
            RepetitionDefect.RUN_RETENTION_IGNORED -> return false
            RepetitionDefect.RUN_RETENTION_TOO_SHORT -> Duration.ofDays(1)
            RepetitionDefect.RUN_RETENTION_TOO_LONG -> commandIdRetention.multipliedBy(2)
            else -> commandIdRetention
        }
        val from = if (repetitionDefect == RepetitionDefect.RUN_RETENTION_FROM_FIRST) {
            commands.values.minOf { it.createdAt }
        } else {
            recorded.createdAt
        }
        val retainedUntil = from.plus(retention)
        return if (repetitionDefect == RepetitionDefect.RETENTION_EXCLUDES_EQUALITY) {
            !retainedUntil.isAfter(now)
        } else {
            retainedUntil.isBefore(now)
        }
    }

    /** Die Berechtigung der Wiederholung von `resume`, mit dem Stand der Wiederholung (SPEC-443 Nr. 4). */
    private fun recheck(context: SecurityContext) {
        if (defect != PseudonymDefect.RUN_REPEAT_SKIPS_PERMISSION && RESUME !in context.permissions) {
            throw BlfException(ErrorCode.ACCESS_DENIED)
        }
    }

    @Synchronized
    override fun resume(context: SecurityContext, runId: UUID, commandId: String) {
        admit(context, "resume", runId, commandId)
        val formFirst = defect == PseudonymDefect.RUN_RESUME_FORM_BEFORE_CONTEXT
        if (!formFirst) tenantOf(context)
        if (!CommandIdCheck.valid(commandId, defect)) {
            if (defect == PseudonymDefect.RUN_RESUME_PERMISSION_BEFORE_FORM) require(context, RESUME)
            throw BlfException(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        if (formFirst) tenantOf(context)
        val key = recordKey(context, commandId)
        val recorded = live(key)
        if (recorded != null && defect != PseudonymDefect.RUN_COMMAND_ID_IGNORED) {
            repeated(context, recorded, runId)
            return
        }
        val outcome = runCatching { applyResume(context, runId) }
        if (outcome.isSuccess || defect == PseudonymDefect.RUN_ERROR_RECORDED) commands[key] = Recorded(runId, now)
        outcome.getOrThrow()
    }

    private fun recordKey(context: SecurityContext, commandId: String): List<String> {
        fun part(value: String, dropped: PseudonymDefect) = if (defect == dropped) "" else value
        return listOf(
            part(context.tenantId.orEmpty(), PseudonymDefect.RUN_COMMAND_KEY_WITHOUT_TENANT),
            part(context.issuer, PseudonymDefect.RUN_COMMAND_KEY_WITHOUT_ISSUER),
            part(context.principalId, PseudonymDefect.RUN_COMMAND_KEY_WITHOUT_PRINCIPAL),
            commandId,
        )
    }

    /** Die Wiederholung: Vergleich des Inhalts, dann die Berechtigung der Wiederholung (SPEC-443 Nr. 4). */
    private fun repeated(context: SecurityContext, recorded: Recorded, runId: UUID) {
        val permissionFirst = defect == PseudonymDefect.RUN_REPEAT_PERMISSION_BEFORE_CONTENT
        if (permissionFirst) recheck(context)
        if (recorded.runId != runId && defect != PseudonymDefect.RUN_COMMAND_CONFLICT_IGNORED) {
            throw BlfException(ErrorCode.COMMAND_ID_CONFLICT)
        }
        tenants.late(context, "resume", TenantStates.Point.AFTER_CONTENT)
        if (!permissionFirst) recheck(context)
        tenants.late(context, "resume", TenantStates.Point.AFTER_PERMISSION)
        if (repetitionDefect == RepetitionDefect.RUN_RETENTION_FROM_REPEAT) recorded.createdAt = now
    }

    private fun applyResume(context: SecurityContext, runId: UUID) {
        val tenantId = tenantOf(context)
        if (defect == PseudonymDefect.RUN_LOOKUP_BEFORE_PERMISSION) find(context, runId)
        val allowed = RESUME in context.permissions ||
            (defect == PseudonymDefect.RUN_RESUME_WITH_READ_PERMISSION && READ in context.permissions)
        if (!allowed) throw BlfException(ErrorCode.ACCESS_DENIED)
        val run = find(context, runId)
        val quarantined = run.status == PseudonymizationRunStatus.QUARANTINED
        val resumable = quarantined || defect == PseudonymDefect.RUN_RESUME_ANY_STATE
        if (!resumable) throw BlfException(ErrorCode.PSEUDONYMIZATION_RUN_STATE_INVALID)
        val processed = if (defect == PseudonymDefect.RUN_RESUME_RESETS_PROCESSED) 0 else run.processed
        val anyTenant = defect == PseudonymDefect.RUN_IGNORES_TENANT
        val index = runs.indexOfFirst { it.second.runId == runId && (anyTenant || it.first == tenantId) }
        runs[index] = runs[index].first to run.copy(
            status = PseudonymizationRunStatus.PENDING, processed = processed,
            unreadable = if (defect == PseudonymDefect.RUN_RESUME_RESETS_UNREADABLE) 0 else run.unreadable,
        )
    }
}
