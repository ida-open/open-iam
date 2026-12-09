package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.sql.Connection
import java.sql.ResultSet
import java.util.UUID

/** Schlüssel einer in dieser Transaktion neu geschriebenen Historienzeile. */
internal data class WrittenObjectVersion(
    val tenantId: TenantId,
    val typeId: String,
    val objectId: UUID,
    val version: Long,
)

internal fun Transaction.trackWrittenVersion(instance: ObjectInstance) {
    (this as JdbcTransaction).writtenObjectVersions.add(
        WrittenObjectVersion(instance.tenantId, instance.typeId, instance.id, instance.version),
    )
}

/** Dieselbe Belegablage für registrierte und Legacy-Historien. */
internal object PostgresObjectVersionProvenance {
    fun read(
        connection: Connection,
        history: String,
        tenantId: TenantId,
        objectId: UUID,
        fromVersion: Long,
        throughVersion: Long,
        instance: (ResultSet) -> ObjectInstance,
    ): List<ObjectVersionWithProvenance> {
        val sql = "SELECT * FROM $history WHERE tenant_id = ? AND id = ? AND version BETWEEN ? AND ? ORDER BY version"
        return connection.prepareStatement(sql).use { statement ->
            statement.setString(1, tenantId.value)
            statement.setObject(2, objectId)
            statement.setLong(3, fromVersion)
            statement.setLong(4, throughVersion)
            statement.executeQuery().use { rows ->
                buildList {
                    while (rows.next()) {
                        val provenance = rows.getString("provenance")?.let(ObjectVersionProvenanceJson::decode)
                        add(ObjectVersionWithProvenance(instance(rows), provenance))
                    }
                }
            }
        }
    }

    fun record(
        tx: Transaction, key: WrittenObjectVersion, provenance: ObjectVersionProvenance, history: () -> String,
    ) {
        val connection = tx.jdbc(key.tenantId)
        val writtenVersions = (tx as JdbcTransaction).writtenObjectVersions
        require(key in writtenVersions) { "Die Version wurde in dieser Transaktion noch nicht unbelegt geschrieben" }
        val count = connection.prepareStatement(
            "UPDATE ${history()} SET provenance = ? WHERE tenant_id = ? AND id = ? " +
                "AND version = ? AND provenance IS NULL",
        ).use { statement ->
            statement.bindRecord(1, RecordValue.Json(ObjectVersionProvenanceJson.encode(provenance)))
            statement.setString(2, key.tenantId.value)
            statement.setObject(3, key.objectId)
            statement.setLong(4, key.version)
            statement.executeUpdate()
        }
        check(count == 1) { "Die Historienzeile fehlt oder ist bereits belegt" }
        writtenVersions.remove(key)
    }
}
