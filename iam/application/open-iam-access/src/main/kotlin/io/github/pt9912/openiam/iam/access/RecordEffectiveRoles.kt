package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.UnapprovedAssignments
import java.time.Instant
import java.util.UUID

/** Rollenberechtigungen im Lesestand des Aufrufers aus dem Zuweisungsbestand (SPEC-388 Nr. 1 e)). */
class RecordEffectiveRoles(
    private val assignments: RecordStore,
    private val objects: ObjectStoreReads,
    private val requests: OpenAccessRequests? = null,
) : EffectiveRoleSource, UnapprovedAssignments {
    override fun exists(
        tx: Transaction, tenantId: TenantId, permissions: Set<String>, identityIds: Set<UUID>?,
    ): Boolean {
        requireAccessScope(tx, tenantId)
        if (permissions.isEmpty() || identityIds?.isEmpty() == true) return false
        return assignments.accessRows(tx, tenantId, AssignmentGate.TABLE).any { row ->
            row.accessText("state") != AssignmentState.ENDED.name &&
                row.accessText("origin_kind") in UNAPPROVED &&
                (identityIds == null || UUID.fromString(row.accessText("identity_id")) in identityIds) &&
                this.permissions(tx, tenantId, row.accessText("role_id")).any(permissions::contains)
        }
    }

    override fun effective(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): List<RoleGrant> {
        requireAccessScope(tx, tenantId)
        if (!objects.hasIdentity(tx, tenantId, identityId)) return emptyList()
        return entries(tx, tenantId, identityId)
            .filter { it.validFrom <= at && (it.validTo == null || at < it.validTo) }
            .map { entry ->
                RoleGrant(entry.roleId, entry.id, permissions(tx, tenantId, entry.roleId))
            }.toList()
    }

    override fun unended(tx: Transaction, tenantId: TenantId, identityId: UUID): List<RoleAssignmentCandidate> {
        requireAccessScope(tx, tenantId)
        if (!objects.hasIdentity(tx, tenantId, identityId)) return emptyList()
        val open = requests?.roleAssignments(tx, tenantId, identityId).orEmpty().map { request ->
            RoleAssignmentCandidate.OpenAssignRequest(
                request.requestId, request.roleId, permissions(tx, tenantId, request.roleId),
                request.validFrom, request.validTo,
            )
        }
        val stored = entries(tx, tenantId, identityId).map { entry ->
            entry.withPermissions(permissions(tx, tenantId, entry.roleId))
        }.toList()
        return stored + open
    }

    private fun entries(tx: Transaction, tenantId: TenantId, identityId: UUID) =
        assignments.accessRows(tx, tenantId, AssignmentGate.TABLE, IDENTITY_INDEX, identityId)
            .filter { AssignmentState.valueOf(it.accessText("state")) != AssignmentState.ENDED }
            .map(::StoredAssignment)

    private fun permissions(tx: Transaction, tenantId: TenantId, roleId: String): Set<String> {
        val role = objects.role(tx, tenantId, roleId) ?: throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        return (role.properties.getValue("permissions") as ObjectValue.TextList).values.toSet()
    }

    private class StoredAssignment(row: Record) {
        val id = row.accessText("assignment_id")
        val roleId = row.accessText("role_id")
        val validFrom: Instant = Instant.parse(row.accessText("valid_from"))
        val validTo: Instant? = (row.fields["valid_to"] as RecordValue.DateTime?)?.value

        fun withPermissions(permissions: Set<String>) =
            RoleAssignmentCandidate.Assignment(id, roleId, permissions, validFrom, validTo)
    }

    private companion object {
        const val IDENTITY_INDEX = "iam_role_assignment_identity_id"
        val UNAPPROVED = setOf("DIRECT", "RULE")
    }
}
