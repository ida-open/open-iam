package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrowsExactly
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.sql.SQLException

class PostgresRecordStoreTest {
    private val sql = RecordSqlProbe()
    private val tenant = TenantId("rot")
    private val tenantTx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val installationTx = ProbeTransaction(TransactionScope.Installation)
    private val key = listOf(TypedValue.Text("a"), TypedValue.Integer(8))
    private val values = listOf("rot", "a", 8L)
    private val table = "blf_probe"
    private val installationTable = "blf_installation_probe"
    private val opened = mutableListOf<Transaction>()
    private val store = PostgresRecordStore(setOf(installationTable), setOf(table), null) { transaction ->
        opened += transaction
        sql
    }

    @AfterEach
    fun verifySql() = sql.assertComplete()

    /** @spec SPEC-441 Nr. 2 g) · der Mandant muss im Geltungsraum der Transaktion liegen */
    @Test
    fun `fremder Mandant wird vor der Transaktionsnaht abgewiesen`() {
        assertThrows<ScopeViolation> { store.get(tenantTx, TenantId("blau"), table, key, LockMode.EXCLUSIVE) }
        assertTrue(opened.isEmpty())
    }

    /** @spec SPEC-446 Nr. 3 a) und h) · Tabellenart und Deklaration bestimmen den Geltungsraum */
    @Test
    fun `falsche Kombinationen aus Mandant und Tabelle erreichen die Datenbank nicht`() {
        assertThrows<ScopeViolation> { store.get(tenantTx, null, table, key, LockMode.EXCLUSIVE) }
        assertThrows<ScopeViolation> { store.get(tenantTx, tenant, installationTable, key, LockMode.EXCLUSIVE) }
        assertThrows<ScopeViolation> {
            store.get(installationTx, null, "blf_installation_undeclared", key, LockMode.EXCLUSIVE)
        }
        assertThrowsExactly(IllegalArgumentException::class.java) {
            store.get(tenantTx, tenant, "blf_undeclared", key, LockMode.EXCLUSIVE)
        }
        assertTrue(opened.isEmpty())
    }

    /** @spec SPEC-446 Nr. 3 a), b) und d) · Installationsschlüssel bleiben ohne Mandant in beiden Scopes gleich */
    @Test
    fun `dieselbe Installationstabelle ist aus beiden Geltungsräumen erreichbar`() {
        expectKeys(installationTable, "key")
        val columns = listOf(RecordSqlColumn("key", "text"))
        sql.expectQuery("SELECT * FROM $installationTable WHERE FALSE", emptyList(), RecordRowsProbe(columns, emptyList()))
        listOf(tenantTx, installationTx).forEach { tx ->
            sql.expectAdvisory("pg_advisory_xact_lock_shared", "Installation a")
            sql.expectQuery(
                "SELECT * FROM $installationTable WHERE TRUE AND key = ?", listOf("a"),
                RecordRowsProbe(columns, listOf(listOf("a"))),
            )
            assertEquals(Record(mapOf("key" to TypedValue.Text("a"))),
                store.get(tx, null, installationTable, listOf(TypedValue.Text("a")), LockMode.SHARED))
        }
        assertEquals(listOf(tenantTx, installationTx), opened)
    }

    /**
     * @spec SPEC-446 Nr. 3 a), b) und d) · tenant_id und vollständiger Schlüssel beim Lesen
     * @spec SPEC-300 Nr. 5 · Mandant im Prädikat der Satzabfrage
     */
    @Test
    fun `get bindet den Mandanten und sperrt vor dem Lesen auch einen fehlenden Schlüssel`() {
        expectKeys()
        expectColumns()
        sql.expectQuery(GET_SQL, values, tenantRows(listOf("rot", "a", 8L, "alt", true, null)))
        assertEquals(
            Record(mapOf("id" to TypedValue.Text("a"), "sequence" to TypedValue.Integer(8),
                "name" to TypedValue.Text("alt"), "active" to TypedValue.Bool(true), "note" to null)),
            store.get(installationTx, tenant, table, key, LockMode.NONE),
        )
        expectExclusive()
        sql.expectQuery(GET_SQL, values, tenantRows())
        assertNull(store.get(tenantTx, tenant, table, key, LockMode.EXCLUSIVE))
        assertEquals(listOf(installationTx, tenantTx), opened)
    }

