package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AddressUse
import io.github.pt9912.openiam.blf.api.AttributeQuery
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.BusinessLogicRuntime
import io.github.pt9912.openiam.blf.api.Calculated
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.DependencyRequest
import io.github.pt9912.openiam.blf.api.EffectKind
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EvaluationRequest
import io.github.pt9912.openiam.blf.api.Indexed
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectType
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.Unique
import io.github.pt9912.openiam.blf.api.ValidationRequest
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.policy.GrantPolicy
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.RuleCondition
import io.github.pt9912.openiam.blf.testing.RuntimePackageSeed
import io.github.pt9912.openiam.blf.testing.RuntimeRuleSeed
import io.github.pt9912.openiam.blf.testing.RuntimeScenarios
import io.github.pt9912.openiam.blf.testing.RuntimeSubject
import io.github.pt9912.openiam.blf.testing.RuntimeTypeReadFixture
import io.github.pt9912.openiam.blf.testing.RuntimeWorld
import io.github.pt9912.openiam.blf.testing.insertFixture
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir

@ExtendWith(ReferenzStartarchiv::class)
internal class RuntimeContractPostgresTest {
    /**
     * @spec LH-FA-09 Happy lokaler Port in der Basiskomposition
     * @spec LH-FA-09 Boundary vor READY
     * @spec SPEC-428 Nr. 2 Vor dem Start, nach fehlgeschlagenem Start und nach dem Schließen
     * @spec SPEC-033 die vier Operationen im selben PostgreSQL-Aufbau
     * @spec SPEC-456 Nr. 1 bis 5 und 7 Aufrufbedingungen, Auswahl, Antwort, Bestand
     */
    @Test
    fun `der ganze Laufzeitvertrag gilt mit dem produktiven Katalog und PostgreSQL`(@TempDir work: Path) {
        val failed = RuntimeBinding()
        assertThrows<InitializationFailed> { Basiskomposition({ error("kein Zugriff") }, runtime = failed) }
        assertInactive(failed)
        val template = "runtime_base"
        val registry = TypeRegistry.register("referenzanwendung", listOf(ArticleTypes))
        val url = installDerivedSchema(template, Referenzschema.registry(registry), work)
        val model = BlfModelComposition({ DriverManager.getConnection(url) }, "local",
            lease = { { throw AssertionError("Datenzugriff") } })
        model.use { assertNotReady(it.runtime) }
        assertNotReady(model.runtime)
        countWrites(url)
        var previous: Subject? = null
        var position = 0
        try {
            val report = RuntimeScenarios.run("postgresql") {
                previous?.let {
                    it.close()
                    assertInactive(it.port)
                }
                val database = createProbeDatabase("runtime_subject_${++position}", template)
                val subject = Subject(database, registry, position == 1)
                previous = subject
                RuntimeSubject(subject.port, subject)
            }
            assertEquals("BLR-SC-01", report.cases.first().fixtureId)
            report.assertPassed()
        } finally {
            previous?.close()
        }
    }

    private fun assertInactive(port: RuntimeBinding) {
        assertNotReady(port)
        assertThrows<IllegalStateException> {
            Basiskomposition({ throw AssertionError("Datenzugriff") }, runtime = port)
        }
    }

    private fun assertNotReady(port: BusinessLogicRuntime) {
        val id = ContractTenants.A
        val caller = SecurityContext("test", "USER", "issuer", null, null, emptySet(), Instant.EPOCH, "invalid")
        val request = ValidationRequest(id, "invalid", RuntimeWorld.TYPE, null, null,
            emptyMap(), emptyList(), emptyList())
        val evaluate = EvaluationRequest(id, "invalid", "a", null, null, null, RuntimeWorld.TYPE, UUID.randomUUID())
        val query = AttributeQuery(id, RuntimeWorld.TYPE, "ref", TypedValue.Text("x"), AddressUse.NONE,
            null, null, "schema", "invalid")
        fun refuses(call: () -> Any) {
            assertEquals(ErrorCode.NOT_INITIALIZED, assertThrows<BlfException> { call() }.code)
        }
        refuses { port.validate(caller, request) }
        refuses { port.evaluate(caller, evaluate) }
        refuses { port.analyzeDependencies(caller, DependencyRequest(id, "invalid")) }
        refuses { port.findByAttribute(caller, query) }
    }

