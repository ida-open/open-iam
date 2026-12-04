package io.github.pt9912.openiam.iam.testing.memory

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

    fun propose(
        c: SecurityContext,
        objectId: UUID?,
        kind: ChangeKind,
        expectedVersion: Long?,
        commandId: String,
        content: Any?,
        build: () -> D?,
    ): ChangeData<D> {
        if (on(ChangeDefect.PROPOSE_EXISTENCE_BEFORE_PERMISSION) && kind != ChangeKind.CREATE && objectId !in store) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        permit(c, perms.propose, ChangeDefect.PROPOSE_UNCHECKED)
        return once(c, "propose", commandId, listOf(objectId, kind, expectedVersion, content)) {
            val existing = if (kind == ChangeKind.CREATE) null
            else store[objectId] ?: throw rejected(ErrorCode.OBJECT_NOT_FOUND)
            if (existing != null) checkObjectVersion(kind, existing.version, expectedVersion)
            checkPending(kind, objectId)
            val proposed = if (kind == ChangeKind.DELETE) null else build()
            val change = ChangeData(
                world.nextId(), existing?.id ?: world.nextId(), kind,
                if (kind == ChangeKind.CREATE) null else expectedVersion, proposed, record(c), world.now,
                CatalogChangeState.PENDING, null, null, 1L,
            )
            changes[change.changeId] = change
            applyAtProposal(change)
            change
        }
    }

    private fun checkObjectVersion(kind: ChangeKind, actual: Long, expected: Long?) {
        val skipped = (kind == ChangeKind.UPDATE && on(ChangeDefect.UPDATE_VERSION_UNCHECKED)) ||
            (kind == ChangeKind.DELETE && on(ChangeDefect.DELETE_VERSION_UNCHECKED))
        if (!skipped && actual != expected) throw rejected(ErrorCode.OBJECT_VERSION_CONFLICT)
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
            val change = load(changeId, if (on(ChangeDefect.DECIDE_UNKNOWN_AS_DENIED)) ErrorCode.ACCESS_DENIED
            else ErrorCode.OBJECT_NOT_FOUND)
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
        if (decision == ApprovalDecision.APPROVE || on(ChangeDefect.REJECT_APPLIES)) applyEffect(decided)
        return decided
    }

    fun withdraw(c: SecurityContext, changeId: UUID, expectedVersion: Long, commandId: String): ChangeData<D> {
        if (on(ChangeDefect.WITHDRAW_EXISTENCE_BEFORE_PERMISSION) && changeId !in changes) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        permit(c, perms.propose, ChangeDefect.WITHDRAW_UNCHECKED)
        return once(c, "withdraw", commandId, listOf(changeId, expectedVersion)) {
            val change = load(changeId)
            checkChangeVersion(change, expectedVersion, ChangeDefect.WITHDRAW_VERSION_UNCHECKED)
            val own = change.requestedBy.issuer == c.issuer && change.requestedBy.principalId == c.principalId
            if (!own && !on(ChangeDefect.WITHDRAW_BY_ANYONE)) throw rejected(ErrorCode.ACCESS_DENIED)
            if (change.state != CatalogChangeState.PENDING && !on(ChangeDefect.WITHDRAW_IGNORES_STATE)) {
                throw rejectedByRule("STATE_INVALID")
            }
            change.copy(state = CatalogChangeState.WITHDRAWN, version = change.version + 1)
                .also { changes[changeId] = it }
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
        permit(c, perms.read, ChangeDefect.LIST_UNCHECKED)
        if (!world.inTenantA(c) && !on(ChangeDefect.LIST_FOREIGN_TENANT)) return IamPage(emptyList(), null)
        val ordered = when {
            on(ChangeDefect.LIST_UNSORTED) -> store.values.toList()
            on(ChangeDefect.LIST_SIGNED_ORDER) -> store.values.sortedBy { it.id }
            else -> store.values.sortedWith(compareBy(UNSIGNED_ID_ORDER) { it.id })
        }
        val rest = if (cursor == null) ordered else ordered.dropWhile { it.id.toString() != cursor }.drop(1)
        val size = if (on(ChangeDefect.LIST_LIMIT_IGNORED)) rest.size else limit ?: rest.size
        val page = rest.take(size)
        val atLimit = on(ChangeDefect.LIST_CURSOR_AT_LIMIT) && limit != null && page.size == limit
        val more = rest.size > page.size || atLimit
        val next = if (more && !on(ChangeDefect.LIST_NO_CURSOR)) page.last().id.toString() else null
        return IamPage(page, next)
    }
}
