package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.OwnersOfRole
import io.github.pt9912.openiam.blf.api.ResponsibilitySource
import io.github.pt9912.openiam.blf.api.Responsible
import io.github.pt9912.openiam.blf.api.ResponsibleRole
import io.github.pt9912.openiam.blf.api.RolesOfIdentity
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.iam.domain.RoleOwnerPrincipal
import java.util.UUID

/** Zuordnung eines Owner-Principals und Ruhen seiner Stellung im selben Lesestand. */
fun interface RoleOwnerSource {
    fun owner(tx: Transaction, tenantId: TenantId, roleId: String, principal: Actor): Responsible?
}

/** Rollen und verantwortliche Identitäten einschließlich ruhender Stellungen (SPEC-388 Nr. 1 e)). */
class RoleResponsibilities(
    private val objects: ObjectStoreReads,
    private val principals: RoleOwnerSource,
) : ResponsibilitySource {
    override fun ownersOf(tx: Transaction, tenantId: TenantId, roleId: String): OwnersOfRole {
        requireAccessScope(tx, tenantId)
        val role = objects.role(tx, tenantId, roleId) ?: return OwnersOfRole(0, emptyList())
        val owners = owners(tx, tenantId, role)
        return OwnersOfRole(owners.size.toLong(), owners)
    }

    override fun rolesOf(tx: Transaction, tenantId: TenantId, identityId: UUID): RolesOfIdentity {
        requireAccessScope(tx, tenantId)
        if (!objects.hasIdentity(tx, tenantId, identityId)) return RolesOfIdentity(0, emptyList())
        val roles = roles(tx, tenantId).mapNotNull { role ->
            owners(tx, tenantId, role).firstOrNull { it.identityId == identityId }
                ?.let { ResponsibleRole(role.id.toString(), it.dormant) }
        }.toList()
        return RolesOfIdentity(roles.size.toLong(), roles)
    }

    private fun roles(tx: Transaction, tenantId: TenantId): Sequence<ObjectInstance> = sequence {
        var after: UUID? = null
        do {
            val page = objects.page(tx, tenantId, AssignmentGate.ROLE, after, ACCESS_PAGE_SIZE)
            for (entry in page) {
                val role = objects.find(tx, tenantId, AssignmentGate.ROLE, entry.id, forUpdate = false)
                    ?: throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
                yield(role)
            }
            after = page.lastOrNull()?.id
        } while (page.size == ACCESS_PAGE_SIZE)
    }

    private fun owners(tx: Transaction, tenantId: TenantId, role: ObjectInstance): List<Responsible> {
        val values = (role.properties["owners"] as? ObjectValue.TextList)?.values?.takeIf { it.isNotEmpty() }
            ?: throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        return values.mapNotNull { value ->
            val owner = RoleOwnerPrincipal.read(value) ?: throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            principals.owner(tx, tenantId, role.id.toString(), owner)
        }
            .groupBy { it.identityId }
            .map { (identityId, entries) -> Responsible(identityId, entries.all(Responsible::dormant)) }
    }
}
