package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows

/**
 * Ein Speicher mit Modulressourcen bedient im Mandantenpfad allein deren Tabellen (SPEC-446 Nr. 2), auf dem DDL
 * `referenzschema` mit den Kopien der Modulressourcen unter `ddl/referenzschema/module/`. Der an `blf-security`
 * gebundene Speicher weist jede Operation auf `blf_allowlist` (deklariert von `blf-catalog`) und auf `blf_outbox`
 * (Grundschema des Adapters) mit einer `IllegalArgumentException` ab, die keine [ScopeViolation] ist (Nr. 3 h)); beide
 * Tabellen liegen in der Datenbank, und der Speicher ohne Modulressourcen erreicht sie. Schlüssel, Spalten und Typen
 * jedes Aufrufs sind für die Tabelle gültig, sodass allein die Deklaration abweist; auf `blf_outbox` führt der Speicher
 * ohne Modulressourcen dieselben Aufrufe ohne Ausnahme aus. Die Zeile von A in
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
        for (table in listOf(allowlist, outbox)) {
            for ((name, operation) in operationen(sicherheit, table)) {
                val failure = assertThrows(IllegalArgumentException::class.java, { inTenant { operation(it) } }) {
                    "$name auf ${table.name} über blf-security"
                }
                assertFalse(failure is ScopeViolation, "$name auf ${table.name} ist eine Frage der Deklaration")
            }
        }
        for ((_, operation) in operationen(ohneModule, outbox)) inTenant { operation(it) }
        assertEquals(row, inTenant { katalog.get(it, a, ALLOWLIST, key, LockMode.NONE) })
        assertEquals(1L, inTenant { katalog.count(it, a, ALLOWLIST, query) })
    }

    /** Schlüssel, Datensätze und Änderung, die gültig sind für die Tabelle [name]. */
    private class Ziel(
        val name: String,
        val key: List<RecordValue>,
        val row: Record,
        val other: Record,
        val changes: Record,
    )

    private val allowlist = Ziel(
        ALLOWLIST, key, row,
        Record(mapOf("version" to TypedValue.Integer(2L), "entries" to TypedValue.Text("c"))),
        Record(mapOf("entries" to TypedValue.Text("b"))),
    )
    private val outbox = UUID.fromString("00000000-0000-0000-0000-000000000001").let { event ->
        Ziel(OUTBOX, listOf(RecordValue.Uuid(event)), outboxRow(event), outboxRow(UUID.randomUUID()),
            Record(mapOf("message_digest" to TypedValue.Text("x"))))
    }

    private fun outboxRow(event: UUID) = Record(mapOf(
        "event_id" to RecordValue.Uuid(event), "causes" to TypedValue.Text("c"),
        "message_digest" to TypedValue.Text("d"), "occurred_at" to RecordValue.DateTime(Instant.EPOCH),
    ))

    private fun operationen(store: RecordStore, ziel: Ziel): Map<String, (Transaction) -> Any?> {
        val table = ziel.name
        return mapOf(
            "get" to { tx -> store.get(tx, a, table, ziel.key, LockMode.NONE) },
            "insert" to { tx -> store.insert(tx, a, table, ziel.other) },
            "insertIfAbsent" to { tx -> store.insertIfAbsent(tx, a, table, ziel.other) },
            "update" to { tx -> store.update(tx, a, table, ziel.key, ziel.row, ziel.changes) },
            "delete" to { tx -> store.delete(tx, a, table, ziel.key, ziel.row) },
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
