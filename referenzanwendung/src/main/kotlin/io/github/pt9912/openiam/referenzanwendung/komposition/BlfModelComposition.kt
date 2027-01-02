package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.referenzanwendung.komposition.WorkerBinding
import io.github.pt9912.openiam.referenzanwendung.komposition.admittedWhen
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.ModuleWriteSession
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresModuleUseStore
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditPrincipalLink
import io.github.pt9912.openiam.blf.api.AuditedAuthorizationRejection
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BackgroundWorkPort
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BusinessLogicRuntime
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.SchemaQueryPort
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.ActivationJobAccess
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.catalog.TenantAllowlist
import io.github.pt9912.openiam.blf.catalog.snapshot.SchemaQuery
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.AttributeSelection
import io.github.pt9912.openiam.blf.engine.DependencyAnalysis
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.engine.EventProcessing
import io.github.pt9912.openiam.blf.engine.ModelRecalculationRights
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.ObjectValidations
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.engine.RecalculationRights
import io.github.pt9912.openiam.blf.engine.RecalculationRightsSource
import io.github.pt9912.openiam.blf.engine.RecalculationRunner
import io.github.pt9912.openiam.blf.engine.RecalculationScheduler
import io.github.pt9912.openiam.blf.engine.RuleActivationWork
import io.github.pt9912.openiam.blf.engine.RuleRuntime
import io.github.pt9912.openiam.blf.engine.RuleStands
import io.github.pt9912.openiam.blf.engine.adapter.driving.RecalculationWorker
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
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.TenantModelPolicy
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.security.pseudonym.ReadableEqualityForms
import java.sql.Connection
import java.time.Instant
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Eigenständiger BLF-Einstieg mit Modellkatalog und einer Registrierung ohne IAM-Identitätstyp.
 * [correlationIdTokenMaxLength] nimmt `CORRELATION_ID_TOKEN_MAX_LENGTH` entgegen (SPEC-494).
 * Ohne Angabe gilt die UUID-Form.
 * Nach einem `VirtualMachineError` in einem ihrer Worker ruft die Komposition [endJvm] mit Status 1. Ohne Angabe endet
 * die JVM mit `Runtime.halt` ohne Shutdown-Hooks (SPEC-486 Nr. 5 a)).
 */