    /** @spec SPEC-446 Nr. 3 b), d) und g) · Insert bindet den Mandanten und sperrt den vollständigen Schlüssel */
    @Test
    fun `Anlegen bindet nur genannte Spalten und insertIfAbsent behandelt den Primärschlüssel als Konfliktziel`() {
        val row = Record(linkedMapOf("id" to key[0], "sequence" to key[1], "note" to null))
        expectConstraintName()
        expectColumns()
        expectKeys()
        expectExclusive()
        val insert = "INSERT INTO blf_probe (tenant_id, id, sequence, note) VALUES (?, ?, ?, ?)"
        sql.expectUpdate(insert, values + listOf(null), 1)
        store.insert(tenantTx, tenant, table, row)
        val conditionalInsert = "$insert ON CONFLICT (tenant_id, id, sequence) DO NOTHING"
        expectExclusive()
        sql.expectUpdate(conditionalInsert, values + listOf(null), 0)
        assertFalse(store.insertIfAbsent(tenantTx, tenant, table, row))
        expectExclusive()
        sql.expectUpdate(conditionalInsert, values + listOf(null), 1)
        assertTrue(store.insertIfAbsent(tenantTx, tenant, table, row))
    }

    /** @spec SPEC-446 Nr. 3 g) · ohne vollständigen Schlüssel meldet der Port die fehlende Pflichtspalte */
    @Test
    fun `Anlage ohne Pflichtspalte meldet deren Namen`() {
        sql.checkAdvisory = false
        expectConstraintName()
        expectColumns()
        expectKeys()
        sql.expectWriteError(
            "INSERT INTO blf_probe (tenant_id, id) VALUES (?, ?)", listOf("rot", "a"),
            ServerFailure("23502", "unused", "sequence"),
        )
        val row = Record(mapOf("id" to TypedValue.Text("a")))
        val violation = assertThrows<RecordViolation> { store.insert(tenantTx, tenant, table, row) }
        assertEquals(table, violation.table)
        assertEquals("sequence", violation.constraint)
    }

    /**
     * @spec SPEC-446 Nr. 3 b), d) und e) · CAS prüft alle expected-Spalten atomar, einschließlich SQL-NULL
     * @spec SPEC-300 Nr. 5 · Mandant im Prädikat beider Mutationen
     */
    @Test
    fun `Compare-and-Set bindet alle Bedingungen am selben Update oder Delete und wertet Treffer aus`() {
        val expected = Record(linkedMapOf("name" to TypedValue.Text("alt"), "note" to null, "active" to TypedValue.Bool(true)))
        val changes = Record(linkedMapOf("name" to TypedValue.Text("neu"), "note" to null))
        val predicate = "WHERE tenant_id = ? AND id = ? AND sequence = ? AND name = ? AND note IS NULL AND active = ?"
        val compare = values + listOf("alt", true)
        expectKeys()
        expectColumns()
        listOf(1, 0).forEachIndexed { index, affected ->
            expectExclusive()
            if (index == 0) expectConstraintName()
            sql.expectUpdate("UPDATE blf_probe SET name = ?, note = ? $predicate", listOf("neu", null) + compare, affected)
            assertEquals(affected == 1, store.update(tenantTx, tenant, table, key, expected, changes))
            expectExclusive()
            sql.expectUpdate("DELETE FROM blf_probe $predicate", compare, affected)
            assertEquals(affected == 1, store.delete(tenantTx, tenant, table, key, expected))
        }
    }

