package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.api.ActorRecord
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
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayCatalogSetup
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayInventory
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
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Einrichtungswerkzeug vor der regulären Komposition mit echtem PostgreSQL und beobachteter Telemetrie. */
class StandCauseUpgradePostgresTest {
    /**
     * Mandant A führt zwei Objekte, B eines, der gelöschte keines.
     *
     * @spec SEC-53 (g) je Mandant genau ein CAUSES_UNKNOWN
     * @spec SPEC-402 Nr. 7 j) Einrichtung mit zwei Mandanten und wiederholtem Aufruf
     * @spec SPEC-406 Metrik je tatsächlich neu kennzeichnendem Mandant
     * @spec SPEC-441 Nr. 4 g) (2) Reguläre benannte Objektänderung nach bestätigter Einrichtung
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
            mapOf("x_given_name" to TypedValue.Text("Ada"), "x_family_name" to TypedValue.Text("Lovelace")))
        unit.execute(TransactionScope.Installation) { tx ->
            val tenants = PostgresTenantRegistry()
            listOf(a, b).forEach { tenants.insert(tx, Tenant(it, TenantState.ACTIVE, 1, Instant.EPOCH)) }
            tenants.insert(tx, Tenant(deleted, TenantState.DELETED, 1, Instant.EPOCH))
        }
        val second = first.copy(id = UUID.randomUUID())
        val foreign = first.copy(tenantId = b, id = UUID.randomUUID())
        listOf(first, second, foreign).forEach { seedOldModel(sourceUrl, it) }
        Files.write(work.resolve("source.yaml"), source)
        Files.write(work.resolve("target.yaml"), target)
        Files.write(work.resolve("extension.yaml"), extension)
        Files.writeString(work.resolve("layout.manifest"), inventory.manifest)
        Files.writeString(work.resolve("up.sql"), generatePostgresDdl(Files.createDirectory(work.resolve("patch")), extension))
        Referenzschema.prepareStandCauses(work, "modell", "causes-setup-probe", connections,
            { DriverManager.getConnection(targetUrl) })
        MemoryObservability(null).use { observer ->
            assertEquals(2, Referenzschema.installStandCauses(work, "modell", connections, observer))
            listOf(first, second, foreign).forEach { verifyObject(unit, objects, store, it) }
            val chain = PostgresAuditChainStore("stand-cause-probe")
            verifySetupAudit(unit, chain, a, b)
            val cause = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://example.invalid", "editor")))
            val updated = first.copy(version = 2, properties = first.properties +
                ("x_given_name" to TypedValue.Text("Augusta")))
            unit.execute(TransactionScope.Tenant(a)) { tx ->
                assertTrue(objects.update(tx, a, updated, 1, emptyMap(),
                    mapOf("x_given_name" to updated.properties["x_given_name"]), mapOf("x_given_name" to cause)))
            }
            verifyUpdatedObject(unit, objects, store, first, updated, cause)
            assertEquals(0, Referenzschema.installStandCauses(work, "modell", connections, observer))
            verifyUpdatedObject(unit, objects, store, first, updated, cause)
            verifySetupAudit(unit, chain, a, b)
            observer.export()
            assertEquals(List(2) { ReceivedSignal.Counter("blf.causes.unknown", 1, mapOf("origin" to "OPERATION")) },
                observer.received())
            assertEquals(2L, setupCount(sourceUrl))
        }
    }

    /** @spec SPEC-402 Nr. 7 j) Kennzeichnung aller tatsächlich installierten Typen und historischen Positionen. */
    @Test
    fun `Einrichtung kennzeichnet alle historischen Typen und Relationsarten`(@TempDir work: Path) {
        val inventory = PostgresReplayInventory.layouts(setOf("identity", "role", "account"),
            setOf("identity_responsible", "role_assignment", "account_of"))
        val base = PostgresSchema.derive(emptyList(), javaClass.classLoader, emptyList()).toByteArray().decodeToString()
        val legacy = schemaResource("/schema/stand-cause-legacy-layouts.yaml").decodeToString()
        val target = (base.substringBefore("\nversion:") + "\n" +
            legacy.substringAfter("tables:\n").substringBefore("\nversion:") +
            "\nversion:" + base.substringAfterLast("version:")).encodeToByteArray()
        val source = schemaTables(target, tableNames(target) - TABLES)
        val extension = Referenzschema.standCauses().toByteArray()
        val setup = PostgresReplayCatalogSetup.newInstallation(inventory)
        val oldDdl = generatePostgresDdl(Files.createDirectory(work.resolve("old")), source)
        val newDdl = generatePostgresDdl(Files.createDirectory(work.resolve("new")), target)
        val sourceUrl = installProbeDdl("stand_causes_legacy_old", oldDdl + "\n" + setup)
        val targetUrl = installProbeDdl("stand_causes_legacy_new", newDdl + "\n" + setup)
        val connections = { DriverManager.getConnection(sourceUrl) }
        val unit = PostgresUnitOfWork(connections)
        val objects = PostgresObjectStore()
        val tenant = TenantId("causes-legacy")
        val rows = listOf(
            ObjectInstance(tenant, UUID.randomUUID(), "identity", "legacy", 1,
                mapOf("x_given_name" to TypedValue.Text("Ada"))),
            ObjectInstance(tenant, UUID.randomUUID(), "role", "legacy", 1,
                mapOf("name" to TypedValue.Text("Leser"))),
            ObjectInstance(tenant, UUID.randomUUID(), "account", "legacy", 1,
                mapOf("external_id" to TypedValue.Text("Konto-1"))),
        )
        unit.execute(TransactionScope.Installation) { tx ->
            PostgresTenantRegistry().insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        seedOldLegacy(sourceUrl, rows)
        Files.write(work.resolve("source.yaml"), source)
        Files.write(work.resolve("target.yaml"), target)
        Files.write(work.resolve("extension.yaml"), extension)
        Files.writeString(work.resolve("layout.manifest"), inventory.manifest)
        Files.writeString(work.resolve("up.sql"), generatePostgresDdl(Files.createDirectory(work.resolve("patch")), extension))
        Referenzschema.prepareStandCauses(work, "legacy", "causes-legacy-probe", connections,
            { DriverManager.getConnection(targetUrl) })
        assertEquals(1, Referenzschema.installStandCauses(work, "legacy", connections))
        assertEquals(3L, setupCount(sourceUrl))
        verifyLegacy(unit, objects, rows)
        assertEquals(0, Referenzschema.installStandCauses(work, "legacy", connections))
    }

    /** Historischer Zustand der Modellprobe mit ihren alten Feld- und Historienspalten. */
    private fun seedOldModel(url: String, instance: ObjectInstance) {
        val given = (instance.properties.getValue("x_given_name") as TypedValue.Text).value
        val family = (instance.properties.getValue("x_family_name") as TypedValue.Text).value
        DriverManager.getConnection(url).use { connection ->
            connection.autoCommit = false
            connection.prepareStatement(
                "INSERT INTO obj_blf_messperson (tenant_id, id, schema_version, version, a_x_given_name, a_x_family_name) " +
                    "VALUES (?, ?, ?, ?, ?::jsonb, ?::jsonb)",
            ).use { statement ->
                statement.setString(1, instance.tenantId.value)
                statement.setObject(2, instance.id)
                statement.setString(3, instance.schemaVersion)
                statement.setLong(4, instance.version)
                statement.setString(5, CanonicalJson.write(given))
                statement.setString(6, CanonicalJson.write(family))
                statement.executeUpdate()
            }
            connection.prepareStatement(
                "INSERT INTO obj_blf_messperson_history (tenant_id, id, schema_version, version, state) " +
                    "VALUES (?, ?, ?, ?, ?::jsonb)",
            ).use { statement ->
                statement.setString(1, instance.tenantId.value)
                statement.setObject(2, instance.id)
                statement.setString(3, instance.schemaVersion)
                statement.setLong(4, instance.version)
                statement.setString(5, CanonicalJson.write(mapOf("x_given_name" to given, "x_family_name" to family)))
                statement.executeUpdate()
            }
            connection.commit()
        }
    }

    /** Historische Legacy-Objekt- und Historienzeilen mit je einem deklarierten Textfeld. */
    private fun seedOldLegacy(url: String, rows: List<ObjectInstance>) {
        val fieldNames = mapOf("identity" to "x_given_name", "role" to "name", "account" to "external_id")
        DriverManager.getConnection(url).use { connection ->
            connection.autoCommit = false
            for (row in rows) {
                val field = fieldNames.getValue(row.typeId)
                val table = "obj_${row.typeId}"
                val value = (row.properties.getValue(field) as TypedValue.Text).value
                for (target in listOf(table, "${table}_history")) {
                    connection.prepareStatement(
                        "INSERT INTO $target (tenant_id, id, schema_version, version, $field) VALUES (?, ?, ?, ?, ?)",
                    ).use { statement ->
                        statement.setString(1, row.tenantId.value)
                        statement.setObject(2, row.id)
                        statement.setString(3, row.schemaVersion)
                        statement.setLong(4, row.version)
                        statement.setString(5, value)
                        statement.executeUpdate()
                    }
                }
            }
            connection.commit()
        }
    }

    private fun verifyLegacy(unit: PostgresUnitOfWork, objects: PostgresObjectStore, rows: List<ObjectInstance>) {
        val expected = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
        val later = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
        val store = PostgresStandCauseStore(objects)
        val tenant = rows.first().tenantId
        val attributes = mapOf("identity" to "x_email", "role" to "approvalRequired", "account" to "externalId")
        val relations = mapOf("identity" to "identity_responsible", "role" to "role_assignment", "account" to "account_of")
        unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            rows.forEach { obj ->
                assertEquals(obj, objects.find(tx, tenant, obj.typeId, obj.id, false))
                assertEquals(listOf(obj), objects.versions(tx, tenant, obj.typeId, obj.id))
                assertEquals(expected, store.read(tx, tenant, StandKey.Position(obj.typeId, obj.id), null))
                assertEquals(expected, store.read(tx, tenant,
                    StandKey.Position(obj.typeId, obj.id, attributes.getValue(obj.typeId)), null))
                assertEquals(expected, store.read(tx, tenant,
                    StandKey.Edges(obj.typeId, obj.id, relations.getValue(obj.typeId)), null))
                assertEquals(later, store.read(tx, tenant, StandKey.Position(obj.typeId, obj.id, "later"), null))
            }
        }
    }

