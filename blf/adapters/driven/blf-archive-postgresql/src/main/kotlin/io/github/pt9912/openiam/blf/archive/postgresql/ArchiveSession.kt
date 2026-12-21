package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.SecretValue
import io.github.pt9912.openiam.blf.api.TenantId
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.Properties
import java.util.UUID

internal interface ArchiveWrites {
    fun appendDeletion(write: ArchiveDeletionWrite)
    fun appendMark(write: ArchiveMarkWrite)
    fun purgeMarks(tenantId: TenantId)
}

internal interface ArchiveRecords : ArchiveWrites {
    fun readDeletions(query: ArchiveDeletionQuery): List<ArchiveDeletionRow>
    fun readMarks(query: ArchiveMarkQuery): List<ArchiveMarkRow>
    fun hasDeletions(tenantId: TenantId): Boolean
}

internal interface ArchiveSession : ArchiveRecords, AutoCloseable {
    fun begin()
    fun commit()
    fun rollback()
    fun isArchiveDatabase(): Boolean
    fun checkDeletionTable()
    fun checkMarkTable()
}

internal fun interface ArchiveSessions {
    fun open(login: ArchiveLogin): ArchiveSession
}

internal data class ArchiveLogin(
    val url: String,
    val credential: SecretValue.ClientCredentials,
    val connectTimeout: Duration,
    val statementTimeout: Duration,
    val sslMode: String,
)

internal data class ArchiveDeletionWrite(
    val entry: DeletionEntry,
    val key: String,
    val deletedAt: ArchiveTimestamp,
    val recordedAt: ArchiveTimestamp,
)

internal data class ArchiveMarkWrite(val entry: MarkEntry, val digest: String, val recordedAt: ArchiveTimestamp)

internal data class ArchiveDeletionQuery(
    val tenantId: TenantId,
    val since: ArchiveTimestamp?,
    val after: ArchiveDeletionPosition?,
    val fetch: Long,
)

internal data class ArchiveDeletionPosition(val deletedAt: ArchiveTimestamp, val key: String)

internal data class ArchiveMarkQuery(
    val tenantId: TenantId,
    val category: MarkCategory,
    val after: ArchiveMarkPosition?,
    val fetch: Long,
)

internal data class ArchiveMarkPosition(val markId: String, val op: String, val digest: String)

internal data class ArchiveDeletionRow(val objectId: UUID?, val deletedAt: ArchiveTimestamp)

internal data class ArchiveMarkRow(
    val markId: String,
    val op: MarkOp,
    val payload: String?,
    val recordedAt: ArchiveTimestamp,
)

/** Zeitwert mit PostgreSQL-Mikrosekunden und getrenntem Nanosekundenrest. */
internal data class ArchiveTimestamp(val micros: OffsetDateTime, val remainder: Long) {
    fun instant(): Instant = micros.toInstant().plusNanos(remainder)

    companion object {
        private const val NANOS_PER_MICROSECOND = 1_000L

        fun from(value: Instant): ArchiveTimestamp = ArchiveTimestamp(
            value.truncatedTo(ChronoUnit.MICROS).atOffset(ZoneOffset.UTC),
            value.nano % NANOS_PER_MICROSECOND,
        )
    }
}

/** pgJDBC erhält die Zeitbudgets je Transportphase und den Namensprüfmodus aus dem Verbindungsauftrag. */
internal fun ArchiveLogin.jdbcProperties(token: String): Properties = Properties().apply {
    val connect = connectTimeout.toMillis()
    val statement = statementTimeout.toMillis()
    setProperty("user", credential.clientId)
    setProperty("password", credential.clientSecret)
    setProperty("sslmode", sslMode)
    setProperty("sslfactory", ArchiveJdbcSocketFactory::class.java.name)
    setProperty("sslfactoryarg", token)
    setProperty("loginTimeout", (connect / MILLIS_PER_SECOND.toDouble()).toString())
    setProperty("connectTimeout", ceilSeconds(connect).toString())
    setProperty("sslResponseTimeout", connect.toString())
    setProperty("socketTimeout", ceilSeconds(maxOf(connect, statement) + MILLIS_PER_SECOND).toString())
    setProperty("options", "-c statement_timeout=$statement")
}

private fun ceilSeconds(millis: Long) = (millis + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND

private const val MILLIS_PER_SECOND = 1000L
