package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.temporal.ChronoUnit
import java.util.UUID

/**
 * Werte des Doubles von `RecordStore` je Spaltentyp (SPEC-446 Nr. 3 c), f), j)): Typprüfung, Speicherform und Ordnung.
 * Gespeichert wird `datetime` in Mikrosekunden, `decimal` auf der Skala der Spalte und `json` als kanonischer Text mit
 * Zahlen ohne nachlaufende Nullen. Geordnet wird `text` nach Codepunkten, `uuid` als vorzeichenlose Folge der 16 Bytes
 * und `json` als Wert: `null`, Zeichenkette, Zahl, Wahrheitswert, Liste, Objekt; Listen nach Länge, dann je Element,
 * Objekte nach Zahl der Paare, dann je Paar mit dem kürzeren Schlüssel zuerst.
 */
internal class RecordValues(private val defect: Defect?) {
    /** Die Speicherform von [value] in [column]; ein Wert falschen Typs ist ein Programmfehler (SPEC-446 Nr. 3 h)). */
    fun stored(column: RecordColumn, value: RecordValue?): RecordValue? {
        if (value == null) return null
        require(kind(value) == column.type) { "Werttyp ${kind(value)} passt nicht zur Spalte ${column.type}" }
        return when (value) {
            is RecordValue.DateTime -> if (defect == Defect.RECORD_DATETIME_NANOS) value else micros(value)
            is RecordValue.Decimal -> decimal(column, value)
            is RecordValue.Json -> RecordValue.Json(canonical(JsonReader.read(value.value)))
            else -> value
        }
    }

    /**
     * Wie [stored], dazu `max_length` (SPEC-470 Nr. 4): Ein längerer Wert ist ein Programmfehler ohne
     * `RecordViolation`. Gezählt werden Zeichen, nicht UTF-16-Einheiten.
     */
    fun written(name: String, column: RecordColumn, value: RecordValue?): RecordValue? {
        val stored = stored(column, value)
        val limit = column.maxLength ?: return stored
        if (stored !is TypedValue.Text || defect == Defect.RECORD_MAX_LENGTH_NOT_ENFORCED) return stored
        val text = stored.value
        val length = if (defect == Defect.RECORD_MAX_LENGTH_UTF16) text.length else text.codePointCount(0, text.length)
        val over = if (defect == Defect.RECORD_MAX_LENGTH_EXCLUSIVE) length >= limit else length > limit
        require(!over) { "Wert der Spalte $name ist länger als max_length $limit" }
        return stored
    }

    private fun micros(value: RecordValue.DateTime) = RecordValue.DateTime(value.value.truncatedTo(ChronoUnit.MICROS))

    private fun decimal(column: RecordColumn, value: RecordValue.Decimal): RecordValue.Decimal {
        val scaled = runCatching { value.value.setScale(column.scale!!, RoundingMode.UNNECESSARY) }.getOrNull()
        require(scaled != null && scaled.precision() <= column.precision!!) { "Wert passt nicht zur Dezimalspalte" }
        return RecordValue.Decimal(scaled)
    }

    /** Ordnung zweier Speicherformen desselben Spaltentyps. */
    fun compare(left: RecordValue, right: RecordValue): Int = when {
        left is TypedValue.Text && right is TypedValue.Text -> text(left.value, right.value)
        left is TypedValue.Integer && right is TypedValue.Integer -> integer(left.value, right.value)
        left is RecordValue.Uuid && right is RecordValue.Uuid -> uuid(left.value, right.value)
        left is RecordValue.DateTime && right is RecordValue.DateTime -> left.value.compareTo(right.value)
        left is RecordValue.Json && right is RecordValue.Json -> json(left.value, right.value)
        else -> throw IllegalArgumentException("Werte ohne gemeinsame Ordnung: $left, $right")
    }

    private fun integer(left: Long, right: Long): Int =
        if (defect == Defect.RECORD_INTEGER_ORDER_AS_TEXT) {
            left.toString().compareTo(right.toString())
        } else {
            left.compareTo(right)
        }

    private fun uuid(left: UUID, right: UUID): Int {
        if (defect == Defect.RECORD_UUID_SIGNED) return left.compareTo(right)
        val high = java.lang.Long.compareUnsigned(left.mostSignificantBits, right.mostSignificantBits)
        return if (high != 0) high else java.lang.Long.compareUnsigned(left.leastSignificantBits, right.leastSignificantBits)
    }

