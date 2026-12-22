package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import java.sql.Connection
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue

/** Der Registry-Port unterscheidet Kollisionen und meldet das zweite konkurrierende Duplikat. */
internal class RegistryTextEqualityProbe(
    private val connections: () -> Connection,
    private val store: PostgresRegisteredObjectStore,
    private val type: String,
    private val revision: String,
) {
    private val unit = PostgresUnitOfWork(connections)

    fun verify(tenant: TenantId) {
        val scope = TransactionScope.Tenant(tenant)
        val collision = collidingValues(tenant).mapIndexed { index, text -> objectAt(tenant, 10L + index, text) }
        assertEquals(2, collision.size)
        unit.execute(scope) { tx -> collision.forEach { store.insertFixture(tx, tenant, it) } }
        unit.execute(scope) { tx ->
            for (entry in collision) {
                val values = listOf(entry.properties.getValue("bounded"))
                val found = store.pageByValue(tx, tenant, type, "bounded", ValueMatch.COLUMN, values, null, 2)
                assertEquals(listOf(entry.id), found.map { it.id })
            }
        }
        concurrentDuplicate(scope)
    }

    private fun collidingValues(tenant: TenantId): List<String> = connections().use { connection ->
        connection.prepareStatement("""
            WITH candidates AS MATERIALIZED (
                SELECT md5(n::text) AS value,
                    jsonb_hash(JSON_ARRAY(?::text, to_jsonb(md5(n::text)) NULL ON NULL RETURNING jsonb)) AS hash
                FROM generate_series(1, 200000) AS n
            )
            SELECT value FROM candidates WHERE hash = (
                SELECT hash FROM candidates GROUP BY hash HAVING min(value) <> max(value) ORDER BY hash LIMIT 1
            ) ORDER BY value LIMIT 2
        """.trimIndent()).use { statement ->
            statement.setString(1, tenant.value)
            statement.executeQuery().use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }
    }

    private fun concurrentDuplicate(scope: TransactionScope.Tenant) {
        val firstInserted = CountDownLatch(1)
        val release = CountDownLatch(1)
        val executor = Executors.newFixedThreadPool(2)
        try {
            val first = executor.submit {
                unit.execute(scope) { tx ->
                    store.insertFixture(tx, scope.tenantId, objectAt(scope.tenantId, 20, "gleichzeitig"))
                    firstInserted.countDown()
                    check(release.await(15, TimeUnit.SECONDS))
                }
            }
            assertTrue(firstInserted.await(10, TimeUnit.SECONDS))
            val second = executor.submit<StoreViolation> {
                val competing = PostgresUnitOfWork(::competingConnection)
                assertThrows(StoreViolation::class.java) {
                    competing.execute(scope) { tx ->
                        store.insertFixture(tx, scope.tenantId, objectAt(scope.tenantId, 21, "gleichzeitig"))
                    }
                }
            }
            assertTrue(waitForContender())
            release.countDown()
            first.get(10, TimeUnit.SECONDS)
            val failure = second.get(10, TimeUnit.SECONDS)
            assertEquals(StoreViolationCode.UNIQUENESS_VIOLATED, failure.code)
            assertEquals("bounded", failure.attributeId)
        } finally {
            release.countDown()
            executor.shutdownNow()
            check(executor.awaitTermination(15, TimeUnit.SECONDS))
        }
    }

    private fun competingConnection(): Connection = connections().also { connection ->
        connection.createStatement().use { it.execute("SET application_name TO 'registry-text-contender'") }
    }

    private fun waitForContender(): Boolean = connections().use { connection ->
        connection.createStatement().use { statement ->
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(8)
            while (System.nanoTime() < deadline) {
                val waiting = statement.executeQuery("SELECT EXISTS (SELECT 1 FROM pg_stat_activity " +
                    "WHERE application_name = 'registry-text-contender' AND wait_event_type = 'Lock')").use { rows ->
                    rows.next() && rows.getBoolean(1)
                }
                if (waiting) return true
                Thread.sleep(25)
            }
            false
        }
    }

    private fun objectAt(tenant: TenantId, id: Long, text: String) =
        ObjectInstance(tenant, UUID(0, id), type, revision, 1, mapOf("bounded" to TypedValue.Text(text)))
}
