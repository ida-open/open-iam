package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.OffsetDateTime
import java.util.UUID

internal class JdbcOutboxReadAccess(
    private val connection: Connection,
    private val maxFetchSize: Int,
) : OutboxReadAccess {
    override fun <T> unsentFromStart(tenantId: TenantId, limit: Int, consume: (OutboxPendingCursor) -> T): T =
        query(UNSENT_FROM_START, { bindPage(tenantId, limit) }, consume)

    override fun <T> unsentAfter(
        tenantId: TenantId,
        after: OutboxPosition,
        limit: Int,
        consume: (OutboxPendingCursor) -> T,
    ): T = query(UNSENT_AFTER, {
        bindPage(tenantId, limit)
        bindInstant(2, after.occurredAt)
        setObject(4, after.eventId)
    }, consume)

    override fun <T> unhandled(tenantId: TenantId, limit: Int, consume: (OutboxPendingCursor) -> T): T =
        query(UNHANDLED, { bindPage(tenantId, limit) }, consume)

    override fun <T> trace(tenantId: TenantId, eventId: UUID, consume: (OutboxTraceCursor) -> T): T =
        query(TRACE, {
            bindTenant(tenantId)
            setObject(2, eventId)
        }, consume)

    private fun PreparedStatement.bindPage(tenantId: TenantId, limit: Int) {
        fetchSize = minOf(limit, maxFetchSize)
        bindTenant(tenantId)
    }

    private fun PreparedStatement.bindTenant(tenantId: TenantId) = setString(1, tenantId.value)

    private fun <T> query(sql: String, bind: PreparedStatement.() -> Unit, consume: (JdbcOutboxCursor) -> T): T =
        connection.prepareStatement(sql).use { statement ->
            statement.bind()
            statement.executeQuery().use { rows -> consume(JdbcOutboxCursor(rows)) }
        }

    private companion object {
        const val PENDING_ROWS =
            "SELECT event_id, aggregate_id, occurred_at, occurred_at_submicro, type, message_key, headers, " +
                "trace_context, body, message_digest, causes, handled_at, handled_at_submicro FROM blf_outbox " +
                "WHERE tenant_id = ? AND sent_at IS NULL AND aggregate_id IS NOT NULL"
        const val UNSENT_FROM_START = "$PENDING_ROWS ORDER BY $OUTBOX_EVENT_ORDER"
        const val UNSENT_AFTER = "$PENDING_ROWS AND ($OUTBOX_EVENT_ORDER) > (?, ?, ?) ORDER BY $OUTBOX_EVENT_ORDER"
        const val UNHANDLED = "$PENDING_ROWS AND handled_at IS NULL ORDER BY $OUTBOX_EVENT_ORDER"
        const val TRACE =
            "SELECT occurred_at, occurred_at_submicro, causes, sent_at, sent_at_submicro, message_digest " +
                "FROM blf_outbox WHERE tenant_id = ? AND event_id = ?"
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
