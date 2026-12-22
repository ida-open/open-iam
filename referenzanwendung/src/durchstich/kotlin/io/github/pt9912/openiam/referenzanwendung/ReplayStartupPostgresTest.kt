package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

class ReplayStartupPostgresTest {
    private val full = registry(Mappe::class.java, Blatt::class.java)
    private val noRelation = registry(MappeOhneKante::class.java, Blatt::class.java)
    private val noFolder = registry(Blatt::class.java)
    private val folder = UUID.randomUUID()
    private val sheet = UUID.randomUUID()
    private val edge = UUID.randomUUID()
    private val tenant = TenantId("archiv-werk")
    private val keys = PgLookupKeys().apply { register(tenant) }

    /** @spec SPEC-125 g) (7) und (8) · Gesperrter gespeicherter Typ und reale Kante bestimmen die Abweisung beim Start. */
    @Test
    fun rejectsEachMissingRegistrationBeforeAnArchiveEffect(@TempDir work: Path) {
        fixture(work, "ausgang", noRelation, folder, "enthaelt")
        fixture(work, "eingang", noRelation, sheet, "enthaelt")
        fixture(work, "typ", noFolder, folder, "mappe")
        fixture(work, "abwesend", noFolder, UUID.randomUUID(), null)
    }

    private fun fixture(work: Path, name: String, narrow: TypeRegistry, archived: UUID, missing: String?) {
        val dir = Files.createDirectory(work.resolve(name))
        val url = installDerivedSchema("archiv_$name", Referenzschema.registry(full), dir)
        val uow = PostgresUnitOfWork { DriverManager.getConnection(url) }
        ArchivePostgresFixture(dir.resolve("archiv")).use { archive ->
            val ports = archive.archive()
            app(url, full, ports).close()
            seed(uow)
            val entry = DeletionEntry(tenant, archived, Instant.EPOCH)
            ports.append(entry)
            if (missing == null) {
                app(url, narrow, ports).close()
            } else {
                val failure = assertThrows<InitializationFailed> { app(url, narrow, ports).close() }
                assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
                assertEquals(tenant, failure.tenantId)
                assertEquals(missing, failure.parameter)
            }
            assertEquals(listOf(entry), ports.list(tenant, Instant.MIN, null, 2).entries)
            uow.execute(TransactionScope.Tenant(tenant)) { tx ->
                val objects = PostgresRegisteredObjectStore(full.snapshots)
                assertNotNull(objects.find(tx, tenant, "mappe", folder, false))
                assertNotNull(objects.find(tx, tenant, "blatt", sheet, false))
                assertNotNull(PostgresRelationStore(full.snapshots).find(tx, tenant, "enthaelt", edge))
            }
        }
    }

    private fun seed(uow: PostgresUnitOfWork) {
        uow.execute(TransactionScope.Installation) { tx ->
            PostgresTenantRegistry().insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        uow.execute(TransactionScope.Tenant(tenant)) { tx ->
            val objects = PostgresRegisteredObjectStore(full.snapshots)
            for ((type, id) in listOf("mappe" to folder, "blatt" to sheet)) {
                val version = checkNotNull(full.snapshot(type)).version
                objects.insertFixture(tx, tenant, ObjectInstance(tenant, id, type, version, 1, emptyMap()))
            }
            PostgresRelationStore(full.snapshots).insert(tx, tenant,
                RelationInstance(tenant, edge, "enthaelt", folder, sheet, 1), fixtureOperationCauses)
        }
    }

    private fun app(url: String, types: TypeRegistry, archive: PostgresArchive) = Basiskomposition(
        { DriverManager.getConnection(url) }, registry = types, identityLookupKeys = keys,
        identityDeletionArchive = archive, identityMarkArchive = archive,
    )

    private fun registry(vararg classes: Class<*>) = TypeRegistry.register("referenzanwendung",
        listOf(object : TypeModuleProvider { override val types = classes.toList() }))

    @ObjectType(id = "mappe")
    @Relation(id = "enthaelt", target = "blatt")
    private data class Mappe(val titel: String?)

    @ObjectType(id = "mappe")
    private data class MappeOhneKante(val titel: String?)

    @ObjectType(id = "blatt")
    private data class Blatt(val titel: String?)
}
