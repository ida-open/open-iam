package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.engine.ModuleWriteSession
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresModuleUseStore
import io.github.pt9912.openiam.blf.api.ActivationParticipant
import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistPort
import io.github.pt9912.openiam.blf.api.ArchivePolicy
import io.github.pt9912.openiam.blf.api.ArchiveReport
import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BindingKind
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.Endpoint as BindingEndpoint
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.IssuerKeyRecordPort
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LogEntry
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MessageIntakePort
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectQueryPort
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OperatorBinding
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.ProcessCommandHandler
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessInstanceQueryPort
import io.github.pt9912.openiam.blf.api.ProcessStarter
import io.github.pt9912.openiam.blf.api.ProcessStepPort
import io.github.pt9912.openiam.blf.api.PseudonymKeyProvider
import io.github.pt9912.openiam.blf.api.PseudonymValueEquality
import io.github.pt9912.openiam.blf.api.PseudonymVault
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RegularPublication
import io.github.pt9912.openiam.blf.api.ReidentificationPort
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.Responsible
import io.github.pt9912.openiam.blf.api.RestoreNotice
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RuleCatalogPort
import io.github.pt9912.openiam.blf.api.SchemaQueryPort
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecretProvider
import io.github.pt9912.openiam.blf.api.SecretRef
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.TargetRemovalParticipant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.archive.postgresql.PostgresArchive
import io.github.pt9912.openiam.blf.catalog.ActivationJobAccess
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.catalog.TenantAllowlist
import io.github.pt9912.openiam.blf.catalog.snapshot.SchemaQuery
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.ActorPersons
import io.github.pt9912.openiam.blf.engine.ArchiveDeletionReplay
import io.github.pt9912.openiam.blf.engine.ArchiveSettings
import io.github.pt9912.openiam.blf.engine.ArchiveState
import io.github.pt9912.openiam.blf.engine.AttributeSelection
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.BrokerKernelRole
import io.github.pt9912.openiam.blf.engine.BrokerRoleHandler
import io.github.pt9912.openiam.blf.engine.CalculationBrokerRole
import io.github.pt9912.openiam.blf.engine.DeletionArchiveDelivery
import io.github.pt9912.openiam.blf.engine.DependencyAnalysis
import io.github.pt9912.openiam.blf.engine.EngineInitializationPorts
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.EventProcessing
import io.github.pt9912.openiam.blf.engine.ModuleRegistry
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectMutationModelSource
import io.github.pt9912.openiam.blf.engine.ObjectMutationRights
import io.github.pt9912.openiam.blf.engine.ObjectProcessObjectCommands
import io.github.pt9912.openiam.blf.engine.ObjectProcessRelationCommands
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.ProcessStepEvaluation
import io.github.pt9912.openiam.blf.engine.PseudonymVersionForms
import io.github.pt9912.openiam.blf.engine.QueryForms
import io.github.pt9912.openiam.blf.engine.RecalculationCatchup
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RestoreInitialization
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.engine.RuleGraphCalculationPreview
import io.github.pt9912.openiam.blf.engine.RuleRuntime
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.engine.VerifiedBrokerEvent
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
import io.github.pt9912.openiam.blf.engine.requireParticipantPorts
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditChainStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresConnectionPool
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPolicyDataSource
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPseudonymVault
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRelationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.policy.ModelRightsChangeGuard
import io.github.pt9912.openiam.blf.policy.TenantModelPolicy
import io.github.pt9912.openiam.blf.process.ProcessCommandModes
import io.github.pt9912.openiam.blf.process.ProcessInstanceQueries
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.ProcessStepAudit
import io.github.pt9912.openiam.blf.process.StandwahlPorts
import io.github.pt9912.openiam.blf.process.adapter.driving.ProcessWorker
import io.github.pt9912.openiam.blf.security.AdoptOperatorBindings
import io.github.pt9912.openiam.blf.security.AuditIssuerKeyRecord
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.security.OperatorSourceProfile
import io.github.pt9912.openiam.blf.security.StoredAuditRecovery
import io.github.pt9912.openiam.blf.security.StoredAuditVerifier
import io.github.pt9912.openiam.blf.security.adapter.driving.IssuerRejectionWorker
import io.github.pt9912.openiam.blf.security.adapter.driving.PseudonymizationRunWorker
import io.github.pt9912.openiam.blf.security.pseudonym.DefaultPseudonymizationRuns
import io.github.pt9912.openiam.blf.security.pseudonym.DefaultReidentification
import io.github.pt9912.openiam.blf.security.pseudonym.GrantLifetime
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymEqualityForms
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymKeyWork
import io.github.pt9912.openiam.blf.security.pseudonym.PseudonymWriteForms
import io.github.pt9912.openiam.blf.security.pseudonym.RecordPseudonymKeyStore
import io.github.pt9912.openiam.blf.security.rejection.IssuerRejections
import io.github.pt9912.openiam.blf.security.rejection.RejectionLimits
import io.github.pt9912.openiam.iam.access.AccessInitializationPorts
import io.github.pt9912.openiam.iam.access.AccessMutationParticipant
import io.github.pt9912.openiam.iam.access.AssignmentGate
import io.github.pt9912.openiam.iam.access.AssignmentPeople
import io.github.pt9912.openiam.iam.access.OpenAccessRequests
import io.github.pt9912.openiam.iam.access.RecordEffectiveRoles
import io.github.pt9912.openiam.iam.access.RoleOwnerSource
import io.github.pt9912.openiam.iam.access.RoleResponsibilities
import io.github.pt9912.openiam.iam.access.grant.RecordPlannedAccess
import io.github.pt9912.openiam.iam.api.AccountRule
import io.github.pt9912.openiam.iam.api.Correlation
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import io.github.pt9912.openiam.iam.api.DurableMarkLedger
import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.EntitlementGrants
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import io.github.pt9912.openiam.iam.api.IdentityDirectory
import io.github.pt9912.openiam.iam.api.ObjectMapping
import io.github.pt9912.openiam.iam.api.TargetAccess
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetMapping
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import io.github.pt9912.openiam.iam.api.UnapprovedAssignments
import io.github.pt9912.openiam.iam.connector.keycloak.KeycloakTarget
import io.github.pt9912.openiam.iam.connector.keycloak.RevocationCheck
import io.github.pt9912.openiam.iam.identity.DormantPosition
import io.github.pt9912.openiam.iam.identity.DormantRelationWriter
import io.github.pt9912.openiam.iam.identity.IdentityInitializationPorts
import io.github.pt9912.openiam.iam.identity.IdentityMutationGuard
import io.github.pt9912.openiam.iam.identity.IdentityMutationParticipant
import io.github.pt9912.openiam.iam.identity.MarkArchiveDelivery
import io.github.pt9912.openiam.iam.identity.OrganisationRootCommands
import io.github.pt9912.openiam.iam.identity.OrganisationRootCreation
import io.github.pt9912.openiam.iam.identity.PersonCreation
import io.github.pt9912.openiam.iam.identity.PersonCreationCommands
import io.github.pt9912.openiam.iam.identity.RecordAssignmentRevision
import io.github.pt9912.openiam.iam.identity.RecordDormancy
import io.github.pt9912.openiam.iam.identity.RecordDurableMarkLedger
import io.github.pt9912.openiam.iam.identity.RecordIdentityDirectory
import io.github.pt9912.openiam.iam.identity.RecordPrincipalIdentity
import io.github.pt9912.openiam.iam.identity.SourceMarkArchiveReplay
import io.github.pt9912.openiam.iam.provisioning.AccountExemptionArchiveReplay
import io.github.pt9912.openiam.iam.provisioning.DesiredStateRecorder
import io.github.pt9912.openiam.iam.provisioning.OrderProcessor
import io.github.pt9912.openiam.iam.provisioning.ProvisioningInitializationPorts
import io.github.pt9912.openiam.iam.provisioning.ProvisioningMutationParticipant
import io.github.pt9912.openiam.iam.provisioning.ProvisioningTargetBinding
import io.github.pt9912.openiam.iam.provisioning.adapter.driving.ProvisioningWorker
import io.github.pt9912.openiam.iam.types.identity.IdentityTypeModule
import io.github.pt9912.openiam.referenzanwendung.komposition.ArchiveTransport
import io.github.pt9912.openiam.referenzanwendung.komposition.IdentityArchiveStartup
import io.github.pt9912.openiam.referenzanwendung.komposition.IdentityReadAuthorization
import io.github.pt9912.openiam.referenzanwendung.komposition.MarkReplay
import io.github.pt9912.openiam.referenzanwendung.komposition.ObjectPersistence
import io.github.pt9912.openiam.referenzanwendung.komposition.ObjectPseudonymForms
import io.github.pt9912.openiam.referenzanwendung.komposition.ReferenceAccessReads
import io.github.pt9912.openiam.referenzanwendung.komposition.ReferenceIdentityReads
import io.github.pt9912.openiam.referenzanwendung.komposition.ReplaySubjectBinding
import io.github.pt9912.openiam.referenzanwendung.komposition.RestoreStep
import io.github.pt9912.openiam.referenzanwendung.komposition.WorkerBinding
import io.github.pt9912.openiam.referenzanwendung.komposition.admittedWhen
import io.github.pt9912.openiam.referenzanwendung.komposition.closeAll
import io.github.pt9912.openiam.referenzanwendung.komposition.closeWithin
import io.github.pt9912.openiam.referenzanwendung.komposition.initialize
import io.github.pt9912.openiam.referenzanwendung.komposition.pendingArchiveCount
import java.security.KeyStore
import java.sql.Connection
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicReference

