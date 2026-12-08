package io.github.pt9912.openiam.referenzanwendung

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
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Die CommandStore-Portfälle laufen auf dem produktiven Adapter und dem abgeleiteten Grundschema. */
class PostgresCommandStoreDurchstichTest {
    @TempDir
    lateinit var work: Path

    @Test
    fun `CommandStore erfüllt den Persistenzvertrag auf PostgreSQL`() {
        val schema = PostgresSchema.derive(emptyList(), javaClass.classLoader, emptyList())
        val jdbcUrl = installDerivedSchema("command_store", schema, work)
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
}
