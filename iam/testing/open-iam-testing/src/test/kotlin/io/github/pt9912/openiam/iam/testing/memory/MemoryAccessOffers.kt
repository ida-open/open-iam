package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.iam.testing.CatalogEvidence
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.AccessOfferChangeView
import io.github.pt9912.openiam.iam.api.AccessOfferDefinition
import io.github.pt9912.openiam.iam.api.AccessOfferDefinitionInput
import io.github.pt9912.openiam.iam.api.AccessOfferPort
import io.github.pt9912.openiam.iam.api.AccessOfferView
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.ApprovalStage
import io.github.pt9912.openiam.iam.api.ApprovalStageKind
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.CatalogChangeState
import io.github.pt9912.openiam.iam.api.ChangeKind
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.api.IdentityKind
import java.util.UUID

/** Eingespielte Verletzung der Definition eines Angebots (SPEC-423 Nr. 1 bis Nr. 3); ohne sie gilt der Vertrag. */
enum class OfferRuleDefect {
    RELATION_UNDECLARED_ACCEPTED,
    NAME_EMPTY_ACCEPTED,
    NAME_LENGTH_UNBOUNDED,
    NAME_255_REJECTED,
    DESCRIPTION_EMPTY_ACCEPTED,
    DESCRIPTION_LENGTH_UNBOUNDED,
    DESCRIPTION_1024_REJECTED,
    STAGES_EMPTY_ACCEPTED,
    STAGES_FOUR_ACCEPTED,
    MANAGER_APPROVALS_UNCHECKED,
    OWNERS_APPROVALS_THREE_ACCEPTED,
    NAMED_APPROVERS_FEWER_ACCEPTED,
    RESPONSIBLE_MISSING_ACCEPTED,
    RESPONSIBLE_WITHOUT_OWNERS_ACCEPTED,
    RESPONSIBLE_EQUALS_RELATION_ACCEPTED,
    RESPONSIBLE_UNDECLARED_ACCEPTED,
    KINDS_EMPTY_ACCEPTED,
    KINDS_DUPLICATE_ACCEPTED,
    MAX_DAYS_ZERO_ACCEPTED,
    MAX_DAYS_ONE_REJECTED,
    RELATION_UNIQUENESS_UNCHECKED,
    RELATION_UNIQUENESS_IGNORES_PENDING,
    UPDATE_MAY_CHANGE_RELATION,
    DEFAULT_APPROVAL_REQUIRED_FALSE,
    DEFAULT_STAGES_MANAGER,
    DEFAULT_KINDS_SERVICE,
    UPDATE_NULL_APPROVAL_REQUIRED_ACCEPTED,
    UPDATE_NULL_STAGES_ACCEPTED,
    UPDATE_NULL_KINDS_ACCEPTED,
    OWN_GRANT_UNCHECKED,
    OWN_GRANT_OF_THE_IDENTITY_ONLY,
    OWN_GRANT_OF_ANY_RELATION,
    OWN_GRANT_ON_REJECT,
    OWN_GRANT_IGNORES_SCHEDULED,
    OWN_GRANT_NOT_ON_DELETE,
    UPDATE_MOVE_TO_TAKEN_ACCEPTED,
}

private val OWNERS_STAGE = listOf(ApprovalStage(ApprovalStageKind.OWNERS, 1, null))

