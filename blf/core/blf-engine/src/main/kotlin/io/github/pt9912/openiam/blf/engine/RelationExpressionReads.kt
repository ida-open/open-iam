package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.RestrictedRelationSource
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import java.util.UUID

internal data class ReadObject(val typeId: String, val id: UUID)

/**
 * Aufgelöster Pfad für die reine Auswertung ohne Store-Zugriff. [edgeStands] sind die durchlaufenen Kantenmengen, bei
 * [failure] die bis dahin gelesenen. [failure] ist eine `BlfException` oder bei einer Relation ohne Ende ein
 * `TransactionFailed` mit `CONFLICT` und wirkt erst, wenn die Auswertung den Pfad liest (SPEC-461 Nr. 6).
 */
internal data class ResolvedRelationPath(
    val targets: List<ObjectInstance>,
    val inputBytes: Long,
    val failure: RuntimeException? = null,
    val uuidAttributes: Set<String> = emptySet(),
    val collectionEnd: SchemaSnapshot? = null,
    val edgeStands: Set<StandKey.Edges> = emptySet(),
    val countOnce: Boolean = false,
)

/**
 * Liest die Schritte eines typgeprüften Pfads im Mandanten der Auswertung; eine Beziehung aus [excluded] fehlt.
 * [objects] und [relations] liefern allein Zeilen dieses Mandanten in der Ordnung ihres Vertrags ([checked]).
 * Mit [complete] liest sie jede Kante und jedes Ziel, ohne Aufwandsgrenze und ohne Prüfung der Kantenzahl, für einen
 * Schritt, der allein die Urheber seiner Eingänge nennt (SPEC-401 Nr. 4 a) (5)).
 */
