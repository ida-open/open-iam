package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.sql.PreparedStatement
import java.sql.Types
import java.time.Instant
import java.util.Base64
import java.util.UUID

internal const val NANOS_PER_MICROSECOND = 1_000
internal const val OUTBOX_EVENT_ORDER = "occurred_at, COALESCE(occurred_at_submicro, 0), event_id"

internal fun PreparedStatement.bindInstant(start: Int, instant: Instant) {
    val timestamp = instant.postgresTimestamp()
    setObject(start, timestamp.utcMicros)
    setLong(start + 1, timestamp.submicroNanos)
}

/** Outbox nach SPEC-441 Nr. 5. Der erste bestätigte Versand löscht den Nutzinhalt in derselben Zeile. */
class PostgresOutboxStore internal constructor(
    private val reader: OutboxReader,
    private val writer: OutboxWriter,
) : OutboxStore {
    constructor() : this(
        OutboxReader { tx, tenantId -> JdbcOutboxReadAccess(tx.jdbc(tenantId), MAX_FETCH_SIZE) },
        OutboxWriter { tx, tenantId -> JdbcOutboxWriteAccess(tx.jdbc(tenantId), tenantId) },
    )

    override fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
        tx.jdbc(tenantId).prepareStatement(
            "INSERT INTO blf_outbox (tenant_id, event_id, aggregate_id, occurred_at, occurred_at_submicro, type, " +
                "message_key, headers, trace_context, body, message_digest, causes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
        ).use { statement ->
            statement.setString(1, tenantId.value)
            statement.setObject(2, entry.eventId)
            statement.setObject(3, entry.aggregateId)
            statement.bindInstant(4, entry.occurredAt)
            statement.setString(6, entry.type)
            statement.setString(7, entry.key)
            val legacyBytes = statement.parameterMetaData.getParameterTypeName(10) == "bytea"
            val headers = CanonicalJson.write(entry.headers)
            // Im bytea-Schema kennzeichnet der Zeilenumbruch die JSON-Form des Headers.
            statement.setObject(8, if (legacyBytes) "\n$headers" else headers, Types.OTHER)
            val trace = entry.traceContext?.let {
                CanonicalJson.write(mapOf("traceparent" to it.traceparent, "tracestate" to it.tracestate))
            }
            statement.setObject(9, trace, Types.OTHER)
            if (legacyBytes) {
                statement.setBytes(10, entry.body)
            } else {
                statement.setString(10, Base64.getUrlEncoder().withoutPadding().encodeToString(entry.body))
            }
            statement.setString(11, entry.messageDigest)
            statement.setObject(12, CauseSetCodec.write(entry.causes), Types.OTHER)
            messmarke(PostgresMarke.OUTBOX_INSERT) { statement.executeUpdate() }
        }
    }

    override fun unsent(tx: Transaction, tenantId: TenantId, after: OutboxPosition?, limit: Int): List<OutboxEntry> =
        reader.unsent(tx, tenantId, after, limit)

    override fun unhandled(tx: Transaction, tenantId: TenantId, limit: Int): List<OutboxEntry> =
        reader.unhandled(tx, tenantId, limit)

    override fun markHandled(tx: Transaction, tenantId: TenantId, eventId: UUID, handledAt: Instant): Boolean =
        writer.markHandled(tx, tenantId, eventId, handledAt)

    override fun markSent(tx: Transaction, tenantId: TenantId, eventId: UUID, sentAt: Instant): Boolean =
        writer.markSent(tx, tenantId, eventId, sentAt)

    override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID): OutboxTrace? =
        reader.trace(tx, tenantId, eventId)

    override fun purgeSent(tx: Transaction, tenantId: TenantId, sentUntil: Instant, limit: Int): Int =
        writer.purgeSent(tx, tenantId, sentUntil, limit)

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        writer.eraseTenant(tx, tenantId, limit)

    private companion object {
        const val MAX_FETCH_SIZE = 128
        // Die JVM-Felder der beiden Sortierkonstanten gehören zur Abgleichsbasis des Stores.
        const val EVENT_ORDER = OUTBOX_EVENT_ORDER
        const val SENT_ORDER = OUTBOX_SENT_ORDER
    }
}
