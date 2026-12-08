package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.AccountExemptionView
import io.github.pt9912.openiam.iam.api.ExemptionState.ACTIVE
import io.github.pt9912.openiam.iam.api.ExemptionState.ENDED
import io.github.pt9912.openiam.iam.testing.INVENTORY_EXEMPT
import io.github.pt9912.openiam.iam.testing.INVENTORY_LIFT
import io.github.pt9912.openiam.iam.testing.INVENTORY_READ
import java.time.Instant
import java.util.UUID

/** Ausnehmungen im Speicher, getrennt von Zielkonto und Zuordnungsauftrag (SPEC-364 Nr. 5 bis 7). */
internal class MemoryInventoryExemptions(
    private val defect: InventoryDefect?,
    private val pageDefect: PageDefect?,
    private val writes: CommandGuard<Unit>,
) {
    fun exempt(
        world: MemoryInventoryWorld,
        context: SecurityContext,
        targetId: String,
        externalId: String,
        justification: String,
        until: Instant?,
        commandId: String,
    ) = world.audited(context, "INVENTORY_ACTION", writesAccount = true) {
        writes.once(context, "exempt", commandId, listOf(targetId, externalId, justification, until),
            permit = { requireInventoryPermission(context, INVENTORY_EXEMPT) },
            replayCheck = { world.requireDecidingPerson(context) },
        ) { create(world, context, targetId, externalId, justification, until) }
    }

    private fun create(
        world: MemoryInventoryWorld,
        context: SecurityContext,
        targetId: String,
        externalId: String,
        justification: String,
        until: Instant?,
    ) {
        val target = world.targetOf(targetId)
        val person = world.requireDecidingPerson(context)
        val account = target.accounts[externalId] ?: throw rejectedByRule("EXEMPTION_INVALID")
        if (account.match?.let(world::personOf) == person && defect != InventoryDefect.EXEMPT_OWN_PERSON) {
            throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
        }
        val minimum = if (defect == InventoryDefect.EXEMPT_EMPTY_REASON) 0 else 1
        val live = until == null || until.isAfter(world.now) ||
            (defect == InventoryDefect.EXEMPT_NOW && until == world.now)
        val duplicate = world.activeExemption(targetId, externalId) != null &&
            defect != InventoryDefect.EXEMPT_DUPLICATE
        if (!live || justification.length !in minimum..MAX_REASON_LENGTH || account.managed ||
            account.adoptionInProgress || duplicate || target.adoptions.any { it.externalId == externalId }) {
            throw rejectedByRule("EXEMPTION_INVALID")
        }
        val view = AccountExemptionView(world.access.nextId(), targetId, externalId, justification, until, ACTIVE,
            world.actorRecord(context), world.causes(context), 1L)
        world.exemptions[view.exemptionId] = view
        world.exemptionAudit(context, "EXEMPTED", view, discloseReason = defect == InventoryDefect.EXEMPT_AUDIT_REASON)
    }

    fun lift(
        world: MemoryInventoryWorld,
        context: SecurityContext,
        exemptionId: UUID,
        version: Long,
        commandId: String,
    ) = world.audited(context, "INVENTORY_ACTION", writesAccount = true) {
        writes.once(context, "liftExemption", commandId, exemptionId to version,
            permit = { requireInventoryPermission(context, INVENTORY_LIFT) },
        ) {
            if (defect == InventoryDefect.LIFT_DEMANDS_PERSON) world.requireDecidingPerson(context)
            val view = world.exemptions[exemptionId] ?: throw rejected(ErrorCode.OBJECT_NOT_FOUND)
            if (view.state == ENDED && defect != InventoryDefect.LIFT_ACCEPTS_ENDED) {
                throw rejectedByRule("EXEMPTION_STATE_INVALID")
            }
            if (view.version != version && defect != InventoryDefect.LIFT_IGNORES_VERSION) {
                throw rejected(ErrorCode.OBJECT_VERSION_CONFLICT)
            }
            val ended = view.copy(state = ENDED, version = view.version + 1,
                justification = view.justification.takeIf { defect == InventoryDefect.LIFT_RETAINS_REASON })
            if (defect == InventoryDefect.LIFT_DELETES_RECORD) world.exemptions.remove(exemptionId)
            else world.exemptions[exemptionId] = ended
            world.exemptionAudit(context, "LIFTED", ended)
        }
    }

    fun list(world: MemoryInventoryWorld, context: SecurityContext, targetId: String, cursor: String?, limit: Int?) =
        world.audited(context, "INVENTORY_ACTION") {
            limitBetween(pageDefect, limit, { requireListPermission(world, context, targetId) }) {
                world.targetOf(targetId)
            }
            val visible = world.exemptions.values.filter { view ->
                (view.targetId == targetId || defect == InventoryDefect.EXEMPTIONS_OTHER_TARGET) &&
                    (view.state != ENDED || defect != InventoryDefect.EXEMPTIONS_DROPS_ENDED)
            }
            val sortDefect = when (defect) {
                InventoryDefect.EXEMPTIONS_UNSORTED -> PageDefect.UNSORTED
                InventoryDefect.EXEMPTIONS_SIGNED_ORDER -> PageDefect.SIGNED_ORDER
                else -> pageDefect
            }
            val ordered = byId(visible, { it.exemptionId }, sortDefect)
            pageOf(ordered, { it.exemptionId.toString() }, cursor, limit, pageDefect)
        }

    private fun requireListPermission(world: MemoryInventoryWorld, context: SecurityContext, targetId: String) {
        if (defect == InventoryDefect.EXEMPTIONS_EXISTENCE_BEFORE_PERMISSION) world.targetOf(targetId)
        if (defect == InventoryDefect.EXEMPTIONS_SKIPS_OWN_PERMISSION && targetId in world.targets) return
        requireInventoryPermission(context, INVENTORY_READ)
    }
}

private const val MAX_REASON_LENGTH = 1024
