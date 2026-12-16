package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Timestamp
import java.sql.Types
import java.time.Instant
import java.time.OffsetDateTime
import java.time.temporal.ChronoUnit
import java.util.UUID

internal fun PreparedStatement.bindRecalculationJson(index: Int, json: String?) = setObject(index, json, Types.OTHER)

/** Liest kanonischen JSON-Text und die Textdarstellung älterer JSONB-Werte. */
internal fun ResultSet.recalculationCauses(): CauseSet {
    val column = findColumn("causes")
    return readRecalculationCauses(getString(column), metaData.getColumnTypeName(column))
}

internal fun RecordRows.recalculationCauses(): CauseSet {
    val column = index("causes")
    return readRecalculationCauses(checkNotNull(text(column)), metadata.type(column))
}

private fun readRecalculationCauses(text: String, storageType: String): CauseSet {
    if (storageType == "text") {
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

internal fun PreparedStatement.bindRecalculationInstant(index: Int, remainderIndex: Int, value: Instant?) {
    setTimestamp(index, recalculationTimestamp(value))
    setInt(remainderIndex, recalculationRemainder(value))
}

internal fun recalculationTimestamp(value: Instant?): Timestamp? =
    value?.truncatedTo(ChronoUnit.MICROS)?.let(Timestamp::from)

internal fun recalculationRemainder(value: Instant?): Int = (value?.nano ?: 0) % NANOS_PER_MICROSECOND

/** Bei Bestandszeilen ohne Submikrosekundenrest liefert `getLong` bei SQL-NULL den Wert 0. */
internal fun ResultSet.recalculationInstant(column: String): Instant? =
    getTimestamp(column)?.toInstant()?.plusNanos(getLong("${column}_submicro"))

internal fun RecordRows.recalculationText(column: String): String = checkNotNull(text(index(column)))

internal fun RecordRows.recalculationUuid(column: String): UUID? = value(index(column), UUID::class.java)

internal fun RecordRows.recalculationLong(column: String): Long = integer(index(column)) ?: 0L

internal fun RecordRows.recalculationInstant(column: String): Instant? =
    value(index(column), OffsetDateTime::class.java)?.toInstant()?.plusNanos(recalculationLong("${column}_submicro"))
