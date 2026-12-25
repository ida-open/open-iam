package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.AuditEventDraft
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
        val audits = removeOrders(tx, tenantId, typeId, objectId, causes, correlationId)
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

    /**
     * Paar und Nachweis der Anlage entfallen mit dem Quellobjekt, seine Aufträge sind bereinigt; ein Paar desselben
     * Ziels mit anderem Typ bleibt. Die Paare folgen aufsteigend nach `targetId`, je Paar danach seine Aufträge
     * aufsteigend nach `desiredVersion` und sein Nachweis (SPEC-386 Nr. 6).
     */
    private fun removeOrders(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID,
        causes: CauseSet, correlationId: String): List<AuditEventDraft> {
        val subject = TypedValue.Text(objectId.toString())
        val pairs = byTarget(rows(tx, tenantId, ProvisioningRecords.PAIR_TABLE, "iam_target_pair_subject_id",
            listOf(subject)))
        val orders = byTarget(rows(tx, tenantId, ProvisioningRecords.ORDER_TABLE, "iam_provisioning_order_subject_id",
            listOf(subject)))
        val creations = byTarget(rows(tx, tenantId, ProvisioningRecords.CREATION_TABLE, null, emptyList())
            .filter { it.fields["object_id"] == subject })
        return (pairs.keys + orders.keys + creations.keys).toSortedSet().flatMap { targetId ->
            val key = listOf(TypedValue.Text(targetId), subject)
            val pair = records.get(tx, tenantId, ProvisioningRecords.PAIR_TABLE, key, LockMode.EXCLUSIVE)
            val events = eraseOrders(tx, tenantId, typeId, orders[targetId].orEmpty(), causes, correlationId)
            val kept = pair != null && pair.fields["subject_type_id"] != TypedValue.Text(typeId)
            if (!kept && targetId in creations && !records.delete(tx, tenantId, ProvisioningRecords.CREATION_TABLE, key,
                    Record(emptyMap()))) conflict()
            if (pair != null && !kept && !records.delete(tx, tenantId, ProvisioningRecords.PAIR_TABLE, key,
                    Record(mapOf("version" to pair.fields.getValue("version"))))) conflict()
            events
        }
    }

    private fun eraseOrders(tx: Transaction, tenantId: TenantId, typeId: String, candidates: List<Record>,
        causes: CauseSet, correlationId: String): List<AuditEventDraft> =
        candidates.map { ProvisioningRecords.order(tenantId, it) }.sortedBy { it.desiredVersion }
            .mapNotNull { candidate ->
                val stored = records.get(tx, tenantId, ProvisioningRecords.ORDER_TABLE,
                    ProvisioningRecords.orderKey(candidate.orderId), LockMode.EXCLUSIVE)
                    ?.let { ProvisioningRecords.order(tenantId, it) } ?: return@mapNotNull null
                check(stored.subjectId == candidate.subjectId)
                if (stored.subjectTypeId == typeId) orders.eraseSource(tx, stored, causes, correlationId) else null
            }

    private fun byTarget(rows: List<Record>): Map<String, List<Record>> =
        rows.groupBy { (it.fields.getValue("target_id") as TypedValue.Text).value }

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
