package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.OwnersOfRole
import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.Responsible
import io.github.pt9912.openiam.blf.api.ResponsibilitySource
import io.github.pt9912.openiam.blf.api.ResponsibleRole
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.RolesOfIdentity
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.PlannedAccess
import io.github.pt9912.openiam.blf.testing.Responsibilities
import io.github.pt9912.openiam.blf.testing.RoleAssignments
import java.time.Instant
import java.util.UUID

/** Zuweisungen, Rollen und offene Anfragen je Mandant im Speicher. */
internal class MemoryRoleAssignments(private val defect: PolicyDefect?, private val accesses: ModuleMemoryAccess) :
    RoleAssignments, EffectiveRoleSource {
    private data class Entry(
        val tenantId: TenantId,
        val identityId: UUID,
        val roleId: String,
        val entryId: String,
        val validFrom: Instant?,
        val validTo: Instant?,
        val request: Boolean,
        val approved: Boolean = false,
        val ended: Boolean = false,
    ) {
        fun validAt(at: Instant) = requireNotNull(validFrom) <= at && (validTo == null || at < validTo)
    }

    private val identities = HashSet<Pair<TenantId, UUID>>()
    private val roles = LinkedHashMap<Pair<TenantId, String>, Set<String>>()
    private val entries = ArrayList<Entry>()

    override fun addIdentity(tenantId: TenantId, identityId: UUID) {
        identities += tenantId to identityId
    }

    override fun defineRole(tenantId: TenantId, roleId: String, permissions: Set<String>) {
        roles[tenantId to roleId] = permissions
    }

    override fun assign(
        tenantId: TenantId,
        identityId: UUID,
        roleId: String,
        assignmentId: String,
        validFrom: Instant,
        validTo: Instant?,
    ) {
        entries += Entry(tenantId, identityId, roleId, assignmentId, validFrom, validTo, false)
    }

    override fun assignEnded(
        tenantId: TenantId,
        identityId: UUID,
        roleId: String,
        assignmentId: String,
        validFrom: Instant,
        validTo: Instant?,
    ) {
        entries += Entry(tenantId, identityId, roleId, assignmentId, validFrom, validTo, request = false, ended = true)
    }

    override fun requestAssign(
        tenantId: TenantId,
        identityId: UUID,
        roleId: String,
        requestId: String,
        validFrom: Instant?,
        validTo: Instant?,
        approved: Boolean,
    ) {
        entries += Entry(tenantId, identityId, roleId, requestId, validFrom, validTo, true, approved)
    }

    private fun permissions(entry: Entry): Set<String> =
        if (defect == PolicyDefect.EFFECTIVE_PERMISSIONS_FROM_OTHER_TENANT) {
            roles.entries.last { it.key.second == entry.roleId }.value
        } else {
            roles.getValue(entry.tenantId to entry.roleId)
        }

    private fun visible(tenantId: TenantId, identityId: UUID, ignoreTenant: Boolean): List<Entry> {
        val foreign = (tenantId to identityId) !in identities && identities.any { it.second == identityId }
        check(!(foreign && defect == PolicyDefect.EFFECTIVE_FOREIGN_IDENTITY_REJECTED)) {
            "Identität gehört einem anderen Mandanten"
        }
        return entries.filter { it.identityId == identityId && (ignoreTenant || it.tenantId == tenantId) }
    }

    override fun effective(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): List<RoleGrant> {
        accesses.requireScope("roles.effective", tx, TransactionScope.Tenant(tenantId))
        accesses.touch()
        return visible(tenantId, identityId, defect == PolicyDefect.EFFECTIVE_IGNORES_TENANT)
            .filter { !it.request && effectiveAt(it, at) }
            .filter { !ended(it) || defect == PolicyDefect.EFFECTIVE_INCLUDES_ENDED }
            .map { RoleGrant(it.roleId, it.entryId, permissions(it)) }
    }

    private fun ended(entry: Entry): Boolean =
        entry.ended || (
            defect == PolicyDefect.ENDED_STATE_FROM_OTHER_TENANT &&
                entries.any { it.ended && it.entryId == entry.entryId && !it.request }
            )

    private fun effectiveAt(entry: Entry, at: Instant): Boolean =
        if (defect == PolicyDefect.EFFECTIVE_END_INCLUSIVE && entry.validTo == at) true else entry.validAt(at)

    override fun unended(tx: Transaction, tenantId: TenantId, identityId: UUID): List<RoleAssignmentCandidate> {
        accesses.requireScope("roles.unended", tx, TransactionScope.Tenant(tenantId))
        accesses.touch()
        val candidates = visible(tenantId, identityId, defect == PolicyDefect.UNENDED_IGNORES_TENANT)
        val listed = candidates.filterNot { it.approved && defect == PolicyDefect.UNENDED_SKIPS_APPROVED }
            .filter { !ended(it) || defect == PolicyDefect.UNENDED_INCLUDES_ENDED }
        return listed.map {
            val permissions = permissions(it)
            if (it.request) RoleAssignmentCandidate.OpenAssignRequest(
                it.entryId, it.roleId, permissions, it.validFrom, it.validTo,
            ) else RoleAssignmentCandidate.Assignment(
                it.entryId, it.roleId, permissions, requireNotNull(it.validFrom), it.validTo,
            )
        }
    }
}

