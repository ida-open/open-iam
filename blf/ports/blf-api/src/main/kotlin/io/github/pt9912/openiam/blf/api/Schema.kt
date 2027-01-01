package io.github.pt9912.openiam.blf.api

/** Datentypen des Snapshots, eine geschlossene Menge (SPEC-254). */
enum class DataType { TEXT, INTEGER, DECIMAL, BOOLEAN, DATE, DATETIME, UUID, ENUM, LIST }

/** Die Datentypen, deren Wert ein [TypedValue] ist, für Deklarationen außerhalb des Typmodells (SPEC-001). */
enum class ValueType { TEXT, BOOLEAN, INTEGER, UUID, ENUM }

/** Pseudonymisierung eines Attributs im Snapshot; `NONE` ist die fehlende Annotation (SPEC-235 Nr. 1). */
enum class Pseudonymization { NONE, DETERMINISTIC, TOKENIZED }

/** Wertebereich einer Zahl, Grenzen eingeschlossen, als Dezimaltext (SPEC-253 Nr. 12 b)). */
data class RangeDefinition(val min: String, val max: String)

/** Länge bzw. Anzahl, Grenzen eingeschlossen; [min] steht nur über 0, [max] nur, wenn gesetzt (SPEC-255 Nr. 1). */
data class SizeDefinition(val min: Int?, val max: Int?)

/** Genauigkeit und Nachkommastellen eines `DECIMAL` (SPEC-253 Nr. 3). */
data class DecimalDefinition(val precision: Int, val scale: Int)

/** Ein Attribut im Snapshot (SPEC-255 Nr. 1); [elementType] steht genau bei `LIST`, [enumValues] genau bei `ENUM`. */
data class PropertyDefinition(
    val attributeId: String,
    val dataType: DataType,
    val elementType: DataType? = null,
    val required: Boolean = false,
    val range: RangeDefinition? = null,
    val size: SizeDefinition? = null,
    val decimal: DecimalDefinition? = null,
    val enumValues: List<String>? = null,
    val unique: Boolean = false,
    val indexed: Boolean = false,
    val calculated: Boolean = false,
    val pseudonymization: Pseudonymization = Pseudonymization.NONE,
)

/** Eine Relation im Snapshot; [max] fehlt bei einer Relation ohne Obergrenze (SPEC-255 Nr. 1). */
data class RelationDefinition(val relationId: String, val targetTypeId: String, val min: Int, val max: Int?)

/**
 * Snapshot eines Typs (SPEC-002, SPEC-255): die Attribute nach `attributeId`, die Relationen nach `relationId`
 * aufsteigend, [version] die Versionskennung `sha256:<Digest>`. Er gilt für alle Mandanten der Installation und ändert
 * sich bis zum Ende des Prozesses nicht.
 *
 * Die zweite Form nimmt allein Attribute des Wegs (Datentypen `TEXT`, `BOOLEAN`, `INTEGER`, `UUID`) und hat weder
 * Relationen noch eine Versionskennung (leer); die Typregistratur bildet sie nie.
 */
data class SchemaSnapshot(
    val typeId: String,
    val version: String,
    val propertyDefinitions: List<PropertyDefinition>,
    val relationDefinitions: List<RelationDefinition>,
) {
    constructor(typeId: String, attributes: Map<String, AttributeDeclaration>) : this(
        typeId,
        "",
        attributes.values.map {
            PropertyDefinition(
                it.attributeId, DataType.valueOf(it.type.name), required = it.required, calculated = it.calculated,
            )
        },
        emptyList(),
    )

    /** Die Attribute, die der Weg prüft: `TEXT`, `BOOLEAN`, `INTEGER` und `UUID`; kein anderer Datentyp erscheint. */
    val attributes: Map<String, AttributeDeclaration> = java.util.Collections.unmodifiableMap(
        propertyDefinitions.mapNotNull { property ->
            AttributeType.entries.firstOrNull { it.name == property.dataType.name }?.let {
                AttributeDeclaration(property.attributeId, it, property.required, property.calculated)
            }
        }.associateBy { it.attributeId },
    )
}

/**
 * Driving Port der Introspection (SPEC-255 Nr. 5); Umsetzung `blf-catalog`. Beide Operationen verlangen
 * `schema.read`, Deny-by-default, und ändern nichts; ein unbekannter Typ ergibt `null`.
 */
interface SchemaQueryPort {
    /** Alle Typen aufsteigend nach `typeId`. */
    fun listTypes(context: SecurityContext): List<SchemaSnapshot>

    fun getType(context: SecurityContext, typeId: String): SchemaSnapshot?
}
