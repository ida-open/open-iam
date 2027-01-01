package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuthorizationDenied
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.AuditedAuthorizationRejection
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RejectedModelLoad
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.RelationEnd
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.RuleApprovalChange
import io.github.pt9912.openiam.blf.api.RuleApprovalTransition
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.SystemRole
import io.github.pt9912.openiam.blf.api.SystemRoleProvider
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.security.frist.SystemRolesAtDecision
import java.io.IOException
import java.lang.reflect.Proxy
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeoutException
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertTimeoutPreemptively
import org.junit.jupiter.api.assertThrows

class SecurityTest {
    private val tx = object : Transaction {
        override val scope = TransactionScope.Tenant(TenantId("a"))
    }
    private val states = mutableMapOf(TenantId("a") to TenantState.ACTIVE, TenantId("s") to TenantState.SUSPENDED)
    private val registry = object : TenantRegistry {
        override fun find(tx: Transaction, tenantId: TenantId,
            lock: LockMode) = states[tenantId]?.let { Tenant(tenantId, it, 1, Instant.EPOCH) }

        override fun insert(tx: Transaction, tenant: Tenant) = error("nicht gebraucht")

        override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long): Boolean = error("nicht gebraucht")

        override fun list(tx: Transaction, state: TenantState?): List<Tenant> = error("nicht gebraucht")
    }

    private fun context(tenant: String, issuer: String = "https://idp.example") = SecurityContext(
        "p1", "USER", issuer, tenant, null, setOf("perm"), Instant.EPOCH, "corr",
    )

    private val data = PolicyDataSource { viewTx, scope, _ ->
        object : PolicyReadView {
            override val scope = scope
            override val transaction = viewTx

            override fun find(typeId: String, objectId: UUID): ObjectInstance? = null

            override fun page(typeId: String, after: UUID?, limit: Int) = emptyList<ObjectInstance>()

            override fun count(relationTypeId: String, nodeId: UUID, end: RelationEnd) = 0L

            override fun equalityForms(typeId: String, objectId: UUID, attributeId: String) =
                emptyList<EqualityForm>()

            override fun valueEqualityForms(typeId: String, objectId: UUID, attributeId: String, form: String):
                List<EqualityForm>? = null

            override fun relations(relationTypeId: String, nodeId: UUID, end: RelationEnd, after: UUID?, limit: Int) =
                emptyList<ViewRelation>()
        }
    }

    /** `PolicyPort`, dessen `decide` [answer] liefert; die übrigen Operationen kommen in diesen Tests nicht vor. */
    private fun policy(answer: (PolicyRequest) -> PolicyDecision) = object : PolicyPort {
        override fun decide(view: PolicyReadView, request: PolicyRequest) = answer(request)

        override fun decideBatch(view: PolicyReadView, requests: List<PolicyRequest>) = requests.map(answer)

        override fun decideInstallation(view: PolicyReadView, request: InstallationPolicyRequest) =
            error("nicht gebraucht")

        override fun deleteTenant(tenantId: TenantId) = error("nicht gebraucht")
    }

    private fun step(policy: PolicyPort) = DefaultAuthorizationStep(registry, policy, data) { Instant.EPOCH }

    private val allow = policy { PolicyDecision(PolicyDecision.Outcome.ALLOW) }
    private val question = listOf(Question("object.read", Resource(ResourceKind.ALL_OF_TYPE, "identity")))

    /**
     * @spec SPEC-382 Nr. 4
     * @spec SPEC-300 Nr. 3 b)
     */
    @Test
    fun `Aussteller system, unbekannter und gesperrter Mandant werden abgewiesen`() {
        val codes = listOf(context("a", issuer = "system"), context("x"), context("s")).map { ctx ->
            assertThrows<BlfException> { step(allow).resolve(tx, ctx, LockMode.SHARED) }.code
        }
        assertEquals(listOf(ErrorCode.ACCESS_DENIED, ErrorCode.TENANT_UNKNOWN, ErrorCode.TENANT_SUSPENDED), codes)
    }

    /** @spec SPEC-123 Ausgewertete Regeln a) Berechtigungsmodell der verneinten Frage */
    @Test
    fun `die verneinte Frage nennt der Engine den entscheidenden Stand`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val stand = ModelStand("policy", "3", 7)
        val deny = policy { PolicyDecision(PolicyDecision.Outcome.DENY, model = stand) }
        assertEquals(stand, assertThrows<AuthorizationDenied> { step(deny).authorize(tx, caller, question) }.model)
    }

    /** @spec SPEC-382 Nr. 1 b) und Nr. 2 f) */
    @Test
    fun `DENY ist ACCESS_DENIED, eine Ausnahme der Policy POLICY_UNAVAILABLE`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val deny = policy { PolicyDecision(PolicyDecision.Outcome.DENY) }
        val broken = policy { throw IllegalStateException("nicht erreichbar") }
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { step(deny).authorize(tx, caller, question) }.code)
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { step(broken).authorize(tx, caller, question) }.code)
        assertEquals(PolicyDecision.Outcome.ALLOW, step(allow).authorize(tx, caller, question).single().outcome)
    }

    /** @spec SPEC-382 Nr. 1 a) und Nr. 2 e) */
    @Test
    fun `die Policy erhaelt die Sicht des Mandanten des Aufrufers in der Transaktion des Aufrufs`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val seen = mutableListOf<PolicyReadView>()
        val spy = object : PolicyPort by policy({ PolicyDecision(PolicyDecision.Outcome.ALLOW) }) {
            override fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
                seen += view
                return PolicyDecision(PolicyDecision.Outcome.ALLOW)
            }
        }
        step(spy).authorize(tx, caller, question)
        assertEquals(listOf(TransactionScope.Tenant(TenantId("a"))), seen.map { it.scope })
        assertEquals(listOf(tx), seen.map { it.transaction })
    }

    /** @spec SPEC-382 Nr. 1 c) */
    @Test
    fun `die zugeordnete Identitaet des Aufrufers steht im Subject der Frage`() {
        val resolved = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val identity = CallerIdentity("identity-1", IdentityKind.PERSON, true)
        val seen = mutableListOf<Subject>()
        val spy = policy { request ->
            seen += request.subject
            PolicyDecision(PolicyDecision.Outcome.ALLOW)
        }
        step(spy).authorize(tx, resolved.copy(identity = identity), question)
        step(spy).authorize(tx, resolved, question)
        assertEquals(listOf(identity, null), seen.map { it.identity })
        assertEquals(listOf(resolved.principal, resolved.principal), seen.map { it.principal })
    }

    /** @spec SPEC-382 Nr. 1 b) */
    @Test
    fun `scheitert der Adapter der Lesesicht beim Bilden der Sicht, ist das POLICY_UNAVAILABLE`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val broken = DefaultAuthorizationStep(registry, allow, { _, _, _ -> throw IllegalStateException("Verbindung") }) {
            Instant.EPOCH
        }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { broken.authorize(tx, caller, question) }.code)
    }

    /**
     * Wirft `PolicyPort.decide` eine `RejectedModelLoad`, ist das die Prüfung beim Laden: Die Abweisung trägt
     * `POLICY_UNAVAILABLE` und ein Ereignis `REJECTED` mit dem Code der Prüfung und dem Stand im Übergang `LOADED`.
     * Wirft das Bilden der Lesesicht dieselbe Ausnahme, ist das ein Ausfall der Sicht: `POLICY_UNAVAILABLE` ohne Stand
     * und ohne Ereignis, und die Policy wird nicht gefragt.
     *
     * @spec SPEC-382 Nr. 1 b) Ausfall beim Bilden der Lesesicht
     * @spec SPEC-041 i) Stand allein aus der Prüfung beim Laden
     */
    @Test
    fun `eine Ladeabweisung traegt den Stand allein aus der Policy, nicht aus der Lesesicht`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val stand = RejectedStand("policy", "1", "sha256:" + "0".repeat(64))
        val rejected = RejectedModelLoad(stand, ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH)
        val loaded = assertThrows<AuditedAuthorizationRejection> {
            step(policy { throw rejected }).authorize(tx, caller, question)
        }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, loaded.code)
        assertEquals("REJECTED" to ErrorCode.RULE_PACKAGE_SCOPE_MISMATCH.name, loaded.event.outcome to loaded.event.reasonCode)
        assertEquals(RuleApprovalChange(RuleApprovalTransition.LOADED, "1", stand.digest), loaded.event.ruleApproval)

        val view = DefaultAuthorizationStep(registry, policy { throw AssertionError("Policy darf nicht laufen") },
            { _, _, _ -> throw rejected }) { Instant.EPOCH }
        val failure = assertThrows<BlfException> { view.authorize(tx, caller, question) }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
        assertEquals(BlfException::class, failure::class)
    }

    private fun failingSteps(failure: Throwable) = listOf(
        DefaultAuthorizationStep(registry, policy { throw AssertionError("Policy darf nicht laufen") },
            { _, _, _ -> throw failure }, { Instant.EPOCH }),
        step(policy { throw failure }),
    )

    /** @spec SPEC-382 Nr. 1 b) */
    @Test
    fun `gepruefte Adapterausnahmen in Lesesicht und Policy sind POLICY_UNAVAILABLE`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        for (authorization in failingSteps(IOException("Verbindung"))) {
            val failure = assertThrows<BlfException> { authorization.authorize(tx, caller, question) }
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
        }
    }

    /** @spec SPEC-382 Nr. 1 b) */
    @Test
    fun `Transaktions- und Scopefehler bleiben aus Lesesicht und Policy unveraendert`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        for (kind in listOf(TransactionFailed.Kind.CONFLICT, TransactionFailed.Kind.UNAVAILABLE)) {
            val failed = TransactionFailed(kind)
            for (authorization in failingSteps(failed)) {
                assertSame(failed, assertThrows<Exception> { authorization.authorize(tx, caller, question) })
            }
        }
        val scope = ScopeViolation()
        for (authorization in failingSteps(scope)) {
            assertSame(scope, assertThrows<ScopeViolation> { authorization.authorize(tx, caller, question) })
        }
    }

    /**
     * @spec SPEC-382 Nr. 1 b)
     * @spec SPEC-128
     */
    @Test
    fun `Laufzeitabbrueche aus Lesesicht und Policy bleiben unveraendert und tragen die Korrelations-ID im Log`() {
        val resolved = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val abort = AssertionError("sensible Adapterdaten")
        withLogRecords(handlerFails = false) { records ->
            for ((index, authorization) in failingSteps(abort).withIndex()) {
                val correlationId = "abort-$index"
                val caller = resolved.copy(call = resolved.call.copy(correlationId = correlationId))
                assertSame(abort, assertThrows<AssertionError> { authorization.authorize(tx, caller, question) })
                val record = records.single { it.message.contains("\"correlation_id\":\"$correlationId\"") }
                assertTrue(record.parameters.isNullOrEmpty())
                assertNull(record.thrown)
                val actual = record.message.replace(Regex("\"duration_ms\":[0-9]+"), "\"duration_ms\":0")
                assertEquals(CanonicalJson.write(mapOf(
                    "action" to "object.read",
                    "code" to null,
                    "correlation_id" to correlationId,
                    "duration_ms" to 0,
                    "operation" to "authorize",
                    "outcome" to "ABORTED",
                    "result" to "ABORTED",
                    "tenant_id" to "a",
                    "timestamp" to "1970-01-01T00:00:00.000Z",
                )), actual)
            }
        }
    }

    /** @spec SPEC-382 Nr. 1 b) */
    @Test
    fun `HIDE gilt allein bei attribute read, sonst POLICY_UNAVAILABLE`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val hide = policy { PolicyDecision(PolicyDecision.Outcome.HIDE) }
        val update = listOf(Question("object.update", Resource(ResourceKind.OBJECT, "identity", UUID.randomUUID())))
        val attribute = listOf(Question("attribute.read", Resource(ResourceKind.OBJECT, "identity", UUID.randomUUID())))
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { step(hide).authorize(tx, caller, update) }.code)
        assertEquals(PolicyDecision.Outcome.HIDE, step(hide).authorize(tx, caller, attribute).single().outcome)
    }

    /** @spec SPEC-382 Nr. 1 b) */
    @Test
    fun `FAILED traegt allein POLICY_UNAVAILABLE oder POLICY_LIMIT_EXCEEDED, jeder andere Code gilt als unbekannt`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        fun failed(code: ErrorCode?) = policy { PolicyDecision(PolicyDecision.Outcome.FAILED, code) }
        val codes = listOf(ErrorCode.POLICY_LIMIT_EXCEEDED, ErrorCode.OBJECT_NOT_FOUND, ErrorCode.ACCESS_DENIED, null).map {
            assertThrows<BlfException> { step(failed(it)).authorize(tx, caller, question) }.code
        }
        assertEquals(
            listOf(ErrorCode.POLICY_LIMIT_EXCEEDED, ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_UNAVAILABLE, ErrorCode.POLICY_UNAVAILABLE),
            codes,
        )
    }

    /** @spec SPEC-382 Nr. 1 b) */
    @Test
    fun `eine Policy, die null liefert, ist POLICY_UNAVAILABLE`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val silent = Proxy.newProxyInstance(PolicyPort::class.java.classLoader, arrayOf(PolicyPort::class.java)) { _, _, _ ->
            null
        } as PolicyPort
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, assertThrows<BlfException> { step(silent).authorize(tx, caller, question) }.code)
    }

    /**
     * @spec SPEC-382 Nr. 2 f)
     * @spec SPEC-382 Nr. 2 c)
     * @spec SPEC-128
     */
    @Test
    fun `Abweisung inaktiver Identitaet wird auch ohne Policyfrage korreliert protokolliert`() {
        val auth = DefaultAuthorizationStep(
            registry, policy { throw AssertionError("Policy darf nicht gefragt werden") },
            { _, _, _ -> throw AssertionError("Lesesicht darf nicht entstehen") },
            { Instant.EPOCH }, SystemRoleProvider { _, _, _ -> throw AssertionError("Provider darf nicht gefragt werden") },
        )
        val resolved = auth.resolve(tx, context("a"), LockMode.SHARED)
        val inactive = CallerIdentity("identity-1", IdentityKind.PERSON, false)
        for (handlerFails in listOf(false, true)) withLogRecords(handlerFails) { records ->
            for ((index, questions) in listOf(question, emptyList()).withIndex()) {
                val correlationId = "inactive-$index"
                val caller = resolved.copy(identity = inactive, call = resolved.call.copy(correlationId = correlationId))
                assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { auth.authorize(tx, caller, questions) }.code)
                val record = records.single { it.message.contains("\"correlation_id\":\"$correlationId\"") }
                assertNull(record.thrown)
                val fields = mutableMapOf(
                    "code" to "ACCESS_DENIED",
                    "correlation_id" to correlationId,
                    "duration_ms" to 0,
                    "operation" to "authorize",
                    "outcome" to "DENY",
                    "result" to "ACCESS_DENIED",
                    "tenant_id" to "a",
                    "timestamp" to "1970-01-01T00:00:00.000Z",
                )
                if (questions.isNotEmpty()) fields["action"] = "object.read"
                val actual = record.message.replace(Regex("\"duration_ms\":[0-9]+"), "\"duration_ms\":0")
                assertEquals(CanonicalJson.write(fields), actual)
            }
        }
    }

    private fun withLogRecords(handlerFails: Boolean, check: (List<LogRecord>) -> Unit) {
        val records = mutableListOf<LogRecord>()
        val logger = Logger.getLogger("open-iam.authorization")
        val handler = object : Handler() {
            override fun publish(record: LogRecord) {
                records += record
                if (handlerFails) throw IllegalStateException("Log nicht verfügbar")
            }
            override fun flush() = Unit
            override fun close() = Unit
        }
        logger.addHandler(handler)
        try {
            check(records)
        } finally {
            logger.removeHandler(handler)
        }
    }

    /**
     * @spec SPEC-382 Nr. 2 d) und Nr. 3
     * @spec SPEC-383
     */
    @Test
    fun `vorbehaltene Aktionen brauchen die Systemrolle in jeder Entscheidung`() {
        val seen = mutableListOf<PolicyRequest>()
        var roles = emptySet<SystemRole>()
        val roleLookups = mutableListOf<Triple<TenantId, String, String>>()
        val provider = SystemRoleProvider { tenant, issuer, principal ->
            roleLookups += Triple(tenant, issuer, principal)
            roles
        }
        val auth = DefaultAuthorizationStep(
            registry, policy { seen += it; PolicyDecision(PolicyDecision.Outcome.ALLOW) }, data, { Instant.EPOCH },
            provider,
        )
        val caller = auth.resolve(tx, context("a"), LockMode.SHARED)
        val questions = listOf(
            "identity.lifecycle.release-hold", "identity.lifecycle.amend-due-exit",
            "sod.exception.approve", "recertification.escalation.decide",
        ).map { question.single().copy(action = it) }
        for (reserved in questions) {
            assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> {
                auth.authorize(tx, caller, listOf(reserved))
            }.code)
        }
        assertEquals(emptyList<PolicyRequest>(), seen)
        roles = setOf(SystemRole.SECURITY_OFFICER)
        assertEquals(questions.size, auth.authorize(tx, caller, questions).size)
        assertEquals(List(questions.size) { roles }, seen.map { it.subject.systemRoles })
        roles = emptySet()
        assertEquals(PolicyDecision.Outcome.ALLOW, auth.authorize(tx, caller, question).single().outcome)
        assertEquals(emptySet<SystemRole>(), seen.last().subject.systemRoles)
        assertEquals(List(questions.size * 2 + 1) {
            Triple(caller.tenantId, caller.principal.issuer, caller.principal.principalId)
        }, roleLookups)
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> {
            step(allow).authorize(tx, caller, listOf(questions.first()))
        }.code)
    }

    /**
     * @spec SPEC-382 Nr. 4
     * @spec SPEC-383
     */
    @Test
    fun `ein interner Systemaufrufer erhaelt keine vorbehaltene Aktion`() {
        val auth = DefaultAuthorizationStep(
            registry, policy { error("Policy darf nicht gefragt werden") },
            { _, _, _ -> error("Lesesicht darf nicht entstehen") },
            { Instant.EPOCH }, SystemRoleProvider { _, _, _ -> error("Provider darf nicht gefragt werden") },
        )
        val resolved = auth.resolve(tx, context("a"), LockMode.SHARED)
        val caller = resolved.copy(principal = resolved.principal.copy(issuer = "system"))
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> {
            auth.authorize(tx, caller, listOf(reservedQuestion))
        }.code)
    }

    /**
     * @spec SPEC-382 Nr. 2 f)
     * @spec SPEC-382 Nr. 3
     */
    @Test
    fun `Provider-Ausfall bleibt POLICY_UNAVAILABLE bei normalem und werfendem Log-Handler`() {
        val authorization = DefaultAuthorizationStep(
            registry, policy { throw AssertionError("Policy darf nicht laufen") },
            { _, _, _ -> throw AssertionError("Lesesicht darf nicht entstehen") }, { Instant.EPOCH },
            SystemRoleProvider { _, _, _ -> throw IllegalStateException("Provider ausgefallen") },
        )
        val caller = authorization.resolve(tx, context("a"), LockMode.SHARED)
        for (handlerFails in listOf(false, true)) withLogRecords(handlerFails) { records ->
            val failure = assertThrows<BlfException> { authorization.authorize(tx, caller, question) }
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
            val record = records.single()
            assertNull(record.thrown)
            val actual = record.message.replace(Regex("\"duration_ms\":[0-9]+"), "\"duration_ms\":0")
            assertEquals(CanonicalJson.write(mapOf(
                "action" to "object.read", "code" to "POLICY_UNAVAILABLE", "correlation_id" to caller.call.correlationId,
                "duration_ms" to 0, "operation" to "authorize", "outcome" to "FAILED", "result" to "POLICY_UNAVAILABLE",
                "tenant_id" to "a", "timestamp" to "1970-01-01T00:00:00.000Z",
            )), actual)
        }
    }

    /** @spec SPEC-393 Rollen-Warteschritt mit 1000 ms, Timeout als POLICY_UNAVAILABLE */
    @Test
    fun `POL CT 20 gibt bei unverstrichener Zeit genau 1000 ms an den Rollen-Warteschritt`() {
        val caller = step(allow).resolve(tx, context("a"), LockMode.SHARED)
        val budgets = mutableListOf<Long>()
        val roles = SystemRolesAtDecision(
            { _, _, _ -> emptySet() }, { Instant.EPOCH }, nanoTime = { 0L },
            waitForRoles = { _, nanos ->
                budgets += nanos
                throw TimeoutException()
            },
        )
        val rejected = assertThrows<BlfException> { roles.read(caller, "object.read") }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, rejected.code)
        assertEquals(listOf(1_000_000_000L), budgets)
    }

    /** @spec SPEC-382 Nr. 3 Provider-Ausfall vor Port und Lesesicht, erneute Abfrage nach Wiederkehr */
    @Test
    fun `POL CT 20 weist Ausfall vor Policy und Lesesicht ab und fragt nach Wiederkehr neu`() {
        var policyCalls = 0
        var reading = 0
        val seen = mutableListOf<SystemRole>()
        var result: () -> Set<SystemRole>? = { null }
        val provider = Proxy.newProxyInstance(
            SystemRoleProvider::class.java.classLoader, arrayOf(SystemRoleProvider::class.java),
        ) { _, _, _ -> result() } as SystemRoleProvider
        val auth = DefaultAuthorizationStep(
            registry,
            policy { policyCalls++; seen += it.subject.systemRoles; PolicyDecision(PolicyDecision.Outcome.ALLOW) },
            { tx, scope, overlay -> reading++; data.view(tx, scope, overlay) },
            { Instant.EPOCH }, provider,
        )
        val caller = auth.resolve(tx, context("a"), LockMode.SHARED)
        for (asked in listOf(question.single(), reservedQuestion)) {
            val stopped = CountDownLatch(1)
            val never = CountDownLatch(1)
            val faults = listOf<() -> Set<SystemRole>?>(
                { throw IllegalStateException("Provider ausgefallen") },
                { null },
                { try { never.await(); emptySet() } finally { stopped.countDown() } },
            )
            faults.forEach {
                result = it
                val failure = assertTimeoutPreemptively(Duration.ofSeconds(5)) {
                    assertThrows<BlfException> { auth.authorize(tx, caller, listOf(asked)) }
                }
                assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
                assertEquals(0, policyCalls)
                assertEquals(0, reading)
            }
            stopped.await()
        }
        result = { setOf(SystemRole.SECURITY_OFFICER) }
        assertEquals(List(2) { PolicyDecision.Outcome.ALLOW }, auth.authorize(tx, caller,
            listOf(question.single(), reservedQuestion),
        ).map { it.outcome })
        assertEquals(2, policyCalls)
        assertEquals(1, reading)
        assertEquals(List(2) { SystemRole.SECURITY_OFFICER }, seen)
    }

    /** @spec SPEC-382 Nr. 1 b) */
    @Test
    fun `ein Error des Providers erreicht den Aufrufer unverändert`() {
        val failure = AssertionError("Laufzeitfehler")
        val auth = DefaultAuthorizationStep(
            registry, policy { error("Policy darf nicht gefragt werden") },
            { _, _, _ -> error("Lesesicht darf nicht entstehen") },
            { Instant.EPOCH }, SystemRoleProvider { _, _, _ -> throw failure },
        )
        val caller = auth.resolve(tx, context("a"), LockMode.SHARED)
        assertEquals(failure, assertThrows<AssertionError> { auth.authorize(tx, caller, question) })
    }

    private val reservedQuestion = question.single().copy(action = "identity.lifecycle.release-hold")
}
