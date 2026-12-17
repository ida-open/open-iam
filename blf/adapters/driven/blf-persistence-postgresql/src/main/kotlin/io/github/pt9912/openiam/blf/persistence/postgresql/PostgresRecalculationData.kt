package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.Timestamp
import java.time.Instant
import java.time.OffsetDateTime
import java.time.temporal.ChronoUnit
import java.util.UUID

/** Liest kanonischen JSON-Text und die Textdarstellung älterer JSONB-Werte. */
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

internal fun recalculationTimestamp(value: Instant?): Timestamp? =
    value?.truncatedTo(ChronoUnit.MICROS)?.let(Timestamp::from)

internal fun recalculationRemainder(value: Instant?): Int = (value?.nano ?: 0) % NANOS_PER_MICROSECOND

internal fun RecordRows.recalculationText(column: String): String = checkNotNull(text(index(column)))

internal fun RecordRows.recalculationUuid(column: String): UUID? = value(index(column), UUID::class.java)

internal fun RecordRows.recalculationLong(column: String): Long = integer(index(column)) ?: 0L

/** Bei Bestandszeilen ohne Submikrosekundenrest gilt der Rest 0. */
internal fun RecordRows.recalculationInstant(column: String): Instant? =
    value(index(column), OffsetDateTime::class.java)?.toInstant()?.plusNanos(recalculationLong("${column}_submicro"))
