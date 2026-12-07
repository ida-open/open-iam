package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.iam.api.AssignmentEndReason
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import io.github.pt9912.openiam.iam.testing.UNSIGNED_ID_ORDER
import java.time.Instant
import java.util.UUID

internal const val GOVERNANCE_DUE_BATCH_SIZE = 500

internal enum class AccessDueDefect {
    START_EARLY,
    START_LATE,
    START_ONLY_AT_DUE,
    END_EARLY,
    END_LATE,
    END_ONLY_AT_DUE,
    END_WRONG_REASON,
    START_WITHOUT_RELATION,
    END_KEEPS_RELATION,
    ENDED_PROCESSED_AGAIN,
    STARTS_BEFORE_ENDING,
    STARTS_BEFORE_FIRST_ACTIVATION,
}

/** Zeitsteuerung und Rollen-Neuberechnung im Testdouble (SPEC-315 Nr. 4–7, SPEC-531). */
internal class MemoryAccessWork(private val world: MemoryAccessWorld, private val defect: AccessDueDefect? = null) :
    IamBackgroundWorkPort {
    private class Due(val id: UUID, val at: Instant, val ending: Boolean, val apply: () -> Unit)

    @Synchronized
    override fun runDue(work: IamBackgroundWork, scope: WorkScope): WorkResult {
        val process: (MemoryAccessWorld) -> WorkResult = when (work) {
            IamBackgroundWork.ASSIGNMENT_DUE -> ::run
            IamBackgroundWork.ROLE_RECALCULATION -> { tenant -> tenant.recalculation.run() }
            else -> throw rejected(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
        return when (scope) {
            is WorkScope.Tenant -> {
                val ignoresScope = work == IamBackgroundWork.ROLE_RECALCULATION &&
                    world.recalculation.defect == RoleRecalculationDefect.WORKS_FOREIGN_QUEUE
                process(if (ignoresScope) world else worldFor(scope.tenantId))
            }
            WorkScope.AllTenants -> {
                val a = process(world)
                val b = process(world.forTenant(ContractTenants.B.value))
                WorkResult(a.processed + b.processed, a.more || b.more)
            }
            WorkScope.Installation -> throw rejected(ErrorCode.SCHEMA_VALIDATION_FAILED)
        }
    }

    private fun worldFor(tenantId: TenantId): MemoryAccessWorld =
        when (tenantId) {
            ContractTenants.A, ContractTenants.B -> world.forTenant(tenantId.value)
            else -> throw rejected(ErrorCode.TENANT_UNKNOWN)
        }

    private fun run(tenant: MemoryAccessWorld): WorkResult {
        val due = tenant.assignments.values.mapNotNull { assignmentDue(tenant, it) } +
            tenant.grants.values.mapNotNull { grantDue(tenant, it) }
        val endsFirst = defect != AccessDueDefect.STARTS_BEFORE_ENDING
        val order = compareBy<Due> { it.ending != endsFirst }.thenBy { it.at }.thenBy(UNSIGNED_ID_ORDER) { it.id }
        val selected = due.sortedWith(order).take(GOVERNANCE_DUE_BATCH_SIZE)
        selected.forEach { it.apply() }
        return WorkResult(selected.size, due.size > selected.size)
    }

    private fun assignmentDue(tenant: MemoryAccessWorld, entry: AssignmentEntry): Due? {
        val ends = ends(entry.state, entry.validTo, tenant.now)
        if (ends) return Due(entry.id, requireNotNull(entry.validTo), true) { updateAssignment(tenant, entry, true) }
        if (!starts(tenant, entry.identityId, entry.state, entry.validFrom)) return null
        return Due(entry.id, entry.validFrom, false) { updateAssignment(tenant, entry, false) }
    }

    private fun grantDue(tenant: MemoryAccessWorld, entry: GrantEntry): Due? {
        val ends = ends(entry.state, entry.validTo, tenant.now)
        if (ends) return Due(entry.id, requireNotNull(entry.validTo), true) { updateGrant(tenant, entry, true) }
        if (!starts(tenant, entry.identityId, entry.state, entry.validFrom)) return null
        return Due(entry.id, entry.validFrom, false) { updateGrant(tenant, entry, false) }
    }

    private fun ends(state: AssignmentState, validTo: Instant?, now: Instant): Boolean {
        if (validTo == null) return false
        if (state == AssignmentState.ENDED && defect != AccessDueDefect.ENDED_PROCESSED_AGAIN) return false
        return reached(validTo, now, AccessDueDefect.END_EARLY, AccessDueDefect.END_LATE, AccessDueDefect.END_ONLY_AT_DUE)
    }

    private fun starts(world: MemoryAccessWorld, identityId: UUID, state: AssignmentState, validFrom: Instant) =
        state == AssignmentState.SCHEDULED && reached(validFrom, world.now, AccessDueDefect.START_EARLY,
            AccessDueDefect.START_LATE, AccessDueDefect.START_ONLY_AT_DUE) &&
            (world.identities[identityId]?.everActive == true || defect == AccessDueDefect.STARTS_BEFORE_FIRST_ACTIVATION)

    private fun reached(
        due: Instant,
        now: Instant,
        early: AccessDueDefect,
        late: AccessDueDefect,
        exactOnly: AccessDueDefect,
    ) = when (defect) {
        early -> !now.plusSeconds(1).isBefore(due)
        late -> now.isAfter(due)
        exactOnly -> now == due
        else -> !now.isBefore(due)
    }

    private fun updateAssignment(tenant: MemoryAccessWorld, entry: AssignmentEntry, ending: Boolean) {
        entry.state = if (ending) AssignmentState.ENDED else AssignmentState.ACTIVE
        entry.endReason = if (ending) endReason() else null
        val previousRelation = entry.relationPresent
        entry.relationPresent = relationPresent(ending, previousRelation)
        entry.version++
        tenant.effects.assignment(entry, tenant.now, if (ending) "END" else "START", previousRelation = previousRelation)
    }

    private fun updateGrant(tenant: MemoryAccessWorld, entry: GrantEntry, ending: Boolean) {
        entry.state = if (ending) AssignmentState.ENDED else AssignmentState.ACTIVE
        entry.endReason = if (ending) endReason().name else null
        val previousRelation = entry.relationPresent
        entry.relationPresent = relationPresent(ending, previousRelation)
        entry.version++
        tenant.effects.grant(entry, tenant.now, if (ending) "END" else "START", previousRelation = previousRelation)
    }

    private fun endReason() =
        if (defect == AccessDueDefect.END_WRONG_REASON) AssignmentEndReason.REVOKED else AssignmentEndReason.EXPIRED

    private fun relationPresent(ending: Boolean, before: Boolean) = when {
        ending && defect == AccessDueDefect.END_KEEPS_RELATION -> before
        ending -> false
        else -> defect != AccessDueDefect.START_WITHOUT_RELATION
    }
}
