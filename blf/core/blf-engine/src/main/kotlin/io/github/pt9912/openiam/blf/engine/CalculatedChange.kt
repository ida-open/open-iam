package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.TypedValue
import java.math.BigDecimal

/** Die nächste Version von [stored] mit den berechneten [values]; `null`, wenn sich kein Wert ändert. */
internal fun CatalogView.calculatedChange(
    stored: ObjectInstance, values: Map<String, ObjectValue?>,
): ObjectInstance? {
    val snapshot = snapshot(stored.typeId) ?: throw BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE)
    val calculated = snapshot.propertyDefinitions.filter { it.calculated }.associateBy { it.attributeId }
    check(calculated.keys.containsAll(values.keys)) { "allein berechnete Attribute" }
    val merged = stored.properties.toMutableMap()
    for ((attributeId, value) in values) {
        val converted = calculated.getValue(attributeId).calculatedValue(value)
        if (converted == null) merged.remove(attributeId) else merged[attributeId] = converted
    }
    objectValueFindings(snapshot, merged).firstOrNull()?.let { finding ->
        throw BlfException(ErrorCode.EVALUATION_ERROR, "${finding.path}: ${finding.code}")
    }
    if (merged == stored.properties) return null
    return stored.copy(schemaVersion = snapshot.version, version = stored.version + 1, properties = merged)
}

/** Typ und Wertebereich gelten in der Simulation ebenso wie beim Zurückschreiben. */
internal fun PropertyDefinition.calculatedValue(value: ObjectValue?): ObjectValue? {
    val converted = if (value is TypedValue.Integer && dataType == DataType.DECIMAL) {
        ObjectValue.Decimal(BigDecimal.valueOf(value.value))
    } else value
    if (if (converted == null) required else check(converted) != null) {
        throw BlfException(ErrorCode.EVALUATION_ERROR)
    }
    return converted
}
