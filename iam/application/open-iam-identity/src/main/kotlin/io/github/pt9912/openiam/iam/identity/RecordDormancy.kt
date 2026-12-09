package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.time.Instant
import java.util.UUID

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

    /** Schreibt den fachlichen Relationsschlüssel und die Personen aus dem festgeschriebenen Relationsstand. */
    internal fun recordRelation(
        tx: Transaction, tenantId: TenantId, identityId: UUID, relation: RelationRef,
        partyPersonIds: List<String>, at: Instant,
    ) {
        requireIdentityScope(tx, tenantId)
        val linkKey = TypedValue.Text(CanonicalJson.write(
            listOf("RELATION", relation.relationTypeId, relation.sourceId.toString(), relation.targetId.toString()),
        ))
        val existing = records.find(tx, tenantId, TABLE, RecordQuery(
            "iam_dormant_link_identity", listOf(RecordValue.Uuid(identityId), linkKey),
            limit = 1, lock = LockMode.EXCLUSIVE,
        )).records.singleOrNull()
        val people = RecordValue.Json(CanonicalJson.write(partyPersonIds.distinct().sorted()))
        if (existing == null) {
            records.insert(tx, tenantId, TABLE, Record(mapOf(
                "entry_id" to RecordValue.Uuid(UUID.randomUUID()), "identity_id" to RecordValue.Uuid(identityId),
                "kind" to TypedValue.Text("RELATION"), "link_key" to linkKey, "party_person_ids" to people,
                "relation_type_id" to TypedValue.Text(relation.relationTypeId),
                "source_id" to RecordValue.Uuid(relation.sourceId), "target_id" to RecordValue.Uuid(relation.targetId),
                "since" to RecordValue.DateTime(at), "version" to TypedValue.Integer(1),
            )))
            return
        }
        val version = existing.fields.getValue("version") as TypedValue.Integer
        if (!records.update(tx, tenantId, TABLE, listOf(RecordValue.Uuid(existing.uuid("entry_id"))),
                Record(mapOf("version" to version)), Record(mapOf(
                    "version" to TypedValue.Integer(Math.addExact(version.value, 1L)), "party_person_ids" to people,
                    "since" to RecordValue.DateTime(at),
                )))) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
    }

    companion object {
        const val TABLE = "iam_dormant_link"
        private const val RELATION_INDEX = "iam_dormant_link_relation"
        private const val POSITION_INDEX = "iam_dormant_link_position"
    }
}