/**
 * Basiskomposition der Referenzanwendung in einem JVM-Prozess: verdrahtet Kern, Policy, Katalog der Regelpakete,
 * Neuberechnung, Prozesskern ohne Prozess-Adapter, Persistenzadapter, `open-iam-identity`, die Zuweisungsschranke aus
 * `open-iam-access` und `open-iam-provisioning` mit den gebundenen Zielen (SPEC-101, SPEC-283). Sie enthält keine
 * Fachregel; Typ, Zuteilungen und Ziele mit ihrer Abbildung sind ihre Konfiguration, die Berechtigungen der Rollen
 * stehen im Attribut `permissions` des Objekts `role`, Regeln
 * und Prozesse stehen in den Regelpaketen [anzeigename] und [anzeigenameMitRolle]. Jede Instanz ist ein Replikat: Ihre
 * Worker ([worker], [processWorker]) verarbeiten die Aufträge und Instanzen aller Mandanten aus derselben Datenbank. Die
 * Schranke meldet jede Änderung einer Zuweisung an [desiredState], mit [assignmentParticipant] statt dessen an diesen.
 * Ein Ziel in [targets] gilt allein in dem Mandanten, den seine Bindung nennt (SPEC-453 Nr. 1). Die Komposition nimmt
 * den `SecretProvider` [secrets] an und reicht ihn an die Connectoren der Ziele. Verlangt ein Ziel einen Provider,
 * endet der Bau bei fehlendem Port mit `PORT_NOT_CONFIGURED` (SPEC-095 f) (2)). Die übernommene Betreiberbindung
 * bestimmt zur Verwendung die Referenz. [targetBindings] führt die konfigurierten Ziele.
 * Der Katalog nimmt ein Paket mit Freigabenachweis für [installationId] und dem über [allowlistPort] übernommenen
 * Mandantenstand an (SPEC-041, SPEC-336). [allowlist] liefert historische Schlüssel vorhandener unversionierter Belege.
 * Die Verbindungen zur Datenhaltung kommen aus einem Vorrat je Replikat in der Grundeinstellung [persistence]
 * (SPEC-441 Nr. 2 h)); [connections] öffnet eine neue Verbindung, [close] schließt den Vorrat, und [lease] umhüllt die
 * Leihe, etwa für eine Messung.
 * [correlationIdTokenMaxLength] nimmt die optionale installationsweite Einstellung
 * `CORRELATION_ID_TOKEN_MAX_LENGTH` entgegen (SPEC-494). Ohne Angabe gilt die UUID-Form.
 * [registry] bindet die Speicher auf dem aus ihren Snapshots abgeleiteten Schema. Ohne sie gilt der Bestandsaufbau.
 * [processTransactionAttempts] ist `TRANSACTION_MAX_ATTEMPTS` (SPEC-445) des Prozesskerns; die übrigen Bausteine
 * behalten ihren Standardwert.
 * [processWorkerThreads] ist `PROCESS_WORKER_THREADS` (SPEC-1010) jedes [processWorker] ohne Prozess-Adapter.
 * [declaredEventTypes] nennt die Ereignistypen, die ein Prozess mit `EMIT_EVENT` erzeugen darf
 * ([DeklarierteEreignistypen]).
 * Mit dem Typ `role` gilt allein das aktive Mandantenmodell. Ohne Rolle ersetzt [customPolicy] die feste Zuteilung.
 * [policyDataSource] bildet die `PolicyDataSource` zu den registrierten Typen. Die Komposition ruft sie allein, wenn
 * [EngineInitializationPorts] sie verlangt, und endet ohne Ergebnis mit `PORT_NOT_CONFIGURED` (SPEC-388 Nr. 1).
 * Führt ein registrierter Typ, gleich welcher, ein pseudonymisiertes Attribut, verlangt der Bau [pseudonymKeys]
 * (SPEC-235 Nr. 1). Mit [pseudonymKeys] gleicht [pseudonymizationWorker] den Schlüsselbestand je Mandant im Abstand
 * [pseudonymKeyCheckInterval] ab (`PSEUDONYM_KEY_CHECK_INTERVAL`, SPEC-495).
 * Mit [calculationMessaging] führt die Komposition die Rollen `recalculation` und `process` am Broker (SPEC-429
 * Nr. 5 d)): Der verifizierte Nachrichteneingang legt Neuberechnungsaufträge und Prozessinstanzen an und setzt wartende Instanzen
 * fort. Die Objektmutation hält für die Aufträge die offenen Eingaben. Grenze: Die Abbildung eines Ziels steht hier
 * ohne Freigabe nach SPEC-408.
 * Nach einem `VirtualMachineError` in einem ihrer Worker ruft die Komposition [endJvm] mit Status 1. Ohne Angabe endet
 * die JVM mit `Runtime.halt` ohne Shutdown-Hooks (SPEC-486 Nr. 5 a)).
 */