    private fun json(left: String, right: String): Int =
        if (defect == Defect.RECORD_JSON_ORDER_AS_TEXT) {
            left.compareTo(right)
        } else {
            json(JsonReader.read(left), JsonReader.read(right))
        }

    private fun text(left: String, right: String): Int {
        if (defect == Defect.RECORD_TEXT_ORDER_CASELESS) {
            val caseless = left.lowercase().compareTo(right.lowercase())
            if (caseless != 0) return caseless
        }
        return codePoints(left, right)
    }

    private fun json(left: Any?, right: Any?): Int {
        val rank = rank(left).compareTo(rank(right))
        if (rank != 0) return rank
        return when (left) {
            null -> 0
            is String -> codePoints(left, right as String)
            is Boolean -> left.compareTo(right as Boolean)
            is List<*> -> list(left, right as List<*>)
            is Map<*, *> -> objects(left, right as Map<*, *>)
            else -> number(left).compareTo(number(right))
        }
    }

    private fun list(left: List<*>, right: List<*>): Int {
        if (left.size != right.size) return left.size.compareTo(right.size)
        return left.indices.firstNotNullOfOrNull { json(left[it], right[it]).takeIf { order -> order != 0 } } ?: 0
    }

    private fun objects(left: Map<*, *>, right: Map<*, *>): Int {
        if (left.size != right.size) return left.size.compareTo(right.size)
        val keyOrder = compareBy<String>({ it.toByteArray(Charsets.UTF_8).size }, { it })
        val leftKeys = left.keys.map { it as String }.sortedWith(keyOrder)
        val rightKeys = right.keys.map { it as String }.sortedWith(keyOrder)
        for (index in leftKeys.indices) {
            val key = keyOrder.compare(leftKeys[index], rightKeys[index])
            if (key != 0) return key
        }
        return leftKeys.firstNotNullOfOrNull { json(left[it], right[it]).takeIf { order -> order != 0 } } ?: 0
    }

    private fun rank(value: Any?): Int = when (value) {
        null -> 0
        is String -> 1
        is Boolean -> 3
        is List<*> -> 4
        is Map<*, *> -> 5
        else -> 2
    }

    private fun number(value: Any?): BigDecimal = when (value) {
        is BigDecimal -> value
        is Long -> BigDecimal.valueOf(value)
        else -> throw IllegalArgumentException("kein Wert des JSON: $value")
    }

    companion object {
        fun kind(value: RecordValue): RecordColumnType = when (value) {
            is TypedValue.Text -> RecordColumnType.TEXT
            is TypedValue.Integer -> RecordColumnType.BIGINTEGER
            is TypedValue.Bool -> RecordColumnType.BOOLEAN
            is RecordValue.Decimal -> RecordColumnType.DECIMAL
            is RecordValue.Date -> RecordColumnType.DATE
            is RecordValue.DateTime -> RecordColumnType.DATETIME
            is RecordValue.Uuid -> RecordColumnType.UUID
            is RecordValue.Json -> RecordColumnType.JSON
            else -> throw IllegalArgumentException("Wert hat keine Speicherform des RecordStore")
        }

        private fun codePoints(left: String, right: String): Int {
            var i = 0
            var j = 0
            while (i < left.length && j < right.length) {
                val a = left.codePointAt(i)
                val b = right.codePointAt(j)
                if (a != b) return a.compareTo(b)
                i += Character.charCount(a)
                j += Character.charCount(b)
            }
            return (left.length - i).compareTo(right.length - j)
        }

        /** Kanonischer Text mit Schlüsseln aufsteigend und Zahlen ohne nachlaufende Nullen. */
        private fun canonical(value: Any?): String = when (value) {
            is Map<*, *> -> value.entries.sortedBy { it.key as String }.joinToString(",", "{", "}") {
                "${CanonicalJson.write(it.key)}:${canonical(it.value)}"
            }
            is List<*> -> value.joinToString(",", "[", "]", transform = ::canonical)
            is BigDecimal -> value.stripTrailingZeros().toPlainString()
            else -> CanonicalJson.write(value)
        }
    }
}
