package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

class PostgresRecordLocksTest {
    private val sql = RecordSqlProbe()
    private val locks = RecordLocks(sql, TenantId("rot"), "blf_probe")
    private val identifiers = listOf("id", "sequence")
    private val key = listOf(TypedValue.Text("a"), TypedValue.Integer(8))

    @AfterEach
    fun verifySql() = sql.assertComplete()

    /** @spec SPEC-446 Nr. 3 d) · advisory, geteilt oder ausschließlich, mit demselben vollständigen Schlüssel */
    @Test
    fun `NONE sperrt nicht und beide Sperrmodi verwenden denselben Schlüssel`() {
        locks.acquire(key, LockMode.NONE)
        expectShared(FIRST_KEY)
        locks.acquire(key, LockMode.SHARED)
        expectExclusive(FIRST_KEY)
        locks.acquire(key, LockMode.EXCLUSIVE)
    }

    /** @spec SPEC-446 Nr. 3 b), d) und j) · Tabelle, Mandant, Schreibweise und jedes Schlüsselglied bilden die Identität */
    @Test
    fun `Sperrschlüssel unterscheidet den vollständigen fachlichen Schlüssel in seiner Reihenfolge`() {
        expectShared(FIRST_KEY)
        locks.acquire(key, LockMode.SHARED)
        expectShared("rot A 8")
        locks.acquire(listOf(TypedValue.Text("A"), key[1]), LockMode.SHARED)
        expectShared("rot a 9")
        locks.acquire(listOf(key[0], TypedValue.Integer(9)), LockMode.SHARED)
        val textKey = listOf(TypedValue.Text("a"), TypedValue.Text("b"))
        val textLocks = RecordLocks(sql, TenantId("rot"), "blf_two_text_keys")
        expectShared("rot a b")
        textLocks.acquire(textKey, LockMode.SHARED)
        expectShared("rot b a")
        textLocks.acquire(textKey.reversed(), LockMode.SHARED)
        expectShared("blau a 8")
        RecordLocks(sql, TenantId("blau"), "blf_probe").acquire(key, LockMode.SHARED)
        expectShared("rot a 8 zweite Tabelle")
        RecordLocks(sql, TenantId("rot"), "blf_probe_two").acquire(key, LockMode.SHARED)
    }

    /** @spec SPEC-446 Nr. 3 c), d) und j) · Gleichheit von Dezimal-, Zeit- und UUID-Werten am Advisory-Schlüssel */
    @Test
    fun `Gleichwertige Dezimal Zeit und UUID Schreibweisen ergeben denselben Schlüssel`() {
        val first = listOf(
            RecordValue.Decimal(BigDecimal("1.500")),
            RecordValue.DateTime(Instant.parse("2026-01-02T03:04:05.123456999Z")),
            RecordValue.Uuid(UUID.fromString("CEE31F0C-A377-4EA9-BAC0-E93264C3C0E0")),
        )
        val second = listOf(
            RecordValue.Decimal(BigDecimal("1.5")),
            RecordValue.DateTime(Instant.parse("2026-01-02T03:04:05.123456001Z")),
            RecordValue.Uuid(UUID.fromString("cee31f0c-a377-4ea9-bac0-e93264c3c0e0")),
        )
        listOf(first, second).forEach { values ->
            expectShared("rot Dezimalwert Zeit UUID")
            locks.acquire(values, LockMode.SHARED)
        }
    }

    /** @spec SPEC-446 Nr. 3 d) · ungesperrtes und leeres Lesen erzeugen keinen Savepoint */
    @Test
    fun `ohne Sperrmodus und für leere Seiten wird je einmal gelesen`() {
        val record = row("a", "alt")
        expectRead(record)
        assertEquals(listOf(record), locks.page(LockMode.NONE, identifiers, ::read))
        expectRead()
        assertEquals(emptyList<Record>(), locks.page(LockMode.SHARED, identifiers, ::read))
    }

    /**
     * @spec SPEC-446 Nr. 3 d) und f) · gelieferte Indexseite nach Erwerb aller Schlüssel
     * @spec SPEC-441 Nr. 2 c) · Lesen nach Erwerb der Sperren
     */
    @Test
    fun `bei geändertem Rang wird zurückgesetzt und die neue Reihenfolge nach dem Sperren gelesen`() {
        val a = row("a", "alt")
        val b = row("b", "alt")
        val newA = row("a", "neu")
        val newB = row("b", "neu")
        expectRead(a, b)
        sql.expectSavepoint(1)
        expectShared(FIRST_KEY)
        expectShared(SECOND_KEY)
        expectRead(b, a)
        sql.expectRollback(1)
        sql.expectRelease(1)
        expectRead(b, a)
        sql.expectSavepoint(2)
        expectShared(SECOND_KEY)
        expectShared(FIRST_KEY)
        expectRead(newB, newA)
        sql.expectRelease(2)
        assertEquals(listOf(newB, newA), locks.page(LockMode.SHARED, identifiers, ::read))
    }

    /**
     * @spec SPEC-441 Nr. 2 c) und d) · durchgehend instabiler Sperrstand ergibt CONFLICT
     * @spec SPEC-446 Nr. 3 d) · gelieferte Seite muss in der gelesenen Reihenfolge gesperrt sein
     */
    @Test
    fun `nach wiederholtem Schlüsselwechsel scheitert die gesperrte Seitenabfrage als Konflikt`() {
        var reads = 0
        val failure = assertThrows<TransactionFailed> {
            locks.page(LockMode.EXCLUSIVE, identifiers) {
                val readsCandidates = reads++ % 2 == 0
                if (!readsCandidates) return@page read()
                val attempt = (reads + 1) / 2
                check(attempt < 10_000) { "Instabile Seite wird fortlaufend erneut versucht" }
                expectRead(row("a", "alt"))
                val candidates = read()
                sql.expectSavepoint(attempt)
                expectExclusive(FIRST_KEY)
                expectRead(row("b", "neu"))
                sql.expectRollback(attempt)
                sql.expectRelease(attempt)
                candidates
            }
        }
        assertTrue(reads >= 2)
        assertEquals(TransactionFailed.Kind.CONFLICT, failure.kind)
    }

    private fun expectRead(vararg rows: Record) {
        val values = rows.map {
            listOf((it.fields.getValue("id") as TypedValue.Text).value,
                (it.fields.getValue("note") as TypedValue.Text).value)
        }
        sql.expectQuery(PAGE_SQL, emptyList(), RecordRowsProbe(emptyList(), values))
    }

    private fun read(): List<Record> = sql.query(PAGE_SQL, emptyList()) { rows ->
        buildList { while (rows.next()) add(row(checkNotNull(rows.text(1)), checkNotNull(rows.text(2)))) }
    }

    private fun row(id: String, note: String) = Record(mapOf(
        "id" to TypedValue.Text(id), "sequence" to TypedValue.Integer(8), "note" to TypedValue.Text(note),
    ))

    private fun expectShared(identity: String) = sql.expectAdvisory("pg_advisory_xact_lock_shared", identity)
    private fun expectExclusive(identity: String) = sql.expectAdvisory("pg_advisory_xact_lock", identity)

    private companion object {
        const val FIRST_KEY = "rot a 8"
        const val SECOND_KEY = "rot b 8"
        const val PAGE_SQL = "SELECT id, note FROM blf_probe ORDER BY rank"
    }
}