class Basiskomposition(
    connections: () -> Connection,
    grants: Collection<Grant> = GRANTS,
    private val clock: Clock = Clock { Instant.now() },
    private val furtherParticipants: List<MutationParticipant> = emptyList(),
    claimSize: Int = RecalculationRunner.RECALCULATION_CLAIM_SIZE,
    leaseDuration: Duration = RecalculationRunner.ORDER_LEASE_DURATION,
    secrets: SecretProvider? = null,
    targets: List<ZielKonfiguration> = emptyList(),
    assignmentParticipant: DesiredStateParticipant? = null,
    installationId: String? = null,
    allowlist: (TenantId) -> List<AllowlistEntry> = { emptyList() },
    val persistence: PersistenceSettings = PersistenceSettings(),
    lease: (() -> Connection) -> () -> Connection = { it },
    commandRetentionDays: Int = DefaultCommandLedger.DEFAULT_RETENTION_DAYS,
    sourceProfiles: Map<String, OperatorSourceProfile> = emptyMap(),
    targetRemoval: TargetRemovalParticipant? = null,
    private val registry: TypeRegistry? = null,
    eventCausesCleanupBatchSize: Int = RuleActivationWork.DEFAULT_GROUP_SIZE,
    workerCatalog: (CatalogView) -> CatalogView = { it },
    private val processExecution: ProcessExecution? = null,
    calculationMessaging: CalculationMessaging? = null,
    private val eventCausesCleanupInterval: Duration = RecalculationWorker.EVENT_CAUSES_CLEANUP_INTERVAL,
    correlationIdTokenMaxLength: String? = null,
    identityLookupKeys: LookupKeyProvider? = null,
    identityDeletionArchive: PostgresArchive? = null,
    identityMarkArchive: PostgresArchive? = null,
    private val pseudonymKeys: PseudonymKeyProvider? = null,
    pseudonymKeyCheckInterval: Duration = PseudonymKeyWork.PSEUDONYM_KEY_CHECK_INTERVAL,
    pseudonymRekeyBatchSize: Int = 500,
    typeArtifacts: Map<Class<out TypeModuleProvider>, ReferenceTypeArtifact> = emptyMap(),
    moduleParticipants: Map<String, MutationParticipant?> = emptyMap(),
    provisioningEnabled: Boolean = true,
    archiveObservability: ObservabilityPort? = calculationMessaging?.observability,
    processTransactionAttempts: Int = ProcessKernel.TRANSACTION_MAX_ATTEMPTS,
    restore: RestoreNotice? = null,
    auditKeys: AuditKeyProvider? = null,
    declaredEventTypes: List<String> = emptyList(),
    policyDataSource: (Collection<SchemaSnapshot>) -> PolicyDataSource? = { PostgresPolicyDataSource(it) },
    private val processWorkerThreads: Int = ProcessWorker.PROCESS_WORKER_THREADS,
    val engineLimits: EngineLimits = EngineLimits(),
    engineObservability: ObservabilityPort? = archiveObservability,
    reidentificationGrantTtl: Duration = GrantLifetime.DEFAULT,
    customPolicy: PolicyPort? = null,
    issuerRejectionLimits: RejectionLimits = RejectionLimits(),
    archiveConfiguration: Map<String, String> = emptyMap(),
    archivePolicy: ArchivePolicy? = null,
    val runtime: RuntimeBinding = RuntimeBinding(),
    endJvm: (Int) -> Unit = Runtime.getRuntime()::halt,
) : AutoCloseable {
    private val publishRuntime = runtime.reserve()
    private val prozessDeklarationen = prozessDeklarationen(declaredEventTypes)
    private val eventRetentionDays = calculationMessaging?.retentionDays ?: BrokerIntakeBinding.DEFAULT_RETENTION_DAYS
    private val typeRegistry = registry ?: LEGACY_REGISTRY
    private val modelPolicyBound = typeRegistry.snapshot("role") != null

    init {
        require(!modelPolicyBound || customPolicy == null) { "Bei registrierter Rolle gilt das Mandantenmodell" }
        requirePseudonymizationStart(typeRegistry, pseudonymKeys, pseudonymKeyCheckInterval, pseudonymRekeyBatchSize)
        WorkAndRestoreSettings.validate(
            processWorkerThreads, eventCausesCleanupBatchSize, eventRetentionDays,
            restore, auditKeys, eventCausesCleanupInterval,
        )
    }

    private val correlationIds = CorrelationIdForm(correlationIdTokenMaxLength)

    private val ledger = DefaultCommandLedger(PostgresCommandStore(), clock, commandRetentionDays)
    private val configuredTargets = binden(targets, secrets, provisioningEnabled)
    private val archiveSettings = ArchiveSettings(archiveConfiguration, archivePolicy)
    private val effectiveId = installationId ?: INSTALLATION_ID
    private val identityRegistered = requireBaseStartupPorts(
        typeRegistry,
        lookupKeysBound = identityLookupKeys != null,
        archiveEnabled = !archiveSettings.disabled,
        deletionArchiveBound = identityDeletionArchive != null,
        markArchiveBound = identityMarkArchive != null,
        provisioningEnabled = provisioningEnabled,
        assignmentParticipantBound = assignmentParticipant != null,
    )
    private val enginePorts = EngineInitializationPorts(typeRegistry.snapshots, modelPolicyBound)
    private val policySources = PolicyQuellen(
        if (enginePorts.policyDataRequired) policyDataSource(typeRegistry.snapshots) else null, pseudonymKeys,
        modelPolicyBound,
    ) { checkNotNull(identity).dormancy }

    /** Die Prüfung steht vor dem Verbindungsvorrat: Ohne verlangte Quelle öffnet der Bau keine Verbindung. */
    private val engineParticipant = requireParticipantPorts(
        enginePorts, listOf(EngineInitializationPorts.POLICY_DATA_SOURCE.bind(policySources.evaluation)),
    )
    private val archiveDecision = archiveSettings.validate(
        installationId, identityDeletionArchive != null, identityMarkArchive != null, databaseConfigured = false,
    )
    private val pool = PostgresConnectionPool(connections, persistence)
    private val connectionsForWork = lease(pool)
    private val database = PostgresUnitOfWork(connectionsForWork)
    private val writes = ModuleWriteSession(database, PostgresModuleUseStore(connections))
    val unitOfWork: UnitOfWork = writes

    /** Ein Lesestand je lesendem Aufruf bei jeder Umsetzung der Policy (SPEC-382 Nr. 10). */
    private val rightsReads = database.rightsSnapshot()
    val tenants: TenantRegistry = PostgresTenantRegistry()
    val relations: RelationStore = PostgresRelationStore(registry?.snapshots)
    val auditChain: AuditChainStore = PostgresAuditChainStore(effectiveId)
    val pseudonymVault: PseudonymVault = PostgresPseudonymVault()

    /** Jede Abfrage verlangt die Bereitschaft der Komposition und die des aufrufenden OIDC-Adapters. */
    fun issuerKeyRecord(
        maxAttempts: Int = AuditIssuerKeyRecord.TRANSACTION_MAX_ATTEMPTS,
        initialized: () -> Boolean,
    ): IssuerKeyRecordPort = AuditIssuerKeyRecord(unitOfWork, auditChain, maxAttempts) {
        this.initialized() && initialized()
    }

    private val resources = referenceModuleStores(provisioningEnabled) { artifact ->
        PostgresRecordStore(javaClass.classLoader, listOf(artifact))
    }
    private val catalogRecords = resources.getValue("blf-catalog")
    private val engineRecords = resources.getValue("blf-engine")
    private val processRecords = resources.getValue("blf-process")
    private val securityRecords = resources.getValue("blf-security")
    private val accessRecords = resources.getValue("open-iam-access")
    private val identityRecords = resources.getValue("open-iam-identity")
    private val provisioningRecords = resources["open-iam-provisioning"]

    /** Ein Speicher je gebundener Modulressource. Gemeinsam erreichen sie alle zugehörigen Mandantentabellen. */
    val recordStores: List<RecordStore> = resources.values.toList()

    private val objectPersistence = ObjectPersistence.of(registry)
    private val objectStore = objectPersistence.store
    private val standCauses = PostgresStandCauseStore(objectStore)

    private val jobs = PostgresRecalculationStore()
    private val outbox = PostgresOutboxStore()
    private val boundIdentity = identityBindings(checkNotNull(identityLookupKeys))
    private val identity = boundIdentity.takeIf { identityRegistered }
    private val tenantPolicy: TenantModelPolicy? by lazy {
        if (modelPolicyBound) {
            val configured = checkNotNull(registry)
            TenantModelPolicy({ catalog }, configured::snapshot, { tx, scope, ref ->
                catalog.modelCandidate(tx, scope, ref)
            }, configured.snapshots, engineLimits.maxValueBytes) { tenant -> catalog.removeTenantModel(tenant, tenants) }
        } else null
    }
    private val policyData = policySources.policy
    private val configuredAccess by lazy { accessReads() }
    private val authorization: AuthorizationStep = DefaultAuthorizationStep(
        tenants, customPolicy ?: if (modelPolicyBound) policyWithRoles() else GrantPolicy(grants), policyData, clock,
    ).let { base -> identity?.let { IdentityReadAuthorization(base, it.principals::resolveActor) } ?: base }
    private val counters = PostgresCounterStore()
    private val audit = ChainedAuditWriter(PostgresAuditLog(effectiveId), effectiveId, clock)
    private val lifecycle = AtomicReference(LifecycleState.CREATED)
    private val initialized: () -> Boolean = { lifecycle.get() == LifecycleState.READY && !writes.lost }

    /** Betreiberübergabe nach Schema- und Mandanteninitialisierung. */
    val operatorBindings = AdoptOperatorBindings(unitOfWork, securityRecords, tenants, counters, audit, clock,
        sourceProfiles, targetRemoval, initialized)
    val targetBindings: List<ProvisioningTargetBinding> = configuredTargets.map { configured ->
        configured.copy(target = BetreibergebundenesZiel(configured.target, configured.ref(), operatorBindings))
    }
    private val processAudit = ProcessStepAudit(audit)
    private val processWorkers = CopyOnWriteArrayList<ProcessWorker>()
    private val workerBinding = WorkerBinding(engineObservability, clock, endJvm)

    /** Abweisungen am Aussteller und Sammelarbeit im Audit der Installation (SPEC-352 Nr. 7). */
    val issuerRejections = IssuerRejections(
        unitOfWork, securityRecords, audit, effectiveId, clock, initialized,
        issuerRejectionLimits, eventCausesCleanupBatchSize, engineObservability,
    )

    /** Der Aufrufer startet den Worker nach dem Aufbau und schließt ihn vor der Komposition. */
    fun issuerRejectionWorker() = workerBinding.bind(IssuerRejectionWorker(issuerRejections))
    private val tenantAllowlist =
        TenantAllowlist(unitOfWork, catalogRecords, tenants, audit, clock, effectiveId, initialized)
    val allowlistPort: AllowlistPort = tenantAllowlist
    private val processObjectSnapshots = registry?.snapshots ?: listOf(IDENTITY)
    private val catalog: RulePackageCatalog = RulePackageCatalog(
        unitOfWork, catalogRecords, authorization, audit, processObjectSnapshots,
        object : ActivationParticipant {
            override fun declarations(): ProcessDeclarations = processes.declarations()

            override fun activated(publication: RegularPublication) = processes.activated(publication)
        }, clock, effectiveId,
        tenantAllowlist, counters, legacyKeys = allowlist, registry = typeRegistry,
        activationJobs = ActivationJobAccess(jobs::insertActivation, jobs::openActivations, jobs::updateActivation),
        modelCompiler = tenantPolicy, maxDepth = engineLimits.maxDepth,
        correlationIds = correlationIds,
    )
    val schemaQueries: SchemaQueryPort = SchemaQuery(
        unitOfWork, authorization, { typeRegistry.takeIf { initialized() } }, audit, counters,
        correlationIds = correlationIds,
    )
    val ruleActivation = RuleActivationWork(
        unitOfWork, tenants, jobs, objectStore, catalog::activationStand, clock, counters, initialized, audit,
        groupSize = eventCausesCleanupBatchSize,
        observability = engineObservability,
    )
    private val stands = RuleStands(
        workerCatalog(catalog), prozessDeklarationen, engineLimits, engineObservability, clock,
    )

    /** Identitätsverzeichnis des Profils, ohne Identity-Profil über den Lebenszyklus der Objektports. */
    private val directory: IdentityDirectory =
        identity?.directory ?: RecordIdentityDirectory(identityRecords, relations)

    /** Rechtevergleich der ausgelieferten Policy (SPEC-388 Nr. 1), allein mit registriertem Typ `role`. */
    private val rightsGuard: ModelRightsChangeGuard? by lazy {
        val policy = tenantPolicy ?: return@lazy null
        val data = checkNotNull(policySources.comparison)
        val identity = checkNotNull(identity)
        val access = configuredAccess
        val preview = RuleGraphCalculationPreview(
            stands, catalog, objectStore, relations, jobs, checkNotNull(policySources.preview), identity.dormancy,
        )
        ModelRightsChangeGuard(
            policy, data, identity.principals, preview, access.roles, access.planned, identity.dormancy,
            lockAssignments = identity.principals::lockAssignments,
        )
    }

    /** Der Rechtevergleich, den Objektbefehle und Zuweisungsschranke binden; ohne registrierten Typ `role` fehlt er. */
    val rightsChangeGuard: RightsChangeGuard? get() = rightsGuard

    /** Vertrag, über den die Zuweisungsschranke Änderungen des Sollzustands meldet (SPEC-451 Nr. 6). */
    val desiredState: DesiredStateParticipant get() = provisioningDesiredState ?: missingProvisioning()

    private val provisioningDesiredState = provisioningRecords?.let { records ->
        DesiredStateRecorder(objectStore, relations, records, directory, targetBindings, clock, processAudit,
            assignsRoles = readsRoleAssignments(registry))
    }
    private val assignmentUpdates = assignmentParticipant ?: provisioningDesiredState

    /**
     * Hängt für alle Module an die Outbox an. Ohne Messaging-Adapter entstehen die ausgelösten Instanzen im selben
     * Commit; wartende setzt [eventProcessing] danach fort. Mit Adapter legt allein die Rolle `process` an (SPEC-440
     * Nr. 6 h)). Der gebundene [ProcessStarter] greift beim Aufruf auf [processes] zu.
     */
    private val events = OutboxEventWriter(outbox, if (calculationMessaging != null) null else
        ProcessStarter { tx, tenantId, entry -> processes.start(tx, tenantId, entry) })

    /** Zuweisungsschranke mit den Handlern `ASSIGN_ROLE` und `END_ASSIGNMENT` (SPEC-309, SPEC-401 Nr. 3 b)). */
    private val assignmentRevision = identity?.assignmentRevision ?: RecordAssignmentRevision(identityRecords)
    val access = AssignmentGate(
        objectStore, relations, accessRecords, events, processAudit, assignmentUpdates, clock,
        directory = directory,
        revision = assignmentRevision,
        people = identity?.let { AssignmentPeople.linked(it.principals, it.principals::lockAssignments) }
            ?: AssignmentPeople.recorded(directory),
        rights = rightsGuard,
        accountRegistered = typeRegistry.snapshot("account") != null,
        standCauses = standCauses,
    )

    private val equalityForms = pseudonymKeys?.let {
        PseudonymEqualityForms(it, pseudonymVault, RecordPseudonymKeyStore(securityRecords))
    }
    private val queryForms = equalityForms?.let { QueryForms(it::forms) }
    private val evaluation = ProcessStepEvaluation(
        stands, objectStore, relations, standCauses, policySources.evaluation,
        clearForms = equalityForms?.let { QueryForms(it::ruleForms) },
        restricted = identity?.dormancy,
    )
    /**
     * Prozesskern für Instanzanlage und Hintergrundarbeit im lokalen und im Brokerbetrieb, mit den Befehlen der
     * Zuweisungsschranke und der Objektkomponente (SPEC-401 Nr. 3 b)) und mit der Standwahl über die Versionsherkunft
     * der Objektpersistenz (Nr. 4); er entsteht beim ersten Zugriff, weil die Objektkomponente nach ihm steht.
     */
    val processes: ProcessKernel by lazy {
        ProcessKernel(
            evaluation.withViews(unitOfWork), tenants, processRecords, catalog, evaluation,
            listOf(access.assign, access.end) + objectCommands(),
            processAudit, clock, claimSize = eventCausesCleanupBatchSize,
            transactionAttempts = processTransactionAttempts, ledger = ledger, counters = counters,
            eventTypes = prozessDeklarationen.eventTypes, eventWriter = events, objects = objectStore,
            eventRetention = Duration.ofDays(eventRetentionDays.toLong()), execution = processExecution,
            commandModes = ProcessCommandModes { tx, tenantId, commandType, fields ->
                objects.processCommands.relations.mode(tx, tenantId, commandType, fields)
                    ?: objects.processCommands.objects.mode(tx, tenantId, commandType, fields)
            },
            standwahl = StandwahlPorts(
                { tx, tenantId, typeId, objectId -> objectStore.find(tx, tenantId, typeId, objectId, forUpdate = true) },
                objectPersistence.versionProvenance, evaluation, evaluation::samePseudonym,
            ),
            observability = archiveObservability, state = {
                val current = lifecycle.get()
                if (current == LifecycleState.READY && writes.lost) LifecycleState.SHUTTING_DOWN else current
            },
        )
    }

    /** Relations- und Objektbefehle der Objektkomponente; die Personen vergleicht die Identitätsbindung. */
    internal fun objectCommands(): List<ProcessCommandHandler> {
        val persons = identity?.let { ActorPersons(it.principals::samePerson) }
        val commands = objects.processCommands
        return commands.relations.handlers(persons) + commands.objects.handlers(persons)
    }

    /** Die Lesesicht sucht den Objekttyp in denselben Snapshots, die der Paketkatalog veröffentlicht. */
    val processQueries: ProcessInstanceQueryPort = ProcessInstanceQueries(
        unitOfWork, processRecords,
        registry?.let { objectStore } ?: PostgresRegisteredObjectStore(processObjectSnapshots),
        authorization, counters, initialized,
    )

    val processSteps: ProcessStepPort = ProcessStepPort { processes.advance(it) }

    /** Anschluss der Prozessrolle für die verifizierte Nachricht in der Empfangstransaktion. */
    private val processBrokerHandler: BrokerRoleHandler? = if (calculationMessaging == null) null else
        object : BrokerRoleHandler {
            override fun beforeTrace(tx: Transaction, tenantId: TenantId) {
                counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            }

            override fun receive(tx: Transaction, event: VerifiedBrokerEvent): IntakeResult {
                processes.receive(tx, event.tenantId, event.eventId, event.type, event.body, event.occurredAt, event.causes)
                return IntakeResult.ACKNOWLEDGE
            }
        }

    private val targetRights = ReferenceRecalculationRights(targetBindings)
    private val modelRights = modelAndTargetRecalculationRights(
        ObjectMutationModelSource { tx, tenant -> tenantPolicy?.mutationModel(tx, tenant) },
        targetRights,
    )
    private val scheduler = RecalculationScheduler(
        stands, jobs, clock, trackOpenInputs = true, relations = relations, brokerScheduling = calculationMessaging != null,
        commandRights = modelRights.takeIf { modelPolicyBound },
    )
    /** Fälliges Nachholen offener Eingaben über dieselbe Planung wie beim Broker. */
    val recalculationCatchup: BackgroundWorkPort = RecalculationCatchup(
        unitOfWork, tenants, counters, jobs, outbox, objectStore, scheduler, clock, initialized,
        Duration.ofDays(eventRetentionDays.toLong()),
        eventCausesCleanupBatchSize,
        observability = engineObservability,
        objectType = { tx, tenantId, objectId ->
            if (registry != null) objectStore.typeOf(tx, tenantId, objectId)
            else objectStore.find(tx, tenantId, IDENTITY.typeId, objectId, forUpdate = false)?.typeId
        },
    )
    /** Fortsetzung wartender Prozessinstanzen nach dem Commit; mit Messaging-Adapter ohne Wirkung (SPEC-492 Nr. 6). */
    val eventProcessing: BackgroundWorkPort = EventProcessing(
        unitOfWork, tenants, counters, outbox, audit, clock, initialized, brokerBound = calculationMessaging != null,
        waiting = { tx, tenantId, entry -> processes.process(tx, tenantId, entry) }, groupSize = eventCausesCleanupBatchSize,
        observability = engineObservability,
    )
    private val brokerReception = calculationMessaging?.let { messaging ->
        val roles = buildMap {
            put(BrokerKernelRole.RECALCULATION, CalculationBrokerRole(counters, tenants, objectStore, scheduler))
            processBrokerHandler?.let { put(BrokerKernelRole.PROCESS, it) }
        }
        ReferenceBrokerReception(messaging, effectiveId, prozessDeklarationen, roles, unitOfWork, outbox, clock, initialized)
    }

    /** Der Adapter liefert seine unveränderte Nachricht mit dem registrierten Abonnement an diesen Eingang. */
    val calculationIntake: MessageIntakePort? = brokerReception?.port

    /** Erneute Brokerprüfung für alle eingebundenen Rollen. */
    fun verifyCalculationBroker(): BrokerVerdict? = brokerReception?.verifyBroker()

    private val identityGuard = IdentityMutationGuard(boundIdentity.records, catalog::sourceTypeOf)
    private val pseudonymEquality = equalityForms?.forSourceManagedValues(identityGuard)
    private val identityPerson = identity?.let { PersonCreation() }
    private val organisationRoot = identity?.let {
        typeRegistry.snapshot("org_unit")?.let { OrganisationRootCreation() }
    }

    /** Formbildung für Objektport und Prozessbefehl aus denselben Trägern wie Vergleich und Löschung. */
    private fun bindPseudonymForms(): PseudonymVersionForms? {
        val writes = PseudonymWriteForms(
            pseudonymKeys ?: return null, pseudonymVault, RecordPseudonymKeyStore(securityRecords),
        )
        return ObjectPseudonymForms(writes)
    }

    private fun policyWithRoles(): PolicyPort = object : PolicyPort {
        override fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
            val enriched = request.withEffectiveRoles(view, clock) { configuredAccess.roles }
            return checkNotNull(tenantPolicy).decideForAuthorization(view, enriched)
        }

        override fun decideBatch(view: PolicyReadView, requests: List<PolicyRequest>): List<PolicyDecision> =
            requests.map { decide(view, it) }

        override fun decideInstallation(
            view: PolicyReadView, request: InstallationPolicyRequest,
        ): PolicyDecision = checkNotNull(tenantPolicy).decideInstallation(view, request)

        override fun deleteTenant(tenantId: TenantId) = checkNotNull(tenantPolicy).deleteTenant(tenantId)
    }

    private fun objectMutationRights(): ObjectMutationRights? {
        val policy = tenantPolicy ?: return null
        val guard = checkNotNull(rightsGuard)
        return ObjectMutationRights(stands, policy::mutationModel, targetRights, guard, checkNotNull(identity).dormancy)
    }

    private val protectedMutations = objectMutationRights()

    private val identityParticipant = IdentityMutationParticipant(
        boundIdentity.records, boundIdentity.directory,
        DormantRelationWriter(boundIdentity.records, standCauses, catalog),
        boundIdentity.assignmentRevision, catalog, typeRegistry.markings::portAccess, clock, standCauses,
    )
    private val accessParticipant =
        AccessMutationParticipant(access, accessRecords, catalog, objectStore, standCauses, events, clock)
    private val provisioningParticipant = provisioningRecords?.let { records ->
        ProvisioningMutationParticipant(records, relations, catalog, checkNotNull(provisioningDesiredState), clock,
            audit)
    }
    private val participantsByModule = buildMap<String, MutationParticipant?> {
        put("open-iam-access", accessParticipant)
        put("open-iam-identity", identityParticipant)
        if (provisioningParticipant != null) put("open-iam-provisioning", provisioningParticipant)
        putAll(moduleParticipants)
        put("open-iam-identity", identityParticipant)
    }
    private val initializers = initializers(typeRegistry, resources.keys, enginePorts, archiveSettings.disabled)
    val moduleRegistry = referenceModuleRegistry(
        writes, typeRegistry, resources.keys, typeArtifacts, participantsByModule,
        initializationParticipants = initializers,
    )
    private val mutationParticipants = participantsByModule.values.filterNotNull() + furtherParticipants

    private val objects = ObjectComponent(
        unitOfWork = unitOfWork,
        objects = objectStore,
        events = events,
        authorization = authorization,
        audit = audit,
        catalog = catalog,
        participants = mutationParticipants,
        guards = listOf(identityGuard),
        clock = clock,
        recalculation = scheduler,
        ledger = ledger,
        counters = counters,
        isManagedType = typeRegistry.markings::isManaged,
        relations = relations,
        relationAccess = typeRegistry.markings::portAccess,
        initialized = initialized,
        deletionVault = pseudonymVault,
        pseudonymKeys = pseudonymKeys,
        pseudonymEquality = pseudonymEquality,
        pseudonymForms = bindPseudonymForms(),
        correlationIds = correlationIds,
        versionProvenance = objectPersistence.versionProvenance,
        standCauses = standCauses,
        moduleCreations = listOfNotNull(organisationRoot?.binding(), identityPerson?.binding()),
        readUnitOfWork = rightsReads,
        rightsMutation = protectedMutations,
        tenants = tenants,
        validations = evaluation.validations(),
    )

    val commands: ObjectCommandPort = object : ObjectCommandPort by objects {}

    /** Führender Anlagefall des registrierten Organisationsmoduls. */
    val organisationRootCreation: OrganisationRootCommands? =
        organisationRoot?.let { root -> OrganisationRootCommands(root::create) }
    val personCreation: PersonCreationCommands? =
        identityPerson?.let { person -> PersonCreationCommands(person::create) }
    /** Die Ausführung verwendet die beim Start gebundene Policy und die Tresorformen des Objektspeichers. */
    val reidentification: ReidentificationPort = DefaultReidentification(
        unitOfWork, authorization, objectStore, identity?.principals, counters, audit, clock, ledger, securityRecords,
        catalog, pseudonymVault, pseudonymKeys, initialized, correlationIds, engineObservability,
        reidentificationGrantTtl,
    )

    /** Die Laufübersicht bleibt auch bei Ausfall des Schlüsselanbieters verfügbar (SPEC-484). */
    val pseudonymizationRuns = DefaultPseudonymizationRuns(
        unitOfWork, authorization, counters, audit, clock, ledger, securityRecords, initialized, correlationIds,
    )

    val queries: ObjectQueryPort = object : ObjectQueryPort by objects {}
    val rules: RuleCatalogPort = catalog

    private val runtimeStands = RuleStands(catalog, prozessDeklarationen, engineLimits, engineObservability, clock)

    /** Liest die Regelabhängigkeiten im Mandanten des Aufrufs (SPEC-456 Nr. 7). */
    val dependencies = DependencyAnalysis(
        unitOfWork, authorization, runtimeStands,
        audit, counters, clock, initialized, rightsReads, correlationIds,
    )

    /** Wertauswahl mit derselben Rechte- und Katalogsicht wie die Objektabfrage. */
    val selection = AttributeSelection(
        unitOfWork, objectStore, catalog, authorization, audit, counters, clock, initialized, rightsReads,
        correlationIds, queryForms,
    )

    private val logic = RuleRuntime(
        unitOfWork, catalog, runtimeStands, objectStore, relations, authorization, audit, counters, clock,
        initialized, dependencies, selection, rightsReads, correlationIds,
        identity?.dormancy, policySources.evaluation, equalityForms?.let { QueryForms(it::ruleForms) },
    )

    /** Liest über die beim Start gebundene Principal- und Ruhenssicht des Identity-Profils. */
    fun identityReads(): ReferenceIdentityReads {
        val bound = identity ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
        return ReferenceIdentityReads(bound.principals, bound.dormancy, object : ObjectQueryPort by queries {})
    }

    /** Bindet die Datenquellen für eine Policy-Komposition mit Access und der registrierten Identität. */
    fun accessReads(governance: Boolean = false, requests: OpenAccessRequests? = null): ReferenceAccessReads {
        val bound = identity ?: throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
        if (registry?.snapshot("role") == null || governance != (requests != null)) {
            throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
        }
        val principals = bound.principals
        val dormancy = bound.dormancy
        val owners = RoleOwnerSource { tx, tenantId, roleId, principal ->
            principals.assignedIdentity(tx, tenantId, principal)?.let { identityId ->
                Responsible(identityId, dormancy.isDormant(tx, tenantId, DormantPosition.ROLE_OWNER, roleId, principal))
            }
        }
        return ReferenceAccessReads(
            RecordEffectiveRoles(accessRecords, objectStore, requests),
            RecordPlannedAccess(accessRecords, objectStore, requests),
            RoleResponsibilities(objectStore, owners),
        )
    }

    private fun identityBindings(lookupKeys: LookupKeyProvider): IdentityBindings {
        val directory = RecordIdentityDirectory(identityRecords, relations)
        return IdentityBindings(
            identityRecords, directory, RecordPrincipalIdentity(identityRecords, directory, lookupKeys),
            RecordDormancy(
                identityRecords, lookupKeys, directory, { catalog.relation(it) }, typeRegistry.markings::portAccess,
            ),
            RecordAssignmentRevision(identityRecords),
        )
    }

    private data class IdentityBindings(
        val records: PostgresRecordStore,
        val directory: RecordIdentityDirectory,
        val principals: RecordPrincipalIdentity,
        val dormancy: RecordDormancy,
        val assignmentRevision: RecordAssignmentRevision,
    )

    /** Umsetzung von `BackgroundWorkPort` für die Neuberechnung; [RecalculationRunner.claim] und `process` einzeln. */
    val recalculation = RecalculationRunner(
        unitOfWork, tenants, jobs, objectStore, stands, objects, clock, counters,
        modelRights, claimSize, leaseDuration, relations = relations,
        guard = protectedMutations?.guardForRecalculation,
        evaluation = policySources.evaluation,
        observability = engineObservability,
    )

    /** [close] mit der Frist [ProcessWorker.SHUTDOWN_TIMEOUT]. */
    override fun close() {
        close(ProcessWorker.SHUTDOWN_TIMEOUT)
    }

    /**
     * Schaltet ab (SPEC-428 Nr. 7): Ab dem Aufruf übernimmt kein Worker aus [processWorker] mehr einen Schritt, der
     * Brokereingang nimmt keine Zustellung mehr an, der Archivtransport beginnt keine Lieferung mehr, und jede andere
     * Hintergrundarbeit weist neue Aufrufe ab, ausgenommen [recalculation] beim direkten Aufruf. Auf laufende
     * Aufrufe der Prozess-Worker wartet er zusammen höchstens [timeout] (0 oder mehr) und nennt die Zahl derer, die noch
     * laufen. Danach schreibt der Prozesskern nichts mehr fest. Zuletzt enden Archivtransport, Brokerrollen, die
     * Momentwerte angehaltener Arbeiten und der Vorrat der Verbindungen.
     *
     * Ein weiterer Aufruf hat keine Wirkung, wartet nicht und liefert 0, auch während der erste noch wartet. Seine 0 sagt
     * nichts über laufende Aufrufe; deren Zahl und das Ende der Komposition nennt allein der erste.
     *
     * Scheitert das Ende eines Teils, enden die übrigen trotzdem; danach wirft [close] den ersten Fehler, die weiteren
     * hängen an ihm als `suppressed`. Eine Unterbrechung des aufrufenden Fadens beendet allein das Warten; sein
     * Unterbrechungszeichen bleibt gesetzt.
     *
     * Grenze: [timeout] begrenzt allein das Warten auf die Prozess-Worker; das Ende von Archivtransport und Brokerrollen
     * begrenzt es nicht. Die übrigen Worker beendet der Aufrufer vorher: Einen laufenden Aufruf von ihnen hält [close]
     * weder an noch zählt es ihn.
     */
    fun close(timeout: Duration): Int {
        val before = lifecycle.getAndUpdate { if (it == LifecycleState.CLOSED) it else LifecycleState.SHUTTING_DOWN }
        if (before == LifecycleState.SHUTTING_DOWN || before == LifecycleState.CLOSED) return 0
        var running = 0
        closeAll(listOf(
            { brokerReception?.stopAccepting() },
            { activeArchive?.transport?.stopAccepting() },
            { running = closeWithin(timeout, System::nanoTime, processWorkers.map { it::close }) },
            { lifecycle.set(LifecycleState.CLOSED) },
            { activeArchive?.transport?.close() },
            { brokerReception?.close() },
            { workerBinding.close() },
            { moduleRegistry.close() },
            { pool.close() },
        ))
        return running
    }

    /** Worker dieses Replikats; gestartet wird er vom Aufrufer. */
    fun worker(
        threads: Int = RecalculationWorker.RECALCULATION_WORKER_THREADS,
        idleWait: Duration = RecalculationWorker.RECALCULATION_IDLE_WAIT,
    ): RecalculationWorker = workerBinding.bind(RecalculationWorker(
        recalculation.admittedWhen(initialized), threads, idleWait, ruleActivation, recalculationCatchup, eventCausesCleanupInterval,
        eventProcessing,
    ))

    /** Worker der Prozessinstanzen dieses Replikats; gestartet wird er vom Aufrufer, beendet spätestens von [close]. */
    fun processWorker(idleWait: Duration = Duration.ofMillis(50)): ProcessWorker =
        workerBinding.bind(ProcessWorker(
            processes, idleWait, withAdapter = processExecution != null, cleanupInterval = eventCausesCleanupInterval,
            threads = processWorkerThreads,
        )).also { processWorkers += it }

    /** Abgleich und Ausführung der Läufe mit [pseudonymKeys] (SPEC-236 Nr. 4 und SPEC-241 Nr. 2). */
    val pseudonymizationWork: BackgroundWorkPort? = pseudonymKeys?.let { keys ->
        PseudonymKeyWork(
            unitOfWork, tenants, counters, securityRecords, typeRegistry.snapshots, keys, audit, clock,
            initialized, pseudonymKeyCheckInterval, objects = objectStore, batchSize = pseudonymRekeyBatchSize,
            vault = pseudonymVault, observability = engineObservability,
        )
    }

    /** Worker von [pseudonymizationWork] für dieses Replikat; gestartet wird er vom Aufrufer. */
    fun pseudonymizationWorker(idleWait: Duration = Duration.ofSeconds(1)): PseudonymizationRunWorker? =
        pseudonymizationWork?.let { workerBinding.bind(PseudonymizationRunWorker(it, idleWait)) }

    private val markLedger = RecordDurableMarkLedger(identityRecords)
    val durableMarkLedger: DurableMarkLedger = markLedger

    private val activeArchive = if (archiveSettings.disabled) null else ActiveArchive(
        checkNotNull(identityDeletionArchive), checkNotNull(identityMarkArchive), unitOfWork, tenants, moduleRegistry,
        objectStore, objects, counters, mutationParticipants, typeRegistry, identityRecords, standCauses,
        provisioningRecords, markLedger, audit, clock, archiveObservability,
    )

    private val archiveState = ArchiveState(
        unitOfWork, engineRecords, audit, { StoredAuditVerifier.requireInstallationBinding(auditChain, it) },
        effectiveId, clock, archiveObservability,
    )

    /** Schritte mit Restore-Angabe; der Signierer der Prüfpunkte ist dann gebunden. */
    private val restoreInitialization by lazy {
        val keys = checkNotNull(auditKeys)
        val recovery = StoredAuditRecovery(
            unitOfWork, auditChain, tenants, audit, keys, effectiveId, clock, archiveObservability,
        )
        val verifier = StoredAuditVerifier(
            database.readOnlySnapshot(), auditChain, tenants, keys, effectiveId,
        ) { true }
        RestoreInitialization(unitOfWork, tenants, recovery, recovery::includesInstallation, verifier,
            archiveObservability, clock)
    }

    /** Prüfung jeder Audit-Kette nach dem Restore, die der Installation zuletzt; ohne Restore-Angabe `null`. */
    val auditVerification: List<ChainVerification>?

    /** Vollständiger ausstehender Archivbestand am Initialisierungseinstieg vor dem Hintergrundtransport. */
    val pendingArchiveEntries: Long

    /** Zustand der Ablage nach der Erfassung der Installationseinstellungen. */
    val archive: ArchiveReport
    val unapprovedAssignments: UnapprovedAssignments = RecordEffectiveRoles(accessRecords, objectStore)

    /** Umsetzung von `IamBackgroundWorkPort` für `PROVISIONING_ORDER` (SPEC-531). */
    private val orderProcessor = provisioningRecords?.let { records ->
        OrderProcessor(unitOfWork, records, objectStore, relations, targetBindings, clock, audit, tenants,
            counters, standCauses = standCauses, lookupKeys = identityLookupKeys, observability = engineObservability)
    }
    val provisioningWork: IamBackgroundWorkPort get() =
        orderProcessor?.admittedWhen(initialized) ?: missingProvisioning()

    /** Worker der Provisionierungsaufträge für alle Mandanten (`ALL_TENANTS`). */
    fun provisioningWorker() = workerBinding.bind(ProvisioningWorker(provisioningWork))

    init {
        try {
            val participants = buildList {
                add(engineParticipant)
                if ("open-iam-provisioning" in initializers) {
                    add(requireParticipantPorts(initializers.getValue("open-iam-provisioning"), listOf(
                        ProvisioningInitializationPorts.DURABLE_MARK_LEDGER.bind(durableMarkLedger),
                        ProvisioningInitializationPorts.IDENTITY_DIRECTORY.bind(directory),
                        ProvisioningInitializationPorts.UNAPPROVED_ASSIGNMENTS.bind(unapprovedAssignments),
                    )))
                }
                add(requireParticipantPorts(initializers.getValue("open-iam-access"), listOf(
                    AccessInitializationPorts.IDENTITY_DIRECTORY.bind(directory),
                    AccessInitializationPorts.ASSIGNMENT_REVISION.bind(assignmentRevision),
                    AccessInitializationPorts.DESIRED_STATE_PARTICIPANT.bind(assignmentUpdates),
                )))
                add(requireParticipantPorts(initializers.getValue("open-iam-identity"), listOf(
                    IdentityInitializationPorts.MUTATION_GUARD.bind(identityGuard),
                    IdentityInitializationPorts.PRINCIPAL_IDENTITY.bind(boundIdentity.principals),
                    IdentityInitializationPorts.LOOKUP_KEY_PROVIDER.bind(identityLookupKeys),
                    IdentityInitializationPorts.DURABLE_MARK_ARCHIVE.bind(identityMarkArchive),
                    IdentityInitializationPorts.DESIRED_STATE_PARTICIPANT.bind(assignmentUpdates),
                )))
            }
            val restoreStep = restore?.let { notice ->
                RestoreStep(notice, restoreInitialization, participants.map { it.participant } + operatorBindings)
            }
            val prepared = activeArchive?.startup.initialize(moduleRegistry, participants, restoreStep,
                replayDeletions = activeArchive?.deletions?.let { it::apply },
                replayMarks = activeArchive?.marks,
                recordSettings = { archiveState.record(archiveDecision) },
            )
            archive = prepared.archive
            auditVerification = prepared.auditVerification
            pendingArchiveEntries = try {
                pendingArchiveCount(unitOfWork, tenants, objectStore::countPendingDeletions, markLedger::pendingCount)
            } catch (failure: TransactionFailed) {
                throw InitializationFailed(ErrorCode.PERSISTENCE_UNAVAILABLE).also { it.initCause(failure) }
            }
            moduleRegistry.start(prepared.registration) {
                processes.restoreExecutions()
                brokerReception?.start()
                lifecycle.set(LifecycleState.READY)
                activeArchive?.transport?.start()
            }
            publishRuntime(logic)
        } catch (failure: RuntimeException) {
            val result = writes.startFailure(failure, lifecycle.get() == LifecycleState.READY)
            close()
            throw result
        }
    }

    companion object {
        /** `INSTALLATION_ID` der Referenzanwendung (SPEC-354). */
        const val INSTALLATION_ID = "referenzanwendung"

        /** Befehle und Ereignistypen der gebundenen Module; Katalog, Regelstände und Broker lesen Pakete damit. */
        val PROZESS_DEKLARATIONEN: ProcessDeclarations = AssignmentGate.DECLARATIONS.copy(
            eventTypes = AssignmentGate.DECLARATIONS.eventTypes + listOf(
                "IdentityLifecycleChanged.v1", "ServiceIdentityResponsibilityLost.v1", "SourceRunHeld.v1",
            ).map { EventTypeDeclaration(it, declared = false) },
            commands = AssignmentGate.DECLARATIONS.commands + ObjectProcessRelationCommands.DECLARATIONS +
                ObjectProcessObjectCommands.DECLARATIONS,
        )

        /**
         * [PROZESS_DEKLARATIONEN] mit den Ereignistypen [types]; einen unzulässigen Namen weist
         * [DeklarierteEreignistypen] ab.
         */
        fun prozessDeklarationen(types: List<String>): ProcessDeclarations = PROZESS_DEKLARATIONEN.copy(
            eventTypes = PROZESS_DEKLARATIONEN.eventTypes + DeklarierteEreignistypen.of(types),
        )

        /** Registriert dieselben Referenztypen für den produktiven Speicher und seine Schemaableitung. */
        fun registry(
            additionalTypes: List<TypeModuleProvider> = emptyList(),
            additionalArtifact: String? = null,
        ): TypeRegistry = TypeRegistry.register(
            additionalArtifact, listOf(IdentityTypeModule(), ReferenceIdentityTypes) + additionalTypes,
        )

        private val LEGACY_REGISTRY = registry()

        /** Typ `identity` mit den Erweiterungen der Referenzanwendung: Präfix `x_`, keines Pflicht (SPEC-253 Nr. 8 c)). */
        val IDENTITY: SchemaSnapshot = checkNotNull(LEGACY_REGISTRY.snapshot("identity"))

        /** Berechtigung `iam-admin` legt Identitäten an, ändert und liest sie und übergibt und aktiviert Regelpakete. */
        val GRANTS = listOf("object.create", "object.update", "object.read").map { Grant("iam-admin", it, "identity") } +
            listOf("rulepackage.submit", "rulepackage.activate").map { Grant("iam-admin", it, typeId = null) }

        /** Beispielmodell zur Signatur durch den Betreiber. Start und Aktivierung sind getrennt (SPEC-384 Nr. 7). */
        fun zugangsmodell(): ByteArray =
            checkNotNull(Basiskomposition::class.java.getResource("/regelpakete/zugang.json")).readBytes()

        /** Regelpaket der Referenzanwendung: `x_display_name` aus `x_given_name` und `x_family_name` (`regelpakete/`). */
        fun anzeigename(): ByteArray =
            checkNotNull(Basiskomposition::class.java.getResource("/regelpakete/anzeigename.json")).readBytes()

        /**
         * Stand 1.1.0 desselben Pakets: dazu die Regel `DECIDE` `in_berichte` und die Prozesse `rolle_bei_anlage` und
         * `rolle_bei_aenderung`, die der Identität der Abteilung `berichte` die Rolle [ROLLE_BERICHTE] zuweisen und sie
         * nach einer Änderung wieder entziehen.
         */
        fun anzeigenameMitRolle(): ByteArray =
            checkNotNull(Basiskomposition::class.java.getResource("/regelpakete/anzeigename-1.1.0.json")).readBytes()

        /** Kennung der Rolle, die das Paket [anzeigenameMitRolle] zuweist; die Anwendung legt sie je Mandant an. */
        val ROLLE_BERICHTE: UUID = UUID.fromString("3f6d2c1a-7b4e-4c2a-9e8f-1a2b3c4d5e6f")

        /** Benutzerattribut des Ziels `keycloak`, das das Kennzeichen der Anlage trägt; das User Profile des Realms deklariert es. */
        const val OWNERSHIP_MARKER = "openiam_owner"

        /** Berechtigung, die die Abbildung des Ziels `keycloak` auf die Realm-Rolle `viewer` führt. */
        const val REPORTS_READ = "reports.read"

        /** Berechtigung, die die Abbildung des Ziels `keycloak` auf die Client-Rolle `reader` von `reports-app` und die Gruppe `/berichte` führt. */
        const val REPORTS_TEAM = "reports.team"

        /**
         * Ziel `keycloak` der Referenzanwendung im Mandanten [tenantId]: Realm `openiam-ziel`, Abgleich über `username` aus `email`, ein Konto
         * allein mit Zuordnung (`ENTITLED`), Positivliste die Realm-Rolle `viewer`, die Client-Rolle `reader` des Clients
         * `reports-app` und die Gruppe `/berichte`. Den Wert der übernommenen Referenz liefert der `SecretProvider`
         * der Komposition. Vertrauensanker,
         * Zeitgrenzen und Rückrufprüfung gehen an den Connector; das Schreibbudget der Provisionierung übernimmt
         * [timeouts]. Die Komposition prüft den Zugang vor der Verwendung anhand der angenommenen Betreiberbindung.
         * Ziele mehrerer Mandanten verwenden getrennte installationsweit eindeutige [targetId].
         */
        fun keycloak(
            tenantId: TenantId,
            endpoint: Endpoint,
            trustAnchors: KeyStore? = null,
            timeouts: TargetTimeouts = TargetTimeouts(),
            revocation: RevocationCheck = RevocationCheck.REQUIRE,
            targetId: String = KEYCLOAK_TARGET_ID,
            bindingId: String = targetId,
        ) = ZielKonfiguration(requiresSecrets = true) { secrets ->
            keycloakBinding(tenantId, endpoint, targetId, bindingId,
                KeycloakTarget(secrets, trustAnchors, timeouts, revocation))
        }

        /** Betreiberangaben zum Referenzziel für die explizite Übernahme. */
        fun keycloakOperatorBinding(
            tenantId: TenantId,
            endpoint: Endpoint,
            secret: SecretRef = KEYCLOAK_SECRET,
            targetId: String = KEYCLOAK_TARGET_ID,
            bindingId: String = targetId,
        ): OperatorBinding = OperatorBinding(
            tenantId, bindingId, BindingKind.TARGET, "keycloak", targetId = targetId,
            endpoints = listOf(BindingEndpoint(endpoint.scheme, endpoint.host, endpoint.port)),
            secretRefs = listOf(secret),
        )

        /** Bindet die Konfigurationen an den Provider und prüft Ziel- und Bindungskennungen. */
        fun binden(targets: List<ZielKonfiguration>, secrets: SecretProvider?): List<ProvisioningTargetBinding> =
            binden(targets, secrets, provisioningEnabled = true)

        private fun binden(
            targets: List<ZielKonfiguration>, secrets: SecretProvider?, provisioningEnabled: Boolean,
        ): List<ProvisioningTargetBinding> {
            if (!provisioningEnabled && targets.isNotEmpty()) {
                throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = "targets")
            }
            if (secrets == null && targets.any { it.requiresSecrets }) throw BlfException(ErrorCode.PORT_NOT_CONFIGURED)
            val configured = targets.map { it.bind(secrets ?: NO_SECRETS) }
            if (configured.any { !validTarget(it) } || configured.map { it.targetId }.toSet().size != configured.size) {
                throw BlfException(ErrorCode.CONNECTOR_CONFIGURATION_INVALID)
            }
            configured.forEach(::checkCorrelation)
            return configured
        }

        private fun validTarget(target: ProvisioningTargetBinding): Boolean = target.targetId.isNotBlank() &&
            BINDING_ID.matches(target.access.bindingId) && target.access.secretRefs.isEmpty() &&
            target.access.endpoints.isNotEmpty() && target.access.endpoints.all {
                it.scheme.isNotBlank() && it.host.isNotBlank() && it.port in 1..MAX_PORT
            }

        private fun checkCorrelation(binding: ProvisioningTargetBinding) {
            for (mapping in binding.mapping.objects) {
                val source = IDENTITY.propertyDefinitions.singleOrNull {
                    mapping.sourceTypeId == IDENTITY.typeId && it.attributeId == mapping.correlation.sourceAttributeId
                }
                if (source == null || source.dataType !in scalarCorrelationTypes ||
                    source.pseudonymization != Pseudonymization.NONE
                ) {
                    throw BlfException(ErrorCode.CONNECTOR_CONFIGURATION_INVALID, "correlation.sourceAttributeId")
                }
            }
        }

        private val scalarCorrelationTypes = setOf(
            DataType.TEXT, DataType.BOOLEAN, DataType.INTEGER, DataType.UUID, DataType.ENUM,
        )

        private val BINDING_ID = Regex("[A-Za-z0-9_-]{1,64}")
        private const val MAX_PORT = 65_535

        private val NO_SECRETS = SecretProvider { error("kein SecretProvider angebunden") }

        private fun keycloakBinding(
            tenantId: TenantId,
            endpoint: Endpoint,
            targetId: String,
            bindingId: String,
            target: KeycloakTarget,
        ) = ProvisioningTargetBinding(
                tenantId = tenantId,
                targetId = targetId,
                mappingVersion = 1,
                mapping = TargetMapping(
                    scope = mapOf("realm" to listOf("openiam-ziel")),
                    objects = listOf(
                        ObjectMapping(
                            "identity",
                            "user",
                            AccountRule(AccountRule.Mode.ENTITLED),
                            Correlation("username", "x_email"),
                            ownershipMarker = OWNERSHIP_MARKER,
                        ),
                    ),
                    entitlements = listOf(
                        EntitlementGrants(REPORTS_READ, listOf(TargetGrant("REALM_ROLE", "viewer"))),
                        EntitlementGrants(REPORTS_TEAM, listOf(TargetGrant("CLIENT_ROLE", "reader", "reports-app"), TargetGrant("GROUP", "/berichte"))),
                    ),
                    positiveList = listOf(
                        TargetGrant("REALM_ROLE", "viewer"),
                        TargetGrant("CLIENT_ROLE", "reader", "reports-app"),
                        TargetGrant("GROUP", "/berichte"),
                    ),
                ),
                access = TargetAccess(bindingId, listOf(endpoint), emptyList()),
                target = target,
                timeouts = target.timeouts,
            )

        /** Referenz der Zugangsdaten des Ziels `keycloak`; den Wert liefert der `SecretProvider` der Anwendung. */
        val KEYCLOAK_SECRET = SecretRef("referenzanwendung", "keycloak-ziel")
        private const val KEYCLOAK_TARGET_ID = "keycloak-ziel"

        /** Grundbestand des Durchstichs; der Schemaaufbau ergänzt Adapter- und Modultabellen vor dem Start. */
        fun schema(): String = checkNotNull(Basiskomposition::class.java.getResource("/schema/durchstich.sql")).readText()
    }
}

