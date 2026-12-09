package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

internal class InMemoryRelations(private val state: InMemoryState) : RelationStore {
    override fun find(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID) =
        state.relations[tenantId to relationId]?.takeIf { it.relationTypeId == relationTypeId }

    override fun between(tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, targetId: UUID) =
        state.relations.values.firstOrNull {
            it.tenantId == tenantId && it.relationTypeId == relationTypeId && it.sourceId == sourceId &&
                it.targetId == targetId
        }

    override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance) {
        check(relation.tenantId == tenantId)
        state.relations[tenantId to relation.relationId] = relation
        state.writes += "relation"
    }

    override fun delete(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID, expectedVersion: Long,
    ): Boolean {
        if (find(tx, tenantId, relationTypeId, relationId)?.version != expectedVersion) return false
        state.relations.remove(tenantId to relationId)
        state.writes += "relation"
        return true
    }

    override fun bySource(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
    ) = page(tenantId, relationTypeId, after, limit) { it.sourceId == sourceId }

    override fun byTarget(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
    ) = page(tenantId, relationTypeId, after, limit) { it.targetId == targetId }

    private fun page(
        tenantId: TenantId, relationTypeId: String, after: UUID?, limit: Int, accepts: (RelationInstance) -> Boolean,
    ): List<RelationInstance> = state.relations.values.asSequence()
        .filter { it.tenantId == tenantId && it.relationTypeId == relationTypeId && accepts(it) }
        .filter { after == null || it.relationId.toString() > after.toString() }
        .sortedBy { it.relationId.toString() }.take(limit).toList()

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        error("Die Objektbefehle löschen einzelne Relationen")
}
