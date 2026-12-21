package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BrokerVerification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OutboundMessage
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import io.github.pt9912.openiam.iam.connector.keycloak.KeycloakTarget
import io.github.pt9912.openiam.iam.connector.keycloak.RevocationCheck
import io.github.pt9912.openiam.iam.types.access.AccessTypeModule
import io.github.pt9912.openiam.iam.types.provisioning.ProvisioningTypeModule
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import java.sql.Connection
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Konfiguration der Basiskomposition ohne Datenbank. */
class BasiskompositionTest {
    private val endpoint = Endpoint("https", "ziel.invalid", 443)
    private val provider = SecretProvider { _ -> error("nicht aufgerufen") }
    private val untouched: () -> Connection = { error("Datenhaltung berührt") }

    /**
     * Katalog, Regelstände und Broker lesen Pakete mit [Basiskomposition.PROZESS_DEKLARATIONEN], der Prozesskern
     * liest sie beim Schritt mit seinen eigenen Deklarationen. Beide führen dieselben Befehlsarten mit
     * denselben Feldern und demselben `candidate` sowie dieselben Ereignistypen.
     *
     * @spec SPEC-401 Nr. 3 b) Komposition bindet den Kandidaten-Handler; Aktivierung liest mit den Deklarationen des Kerns
     */
    @Test
    fun `die Paketdeklarationen der Komposition sind die des Prozesskerns`() {
        val database = ModulstartDatenbank()
        Basiskomposition({ database.open() }, registry = ModulstartDatenbank.registry,
            identityLookupKeys = ModulstartDatenbank.lookupKeys,
            identityDeletionArchive = ModulstartDatenbank.archive(),
            identityMarkArchive = ModulstartDatenbank.archive(),
            secrets = provider, targets = emptyList(),
            persistence = PersistenceSettings(connections = 1)).use { app ->
            val kernel = app.processes.declarations
            val static = Basiskomposition.PROZESS_DEKLARATIONEN
            assertEquals(static.commands.sortedBy { it.commandType }, kernel.commands.sortedBy { it.commandType })
            assertEquals(static.eventTypes, kernel.eventTypes)
            assertTrue(kernel.commands.all { it.candidate })
        }
    }

    @Test
    fun `jedes Attribut der Erweiterung von identity traegt das Praefix x_ und ist kein Pflichtattribut`() {
        val attributes = Basiskomposition.IDENTITY.attributes.values

        assertEquals(setOf("x_given_name", "x_family_name", "x_email", "x_department", "x_display_name"), attributes.map { it.attributeId }.toSet())
        assertEquals(emptyList<String>(), attributes.filter { !it.attributeId.startsWith("x_") || it.required }.map { it.attributeId })
    }

    @Test
    fun `die Spalten der Tabelle und die Namen im Regelpaket sind die der Erweiterung`() {
        val schema = Basiskomposition.schema()
        val rule = Basiskomposition.anzeigename().decodeToString()

        Basiskomposition.IDENTITY.attributes.keys.forEach { assertEquals(true, Regex("\\b$it\\b").containsMatchIn(schema), it) }
        assertEquals(emptyList<String>(), listOf("given_name", "family_name", "email", "department", "display_name")
            .filter { Regex("(?<![\\w])$it\\s+text").containsMatchIn(schema) || Regex("\"(attributeId|name)\": \"$it\"").containsMatchIn(rule) })
    }

    @Test
    fun `das Schreibbudget des Ziels keycloak folgt den Zeitgrenzen seines Connectors`() {
        val timeouts = TargetTimeouts(connect = Duration.ofSeconds(2), request = Duration.ofSeconds(200))

        val binding = Basiskomposition.keycloak(TenantId("t-1"), endpoint, timeouts = timeouts).bind(provider)

        assertSame(timeouts, binding.timeouts)
    }

    @Test
    fun `das Ziel keycloak gilt in dem Mandanten, den die Zielkonfiguration nennt`() {
        val first = Basiskomposition.keycloak(TenantId("t-1"), endpoint).bind(provider)
        val second = Basiskomposition.keycloak(TenantId("t-2"), endpoint).bind(provider)

        assertEquals(TenantId("t-1"), first.tenantId)
        assertEquals(TenantId("t-1"), first.ref().tenantId)
        assertEquals(TenantId("t-2"), second.tenantId)
        assertEquals(TenantId("t-2"), second.ref().tenantId)
    }

