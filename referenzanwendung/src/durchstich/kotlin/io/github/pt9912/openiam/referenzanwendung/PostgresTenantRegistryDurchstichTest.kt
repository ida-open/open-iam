package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.TenantRegistryContract
import io.github.pt9912.openiam.blf.testing.TenantRegistrySubject
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Der öffentliche Vertrag läuft mit dem produktiven Mandantenspeicher auf dem abgeleiteten Grundschema. */
class PostgresTenantRegistryDurchstichTest {
    @TempDir
    lateinit var work: Path

    @Test
    fun `der Mandantenspeicher erfüllt seinen Vertrag auf dem abgeleiteten Schema`() {
        val schema = PostgresSchema.derive(emptyList(), javaClass.classLoader, emptyList())
        val jdbcUrl = installDerivedSchema("tenant_registry", schema, work)
        val unit = PostgresUnitOfWork { DriverManager.getConnection(jdbcUrl) }
        val store = PostgresTenantRegistry()
        val report = TenantRegistryContract.run("postgresql") {
            DriverManager.getConnection(jdbcUrl).use { connection ->
                connection.createStatement().use { it.execute("TRUNCATE blf_tenant") }
            }
            TenantRegistrySubject(unit, store)
        }
        report.assertPassed()
        assertExactInstants(unit, store)
    }

    private fun assertExactInstants(unit: PostgresUnitOfWork, store: PostgresTenantRegistry) {
        val id = TenantId("loeschfrist")
        val scope = TransactionScope.Tenant(id)
        val since = Instant.parse("2030-01-02T03:04:05.000000499Z")
        val due = since.plusSeconds(86_400)
        val pending = Tenant(id, TenantState.DELETION_PENDING, 1, since, listOf(TenantLock(since)), due)
        unit.execute(scope) { tx -> store.insert(tx, pending) }

        val stored = requireNotNull(unit.execute(scope) { tx -> store.find(tx, id, LockMode.NONE) })
        assertTrue(due.minusNanos(1) < requireNotNull(stored.deletionDueAt), "Löschfrist beginnt zum exakten Instant")
        assertEquals(pending, stored)

        val erasing = pending.copy(version = 2, erasureStartedAt = due.plusNanos(37))
        unit.execute(scope) { tx -> assertTrue(store.update(tx, erasing, pending.version)) }
        val listed = unit.execute(TransactionScope.Installation) { tx -> store.list(tx, TenantState.DELETION_PENDING) }
        assertEquals(erasing, listed.single { it.tenantId == id })
    }
}