/** Nur die aktive Ablage bindet Verbindungsprüfung, Anwenden und Transport für dieselben beiden Ports. */
private class ActiveArchive(
    deletionArchive: PostgresArchive,
    markArchive: PostgresArchive,
    work: UnitOfWork,
    tenants: TenantRegistry,
    modules: ModuleRegistry,
    store: ObjectStore,
    objects: ObjectComponent,
    counters: CounterStore,
    participants: List<MutationParticipant>,
    registry: TypeRegistry,
    identityRecords: RecordStore,
    standCauses: StandCauseStore,
    provisioningRecords: RecordStore?,
    ledger: RecordDurableMarkLedger,
    audit: AuditWriter,
    clock: Clock,
    observer: ObservabilityPort?,
) {
    private val binding = ReplaySubjectBinding(work, tenants, store, counters, participants, registry.snapshots)
    val startup = IdentityArchiveStartup(
        deletionArchive, markArchive, work, tenants, modules::requireReplayBinding, binding::applicable,
    )
    val deletions = ArchiveDeletionReplay(deletionArchive, objects, modules, tenants, registry.snapshots, observer)
    private val source = SourceMarkArchiveReplay(
        work, markArchive, identityRecords, standCauses, tenants, counters, audit, clock, observer,
    )
    private val exemptions = provisioningRecords?.let {
        AccountExemptionArchiveReplay(work, markArchive, it, ledger, tenants, counters, audit, clock, observer)
    }

    /** Ohne Provisionierung bleiben die Vermerke der Ausnehmungen in der Ablage (SPEC-362 Nr. 6 d)). */
    val marks = MarkReplay(
        MarkCategory.entries.filter { it != MarkCategory.ACCOUNT_EXEMPTION || exemptions != null }.toSet(),
        { id, categories ->
            if (MarkCategory.ACCOUNT_EXEMPTION in categories) exemptions?.apply(id)
            source.apply(id)
        },
        { category ->
            observer?.log(LogEntry(LogLevel.INFO, clock.now(), "Archived marks without their module",
                mapOf("category" to category.name)))
        },
    )
    val transport = ArchiveTransport(
        work, tenants, DeletionArchiveDelivery(work, store, deletionArchive),
        MarkArchiveDelivery(work, tenants, ledger, markArchive), clock, observer,
    )
}

