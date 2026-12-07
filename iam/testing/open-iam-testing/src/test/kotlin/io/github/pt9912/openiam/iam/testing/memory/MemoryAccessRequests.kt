package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.AccessApproval
import io.github.pt9912.openiam.iam.api.AccessBundle
import io.github.pt9912.openiam.iam.api.AccessRejection
import io.github.pt9912.openiam.iam.api.AccessRequestKind
import io.github.pt9912.openiam.iam.api.AccessRequestPort
import io.github.pt9912.openiam.iam.api.AccessRequestState
import io.github.pt9912.openiam.iam.api.AccessRequestSubmission
import io.github.pt9912.openiam.iam.api.AccessRequestView
import io.github.pt9912.openiam.iam.api.ApprovalCapacity
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.ApprovalStage
import io.github.pt9912.openiam.iam.api.ApprovalStageKind
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.BundlePreview
import io.github.pt9912.openiam.iam.api.BundleSubmission
import io.github.pt9912.openiam.iam.api.BundleWithdrawal
import io.github.pt9912.openiam.iam.api.CatalogEntry
import io.github.pt9912.openiam.iam.api.CatalogFilter
import io.github.pt9912.openiam.iam.api.CatalogTarget
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.Representation
import io.github.pt9912.openiam.iam.testing.FIXED_NOW
import java.time.Duration
import java.time.Instant
import java.util.UUID

private const val APPROVE = "access.request.approve"
private const val READ = "access.request.read"
private const val SELF = "access.request.self"
private const val OTHER = "access.request.other"
private val PERIOD: Duration = Duration.ofDays(14)
private const val UNSUPPORTED = "Anfragen auf Zugriffe, Katalog und Sammelanfragen trägt das Double nicht"

/** Eine Anfrage im Speicher. */
internal class RequestEntry(
    val id: UUID,
    val kind: AccessRequestKind,
    val requester: ActorRecord,
    val identityId: UUID,
    val beneficiaryPersonId: UUID,
    val roleId: UUID,
    val justification: String,
    val validFrom: Instant?,
    val validTo: Instant?,
    val requestedAt: Instant,
    val dueAt: Instant,
) {
    var state = AccessRequestState.REQUESTED
    var approvals: List<AccessApproval> = emptyList()
    var rejection: AccessRejection? = null
    var version = 1L
    val open get() = state == AccessRequestState.REQUESTED || state == AccessRequestState.APPROVED
}

/**
 * `AccessRequestPort` im Speicher nach SPEC-310 Nr. 1 bis 5 und 7 für Anfragen auf eine Rolle; Anfragen auf Zugriffe,
 * der Bestellkatalog und die Sammelanfragen (SPEC-413, SPEC-425, SPEC-436) trägt das Double nicht.
 */
