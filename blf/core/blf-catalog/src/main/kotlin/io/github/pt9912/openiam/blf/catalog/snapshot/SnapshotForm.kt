package io.github.pt9912.openiam.blf.catalog.snapshot

import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256

/**
 * Kanonische Form und Versionskennung eines Snapshots (SPEC-255 Nr. 2): JSON in UTF-8 ohne Leerraum mit aufsteigend
 * sortierten Schlüsseln, Attributen nach `attributeId`, Relationen nach `relationId` und `enumValues` in der
 * Reihenfolge der Deklaration; eine Angabe ohne Wert (`elementType`, `range`, `size`, `decimal`, `enumValues`, `max`)
 * fehlt. Ganze Zahlen (`min`, `max`, `precision`, `scale`) stehen als Dezimalzahl, die Grenzen von `range` als Text.
 * Dezimaltext steht, wie die Deklaration ihn schreibt: `1` und `1.0` ergeben zwei Versionen. `version` geht nicht in
 * die Form ein; sie ist `sha256:` und die 64 Hexziffern von SHA-256 (`SCHEMA_DIGEST`,
 * SPEC-259) über diese Form.
 */
object SnapshotForm {
    fun canonical(snapshot: SchemaSnapshot): String = CanonicalJson.write(
        mapOf(
            "typeId" to snapshot.typeId,
            "propertyDefinitions" to snapshot.propertyDefinitions.sortedBy { it.attributeId }.map(::property),
            "relationDefinitions" to snapshot.relationDefinitions.sortedBy { it.relationId }.map(::relation),
        ),
    )

    fun versionOf(snapshot: SchemaSnapshot): String = "sha256:" + Sha256.hex(canonical(snapshot))

    /**
     * Der Snapshot mit den Attributen und Relationen aufsteigend sortiert und mit seiner Version. Unveränderlich sind
     * die Listen, die `enumValues` jedes Attributs und die Sicht `attributes`.
     */
    fun derive(
        typeId: String,
        properties: List<PropertyDefinition>,
        relations: List<RelationDefinition>,
    ): SchemaSnapshot {
        val unversioned = SchemaSnapshot(
            typeId,
            "",
            java.util.List.copyOf(properties.sortedBy { it.attributeId }.map(::frozen)),
            java.util.List.copyOf(relations.sortedBy { it.relationId }),
        )
        return unversioned.copy(version = versionOf(unversioned))
    }

    private fun frozen(property: PropertyDefinition): PropertyDefinition =
        property.copy(enumValues = property.enumValues?.let { java.util.List.copyOf(it) })

    private fun property(property: PropertyDefinition): Map<String, Any?> = buildMap {
        put("attributeId", property.attributeId)
        put("dataType", property.dataType.name)
        property.elementType?.let { put("elementType", it.name) }
        put("required", property.required)
        property.range?.let { put("range", mapOf("min" to it.min, "max" to it.max)) }
        property.size?.let { size ->
            put("size", buildMap { size.min?.let { put("min", it) }; size.max?.let { put("max", it) } })
        }
        property.decimal?.let { put("decimal", mapOf("precision" to it.precision, "scale" to it.scale)) }
        property.enumValues?.let { put("enumValues", it) }
        put("unique", property.unique)
        put("indexed", property.indexed)
        put("calculated", property.calculated)
        put("pseudonymization", property.pseudonymization.name)
    }

    private fun relation(relation: RelationDefinition): Map<String, Any?> = buildMap {
        put("relationId", relation.relationId)
        put("targetTypeId", relation.targetTypeId)
        put("min", relation.min)
        relation.max?.let { put("max", it) }
    }
}