/** Die Quellenführung prüft, ob der Vorschlag den gespeicherten Wert beibehält. */
private fun PseudonymEqualityForms.forSourceManagedValues(guard: IdentityMutationGuard) =
    PseudonymValueEquality { tx, attribute, objectId, mode, stored, proposed ->
        if (guard.isSourceManaged(tx, attribute, objectId)) matches(tx, attribute, mode, stored, proposed)
        else null
    }

/**
 * Wahr, wenn ein Typ in [registry] `role_assignment` deklariert; der Bestandsaufbau ohne Registry führt die Relation.
 */
internal fun readsRoleAssignments(registry: TypeRegistry?): Boolean = registry == null ||
    registry.snapshots.any { type ->
    type.relationDefinitions.any { it.relationId == "role_assignment" }
}

/** Prüft die Profilbindungen der Basiswurzel vor dem ersten Verbindungsaufruf. */
internal fun requireBaseStartupPorts(
    registry: TypeRegistry,
    lookupKeysBound: Boolean,
    deletionArchiveBound: Boolean,
    markArchiveBound: Boolean,
    provisioningEnabled: Boolean = true,
    assignmentParticipantBound: Boolean = false,
    archiveEnabled: Boolean = true,
): Boolean {
    val identityRegistered = registry.snapshot("identity") != null
    if (!identityRegistered && registry.snapshot("role") != null) {
        throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "EffectiveRoleSource")
    }
    val registered = registry.snapshots.map { it.typeId }.toSet()
    requireProvisioningStart(registered, provisioningEnabled, assignmentParticipantBound)
    val requirements = IdentityInitializationPorts(archiveEnabled, "account" in registered).requiredPorts()
    if ("LookupKeyProvider" in requirements && !lookupKeysBound) {
        throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "LookupKeyProvider")
    }
    if (archiveEnabled && !deletionArchiveBound) {
        throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "DeletionLogArchive")
    }
    if ("DurableMarkArchive" in requirements && !markArchiveBound) {
        throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "DurableMarkArchive")
    }
    return identityRegistered
}

