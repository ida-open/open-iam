package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.sql.Connection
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
class PostgresOutboxStore : OutboxStore {
    private val reader = OutboxReader { tx, tenantId -> JdbcOutboxReadAccess(tx.jdbc(tenantId), MAX_FETCH_SIZE) }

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
        mark(tx.jdbc(tenantId), tenantId, eventId, handledAt,
            "UPDATE blf_outbox SET handled_at = ?, handled_at_submicro = ? " +
                "WHERE tenant_id = ? AND event_id = ? AND handled_at IS NULL AND sent_at IS NULL",
        )

    override fun markSent(tx: Transaction, tenantId: TenantId, eventId: UUID, sentAt: Instant): Boolean =
        mark(tx.jdbc(tenantId), tenantId, eventId, sentAt,
            "UPDATE blf_outbox SET sent_at = ?, sent_at_submicro = ?, " +
                "handled_at = NULL, handled_at_submicro = NULL, aggregate_id = NULL, " +
                "type = NULL, message_key = NULL, headers = NULL, trace_context = NULL, body = NULL " +
                "WHERE tenant_id = ? AND event_id = ? AND sent_at IS NULL",
        )

    override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID): OutboxTrace? =
        reader.trace(tx, tenantId, eventId)

    override fun purgeSent(tx: Transaction, tenantId: TenantId, sentUntil: Instant, limit: Int): Int =
        deleteBatch(
            tx.jdbc(tenantId), tenantId, limit,
            "AND sent_at IS NOT NULL AND ($SENT_ORDER) <= (?, ?) ORDER BY $SENT_ORDER, event_id",
        ) {
            it.bindInstant(2, sentUntil)
            it.setInt(4, limit)
        }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        deleteBatch(tx.jdbc(tenantId), tenantId, limit, "ORDER BY $EVENT_ORDER") { it.setInt(2, limit) }

    private fun mark(connection: Connection, tenantId: TenantId, eventId: UUID, at: Instant, sql: String): Boolean =
        connection.prepareStatement(sql).use { statement ->
            statement.bindInstant(1, at)
            statement.setString(3, tenantId.value)
            statement.setObject(4, eventId)
            statement.executeUpdate() == 1
        }

    private fun deleteBatch(
        connection: Connection,
        tenantId: TenantId,
        limit: Int,
        selection: String,
        bind: (PreparedStatement) -> Unit,
    ): Int {
        require(limit > 0) { "limit muss positiv sein" }
        return connection.prepareStatement(
            "WITH batch AS MATERIALIZED (" +
                "SELECT tenant_id, event_id FROM blf_outbox WHERE tenant_id = ? $selection LIMIT ? FOR UPDATE" +
                ") DELETE FROM blf_outbox WHERE (tenant_id, event_id) IN (SELECT tenant_id, event_id FROM batch)",
        ).use { statement ->
            statement.setString(1, tenantId.value)
            bind(statement)
            statement.executeUpdate()
        }
    }

    private companion object {
        const val MAX_FETCH_SIZE = 128
        const val EVENT_ORDER = OUTBOX_EVENT_ORDER
        const val SENT_ORDER = "sent_at, COALESCE(sent_at_submicro, 0)"
    }
}
