package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.iam.api.AssignmentEndReason
import io.github.pt9912.openiam.iam.api.AssignmentOrigin
import io.github.pt9912.openiam.iam.api.AssignmentOriginKind
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.IamPage
import io.github.pt9912.openiam.iam.api.RoleAssignmentPort
import io.github.pt9912.openiam.iam.api.RoleAssignmentView
import io.github.pt9912.openiam.iam.api.RoleDefinition
import io.github.pt9912.openiam.iam.testing.IdentitySeed
import io.github.pt9912.openiam.iam.testing.UNSIGNED_ID_ORDER
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** Eingespielte Verletzung von `RoleAssignmentPort` (SPEC-309, SPEC-314 Nr. 2, SPEC-315); ohne sie gilt der Vertrag. */
enum class AssignmentDefect {
    ASSIGN_UNCHECKED,
    REVOKE_UNCHECKED,
    LIST_UNCHECKED,
    VALIDATES_BEFORE_PERMISSION,
    ALLOWS_APPROVAL_REQUIRED,
    IGNORES_IDENTITY_KIND,
    ALLOWS_EXISTING,
    REJECTS_AFTER_ENDED,
    ALLOWS_SELF,
    SELF_BY_IDENTITY_ONLY,
    SELF_AFTER_APPROVAL_CHECK,
    IGNORES_UNASSIGNABLE,
    UNKNOWN_ROLE_ACCEPTED,
    UNKNOWN_IDENTITY_ACCEPTED,
    TO_EQUALS_FROM_ACCEPTED,
    TO_NOT_AFTER_NOW_ACCEPTED,
    TO_BEFORE_FROM_ACCEPTED,
    DURATION_UNCHECKED,
    DURATION_OPEN_END_ACCEPTED,
    DURATION_LIMIT_EXCLUSIVE,
    DURATION_FROM_NOW,
    STATE_ALWAYS_ACTIVE,
    STATE_IGNORES_EVER_ACTIVE,
    VALID_FROM_NOT_NOW,
    ORIGIN_NOT_DIRECT,
    ORIGIN_WITHOUT_PRINCIPAL,
    REVOKE_UNCHECKED_STATE,
    REVOKE_WRONG_REASON,
    REVOKE_KEEPS_STATE,
    REVOKE_ALL_OF_IDENTITY,
    REVOKE_ALL_OF_ROLE,
    REVOKE_VERSION_UNCHECKED,
    REVOKE_KEEPS_VERSION,
    REVOKE_FOREIGN_ASSIGNMENT,
    REVOKE_ONLY_ACTIVE,
    LIST_UNSORTED,
    LIST_SIGNED_ORDER,
    REVOKE_EXISTENCE_BEFORE_PERMISSION,
    LIST_EXISTENCE_BEFORE_PERMISSION,
    LIST_LIMIT_IGNORED,
    LIST_CURSOR_AT_LIMIT,
    LIST_ALL_IDENTITIES,
    LIST_FOREIGN_TENANT,
    COMMAND_NOT_REPLAYED,
    COMMAND_CONFLICT_UNCHECKED,
    COMMAND_SHARED_BETWEEN_PRINCIPALS,
    COMMAND_SHARED_BETWEEN_OPERATIONS,
    ALLOWS_EXISTING_SCHEDULED,
    UNKNOWN_ROLE_NOT_FOUND_WITHOUT_READ,
    UNKNOWN_ROLE_DENIED_WITH_READ,
    UNKNOWN_IDENTITY_NOT_FOUND_WITHOUT_READ,
    UNKNOWN_IDENTITY_DENIED_WITH_READ,
    UNKNOWN_ROLE_CHECKED_FIRST,
    FOREIGN_TENANT_IDENTITY_ACCEPTED,
    LIST_INCLUDES_ENDED,
    LIST_ONLY_ACTIVE,
    LIST_UNKNOWN_IDENTITY_EMPTY,
    LIST_UNKNOWN_DENIED_WITH_READ,
    LIST_LIMIT_BEFORE_PERMISSION,
    LIST_LIMIT_AFTER_EXISTENCE,
    LIST_KNOWN_WITHOUT_ASSIGNMENT_NOT_FOUND,
    LIMIT_DEFAULT_UNBOUNDED,
    LIMIT_ZERO_ACCEPTED,
    LIMIT_NEGATIVE_ACCEPTED,
    LIMIT_ABOVE_MAX_ACCEPTED,
    LIMIT_MAX_REJECTED,
    LIMIT_ONE_REJECTED,
    VERSION_STARTS_AT_ZERO,
    VERSION_SCHEDULED_STARTS_AT_ZERO,
    REVOKE_STEPS_BY_TWO,
    CAUSES_ORIGIN_NOT_COMMAND,
    CAUSES_ACTOR_WITHOUT_IDENTITY,
    CAUSES_ACTOR_NOT_CALLER,
}

