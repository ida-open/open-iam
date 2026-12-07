package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.iam.testing.CatalogEvidence
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.ApprovalStage
import io.github.pt9912.openiam.iam.api.ApprovalStageKind
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.CatalogChangeState
import io.github.pt9912.openiam.iam.api.ChangeKind
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.RoleCatalogPort
import io.github.pt9912.openiam.iam.api.RoleChangeView
import io.github.pt9912.openiam.iam.api.RoleDefinition
import io.github.pt9912.openiam.iam.api.RoleDefinitionInput
import io.github.pt9912.openiam.iam.api.RoleView
import java.util.UUID

/** Eingespielte Verletzung der Definition einer Rolle (SPEC-308 Nr. 1 und Nr. 3 b)); ohne sie gilt der Vertrag. */
enum class RoleRuleDefect {
    PERMISSION_CHARS_UNCHECKED,
    PERMISSION_EMPTY_ACCEPTED,
    PERMISSION_LENGTH_UNBOUNDED,
    PERMISSION_LENGTH_128_REJECTED,
    PERMISSION_DUPLICATES_ACCEPTED,
    STAGES_EMPTY_ACCEPTED,
    STAGES_FOUR_ACCEPTED,
    STAGES_THREE_REJECTED,
    MANAGER_APPROVALS_UNCHECKED,
    MANAGER_REPEATABLE,
    MANAGER_APPROVERS_ACCEPTED,
    OWNERS_APPROVERS_ACCEPTED,
    OWNERS_APPROVALS_ZERO_ACCEPTED,
    OWNERS_APPROVALS_THREE_ACCEPTED,
    OWNERS_APPROVALS_TWO_REJECTED,
    NAMED_APPROVALS_THREE_ACCEPTED,
    NAMED_APPROVERS_MISSING_ACCEPTED,
    NAMED_APPROVERS_FEWER_ACCEPTED,
    NAMED_APPROVERS_DUPLICATE_ACCEPTED,
    OWNERS_EMPTY_ACCEPTED,
    OWNERS_FEWER_THAN_APPROVALS_ACCEPTED,
    OWNERS_DUPLICATE_ACCEPTED,
    KINDS_EMPTY_ACCEPTED,
    KINDS_DUPLICATE_ACCEPTED,
    MAX_DAYS_ZERO_ACCEPTED,
    MAX_DAYS_ONE_REJECTED,
    NAME_DUPLICATE_ACCEPTED,
    DEFAULT_APPROVAL_REQUIRED_FALSE,
    DEFAULT_STAGES_MANAGER,
    DEFAULT_KINDS_SERVICE,
    UPDATE_NULL_APPROVAL_REQUIRED_ACCEPTED,
    UPDATE_NULL_STAGES_ACCEPTED,
    UPDATE_NULL_KINDS_ACCEPTED,
    OWNER_PERSON_UNCHECKED,
    OWNER_PERSON_COMPARED_BY_PRINCIPAL,
    OWNER_NEEDS_NO_IDENTITY,
    APPROVE_OWNER_PERSON_UNCHECKED,
    APPROVE_OWNER_COMPARED_BY_PRINCIPAL,
    CHANGE_STALE,
    CHANGE_DENIED_WHEN_CLOSED,
    PERMISSION_CHARS_RANGE_A_TO_Z_LOWER,
    CHANGE_UNKNOWN_AS_DENIED,
    CHANGE_UNCHECKED,
    CHANGE_ANY_ROLE_PERMISSION,
    CHANGE_EXISTENCE_BEFORE_PERMISSION,
    OWN_ROLE_UNCHECKED,
    OWN_ROLE_OF_THE_IDENTITY_ONLY,
    OWN_ROLE_IGNORES_SERVICE,
    OWN_ROLE_ANY_ROLE,
    OWN_ROLE_ON_REJECT,
    OWN_ROLE_IGNORES_SCHEDULED,
    OWN_ROLE_COUNTS_ENDED,
    OWN_ROLE_NOT_ON_DELETE,
}

private val NAME_CHARS = Regex("[A-Za-z0-9_.:-]+")
private val WIDE_NAME_CHARS = Regex("[A-z0-9_.:-]+")
private val OWNERS_STAGE = listOf(ApprovalStage(ApprovalStageKind.OWNERS, 1, null))

