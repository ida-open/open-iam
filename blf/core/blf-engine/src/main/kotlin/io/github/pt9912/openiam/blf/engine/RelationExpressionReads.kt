package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

internal data class ReadObject(val typeId: String, val id: UUID)

/** Liest die Max-1-Schritte eines typgeprüften Pfads im Mandanten der Auswertung. */
internal class RelationExpressionReads(
    private val tx: Transaction,
    private val stands: RuleStands,
    private val objects: ObjectStoreReads,
    private val relations: RelationStore?,
) {
    private val touched = linkedSetOf<ReadObject>()
    val pathObjects: Set<ReadObject> get() = touched.toSet()

    fun follow(start: ObjectInstance, path: List<String>, budget: ExpressionBudget): ObjectInstance? {
        val store = relations ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED, "Relationsleser fehlt")
        var source = start
        for (relationId in path) {
            touched += ReadObject(source.typeId, source.id)
            val definition = stands.snapshot(source.typeId)?.relationDefinitions?.singleOrNull {
                it.relationId == relationId
            } ?: invalidPath()
            if (definition.max != 1) invalidPath()
            val matches = store.bySource(tx, start.tenantId, relationId, source.id, null, 2)
            if (matches.isEmpty()) return null
            val edge = matches.singleOrNull() ?: invalidPath()
            if (edge.tenantId != start.tenantId || edge.sourceId != source.id || edge.relationTypeId != relationId) {
                invalidPath()
            }
            val target = objects.find(tx, start.tenantId, definition.targetTypeId, edge.targetId, forUpdate = false)
                ?: invalidPath()
            if (target.tenantId != start.tenantId || target.id != edge.targetId || target.typeId != definition.targetTypeId) {
                invalidPath()
            }
            touched += ReadObject(target.typeId, target.id)
            budget.input(target)
            source = target
        }
        return source
    }

    private fun invalidPath(): Nothing = throw BlfException(ErrorCode.EVALUATION_ERROR, "Ungültiger Relationspfad")
}
