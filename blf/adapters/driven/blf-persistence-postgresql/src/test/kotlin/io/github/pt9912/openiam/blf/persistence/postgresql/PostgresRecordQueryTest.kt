package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordCursor
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.lang.reflect.Proxy
import java.sql.Connection
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresRecordQueryTest {
    private val sql = RecordSqlProbe()
    private val tenant = TenantId("rot")
    private val tx = ProbeTransaction(TransactionScope.Tenant(tenant))
    private val store = PostgresRecordStore(emptySet(), setOf(TABLE), null) { sql }

    @AfterEach
    fun verifySql() = sql.assertComplete()

    /**
     * @spec SPEC-446 Nr. 3 f) · inklusive Untergrenze, exklusive Obergrenze und stabiler Cursor bei Gleichstand
     * @spec SPEC-300 Nr. 5 · Mandant in Seite und Folgeabfrage
     */
    @Test
    fun `eine volle Seite liefert bei weiterer Zeile den Cursor aus Index und Primärschlüssel`() {
        expectIndex()
        expectColumns()
        expectKey()
        val predicate = "WHERE tenant_id = ? AND group_key = ? AND rank >= ? AND rank < ?"
        val filter = listOf("rot", "team", 3L, 7L)
        val query = RecordQuery(
            index = INDEX, equals = listOf(TypedValue.Text("team")),
            from = Bound(TypedValue.Integer(3), true), to = Bound(TypedValue.Integer(7), false), limit = 1,
        )
        val sort = "ORDER BY rank ASC NULLS LAST, id ASC NULLS LAST LIMIT ?"
        sql.expectQuery("SELECT * FROM $TABLE $predicate $sort", filter + 1, rows("a", "team", 5))
        val after = "AND (((rank > ? OR rank IS NULL)) OR (rank = ? AND (id > ? OR id IS NULL)))"
        sql.expectQuery(
            "SELECT 1 FROM $TABLE $predicate $after LIMIT 1",
            filter + listOf(5L, 5L, "a"), RecordRowsProbe(emptyList(), listOf(listOf(1))),
        )
        val cursor = RecordCursor(listOf(TypedValue.Integer(5), TypedValue.Text("a")))
        assertEquals(RecordPage(listOf(record("a", "team", 5)), cursor), store.find(tx, tenant, TABLE, query))

        sql.expectQuery("SELECT * FROM $TABLE $predicate $after $sort", filter + listOf(5L, 5L, "a", 1), rows("b", "team", 5))
        sql.expectQuery("SELECT 1 FROM $TABLE $predicate $after LIMIT 1", filter + listOf(5L, 5L, "b"), emptyRows())
        assertEquals(RecordPage(listOf(record("b", "team", 5))), store.find(tx, tenant, TABLE, query.copy(after = cursor)))
    }

    /** @spec SPEC-446 Nr. 3 f) · absteigend folgen vorhandene Werte hinter NULL und kleinere Werte hinter dem Cursor */
    @Test
    fun `Cursor und Filter behandeln NULL in umgekehrter Reihenfolge und füllen keinen Cursor bei Teilseiten`() {
        expectIndex()
        expectColumns()
        expectKey()
        val predicate = "WHERE tenant_id = ? AND group_key IS NULL"
        val nullAfter = "AND ((rank IS NOT NULL) OR (rank IS NULL AND id < ?))"
        val valueAfter = "AND ((rank < ?) OR (rank = ? AND id < ?))"
        val sort = "ORDER BY rank DESC NULLS FIRST, id DESC NULLS FIRST LIMIT ?"
        val query = RecordQuery(index = INDEX, equals = listOf(null), descending = true, limit = 2)
        val nullCursor = RecordCursor(listOf(null, TypedValue.Text("b")))
        sql.expectQuery("SELECT * FROM $TABLE $predicate $nullAfter $sort", listOf("rot", "b", 2), rows("a", null, null))
        assertEquals(RecordPage(listOf(record("a", null, null))), store.find(tx, tenant, TABLE, query.copy(after = nullCursor)))

        val valueCursor = RecordCursor(listOf(TypedValue.Integer(4), TypedValue.Text("x")))
        sql.expectQuery("SELECT * FROM $TABLE $predicate $valueAfter $sort", listOf("rot", 4L, 4L, "x", 2), emptyRows())
        assertEquals(RecordPage(emptyList()), store.find(tx, tenant, TABLE, query.copy(after = valueCursor)))
    }

    /** @spec SPEC-446 Nr. 3 f) · hinter NULL bleiben aufsteigend gleiche Indexwerte mit höherem Primärschlüssel */
    @Test
    fun `aufsteigend entfernt ein fehlender Indexwert die erste Cursoralternative`() {
        expectIndex()
        expectColumns()
        expectKey()
        val query = RecordQuery(index = INDEX, equals = listOf(null), limit = 2,
            after = RecordCursor(listOf(null, TypedValue.Text("a"))))
        val predicate = "WHERE tenant_id = ? AND group_key IS NULL AND ((rank IS NULL AND (id > ? OR id IS NULL)))"
        sql.expectQuery(
            "SELECT * FROM $TABLE $predicate ORDER BY rank ASC NULLS LAST, id ASC NULLS LAST LIMIT ?",
            listOf("rot", "a", 2), rows("b", null, null),
        )
        assertEquals(RecordPage(listOf(record("b", null, null))), store.find(tx, tenant, TABLE, query))
    }

    /** @spec SPEC-446 Nr. 3 f) · count verwendet Randbedingungen, aber keine Parameter der Seite oder Sperre */
    @Test
    fun `Zählen bindet nur Mandant Präfix und Grenzen`() {
        expectIndex()
        expectColumns()
        val query = RecordQuery(
            index = INDEX, equals = listOf(TypedValue.Text("team")),
            from = Bound(TypedValue.Integer(2), false), to = Bound(TypedValue.Integer(9), true), descending = true,
            after = RecordCursor(listOf(TypedValue.Integer(4), TypedValue.Text("b"))), limit = 1, lock = LockMode.EXCLUSIVE,
        )
        sql.expectQuery(
            "SELECT count(*) FROM $TABLE WHERE tenant_id = ? AND group_key = ? AND rank > ? AND rank <= ?",
            listOf("rot", "team", 2L, 9L), RecordRowsProbe(emptyList(), listOf(listOf(27L))),
        )
        assertEquals(27L, store.count(tx, tenant, TABLE, query))
    }

    /** @spec SPEC-446 Nr. 3 f) · ohne Index steht der Primärschlüssel für Ordnung und Grenzen */
    @Test
    fun `ohne Index gilt der Primärschlüssel`() {
        expectKey()
        expectColumns()
        sql.expectQuery(
            "SELECT * FROM $TABLE WHERE tenant_id = ? AND id > ? ORDER BY id ASC NULLS LAST LIMIT ?",
            listOf("rot", "a", 2), rows("b", "team", 1),
        )
        val query = RecordQuery(from = Bound(TypedValue.Text("a"), false), limit = 2)
        assertEquals(RecordPage(listOf(record("b", "team", 1))), store.find(tx, tenant, TABLE, query))
    }

    /** @spec SPEC-446 Nr. 3 d) und f) · geteilte Schlüssel-Sperre und Cursor der bestätigten Primärschlüsselseite */
    @Test
    fun `gesperrte Primärschlüsselseite liest nach der Sperre und nutzt jede Ordnungsspalte einmal`() {
        expectKey()
        expectColumns()
        val page = "SELECT * FROM $TABLE WHERE tenant_id = ? ORDER BY id ASC NULLS LAST LIMIT ?"
        sql.expectQuery(page, listOf("rot", 1), rows("b", "team", 1))
        sql.expectAdvisory("pg_advisory_xact_lock_shared", "rot b")
        sql.expectQuery(page, listOf("rot", 1), rows("b", "team", 2))
        sql.expectQuery(
            "SELECT 1 FROM $TABLE WHERE tenant_id = ? AND (((id > ? OR id IS NULL))) LIMIT 1",
            listOf("rot", "b"), RecordRowsProbe(emptyList(), listOf(listOf(1))),
        )
        val query = RecordQuery(limit = 1, lock = LockMode.SHARED)
        assertEquals(
            RecordPage(listOf(record("b", "team", 2)), RecordCursor(listOf(TypedValue.Text("b")))),
            store.find(tx, tenant, TABLE, query),
        )
    }

    /**
     * Bindung des Abbruchs an `find` mit Sperre: `work` schreibt den Satz w, danach ändern sich die Schlüssel bei jedem
     * der drei Versuche, `find` meldet `CONFLICT`, `work` fängt es und kehrt normal zurück. `execute` endet mit einer
     * Ausnahme ohne Fehlercode, und die Verbindung sieht kein `commit`: Auch w ist nicht festgeschrieben.
     *
     * @spec SPEC-441 Nr. 2 a)
     * @spec SPEC-441 Nr. 9
     */
    @Test
    fun `instabile gesperrte Seite bricht die Transaktion ab, auch wenn work das CONFLICT faengt`() {
        val events = mutableListOf<String>()
        expectConstraintName()
        expectColumns()
        expectKey()
        sql.expectAdvisory("pg_advisory_xact_lock", "rot w")
        sql.expectUpdate(
            "INSERT INTO $TABLE (tenant_id, id, group_key, rank) VALUES (?, ?, ?, ?)", listOf("rot", "w", "team", 1L), 1,
        )
        repeat(3) { expectAttempt("a", "b") }
        assertThrows<IllegalStateException> {
            PostgresUnitOfWork({ connection(events) }).execute(TransactionScope.Tenant(tenant)) { transaction ->
                store.insert(transaction, tenant, TABLE, record("w", "team", 1))
                val conflict = assertThrows<TransactionFailed> {
                    store.find(transaction, tenant, TABLE, RecordQuery(limit = 2, lock = LockMode.SHARED))
                }
                assertEquals(TransactionFailed.Kind.CONFLICT, conflict.kind)
            }
        }
        assertEquals(listOf("rollback"), events)
    }

    /**
     * Ein Versuch, den `find` mit Sperre auf seinen Sicherungspunkt zurückrollt, bricht nicht ab: Nach einem Wechsel
     * bleibt die Folge im zweiten Versuch gleich, und `execute` schreibt fest.
     *
     * @spec SPEC-441 Nr. 2 a)
     */
    @Test
    fun `ein wiederholter Versuch der gesperrten Seite laesst die Transaktion fortsetzbar`() {
        val events = mutableListOf<String>()
        expectKey()
        expectColumns()
        expectAttempt("a", "b")
        expectAttempt("b", "b")
        val page = PostgresUnitOfWork({ connection(events) }).execute(TransactionScope.Tenant(tenant)) { transaction ->
            store.find(transaction, tenant, TABLE, RecordQuery(limit = 2, lock = LockMode.SHARED))
        }
        assertEquals(RecordPage(listOf(record("b", "team", 1))), page)
        assertEquals(listOf("commit"), events)
    }

    /** Ein Versuch der gesperrten Seite: liest [first], sperrt es und liest [second]. */
    private fun expectAttempt(first: String, second: String) {
        val page = "SELECT * FROM $TABLE WHERE tenant_id = ? ORDER BY id ASC NULLS LAST LIMIT ?"
        sql.expectQuery(page, listOf("rot", 2), rows(first, "team", 1))
        sql.expectAdvisory("pg_advisory_xact_lock_shared", "rot $first")
        sql.expectQuery(page, listOf("rot", 2), rows(second, "team", 1))
    }

    private fun connection(events: MutableList<String>): Connection = Proxy.newProxyInstance(
        Connection::class.java.classLoader,
        arrayOf(Connection::class.java),
    ) { _, method, _ ->
        when (method.name) {
            "commit", "rollback" -> events.add(method.name).let { null }
            "close", "setAutoCommit", "setTransactionIsolation" -> null
            else -> error("nicht erwartet: ${method.name}")
        }
    } as Connection

    /** @spec SPEC-446 Nr. 3 f) und h) · unbekannter Index und unpassende Präfixe Grenzen und Cursor sind Programmfehler */
    @Test
    fun `ungültige Abfragen scheitern vor der Satzabfrage`() {
        sql.expectQuery(INDEX_SQL, listOf(TABLE, "missing_index"), emptyRows())
        assertThrows<IllegalArgumentException> { store.find(tx, tenant, TABLE, RecordQuery(index = "missing_index", limit = 2)) }
        expectIndex()
        val query = RecordQuery(index = INDEX, equals = listOf(TypedValue.Text("team")), limit = 2)
        assertThrows<IllegalArgumentException> {
            store.find(tx, tenant, TABLE, query.copy(equals = listOf(null, null, null)))
        }
        expectColumns()
        assertThrows<IllegalArgumentException> {
            store.find(tx, tenant, TABLE, query.copy(from = Bound(TypedValue.Text("falscher Typ"), true)))
        }
        expectKey()
        assertThrows<IllegalArgumentException> {
            store.find(tx, tenant, TABLE, query.copy(after = RecordCursor(listOf(null))))
        }
        assertThrows<IllegalArgumentException> {
            store.find(tx, tenant, TABLE, query.copy(after = RecordCursor(listOf(TypedValue.Bool(false), null))))
        }
    }

    private fun expectIndex() {
        sql.expectQuery(INDEX_SQL, listOf(TABLE, INDEX),
            RecordRowsProbe(emptyList(), listOf(listOf("tenant_id"), listOf("group_key"), listOf("rank"))))
    }

    private fun expectConstraintName() {
        sql.expectQuery(
            "SELECT conname FROM pg_constraint WHERE conrelid = to_regclass(?) AND contype = 'p'",
            listOf(TABLE), RecordRowsProbe(emptyList(), listOf(listOf("probe_pk"))),
        )
    }

    private fun expectKey() {
        sql.expectQuery(KEY_SQL, listOf(TABLE), RecordRowsProbe(emptyList(), listOf(listOf("tenant_id"), listOf("id"))))
    }

    private fun expectColumns() {
        sql.expectQuery("SELECT * FROM $TABLE WHERE FALSE", emptyList(), emptyRows())
    }

    private fun rows(id: String, group: String?, rank: Long?) =
        RecordRowsProbe(COLUMNS, listOf(listOf("rot", id, group, rank)))

    private fun emptyRows() = RecordRowsProbe(COLUMNS, emptyList())

    private fun record(id: String, group: String?, rank: Long?) = Record(mapOf(
        "id" to TypedValue.Text(id), "group_key" to group?.let { TypedValue.Text(it) },
        "rank" to rank?.let { TypedValue.Integer(it) },
    ))

    private companion object {
        const val TABLE = "blf_probe"
        const val INDEX = "probe_group_rank"
        const val INDEX_SQL = "SELECT a.attname FROM pg_index i JOIN pg_class c ON c.oid = i.indexrelid " +
            "JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = ANY(i.indkey) " +
            "WHERE i.indrelid = to_regclass(?) AND c.relname = ? ORDER BY array_position(i.indkey::int2[], a.attnum)"
        const val KEY_SQL = "SELECT a.attname FROM pg_index i JOIN pg_attribute a ON a.attrelid = i.indrelid " +
            "AND a.attnum = ANY(i.indkey) WHERE i.indrelid = to_regclass(?) AND i.indisprimary ORDER BY " +
            "array_position(i.indkey::int2[], a.attnum)"
        val COLUMNS = listOf(
            RecordSqlColumn("tenant_id", "text"), RecordSqlColumn("id", "text"),
            RecordSqlColumn("group_key", "text"), RecordSqlColumn("rank", "int8"),
        )
    }
}
