package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditChainStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayCatalogSetup
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.ReceivedSignal
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Einrichtungswerkzeug vor der regulären Komposition mit echtem PostgreSQL und beobachteter Telemetrie. */
class StandCauseUpgradePostgresTest {
    /**
     * @spec SPEC-402 Nr. 7 j) Einrichtung mit zwei Mandanten und wiederholtem Aufruf
     * @spec SPEC-406 Metrik je tatsächlich neu kennzeichnendem Mandant
     */
    @Test
    fun `Einrichtung schreibt den Altbestand und Audit gemeinsam und zählt einmal`(@TempDir work: Path) {
        val schema = BlfModelComposition.schema()
        val inventory = checkNotNull(schema.replayInventory)
        val target = schema.toByteArray()
        val source = schemaTables(target, tableNames(target) - TABLES)
        val extension = Referenzschema.standCauses().toByteArray()
        val oldDdl = generatePostgresDdl(Files.createDirectory(work.resolve("old")), source)
        val newDdl = generatePostgresDdl(Files.createDirectory(work.resolve("new")), target)
        val setup = PostgresReplayCatalogSetup.newInstallation(inventory)
        val sourceUrl = installProbeDdl("stand_causes_old", oldDdl + "\n" + setup)
        val targetUrl = installProbeDdl("stand_causes_new", newDdl + "\n" + setup)
        val connections = { DriverManager.getConnection(sourceUrl) }
        val unit = PostgresUnitOfWork(connections)
        val objects = PostgresRegisteredObjectStore(listOf(BlfModelComposition.snapshot))
        val store = PostgresStandCauseStore(objects)
        val a = TenantId("causes-a")
        val b = TenantId("causes-b")
        val deleted = TenantId("causes-deleted")
        val first = ObjectInstance(a, UUID.randomUUID(), BlfModelComposition.TYPE, "", 1,
            mapOf("x_given_name" to TypedValue.Text("Ada")))
        unit.execute(TransactionScope.Installation) { tx ->
            val tenants = PostgresTenantRegistry()
            listOf(a, b).forEach { tenants.insert(tx, Tenant(it, TenantState.ACTIVE, 1, Instant.EPOCH)) }
            tenants.insert(tx, Tenant(deleted, TenantState.DELETED, 1, Instant.EPOCH))
            objects.insert(tx, a, first)
        }
        Files.write(work.resolve("source.yaml"), source)
        Files.write(work.resolve("target.yaml"), target)
        Files.write(work.resolve("extension.yaml"), extension)
        Files.writeString(work.resolve("layout.manifest"), inventory.manifest)
        Files.writeString(work.resolve("up.sql"), generatePostgresDdl(Files.createDirectory(work.resolve("patch")), extension))
        Referenzschema.prepareStandCauses(work, "modell", "causes-setup-probe", connections,
            { DriverManager.getConnection(targetUrl) })
        MemoryObservability(null).use { observer ->
            assertEquals(1, Referenzschema.installStandCauses(work, "modell", connections, observer))
            verifyObject(unit, objects, store, first)
            val chain = PostgresAuditChainStore("stand-cause-probe")
            unit.execute(TransactionScope.Installation) { tx ->
                assertEquals(listOf("CAUSES_UNKNOWN"), chain.records(tx, TransactionScope.Tenant(a), null, 50)
                    .map { it.event.draft.action })
                assertEquals(emptyList<String>(), chain.records(tx, TransactionScope.Tenant(b), null, 50)
                    .map { it.event.draft.action })
            }
            assertEquals(0, Referenzschema.installStandCauses(work, "modell", connections, observer))
            observer.export()
            assertEquals(listOf(ReceivedSignal.Counter("blf.causes.unknown", 1, mapOf("origin" to "OPERATION"))),
                observer.received())
            assertEquals(2L, setupCount(sourceUrl))
        }
    }

    private fun verifyObject(
        unit: PostgresUnitOfWork, objects: PostgresRegisteredObjectStore, store: PostgresStandCauseStore,
        first: ObjectInstance,
    ) = unit.execute(TransactionScope.Tenant(first.tenantId)) { tx ->
        assertEquals(first, objects.find(tx, first.tenantId, first.typeId, first.id, false))
        assertEquals(listOf(first), objects.versions(tx, first.tenantId, first.typeId, first.id))
        val expected = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
        assertEquals(expected, store.read(tx, first.tenantId, StandKey.Position(first.typeId, first.id)))
    }

    private fun setupCount(url: String): Long = DriverManager.getConnection(url).use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT count(*) FROM blf_stand_cause_setup").use { rows ->
                check(rows.next())
                rows.getLong(1)
            }
        }
    }

    private fun tableNames(schema: ByteArray): Set<String> =
        Regex("(?m)^  ([a-z0-9_]+):$").findAll(schema.decodeToString()).map { it.groupValues[1] }.toSet()

    private companion object {
        val TABLES = setOf("blf_stand_cause", "blf_stand_cause_setup", "blf_installation_stand_cause_upgrade")
    }
}
