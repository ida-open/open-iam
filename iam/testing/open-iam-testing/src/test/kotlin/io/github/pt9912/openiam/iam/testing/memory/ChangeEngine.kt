package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.iam.testing.CatalogEvidence
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.CatalogChangeState
import io.github.pt9912.openiam.iam.api.ChangeKind
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.testing.UNSIGNED_ID_ORDER
import java.time.Instant
import java.util.UUID

/** Ein Änderungsvorschlag mit der vollständigen Definition [proposed] (SPEC-308 Nr. 2, SPEC-423 Nr. 2). */
data class ChangeData<D>(
    val changeId: UUID,
    val objectId: UUID,
    val kind: ChangeKind,
    val baseVersion: Long?,
    val proposed: D?,
    val requestedBy: ActorRecord,
    val requestedAt: Instant,
    val state: CatalogChangeState,
    val decidedBy: ActorRecord?,
    val decidedAt: Instant?,
    val version: Long,
)

/** Die Berechtigungen des Ports (SPEC-314 Nr. 2). */
class Perms(val propose: String, val approve: String, val read: String)

private val COMMAND_FORM = Regex("[A-Za-z0-9_.:-]{1,128}")

/**
 * Der Ablauf des Änderungsvorschlags, den `RoleCatalogPort` (SPEC-308 Nr. 2 und Nr. 3) und `AccessOfferPort`
 * (SPEC-423 Nr. 2 und Nr. 3) teilen. Die Definition [D] prüft und baut der Port; [store] hält die Objekte.
 */