/** `AccessOfferPort` im Speicher nach SPEC-423 und SPEC-314. */
class MemoryAccessOffers(
    private val world: MemoryAccessWorld,
    change: ChangeDefect? = null,
    private val rule: OfferRuleDefect? = null,
) : AccessOfferPort {
    private val engine = ChangeEngine(
        world, world.offers,
        Perms("access.offer.change.propose", "access.offer.change.approve", "access.offer.read"), change, CatalogEvidence.OFFER,
    )

    private fun on(x: OfferRuleDefect) = rule == x

    override fun propose(
        context: SecurityContext,
        offerId: UUID?,
        kind: ChangeKind,
        proposed: AccessOfferDefinitionInput?,
        expectedVersion: Long?,
        commandId: String,
    ): AccessOfferChangeView = engine.propose(context, offerId, kind, expectedVersion, commandId, proposed) {
        define(kind, offerId, proposed)
    }.view()

    override fun decide(
        context: SecurityContext,
        changeId: UUID,
        decision: ApprovalDecision,
        expectedVersion: Long,
        commandId: String,
    ): AccessOfferChangeView =
        engine.decide(context, changeId, decision, expectedVersion, commandId) { change, c ->
            if (decision == ApprovalDecision.APPROVE) checkOwnGrant(change, c)
        }.also { rejectOwnGrantOnReject(it, decision, context) }.view()

    override fun withdraw(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String) =
        engine.withdraw(context, changeId, expectedVersion, commandId).view()

    override fun get(context: SecurityContext, offerId: UUID) = engine.get(context, offerId).view()

    override fun list(context: SecurityContext, cursor: String?, limit: Int?): IamPage<AccessOfferView> =
        engine.list(context, cursor, limit).let { IamPage(it.items.map { stored -> stored.view() }, it.nextCursor) }

    private fun Stored<AccessOfferDefinition>.view() = AccessOfferView(id, def, version)

    private fun ChangeData<AccessOfferDefinition>.view() = AccessOfferChangeView(
        changeId, objectId, kind, baseVersion, proposed, requestedBy, requestedAt, state, decidedBy, decidedAt, version,
    )

    private fun define(kind: ChangeKind, id: UUID?, input: AccessOfferDefinitionInput?): AccessOfferDefinition {
        val given = input ?: throw rejectedByRule("ACCESS_OFFER_INVALID")
        if (kind == ChangeKind.UPDATE) {
            val missing = listOf(
                OfferRuleDefect.UPDATE_NULL_APPROVAL_REQUIRED_ACCEPTED to (given.approvalRequired == null),
                OfferRuleDefect.UPDATE_NULL_STAGES_ACCEPTED to (given.approvalStages == null),
                OfferRuleDefect.UPDATE_NULL_KINDS_ACCEPTED to (given.identityKinds == null),
            )
            if (missing.any { (x, absent) -> absent && !on(x) }) throw rejectedByRule("ACCESS_OFFER_INVALID")
        }
        val definition = AccessOfferDefinition(
            given.name, given.description, given.relationTypeId,
            given.approvalRequired ?: !on(OfferRuleDefect.DEFAULT_APPROVAL_REQUIRED_FALSE),
            given.approvalStages ?: if (on(OfferRuleDefect.DEFAULT_STAGES_MANAGER)) {
                listOf(ApprovalStage(ApprovalStageKind.MANAGER, 1, null))
            } else OWNERS_STAGE,
            given.identityKinds ?: listOf(
                if (on(OfferRuleDefect.DEFAULT_KINDS_SERVICE)) IdentityKind.SERVICE else IdentityKind.PERSON,
            ),
            given.maxAccessDays, given.responsibleRelationTypeId, given.displayAttributeId, given.extensions,
        )
        validate(definition)
        checkRelation(kind, id, definition)
        return definition
    }

    private fun validate(d: AccessOfferDefinition) {
        val stages = d.approvalStages
        val owners = stages.any { it.kind == ApprovalStageKind.OWNERS }
        val checks = listOf(
            OfferRuleDefect.RELATION_UNDECLARED_ACCEPTED to (d.relationTypeId !in world.relations),
            OfferRuleDefect.NAME_EMPTY_ACCEPTED to d.name.isEmpty(),
            OfferRuleDefect.NAME_LENGTH_UNBOUNDED to (d.name.length > 255),
            OfferRuleDefect.DESCRIPTION_EMPTY_ACCEPTED to d.description.isEmpty(),
            OfferRuleDefect.DESCRIPTION_LENGTH_UNBOUNDED to (d.description.length > 1024),
            OfferRuleDefect.STAGES_EMPTY_ACCEPTED to stages.isEmpty(),
            OfferRuleDefect.STAGES_FOUR_ACCEPTED to (stages.size > 3),
            OfferRuleDefect.MANAGER_APPROVALS_UNCHECKED to
                stages.any { it.kind == ApprovalStageKind.MANAGER && it.approvals != 1 },
            OfferRuleDefect.OWNERS_APPROVALS_THREE_ACCEPTED to
                stages.any { it.kind == ApprovalStageKind.OWNERS && (it.approvals > 2 || it.approvals < 1) },
            OfferRuleDefect.NAMED_APPROVERS_FEWER_ACCEPTED to stages.any {
                it.kind == ApprovalStageKind.NAMED && (it.approvers?.size ?: 0) < it.approvals
            },
            OfferRuleDefect.RESPONSIBLE_MISSING_ACCEPTED to (owners && d.responsibleRelationTypeId == null),
            OfferRuleDefect.RESPONSIBLE_WITHOUT_OWNERS_ACCEPTED to (!owners && d.responsibleRelationTypeId != null),
            OfferRuleDefect.RESPONSIBLE_EQUALS_RELATION_ACCEPTED to (d.responsibleRelationTypeId == d.relationTypeId),
            OfferRuleDefect.RESPONSIBLE_UNDECLARED_ACCEPTED to
                (d.responsibleRelationTypeId != null && d.responsibleRelationTypeId !in world.relations),
            OfferRuleDefect.KINDS_EMPTY_ACCEPTED to d.identityKinds.isEmpty(),
            OfferRuleDefect.KINDS_DUPLICATE_ACCEPTED to (d.identityKinds.toSet().size != d.identityKinds.size),
            OfferRuleDefect.MAX_DAYS_ZERO_ACCEPTED to (d.maxAccessDays != null && d.maxAccessDays!! < 1),
        )
        val strict = listOf(
            OfferRuleDefect.NAME_255_REJECTED to (d.name.length == 255),
            OfferRuleDefect.DESCRIPTION_1024_REJECTED to (d.description.length == 1024),
            OfferRuleDefect.MAX_DAYS_ONE_REJECTED to (d.maxAccessDays == 1),
        )
        val broken = checks.any { (x, violated) -> violated && !on(x) } || strict.any { (x, hit) -> hit && on(x) }
        if (broken) throw rejectedByRule("ACCESS_OFFER_INVALID")
    }

    private fun checkRelation(kind: ChangeKind, id: UUID?, d: AccessOfferDefinition) {
        val taken = world.offers.values.any { it.id != id && it.def.relationTypeId == d.relationTypeId }
        val open = engine.changes.values.any {
            it.state == CatalogChangeState.PENDING && it.kind == ChangeKind.CREATE &&
                it.proposed?.relationTypeId == d.relationTypeId
        }
        val duplicate = (taken && !on(OfferRuleDefect.RELATION_UNIQUENESS_UNCHECKED)) ||
            (open && !on(OfferRuleDefect.RELATION_UNIQUENESS_IGNORES_PENDING) &&
                !on(OfferRuleDefect.RELATION_UNIQUENESS_UNCHECKED))
        val moved = kind == ChangeKind.UPDATE && world.offers[id]?.def?.relationTypeId != d.relationTypeId &&
            !on(OfferRuleDefect.UPDATE_MAY_CHANGE_RELATION)
        if (moved && taken && on(OfferRuleDefect.UPDATE_MOVE_TO_TAKEN_ACCEPTED)) return
        if (moved) throw rejectedByRule("ACCESS_OFFER_INVALID")
        if (duplicate) throw rejectedByRule("UNIQUENESS_VIOLATED")
    }

    private fun ownGrants(c: SecurityContext, relationTypeId: String): Boolean {
        val person = world.personOf(c)
        val own = world.identities.filterValues { it.person == person }.keys +
            setOfNotNull(c.identityId?.let(UUID::fromString))
        val identities = if (on(OfferRuleDefect.OWN_GRANT_OF_THE_IDENTITY_ONLY)) {
            setOfNotNull(c.identityId?.let(UUID::fromString))
        } else own
        return world.grants.values.any {
            it.identityId in identities &&
                (on(OfferRuleDefect.OWN_GRANT_OF_ANY_RELATION) || it.relationTypeId == relationTypeId) &&
                (it.state == AssignmentState.ACTIVE ||
                    (it.state == AssignmentState.SCHEDULED && !on(OfferRuleDefect.OWN_GRANT_IGNORES_SCHEDULED)))
        }
    }

    private fun relationOf(change: ChangeData<AccessOfferDefinition>) =
        change.proposed?.relationTypeId ?: world.offers[change.objectId]?.def?.relationTypeId.orEmpty()

    private fun checkOwnGrant(change: ChangeData<AccessOfferDefinition>, c: SecurityContext) {
        val skipped = on(OfferRuleDefect.OWN_GRANT_UNCHECKED) ||
            (on(OfferRuleDefect.OWN_GRANT_NOT_ON_DELETE) && change.kind == ChangeKind.DELETE)
        if (!skipped && ownGrants(c, relationOf(change))) throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
    }

    private fun rejectOwnGrantOnReject(
        change: ChangeData<AccessOfferDefinition>,
        decision: ApprovalDecision,
        c: SecurityContext,
    ) {
        if (decision == ApprovalDecision.REJECT && on(OfferRuleDefect.OWN_GRANT_ON_REJECT)) checkOwnGrant(change, c)
    }
}
