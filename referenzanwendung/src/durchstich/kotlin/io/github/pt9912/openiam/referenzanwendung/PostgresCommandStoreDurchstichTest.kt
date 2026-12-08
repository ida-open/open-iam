package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.CommandStoreContract
import io.github.pt9912.openiam.blf.testing.CommandStoreSubject
import io.github.pt9912.openiam.blf.testing.ContractTenants
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Die CommandStore-Portfälle laufen auf dem produktiven Adapter und dem abgeleiteten Grundschema. */
class PostgresCommandStoreDurchstichTest {
    @TempDir
    lateinit var work: Path

    @Test
    fun `CommandStore erfüllt den Persistenzvertrag auf PostgreSQL`() {
        val jdbcUrl = database("command_store")
        val unit = PostgresUnitOfWork { DriverManager.getConnection(jdbcUrl) }
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.prepareStatement(
                "INSERT INTO blf_tenant (tenant_id, since, state, locks, version) VALUES (?, now(), 'ACTIVE', '', 1)",
            ).use { statement ->
                for (id in listOf(ContractTenants.A, ContractTenants.B)) {
                    statement.setString(1, id.value)
                    statement.addBatch()
                }
                statement.executeBatch()
            }
        }
        val store = PostgresCommandStore()
        val report = CommandStoreContract.run("postgresql") {
            DriverManager.getConnection(jdbcUrl).use { connection ->
                connection.createStatement().use { it.execute("TRUNCATE blf_command") }
            }
            CommandStoreSubject(unit, store)
        }
        report.assertPassed()
        val tenant = ContractTenants.A
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            assertThrows(IllegalArgumentException::class.java) { store.eraseTenant(tx, tenant, 0) }
            assertThrows(IllegalArgumentException::class.java) { store.purge(tx, tenant, Instant.EPOCH, 0) }
        }
    }

    @Test
    fun `CommandStore bewahrt Nanosekunden beim Schreiben und Ersetzen`() {
        val jdbcUrl = database("command_roundtrip")
        val unit = PostgresUnitOfWork { DriverManager.getConnection(jdbcUrl) }
        val store = PostgresCommandStore()
        val beforeEpoch = record("before-epoch", Instant.parse("1969-12-31T23:59:59.999999999Z"))
        val roundedByDriver = record("precision", Instant.parse("2026-01-01T00:00:00.123456999Z"))
        val replaced = roundedByDriver.copy(createdAt = roundedByDriver.createdAt.minusNanos(999))
        val tenant = ContractTenants.A
        val scope = TransactionScope.Tenant(tenant)
        unit.execute(scope) { tx ->
            store.put(tx, tenant, beforeEpoch)
            store.put(tx, tenant, roundedByDriver)
        }
        unit.execute(scope) { tx ->
            assertEquals(beforeEpoch, store.lock(tx, tenant, beforeEpoch.key), "Nanosekunden vor dem Unix-Epoch")
            assertEquals(roundedByDriver, store.lock(tx, tenant, roundedByDriver.key), "Nanosekunden nach Commit")
            store.put(tx, tenant, replaced)
        }
        unit.execute(scope) { tx ->
            assertEquals(replaced, store.lock(tx, tenant, replaced.key), "Zeitpunkt beim Ersetzen auf Mikrosekunde")
        }
    }

    @Test
    fun `CommandStore löscht auch innerhalb einer Mikrosekunde strikt vor der Grenze und älteste zuerst`() {
        val jdbcUrl = database("command_retention")
        val unit = PostgresUnitOfWork { DriverManager.getConnection(jdbcUrl) }
        val store = PostgresCommandStore()
        val microsecond = Instant.parse("2026-01-01T00:00:00.123456000Z")
        val legacy = record("z-legacy", microsecond)
        val oldestNanos = record("y-oldest-nanos", microsecond.plusNanos(1))
        val laterNanos = record("a-later-nanos", microsecond.plusNanos(2))
        val equal = record("b-equal", microsecond.plusNanos(3))
        val after = record("c-after", microsecond.plusNanos(4))
        val tenant = ContractTenants.A
        val scope = TransactionScope.Tenant(tenant)
        unit.execute(scope) { tx ->
            for (record in listOf(laterNanos, after, equal, oldestNanos, legacy)) store.put(tx, tenant, record)
        }
        DriverManager.getConnection(jdbcUrl).use { connection ->
            connection.prepareStatement(
                "UPDATE blf_command SET created_at_submicro = NULL WHERE tenant_id = ? AND command_id = ?",
            ).use { statement ->
                statement.setString(1, tenant.value)
                statement.setString(2, legacy.key.commandId)
                assertEquals(1, statement.executeUpdate())
            }
        }
        unit.execute(scope) { tx ->
            assertEquals(legacy, store.lock(tx, tenant, legacy.key), "vorhandener Mikrosekundenwert ohne Nanosekundenrest")
            assertEquals(1, store.purge(tx, tenant, equal.createdAt, 1), "Grenze innerhalb derselben Mikrosekunde")
            assertNull(store.lock(tx, tenant, legacy.key), "ältester Datensatz im ersten Löschbatch")
            assertEquals(1, store.purge(tx, tenant, equal.createdAt, 1))
            assertNull(store.lock(tx, tenant, oldestNanos.key), "Nanosekundenrest ordnet den zweiten Löschbatch")
            assertEquals(1, store.purge(tx, tenant, equal.createdAt, 10))
            assertNull(store.lock(tx, tenant, laterNanos.key))
            assertEquals(0, store.purge(tx, tenant, equal.createdAt, 10))
            assertEquals(equal, store.lock(tx, tenant, equal.key), "Datensatz genau an der Grenze bleibt erhalten")
            assertEquals(after, store.lock(tx, tenant, after.key), "Datensatz nach der Grenze bleibt erhalten")
        }
    }

    private fun database(name: String): String {
        val schema = PostgresSchema.derive(emptyList(), javaClass.classLoader, emptyList())
        return installDerivedSchema(name, schema, work)
    }

    private fun record(id: String, createdAt: Instant): CommandRecord {
        val key = CommandKey(ContractTenants.A, CommandCaller.Principal("precision-issuer", "precision"), "precision", id)
        return CommandRecord(key, createdAt, null, null, emptyList(), "{}", emptyList())
    }
}
