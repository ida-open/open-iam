package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RemovalEffect
import io.github.pt9912.openiam.blf.api.RemovedRelation
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import java.util.UUID

/** Der Provisionierungsteilnehmer verarbeitet die gespeicherte Fachwirkung des Archivstarts und den Nachzustand. */
class ProvisioningMutationParticipant(
    private val records: RecordStore,
    private val relations: RelationStore,
    private val catalog: CatalogView,
    private val desired: DesiredStateParticipant,
    clock: Clock,
    audit: AuditWriter,
    ids: () -> UUID = UUID::randomUUID,
) : MutationParticipant {
    private val orders = OrderWriter(records, audit, clock, ids)

    override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = Unit

    override fun replayDeletion(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID,
        causes: CauseSet, correlationId: String,
    ): RemovalEffect {
        requireScope(tx, tenantId)
        val candidates = rows(tx, tenantId, ProvisioningRecords.ORDER_TABLE, "iam_provisioning_order_subject_id",
            listOf(TypedValue.Text(objectId.toString())))
        val audits = candidates.mapNotNull { candidate ->
            val key = listOf(candidate.fields.getValue("order_id")!!)
            val stored = records.get(tx, tenantId, ProvisioningRecords.ORDER_TABLE, key, LockMode.EXCLUSIVE)
                ?.let { ProvisioningRecords.order(tenantId, it) } ?: return@mapNotNull null
            check(stored.subjectId == objectId)
            if (stored.subjectTypeId == typeId) orders.eraseSource(tx, stored, causes, correlationId) else null
        }
        removePairs(tx, tenantId, typeId, objectId)
        if (typeId != IDENTITY) return RemovalEffect(auditEvents = audits)
        val accounts =
            if (catalog.snapshot(ACCOUNT) != null) references(tx, tenantId, ACCOUNT_OF, objectId, source = false)
            else emptyList()
        return RemovalEffect(objects = accounts.map { MutationObjectReference(ACCOUNT, it.sourceId) },
            relations = accounts.map { RemovedRelation(it, false) }, auditEvents = audits)
    }

    /** Teilnehmer lesen die zugehörigen fortbestehenden Identitäten aus dem tatsächlich geänderten Bestand. */
    override fun applied(tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet,
        correlationId: String) {
        requireScope(tx, tenantId)
        val ids = linkedSetOf<UUID>()
        for (item in change.objects) {
            val current = item.after ?: continue
            when (current.typeId) {
                IDENTITY -> ids += current.id
                ROLE -> ids += references(tx, tenantId, ROLE_ASSIGNMENT, current.id, source = true).map { it.targetId }
            }
        }
        for (relation in change.addedRelations + change.removedRelations) {
            val declaration = catalog.relation(relation.relationTypeId) ?: continue
            if (declaration.sourceTypeId == IDENTITY) ids += relation.sourceId
            if (declaration.definition.targetTypeId == IDENTITY) ids += relation.targetId
        }
        val removed =
            change.objects.mapNotNull { it.before?.takeIf { old -> old.typeId == IDENTITY && it.after == null }?.id }
        val survivors = ids - removed.toSet()
        if (survivors.isNotEmpty()) desired.changed(tx, tenantId, survivors.sorted(), causes, correlationId)
    }

    /** Paar und Nachweis der Anlage entfallen mit dem Quellobjekt; ein Paar desselben Ziels mit anderem Typ bleibt. */
    private fun removePairs(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) {
        val subject = TypedValue.Text(objectId.toString())
        val (pairs, others) =
            rows(tx, tenantId, ProvisioningRecords.PAIR_TABLE, "iam_target_pair_subject_id", listOf(subject))
                .partition { it.fields["subject_type_id"] == TypedValue.Text(typeId) }
        for (pair in pairs) {
            val key = listOf(pair.fields.getValue("target_id")!!, subject)
            if (!records.delete(tx, tenantId, ProvisioningRecords.PAIR_TABLE, key,
                    Record(mapOf("version" to pair.fields.getValue("version"))))) conflict()
        }
        val creations = rows(tx, tenantId, ProvisioningRecords.CREATION_TABLE, null, emptyList())
        val kept = others.map { it.fields["target_id"] }
        for (creation in creations.filter { it.fields["object_id"] == subject && it.fields["target_id"] !in kept }) {
            val key = listOf(creation.fields.getValue("target_id")!!, subject)
            if (!records.delete(tx, tenantId, ProvisioningRecords.CREATION_TABLE, key, Record(emptyMap()))) conflict()
        }
    }

    private fun rows(tx: Transaction, tenantId: TenantId, table: String, index: String?,
        keys: List<TypedValue>): List<Record> {
        val result = mutableListOf<Record>()
        var cursor: RecordCursor? = null
        do {
            val page = records.find(tx, tenantId, table, RecordQuery(index, keys, after = cursor, limit = PAGE_SIZE))
            result += page.records
            cursor = page.next
        } while (cursor != null)
        return result
    }

    private fun references(tx: Transaction, tenantId: TenantId, relationType: String, id: UUID,
        source: Boolean): List<RelationRef> {
        val result = mutableListOf<RelationRef>()
        var after: UUID? = null
        do {
            val page = if (source) relations.bySource(tx, tenantId, relationType, id, after, PAGE_SIZE)
                else relations.byTarget(tx, tenantId, relationType, id, after, PAGE_SIZE)
            for (relation in page) {
                if (relation.tenantId != tenantId) throw ScopeViolation()
                result += RelationRef(relation.relationTypeId, relation.sourceId, relation.targetId)
            }
            after = page.lastOrNull()?.relationId
        } while (page.size == PAGE_SIZE)
        return result
    }

    private fun requireScope(tx: Transaction, tenantId: TenantId) {
        if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
    }

    private fun conflict(): Nothing = throw TransactionFailed(TransactionFailed.Kind.CONFLICT)

    private companion object {
        const val IDENTITY = "identity"
        const val ROLE = "role"
        const val ACCOUNT = "account"
        const val ACCOUNT_OF = "account_of"
        const val ROLE_ASSIGNMENT = "role_assignment"
        const val PAGE_SIZE = 200
    }
}
