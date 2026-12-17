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
    ): List<ObjectVersionWithProvenance> =
        read(ProvenanceQuery(history, tenantId, objectId, fromVersion, throughVersion)) { query, collect ->
            val sql = "SELECT * FROM ${query.history} WHERE tenant_id = ? AND id = ? " +
                "AND version BETWEEN ? AND ? ORDER BY version"
            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, query.tenantId.value)
                statement.setObject(2, query.objectId)
                statement.setLong(3, query.fromVersion)
                statement.setLong(4, query.throughVersion)
                statement.executeQuery().use { rows ->
                    while (rows.next()) collect(rows.getString("provenance")) { instance(rows) }
                }
            }
        }

    fun read(query: ProvenanceQuery, access: ProvenanceReadAccess): List<ObjectVersionWithProvenance> =
        buildList {
            access.read(query) { encoded, instance ->
                val provenance = encoded?.let(ObjectVersionProvenanceJson::decode)
                add(ObjectVersionWithProvenance(instance(), provenance))
            }
        }

    fun record(
        tx: Transaction, key: WrittenObjectVersion, provenance: ObjectVersionProvenance, history: () -> String,
    ) {
        val connection = tx.jdbc(key.tenantId)
        val writtenVersions = (tx as JdbcTransaction).writtenObjectVersions
        record(key, provenance, history, writtenVersions) { request ->
            connection.prepareStatement(
                "UPDATE ${request.history} SET provenance = ? WHERE tenant_id = ? AND id = ? " +
                    "AND version = ? AND provenance IS NULL",
            ).use { statement ->
                statement.bindRecord(1, RecordValue.Json(request.encoded))
                statement.setString(2, request.key.tenantId.value)
                statement.setObject(3, request.key.objectId)
                statement.setLong(4, request.key.version)
                statement.executeUpdate()
            }
        }
    }

    fun record(
        key: WrittenObjectVersion,
        provenance: ObjectVersionProvenance,
        history: () -> String,
        writtenVersions: MutableSet<WrittenObjectVersion>,
        access: ProvenanceWriteAccess,
    ) {
        require(key in writtenVersions) { "Die Version wurde in dieser Transaktion noch nicht unbelegt geschrieben" }
        val count = access.write(ProvenanceWrite(history(), key, ObjectVersionProvenanceJson.encode(provenance)))
        check(count == 1) { "Die Historienzeile fehlt oder ist bereits belegt" }
        writtenVersions.remove(key)
    }
}

internal data class ProvenanceQuery(
    val history: String,
    val tenantId: TenantId,
    val objectId: UUID,
    val fromVersion: Long,
    val throughVersion: Long,
)

internal data class ProvenanceWrite(val history: String, val key: WrittenObjectVersion, val encoded: String)

internal fun interface ProvenanceReadAccess {
    fun read(query: ProvenanceQuery, collect: (String?, () -> ObjectInstance) -> Unit)
}

internal fun interface ProvenanceWriteAccess {
    fun write(request: ProvenanceWrite): Int
}
