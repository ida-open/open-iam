package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.ModuleUseStore
import io.github.pt9912.openiam.blf.engine.InstallationModule
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresModuleUseStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.Deregistration
import io.github.pt9912.openiam.blf.engine.ModuleBinding
import io.github.pt9912.openiam.blf.engine.ModuleRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresInstallationManifestStore
import io.github.pt9912.openiam.iam.types.access.AccessTypeModule
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class ModuleRegistryPostgresTest {
    /**
     * @spec SPEC-428 Nr. 8 a) Die Initialisierung hinterlegt Ressourcen, Typartefakte und Erweiterung in PostgreSQL.
     * @spec SPEC-125 g) (8) Ein noch bestehendes archiviertes Objekt hält die kleinere Komposition vor der Anwendung an.
     * @spec SPEC-341 Nr. 1 i) Bei identity und role sind Ledger, Verzeichnis und Zuweisungsprüfung produktiv gebunden.
     */
    @Test
    fun `Das vollständige Rollenprofil startet mit leeren Archiven und führt alle Artefakte`(@TempDir work: Path) {
        val registry = Basiskomposition.registry(listOf(AccessTypeModule(), MessageTypes, TagTypes))
        val declarations: Map<Class<out TypeModuleProvider>, ReferenceTypeArtifact> = mapOf(
            MessageTypes::class.java to ReferenceTypeArtifact("referenzanwendung", null),
            TagTypes::class.java to ReferenceTypeArtifact("werkstatt-typen", TagParticipant::class.java),
        )
        val url = installDerivedSchema("module_registry", Referenzschema.registry(registry), work)
        val tenant = TenantId("werk-a")
        val message = UUID.randomUUID()
        ArchivePostgresFixture(work.resolve("archiv")).use { archive ->
            val ports = archive.archive()
            Basiskomposition(
                { DriverManager.getConnection(url) }, registry = registry, identityLookupKeys = PgLookupKeys(),
                identityDeletionArchive = ports, identityMarkArchive = ports,
                typeArtifacts = declarations, moduleParticipants = mapOf("werkstatt-typen" to TagParticipant()),
            ).use { app ->
                assertEquals(ModuleBinding.Complete, app.moduleRegistry.deletionBinding())
                val reader = ModuleRegistry(app.unitOfWork, PostgresInstallationManifestStore(javaClass.classLoader, emptyList()),
                    emptyList())
                val expected = Referenzschema.module.toSet() + setOf("open-iam-identity-types", "open-iam-access-types",
                    "referenzanwendung", "werkstatt-typen")
                assertEquals(ModuleBinding.Missing(expected), reader.deletionBinding())
                app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                    app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
                }
                app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                    val snapshot = checkNotNull(registry.snapshot("meldung"))
                    PostgresRegisteredObjectStore(registry.snapshots).insertFixture(tx, tenant,
                        ObjectInstance(tenant, message, snapshot.typeId, snapshot.version, 1, emptyMap()))
                    val entry = MarkEntry(tenant, MarkCategory.ACCOUNT_EXEMPTION, "4a645271-0bdf-463a-8dff-34e2c346c260", MarkOp.CLEAR, null, Instant.EPOCH)
                    app.durableMarkLedger.record(tx, tenant, entry)
                    assertTrue(app.durableMarkLedger.closed(tx, tenant, entry.category, entry.markId))
                    assertFalse(app.unapprovedAssignments.exists(tx, tenant, setOf("berichte.lesen"), null))
                }
            }
            ports.append(DeletionEntry(tenant, message, Instant.EPOCH))
            val withoutParticipant = assertThrows<InitializationFailed> {
                Basiskomposition(
                    { DriverManager.getConnection(url) }, registry = registry, typeArtifacts = declarations,
                    identityLookupKeys = PgLookupKeys(), identityDeletionArchive = ports, identityMarkArchive = ports,
                ).close()
            }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, withoutParticipant.code)
            assertEquals("MutationParticipant", withoutParticipant.port)
            assertEquals("werkstatt-typen", withoutParticipant.parameter)
            assertEquals(tenant, withoutParticipant.tenantId)
            val failure = assertThrows<InitializationFailed> {
                Basiskomposition(
                    { DriverManager.getConnection(url) },
                    registry = Basiskomposition.registry(listOf(AccessTypeModule(), MessageTypes), "referenzanwendung"),
                    identityLookupKeys = PgLookupKeys(), identityDeletionArchive = ports, identityMarkArchive = ports,
                ).close()
            }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
            assertEquals("werkstatt-typen", failure.port)
            assertEquals(tenant, failure.tenantId)
        }
    }

    /**
     * K5 bis K8 und K11. Das Werkzeug konkurriert mit zwei Replikaten. Nach Austragen und erneuter
     * Registrierung bleibt der zweite Mandant geschützt. Die kleinere Komposition wendet den Löscheintrag an.
     *
     * @spec SPEC-428 Nr. 8 b) · Austragen allein bei nachgewiesener Leere über alle Mandanten
     * @spec SPEC-256 Nr. 1 · Nachweis der Ersteinrichtung aus denselben Artefakten wie die Komposition
     */
    @Test
    fun `Das Austragen verlangt den Nachweis der Ersteinrichtung und leere Tabellen`(@TempDir work: Path) {
        val registry = Basiskomposition.registry(listOf(AccessTypeModule(), MessageTypes, TagTypes))
        val declarations: Map<Class<out TypeModuleProvider>, ReferenceTypeArtifact> = mapOf(
            MessageTypes::class.java to ReferenceTypeArtifact("referenzanwendung", null),
            TagTypes::class.java to ReferenceTypeArtifact("werkstatt-typen", TagParticipant::class.java),
        )
        val url = installDerivedSchema("module_deregistration", Referenzschema.registry(registry), work,
            Referenzschema.moduleInventory(registry, declarations))
        val tenant = TenantId("werk-b")
        val message = UUID.randomUUID()
        val open = { DriverManager.getConnection(url) }
        val port = PostgresModuleUseStore(open)
        val tags = "werkstatt-typen"
        val current = CurrentModuleLayout(tags, null, listOf(checkNotNull(registry.snapshot("etikett"))))
        val messages = CurrentModuleLayout("referenzanwendung", null, listOf(checkNotNull(registry.snapshot("meldung"))))
        fun tool(layout: CurrentModuleLayout, use: ModuleUseStore = port) = ModuleRegistry(
            PostgresUnitOfWork(open), PostgresInstallationManifestStore(javaClass.classLoader, listOf(layout)),
            listOf(InstallationModule(layout)), use,
        )
        val modules = tool(current)
        ArchivePostgresFixture(work.resolve("archiv")).use { archive ->
            val ports = archive.archive()
            fun start() = Basiskomposition(
                open, registry = registry, identityLookupKeys = PgLookupKeys(),
                identityDeletionArchive = ports, identityMarkArchive = ports,
                typeArtifacts = declarations, moduleParticipants = mapOf(tags to TagParticipant()),
            )
            start().use { first ->
                start().use { assertEquals(Deregistration.IN_USE, modules.deregister(tags)) }
                assertEquals(Deregistration.IN_USE, modules.deregister(tags))
                first.unitOfWork.execute(TransactionScope.Installation) { tx ->
                    first.tenants.insert(tx, Tenant(TenantId("werk-a"), TenantState.ACTIVE, 1, Instant.EPOCH))
                }
            }
            assertConcurrentStart(url, tags, port, ::start) { tool(current, it) }
            start().use { app ->
                assertTrue(registered(url, tags))
                app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                    app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
                }
                app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                    val snapshot = checkNotNull(registry.snapshot("meldung"))
                    PostgresRegisteredObjectStore(registry.snapshots).insertFixture(tx, tenant,
                        ObjectInstance(tenant, message, snapshot.typeId, snapshot.version, 1, emptyMap()))
                }
            }
            val row = checkNotNull(directoryRow(url, "referenzanwendung"))
            assertEquals(Deregistration.IN_USE, tool(messages).deregister("referenzanwendung"))
            assertEquals(row, directoryRow(url, "referenzanwendung"))
            val former = tool(CurrentModuleLayout(tags, null, emptyList()))
            assertHistory(url, tenant, tags, former, modules)

            ports.append(DeletionEntry(tenant, message, Instant.EPOCH))
            val reduced = Basiskomposition.registry(listOf(AccessTypeModule(), MessageTypes), "referenzanwendung")
            Basiskomposition(open, registry = reduced, identityLookupKeys = PgLookupKeys(),
                identityDeletionArchive = ports, identityMarkArchive = ports).use { app ->
                assertEquals(ModuleBinding.Complete, app.moduleRegistry.deletionBinding())
                app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                    assertNull(PostgresRegisteredObjectStore(reduced.snapshots).find(tx, tenant, "meldung", message, false))
                }
            }
            assertFalse(registered(url, tags))
        }
    }

    /** @spec SPEC-341 Nr. 1 h) und i) Das Bestandsprofil bindet Principals und dauerhafte Vermerke bei Identity. */
    @Test
    fun `Der Bestandsaufbau verwendet die Betreiberverwahrung und beide Archivbindungen`(@TempDir work: Path) {
        val extension = generatePostgresDdl(work, Referenzschema.legacy().toByteArray())
        val url = installProbeDdl("module_registry_legacy", Basiskomposition.schema() + "\n" + extension)
        val tenant = TenantId("werk-bestand")
        val keys = PgLookupKeys().apply { register(tenant) }
        ArchivePostgresFixture(work.resolve("archiv")).use { archive ->
            val ports = archive.archive()
            Basiskomposition({ DriverManager.getConnection(url) }, identityLookupKeys = keys,
                identityDeletionArchive = ports, identityMarkArchive = ports).use { app ->
                assertEquals(ModuleBinding.Complete, app.moduleRegistry.deletionBinding())
                app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                    app.tenants.insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
                }
                app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                    val actor = Actor("https://werk.invalid", "planung")
                    assertNull(app.identityReads().principals.resolve(tx, tenant, actor, null, Instant.EPOCH))
                    val entry = MarkEntry(tenant, MarkCategory.ACCOUNT_EXEMPTION, UUID.randomUUID().toString(),
                        MarkOp.CLEAR, null, Instant.EPOCH)
                    app.durableMarkLedger.record(tx, tenant, entry)
                    assertTrue(app.durableMarkLedger.closed(tx, tenant, entry.category, entry.markId))
                }
            }
        }
    }

    private fun execute(url: String, sql: String) {
        DriverManager.getConnection(url).use { connection -> connection.createStatement().use { it.execute(sql) } }
    }

    private fun assertConcurrentStart(
        url: String, tags: String, port: ModuleUseStore, start: () -> Basiskomposition,
        tool: (ModuleUseStore) -> ModuleRegistry,
    ) {
        var attempts = 0
        val occupied = object : ModuleUseStore by port {
            override fun provenEmpty(tx: Transaction, artifact: String): Boolean {
                val failure = assertThrows<InitializationFailed> { start().close() }
                assertEquals(ErrorCode.PORT_UNAVAILABLE, failure.code)
                assertEquals("ModuleUseStore", failure.port)
                attempts++
                return port.provenEmpty(tx, artifact)
            }
        }
        repeat(2) {
            assertEquals(Deregistration.DEREGISTERED, tool(occupied).deregister(tags))
            assertEquals(it + 1, attempts)
            assertFalse(registered(url, tags))
        }
    }

    private fun assertHistory(
        url: String, tenant: TenantId, tags: String, former: ModuleRegistry, modules: ModuleRegistry,
    ) {
        execute(url, "INSERT INTO obj_etikett_history (tenant_id, id, schema_version, version, state) " +
            "VALUES ('${tenant.value}', '${UUID.randomUUID()}', '', 1, '{}')")
        assertEquals(Deregistration.IN_USE, former.deregister(tags))
        assertTrue(registered(url, tags))
        execute(url, "DELETE FROM obj_etikett_history")
        execute(url, "CREATE TABLE nachweis_kopie AS TABLE blf_installation_module_origin")
        execute(url, "DELETE FROM blf_installation_module_origin")
        assertEquals(Deregistration.IN_USE, modules.deregister(tags))
        assertTrue(registered(url, tags))
        execute(url, "INSERT INTO blf_installation_module_origin SELECT * FROM nachweis_kopie")
        assertEquals(Deregistration.DEREGISTERED, former.deregister(tags))
    }

    private fun registered(url: String, artifact: String) = directoryRow(url, artifact) != null

    private fun directoryRow(url: String, artifact: String) = DriverManager.getConnection(url).use { connection ->
        val sql = "SELECT to_jsonb(m)::text FROM blf_installation_module m WHERE module_name = ?"
        connection.prepareStatement(sql).use { statement ->
            statement.setString(1, artifact)
            statement.executeQuery().use { if (it.next()) it.getString(1) else null }
        }
    }

    private class TagParticipant : MutationParticipant {
        val applied = mutableListOf<ObjectChange>()
        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) {
            applied.addAll(changes)
        }
    }

    private object MessageTypes : TypeModuleProvider {
        override val types = listOf(Message::class.java)
    }

    private object TagTypes : TypeModuleProvider {
        override val types = listOf(Tag::class.java)
    }

    @ObjectType(id = "etikett")
    private data class Tag(val text: String?)

    @ObjectType(id = "meldung")
    private data class Message(val text: String?)
}
