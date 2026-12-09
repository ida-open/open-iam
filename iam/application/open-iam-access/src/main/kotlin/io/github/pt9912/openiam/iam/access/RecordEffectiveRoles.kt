package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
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
import java.time.Instant
import java.util.UUID

/** Rollenberechtigungen im Lesestand des Aufrufers aus dem Zuweisungsbestand (SPEC-388 Nr. 1 e)). */
class RecordEffectiveRoles(
    private val assignments: RecordStore,
    private val objects: ObjectStoreReads,
    private val requests: OpenAccessRequests? = null,
) : EffectiveRoleSource {
    override fun effective(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): List<RoleGrant> {
        requireAccessScope(tx, tenantId)
        if (!objects.hasIdentity(tx, tenantId, identityId)) return emptyList()
        return entries(tx, tenantId, identityId)
            .filter { it.validFrom <= at && (it.validTo == null || at < it.validTo) }
            .mapNotNull { entry ->
                permissions(tx, tenantId, entry.roleId)?.let { RoleGrant(entry.roleId, entry.id, it) }
            }.toList()
    }

    override fun unended(tx: Transaction, tenantId: TenantId, identityId: UUID): List<RoleAssignmentCandidate> {
        requireAccessScope(tx, tenantId)
        if (!objects.hasIdentity(tx, tenantId, identityId)) return emptyList()
        val open = requests?.roleAssignments(tx, tenantId, identityId).orEmpty().mapNotNull { request ->
            permissions(tx, tenantId, request.roleId)?.let {
                RoleAssignmentCandidate.OpenAssignRequest(
                    request.requestId, request.roleId, it, request.validFrom, request.validTo,
                )
            }
        }
        val stored = entries(tx, tenantId, identityId).mapNotNull { entry ->
            permissions(tx, tenantId, entry.roleId)?.let { entry.withPermissions(it) }
        }.toList()
        return stored + open
    }

    private fun entries(tx: Transaction, tenantId: TenantId, identityId: UUID) =
        assignments.accessRows(tx, tenantId, AssignmentGate.TABLE, IDENTITY_INDEX, identityId)
            .filter { AssignmentState.valueOf(it.accessText("state")) != AssignmentState.ENDED }
            .map(::StoredAssignment)

    private fun permissions(tx: Transaction, tenantId: TenantId, roleId: String): Set<String>? {
        val role = objects.role(tx, tenantId, roleId) ?: return null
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
    }
}