    @Test
    fun `Command-Aufbewahrung unter einem Tag endet vor der Datenhaltung`() {
        val problem = assertThrows<BlfException> { Basiskomposition(untouched, commandRetentionDays = 0) }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, problem.code)
    }

    @Test
    fun `eine leere Aktivierungsgruppe wird vor Zielbindung und Datenhaltung abgewiesen`() {
        val untouchedTarget = ZielKonfiguration(requiresSecrets = false) { error("keine Zielbindung") }
        val basis = assertThrows<BlfException> {
            Basiskomposition(untouched, targets = listOf(untouchedTarget), eventCausesCleanupBatchSize = 0)
        }
        val model = assertThrows<BlfException> {
            BlfModelComposition(untouched, "activation-config-test", eventCausesCleanupBatchSize = 0)
        }
        assertEquals(ErrorCode.EVENT_CONFIGURATION_INVALID, basis.code)
        assertEquals(ErrorCode.EVENT_CONFIGURATION_INVALID, model.code)
    }

    @Test
    fun `beide Kompositionen weisen eine fehlerhafte Tokenhoechstlaenge vor der Datenhaltung ab`() {
        val basis = assertThrows<InitializationFailed> {
            Basiskomposition(untouched, correlationIdTokenMaxLength = "35")
        }
        val model = assertThrows<InitializationFailed> {
            BlfModelComposition(untouched, "test", correlationIdTokenMaxLength = "129")
        }
        assertEquals(listOf(basis.code, basis.parameter), listOf(model.code, model.parameter))
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, basis.code)
        assertEquals("CORRELATION_ID_TOKEN_MAX_LENGTH", basis.parameter)
    }

    @Test
    fun `eine Referenz ohne angebundenen Provider endet den Bau mit PORT_NOT_CONFIGURED vor der Datenhaltung`() {
        val failure = assertThrows<BlfException> {
            Basiskomposition(untouched, targets = listOf(Basiskomposition.keycloak(TenantId("t-1"), endpoint)))
        }

        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
    }

    @Test
    fun `eine feste Korrelation benoetigt ein Quellattribut im registrierten Snapshot`() {
        val bound = Basiskomposition.keycloak(TenantId("t-1"), endpoint).bind(provider)
        val mapping = bound.mapping.objects.single()
        val wrong = mapping.copy(correlation = mapping.correlation.copy(sourceAttributeId = "fehlt"))
        val target = ZielKonfiguration(requiresSecrets = false) {
            bound.copy(mapping = bound.mapping.copy(objects = listOf(wrong)))
        }
        val failure = assertThrows<BlfException> { Basiskomposition(untouched, targets = listOf(target)) }
        assertEquals(ErrorCode.CONNECTOR_CONFIGURATION_INVALID, failure.code)
        assertEquals("correlation.sourceAttributeId", failure.message)
    }

    @Test
    fun `ein Ziel ohne Referenz braucht keinen Provider`() {
        val bound = Basiskomposition.keycloak(TenantId("t-1"), endpoint).bind(provider)
        val withoutReference = ZielKonfiguration(requiresSecrets = false) { bound }

        assertEquals(listOf(bound), Basiskomposition.binden(listOf(withoutReference), null))
    }

    @Test
    fun `die Komposition reicht ihren Provider an die Zielkonfiguration`() {
        var received: SecretProvider? = null
        val target = ZielKonfiguration(requiresSecrets = true) {
            received = it
            Basiskomposition.keycloak(TenantId("t-1"), endpoint).bind(it)
        }

        Basiskomposition.binden(listOf(target), provider)

        assertSame(provider, received)
    }

    @Test
    fun `die Startkonfiguration verlangt keine Referenz im Dateiprovider`() {
        val files = DateiSecretProvider(emptyMap())
        val bindings = Basiskomposition.binden(listOf(Basiskomposition.keycloak(TenantId("t-1"), endpoint)), files)

        assertEquals(listOf(TenantId("t-1")), bindings.map { it.tenantId })
        assertEquals(emptyList<SecretRef>(), bindings.single().access.secretRefs)
    }

    @Test
    fun `der Rueckruf des Ziels keycloak ist ohne Angabe REQUIRE und folgt der Angabe`() {
        val tenant = TenantId("t-1")
        val standard = Basiskomposition.keycloak(tenant, endpoint).bind(provider).target as KeycloakTarget
        val lockerung = Basiskomposition.keycloak(tenant, endpoint, revocation = RevocationCheck.OFF).bind(provider)
            .target as KeycloakTarget

        assertEquals(RevocationCheck.REQUIRE, standard.revocation)
        assertEquals(RevocationCheck.OFF, lockerung.revocation)
    }

    @Test
    fun `eine abgeleitete Zielkonfiguration braucht denselben Provider`() {
        val derived = Basiskomposition.keycloak(TenantId("t-1"), endpoint).mit { it.copy(targetId = "anders") }

        val failure = assertThrows<BlfException> { Basiskomposition.binden(listOf(derived), null) }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
        assertEquals("anders", derived.bind(provider).targetId)
    }

    @Test
    fun `die Referenz des Ziels keycloak steht im Betreiberstand`() {
        val own = SecretRef("test", "anderes-ziel")
        val tenant = TenantId("t-1")
        val configuration = Basiskomposition.keycloak(tenant, endpoint)
        val binding = Basiskomposition.keycloakOperatorBinding(tenant, endpoint, secret = own)

        assertEquals(emptyList<SecretRef>(), configuration.bind(provider).access.secretRefs)
        assertEquals(listOf(own), binding.secretRefs)
    }

    @Test
    fun `doppelte Ziel-IDs werden vor der Betreiberübergabe abgewiesen`() {
        val first = Basiskomposition.keycloak(TenantId("first"), endpoint)
        val second = Basiskomposition.keycloak(TenantId("second"), endpoint)
        assertEquals(ErrorCode.CONNECTOR_CONFIGURATION_INVALID, assertThrows<BlfException> {
            Basiskomposition(untouched, secrets = provider, targets = listOf(first, second)).close()
        }.code)
    }

    @Test
    fun `Broker-Prozessbetrieb verlangt einen Intake vor dem Start`() {
        val missing = assertThrows<InitializationFailed> {
            Basiskomposition(connections = untouched, processEventsFromBroker = true)
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missing.code)
        assertEquals("MessageIntakePort", missing.port)
    }

    @Test
    fun `ungueltige Installationswerte erreichen die Datenhaltung nicht`() {
        for (invalid in listOf("35", "129", "keine-zahl")) {
            val failure = assertThrows<InitializationFailed> {
                Basiskomposition(connections = untouched, correlationIdTokenMaxLength = invalid).close()
            }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code, invalid)
            assertEquals("CORRELATION_ID_TOKEN_MAX_LENGTH", failure.parameter, invalid)
        }
    }

    @Test
    fun `Provisionierungstyp verlangt den Wächter vor der ersten Datenbankverbindung`() {
        val accountRegistry = Basiskomposition.registry(listOf(ProvisioningTypeModule()))
        val error = assertThrows<InitializationFailed> { Basiskomposition(untouched, registry = accountRegistry) }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, error.code)
        assertEquals("DerivedEffectGuard", error.port)
    }

    /**
     * @spec SPEC-346 Nr. 2 b) Pflichtbindung des Suchschlüssels
     * @spec SPEC-428 Nr. 3 a) fehlender Vertrag vor der Hauptverbindung
     */
    @Test
    fun `Registriertes Identity-Profil meldet die fehlende Suchschlüsselbindung`() {
        val registry = Basiskomposition.registry()

        val failure = assertThrows<InitializationFailed> {
            Basiskomposition(untouched, registry = registry)
        }

        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
        assertEquals("LookupKeyProvider", failure.port)
    }

    /**
     * @spec SPEC-411 Nr. 1 Pflichtbindung des Löschprotokolls
     * @spec SPEC-428 Nr. 3 a) fehlender Vertrag vor der Hauptverbindung
     */
    @Test
    fun `Mit gebundenem Suchschlüssel wird die fehlende Löschablage gemeldet`() {
        val registry = Basiskomposition.registry()

        val failure = assertThrows<InitializationFailed> {
            Basiskomposition(untouched, registry = registry, identityLookupKeys = UnusedLookupKeys)
        }

        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
        assertEquals("DeletionLogArchive", failure.port)
    }

    /** @spec SPEC-388 Nr. 1 Modellpolicy benötigt die wirksame Rollensicht. */
    @Test
    fun `Modellpolicy in Bestandsprofil und Identity-Profil ohne Rolle meldet EffectiveRoleSource`() {
        for (registry in listOf(null, Basiskomposition.registry())) {
            val failure = assertThrows<InitializationFailed> {
                Basiskomposition(untouched, registry = registry, tenantPolicyEnabled = true)
            }

            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
            assertEquals("EffectiveRoleSource", failure.port)
        }
    }

    /** @spec SPEC-418 Die Untergrenze der Ereignisaufbewahrung ist ein Tag. */
    @Test
    fun `Gebundener Broker weist null Tage ab und passiert mit einem Tag die Vorprüfung`() {
        val messaging = CalculationMessaging(UnusedPublisher, UnusedObservability, retentionDays = 1)
        val failure = assertThrows<InitializationFailed> {
            Basiskomposition(untouched, processEventsFromBroker = true, calculationMessaging = messaging.copy(retentionDays = 0))
        }
        assertEquals(ErrorCode.EVENT_CONFIGURATION_INVALID, failure.code)
        assertEquals("EVENT_CAUSES_RETENTION", failure.parameter)

        assertReachesDataSource { connections ->
            Basiskomposition(connections, registry = ModulstartDatenbank.registry,
                identityLookupKeys = ModulstartDatenbank.lookupKeys,
                identityDeletionArchive = ModulstartDatenbank.archive(),
                identityMarkArchive = ModulstartDatenbank.archive(),
                processEventsFromBroker = true, calculationMessaging = messaging)
        }
    }

    /** @spec SPEC-419 Die Untergrenze des Bereinigungsintervalls ist eine Sekunde. */
    @Test
    fun `Bereinigungsintervall prüft die Grenze auf eine Sekunde vor der Hauptverbindung`() {
        val minimum = Duration.ofSeconds(1)
        val failure = assertThrows<BlfException> {
            Basiskomposition(untouched, eventCausesCleanupInterval = minimum.minusNanos(1))
        }
        assertEquals(ErrorCode.EVENT_CONFIGURATION_INVALID, failure.code)

        assertReachesDataSource { connections ->
            Basiskomposition(connections, registry = ModulstartDatenbank.registry,
                identityLookupKeys = ModulstartDatenbank.lookupKeys,
                identityDeletionArchive = ModulstartDatenbank.archive(),
                identityMarkArchive = ModulstartDatenbank.archive(),
                eventCausesCleanupInterval = minimum)
        }
    }

    /** @spec SPEC-420 Eine Gruppe mit einer Zeile ist zulässig. */
    @Test
    fun `Lokale Basis erreicht mit der kleinsten Aktivierungsgruppe die Hauptverbindung`() {
        assertReachesDataSource { connections ->
            Basiskomposition(connections, registry = ModulstartDatenbank.registry,
                identityLookupKeys = ModulstartDatenbank.lookupKeys,
                identityDeletionArchive = ModulstartDatenbank.archive(),
                identityMarkArchive = ModulstartDatenbank.archive(),
                eventCausesCleanupBatchSize = 1)
        }
    }

    /** @spec SPEC-341 Nr. 1 h) Auch die Bestandskomposition registriert den teilnehmerpflichtigen Identity-Typ. */
    @Test
    fun `Der Bestandsaufbau verlangt Suchschlüssel und Ablage vor der ersten Verbindung`() {
        val missingKeys = assertThrows<InitializationFailed> { Basiskomposition(untouched) }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missingKeys.code)
        assertEquals("LookupKeyProvider", missingKeys.port)
        val missingArchive = assertThrows<InitializationFailed> {
            Basiskomposition(untouched, identityLookupKeys = UnusedLookupKeys)
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missingArchive.code)
        assertEquals("DeletionLogArchive", missingArchive.port)
    }

    /** @spec SPEC-346 Nr. 2 b) Der gebundene Identity-Bestand verlangt den Suchschlüssel auch mit vollständiger Ablage. */
    @Test
    fun `Nur fehlender Suchschlüssel hält das ansonsten vollständig gebundene Profil an`() {
        val registry = Basiskomposition.registry(listOf(AccessTypeModule()))

        val failure = assertThrows<InitializationFailed> {
            requireBaseStartupPorts(
                registry, tenantPolicyEnabled = true, lookupKeysBound = false,
                deletionArchiveBound = true, markArchiveBound = true,
            )
        }

        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
        assertEquals("LookupKeyProvider", failure.port)
    }

    /** @spec SPEC-388 Nr. 1 Das vollständige Identity- und Rollenprofil passiert die Prüfung der Pflichtbindungen. */
    @Test
    fun `Registrierte Rollen und vollständige Identity-Bindungen passieren die Präsenzprüfung`() {
        val registry = Basiskomposition.registry(listOf(AccessTypeModule()))

        val identityRegistered = requireBaseStartupPorts(
            registry, tenantPolicyEnabled = true, lookupKeysBound = true,
            deletionArchiveBound = true, markArchiveBound = true,
        )

        assertTrue(identityRegistered)
    }

    /** @spec SPEC-341 Nr. 1 i) Ohne Provisionierung verwerfen die verbliebenen Module fehlende Pflichtbindungen. */
    @Test
    fun `Die kleinere Basis bindet keine Ziele und verlangt den Teilnehmer für account`() {
        val unused = ZielKonfiguration(requiresSecrets = false) { error("Keine Zielbindung ohne Provisionierung") }
        val invalid = assertThrows<InitializationFailed> {
            Basiskomposition(untouched, provisioningEnabled = false, targets = listOf(unused))
        }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, invalid.code)
        assertEquals("targets", invalid.parameter)
        val missing = assertThrows<InitializationFailed> {
            Basiskomposition(untouched, registry = Basiskomposition.registry(listOf(ProvisioningTypeModule())),
                provisioningEnabled = false, identityLookupKeys = ModulstartDatenbank.lookupKeys,
                identityDeletionArchive = ModulstartDatenbank.archive(),
                identityMarkArchive = ModulstartDatenbank.archive())
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missing.code)
        assertEquals("DesiredStateParticipant", missing.port)
    }

    /** @spec SPEC-428 Nr. 8 a) Zusätzliche Typprovider brauchen den Eigentümer ihres Artefakts. */
    @Test
    fun `Der öffentliche Registryaufbau weist den ungenannten Eigentümer vor dem Eintrag ab`() {
        val registry = Basiskomposition.registry(listOf(SchemaAbleitungTestTypes))
        val database = ModulstartDatenbank()
        val failure = assertThrows<InitializationFailed> {
            Basiskomposition({ database.open() }, registry = registry,
                identityLookupKeys = ModulstartDatenbank.lookupKeys,
                identityDeletionArchive = ModulstartDatenbank.archive(),
                identityMarkArchive = ModulstartDatenbank.archive())
        }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
        assertEquals(SchemaAbleitungTestTypes::class.java.name, failure.parameter)
        assertTrue(database.artifacts.isEmpty())
    }

    /** @spec SPEC-411 Nr. 10 a) Das mitgebundene Identity-Modul verlangt seine Ablage auch im kleineren Profil. */
    @Test
    fun `Die kleinere Registry mit Identity-Ressource verlangt beide Archive`() {
        for (binding in listOf("DeletionLogArchive", "DurableMarkArchive")) {
            val deletion = if (binding == "DurableMarkArchive") ModulstartDatenbank.archive() else null
            val failure = assertThrows<InitializationFailed> {
                Basiskomposition(untouched, registry = ModulstartDatenbank.registry,
                    identityLookupKeys = ModulstartDatenbank.lookupKeys, identityDeletionArchive = deletion)
            }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
            assertEquals(binding, failure.port)
        }
    }

    private fun assertReachesDataSource(build: (() -> Connection) -> Basiskomposition) {
        val stop = FirstConnectionRequested()

        val observed = assertThrows<FirstConnectionRequested> {
            build { throw stop }.close()
        }

        assertSame(stop, observed)
    }

    private class FirstConnectionRequested : RuntimeException()

    private object UnusedLookupKeys : LookupKeyProvider {
        override fun activeKeyId(tenantId: TenantId, purpose: LookupPurpose): String =
            throw AssertionError("Die Vorprüfung liest keinen Suchschlüssel")

        override fun readableKeyIds(tenantId: TenantId, purpose: LookupPurpose): List<String> =
            throw AssertionError("Die Vorprüfung liest keinen Suchschlüssel")

        override fun mac(tenantId: TenantId, keyId: String, input: ByteArray): ByteArray =
            throw AssertionError("Die Vorprüfung liest keinen Suchschlüssel")
    }

    private object UnusedPublisher : MessagePublisher {
        override fun verify(request: BrokerVerification) = throw AssertionError("Kein Brokeraufruf in der Vorprüfung")

        override fun publish(message: OutboundMessage) = throw AssertionError("Kein Brokeraufruf in der Vorprüfung")
    }

    private object UnusedObservability : ObservabilityPort {
        override fun startSpan(span: SpanStart) = throw AssertionError("Keine Telemetrie in der Vorprüfung")
        override fun count(name: String, delta: Long, attributes: Map<String, String>) = Unit
        override fun record(name: String, value: Double, attributes: Map<String, String>) = Unit
        override fun gauge(name: String, read: () -> List<Sample>) = throw AssertionError("Keine Telemetrie in der Vorprüfung")
        override fun log(entry: LogEntry) = Unit
        override fun currentTraceContext() = null
    }
}
