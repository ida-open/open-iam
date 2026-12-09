package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WritePath

/** Schützt Organisation und Verantwortlichkeit auf der direkten Objekt- und Relationsschnittstelle. */
class IdentityMutationGuard : MutationGuard {
    override fun check(tx: Transaction, context: WriteContext, change: MutationChange): MutationVerdict {
        requireIdentityScope(tx, context.tenantId)
        if (context.path == WritePath.OBJECT_COMMAND && touchesManagedData(change)) {
            return MutationVerdict.Reject(ErrorCode.MANAGED_TYPE_WRITE_REJECTED)
        }
        return MutationVerdict.Allow
    }

    private fun touchesManagedData(change: MutationChange): Boolean {
        if (change.objects.any { (it.after ?: it.before)?.typeId == "org_unit" }) return true
        if (change.addedRelations.any { it.relationTypeId in MANAGED_RELATIONS }) return true
        val removedObjects = change.objects.mapNotNull { it.before?.id?.takeIf { _ -> it.after == null } }.toSet()
        return change.removedRelations.any {
            it.relationTypeId in MANAGED_RELATIONS && it.sourceId !in removedObjects && it.targetId !in removedObjects
        }
    }

    private companion object {
        val MANAGED_RELATIONS = setOf("org_unit_parent", "identity_unit", "identity_manager", "identity_responsible")
    }
}
