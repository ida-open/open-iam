package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.PathDirection
import io.github.pt9912.openiam.blf.api.SchemaSnapshot

internal class ModelRelations(snapshots: Collection<SchemaSnapshot>) {
    private val endpoints = snapshots.flatMap { type ->
        type.relationDefinitions.map { it.relationId to Pair(type.typeId, it.targetTypeId) }
    }.toMap()
    val targetTypes = endpoints.mapValues { it.value.second }

    fun path(field: ModelField?, origins: Set<String>): List<ModelPathStep> {
        if (field == null) return emptyList()
        val steps = field.list()
        if (steps.isEmpty()) malformed(field.path, "leerer Beziehungsweg")
        var current = origins
        val path = steps.map { step ->
            step.only("relation", "direction", "repeat")
            val name = step.required("relation")
            val id = name.text()
            val (source, target) = endpoints[id]?.takeUnless { id in FORBIDDEN }
                ?: malformed(name.path, "Relationsschritt im Profil unzulässig")
            val directionField = step.required("direction")
            val direction = PathDirection.entries.firstOrNull { it.name == directionField.text() }
                ?: malformed(directionField.path, "unbekannte Richtung")
            val repeatField = step.required("repeat")
            val repeat = PathRepeat.entries.firstOrNull { it.name == repeatField.text() }
                ?: malformed(repeatField.path, "unbekannte Wiederholung")
            val (from, to) = if (direction == PathDirection.FORWARD) source to target else target to source
            val next = if (from in current) setOf(to) else emptySet()
            if (next.isEmpty()) malformed(name.path, "Relationsschritt passt nicht zum Typ")
            current = if (repeat == PathRepeat.ZERO_OR_MORE) current + next else next
            ModelPathStep(id, source, target, direction, repeat)
        }
        if ("identity" !in current) malformed(field.path, "Beziehungsweg endet nicht bei identity")
        return path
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
