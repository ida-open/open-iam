package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PseudonymizationRunPage
import io.github.pt9912.openiam.blf.api.PseudonymizationRunPort
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.PseudonymizationRunView
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.testing.PseudonymizationRunFixture
import java.time.Instant
import java.util.UUID

private const val READ = "pseudonymization.run.read"
private const val RESUME = "pseudonymization.run.resume"
private const val DEFAULT_LIMIT = 100
private const val MAX_LIMIT = 1000

/** `PseudonymizationRunPort` im Speicher mit der Fixture dahinter (SPEC-484 Nr. 3 bis Nr. 5). */
class MemoryPseudonymizationRuns(
    private val defect: PseudonymDefect?,
) : PseudonymizationRunPort, PseudonymizationRunFixture {
    private val runs = ArrayList<Pair<TenantId, PseudonymizationRunView>>()

    @Synchronized
    override fun seed(tenantId: TenantId, run: PseudonymizationRunView) {
        runs += tenantId to run
    }

    override fun principal(tenantId: TenantId, principalId: String, permissions: Set<String>) =
        SecurityContext(
            principalId, "USER", "contract-issuer", tenantId.value, null, permissions, Instant.EPOCH, "corr",
        )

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
        require(context, READ)
        return find(context, runId)
    }

    private class Recorded(val runId: UUID)

    private val commands = HashMap<List<String>, Recorded>()

    @Synchronized
    override fun resume(context: SecurityContext, runId: UUID, commandId: String) {
        val key = listOf(context.tenantId.orEmpty(), context.issuer, context.principalId, commandId)
        val recorded = commands[key]
        if (recorded != null && defect != PseudonymDefect.RUN_COMMAND_ID_IGNORED) {
            if (recorded.runId != runId && defect != PseudonymDefect.RUN_COMMAND_CONFLICT_IGNORED) {
                throw BlfException(ErrorCode.COMMAND_ID_CONFLICT)
            }
            return
        }
        applyResume(context, runId)
        commands[key] = Recorded(runId)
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
        runs[index] = runs[index].first to run.copy(status = PseudonymizationRunStatus.PENDING, processed = processed)
    }
}