internal class ChangeEngine<D>(
    private val world: MemoryAccessWorld,
    private val store: MutableMap<UUID, Stored<D>>,
    private val perms: Perms,
    private val defect: ChangeDefect?,
    private val evidence: CatalogEvidence,
    private val observe: (SecurityContext, ChangeData<D>, D?, D?) -> Unit = { _, _, _, _ -> },
) {
    val changes = LinkedHashMap<UUID, ChangeData<D>>()
    private val seen = HashMap<List<Any?>, Pair<Int, ChangeData<D>>>()

    private fun on(x: ChangeDefect) = defect == x

    private fun permit(c: SecurityContext, permission: String, unchecked: ChangeDefect) {
        if (!on(unchecked) && permission !in c.permissions) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    private fun record(c: SecurityContext) = ActorRecord(c.issuer, c.principalId, c.identityId?.let(UUID::fromString))

    private fun formAccepted(commandId: String): Boolean {
        val tooShort = on(ChangeDefect.COMMAND_MAXIMUM_TOO_SHORT) && commandId.length >= 128
        val formOk = COMMAND_FORM.matches(commandId) ||
            (on(ChangeDefect.COMMAND_EMPTY_ACCEPTED) && commandId.isEmpty()) ||
            (on(ChangeDefect.COMMAND_ANY_CHARACTERS) && commandId.length in 1..128) ||
            (on(ChangeDefect.COMMAND_NO_MAXIMUM) && COMMAND_FORM.matches(commandId.take(128)))
        return formOk && !tooShort
    }

    private fun once(
        c: SecurityContext,
        op: String,
        commandId: String,
        content: Any?,
        run: () -> ChangeData<D>,
    ): ChangeData<D> {
        if (!formAccepted(commandId)) throw rejected(ErrorCode.SCHEMA_VALIDATION_FAILED)
        val principal = if (on(ChangeDefect.COMMAND_SHARED_BETWEEN_PRINCIPALS)) "" else "${c.issuer}/${c.principalId}"
        val operation = if (on(ChangeDefect.COMMAND_SHARED_BETWEEN_OPERATIONS)) "" else op
        val key = listOf(c.tenantId, principal, operation, commandId)
        val hash = content.hashCode()
        val known = seen[key]
        if (known != null && !on(ChangeDefect.COMMAND_NOT_REPLAYED)) {
            if (known.first == hash) return known.second
            if (!on(ChangeDefect.COMMAND_CONFLICT_UNCHECKED)) throw rejected(ErrorCode.COMMAND_ID_CONFLICT)
        }
        return run().also { seen[key] = hash to it }
    }

    private val limits = LimitRules(
        on(ChangeDefect.LIMIT_DEFAULT_UNBOUNDED), on(ChangeDefect.LIMIT_ZERO_ACCEPTED),
        on(ChangeDefect.LIMIT_NEGATIVE_ACCEPTED), on(ChangeDefect.LIMIT_ABOVE_MAX_ACCEPTED),
        on(ChangeDefect.LIMIT_MAX_REJECTED), on(ChangeDefect.LIMIT_ONE_REJECTED),
    )

    /** SPEC-308 Nr. 2 d): Form je Art, vor der Berechtigung geprüft; [content] ist die vorgeschlagene Definition. */
    private fun checkForm(kind: ChangeKind, objectId: UUID?, expectedVersion: Long?, content: Any?) {
        val checks = listOf(
            ChangeDefect.FORM_CREATE_ID_IGNORED to (kind == ChangeKind.CREATE && objectId != null),
            ChangeDefect.FORM_CREATE_VERSION_IGNORED to (kind == ChangeKind.CREATE && expectedVersion != null),
            ChangeDefect.FORM_ID_MISSING_ACCEPTED to (kind != ChangeKind.CREATE && objectId == null),
            ChangeDefect.FORM_VERSION_MISSING_ACCEPTED to (kind != ChangeKind.CREATE && expectedVersion == null),
            ChangeDefect.FORM_PROPOSAL_MISSING_ACCEPTED to (kind != ChangeKind.DELETE && content == null),
            ChangeDefect.FORM_DELETE_PROPOSAL_IGNORED to (kind == ChangeKind.DELETE && content != null),
        )
        if (checks.any { (x, violated) -> violated && !on(x) }) throw rejected(ErrorCode.SCHEMA_VALIDATION_FAILED)
    }

    fun propose(
        c: SecurityContext,
        objectId: UUID?,
        kind: ChangeKind,
        expectedVersion: Long?,
        commandId: String,
        content: Any?,
        build: () -> D?,
    ): ChangeData<D> {
        if (!on(ChangeDefect.FORM_AFTER_PERMISSION)) checkForm(kind, objectId, expectedVersion, content)
        checkBeforePermission(kind, objectId, expectedVersion)
        permit(c, perms.propose, ChangeDefect.PROPOSE_UNCHECKED)
        if (on(ChangeDefect.FORM_AFTER_PERMISSION)) checkForm(kind, objectId, expectedVersion, content)
        return once(c, "propose", commandId, listOf(objectId, kind, expectedVersion, content)) {
            val existing = if (kind == ChangeKind.CREATE) null else lookup(objectId)
            if (on(ChangeDefect.PROPOSE_DEFINITION_BEFORE_VERSION) && kind != ChangeKind.DELETE) build()
            if (on(ChangeDefect.PROPOSE_PENDING_BEFORE_VERSION)) checkPending(kind, objectId)
            if (existing != null) checkObjectVersion(kind, existing.version, expectedVersion)
            checkPending(kind, objectId)
            val absent = content == null && on(ChangeDefect.FORM_PROPOSAL_MISSING_ACCEPTED)
            val proposed = if (kind == ChangeKind.DELETE || absent) null else build()
            val change = ChangeData(
                world.nextId(), existing?.id ?: world.nextId(), kind, baseVersion(kind, expectedVersion), proposed,
                record(c), world.now, CatalogChangeState.PENDING, null, null, 1L,
            )
            changes[change.changeId] = change
            observe(c, change, existing?.def, change.proposed)
            applyAtProposal(change)
            world.effects.catalog(world.now, c, evidence, change, existing?.def, "PROPOSE")
            change
        }
    }

    private fun lookup(objectId: UUID?): Stored<D> = store[objectId] ?: throw rejected(
        if (on(ChangeDefect.PROPOSE_UNKNOWN_AS_VERSION_CONFLICT)) ErrorCode.OBJECT_VERSION_CONFLICT
        else ErrorCode.OBJECT_NOT_FOUND,
    )

    /** Die Prüfungen, die eine Verletzung vor die Berechtigung von `propose` stellt. */
    private fun checkBeforePermission(kind: ChangeKind, objectId: UUID?, expectedVersion: Long?) {
        if (kind == ChangeKind.CREATE) return
        if (on(ChangeDefect.PROPOSE_EXISTENCE_BEFORE_PERMISSION) && objectId !in store) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        if (on(ChangeDefect.PROPOSE_VERSION_BEFORE_PERMISSION)) {
            store[objectId]?.let { checkObjectVersion(kind, it.version, expectedVersion) }
        }
    }

    private fun baseVersion(kind: ChangeKind, expectedVersion: Long?): Long? = when {
        kind == ChangeKind.CREATE -> 1L.takeIf { on(ChangeDefect.CREATE_CARRIES_BASE_VERSION) }
        on(ChangeDefect.BASE_VERSION_ZERO) -> 0L
        on(ChangeDefect.BASE_VERSION_FIXED_ONE) -> 1L
        else -> expectedVersion
    }

    private fun checkObjectVersion(kind: ChangeKind, actual: Long, expected: Long?) {
        val skipped = (kind == ChangeKind.UPDATE && on(ChangeDefect.UPDATE_VERSION_UNCHECKED)) ||
            (kind == ChangeKind.DELETE && on(ChangeDefect.DELETE_VERSION_UNCHECKED))
        if (skipped || actual == expected) return
        throw if (on(ChangeDefect.PROPOSE_VERSION_WRONG_CODE)) rejectedByRule("VERSION")
        else rejected(ErrorCode.OBJECT_VERSION_CONFLICT)
    }

    private fun isOpen(change: ChangeData<D>) =
        change.state == CatalogChangeState.PENDING ||
            (on(ChangeDefect.PENDING_STAYS_AFTER_WITHDRAW) && change.state == CatalogChangeState.WITHDRAWN) ||
            (on(ChangeDefect.PENDING_STAYS_AFTER_REJECT) && change.state == CatalogChangeState.REJECTED) ||
            (on(ChangeDefect.PENDING_STAYS_AFTER_APPLY) && change.state == CatalogChangeState.APPLIED)

    private fun checkPending(kind: ChangeKind, objectId: UUID?) {
        if (on(ChangeDefect.PENDING_UNLIMITED)) return
        val open = changes.values.filter(::isOpen)
        val blocked = when {
            kind == ChangeKind.CREATE -> on(ChangeDefect.PENDING_BLOCKS_CREATE) && open.any { it.kind == kind }
            kind == ChangeKind.DELETE && on(ChangeDefect.PENDING_BLOCKS_ONLY_UPDATE) -> false
            else -> open.any { it.objectId == objectId }
        }
        if (blocked) throw rejectedByRule("CHANGE_PENDING")
    }

    private fun applyAtProposal(change: ChangeData<D>) {
        val early = when (change.kind) {
            ChangeKind.CREATE -> on(ChangeDefect.CREATE_APPLIED_AT_PROPOSAL)
            ChangeKind.UPDATE -> on(ChangeDefect.UPDATE_APPLIED_AT_PROPOSAL)
            ChangeKind.DELETE -> on(ChangeDefect.DELETE_APPLIED_AT_PROPOSAL)
        }
        if (early) applyEffect(change)
    }

    private fun applyEffect(change: ChangeData<D>) {
        val id = if (on(ChangeDefect.APPROVE_REASSIGNS_ID) && change.kind == ChangeKind.CREATE) world.nextId()
        else change.objectId
        when (change.kind) {
            ChangeKind.CREATE -> store[id] = Stored(id, change.proposed!!, 1L)
            ChangeKind.UPDATE -> store[id]?.let {
                if (!on(ChangeDefect.APPROVE_KEEPS_OLD_DEFINITION)) it.def = change.proposed!!
                if (!on(ChangeDefect.UPDATE_KEEPS_VERSION)) it.version++
            }
            ChangeKind.DELETE -> if (!on(ChangeDefect.APPROVE_KEEPS_DELETED)) store.remove(id)
        }
    }

    private fun load(changeId: UUID, missing: ErrorCode = ErrorCode.OBJECT_NOT_FOUND) =
        changes[changeId] ?: throw rejected(missing)

    /** SPEC-308 Nr. 2 f): unbekannte `changeId` ohne uneingeschränktes Lesen `ACCESS_DENIED`, sonst unbekannt. */
    private fun missing(c: SecurityContext, asDenied: ChangeDefect, leaks: ChangeDefect): ErrorCode = when {
        on(asDenied) -> ErrorCode.ACCESS_DENIED
        on(leaks) || perms.read in c.permissions -> ErrorCode.OBJECT_NOT_FOUND
        else -> ErrorCode.ACCESS_DENIED
    }

    private fun checkChangeVersion(change: ChangeData<D>, expected: Long, skipped: ChangeDefect) {
        if (!on(skipped) && change.version != expected) throw rejected(ErrorCode.OBJECT_VERSION_CONFLICT)
    }

    /** [approveCheck] prüft die Bedingungen der Rolle bzw. des Angebots nach der Vier-Augen-Regel. */
    fun decide(
        c: SecurityContext,
        changeId: UUID,
        decision: ApprovalDecision,
        expectedVersion: Long,
        commandId: String,
        approveCheck: (ChangeData<D>, SecurityContext) -> Unit,
    ): ChangeData<D> {
        if (on(ChangeDefect.DECIDE_EXISTENCE_BEFORE_PERMISSION) && changeId !in changes) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        permit(c, perms.approve, ChangeDefect.DECIDE_UNCHECKED)
        if (on(ChangeDefect.DECIDE_REPLAY_RECHECKS_STATE) && seen.isNotEmpty()) {
            val replayed = seen.keys.any { it[2] == "decide" && it[3] == commandId }
            if (replayed && load(changeId).state != CatalogChangeState.PENDING) throw rejectedByRule("STATE_INVALID")
        }
        return once(c, "decide", commandId, listOf(changeId, decision, expectedVersion)) {
            val change = load(changeId, missing(c, ChangeDefect.DECIDE_UNKNOWN_AS_DENIED,
                ChangeDefect.DECIDE_UNKNOWN_WITHOUT_READ_NOT_FOUND))
            decideChecked(c, change, decision, expectedVersion, approveCheck)
        }
    }

    private fun decideChecked(
        c: SecurityContext,
        change: ChangeData<D>,
        decision: ApprovalDecision,
        expectedVersion: Long,
        approveCheck: (ChangeData<D>, SecurityContext) -> Unit,
    ): ChangeData<D> {
        if (!on(ChangeDefect.DECIDE_VERSION_AFTER_STATE) && !on(ChangeDefect.DECIDE_VERSION_AFTER_FOUR_EYES)) {
            checkChangeVersion(change, expectedVersion, ChangeDefect.DECIDE_VERSION_UNCHECKED)
        }
        if (on(ChangeDefect.DECIDE_FOUR_EYES_BEFORE_STATE) && decision == ApprovalDecision.APPROVE) {
            checkFourEyes(c, change)
        }
        val ignoresState = if (decision == ApprovalDecision.APPROVE) on(ChangeDefect.APPROVE_IGNORES_STATE)
        else on(ChangeDefect.REJECT_IGNORES_STATE)
        if (change.state != CatalogChangeState.PENDING && !ignoresState) throw rejectedByRule("STATE_INVALID")
        if (on(ChangeDefect.DECIDE_VERSION_AFTER_STATE)) {
            checkChangeVersion(change, expectedVersion, ChangeDefect.DECIDE_VERSION_UNCHECKED)
        }
        if (c.identityId == null && !on(ChangeDefect.NO_IDENTITY_REQUIRED)) {
            throw rejected(ErrorCode.IDENTITY_CONTEXT_MISSING)
        }
        if (decision == ApprovalDecision.APPROVE || on(ChangeDefect.FOUR_EYES_ON_REJECT)) checkFourEyes(c, change)
        if (on(ChangeDefect.DECIDE_VERSION_AFTER_FOUR_EYES)) {
            checkChangeVersion(change, expectedVersion, ChangeDefect.DECIDE_VERSION_UNCHECKED)
        }
        if (decision == ApprovalDecision.APPROVE) approveCheck(change, c)
        return finish(c, change, decision)
    }

    private fun checkFourEyes(c: SecurityContext, change: ChangeData<D>) {
        if (on(ChangeDefect.FOUR_EYES_UNCHECKED)) return
        val samePrincipal = change.requestedBy.issuer == c.issuer && change.requestedBy.principalId == c.principalId
        if (samePrincipal) throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
        if (on(ChangeDefect.SAME_PERSON_MAY_APPROVE)) return
        val proposer = world.personOf(Actor(change.requestedBy.issuer, change.requestedBy.principalId))
        if (proposer != null && proposer == world.personOf(c)) {
            throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
        }
    }

    private fun finish(c: SecurityContext, change: ChangeData<D>, decision: ApprovalDecision): ChangeData<D> {
        val state = if (decision == ApprovalDecision.APPROVE) CatalogChangeState.APPLIED
        else CatalogChangeState.REJECTED
        val stamped = !on(ChangeDefect.DECISION_UNSTAMPED)
        val decided = change.copy(
            state = state,
            decidedBy = record(c).takeIf { stamped },
            decidedAt = world.now.takeIf { stamped },
            version = change.version + 1,
            requestedBy = if (on(ChangeDefect.REQUESTED_BY_IS_DECIDER)) record(c) else change.requestedBy,
        )
        changes[change.changeId] = decided
        val before = store[change.objectId]?.def
        val applied = decision == ApprovalDecision.APPROVE || on(ChangeDefect.REJECT_APPLIES)
        if (applied) applyEffect(decided)
        val current = store[change.objectId]
        world.effects.catalog(world.now, c, evidence, decided, before, decision.name)
        if (applied) world.effects.catalogEvent(world.now, c, evidence, decided, current)
        if (decision == ApprovalDecision.APPROVE) observe(c, decided, before, current?.def)
        return decided
    }

    fun withdraw(c: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String): ChangeData<D> {
        if (on(ChangeDefect.WITHDRAW_EXISTENCE_BEFORE_PERMISSION) && changeId !in changes) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        permit(c, perms.propose, ChangeDefect.WITHDRAW_UNCHECKED)
        return once(c, "withdraw", commandId, listOf(changeId, expectedVersion)) {
            val change = load(changeId, missing(c, ChangeDefect.WITHDRAW_UNKNOWN_AS_DENIED,
                ChangeDefect.WITHDRAW_UNKNOWN_WITHOUT_READ_NOT_FOUND))
            val author = { checkWithdrawAuthor(c, change) }
            val version = { checkWithdrawVersion(change, expectedVersion) }
            val state = { checkWithdrawState(change) }
            val steps = when {
                on(ChangeDefect.WITHDRAW_STATE_BEFORE_AUTHOR) -> listOf(state, author, version)
                on(ChangeDefect.WITHDRAW_VERSION_BEFORE_AUTHOR) -> listOf(version, author, state)
                on(ChangeDefect.WITHDRAW_STATE_BEFORE_VERSION) -> listOf(author, state, version)
                else -> listOf(author, version, state)
            }
            steps.forEach { it() }
            change.copy(state = CatalogChangeState.WITHDRAWN, version = change.version + 1)
                .also {
                    changes[changeId] = it
                    world.effects.catalog(world.now, c, evidence, it, store[it.objectId]?.def, "WITHDRAW")
                }
        }
    }

    private fun checkWithdrawAuthor(c: SecurityContext, change: ChangeData<D>) {
        val sameIssuer = change.requestedBy.issuer == c.issuer || on(ChangeDefect.WITHDRAW_AUTHOR_IGNORES_ISSUER)
        val own = sameIssuer && change.requestedBy.principalId == c.principalId
        val requester = world.personOf(Actor(change.requestedBy.issuer, change.requestedBy.principalId))
        val samePerson = on(ChangeDefect.WITHDRAW_BY_SAME_PERSON) && requester != null && requester == world.personOf(c)
        if (own || samePerson || on(ChangeDefect.WITHDRAW_BY_ANYONE)) return
        throw rejected(
            if (on(ChangeDefect.WITHDRAW_OTHER_WRONG_CODE)) ErrorCode.FOUR_EYES_VIOLATION else ErrorCode.ACCESS_DENIED,
        )
    }

    private fun checkWithdrawVersion(change: ChangeData<D>, expected: Long) {
        if (on(ChangeDefect.WITHDRAW_VERSION_UNCHECKED) || change.version == expected) return
        throw if (on(ChangeDefect.WITHDRAW_VERSION_WRONG_CODE)) rejectedByRule("VERSION")
        else rejected(ErrorCode.OBJECT_VERSION_CONFLICT)
    }

    private fun checkWithdrawState(change: ChangeData<D>) {
        if (change.state != CatalogChangeState.PENDING && !on(ChangeDefect.WITHDRAW_IGNORES_STATE)) {
            throw rejectedByRule("STATE_INVALID")
        }
    }

    fun change(changeId: UUID): ChangeData<D> = load(changeId)

    fun get(c: SecurityContext, id: UUID): Stored<D> {
        if (on(ChangeDefect.EXISTENCE_BEFORE_PERMISSION) && id !in store) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        permit(c, perms.read, ChangeDefect.GET_UNCHECKED)
        if (!world.inTenantA(c) && !on(ChangeDefect.GET_FOREIGN_TENANT)) throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        return store[id] ?: throw rejected(ErrorCode.OBJECT_NOT_FOUND)
    }

    fun list(c: SecurityContext, cursor: String?, limit: Int?): IamPage<Stored<D>> {
        if (on(ChangeDefect.LIST_LIMIT_BEFORE_PERMISSION)) limits.validate(limit)
        permit(c, perms.read, ChangeDefect.LIST_UNCHECKED)
        if (!on(ChangeDefect.LIST_LIMIT_AFTER_EXISTENCE)) limits.validate(limit)
        if (!world.inTenantA(c) && !on(ChangeDefect.LIST_FOREIGN_TENANT)) return IamPage(emptyList(), null)
        val ordered = when {
            on(ChangeDefect.LIST_UNSORTED) -> store.values.toList()
            on(ChangeDefect.LIST_SIGNED_ORDER) -> store.values.sortedBy { it.id }
            else -> store.values.sortedWith(compareBy(UNSIGNED_ID_ORDER) { it.id })
        }
        val rest = if (cursor == null) ordered else ordered.dropWhile { it.id.toString() != cursor }.drop(1)
        val size = if (on(ChangeDefect.LIST_LIMIT_IGNORED)) rest.size else limits.pageSize(limit, rest.size)
        val page = rest.take(size)
        val atLimit = on(ChangeDefect.LIST_CURSOR_AT_LIMIT) && limit != null && page.size == limit
        val more = rest.size > page.size || atLimit
        val next = if (more && !on(ChangeDefect.LIST_NO_CURSOR)) page.last().id.toString() else null
        return IamPage(page, next)
    }
}