/** `RoleCatalogPort` im Speicher nach SPEC-308 und SPEC-314. */
class MemoryRoleCatalog(
    private val world: MemoryAccessWorld,
    change: ChangeDefect? = null,
    private val rule: RoleRuleDefect? = null,
) : RoleCatalogPort {
    private val engine = ChangeEngine(
        world, world.roles, Perms("role.change.propose", "role.change.approve", "role.read"), change, CatalogEvidence.ROLE,
        world.recalculation::onChange,
    )

    private val firstSeen = HashMap<UUID, ChangeData<RoleDefinition>>()

    private fun on(x: RoleRuleDefect) = rule == x

    override fun propose(
        context: SecurityContext,
        roleId: UUID?,
        kind: ChangeKind,
        proposed: RoleDefinitionInput?,
        expectedVersion: Long?,
        commandId: String,
    ): RoleChangeView = engine.propose(context, roleId, kind, expectedVersion, commandId, proposed) {
        define(context, kind, roleId, proposed)
    }.also { firstSeen.putIfAbsent(it.changeId, it) }.view()

    override fun decide(
        context: SecurityContext,
        changeId: UUID,
        decision: ApprovalDecision,
        expectedVersion: Long,
        commandId: String,
    ): RoleChangeView = engine.decide(context, changeId, decision, expectedVersion, commandId) { change, c ->
        checkOwnRole(change, c, ApprovalDecision.APPROVE)
        checkApproval(change, c)
    }.also { if (decision == ApprovalDecision.REJECT) checkOwnRole(it, context, decision) }.view()

    override fun withdraw(context: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String) =
        engine.withdraw(context, changeId, expectedVersion, commandId).view()

    override fun change(context: SecurityContext, changeId: UUID): RoleChangeView {
        if (on(RoleRuleDefect.CHANGE_EXISTENCE_BEFORE_PERMISSION) && changeId !in engine.changes) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val allowed = when {
            on(RoleRuleDefect.CHANGE_UNCHECKED) -> true
            on(RoleRuleDefect.CHANGE_ANY_ROLE_PERMISSION) -> context.permissions.any { it.startsWith("role.") }
            else -> "role.read" in context.permissions
        }
        if (!allowed) throw rejected(ErrorCode.ACCESS_DENIED)
        if (on(RoleRuleDefect.CHANGE_UNKNOWN_AS_DENIED) && changeId !in engine.changes) {
            throw rejected(ErrorCode.ACCESS_DENIED)
        }
        val closed = engine.changes[changeId]?.state.let {
            it == CatalogChangeState.REJECTED || it == CatalogChangeState.WITHDRAWN
        }
        if (closed && on(RoleRuleDefect.CHANGE_DENIED_WHEN_CLOSED)) throw rejected(ErrorCode.ACCESS_DENIED)
        if (on(RoleRuleDefect.CHANGE_STALE)) firstSeen[changeId]?.let { return it.view() }
        return engine.change(changeId).view()
    }

    override fun get(context: SecurityContext, roleId: UUID) = engine.get(context, roleId).view()

    override fun list(context: SecurityContext, cursor: String?, limit: Int?): IamPage<RoleView> =
        engine.list(context, cursor, limit).let { IamPage(it.items.map { stored -> stored.view() }, it.nextCursor) }

    private fun Stored<RoleDefinition>.view() = RoleView(id, def, version)

    private fun ChangeData<RoleDefinition>.view() = RoleChangeView(
        changeId, objectId, kind, baseVersion, proposed, requestedBy, requestedAt, state, decidedBy, decidedAt, version,
    )

    private fun define(c: SecurityContext, kind: ChangeKind, id: UUID?, input: RoleDefinitionInput?): RoleDefinition {
        val given = input ?: throw rejectedByRule("ROLE_DEFINITION_INVALID")
        if (kind == ChangeKind.UPDATE) {
            val missing = listOf(
                RoleRuleDefect.UPDATE_NULL_APPROVAL_REQUIRED_ACCEPTED to (given.approvalRequired == null),
                RoleRuleDefect.UPDATE_NULL_STAGES_ACCEPTED to (given.approvalStages == null),
                RoleRuleDefect.UPDATE_NULL_KINDS_ACCEPTED to (given.identityKinds == null),
            )
            if (missing.any { (x, absent) -> absent && !on(x) }) throw rejectedByRule("ROLE_DEFINITION_INVALID")
        }
        val definition = RoleDefinition(
            given.name, given.description, given.permissions, given.owners,
            given.approvalRequired ?: !on(RoleRuleDefect.DEFAULT_APPROVAL_REQUIRED_FALSE),
            given.approvalStages ?: if (on(RoleRuleDefect.DEFAULT_STAGES_MANAGER)) {
                listOf(ApprovalStage(ApprovalStageKind.MANAGER, 1, null))
            } else OWNERS_STAGE,
            given.identityKinds ?: listOf(
                if (on(RoleRuleDefect.DEFAULT_KINDS_SERVICE)) IdentityKind.SERVICE else IdentityKind.PERSON,
            ),
            given.maxAssignmentDays, given.extensions,
        )
        validate(definition)
        val taken = world.roles.values.any { it.id != id && it.def.name == definition.name }
        if (taken && !on(RoleRuleDefect.NAME_DUPLICATE_ACCEPTED)) throw rejectedByRule("UNIQUENESS_VIOLATED")
        if (kind == ChangeKind.CREATE) checkOwners(definition.owners, listOf(world.actorOf(c)))
        return definition
    }

    private fun validate(d: RoleDefinition) {
        val checks = permissionChecks(d) + stageChecks(d.approvalStages) + ownerChecks(d) + kindChecks(d)
        val stages = d.approvalStages
        val strict = listOf(
            RoleRuleDefect.STAGES_THREE_REJECTED to (stages.size == 3),
            RoleRuleDefect.PERMISSION_LENGTH_128_REJECTED to d.permissions.any { it.length == 128 },
            RoleRuleDefect.OWNERS_APPROVALS_TWO_REJECTED to
                stages.any { it.kind == ApprovalStageKind.OWNERS && it.approvals == 2 },
            RoleRuleDefect.MAX_DAYS_ONE_REJECTED to (d.maxAssignmentDays == 1),
        )
        val broken = checks.any { (x, violated) -> violated && !on(x) } || strict.any { (x, hit) -> hit && on(x) }
        if (broken) throw rejectedByRule("ROLE_DEFINITION_INVALID")
    }

    private fun allowed(name: String) =
        (if (on(RoleRuleDefect.PERMISSION_CHARS_RANGE_A_TO_Z_LOWER)) WIDE_NAME_CHARS else NAME_CHARS).matches(name)

    private fun permissionChecks(d: RoleDefinition) = listOf(
        RoleRuleDefect.PERMISSION_CHARS_UNCHECKED to
            d.permissions.any { it.isNotEmpty() && !allowed(it) },
        RoleRuleDefect.PERMISSION_EMPTY_ACCEPTED to d.permissions.any { it.isEmpty() },
        RoleRuleDefect.PERMISSION_LENGTH_UNBOUNDED to d.permissions.any { it.length > 128 },
        RoleRuleDefect.PERMISSION_DUPLICATES_ACCEPTED to (d.permissions.toSet().size != d.permissions.size),
    )

    private fun stageChecks(stages: List<ApprovalStage>): List<Pair<RoleRuleDefect, Boolean>> {
        fun of(kind: ApprovalStageKind) = stages.filter { it.kind == kind }
        val named = of(ApprovalStageKind.NAMED)
        return listOf(
            RoleRuleDefect.STAGES_EMPTY_ACCEPTED to stages.isEmpty(),
            RoleRuleDefect.STAGES_FOUR_ACCEPTED to (stages.size > 3),
            RoleRuleDefect.MANAGER_APPROVALS_UNCHECKED to of(ApprovalStageKind.MANAGER).any { it.approvals != 1 },
            RoleRuleDefect.MANAGER_REPEATABLE to (of(ApprovalStageKind.MANAGER).size > 1),
            RoleRuleDefect.MANAGER_APPROVERS_ACCEPTED to of(ApprovalStageKind.MANAGER).any { it.approvers != null },
            RoleRuleDefect.OWNERS_APPROVERS_ACCEPTED to of(ApprovalStageKind.OWNERS).any { it.approvers != null },
            RoleRuleDefect.OWNERS_APPROVALS_ZERO_ACCEPTED to of(ApprovalStageKind.OWNERS).any { it.approvals < 1 },
            RoleRuleDefect.OWNERS_APPROVALS_THREE_ACCEPTED to of(ApprovalStageKind.OWNERS).any { it.approvals > 2 },
            RoleRuleDefect.NAMED_APPROVALS_THREE_ACCEPTED to named.any { it.approvals > 2 || it.approvals < 1 },
            RoleRuleDefect.NAMED_APPROVERS_MISSING_ACCEPTED to named.any { it.approvers.isNullOrEmpty() },
            RoleRuleDefect.NAMED_APPROVERS_FEWER_ACCEPTED to
                named.any { it.approvers != null && it.approvers!!.size < it.approvals },
            RoleRuleDefect.NAMED_APPROVERS_DUPLICATE_ACCEPTED to
                named.any { it.approvers != null && it.approvers!!.toSet().size != it.approvers!!.size },
        )
    }

    private fun ownerChecks(d: RoleDefinition): List<Pair<RoleRuleDefect, Boolean>> {
        val widest = d.approvalStages.filter { it.kind == ApprovalStageKind.OWNERS }.maxOfOrNull { it.approvals } ?: 0
        return listOf(
            RoleRuleDefect.OWNERS_EMPTY_ACCEPTED to d.owners.isEmpty(),
            RoleRuleDefect.OWNERS_FEWER_THAN_APPROVALS_ACCEPTED to (d.owners.size < widest),
            RoleRuleDefect.OWNERS_DUPLICATE_ACCEPTED to (d.owners.toSet().size != d.owners.size),
        )
    }

    private fun kindChecks(d: RoleDefinition) = listOf(
        RoleRuleDefect.KINDS_EMPTY_ACCEPTED to d.identityKinds.isEmpty(),
        RoleRuleDefect.KINDS_DUPLICATE_ACCEPTED to (d.identityKinds.toSet().size != d.identityKinds.size),
        RoleRuleDefect.MAX_DAYS_ZERO_ACCEPTED to (d.maxAssignmentDays != null && d.maxAssignmentDays!! < 1),
    )

    /** SPEC-308 Nr. 1 b): ein Principal mit Identität einer Person, die keine der Person der [deciders] ist. */
    private fun checkOwners(owners: List<Actor>, deciders: List<Actor>) {
        if (on(RoleRuleDefect.OWNER_PERSON_UNCHECKED)) return
        val byPrincipal = on(RoleRuleDefect.OWNER_PERSON_COMPARED_BY_PRINCIPAL) ||
            on(RoleRuleDefect.APPROVE_OWNER_COMPARED_BY_PRINCIPAL)
        val excluded = deciders.map { world.personOf(it) }
        val acceptable = owners.any { owner ->
            val person = world.personOf(owner)
            val linked = person != null || on(RoleRuleDefect.OWNER_NEEDS_NO_IDENTITY)
            val sameAsDecider = if (byPrincipal) owner in deciders else person in excluded
            linked && !sameAsDecider
        }
        if (!acceptable) throw rejectedByRule("ROLE_DEFINITION_INVALID")
    }

    /** SPEC-308 Nr. 3 d): keine nicht beendete Zuweisung der Rolle an eine Identität der Person des Freigebenden. */
    private fun checkOwnRole(change: ChangeData<RoleDefinition>, c: SecurityContext, decision: ApprovalDecision) {
        val skipped = on(RoleRuleDefect.OWN_ROLE_UNCHECKED) || change.kind == ChangeKind.CREATE ||
            (decision == ApprovalDecision.REJECT && !on(RoleRuleDefect.OWN_ROLE_ON_REJECT)) ||
            (change.kind == ChangeKind.DELETE && on(RoleRuleDefect.OWN_ROLE_NOT_ON_DELETE))
        if (skipped) return
        val identities = identitiesOfThePerson(c)
        val held = world.assignments.values.any {
            it.identityId in identities && (on(RoleRuleDefect.OWN_ROLE_ANY_ROLE) || it.roleId == change.objectId) &&
                isNotEnded(it)
        }
        if (held) throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
    }

    private fun identitiesOfThePerson(c: SecurityContext): Set<UUID> {
        val person = world.personOf(c)
        val mine = c.identityId?.let(UUID::fromString)
        return world.identities.values.filter {
            if (on(RoleRuleDefect.OWN_ROLE_OF_THE_IDENTITY_ONLY)) it.identityId == mine
            else it.person == person && (it.kind == IdentityKind.PERSON || !on(RoleRuleDefect.OWN_ROLE_IGNORES_SERVICE))
        }.map { it.identityId }.toSet()
    }

    private fun isNotEnded(entry: AssignmentEntry) = when (entry.state) {
        AssignmentState.ACTIVE -> true
        AssignmentState.SCHEDULED -> !on(RoleRuleDefect.OWN_ROLE_IGNORES_SCHEDULED)
        AssignmentState.ENDED -> on(RoleRuleDefect.OWN_ROLE_COUNTS_ENDED)
    }

    private fun checkApproval(change: ChangeData<RoleDefinition>, c: SecurityContext) {
        if (change.kind != ChangeKind.CREATE || on(RoleRuleDefect.APPROVE_OWNER_PERSON_UNCHECKED)) return
        val proposer = Actor(change.requestedBy.issuer, change.requestedBy.principalId)
        checkOwners(change.proposed!!.owners, listOf(proposer, world.actorOf(c)))
    }
}
