package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.CollectionExpressions
import io.github.pt9912.openiam.blf.model.DateExpressions
import io.github.pt9912.openiam.blf.model.DecimalChoices
import io.github.pt9912.openiam.blf.model.ExpressionCollection
import io.github.pt9912.openiam.blf.model.ExpressionValue
import io.github.pt9912.openiam.blf.model.NumericExpressions
import io.github.pt9912.openiam.blf.model.TextExpressions
import io.github.pt9912.openiam.blf.model.expressionValue
import io.github.pt9912.openiam.blf.model.objectValue

/**
 * Auswertung bestimmter Werte einer Bedingung für die Entscheidung (SPEC-385 Nr. 4 und 6) und den Vergleich vorher und
 * nachher (SPEC-386 Nr. 4 a)): ein unbestimmter Wert macht den Knoten unbestimmt, `exists`, `isNull` und `coalesce`
 * bestimmen einen fehlenden Wert. Ein pseudonymisierter Wert ist unter `exists` vorhanden und unter `isNull` nicht
 * fehlend; in jeder anderen Funktion macht er den Knoten unbestimmt (SPEC-186 Nr. 5, SPEC-238 Nr. 1). `eq` und `ne`
 * zweier pseudonymisierter Werte mit Herkunft aus Objekten der Sicht entscheidet der Aufrufer über ihre
 * Gleichheitsformen (SPEC-385 Nr. 4 a)), bevor er diese Funktion ruft. Fehlt ein Argument, fehlt das Ergebnis jeder
 * Funktion außer denen in [DETERMINING] (SPEC-460 Nr. 10 a)). [step] zählt die Elemente der Sammlungsoperationen.
 * Die gemeinsame Sammlungsform trägt auch die nicht portablen Elementtypen. Mit `decimal` gibt `if` bzw. `coalesce`
 * einen gewählten `INTEGER`-Wert als `DECIMAL` desselben Zahlenwerts zurück (SPEC-460 Nr. 5, `DecimalChoices`).
 * Ein Typfehler, auch über Werte ungleicher Art außer zwei Zahlen, wirft eine `RuntimeException`, die der Aufrufer
 * als `POLICY_UNAVAILABLE` abbildet.
 */
internal class ExpressionValues(
    private val maxValueBytes: Long = 1_048_576L, private val step: (Int) -> Unit,
) {
    fun operationValue(op: String, args: List<ExpressionValue?>, decimal: Boolean): ExpressionValue? {
        val portable = args.map { (it as? ExpressionValue.Portable)?.value }
        if (UndeterminedValue in portable) return UndeterminedValue.expressionValue()
        if (op == "exists") {
            val value = args.single()
            return TypedValue.Bool(value != null &&
                (CollectionExpressions.collection(value)?.elements?.isNotEmpty() ?: true)).expressionValue()
        }
        if (op == "isNull") return TypedValue.Bool(args.single() == null).expressionValue()
        if (portable.any { it is PseudonymizedValue }) return UndeterminedValue.expressionValue()
        if (op == "coalesce") return chosenValue(args.firstOrNull { it != null }, decimal)
        if (args.any { it == null }) return null
        if (op == "if") return chosenValue(if (bool(portable[0])) args[1] else args[2], decimal)
        if (op in CollectionExpressions.operations) {
            return CollectionExpressions.evaluate(op, args.filterNotNull(), step)
        }
        return scalarOperation(op, args.map { checkNotNull(it.objectValue()) }).expressionValue()
    }

    private fun chosenValue(value: ExpressionValue?, decimal: Boolean): ExpressionValue? =
        if (decimal) DecimalChoices.widened(value.objectValue()).expressionValue() else value

    fun checkedValue(value: ExpressionValue?): ExpressionValue? {
        if (value is ExpressionCollection) checkValueBytes(CollectionExpressions.sizeBytes(value))
        else checked(value.objectValue())
        return value
    }

    private fun scalarOperation(op: String, args: List<ObjectValue>): ObjectValue? = when (op) {
        "min", "max" -> extremum(op == "min", args)
        in NumericExpressions.arithmetic -> NumericExpressions.evaluate(op, args)
        in DateExpressions.operations -> DateExpressions.evaluate(op, args)
        in TextExpressions.operations -> TextExpressions.evaluate(op, args, ::checkValueBytes)
        else -> apply(op, args)
    }

    /**
     * `min` bzw. `max` liefern ein Argument bzw. ein Element unverändert, als `DECIMAL`, sobald eines `DECIMAL`
     * ist, und fehlen bei einer leeren Sammlung (SPEC-460 Nr. 6, Nr. 7 a) und Nr. 10). Die Grenze der Stellen gilt
     * für das Ergebnis nicht, weil die Funktion keinen Wert berechnet.
     */
    private fun extremum(min: Boolean, args: List<ObjectValue>): ObjectValue? {
        val elements: List<ObjectValue> = when (val single = args.singleOrNull()) {
            is ObjectValue.IntegerList -> single.values.map { TypedValue.Integer(it) }
            is ObjectValue.DecimalList -> single.values.map { ObjectValue.Decimal(it) }
            else -> args
        }
        val comparator = Comparator<ObjectValue> { left, right ->
            NumericExpressions.compare(left, right) ?: throw typeError()
        }
        val picked = (if (min) elements.minWithOrNull(comparator) else elements.maxWithOrNull(comparator))
            ?: return null
        return if (elements.any { it is ObjectValue.Decimal }) DecimalChoices.widened(picked) else picked
    }

    /** Grenze der Wertgröße (SPEC-385 Nr. 6) je ausgewertetem Knoten. */
    fun checked(value: ObjectValue?): ObjectValue? {
        val bytes = when (value) {
            is TypedValue.Bool -> 1L
            is TypedValue.Text -> value.value.toByteArray(Charsets.UTF_8).size.toLong()
            is ObjectValue.DateTime, is ObjectValue.Date, is TypedValue.Integer, is ObjectValue.Decimal -> 8L
            is ObjectValue.IntegerList -> value.values.size * 8L
            is ObjectValue.DecimalList -> value.values.size * 8L
            is ObjectValue.TextList -> value.values.sumOf { it.toByteArray(Charsets.UTF_8).size.toLong() }
            else -> 0
        }
        checkValueBytes(bytes)
        return value
    }

    private fun checkValueBytes(bytes: Long) {
        if (bytes > maxValueBytes) throw PolicyLimitExceeded()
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
        /** Werten ein fehlendes Argument aus; in jeder anderen Funktion fehlt dann das Ergebnis (SPEC-460 Nr. 10). */
        val DETERMINING: Set<String> = setOf("exists", "isNull", "coalesce")
    }
}