    /** @spec SPEC-446 Nr. 3 b) und h) · Länge, Schreibspalten und Typen werden vor der Mutation geprüft */
    @Test
    fun `ungültige Schlüssel Werte und Änderungen erreichen keine Satzabfrage oder Mutation`() {
        expectKeys()
        assertThrows<IllegalArgumentException> { store.get(tenantTx, tenant, table, key.take(1), LockMode.NONE) }
        expectColumns()
        assertThrows<IllegalArgumentException> { store.get(tenantTx, tenant, table, key.reversed(), LockMode.NONE) }
        val empty = Record(emptyMap())
        listOf(
            Record(mapOf("id" to key[0])),
            Record(mapOf("tenant_id" to TypedValue.Text("rot"))),
            Record(mapOf("name" to TypedValue.Bool(false))),
            Record(mapOf("unknown_field" to TypedValue.Text("x"))),
        ).forEach { invalid ->
            assertThrows<IllegalArgumentException> { store.update(tenantTx, tenant, table, key, empty, invalid) }
        }
        assertThrows<IllegalArgumentException> {
            store.delete(tenantTx, tenant, table, key, Record(mapOf("active" to TypedValue.Text("ja"))))
        }
    }

    /** @spec SPEC-446 Nr. 3 g) · der verletzte Index, Constraint oder die Pflichtspalte erscheint im Portfehler */
    @Test
    fun `Schreibverletzungen haben Tabelle und den für die Art geltenden Servernamen`() {
        expectKeys()
        expectColumns()
        val failures = listOf(
            ServerFailure("23505", "probe_pk", "unused") to "primary_key",
            ServerFailure("23505", "probe_name_key", "unused") to "probe_name_key",
            ServerFailure("23503", "probe_parent_fk", "unused") to "probe_parent_fk",
            ServerFailure("23001", "probe_restrict_fk", "unused") to "probe_restrict_fk",
            ServerFailure("23514", "probe_check", "unused") to "probe_check",
            ServerFailure("23502", "unused", "note") to "note",
        )
        failures.forEachIndexed { index, (failure, name) ->
            expectExclusive()
            if (index == 0) expectConstraintName()
            sql.expectWriteError(DELETE_SQL, values, failure)
            val violation = assertThrows<RecordViolation> { store.delete(tenantTx, tenant, table, key, Record(emptyMap())) }
            assertEquals(table, violation.table)
            assertEquals(name, violation.constraint)
        }
    }

    /** Der Satzadapter reicht diese SQL-Ausnahmen unverändert an seinen Aufrufer weiter. */
    @Test
    fun `technische Ausnahmen und Verletzungen ohne Serverfeld bleiben ursprüngliche SQL-Fehler`() {
        expectKeys()
        expectColumns()
        val failures = listOf(SQLException("Serialisierung", "40001"), ServerFailure("23505", null, "unused"))
        failures.forEachIndexed { index, failure ->
            expectExclusive()
            if (index == 0) expectConstraintName()
            sql.expectWriteError(DELETE_SQL, values, failure)
            assertSame(failure, assertThrows<SQLException> { store.delete(tenantTx, tenant, table, key, Record(emptyMap())) })
        }
    }

    private fun expectKeys(table: String = this.table, vararg keys: String) {
        val columns = keys.toList().ifEmpty { listOf("tenant_id", "id", "sequence") }
        sql.expectQuery(KEY_SQL, listOf(table), RecordRowsProbe(emptyList(), columns.map { listOf(it) }))
    }

    private fun expectColumns() {
        sql.expectQuery("SELECT * FROM blf_probe WHERE FALSE", emptyList(), tenantRows())
    }

    private fun expectConstraintName() {
        sql.expectQuery(
            "SELECT conname FROM pg_constraint WHERE conrelid = to_regclass(?) AND contype = 'p'",
            listOf(table), RecordRowsProbe(emptyList(), listOf(listOf("probe_pk"))),
        )
    }

    private fun expectExclusive() {
        sql.expectAdvisory("pg_advisory_xact_lock", "rot a 8")
    }

    private fun tenantRows(vararg records: List<Any?>) = RecordRowsProbe(TENANT_COLUMNS, records.toList())

