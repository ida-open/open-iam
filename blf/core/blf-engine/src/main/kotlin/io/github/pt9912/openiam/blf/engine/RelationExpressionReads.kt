package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

internal data class ReadObject(val typeId: String, val id: UUID)

/** Aufgelöster Pfad für die reine Auswertung ohne Store-Zugriff. */
internal data class ResolvedRelationPath(
    val target: ObjectInstance?,
    val inputBytes: Long,
    val failure: BlfException? = null,
    val uuidAttributes: Set<String> = emptySet(),
)

/** Liest die Max-1-Schritte eines typgeprüften Pfads im Mandanten der Auswertung. */
internal class RelationExpressionReads(
    private val tx: Transaction,
    private val stands: RuleStands,
    private val objects: ObjectStoreReads,
    private val relations: RelationStore?,
) {
    private val touched = linkedSetOf<ReadObject>()
    val pathObjects: Set<ReadObject> get() = touched.toSet()

    /** Begrenztes Vorablesen in Ausdrucksreihenfolge. Der Evaluator meldet den Fehler beim Zugriff auf den Pfad. */
    fun resolve(start: ObjectInstance, paths: List<List<String>>): Map<List<String>, ResolvedRelationPath> {
        if (paths.isEmpty()) return emptyMap()
        val prefetch = ExpressionBudget()
        prefetch.input(start, stands.uuidAttributes(start.typeId))
        val image = linkedMapOf<List<String>, ResolvedRelationPath>()
        for (path in paths) {
            val result = resolveOne(start, path, prefetch)
            image[path] = result
            if (result.failure != null) break
        }
        return image
    }

    private fun resolveOne(
        start: ObjectInstance,
        path: List<String>,
        prefetch: ExpressionBudget,
    ): ResolvedRelationPath {
        var inputBytes = 0L
        var source = start
        return try {
            prefetch.step(1 + path.size)
            for (relationId in path) {
                touched += ReadObject(source.typeId, source.id)
                val target = next(source, relationId) ?: return ResolvedRelationPath(null, inputBytes)
                touched += ReadObject(target.typeId, target.id)
                val bytes = ExpressionBudget.sizeOf(target, stands.uuidAttributes(target.typeId))
                inputBytes += bytes
                prefetch.inputBytes(bytes)
                source = target
            }
            ResolvedRelationPath(source, inputBytes, uuidAttributes = stands.uuidAttributes(source.typeId))
        } catch (failure: BlfException) {
            ResolvedRelationPath(null, inputBytes, failure)
        }
    }

    private fun next(source: ObjectInstance, relationId: String): ObjectInstance? {
        val store = relations ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED, "Relationsleser fehlt")
        val definition = stands.snapshot(source.typeId)?.relationDefinitions?.singleOrNull {
            it.relationId == relationId
        } ?: invalidPath()
        if (definition.max != 1) invalidPath()
        val matches = store.bySource(tx, source.tenantId, relationId, source.id, null, 2)
        if (matches.isEmpty()) return null
        val edge = matches.singleOrNull() ?: invalidPath()
        if (edge.tenantId != source.tenantId || edge.sourceId != source.id || edge.relationTypeId != relationId) {
            invalidPath()
        }
        val target = objects.find(tx, source.tenantId, definition.targetTypeId, edge.targetId, forUpdate = false)
            ?: invalidPath()
        if (target.tenantId != source.tenantId || target.id != edge.targetId ||
            target.typeId != definition.targetTypeId
        ) invalidPath()
        return target
    }

    private fun invalidPath(): Nothing = throw BlfException(ErrorCode.EVALUATION_ERROR, "Ungültiger Relationspfad")
}