    private fun verifyObject(
        unit: PostgresUnitOfWork, objects: PostgresRegisteredObjectStore, store: PostgresStandCauseStore,
        first: ObjectInstance,
    ) = unit.execute(TransactionScope.Tenant(first.tenantId)) { tx ->
        assertEquals(first, objects.find(tx, first.tenantId, first.typeId, first.id, false))
        assertEquals(listOf(first), objects.versions(tx, first.tenantId, first.typeId, first.id))
        val expected = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
        assertEquals(expected, store.read(tx, first.tenantId, StandKey.Position(first.typeId, first.id), null))
        for (attribute in first.properties.keys) {
            assertEquals(expected, store.read(tx, first.tenantId, StandKey.Position(first.typeId, first.id, attribute), null))
        }
    }

    private fun verifySetupAudit(unit: PostgresUnitOfWork, chain: PostgresAuditChainStore, a: TenantId, b: TenantId) =
        unit.execute(TransactionScope.Installation) { tx ->
            assertEquals(listOf("CAUSES_UNKNOWN"), chain.records(tx, TransactionScope.Tenant(a), null, 50)
                .map { it.event.draft.action })
            assertEquals(listOf("CAUSES_UNKNOWN"), chain.records(tx, TransactionScope.Tenant(b), null, 50)
                .map { it.event.draft.action })
        }

    private fun verifyUpdatedObject(unit: PostgresUnitOfWork, objects: PostgresRegisteredObjectStore,
        store: PostgresStandCauseStore, first: ObjectInstance, updated: ObjectInstance, cause: CauseSet,
    ) = unit.execute(TransactionScope.Tenant(first.tenantId)) { tx ->
        val tenant = first.tenantId
        assertEquals(updated, objects.find(tx, tenant, first.typeId, first.id, false))
        assertEquals(listOf(first, updated), objects.versions(tx, tenant, first.typeId, first.id))
        val unknown = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
        val expected = CauseSet.of(unknown.origins + cause.origins, cause.actors, unknown = true)
        assertEquals(expected, store.read(tx, tenant, StandKey.Position(first.typeId, first.id, "x_given_name"), null))
        assertEquals(unknown, store.read(tx, tenant, StandKey.Position(first.typeId, first.id, "x_family_name"), null))
        assertEquals(unknown, store.read(tx, tenant, StandKey.Position(first.typeId, first.id), null))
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
