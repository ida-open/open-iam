package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.TenantId
import java.util.UUID

/** Bestimmt Typ und beteiligte Arten ausschließlich anhand der installierten Layouts und der Zeilen des Mandanten. */
internal class ReplayCatalogReader(private val database: RecordSql) {
    fun typeOf(tenantId: TenantId, objectId: UUID): String? =
        objectType(inventory(), tenantId, objectId, lock = false)

    fun locked(tenantId: TenantId, objectId: UUID): ReplaySubject? {
        val installed = inventory()
        val type = objectType(installed, tenantId, objectId, lock = true) ?: return null
        val relations = installed.relations.filterValues { table ->
            val sql = "SELECT 1 FROM $table WHERE tenant_id = ? AND (source_id = ? OR target_id = ?) LIMIT 1"
            database.query(sql, listOf(tenantId.value, objectId, objectId), RecordRows::next)
        }
        return ReplaySubject(type, relations.keys)
    }

    private fun objectType(
        inventory: PostgresReplayInventory, tenantId: TenantId, objectId: UUID, lock: Boolean,
    ): String? {
        val suffix = if (lock) " FOR UPDATE" else ""
        val found = inventory.objects.filterValues { table ->
            val sql = "SELECT 1 FROM $table WHERE tenant_id = ? AND id = ?$suffix"
            database.query(sql, listOf(tenantId.value, objectId), RecordRows::next)
        }
        check(found.size <= 1) { "Objektkennung ist im Mandanten mehrdeutig" }
        return found.keys.singleOrNull()
    }

    internal fun inventory(): PostgresReplayInventory = database.query(READ_INVENTORY, emptyList()) { rows ->
        if (!rows.next()) invalidReplayCatalog()
        val installed = PostgresReplayInventory.parse(rows.text(1) ?: invalidReplayCatalog())
        if (installed.digest != rows.text(2) || rows.next()) invalidReplayCatalog()
        installed
    }

    companion object {
        const val READ_INVENTORY = "SELECT manifest, digest FROM blf_installation_replay_catalog WHERE singleton"
    }
}
