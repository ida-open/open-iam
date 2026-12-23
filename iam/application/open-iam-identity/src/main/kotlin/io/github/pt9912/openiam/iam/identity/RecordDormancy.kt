package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RegisteredRelation
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID

/** Status der über einen Principal ausgewiesenen Stellung (SPEC-340 Nr. 2 und 3 c)). */
enum class DormantPosition { ROLE_OWNER, ROLE_APPROVER, OFFER_APPROVER, REVIEWER }

/**
 * Lesesicht der ruhenden Relationen und Stellungen (SPEC-340 Nr. 3). `relation` und `relationAccess` beschreiben die
 * Relationsarten wie bei [IdentityMutationParticipant]; eine unbekannte Art ruht allein nach ihrem Eintrag.
 */
class RecordDormancy(
    private val records: RecordStore,
    keys: LookupKeyProvider,
    directory: RecordIdentityDirectory,
    relation: (String) -> RegisteredRelation?,
    relationAccess: (String, String) -> RelationPortAccess?,
) : RestrictedRelationSource {
    private val principalKeys = PrincipalKeys(keys)
    private val resting = RestingRelations(directory, relation, relationAccess)

    /**
     * Wahr mit einem Ruheeintrag oder wenn die Anlage der Relation einen schreibt. Der Aufruf liest den Lebenszyklus
     * allein ohne Eintrag und je Identität höchstens einmal.
     */
    override fun restricted(tx: Transaction, tenantId: TenantId, relations: List<RelationRef>): List<Boolean> {
        requireIdentityScope(tx, tenantId)
        val left = mutableMapOf<UUID, Boolean>()
        return relations.map { relation ->
            recorded(tx, tenantId, relation) || resting.candidates(relation).any { identityId ->
                left.getOrPut(identityId) { resting.hasLeft(tx, tenantId, identityId) }
            }
        }
    }

    private fun recorded(tx: Transaction, tenantId: TenantId, relation: RelationRef): Boolean {
        val equals = listOf(
            TypedValue.Text(relation.relationTypeId),
            RecordValue.Uuid(relation.sourceId),
            RecordValue.Uuid(relation.targetId),
        )
        return records.find(tx, tenantId, TABLE, RecordQuery(RELATION_INDEX, equals, limit = 1)).records.isNotEmpty()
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
