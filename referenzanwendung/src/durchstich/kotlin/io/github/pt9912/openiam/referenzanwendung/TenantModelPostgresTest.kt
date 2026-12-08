package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import java.nio.file.Path
import java.sql.DriverManager
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Signierte Modellübernahme durch die produktive BLF-Komposition im neutral abgeleiteten PostgreSQL-Schema. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TenantModelPostgresTest {
    private lateinit var url: String
    private lateinit var app: BlfModelComposition
    private lateinit var tenant: TenantId
    private lateinit var scope: TransactionScope.Tenant
    private lateinit var keys: Freigabe
    private lateinit var context: SecurityContext
    private val now = Instant.parse("2099-01-01T00:00:00Z")

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("tenant_model_probe", BlfModelComposition.schema(), work)
    }

    @BeforeEach
    fun prepare() {
        tenant = TenantId("t-" + UUID.randomUUID().toString().take(8))
        scope = TransactionScope.Tenant(tenant)
        keys = Freigabe(INSTALLATION)
        app = BlfModelComposition(::connect, INSTALLATION) { now }
        app.initialize(Tenant(tenant, TenantState.ACTIVE, 1, now))
        app.allowlist.apply(scope, keys.eintraege)
        context = SecurityContext("operator", "USER", "https://idp.example", tenant.value, null, emptySet(), now, "model-probe")
    }

    @Test
    fun `ausgeliefertes Modell und Compiler entscheiden mit dem echten Objektwert`() {
        seed()
        rejected(ErrorCode.ACCESS_DENIED) { app.objects.get(context, TYPE, OBJECT_ID) }
        val model = install(packageBytes("modell-aktiv"))
        val grant = context.copy(permissions = setOf("read"))
        assertEquals(mapOf("x_display_name" to TypedValue.Text("Ada Lovelace")), app.objects.get(grant, TYPE, OBJECT_ID).properties)
        rejected(ErrorCode.ACCESS_DENIED) { app.objects.get(context, TYPE, OBJECT_ID) }
        assertEquals(model, active())
        assertTrue(app.unitOfWork.execute(scope) { app.catalog.activeStands(it, tenant).isEmpty() })
        val report = app.unitOfWork.execute(scope) {
            app.policy.check(it, scope, PackageRef(model.packageId, model.version, model.digest))
        }
        assertEquals(listOf("read-ok", "read-no-call", "read-missing", "read-unknown", "hide-mail"), report?.testResults?.map { it.caseId })
        assertTrue(report!!.testResults.all { it.passed })
        assertTrue(report.rightsRelevant.attributeIds.contains("x_display_name"))
        val approvals = events().mapNotNull { it.ruleApproval }
        assertEquals(listOf(RuleApprovalTransition.RECEIVED, RuleApprovalTransition.ACTIVATED), approvals.map { it.transition })
        assertTrue(approvals.all { it.author?.principalId == Freigabe.ERSTELLER && it.approver?.principalId == Freigabe.FREIGEBER })
    }

    @Test
    fun `Mandant Signatur Paketart und hoechste Aktivierungssequenz bleiben an ihren Geltungsraum gebunden`() {
        val older = submit(packageBytes("frueher"))
        val current = install(packageBytes("spaeter"))
        val revision = revision()
        val invalid = packageBytes("fremd")
        val own = keys.nachweis(tenant, invalid)
        val foreign = own.copy(scope = TransactionScope.Tenant(TenantId("foreign")))
        rejected(ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH) { app.catalog.submit(context, invalid, foreign) }
        val bad = own.author!!.copy(signature = "AA==")
        rejected(ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED) { app.catalog.submit(context, invalid, own.copy(author = bad)) }
        rejected(ErrorCode.RULE_PACKAGE_SUPERSEDED) { activate(older) }
        val rule = """{"formatVersion":"1","packageId":"spaeter","version":"2"}""".toByteArray()
        val privileged = install(packageBytes("management", allowSubmit = true))
        rejected(ErrorCode.RULE_PACKAGE_REJECTED) {
            app.catalog.submit(context.copy(permissions = setOf("submit")), rule, keys.nachweis(tenant, rule))
        }
        val before = packageBytes("autor")
        rejected(ErrorCode.ACCESS_DENIED) { app.catalog.submit(context, before, keys.nachweis(tenant, before, false)) }
        assertEquals(privileged, active())
        assertTrue(revision() > revision)
        assertFalse(current.packageId == privileged.packageId)
    }

    @Test
    fun `Fehler bei Prueffaellen Identitaet und Audit aendern den Modellstand nicht`() {
        val current = install(packageBytes("laeuft"))
        val version = revision()
        val missing = packageBytes("ohne-fall", caseCount = 0)
        val failing = packageBytes("mit-fehler", fail = true)
        val wrongType = packageBytes("schlechter-typ", conditionAttribute = "unbekannt")
        rejected(ErrorCode.POLICY_MODEL_TESTS_FAILED) { submit(missing) }
        rejected(ErrorCode.POLICY_MODEL_TESTS_FAILED) { submit(failing) }
        rejected(ErrorCode.RULE_PACKAGE_REJECTED) { submit(wrongType) }
        val next = submit(packageBytes("wartet"))
        val identity = context.copy(identityId = UUID.randomUUID().toString(), permissions = setOf("submit"))
        rejected(ErrorCode.IDENTITY_CONTEXT_MISMATCH) { activate(next, identity) }
        withAuditFailure("tenant_model_block_activate",
            "NOT (tenant_id = '${tenant.value}' AND action = 'RULE_PACKAGE_CHANGE' AND outcome = 'EXECUTED')") {
            rejected(ErrorCode.PERSISTENCE_UNAVAILABLE) { activate(next) }
        }
        assertEquals(current, active())
        assertEquals(version, revision())
        activate(next)
        assertEquals(next, active())
    }

    @Test
    fun `ein defekter aktiver Inhalt liefert auditiertes FAILED und keine Modellabwesenheit`() {
        seed()
        val active = install(packageBytes("kaputter-stand"))
        val caller = context.copy(permissions = setOf("read"), correlationId = "defektes-modell")
        val replacement = Freigabe(INSTALLATION)
        app.allowlist.apply(scope, replacement.eintraege)
        assertEquals(active, active())
        connect().use { c ->
            c.prepareStatement("UPDATE blf_rule_package_receipt SET content = '{}' WHERE tenant_id = ? AND package_id = ?")
                .use { s -> s.setString(1, tenant.value); s.setString(2, active.packageId); assertEquals(1, s.executeUpdate()) }
        }
        rejected(ErrorCode.POLICY_UNAVAILABLE) { app.objects.get(caller, TYPE, OBJECT_ID) }
        val loaded = events().single { it.ruleApproval?.transition == RuleApprovalTransition.LOADED }
        assertEquals("defektes-modell", loaded.correlationId)
        assertEquals(Actor("system", "catalog"), loaded.actor)
        assertEquals(active.digest, loaded.ruleApproval?.digest)
        assertNull(loaded.ruleApproval?.author)
        withAuditFailure("tenant_model_block_load", "NOT (tenant_id = '${tenant.value}' AND outcome = 'REJECTED')") {
            rejected(ErrorCode.PERSISTENCE_UNAVAILABLE) { app.objects.get(caller, TYPE, OBJECT_ID) }
        }
        assertEquals(1, events().count { it.ruleApproval?.transition == RuleApprovalTransition.LOADED })
    }

    private fun connect() = DriverManager.getConnection(url)

    private fun seed() {
        app.unitOfWork.execute(scope) { tx ->
            val snapshot = BlfModelComposition.snapshot
            val store = PostgresRegisteredObjectStore(listOf(snapshot))
            store.insert(tx, tenant, ObjectInstance(tenant, OBJECT_ID, TYPE, snapshot.version, 1, properties))
        }
    }

    private fun <T> withAuditFailure(name: String, check: String, work: () -> T): T {
        connect().use { c -> c.createStatement().use { it.execute("ALTER TABLE blf_audit ADD CONSTRAINT $name CHECK ($check) NOT VALID") } }
        return try {
            work()
        } finally {
            connect().use { c -> c.createStatement().use { it.execute("ALTER TABLE blf_audit DROP CONSTRAINT $name") } }
        }
    }

    private fun install(bytes: ByteArray) = submit(bytes).also { activate(it) }

    private fun submit(bytes: ByteArray) = app.catalog.submit(context, bytes, keys.nachweis(tenant, bytes)).stand

    private fun activate(stand: RuleStand, caller: SecurityContext = context) =
        app.catalog.activate(caller, stand.packageId, stand.version, stand.digest)

    private fun active() = app.unitOfWork.execute(scope) { app.catalog.activeModel(it, scope)?.stand }

    private fun revision() = app.unitOfWork.execute(scope) {
        PostgresCounterStore().lock(it, tenant, CounterKey.Rights, CounterMode.READ)
    }

    private fun events() = app.unitOfWork.execute(scope) { tx ->
        app.auditChain.records(tx, scope, null, 100).map { it.event.draft }
    }

    private fun rejected(code: ErrorCode, operation: () -> Unit) =
        assertEquals(code, assertThrows<BlfException>(operation).code)

    private companion object {
        const val INSTALLATION = "modell-probe"
        const val TYPE = BlfModelComposition.TYPE
        val OBJECT_ID: UUID = UUID.fromString("00000000-0000-0000-0000-000000000123")
        val properties = mapOf("x_display_name" to TypedValue.Text("Ada Lovelace"), "x_email" to TypedValue.Text("probe"))

        fun packageBytes(
            packageId: String,
            allowSubmit: Boolean = false,
            caseCount: Int = 5,
            fail: Boolean = false,
            conditionAttribute: String = "x_display_name",
        ): ByteArray {
            val allowRead = rule("objektlesen", "object.read", mapOf("typeId" to TYPE), callAndResource(conditionAttribute))
            val rules = if (allowSubmit) listOf(allowRead, rule("paketempfang", "rulepackage.submit", "TENANT", permits("submit")))
                else listOf(allowRead)
            val cases = listOf(
                case("read-ok", "object.read", if (fail) "DENY" else "ALLOW"),
                case("read-no-call", "object.read", "DENY", call = false),
                case("read-missing", "object.read", "DENY", state = emptyMap()),
                case("read-unknown", "object.read", "DENY", state = emptyMap(), undetermined = listOf("x_display_name")),
                case("hide-mail", "attribute.read", "HIDE", attribute = "x_email"),
            )
            val model = mapOf("rules" to rules, "testCases" to cases.take(caseCount), "protectedAttributes" to
                listOf(mapOf("typeId" to TYPE, "attributeId" to "x_email", "onDenied" to "HIDE")))
            return CanonicalJson.write(mapOf("formatVersion" to "1", "packageId" to packageId, "version" to "1",
                "policyModel" to model)).toByteArray()
        }

        private fun rule(id: String, action: String, resource: Any, condition: Any) =
            mapOf("ruleId" to id, "effect" to "ALLOWANCE", "actions" to listOf(action), "resource" to resource, "condition" to condition)

        private fun callAndResource(attribute: String) = operation("and", permits("read"),
            operation("eq", attr("resource", attribute), text("Ada Lovelace")))

        private fun permits(permission: String) = operation("containsItem", attr("call", "permissions"), text(permission))

        private fun attr(source: String, name: String) = mapOf("op" to "attr", "source" to source, "name" to name)

        private fun text(value: String) = mapOf("op" to "literal", "type" to "TEXT", "value" to value)

        private fun operation(op: String, vararg args: Any) = mapOf("op" to op, "args" to args.toList())

        private fun case(
            id: String, action: String, expected: String, call: Boolean = true,
            state: Map<String, String> = mapOf("x_display_name" to "Ada Lovelace"),
            undetermined: List<String> = emptyList(),
            attribute: String? = null,
        ): Map<String, Any> {
            val objectId = OBJECT_ID.toString()
            val obj = mapOf("typeId" to TYPE, "objectId" to objectId, "attributes" to state, "undetermined" to undetermined)
            val request = mapOf("action" to action,
                "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "probe"),
                "resource" to mapOf("kind" to "OBJECT", "typeId" to TYPE, "objectId" to objectId),
            ) + if (attribute == null) emptyMap() else mapOf("attributeId" to attribute)
            val body = mapOf("caseId" to id, "expected" to expected, "state" to mapOf("objects" to listOf(obj)), "request" to request)
            return if (!call) body else body + ("call" to mapOf("time" to "2099-01-01T00:00:00Z", "permissions" to listOf("read")))
        }
    }
}
