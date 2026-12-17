package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

class PostgresRecordValuesTest {
    /**
     * @spec SPEC-446 Nr. 3 b) und c) · native Formen aus dem Katalog und SQL-NULL
     * @spec SPEC-470 Nr. 4 · die acht physischen Werte und ihre Spaltenformen
     */
    @Test
    fun `jede Spaltenform behält im Lesen ihren Wert und unterscheidet SQL-NULL`() {
        val day = LocalDate.parse("2026-01-02")
        val timestamp = OffsetDateTime.parse("2026-01-02T05:04:05.123456+02:00")
        val uuid = UUID.fromString("cee31f0c-a377-4ea9-bac0-e93264c3c0e0")
        val columns = listOf(
            RecordSqlColumn("text_value", "text"), RecordSqlColumn("name", "varchar"),
            RecordSqlColumn("active", "bool"), RecordSqlColumn("total", "int8"),
            RecordSqlColumn("amount", "numeric", 5, 2), RecordSqlColumn("day", "date"),
            RecordSqlColumn("seen", "timestamptz"), RecordSqlColumn("external", "uuid"), RecordSqlColumn("data", "jsonb"),
        )
        val input = listOf("AbC", " Name ", false, 0L, BigDecimal("1.50"), day, timestamp, uuid, "null")
        val expected = listOf(
            TypedValue.Text("AbC"), TypedValue.Text(" Name "), TypedValue.Bool(false),
            TypedValue.Integer(0), RecordValue.Decimal(BigDecimal("1.50")),
            RecordValue.Date(day), RecordValue.DateTime(Instant.parse("2026-01-02T03:04:05.123456Z")),
            RecordValue.Uuid(uuid), RecordValue.Json("null"),
        )
        val types = columnTypes(columns)
        val rows = RecordRowsProbe(columns, listOf(input, List(columns.size) { null }))
        assertTrue(rows.next())
        columns.forEachIndexed { index, column ->
            val type = types.getValue(column.name)
            assertEquals(expected[index], type.read(rows, index + 1), column.name)
            type.check(expected[index])
        }
        assertTrue(rows.next())
        columns.forEachIndexed { index, column ->
            val type = types.getValue(column.name)
            assertNull(type.read(rows, index + 1), column.name)
            type.check(null)
        }
    }

    /**
     * @spec SPEC-446 Nr. 3 c) und h) · DECIMAL akzeptiert ausschließlich die darstellbare Präzision
     * @spec SPEC-470 Nr. 4 · DECIMAL mit Präzision und Maßstab
     */
    @Test
    fun `Dezimalwerte mit exakter Darstellung bleiben zulässig und Rundung oder Überlauf scheitern`() {
        val bounded = columnTypes(listOf(RecordSqlColumn("amount", "numeric", 5, 2))).getValue("amount")
        listOf("999.99", "-999.99", "1.500", "1.5", "0.00").forEach { bounded.check(RecordValue.Decimal(BigDecimal(it))) }
        listOf("1000.00", "-1000", "1.501").forEach {
            assertThrows<IllegalArgumentException> { bounded.check(RecordValue.Decimal(BigDecimal(it))) }
        }
        assertThrows<IllegalArgumentException> { bounded.check(TypedValue.Text("1.5")) }
        assertThrows<IllegalArgumentException> { bounded.check(PseudonymizedValue("1.5")) }
    }

    /** Die vorhandenen PostgreSQL-Katalogformen bleiben auch für bestehende Tabellen lesbar. */
    @Test
    fun `bestehende Katalogformen bleiben typstabil`() {
        val columns = listOf(
            RecordSqlColumn("code", "bpchar"), RecordSqlColumn("small", "int2"),
            RecordSqlColumn("rank", "int4"), RecordSqlColumn("amount", "numeric"),
        )
        val decimal = BigDecimal("10000.0001")
        val expected = listOf(
            TypedValue.Text("xy"), TypedValue.Integer(-5), TypedValue.Integer(7), RecordValue.Decimal(decimal),
        )
        val types = columnTypes(columns)
        val rows = RecordRowsProbe(columns, listOf(listOf("xy", -5L, 7L, decimal)))
        assertTrue(rows.next())
        columns.forEachIndexed { index, column ->
            val type = types.getValue(column.name)
            assertEquals(expected[index], type.read(rows, index + 1), column.name)
            type.check(expected[index])
        }
    }

    private fun columnTypes(columns: List<RecordSqlColumn>): Map<String, RecordColumn> {
        val sql = RecordSqlProbe()
        sql.expectQuery("SELECT * FROM blf_probe WHERE FALSE", emptyList(), RecordRowsProbe(columns, emptyList()))
        val types = RecordColumn.columns(sql, "blf_probe")
        sql.assertComplete()
        return types
    }

