package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordPage
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.math.BigDecimal
import java.sql.DriverManager
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Der RecordStore hält alle nativen Spaltenwerte und die Sperren seiner Primärschlüssel in PostgreSQL. Die
 * Mandantentabellen des Falls deklariert die Modulressource `durchstich-record-values`, die Installationstabelle
 * `durchstich-record`; angelegt werden sie vom Test selbst.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class PostgresRecordValuesIntegrationTest {
    private lateinit var url: String
    private val store = PostgresRecordStore(
        DdlFixtureQuellen.modulKopien("schemaableitung"),
        listOf(DdlFixtureQuellen.SYSTEM_RECORD_MODUL, DdlFixtureQuellen.WERTE_RECORD_MODUL),
    )
    private val uow = PostgresUnitOfWork { DriverManager.getConnection(url) }

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        url = umgebung.leereDatenbank()
        DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { statement -> statement.execute(TABLES) }
        }
    }

    /** @spec SPEC-446 Nr. 3 c), e) und h) · Spaltenwerte, CAS und Abweisung unzulässiger Aufrufe */
    @Test
    fun `Spaltentypen erhalten Werte und unterscheiden JSON-null und false von SQL-NULL`() {
        val tenant = TenantId("types")
        val id = RecordValue.Uuid(UUID(1, 1))
        val record = Record(linkedMapOf(
            "order_id" to id,
            "label" to text("StAnd"),
            "amount" to RecordValue.Decimal(BigDecimal("123456789012.340")),
            "quantity" to TypedValue.Integer(Long.MAX_VALUE),
            "active" to TypedValue.Bool(false),
            "day" to RecordValue.Date(LocalDate.parse("2026-03-29")),
            "occurred_at" to RecordValue.DateTime(Instant.parse("2026-03-29T00:59:59.124567Z")),
            "payload" to RecordValue.Json("{\"a\":null,\"score\":1000,\"z\":[1,2]}"),
            "optional_payload" to null,
        ))
        inTenant(tenant) { tx -> store.insert(tx, tenant, VALUES, record) }
        assertEquals(record, inTenant(tenant) { tx -> store.get(tx, tenant, VALUES, listOf(id), LockMode.NONE) })
        assertNativeTypes()
        val expected = Record(mapOf(
            "amount" to RecordValue.Decimal(BigDecimal("123456789012.34")), "active" to TypedValue.Bool(false),
            "payload" to RecordValue.Json("{\"z\":[1,2],\"a\":null,\"score\":1.0e3}"), "optional_payload" to null,
        ))
        val change = Record(mapOf("active" to null, "optional_payload" to RecordValue.Json("null")))
        inTenant(tenant) { tx -> assertTrue(store.update(tx, tenant, VALUES, listOf(id), expected, change)) }
        val isJsonNull = RecordQuery("blf_record_values_optional", listOf(RecordValue.Json("null")), limit = 1)
        assertEquals(1L, inTenant(tenant) { tx -> store.count(tx, tenant, VALUES, isJsonNull) })
        val isSqlNull = isJsonNull.copy(equals = listOf(null))
        assertEquals(0L, inTenant(tenant) { tx -> store.count(tx, tenant, VALUES, isSqlNull) })
        assertThrows(IllegalArgumentException::class.java) {
            inTenant(tenant) { tx -> store.get(tx, tenant, VALUES, listOf(text(id.value.toString())), LockMode.SHARED) }
        }
        assertThrows(IllegalArgumentException::class.java) {
            inTenant(tenant) { tx ->
                store.update(tx, tenant, VALUES, listOf(id), change,
                    Record(mapOf("amount" to RecordValue.Decimal(BigDecimal("1.2345")))))
            }
        }
        assertEquals(Record(record.fields + change.fields),
            inTenant(tenant) { tx -> store.get(tx, tenant, VALUES, listOf(id), LockMode.NONE) })
    }

    /**
     * @spec SPEC-446 Nr. 3 j) · Textvergleich und UUID-Wertsemantik
     * @spec PERS-CT-14
     */
    @Test
    fun `PERS-CT-14 vergleicht Text buchstabengenau und UUID nach Wert`() {
        val tenant = TenantId("correlation")
        val upper = "A0E1B2C3-D4E5-4678-9123-0123456789AB"
        val lower = upper.lowercase(java.util.Locale.ROOT)
        fun correlation(value: String) = Record(mapOf("correlation_id" to text(value), "marker" to text(value)))
        val upperRecord = correlation(upper)
        val lowerRecord = correlation(lower)
        inTenant(tenant) { tx ->
            assertTrue(store.insertIfAbsent(tx, tenant, CORRELATIONS, upperRecord))
            assertTrue(store.insertIfAbsent(tx, tenant, CORRELATIONS, lowerRecord))
            assertFalse(store.insertIfAbsent(tx, tenant, CORRELATIONS, upperRecord))
        }
        inTenant(tenant) { tx ->
            assertEquals(upperRecord, store.get(tx, tenant, CORRELATIONS, listOf(text(upper)), LockMode.EXCLUSIVE))
            val exactLower = RecordQuery("blf_record_correlation_marker", listOf(text(lower)), limit = 2)
            assertEquals(listOf(lowerRecord), store.find(tx, tenant, CORRELATIONS, exactLower).records)
            assertEquals(lowerRecord, independent().execute(TransactionScope.Tenant(tenant)) { other ->
                store.get(other, tenant, CORRELATIONS, listOf(text(lower)), LockMode.EXCLUSIVE)
            })
        }
        inTenant(tenant) { tx ->
            val record = Record(mapOf("record_id" to RecordValue.Uuid(UUID.fromString(upper))))
            val alias = Record(mapOf("record_id" to RecordValue.Uuid(UUID.fromString(lower))))
            assertTrue(store.insertIfAbsent(tx, tenant, UUIDS, record))
            assertFalse(store.insertIfAbsent(tx, tenant, UUIDS, alias))
            val key = listOf(alias.fields.getValue("record_id")!!)
            assertEquals(record, store.get(tx, tenant, UUIDS, key, LockMode.NONE))
        }
    }

    /** @spec SPEC-446 Nr. 3 d) · exklusiver fehlender Schlüssel bis zum Rollback */
    @Test
    fun `ein fehlender Schlüssel sperrt Anlage und gibt den Schreibweg nach Abort frei`() {
        val tenant = TenantId("missing")
        val other = TenantId("other")
        val key = listOf(text("pair"), text("X"))
        val record = Record(mapOf("part_a" to key[0], "part_b" to key[1]))
        val waiterPid = CompletableFuture<Int>()
        Executors.newSingleThreadExecutor().use { executor ->
            lateinit var waiter: java.util.concurrent.Future<Boolean>
            assertThrows(Abort::class.java) {
                inTenant(tenant) { tx ->
                    assertNull(store.get(tx, tenant, KEYS, key, LockMode.EXCLUSIVE))
                    waiter = executor.submit<Boolean> {
                        worker(waiterPid).execute(TransactionScope.Tenant(tenant)) { waiting ->
                            store.insertIfAbsent(waiting, tenant, KEYS, record)
                        }
                    }
                    awaitWait(waiterPid)
                    assertNull(store.get(tx, tenant, KEYS, key, LockMode.SHARED))
                    inIndependent(tenant, KEYS, listOf(text("pair"), text("x")))
                    inIndependent(other, KEYS, key)
                    inIndependent(tenant, OTHER_KEYS, key)
                    throw Abort()
                }
            }
            assertTrue(waiter.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
        }
        assertEquals(record, inTenant(tenant) { tx -> store.get(tx, tenant, KEYS, key, LockMode.NONE) })
    }

    /** @spec SPEC-446 Nr. 3 a) und d) · Sperre des Installationsschlüssels über Geltungsräume */
    @Test
    fun `fehlende Installationsschlüssel sind unabhängig vom Transaktionsscope gesperrt`() {
        val firstTenant = TransactionScope.Tenant(TenantId("installation_first"))
        val secondTenant = TransactionScope.Tenant(TenantId("installation_second"))
        checkInstallationLock(TransactionScope.Installation, firstTenant, "installation-to-tenant")
        checkInstallationLock(firstTenant, secondTenant, "tenant-to-tenant")
    }

    private fun checkInstallationLock(holder: TransactionScope, requester: TransactionScope, id: String) {
        val key = listOf(text(id))
        val independentRecord = Record(mapOf("id" to text("$id-independent")))
        val requesterPid = CompletableFuture<Int>()
        Executors.newSingleThreadExecutor().use { executor ->
            val awaiting = uow.execute(holder) { tx ->
                assertNull(store.get(tx, null, INSTALLATION, key, LockMode.EXCLUSIVE))
                val waiter = executor.submit<Record?> {
                    worker(requesterPid).execute(requester) { competing ->
                        store.get(competing, null, INSTALLATION, key, LockMode.EXCLUSIVE)
                    }
                }
                awaitWait(requesterPid)
                assertFalse(waiter.isDone)
                independent().execute(requester) { other ->
                    assertTrue(store.insertIfAbsent(other, null, INSTALLATION, independentRecord))
                }
                waiter
            }
            assertNull(awaiting.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
        }
    }

    /** @spec SPEC-446 Nr. 3 d) · Vorrang bei gesperrter Indexsuche */
    @Test
    fun `wartende exklusive Suche hat Vorrang und der geteilte Halter liest erneut`() {
        checkPriority(TenantId("find_get"), useFind = true)
        checkPriority(TenantId("get_find"), useFind = false)
    }

    private fun checkPriority(tenant: TenantId, useFind: Boolean) {
        val key = listOf(text("pair"), text("member"))
        val record = Record(mapOf("part_a" to key[0], "part_b" to key[1]))
        inTenant(tenant) { tx -> store.insert(tx, tenant, KEYS, record) }
        val exclusivePid = CompletableFuture<Int>()
        val laterPid = CompletableFuture<Int>()
        val exclusiveEntered = CountDownLatch(1)
        val release = CountDownLatch(1)
        Executors.newFixedThreadPool(2).use { executor ->
            try {
                val (first, later) = inTenant(tenant) { tx ->
                    assertEquals(record, lockedRead(tx, tenant, key, !useFind, LockMode.SHARED))
                    val exclusive = executor.submit<Record?> {
                        worker(exclusivePid).execute(TransactionScope.Tenant(tenant)) { other ->
                            lockedRead(other, tenant, key, useFind, LockMode.EXCLUSIVE).also {
                                exclusiveEntered.countDown()
                                assertTrue(release.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                            }
                        }
                    }
                    awaitWait(exclusivePid)
                    assertEquals(record, lockedRead(tx, tenant, key, useFind, LockMode.SHARED))
                    val shared = executor.submit<Record?> {
                        worker(laterPid).execute(TransactionScope.Tenant(tenant)) { other ->
                            lockedRead(other, tenant, key, !useFind, LockMode.SHARED)
                        }
                    }
                    awaitWait(laterPid)
                    exclusive to shared
                }
                assertTrue(exclusiveEntered.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                assertFalse(later.isDone)
                release.countDown()
                assertEquals(record, first.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                assertEquals(record, later.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
            } finally {
                release.countDown()
            }
        }
    }

    /** @spec SPEC-446 Nr. 3 d) und f) · gelieferte Indexzeilen und Reihenfolge nach dem Warten */
    @Test
    fun `gesperrte Indexseite prüft nach dem Warten die Reihenfolge und gibt den alten Schlüssel frei`() {
        val tenant = TenantId("page_changed")
        val stale = rank("stale", 1)
        val current = rank("current", 2)
        val moved = rank("stale", 3)
        inTenant(tenant) { tx ->
            store.insert(tx, tenant, RANKS, stale)
            store.insert(tx, tenant, RANKS, current)
        }
        val readerPid = CompletableFuture<Int>()
        val readerHasPage = CompletableFuture<RecordPage>()
        val release = CountDownLatch(1)
        val query = RecordQuery("blf_record_rank_order", limit = 1, lock = LockMode.EXCLUSIVE)
        Executors.newFixedThreadPool(2).use { executor ->
            try {
                val reader = inTenant(tenant) { tx ->
                    assertEquals(stale, store.get(tx, tenant, RANKS, listOf(text("stale")), LockMode.EXCLUSIVE))
                    val task = executor.submit {
                        worker(readerPid).execute(TransactionScope.Tenant(tenant)) { waiting ->
                            readerHasPage.complete(store.find(waiting, tenant, RANKS, query))
                            assertTrue(release.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                        }
                    }
                    awaitWait(readerPid)
                    assertTrue(store.update(tx, tenant, RANKS, listOf(text("stale")), stale,
                        Record(mapOf("rank" to moved.fields.getValue("rank")))))
                    task
                }
                assertEquals(listOf(current), readerHasPage.get(TIMEOUT_SECONDS, TimeUnit.SECONDS).records)
                val nextWaiterPid = CompletableFuture<Int>()
                val next = executor.submit<Record?> {
                    worker(nextWaiterPid).execute(TransactionScope.Tenant(tenant)) { waiting ->
                        store.get(waiting, tenant, RANKS, listOf(text("current")), LockMode.SHARED)
                    }
                }
                awaitWait(nextWaiterPid)
                assertEquals(moved, independent().execute(TransactionScope.Tenant(tenant)) { tx ->
                    store.get(tx, tenant, RANKS, listOf(text("stale")), LockMode.EXCLUSIVE)
                })
                release.countDown()
                reader.get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                assertEquals(current, next.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
            } finally {
                release.countDown()
            }
        }
    }

    private fun rank(id: String, rank: Long) = Record(mapOf("id" to text(id), "rank" to TypedValue.Integer(rank)))

    private fun lockedRead(tx: Transaction, tenant: TenantId, key: List<RecordValue>, find: Boolean, mode: LockMode) =
        if (find) store.find(tx, tenant, KEYS, RecordQuery(null, key, limit = 1, lock = mode)).records.single()
        else store.get(tx, tenant, KEYS, key, mode)

    private fun inIndependent(tenant: TenantId, table: String, key: List<RecordValue>) {
        assertNull(independent().execute(TransactionScope.Tenant(tenant)) { tx ->
            store.get(tx, tenant, table, key, LockMode.EXCLUSIVE)
        })
    }

    private fun independent() = PostgresUnitOfWork {
        DriverManager.getConnection(url).also { connection ->
            connection.createStatement().use { it.execute("SET lock_timeout TO '1s'") }
        }
    }

    private fun worker(pid: CompletableFuture<Int>) = PostgresUnitOfWork {
        DriverManager.getConnection(url).also { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT pg_backend_pid()").use { rows ->
                    rows.next()
                    pid.complete(rows.getInt(1))
                }
            }
        }
    }

    private fun awaitWait(backend: CompletableFuture<Int>) {
        val pid = backend.get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        val until = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS)
        DriverManager.getConnection(url).use { connection ->
            connection.prepareStatement(
                "SELECT EXISTS (SELECT 1 FROM pg_locks WHERE locktype = 'advisory' AND pid = ? AND NOT granted)",
            ).use { statement ->
                statement.setInt(1, pid)
                while (System.nanoTime() < until) {
                    if (statement.executeQuery().use { rows -> rows.next(); rows.getBoolean(1) }) return
                    Thread.sleep(10)
                }
            }
        }
        error("PostgreSQL zeigt keinen wartenden Schlüssellock für $pid")
    }

    private fun assertNativeTypes() {
        DriverManager.getConnection(url).use { connection ->
            connection.createStatement().use { statement ->
                statement.executeQuery("SELECT * FROM blf_record_values LIMIT 1").use { rows ->
                    assertTrue(rows.next())
                    val types = (2..rows.metaData.columnCount).map(rows.metaData::getColumnTypeName)
                    val expected =
                        listOf("uuid", "text", "numeric", "int8", "bool", "date", "timestamptz", "jsonb", "jsonb")
                    assertEquals(expected, types)
                }
            }
        }
    }

    private fun <T> inTenant(tenant: TenantId, work: (Transaction) -> T): T =
        uow.execute(TransactionScope.Tenant(tenant), work)

    private fun text(value: String) = TypedValue.Text(value)

    private class Abort : RuntimeException()

    private companion object {
        const val TIMEOUT_SECONDS = 5L
        const val VALUES = "blf_record_values"
        const val KEYS = "blf_record_key_probe"
        const val OTHER_KEYS = "blf_record_other_key_probe"
        const val CORRELATIONS = "blf_record_correlation_probe"
        const val UUIDS = "blf_record_uuid_probe"
        const val RANKS = "blf_record_rank_probe"
        const val INSTALLATION = "blf_installation_durchstich_record"
        val TABLES = """
            CREATE TABLE $VALUES (
                tenant_id text NOT NULL, order_id uuid NOT NULL, label text NOT NULL, amount numeric(18,3) NOT NULL,
                quantity bigint NOT NULL, active boolean, day date NOT NULL, occurred_at timestamptz NOT NULL,
                payload jsonb NOT NULL, optional_payload jsonb, PRIMARY KEY (tenant_id, order_id)
            );
            CREATE INDEX blf_record_values_optional ON $VALUES (tenant_id, optional_payload);
            CREATE TABLE $KEYS (tenant_id text, part_a text, part_b text, PRIMARY KEY (tenant_id, part_a, part_b));
            CREATE TABLE $OTHER_KEYS (LIKE $KEYS INCLUDING ALL);
            CREATE TABLE $CORRELATIONS (tenant_id text, correlation_id varchar(128), marker text NOT NULL,
                PRIMARY KEY (tenant_id, correlation_id));
            CREATE UNIQUE INDEX blf_record_correlation_marker ON $CORRELATIONS (tenant_id, marker);
            CREATE TABLE $UUIDS (tenant_id text, record_id uuid, PRIMARY KEY (tenant_id, record_id));
            CREATE TABLE $RANKS (tenant_id text, id text, rank bigint NOT NULL, PRIMARY KEY (tenant_id, id));
            CREATE INDEX blf_record_rank_order ON $RANKS (tenant_id, rank);
            CREATE TABLE $INSTALLATION (id text PRIMARY KEY, note text);
            CREATE INDEX durchstich_installation_note ON $INSTALLATION (note);
        """.trimIndent()
    }
}
