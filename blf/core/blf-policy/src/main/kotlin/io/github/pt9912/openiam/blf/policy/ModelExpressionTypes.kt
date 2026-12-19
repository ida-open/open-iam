package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.DecimalChoices
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.NumericExpressions
import io.github.pt9912.openiam.blf.model.TextExpressions

/**
 * Typ eines Ausdrucks einer Bedingung (SPEC-460 Nr. 5). [attribute] nennt `typeId` und `attributeId` bei einem `ENUM`
 * und bei einem pseudonymisierten Wert, sodass zwei solche Typen nur bei demselben Attribut gleich sind; bei jedem
 * anderen Typ ist es `null`.
 */
internal data class ExpressionType(
    val dataType: DataType,
    val elementType: DataType? = null,
    val attribute: Pair<String, String>? = null,
    val pseudonymized: Boolean = false,
) {
    val isNumber: Boolean get() = NumericExpressions.isNumber(dataType)

    companion object {
        val TEXT = ExpressionType(DataType.TEXT)
        val BOOLEAN = ExpressionType(DataType.BOOLEAN)
        val INTEGER = ExpressionType(DataType.INTEGER)
        val DECIMAL = ExpressionType(DataType.DECIMAL)
        val DATETIME = ExpressionType(DataType.DATETIME)
        val UUID = ExpressionType(DataType.UUID)
        val TEXT_LIST = ExpressionType(DataType.LIST, DataType.TEXT)
    }
}

/**
 * Quellen eines Ausdrucks: [resource] ist `null` ohne Wert der Ressource und `Held(null)` bei `TENANT`; ohne
 * [targetKnown] hat `target.*` keinen Wert, sonst liest es [target].
 */
internal class ExpressionSources(
    val resource: Held<SchemaSnapshot?>?, val targetKnown: Boolean = true, val target: SchemaSnapshot? = null,
)

/**
 * Typprüfung der Bedingung eines Modells nach SPEC-460 Nr. 5 und Nr. 6 über die Quellen nach SPEC-384 Nr. 2 d) und
 * SPEC-460 Nr. 3 b). Angenommen sind die Funktionen, die der Leser in `blf-model` für die Policy liest, das Literal
 * `UUID` und Attribute jedes skalaren Typs und der Listen aus `TEXT`, `INTEGER` und `DECIMAL`. Ein pseudonymisiertes
 * Attribut steht allein unter `exists`, `isNull` und in `eq` bzw. `ne` mit demselben Attribut (SPEC-186 Nr. 5); jede
 * andere Stelle ist ein Verstoß an seinem Knoten. `if` und `coalesce` verlangen Zweige desselben Typs oder Zahlen
 * beider Typen; dann ist ihr Typ der nach `DecimalChoices.numberType`, und ein Aufruf vom Typ `DECIMAL` kommt in die
 * Menge `choices` des Aufrufers.
 */
internal class ModelExpressionTypes(private val snapshot: (String) -> SchemaSnapshot?) {
    /** Typ von [expr]; `null`, wenn ein Verstoß darin liegt oder eine gelesene Quelle keinen Wert hat. */
    fun type(
        expr: Expr, sources: ExpressionSources, path: String, violations: ModelViolations, choices: MutableSet<Expr>,
    ): ExpressionType? =
        when (expr) {
            is Expr.Literal -> when (expr.type) {
                AttributeType.TEXT -> ExpressionType.TEXT
                AttributeType.BOOLEAN -> ExpressionType.BOOLEAN
                AttributeType.INTEGER -> ExpressionType.INTEGER
                AttributeType.UUID -> ExpressionType.UUID
            }
            is Expr.DecimalLiteral -> ExpressionType.DECIMAL
            is Expr.DateTimeLiteral -> ExpressionType.DATETIME
            is Expr.Attr -> sourceType(expr, sources, path, violations)
            is Expr.Call -> {
                val args = expr.args.mapIndexed { i, arg -> type(arg, sources, "$path.args[$i]", violations, choices) }
                callType(expr, args, path, violations)?.also { type ->
                    if (expr.op in DecimalChoices.OPERATIONS && type == ExpressionType.DECIMAL) choices.add(expr)
                }
            }
        }

    private fun sourceType(
        expr: Expr.Attr, sources: ExpressionSources, path: String, violations: ModelViolations,
    ): ExpressionType? {
        when (expr.name) {
            "call.permissions", "principal.systemRoles" -> return ExpressionType.TEXT_LIST
            "call.time" -> return ExpressionType.DATETIME
            "principal.issuer", "principal.principalId", "principal.principalType" -> return ExpressionType.TEXT
        }
        val source = when {
            expr.name.startsWith("subject.") -> snapshot("identity")
            expr.name.startsWith("target.") -> if (sources.targetKnown) sources.target else return null
            '.' !in expr.name -> (sources.resource ?: return null).value
            else -> null
        }
        return violations.attempt {
            val type = source ?: malformed(path, "unbekannte oder nicht eindeutige Attributquelle")
            attributeType(type, property(type, expr.name.substringAfter('.'), path), path)
        }
    }

    private fun attributeType(type: SchemaSnapshot, property: PropertyDefinition, path: String): ExpressionType {
        if (property.dataType == DataType.LIST && property.elementType !in LIST_ELEMENTS) {
            malformed(path, "Attributtyp im Profil unzulässig")
        }
        val pseudonymized = property.pseudonymization != Pseudonymization.NONE
        val bound = pseudonymized || property.dataType == DataType.ENUM
        return ExpressionType(
            property.dataType, property.elementType, (type.typeId to property.attributeId).takeIf { bound },
            pseudonymized,
        )
    }

