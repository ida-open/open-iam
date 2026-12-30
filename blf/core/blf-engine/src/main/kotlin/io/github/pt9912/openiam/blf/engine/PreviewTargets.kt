package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.CalculatedObjectAttributeRef
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/** Bestimmt betroffene Wurzeln entlang der tatsächlich definierten Berechnungswege. */
internal class PreviewTargets(
    private val tx: Transaction,
    private val tenantId: TenantId,
    private val catalog: CatalogView,
    private val stands: RuleStands,
    private val before: RelationStore,
    private val after: RelationStore,
) {
    fun affected(
        change: PlannedChange, definitions: Map<CalculatedAttributeRef, PreviewRule>,
        changed: (PlannedObjectChange) -> Collection<String> = ::differences,
    ): Set<CalculatedObjectAttributeRef> {
        val affected = mutableSetOf<CalculatedObjectAttributeRef>()
        val inputs = ArrayDeque<CalculatedObjectAttributeRef>()
        val readers = definitions.flatMap { (output, rule) ->
            rule.dependency.readPaths.map { read ->
                CalculatedAttributeRef(read.typeId, read.attributeId) to Read(output, read.path)
            }
        }.groupBy({ it.first }, { it.second })
        for (entry in change.objects) {
            val current = entry.after ?: checkNotNull(entry.before)
            changed(entry).forEach { inputs += CalculatedObjectAttributeRef(current.typeId, current.id, it) }
            if (entry.before == null || entry.after == null) {
                definitions.keys.filter { it.typeId == current.typeId }.forEach {
                    add(it, current.id, affected, inputs)
                }
            }
        }
        relationTargets(change, definitions, affected, inputs)
        while (inputs.isNotEmpty()) {
            val ref = inputs.removeFirst()
            for ((output, path) in readers[ref.attribute()].orEmpty()) {
                for (id in roots(output.typeId, path, ReadObject(ref.typeId, ref.objectId))) {
                    add(output, id, affected, inputs)
                }
            }
        }
        return affected
    }

    private fun relationTargets(
        change: PlannedChange, definitions: Map<CalculatedAttributeRef, PreviewRule>,
        affected: MutableSet<CalculatedObjectAttributeRef>, inputs: ArrayDeque<CalculatedObjectAttributeRef>,
    ) {
        for (entry in change.relations) {
            val type = entry.relation.relationTypeId
            val decl = catalog.relation(type) ?: continue
            val end = ReadObject(decl.sourceTypeId, entry.relation.sourceId)
            for ((output, rule) in definitions) {
                for (read in rule.dependency.readPaths) {
                    read.path.forEachIndexed { index, step ->
                        if (step == type) roots(output.typeId, read.path.take(index), end).forEach {
                            add(output, it, affected, inputs)
                        }
                    }
                }
            }
        }
    }

    private fun roots(typeId: String, path: List<String>, end: ReadObject): Set<UUID> =
        ReverseRelationReads(tx, tenantId, end, stands, before).roots(typeId, path) +
            ReverseRelationReads(tx, tenantId, end, stands, after).roots(typeId, path)

    private fun add(
        output: CalculatedAttributeRef, objectId: UUID, affected: MutableSet<CalculatedObjectAttributeRef>,
        inputs: ArrayDeque<CalculatedObjectAttributeRef>,
    ) {
        val ref = CalculatedObjectAttributeRef(output.typeId, objectId, output.attributeId)
        if (affected.add(ref)) inputs += ref
    }

    private data class Read(val output: CalculatedAttributeRef, val path: List<String>)
}

private fun differences(entry: PlannedObjectChange): Collection<String> {
    val properties = entry.before?.properties.orEmpty().keys + entry.after?.properties.orEmpty().keys
    return properties.filter { entry.before?.properties?.get(it) != entry.after?.properties?.get(it) }
}
