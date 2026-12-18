package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.DecimalChoices
import io.github.pt9912.openiam.blf.model.NumericExpressions
import io.github.pt9912.openiam.blf.model.TextExpressions
import java.math.BigDecimal

/**
 * Auswertung bestimmter Werte einer Bedingung für die Entscheidung (SPEC-385 Nr. 4 und 6) und den Vergleich vorher und
 * nachher (SPEC-386 Nr. 4 a)): ein unbestimmter Wert macht den Knoten unbestimmt, `exists`, `isNull` und `coalesce`
 * bestimmen einen fehlenden Wert. Ein pseudonymisierter Wert ist unter `exists` vorhanden und unter `isNull` nicht
 * fehlend; in jeder anderen Funktion macht er den Knoten unbestimmt (SPEC-186 Nr. 5, SPEC-238 Nr. 1). `eq` und `ne`
 * zweier pseudonymisierter Werte mit Herkunft aus Objekten der Sicht entscheidet der Aufrufer über ihre
 * Gleichheitsformen (SPEC-385 Nr. 4 a)), bevor er diese Funktion ruft. Die Funktionen in [YIELDS_MISSING]
 * ergeben aus einem fehlenden Wert einen fehlenden Wert, die übrigen einen unbestimmten. [step] zählt je Element von
 * `containsItem` einen Schritt. Mit `decimal` gibt `if` bzw. `coalesce` einen gewählten `INTEGER`-Wert als `DECIMAL`
 * desselben Zahlenwerts zurück (SPEC-460 Nr. 5, `DecimalChoices`). Ein Typfehler, auch über Werte ungleicher Art außer
 * zwei Zahlen, wirft eine `RuntimeException`, die der Aufrufer als `POLICY_UNAVAILABLE` abbildet.
 */
internal class ExpressionValues(private val step: (Int) -> Unit) {
    fun operation(op: String, args: List<ObjectValue?>, decimal: Boolean): ObjectValue? {
        if (args.any { it == UndeterminedValue }) return UndeterminedValue
        if (op == "exists") return TypedValue.Bool(hasValue(args.single()))
        if (op == "isNull") return TypedValue.Bool(args.single() == null)
        if (args.any { it is PseudonymizedValue }) return UndeterminedValue
        if (op == "coalesce") return chosen(args.firstOrNull { it != null }, decimal)
        if (op in YIELDS_MISSING && args.any { it == null }) return null
        if (op in NumericExpressions.arithmetic) return NumericExpressions.evaluate(op, args.filterNotNull())
        if (op in TextExpressions.operations) {
            return TextExpressions.evaluate(op, args.filterNotNull(), ::checkValueBytes)
        }
        if (op == "if") return chosen(if (bool(args[0])) args[1] else args[2], decimal)
        if (args.any { it == null }) return UndeterminedValue
        return apply(op, args.filterNotNull())
    }

    private fun chosen(value: ObjectValue?, decimal: Boolean) = if (decimal) DecimalChoices.widened(value) else value

    /** Grenze der Wertgröße (SPEC-385 Nr. 6) und der Stellen (SPEC-460 Nr. 7 a)) je ausgewertetem Knoten. */
    fun checked(value: ObjectValue?): ObjectValue? {
        val bytes = when (value) {
            is TypedValue.Text -> value.value.toByteArray(Charsets.UTF_8).size.toLong()
            is ObjectValue.DateTime, is ObjectValue.Date, is TypedValue.Integer, is ObjectValue.Decimal -> 8L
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
        if (bytes > MAX_VALUE_BYTES) throw PolicyLimitExceeded()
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
            "eq", "ne" -> equal(args[0], args[1]) == (op == "eq")
            in NumericExpressions.ordering -> NumericExpressions.ordered(
                op, NumericExpressions.compare(args[0], args[1]) ?: compare(args),
            )
            "not" -> !bool(args.single())
            "and" -> args.all(::bool)
            "or" -> args.any(::bool)
            "containsItem" -> contains(args[0], args[1])
            else -> throw typeError()
        }
        return TypedValue.Bool(actual)
    }

    /** Gleichheit nach Wert: zwei Zahlen nach ihrem Zahlenwert, sonst zwei Werte derselben Art (SPEC-460 Nr. 5). */
    private fun equal(left: ObjectValue, right: ObjectValue): Boolean {
        NumericExpressions.compare(left, right)?.let { return it == 0 }
        if (left::class != right::class) throw typeError()
        return left == right
    }

    private fun contains(list: ObjectValue, item: ObjectValue): Boolean = when (list) {
        is ObjectValue.TextList -> {
            step(list.values.size)
            text(item) in list.values
        }
        is ObjectValue.IntegerList -> numberIn(list.values.map { BigDecimal.valueOf(it) }, item)
        is ObjectValue.DecimalList -> numberIn(list.values, item)
        else -> throw typeError()
    }

    private fun numberIn(values: List<BigDecimal>, item: ObjectValue): Boolean {
        val wanted = when (item) {
            is TypedValue.Integer -> BigDecimal.valueOf(item.value)
            is ObjectValue.Decimal -> item.value
            else -> throw typeError()
        }
        step(values.size)
        return values.any { it.compareTo(wanted) == 0 }
    }

    private fun compare(args: List<ObjectValue>): Int = when (val left = args[0]) {
        is ObjectValue.DateTime -> left.value.compareTo((args[1] as ObjectValue.DateTime).value)
        is ObjectValue.Date -> left.value.compareTo((args[1] as ObjectValue.Date).value)
        is TypedValue.Text -> TextExpressions.compare(left.value, text(args[1]))
        else -> throw typeError()
    }

    private fun bool(value: ObjectValue?): Boolean = (value as? TypedValue.Bool)?.value ?: throw typeError()

    private fun text(value: ObjectValue): String = (value as? TypedValue.Text)?.value ?: throw typeError()

    private fun typeError() = BlfException(ErrorCode.POLICY_UNAVAILABLE)

    companion object {
        private const val MAX_VALUE_BYTES = 1_048_576

        /** Funktionen, deren Ergebnis fehlt, wenn ein Argument fehlt (SPEC-460 Nr. 10 a)). */
        val YIELDS_MISSING: Set<String> = NumericExpressions.arithmetic.keys + TextExpressions.operations.keys + "if"
    }
}