    /**
     * Typ eines Aufrufs; jedes pseudonymisierte Argument außerhalb von SPEC-186 Nr. 5 ist ein eigener Verstoß an
     * seinem Knoten. Ein Typfehler außerhalb der Rechenfunktionen nennt den Knoten des Aufrufs (SPEC-387 Nr. 9 b) (1));
     * die Zahl der Argumente prüft schon das Lesen der Form. Hat ein Argument keinen Typ, hat der Aufruf keinen.
     */
    private fun callType(
        expr: Expr.Call, args: List<ExpressionType?>, path: String, violations: ModelViolations,
    ): ExpressionType? {
        val protected = args.indices.filter { protectedOutside(expr.op, args, it) }
        protected.forEach { violations.add(REJECTED, "$path.args[$it]") }
        if (protected.isNotEmpty() || args.any { it == null }) return null
        val types = args.filterNotNull()
        if (expr.op in NumericExpressions.arithmetic) return arithmeticType(expr, types, path, violations)
        return violations.attempt {
            when (expr.op) {
                in TextExpressions.operations -> ExpressionType(
                    TextExpressions.resultType(expr.op, types.map { it.dataType }) { _, reason ->
                        malformed(path, reason)
                    },
                )
                "coalesce" -> branchType(types) ?: malformed(path, "Argumenttyp passt nicht zur Funktion")
                "if" -> {
                    if (types[0] != ExpressionType.BOOLEAN) malformed(path, "Bedingung ist nicht boolesch")
                    branchType(types.drop(1)) ?: malformed(path, "Zweige verschiedenen Typs")
                }
                else -> {
                    if (!predicateArguments(expr, types)) malformed(path, "Argumenttyp passt nicht zur Funktion")
                    ExpressionType.BOOLEAN
                }
            }
        }
    }

    /** Typ gleicher Argumente, bei Zahlen beider Typen der nach [DecimalChoices.numberType]; sonst `null`. */
    private fun branchType(types: List<ExpressionType>): ExpressionType? =
        types.toSet().singleOrNull() ?: DecimalChoices.numberType(types.map { it.dataType })?.let { ExpressionType(it) }

    /**
     * Wahr, wenn das Argument [index] pseudonymisiert ist und außerhalb von SPEC-186 Nr. 5 steht. Hat das andere
     * Argument von `eq` bzw. `ne` keinen Typ, ist es nicht entscheidbar und kein Verstoß.
     */
    private fun protectedOutside(op: String, args: List<ExpressionType?>, index: Int): Boolean {
        val type = args[index]
        if (type == null || !type.pseudonymized || op == "exists" || op == "isNull") return false
        if (op != "eq" && op != "ne") return true
        val other = args[1 - index]
        return other != null && other != type
    }

    /**
     * Ergebnistyp einer Rechenfunktion; jedes Argument, dessen Typ nicht passt, ist ein eigener Verstoß an diesem
     * Argument (SPEC-387 Nr. 9 b) (1) und (4)). Ein gemeldetes Argument zählt für die weitere Prüfung als `INTEGER`.
     */
    private fun arithmeticType(
        expr: Expr.Call, args: List<ExpressionType>, path: String, violations: ModelViolations,
    ): ExpressionType? {
        val types = args.map { it.dataType }.toMutableList()
        val reported = mutableSetOf<String>()
        while (true) {
            val mismatch = try {
                val result = NumericExpressions.resultType(expr, types, args.singleOrNull()?.elementType) { suffix, _ ->
                    throw ArgumentMismatch(suffix)
                }
                return if (reported.isEmpty()) ExpressionType(result) else null
            } catch (failure: ArgumentMismatch) {
                failure.suffix
            }
            if (!reported.add(mismatch)) return null
            violations.add(REJECTED, path + mismatch)
            val index = ARGUMENT.matchEntire(mismatch)?.groupValues?.get(1)?.toInt() ?: return null
            types[index] = DataType.INTEGER
        }
    }

    private class ArgumentMismatch(val suffix: String) : RuntimeException(suffix)

    private fun predicateArguments(expr: Expr.Call, args: List<ExpressionType>): Boolean = when (expr.op) {
        "containsItem" -> contains(args[0], args[1])
        "exists" -> expr.args.single() is Expr.Attr
        "isNull" -> true
        "not", "and", "or" -> args.all { it == ExpressionType.BOOLEAN }
        "eq", "ne" -> comparable(args, ordered = false)
        in NumericExpressions.ordering -> comparable(args, ordered = true)
        else -> false
    }

    /** `containsItem` über eine Liste aus `TEXT` mit `TEXT`, über eine Liste aus Zahlen mit einer Zahl. */
    private fun contains(list: ExpressionType, item: ExpressionType): Boolean = when (list.elementType) {
        null -> false
        DataType.TEXT -> item == ExpressionType.TEXT
        else -> NumericExpressions.isNumber(list.elementType) && item.isNumber
    }

    private fun comparable(args: List<ExpressionType>, ordered: Boolean): Boolean {
        if (args.all { it.isNumber }) return true
        if (args[0] != args[1]) return false
        return if (ordered) args[0].dataType in ORDERED_TYPES else args[0].dataType != DataType.LIST
    }

    private companion object {
        val ARGUMENT = Regex("""\.args\[(\d+)]""")
        val ORDERED_TYPES = setOf(DataType.TEXT, DataType.DATE, DataType.DATETIME)
        val LIST_ELEMENTS = setOf(DataType.TEXT, DataType.INTEGER, DataType.DECIMAL)
    }
}