    /**
     * Ohne deklarierte Tabellen öffnet `eraseTenant` die Löschnaht für Transaktion und Mandant und wirft danach
     * `UnsupportedOperationException`; die Grenze steht im KDoc von [PostgresRecordStore].
     */
    @Test
    fun `eraseTenant ohne deklarierte Tabellen öffnet die Löschnaht und ist nicht umgesetzt`() {
        val erasures = mutableListOf<Pair<Transaction, TenantId>>()
        val undeclared = PostgresRecordStore(emptySet(), null, null, { boundTx, boundTenant ->
            erasures += boundTx to boundTenant
            TableErasure { _, _, _ -> throw AssertionError("ohne deklarierte Tabellen wird nichts gelöscht") }
        }) { error("ohne Satzzugriff") }

        assertThrows<UnsupportedOperationException> { undeclared.eraseTenant(tenantTx, tenant, 2) }

        assertEquals(listOf<Pair<Transaction, TenantId>>(tenantTx to tenant), erasures)
    }

    /**
     * `eraseTenant` gibt die für Transaktion und Mandant geöffnete Löschnaht an die deklarierten Tabellen weiter und
     * nennt die Zahl der entfernten Datensätze.
     *
     * @spec SPEC-446 Nr. 3 i) · höchstens `limit` Datensätze des Mandanten, ihre Zahl als Ergebnis
     */
    @Test
    fun `eraseTenant löscht über die geöffnete Naht und nennt die entfernten Datensätze`() {
        val calls = mutableListOf<Triple<String, TenantId, Int>>()
        val declared = RecordErasure.of(mapOf(table to SchemaTable(mapOf("tenant_id" to TEXT), listOf("tenant_id"))))
        val erasing = PostgresRecordStore(emptySet(), setOf(table), declared, { boundTx, boundTenant ->
            assertSame(tenantTx, boundTx)
            assertEquals(tenant, boundTenant)
            TableErasure { name, owner, limit ->
                calls += Triple(name, owner, limit)
                2
            }
        }) { error("ohne Satzzugriff") }

        assertEquals(2, erasing.eraseTenant(tenantTx, tenant, 5))

        assertEquals(listOf(Triple(table, tenant, 5)), calls)
    }

    /** Ohne Modulressourcen nimmt der Installationspfad keine Tabelle an (KDoc von [PostgresRecordStore]). */
    @Test
    fun `ohne Modulressourcen weist der Installationspfad jede Tabelle vor dem Zugriff ab`() {
        val withoutModules = PostgresRecordStore()

        assertThrows<ScopeViolation> {
            withoutModules.get(installationTx, null, installationTable, key, LockMode.NONE)
        }
    }

    class ServerFailure(state: String, constraint: String?, column: String?) : SQLException("Servermeldung", state) {
        private val details = ServerDetails(constraint, column)
        fun getServerErrorMessage(): ServerDetails = details
    }

    data class ServerDetails(val constraint: String?, val column: String?)

    private companion object {
        const val KEY_SQL = "SELECT a.attname FROM pg_index i JOIN pg_attribute a ON a.attrelid = i.indrelid " +
            "AND a.attnum = ANY(i.indkey) WHERE i.indrelid = to_regclass(?) AND i.indisprimary ORDER BY " +
            "array_position(i.indkey::int2[], a.attnum)"
        const val GET_SQL = "SELECT * FROM blf_probe WHERE tenant_id = ? AND id = ? AND sequence = ?"
        const val DELETE_SQL = "DELETE FROM blf_probe WHERE tenant_id = ? AND id = ? AND sequence = ?"
        val TEXT = SchemaColumn(SchemaColumnType.TEXT, required = true)
        val TENANT_COLUMNS = listOf(
            RecordSqlColumn("tenant_id", "text"), RecordSqlColumn("id", "text"), RecordSqlColumn("sequence", "int8"),
            RecordSqlColumn("name", "text"), RecordSqlColumn("active", "bool"), RecordSqlColumn("note", "text"),
        )
    }
}

internal data class ProbeTransaction(override val scope: TransactionScope) : Transaction
