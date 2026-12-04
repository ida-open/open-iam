package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.EffectiveRole
import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.OwnersOfRole
import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.Responsible
import io.github.pt9912.openiam.blf.api.ResponsibilitySource
import io.github.pt9912.openiam.blf.api.ResponsibleRole
import io.github.pt9912.openiam.blf.api.RolesOfIdentity
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.UnendedAssignment
import io.github.pt9912.openiam.blf.testing.PlannedAccess
import io.github.pt9912.openiam.blf.testing.Responsibilities
import io.github.pt9912.openiam.blf.testing.RoleAssignments
import java.time.Instant
import java.util.UUID

/** Zuweisungen, Rollen und offene Anfragen je Mandant im Speicher; [defect] spielt eine Verletzung ein. */
class MemoryRoleAssignments(private val defect: PolicyDefect?) : RoleAssignments, EffectiveRoleSource {
    private class Entry(
        val tenantId: TenantId,
        val identityId: UUID,
        val roleId: String,
        val assignmentId: String?,
        val validFrom: Instant,
        val validUntil: Instant?,
    ) {
        val openRequest get() = assignmentId == null

        fun validAt(at: Instant) = !at.isBefore(validFrom) && (validUntil == null || at.isBefore(validUntil))
    }

    private val roles = ArrayList<Triple<TenantId, String, Set<String>>>()
    private val entries = ArrayList<Entry>()

    @Synchronized
    override fun defineRole(tenantId: TenantId, roleId: String, permissions: Set<String>) {
        roles += Triple(tenantId, roleId, permissions)
    }

    @Synchronized
    override fun assign(
        tenantId: TenantId,
        identityId: UUID,
        roleId: String,
        assignmentId: String,
        validFrom: Instant,
        validUntil: Instant?,
    ) {
        entries += Entry(tenantId, identityId, roleId, assignmentId, validFrom, validUntil)
    }

    @Synchronized
    override fun requestAssign(
        tenantId: TenantId,
        identityId: UUID,
        roleId: String,
        validFrom: Instant,
        validUntil: Instant?,
    ) {
        entries += Entry(tenantId, identityId, roleId, null, validFrom, validUntil)
    }

    private fun permissionsOf(entry: Entry): Set<String> {
        val own = roles.filter { it.second == entry.roleId }
        val chosen = if (defect == PolicyDefect.EFFECTIVE_PERMISSIONS_FROM_OTHER_TENANT) own.last() else
            own.last { it.first == entry.tenantId }
        return chosen.third
    }

    private fun visible(tenantId: TenantId, identityId: UUID, ignoreTenant: Boolean): List<Entry> {
        val foreign = entries.none { it.tenantId == tenantId && it.identityId == identityId } &&
            entries.any { it.identityId == identityId }
        check(!(foreign && defect == PolicyDefect.EFFECTIVE_FOREIGN_IDENTITY_REJECTED)) {
            "Identität gehört einem anderen Mandanten"
        }
        return entries.filter { it.identityId == identityId && (ignoreTenant || it.tenantId == tenantId) }
    }

    @Synchronized
    override fun effective(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): List<EffectiveRole> =
        visible(tenantId, identityId, defect == PolicyDefect.EFFECTIVE_IGNORES_TENANT)
            .filter { !it.openRequest && it.validAt(at) }
            .map { EffectiveRole(it.roleId, it.assignmentId.orEmpty(), permissionsOf(it)) }

    @Synchronized
    override fun unended(tx: Transaction, tenantId: TenantId, identityId: UUID): List<UnendedAssignment> =
        visible(tenantId, identityId, defect == PolicyDefect.UNENDED_IGNORES_TENANT).map {
            UnendedAssignment(
                it.roleId, it.assignmentId, permissionsOf(it), it.validFrom, it.validUntil, it.openRequest,
            )
        }
}

/** Vorgemerkte Zugriffe und offene Anfragen `ASSIGN` je Mandant im Speicher; [defect] spielt eine Verletzung ein. */
class MemoryPlannedAccess(private val defect: PolicyDefect?) : PlannedAccess, PlannedRelationSource {
    private class Entry(val tenantId: TenantId, val identityId: UUID, val relation: RelationRef, val request: Boolean)

