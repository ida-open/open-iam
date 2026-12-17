package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.Connection
import java.util.UUID

/**
 * Schreibteil des Löschprotokolls über die Transaktionsverbindung.
 * Kopplung: Eintrag in `tools/repo/coverage/jdbc-ausnahmen.tsv`; die Klasse bleibt ohne Zweig.
 */
internal class JdbcObjectDeletionLogWrites(private val connection: Connection) : ObjectDeletionLogWrites {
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