internal class MemoryAccessRequests(
    private val world: MemoryGovernanceWorld,
    private val defect: RequestDefect? = null,
    command: CommandDefect? = null,
    private val paging: PageDefect? = null,
) : AccessRequestPort {
    private val requests = LinkedHashMap<UUID, RequestEntry>()
    private val commands = CommandGuard<AccessRequestView>(command)
    private val access get() = world.access

    private fun on(x: RequestDefect) = defect == x

    override fun submit(context: SecurityContext, request: AccessRequestSubmission, commandId: String):
        AccessRequestView {
        val roleId = request.roleId ?: throw UnsupportedOperationException(UNSUPPORTED)
        if (on(RequestDefect.SUBMIT_EXISTENCE_BEFORE_PERMISSION) && !exists(context, request.identityId, roleId)) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val permitted = { permitSubmit(context, request) }
        return commands.once(context, "submit", commandId, request, permitted) { create(context, request, roleId) }
    }

    private fun exists(c: SecurityContext, identity: UUID, role: UUID) =
        (access.inTenantA(c) || on(RequestDefect.SUBMIT_FOREIGN_TENANT)) &&
            identity in access.identities && role in access.roles

    private fun permitSubmit(c: SecurityContext, request: AccessRequestSubmission) {
        if (on(RequestDefect.SUBMIT_UNCHECKED)) return
        val own = world.identityOf(c)
        val self = own == request.identityId ||
            (on(RequestDefect.SELF_BY_PERSON) && own != null && world.person(own) == world.person(request.identityId))
        val allowed = when {
            self -> SELF in c.permissions || (on(RequestDefect.SELF_ACCEPTS_OTHER) && OTHER in c.permissions)
            else -> OTHER in c.permissions || (on(RequestDefect.OTHER_ACCEPTS_SELF) && SELF in c.permissions)
        }
        if (!allowed) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    private fun create(c: SecurityContext, request: AccessRequestSubmission, roleId: UUID): AccessRequestView {
        if (!exists(c, request.identityId, roleId)) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        checkJustification(request.justification)
        checkKind(request, roleId)
        checkDuplicate(c, request, roleId)
        val clock = if (on(RequestDefect.REQUESTED_AT_FIXED)) FIXED_NOW else world.now
        val dueFrom = if (on(RequestDefect.DUE_FROM_FIXED)) FIXED_NOW else clock
        val period = if (on(RequestDefect.DUE_PERIOD_SHORT)) PERIOD.minusDays(1) else PERIOD
        val requester = world.actorRecord(c).let {
            if (on(RequestDefect.REQUESTER_WITHOUT_IDENTITY)) ActorRecord(it.issuer, it.principalId) else it
        }
        val person = world.personId(world.person(request.identityId) ?: "")
        val asRequester = on(RequestDefect.BENEFICIARY_PERSON_IS_REQUESTER)
        val beneficiary = if (asRequester) requester.personId ?: person else person
        val entry = RequestEntry(
            access.nextId(), request.kind, requester, request.identityId, beneficiary, roleId, request.justification,
            request.validFrom, request.validTo, clock, dueFrom.plus(period),
        )
        requests[entry.id] = entry
        return view(entry)
    }

    private fun checkJustification(text: String) {
        val maximum = when {
            on(RequestDefect.JUSTIFICATION_NO_MAXIMUM) -> Int.MAX_VALUE
            on(RequestDefect.JUSTIFICATION_MAXIMUM_TOO_SHORT) -> 1999
            else -> 2000
        }
        val minimum = when {
            on(RequestDefect.JUSTIFICATION_EMPTY_ACCEPTED) -> 0
            on(RequestDefect.JUSTIFICATION_MINIMUM_TWO) -> 2
            else -> 1
        }
        if (text.length !in minimum..maximum) throw rejectedByRule("ACCESS_REQUEST_INVALID")
    }

    private fun assignmentOf(identity: UUID, role: UUID) = access.assignments.values.any {
        it.identityId == identity && it.roleId == role &&
            (it.state == AssignmentState.ACTIVE || it.state == AssignmentState.SCHEDULED) &&
            (it.validTo == null || it.validTo.isAfter(world.now) || on(RequestDefect.ASSIGNMENT_EXPIRY_IGNORED))
    }

    private fun checkKind(request: AccessRequestSubmission, roleId: UUID) {
        if (request.kind == AccessRequestKind.REVOKE) checkRevoke(request, roleId) else checkAssign(request, roleId)
        val stages = access.roles.getValue(roleId).def.approvalStages
        val managerStage = stages.any { it.kind == ApprovalStageKind.MANAGER }
        if (managerStage && world.managers[request.identityId] == null && !on(RequestDefect.MANAGER_MISSING_ACCEPTED)) {
            throw rejectedByRule("MANAGER_MISSING")
        }
    }

    private fun checkRevoke(request: AccessRequestSubmission, roleId: UUID) {
        val from = request.validFrom != null && !on(RequestDefect.REVOKE_FROM_ACCEPTED)
        val to = request.validTo != null && !on(RequestDefect.REVOKE_TO_ACCEPTED)
        if ((from || to) && !on(RequestDefect.REVOKE_VALIDITY_ACCEPTED)) throw rejectedByRule("ACCESS_REQUEST_INVALID")
        if (!assignmentOf(request.identityId, roleId) && !on(RequestDefect.REVOKE_WITHOUT_ASSIGNMENT_ACCEPTED)) {
            throw rejectedByRule("ROLE_NOT_ASSIGNED")
        }
    }

    private fun checkAssign(request: AccessRequestSubmission, roleId: UUID) {
        val identity = access.identities.getValue(request.identityId)
        if (!identity.assignable && !on(RequestDefect.NOT_ASSIGNABLE_ACCEPTED)) {
            throw rejectedByRule("IDENTITY_NOT_ASSIGNABLE")
        }
        if (assignmentOf(request.identityId, roleId) && !on(RequestDefect.ASSIGN_EXISTING_ACCEPTED)) {
            throw rejectedByRule("ASSIGNMENT_ALREADY_EXISTS")
        }
    }

    private fun checkDuplicate(c: SecurityContext, request: AccessRequestSubmission, roleId: UUID) {
        if (on(RequestDefect.DUPLICATE_ACCEPTED)) return
        val requester = world.actorRecord(c)
        val duplicate = requests.values.any {
            (it.state == AccessRequestState.REQUESTED ||
                it.open && !on(RequestDefect.DUPLICATE_IGNORES_APPROVED) || on(RequestDefect.DUPLICATE_COUNTS_CLOSED)) &&
                (it.identityId == request.identityId || on(RequestDefect.DUPLICATE_IGNORES_IDENTITY)) &&
                (it.roleId == roleId || on(RequestDefect.DUPLICATE_IGNORES_ROLE)) &&
                (it.kind == request.kind || on(RequestDefect.DUPLICATE_IGNORES_KIND)) &&
                (!on(RequestDefect.DUPLICATE_PER_REQUESTER) || it.requester.principalId == requester.principalId)
        }
        if (duplicate) throw rejectedByRule("ACCESS_REQUEST_DUPLICATE")
    }

    private fun view(e: RequestEntry) = AccessRequestView(
        e.id, if (on(RequestDefect.KIND_ALWAYS_ASSIGN)) AccessRequestKind.ASSIGN else e.kind, e.requester,
        if (on(RequestDefect.IDENTITY_IS_REQUESTER)) e.requester.identityId ?: e.identityId else e.identityId,
        e.beneficiaryPersonId, if (on(RequestDefect.ROLE_ID_DROPPED)) null else e.roleId, null, null, null, null,
        if (on(RequestDefect.JUSTIFICATION_DROPPED)) null else e.justification,
        if (on(RequestDefect.VALID_FROM_DROPPED)) null else e.validFrom,
        if (on(RequestDefect.VALID_TO_DROPPED)) null else e.validTo,
        e.state, e.requestedAt, e.dueAt, e.approvals, e.rejection, null, executedAt(e), null, e.version,
    )

    private fun executedAt(e: RequestEntry) =
        if (on(RequestDefect.EXECUTED_FIELDS_SET) && e.state == AccessRequestState.APPROVED) e.requestedAt else null

    private fun find(c: SecurityContext, id: UUID, foreignTenant: RequestDefect): RequestEntry? =
        requests[id]?.takeIf { access.inTenantA(c) || on(foreignTenant) }

    override fun decide(
        context: SecurityContext,
        requestId: UUID,
        decision: ApprovalDecision,
        reason: String?,
        representedIdentityId: UUID?,
        expectedVersion: Long,
        commandId: String,
    ): AccessRequestView {
        val known = find(context, requestId, RequestDefect.DECIDE_FOREIGN_TENANT)
        if (on(RequestDefect.DECIDE_EXISTENCE_BEFORE_PERMISSION) && known == null) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val content = listOf(requestId, decision, reason, representedIdentityId, expectedVersion)
        val permitted = {
            if (!on(RequestDefect.DECIDE_UNCHECKED) && APPROVE !in context.permissions) {
                throw rejected(ErrorCode.ACCESS_DENIED)
            }
        }
        return commands.once(
            context, "decide", commandId, content, permitted, on(RequestDefect.REPLAY_RECHECKS),
            beforeReplayComparison = {
                if (!on(RequestDefect.REPLAY_CHECKS_IDENTITY_AFTER_CONTENT)) world.checkReplayIdentity(context)
            },
            replayCheck = {
                if (on(RequestDefect.REPLAY_CHECKS_IDENTITY_AFTER_CONTENT)) world.checkReplayIdentity(context)
                if (!on(RequestDefect.REPLAY_SKIPS_CONDITION)) checkCondition(world.replayContext(context))
                if (on(RequestDefect.REPLAY_RECHECKS_DEADLINE) && known != null && !world.now.isBefore(known.dueAt)) {
                    throw rejectedByRule("ACCESS_REQUEST_STATE_INVALID")
                }
            },
        ) {
            val entry = find(context, requestId, RequestDefect.DECIDE_FOREIGN_TENANT)
                ?: throw rejected(ErrorCode.OBJECT_NOT_FOUND)
            decideNow(context, entry, decision, reason, representedIdentityId, expectedVersion)
        }
    }

    private fun decideNow(
        c: SecurityContext,
        e: RequestEntry,
        decision: ApprovalDecision,
        reason: String?,
        represented: UUID?,
        expectedVersion: Long,
    ): AccessRequestView {
        if (represented != null && !on(RequestDefect.REPRESENTED_IGNORED)) throw rejected(ErrorCode.ACCESS_DENIED)
        val rejecting = decision == ApprovalDecision.REJECT
        if (!(rejecting && on(RequestDefect.REJECT_UNCHECKED_DESIGNATION))) designate(c, e)
        checkInOrder(c, e, rejecting, expectedVersion)
        return if (rejecting) reject(c, e, reason) else approve(c, e)
    }

    /** Version, Zustand und `dueAt`, Bedingung, Vier-Augen-Regel; eine Verletzung vertauscht die Reihenfolge. */
    private fun checkInOrder(c: SecurityContext, e: RequestEntry, rejecting: Boolean, expectedVersion: Long) {
        val version = { if (!on(RequestDefect.VERSION_UNCHECKED) && expectedVersion != e.version) throw conflict() }
        val state = { if (!on(RequestDefect.STATE_UNCHECKED)) checkOpen(e) }
        val condition = { if (!on(RequestDefect.CONDITION_UNCHECKED)) checkCondition(c) }
        val eyes = { if (!(rejecting && on(RequestDefect.REJECT_SKIPS_FOUR_EYES))) checkFourEyes(c, e, rejecting) }
        val steps = when {
            on(RequestDefect.VERSION_AFTER_STATE) -> listOf(state, version, condition, eyes)
            on(RequestDefect.CONDITION_BEFORE_STATE) -> listOf(version, condition, state, eyes)
            on(RequestDefect.FOUR_EYES_BEFORE_CONDITION) -> listOf(version, state, eyes, condition)
            else -> listOf(version, state, condition, eyes)
        }
        steps.forEach { it() }
    }

    private fun conflict() = rejected(ErrorCode.OBJECT_VERSION_CONFLICT)

    private fun checkOpen(e: RequestEntry) {
        val dueAt = if (on(RequestDefect.DUE_ONE_SECOND_EARLY)) e.dueAt.minusSeconds(1) else e.dueAt
        val due = when {
            on(RequestDefect.DUE_UNCHECKED) -> false
            on(RequestDefect.DUE_AT_INCLUSIVE) -> world.now.isAfter(dueAt)
            else -> !world.now.isBefore(dueAt)
        }
        if (e.state != AccessRequestState.REQUESTED || due) throw rejectedByRule("ACCESS_REQUEST_STATE_INVALID")
    }

    private fun checkCondition(c: SecurityContext) {
        val identity = world.identityOf(c)
        if (identity == null) {
            val denied = on(RequestDefect.CONDITION_CODE_DENIED)
            throw rejected(if (denied) ErrorCode.ACCESS_DENIED else ErrorCode.IDENTITY_CONTEXT_MISSING)
        }
        val seed = access.identities[identity]
        val active = seed != null && (seed.assignable || on(RequestDefect.CONDITION_IGNORES_STATE)) &&
            (seed.everActive || on(RequestDefect.CONDITION_IGNORES_EVER_ACTIVE)) &&
            (seed.kind == IdentityKind.PERSON || on(RequestDefect.CONDITION_IGNORES_KIND))
        if (!active) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    private fun stages(e: RequestEntry) = access.roles.getValue(e.roleId).def.approvalStages

    private fun need(stage: ApprovalStage) =
        if (on(RequestDefect.APPROVALS_COUNT_IGNORED)) 1 else stage.approvals

    /** Die offene Stufe (1 bis 3): die erste, der Zustimmungen fehlen; sind alle erreicht, die letzte. */
    private fun stageNumber(e: RequestEntry): Int {
        val open = stages(e).withIndex().firstOrNull { (i, s) -> e.approvals.count { it.stage == i + 1 } < need(s) }
        return (open?.index ?: (stages(e).size - 1)) + 1
    }

    private fun designatedFor(c: SecurityContext, e: RequestEntry, stageNumber: Int): Boolean {
        val role = access.roles.getValue(e.roleId).def
        val stage = role.approvalStages[stageNumber - 1]
        val actor = Actor(c.issuer, c.principalId)
        val identity = world.identityOf(c)
        return when (stage.kind) {
            ApprovalStageKind.OWNERS -> on(RequestDefect.OWNERS_IGNORED) || actor in role.owners
            ApprovalStageKind.NAMED -> on(RequestDefect.NAMED_IGNORED) || actor in stage.approvers.orEmpty()
            ApprovalStageKind.MANAGER -> identity != null && isManager(identity, e)
        }
    }

    private fun isManager(identity: UUID, e: RequestEntry) =
        world.managers[e.identityId] == identity ||
            (on(RequestDefect.MANAGER_FORMER_ACCEPTED) && (e.identityId to identity) in world.formerManagers) ||
            (on(RequestDefect.MANAGER_ANY) && world.managers.containsValue(identity))

    private fun designate(c: SecurityContext, e: RequestEntry) {
        if (on(RequestDefect.DESIGNATION_UNCHECKED)) return
        val any = on(RequestDefect.ANY_STAGE) && stages(e).indices.any { designatedFor(c, e, it + 1) }
        if (!designatedFor(c, e, stageNumber(e)) && !any) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    private fun personOf(c: SecurityContext): UUID? = world.identityOf(c)?.let(world::person)?.let(world::personId)

    private fun checkFourEyes(c: SecurityContext, e: RequestEntry, rejecting: Boolean) {
        if (on(RequestDefect.FOUR_EYES_UNCHECKED)) return
        val person = personOf(c)
        val checksEarlier = !rejecting || on(RequestDefect.REJECT_CHECKS_EARLIER_APPROVER)
        val earlier = checksEarlier && !on(RequestDefect.EARLIER_UNCHECKED) && approvedBefore(c, e, person)
        if (isRequester(c, e, person) || isBeneficiary(c, e, person) || earlier) {
            throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
        }
    }

    private fun isRequester(c: SecurityContext, e: RequestEntry, person: UUID?): Boolean {
        val sameIssuer = c.issuer == e.requester.issuer || on(RequestDefect.ISSUER_IGNORED)
        val principal = !on(RequestDefect.REQUESTER_PRINCIPAL_UNCHECKED) && sameIssuer &&
            c.principalId == e.requester.principalId
        val twin = person != null && person == e.requester.personId
        return principal || (twin && !on(RequestDefect.REQUESTER_PERSON_UNCHECKED))
    }

    private fun isBeneficiary(c: SecurityContext, e: RequestEntry, person: UUID?): Boolean = when {
        on(RequestDefect.BENEFICIARY_UNCHECKED) -> false
        on(RequestDefect.BENEFICIARY_BY_IDENTITY) -> world.identityOf(c) == e.identityId
        else -> person != null && person == e.beneficiaryPersonId
    }

    private fun approvedBefore(c: SecurityContext, e: RequestEntry, person: UUID?): Boolean {
        val relevant = if (on(RequestDefect.EARLIER_ONLY_SAME_STAGE)) {
            e.approvals.filter { it.stage == stageNumber(e) }
        } else {
            e.approvals
        }
        return relevant.any {
            (it.issuer == c.issuer && it.principalId == c.principalId) ||
                (!on(RequestDefect.EARLIER_PERSON_UNCHECKED) && person != null && it.personId == person)
        }
    }

    private fun approve(c: SecurityContext, e: RequestEntry): AccessRequestView {
        if (e.kind == AccessRequestKind.REVOKE && !on(RequestDefect.APPROVE_SKIPS_CURRENT_ASSIGNMENT) &&
            !assignmentOf(e.identityId, e.roleId)
        ) {
            throw rejectedByRule("ROLE_NOT_ASSIGNED")
        }
        if (e.kind == AccessRequestKind.ASSIGN && assignmentOf(e.identityId, e.roleId)) {
            throw rejectedByRule("ASSIGNMENT_ALREADY_EXISTS")
        }
        val number = stageNumber(e)
        val approval = approvalOf(c, e, number)
        e.approvals = if (on(RequestDefect.APPROVE_DROPS_EARLIER)) listOf(approval) else e.approvals + approval
        val complete = stages(e).withIndex().all { (i, s) -> e.approvals.count { it.stage == i + 1 } >= need(s) }
        if (!on(RequestDefect.APPROVED_NEVER) && (complete || on(RequestDefect.LAST_ONE_ENOUGH))) {
            e.state = AccessRequestState.APPROVED
        }
        if (!on(RequestDefect.APPROVE_KEEPS_VERSION)) e.version++
        return view(e)
    }

    private fun approvalOf(c: SecurityContext, e: RequestEntry, number: Int): AccessApproval {
        val kind = stages(e)[number - 1].kind
        val capacity = when {
            on(RequestDefect.CAPACITY_ALWAYS_OWNER) -> ApprovalCapacity.OWNER
            kind == ApprovalStageKind.MANAGER -> ApprovalCapacity.MANAGER
            kind == ApprovalStageKind.NAMED -> ApprovalCapacity.NAMED
            else -> ApprovalCapacity.OWNER
        }
        val by = world.actorRecord(c)
        val identity = if (on(RequestDefect.APPROVAL_IDENTITY_MISSING)) UUID(0, 0) else by.identityId ?: UUID(0, 0)
        val person = if (on(RequestDefect.APPROVAL_PERSON_MISSING)) UUID(0, 0) else by.personId ?: UUID(0, 0)
        val represented = if (on(RequestDefect.APPROVAL_CLAIMS_REPRESENTATION)) {
            Representation(UUID(0, 1), UUID(0, 2), null, null)
        } else {
            null
        }
        return AccessApproval(
            c.issuer, c.principalId, identity, person, listOf(capacity),
            if (on(RequestDefect.STAGE_ALWAYS_ONE)) 1 else number,
            if (on(RequestDefect.SEQUENCE_CONSTANT)) 1 else e.approvals.size + 1,
            if (on(RequestDefect.DECIDED_AT_EPOCH)) Instant.EPOCH else world.now, represented, null, null,
        )
    }

    private fun reject(c: SecurityContext, e: RequestEntry, reason: String?): AccessRequestView {
        val number = stageNumber(e)
        if (on(RequestDefect.REJECT_ONLY_FIRST_STAGE) && number != 1) throw rejected(ErrorCode.ACCESS_DENIED)
        checkReason(reason)
        val by = world.actorRecord(c)
        e.rejection = AccessRejection(
            c.issuer, c.principalId, by.identityId ?: UUID(0, 0),
            if (on(RequestDefect.REJECTION_PERSON_MISSING)) UUID(0, 0) else by.personId ?: UUID(0, 0),
            if (on(RequestDefect.REJECTION_REASON_DROPPED)) "" else reason.orEmpty(),
            if (on(RequestDefect.REJECTION_STAGE_ALWAYS_ONE)) 1 else number,
            if (on(RequestDefect.REJECTION_DECIDED_AT_EPOCH)) Instant.EPOCH else world.now, null, null, null,
        )
        e.state = AccessRequestState.REJECTED
        if (!on(RequestDefect.REJECT_KEEPS_VERSION)) e.version++
        return view(e)
    }

    private fun checkReason(reason: String?) {
        if (on(RequestDefect.REASON_UNCHECKED)) return
        val maximum = when {
            on(RequestDefect.REASON_NO_MAXIMUM) -> Int.MAX_VALUE
            on(RequestDefect.REASON_MAXIMUM_TOO_SHORT) -> 1999
            else -> 2000
        }
        val minimum = if (on(RequestDefect.REASON_EMPTY_ACCEPTED)) 0 else 1
        if (reason == null || reason.length !in minimum..maximum) throw rejectedByRule("ACCESS_REQUEST_INVALID")
    }

    override fun withdraw(context: SecurityContext, requestId: UUID, expectedVersion: Long, commandId: String):
        AccessRequestView = commands.once(
        context, "withdraw", commandId, listOf(requestId, expectedVersion), {},
    ) {
        val e = find(context, requestId, RequestDefect.WITHDRAW_FOREIGN_TENANT)
            ?: throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        if (!isRequester(context, e)) throw rejected(ErrorCode.ACCESS_DENIED)
        if (!on(RequestDefect.WITHDRAW_VERSION_UNCHECKED) && expectedVersion != e.version) throw conflict()
        if (!withdrawable(e)) throw rejectedByRule("ACCESS_REQUEST_STATE_INVALID")
        if (!on(RequestDefect.WITHDRAW_KEEPS_STATE)) e.state = AccessRequestState.WITHDRAWN
        if (!on(RequestDefect.WITHDRAW_KEEPS_VERSION)) e.version++
        view(e)
    }

    private fun isRequester(c: SecurityContext, e: RequestEntry): Boolean {
        val principal = c.issuer == e.requester.issuer && c.principalId == e.requester.principalId
        val person = personOf(c)
        return when {
            on(RequestDefect.WITHDRAW_ANY_PRINCIPAL) -> true
            on(RequestDefect.WITHDRAW_BY_PERSON) -> principal || (person != null && person == e.requester.personId)
            on(RequestDefect.WITHDRAW_BY_BENEFICIARY) -> principal || world.identityOf(c) == e.identityId
            on(RequestDefect.WITHDRAW_ISSUER_IGNORED) -> c.principalId == e.requester.principalId
            else -> principal
        }
    }

    private fun withdrawable(e: RequestEntry) = when (e.state) {
        AccessRequestState.REQUESTED -> e.approvals.isEmpty() || !on(RequestDefect.WITHDRAW_ONLY_WITHOUT_APPROVALS)
        AccessRequestState.APPROVED -> on(RequestDefect.WITHDRAW_ALLOWS_APPROVED)
        else -> on(RequestDefect.WITHDRAW_ALLOWS_ENDED)
    }

    override fun get(context: SecurityContext, requestId: UUID): AccessRequestView {
        val e = find(context, requestId, RequestDefect.GET_FOREIGN_TENANT)
        if (e == null) {
            val potentialReader = READ in context.permissions && !on(RequestDefect.GET_UNKNOWN_DENIED_FOR_READER)
            val existenceFirst = on(RequestDefect.GET_EXISTENCE_BEFORE_PERMISSION)
            val missing = potentialReader || existenceFirst
            throw rejected(if (missing) ErrorCode.OBJECT_NOT_FOUND else ErrorCode.ACCESS_DENIED)
        }
        if (!readable(context, e)) throw rejected(ErrorCode.ACCESS_DENIED)
        return view(e)
    }

    private fun readable(c: SecurityContext, e: RequestEntry, listing: Boolean = false): Boolean {
        if (on(RequestDefect.GET_UNCHECKED)) return true
        val identity = world.identityOf(c)
        val beneficiary = on(RequestDefect.GET_BENEFICIARY_MAY_READ) && identity == e.identityId
        val reader = READ in c.permissions && !on(RequestDefect.GET_READ_PERMISSION_IGNORED)
        return readsAsRequester(c, e) || beneficiary || reader ||
            readsAsOwner(c, e) || readsAsManager(c, e) || (!on(RequestDefect.GET_NAMED_NEVER) && mayDecide(c, e, listing))
    }

    private fun readsAsRequester(c: SecurityContext, e: RequestEntry): Boolean {
        val principal = c.issuer == e.requester.issuer && c.principalId == e.requester.principalId
        val person = personOf(c)
        val twin = on(RequestDefect.GET_REQUESTER_BY_PERSON) && person != null && person == e.requester.personId
        val same = principal || twin
        return same && (!on(RequestDefect.GET_REQUESTER_NEEDS_PERMISSION) || READ in c.permissions)
    }

    private fun readsAsOwner(c: SecurityContext, e: RequestEntry): Boolean {
        val owner = Actor(c.issuer, c.principalId) in access.roles.getValue(e.roleId).def.owners
        return owner && !on(RequestDefect.GET_OWNER_NEVER) &&
            (APPROVE in c.permissions || on(RequestDefect.GET_OWNER_WITHOUT_PERMISSION))
    }

    private fun readsAsManager(c: SecurityContext, e: RequestEntry): Boolean {
        val identity = world.identityOf(c) ?: return false
        val manager = world.managers[e.identityId] == identity ||
            (on(RequestDefect.GET_MANAGER_FORMER) && (e.identityId to identity) in world.formerManagers)
        return manager && !on(RequestDefect.GET_MANAGER_NEVER) &&
            (APPROVE in c.permissions || on(RequestDefect.GET_MANAGER_WITHOUT_PERMISSION))
    }

    private fun namedReaderFault(shared: RequestDefect, listOnly: RequestDefect, listing: Boolean) =
        on(shared) || (listing && on(listOnly))

    /** SPEC-310 Nr. 7 d): wer die Anfrage jetzt entscheiden dürfte (Nr. 4 a) bis c)). */
    private fun mayDecide(c: SecurityContext, e: RequestEntry, listing: Boolean): Boolean {
        val permitted = APPROVE in c.permissions || on(RequestDefect.GET_NAMED_WITHOUT_PERMISSION)
        val running = e.state == AccessRequestState.REQUESTED ||
            namedReaderFault(RequestDefect.GET_NAMED_AFTER_END, RequestDefect.LIST_NAMED_AFTER_END, listing)
        val inTime = world.now.isBefore(e.dueAt) ||
            namedReaderFault(RequestDefect.GET_NAMED_AFTER_DUE, RequestDefect.LIST_NAMED_AFTER_DUE, listing)
        val anyStage = namedReaderFault(RequestDefect.GET_NAMED_ANY_STAGE, RequestDefect.LIST_NAMED_ANY_STAGE, listing)
        val stage = designatedFor(c, e, stageNumber(e)) || anyStage && stages(e).indices.any { designatedFor(c, e, it + 1) }
        val eyes = namedReaderFault(RequestDefect.GET_NAMED_AFTER_APPROVAL, RequestDefect.LIST_NAMED_AFTER_APPROVAL, listing) ||
            runCatching { checkFourEyes(c, e, false) }.isSuccess
        return permitted && running && inTime && stage && runCatching { checkCondition(c) }.isSuccess && eyes
    }

    override fun list(context: SecurityContext, bundleId: UUID?, cursor: String?, limit: Int?):
        IamPage<AccessRequestView> {
        val inTenant = access.inTenantA(context) || on(RequestDefect.LIST_FOREIGN_TENANT)
        val ordered = byId(requests.values.filter { inTenant && bundleId == null }, { it.id }, paging)
        val readable = ordered.filter { listable(context, it) }
        if (on(RequestDefect.LIST_FORM_ONLY_FOR_READERS) && readable.isEmpty()) return IamPage(emptyList(), null)
        limitRulesOf(paging).validate(limit)
        if (on(RequestDefect.LIST_LIMIT_BEFORE_FILTER)) {
            val window = pageOf(ordered, { it.id.toString() }, cursor, limit, paging)
            return IamPage(window.items.filter { listable(context, it) }.map(::view), window.nextCursor)
        }
        val page = pageOf(readable, { it.id.toString() }, cursor, limit, paging)
        return IamPage(page.items.map(::view), page.nextCursor)
    }

    private fun listable(c: SecurityContext, e: RequestEntry) =
        if (on(RequestDefect.LIST_ONLY_OWN)) {
            readsAsRequester(c, e)
        } else {
            readable(c, e, listing = true) || on(RequestDefect.LIST_UNCHECKED)
        }

    override fun catalog(
        context: SecurityContext,
        identityId: UUID,
        search: String?,
        filters: List<CatalogFilter>?,
        cursor: String?,
        limit: Int?,
    ): IamPage<CatalogEntry> = unsupported()

    override fun catalogTargets(
        context: SecurityContext,
        identityId: UUID,
        offerId: UUID,
        search: String?,
        cursor: String?,
        limit: Int?,
    ): IamPage<CatalogTarget> = unsupported()

    override fun previewBundle(context: SecurityContext, bundle: AccessBundle): BundlePreview = unsupported()

    override fun submitBundle(context: SecurityContext, bundle: AccessBundle, commandId: String): BundleSubmission =
        unsupported()

    override fun withdrawBundle(context: SecurityContext, bundleId: UUID, commandId: String): BundleWithdrawal =
        unsupported()

    private fun <T> unsupported(): T = throw UnsupportedOperationException(UNSUPPORTED)
}
