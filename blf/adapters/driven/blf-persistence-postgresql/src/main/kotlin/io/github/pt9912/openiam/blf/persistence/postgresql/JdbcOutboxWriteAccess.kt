package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.Connection
import java.sql.PreparedStatement
import java.time.Instant
import java.util.UUID

internal class JdbcOutboxWriteAccess(private val connection: Connection, private val tenantId: TenantId) :
    OutboxWriteAccess {
    override fun markHandled(eventId: UUID, handledAt: Instant): Int = mark(MARK_HANDLED, eventId, handledAt)

    override fun markSent(eventId: UUID, sentAt: Instant): Int = mark(MARK_SENT, eventId, sentAt)

    override fun purgeSent(sentUntil: Instant, limit: Int): Int = execute(PURGE_SENT) {
        setString(1, tenantId.value)
        bindInstant(2, sentUntil)
        setInt(4, limit)
    }

    override fun eraseTenant(limit: Int): Int = execute(ERASE_TENANT) {
        setString(1, tenantId.value)
        setInt(2, limit)
    }

    private fun mark(sql: String, eventId: UUID, at: Instant): Int = execute(sql) {
        bindInstant(1, at)
        setString(3, tenantId.value)
        setObject(4, eventId)
    }

    private fun execute(sql: String, bind: PreparedStatement.() -> Unit): Int =
        connection.prepareStatement(sql).use { statement ->
            statement.bind()
            statement.executeUpdate()
        }

    private companion object {
        const val MARK_HANDLED = "UPDATE blf_outbox SET handled_at = ?, handled_at_submicro = ? " +
            "WHERE tenant_id = ? AND event_id = ? AND handled_at IS NULL AND sent_at IS NULL"
        const val MARK_SENT = "UPDATE blf_outbox SET sent_at = ?, sent_at_submicro = ?, " +
            "handled_at = NULL, handled_at_submicro = NULL, aggregate_id = NULL, " +
            "type = NULL, message_key = NULL, headers = NULL, trace_context = NULL, body = NULL " +
            "WHERE tenant_id = ? AND event_id = ? AND sent_at IS NULL"
        const val BATCH = "WITH batch AS MATERIALIZED (SELECT tenant_id, event_id FROM blf_outbox WHERE tenant_id = ?"
        const val DELETE = " LIMIT ? FOR UPDATE) DELETE FROM blf_outbox " +
            "WHERE (tenant_id, event_id) IN (SELECT tenant_id, event_id FROM batch)"
        const val PURGE_SENT = "$BATCH AND sent_at IS NOT NULL AND ($OUTBOX_SENT_ORDER) <= (?, ?) " +
            "ORDER BY $OUTBOX_SENT_ORDER, event_id$DELETE"
        const val ERASE_TENANT = "$BATCH ORDER BY $OUTBOX_EVENT_ORDER$DELETE"
    }
}