private fun CatalogView.sourceTypeOf(relationTypeId: String): String =
    checkNotNull(relation(relationTypeId)).sourceTypeId

private fun requirePseudonymizationStart(
    typeRegistry: TypeRegistry,
    pseudonymKeys: PseudonymKeyProvider?,
    pseudonymKeyCheckInterval: Duration,
    pseudonymRekeyBatchSize: Int,
) {
    val pseudonymized = typeRegistry.snapshots.any { type ->
        type.propertyDefinitions.any { it.pseudonymization != Pseudonymization.NONE }
    }
    if (pseudonymized && pseudonymKeys == null) {
        throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "PseudonymKeyProvider")
    }
    PseudonymKeyWork.validateInterval(pseudonymKeyCheckInterval)
    PseudonymKeyWork.validateBatchSize(pseudonymRekeyBatchSize)
}

private fun missingProvisioning(): Nothing =
    throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "open-iam-provisioning")

private fun requireProvisioningStart(registered: Set<String>, provisioningEnabled: Boolean, assignmentBound: Boolean) {
    if (provisioningEnabled && "DerivedEffectGuard" in ProvisioningInitializationPorts(registered).requiredPorts()) {
        throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "DerivedEffectGuard")
    }
    if (!provisioningEnabled && "account" in registered && !assignmentBound) {
        throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "DesiredStateParticipant")
    }
}

