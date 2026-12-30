package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ArchivePolicy
import io.github.pt9912.openiam.blf.api.ArchiveReport
import io.github.pt9912.openiam.blf.api.AuditDecisionJustification
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BrokerVerification
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.LookupPurpose
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.OutboundMessage
import io.github.pt9912.openiam.blf.api.Registration
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.Sample
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.SpanStart
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.archive.postgresql.deliveryProbeArchive
import io.github.pt9912.openiam.blf.archive.postgresql.startProbeArchive
import io.github.pt9912.openiam.blf.archive.postgresql.startProbeMarkArchive
import io.github.pt9912.openiam.blf.archive.postgresql.unreadableProbeArchive
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.MacText
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.testing.fixtureOperationCauses
import io.github.pt9912.openiam.blf.testing.insertFixture
import io.github.pt9912.openiam.blf.testing.memory.MemoryAuditKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryLookupKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.ApplySession
import io.github.pt9912.openiam.iam.api.CreationProof
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.FoundBy
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.MatchKeyResult
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.ObservedObject
import io.github.pt9912.openiam.iam.api.ProvisioningCommand
import io.github.pt9912.openiam.iam.api.ProvisioningResult
import io.github.pt9912.openiam.iam.api.ProvisioningTarget
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import io.github.pt9912.openiam.iam.api.TargetRef
import io.github.pt9912.openiam.iam.api.TargetState
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import io.github.pt9912.openiam.iam.api.WriteDecision
import io.github.pt9912.openiam.iam.connector.keycloak.KeycloakTarget
import io.github.pt9912.openiam.iam.connector.keycloak.RevocationCheck
import io.github.pt9912.openiam.iam.provisioning.TargetObjectJson
import io.github.pt9912.openiam.iam.types.access.AccessTypeModule
import io.github.pt9912.openiam.iam.types.provisioning.ProvisioningTypeModule
import java.security.MessageDigest
import java.sql.Connection
import java.time.Duration
import java.time.Instant
import java.util.Collections
import java.util.HexFormat
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Konfiguration der Basiskomposition ohne Datenbank. */
class BasiskompositionTest {
    /**
     * @spec SPEC-043 g) Startvorgaben und eingestellte Grenzen an beiden Kompositionen
     * @spec SPEC-127 Die Komposition nennt die gebundenen Werte.
     */
    @Test
    fun `beide Kompositionen tragen die gewaehlten Grenzen`() {
        val configured = EngineLimits(
            maxSteps = 23, maxDepth = 1, maxDuration = 19, maxInputBytes = 41, maxValueBytes = 53,
        )
        fun settings(limits: EngineLimits) = listOf(
            limits.maxSteps.toLong(), limits.maxDepth.toLong(), limits.maxDuration, limits.maxInputBytes,
            limits.maxValueBytes,
        )
        val defaults = listOf(100_000L, 32L, 1_000L, 1_048_576L, 1_048_576L)
        val db = ModulstartDatenbank()
        fun app(limits: EngineLimits = EngineLimits()) = Basiskomposition(
            { db.open() }, registry = ModulstartDatenbank.registry,
            identityLookupKeys = ModulstartDatenbank.lookupKeys, identityDeletionArchive = ModulstartDatenbank.archive(),
            identityMarkArchive = ModulstartDatenbank.archive(), engineLimits = limits,
            secrets = provider, targets = emptyList(), persistence = PersistenceSettings(connections = 1),
        )
        app().use { assertEquals(defaults, settings(it.engineLimits)) }
        app(configured).use { assertEquals(settings(configured), settings(it.engineLimits)) }
        BlfModelComposition({ db.open() }, "limits").use { app ->
            assertEquals(defaults, settings(app.engineLimits))
        }
        BlfModelComposition({ db.open() }, "limits", engineLimits = configured).use { app ->
            assertEquals(settings(configured), settings(app.engineLimits))
        }
    }

    private val endpoint = Endpoint("https", "ziel.invalid", 443)
    private val provider = SecretProvider { _ -> error("nicht aufgerufen") }
    private val untouched: () -> Connection = { error("Datenhaltung berührt") }

