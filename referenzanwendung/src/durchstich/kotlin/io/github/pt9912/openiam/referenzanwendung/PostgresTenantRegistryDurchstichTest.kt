package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.TenantRegistryContract
import io.github.pt9912.openiam.blf.testing.TenantRegistrySubject
import java.nio.file.Path
import java.sql.DriverManager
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
    }
}