/** Die Wiederholung über `commandId` (SPEC-443 Nr. 2 bis 4) eines Ports im Speicher. */
internal class CommandLog<T : Any>(
    private val replays: Boolean,
    private val conflicts: Boolean,
    private val sharedPrincipals: Boolean = false,
    private val sharedOperations: Boolean = false,
) {
    private val seen = HashMap<List<Any?>, Pair<Int, T>>()

    fun once(c: SecurityContext, op: String, commandId: String, content: Any?, run: () -> T): T {
        val key = listOf(
            c.tenantId, if (sharedPrincipals) "" else c.issuer, if (sharedPrincipals) "" else c.principalId,
            if (sharedOperations) "" else op, commandId,
        )
        val hash = content.hashCode()
        val known = seen[key]
        if (known != null && replays) {
            if (known.first == hash) return known.second
            if (conflicts) throw BlfException(ErrorCode.COMMAND_ID_CONFLICT)
        }
        return run().also { seen[key] = hash to it }
    }
}

/** `RoleAssignmentPort` im Speicher nach SPEC-309 Nr. 1 bis 5. */
class MemoryRoleAssignments(private val world: MemoryAccessWorld, private val defect: AssignmentDefect? = null) :
    RoleAssignmentPort {
    private val log = CommandLog<RoleAssignmentView>(
        defect != AssignmentDefect.COMMAND_NOT_REPLAYED, defect != AssignmentDefect.COMMAND_CONFLICT_UNCHECKED,
        defect == AssignmentDefect.COMMAND_SHARED_BETWEEN_PRINCIPALS,
        defect == AssignmentDefect.COMMAND_SHARED_BETWEEN_OPERATIONS,
    )

    private fun on(x: AssignmentDefect) = defect == x

    private val limits = LimitRules(
        on(AssignmentDefect.LIMIT_DEFAULT_UNBOUNDED), on(AssignmentDefect.LIMIT_ZERO_ACCEPTED),
        on(AssignmentDefect.LIMIT_NEGATIVE_ACCEPTED), on(AssignmentDefect.LIMIT_ABOVE_MAX_ACCEPTED),
        on(AssignmentDefect.LIMIT_MAX_REJECTED), on(AssignmentDefect.LIMIT_ONE_REJECTED),
    )

    /** SPEC-309 Nr. 3 b), c), SPEC-126: unbekannt ist `OBJECT_NOT_FOUND`, ohne Leseberechtigung des Typs verweigert. */
    private fun unknown(c: SecurityContext, permission: String, foundWithoutRead: Boolean, deniedWithRead: Boolean) =
        rejected(
            if ((foundWithoutRead || permission in c.permissions) && !deniedWithRead) ErrorCode.OBJECT_NOT_FOUND
            else ErrorCode.ACCESS_DENIED,
        )

    private fun permit(c: SecurityContext, permission: String, unchecked: AssignmentDefect) {
        if (!on(unchecked) && permission !in c.permissions) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    override fun assign(
        context: SecurityContext,
        identityId: UUID,
        roleId: UUID,
        validFrom: Instant?,
        validTo: Instant?,
        commandId: String,
    ): RoleAssignmentView {
        if (on(AssignmentDefect.VALIDATES_BEFORE_PERMISSION) && roleId !in world.roles) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        permit(context, "role.assign", AssignmentDefect.ASSIGN_UNCHECKED)
        return log.once(context, "assign", commandId, listOf(identityId, roleId, validFrom, validTo)) {
            create(context, identityId, roleId, validFrom, validTo)
        }
    }

    private fun create(c: SecurityContext, identityId: UUID, roleId: UUID, from: Instant?, to: Instant?):
        RoleAssignmentView {
        val identity = world.identities[identityId]
        val role = world.roles[roleId]
        checkExistence(c, identity, role)
        if (role != null && identity != null) checkIdentity(identity, role)
        if (!on(AssignmentDefect.SELF_AFTER_APPROVAL_CHECK)) checkSelf(c, identityId)
        if (role != null && role.def.approvalRequired && !on(AssignmentDefect.ALLOWS_APPROVAL_REQUIRED)) {
            throw rejectedByRule("ROLE_APPROVAL_REQUIRED")
        }
        if (on(AssignmentDefect.SELF_AFTER_APPROVAL_CHECK)) checkSelf(c, identityId)
        checkExisting(identityId, roleId)
        checkValidity(from ?: world.now, to, role?.def?.maxAssignmentDays)
        return store(c, identityId, roleId, from, to, identity?.everActive ?: true)
    }

    private fun checkExistence(c: SecurityContext, identity: IdentitySeed?, role: Stored<RoleDefinition>?) {
        val checks = listOf(
            { checkIdentityKnown(c, identity) },
            { checkRoleKnown(c, role) },
        )
        (if (on(AssignmentDefect.UNKNOWN_ROLE_CHECKED_FIRST)) checks.reversed() else checks).forEach { it() }
    }

    private fun checkIdentityKnown(c: SecurityContext, identity: IdentitySeed?) {
        val foreign = !world.inTenantA(c) && !on(AssignmentDefect.FOREIGN_TENANT_IDENTITY_ACCEPTED)
        if (foreign || (identity == null && !on(AssignmentDefect.UNKNOWN_IDENTITY_ACCEPTED))) {
            throw unknown(c, "object.read", on(AssignmentDefect.UNKNOWN_IDENTITY_NOT_FOUND_WITHOUT_READ),
                on(AssignmentDefect.UNKNOWN_IDENTITY_DENIED_WITH_READ))
        }
    }

    private fun checkRoleKnown(c: SecurityContext, role: Stored<RoleDefinition>?) {
        if (role == null && !on(AssignmentDefect.UNKNOWN_ROLE_ACCEPTED)) {
            throw unknown(c, "role.read", on(AssignmentDefect.UNKNOWN_ROLE_NOT_FOUND_WITHOUT_READ),
                on(AssignmentDefect.UNKNOWN_ROLE_DENIED_WITH_READ))
        }
    }

    private fun checkIdentity(identity: IdentitySeed, role: Stored<RoleDefinition>) {
        if (!identity.assignable && !on(AssignmentDefect.IGNORES_UNASSIGNABLE)) {
            throw rejectedByRule("IDENTITY_NOT_ASSIGNABLE")
        }
        if (identity.kind !in role.def.identityKinds && !on(AssignmentDefect.IGNORES_IDENTITY_KIND)) {
            throw rejectedByRule("IDENTITY_KIND_NOT_ALLOWED")
        }
    }

    private fun checkSelf(c: SecurityContext, identityId: UUID) {
        if (on(AssignmentDefect.ALLOWS_SELF)) return
        val own = c.identityId?.let(UUID::fromString) ?: return
        val same = if (on(AssignmentDefect.SELF_BY_IDENTITY_ONLY)) identityId == own
        else world.identities[identityId]?.person == world.identities[own]?.person
        if (same) throw rejected(ErrorCode.FOUR_EYES_VIOLATION)
    }

    private fun checkExisting(identityId: UUID, roleId: UUID) {
        val blocking = world.assignments.values.any {
            it.identityId == identityId && it.roleId == roleId &&
                (it.state == AssignmentState.ACTIVE ||
                    (it.state == AssignmentState.SCHEDULED && !on(AssignmentDefect.ALLOWS_EXISTING_SCHEDULED)) ||
                    (it.state == AssignmentState.ENDED && on(AssignmentDefect.REJECTS_AFTER_ENDED)))
        }
        if (blocking && !on(AssignmentDefect.ALLOWS_EXISTING)) throw rejectedByRule("ASSIGNMENT_ALREADY_EXISTS")
    }

    private fun checkValidity(start: Instant, to: Instant?, maxDays: Int?) {
        if (to != null) {
            val afterFrom = when {
                on(AssignmentDefect.TO_BEFORE_FROM_ACCEPTED) -> true
                on(AssignmentDefect.TO_EQUALS_FROM_ACCEPTED) -> !to.isBefore(start)
                else -> to.isAfter(start)
            }
            val afterNow = if (on(AssignmentDefect.TO_NOT_AFTER_NOW_ACCEPTED)) !to.isBefore(world.now)
            else to.isAfter(world.now)
            if (!afterFrom || !afterNow) throw rejectedByRule("ASSIGNMENT_VALIDITY_INVALID")
        }
        if (maxDays == null || on(AssignmentDefect.DURATION_UNCHECKED)) return
        if (to == null) {
            if (!on(AssignmentDefect.DURATION_OPEN_END_ACCEPTED)) throw rejectedByRule("ASSIGNMENT_DURATION_EXCEEDED")
            return
        }
        val base = if (on(AssignmentDefect.DURATION_FROM_NOW)) world.now else start
        val limit = base.plus(Duration.ofHours(24L * maxDays))
        val exceeded = if (on(AssignmentDefect.DURATION_LIMIT_EXCLUSIVE)) !to.isBefore(limit) else to.isAfter(limit)
        if (exceeded) throw rejectedByRule("ASSIGNMENT_DURATION_EXCEEDED")
    }

    private fun store(c: SecurityContext, identityId: UUID, roleId: UUID, from: Instant?, to: Instant?, ever: Boolean):
        RoleAssignmentView {
        val start = from ?: world.now
        val scheduled = start.isAfter(world.now) || (!ever && !on(AssignmentDefect.STATE_IGNORES_EVER_ACTIVE))
        val state = if (on(AssignmentDefect.STATE_ALWAYS_ACTIVE) || !scheduled) AssignmentState.ACTIVE
        else AssignmentState.SCHEDULED
        val actor = Actor(c.issuer, c.principalId)
        val origin = AssignmentOrigin(
            if (on(AssignmentDefect.ORIGIN_NOT_DIRECT)) AssignmentOriginKind.RULE else AssignmentOriginKind.DIRECT,
            actor.takeUnless { on(AssignmentDefect.ORIGIN_WITHOUT_PRINCIPAL) }, null, null, null, null, null,
            causes(c), emptyList(),
        )
        val validFrom = if (on(AssignmentDefect.VALID_FROM_NOT_NOW) && from == null) Instant.EPOCH else start
        val first = when {
            on(AssignmentDefect.VERSION_STARTS_AT_ZERO) -> 0L
            on(AssignmentDefect.VERSION_SCHEDULED_STARTS_AT_ZERO) && state == AssignmentState.SCHEDULED -> 0L
            else -> 1L
        }
        val entry = AssignmentEntry(world.nextId(), identityId, roleId, validFrom, to, state, null, origin, first)
        world.assignments[entry.id] = entry
        world.effects.assignment(entry, world.now, "CREATE", c)
        return entry.view()
    }

    /** SPEC-309 Nr. 4: `causes` einer direkten Zuweisung ist die Zeile `COMMAND` mit dem Aufrufer als `ActorRecord`. */
    private fun causes(c: SecurityContext): CauseSet {
        val actors = when {
            on(AssignmentDefect.CAUSES_ACTOR_NOT_CALLER) -> setOf(ActorRecord("other-issuer", "other"))
            on(AssignmentDefect.CAUSES_ACTOR_WITHOUT_IDENTITY) -> setOf(ActorRecord(c.issuer, c.principalId))
            else -> setOf(ActorRecord(c.issuer, c.principalId, c.identityId?.let(UUID::fromString)))
        }
        val origins = if (on(AssignmentDefect.CAUSES_ORIGIN_NOT_COMMAND)) setOf(CauseOrigin.PROCESS)
        else setOf(CauseOrigin.COMMAND)
        return CauseSet.of(origins, actors)
    }

    private fun AssignmentEntry.view() =
        RoleAssignmentView(id, identityId, roleId, validFrom, validTo, state, endReason, origin, version)

    override fun revoke(
        context: SecurityContext,
        identityId: UUID,
        assignmentId: UUID,
        expectedVersion: Long,
        commandId: String,
    ): RoleAssignmentView {
        if (on(AssignmentDefect.REVOKE_EXISTENCE_BEFORE_PERMISSION) && assignmentId !in world.assignments) {
            throw rejectedByRule("ROLE_NOT_ASSIGNED")
        }
        permit(context, "role.revoke", AssignmentDefect.REVOKE_UNCHECKED)
        return log.once(context, "revoke", commandId, listOf(identityId, assignmentId, expectedVersion)) {
            val found = world.assignments[assignmentId] ?: throw rejectedByRule("ROLE_NOT_ASSIGNED")
            if (found.identityId != identityId && !on(AssignmentDefect.REVOKE_FOREIGN_ASSIGNMENT)) {
                throw rejectedByRule("ROLE_NOT_ASSIGNED")
            }
            if (found.version != expectedVersion && !on(AssignmentDefect.REVOKE_VERSION_UNCHECKED)) {
                throw rejected(ErrorCode.OBJECT_VERSION_CONFLICT)
            }
            val open = found.state == AssignmentState.ACTIVE ||
                (found.state == AssignmentState.SCHEDULED && !on(AssignmentDefect.REVOKE_ONLY_ACTIVE))
            val previousRelation = found.relationPresent
            if (!open && !on(AssignmentDefect.REVOKE_UNCHECKED_STATE)) throw rejectedByRule("ROLE_NOT_ASSIGNED")
            end(found)
            world.effects.assignment(found, world.now, "END", context, previousRelation)
            found.view()
        }
    }

    private fun checkKnown(context: SecurityContext, identityId: UUID) {
        val foreign = !world.inTenantA(context) && !on(AssignmentDefect.LIST_FOREIGN_TENANT)
        val absent = identityId !in world.identities && !on(AssignmentDefect.LIST_UNKNOWN_IDENTITY_EMPTY)
        if (foreign || absent) {
            throw rejected(
                if (on(AssignmentDefect.LIST_UNKNOWN_DENIED_WITH_READ)) ErrorCode.ACCESS_DENIED
                else ErrorCode.OBJECT_NOT_FOUND,
            )
        }
    }

    private fun listed(entry: AssignmentEntry) = when (entry.state) {
        AssignmentState.ENDED -> on(AssignmentDefect.LIST_INCLUDES_ENDED)
        AssignmentState.SCHEDULED -> !on(AssignmentDefect.LIST_ONLY_ACTIVE)
        AssignmentState.ACTIVE -> true
    }

    private fun order(entries: List<AssignmentEntry>) = when {
        on(AssignmentDefect.LIST_UNSORTED) -> entries
        on(AssignmentDefect.LIST_SIGNED_ORDER) -> entries.sortedBy { it.id }
        else -> entries.sortedWith(compareBy(UNSIGNED_ID_ORDER) { it.id })
    }

    private fun end(entry: AssignmentEntry) {
        val targets = world.assignments.values.filter {
            it === entry ||
                (on(AssignmentDefect.REVOKE_ALL_OF_IDENTITY) && it.identityId == entry.identityId) ||
                (on(AssignmentDefect.REVOKE_ALL_OF_ROLE) && it.roleId == entry.roleId)
        }
        for (target in targets) {
            if (!on(AssignmentDefect.REVOKE_KEEPS_STATE)) target.state = AssignmentState.ENDED
            target.relationPresent = false
            target.endReason = if (on(AssignmentDefect.REVOKE_WRONG_REASON)) AssignmentEndReason.EXPIRED
            else AssignmentEndReason.REVOKED
            when {
                on(AssignmentDefect.REVOKE_STEPS_BY_TWO) -> target.version += 2
                !on(AssignmentDefect.REVOKE_KEEPS_VERSION) -> target.version++
            }
        }
    }

    override fun assignments(context: SecurityContext, identityId: UUID, cursor: String?, limit: Int?):
        IamPage<RoleAssignmentView> {
        if (on(AssignmentDefect.LIST_EXISTENCE_BEFORE_PERMISSION) && identityId !in world.identities) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        if (on(AssignmentDefect.LIST_LIMIT_BEFORE_PERMISSION)) limits.validate(limit)
        permit(context, "access.report.read", AssignmentDefect.LIST_UNCHECKED)
        if (!on(AssignmentDefect.LIST_LIMIT_AFTER_EXISTENCE)) limits.validate(limit)
        checkKnown(context, identityId)
        val mine = world.assignments.values.filter {
            (it.identityId == identityId || on(AssignmentDefect.LIST_ALL_IDENTITIES)) && listed(it)
        }
        if (mine.isEmpty() && on(AssignmentDefect.LIST_KNOWN_WITHOUT_ASSIGNMENT_NOT_FOUND)) {
            throw rejected(ErrorCode.OBJECT_NOT_FOUND)
        }
        val ordered = order(mine)
        val rest = if (cursor == null) ordered else ordered.dropWhile { it.id.toString() != cursor }.drop(1)
        val size = if (on(AssignmentDefect.LIST_LIMIT_IGNORED)) rest.size else limits.pageSize(limit, rest.size)
        val page = rest.take(size)
        val atLimit = on(AssignmentDefect.LIST_CURSOR_AT_LIMIT) && limit != null && page.size == limit
        val next = if (rest.size > page.size || atLimit) page.last().id.toString() else null
        return IamPage(page.map { it.view() }, next)
    }
}
