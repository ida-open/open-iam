package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchemaFile
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.iam.types.access.AccessTypeModule
import java.security.MessageDigest
import java.sql.Connection
import java.time.Instant
import java.util.HexFormat
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Start der Basiskomposition mit und ohne Quelle der Gleichheitsformen und mit und ohne `PseudonymKeyProvider`. Die
 * Datenhaltung ist die JDBC-Probe der Starttransaktion, beim Fall mit einer Anfrage der Tabellenbestand.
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
        assertSourceMissing(registry(PolicyDatenTestTypes))
    }

    /**
     * Die ausgelieferte Policy verlangt die Quelle auch ohne pseudonymisiertes Attribut.
     *
     * @spec SPEC-388 Nr. 1 Pflicht von `PolicyDataSource` mit `blf-policy`
     */
    @Test
    fun `die ausgelieferte Policy ohne Quelle beendet den Start vor der Datenhaltung`() {
        assertSourceMissing(roles())
    }

    /**
     * Mit gebundener Quelle startet die Komposition ohne und mit ausgelieferter Policy. Die Quelle entsteht je Start
     * einmal zu den registrierten Typen.
     *
     * @spec SPEC-388 Nr. 1 Quelle der Engine auch ohne `blf-policy`
     */
    @Test
    fun `mit Quelle startet die Komposition ohne und mit ausgelieferter Policy`() {
        for (types in listOf(registry(PolicyDatenTestTypes), roles(PolicyDatenTestTypes), roles())) {
            requested.clear()
            start(types, UNREAD)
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
            start(types, source = null)
        }
        assertEquals(emptyList<Collection<SchemaSnapshot>>(), requested)
    }

    /**
     * Ohne `PseudonymKeyProvider` endet der Bau vor der ersten Verbindung mit dem Namen des Ports, bei beiden Arten der
     * Pseudonymisierung und an einem anderen Typ als `identity`.
     *
     * @spec SPEC-235 Nr. 1 Wert ungleich `NONE` ohne die Ports nach SPEC-236
     * @spec SPEC-101 Name des fehlenden Ports
     */
    @Test
    fun `ein pseudonymisiertes Attribut ohne Schlüsselanbieter beendet den Start vor der Datenhaltung`() {
        for (module in listOf(DeterministischTestTypes, RueckfuehrbarTestTypes)) {
            val failure = assertThrows<InitializationFailed> {
                build(registry(module), UNREAD, keys = null) { error("Datenhaltung berührt") }
            }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED to "PseudonymKeyProvider", failure.code to failure.port)
        }
    }

    /**
     * Ohne pseudonymisiertes Attribut startet die Komposition ohne `PseudonymKeyProvider`.
     *
     * @spec SPEC-235 Nr. 1 keine Pflicht bei `NONE`
     */
    @Test
    fun `ohne pseudonymisiertes Attribut startet die Komposition ohne Schlüsselanbieter`() {
        start(registry(SchemaAbleitungTestTypes), source = null, keys = null)
    }

    /**
     * Ohne ausgelieferte Policy gelingt eine autorisierte Anfrage, ohne dass die Autorisierung die für die Engine
     * gebundene Quelle liest.
     *
     * @spec SPEC-388 Nr. 1 getrennte Bindung von Policy und Auswertung
     */
    @Test
    fun `eine Anfrage ohne ausgelieferte Policy liest die Quelle der Auswertung nicht`() {
        val types = Basiskomposition.registry(listOf(PolicyDatenTestTypes), "referenzanwendung")
        val now = Instant.parse("2026-02-03T04:05:06Z")
        val tenant = TenantId("quelle-ungelesen")
        val database = installation(Referenzschema.registry(types))
        PostgresUnitOfWork(database::open).execute(TransactionScope.Installation) { tx ->
            PostgresTenantRegistry().insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
        var reads = 0
        val source = PolicyDataSource { _, _, _ ->
            reads++
            error("Die Autorisierung liest die Quelle der Auswertung")
        }
        val caller = SecurityContext("leser", "USER", "https://idp.example", tenant.value, null, setOf("reader"),
            now, UUID.randomUUID().toString())
        build(types, source, connections = database::open).use { app ->
            assertEquals(types.snapshot("identity"), app.schemaQueries.getType(caller, "identity"))
        }
        assertEquals(1, requested.size)
        assertEquals(0, reads)
    }

    /** Ohne eigene Angabe bindet die Komposition selbst eine Quelle und startet; welche, prüft der Fall nicht. */
    @Test
    fun `die Voreinstellung bindet eine Quelle`() {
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

    /** @spec SPEC-388 Nr. 1 · role ohne Identity-Modul kann die wirksamen Rollen nicht ermitteln. */
    @Test
    fun `eine Registry mit Rolle ohne Identität endet bereits vor dem Verbindungsaufbau`() {
        val missing = assertThrows<InitializationFailed> {
            requireBaseStartupPorts(registry(RoleOnly), lookupKeysBound = true,
                deletionArchiveBound = true, markArchiveBound = true)
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED to "EffectiveRoleSource", missing.code to missing.port)
    }

    private fun assertSourceMissing(types: TypeRegistry) {
        val failure = assertThrows<InitializationFailed> {
            build(types, source = null) { error("Datenhaltung berührt") }
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED to "PolicyDataSource", failure.code to failure.port)
    }

    private fun start(
        types: TypeRegistry, source: PolicyDataSource?,
        keys: PseudonymKeyProvider? = MemoryPseudonymKeys(null),
    ) {
        val database = ModulstartDatenbank()
        build(types, source, keys) { database.open() }.close()
        assertEquals(Referenzschema.module.toSet(), database.artifacts intersect Referenzschema.module.toSet())
    }

    private fun build(
        types: TypeRegistry, source: PolicyDataSource?,
        keys: PseudonymKeyProvider? = MemoryPseudonymKeys(null), connections: () -> Connection,
    ) = Basiskomposition(
        connections, listOf(Grant("reader", "schema.read", typeId = null)), registry = types,
        identityLookupKeys = ModulstartDatenbank.lookupKeys,
        identityDeletionArchive = ModulstartDatenbank.archive(), identityMarkArchive = ModulstartDatenbank.archive(),
        persistence = PersistenceSettings(connections = 1), pseudonymKeys = keys,
        policyDataSource = { snapshots -> source.also { requested += snapshots } },
    )

    /** Tabellenbestand zu [schema] mit dem Installationsinventar, das der Start prüft. */
    private fun installation(schema: PostgresSchemaFile) = TabellenDatenbank(schema.toByteArray()).also { database ->
        val manifest = checkNotNull(schema.replayInventory).manifest
        val digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(manifest.toByteArray()))
        database.open().use { connection ->
            connection.prepareStatement(
                "INSERT INTO blf_installation_replay_catalog (singleton, manifest, digest) VALUES (TRUE, ?, ?)",
            ).use {
                it.setString(1, manifest)
                it.setString(2, digest)
                it.executeUpdate()
            }
        }
    }

    private fun registry(types: TypeModuleProvider) = TypeRegistry.register("referenzanwendung", listOf(types))

    /** Identitäts- und Rollentypen, die die ausgelieferte Policy verlangt, mit [additional]. */
    private fun roles(vararg additional: TypeModuleProvider) =
        Basiskomposition.registry(listOf(AccessTypeModule()) + additional, "referenzanwendung")

    private companion object {
        val UNREAD = PolicyDataSource { _, _, _ -> error("Der Start liest die Quelle nicht") }
    }
}

private object RoleOnly : TypeModuleProvider {
    override val types = listOf(StandaloneRole::class.java)
}

@ObjectType("role")
private data class StandaloneRole(val name: String)
