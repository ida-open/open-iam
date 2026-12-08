package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Duration
import java.time.Instant
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.fail
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** PostgreSQL-Sperren auf einem unbelegten Command-Schlüssel und unabhängige Nachbarschlüssel (SPEC-443 Nr. 2 und 9). */
class PostgresCommandLockDurchstichTest {
    @TempDir
    lateinit var work: Path

    private lateinit var jdbcUrl: String
    private lateinit var unitOfWork: PostgresUnitOfWork
    private val store = PostgresCommandStore()
    private val tenant = TenantId("a")
    private val caller = CommandCaller.Principal("issuer", "principal")
    private val key = CommandKey(tenant, caller, "ObjectCommandPort.update", "same")
    private val scope = TransactionScope.Tenant(tenant)

    @BeforeEach
    fun installSchema() {
        val database = "command_lock_" + java.util.UUID.randomUUID().toString().replace("-", "")
        val schema = PostgresSchema.derive(emptyList(), javaClass.classLoader, emptyList())
        jdbcUrl = installDerivedSchema(database, schema, work)
        unitOfWork = PostgresUnitOfWork { DriverManager.getConnection(jdbcUrl) }
    }

    @Test
    fun `direktes put wartet auf die Sperre des noch unbelegten Schlüssels`() {
        val record = record(key)
        val waiting = PostgresUnitOfWork { DriverManager.getConnection("$jdbcUrl&ApplicationName=command-waiter") }
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            val inserted = unitOfWork.execute(scope) { tx ->
                assertNull(store.lock(tx, tenant, key))
                threads.submit {
                    waiting.execute(scope) { other -> store.put(other, tenant, record) }
                }.also {
                    awaitPostgresLock()
                    assertNull(store.lock(tx, tenant, key))
                }
            }
            inserted.get(5, TimeUnit.SECONDS)
        }
        assertEquals(record, unitOfWork.execute(scope) { tx -> store.lock(tx, tenant, key) })
    }

    @Test
    fun `Mandant Aufrufer Operation und Kennung bilden unabhängige Sperren`() {
        val neighbors = listOf(
            key.copy(tenantId = TenantId("b")),
            key.copy(caller = caller.copy(principalId = "other")),
            key.copy(operation = "ObjectCommandPort.delete"),
            key.copy(commandId = "other"),
        )
        Executors.newVirtualThreadPerTaskExecutor().use { threads ->
            unitOfWork.execute(scope) { tx ->
                assertNull(store.lock(tx, tenant, key))
                for (other in neighbors) {
                    val finished = threads.submit {
                        unitOfWork.execute(TransactionScope.Tenant(other.tenantId)) { neighbor ->
                            assertNull(store.lock(neighbor, other.tenantId, other))
                            store.put(neighbor, other.tenantId, record(other))
                        }
                    }
                    finished.get(5, TimeUnit.SECONDS)
                }
                assertNull(store.lock(tx, tenant, key))
            }
        }
        for (other in neighbors) {
            assertEquals(record(other), unitOfWork.execute(TransactionScope.Tenant(other.tenantId)) { tx ->
                store.lock(tx, other.tenantId, other)
            })
        }
    }

    private fun awaitPostgresLock() {
        val started = System.nanoTime()
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.createStatement().use { statement ->
                while (System.nanoTime() - started < Duration.ofSeconds(5).toNanos()) {
                    val waiting = statement.executeQuery(
                        "SELECT EXISTS (SELECT 1 FROM pg_locks JOIN pg_stat_activity USING (pid) " +
                            "WHERE application_name = 'command-waiter' AND locktype = 'advisory' AND NOT granted)",
                    ).use { rows -> rows.next() && rows.getBoolean(1) }
                    if (waiting) return
                    Thread.sleep(10)
                }
            }
        }
        fail<Unit>("PostgreSQL meldet keine wartende Command-Sperre")
    }

    private fun record(key: CommandKey) = CommandRecord(
        key, Instant.parse("2030-01-02T03:04:05.000001Z"), null, null, emptyList(), "{}", emptyList(),
    )
}
