package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows

/**
 * Ein Speicher mit Modulressourcen bedient im Mandantenpfad allein deren Tabellen (SPEC-446 Nr. 2), auf dem DDL
 * `referenzschema` mit den Kopien der Modulressourcen unter `ddl/referenzschema/module/`. Der an `blf-security`
 * gebundene Speicher weist jede Operation auf `blf_allowlist` (deklariert von `blf-catalog`) und auf `blf_outbox`
 * (Grundschema des Adapters) mit einer `IllegalArgumentException` ab, die keine [ScopeViolation] ist (Nr. 3 h)); beide
 * Tabellen liegen in der Datenbank, und der Speicher ohne Modulressourcen erreicht sie. Die Zeile von A in
 * `blf_allowlist` liest der an `blf-catalog` gebundene Speicher danach unverändert.
 */
internal class SatzspeicherTabellen(private val unit: PostgresUnitOfWork, module: ClassLoader) {
    private val a = ContractTenants.A
    private val katalog = PostgresRecordStore(module, listOf("blf-catalog"))
    private val sicherheit = PostgresRecordStore(module, listOf("blf-security"))
    private val ohneModule = PostgresRecordStore()
    private val key = listOf(TypedValue.Integer(1L))
    private val row = Record(mapOf("version" to TypedValue.Integer(1L), "entries" to TypedValue.Text("a")))
    private val query = RecordQuery(limit = 10)

    fun pruefen() {
        inTenant { katalog.insert(it, a, ALLOWLIST, row) }
        assertEquals(row, inTenant { ohneModule.get(it, a, ALLOWLIST, key, LockMode.NONE) })
        assertEquals(0L, inTenant { ohneModule.count(it, a, OUTBOX, query) })
        for (table in listOf(ALLOWLIST, OUTBOX)) {
            for ((name, operation) in operationen(table)) {
                val failure = assertThrows(IllegalArgumentException::class.java, { inTenant { operation(it) } }) {
                    "$name auf $table über blf-security"
                }
                assertFalse(failure is ScopeViolation, "$name auf $table ist eine Frage der Deklaration")
            }
        }
        assertEquals(row, inTenant { katalog.get(it, a, ALLOWLIST, key, LockMode.NONE) })
        assertEquals(1L, inTenant { katalog.count(it, a, ALLOWLIST, query) })
    }

    private fun operationen(table: String): Map<String, (Transaction) -> Any?> {
        val store: RecordStore = sicherheit
        val changes = Record(mapOf("entries" to TypedValue.Text("b")))
        val other = Record(mapOf("version" to TypedValue.Integer(2L), "entries" to TypedValue.Text("c")))
        return mapOf(
            "get" to { tx -> store.get(tx, a, table, key, LockMode.NONE) },
            "insert" to { tx -> store.insert(tx, a, table, other) },
            "insertIfAbsent" to { tx -> store.insertIfAbsent(tx, a, table, other) },
            "update" to { tx -> store.update(tx, a, table, key, row, changes) },
            "delete" to { tx -> store.delete(tx, a, table, key, row) },
            "find" to { tx -> store.find(tx, a, table, query) },
            "count" to { tx -> store.count(tx, a, table, query) },
        )
    }

    private fun <T> inTenant(work: (Transaction) -> T): T = unit.execute(TransactionScope.Tenant(a), work)

    private companion object {
        const val ALLOWLIST = "blf_allowlist"
        const val OUTBOX = "blf_outbox"
    }
}
