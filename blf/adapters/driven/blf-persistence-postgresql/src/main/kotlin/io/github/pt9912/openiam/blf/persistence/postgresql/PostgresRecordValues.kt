package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.math.BigDecimal
import java.math.RoundingMode
import java.sql.PreparedStatement
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.UUID

/** Physische Spaltenform, gegen die jede RecordStore-Bindung geprüft wird. */
internal class RecordColumn(private val type: String, private val precision: Int, private val scale: Int) {
    fun check(value: RecordValue?) {
        if (value == null) return
        require(type == valueKind(value)) { "Werttyp passt nicht zur Spalte" }
        if (value is RecordValue.Decimal && precision > 0) {
            val scaled = runCatching { value.value.setScale(scale, RoundingMode.UNNECESSARY) }.getOrNull()
            require(scaled != null && scaled.precision() <= precision) { "Wert passt nicht zur Dezimalspalte" }
        }
    }

    fun read(rows: RecordRows, index: Int): RecordValue? = when (type) {
        TEXT -> valueOrNull(rows.text(index)) { TypedValue.Text(it) }
        BOOLEAN -> valueOrNull(rows.boolean(index)) { TypedValue.Bool(it) }
        INTEGER -> valueOrNull(rows.integer(index)) { TypedValue.Integer(it) }
        DECIMAL -> valueOrNull(rows.decimal(index)) { RecordValue.Decimal(it) }
        DATE -> valueOrNull(rows.value(index, LocalDate::class.java)) { RecordValue.Date(it) }
        DATE_TIME -> valueOrNull(rows.value(index, OffsetDateTime::class.java)) {
            RecordValue.DateTime(it.toInstant())
        }
        UUID_TYPE -> valueOrNull(rows.value(index, UUID::class.java)) { RecordValue.Uuid(it) }
        JSON -> valueOrNull(rows.text(index)) { RecordValue.Json(canonicalRecordJson(it)) }
        else -> error("Spaltenart $type hat keine RecordStore-Speicherform")
    }

    private inline fun <T : Any> valueOrNull(value: T?, convert: (T) -> RecordValue): RecordValue? =
        value?.let(convert)

    companion object {
        private const val TEXT = "text"
        private const val BOOLEAN = "bool"
        private const val INTEGER = "int8"
        private const val DECIMAL = "numeric"
        private const val DATE = "date"
        private const val DATE_TIME = "timestamptz"
        private const val UUID_TYPE = "uuid"
        private const val JSON = "jsonb"

        fun columns(sql: RecordSql, table: String): Map<String, RecordColumn> =
            sql.query("SELECT * FROM ${identifier(table)} WHERE FALSE", emptyList()) { rows ->
                val metadata = rows.metadata
                (1..metadata.count).associate { index ->
                    val type = postgresType(metadata.type(index))
                    val column = if (type == DECIMAL) {
                        RecordColumn(type, metadata.precision(index), metadata.scale(index))
                    } else {
                        RecordColumn(type, 0, 0)
                    }
                    metadata.name(index) to column
                }
            }

        /** PostgreSQL-Katalogformen für deklarierte Spalten und bestehende kompatible Tabellen. */
        private fun postgresType(name: String): String = when (name) {
            "varchar", "bpchar" -> TEXT
            "int2", "int4" -> INTEGER
            else -> name
        }

        fun valueKind(value: RecordValue): String = when (value) {
            is TypedValue.Text -> TEXT
            is TypedValue.Bool -> BOOLEAN
            is TypedValue.Integer -> INTEGER
            is RecordValue.Decimal -> DECIMAL
            is RecordValue.Date -> DATE
            is RecordValue.DateTime -> DATE_TIME
            is RecordValue.Uuid -> UUID_TYPE
            is RecordValue.Json -> JSON
            else -> throw IllegalArgumentException("Wert hat keine RecordStore-Speicherform")
        }
    }
}

internal fun PreparedStatement.bindRecord(index: Int, value: RecordValue?) =
    bindRecordParameter(index, recordParameter(value))

internal fun recordParameter(value: RecordValue?): Any? = when (value) {
    null -> null
    is TypedValue.Text -> value.value
    is TypedValue.Bool -> value.value
    is TypedValue.Integer -> value.value
    is RecordValue.Decimal -> value.value
    is RecordValue.Date -> value.value
    is RecordValue.DateTime -> recordMicros(value).atOffset(ZoneOffset.UTC)
    is RecordValue.Uuid -> value.value
    is RecordValue.Json -> RecordJsonParameter(canonicalRecordJson(value.value))
    else -> throw IllegalArgumentException("Wert hat keine RecordStore-Speicherform")
}

private fun recordMicros(value: RecordValue.DateTime) = value.value.truncatedTo(ChronoUnit.MICROS)

/** Kanonische JSON-Form für exakte Dezimalwerte des PostgreSQL-RecordStore. */
private fun canonicalRecordJson(text: String): String = recordJson(JsonReader.read(text))

internal fun recordJson(value: Any?): String = when (value) {
    is Map<*, *> -> value.entries.sortedBy { it.key as String }.joinToString(",", "{", "}") {
        "${CanonicalJson.write(it.key)}:${recordJson(it.value)}"
    }
    is List<*> -> value.joinToString(",", "[", "]", transform = ::recordJson)
    is BigDecimal -> canonicalNumber(value)
    is Long -> canonicalNumber(BigDecimal.valueOf(value))
    else -> CanonicalJson.write(value)
}

private fun canonicalNumber(value: BigDecimal): String {
    val normalized = value.stripTrailingZeros()
    require(normalized.precision().toLong() - normalized.scale() <= MAX_JSON_INTEGRAL_DIGITS &&
        normalized.scale() <= MAX_JSON_FRACTIONAL_DIGITS) { "JSON-Zahl liegt außerhalb der PostgreSQL-Speicherform" }
    return normalized.toPlainString()
}

private const val MAX_JSON_INTEGRAL_DIGITS = 131_072
private const val MAX_JSON_FRACTIONAL_DIGITS = 16_383

internal fun recordLockValue(value: RecordValue): List<String> = listOf(RecordColumn.valueKind(value), when (value) {
    is TypedValue.Text -> value.value
    is TypedValue.Bool -> value.value.toString()
    is TypedValue.Integer -> value.value.toString()
    is RecordValue.Decimal -> value.value.stripTrailingZeros().toString()
    is RecordValue.Date -> value.value.toString()
    is RecordValue.DateTime -> recordMicros(value).toString()
    is RecordValue.Uuid -> value.value.toString()
    is RecordValue.Json -> canonicalRecordJson(value.value)
    else -> throw IllegalArgumentException("Wert hat keine RecordStore-Speicherform")
})
