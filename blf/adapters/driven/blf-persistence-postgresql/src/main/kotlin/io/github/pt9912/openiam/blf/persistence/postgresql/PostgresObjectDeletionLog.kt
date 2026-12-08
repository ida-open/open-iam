package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ObjectStoreDeletions
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.time.OffsetDateTime
import java.util.UUID

/** Der erste Eintrag und seine Archivbestätigung bleiben für seinen fachlichen Schlüssel erhalten. */
internal class PostgresObjectDeletionLog : ObjectStoreDeletions {
    override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
        val connection = tx.jdbc(tenantId)
        if (entry.tenantId != tenantId) throw ScopeViolation()
        connection.prepareStatement(
            "INSERT INTO blf_deletion_log (tenant_id, entry_key, object_id, deleted_at, deleted_at_submicro, archived) " +
                "VALUES (?, ?, ?, ?, ?, FALSE) ON CONFLICT (tenant_id, entry_key) DO NOTHING",
        ).use {
            it.setString(1, tenantId.value)
            it.setString(2, entry.objectId?.toString().orEmpty())
            it.setObject(3, entry.objectId)
            it.bindRecord(4, RecordValue.DateTime(entry.deletedAt))
            it.setLong(5, (entry.deletedAt.nano % NANOS_PER_MICROSECOND).toLong())
            it.executeUpdate()
        }
    }

    override fun pendingDeletions(tx: Transaction, tenantId: TenantId, limit: Int): List<DeletionEntry> =
        tx.jdbc(tenantId).prepareStatement(
            "SELECT object_id, deleted_at, deleted_at_submicro FROM blf_deletion_log WHERE tenant_id = ? AND NOT archived " +
                "ORDER BY deleted_at, COALESCE(deleted_at_submicro, 0), object_id NULLS FIRST LIMIT ?",
        ).use {
            it.setString(1, tenantId.value)
            it.setInt(2, limit)
            it.executeQuery().use { rows ->
                buildList {
                    while (rows.next()) {
                        val deletedAt = rows.getObject(2, OffsetDateTime::class.java).toInstant().plusNanos(rows.getLong(3))
                        add(DeletionEntry(tenantId, rows.getObject(1, UUID::class.java), deletedAt))
                    }
                }
            }
        }

    override fun confirmArchived(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
        val connection = tx.jdbc(tenantId)
        if (entry.tenantId != tenantId) throw ScopeViolation()
        connection.prepareStatement(
            "UPDATE blf_deletion_log SET archived = TRUE WHERE tenant_id = ? AND entry_key = ? AND NOT archived",
        ).use {
            it.setString(1, tenantId.value)
            it.setString(2, entry.objectId?.toString().orEmpty())
            it.executeUpdate()
        }
    }

    private companion object {
        const val NANOS_PER_MICROSECOND = 1000
    }
}
