package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SchemaViolation
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.acceptsNumericConstraints
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Objektbefehle verwenden dieselbe Zeitauflösung in Policy, Digest und Speicherung (SPEC-001). */
internal fun normalizeObjectValue(value: ObjectValue?): ObjectValue? =
    if (value is ObjectValue.DateTime) ObjectValue.DateTime(value.value.truncatedTo(ChronoUnit.MICROS)) else value

/** Anlage, Änderungen und Entfernungen im wirksamen, typisierten Objektstand. */
internal fun changedPositions(before: ObjectInstance?, after: ObjectInstance): Set<String> {
    val old = before?.properties.orEmpty()
    return (old.keys + after.properties.keys).filterTo(mutableSetOf()) { id -> old[id] != after.properties[id] }
}

/** Schema-Befunde für den resultierenden Attributstand, ohne Datenhaltung und ohne Ausgabe der Werte. */
internal fun objectValueFindings(snapshot: SchemaSnapshot, values: Map<String, ObjectValue>): List<SchemaViolation> {
    val declarations = snapshot.propertyDefinitions.associateBy { it.attributeId }
    return buildList {
        for ((attributeId, value) in values) {
            val code = declarations[attributeId]?.check(value)
            if (attributeId !in declarations) add(SchemaViolation("properties.$attributeId", "UNKNOWN_ATTRIBUTE"))
            else if (code != null) add(SchemaViolation("properties.$attributeId", code))
        }
        for (declaration in snapshot.propertyDefinitions) {
            if (declaration.required && declaration.attributeId !in values) {
                add(SchemaViolation("properties.${declaration.attributeId}", "REQUIRED_ATTRIBUTE_MISSING"))
            }
        }
    }
}

internal fun PropertyDefinition.check(value: ObjectValue): String? {
    if (!matchesType(value)) return "TYPE_MISMATCH"
    val valid = when (value) {
        is TypedValue.Text -> acceptsText(value.value)
        is ObjectValue.Date -> value.value.inObjectDateRange()
        is ObjectValue.DateTime -> value.value.inObjectDateTimeRange()
        is ObjectValue.TextList -> size.contains(value.values.size)
        else -> acceptsNumericConstraints(value)
    }
    return if (valid) null else "ATTRIBUTE_CONSTRAINT_VIOLATED"
}

private fun PropertyDefinition.acceptsText(value: String): Boolean = when (dataType) {
    DataType.TEXT -> size.contains(value.codePointCount(0, value.length))
    DataType.ENUM -> value in enumValues.orEmpty()
    DataType.UUID -> UUID_FORM.matches(value)
    else -> true
}

internal fun PropertyDefinition.matchesType(value: ObjectValue): Boolean = when (value) {
    is TypedValue.Text -> dataType in textTypes
    is TypedValue.Bool -> dataType == DataType.BOOLEAN
    is TypedValue.Integer -> dataType == DataType.INTEGER
    is ObjectValue.Decimal -> dataType == DataType.DECIMAL
    is ObjectValue.Date -> dataType == DataType.DATE
    is ObjectValue.DateTime -> dataType == DataType.DATETIME
    is ObjectValue.TextList -> dataType == DataType.LIST && elementType == DataType.TEXT
    is ObjectValue.IntegerList -> dataType == DataType.LIST && elementType == DataType.INTEGER
    is ObjectValue.DecimalList -> dataType == DataType.LIST && elementType == DataType.DECIMAL
    is PseudonymizedValue -> pseudonymization != Pseudonymization.NONE
    UndeterminedValue -> calculated
}

private fun SizeDefinition?.contains(length: Int): Boolean =
    this == null || length >= (min ?: 0) && length <= (max ?: Int.MAX_VALUE)

internal fun LocalDate.inObjectDateRange(): Boolean = year in 1..9999

internal fun Instant.inObjectDateTimeRange(): Boolean = this >= firstObjectInstant && this < endObjectInstant

private val firstObjectInstant = Instant.parse("0001-01-01T00:00:00Z")
private val endObjectInstant = Instant.parse("+10000-01-01T00:00:00Z")

private val textTypes = setOf(DataType.TEXT, DataType.UUID, DataType.ENUM)
private val UUID_FORM = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