    /** Jede Änderung einer Zeile des Mandanten außerhalb des Audits zählt einzeln, auch ein Zurücksetzen. */
    private fun countWrites(url: String) = DriverManager.getConnection(url).use { admin ->
        admin.createStatement().use { sql ->
            sql.execute("""
                CREATE SCHEMA fixture;
                CREATE TABLE fixture.writes (tenant_id text);
                CREATE FUNCTION fixture.observe() RETURNS trigger LANGUAGE plpgsql AS $$
                BEGIN
                    INSERT INTO fixture.writes VALUES (coalesce(NEW.tenant_id, OLD.tenant_id));
                    RETURN NULL;
                END $$;
                DO $$
                DECLARE tab text;
                BEGIN
                   FOR tab IN SELECT table_name FROM information_schema.columns WHERE
                       table_schema = 'public' AND column_name = 'tenant_id' AND table_name NOT LIKE 'blf_audit%'
                   LOOP
                       EXECUTE format('CREATE TRIGGER observed AFTER INSERT OR UPDATE OR DELETE ON %I
                           FOR EACH ROW EXECUTE FUNCTION fixture.observe()', tab);
                   END LOOP;
                END $$;
            """)
        }
    }

    private object ArticleTypes : TypeModuleProvider {
        override val types = listOf(Article::class.java)
    }

    @ObjectType(RuntimeWorld.TYPE)
    private data class Article(
        val flag: Boolean?, @Indexed @Unique val key: String?, @Indexed val ref: String?, @Calculated val note: String?,
    )

