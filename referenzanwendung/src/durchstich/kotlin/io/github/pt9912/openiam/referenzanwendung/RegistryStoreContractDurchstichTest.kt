package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.ObjectStoreContract
import io.github.pt9912.openiam.blf.testing.ObjectStoreSubject
import io.github.pt9912.openiam.blf.testing.RelationStoreContract
import io.github.pt9912.openiam.blf.testing.RelationStoreSubject
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Portfälle auf der mit den registrierten Testtypen abgeleiteten PostgreSQL-Datenbank. */
class RegistryStoreContractDurchstichTest {
    @TempDir
    lateinit var work: Path
    private val registry = TypeRegistry.register(listOf(RegistryStoreTestTypes))
    private var sequence = 0

    @Test
    fun `Objekt und Relationsvertraege gelten mit RESTRICT und ohne ausdrueckliche Loeschaktion`() {
        val ddl = generatePostgresDdl(work, Referenzschema.registry(registry).toByteArray())
        installProbeDdl("registry_store_restrict", ddl)
        runContracts("registry_store_restrict")
        val names = """\bfk_rel_contract_relation(?:_single)?_(?:source|target)\b"""
        val relations = Regex("""(?is)($names[^;]*?)\s+ON DELETE RESTRICT""")
        assertEquals(4, relations.findAll(ddl).count())
        installProbeDdl("registry_store_default", ddl.replace(relations, "\$1"))
        runContracts("registry_store_default")
    }

    private fun runContracts(template: String) {
        val objects = ObjectStoreContract.run("postgresql-$template") {
            ObjectStoreSubject(newUnitOfWork(template), PostgresRegisteredObjectStore(registry.snapshots),
                PostgresRelationStore(registry.snapshots))
        }
        val relations = RelationStoreContract.run("postgresql-$template") {
            RelationStoreSubject(newUnitOfWork(template), PostgresRelationStore(registry.snapshots),
                PostgresRegisteredObjectStore(registry.snapshots))
        }
        objects.assertPassed()
        relations.assertPassed()
    }

    private fun newUnitOfWork(template: String): PostgresUnitOfWork {
        val jdbcUrl = createProbeDatabase("registry_contract_${++sequence}", template)
        val unitOfWork = PostgresUnitOfWork { DriverManager.getConnection(jdbcUrl) }
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            val tenants = PostgresTenantRegistry()
            listOf(ContractTenants.A, ContractTenants.B).forEach { tenants.insert(tx, Tenant(it, TenantState.ACTIVE, 1, Instant.EPOCH)) }
        }
        return unitOfWork
    }
}
