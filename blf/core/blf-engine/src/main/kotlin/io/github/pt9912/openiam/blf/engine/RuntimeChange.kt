package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.PlannedChange
import io.github.pt9912.openiam.blf.api.PlannedObjectChange
import io.github.pt9912.openiam.blf.api.PlannedRelationChange
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationState
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SchemaViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.api.ValidationRequest
import java.util.UUID

/** Der vorgesehene Stand mit seinen Befunden, ohne Sperren oder Schreibaufrufe. */
internal class RuntimeChange(
    private val tx: Transaction,
    private val objects: ObjectStoreReads,
    val relations: RelationStore,
    private val access: RuntimeAccess,
    val before: ObjectInstance?,
    private val schema: SchemaSnapshot,
    val request: ValidationRequest,
) {
    private val declared = schema.relationDefinitions.associateBy { it.relationId }
    private val definitions = schema.propertyDefinitions.associateBy { it.attributeId }
    val findings = mutableListOf<SchemaViolation>()
    val invalid = mutableSetOf<String>()
    private val values = before?.properties.orEmpty().toMutableMap()
    private val source = before ?: ObjectInstance(
        request.tenantId, UUID.randomUUID(), schema.typeId, schema.version, 1, emptyMap(),
    )
    val resource: ObjectInstance
    val planned: PlannedRelations
    val reads: ObjectStoreReads
    val change: PlannedChange

    init {
        for ((key, value) in request.properties) {
            val property = definitions[key]
            when {
                property == null -> findings += SchemaViolation("properties.$key", "UNKNOWN_ATTRIBUTE")
                property.calculated -> findings += SchemaViolation("properties.$key", "SCHEMA_VALIDATION_FAILED")
                value == null -> values.remove(key)
                value is PseudonymizedValue || value === UndeterminedValue || !property.matchesType(value) -> {
                    findings += SchemaViolation("properties.$key", "TYPE_MISMATCH")
                    invalid += key
                    values.remove(key)
                }
                else -> values[key] = checkNotNull(normalizeObjectValue(value))
            }
        }
        findings += objectValueFindings(schema, values).filterNot { it.path.removePrefix("properties.") in invalid }
        resource = source.copy(properties = values)
        reads = PlannedObject(objects, resource)
        val plan = plan()
        planned = PlannedRelations(relations, resource, plan)
        change = PlannedChange(listOf(PlannedObjectChange(before, resource, emptyMap())),
            plan.removed.map { PlannedRelationChange(it.mutationRef(), RelationState(false), null) } +
                planned.added.map { PlannedRelationChange(it.mutationRef(), null, RelationState(false)) })
    }

    fun supplied(name: String) = name in request.properties && definitions[name]?.calculated == false

    /** Nur ein Vergleich mit dem Bestand verlangt das Leserecht am Altwert, auch wenn dieser fehlt. */
    fun changed(name: String): Boolean {
        if (!supplied(name)) return false
        if (before == null || definitions.getValue(name).pseudonymization != Pseudonymization.NONE) return true
        access.attribute(before, name)
        return before.properties[name] != resource.properties[name]
    }

    fun protected(name: String) = request.properties[name] != null &&
        definitions[name]?.pseudonymization != Pseudonymization.NONE

    private fun plan(): RelationPlan {
        val hidden = mutableSetOf<RelationAddition>()
        val added = request.addRelations.withIndex().distinctBy { it.value }.mapNotNull { (index, addition) ->
            val target = declared[addition.relationTypeId]?.targetTypeId
            val exists = target != null &&
                objects.find(tx, request.tenantId, target, addition.targetId, forUpdate = false) != null
            val valid = exists && access.readable(checkNotNull(target), addition.targetId)
            if (exists && !valid) hidden += addition
            if (!valid) relationError("addRelations[$index]")
            addition.takeIf { exists }
        }
        val removed = removals(added)
        val requested = schema.relationDefinitions.flatMap { relation ->
            val type = relation.relationId
            if (removed.none { it.relationTypeId == type } && added.none { it.relationTypeId == type } &&
                (before != null || relation.min == 0)) return@flatMap emptyList()
            val present = existing(type).filterNot { it in removed }.associateBy { it.targetId }
            val entries = added.filter { it.relationTypeId == type }.map { it to present[it.targetId] }
            val count = present.size + entries.count { it.second == null && it.first !in hidden }
            if (count < relation.min || relation.max?.let { count > it } == true) relationError("relations.$type")
            entries
        }
        return RelationPlan(removed, requested)
    }

    private fun removals(added: List<RelationAddition>): List<RelationInstance> {
        return request.removeRelations.withIndex().distinctBy { it.value }.mapNotNull { (index, removal) ->
            val row = if (before == null || removal.relationTypeId !in declared) null else
                relations.find(tx, request.tenantId, removal.relationTypeId, removal.relationId)
                    ?.takeIf { it.sourceId == before.id }
            val target = declared[removal.relationTypeId]?.targetTypeId
            val valid = row != null && target != null && access.readable(target, row.targetId)
            if (!valid) relationError("removeRelations[$index]")
            row.takeIf { valid }
        }.filterNot { row -> added.any { it.relationTypeId == row.relationTypeId && it.targetId == row.targetId } }
    }

    private fun existing(type: String): List<RelationInstance> = buildList {
        val id = before?.id ?: return@buildList
        var cursor: UUID? = null
        do {
            val page = relations.bySource(tx, request.tenantId, type, id, cursor, PAGE)
            addAll(page)
            cursor = page.lastOrNull()?.relationId
        } while (page.size == PAGE)
    }

    private fun relationError(path: String) {
        findings += SchemaViolation(path, "RELATION_INVALID")
    }

    private companion object {
        const val PAGE = 128
    }
}
