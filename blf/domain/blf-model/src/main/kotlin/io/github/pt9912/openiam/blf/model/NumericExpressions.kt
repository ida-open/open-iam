package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import java.math.BigDecimal
import java.math.RoundingMode

/** Numerische Signaturen und Wertsemantik für Ausdrücke nach SPEC-460 Nr. 6 und 7. */
object NumericExpressions {
    private const val MAX_DECIMAL_DIGITS = 38
    private const val DIVISION_SCALE = 18
    private const val MAX_ROUND_SCALE = 18L
    private val NUMBER_TEXT = Regex("-?[0-9]+([.][0-9]+)?")
    private val INTEGER_TEXT = Regex("-?(0|[1-9][0-9]*)")
    private val DECIMAL_TEXT = Regex("-?(0|[1-9][0-9]*)([.][0-9]+)?")

    val arithmetic: Map<String, IntRange> = mapOf(
        "add" to 2..2, "sub" to 2..2, "mul" to 2..2, "div" to 2..2,
        "abs" to 1..1, "min" to 1..Int.MAX_VALUE, "max" to 1..Int.MAX_VALUE,
        "round" to 1..2, "floor" to 1..1, "ceil" to 1..1, "toNumber" to 1..1,
    )
    val ordering: Map<String, IntRange> = setOf("lt", "le", "gt", "ge").associateWith { 2..2 }

    fun isNumber(type: DataType) = type == DataType.INTEGER || type == DataType.DECIMAL

    fun integerLiteral(text: String, path: String): TypedValue.Integer {
        val number = text.takeIf(INTEGER_TEXT::matches)?.toLongOrNull()
            ?: throw PackageFormatException(path, "keine Ganzzahl im Bereich von 64 Bit")
        return TypedValue.Integer(number)
    }

    fun decimalLiteral(text: String, path: String): ObjectValue.Decimal {
        if (!DECIMAL_TEXT.matches(text)) throw PackageFormatException(path, "kein Dezimaltext")
        return ObjectValue.Decimal(BigDecimal(text))
    }

    /** Der Elementtyp ist allein beim Einzelargument von `min` und `max` maßgeblich. */
    fun resultType(
        call: Expr.Call,
        args: List<DataType>,
        elementType: DataType?,
        fail: (String, String) -> Nothing,
    ): DataType {
        if (call.op == "toNumber") {
            if (args.single() != DataType.TEXT) fail(".args[0]", "toNumber verlangt TEXT")
            return DataType.DECIMAL
        }
        if (call.op == "min" || call.op == "max") return extremaType(args, elementType, fail)
        requireNumber(args.first(), 0, fail)
        return when (call.op) {
            "round" -> if (args.size == 1) DataType.INTEGER else roundType(call, fail)
            "abs" -> args.single()
            "floor", "ceil" -> DataType.INTEGER
            else -> {
                requireNumber(args[1], 1, fail)
                if (call.op == "div" || DataType.DECIMAL in args) DataType.DECIMAL else DataType.INTEGER
            }
        }
    }

    private fun extremaType(args: List<DataType>, elementType: DataType?, fail: (String, String) -> Nothing): DataType {
        if (args.size == 1) {
            if (args.single() != DataType.LIST || elementType == null || !isNumber(elementType)) {
                fail(".args[0]", "ein einzelnes Argument muss eine numerische Liste sein")
            }
            return elementType
        }
        args.forEachIndexed { index, type -> requireNumber(type, index, fail) }
        return if (DataType.DECIMAL in args) DataType.DECIMAL else DataType.INTEGER
    }

    private fun roundType(call: Expr.Call, fail: (String, String) -> Nothing): DataType {
        val literal = call.args[1] as? Expr.Literal
        val scale = literal?.value as? TypedValue.Integer
        if (scale == null || scale.value !in 0L..MAX_ROUND_SCALE) {
            fail(".args[1]", "Rundung verlangt ein Ganzzahl-Literal von 0 bis 18")
        }
        return DataType.DECIMAL
    }

    private fun requireNumber(type: DataType, index: Int, fail: (String, String) -> Nothing) {
        if (!isNumber(type)) fail(".args[$index]", "erwartet INTEGER oder DECIMAL")
    }

    /** Zahlenwertvergleich mit der Umwandlung INTEGER → DECIMAL. Andere Wertformen bleiben beim Aufrufer. */
    fun compare(left: ObjectValue, right: ObjectValue): Int? {
        val a = number(left) ?: return null
        val b = number(right) ?: return null
        return a.compareTo(b)
    }

    fun equal(left: ObjectValue, right: ObjectValue): Boolean =
        compare(left, right)?.let { it == 0 } ?: (left == right)

