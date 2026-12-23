package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.TypedValue
import java.math.BigDecimal
import java.time.temporal.ChronoUnit

/**
 * Pfadbild aus gespeicherten Endobjekten [paths] für einen Ausdruck am Typ [typeId]. Aus den Deklarationen kommt
 * allein, ob der Pfad eine Sammlung ergibt und welchen Typ er erreicht; ein Pfad, den sie nicht kennen, ist
 * `EVALUATION_ERROR`.
 */
internal fun recordedPaths(
    stands: RuleStands, typeId: String, paths: Map<List<String>, List<ObjectInstance>>,
): Map<List<String>, ResolvedRelationPath> = paths.mapValues { (path, targets) ->
    var reached = typeId
    var multiple = false
    for (relationId in path) {
        val relation = stands.snapshot(reached)?.relationDefinitions?.singleOrNull { it.relationId == relationId }
            ?: unreadable()
        multiple = multiple || relation.max != 1
        reached = relation.targetTypeId
    }
    if (targets.any { it.typeId != reached } || !multiple && targets.size > 1) unreadable()
    val uuidAttributes = stands.uuidAttributes(reached)
    ResolvedRelationPath(
        targets, targets.sumOf { ExpressionBudget.sizeOf(it, uuidAttributes) }, uuidAttributes = uuidAttributes,
        collectionEnd = if (multiple) stands.snapshot(reached) ?: unreadable() else null,
    )
}

/**
 * [value] des Felds [field] in der gespeicherten Form seines Attributs an [typeId] (SPEC-401 Nr. 1 e) (5)): `INTEGER`
 * an einem `DECIMAL`-Attribut als `DECIMAL`, ein Zeitpunkt in Mikrosekunden.
 */
internal fun RuleStands.stored(typeId: String, field: String, value: ObjectValue): ObjectValue {
    val attribute = snapshot(typeId)?.propertyDefinitions?.singleOrNull {
        ObjectProcessObjectCommands.PROPERTY_PREFIX + it.attributeId == field
    }
    if (attribute != null && attribute.pseudonymization != Pseudonymization.NONE) unreadable()
    return when {
        value is TypedValue.Integer && attribute?.dataType == DataType.DECIMAL ->
            ObjectValue.Decimal(BigDecimal.valueOf(value.value))
        value is ObjectValue.DateTime -> ObjectValue.DateTime(value.value.truncatedTo(ChronoUnit.MICROS))
        else -> value
    }
}

private fun unreadable(): Nothing =
    throw BlfException(ErrorCode.EVALUATION_ERROR, "Gespeicherte Eingaben passen nicht zum Feld")