private object WorkAndRestoreSettings {
    fun validate(
        processWorkerThreads: Int,
        eventCausesCleanupBatchSize: Int,
        eventRetentionDays: Int,
        restore: RestoreNotice?,
        auditKeys: AuditKeyProvider?,
        eventCausesCleanupInterval: Duration,
    ) {
        ProcessWorker.validateThreads(processWorkerThreads)
        RuleActivationWork.validateGroupSize(eventCausesCleanupBatchSize)
        if (eventRetentionDays <= 0) {
            throw InitializationFailed(ErrorCode.EVENT_CONFIGURATION_INVALID, parameter = "EVENT_CAUSES_RETENTION")
        }
        if (restore != null && auditKeys == null) {
            throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = "AuditKeyProvider")
        }
        if (eventCausesCleanupInterval < Duration.ofSeconds(1)) {
            throw BlfException(ErrorCode.EVENT_CONFIGURATION_INVALID, "EVENT_CAUSES_CLEANUP_INTERVAL")
        }
    }
}

private fun initializers(
    typeRegistry: TypeRegistry,
    resources: Set<String>,
    enginePorts: TypedInitializationParticipant,
    archiveDisabled: Boolean,
) = buildMap<String, TypedInitializationParticipant> {
    val registered = typeRegistry.snapshots.map { it.typeId }.toSet()
    put("blf-engine", enginePorts)
    if ("open-iam-provisioning" in resources) {
        put("open-iam-provisioning", ProvisioningInitializationPorts(registered))
    }
    put("open-iam-access", AccessInitializationPorts("account" in registered))
    put("open-iam-identity", IdentityInitializationPorts(!archiveDisabled, "account" in registered))
}