    /**
     * Katalog, Regelstände und Broker lesen Pakete mit [Basiskomposition.PROZESS_DEKLARATIONEN], der Prozesskern
     * liest sie beim Schritt mit seinen eigenen Deklarationen. Beide führen dieselben Befehlsarten mit
     * denselben Feldern und demselben `candidate` sowie dieselben Ereignistypen.
     *
     * @spec SPEC-401 Nr. 1 abschließende Menge der Befehle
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
            val allowed = setOf(
                "CREATE_OBJECT", "UPDATE_OBJECT", "CREATE_RELATION", "DELETE_RELATION", "REPLACE_RELATION",
                "ASSIGN_ROLE", "END_ASSIGNMENT", "REQUEST_ASSIGNMENT",
            )
            assertTrue(kernel.commands.all { it.commandType in allowed })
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

    /**
     * Eine Restore-Angabe ohne gebundenen Signierer endet vor der ersten Verbindung, also vor Modulen und Ereignissen.
     *
     * @spec SPEC-428 Nr. 6
     */
    @Test
    fun `eine Restore-Angabe verlangt den AuditKeyProvider vor der Datenhaltung`() {
        val missing = assertThrows<InitializationFailed> {
            Basiskomposition(untouched, restore = RestoreNotice("restore-1", Instant.EPOCH, emptyMap()))
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED to "AuditKeyProvider", missing.code to missing.port)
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

    /** @spec SPEC-382 Nr. 1 Das Identity-Profil bindet die Zuteilung hinter dem Port. */
    @Test
    fun `Identity ohne Rolle verwendet die feste Zuteilung`() {
        val installation = Bestandsinstallation()
        assertEquals(1, installation.create(1).size)
    }

    /** @spec SPEC-418 Die Untergrenze der Ereignisaufbewahrung ist ein Tag. */
    @Test
    fun `Gebundener Broker weist null Tage ab und passiert mit einem Tag die Vorprüfung`() {
        val messaging = CalculationMessaging(UnusedPublisher, UnusedObservability, retentionDays = 1)
        val failure = assertThrows<InitializationFailed> {
            Basiskomposition(untouched, calculationMessaging = messaging.copy(retentionDays = 0))
        }
        assertEquals(ErrorCode.EVENT_CONFIGURATION_INVALID, failure.code)
        assertEquals("EVENT_CAUSES_RETENTION", failure.parameter)

        assertReachesDataSource { connections ->
            Basiskomposition(connections, registry = ModulstartDatenbank.registry,
                identityLookupKeys = ModulstartDatenbank.lookupKeys,
                identityDeletionArchive = ModulstartDatenbank.archive(),
                identityMarkArchive = ModulstartDatenbank.archive(),
                calculationMessaging = messaging)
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
                registry, lookupKeysBound = false,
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
            registry, lookupKeysBound = true,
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
        val withRoles = Basiskomposition.registry(listOf(AccessTypeModule()))
        for (binding in listOf("DeletionLogArchive", "DurableMarkArchive")) {
            val deletion = if (binding == "DurableMarkArchive") ModulstartDatenbank.archive() else null
            val failure = assertThrows<InitializationFailed> {
                Basiskomposition(untouched, registry = withRoles,
                    identityLookupKeys = ModulstartDatenbank.lookupKeys, identityDeletionArchive = deletion)
            }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
            assertEquals(binding, failure.port)
        }
    }

    /**
     * @spec SPEC-428 Nr. 3 f) · die Wirkung steht vor der Freigabe, der erste reguläre Aufruf sieht den angewandten Bestand
     * @spec SPEC-125 g) (7) und (9) · eine Korrelation, `system` `bootstrap`, eine Zählung und keine zweite Wirkung
     * @spec LH-QA-08 a) erneut angewendete Löschung nach dem Stand der Sicherung
     * @spec SPEC-428 Nr. 6 · ohne Restore-Angabe weder `AUDIT_RESTORE` noch Prüfung der Ketten
     */
    @Test
    fun `Ein archivierter Löscheintrag wirkt vor der Freigabe genau einmal`() {
        val installation = Bestandsinstallation()
        val (removed, kept) = installation.create(2)
        val before = installation.database.snapshot()
        val counted = Zaehlung()

        installation.start(listOf(DeletionEntry(installation.tenant, removed, installation.now)), counted).use { app ->
            assertEquals(ErrorCode.OBJECT_NOT_FOUND, assertThrows<BlfException> {
                app.queries.get(installation.caller(), "identity", removed)
            }.code)
            assertEquals(kept, app.queries.get(installation.caller(), "identity", kept).id)
            assertNull(app.auditVerification)
        }

        val once = installation.durable()
        assertFalse("AUDIT_RESTORE" in once.getValue("blf_audit").map { it["action"] })
        for (table in listOf("obj_identity", "obj_identity_history")) {
            assertEquals(setOf(kept), once.getValue(table).map { it["id"] }.toSet(), table)
        }
        assertEquals(listOf(removed), once.getValue("blf_deletion_log").map { it["object_id"] })
        val audit = once.getValue("blf_audit") - before.getValue("blf_audit").toSet()
        assertEquals(listOf("OBJECT_DELETE", "CAUSES_UNKNOWN"), audit.map { it["action"] })
        assertEquals(setOf("system" to "bootstrap"), audit.map { it["actor_issuer"] to it["actor_principal_id"] }.toSet())
        assertEquals(1, audit.map { it["correlation_id"] }.toSet().size)
        val events = once.getValue("blf_outbox") - before.getValue("blf_outbox").toSet()
        assertEquals(listOf("ObjectChanged.v2"), events.map { it["type"] })
        assertEquals(listOf("blf.causes.unknown"), counted.names)

        installation.start(listOf(DeletionEntry(installation.tenant, removed, installation.now)), counted).close()

        assertEquals(once, installation.durable())
        assertEquals(listOf("blf.causes.unknown"), counted.names)
    }

    /**
     * Der Start mit Restore-Angabe setzt Bindungen und Belegungen aus der Sicherung zurück; bis zur erneuten Übergabe
     * gilt keine. Danach übergebene bleiben bei einem weiteren Start mit derselben Angabe.
     *
     * @spec SPEC-428 Nr. 3 d) und Nr. 6
     * @spec SPEC-366 Nr. 8
     */
    @Test
    fun `Der Start mit Restore-Angabe setzt übergebene Bindungen einmal zurück`() {
        val installation = Bestandsinstallation()
        val restore = RestoreNotice("restore-1", installation.now, emptyMap())
        fun claims() = installation.database.rows("blf_installation_binding_claim").size
        installation.start().use(installation::bind)
        val bound = claims()
        assertTrue(bound > 0)

        installation.start(restore = restore).use { app ->
            assertEquals(emptyList<OperatorBinding>(), app.operatorBindings.adopted(installation.tenant))
            assertEquals(0, claims())
            installation.bind(app)
        }
        installation.start(restore = restore).use { app ->
            assertEquals(listOf(installation.binding), app.operatorBindings.adopted(installation.tenant))
            assertEquals(bound, claims())
        }
    }

    /**
     * Der Aufbau ohne Typregister hat kein Löschprotokoll und startet mit vorhandenem Mandanten; führt sein Schema doch
     * eines, endet der Start, statt ausstehende Löschungen als null zu melden.
     *
     * @spec SPEC-411 Nr. 2 · ein Löschprotokoll ohne lesbaren Rückstand gibt den Start nicht frei
     */
    @Test
    fun `Ohne Typregister startet die Komposition mit Mandant allein ohne Löschprotokoll`() {
        val plain = Bestandsinstallation(typed = false)
        plain.start().close()
        assertFalse("blf_deletion_log" in plain.database.snapshot())
        assertEquals(listOf(plain.tenant.value), plain.database.rows("blf_tenant").map { it["tenant_id"] })

        val logged = Bestandsinstallation(typed = false, deletionLog = true)
        val failure = assertThrows<UnsupportedOperationException> { logged.start() }
        assertTrue(failure.message.orEmpty().startsWith("countPendingDeletions:"), failure.message)
    }

    /**
     * Der Bestandsspeicher führt kein Löschprotokoll: Eine archivierte Löschung zu einem vorhandenen Objekt beendet den
     * Start; vom Bestand ändert sich allein das zuvor geschriebene Modulverzeichnis.
     *
     * @spec SPEC-125 g) (9), SPEC-428 Nr. 4 · ein Fehler der Anwendung verhindert die Freigabe, der Bestand bleibt
     */
    @Test
    fun `Ohne Typregister beendet eine archivierte Löschung zu einem vorhandenen Objekt den Start`() {
        val plain = Bestandsinstallation(typed = false)
        val stored = plain.seedIdentity()
        val before = plain.database.snapshot()

        val failure = assertThrows<InitializationFailed> {
            plain.start(listOf(DeletionEntry(plain.tenant, stored, plain.now)))
        }

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertTrue(failure.cause?.message.orEmpty().startsWith("recordDeletion:"), failure.stackTraceToString())
        val directory = setOf("blf_installation_module", "blf_installation_module_lock")
        assertEquals(before - directory, plain.database.snapshot() - directory)
        assertTrue(plain.database.rows("blf_installation_module").isNotEmpty())
    }

    /** @spec SPEC-301 Nr. 7 · SPEC-428 Nr. 3 f) ohne Mandantenwiederanwendung keine Freigabe */
    @Test
    fun `Ein archivierter Mandanteneintrag verhindert ohne Wiederanwendungsweg die Freigabe`() {
        val installation = Bestandsinstallation()
        installation.create(1)
        val before = installation.database.snapshot()

        val failure = assertThrows<InitializationFailed> {
            installation.start(listOf(DeletionEntry(installation.tenant, null, installation.now))).close()
        }

        assertEquals(ErrorCode.PORT_NOT_CONFIGURED to "ArchiveRestore", failure.code to failure.port)
        assertEquals(before, installation.database.snapshot())
    }

    /** @spec SPEC-411 Nr. 2 · SPEC-428 Nr. 1 gespeicherter Rückstand am Initialisierungseinstieg */
    @Test
    fun `Der Start nennt den vollständigen gespeicherten Rückstand vor dem Versand`() {
        val installation = Bestandsinstallation()
        val former = TenantId("beendet")
        val work = PostgresUnitOfWork(installation.database::open)
        val store = PostgresRegisteredObjectStore(Basiskomposition.registry(emptyList()).snapshots)
        work.execute(TransactionScope.Installation) { tx ->
            PostgresTenantRegistry().insert(tx, Tenant(former, TenantState.DELETED, 1, installation.now))
        }
        for ((tenant, id) in listOf(installation.tenant to UUID(8, 1), installation.tenant to UUID(8, 2), former to null)) {
            work.execute(TransactionScope.Tenant(tenant)) { tx ->
                store.recordDeletion(tx, tenant, DeletionEntry(tenant, id, installation.now))
            }
        }

        installation.start().use { assertEquals(3L, it.pendingArchiveEntries) }
    }

    /** @spec SPEC-125 g) (9), SPEC-428 Nr. 4 · ein Fehler der Anwendung verhindert die Freigabe und lässt den Bestand stehen. */
    @Test
    fun `Ein Fehler der Wiederanwendung verhindert den Start und der nächste Start wendet den Eintrag an`() {
        val installation = Bestandsinstallation()
        val removed = installation.create(1).single()
        val before = installation.database.snapshot()
        val entries = listOf(DeletionEntry(installation.tenant, removed, installation.now))
        val broken = object : MutationParticipant {
            override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = Unit

            override fun applied(
                tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet, correlationId: String,
            ): Unit = error("Folge des Teilnehmers")
        }

        val failure = assertThrows<InitializationFailed> { installation.start(entries, participants = listOf(broken)) }

        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(before, installation.database.snapshot())
        installation.start(entries).close()
        assertEquals(emptyList<Zeile>(), installation.database.rows("obj_identity"))
    }

    /**
     * Ein archivierter Vermerk mit Suchwert des Abgleichswerts steht vor der Freigabe im Fachbestand; der Worker der
     * Komposition legt das ausgenommene Konto nicht an, das andere regulär. Grenze: Diese Installation registriert den
     * Typ `account` nicht; das Ende des Auftrags für das andere Konto prüft der Fall nicht.
     *
     * @spec SPEC-428 Nr. 3 f) · SPEC-362 Nr. 5 und 6
     * @spec SPEC-364 Nr. 5 a) (2) · SPEC-365 Nr. 2 a)
     */
    @Test
    fun `Eine wiederangewandte Ausnehmung schützt ihr Konto im Worker der Komposition`() {
        val installation = Bestandsinstallation()
        val target = Zielprobe()
        installation.start(target = target).use { app -> installation.create(app, "ada", "bob") }
        assertEquals(listOf("PENDING", "PENDING"), installation.database.rows("iam_provisioning_order").map { it["state"] })
        val set = installation.exemption("ada", target.comparisonId)

        installation.start(target = target, marks = listOf(set)).use { app ->
            assertEquals("ACTIVE", installation.database.rows("iam_account_exemption").single()["state"])
            installation.provision(app)
        }

        val ended = installation.database.rows("iam_provisioning_order").filter { it["state"] == "QUARANTINED" }
        assertEquals(listOf("SCOPE_VIOLATION"), ended.map { it["last_reason_code"] })
        assertEquals(listOf(TypedValue.Text("bob")), target.created)
        val exemptions = installation.database.rows("iam_account_exemption")
        installation.start(target = target, marks = listOf(set)).close()
        assertEquals(exemptions, installation.database.rows("iam_account_exemption"))
    }

    /** @spec SPEC-364 Nr. 7 · SPEC-428 Nr. 4 widersprechende Vergleichskennungen verhindern die Freigabe */
    @Test
    fun `Ein Vermerk mit widersprechender Vergleichskennung verhindert den Start`() {
        val installation = Bestandsinstallation()
        val set = installation.exemption("ada", "c".repeat(64))
        installation.start(marks = listOf(set)).close()
        val before = installation.database.snapshot()

        val failure = assertThrows<InitializationFailed> {
            installation.start(marks = listOf(installation.exemption("ada", "d".repeat(64)))).close()
        }

        assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, failure.code)
        assertEquals("ACCOUNT_EXEMPTION" to installation.tenant, failure.parameter to failure.tenantId)
        assertEquals(before, installation.database.snapshot())
    }

    /**
     * Ohne das Provisionierungsmodul bleibt der Vermerk in der Ablage und der Start meldet dessen Kategorie; der nächste
     * Start mit dem Modul wendet ihn an.
     *
     * @spec SPEC-362 Nr. 6 d) · SPEC-428 Nr. 8 Start ohne und danach mit dem Modul der Kategorie
     */
    @Test
    fun `Ein Start ohne Provisionierung lässt den Vermerk für den nächsten Start mit ihr`() {
        val installation = Bestandsinstallation()
        val set = installation.exemption("ada", "c".repeat(64))
        val entries = mutableListOf<LogEntry>()
        val observer = object : ObservabilityPort by UnusedObservability {
            override fun gauge(name: String, read: () -> List<Sample>) = Registration { }
            override fun log(entry: LogEntry) { entries += entry }
        }

        installation.start(marks = listOf(set), observability = observer, provisioning = false).close()

        assertTrue(installation.database.rows("iam_account_exemption").isEmpty())
        val entry = entries.single()
        assertEquals(LogLevel.INFO to mapOf("category" to "ACCOUNT_EXEMPTION"), entry.level to entry.fields)
        assertFalse(listOf(set.markId, installation.tenant.value).any { it in entry.message })

        installation.start(marks = listOf(set), observability = observer).close()

        assertEquals(listOf("ACTIVE"), installation.database.rows("iam_account_exemption").map { it["state"] })
        assertEquals(1, entries.size)
    }

    /**
     * Die Berechtigungen der registrierten Rolle sind eine Liste; die Änderung einer Identität mit dieser Rolle
     * leitet daraus die Zuordnungen des Auftrags ab.
     *
     * @spec SPEC-308 Nr. 1 a) · SPEC-451 Nr. 6 Sollzustand aus der Liste der registrierten Rolle
     */
    @Test
    fun `Eine Identität mit bestehender Rolle wird geändert und der Auftrag trägt deren Zuordnung`() {
        val installation = Bestandsinstallation(listOf(AccessTypeModule()))
        installation.start(target = Zielprobe()).use { app ->
            installation.activateExample(app)
            val ada = installation.create(app, "ada").single()
            installation.assignRole(app, ada)

            app.commands.update(installation.caller(),
                ObjectUpdate("aenderung", "identity", ada, 1, mapOf("x_given_name" to TypedValue.Text("Ada"))))
        }

        assertEquals(listOf("DISCARDED" to false, "PENDING" to true), installation.viewerOrders())
    }

    /** @spec SPEC-125 g) (6) · SPEC-308 Nr. 1 a) die Folge an einer verbleibenden Identität mit Rolle hält den Start nicht an */
    @Test
    fun `Die Wiederanwendung leitet den Sollzustand einer verbleibenden Identität mit Rolle ab`() {
        val installation = Bestandsinstallation(listOf(AccessTypeModule()))
        val target = Zielprobe()
        val removed = installation.start(target = target).use { app ->
            installation.activateExample(app)
            val (ada, bob) = installation.create(app, "ada", "bob")
            installation.assignRole(app, ada)
            installation.relate(app, "identity_responsible", ada, bob)
            bob
        }

        installation.start(listOf(DeletionEntry(installation.tenant, removed, installation.now)), target = target).close()

        assertEquals(listOf(TypedValue.Text("ada") to true),
            installation.database.rows("iam_provisioning_order").filter { it["state"] == "PENDING" }
                .map { TargetObjectJson.read(it["desired"].toString()) }
                .map { it.matchValue to (VIEWER in it.assignments.orEmpty()) })
    }

    /** Ein Ziel im Speicher mit genauer Vergleichsform; es führt die Abgleichswerte der angelegten Konten. */
    private class Zielprobe : ProvisioningTarget {
        override val targetType = "keycloak"
        val comparisonId = "a".repeat(64)
        val created = mutableListOf<TypedValue>()
        private val markers = mutableListOf<String>()

        override fun matchKey(target: TargetRef, objectMapping: ObjectMapping, matchValue: TypedValue?): MatchKeyResult =
            MatchKeyResult.Known(comparisonId, matchValue)

        override fun readState(target: TargetRef, obj: TargetObject): TargetState {
            val index = created.indexOf(obj.matchValue)
            if (index < 0) return TargetState(emptyList())
            return TargetState(listOf(ObservedObject("konto-$index", created[index], FoundBy.EXTERNAL_ID,
                TargetObjectState.ACTIVE, emptyList(), emptyList(), marker = markers[index])))
        }

        override fun apply(command: ProvisioningCommand, session: ApplySession): ProvisioningResult {
            val marker = "nachweis-${created.size}"
            session.recordCreation(CreationProof(marker))
            if (session.beforeWrite() == WriteDecision.STOP) return ProvisioningResult(ProvisioningResult.Outcome.STOPPED)
            created += checkNotNull(command.obj.matchValue)
            markers += marker
            val id = "konto-${created.size - 1}"
            session.recordDelivered(id)
            return ProvisioningResult(ProvisioningResult.Outcome.ACCEPTED, id)
        }
    }

    /** @spec SPEC-309 Nr. 1 c) · die Komposition liest Zuordnungen, sobald ein Typ `role_assignment` deklariert. */
    @Test
    fun `Allein eine registrierte Zuordnung bindet das Lesen der Rollen`() {
        assertTrue(readsRoleAssignments(null))
        assertTrue(readsRoleAssignments(Basiskomposition.registry(listOf(AccessTypeModule()))))
        assertFalse(readsRoleAssignments(Basiskomposition.registry()))
    }

    private class Zaehlung : ObservabilityPort by UnusedObservability {
        val names = Collections.synchronizedList(mutableListOf<String>())
        override fun count(name: String, delta: Long, attributes: Map<String, String>) {
            if (name == "blf.causes.unknown") names += name
        }
        override fun gauge(name: String, read: () -> List<Sample>) = Registration { }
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

class ArchivbetriebTest {
    /**
     * @spec SPEC-411 Nr. 10 b) bis d) · wiederholte Meldung, anderer Verweis und Rückstand
     * @spec SPEC-352 Nr. 6 · Ereignisse der Installation
     * @spec SPEC-123 · archiveChange
     * @spec SPEC-422 · keine Altersmetrik bei abgeschalteter Ablage
     * @spec SPEC-341 Nr. 1 i) · keine Pflicht zur Vermerkablage bei Abschaltung
     */
    @Test
    fun `Abschaltung meldet jede Entscheidung und lässt den alten Rückstand beider Mandanten stehen`() {
        val installation = Bestandsinstallation()
        val other = TenantId("anderer")
        val work = PostgresUnitOfWork(installation.database::open)
        val store = PostgresRegisteredObjectStore(Basiskomposition.registry(emptyList()).snapshots)
        val at = installation.now.minusSeconds(301)
        work.execute(TransactionScope.Installation) { tx ->
            PostgresTenantRegistry().insert(tx, Tenant(other, TenantState.ACTIVE, 1, at))
        }
        for (tenant in listOf(installation.tenant, other)) {
            work.execute(TransactionScope.Tenant(tenant)) { tx ->
                store.recordDeletion(tx, tenant, DeletionEntry(tenant, UUID.randomUUID(), at))
            }
        }
        val observer = ArchiveSignals { error("Keine Altersmetrik bei Abschaltung") }
        val events = observer.logs
        val reasons = listOf("A", "A", "B")
        for ((index, reason) in reasons.withIndex()) {
            val config = mapOf("archive.disabled" to "true", "archive.disabledJustification" to reason)
            val policy = ArchivePolicy(true, reason)
            installation.disabled(observer, if (index == 0) null else policy, if (index == 1) emptyMap() else config).use { app ->
                assertEquals(ArchiveReport.Disabled(reason), app.archive)
                assertEquals(2L, app.pendingArchiveEntries)
                assertFalse(Thread.getAllStackTraces().keys.any { it.name == "archive-delivery" && it.isAlive })
                val drafts = app.unitOfWork.execute(TransactionScope.Installation) { tx ->
                    app.auditChain.records(tx, TransactionScope.Installation, null, 10).map { it.event.draft }
                }
                assertEquals(reasons.take(index + 1).map(::AuditDecisionJustification), drafts.map { it.archiveChange })
                for (draft in drafts) {
                    assertEquals("ARCHIVE_DISABLED", draft.action)
                    assertEquals("EXECUTED", draft.outcome)
                    assertEquals(Actor("system", "bootstrap"), draft.actor)
                    assertNull(draft.tenantId)
                    assertEquals("Werk", draft.installationId)
                    assertEquals(ObjectRef("ARCHIVE", null, "Werk", null), draft.objectRef)
                }
                assertEquals(index + 1, events.size)
                assertEquals(LogLevel.WARN, events.last().level)
                val state = installation.database.rows("blf_installation_archive_state").single()
                assertEquals(reason, state["justification"])
                assertEquals(installation.now.atOffset(java.time.ZoneOffset.UTC), state["disabled_at"])
            }
        }
        assertEquals(2, installation.database.rows("blf_deletion_log").count { it["archived"] == false })
    }

    /**
     * @spec SPEC-354 · abweichende Kennung lässt den Zustand stehen
     * @spec SPEC-411 Nr. 10 e) · Warnung und Entfernen genau einmal vor dem Anwenden
     * @spec SPEC-428 Nr. 3 e), f) und Nr. 4 · Lesefehler lässt den Rückstand erhalten
     * @spec SPEC-354 · Kennung vor dem Wiederanschluss und nach dem Lesefehler
     */
    @Test
    fun `Lesefehler nach dem Wiedereinschalten verschiebt allein Anwenden und Transport`() {
        val installation = Bestandsinstallation()
        val tenant = installation.tenant
        val removed = installation.create(1).single()
        val pending = DeletionEntry(tenant, UUID.randomUUID(), installation.now)
        installation.disabled(MemoryObservability(null), ArchivePolicy(true, "CHG"), emptyMap()).use { app ->
            app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
                PostgresRegisteredObjectStore(Basiskomposition.registry(emptyList()).snapshots)
                    .recordDeletion(tx, tenant, pending)
            }
        }
        rejectOtherInstallation(installation)
        assertEquals(1, installation.database.rows("blf_installation_archive_state").size)
        val observer = ArchiveSignals { error("Kein Transport bei gescheitertem Anwenden") }
        val logs = observer.logs
        val failure = assertThrows<InitializationFailed> {
            installation.start(observability = observer, readFailure = true, installationId = "Werk")
        }
        assertEquals(ErrorCode.ARCHIVE_UNAVAILABLE, failure.code)
        assertEquals(LogLevel.WARN, logs.single().level)
        assertTrue(installation.database.rows("blf_installation_archive_state").isEmpty())
        rejectOtherInstallation(installation)
        assertEquals(false, installation.database.rows("blf_deletion_log").single()["archived"])
        assertFalse(Thread.getAllStackTraces().keys.any { it.name == "archive-delivery" && it.isAlive })
        val next = ArchiveSignals { assertTrue(installation.database.rows("obj_identity").isEmpty()) }
        val delivered = java.util.concurrent.CompletableFuture<DeletionEntry>()
        installation.start(listOf(DeletionEntry(tenant, removed, installation.now)), next, installationId = "Werk",
            delivered = { if (it.objectId == pending.objectId) delivered.complete(it) }).use { app ->
            assertEquals(ArchiveReport.Enabled(false), app.archive)
            assertEquals(2L, app.pendingArchiveEntries)
            assertTrue(installation.database.rows("obj_identity").isEmpty())
            assertEquals(pending, delivered.get())
            assertEquals(0, next.logs.count { it.level == LogLevel.WARN })
            assertEquals(1, installation.database.rows("blf_installation_audit_event").size)
        }
    }

    /** @spec SPEC-354 · die Kette bindet die Kennung auch nach erfolgreichem Wiederanschluss */
    @Test
    fun `die Installation bleibt nach dem Wiederanschluss an die Kennung ihrer Kette gebunden`() {
        val installation = Bestandsinstallation()
        installation.disabled(MemoryObservability(null), ArchivePolicy(true, "CHG"), emptyMap()).close()
        installation.start(installationId = "Werk").use { assertEquals(ArchiveReport.Enabled(true), it.archive) }
        assertTrue(installation.database.rows("blf_installation_archive_state").isEmpty())
        rejectOtherInstallation(installation)
        installation.start(installationId = "Werk").use { assertEquals(ArchiveReport.Enabled(false), it.archive) }
    }

    private fun rejectOtherInstallation(installation: Bestandsinstallation) {
        val mismatch = assertThrows<InitializationFailed> { installation.start(installationId = "Andere").close() }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, mismatch.code)
        assertEquals("INSTALLATION_ID", mismatch.parameter)
    }

    private class ArchiveSignals(
        private val receiver: MemoryObservability = MemoryObservability(null),
        private val onRegistration: () -> Unit,
    ) : ObservabilityPort by receiver {
        val logs = java.util.concurrent.ConcurrentLinkedQueue<LogEntry>()

        override fun log(entry: LogEntry) {
            logs += entry
            receiver.log(entry)
        }

        override fun gauge(name: String, read: () -> List<Sample>): Registration {
            if (name == "blf.archive.pending.age") onRegistration()
            return receiver.gauge(name, read)
        }
    }
}

/** Eine Installation mit eingerichtetem Schema und einem Mandanten, deren Objekte der reguläre Befehl anlegt. */
private class Bestandsinstallation(
    modules: List<TypeModuleProvider> = emptyList(), private val typed: Boolean = true,
    deletionLog: Boolean = typed,
) {
    private companion object {
        const val TARGET = "probe"
        val ROLE = mapOf(
            "name" to TypedValue.Text("Leser"), "description" to TypedValue.Text("Prüfrolle"),
            "permissions" to ObjectValue.TextList(listOf(Basiskomposition.REPORTS_READ)),
            "owners" to ObjectValue.TextList(listOf("[\"https://idp.example\",\"operator\"]")),
            "approvalRequired" to TypedValue.Bool(false),
            "approvalStages" to ObjectValue.TextList(listOf("[\"OWNERS\",1]")),
            "identityKinds" to ObjectValue.TextList(listOf("PERSON")),
        )
        val ENDPOINT = Endpoint("https", "ziel.invalid", 443)

        fun withoutDeletionLog(schema: ByteArray): ByteArray =
            schema.decodeToString().replace(Regex("(?m)^  blf_deletion_log:\n(?:    .*\n)+"), "").encodeToByteArray()

        /** [schema] mit den Tabellen der Identität in der Form, die der Speicher ohne Typregister liest. */
        fun legacyIdentity(schema: ByteArray): ByteArray {
            val layouts = checkNotNull(BasiskompositionTest::class.java.getResourceAsStream(LEGACY_LAYOUTS))
                .use { it.readBytes().decodeToString() }
            return listOf("obj_identity", "obj_identity_history").fold(schema.decodeToString()) { text, table ->
                val block = Regex("(?m)^  $table:\n(?:    .*\n)+")
                text.replace(checkNotNull(block.find(text)).value, checkNotNull(block.find(layouts)).value)
            }.encodeToByteArray()
        }

        const val LEGACY_LAYOUTS = "/durchstich/schema/stand-cause-legacy-layouts.yaml"
    }

    val tenant = TenantId("wiederanwendung")
    val now: Instant = Instant.parse("2026-02-03T04:05:06Z")
    private val registry = Basiskomposition.registry(modules)
    private val schema = Referenzschema.registry(registry)
    val database = TabellenDatenbank(schema.toByteArray().let { if (deletionLog) it else withoutDeletionLog(it) }
        .let { if (typed) it else legacyIdentity(it) })

    init {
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
        PostgresUnitOfWork(database::open).execute(TransactionScope.Installation) { tx ->
            PostgresTenantRegistry().insert(tx, Tenant(tenant, TenantState.ACTIVE, 1, now))
        }
    }

    fun disabled(observer: ObservabilityPort, policy: ArchivePolicy?, config: Map<String, String>) =
        Basiskomposition(database::open, clock = { now }, registry = registry, installationId = "Werk",
            identityLookupKeys = keys, archiveObservability = observer, archivePolicy = policy, archiveConfiguration = config)

    fun start(
        stored: List<DeletionEntry> = emptyList(), observability: ObservabilityPort? = null,
        participants: List<MutationParticipant> = emptyList(), target: ProvisioningTarget? = null,
        marks: List<MarkEntry> = emptyList(), provisioning: Boolean = true, restore: RestoreNotice? = null,
        readFailure: Boolean = false, installationId: String? = null, delivered: ((DeletionEntry) -> Unit)? = null,
    ) = Basiskomposition(database::open, clock = { now }, furtherParticipants = participants,
        registry = registry.takeIf { typed },
        targets = listOfNotNull(target?.let(::allIdentities)), secrets = { error("ohne Zugangsdaten") },
        identityLookupKeys = keys, installationId = installationId,
        identityDeletionArchive = when {
            readFailure -> unreadableProbeArchive()
            delivered != null -> deliveryProbeArchive(stored, delivered)
            else -> startProbeArchive(stored)
        },
        identityMarkArchive = startProbeMarkArchive(marks), archiveObservability = observability,
        provisioningEnabled = provisioning, restore = restore, auditKeys = auditKeys)

    private val keys = MemoryLookupKeys(null).apply { activate(tenant, LookupPurpose.ACCOUNT_EXEMPTION, "k-1") }

    private val auditKeys = MemoryAuditKeys(null).apply {
        for (scope in listOf(TransactionScope.Tenant(tenant), TransactionScope.Installation)) {
            introduce(scope, "a-1", AuditKeyAlgorithm.ED25519, now.minusSeconds(60), null)
        }
    }

    val binding = Basiskomposition.keycloakOperatorBinding(tenant, ENDPOINT, targetId = TARGET)

    fun bind(app: Basiskomposition) {
        app.operatorBindings.apply(tenant, listOf(binding), emptyList())
    }

    /** Die Referenzabbildung mit einem Konto je Identität. */
    private fun allIdentities(target: ProvisioningTarget) =
        Basiskomposition.keycloak(tenant, ENDPOINT, targetId = TARGET).mit { binding ->
            binding.copy(target = target, mapping = binding.mapping.copy(objects = binding.mapping.objects.map {
                it.copy(accountRule = AccountRule(AccountRule.Mode.ALL))
            }))
        }

    fun activateExample(app: Basiskomposition) {
        val signing = Freigabe()
        app.allowlistPort.apply(TransactionScope.Tenant(tenant), signing.eintraege)
        val bytes = Basiskomposition.zugangsmodell()
        val stand = app.rules.submit(caller(), bytes, signing.nachweis(tenant, bytes)).stand
        app.rules.activate(caller(), stand.packageId, stand.version, stand.digest)
    }

    fun create(app: Basiskomposition, vararg logins: String): List<UUID> = logins.map { login ->
        app.commands.create(caller(), ObjectCreation("konto-$login", "identity",
            mapOf("x_email" to TypedValue.Text(login)))).objectId
    }

    /** Weist eine Rolle mit der Berechtigung `reports.read` ohne Meldung an den Sollzustand zu. */
    fun assignRole(app: Basiskomposition, identity: UUID) {
        val role = UUID(0, 7)
        val version = checkNotNull(registry.snapshot("role")).version
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            PostgresRegisteredObjectStore(registry.snapshots).insertFixture(tx, tenant,
                ObjectInstance(tenant, role, "role", version, 1, ROLE))
        }
        relate(app, "role_assignment", role, identity)
    }

