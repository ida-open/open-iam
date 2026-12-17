package io.github.pt9912.openiam.blf.persistence.postgresql

import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

internal data class PostgresTimestamp(val utcMicros: OffsetDateTime, val submicroNanos: Long)

internal fun Instant.postgresTimestamp() = PostgresTimestamp(
    truncatedTo(ChronoUnit.MICROS).atOffset(ZoneOffset.UTC),
    (nano % NANOS_PER_MICROSECOND).toLong(),
)
