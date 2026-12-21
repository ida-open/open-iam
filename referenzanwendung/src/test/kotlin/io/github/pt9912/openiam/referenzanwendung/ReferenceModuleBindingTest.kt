package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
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
    @Test
    fun `Der fehlende Teilnehmer des weiterhin installierten Artefakts hält den Lauf an`() {
        val work = MemoryUnitOfWork(MemoryDatabase())
        val declarations = RecordDeclarations.load()
        val registry = TypeRegistry.register(listOf(SchemaAbleitungTestTypes))
        val artifact = ReferenceTypeArtifact("werkstatt-typen", WerkstattTeilnehmer::class.java)
        val tenant = TenantId("werk-a")
        fun bind(participants: Map<String, MutationParticipant?>) = referenceModuleRegistry(
            work, registry, emptyList(), mapOf(SchemaAbleitungTestTypes::class.java to artifact), participants,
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
