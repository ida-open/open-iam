package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.Connection
import java.util.UUID

/**
 * [RecalculationAccess] über die Transaktionsverbindung.
 * Kopplung: Eintrag in `tools/repo/coverage/jdbc-ausnahmen.tsv`; die Klasse bleibt ohne Zweig.
 */
internal class JdbcRecalculationAccess(private val connection: Connection) : RecalculationAccess {
    override val sql: RecordSql = JdbcRecordSql(connection)

    override fun <T> queryObjects(
        sql: String,
        tenantId: TenantId,
        objectIds: List<UUID>,
        read: (RecordRows) -> T,
    ): T = connection.prepareStatement(sql).use { statement ->
        val array = connection.createArrayOf("uuid", objectIds.toTypedArray())
        try {
            statement.setString(1, tenantId.value)
            statement.setArray(2, array)
            statement.executeQuery().use { rows -> read(JdbcRecordRows(rows)) }
        } finally {
            array.free()
        }
    }
}
