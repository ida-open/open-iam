package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.RecalculationStoreStands
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import java.sql.Connection
import java.util.UUID

internal class PostgresRecalculationStands(
    private val openAccess: (Transaction, TenantId) -> RecalculationStandAccess =
        { tx, tenant -> JdbcRecalculationStandAccess(tx.jdbc(tenant)) },
) : RecalculationStoreStands {
    override fun completedSequences(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        packageId: String,
    ): Map<String, Long> = buildMap {
        openAccess(tx, tenantId).read(RecalculationStandKey(tenantId, objectId, packageId)) { attribute, sequence ->
            put(attribute, sequence)
        }
    }

    override fun recordCompletedSequence(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        packageId: String,
        attributes: Set<String>,
        sequence: Long,
    ) {
        val access = openAccess(tx, tenantId)
        if (attributes.isEmpty()) return
        val updated = access.record(RecalculationStandKey(tenantId, objectId, packageId), attributes, sequence)
        if (updated != attributes.size) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
    }
}

internal data class RecalculationStandKey(val tenantId: TenantId, val objectId: UUID, val packageId: String)

internal interface RecalculationStandAccess {
    fun read(key: RecalculationStandKey, accept: (String, Long) -> Unit)
    fun record(key: RecalculationStandKey, attributes: Set<String>, sequence: Long): Int
}

private class JdbcRecalculationStandAccess(private val connection: Connection) : RecalculationStandAccess {
    override fun read(key: RecalculationStandKey, accept: (String, Long) -> Unit) {
        connection.prepareStatement(
            "SELECT attribute_id, sequence FROM blf_recalculation_stand " +
                "WHERE tenant_id = ? AND object_id = ? AND package_id = ?",
        ).use {
            it.setString(1, key.tenantId.value)
            it.setObject(2, key.objectId)
            it.setString(3, key.packageId)
            it.executeQuery().use { rows -> while (rows.next()) accept(rows.getString(1), rows.getLong(2)) }
        }
    }

    override fun record(key: RecalculationStandKey, attributes: Set<String>, sequence: Long): Int =
        connection.prepareStatement(
            """
            WITH proposed AS (
                SELECT ?::text AS tenant_id, ?::uuid AS object_id, ?::text AS package_id,
                    ?::bigint AS sequence, unnest(?::text[]) AS attribute_id
            )
            INSERT INTO blf_recalculation_stand (tenant_id, object_id, package_id, attribute_id, sequence)
            SELECT tenant_id, object_id, package_id, attribute_id, sequence FROM proposed
            WHERE NOT EXISTS (
                SELECT 1 FROM proposed
                JOIN blf_recalculation_stand AS persisted USING (tenant_id, object_id, package_id, attribute_id)
                WHERE persisted.sequence > proposed.sequence
            )
            ON CONFLICT (tenant_id, object_id, package_id, attribute_id) DO UPDATE SET sequence = excluded.sequence
            WHERE blf_recalculation_stand.sequence <= excluded.sequence
            """.trimIndent(),
        ).use {
            it.setString(1, key.tenantId.value)
            it.setObject(2, key.objectId)
            it.setString(3, key.packageId)
            it.setLong(4, sequence)
            val array = connection.createArrayOf("text", attributes.toTypedArray())
            try {
                it.setArray(5, array)
                it.executeUpdate()
            } finally {
                array.free()
            }
        }
}

/** Nach erfolgreicher Löschung der gesperrten Objektzeile entfernt dieselbe Transaktion ihre Marker. */
internal fun Connection.removeRecalculationStands(tenantId: TenantId, objectId: UUID) {
    prepareStatement("DELETE FROM blf_recalculation_stand WHERE tenant_id = ? AND object_id = ?").use {
        it.setString(1, tenantId.value)
        it.setObject(2, objectId)
        it.executeUpdate()
    }
}
