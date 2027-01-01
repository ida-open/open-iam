package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.engine.ModuleWriteSession
import io.github.pt9912.openiam.blf.testing.memory.MemoryModuleUseStore
import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.InstallationModule
import io.github.pt9912.openiam.blf.engine.ModuleBinding
import io.github.pt9912.openiam.blf.engine.ModuleRegistry
import org.junit.jupiter.api.Assertions.assertInstanceOf
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InstallationManifestStore
import io.github.pt9912.openiam.blf.api.ManifestUnreadable
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryInstallationManifestStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.RecordDeclarations
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** @spec SPEC-125 g) (8) Das registrierte Artefakt verlangt seinen eigenen Mutationsteilnehmer beim Replay. */
class ReferenceModuleBindingTest {
    /** @spec SPEC-428 Nr. 4 · technischer Registrierungsfehler der Initialisierung mit Ursache */
    @Test
    fun `Ein regulärer Commitfehler der Registrierung erhält die Bootstrapfehlerform`() {
        val database = MemoryDatabase()
        val work = MemoryUnitOfWork(database)
        val layout = CurrentModuleLayout("probe", null, emptyList())
        val manifest = MemoryInstallationManifestStore(RecordDeclarations.load(), listOf(layout))
        val registry = ModuleRegistry(work, manifest, listOf(InstallationModule(layout)),
            MemoryModuleUseStore(database) { _, _ -> true })
        database.faults.failNextCommit(TransactionFailed.Kind.UNAVAILABLE)
        val failure = assertThrows<InitializationFailed> { registry.registerForInitialization(emptyList()) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals("blf_installation_module", failure.parameter)
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, assertInstanceOf(TransactionFailed::class.java, failure.cause).kind)
        assertEquals(emptySet<String>(), work.execute(TransactionScope.Installation) { tx ->
            manifest.read(tx).readComplete().artifactNames
        })
        val registration = registry.registerForInitialization(emptyList())
        registry.start(registration) {
            assertEquals(ModuleBinding.Complete, registry.deletionBinding())
        }
    }

    /** @spec SPEC-428 Nr. 4 · beim Eintragen nicht lesbares Modulverzeichnis mit Ursache */
    @Test
    fun `Ein beim Eintragen unlesbares Verzeichnis erhält die Bootstrapfehlerform`() {
        val layout = CurrentModuleLayout("probe", null, emptyList())
        val store = MemoryInstallationManifestStore(RecordDeclarations.load(), listOf(layout))
        val unreadable = object : InstallationManifestStore by store {
            override fun write(tx: Transaction) = throw ManifestUnreadable(IllegalStateException("nicht lesbar"))
        }
        val database = MemoryDatabase()
        val registry = ModuleRegistry(MemoryUnitOfWork(database), unreadable, listOf(InstallationModule(layout)),
            MemoryModuleUseStore(database) { _, _ -> true })
        val failure = assertThrows<InitializationFailed> { registry.registerForInitialization(emptyList()) }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals("blf_installation_module", failure.parameter)
        assertInstanceOf(ManifestUnreadable::class.java, failure.cause)
    }

    @Test
    fun `Der fehlende Teilnehmer des weiterhin installierten Artefakts hält den Lauf an`() {
        val database = MemoryDatabase()
        val work = MemoryUnitOfWork(database)
        val declarations = RecordDeclarations.load()
        val registry = TypeRegistry.register(listOf(SchemaAbleitungTestTypes))
        val artifact = ReferenceTypeArtifact("werkstatt-typen", WerkstattTeilnehmer::class.java)
        val tenant = TenantId("werk-a")
        fun bind(participants: Map<String, MutationParticipant?>) = referenceModuleRegistry(
            ModuleWriteSession(work, MemoryModuleUseStore(database) { _, _ -> true }), registry, emptyList(), mapOf(SchemaAbleitungTestTypes::class.java to artifact), emptyMap(), participants,
            openManifest = { MemoryInstallationManifestStore(declarations, it) },
        )

        val complete = bind(mapOf(artifact.name to WerkstattTeilnehmer()))
        complete.register()
        complete.requireReplayBinding(tenant)
        for (binding in listOf(emptyMap(), mapOf(artifact.name to null))) {
            val failure = assertThrows<InitializationFailed> { bind(binding).requireReplayBinding(tenant) }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
            assertEquals("MutationParticipant", failure.port)
            assertEquals(artifact.name, failure.parameter)
            assertEquals(tenant, failure.tenantId)
        }
    }

    private class WerkstattTeilnehmer : MutationParticipant {
        val changes = mutableListOf<ObjectChange>()
        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) {
            this.changes.addAll(changes)
        }
    }
}
