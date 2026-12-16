package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.Connection
import java.sql.PreparedStatement

internal class JdbcArchiveWrites(
    private val connection: Connection,
    private val deletions: String,
    private val marks: String,
) : ArchiveWrites {
    override fun appendDeletion(write: ArchiveDeletionWrite) = update(
        "INSERT INTO $deletions (tenant_id, entry_key, object_id, " +
            "deleted_at, deleted_at_submicro, recorded_at, recorded_at_submicro) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?) ON CONFLICT (tenant_id, entry_key) DO NOTHING",
    ) { statement ->
        statement.setString(1, write.entry.tenantId.value)
        statement.setString(2, write.key)
        statement.setObject(3, write.entry.objectId)
        statement.timestamp(4, write.deletedAt)
        statement.timestamp(6, write.recordedAt)
    }

    override fun appendMark(write: ArchiveMarkWrite) = update(
        "INSERT INTO $marks (tenant_id, category, mark_id, op, payload_digest, payload, " +
            "recorded_at, recorded_at_submicro) VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
            "ON CONFLICT (tenant_id, category, mark_id, op, payload_digest) DO NOTHING",
    ) { statement ->
        statement.setString(1, write.entry.tenantId.value)
        statement.setString(2, write.entry.category.name)
        statement.setString(3, write.entry.markId)
        statement.setString(4, write.entry.op.name)
        statement.setString(5, write.digest)
        statement.setString(6, write.entry.payload)
        statement.timestamp(7, write.recordedAt)
    }

    override fun purgeMarks(tenantId: TenantId) = update("DELETE FROM $marks WHERE tenant_id COLLATE \"C\" = ?") {
        it.setString(1, tenantId.value)
    }

    private fun update(sql: String, bind: (PreparedStatement) -> Unit) {
        connection.prepareStatement(sql).use { statement ->
            bind(statement)
            statement.executeUpdate()
        }
    }
}
