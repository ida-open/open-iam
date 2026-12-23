package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import java.math.BigDecimal
import java.time.temporal.ChronoUnit

/**
 * Pfadbild aus gespeicherten Endobjekten [paths] für [expr] am Typ [typeId]. Aus den Deklarationen kommt allein, ob
 * der Pfad eine Sammlung ergibt und welchen Typ er erreicht. Ein Pfad, den sie nicht kennen, und ein Pfad des
 * Ausdrucks ohne Eintrag in [paths] sind `EVALUATION_ERROR`; eine leere Liste ist ein Pfad ohne erreichtes Objekt.
 */
internal fun recordedPaths(
    stands: RuleStands, expr: Expr, typeId: String, paths: Map<List<String>, List<ObjectInstance>>,
): Map<List<String>, ResolvedRelationPath> {
    if (!paths.keys.containsAll(expr.paths())) unreadable()
    return paths.mapValues { (path, targets) -> recordedPath(stands, typeId, path, targets) }
}

private fun recordedPath(
    stands: RuleStands, typeId: String, path: List<String>, targets: List<ObjectInstance>,
): ResolvedRelationPath {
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
    return ResolvedRelationPath(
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
