package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.OutboxRows
import java.sql.DriverManager
import java.time.ZoneOffset
import java.util.UUID

/** Zugriff der Outbox-Vertragsfälle auf die Zeilen von `blf_outbox` der Datenbank [url] neben dem Port. */
internal class OutboxZeilen(
    private val url: String,
    private val unit: PostgresUnitOfWork,
    private val store: PostgresOutboxStore,
) : OutboxRows {
    override fun entries(tenantId: TenantId): List<OutboxEntry> =
        unit.execute(TransactionScope.Tenant(tenantId)) { store.unsent(it, tenantId, null, Int.MAX_VALUE) }

    override fun carriesContent(tenantId: TenantId, eventId: UUID): Boolean =
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement(
                "SELECT aggregate_id IS NOT NULL OR type IS NOT NULL OR message_key IS NOT NULL OR " +
                    "headers IS NOT NULL OR trace_context IS NOT NULL OR body IS NOT NULL FROM blf_outbox " +
                    "WHERE tenant_id = ? AND event_id = ?",
            ).use { statement ->
                statement.setString(1, tenantId.value)
                statement.setObject(2, eventId)
                statement.executeQuery().use { it.next() && it.getBoolean(1) }
            }
        }

    override fun plantWithoutCauses(tenantId: TenantId, entry: OutboxEntry) {
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement(
                "INSERT INTO blf_outbox (tenant_id, event_id, occurred_at, causes, message_digest) " +
                    "VALUES (?, ?, ?, '{}', ?)",
            ).use { statement ->
                statement.setString(1, tenantId.value)
                statement.setObject(2, entry.eventId)
                statement.setObject(3, entry.occurredAt.atOffset(ZoneOffset.UTC))
                statement.setString(4, entry.messageDigest)
                statement.executeUpdate()
            }
        }
    }
}