    private val entries = ArrayList<Entry>()

    @Synchronized
    override fun reserve(tenantId: TenantId, identityId: UUID, relation: RelationRef) {
        entries += Entry(tenantId, identityId, relation, false)
    }

    @Synchronized
    override fun request(tenantId: TenantId, identityId: UUID, relation: RelationRef) {
        entries += Entry(tenantId, identityId, relation, true)
    }

    private fun Entry.visibleTo(tenantId: TenantId): Boolean {
        val ignoreTenant = when (defect) {
            PolicyDefect.PLANNED_RESERVATIONS_IGNORE_TENANT -> !request
            PolicyDefect.PLANNED_REQUESTS_IGNORE_TENANT -> request
            else -> false
        }
        return ignoreTenant || this.tenantId == tenantId
    }

    @Synchronized
    override fun planned(tx: Transaction, tenantId: TenantId, identityId: UUID): List<RelationRef> {
        val foreign = entries.none { it.tenantId == tenantId && it.identityId == identityId } &&
            entries.any { it.identityId == identityId }
        check(!(foreign && defect == PolicyDefect.PLANNED_FOREIGN_IDENTITY_REJECTED)) {
            "Identität gehört einem anderen Mandanten"
        }
        return entries.filter { it.identityId == identityId && it.visibleTo(tenantId) }.map { it.relation }
    }
}

/** Die `owners` der Rollen je Mandant im Speicher; [defect] spielt eine Verletzung ein. */
class MemoryResponsibilities(private val defect: PolicyDefect?) : Responsibilities, ResponsibilitySource {
    private class Entry(val tenantId: TenantId, val roleId: String, val identityId: UUID, val dormant: Boolean)

    private val entries = ArrayList<Entry>()

    @Synchronized
    override fun addOwner(tenantId: TenantId, roleId: String, identityId: UUID, dormant: Boolean) {
        entries += Entry(tenantId, roleId, identityId, dormant)
    }

    private fun dormantOf(entry: Entry) =
        if (defect == PolicyDefect.OWNERS_DORMANT_FROM_OTHER_TENANT) {
            entries.any { it.roleId == entry.roleId && it.identityId == entry.identityId && it.dormant }
        } else {
            entry.dormant
        }

    @Synchronized
    override fun ownersOf(tx: Transaction, tenantId: TenantId, roleId: String): OwnersOfRole {
        val ofRole = entries.filter { it.roleId == roleId }
        val foreign = ofRole.none { it.tenantId == tenantId } && ofRole.isNotEmpty()
        check(!(foreign && defect == PolicyDefect.OWNERS_FOREIGN_ROLE_REJECTED)) {
            "Rolle gehört einem anderen Mandanten"
        }
        val rows = ofRole.filter { defect == PolicyDefect.OWNERS_IGNORE_TENANT || it.tenantId == tenantId }
        val count = if (defect == PolicyDefect.OWNERS_COUNT_IGNORES_TENANT) {
            ofRole.map { it.identityId }.distinct().size
        } else {
            rows.size
        }
        return OwnersOfRole(count.toLong(), rows.map { Responsible(it.identityId, dormantOf(it)) })
    }

    @Synchronized
    override fun rolesOf(tx: Transaction, tenantId: TenantId, identityId: UUID): RolesOfIdentity {
        val ofIdentity = entries.filter { it.identityId == identityId }
        val rows = ofIdentity.filter { defect == PolicyDefect.ROLES_OF_IGNORE_TENANT || it.tenantId == tenantId }
        val count = if (defect == PolicyDefect.ROLES_OF_COUNT_IGNORES_TENANT) {
            ofIdentity.map { it.roleId }.distinct().size
        } else {
            rows.size
        }
        return RolesOfIdentity(count.toLong(), rows.map { ResponsibleRole(it.roleId, it.dormant) })
    }
}