    /** Legt eine Identität in der Tabelle des Aufbaus ohne Typregister an, ohne die Komposition zu starten. */
    fun seedIdentity(): UUID {
        val id = UUID(0, 9)
        database.open().use { connection ->
            connection.prepareStatement(
                "INSERT INTO obj_identity (tenant_id, id, schema_version, version, x_given_name) " +
                    "VALUES (?, ?, ?, 1, ?)",
            ).use {
                it.setString(1, tenant.value)
                it.setObject(2, id)
                it.setString(3, Basiskomposition.IDENTITY.version)
                it.setString(4, "Anna")
                it.executeUpdate()
            }
        }
        return id
    }

    fun relate(app: Basiskomposition, type: String, source: UUID, target: UUID) =
        app.unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx ->
            app.relations.insert(tx, tenant, RelationInstance(tenant, UUID.randomUUID(), type, source, target, 1),
                fixtureOperationCauses)
        }

    /** Je Auftrag nach Sollversion: Zustand und ob er die Zuordnung [VIEWER] verlangt. */
    fun viewerOrders() = database.rows("iam_provisioning_order")
        .sortedBy { it["desired_version"].toString().toLong() }
        .map { it["state"] to (VIEWER in TargetObjectJson.read(it["desired"].toString()).assignments.orEmpty()) }

    /** Übergibt die Betreiberbindung des Ziels, wie nach jedem Start nötig, und fährt die fälligen Aufträge. */
    fun provision(app: Basiskomposition) {
        bind(app)
        app.provisioningWork.runDue(IamBackgroundWork.PROVISIONING_ORDER, WorkScope.Tenant(tenant))
    }

    /** Der archivierte Vermerk der Ausnehmung eines Kontos mit dem Abgleichswert [login]. */
    fun exemption(login: String, comparisonId: String): MarkEntry {
        fun mac(kind: String, value: String) = MacText.of(keys.mac(tenant, "k-1",
            CanonicalJson.bytes(listOf("account-exemption", tenant.value, TARGET, kind, value))))
        return MarkEntry(tenant, MarkCategory.ACCOUNT_EXEMPTION, UUID(0, 1).toString(), MarkOp.SET,
            CanonicalJson.write(mapOf("targetId" to TARGET, "keyId" to "k-1", "accountMac" to mac("ID", "fremd"),
                "matchMac" to mac("MATCH", login), "matchComparisonId" to comparisonId)), now)
    }

    fun create(count: Int): List<UUID> = start().use { app ->
        List(count) { index ->
            app.commands.create(caller(), ObjectCreation("anlage-$index", "identity",
                mapOf("x_given_name" to TypedValue.Text("Person $index")))).objectId
        }
    }

    fun caller() = SecurityContext("admin", "USER", "https://idp.example", tenant.value, null, setOf("iam-admin"),
        now, UUID.randomUUID().toString())

    /** Bestand ohne den Versandstand des Löschprotokolls, den der Hintergrundtransport nach dem Start führt. */
    fun durable(): Map<String, List<Zeile>> = database.snapshot().mapValues { (table, rows) ->
        if (table == "blf_deletion_log") rows.map { it - "archived" } else rows
    }
}

private val VIEWER = TargetGrant("REALM_ROLE", "viewer")
