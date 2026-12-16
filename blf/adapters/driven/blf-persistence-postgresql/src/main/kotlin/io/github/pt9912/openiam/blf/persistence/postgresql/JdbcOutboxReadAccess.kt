package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.Connection
import java.sql.ResultSet
import java.time.OffsetDateTime
import java.util.UUID

internal class JdbcOutboxReadAccess(
    private val connection: Connection,
    private val maxFetchSize: Int,
) : OutboxReadAccess {
    override fun <T> pending(
        tenantId: TenantId,
        after: OutboxPosition?,
        limit: Int,
        onlyUnhandled: Boolean,
        consume: (OutboxPendingCursor) -> T,
    ): T {
        val handled = if (onlyUnhandled) "AND handled_at IS NULL" else ""
        val cursor = if (after != null) "AND ($OUTBOX_EVENT_ORDER) > (?, ?, ?)" else ""
        return connection.prepareStatement(
            "SELECT event_id, aggregate_id, occurred_at, occurred_at_submicro, type, message_key, headers, " +
                "trace_context, body, message_digest, causes, handled_at, handled_at_submicro FROM blf_outbox " +
                "WHERE tenant_id = ? AND sent_at IS NULL AND aggregate_id IS NOT NULL $handled $cursor " +
                "ORDER BY $OUTBOX_EVENT_ORDER",
        ).use { statement ->
            statement.fetchSize = minOf(limit, maxFetchSize)
            statement.setString(1, tenantId.value)
            if (after != null) {
                statement.bindInstant(2, after.occurredAt)
                statement.setObject(4, after.eventId)
            }
            statement.executeQuery().use { rows -> consume(JdbcOutboxCursor(rows)) }
        }
    }

    override fun <T> trace(tenantId: TenantId, eventId: UUID, consume: (OutboxTraceCursor) -> T): T =
        connection.prepareStatement(
            "SELECT occurred_at, occurred_at_submicro, causes, sent_at, sent_at_submicro, message_digest " +
                "FROM blf_outbox WHERE tenant_id = ? AND event_id = ?",
        ).use { statement ->
            statement.setString(1, tenantId.value)
            statement.setObject(2, eventId)
            statement.executeQuery().use { rows -> consume(JdbcOutboxCursor(rows)) }
        }
}

private class JdbcOutboxCursor(private val rows: ResultSet) : OutboxPendingCursor, OutboxTraceCursor {
    override fun next() = rows.next()

    override val eventId: UUID get() = rows.getObject("event_id", UUID::class.java)
    override val aggregateId: UUID get() = rows.getObject("aggregate_id", UUID::class.java)
    override val occurredAt: PostgresTimestamp? get() = timestamp("occurred_at")
    override val type: String get() = rows.getString("type")
    override val key: String get() = rows.getString("message_key")
    override val traceContext: String? get() = rows.getString("trace_context")
    override val messageDigest: String get() = rows.getString("message_digest")
    override val optionalMessageDigest: String? get() = rows.getString("message_digest")
    override val handledAt: PostgresTimestamp? get() = timestamp("handled_at")
    override val sentAt: PostgresTimestamp? get() = timestamp("sent_at")

    override val causes: OutboxCauseValue
        get() = OutboxCauseValue(rows.getString("causes"), isTextColumn("causes"))

    override val headers: OutboxHeaderValue
        get() {
            val text = rows.getString("headers")
            val bytea = rows.metaData.getColumnTypeName(rows.findColumn("body")) == "bytea"
            return OutboxHeaderValue(text, bytea && isTextColumn("headers"))
        }

    override val body: OutboxBodyValue
        get() = when (val encoded = rows.getObject("body")) {
            is ByteArray -> OutboxBodyValue.Bytes(encoded)
            is String -> OutboxBodyValue.Base64Url(encoded)
            else -> error("Outbox-Inhalt hat keinen gültigen Spaltentyp")
        }

    private fun timestamp(column: String): PostgresTimestamp? =
        rows.getObject(column, OffsetDateTime::class.java)?.let { time ->
            PostgresTimestamp(time, rows.getLong("${column}_submicro"))
        }

    private fun isTextColumn(column: String) = rows.metaData.getColumnTypeName(rows.findColumn(column)) == "text"
}
