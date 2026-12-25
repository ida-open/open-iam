package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.Decimal
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyModelCompiler
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.Relation
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.catalog.RulePackageCatalog
import io.github.pt9912.openiam.blf.catalog.TenantAllowlist
import io.github.pt9912.openiam.blf.catalog.snapshot.SchemaQuery
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.policy.TenantModelPolicy
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.blf.testing.memory.MemoryCommandStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryDeterminations
import io.github.pt9912.openiam.blf.testing.memory.MemoryObjectStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryOutboxStore
import io.github.pt9912.openiam.blf.testing.memory.MemoryPolicyData
import io.github.pt9912.openiam.blf.testing.memory.MemoryRelationStore
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * Modellkatalog über der Datenhaltung im Speicher ([SatzWelt]): `RulePackageCatalog` mit `TenantModelPolicy` als
 * Compiler und Quelle der Entscheidungen, die Freigeberliste `TenantAllowlist`, der Schemaport `SchemaQuery` und der
 * Objektport `ObjectComponent` mit einem Relationsspeicher; [put] legt Objekte und Relationen an. Autorisiert wird
 * über `DefaultAuthorizationStep` mit `decideForAuthorization` der Policy; einen Kontext mit Identität weist
 * [OhneIdentitaet] ohne Audit mit `IDENTITY_CONTEXT_MISMATCH` ab. Ports mit Vertragsfällen kommen aus den
 * Test-Fixtures; ein Anhängen an die Kette, das [scheitertAuditBei] trifft, scheitert mit dessen Fehler. Jeder Fall
 * bekommt mit [tenant] einen eigenen aktiven Mandanten. Der Katalog fragt den Compiler über einen Vertreter, dessen
 * `check` mit [inhaltsfehlerBeiCheck] andere `contentErrors` nennt und dessen `checkCandidate` mit
 * [scheitertCheckCandidate] scheitert; sein `get` auf einer Tabelle scheitert mit [scheitertLesenBei].
 */
internal class ModellWelt {
    val now: Instant = Instant.parse("2099-01-01T00:00:00Z")
    val clock = Clock { now }
    val welt = SatzWelt(KatalogWelt.INSTALLATION, clock)
    val unit get() = welt.unit
    private val objects = MemoryObjectStore(null)
    private val relations = MemoryRelationStore(null)

