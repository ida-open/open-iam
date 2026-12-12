package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.Connection

/**
 * `eraseTenant` des Satzspeichers über die deklarierten Mandantentabellen der Modulressourcen (SPEC-446 Nr. 3 i)).
 * [order] nennt sie so, dass jede Tabelle nach allen steht, die auf sie verweisen; ohne Reihenfolge ist es `null`.
 */
internal class RecordErasure private constructor(internal val order: List<String>?) {
    /**
     * Entfernt höchstens [limit] Zeilen von [tenantId] und nennt ihre Zahl. Eine Tabelle kommt erst an die Reihe, wenn
     * jede vor ihr für den Mandanten leer ist. Ein Zyklus unter den deklarierten Verweisen ist ein Programmfehler.
     */
    fun erase(connection: Connection, tenantId: TenantId, limit: Int): Int {
        require(limit >= 0) { "limit unter 0" }
        val tables = checkNotNull(order) { "RecordStore.eraseTenant: die deklarierten Verweise bilden einen Zyklus" }
        var removed = 0
        for (table in tables) {
            if (removed == limit) break
            val name = identifier(table)
            val sql = "DELETE FROM $name WHERE ctid = ANY(ARRAY(SELECT ctid FROM $name WHERE tenant_id = ? LIMIT ?))"
            removed += connection.prepareStatement(sql).use {
                it.setString(1, tenantId.value)
                it.setInt(2, limit - removed)
                it.executeUpdate()
            }
        }
        return removed
    }

    companion object {
        /**
         * Die Mandantentabellen unter [tables] (mit `tenant_id`, ohne Präfix `blf_installation_`) in der Reihenfolge
         * ihrer Fremdschlüssel untereinander, bei Gleichstand nach Namen. Ein Verweis auf eine Tabelle außerhalb setzt
         * keine Reihenfolge.
         */
        fun of(tables: Map<String, SchemaTable>): RecordErasure {
            val scoped = tables.filter { (name, table) ->
                !name.startsWith(INSTALLATION_TABLE_PREFIX) && "tenant_id" in table.columns
            }
            val referencedBy = scoped.keys.associateWith { target ->
                scoped.filterValues { table ->
                    table.constraints.any { it is SchemaConstraint.ForeignKey && it.table == target }
                }.keys
            }
            val open = scoped.keys.toSortedSet()
            val order = ArrayList<String>()
            while (open.isNotEmpty()) {
                val next = open.firstOrNull { referencedBy.getValue(it).none(open::contains) }
                    ?: return RecordErasure(null)
                order += next
                open -= next
            }
            return RecordErasure(order)
        }
    }
}
