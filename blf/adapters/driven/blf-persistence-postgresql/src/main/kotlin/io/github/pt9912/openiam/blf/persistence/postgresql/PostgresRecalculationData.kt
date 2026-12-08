package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Timestamp
import java.sql.Types
import java.time.Instant
import java.time.temporal.ChronoUnit

internal fun PreparedStatement.bindRecalculationJson(index: Int, json: String?) = setObject(index, json, Types.OTHER)

/** Liest kanonischen JSON-Text und die Textdarstellung älterer JSONB-Werte. */
internal fun ResultSet.recalculationCauses(): CauseSet {
    val column = findColumn("causes")
    val text = getString(column)
    if (metaData.getColumnTypeName(column) == "text") {
        try {
            return CauseSetCodec.read(text)
        } catch (_: BlfException) {
            // Der Typwechsel von JSONB bewahrt die Textdarstellung des JSONB-Werts.
        }
    }
    val canonical = try {
        CanonicalJson.write(JsonReader.read(text))
    } catch (_: IllegalArgumentException) {
        throw BlfException(ErrorCode.CAUSES_MISSING, "kein gültiges CauseSet")
    }
    // Der CauseSet-Codec liest Steuerzeichen als Unicode-Escapes.
    val encoded = JSON_ESCAPE.replace(canonical) { match -> CAUSE_ESCAPES[match.value] ?: match.value }
    return CauseSetCodec.read(encoded)
}

private val JSON_ESCAPE = Regex("""\\(?:\\|["bfnrt])""")
private val CAUSE_ESCAPES = mapOf(
    "\\b" to "\\u0008", "\\f" to "\\u000c", "\\n" to "\\u000a", "\\r" to "\\u000d", "\\t" to "\\u0009",
)

private const val PSEUDONYM_FORM = "pseudonymForm"

internal fun PreparedStatement.bindRecalculationInstant(index: Int, remainderIndex: Int, value: Instant?) {
    setTimestamp(index, value?.truncatedTo(ChronoUnit.MICROS)?.let(Timestamp::from))
    setInt(remainderIndex, recalculationRemainder(value))
}

internal fun recalculationRemainder(value: Instant?): Int = (value?.nano ?: 0) % NANOS_PER_MICROSECOND

/** Bei Bestandszeilen ohne Submikrosekundenrest liefert `getLong` bei SQL-NULL den Wert 0. */
internal fun ResultSet.recalculationInstant(column: String): Instant? =
    getTimestamp(column)?.toInstant()?.plusNanos(getLong("${column}_submicro"))

internal fun recalculationBaseline(value: TypedValue?): String? = value?.let {
    CanonicalJson.write(
        when (it) {
            is TypedValue.Bool -> it.value
            is TypedValue.Integer -> it.value
            is TypedValue.Text -> it.value
            is PseudonymizedValue -> mapOf(PSEUDONYM_FORM to it.form)
            UndeterminedValue, is RecordValue -> throw IllegalArgumentException("Der Ausgangswert muss bestimmt sein")
        },
    )
}

internal fun readRecalculationBaseline(text: String?): TypedValue? = text?.let {
    when (val value = JsonReader.read(it)) {
        is Boolean -> TypedValue.Bool(value)
        is Long -> TypedValue.Integer(value)
        is String -> TypedValue.Text(value)
        is Map<*, *> -> {
            val form = value[PSEUDONYM_FORM] as? String
            check(value.size == 1 && form != null) { "Ungültige Form des Ausgangswerts der Neuberechnung" }
            PseudonymizedValue(form)
        }
        else -> error("Unerwarteter Typ für Ausgangswert der Neuberechnung")
    }
}
