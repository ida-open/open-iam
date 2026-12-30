package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeRead
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.ObjectInstance

/**
 * Die Eingabe einer Regel zählt je Weg nur die dort gelesenen Namen. Schritte ohne Wertlesung gehören
 * weiterhin zum Pfad. Beim Vorablesen stehen die Ergebnisse von Berechnungen erst nach der Rechteprüfung fest.
 */
internal class RuntimeInputs(
    val resource: ObjectInstance, reads: Collection<AttributeRead>,
    private val definitions: Map<CalculatedAttributeRef, PreviewRule>,
) {
    private val names = reads.groupBy({ it.path }, { it.attributeId }).mapValues { it.value.toSet() }

    fun budget(limits: EngineLimits, source: ObjectInstance, uuids: Set<String>) = limits.budget().also {
        it.subject(source, uuids, names[emptyList()].orEmpty())
    }

    /** Die übrigen Werte des Ziels sind für diese Rechnung keine Eingabe. */
    fun prefetched(path: List<String>, index: Int, typeId: String): Set<String> {
        if (index != path.lastIndex) return emptySet()
        return names.getValue(path).filterTo(mutableSetOf()) { CalculatedAttributeRef(typeId, it) !in definitions }
    }

    fun calculated(
        path: List<String>, resolved: ResolvedRelationPath, targets: List<ObjectInstance>,
    ): ResolvedRelationPath {
        val fields = names.getValue(path)
        val bytes = targets.sumOf { ExpressionBudget.sizeOf(it, resolved.uuidAttributes, fields) }
        return resolved.copy(targets = targets, inputBytes = bytes)
    }
}
