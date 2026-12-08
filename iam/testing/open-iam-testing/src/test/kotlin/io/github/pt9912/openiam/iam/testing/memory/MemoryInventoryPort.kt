package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.AssignmentEntry
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.api.InventoryClassification
import io.github.pt9912.openiam.iam.api.InventoryPort
import io.github.pt9912.openiam.iam.api.InventoryReport
import io.github.pt9912.openiam.iam.api.InventoryRunState.COMPLETED
import io.github.pt9912.openiam.iam.api.InventoryRunState.RUNNING
import io.github.pt9912.openiam.iam.api.InventoryRunView
import io.github.pt9912.openiam.iam.testing.INVENTORY_ASSIGN
import io.github.pt9912.openiam.iam.testing.INVENTORY_READ
import io.github.pt9912.openiam.iam.testing.INVENTORY_RUN
import io.github.pt9912.openiam.iam.testing.TENANT_A
import io.github.pt9912.openiam.iam.testing.TENANT_B
import java.time.Instant
import java.util.UUID

/** Die Operationen der Bestandsaufnahme über den gemeinsamen, mandantenscharfen Speicher. */
internal class MemoryInventoryPort(
    private val root: MemoryInventoryWorld,
    private val defect: InventoryDefect? = null,
    private val pageDefect: PageDefect? = null,
) : InventoryPort {
    private val requests = CommandGuard<InventoryRunView>(null)
    private val writes = CommandGuard<Unit>(null)
    private val assignments = MemoryInventoryAssignments(defect)
    private val exemptions = MemoryInventoryExemptions(defect, pageDefect, writes)

    override fun request(context: SecurityContext, targetId: String, commandId: String): InventoryRunView {
        val world = tenant(context)
        return world.audited(context, "INVENTORY_RUN") {
            requests.once(context, "request", commandId, targetId,
                permit = { requireInventoryPermission(context, INVENTORY_RUN) },
                replayReruns = defect == InventoryDefect.REQUEST_REPLAY_AS_NEW,
            ) { start(world, context, targetId) }
        }
    }

    private fun start(world: MemoryInventoryWorld, context: SecurityContext, targetId: String): InventoryRunView {
        val target = world.targetOf(targetId, readForeign = defect == InventoryDefect.REQUEST_FOREIGN_TARGET)
        if (target.definition.mapping == null && defect != InventoryDefect.REQUEST_NO_MAPPING) {
            throw rejected(ErrorCode.CONNECTOR_CONFIGURATION_INVALID)
        }
        if (defect != InventoryDefect.REQUEST_SECOND_ACTIVE && target.runs.values.any { it.state == RUNNING }) {
            throw rejectedByRule("INVENTORY_RUN_ACTIVE")
        }
        val run = InventoryRunView(world.access.nextId(), targetId, target.definition.mappingVersion, RUNNING,
            world.actorRecord(context), world.now, null, null, world.causes(context), 1L)
        target.runs[run.runId] = run
        world.runAudit(context, "REQUEST", run)
        return run
    }

    override fun report(context: SecurityContext, targetId: String, cursor: String?, limit: Int?): InventoryReport {
        val world = tenant(context)
        return world.audited(context, "INVENTORY_RUN") {
            val target = limitBetween(pageDefect, limit, { requireInventoryPermission(context, INVENTORY_READ) }) {
                world.targetOf(targetId)
            }
            val completed = target.runs.values.filter { it.state == COMPLETED }.maxByOrNull { it.startedAt }
            if (completed == null && defect == InventoryDefect.REPORT_EMPTY_WITHOUT_RUN) {
                return@audited InventoryReport(UUID(0L, 0L), IamPage(emptyList(), null))
            }
            if (completed == null) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
            val run = if (defect == InventoryDefect.REPORT_NEWEST_RUN) {
                target.runs.values.maxBy { it.startedAt }
            } else completed
            val ordered = target.reports[run.runId].orEmpty().let { rows ->
                if (defect == InventoryDefect.REPORT_TEXT_ORDER) rows.sortedBy { it.view.entryNo.toString() }
                else rows.sortedBy { it.view.entryNo }
            }
            val rows = ordered.map { row ->
                val view = row.view
                view.copy(attributes = view.attributes.map { field ->
                    val source = row.sourceAttributes[field.name]
                    val hidden = source != null && view.identityIds.any { !world.mayRead(context, it, source) }
                    val hideOrphan = defect == InventoryDefect.REPORT_MASKS_ORPHAN &&
                        view.classification == InventoryClassification.ORPHANED
                    if ((hideOrphan || hidden) && defect != InventoryDefect.REPORT_EXPOSES_HIDDEN) {
                        field.copy(value = null, masked = true)
                    } else field
                })
            }
            world.runAudit(context, "READ_REPORT", run)
            InventoryReport(run.runId, pageOf(rows, { it.entryNo.toString() }, cursor, limit, pageDefect))
        }
    }

    override fun previewAssignment(context: SecurityContext, targetId: String, entries: List<AssignmentEntry>) =
        tenant(context).let { world ->
            world.audited(context, "INVENTORY_ACTION") {
                requireInventoryPermission(context, INVENTORY_ASSIGN)
                assignments.preview(world, context, targetId, entries)
            }
        }

    override fun assign(
        context: SecurityContext,
        targetId: String,
        entries: List<AssignmentEntry>,
        previewDigest: String,
        commandId: String,
    ) {
        val world = tenant(context)
        world.audited(context, "INVENTORY_ACTION", writesAccount = true) {
            writes.once(context, "assign", commandId, Triple(targetId, entries.toList(), previewDigest),
                permit = { requireInventoryPermission(context, INVENTORY_ASSIGN) },
                replayCheck = { world.requireDecidingPerson(context) },
            ) { assignments.assign(world, context, targetId, entries, previewDigest) }
        }
    }

    override fun exempt(
        context: SecurityContext,
        targetId: String,
        externalId: String,
        justification: String,
        until: Instant?,
        commandId: String,
    ) = exemptions.exempt(tenant(context), context, targetId, externalId, justification, until,
        commandId)

    override fun liftExemption(context: SecurityContext, exemptionId: UUID, expectedVersion: Long, commandId: String) =
        exemptions.lift(tenant(context), context, exemptionId, expectedVersion, commandId)

    override fun exemptions(context: SecurityContext, targetId: String, cursor: String?, limit: Int?) =
        exemptions.list(tenant(context), context, targetId, cursor, limit)
    private fun tenant(context: SecurityContext): MemoryInventoryWorld =
        when (val id = context.tenantId ?: throw rejected(ErrorCode.TENANT_CONTEXT_MISSING)) {
            TENANT_A, TENANT_B -> root.forTenant(id)
            else -> throw rejected(ErrorCode.TENANT_UNKNOWN)
        }

}
