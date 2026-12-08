package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.fail
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** PostgreSQL beobachtet den wartenden exklusiven Zugriff und den später angeforderten geteilten Zugriff. */
class PostgresTenantLockDurchstichTest {
    @TempDir
    lateinit var work: Path

    @Test
    fun `wartende exklusive Sperre hat Vorrang und ihr Vorgänger darf geteilt erneut lesen`() {
        val schema = PostgresSchema.derive(emptyList(), javaClass.classLoader, emptyList())
        val jdbcUrl = installDerivedSchema("tenant_registry_lock", schema, work)
        val store = PostgresTenantRegistry()
        val holder = unit(jdbcUrl, "tenant-holder")
        val writer = unit(jdbcUrl, "tenant-writer")
        val reader = unit(jdbcUrl, "tenant-reader")
        val tenant = TenantId("a")
        val scope = TransactionScope.Tenant(tenant)
        val before = Tenant(tenant, TenantState.ACTIVE, 1, Instant.parse("2030-01-02T03:04:05.000001Z"))
        val after = before.copy(state = TenantState.SUSPENDED, version = 2)
        holder.execute(scope) { tx -> store.insert(tx, before) }

        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val (writerResult, readerResult) = holder.execute(scope) { tx ->
                assertEquals(before, store.find(tx, tenant, LockMode.SHARED))
                val writerResult = threads.submit {
                    writer.execute(scope) { writing ->
                        assertEquals(before, store.find(writing, tenant, LockMode.EXCLUSIVE))
                        assertTrue(store.update(writing, after, before.version))
                    }
                }
                awaitLock(jdbcUrl, "tenant-writer")
                assertEquals(before, store.find(tx, tenant, LockMode.SHARED))
                val readerResult = threads.submit<Tenant?> {
                    reader.execute(scope) { reading -> store.find(reading, tenant, LockMode.SHARED) }
                }
                awaitLock(jdbcUrl, "tenant-reader")
                writerResult to readerResult
            }
            writerResult.get(10, TimeUnit.SECONDS)
            assertEquals(after, readerResult.get(10, TimeUnit.SECONDS))
        }
    }

    private fun unit(jdbcUrl: String, applicationName: String) = PostgresUnitOfWork {
        DriverManager.getConnection("$jdbcUrl&ApplicationName=$applicationName&options=-c%20statement_timeout%3D8000")
    }

    private fun awaitLock(jdbcUrl: String, applicationName: String) {
        val started = System.nanoTime()
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.prepareStatement(
                "SELECT EXISTS (SELECT 1 FROM pg_stat_activity WHERE application_name = ? AND wait_event_type = 'Lock')",
            ).use { statement ->
                statement.setString(1, applicationName)
                while (System.nanoTime() - started < Duration.ofSeconds(5).toNanos()) {
                    val waiting = statement.executeQuery().use { rows -> rows.next() && rows.getBoolean(1) }
                    if (waiting) return
                    Thread.sleep(10)
                }
            }
        }
        fail<Unit>("PostgreSQL meldet keinen wartenden Zugriff für $applicationName")
    }
}
