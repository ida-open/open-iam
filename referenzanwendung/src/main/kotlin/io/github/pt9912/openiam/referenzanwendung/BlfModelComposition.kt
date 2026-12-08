package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.catalog.TenantAllowlist
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditChainStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresOutboxStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.policy.TenantModelPolicy
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import java.sql.Connection
import java.time.Instant
import java.util.concurrent.atomic.AtomicBoolean

/** Eigenständiger BLF-Einstieg mit echtem Modellkatalog und einer Registrierung ohne IAM-Identitätstyp. */
class BlfModelComposition(
    connections: () -> Connection,
    val installationId: String,
    clock: Clock = Clock(Instant::now),
) {
    val unitOfWork = PostgresUnitOfWork(connections)
    val tenants = PostgresTenantRegistry()
    val auditChain = PostgresAuditChainStore(installationId)
    private val initialized = AtomicBoolean()
    private val records = PostgresRecordStore(javaClass.classLoader, MODULES)
    private val store = PostgresRegisteredObjectStore(REGISTRY.snapshots)
    private val counters = PostgresCounterStore()
    private val audit = ChainedAuditWriter(PostgresAuditLog(installationId), installationId, clock)
    val allowlist = TenantAllowlist(unitOfWork, records, tenants, audit, clock, initialized::get)
    val policyData = BlfObjectPolicyData(store)
    val policy = TenantModelPolicy({ catalog }, REGISTRY::snapshot, ::modelCandidate)
    val authorization: AuthorizationStep = IdentityFreeAuthorization(
        DefaultAuthorizationStep(tenants, policy, policyData, clock),
    )
    val catalog: RulePackageCatalog = RulePackageCatalog(
        unitOfWork, records, authorization, audit, listOf(snapshot), ProcessDeclarations(emptyList()),
        clock, installationId, allowlist, counters, modelCompiler = policy,
    )
    val objects = ObjectComponent(
        unitOfWork, store, OutboxEventWriter(PostgresOutboxStore()), authorization, audit, catalog,
        emptyList(), clock, ledger = DefaultCommandLedger(PostgresCommandStore(), clock), counters = counters,
        modelAttributeChecks = true,
    )

    /** Ein leerer Mandant wird nach Installation des abgeleiteten Schemas registriert. */
    fun initialize(tenant: Tenant) {
        check(REGISTRY.snapshot("identity") == null)
        unitOfWork.execute(TransactionScope.Installation) { tx -> tenants.insert(tx, tenant) }
        initialized.set(true)
    }

    private fun modelCandidate(tx: Transaction, scope: TransactionScope, ref: io.github.pt9912.openiam.blf.api.PackageRef) =
        catalog.modelCandidate(tx, scope, ref)

    companion object {
        const val TYPE = "blf_messperson"
        private val MODULES = listOf("blf-catalog")
        private val REGISTRY = TypeRegistry.register(listOf(NeutralTypes))
        val snapshot = checkNotNull(REGISTRY.snapshot(TYPE))

        fun schema() = PostgresSchema.derive(REGISTRY.snapshots, BlfModelComposition::class.java.classLoader, MODULES)
    }
}

private class IdentityFreeAuthorization(private val authorization: AuthorizationStep) : AuthorizationStep by authorization {
    override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode) =
        authorization.resolve(tx, context, lock).also {
            if (context.identityId != null) throw BlfException(ErrorCode.IDENTITY_CONTEXT_MISMATCH)
        }
}

private object NeutralTypes : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(NeutralPerson::class.java)
}

@ObjectType(id = BlfModelComposition.TYPE)
private data class NeutralPerson(
    val x_given_name: String?,
    val x_family_name: String?,
    val x_email: String?,
    @Calculated val x_display_name: String?,
)
