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
import java.sql.Savepoint
import java.time.Instant
import java.time.LocalDate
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

    @Test
    fun `Sperrschlüssel folgt Wahrheitswert und Kalendertag`() {
        val date = RecordValue.Date(LocalDate.of(2026, 1, 2))
        val sameDate = RecordValue.Date(LocalDate.parse("2026-01-02"))
        val nextDate = RecordValue.Date(date.value.plusDays(1))

        expectShared("false am 2. Januar")
        locks.acquire(listOf(TypedValue.Bool(false), date), LockMode.SHARED)
        expectShared("false am 2. Januar")
        locks.acquire(listOf(TypedValue.Bool(false), sameDate), LockMode.SHARED)

        expectShared("true am 2. Januar")
        locks.acquire(listOf(TypedValue.Bool(true), date), LockMode.SHARED)
        expectShared("false am 3. Januar")
        locks.acquire(listOf(TypedValue.Bool(false), nextDate), LockMode.SHARED)
    }

    /** @spec SPEC-446 Nr. 3 d) · ungesperrtes Lesen und leere Ergebnisse halten keine Advisory-Schlüssel */
    @Test
    fun `ohne Sperrmodus und für leere Seiten bleiben keine Advisory-Schlüssel gehalten`() {
        val transaction = PageTransactionProbe()
        val page = pageLocks(transaction)
        val record = row("a", "vorhanden")
        assertEquals(listOf(record), page.page(LockMode.NONE, identifiers) { listOf(record) })
        assertEquals(emptySet<Long>(), transaction.held)
        assertEquals(emptyList<Record>(), page.page(LockMode.SHARED, identifiers) { emptyList() })
        assertEquals(emptySet<Long>(), transaction.held)
    }

    /** @spec SPEC-446 Nr. 3 d) · ein nach leerem Stand neu sichtbarer Satz darf nur gesperrt zurückkommen */
    @Test
    fun `ein nach leerer Seite sichtbarer Satz wird nur gesperrt geliefert`() {
        val transaction = PageTransactionProbe()
        val record = row("a", "neu")
        var reads = 0
        val result = pageLocks(transaction).page(LockMode.SHARED, identifiers) {
            if (reads++ == 0) emptyList() else listOf(record)
        }
        val allowed = setOf(emptyList<Record>() to emptySet<Long>(), listOf(record) to advisoryKeys("a"))
        assertTrue((result to transaction.held) in allowed, "zurückgegebene Seite und gehaltene Sperren")
    }

    /**
     * @spec SPEC-446 Nr. 3 d) und f) · gelieferte Indexseite in der erneut gelesenen Reihenfolge
     * @spec SPEC-441 Nr. 2 c) · Lesen nach Erwerb der Sperren
     */
    @Test
    fun `geänderte Reihenfolge derselben Schlüssel liefert die neu gelesene Seite`() {
        val transaction = PageTransactionProbe()
        val before = listOf(row("a", "alt"), row("b", "alt"))
        val after = listOf(row("b", "neu"), row("a", "neu"))
        val expectedKeys = advisoryKeys("a", "b")
        var visible = before
        val result = pageLocks(transaction).page(LockMode.SHARED, identifiers) {
            if (transaction.held == expectedKeys) visible = after
            visible
        }
        assertEquals(after, result)
        assertEquals(expectedKeys, transaction.held)
    }

    /**
     * @spec SPEC-446 Nr. 3 d) und f) · gehaltene Advisory-Schlüssel gehören zur gelieferten Seite
     * @spec SPEC-441 Nr. 2 c) · Lesen nach Erwerb der Sperren
     */
    @Test
    fun `bei geänderter Mitgliedschaft bleiben die Schlüssel der neu gelesenen Seite gehalten`() {
        val transaction = PageTransactionProbe()
        val before = listOf(row("a", "alt"), row("b", "alt"))
        val changed = listOf(row("b", "erster Wechsel"), row("c", "erster Wechsel"))
        val after = listOf(row("b", "neu gelesen"), row("c", "neu gelesen"))
        val originalKeys = advisoryKeys("a", "b")
        val expectedKeys = advisoryKeys("b", "c")
        var visible = before
        val result = pageLocks(transaction).page(LockMode.SHARED, identifiers) {
            if (transaction.held == originalKeys) visible = changed
            if (transaction.held == expectedKeys) visible = after
            visible
        }
        assertEquals(after, result)
        assertEquals(expectedKeys, transaction.held)
    }

    /**
     * @spec SPEC-441 Nr. 2 c) und d) · durchgehend instabiler Sperrstand ergibt CONFLICT
     * @spec SPEC-446 Nr. 3 d) · Instabilität lässt keine erneut gelesene und gesperrte Seite zu
     */
    @Test
    fun `nach wiederholtem Schlüsselwechsel scheitert die gesperrte Seitenabfrage als Konflikt`() {
        val transaction = PageTransactionProbe()
        var reads = 0
        val failure = assertThrows<TransactionFailed> {
            pageLocks(transaction).page(LockMode.EXCLUSIVE, identifiers) {
                check(reads < 10_000) { "Instabile Seite wird fortlaufend erneut versucht" }
                if (reads++ % 2 == 0) listOf(row("a", "alt")) else listOf(row("b", "neu"))
            }
        }
        assertEquals(TransactionFailed.Kind.CONFLICT, failure.kind)
    }

    private fun pageLocks(transaction: RecordSql) = RecordLocks(transaction, TenantId("rot"), "blf_probe")

    private fun advisoryKeys(vararg ids: String): Set<Long> {
        val transaction = PageTransactionProbe()
        val locks = pageLocks(transaction)
        ids.forEach { id -> locks.acquire(listOf(TypedValue.Text(id), key[1]), LockMode.SHARED) }
        return transaction.held
    }

    private fun row(id: String, note: String) = Record(mapOf(
        "id" to TypedValue.Text(id), "sequence" to TypedValue.Integer(8), "note" to TypedValue.Text(note),
    ))

    private fun expectShared(identity: String) = sql.expectAdvisory("pg_advisory_xact_lock_shared", identity)
    private fun expectExclusive(identity: String) = sql.expectAdvisory("pg_advisory_xact_lock", identity)

    /** Der Snapshot hält die vor dem Savepoint bereits erworbenen Advisory-Schlüssel fest. */
    private class PageTransactionProbe : RecordSql by RecordSqlProbe() {
        private val acquired = mutableSetOf<Long>()
        val held: Set<Long> get() = acquired.toSet()

        override fun execute(sql: String, parameters: List<Any?>) {
            check(sql == "SELECT pg_advisory_xact_lock_shared(?)" || sql == "SELECT pg_advisory_xact_lock(?)")
            acquired += parameters.single() as Long
        }

        override fun savepoint(): Savepoint = Snapshot(held)
        override fun rollback(savepoint: Savepoint) {
            acquired.retainAll((savepoint as Snapshot).held)
        }

        override fun release(savepoint: Savepoint) = Unit

        private class Snapshot(val held: Set<Long>) : Savepoint {
            override fun getSavepointId(): Int = 1
            override fun getSavepointName(): String = "probe"
        }
    }

    private companion object {
        const val FIRST_KEY = "rot a 8"
    }
}
