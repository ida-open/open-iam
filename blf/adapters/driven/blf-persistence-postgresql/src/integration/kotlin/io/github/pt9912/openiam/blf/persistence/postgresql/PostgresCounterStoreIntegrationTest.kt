package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.GRUNDSCHEMA
import java.sql.Connection
import java.sql.DriverManager
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.Future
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
 * Persistenz und Transaktionssperren des PostgreSQL-Zähleradapters.
 *
 * @spec SPEC-441 Nr. 3
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class PostgresCounterStoreIntegrationTest {
    private lateinit var jdbcUrl: String
    private val uow = PostgresUnitOfWork { DriverManager.getConnection(jdbcUrl) }
    private val store = PostgresCounterStore()
    private val rights = CounterKey.Rights
    private val catalog = CounterKey.Package("catalog")

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        jdbcUrl = umgebung.datenbank(GRUNDSCHEMA, mandanten = false)
    }

    @Test
    fun `Erhöhungen vergleichen den Vorzustand und bleiben bei Rollback aus`() {
        val tenant = tenant()
        for (counter in listOf(rights, catalog)) {
            assertEquals(0L, stand(tenant, counter))
            assertThrows(Abort::class.java) {
                uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                    assertEquals(1L, store.lock(tx, tenant, counter, CounterMode.ADVANCE, expected = 0))
                    assertEquals(1L, store.lock(tx, tenant, counter, CounterMode.READ))
                    throw Abort()
                }
            }
            assertEquals(0L, stand(tenant, counter))
            assertEquals(1L, advance(tenant, counter))
            for (mode in CounterMode.entries) {
                val mismatch = assertThrows(TransactionFailed::class.java) {
                    uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                        store.lock(tx, tenant, counter, mode, expected = 2)
                    }
                }
                assertEquals(TransactionFailed.Kind.CONFLICT, mismatch.kind)
            }
            assertEquals(1L, stand(tenant, counter))
            assertEquals(2L, uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                store.lock(tx, tenant, counter, CounterMode.ADVANCE, expected = 1)
            })
        }
    }

    @Test
    fun `Zählerschlüssel bleiben mandantengebunden und Löschen hält die Batch-Grenze`() {
        val first = tenant()
        val second = tenant()
        val otherPackage = CounterKey.Package("other")
        for (counter in listOf(rights, catalog, otherPackage)) assertEquals(1L, advance(first, counter))
        assertEquals(0L, stand(second, rights))
        assertEquals(0L, stand(second, catalog))
        assertEquals(1L, advance(second, rights))
        assertEquals(1L, advance(second, catalog))
        assertThrows(ScopeViolation::class.java) {
            uow.execute(TransactionScope.Tenant(first)) { store.lock(it, second, rights, CounterMode.READ) }
        }
        assertThrows(ScopeViolation::class.java) {
            uow.execute(TransactionScope.Tenant(first)) { store.eraseTenant(it, second, 2) }
        }
        assertThrows(IllegalArgumentException::class.java) { erase(first, 0) }
        assertThrows(IllegalArgumentException::class.java) { erase(first, -1) }
        assertEquals(1L, stand(first, rights))
        assertEquals(2, erase(first, 2))
        assertEquals(1, erase(first, 2))
        assertEquals(0, erase(first, 2))
        assertEquals(1L, stand(second, rights))
        assertEquals(1L, stand(second, catalog))
    }

    @Test
    fun `Lesesitzung hält und löst den regulären Rechtesschlüssel auf der geliehenen Verbindung`() {
        val scope = TransactionScope.Tenant(tenant())
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.createStatement().use { it.execute("SET statement_timeout = '${TIMEOUT_SECONDS}s'") }
            val pid = backendPid(connection)
            DriverManager.getConnection(jdbcUrl).use { observer ->
                PostgresConnectionPool({ connection }, PersistenceSettings(connections = 1)).use { pool ->
                    val key = PostgresUnitOfWork(pool).execute(scope) { tx ->
                        store.lock(tx, scope.tenantId, rights, CounterMode.SHARED)
                        checkNotNull(sharedAdvisoryKey(observer, pid))
                    }
                    assertNull(sharedAdvisoryKey(observer, pid))

                    val afterRollback = mutableListOf<Pair<Long, Long>?>()
                    val snapshot = PostgresUnitOfWork.rightsSnapshot {
                        observeRollback(pool()) { afterRollback += sharedAdvisoryKey(observer, pid) }
                    }
                    val revision = snapshot.execute(scope) { tx ->
                        assertEquals(key, sharedAdvisoryKey(observer, pid))
                        store.lock(tx, scope.tenantId, rights, CounterMode.SHARED)
                    }

                    assertEquals(0L, revision)
                    assertEquals(listOf(key), afterRollback)
                    assertTrue(connection.autoCommit)
                    assertNull(sharedAdvisoryKey(observer, pid))
                }
            }
        }
    }

    @Test
    fun `wartender Exklusivzugriff hat Vorrang und der Halter kann erneut eintreten`() {
        for (counter in listOf(rights, catalog)) {
            checkPriority(tenant(), counter, CounterMode.EXCLUSIVE, expected = 0)
            checkPriority(tenant(), counter, CounterMode.ADVANCE, expected = 1)
        }
    }

    @Test
    fun `verschiedene Mandanten sperren ihre Rechte- und Paketzähler unabhängig`() {
        val first = tenant()
        val second = tenant()
        for (counter in listOf(rights, catalog)) checkIndependent(first, counter, second, counter)
    }

    @Test
    fun `Paketsperren gelten je Paketkennung`() {
        val tenant = tenant()
        checkIndependent(tenant, catalog, tenant, CounterKey.Package("other"))
    }

    @Test
    fun `Rechtezähler und Paketzähler sperren unabhängig`() {
        val tenant = tenant()
        checkIndependent(tenant, rights, tenant, CounterKey.Package(""))
    }

    private fun checkIndependent(firstTenant: TenantId, first: CounterKey, secondTenant: TenantId, second: CounterKey) {
        Executors.newSingleThreadExecutor().use { pool ->
            uow.execute(TransactionScope.Tenant(firstTenant)) { tx ->
                assertEquals(0L, store.lock(tx, firstTenant, first, CounterMode.EXCLUSIVE))
                val other = pool.submit<Long> {
                    uow.execute(TransactionScope.Tenant(secondTenant)) { otherTx ->
                        store.lock(otherTx, secondTenant, second, CounterMode.EXCLUSIVE)
                    }
                }
                assertEquals(0L, other.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
            }
        }
    }

    private fun checkPriority(tenant: TenantId, counter: CounterKey, mode: CounterMode, expected: Long) {
        val releaseExclusive = CountDownLatch(1)
        val exclusiveEntered = CountDownLatch(1)
        Executors.newFixedThreadPool(2).use { pool ->
            try {
                val (exclusive, shared) = uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                    assertEquals(0L, store.lock(tx, tenant, counter, CounterMode.SHARED))
                    val exclusivePid = CompletableFuture<Int>()
                    val exclusive = pool.submit<Long> {
                        withBackend(exclusivePid).execute(TransactionScope.Tenant(tenant)) { workerTx ->
                            store.lock(workerTx, tenant, counter, mode).also {
                                exclusiveEntered.countDown()
                                assertTrue(releaseExclusive.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                            }
                        }
                    }
                    awaitAdvisoryWait(exclusivePid)
                    val sharedPid = CompletableFuture<Int>()
                    val shared = pool.submit<Long> {
                        withBackend(sharedPid).execute(TransactionScope.Tenant(tenant)) { workerTx ->
                            store.lock(workerTx, tenant, counter, CounterMode.SHARED)
                        }
                    }
                    awaitAdvisoryWait(sharedPid)
                    assertEquals(0L, store.lock(tx, tenant, counter, CounterMode.SHARED))
                    exclusive to shared
                }
                assertTrue(exclusiveEntered.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                assertFalse(shared.isDone)
                assertEquals(0L, stand(tenant, counter))
                releaseExclusive.countDown()
                assertEquals(expected, exclusive.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                assertEquals(expected, shared.get(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                assertEquals(expected, stand(tenant, counter))
            } finally {
                releaseExclusive.countDown()
            }
        }
    }

    private fun observeRollback(connection: Connection, observe: () -> Unit): Connection =
        object : Connection by connection {
            override fun rollback() {
                connection.rollback()
                observe()
            }
        }

    private fun sharedAdvisoryKey(observer: Connection, pid: Int): Pair<Long, Long>? = observer.prepareStatement(
        "SELECT classid, objid FROM pg_locks WHERE pid = ? " +
            "AND locktype = 'advisory' AND mode = 'ShareLock' AND granted AND objsubid = 1",
    ).use { query ->
        query.queryTimeout = TIMEOUT_SECONDS.toInt()
        query.setInt(1, pid)
        query.executeQuery().use { rows -> if (rows.next()) rows.getLong(1) to rows.getLong(2) else null }
    }

    private fun awaitAdvisoryWait(backend: Future<Int>) {
        val pid = backend.get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        DriverManager.getConnection(jdbcUrl).use { observer ->
            observer.prepareStatement(
                "SELECT EXISTS (SELECT 1 FROM pg_locks WHERE locktype = 'advisory' AND pid = ? AND NOT granted)",
            ).use { query ->
                query.setInt(1, pid)
                val until = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS)
                do {
                    val waiting = query.executeQuery().use { it.next() && it.getBoolean(1) }
                    if (waiting) return
                    Thread.sleep(10)
                } while (System.nanoTime() < until)
            }
        }
        error("PostgreSQL hat keine wartende Zählersperre für die gestartete Transaktion gemeldet")
    }

    private fun withBackend(pid: CompletableFuture<Int>) = PostgresUnitOfWork {
        DriverManager.getConnection(jdbcUrl).also { pid.complete(backendPid(it)) }
    }

    private fun backendPid(connection: Connection): Int = connection.createStatement().use { statement ->
        statement.queryTimeout = TIMEOUT_SECONDS.toInt()
        statement.executeQuery("SELECT pg_backend_pid()").use { rows ->
            check(rows.next())
            rows.getInt(1)
        }
    }

    private fun stand(tenant: TenantId, counter: CounterKey) = uow.execute(TransactionScope.Tenant(tenant)) {
        store.lock(it, tenant, counter, CounterMode.READ)
    }

    private fun advance(tenant: TenantId, counter: CounterKey) = uow.execute(TransactionScope.Tenant(tenant)) {
        store.lock(it, tenant, counter, CounterMode.ADVANCE)
    }

    private fun erase(tenant: TenantId, limit: Int) = uow.execute(TransactionScope.Installation) {
        store.eraseTenant(it, tenant, limit)
    }

    private fun tenant() = TenantId("counter-${UUID.randomUUID()}")

    private class Abort : RuntimeException()

    private companion object {
        const val TIMEOUT_SECONDS = 10L
    }
}
