package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TenantId
import java.sql.Connection

/**
 * `eraseTenant` des Satzspeichers über die deklarierten Mandantentabellen der Modulressourcen (SPEC-446 Nr. 3 i)).
 * [order] nennt sie so, dass jede Tabelle nach allen steht, die auf sie verweisen.
 * Grenze: Die Zeilen wählt eine Abfrage ohne Sperre unter `READ COMMITTED`. Ändert eine andere Transaktion eine Zeile
 * des Mandanten zwischen Auswahl und Löschen, bleibt sie stehen. Die Zusage zur Reihenfolge gilt deshalb unter den
 * Sperren des Löschlaufs (SPEC-301 Nr. 5 b)), die der Aufrufer hält.
 */
internal class RecordErasure private constructor(internal val order: List<String>) {
    /**
     * Entfernt höchstens [limit] Zeilen von [tenantId] und nennt ihre Zahl; [limit] ist größer als 0. Eine Tabelle
     * kommt erst an die Reihe, wenn jede vor ihr für den Mandanten leer ist. Schlüsselsperren nimmt der Aufruf nicht.
     */
    fun erase(tables: TableErasure, tenantId: TenantId, limit: Int): Int {
        require(limit > 0) { "limit ist nicht größer als 0" }
        var removed = 0
        for (table in order) {
            if (removed == limit) break
            removed += tables.erase(identifier(table), tenantId, limit - removed)
        }
        return removed
    }

    companion object {
        /** Die Adaptertabellen der mandantenbezogenen Urheberträger. */
        fun standCauses(): RecordErasure = RecordErasure(listOf("blf_stand_cause", "blf_stand_cause_setup"))

        /**
         * Die Mandantentabellen unter [tables] (mit `tenant_id`, ohne Präfix `blf_installation_`) in der Reihenfolge
         * ihrer Fremdschlüssel untereinander, bei Gleichstand nach Namen. Ein Verweis auf eine Tabelle außerhalb setzt
         * keine Reihenfolge. Ein Zyklus unter den Verweisen, auch der einer Tabelle auf sich, ist ein Programmfehler
         * (SPEC-446 Nr. 3 i)).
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
                val next = requireNotNull(open.firstOrNull { referencedBy.getValue(it).none(open::contains) }) {
                    "Die deklarierten Verweise der Tabellen ${open.joinToString()} bilden einen Zyklus"
                }
                order += next
                open -= next
            }
            return RecordErasure(order)
        }
    }
}

/** Entfernt in [table] höchstens [limit] Zeilen von [tenantId] und nennt ihre Zahl; [table] ist ein Bezeichner. */
internal fun interface TableErasure {
    fun erase(table: String, tenantId: TenantId, limit: Int): Int
}

/** Löscht über die Transaktionsverbindung; die Zeilen wählt eine Abfrage ohne Sperre. */
internal class JdbcTableErasure(private val connection: Connection) : TableErasure {
    override fun erase(table: String, tenantId: TenantId, limit: Int): Int = connection.prepareStatement(
        "DELETE FROM $table WHERE ctid = ANY(ARRAY(SELECT ctid FROM $table WHERE tenant_id = ? LIMIT ?))",
    ).use {
        it.setString(1, tenantId.value)
        it.setInt(2, limit)
        it.executeUpdate()
    }
}