    private class Subject(private val url: String, private val registry: TypeRegistry, pending: Boolean) :
        RuntimeTypeReadFixture, AutoCloseable {
        private val now = Instant.parse("2099-01-01T00:00:00Z")
        private val signing = Freigabe()
        private val store = PostgresRegisteredObjectStore(registry.snapshots)
        private val seeds = mutableMapOf<TenantId, Long>()
        private val seed = start(RuntimeBinding())
        private var attached: Basiskomposition? = null
        val port = if (pending) RuntimeBinding() else seed.runtime

        init {
            for (id in listOf(ContractTenants.A, ContractTenants.B)) {
                seed.unitOfWork.execute(TransactionScope.Installation) {
                    seed.tenants.insert(it, Tenant(id, TenantState.ACTIVE, 1, now))
                }
                seed.allowlistPort.apply(TransactionScope.Tenant(id), signing.eintraege)
            }
        }

        private fun start(binding: RuntimeBinding) = Basiskomposition(
            { DriverManager.getConnection(url) }, registry = registry, clock = Clock { now },
            customPolicy = ArticlePolicy, runtime = binding, identityLookupKeys = ReferenzStartarchiv.keys,
            identityDeletionArchive = ReferenzStartarchiv.archive, identityMarkArchive = ReferenzStartarchiv.archive,
        )

        override fun setReady(ready: Boolean) {
            check(attached == null && port !== seed.runtime)
            if (ready) attached = start(port)
        }

        override fun close() {
            try { attached?.close() } finally { seed.close() }
        }

        override fun schemaVersion() = checkNotNull(registry.snapshot(RuntimeWorld.TYPE)).version

        override fun seedObject(tenantId: TenantId, id: UUID, version: Long, properties: Map<String, TypedValue>) {
            val before = writes(tenantId)
            seed.unitOfWork.execute(TransactionScope.Tenant(tenantId)) {
                store.insertFixture(it, tenantId, ObjectInstance(tenantId, id, RuntimeWorld.TYPE, schemaVersion(),
                    version, properties))
            }
            seeds[tenantId] = seeds.getOrDefault(tenantId, 0) + writes(tenantId) - before
        }

        override fun writes(tenantId: TenantId): Long = DriverManager.getConnection(url).use { admin ->
            admin.prepareStatement("SELECT count(*) FROM fixture.writes WHERE tenant_id = ?").use { sql ->
                sql.setString(1, tenantId.value)
                sql.executeQuery().use { rows ->
                    check(rows.next())
                    rows.getLong(1) - seeds.getOrDefault(tenantId, 0)
                }
            }
        }

        override fun principal(tenantId: TenantId, principalId: String, readable: Set<UUID>, mayCreate: Boolean,
            mayReadSchema: Boolean, mayReadType: Boolean) = context(tenantId, principalId, buildSet {
            if (mayCreate) add("create")
            if (mayReadSchema) add("schema")
            if (mayReadType) add("type")
            for (id in readable) add(id.toString())
        })

        override fun principalReadingAllObjects(tenantId: TenantId, principalId: String) =
            context(tenantId, principalId, setOf("all", "type"))

        private fun context(tenantId: TenantId, principal: String, rights: Set<String>) =
            SecurityContext(principal, "USER", "https://idp.example", tenantId.value, null, rights, now,
                UUID.randomUUID().toString())

        override fun installPackage(tenantId: TenantId, pack: RuntimePackageSeed) {
            val admin = context(tenantId, "admin", setOf("iam-admin"))
            check(pack.versions.last().version == pack.active)
            for (version in pack.versions) {
                val rules = version.rules.joinToString { rule(it) }
                val bytes = """{"formatVersion":"1","packageId":"${pack.packageId}","version":"${version.version}",
                   "schemaRefs":["${RuntimeWorld.TYPE}"],"rules":[$rules]}""".toByteArray()
                val stand = seed.rules.submit(admin, bytes, signing.nachweis(tenantId, bytes)).stand
                seed.rules.activate(admin, stand.packageId, stand.version, stand.digest)
            }
        }

        private fun rule(seed: RuntimeRuleSeed): String = with(seed) {
            val guard = if (condition == RuleCondition.ALWAYS) "" else """
                "when":{"op":"coalesce","args":[{"op":"attr","source":"resource","name":"flag"},
                    {"op":"literal","type":"BOOLEAN","value":false}]},
            """
            val value = when (kind) {
                EffectKind.REJECT -> """"code":"$code""""
                EffectKind.DECIDE -> """"decision":"$decision","explanation":"$explanation""""
                EffectKind.REQUEST_ACTION -> """"action":"$action""""
                EffectKind.SET_CALCULATED_ATTRIBUTE -> """"attributeId":"$attributeId",
                    "value":{"op":"literal","type":"TEXT","value":"computed"}"""
            }
            """{"ruleId":"$ruleId","typeId":"${RuntimeWorld.TYPE}",${guard}"effect":{"kind":"$kind",$value}}"""
        }
    }

    private object ArticlePolicy : PolicyPort by GrantPolicy(Basiskomposition.GRANTS) {
        override fun decideBatch(view: PolicyReadView, requests: List<PolicyRequest>) =
            requests.map { decide(view, it) }

        override fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
            val rights = request.call?.permissions.orEmpty()
            val allowed = when (request.action) {
                "schema.read" -> "schema" in rights
                "object.create" -> "create" in rights
                "attribute.read" -> true
                "object.read" -> when (request.resource.kind) {
                    ResourceKind.ALL_OF_TYPE -> "all" in rights
                    ResourceKind.ANY_OF_TYPE -> "type" in rights
                    else -> "all" in rights || request.resource.objectId.toString() in rights
                }
                else -> "iam-admin" in rights
            }
            return PolicyDecision(if (allowed) PolicyDecision.Outcome.ALLOW else PolicyDecision.Outcome.DENY)
        }
    }
}
