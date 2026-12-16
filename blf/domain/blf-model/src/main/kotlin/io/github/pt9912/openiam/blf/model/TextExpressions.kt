package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import java.math.BigDecimal
import java.time.format.DateTimeFormatterBuilder
import java.util.Locale

/** Textausdrücke und kanonische Skalartextform nach SPEC-460 Nr. 4, 6 und 8. */
object TextExpressions {
    private val dateTime = DateTimeFormatterBuilder().appendInstant(6).toFormatter()

    val operations: Map<String, IntRange> = mapOf(
        "concat" to 2..Int.MAX_VALUE,
        "trim" to 1..1,
        "lower" to 1..1,
        "upper" to 1..1,
        "length" to 1..1,
        "substring" to 2..3,
        "contains" to 2..2,
        "startsWith" to 2..2,
        "endsWith" to 2..2,
        "replaceLiteral" to 3..3,
        "toText" to 1..1,
    )

    fun resultType(op: String, args: List<DataType>, fail: (String, String) -> Nothing): DataType {
        if (args.size !in operations.getValue(op)) fail(".args", "falsche Zahl")
        if (op == "toText") {
            if (args.single() == DataType.LIST) fail(".args[0]", "toText verlangt einen Skalarwert")
            return DataType.TEXT
        }
        args.forEachIndexed { index, actual ->
            val expected = if (op == "substring" && index > 0) DataType.INTEGER else DataType.TEXT
            if (actual != expected) fail(".args[$index]", "erwartet $expected")
        }
        return when (op) {
            "length" -> DataType.INTEGER
            "concat", "trim", "lower", "upper", "substring", "replaceLiteral" -> DataType.TEXT
            else -> DataType.BOOLEAN
        }
    }

    /** Auswertung typgeprüfter Argumente mit der Wertgrenze des aufrufenden Auswerters. */
    fun evaluate(op: String, args: List<ObjectValue>, checkValueBytes: (Long) -> Unit): TypedValue {
        if (op == "toText") return TypedValue.Text(scalarText(args.single(), checkValueBytes))
        val value = text(args[0])
        return when (op) {
            "concat" -> {
                val parts = args.map(::text)
                checkValueBytes(parts.sumOf(::utf8Bytes))
                TypedValue.Text(parts.joinToString(""))
            }
            "lower" -> TypedValue.Text(value.lowercase(Locale.ROOT))
            "upper" -> TypedValue.Text(value.uppercase(Locale.ROOT))
            "trim" -> TypedValue.Text(trim(value))
            "length" -> TypedValue.Integer(value.codePointCount(0, value.length).toLong())
            "substring" -> TypedValue.Text(substring(value, args))
            "contains" -> TypedValue.Bool(value.contains(text(args[1])))
            "startsWith" -> TypedValue.Bool(value.startsWith(text(args[1])))
            "endsWith" -> TypedValue.Bool(value.endsWith(text(args[1])))
            "replaceLiteral" -> TypedValue.Text(replace(value, text(args[1]), text(args[2]), checkValueBytes))
            else -> error("Operation ohne Typprüfung: $op")
        }
    }

    private fun replace(value: String, search: String, replacement: String, checkValueBytes: (Long) -> Unit): String {
        if (search.isEmpty()) throw BlfException(ErrorCode.EVALUATION_ERROR, "Leerer Suchtext")
        val delta = utf8Bytes(replacement) - utf8Bytes(search)
        if (delta > 0) {
            var bytes = utf8Bytes(value)
            var offset = value.indexOf(search)
            while (offset >= 0) {
                bytes += delta
                checkValueBytes(bytes)
                offset = value.indexOf(search, offset + search.length)
            }
        }
        return value.replace(search, replacement)
    }

    private fun scalarText(value: ObjectValue, checkValueBytes: (Long) -> Unit): String = when (value) {
        is TypedValue.Text -> value.value
        is TypedValue.Bool -> value.value.toString()
        is TypedValue.Integer -> value.value.toString()
        is ObjectValue.Decimal -> decimalText(value.value, checkValueBytes)
        is ObjectValue.Date -> value.value.toString()
        is ObjectValue.DateTime -> dateTime.format(value.value)
        else -> throw BlfException(ErrorCode.EVALUATION_ERROR, "toText verlangt einen Skalarwert")
    }

    /** Prüft die Bytezahl des ASCII-Dezimaltexts vor seiner Expansion. */
    private fun decimalText(value: BigDecimal, checkValueBytes: (Long) -> Unit): String {
        val normalized = try {
            value.stripTrailingZeros()
        } catch (_: ArithmeticException) {
            throw BlfException(ErrorCode.EVALUATION_ERROR, "Dezimalwert liegt außerhalb der Textform")
        }
        val digits = normalized.precision().toLong()
        val scale = normalized.scale().toLong()
        val length = when {
            scale <= 0 -> digits - scale
            digits > scale -> digits + 1
            else -> scale + 2
        }
        checkValueBytes(length + if (normalized.signum() < 0) 1 else 0)
        return normalized.toPlainString()
    }

    private fun trim(value: String): String {
        var start = 0
        var end = value.length
        while (start < end && isWhiteSpace(value.codePointAt(start))) {
            start += Character.charCount(value.codePointAt(start))
        }
        while (end > start && isWhiteSpace(value.codePointBefore(end))) {
            end -= Character.charCount(value.codePointBefore(end))
        }
        return value.substring(start, end)
    }

    /** Unicode-Eigenschaft `White_Space` (PropList.txt). */
    private fun isWhiteSpace(codePoint: Int): Boolean =
        codePoint in 0x09..0x0D || codePoint == 0x20 || codePoint == 0x85 || codePoint == 0xA0 ||
            codePoint == 0x1680 || codePoint in 0x2000..0x200A || codePoint == 0x2028 || codePoint == 0x2029 ||
            codePoint == 0x202F || codePoint == 0x205F || codePoint == 0x3000

    private fun substring(value: String, args: List<ObjectValue>): String {
        val start = (args[1] as TypedValue.Integer).value
        val length = value.codePointCount(0, value.length).toLong()
        val end = (args.getOrNull(2) as TypedValue.Integer?)?.value
        if (start < 0 || (end != null && end < start)) {
            throw BlfException(ErrorCode.EVALUATION_ERROR, "Ungültiges Zeichenintervall")
        }
        val from = value.offsetByCodePoints(0, start.coerceAtMost(length).toInt())
        val until = value.offsetByCodePoints(0, (end ?: length).coerceAtMost(length).toInt())
        return value.substring(from, until)
    }

    fun compare(left: String, right: String): Int {
        val a = left.codePoints().iterator()
        val b = right.codePoints().iterator()
        while (a.hasNext() && b.hasNext()) {
            val order = a.nextInt().compareTo(b.nextInt())
            if (order != 0) return order
        }
        return a.hasNext().compareTo(b.hasNext())
    }

    private fun text(value: ObjectValue): String = (value as TypedValue.Text).value

    private fun utf8Bytes(value: String): Long = value.toByteArray(Charsets.UTF_8).size.toLong()
}
