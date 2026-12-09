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
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.isWellFormedUtf16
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
        val values = (role.properties["owners"] as? ObjectValue.TextList)?.values
            ?: throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        return values.mapNotNull { principals.owner(tx, tenantId, role.id.toString(), principal(it)) }
            .groupBy { it.identityId }
            .map { (identityId, entries) -> Responsible(identityId, entries.all(Responsible::dormant)) }
    }

    private fun principal(text: String): Actor {
        val pair = try {
            JsonReader.read(text) as? List<*>
        } catch (_: IllegalArgumentException) {
            null
        }
        val issuer = pair?.getOrNull(0) as? String
        val id = pair?.getOrNull(1) as? String
        if (pair?.size != 2 || issuer == null || id == null ||
            !issuer.isWellFormedUtf16() || !id.isWellFormedUtf16() || CanonicalJson.write(pair) != text
        ) {
            throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        }
        return Actor(issuer, id)
    }
}