internal class RelationExpressionReads(
    private val tx: Transaction,
    private val stands: RuleStands,
    private val objects: ObjectStoreReads,
    private val relations: RelationStore?,
    private val excluded: Set<RelationRef> = emptySet(),
    private val authorizing: RuntimeInputs? = null,
    private val complete: Boolean = false,
) {
    private val touched = linkedSetOf<ReadObject>()
    private val followed = linkedSetOf<RelationRef>()
    val pathObjects: Set<ReadObject> get() = touched.toSet()
    val pathRelations: Set<RelationRef> get() = followed.toSet()

    /**
     * Begrenztes Vorablesen in Ausdrucksreihenfolge, ein Eintrag je Pfad. Der Evaluator meldet den Fehler beim Zugriff
     * auf den Pfad. Ein gescheiterter Pfad verbraucht nichts von der Grenze der übrigen. Ein `TransactionFailed` aus
     * einer Lesung des Speichers beendet das Vorablesen sofort (SPEC-461 Nr. 6).
     */
    fun resolve(start: ObjectInstance, paths: List<List<String>>): Map<List<String>, ResolvedRelationPath> {
        if (paths.isEmpty()) return emptyMap()
        val prefetch = if (complete) ExpressionBudget.unlimited() else stands.limits.budget()
        if (authorizing == null) prefetch.input(start, stands.uuidAttributes(start.typeId))
        return paths.associateWith { path ->
            val used = prefetch.used()
            resolveOne(start, path, prefetch).also { if (it.failure != null) prefetch.restore(used) }
        }
    }

    /** Zweite Lesesicht, wenn eine der bisher gelesenen Beziehungen ruht (SPEC-340 Nr. 3 d)). */
    fun withoutDormant(tenantId: TenantId, restricted: RestrictedRelationSource?): RelationExpressionReads? {
        if (restricted == null || followed.isEmpty()) return null
        val edges = followed.toList()
        val flags = restricted.restricted(tx, tenantId, edges)
        check(flags.size == edges.size)
        val dormant = edges.filterIndexedTo(mutableSetOf()) { index, _ -> flags[index] }
        if (dormant.isEmpty()) return null
        return RelationExpressionReads(tx, stands, objects, relations, excluded = dormant, authorizing = authorizing)
    }

    private fun resolveOne(
        start: ObjectInstance,
        path: List<String>,
        prefetch: ExpressionBudget,
    ): ResolvedRelationPath {
        val input = PathInput(prefetch, authorizing?.resource)
        var sources = listOf(start)
        var typeId = start.typeId
        var multiple = false
        val edgeStands = linkedSetOf<StandKey.Edges>()
        return try {
            input.step(1 + path.size)
            for ((index, relationId) in path.withIndex()) {
                val definition = stands.snapshot(typeId)?.relationDefinitions?.singleOrNull {
                    it.relationId == relationId
                } ?: invalidPath()
                multiple = multiple || definition.max != 1
                typeId = definition.targetTypeId
                val targetUuids = stands.uuidAttributes(typeId)
                val names = authorizing?.prefetched(path, index, typeId)
                sources = buildList {
                    input.forEachSource(sources, multiple) { source ->
                        touched += ReadObject(source.typeId, source.id)
                        edgeStands += StandKey.Edges(source.typeId, source.id, relationId)
                        for (edge in edges(source, definition)) {
                            if (edge.mutationRef() in excluded) continue
                            if (multiple) input.step()
                            val target = readTarget(source, definition, edge)
                            touched += ReadObject(target.typeId, target.id)
                            followed += edge.mutationRef()
                            add(input.retain(target, targetUuids, names))
                        }
                    }
                }
            }
            ResolvedRelationPath(
                sources,
                input.bytes, failure = input.exceeded,
                uuidAttributes = stands.uuidAttributes(typeId),
                collectionEnd = if (multiple) stands.snapshot(typeId) ?: invalidPath() else null,
                edgeStands = edgeStands, countOnce = authorizing != null,
            )
        } catch (failure: BlfException) {
            ResolvedRelationPath(emptyList(), input.bytes, failure, edgeStands = edgeStands)
        } catch (_: MissingTarget) {
            val conflict = TransactionFailed(TransactionFailed.Kind.CONFLICT)
            ResolvedRelationPath(emptyList(), input.bytes, conflict, edgeStands = edgeStands)
        }
    }

    /** Die Folge enthält eine Kante je Treffer; gemeinsame Endobjekte bleiben je Weg im Pfadbild. */
    private fun edges(source: ObjectInstance, definition: RelationDefinition): Sequence<RelationInstance> = sequence {
        val store = relations ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED, "Relationsleser fehlt")
        val pageSize = if (definition.max == 1) 2 else PAGE_SIZE
        var after: UUID? = null
        var count = 0
        do {
            val page = store.bySource(tx, source.tenantId, definition.relationId, source.id, after, pageSize)
            count += page.size
            if (!complete && definition.max?.let { count > it } == true) invalidPath()
            yieldAll(page)
            after = page.lastOrNull()?.relationId
        } while (page.size == pageSize)
    }

    /** Ohne Zielobjekt endet der Versuch ohne Wirkung und wird wiederholt (SPEC-441 Nr. 1 b)). */
    private fun readTarget(
        source: ObjectInstance, definition: RelationDefinition, edge: RelationInstance,
    ): ObjectInstance =
        objects.find(tx, source.tenantId, definition.targetTypeId, edge.targetId, forUpdate = false)
            ?: throw MissingTarget()

    /** Die Relation nennt ein Ziel, das der Speicher nicht liefert; `resolveOne` hält sie am Pfad fest. */
    private class MissingTarget : RuntimeException()

    private companion object {
        const val PAGE_SIZE = 128
    }

    private fun invalidPath(): Nothing = throw BlfException(ErrorCode.EVALUATION_ERROR, "Ungültiger Relationspfad")
}

/**
 * Hält je Pfad die Eingabe bis zur Budgetgrenze. Für die Rechteprüfung bleiben danach die Identitäten und
 * die Referenz auf die Vorgabe erhalten. Der Pfad trägt dann den Fehler für den Zugriff des Auswerters.
 */
private class PathInput(private val prefetch: ExpressionBudget, private val authorizing: ObjectInstance?) {
    var bytes = 0L
        private set
    var exceeded: EvaluationBudgetExceeded? = null
        private set

    /** Nach der Grenze genügt ein Weg je Quelle des aktuellen Schritts für die Eingaberechte. */
    fun forEachSource(sources: List<ObjectInstance>, multiple: Boolean, read: (ObjectInstance) -> Unit) {
        val visited = mutableSetOf<UUID>()
        for (source in sources) {
            if (exceeded != null && !visited.add(source.id)) continue
            if (multiple) step()
            read(source)
        }
    }

    fun step(depth: Int = 1) = measure { prefetch.step(depth) }

    fun retain(target: ObjectInstance, uuids: Set<String>, names: Set<String>?): ObjectInstance {
        measure {
            val size = ExpressionBudget.sizeOf(target, uuids, names)
            bytes += size
            prefetch.inputBytes(size)
        }
        return if (exceeded == null || target === authorizing) target else target.copy(properties = emptyMap())
    }

    private inline fun measure(work: () -> Unit) {
        if (exceeded != null) return
        try {
            work()
        } catch (failure: EvaluationBudgetExceeded) {
            if (authorizing == null) throw failure
            exceeded = failure
        }
    }
}