/** Vorgemerkte Zugriffe und offene ASSIGN-Anfragen je Mandant im Speicher. */
internal class MemoryPlannedAccess(private val defect: PolicyDefect?, private val accesses: ModuleMemoryAccess) :
    PlannedAccess, PlannedRelationSource {
    private data class Entry(
        val tenantId: TenantId,
        val identityId: UUID,
        val relation: RelationRef,
        val requestId: String?,
        val state: State = State.SCHEDULED,
        val validTo: Instant? = null,
    )

    private enum class State { SCHEDULED, ACTIVE, ENDED }

    private val entries = ArrayList<Entry>()

    override fun reserve(tenantId: TenantId, identityId: UUID, relation: RelationRef) {
        val at = Instant.parse("2029-01-02T00:00:00Z")
        val end = if (relation.relationTypeId == "contract-other-access") at else at.plusSeconds(1)
        entries += Entry(tenantId, identityId, relation, null, validTo = end)
    }

    override fun reserveExisting(tenantId: TenantId, identityId: UUID, relation: RelationRef) {
        entries += Entry(tenantId, identityId, relation, null, State.ACTIVE)
    }

    override fun reserveEnded(tenantId: TenantId, identityId: UUID, relation: RelationRef) {
        entries += Entry(tenantId, identityId, relation, null, State.ENDED)
    }

    override fun request(tenantId: TenantId, identityId: UUID, requestId: String, relation: RelationRef) {
        entries += Entry(tenantId, identityId, relation, requestId)
    }

    private fun Entry.visibleTo(tenantId: TenantId): Boolean {
        val ignoreTenant = when (defect) {
            PolicyDefect.PLANNED_RESERVATIONS_IGNORE_TENANT -> requestId == null
            PolicyDefect.PLANNED_REQUESTS_IGNORE_TENANT -> requestId != null
            else -> false
        }
        return ignoreTenant || this.tenantId == tenantId
    }

    private fun Entry.listed(): Boolean = when (defect) {
        PolicyDefect.PLANNED_INCLUDES_EXISTING -> state != State.ENDED
        PolicyDefect.PLANNED_INCLUDES_ENDED -> state != State.ACTIVE
        PolicyDefect.PLANNED_STATE_FROM_OTHER_TENANT ->
            state == State.SCHEDULED && entries.none { it.relation == relation && it.state != State.SCHEDULED }
        else -> state == State.SCHEDULED
    }

    override fun planned(
        tx: Transaction,
        tenantId: TenantId,
        identityId: UUID,
        excludedRequestId: String?,
        at: Instant,
    ): List<RelationRef> {
        accesses.requireScope("planned.planned", tx, TransactionScope.Tenant(tenantId))
        accesses.touch()
        val foreign = entries.none { it.tenantId == tenantId && it.identityId == identityId } &&
            entries.any { it.identityId == identityId }
        check(!(foreign && defect == PolicyDefect.PLANNED_FOREIGN_IDENTITY_REJECTED)) {
            "Identität gehört einem anderen Mandanten"
        }
        val visible = entries.filter { it.identityId == identityId && it.visibleTo(tenantId) && it.listed() }
            .filter { it.validTo == null || at < it.validTo }
        return when (defect) {
            PolicyDefect.PLANNED_IGNORES_EXCLUSION -> visible.map { it.relation }.distinct()
            PolicyDefect.PLANNED_EXCLUDES_AFTER_UNION -> visible.distinctBy { it.relation }
                .filterNot { excludedRequestId != null && it.requestId == excludedRequestId }.map { it.relation }
            else -> visible.filterNot { excludedRequestId != null && it.requestId == excludedRequestId }
                .map { it.relation }.distinct()
        }
    }
}