    fun ordered(op: String, order: Int): Boolean = when (op) {
        "lt" -> order < 0
        "le" -> order <= 0
        "gt" -> order > 0
        "ge" -> order >= 0
        else -> error("Operation ohne Typprüfung: $op")
    }

    /** Auswertung nicht fehlender und bereits typgeprüfter Argumente. */
    fun evaluate(op: String, args: List<ObjectValue>): ObjectValue? = try {
        when (op) {
            "toNumber" -> toNumber(args.single())
            "min" -> extremum(args, min = true)
            "max" -> extremum(args, min = false)
            "abs", "round", "floor", "ceil" -> roundOrAbsolute(op, args)
            else -> binary(op, args)
        }
    } catch (_: ArithmeticException) {
        throw invalid("Numerisches Ergebnis liegt außerhalb des darstellbaren Bereichs")
    }

    private fun toNumber(value: ObjectValue): ObjectValue.Decimal {
        val text = (value as TypedValue.Text).value
        if (!NUMBER_TEXT.matches(text)) throw invalid("toNumber erwartet einen Zahlentext")
        return decimal(BigDecimal(text))
    }

    /**
     * Liefert eines der Argumente bzw. Elemente, auch nach `DECIMAL` gewandelt; es ist kein berechneter Wert, also
     * ohne Prüfung der 38 Stellen (SPEC-460 Nr. 7 a)).
     */
    private fun extremum(args: List<ObjectValue>, min: Boolean): ObjectValue? {
        when (val list = args.singleOrNull()) {
            is ObjectValue.IntegerList -> return (if (min) list.values.minOrNull() else list.values.maxOrNull())
                ?.let { TypedValue.Integer(it) }
            is ObjectValue.DecimalList -> return (if (min) list.values.minOrNull() else list.values.maxOrNull())
                ?.let { ObjectValue.Decimal(it) }
            else -> Unit
        }
        val values = args.map { checkNotNull(number(it)) }
        val value = if (min) values.min() else values.max()
        return if (args.all { it is TypedValue.Integer }) TypedValue.Integer(value.longValueExact())
        else ObjectValue.Decimal(value)
    }

    private fun roundOrAbsolute(op: String, args: List<ObjectValue>): ObjectValue {
        val first = args.first()
        val value = checkNotNull(number(first))
        return when (op) {
            "abs" -> represent(value.abs(), integer = first is TypedValue.Integer)
            "floor" -> represent(value.setScale(0, RoundingMode.FLOOR), integer = true)
            "ceil" -> represent(value.setScale(0, RoundingMode.CEILING), integer = true)
            else -> {
                val scale = (args.getOrNull(1) as? TypedValue.Integer)?.value?.toInt()
                represent(value.setScale(scale ?: 0, RoundingMode.HALF_UP), integer = scale == null)
            }
        }
    }

    private fun binary(op: String, args: List<ObjectValue>): ObjectValue {
        val a = checkNotNull(number(args[0]))
        val b = checkNotNull(number(args[1]))
        val value = when (op) {
            "add" -> a.add(b)
            "sub" -> a.subtract(b)
            "mul" -> a.multiply(b)
            "div" -> {
                if (b.signum() == 0) throw invalid("Division durch null")
                a.divide(b, DIVISION_SCALE, RoundingMode.HALF_UP)
            }
            else -> error("Operation ohne Typprüfung: $op")
        }
        return represent(value, integer = op != "div" && args.all { it is TypedValue.Integer })
    }

    private fun represent(value: BigDecimal, integer: Boolean): ObjectValue =
        if (integer) TypedValue.Integer(value.longValueExact()) else decimal(value)

    private fun decimal(value: BigDecimal): ObjectValue.Decimal =
        ObjectValue.Decimal(value).also(::checkDigits)

    /** Prüft die Dezimalstellen nach Entfernung bedeutungsloser Dezimalnullen. */
    fun checkDigits(value: ObjectValue?) {
        val fits = when (value) {
            is ObjectValue.Decimal -> value.value.precision() <= MAX_DECIMAL_DIGITS
            is ObjectValue.DecimalList -> value.values.all { it.precision() <= MAX_DECIMAL_DIGITS }
            else -> true
        }
        if (!fits) throw invalid("Dezimalwert überschreitet 38 Stellen")
    }

    private fun number(value: ObjectValue): BigDecimal? = when (value) {
        is TypedValue.Integer -> BigDecimal.valueOf(value.value)
        is ObjectValue.Decimal -> value.value
        else -> null
    }

    private fun invalid(message: String) = BlfException(ErrorCode.EVALUATION_ERROR, message)
}
