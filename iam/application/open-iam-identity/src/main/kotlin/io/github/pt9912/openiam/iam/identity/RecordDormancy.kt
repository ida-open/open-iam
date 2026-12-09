package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue

/** Status der über einen Principal ausgewiesenen Stellung (SPEC-340 Nr. 2 und 3 c)). */
enum class DormantPosition { ROLE_OWNER, ROLE_APPROVER, OFFER_APPROVER, REVIEWER }

/** Lesesicht der ruhenden Relationen und Stellungen (SPEC-340 Nr. 3). */
class RecordDormancy(private val records: RecordStore, keys: LookupKeyProvider) : RestrictedRelationSource {
    private val principalKeys = PrincipalKeys(keys)

    override fun restricted(tx: Transaction, tenantId: TenantId, relations: List<RelationRef>): List<Boolean> {
        requireIdentityScope(tx, tenantId)
        return relations.map { relation ->
            val equals = listOf(
                TypedValue.Text(relation.relationTypeId),
                RecordValue.Uuid(relation.sourceId),
                RecordValue.Uuid(relation.targetId),
            )
            records.find(tx, tenantId, TABLE, RecordQuery(RELATION_INDEX, equals, limit = 1)).records.isNotEmpty()
        }
    }

    fun isDormant(
        tx: Transaction, tenantId: TenantId, position: DormantPosition, ref: String, principal: Actor,
    ): Boolean {
        requireIdentityScope(tx, tenantId)
        val entries = records.pages(
            tx, tenantId, TABLE, POSITION_INDEX, listOf(TypedValue.Text(position.name), TypedValue.Text(ref)),
        ).groupBy { it.text("key_id") }
        if (entries.isEmpty()) return false
        if (!principalKeys.readable(tenantId).containsAll(entries.keys)) {
            throw BlfException(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE)
        }
        return entries.any { (keyId, rows) ->
            val key = principalKeys.key(tenantId, principal, keyId)
            rows.any { it.text("principal_key") == key }
        }
    }

    companion object {
        const val TABLE = "iam_dormant_link"
        private const val RELATION_INDEX = "iam_dormant_link_relation"
        private const val POSITION_INDEX = "iam_dormant_link_position"
    }
}