    /**
     * @spec SPEC-446 Nr. 3 c) · Form der Werte beim Schreiben und Vergleichen
     * @spec SPEC-470 Nr. 4 · Werte in ihren deklarierten Spaltenformen
     */
    @Test
    fun `Bindewerte halten native Typen und kürzen DATETIME ohne Rundung`() {
        val day = LocalDate.parse("2026-01-02")
        val uuid = UUID.fromString("cee31f0c-a377-4ea9-bac0-e93264c3c0e0")
        val cases = listOf(
            TypedValue.Text("AbC") to "AbC",
            TypedValue.Integer(0) to 0L,
            TypedValue.Bool(false) to false,
            RecordValue.Decimal(BigDecimal("1.50")) to BigDecimal("1.50"),
            RecordValue.Date(day) to day,
            RecordValue.DateTime(Instant.parse("2026-01-02T03:04:05.123456999Z")) to
                OffsetDateTime.parse("2026-01-02T03:04:05.123456Z"),
            RecordValue.Uuid(uuid) to uuid,
            RecordValue.Json("null") to RecordJsonParameter("null"),
            null to null,
        )
        cases.forEach { (value, parameter) -> assertEquals(parameter, recordParameter(value)) }
    }

    /** @spec SPEC-446 Nr. 3 c) · JSON-Formen desselben Werts binden denselben exakten kanonischen Text */
    @Test
    fun `JSON Objektordnung und Dezimalschreibweise ändern den Vergleichswert nicht`() {
        val first = RecordValue.Json("""{"z":[2.000,{"b":true,"a":null}], "a":1000000000000000000000000.12500}""")
        val second = RecordValue.Json("""{"a":1.000000000000000000000000125e24,"z":[2,{"a":null,"b":true}]}""")
        val canonical = """{"a":1000000000000000000000000.125,"z":[2,{"a":null,"b":true}]}"""
        assertEquals(RecordJsonParameter(canonical), recordParameter(first))
        assertEquals(RecordJsonParameter(canonical), recordParameter(second))
        assertEquals(recordLockValue(first), recordLockValue(second))
        val rows = RecordRowsProbe(emptyList(), listOf(listOf(first.value)))
        assertTrue(rows.next())
        assertEquals(RecordValue.Json(canonical), RecordColumn("jsonb", 0, 0).read(rows, 1))
    }

    /**
     * Unbestimmte und pseudonymisierte Werte haben keine Speicherform im Satzspeicher und binden nicht.
     *
     * @spec SPEC-446 Nr. 3 h) · ein Wert falschen Typs ist ein Programmfehler
     */
    @Test
    fun `unbestimmte und pseudonymisierte Werte binden nicht`() {
        for (value in listOf(UndeterminedValue, PseudonymizedValue("form"))) {
            val failure = assertThrows<IllegalArgumentException> { recordParameter(value) }
            assertEquals("Wert hat keine RecordStore-Speicherform", failure.message)
        }
    }

    /**
     * Eine Spalte, deren Art der Satzspeicher nicht führt, liest keinen Wert, sondern scheitert.
     *
     * @spec SPEC-446 Nr. 3 c) und h) · eine Spalte außerhalb der Werttypen ist ein Programmfehler
     */
    @Test
    fun `eine Spalte fremder Art liest keinen Wert`() {
        val rows = RecordRowsProbe(emptyList(), listOf(listOf("\\x00")))
        assertTrue(rows.next())

        val failure = assertThrows<IllegalStateException> { RecordColumn("bytea", 0, 0).read(rows, 1) }
        assertEquals("Spaltenart bytea hat keine RecordStore-Speicherform", failure.message)
    }

    /** @spec SPEC-446 Nr. 3 c) und h) · ungültige oder außerhalb der physischen Form liegende JSON-Werte werden abgewiesen */
    @Test
    fun `JSON Eingaben mit doppeltem Feld oder einer nicht darstellbaren Zahl werden nicht gebunden`() {
        val invalid = listOf("""{"n":1,"n":2}""", "1e131072", "1e-16384")
        invalid.forEach { assertThrows<IllegalArgumentException> { recordParameter(RecordValue.Json(it)) } }
        val largestInteger = recordParameter(RecordValue.Json("1e131071")) as RecordJsonParameter
        val smallestFraction = recordParameter(RecordValue.Json("1e-16383")) as RecordJsonParameter
        assertEquals(131_072, largestInteger.text.length)
        assertEquals(16_383, smallestFraction.text.substringAfter('.').length)
    }
}