class BlfModelComposition(
    connections: () -> Connection,
    val installationId: String,
    val persistence: PersistenceSettings = PersistenceSettings(),
    lease: (() -> Connection) -> () -> Connection = { it },
    workerCatalog: (CatalogView) -> CatalogView = { it },
    eventCausesCleanupBatchSize: Int = RuleActivationWork.DEFAULT_GROUP_SIZE,
    correlationIdTokenMaxLength: String? = null,
    val engineLimits: EngineLimits = EngineLimits(),
    engineObservability: ObservabilityPort? = null,
    endJvm: (Int) -> Unit = Runtime.getRuntime()::halt,
    clock: Clock = Clock(Instant::now),
) : AutoCloseable {
    init {
        RuleActivationWork.validateGroupSize(eventCausesCleanupBatchSize)
    }

    private val correlationIds = CorrelationIdForm(correlationIdTokenMaxLength)

    private val pool = PostgresConnectionPool(connections, persistence)
    private val connectionsForWork = lease(pool)
    private val database = PostgresUnitOfWork(connectionsForWork)
    private val writes = ModuleWriteSession(database, PostgresModuleUseStore(connections))
    val unitOfWork: UnitOfWork = writes
    private val policyReads = database.rightsSnapshot()
    val tenants = PostgresTenantRegistry()
    val auditChain = PostgresAuditChainStore(installationId)
    private val initialized = AtomicBoolean()
    private val records = PostgresRecordStore(javaClass.classLoader, MODULES)
    val moduleRegistry = referenceModuleRegistry(writes, REGISTRY, MODULES, emptyMap(), emptyMap())
    private val store = PostgresRegisteredObjectStore(REGISTRY.snapshots)
    private val counters = PostgresCounterStore()
    private val jobs = PostgresRecalculationStore()
    private val relations = PostgresRelationStore(REGISTRY.snapshots)
    private val outbox = PostgresOutboxStore()
    private val audit = ChainedAuditWriter(PostgresAuditLog(installationId), installationId, clock)
    val allowlist = TenantAllowlist(unitOfWork, records, tenants, audit, clock, installationId, ::ready)
    val policyData = ReadableEqualityForms(PostgresPolicyDataSource(REGISTRY.snapshots), null)
    val policy = TenantModelPolicy(
        { catalog }, REGISTRY::snapshot, ::modelCandidate, REGISTRY.snapshots, engineLimits.maxValueBytes,
    ) { tenant ->
        catalog.removeTenantModel(tenant, tenants)
    }
    private val authorizingPolicy = object : PolicyPort by policy {
        override fun decide(view: PolicyReadView, request: PolicyRequest) = policy.decideForAuthorization(view, request)
    }
    val authorization: AuthorizationStep = IdentityFreeAuthorization(
        DefaultAuthorizationStep(tenants, authorizingPolicy, policyData, clock), clock,
    )
    val catalog: RulePackageCatalog = RulePackageCatalog(
        unitOfWork, records, authorization, audit, REGISTRY.snapshots, null,
        clock, installationId, allowlist, counters, modelCompiler = policy,
        registry = REGISTRY, maxDepth = engineLimits.maxDepth,
        activationJobs = ActivationJobAccess(jobs::insertActivation, jobs::openActivations, jobs::updateActivation),
        correlationIds = correlationIds,
    )
    val schemaQueries: SchemaQueryPort = SchemaQuery(
        unitOfWork, authorization, { REGISTRY.takeIf { ready() } }, audit, counters,
        readUnitOfWork = policyReads, correlationIds = correlationIds,
    )
    val ruleActivation = RuleActivationWork(
        unitOfWork, tenants, jobs, store, catalog::activationStand, clock, counters, ::ready, audit,
        groupSize = eventCausesCleanupBatchSize,
        observability = engineObservability,
    )
    private val stands = RuleStands(
        workerCatalog(catalog), ProcessDeclarations(emptyList()), engineLimits, engineObservability, clock,
    )
    private val rights = RecalculationRightsSource { tx, tenant ->
        val (stand, attributes) = policy.activeReadReferences(tx, TransactionScope.Tenant(tenant))
            ?: throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        RecalculationRights(ModelRecalculationRights(stand, attributes), emptyMap())
    }
    private val pseudonymVault = PostgresPseudonymVault()
    val selection = AttributeSelection(
        unitOfWork, store, catalog, authorization, audit, counters, clock, ::ready, policyReads, correlationIds,
    )
    private val runtimeStands = RuleStands(
        catalog, ProcessDeclarations(emptyList()), engineLimits, engineObservability, clock,
    )
    val runtime: BusinessLogicRuntime = RuleRuntime(
        unitOfWork, catalog, runtimeStands, store, relations, authorization, audit, counters, clock, ::ready,
        DependencyAnalysis(
            unitOfWork, authorization, runtimeStands, audit, counters, clock, ::ready,
            policyReads, correlationIds,
        ),
        selection, policyReads, correlationIds,
    )
    val objects = ObjectComponent(
        unitOfWork, store, OutboxEventWriter(outbox), authorization, audit, catalog,
        emptyList(), clock, recalculation = RecalculationScheduler(
            stands, jobs, clock, trackOpenInputs = true, commandRights = rights, relations = relations,
        ),
        ledger = DefaultCommandLedger(PostgresCommandStore(), clock), counters = counters,
        relations = relations,
        relationAccess = REGISTRY.markings::portAccess,
        initialized = ::ready,
        deletionVault = pseudonymVault,
        readUnitOfWork = policyReads,
        correlationIds = correlationIds,
        versionProvenance = store,
        standCauses = PostgresStandCauseStore(store),
        validations = ObjectValidations(stands),
    )
    val recalculation = RecalculationRunner(
        unitOfWork, tenants, jobs, store, stands, objects, clock, counters, rights, provenanceOutbox = outbox,
        relations = relations,
        observability = engineObservability,
    )

    /** Ohne Prozesskern und Messaging-Adapter setzt die Arbeit allein `handledAt` (SPEC-440 Nr. 6 h)). */
    val eventProcessing: BackgroundWorkPort = EventProcessing(
        unitOfWork, tenants, counters, outbox, audit, clock, ::ready, brokerBound = false, waiting = null,
        groupSize = eventCausesCleanupBatchSize,
        observability = engineObservability,
    )

    private val workerBinding = WorkerBinding(engineObservability, clock, endJvm)

    /** Worker dieses Replikats; gestartet wird er vom Aufrufer. */
    fun worker(): RecalculationWorker = RecalculationWorker(
        recalculation.admittedWhen(::ready), activation = ruleActivation, events = eventProcessing,
    ).also { workerBinding.bind(it.errors) }

    @Synchronized
    override fun close() {
        initialized.set(false)
        workerBinding.use {
            pool.use { moduleRegistry.close() }
        }
    }

    private fun ready() = initialized.get() && !writes.lost

    private inline fun starting(work: () -> Unit) {
        check(!initialized.get())
        try {
            work()
        } catch (failure: RuntimeException) {
            val result = writes.startFailure(failure, initialized.get())
            moduleRegistry.close()
            throw result
        }
    }

    /** Ein leerer Mandant wird nach Installation des abgeleiteten Schemas registriert. */
    @Synchronized
    fun initialize(tenant: Tenant) {
        if (ready()) {
            unitOfWork.execute(TransactionScope.Installation) { tx -> tenants.insert(tx, tenant) }
            return
        }
        starting { firstTenant(tenant) }
    }

    private fun firstTenant(tenant: Tenant) {
        check(REGISTRY.snapshot("identity") == null)
        val registration = moduleRegistry.registerForInitialization(emptyList())
        moduleRegistry.start(registration) {
            unitOfWork.execute(TransactionScope.Installation) { tx -> tenants.insert(tx, tenant) }
            initialized.set(true)
        }
    }

    /** Bindet ein Replikat an den vorhandenen Mandanten, bevor seine Objektports freigegeben werden. */
    @Synchronized
    fun attach(tenantId: TenantId) = starting {
        database.readOnlySnapshot().execute(TransactionScope.Tenant(tenantId)) { tx ->
            val state = tenants.find(tx, tenantId, LockMode.NONE)?.state
            if (state == null || state == TenantState.DELETED) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        }
        val registration = moduleRegistry.registerForInitialization(emptyList())
        moduleRegistry.start(registration) {
            initialized.set(true)
        }
    }

    private fun modelCandidate(tx: Transaction, scope: TransactionScope, ref: PackageRef) =
        catalog.modelCandidate(tx, scope, ref)

    companion object {
        const val TYPE = "blf_messperson"
        private val MODULES = listOf("blf-catalog", "blf-engine")
        private val REGISTRY = TypeRegistry.register("referenzanwendung", listOf(NeutralTypes))
        val snapshot = checkNotNull(REGISTRY.snapshot(TYPE))

        /** Zuordnung der Modultabellen dieses Einstiegs für den Nachweis der Bereitstellung. */
        internal fun moduleInventory() = referenceModuleInventory(REGISTRY, MODULES)

        fun schema() = PostgresSchema.derive(REGISTRY.snapshots, BlfModelComposition::class.java.classLoader, MODULES)
    }
}

