package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.AllowlistPort
import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.RuleCatalogPort
import io.github.pt9912.openiam.blf.api.SchemaQueryPort
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.policy.Grant
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import io.github.pt9912.openiam.referenzanwendung.NoPolicyData
import io.github.pt9912.openiam.referenzanwendung.referenceModuleRegistry
import io.github.pt9912.openiam.referenzanwendung.registerForInitialization
import java.sql.Connection
import java.time.Instant

/**
 * Datenhaltung und Regelkatalog der Basiskomposition ohne ihre übrigen Teile, für Tests. Autorisierung und
 * Modulverzeichnis stellt der Ausschnitt selbst; eingetragen sind `blf-catalog`, `blf-engine` und die Artefakte der
 * Typen aus [registry]. [start] trägt sie ein und gibt danach die Bereitschaft frei.
 */
class KatalogAusschnitt(
    connections: () -> Connection,
    registry: TypeRegistry = Referenzwerte.registry(),
    grants: Collection<Grant> = PACKAGE_GRANTS,
    clock: Clock = Clock(Instant::now),
    legacyKeys: (TenantId) -> List<AllowlistEntry> = { emptyList() },
    persistence: PersistenceSettings = PersistenceSettings(),
    lease: (() -> Connection) -> () -> Connection = { it },
) : AutoCloseable {
    private val data = Datenhaltung(connections, persistence, lease, Basiskomposition.INSTALLATION_ID, clock)
    private val ruleCatalog = Regelkatalog(
        data, PostgresRecordStore(Datenhaltung::class.java.classLoader, listOf("blf-catalog")),
        DefaultAuthorizationStep(data.tenants, GrantPolicy(grants), NoPolicyData, clock), registry, registry.snapshots,
        PostgresRecalculationStore(), legacyKeys, CorrelationIdForm(), EngineLimits().maxDepth,
        modelCompiler = null, activation = null,
    )
    private val modules = referenceModuleRegistry(data.writes, registry, RESOURCES, emptyMap(), emptyMap())
    val unitOfWork: UnitOfWork = data.writes
    val tenants: TenantRegistry = data.tenants
    val auditChain: AuditChainStore = data.auditChain
    val allowlistPort: AllowlistPort = ruleCatalog.allowlistPort
    val rules: RuleCatalogPort = ruleCatalog.catalog
    val schemaQueries: SchemaQueryPort = ruleCatalog.schemaQueries

    /** Ein gescheiterter Start schließt den Ausschnitt. */
    fun start(): KatalogAusschnitt {
        try {
            modules.start(modules.registerForInitialization(emptyList())) { data.release() }
        } catch (failure: RuntimeException) {
            val result = data.startFailure(failure)
            close()
            throw result
        }
        return this
    }

    override fun close() {
        if (!data.shutDown()) return
        closeAll(listOf({ data.ended() }, { modules.close() }, { data.close() }))
    }

    companion object {
        private val RESOURCES = listOf("blf-catalog", "blf-engine")

        /** `iam-admin` übergibt und aktiviert Regelpakete. */
        val PACKAGE_GRANTS =
            listOf("rulepackage.submit", "rulepackage.activate").map { Grant("iam-admin", it, typeId = null) }
    }
}
