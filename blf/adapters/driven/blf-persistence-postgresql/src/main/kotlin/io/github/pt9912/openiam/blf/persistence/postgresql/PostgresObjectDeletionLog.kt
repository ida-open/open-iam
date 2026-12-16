package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ObjectStoreDeletions
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.sql.Connection
import java.time.OffsetDateTime
import java.util.UUID

/** Der erste Eintrag und seine Archivbestätigung bleiben für seinen fachlichen Schlüssel erhalten. */
internal class PostgresObjectDeletionLog(
    private val openLog: (Transaction, TenantId) -> ObjectDeletionLogAccess =
        { tx, tenantId -> JdbcObjectDeletionLogAccess(tx.jdbc(tenantId)) },
) : ObjectStoreDeletions {
    override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
        val database = openLog(tx, tenantId)
        if (entry.tenantId != tenantId) throw ScopeViolation()
        val key = entry.objectId?.toString().orEmpty()
        database.record(tenantId, key, entry.objectId, entry.deletedAt.postgresTimestamp())
    }

    override fun pendingDeletions(tx: Transaction, tenantId: TenantId, limit: Int): List<DeletionEntry> =
        openLog(tx, tenantId).pending(tenantId, limit).map { row ->
            val deletedAt = row.deletedAt.utcMicros.toInstant().plusNanos(row.deletedAt.submicroNanos)
            DeletionEntry(tenantId, row.objectId, deletedAt)
        }

    override fun confirmArchived(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
        val database = openLog(tx, tenantId)
        if (entry.tenantId != tenantId) throw ScopeViolation()
        database.confirm(tenantId, entry.objectId?.toString().orEmpty())
    }
}

internal data class PendingDeletionRow(val objectId: UUID?, val deletedAt: PostgresTimestamp)

internal interface ObjectDeletionLogAccess {
    fun record(tenantId: TenantId, key: String, objectId: UUID?, deletedAt: PostgresTimestamp)

    fun pending(tenantId: TenantId, limit: Int): List<PendingDeletionRow>

    fun confirm(tenantId: TenantId, key: String)
}

private class JdbcObjectDeletionLogAccess(private val connection: Connection) : ObjectDeletionLogAccess {
    override fun record(tenantId: TenantId, key: String, objectId: UUID?, deletedAt: PostgresTimestamp) {
        connection.prepareStatement(
            "INSERT INTO blf_deletion_log " +
                "(tenant_id, entry_key, object_id, deleted_at, deleted_at_submicro, archived) " +
                "VALUES (?, ?, ?, ?, ?, FALSE) ON CONFLICT (tenant_id, entry_key) DO NOTHING",
        ).use {
            it.setString(1, tenantId.value)
            it.setString(2, key)
            it.setObject(3, objectId)
            it.setObject(4, deletedAt.utcMicros)
            it.setLong(5, deletedAt.submicroNanos)
            it.executeUpdate()
        }
    }

    override fun pending(tenantId: TenantId, limit: Int): List<PendingDeletionRow> =
        connection.prepareStatement(
            "SELECT object_id, deleted_at, deleted_at_submicro FROM blf_deletion_log " +
                "WHERE tenant_id = ? AND NOT archived " +
                "ORDER BY deleted_at, COALESCE(deleted_at_submicro, 0), object_id NULLS FIRST LIMIT ?",
        ).use {
            it.setString(1, tenantId.value)
            it.setInt(2, limit)
            it.executeQuery().use { rows ->
                buildList {
                    while (rows.next()) {
                        val deletedAt = PostgresTimestamp(
                            rows.getObject(2, OffsetDateTime::class.java), rows.getLong(3),
                        )
                        add(PendingDeletionRow(rows.getObject(1, UUID::class.java), deletedAt))
                    }
                }
            }
        }

    override fun confirm(tenantId: TenantId, key: String) {
        connection.prepareStatement(
            "UPDATE blf_deletion_log SET archived = TRUE WHERE tenant_id = ? AND entry_key = ? AND NOT archived",
        ).use {
            it.setString(1, tenantId.value)
            it.setString(2, key)
            it.executeUpdate()
        }
    }
}
