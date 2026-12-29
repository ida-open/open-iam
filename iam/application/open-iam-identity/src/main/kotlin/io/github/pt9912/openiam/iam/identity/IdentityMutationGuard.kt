package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.iam.identity.sourcelink.RecordSourceAttributes
import java.util.UUID

/** Schützt Organisation und Verantwortlichkeit auf der direkten Objekt- und Relationsschnittstelle. */
class IdentityMutationGuard(records: RecordStore, private val sourceType: (String) -> String) : MutationGuard {
    private val sources = RecordSourceAttributes(records)

    /** Liest den Quellschutz im Stand der Mutation und unter ihrer bereits gehaltenen Quellsperre. */
    fun isSourceManaged(tx: Transaction, attribute: AttributeContext, objectId: UUID): Boolean {
        requireIdentityScope(tx, attribute.tenantId)
        return attribute.typeId == "identity" && attribute.attributeId in sources.led(tx, attribute.tenantId, objectId)
    }

    override fun stands(tenantId: TenantId, change: MutationChange): List<StandKey> =
        buildList {
            addAll(attributeLinks(change))
            for (relation in change.requestedAdditions + change.requestedRemovals) {
                if (sourceType(relation.relationTypeId) == "identity") add(StandKey.Link(relation.sourceId))
            }
        }.distinct()

    private fun attributeLinks(change: MutationChange) = change.objects.mapNotNull { item ->
        val identity = item.before ?: return@mapNotNull null
        val key = MutationObjectReference(identity.typeId, identity.id)
        if (identity.typeId == "identity" && !change.requestedAttributes[key].isNullOrEmpty()) {
            StandKey.Link(identity.id)
        } else null
    }

    override fun check(tx: Transaction, context: WriteContext, change: MutationChange): MutationVerdict {
        requireIdentityScope(tx, context.tenantId)
        if (context.path == WritePath.OBJECT_COMMAND && touchesManagedData(change)) {
            return MutationVerdict.Reject(ErrorCode.MANAGED_TYPE_WRITE_REJECTED)
        }
        for ((before, after) in change.objects) {
            if (before == null || after == null || before.typeId != "identity") continue
            val led = sources.led(tx, context.tenantId, before.id)
            val compared = change.comparedPseudonymAttributes[MutationObjectReference(before.typeId, before.id)].orEmpty()
            for (id in led) {
                val former = before.properties[id]
                val proposed = after.properties[id]
                if (former == proposed) continue
                if (former is PseudonymizedValue && proposed != null && id !in compared) {
                    return MutationVerdict.Reject(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
                }
                return MutationVerdict.Reject(ErrorCode.ATTRIBUTE_SOURCE_MANAGED)
            }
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
