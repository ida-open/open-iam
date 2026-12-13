package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.PathDirection
import io.github.pt9912.openiam.blf.api.SchemaSnapshot

internal class ModelRelations(snapshots: Collection<SchemaSnapshot>) {
    private val endpoints = snapshots.flatMap { type ->
        type.relationDefinitions.map { it.relationId to Pair(type.typeId, it.targetTypeId) }
    }.toMap()
    val targetTypes = endpoints.mapValues { it.value.second }

    /**
     * Beziehungsweg ab den Typen [origins]; ohne deren Wert (`null`) und nach einem Schritt mit Verstoß entfallen die
     * Prüfungen, die den Typ lesen, und die auf das Ende bei `identity` (SPEC-387 Nr. 9 b) (4)).
     */
    fun path(field: ModelField?, origins: Set<String>?): List<ModelPathStep> {
        if (field == null) return emptyList()
        val violations = field.violations
        val steps = field.list()
        if (steps.isEmpty()) malformed(field.path, "leerer Beziehungsweg")
        var current = origins
        val path = steps.mapNotNull { step ->
            val parsed = step.checked(::step)
            val reached = current
            current = null
            if (parsed != null && reached != null) {
                val (from, to) = if (parsed.direction == PathDirection.FORWARD) parsed.sourceType to parsed.targetType
                    else parsed.targetType to parsed.sourceType
                if (from in reached) {
                    current = if (parsed.repeat == PathRepeat.ZERO_OR_MORE) reached + to else setOf(to)
                } else violations.add(REJECTED, "${step.path}.relation")
            }
            parsed
        }
        val end = current
        if (end != null && "identity" !in end) malformed(field.path, "Beziehungsweg endet nicht bei identity")
        return path
    }

    private fun step(step: ModelField): ModelPathStep? {
        step.only("relation", "direction", "repeat")
        val relation = step.field("relation") { name ->
            val id = name.text()
            val ends = endpoints[id]?.takeUnless { id in FORBIDDEN }
                ?: malformed(name.path, "Relationsschritt im Profil unzulässig")
            id to ends
        }
        val direction = step.field("direction") { field ->
            PathDirection.entries.firstOrNull { it.name == field.text() }
                ?: malformed(field.path, "unbekannte Richtung")
        }
        val repeat = step.field("repeat") { field ->
            PathRepeat.entries.firstOrNull { it.name == field.text() }
                ?: malformed(field.path, "unbekannte Wiederholung")
        }
        if (relation == null || direction == null || repeat == null) return null
        val (id, ends) = relation
        return ModelPathStep(id, ends.first, ends.second, direction, repeat)
    }

    fun outgoing(field: ModelField, sourceType: String?): String = field.text().also {
        if (endpoints[it]?.first != sourceType || it !in endpoints) {
            malformed(field.path, "unbekannte Relation des Quelltyps")
        }
    }

    fun targets(sourceType: String?, relationTypes: Set<String>?): Set<String> = endpoints.entries
        .filter { (id, ends) -> ends.first == sourceType && (relationTypes == null || id in relationTypes) }
        .map { it.value.second }.toSet()

    fun declared(field: ModelField): Pair<String, String> = endpoints[field.text()]
        ?: malformed(field.path, "unbekannte Relationskennung")

    private companion object {
        val FORBIDDEN = setOf("role_assignment", "account_of")
    }
}

private val permissionPattern = Regex("[A-Za-z0-9_.:-]{1,128}")

internal fun permissionName(field: ModelField): String = field.text().takeIf(permissionPattern::matches)
    ?: malformed(field.path, "ungültiger Berechtigungsname")