/** Owner-Stellungen im Speicher, mit einer Zeile je Rolle und Principal. */
internal class MemoryResponsibilities(private val defect: PolicyDefect?, private val accesses: ModuleMemoryAccess) :
    Responsibilities, ResponsibilitySource {
    private data class Entry(val tenantId: TenantId, val roleId: String, val identityId: UUID, val dormant: Boolean)
    private data class Owner(val tenantId: TenantId, val roleId: String, val principal: Actor)

    private val entries = LinkedHashMap<Owner, Entry>()

    override fun addOwner(tenantId: TenantId, roleId: String, principal: Actor, identityId: UUID, dormant: Boolean) {
        entries[Owner(tenantId, roleId, principal)] = Entry(tenantId, roleId, identityId, dormant)
    }

    private fun dormantOf(contributors: List<Entry>) = contributors.all { it.dormant }

    override fun ownersOf(tx: Transaction, tenantId: TenantId, roleId: String): OwnersOfRole {
        accesses.requireScope("responsibility.ownersOf", tx, TransactionScope.Tenant(tenantId))
        accesses.touch()
        val ofRole = entries.values.filter { it.roleId == roleId }
        val foreign = ofRole.none { it.tenantId == tenantId } && ofRole.isNotEmpty()
        check(!(foreign && defect == PolicyDefect.OWNERS_FOREIGN_ROLE_REJECTED)) {
            "Rolle gehört einem anderen Mandanten"
        }
        val rows = ofRole.filter { defect == PolicyDefect.OWNERS_IGNORE_TENANT || it.tenantId == tenantId }
        val owners = rows.groupBy { it.identityId }.map { (id, contributors) ->
            val dormant = when (defect) {
                PolicyDefect.OWNERS_DORMANT_FROM_OTHER_TENANT -> dormantOf(ofRole.filter { it.identityId == id })
                PolicyDefect.OWNERS_DORMANT_FROM_ANY_PRINCIPAL -> contributors.any { it.dormant }
                else -> dormantOf(contributors)
            }
            Responsible(id, dormant)
        }
        val count = if (defect == PolicyDefect.OWNERS_COUNT_IGNORES_TENANT) {
            ofRole.map { it.identityId }.distinct().size
        } else {
            owners.size
        }
        return OwnersOfRole(count.toLong(), owners)
    }

    override fun rolesOf(tx: Transaction, tenantId: TenantId, identityId: UUID): RolesOfIdentity {
        accesses.requireScope("responsibility.rolesOf", tx, TransactionScope.Tenant(tenantId))
        accesses.touch()
        val ofIdentity = entries.values.filter { it.identityId == identityId }
        val rows = ofIdentity.filter { defect == PolicyDefect.ROLES_OF_IGNORE_TENANT || it.tenantId == tenantId }
        val roles = rows.groupBy { it.roleId }.map { (role, contributors) ->
            ResponsibleRole(role, dormantOf(contributors))
        }
        val count = if (defect == PolicyDefect.ROLES_OF_COUNT_IGNORES_TENANT) {
            ofIdentity.map { it.roleId }.distinct().size
        } else {
            roles.size
        }
        return RolesOfIdentity(count.toLong(), roles)
    }
}
