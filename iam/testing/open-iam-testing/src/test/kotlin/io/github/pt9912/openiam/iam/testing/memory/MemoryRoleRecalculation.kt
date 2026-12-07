package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.CatalogChangeState
import io.github.pt9912.openiam.iam.api.RoleDefinition
import io.github.pt9912.openiam.iam.testing.RoleRecalculationJobView
import io.github.pt9912.openiam.iam.testing.UNSIGNED_ID_ORDER
import java.util.UUID

internal enum class RoleRecalculationDefect {
    MISSING_JOB,
    EARLY_JOB,
    METADATA_JOB,
    WRONG_ROLE,
    WRONG_ORIGIN,
    MISSING_ACTOR,
    MISSING_PERSON,
    WRONG_PERSON,
    READS_FOREIGN_QUEUE,
    WORKS_FOREIGN_QUEUE,
    RETAINS_JOB,
    COUNTS_CONSUMED_JOB,
    DROPS_EQUAL_READS,
}

/** Rollenaufträge und der nächste zu bearbeitende Ausschnitt je Auftrag im Speicher (SPEC-308 Nr. 5 b)). */
internal class MemoryRoleRecalculation(private val world: MemoryAccessWorld) {
    private class Pending(val view: RoleRecalculationJobView, var through: UUID? = null)

    private val queue = ArrayDeque<Pending>()
    var defect: RoleRecalculationDefect? = null
    private var lastResult = WorkResult(0, false)

    fun reset() {
        queue.clear()
        lastResult = WorkResult(0, false)
    }

    fun pending(): List<RoleRecalculationJobView> {
        val records = queue.map { it.view }
        return if (defect == RoleRecalculationDefect.DROPS_EQUAL_READS) records.distinct() else records
    }

    fun onChange(context: SecurityContext, change: ChangeData<RoleDefinition>, before: RoleDefinition?, after: RoleDefinition?) {
        if (defect == RoleRecalculationDefect.MISSING_JOB) return
        val queuesOnProposal = defect == RoleRecalculationDefect.EARLY_JOB && change.state == CatalogChangeState.PENDING
        if (change.state != CatalogChangeState.APPLIED && !queuesOnProposal) return

        val changed = before?.permissions.orEmpty().toSet() != after?.permissions.orEmpty().toSet()
        val queuesOnMetadata = defect == RoleRecalculationDefect.METADATA_JOB &&
            effectiveAssignments(change.objectId).any()
        if (!changed && !queuesOnMetadata) return
        val roleId = if (defect == RoleRecalculationDefect.WRONG_ROLE) UUID(0, 0) else change.objectId
        val approver = change.decidedBy ?: world.actorRecord(context)
        val actors = records(change.requestedBy, approver)
        val origin = if (defect == RoleRecalculationDefect.WRONG_ORIGIN) CauseOrigin.COMMAND else CauseOrigin.APPROVAL
        queue.addLast(Pending(RoleRecalculationJobView(roleId, CauseSet.of(setOf(origin), actors))))
    }

    private fun records(proposer: ActorRecord, approver: ActorRecord): Set<ActorRecord> = when (defect) {
        RoleRecalculationDefect.MISSING_ACTOR -> setOf(approver)
        RoleRecalculationDefect.MISSING_PERSON -> setOf(proposer.copy(personId = null), approver)
        RoleRecalculationDefect.WRONG_PERSON -> setOf(proposer.copy(personId = approver.personId), approver)
        else -> setOf(proposer, approver)
    }

    private fun effectiveAssignments(roleId: UUID) = world.assignments.values.asSequence().filter {
        it.roleId == roleId && it.state == AssignmentState.ACTIVE &&
            !it.validFrom.isAfter(world.now) && (it.validTo == null || it.validTo.isAfter(world.now))
    }

    fun run(): WorkResult {
        val job = queue.firstOrNull() ?: return if (defect == RoleRecalculationDefect.COUNTS_CONSUMED_JOB) {
            lastResult
        } else WorkResult(0, false)
        val past = job.through
        val candidates = effectiveAssignments(job.view.roleId).map { it.identityId }
            .filter { past == null || UNSIGNED_ID_ORDER.compare(it, past) > 0 }
            .distinct().sortedWith(UNSIGNED_ID_ORDER).take(GOVERNANCE_DUE_BATCH_SIZE + 1).toList()

        val group = candidates.take(GOVERNANCE_DUE_BATCH_SIZE)
        val restInJob = candidates.size > group.size
        val more = restInJob || queue.size > 1
        if (restInJob) job.through = group.last()
        else if (defect != RoleRecalculationDefect.RETAINS_JOB) queue.removeFirst()
        return WorkResult(group.size, more).also { lastResult = it }
    }
}
