package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue

/** Zeichenindizes, Suche und Ordnung für Textausdrücke nach SPEC-460 Nr. 6 und 8. */
object TextExpressions {
    val operations: Map<String, IntRange> = mapOf(
        "length" to 1..1,
        "substring" to 2..3,
        "contains" to 2..2,
        "startsWith" to 2..2,
        "endsWith" to 2..2,
    )

    fun resultType(op: String, args: List<DataType>, fail: (String, String) -> Nothing): DataType {
        if (args.size !in operations.getValue(op)) fail(".args", "falsche Zahl")
        args.forEachIndexed { index, actual ->
            val expected = if (op == "substring" && index > 0) DataType.INTEGER else DataType.TEXT
            if (actual != expected) fail(".args[$index]", "erwartet $expected")
        }
        return when (op) {
            "length" -> DataType.INTEGER
            "substring" -> DataType.TEXT
            else -> DataType.BOOLEAN
        }
    }

    /** Auswertung nicht fehlender und bereits typgeprüfter Argumente. */
    fun evaluate(op: String, args: List<ObjectValue>): TypedValue {
        val value = text(args[0])
        return when (op) {
            "length" -> TypedValue.Integer(value.codePointCount(0, value.length).toLong())
            "substring" -> TypedValue.Text(substring(value, args))
            "contains" -> TypedValue.Bool(value.contains(text(args[1])))
            "startsWith" -> TypedValue.Bool(value.startsWith(text(args[1])))
            "endsWith" -> TypedValue.Bool(value.endsWith(text(args[1])))
            else -> error("Operation ohne Typprüfung: $op")
        }
    }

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
}
