package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/** Bestimmt die Quellen typgeprüfter Pfade vom geänderten Endobjekt oder Pfadschritt aus. */
internal class ReverseRelationReads(
    private val tx: Transaction,
    private val tenantId: TenantId,
    private val end: ReadObject,
    private val stands: RuleStands,
    private val relations: RelationStore?,
) {
    private val roots = mutableMapOf<Pair<String, List<String>>, Set<UUID>>()

    fun roots(typeId: String, path: List<String>): Set<UUID> = roots.getOrPut(typeId to path) {
        var currentType = typeId
        for (relationId in path) {
            val step = stands.snapshot(currentType)?.relationDefinitions?.singleOrNull { it.relationId == relationId }
                ?: invalidPath()
            currentType = step.targetTypeId
        }
        if (currentType != end.typeId) invalidPath()

        path.asReversed().fold(setOf(end.id)) { targets, relationId ->
            buildSet { targets.forEach { addSources(relationId, it, this) } }
        }
    }

    private fun addSources(relationId: String, targetId: UUID, sources: MutableSet<UUID>) {
        val store = relations ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED, "Relationsleser fehlt")
        var cursor: UUID? = null
        do {
            val page = store.byTarget(tx, tenantId, relationId, targetId, cursor, PAGE_SIZE)
            if (page.size > PAGE_SIZE || page.any { it.relationId == cursor }) invalidPath()
            for (edge in page) {
                if (edge.tenantId != tenantId || edge.relationTypeId != relationId || edge.targetId != targetId) {
                    invalidPath()
                }
                sources += edge.sourceId
            }
            cursor = page.lastOrNull()?.relationId
        } while (page.size == PAGE_SIZE)
    }

    private fun invalidPath(): Nothing = throw BlfException(ErrorCode.EVALUATION_ERROR, "Ungültiger Relationspfad")

    companion object {
        private const val PAGE_SIZE = 100
    }
}
