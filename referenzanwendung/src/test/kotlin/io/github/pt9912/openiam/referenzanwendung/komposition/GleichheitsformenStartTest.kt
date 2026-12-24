package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.iam.types.access.AccessTypeModule
import java.sql.Connection
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Start der Basiskomposition mit und ohne Quelle der Gleichheitsformen. Die Datenhaltung ist die JDBC-Probe der
 * Starttransaktion; die Quelle wird beim Start gebunden und nicht gelesen.
 */
class GleichheitsformenStartTest {
    private val requested = mutableListOf<Collection<SchemaSnapshot>>()

    /**
     * Fehlt die Quelle zu einem stabil pseudonymisierten Attribut, endet der Bau ohne ausgelieferte Policy vor der
     * ersten Verbindung mit dem Namen des Ports.
     *
     * @spec SPEC-235 Nr. 1 `DETERMINISTIC` ohne `PolicyDataSource`
     * @spec SPEC-388 Nr. 1 Pflicht von `PolicyDataSource` ohne `blf-policy`
     * @spec SPEC-101 Name des fehlenden Ports
     */
    @Test
    fun `ein stabil pseudonymisiertes Attribut ohne Quelle beendet den Start vor der Datenhaltung`() {
        assertSourceMissing(registry(PolicyDatenTestTypes), modelPolicy = false)
    }

    /**
     * Die ausgelieferte Policy verlangt die Quelle auch ohne pseudonymisiertes Attribut.
     *
     * @spec SPEC-388 Nr. 1 Pflicht von `PolicyDataSource` mit `blf-policy`
     */
    @Test
    fun `die ausgelieferte Policy ohne Quelle beendet den Start vor der Datenhaltung`() {
        assertSourceMissing(roles(), modelPolicy = true)
    }

    /**
     * Mit gebundener Quelle startet die Komposition ohne und mit ausgelieferter Policy. Die Quelle entsteht je Start
     * einmal zu den registrierten Typen.
     *
     * @spec SPEC-388 Nr. 1 Quelle der Engine auch ohne `blf-policy`
     */
    @Test
    fun `mit Quelle startet die Komposition ohne und mit ausgelieferter Policy`() {
        for ((types, modelPolicy) in listOf(
            registry(PolicyDatenTestTypes) to false, roles(PolicyDatenTestTypes) to true, roles() to true,
        )) {
            requested.clear()
            start(types, modelPolicy, PolicyDataSource { _, _, _ -> error("Der Start liest die Quelle nicht") })
            assertEquals(listOf(types.snapshots.toSet()), requested.map { it.toSet() })
        }
    }

    /**
     * Ohne stabil pseudonymisiertes Attribut und ohne ausgelieferte Policy startet die Komposition ohne Quelle und
     * fordert keine an.
     *
     * @spec SPEC-388 Nr. 1 keine Pflicht bei `TOKENIZED` oder ohne Pseudonymisierung
     */
    @Test
    fun `rückführbares oder kein Pseudonym verlangt ohne Policy keine Quelle`() {
        for (types in listOf(registry(RueckfuehrbarTestTypes), registry(SchemaAbleitungTestTypes))) {
            start(types, modelPolicy = false, source = null)
        }
        assertEquals(emptyList<Collection<SchemaSnapshot>>(), requested)
    }

    /** Ohne eigene Angabe bindet die Komposition die Quelle des Persistenzadapters und startet. */
    @Test
    fun `die Voreinstellung bindet die Quelle des Persistenzadapters`() {
        val database = ModulstartDatenbank()
        Basiskomposition(
            { database.open() }, registry = registry(PolicyDatenTestTypes),
            identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(),
            identityMarkArchive = ModulstartDatenbank.archive(),
            persistence = PersistenceSettings(connections = 1), pseudonymKeys = MemoryPseudonymKeys(null),
        ).close()
        assertEquals(Referenzschema.module.toSet() + "referenzanwendung", database.artifacts)
    }

    private fun assertSourceMissing(types: TypeRegistry, modelPolicy: Boolean) {
        val failure = assertThrows<InitializationFailed> {
            build(types, modelPolicy, source = null) { error("Datenhaltung berührt") }
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED to "PolicyDataSource", failure.code to failure.port)
    }

    private fun start(types: TypeRegistry, modelPolicy: Boolean, source: PolicyDataSource?) {
        val database = ModulstartDatenbank()
        build(types, modelPolicy, source) { database.open() }.close()
        assertEquals(Referenzschema.module.toSet(), database.artifacts intersect Referenzschema.module.toSet())
    }

    private fun build(
        types: TypeRegistry, modelPolicy: Boolean, source: PolicyDataSource?, connections: () -> Connection,
    ) = Basiskomposition(
        connections, registry = types, tenantPolicyEnabled = modelPolicy,
        identityLookupKeys = ModulstartDatenbank.lookupKeys,
        identityDeletionArchive = ModulstartDatenbank.archive(), identityMarkArchive = ModulstartDatenbank.archive(),
        persistence = PersistenceSettings(connections = 1), pseudonymKeys = MemoryPseudonymKeys(null),
        policyDataSource = { snapshots -> source.also { requested += snapshots } },
    )

    private fun registry(types: TypeModuleProvider) = TypeRegistry.register("referenzanwendung", listOf(types))

    /** Identitäts- und Rollentypen, die die ausgelieferte Policy verlangt, mit [additional]. */
    private fun roles(vararg additional: TypeModuleProvider) =
        Basiskomposition.registry(listOf(AccessTypeModule()) + additional, "referenzanwendung")
}
