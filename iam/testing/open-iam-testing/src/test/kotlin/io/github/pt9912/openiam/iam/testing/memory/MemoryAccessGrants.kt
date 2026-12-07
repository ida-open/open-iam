package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.iam.api.AccessGrantPort
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.testing.ResourceRef
import java.util.UUID

/** Eingespielte Verletzung von `AccessGrantPort.revoke` (SPEC-424 Nr. 4 a)); ohne sie gilt der Vertrag. */
enum class GrantDefect {
    UNCHECKED_PERMISSION,
    PERMISSION_IGNORES_SOURCE,
    PERMISSION_IGNORES_RELATION,
    PERMISSION_IGNORES_TARGET,
    FOREIGN_GRANT_VISIBLE,
    FOREIGN_GRANT_REVEALED,
    VERSION_UNCHECKED,
    VERSION_CONFLICT_ONLY_BELOW,
    VERSION_BEFORE_PERMISSION,
    ALLOWS_ENDED,
    ONLY_ACTIVE,
    UNKNOWN_ACCEPTED,
    WRONG_REASON,
    KEEPS_STATE,
    KEEPS_VERSION,
    ALL_OF_IDENTITY,
    ALL_OF_RELATION,
    ALL_OF_TARGET,
    COMMAND_NOT_REPLAYED,
    COMMAND_CONFLICT_UNCHECKED,
    COMMAND_SHARED_BETWEEN_PRINCIPALS,
    VERSION_STEP_TWO,
}

/** `AccessGrantPort` im Speicher nach SPEC-424 Nr. 4 a). */
class MemoryAccessGrants(private val world: MemoryAccessWorld, private val defect: GrantDefect? = null) :
    AccessGrantPort {
    private val log = CommandLog<Unit>(
        defect != GrantDefect.COMMAND_NOT_REPLAYED, defect != GrantDefect.COMMAND_CONFLICT_UNCHECKED,
        defect == GrantDefect.COMMAND_SHARED_BETWEEN_PRINCIPALS,
    )

    private fun on(x: GrantDefect) = defect == x

    override fun revoke(context: SecurityContext, grantId: UUID, expectedVersion: Long, commandId: String) {
        val current = tenant(context)
        val source = if (on(GrantDefect.FOREIGN_GRANT_VISIBLE) && grantId in world.grants) world else current
        val entry = source.grants[grantId]
        if (on(GrantDefect.VERSION_BEFORE_PERMISSION) && entry != null && entry.version != expectedVersion) {
            throw rejected(ErrorCode.OBJECT_VERSION_CONFLICT)
        }
        permit(context, current, entry)
        log.once(context, "revoke", commandId, listOf(grantId, expectedVersion)) {
            if (entry == null && on(GrantDefect.UNKNOWN_ACCEPTED)) return@once
            if (entry == null && on(GrantDefect.FOREIGN_GRANT_REVEALED) && grantId in world.grants) {
                throw rejected(ErrorCode.OBJECT_NOT_FOUND)
            }
            val found = entry ?: throw rejectedByRule("ACCESS_NOT_GRANTED")
            checkVersion(found, expectedVersion)
            val open = found.state == AssignmentState.ACTIVE ||
                (found.state == AssignmentState.SCHEDULED && !on(GrantDefect.ONLY_ACTIVE))
            if (!open && !on(GrantDefect.ALLOWS_ENDED)) throw rejectedByRule("ACCESS_NOT_GRANTED")
            val previousRelation = found.relationPresent
            end(source, found)
            source.effects.grant(found, source.now, "END", context, previousRelation)
        }
    }

    private fun tenant(context: SecurityContext): MemoryAccessWorld =
        when (context.tenantId ?: throw rejected(ErrorCode.TENANT_CONTEXT_MISSING)) {
            ContractTenants.A.value -> world
            ContractTenants.B.value -> world.forTenant(ContractTenants.B.value)
            else -> throw rejected(ErrorCode.TENANT_UNKNOWN)
        }

    private fun permit(context: SecurityContext, current: MemoryAccessWorld, entry: GrantEntry?) {
        if (on(GrantDefect.UNCHECKED_PERMISSION) || "relation.delete" in context.permissions) return
        if (entry == null) throw rejected(ErrorCode.ACCESS_DENIED)
        val relation = ResourceRef.Relation(entry.identityId, entry.relationTypeId, entry.targetId)
        val allowed = current.allowsRelation(current.actorOf(context), "relation.delete", relation, ::matches)
        if (!allowed) throw rejected(ErrorCode.ACCESS_DENIED)
    }

    private fun matches(granted: ResourceRef.Relation, actual: ResourceRef.Relation) =
        (granted.sourceId == actual.sourceId || on(GrantDefect.PERMISSION_IGNORES_SOURCE)) &&
            (granted.relationTypeId == actual.relationTypeId || on(GrantDefect.PERMISSION_IGNORES_RELATION)) &&
            (granted.targetId == actual.targetId || on(GrantDefect.PERMISSION_IGNORES_TARGET))

    private fun checkVersion(found: GrantEntry, expected: Long) {
        val conflict = if (on(GrantDefect.VERSION_CONFLICT_ONLY_BELOW)) found.version < expected
        else found.version != expected
        if (conflict && !on(GrantDefect.VERSION_UNCHECKED)) throw rejected(ErrorCode.OBJECT_VERSION_CONFLICT)
    }

    private fun end(source: MemoryAccessWorld, entry: GrantEntry) {
        val targets = source.grants.values.filter {
            it === entry ||
                (on(GrantDefect.ALL_OF_IDENTITY) && it.identityId == entry.identityId) ||
                (on(GrantDefect.ALL_OF_RELATION) && it.relationTypeId == entry.relationTypeId) ||
                (on(GrantDefect.ALL_OF_TARGET) && it.targetId == entry.targetId)
        }
        for (target in targets) {
            if (!on(GrantDefect.KEEPS_STATE)) target.state = AssignmentState.ENDED
            target.relationPresent = false
            target.endReason = if (on(GrantDefect.WRONG_REASON)) "EXPIRED" else "REVOKED"
            when {
                on(GrantDefect.VERSION_STEP_TWO) -> target.version += 2
                !on(GrantDefect.KEEPS_VERSION) -> target.version++
            }
        }
    }
}
