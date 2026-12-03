package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.Sha256
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.lang.reflect.Proxy
import java.time.Instant
import java.util.UUID

class SecurityTest {
    private val tx = object : Transaction {
        override val scope = TransactionScope.Tenant(TenantId("a"))
    }
    private val states = mutableMapOf(TenantId("a") to TenantState.ACTIVE, TenantId("s") to TenantState.SUSPENDED)
    private val registry = object : TenantRegistry {
        override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode) = states[tenantId]?.let { Tenant(tenantId, it, 1) }

        override fun insert(tx: Transaction, tenant: Tenant) = error("nicht gebraucht")

        override fun list(tx: Transaction): List<Tenant> = error("nicht gebraucht")
    }

    private fun context(tenant: String, issuer: String = "https://idp.example") = SecurityContext(
        "p1", "USER", issuer, tenant, null, setOf("perm"), Instant.EPOCH, "corr",
    )

    private fun step(policy: PolicyPort) = DefaultAuthorizationStep(registry, policy) { Instant.EPOCH }

    private val allow = PolicyPort { _, _ -> PolicyDecision(PolicyDecision.Outcome.ALLOW) }
    private val question = listOf(Question("object.read", Resource(ResourceKind.ALL_OF_TYPE, "identity")))

    @Test
    fun `Aussteller system, unbekannter und gesperrter Mandant werden abgewiesen`() {
        val codes = listOf(context("a", issuer = "system"), context("x"), context("s")).map { ctx ->
            assertThrows<BlfException> { step(allow).resolve(tx, ctx, LockMode.SHARED) }.code
        }
        assertEquals(listOf(ErrorCode.ACCESS_DENIED, ErrorCode.TENANT_UNKNOWN, ErrorCode.TENANT_SUSPENDED), codes)
    }

    @Test
    fun `DENY ist ACCESS_DENIED, eine Ausnahme der Policy POLICY_UNAVAILABLE`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val deny = PolicyPort { _, _ -> PolicyDecision(PolicyDecision.Outcome.DENY) }
        val broken = PolicyPort { _, _ -> throw IllegalStateException("nicht erreichbar") }
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { step(deny).authorize(tx, caller, question) }.code)
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { step(broken).authorize(tx, caller, question) }.code)
        assertEquals(PolicyDecision.Outcome.ALLOW, step(allow).authorize(tx, caller, question).single().outcome)
    }

    @Test
    fun `HIDE gilt allein bei attribute read, sonst POLICY_UNAVAILABLE`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val hide = PolicyPort { _, _ -> PolicyDecision(PolicyDecision.Outcome.HIDE) }
        val update = listOf(Question("object.update", Resource(ResourceKind.OBJECT, "identity", UUID.randomUUID())))
        val attribute = listOf(Question("attribute.read", Resource(ResourceKind.OBJECT, "identity", UUID.randomUUID())))
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { step(hide).authorize(tx, caller, update) }.code)
        assertEquals(PolicyDecision.Outcome.HIDE, step(hide).authorize(tx, caller, attribute).single().outcome)
    }

    @Test
    fun `FAILED traegt allein POLICY_UNAVAILABLE oder POLICY_LIMIT_EXCEEDED, jeder andere Code gilt als unbekannt`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        fun failed(code: ErrorCode?) = PolicyPort { _, _ -> PolicyDecision(PolicyDecision.Outcome.FAILED, code) }
        val codes = listOf(ErrorCode.POLICY_LIMIT_EXCEEDED, ErrorCode.OBJECT_NOT_FOUND, ErrorCode.ACCESS_DENIED, null).map {
            assertThrows<BlfException> { step(failed(it)).authorize(tx, caller, question) }.code
        }
        assertEquals(
            listOf(ErrorCode.POLICY_LIMIT_EXCEEDED, ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_UNAVAILABLE),
            codes,
        )
    }

    @Test
    fun `eine Policy, die null liefert, ist POLICY_UNAVAILABLE`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val silent = Proxy.newProxyInstance(PolicyPort::class.java.classLoader, arrayOf(PolicyPort::class.java)) { _, _, _ ->
            null
        } as PolicyPort
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { step(silent).authorize(tx, caller, question) }.code)
    }

    @Test
    fun `die Kette beginnt mit dem Hash der Mandantenkennung und verknuepft jedes Glied mit dem vorigen`() {
        var head = AuditHead(null, null)
        val records = mutableListOf<AuditRecord>()
        val log = object : AuditLog {
            override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord =
                seal(head).also {
                    records += it
                    head = AuditHead(it.event.draft.auditId, it.event.eventHash)
                }
        }
        val drafts = (1..2).map {
            AuditEventDraft(
                TenantId("a"), UUID.randomUUID(), Actor("i", "p"), "OBJECT_CREATE",
                ObjectRef("OBJECT", "identity", "o", 1), Instant.EPOCH, "corr", "EXECUTED",
            )
        }
        ChainedAuditWriter(log) { Instant.EPOCH }.append(tx, tx.scope, drafts)
        assertEquals(Sha256.hex("a"), records[0].event.previousHash)
        assertEquals(records[0].event.eventHash, records[1].event.previousHash)
        records.forEach { assertEquals(ChainedAuditWriter.eventHash(it.event.draft, it.event.previousHash), it.event.eventHash) }
    }

    @Test
    fun `Stand der Regel im Ereignis nur mit Kennung und Version zugleich, beide im Hash`() {
        fun draft(id: String?, version: String?) = AuditEventDraft(
            TenantId("a"), UUID.fromString("00000000-0000-0000-0000-000000000001"), Actor("system", "recalculation"),
            "OBJECT_UPDATE", ObjectRef("OBJECT", "identity", "o", 2), Instant.EPOCH, "corr", "EXECUTED",
            rulePackageId = id, rulePackageVersion = version,
        )
        assertThrows<IllegalArgumentException> { draft(null, "1.0.0") }
        assertThrows<IllegalArgumentException> { draft("anzeige", null) }
        val hashes = listOf(draft(null, null), draft("anzeige", "1.0.0"), draft("anzeige", "1.0.1"))
            .map { ChainedAuditWriter.eventHash(it, "h") }
        assertEquals(3, hashes.toSet().size)
    }

    @Test
    fun `drift geht in den Hash ein, der Hash ohne drift gleicht dem festen Vektor`() {
        fun draft(drift: Map<String, String>) = AuditEventDraft(
            TenantId("a"), UUID.fromString("00000000-0000-0000-0000-000000000001"), Actor("system", "provisioning-worker"),
            "DRIFT_REPORTED", ObjectRef("MAPPING", null, "kc", 1), Instant.EPOCH, "corr", "EXECUTED", drift = drift,
        )
        val without = draft(emptyMap())
        val content = ChainedAuditWriter.content(without, "h")
        assertEquals(false, "drift" in content, "ohne drift fehlt der Schluessel samt Wert")
        assertEquals(mapOf("finding" to "ACCOUNT_REPLACED", "targetId" to "kc"), ChainedAuditWriter.content(
            draft(mapOf("finding" to "ACCOUNT_REPLACED", "targetId" to "kc")), "h",
        )["drift"])
        assertEquals("b39b3cb08035b1096fc30c000266b1d28fea804724fc56a4371005e5b1584fd9", ChainedAuditWriter.eventHash(without, "h"))
        assertEquals(
            "bfc177a1dd69ee367b282894a58c9a37508098eebe7f366a1560c0a6153fdf20",
            ChainedAuditWriter.eventHash(draft(mapOf("finding" to "ACCOUNT_REPLACED", "targetId" to "kc")), "h"),
        )
        val hashes = listOf(without, draft(mapOf("finding" to "ACCOUNT_REPLACED")), draft(mapOf("finding" to "ACCOUNT_MISSING")))
            .map { ChainedAuditWriter.eventHash(it, "h") }
        assertEquals(3, hashes.toSet().size)
    }
}