    var scheitertAuditBei: ((AuditEventDraft) -> RuntimeException?)? = null
    private val audit = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
            events.firstNotNullOfOrNull { scheitertAuditBei?.invoke(it) }?.let { throw it }
            welt.writer.append(tx, scope, events)
        }
    }

    val allowlist = TenantAllowlist(unit, welt.records, welt.tenants, audit, clock, KatalogWelt.INSTALLATION) { true }
    val policyData = MemoryPolicyData(null, MemoryDeterminations())
    val policy = TenantModelPolicy({ catalog }, REGISTRY::snapshot, ::candidate, REGISTRY.snapshots) { tenant ->
        catalog.removeTenantModel(tenant, welt.tenants)
    }
    private val authorizingPolicy = object : PolicyPort by policy {
        override fun decide(view: PolicyReadView, request: PolicyRequest) = policy.decideForAuthorization(view, request)
    }
    private val authorization: AuthorizationStep =
        OhneIdentitaet(DefaultAuthorizationStep(welt.tenants, authorizingPolicy, policyData, clock))

    /** Ist es gesetzt, nennt der Bericht von `check` an den Katalog diese `contentErrors`, sonst die des Compilers. */
    var inhaltsfehlerBeiCheck: List<ModelContentError>? = null
    private val compiler = object : PolicyModelCompiler by policy {
        override fun check(tx: Transaction, scope: TransactionScope, packageRef: PackageRef) =
            policy.check(tx, scope, packageRef)?.let { report ->
                inhaltsfehlerBeiCheck?.let { report.copy(contentErrors = it) } ?: report
            }

        override fun checkCandidate(
            tx: Transaction, scope: TransactionScope, packageRef: PackageRef, canonicalContent: String,
        ) = scheitertCheckCandidate?.let { throw it } ?: policy.checkCandidate(tx, scope, packageRef, canonicalContent)
    }

    /** Ist es gesetzt, wirft `checkCandidate` an den Katalog diese Ausnahme. */
    var scheitertCheckCandidate: RuntimeException? = null

    /** Ausnahme, die `get` des Katalogs auf der genannten Tabelle wirft; `null` liest. */
    var scheitertLesenBei: (String) -> RuntimeException? = { null }
    private val catalogRecords = object : RecordStore by welt.records {
        override fun get(tx: Transaction, tenantId: TenantId?, table: String, key: List<RecordValue>, lock: LockMode) =
            scheitertLesenBei(table)?.let { throw it } ?: welt.records.get(tx, tenantId, table, key, lock)
    }
    val catalog: RulePackageCatalog = RulePackageCatalog(
        unit, catalogRecords, authorization, audit, REGISTRY.snapshots, null, clock, KatalogWelt.INSTALLATION,
        allowlist, welt.counters, modelCompiler = compiler, registry = REGISTRY,
    )
    val schemaQueries = SchemaQuery(unit, authorization, { REGISTRY }, audit, welt.counters)
    val objectPort = ObjectComponent(
        unit, objects, OutboxEventWriter(MemoryOutboxStore(welt.database)), authorization, audit, catalog,
        emptyList(), clock, ledger = DefaultCommandLedger(MemoryCommandStore(null), clock), counters = welt.counters,
        relations = relations,
        standCauses = MemoryStandCauseStore(),
    )

    private fun candidate(tx: Transaction, scope: TransactionScope, ref: PackageRef) =
        catalog.modelCandidate(tx, scope, ref)

    /** Ein neuer aktiver Mandant mit den Schlüsseln von [freigabe] in seiner Freigeberliste. */
    fun tenant(freigabe: Freigabe): TransactionScope.Tenant {
        val scope = TransactionScope.Tenant(TenantId("modell-" + UUID.randomUUID().toString().take(8)))
        welt.tenant(scope.tenantId)
        allowlist.apply(scope, freigabe.eintraege)
        return scope
    }

    fun context(scope: TransactionScope.Tenant) = SecurityContext(
        "operator", "USER", KatalogWelt.ISSUER, scope.tenantId.value, null, emptySet(), now,
        UUID.randomUUID().toString(),
    )

    /** Legt die Person [OBJECT_ID] mit [PROPERTIES] an. */
    fun seed(scope: TransactionScope.Tenant) = unit.execute(scope) { tx ->
        val snapshot = checkNotNull(REGISTRY.snapshot(TYPE))
        objects.insertFixture(tx, scope.tenantId, ObjectInstance(scope.tenantId, OBJECT_ID, TYPE, snapshot.version, 1, PROPERTIES))
    }

    /** Legt [instances] und [links] im Mandanten von [scope] an, ohne Regeln und ohne Prüfung. */
    fun put(
        scope: TransactionScope.Tenant, instances: List<ObjectInstance>, links: List<RelationInstance> = emptyList(),
    ) = unit.execute(scope) { tx ->
        instances.forEach { objects.insertFixture(tx, scope.tenantId, it) }
        links.forEach { relations.insert(tx, scope.tenantId, it, fixtureOperationCauses) }
    }

    fun submit(scope: TransactionScope.Tenant, freigabe: Freigabe, bytes: ByteArray): RuleStand =
        catalog.submit(context(scope), bytes, freigabe.nachweis(scope.tenantId, bytes)).stand

    fun install(scope: TransactionScope.Tenant, freigabe: Freigabe, bytes: ByteArray): RuleStand =
        submit(scope, freigabe, bytes).also { catalog.activate(context(scope), it.packageId, it.version, it.digest) }

    fun active(scope: TransactionScope.Tenant): RuleStand? =
        unit.execute(scope) { catalog.activeModel(it, scope)?.stand }

    fun events(scope: TransactionScope.Tenant): List<AuditEventDraft> = welt.records(scope).map { it.event.draft }

    /** Der aktive Digest, wie ihn der Zustand des Modellpakets speichert. */
    fun storedActiveDigest(scope: TransactionScope.Tenant): String = unit.execute(scope) { tx ->
        val key = listOf(TypedValue.Text(MODEL_STATE))
        val row = checkNotNull(welt.records.get(tx, scope.tenantId, STATE, key, LockMode.NONE))
        (row.fields.getValue("active_digest") as TypedValue.Text).value
    }

    /** Die Spalte [column] der Quittung von [stand], ersetzt durch [change]. */
    fun changeReceipt(scope: TransactionScope.Tenant, stand: RuleStand, column: String, change: (String) -> String) =
        unit.execute(scope) { tx ->
            val key = listOf(stand.packageId, stand.version, stand.digest).map { TypedValue.Text(it) }
            val old = checkNotNull(welt.records.get(tx, scope.tenantId, RECEIPT, key, LockMode.EXCLUSIVE))
                .fields.getValue(column) as TypedValue.Text
            val updated = TypedValue.Text(change(old.value))
            check(old != updated)
            check(welt.records.update(tx, scope.tenantId, RECEIPT, key, Record(mapOf(column to old)),
                Record(mapOf(column to updated))))
        }

    /**
     * Weist jeden Kontext mit Identität mit `IDENTITY_CONTEXT_MISMATCH` ab und schreibt dazu kein Audit; sonst
     * entscheidet [authorization].
     */
    private class OhneIdentitaet(private val authorization: AuthorizationStep) : AuthorizationStep by authorization {
        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode) =
            authorization.resolve(tx, context, lock).also {
                if (context.identityId != null) throw BlfException(ErrorCode.IDENTITY_CONTEXT_MISMATCH)
            }
    }

    companion object {
        const val TYPE = "blf_messperson"
        const val DOCUMENT = "policy_document"
        const val DOCUMENT_LINK = "document_unit"
        const val RECEIPT = "blf_rule_package_receipt"
        const val LIFECYCLE = "blf_rule_package_lifecycle"
        private const val STATE = "blf_rule_package_state"
        private const val MODEL_STATE = "tenant-policy-model"
        val OBJECT_ID: UUID = UUID.fromString("00000000-0000-0000-0000-000000000123")
        val DOCUMENT_ID = UUID(0, 30)
        val PARENT = UUID(0, 32)
        val PROPERTIES = mapOf(
            "x_display_name" to TypedValue.Text("Ada Lovelace"), "x_email" to TypedValue.Text("probe"),
        )
        val REGISTRY: TypeRegistry = TypeRegistry.register(listOf(Typen))
    }
}

private object Typen : TypeModuleProvider {
    override val types: List<Class<*>> = listOf(Messperson::class.java, Dokument::class.java, Einheit::class.java)
}

@ObjectType(id = ModellWelt.TYPE)
private data class Messperson(
    val x_given_name: String?,
    val x_family_name: String?,
    val x_email: String?,
    @Calculated val x_display_name: String?,
)

@ObjectType(ModellWelt.DOCUMENT)
@Relation(id = ModellWelt.DOCUMENT_LINK, target = "org_unit", min = 0)
private data class Dokument(
    val name: String,
    @Decimal(precision = 6, scale = 2) val amount: BigDecimal?,
    @Decimal(precision = 6, scale = 2) val amounts: List<BigDecimal>?,
)

@ObjectType("org_unit")
private data class Einheit(val name: String)
