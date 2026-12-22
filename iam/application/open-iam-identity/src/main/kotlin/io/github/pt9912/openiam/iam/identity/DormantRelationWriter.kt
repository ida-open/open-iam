package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.time.Instant
import java.util.UUID

/** Der fachliche Ruheeintrag einer Relation (SPEC-340 Nr. 1/2). */
data class DormantRelationEntry(
    val identityId: UUID,
    val relation: RelationRef,
    val partyPersonIds: List<String>,
    val since: Instant,
)

enum class DormantRelationChange { CREATE, RENEW, REMOVE }

/** Schreiber der Ruheeinträge der Art RELATION samt Urhebern ihrer Kantenmenge (SPEC-340 Nr. 1). */
class DormantRelationWriter(
    private val records: RecordStore,
    private val standCauses: StandCauseStore,
    private val catalog: CatalogView,
) {
    /** Bestimmt unter der Sperre, ob ein Ruheeintrag angelegt oder erneuert wird. */
    internal fun record(tx: Transaction, tenantId: TenantId, entry: DormantRelationEntry, causes: CauseSet) {
        requireIdentityScope(tx, tenantId)
        val current = find(tx, tenantId, entry)
        val change = if (current == null) DormantRelationChange.CREATE else DormantRelationChange.RENEW
        write(tx, tenantId, entry, change, causes)
    }

    /** Führt die angegebene Änderung unter der Sperre aus und vereinigt im selben Commit deren Urheber. */
    fun write(
        tx: Transaction, tenantId: TenantId, entry: DormantRelationEntry, change: DormantRelationChange, causes: CauseSet,
    ) {
        requireIdentityScope(tx, tenantId)
        val stand = stand(entry)
        writeLocked(tx, tenantId, entry, change, causes, stand, find(tx, tenantId, entry))
    }

    /** Beim Archivabschluss endet der tatsächliche Ruheeintrag gemeinsam mit der zugehörigen Relation. */
    internal fun removeArchivedObject(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID,
        causes: CauseSet) {
        requireIdentityScope(tx, tenantId)
        val rows = records.pages(tx, tenantId, RecordDormancy.TABLE, null, emptyList()).toList()
        for (row in rows.filter { it.text("kind") == "RELATION" }) {
            val relation = RelationRef(row.text("relation_type_id"), row.uuid("source_id"), row.uuid("target_id"))
            if (relation.sourceId != objectId && relation.targetId != objectId) continue
            val declaration = checkNotNull(catalog.relation(relation.relationTypeId))
            val matches = declaration.sourceTypeId == typeId && relation.sourceId == objectId ||
                declaration.definition.targetTypeId == typeId && relation.targetId == objectId
            if (matches) {
                val entry = DormantRelationEntry(row.uuid("identity_id"), relation, emptyList(),
                    (row.fields.getValue("since") as RecordValue.DateTime).value)
                write(tx, tenantId, entry, DormantRelationChange.REMOVE, causes)
            }
        }
    }

    private fun stand(entry: DormantRelationEntry): StandKey.Edges {
        val relation = entry.relation
        val source = checkNotNull(catalog.relation(relation.relationTypeId)).sourceTypeId
        return StandKey.Edges(source, relation.sourceId, relation.relationTypeId)
    }

    private fun linkKey(relation: RelationRef) = TypedValue.Text(CanonicalJson.write(
        listOf("RELATION", relation.relationTypeId, relation.sourceId.toString(), relation.targetId.toString()),
    ))

    private fun find(tx: Transaction, tenantId: TenantId, entry: DormantRelationEntry): Record? = records.find(
        tx, tenantId, RecordDormancy.TABLE, RecordQuery(
            "iam_dormant_link_identity", listOf(RecordValue.Uuid(entry.identityId), linkKey(entry.relation)),
            limit = 1, lock = LockMode.EXCLUSIVE,
        ),
    ).records.singleOrNull()

    private fun writeLocked(
        tx: Transaction, tenantId: TenantId, entry: DormantRelationEntry, change: DormantRelationChange,
        causes: CauseSet, stand: StandKey.Edges, current: Record?,
    ) {
        when (change) {
            DormantRelationChange.CREATE -> {
                check(current == null) { "Ruheeintrag besteht bereits" }
                create(tx, tenantId, entry)
            }
            DormantRelationChange.RENEW -> changeExisting(tx, tenantId, checkNotNull(current), entry, remove = false)
            DormantRelationChange.REMOVE -> changeExisting(tx, tenantId, checkNotNull(current), entry, remove = true)
        }
        standCauses.unite(tx, tenantId, stand, causes)
    }

    private fun people(entry: DormantRelationEntry) =
        RecordValue.Json(CanonicalJson.write(entry.partyPersonIds.distinct().sorted()))

    private fun create(tx: Transaction, tenantId: TenantId, entry: DormantRelationEntry) {
        val relation = entry.relation
        records.insert(tx, tenantId, RecordDormancy.TABLE, Record(mapOf(
            "entry_id" to RecordValue.Uuid(UUID.randomUUID()), "identity_id" to RecordValue.Uuid(entry.identityId),
            "kind" to TypedValue.Text("RELATION"), "link_key" to linkKey(relation), "party_person_ids" to people(entry),
            "relation_type_id" to TypedValue.Text(relation.relationTypeId),
            "source_id" to RecordValue.Uuid(relation.sourceId), "target_id" to RecordValue.Uuid(relation.targetId),
            "since" to RecordValue.DateTime(entry.since), "version" to TypedValue.Integer(1),
        )))
    }

    private fun changeExisting(
        tx: Transaction, tenantId: TenantId, current: Record, entry: DormantRelationEntry, remove: Boolean,
    ) {
        val key = listOf(RecordValue.Uuid(current.uuid("entry_id")))
        val version = current.fields.getValue("version") as TypedValue.Integer
        val expected = Record(mapOf("version" to version))
        val changed = if (remove) records.delete(tx, tenantId, RecordDormancy.TABLE, key, expected)
            else records.update(tx, tenantId, RecordDormancy.TABLE, key, expected, Record(mapOf(
                "version" to TypedValue.Integer(Math.addExact(version.value, 1L)), "party_person_ids" to people(entry),
                "since" to RecordValue.DateTime(entry.since),
            )))
        if (!changed) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
    }
}
