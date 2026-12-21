package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.RecordValue

/** Objekt- und Historienzeilen des alten Layouts vor Einführung der Urheberträger. Nur im Testquellsatz. */
object HistoricalFixtureObjects {
    fun insert(tx: Transaction, instance: ObjectInstance, snapshots: Collection<SchemaSnapshot>) {
        val layout = RegisteredObjectLayout(snapshots.single { it.typeId == instance.typeId })
        val database = JdbcRecordSql(tx.jdbc(instance.tenantId))
        val columns = listOf("tenant_id", "id", "schema_version", "version") + layout.valueColumns
        val placeholders = columns.joinToString { "?" }
        val key = listOf(instance.tenantId.value, instance.id, instance.schemaVersion, instance.version)
        database.update("INSERT INTO ${layout.table} (${columns.joinToString()}) VALUES ($placeholders)",
            key + layout.parameters(instance))
        val state = instance.properties.mapValues { objectHistoryValue(it.value) }
        database.update("INSERT INTO ${layout.history} (tenant_id, id, schema_version, version, state) VALUES (?, ?, ?, ?, ?)",
            key + recordParameter(RecordValue.Json(recordJson(state))))
    }
}
