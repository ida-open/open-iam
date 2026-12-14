package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.Bound
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordViolation
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Operationen von `RecordStore` und Felder von `Tenant`, die der Adapter auf der Mandantentabelle der Altform
 * `durchstich-mandant.sql` und eigenen Satztabellen umsetzt, gegen PostgreSQL (LH-FA-02, LH-FA-36, SPEC-446 Nr. 3 und
 * SPEC-441 Nr. 3): `insertIfAbsent`, `delete`, `count`, `find` mit `from`, `descending`, `after` und `next`,
 * `RecordViolation` für Primärschlüssel, eindeutigen Index, Fremdschlüssel, `check` und `required`, die Prüfung des
 * Geltungsraums jeder Operation und die fünf Felder des Mandantensatzes. Die Tabellen `blf_durchstich_record_parent`
 * und `blf_durchstich_record_child` deklariert die Modulressource `durchstich-record` (Kopie unter
 * `ddl/schemaableitung/module/`) mit dem Verweis, sodass `eraseTenant` sie leert; angelegt werden sie vom Test selbst,
 * samt eindeutigem Index, `check` und Trigger. Beide Mandanten führen dieselben Kennungen, sodass allein `tenant_id`
 * sie trennt.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class RecordstoreUndMandantensatzIntegrationTest {
    private lateinit var jdbcUrl: String
    private val connections = { DriverManager.getConnection(jdbcUrl) }
    private val unitOfWork = PostgresUnitOfWork(connections)
    private val tenants = PostgresTenantRegistry()
    private val records = PostgresRecordStore(
        DdlFixtureQuellen.modulKopien("schemaableitung"), listOf(DdlFixtureQuellen.SYSTEM_RECORD_MODUL),
    )
    private val parent = "blf_durchstich_record_parent"
    private val child = "blf_durchstich_record_child"
    private val installation = "blf_installation_durchstich_record"

    @BeforeAll
    fun schema(umgebung: PersistenzTestumgebung) {
        jdbcUrl = umgebung.leereDatenbank()
        umgebung.sql(jdbcUrl, PersistenzTestumgebung.altform("durchstich-mandant.sql"))
        umgebung.sql(jdbcUrl, TABLES)
    }

    private fun <T> tx(tenant: TenantId, work: (Transaction) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenant), work)

    private fun newTenant(): TenantId = TenantId("t-" + UUID.randomUUID().toString().take(8)).also {
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(it, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
    }

    private fun text(value: String) = TypedValue.Text(value)

    private fun row(id: String, grp: String? = null, rank: Long? = null, note: String? = null, code: String? = null) =
        Record(
            mapOf(
                "id" to text(id), "grp" to grp?.let(::text), "rank" to rank?.let { TypedValue.Integer(it) },
                "note" to note?.let(::text), "code" to code?.let(::text),
            ),
        )

    private fun key(id: String) = listOf<TypedValue>(text(id))

    private fun get(tenant: TenantId, id: String, table: String = parent) =
        tx(tenant) { records.get(it, tenant, table, key(id), LockMode.NONE) }?.fields?.filterValues { it != null }

    private fun insert(tenant: TenantId, vararg rows: Record) =
        tx(tenant) { tx -> rows.forEach { records.insert(tx, tenant, parent, it) } }

    private fun query(
        vararg equals: String?,
        from: Bound? = null,
        to: Bound? = null,
        descending: Boolean = false,
        after: io.github.pt9912.openiam.blf.api.RecordCursor? = null,
        limit: Int = 100,
        index: String? = "durchstich_record_parent_grp_rank",
    ) = RecordQuery(index, equals.map { it?.let(::text) }, from, to, descending, after, limit)

    private fun ids(tenant: TenantId, query: RecordQuery) =
        tx(tenant) { records.find(it, tenant, parent,
            query) }.records.map { (it.fields["id"] as TypedValue.Text).value }

    /** `equals` über beide Spalten des Index `(grp, rank)`. */
    private fun twoColumns(grp: String?, rank: Long?) = RecordQuery(
        "durchstich_record_parent_grp_rank",
        listOf(grp?.let(::text), rank?.let { TypedValue.Integer(it) }),
        limit = 100,
    )

    private fun at(value: Long, inclusive: Boolean) = Bound(TypedValue.Integer(value), inclusive)

    private fun violation(tenant: TenantId, call: (Transaction) -> Unit): RecordViolation =
        assertThrows(RecordViolation::class.java) { tx(tenant) { call(it) } }

    /** @spec SPEC-446 Nr. 3 g) und j) · belegter Primärschlüssel und Vergleich von Text */
    @Test
    fun `insertIfAbsent legt an, meldet false bei belegtem Schlüssel und lässt den Datensatz stehen`() {
        val a = newTenant()
        val b = newTenant()
        insert(b, row("ia", "g", 1, "aus B"))
        assertTrue(tx(a) { records.insertIfAbsent(it, a, parent, row("ia", "g", 1, "erste")) })
        assertFalse(tx(a) { records.insertIfAbsent(it, a, parent, row("ia", "h", 2, "zweite")) })
        assertEquals(row("ia", "g", 1, "erste").fields.filterValues { it != null }, get(a, "ia"))
        assertEquals("aus B", (get(b, "ia")?.get("note") as TypedValue.Text).value)
        assertTrue(tx(a) { records.insertIfAbsent(it, a, parent, row("IA", "g", 1, "andere Schreibweise")) })
        tx(a) { records.insert(it, a, parent, row("code-1", code = "c1")) }
        val unique = violation(a) { records.insertIfAbsent(it, a, parent, row("code-2", code = "c1")) }
        assertEquals("durchstich_record_parent_code", unique.constraint)
        assertNull(get(a, "code-2"))
    }

    /**
     * @spec SPEC-446 Nr. 3 g) · Meldung von Tabelle und Constraint
     * @spec SPEC-300 Nr. 6 · kein Bezug auf Daten des anderen Mandanten in der Meldung
     */
    @Test
    fun `eine Verletzung nennt Tabelle und Constraint ohne Wert und ohne anderen Mandanten`() {
        val a = newTenant()
        val b = newTenant()
        insert(b, row("dup", code = "cb"))
        insert(a, row("dup", note = "aus A", code = "ca"))
        val taken = violation(a) { records.insert(it, a, parent, row("dup", note = "zweite")) }
        assertEquals(parent to "primary_key", taken.table to taken.constraint)
        val unique = violation(a) { records.insert(it, a, parent, row("other", code = "ca")) }
        assertEquals(parent to "durchstich_record_parent_code", unique.table to unique.constraint)
        val change = violation(a) {
            records.insert(it, a, parent, row("third", code = "x"))
            records.update(
                it, a, parent, key("third"), Record(mapOf("code" to text("x"))), Record(mapOf("code" to text("ca"))),
            )
        }
        assertEquals("durchstich_record_parent_code", change.constraint)
        for (failure in listOf(taken, unique, change)) {
            val hints = failure.message.orEmpty()
            assertFalse(listOf(b.value, a.value, "aus A", "cb", "ca").any { it in hints }, hints)
        }
        assertNull(get(a, "other"))
        assertEquals("aus A", (get(a, "dup")?.get("note") as TypedValue.Text).value)
        insert(a, row("no-code-1"), row("no-code-2"))
        assertNotNull(get(a, "no-code-2"))
    }

    /** @spec SPEC-446 Nr. 3 g) · doppelter Primärschlüssel und Rollback */
    @Test
    fun `zweites insert derselben Transaktion meldet primary_key und rollt das erste insert zurück`() {
        val tenant = newTenant()
        val duplicate = violation(tenant) { transaction ->
            records.insert(transaction, tenant, parent, row("same"))
            assertFalse(records.insertIfAbsent(transaction, tenant, parent, row("same")))
            records.insert(transaction, tenant, parent, row("same"))
        }
        assertEquals(parent to "primary_key", duplicate.table to duplicate.constraint)
        assertNull(get(tenant, "same"))
    }

    /** @spec SPEC-446 Nr. 3 g) · Konflikt zweier konkurrierender Anlagen */
    @Test
    fun `konkurrierende Inserts lassen genau einen Gewinner und melden dem anderen die Kollision`() {
        val tenant = newTenant()
        val start = CyclicBarrier(2)
        val outcomes = Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val tasks = List(2) { threads.submit(Callable {
                runCatching {
                    tx(tenant) { transaction ->
                        start.await(5, TimeUnit.SECONDS)
                        records.insert(transaction, tenant, parent, row("race"))
                    }
                }
            }) }
            tasks.map { it.get(10, TimeUnit.SECONDS) }
        }
        assertEquals(1, outcomes.count { it.isSuccess })
        when (val loser = outcomes.single { it.isFailure }.exceptionOrNull()) {
            is RecordViolation -> assertEquals(parent to "primary_key", loser.table to loser.constraint)
            is TransactionFailed -> assertEquals(TransactionFailed.Kind.CONFLICT, loser.kind)
            else -> throw AssertionError("Erwartet wurde eine Kollision am Primärschlüssel", loser)
        }
        assertNotNull(get(tenant, "race"))
    }

    /** @spec SPEC-446 Nr. 3 g) · Check- und Restrict-Verletzungen */
    @Test
    fun `check und restrict werden mit dem Constraint aus den Serverfeldern gemeldet`() {
        val tenant = newTenant()
        val check = violation(tenant) { records.insert(it, tenant, parent, row("bad-rank", rank = -1)) }
        assertEquals(parent to "durchstich_record_parent_rank_check", check.table to check.constraint)
        assertNull(get(tenant, "bad-rank"))
        insert(tenant, row("restricted"))
        val restrict = violation(tenant) {
            records.delete(it, tenant, parent, key("restricted"), Record(emptyMap()))
        }
        assertEquals(parent to "durchstich_record_restrict", restrict.table to restrict.constraint)
        assertNotNull(get(tenant, "restricted"))
    }

    /**
     * @spec SPEC-446 Nr. 3 g) · Pflichtspalte und Fremdschlüssel ohne Erfolg
     * @spec SPEC-256 Nr. 11 · Fremdschlüssel je Mandant
     */
    @Test
    fun `required und Fremdschlüssel sind RecordViolation mit Spalte oder Name des Constraints`() {
        val a = newTenant()
        val b = newTenant()
        insert(a, row("p1"))
        insert(b, row("p2"))
        tx(a) { records.insert(it, a, child, Record(mapOf("id" to text("c1"), "parent" to text("p1")))) }
        val required = violation(a) { records.insert(it, a, child, Record(mapOf("id" to text("c0")))) }
        assertEquals(child to "parent", required.table to required.constraint)
        val missing = violation(a) {
            records.insert(it, a, child, Record(mapOf("id" to text("c0"), "parent" to text("missing"))))
        }
        assertEquals(child to "durchstich_record_child_parent", missing.table to missing.constraint)
        val acrossTenants = violation(a) {
            records.insert(it, a, child, Record(mapOf("id" to text("c0"), "parent" to text("p2"))))
        }
        assertEquals("durchstich_record_child_parent", acrossTenants.constraint)
        val moved = violation(a) {
            records.update(
                it, a, child, key("c1"), Record(mapOf("parent" to text("p1"))),
                Record(mapOf("parent" to text("missing"))),
            )
        }
        assertEquals("durchstich_record_child_parent", moved.constraint)
        val referenced = violation(a) { records.delete(it, a, parent, key("p1"), row("p1")) }
        assertEquals("durchstich_record_child_parent", referenced.constraint)
        assertNotNull(get(a, "p1"))
        assertEquals(text("p1"), get(a, "c1", child)?.get("parent"))
    }

    /** @spec SPEC-446 Nr. 3 e) · Löschen per Compare-and-Set */
    @Test
    fun `delete wirkt allein bei passendem expected`() {
        val a = newTenant()
        val b = newTenant()
        insert(a, row("d1", "g", 1, "x"), row("d2", "g", 2, "y"), row("shared", note = "A"))
        insert(b, row("only-b", note = "nur B"), row("shared", note = "B"))
        tx(a) { tx ->
            assertFalse(records.delete(tx, a, parent, key("d1"), Record(mapOf("note" to text("anders")))))
            val second = Record(linkedMapOf("note" to text("x"), "rank" to TypedValue.Integer(9)))
            assertFalse(records.delete(tx, a, parent, key("d1"), second))
            assertFalse(records.delete(tx, a, parent, key("d1"), Record(mapOf("code" to text("c")))))
            assertFalse(records.delete(tx, a, parent, key("absent"), Record(emptyMap())))
            assertFalse(records.delete(tx, a, parent, key("only-b"), Record(mapOf("note" to text("nur B")))))
        }
        assertNotNull(get(a, "d1"))
        assertNotNull(get(b, "only-b"))
        tx(a) { tx ->
            assertTrue(records.delete(tx, a, parent, key("d2"), Record(linkedMapOf("code" to null,
                "note" to text("y")))))
            assertTrue(records.delete(tx, a, parent, key("d1"), Record(mapOf("note" to text("x")))))
            assertTrue(records.delete(tx, a, parent, key("shared"), Record(mapOf("note" to text("A")))))
            assertFalse(records.delete(tx, a, parent, key("d1"), Record(mapOf("note" to text("x")))))
        }
        assertEquals(listOf(null, null, null), listOf(get(a, "d1"), get(a, "d2"), get(a, "shared")))
        assertEquals(text("B"), get(b, "shared")?.get("note"))
    }

    private fun seed(a: TenantId, b: TenantId) {
        insert(
            a,
            row("r1", "g1", 3), row("r2", "g1", 1), row("r3", "g1", 2), row("r4", "g1"), row("r5", "g2", 1), row("r6"),
            row("r7", rank = 5), row("r8", "g1", 2), row("d1", "d", 1), row("d2", "d", 2), row("d3", "d", 2),
            row("d4", "d", 3),
        )
        insert(b, row("r1", "g1", 2), row("r2", "g1", 7), row("b1", "g1", 4), row("d0", "d", 0), row("d9", "d", 9))
    }

    /** @spec SPEC-446 Nr. 3 f) · Reihenfolge, Filter und Grenzinklusion der Indexabfrage */
    @Test
    fun `find ordnet nach Index und Primärschlüssel, begrenzt mit from und to und kehrt mit descending um`() {
        val a = newTenant()
        seed(a, newTenant())
        val all = listOf("d1", "d2", "d3", "d4", "r2", "r3", "r8", "r1", "r4", "r5", "r7", "r6")
        assertEquals(all, ids(a, query()))
        assertEquals(listOf("r2", "r3", "r8", "r1", "r4"), ids(a, query("g1")))
        assertEquals(listOf("r7", "r6"), ids(a, query(null)))
        assertEquals(listOf("r4"), ids(a, twoColumns("g1", null)))
        assertEquals(listOf("r3", "r8"), ids(a, twoColumns("g1", 2)))
        assertEquals(listOf("r6"), ids(a, twoColumns(null, null)))
        assertEquals(listOf("r3", "r8", "r1"), ids(a, query("g1", from = at(2, true))))
        assertEquals(listOf("r1"), ids(a, query("g1", from = at(2, false))))
        assertEquals(listOf("r3", "r8"), ids(a, query("g1", from = at(2, true), to = at(2, true))))
        assertEquals(listOf("r2", "r3", "r8"), ids(a, query("g1", to = at(2, true))))
        assertEquals(listOf("r2"), ids(a, query("g1", to = at(2, false))))
        val fromG1 = ids(a, query(from = Bound(text("g1"), true)))
        assertEquals(listOf("r2", "r3", "r8", "r1", "r4", "r5"), fromG1)
        assertEquals(all.reversed(), ids(a, query(descending = true)))
        assertEquals(listOf("d4", "d3", "d2", "d1"), ids(a, query("d", descending = true)))
        assertEquals(listOf("d4", "d3"), ids(a, query("d", descending = true, limit = 2)))
        assertEquals(listOf("r8", "r3"), ids(a, RecordQuery(query().index, listOf(text("g1"),
            TypedValue.Integer(2)), descending = true, limit = 9)))
        val byKey = ids(a, query(index = null))
        assertEquals(listOf("d1", "d2", "d3", "d4", "r1", "r2", "r3", "r4", "r5", "r6", "r7", "r8"), byKey)
        assertEquals(byKey.reversed(), ids(a, query(index = null, descending = true)))
    }

    /** @spec SPEC-446 Nr. 3 f) · next und after */
    @Test
    fun `next steht genau dann, wenn weitere Datensätze folgen, und after liefert die Seite dahinter`() {
        val a = newTenant()
        seed(a, newTenant())
        val all = listOf("d1", "d2", "d3", "d4", "r2", "r3", "r8", "r1", "r4", "r5", "r7", "r6")
        fun pages(first: RecordQuery): List<Pair<List<String>, Boolean>> {
            val result = ArrayList<Pair<List<String>, Boolean>>()
            var current = first
            while (true) {
                val page = tx(a) { records.find(it, a, parent, current) }
                result += page.records.map { (it.fields["id"] as TypedValue.Text).value } to (page.next != null)
                current = current.copy(after = page.next ?: return result)
            }
        }
        assertEquals(
            listOf(all.take(5) to true, all.subList(5, 10) to true, all.drop(10) to false), pages(query(limit = 5)),
        )
        assertEquals(listOf(all.take(6) to true, all.drop(6) to false), pages(query(limit = 6)))
        assertEquals(listOf(all.take(11) to true, all.drop(11) to false), pages(query(limit = 11)))
        assertEquals(listOf(all to false), pages(query(limit = 12)))
        assertEquals(listOf(all to false), pages(query(limit = 13)))
        assertEquals(listOf(emptyList<String>() to false), pages(query("none")))
        assertEquals(
            listOf(listOf("d4", "d3") to true, listOf("d2", "d1") to false), pages(query("d", descending = true,
                limit = 2)),
        )
        val reversed = all.sortedDescending()
        assertEquals(
            listOf(reversed.take(5) to true, reversed.subList(5, 10) to true, reversed.drop(10) to false),
            pages(query(index = null, descending = true, limit = 5)),
        )
        val first = tx(a) { records.find(it, a, parent, query("g1", limit = 2)) }
        val resized = ids(a, query("g1", limit = 3, after = first.next))
        assertEquals(listOf("r8", "r1", "r4"), resized)
    }

    /** @spec SPEC-446 Nr. 3 f) · Zählung mit Abfragefiltern je Mandant */
    @Test
    fun `count zählt ohne after, limit, descending und lock, mit equals, from und to, und je Mandant`() {
        val a = newTenant()
        val b = newTenant()
        seed(a, b)
        fun count(tenant: TenantId, query: RecordQuery) = tx(tenant) { records.count(it, tenant, parent, query) }
        assertEquals(5L, count(a, query("g1")))
        assertEquals(12L, count(a, query()))
        assertEquals(2L, count(a, query(null)))
        assertEquals(0L, count(a, query("none")))
        assertEquals(1L, count(a, twoColumns("g1", null)))
        assertEquals(2L, count(a, twoColumns("g1", 2)))
        assertEquals(1L, count(a, twoColumns(null, null)))
        assertEquals(3L, count(a, query("g1", from = at(2, true))))
        assertEquals(1L, count(a, query("g1", to = at(2, false))))
        assertEquals(6L, count(a, query(from = Bound(text("g1"), true))))
        val cursor = tx(a) { records.find(it, a, parent, query("g1", limit = 2)) }.next
        assertEquals(5L, count(a, query("g1", descending = true, after = cursor,
            limit = 1).copy(lock = LockMode.EXCLUSIVE)))
        assertEquals(3L, count(b, query("g1")))
        assertEquals(1L, count(b, query("d", from = at(5, true))))
    }

    /**
     * @spec SPEC-446 Nr. 3 a) · fremder Mandant bei allen RecordStore-Operationen
     * @spec SPEC-441 Nr. 2 g) · Geltungsraum ohne Daten fremder Mandanten
     */
    @Test
    fun `jede Operation mit dem Mandanten B ist in TENANT von A eine ScopeViolation ohne Kennung`() {
        val a = newTenant()
        val b = newTenant()
        insert(b, row("x", "g", 1, "nur B"))
        val calls = linkedMapOf<String, (Transaction, TenantId) -> Unit>(
            "get" to { tx, t -> records.get(tx, t, parent, key("x"), LockMode.SHARED) },
            "insert" to { tx, t -> records.insert(tx, t, parent, row("n")) },
            "insertIfAbsent" to { tx, t -> records.insertIfAbsent(tx, t, parent, row("n")) },
            "update" to { tx, t -> records.update(tx, t, parent, key("x"), row("x"),
                Record(mapOf("note" to text("y")))) },
            "delete" to { tx, t -> records.delete(tx, t, parent, key("x"), Record(emptyMap())) },
            "find" to { tx, t -> records.find(tx, t, parent, query("g", limit = 1)) },
            "count" to { tx, t -> records.count(tx, t, parent, query("g")) },
            "eraseTenant" to { tx, t -> records.eraseTenant(tx, t, 1) },
        )
        for ((name, call) in calls) {
            val failure = assertThrows(ScopeViolation::class.java, { tx(a) { call(it, b) } }, name)
            assertFalse(failure.message.orEmpty().contains(b.value), name)
            assertEquals(text("nur B"), get(b, "x")?.get("note"), name)
            val own = runCatching { tx(a) { call(it, a) } }.exceptionOrNull()
            assertNull(own, "$name: $own")
        }
        var rounds = 0
        while (tx(a) { records.eraseTenant(it, a, 1) } > 0) {
            assertTrue(++rounds < ERASE_CALLS, "eraseTenant mit A endet nicht bei 0")
        }
        assertNull(get(a, "x"))
        assertNull(get(a, "n"), "eraseTenant mit A ließ den Datensatz von A stehen")
        assertEquals(text("nur B"), get(b, "x")?.get("note"), "eraseTenant mit A änderte B")
    }

    /**
     * @spec SPEC-446 Nr. 3 a) · Sichtbarkeit des Installationssatzes
     * @spec SPEC-441 Nr. 2 a) und c) · gemeinsamer Rollback der Transaktion
     */
    @Test
    fun `Installationsdaten sind aus der Mandantentransaktion sichtbar und nehmen an deren Rollback teil`() {
        val a = newTenant()
        val b = newTenant()
        val shared = "installation-shared"
        val other = "installation-second"
        val rolledBack = "installation-rollback"
        fun installationRow(id: String, note: String) = Record(mapOf("id" to text(id), "note" to text(note)))
        tx(a) { tx ->
            records.insert(tx, a, parent, row(shared, note = "tenant"))
            records.insert(tx, null, installation, installationRow(shared, "one"))
            assertTrue(records.insertIfAbsent(tx, null, installation, installationRow(other, "two")))
            assertFalse(records.insertIfAbsent(tx, null, installation, installationRow(shared, "ignored")))
            assertTrue(records.update(
                tx, null, installation, key(shared), Record(mapOf("note" to text("one"))),
                Record(mapOf("note" to text("updated"))),
            ))
        }
        tx(b) { tx ->
            val saved = records.get(tx, null, installation, key(shared), LockMode.SHARED)
            assertEquals(mapOf("id" to text(shared), "note" to text("updated")), saved?.fields)
            assertEquals(2L, records.count(tx, null, installation, RecordQuery(limit = 1)))
            val byNote = RecordQuery(index = "durchstich_installation_note", limit = 1)
            val first = records.find(tx, null, installation, byNote)
            assertEquals(text(other), first.records.single().fields["id"])
            assertNotNull(first.next)
            val second = records.find(
                tx, null, installation,
                RecordQuery(index = "durchstich_installation_note", limit = 1, after = first.next),
            )
            assertEquals(text(shared), second.records.single().fields["id"])
            assertNull(second.next)
            assertFalse(records.delete(tx, null, installation, key(other), Record(mapOf("note" to text("one")))))
            assertTrue(records.delete(tx, null, installation, key(other), Record(mapOf("note" to text("two")))))
        }
        assertThrows(IllegalStateException::class.java) {
            tx(a) { tx ->
                records.insert(tx, a, parent, row(rolledBack))
                records.insert(tx, null, installation, installationRow(rolledBack, "rollback"))
                error("Rollback beider Datensätze")
            }
        }
        assertEquals(text("tenant"), get(a, shared)?.get("note"))
        assertNull(get(a, rolledBack))
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            assertNull(records.get(tx, null, installation, key(other), LockMode.NONE))
            assertNull(records.get(tx, null, installation, key(rolledBack), LockMode.NONE))
            assertEquals(1L, records.count(tx, null, installation, RecordQuery(limit = 1)))
        }
    }

    /** @spec SPEC-441 Nr. 2 g) (2) · Ablehnung vor SQL bei falschem Geltungsraum */
    @Test
    fun `falsche Mandantenpaarung wird bei allen RecordStore Operationen vor SQL abgewiesen`() {
        val tenant = newTenant()
        val key = key("none")
        val row = row("new")
        val empty = Record(emptyMap())
        val query = RecordQuery(limit = 1)
        val calls = listOf<(Transaction, TenantId?, String) -> Unit>(
            { tx, id, table -> records.get(tx, id, table, key, LockMode.NONE) },
            { tx, id, table -> records.insert(tx, id, table, row) },
            { tx, id, table -> records.insertIfAbsent(tx, id, table, row) },
            { tx, id, table -> records.update(tx, id, table, key, empty, empty) },
            { tx, id, table -> records.delete(tx, id, table, key, empty) },
            { tx, id, table -> records.find(tx, id, table, query) },
            { tx, id, table -> records.count(tx, id, table, query) },
        )
        for (call in calls) {
            for ((id, table) in listOf(tenant to "blf_installation_unknown_record", null to "blf_unknown_record")) {
                assertThrows(ScopeViolation::class.java) {
                    unitOfWork.execute(TransactionScope.Installation) { tx -> call(tx, id, table) }
                }
            }
        }
    }

    /** @spec SPEC-441 Nr. 3 d) · gespeicherter Mandantensatz mit since */
    @Test
    fun `der Mandantensatz gibt since`() {
        val id = newTenant()
        val since = Instant.parse("2030-03-04T05:06:07.123456Z")
        val base = Tenant(id, TenantState.ACTIVE, 1, since)
        fun find() = tx(id) { tenants.find(it, id, LockMode.NONE) }
        fun update(next: Tenant, expected: Long) =
            unitOfWork.execute(TransactionScope.Installation) { tenants.update(it, next, expected) }
        assertTrue(update(base, 1))
        assertEquals(base, find())
        val pending = base.copy(
            state = TenantState.DELETION_PENDING, version = 2, since = since.plusSeconds(10),
            deletionDueAt = Instant.parse("2030-04-05T00:00:00.000001Z"),
            locks = listOf(TenantLock(since.plusSeconds(10))),
        )
        assertTrue(update(pending, 1))
        assertEquals(pending, find())
        val keys = listOf("key-2", "key,1", "k\"3", "{x}", "", "a b")
        val started = pending.copy(
            version = 3, erasureStartedAt = Instant.parse("2030-04-06T07:08:09.654321Z"), keyDestructionPending = true,
            recordedDestroyedKeys = keys,
        )
        assertTrue(update(started, 2))
        assertEquals(started, find())
        assertFalse(update(started.copy(version = 4), 2))
        val cancelled = base.copy(state = TenantState.ACTIVE, version = 4, since = since.plusSeconds(20))
        assertTrue(update(cancelled, 3))
        assertEquals(cancelled, find())
    }

    private companion object {
        const val ERASE_CALLS = 10
        val TABLES = """
            CREATE TABLE IF NOT EXISTS blf_durchstich_record_parent (
                tenant_id text NOT NULL, id text NOT NULL, grp text, rank bigint, note text, code text,
                PRIMARY KEY (tenant_id, id),
                CONSTRAINT durchstich_record_parent_code UNIQUE (tenant_id, code),
                CONSTRAINT durchstich_record_parent_rank_check CHECK (rank >= 0)
            );
            CREATE INDEX IF NOT EXISTS durchstich_record_parent_grp_rank
                ON blf_durchstich_record_parent (tenant_id, grp, rank);
            CREATE OR REPLACE FUNCTION durchstich_record_restrict() RETURNS trigger
            LANGUAGE plpgsql AS ${'$'}${'$'}
            BEGIN
                RAISE SQLSTATE '23001' USING CONSTRAINT = 'durchstich_record_restrict';
            END;
            ${'$'}${'$'};
            CREATE OR REPLACE TRIGGER durchstich_record_restrict BEFORE DELETE ON blf_durchstich_record_parent
                FOR EACH ROW WHEN (OLD.id = 'restricted') EXECUTE FUNCTION durchstich_record_restrict();
            CREATE TABLE IF NOT EXISTS blf_installation_durchstich_record (
                id text PRIMARY KEY, note text
            );
            CREATE INDEX IF NOT EXISTS durchstich_installation_note ON blf_installation_durchstich_record (note);
            CREATE TABLE IF NOT EXISTS blf_durchstich_record_child (
                tenant_id text NOT NULL, id text NOT NULL, parent text NOT NULL,
                PRIMARY KEY (tenant_id, id),
                CONSTRAINT durchstich_record_child_parent FOREIGN KEY (tenant_id, parent)
                    REFERENCES blf_durchstich_record_parent (tenant_id, id)
            );
        """.trimIndent()
    }
}
