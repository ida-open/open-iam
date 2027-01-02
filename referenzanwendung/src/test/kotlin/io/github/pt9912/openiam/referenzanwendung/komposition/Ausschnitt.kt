package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.model.CorrelationIdForm
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPolicyDataSource
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.policy.TenantModelPolicy
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.pseudonym.ReadableEqualityForms
import io.github.pt9912.openiam.referenzanwendung.komposition.Datenhaltung
import io.github.pt9912.openiam.referenzanwendung.komposition.Objektspeicher
import io.github.pt9912.openiam.referenzanwendung.komposition.Referenzwerte
import io.github.pt9912.openiam.referenzanwendung.komposition.Regelkatalog
import io.github.pt9912.openiam.referenzanwendung.komposition.WorkerBinding
import io.github.pt9912.openiam.referenzanwendung.komposition.closeAll

/** Ein Teil, das ein [Ausschnitt] über Datenhaltung und Regelkatalog hinaus startet. */
abstract class Ausschnittteil {
    /** Baut das Teil mit demselben Baustein wie die volle Anwendung und legt seine Ports unter dessen Schlüssel ab. */
    internal abstract fun build(kern: Ausschnittkern, teile: Teile)

    /** Läuft nach der Freigabe der Bereitschaft. */
    internal open fun started() {}
}

/** Was jedes Teil eines Ausschnitts vorfindet. [model] steht allein mit [Grundlage.tenantModel]. */
internal class Ausschnittkern(
    val basis: Grundlage,
    val data: Datenhaltung,
    val speicher: Objektspeicher,
    val jobs: PostgresRecalculationStore,
    val katalog: Regelkatalog,
    val authorization: AuthorizationStep,
    val workers: WorkerBinding,
    val model: TenantModelPolicy?,
)

/**
 * Schmaler Start für Tests: Datenhaltung und Regelkatalog der Basiskomposition und dazu [gewaehlt], sonst nichts.
 * Autorisierung, Start mit Fehlerweg und Abschaltfolge liegen hier für jedes Teil. Eingetragen sind `blf-catalog`,
 * `blf-engine` und die Artefakte der Typen. [start] trägt sie ein und gibt danach die Bereitschaft frei.
 */
class Ausschnitt(private val basis: Grundlage, private vararg val gewaehlt: Ausschnittteil) : Aufbau {
    private val registry = basis.registry ?: Referenzwerte.registry()
    private val data = Datenhaltung(basis.connections, basis.persistence, basis.lease, INSTALLATION_ID, basis.clock)
    private val jobs = PostgresRecalculationStore()
    private val model = if (basis.tenantModel) TenantModelPolicy(
        { catalog }, registry::snapshot, { tx, scope, ref -> catalog.modelCandidate(tx, scope, ref) },
        registry.snapshots, basis.limits.maxValueBytes,
    ) { tenant -> catalog.removeTenantModel(tenant, data.tenants) } else null
    private val authorization = model?.let(::modelAuthorization) ?: DefaultAuthorizationStep(
        data.tenants, basis.policy ?: GrantPolicy(basis.grants), ReadableEqualityForms(NoPolicyData, basis.pseudonymKeys),
        basis.clock,
    )
    private val katalog = Regelkatalog(
        data, PostgresRecordStore(Datenhaltung::class.java.classLoader, listOf("blf-catalog")), authorization, registry,
        basis.registry?.snapshots ?: listOf(checkNotNull(registry.snapshot("identity"))), jobs, basis.legacyKeys,
        CorrelationIdForm(), basis.limits.maxDepth, modelCompiler = model, activation = null,
    )
    private val catalog: RulePackageCatalog get() = katalog.catalog
    private val modules = referenceModuleRegistry(data.writes, registry, RESOURCES, emptyMap(), emptyMap())
    private val workers = WorkerBinding(basis.observability, basis.clock) { error("Ende der JVM mit Status $it") }
    private val teile = Teile().apply {
        add(DATENHALTUNG) { Datenports(data.writes, data.tenants, data.auditChain) }
        add(REGELKATALOG) { Katalogports(katalog.allowlistPort, katalog.catalog, katalog.schemaQueries) }
        val kern = Ausschnittkern(basis, data, Objektspeicher(basis.registry), jobs, katalog, authorization, workers, model)
        gewaehlt.forEach { it.build(kern, this) }
    }

    override fun <T : Any> get(teil: Teil<T>): T = teile.get(teil)

    /** Ein gescheiterter Start schließt den Ausschnitt. */
    fun start(): Ausschnitt {
        try {
            modules.start(modules.registerForInitialization(emptyList())) { data.release() }
            gewaehlt.forEach { it.started() }
        } catch (failure: RuntimeException) {
            val result = data.startFailure(failure)
            close()
            throw result
        }
        return this
    }

    override fun close() {
        if (!data.shutDown()) return
        closeAll(listOf({ data.ended() }, { workers.close() }, { modules.close() }, { data.close() }))
    }

    /** Autorisierung mit dem Mandantenmodell in einer Installation ohne Identität, wie in [BlfModelComposition]. */
    private fun modelAuthorization(policy: TenantModelPolicy): AuthorizationStep {
        val deciding = object : PolicyPort by policy {
            override fun decide(view: PolicyReadView, request: PolicyRequest) = policy.decideForAuthorization(view, request)
        }
        val source = ReadableEqualityForms(PostgresPolicyDataSource(registry.snapshots), basis.pseudonymKeys)
        return IdentityFreeAuthorization(DefaultAuthorizationStep(data.tenants, deciding, source, data.clock), data.clock)
    }

    companion object {
        /** Installation jedes Ausschnitts, gleich der Vorgabe der vollen Anwendung. */
        const val INSTALLATION_ID = Basiskomposition.INSTALLATION_ID
        private val RESOURCES = listOf("blf-catalog", "blf-engine")
    }
}

/** Freigabe für einen [Ausschnitt]; die Vorgaben von [Freigabe] nennen die Deklarationen der vollen Anwendung. */
fun ausschnittFreigabe() = Freigabe(Ausschnitt.INSTALLATION_ID, ProcessDeclarations(emptyList()))