internal class IdentityFreeAuthorization(
    private val authorization: AuthorizationStep,
    private val clock: Clock,
) : AuthorizationStep by authorization {
    override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode) =
        authorization.resolve(tx, context, lock).also { caller ->
            val identity = context.identityId ?: return@also
            val claimed = try {
                UUID.fromString(identity).takeIf { it.toString() == identity }
            } catch (_: IllegalArgumentException) {
                null
            }
            val code = ErrorCode.IDENTITY_CONTEXT_MISMATCH
            throw AuditedAuthorizationRejection(code, AuditEventDraft(
                tenantId = caller.tenantId, auditId = UUID.randomUUID(),
                actor = Actor(caller.principal.issuer, caller.principal.principalId), action = "IDENTITY_CONTEXT_REJECTED",
                objectRef = ObjectRef("TENANT", null, caller.tenantId.value, null),
                occurredAt = clock.now(), correlationId = caller.call.correlationId, outcome = "REJECTED",
                reasonCode = code.name, principalLink = AuditPrincipalLink.ContextRejected(claimed),
            ))
        }
}

private object NeutralTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(NeutralPerson::class.java)
}

@ObjectType(id = BlfModelComposition.TYPE)
private data class NeutralPerson(
    @Indexed val x_given_name: String?,
    val x_family_name: String?,
    val x_email: String?,
    @Calculated val x_display_name: String?,
)
