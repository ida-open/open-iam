package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.NumericExpressions
import io.github.pt9912.openiam.blf.model.TextExpressions

/**
 * Auswertung bestimmter Werte einer Bedingung für die Entscheidung (SPEC-385 Nr. 4 und 6) und den Vergleich vorher und
 * nachher (SPEC-386 Nr. 4 a)): ein unbestimmter Wert macht den Knoten unbestimmt, `exists`, `isNull` und `coalesce`
 * bestimmen einen fehlenden Wert. Zahl- und Textfunktionen ergeben aus einem fehlenden Wert einen fehlenden Wert,
 * die übrigen Funktionen einen unbestimmten. [step] zählt je Element von `containsItem` einen Schritt. Ein
 * Typfehler wirft eine `RuntimeException`, die der Aufrufer als `POLICY_UNAVAILABLE` abbildet.
 */
internal class ExpressionValues(private val step: (Int) -> Unit) {
    fun operation(op: String, args: List<ObjectValue?>): ObjectValue? {
        if (args.any { it == UndeterminedValue }) return UndeterminedValue
        if (op == "coalesce") return args.firstOrNull { it != null }
        if (op == "exists") return TypedValue.Bool(hasValue(args.single()))
        if (op == "isNull") return TypedValue.Bool(args.single() == null)
        if (op in NumericExpressions.arithmetic) {
            if (args.any { it == null }) return null
            return NumericExpressions.evaluate(op, args.filterNotNull())
        }
        if (op in TextExpressions.operations) {
            if (args.any { it == null }) return null
            return TextExpressions.evaluate(op, args.filterNotNull(), ::checkValueBytes)
        }
        if (args.any { it == null }) return UndeterminedValue
        return apply(op, args.filterNotNull())
    }

    /** Grenze der Wertgröße (SPEC-385 Nr. 6) und der Stellen (SPEC-460 Nr. 7 a)) je ausgewertetem Knoten. */
    fun checked(value: ObjectValue?): ObjectValue? {
        val bytes = when (value) {
            is TypedValue.Text -> value.value.toByteArray(Charsets.UTF_8).size.toLong()
            is ObjectValue.DateTime, is TypedValue.Integer, is ObjectValue.Decimal -> 8L
            is ObjectValue.IntegerList -> value.values.size * 8L
            is ObjectValue.DecimalList -> value.values.size * 8L
            is ObjectValue.TextList -> value.values.sumOf { it.toByteArray(Charsets.UTF_8).size.toLong() }
            else -> 0
        }
        checkValueBytes(bytes)
        NumericExpressions.checkDigits(value)
        return value
    }

    private fun checkValueBytes(bytes: Long) {
        if (bytes > MAX_VALUE_BYTES) throw BlfException(ErrorCode.POLICY_LIMIT_EXCEEDED)
    }

    private fun hasValue(value: ObjectValue?): Boolean = when (value) {
        null -> false
        is ObjectValue.TextList -> value.values.isNotEmpty()
        is ObjectValue.IntegerList -> value.values.isNotEmpty()
        is ObjectValue.DecimalList -> value.values.isNotEmpty()
        else -> true
    }

    private fun apply(op: String, args: List<ObjectValue>): TypedValue.Bool {
        val actual = when (op) {
            "eq", "ne" -> NumericExpressions.equal(args[0], args[1]) == (op == "eq")
            in NumericExpressions.ordering -> NumericExpressions.ordered(
                op, NumericExpressions.compare(args[0], args[1]) ?: compare(args),
            )
            "not" -> !(args.single() as TypedValue.Bool).value
            "and" -> args.all { (it as TypedValue.Bool).value }
            "or" -> args.any { (it as TypedValue.Bool).value }
            "containsItem" -> {
                val list = (args[0] as ObjectValue.TextList).values
                step(list.size)
                (args[1] as TypedValue.Text).value in list
            }
            else -> throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        }
        return TypedValue.Bool(actual)
    }

    private fun compare(args: List<ObjectValue>): Int = when (val left = args[0]) {
        is ObjectValue.DateTime -> left.value.compareTo((args[1] as ObjectValue.DateTime).value)
        is TypedValue.Text -> TextExpressions.compare(left.value, (args[1] as TypedValue.Text).value)
        else -> throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
    }

    private companion object {
        const val MAX_VALUE_BYTES = 1_048_576
    }
}
