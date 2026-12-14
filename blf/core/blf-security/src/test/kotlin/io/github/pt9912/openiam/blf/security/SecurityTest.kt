package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AllowlistChange
import io.github.pt9912.openiam.blf.api.Approver
import io.github.pt9912.openiam.blf.api.AuditAccountRelease
import io.github.pt9912.openiam.blf.api.AuditBindingChange
import io.github.pt9912.openiam.blf.api.AuditChainMaintenance
import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditInventory
import io.github.pt9912.openiam.blf.api.AuditLifecycleState
import io.github.pt9912.openiam.blf.api.AuditLifecycleTransition
import io.github.pt9912.openiam.blf.api.AuditLifecycleTrigger
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditOrganisationChange
import io.github.pt9912.openiam.blf.api.AuditPrincipalLink
import io.github.pt9912.openiam.blf.api.AuditPrincipalOpening
import io.github.pt9912.openiam.blf.api.AuditPrincipalOpeningTransition
import io.github.pt9912.openiam.blf.api.AuditPseudonymizationRun
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditReferenceRemoval
import io.github.pt9912.openiam.blf.api.AuditReidentification
import io.github.pt9912.openiam.blf.api.AuditReidentificationPhase
import io.github.pt9912.openiam.blf.api.AuditReidentificationPurpose
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.AuditSourceChange
import io.github.pt9912.openiam.blf.api.AuditSourceRun
import io.github.pt9912.openiam.blf.api.AuditSourceRunState
import io.github.pt9912.openiam.blf.api.AuditTargetChange
import io.github.pt9912.openiam.blf.api.AuditTargetSetting
import io.github.pt9912.openiam.blf.api.AuditZoneChange
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculationConfirmation
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.LifecycleChange
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PolicyChange
import io.github.pt9912.openiam.blf.api.PolicyChangeParameter
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Question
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
import io.github.pt9912.openiam.blf.api.TenantChange
import io.github.pt9912.openiam.blf.api.TenantChangeTransition
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.ViewRelation
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.io.IOException
import java.lang.reflect.Proxy
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeoutException
import java.util.logging.Handler
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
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
        val transaction = TransactionFailed(TransactionFailed.Kind.CONFLICT)
        for (authorization in failingSteps(transaction)) {
            assertSame(transaction, assertThrows<TransactionFailed> { authorization.authorize(tx, caller, question) })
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
        val logger = Logger.getLogger("open-iam.authorization")
        val records = mutableListOf<LogRecord>()
        val handler = object : Handler() {
            override fun publish(record: LogRecord) { records += record }
            override fun flush() = Unit
            override fun close() = Unit
        }
        val abort = AssertionError("sensible Adapterdaten")
        logger.addHandler(handler)
        try {
            for ((index, authorization) in failingSteps(abort).withIndex()) {
                val correlationId = "abort-$index"
                val caller = resolved.copy(call = resolved.call.copy(correlationId = correlationId))
                assertSame(abort, assertThrows<AssertionError> { authorization.authorize(tx, caller, question) })
                val record = records.single { it.message.contains("\"correlation_id\":\"$correlationId\"") }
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
        } finally {
            logger.removeHandler(handler)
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
        val records = mutableListOf<LogRecord>()
        val logger = Logger.getLogger("open-iam.authorization")
        val handler = object : Handler() {
            override fun publish(record: LogRecord) {
                records += record
                throw IllegalStateException("Log nicht verfügbar")
            }
            override fun flush() = Unit
            override fun close() = Unit
        }
        logger.addHandler(handler)
        try {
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
     * Dass ein Fehler des Log-Handlers die Abweisung nicht ändert, gilt so im Code; die Spezifikation
     * nennt den Ausfall des Providers, nicht den des Logs.
     *
     * @spec SPEC-382 Nr. 3
     */
    @Test
    fun `Provider-Ausfall bleibt POLICY_UNAVAILABLE wenn der Log-Handler wirft`() {
        val authorization = DefaultAuthorizationStep(
            registry, policy { throw AssertionError("Policy darf nicht laufen") },
            { _, _, _ -> throw AssertionError("Lesesicht darf nicht entstehen") }, { Instant.EPOCH },
            SystemRoleProvider { _, _, _ -> throw IllegalStateException("Provider ausgefallen") },
        )
        val caller = authorization.resolve(tx, context("a"), LockMode.SHARED)
        val logger = Logger.getLogger("open-iam.authorization")
        var attempts = 0
        val handler = object : Handler() {
            override fun publish(record: LogRecord) {
                attempts++
                throw IllegalStateException("Log nicht verfügbar")
            }
            override fun flush() = Unit
            override fun close() = Unit
        }
        logger.addHandler(handler)
        try {
            val failure = assertThrows<BlfException> { authorization.authorize(tx, caller, question) }
            assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
            assertEquals(1, attempts)
        } finally {
            logger.removeHandler(handler)
        }
    }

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

    /** @spec SPEC-123 Manipulationserkennung (Kettenwurzel) und a) */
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

    /** @spec SPEC-123 a) und Manipulationserkennung a) (1) */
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

    private fun draft(
        occurredAt: Instant = Instant.EPOCH,
        drift: Drift? = null,
        governance: Governance? = null,
        ref: ObjectRef = ObjectRef("MAPPING", null, "kc", 1),
        outcome: String = "EXECUTED",
        reasonCode: String? = null,
        rulePackage: Pair<String, String>? = null,
    ) = AuditEventDraft(
        TenantId("a"), UUID.fromString("00000000-0000-0000-0000-000000000001"), Actor("system", "provisioning-worker"),
        "DRIFT_REPORTED", ref, occurredAt, "corr", outcome, reasonCode, rulePackage?.first, rulePackage?.second,
        governance, drift,
    )

    /** @spec SPEC-123 a) und Manipulationserkennung a) (1) und (4) */
    @Test
    fun `ergänzte Audit-Inhalte werden versiegelt und unverändert übergeben`() {
        val existing = draft()
        val supplemented = listOf(
            existing.copy(action = "LIFECYCLE_CHANGE", lifecycle = LifecycleChange(
                AuditLifecycleTransition.CREATE, AuditLifecycleState.PLANNED, AuditLifecycleTrigger.PRINCIPAL,
            )),
            existing.copy(action = "TENANT_CHANGE", tenantChange = TenantChange(
                TenantChangeTransition.CREATE, TenantState.ACTIVE,
            )),
            existing.copy(decisionId = UUID(0, 2)),
            existing.copy(evaluations = listOf(AuditEvaluation("policy", "1.0", matchedRuleIds = emptyList()))),
            existing.copy(action = "ALLOWLIST_CHANGE", allowlistChange =
                AllowlistChange(listOf("added"), emptyList(), emptyList())),
            existing.copy(action = "RULE_PACKAGE_CHANGE", ruleApproval =
                RuleApprovalChange(RuleApprovalTransition.RECEIVED, "1.0", "sha256:" + "a".repeat(64))),
            existing.copy(action = "AUDIT_RESTORE", chainMaintenance =
                AuditChainMaintenance(restoreId = "restore-1", gap = AuditGap(1, 2, Instant.EPOCH, Instant.EPOCH))),
            existing.copy(action = "CALCULATION_CONFIRMATION", confirmation = CalculationConfirmation("risk")),
        ) + identityChanges(existing) + sourceAndTargetChanges(existing)
        val appends = mutableListOf<AuditRecord>()
        val log = object : AuditLog {
            override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord) =
                seal(AuditHead(null, appends.lastOrNull()?.event?.eventHash)).also { appends += it }
        }
        val distinct = supplemented.mapIndexed { index, event -> event.copy(auditId = UUID(0, index + 10L)) }
        ChainedAuditWriter(log) { Instant.EPOCH }.append(tx, tx.scope, distinct)
        assertEquals(distinct, appends.map { it.event.draft })
        assertEquals(Sha256.hex("a"), appends.first().event.previousHash)
        appends.zipWithNext().forEach { (before, after) ->
            assertEquals(before.event.eventHash, after.event.previousHash)
        }
    }

    /**
     * @spec SPEC-123 a) und Manipulationserkennung a) (3)
     * @spec SPEC-352 Nr. 1
     */
    @Test
    fun `Richtlinienänderung trägt je Kette ihren Geltungsraum und numerische Bitlängen`() {
        val existing = draft().copy(action = "SECURITY_POLICY_RELAXED", policyChange = PolicyChange(
            PolicyChangeParameter.TOKEN_RSA_MIN_BITS, "issuer:contract-issuer",
            PolicyChangeValue.RsaMinBits(3000), PolicyChangeValue.RsaMinBits(4096), "decision-12",
        ))
        val installation = existing.copy(tenantId = null, installationId = "contract-installation")
        val expected = mapOf(
            "parameter" to "TOKEN_RSA_MIN_BITS", "scope" to "issuer:contract-issuer",
            "previousValue" to 3000, "newValue" to 4096, "justification" to "decision-12",
        )
        val tenantContent = ChainedAuditWriter.content(existing, "previous")
        val installationContent = ChainedAuditWriter.content(installation, "previous")
        assertEquals(expected, tenantContent["policyChange"])
        assertEquals(expected, installationContent["policyChange"])
        assertEquals("a", tenantContent["tenantId"])
        assertEquals("contract-installation", installationContent["installationId"])
        assertFalse("tenantId" in installationContent)
        assertFalse("installationId" in tenantContent)
    }

    /**
     * Die Abweisung unzulässiger Werte vor dem ersten Append gilt so im Code; die Spezifikation nennt für Ereignisse
     * die Form nach RFC 8785 und die Abweisung unzulässiger Zeichenketten für Prüfpunkte.
     *
     * @spec SPEC-123 Manipulationserkennung a) (1) bis (3)
     */
    @Test
    fun `Audit prüft alle I-JSON-Werte vor dem ersten Append eines Pakets`() {
        val max = 9_007_199_254_740_991L
        val valid = draft(ref = ObjectRef("MAPPING", null, "kc", max))
        val previous = "0".repeat(64)
        val emitted = mutableListOf<AuditRecord>()
        val log = object : AuditLog {
            override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord) =
                seal(AuditHead(UUID(0, 10), previous)).also { emitted += it }
        }
        val writer = ChainedAuditWriter(log) { Instant.EPOCH }
        writer.append(tx, tx.scope, listOf(valid))
        // Unabhängiger SHA-256-Vektor für die größte interoperable Ganzzahl als JSON-Zahl.
        val expected = "4fb78f87e7fd6746e708c7983838827e42757fbd266cc0285fd1970b26c209b7"
        assertEquals(expected, emitted.single().event.eventHash)
        val malformed = listOf(
            valid.copy(objectRef = valid.objectRef.copy(version = max + 1)),
            valid.copy(objectRef = valid.objectRef.copy(version = -max - 1)),
            valid.copy(actor = valid.actor.copy(issuer = "\uD800")),
            valid.copy(governance = Governance("CHANGE", before = mapOf("\uDC00" to emptyList<Long>()))),
            valid.copy(drift = Drift("target", "COUNT", count = max + 1)),
            valid.copy(action = "PSEUDONYMIZATION_RUN",
                objectRef = ObjectRef("PSEUDONYMIZATION_RUN", null, UUID(0, 3).toString(), null),
                pseudonymizationRun = AuditPseudonymizationRun(UUID(0, 3), max + 1, max + 1)),
        )
        for (invalid in malformed) {
            assertThrows<IllegalArgumentException> { writer.append(tx, tx.scope, listOf(valid, invalid)) }
        }
        assertEquals(1, emitted.size)
        writer.append(tx, tx.scope, listOf(valid.copy(actor = valid.actor.copy(issuer = "supplementary-\uD83D\uDE00"))))
        assertEquals(2, emitted.size)
        val legacy = valid.copy(objectRef = valid.objectRef.copy(version = max + 2))
        val legacyHash = "e35df0f2d9cd104370654073c47a84a15270b22ab19ea8e54773df4da3e02a68"
        assertEquals(legacyHash, ChainedAuditWriter.eventHash(legacy, previous))
    }

    private fun identityChanges(existing: AuditEventDraft): List<AuditEventDraft> {
        val runId = UUID(0, 3)
        val tenantId = requireNotNull(existing.tenantId).value
        val objectRef = ObjectRef("OBJECT", "identity", runId.toString(), 1)
        return listOf(
            existing.copy(action = "ORGANISATION_CHANGE", objectRef = objectRef,
                organisation = AuditOrganisationChange("SET_MANAGER", identityId = runId)),
            existing.copy(action = "LIFECYCLE_TIME_ZONE_CHANGE",
                objectRef = ObjectRef("LIFECYCLE_SETTING", null, "time-zone", null),
                zoneChange = AuditZoneChange(ZoneId.of("Europe/Berlin"), ZoneId.of("UTC"))),
            existing.copy(action = "IDENTITY_CONTEXT_REJECTED", outcome = "REJECTED", reasonCode = "ACCESS_DENIED",
                actor = Actor("issuer", "principal"), objectRef = ObjectRef("TENANT", null, tenantId, null),
                principalLink = AuditPrincipalLink.ContextRejected()),
            existing.copy(action = "PRINCIPAL_BOOTSTRAP_OPENING", actor = Actor("system", "operator"),
                objectRef = ObjectRef("PRINCIPAL_BOOTSTRAP", null, tenantId, null),
                principalOpening = AuditPrincipalOpening(AuditPrincipalOpeningTransition.OPENED, "opening", Instant.EPOCH)),
            existing.copy(
                action = "REIDENTIFICATION", actor = Actor("system", "provisioning-worker"),
                objectRef = ObjectRef("PROVISIONING_ORDER", null, runId.toString(), null),
                reidentification = AuditReidentification(
                    AuditReidentificationPhase.TARGET_APPLY, AuditReidentificationPurpose.TARGET_APPLY, listOf("protected"),
                ),
            ),
            existing.copy(action = "PSEUDONYMIZATION_RUN",
                objectRef = ObjectRef("PSEUDONYMIZATION_RUN", null, runId.toString(), null),
                pseudonymizationRun = AuditPseudonymizationRun(runId, 0, 1)),
            existing.copy(action = "OBJECT_UPDATE", objectRef = objectRef,
                rightsChange = AuditRightsChange(listOf("department"), emptyList())),
            existing.copy(action = "REFERENCE_REMOVAL", objectRef = ObjectRef("TARGET_REFERENCE", null, "-", null),
                outcome = "REJECTED", reasonCode = "ACCESS_DENIED", referenceRemoval = AuditReferenceRemoval("-", 1, false)),
        )
    }

    private fun sourceAndTargetChanges(existing: AuditEventDraft): List<AuditEventDraft> {
        val id = UUID(0, 3)
        val tenantId = requireNotNull(existing.tenantId).value
        val identity = ObjectRef("OBJECT", "identity", id.toString(), 1)
        return listOf(
            existing.copy(action = "OBJECT_UPDATE", actor = Actor("system", "source-scheduler"), objectRef = identity,
                source = AuditSourceChange(UUID(0, 4), id)),
            existing.copy(action = "SOURCE_RUN_CHANGE", objectRef = ObjectRef("SOURCE_RUN", null, id.toString(), null),
                sourceRun = AuditSourceRun("START", AuditSourceRunState.RUNNING)),
            existing.copy(action = "INVENTORY_RUN", objectRef = ObjectRef("INVENTORY_RUN", null, id.toString(), null),
                inventory = AuditInventory("REQUEST", "directory")),
            existing.copy(action = "TARGET_SETTING_CHANGE", objectRef = ObjectRef("TARGET_SETTING", null, "directory", null),
                targetSetting = AuditTargetSetting(false)),
            existing.copy(action = "MAPPING_CHANGE", objectRef = ObjectRef("MAPPING", null, "directory", 1),
                targetChange = AuditTargetChange("TARGET_REMOVED")),
            existing.copy(action = "OPERATOR_BINDING_CHANGE", actor = Actor("system", "operator-binding"),
                objectRef = ObjectRef("OPERATOR_BINDING", null, tenantId, null),
                bindingChange = AuditBindingChange(listOf("binding"), emptyList(), emptyList())),
            existing.copy(action = "ACCOUNT_RELEASE", actor = Actor("issuer", "principal"), objectRef = identity,
                accountRelease = AuditAccountRelease(listOf("directory"))),
        )
    }

    /**
     * Ein Ereignis eines anderen Mandanten als dem Geltungsraum weist der Writer mit einer
     * `IllegalArgumentException` ab;
     * die Spezifikation nennt für den Mandanten im Argument `ScopeViolation`.
     *
     * @spec SPEC-123 a)
     * @spec SPEC-352 Nr. 1
     * @spec SPEC-441 Nr. 2 g)
     */
    @Test
    fun `der übergebene Kettengeltungsraum gilt auch aus einer Installationstransaktion`() {
        val a = draft()
        val tenantB = TenantId("b")
        val b = a.copy(tenantId = tenantB)
        val scopeB = TransactionScope.Tenant(tenantB)
        val installationTx = object : Transaction {
            override val scope = TransactionScope.Installation
        }
        val appends = mutableListOf<Pair<TransactionScope, AuditRecord>>()
        val log = object : AuditLog {
            override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord) =
                seal(AuditHead(null, null)).also { appends += scope to it }
        }
        val unconfigured = ChainedAuditWriter(log) { Instant.EPOCH }
        val configurationFailure = assertThrows<BlfException> {
            unconfigured.append(installationTx, TransactionScope.Installation, listOf(a))
        }
        assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, configurationFailure.code)
        val writer = ChainedAuditWriter(log, "installation-a") { Instant.EPOCH }

        assertThrows<IllegalArgumentException> { writer.append(installationTx, scopeB, listOf(b, a)) }
        assertThrows<IllegalArgumentException> {
            writer.append(installationTx, TransactionScope.Installation, listOf(a))
        }
        assertEquals(0, appends.size)
        writer.append(installationTx, scopeB, listOf(b))
        val (scope, record) = appends.single()
        assertEquals(scopeB, scope)
        assertEquals(b, record.event.draft)
        assertEquals(Sha256.hex(tenantB.value), record.event.previousHash)
    }

    /** @spec SPEC-123 Manipulationserkennung a) (1) und (2) */
    @Test
    fun `kanonischer Inhalt ohne optionale Felder gleicht dem festen Vektor, kein Schluessel ohne Wert`() {
        val without = draft()
        val canonical = "{\"action\":\"DRIFT_REPORTED\",\"actor\":{\"issuer\":\"system\"," +
            "\"principalId\":\"provisioning-worker\"},\"auditId\":\"00000000-0000-0000-0000-000000000001\"," +
            "\"correlationId\":\"corr\",\"objectRef\":{\"id\":\"kc\",\"kind\":\"MAPPING\",\"version\":1}," +
            "\"occurredAt\":\"1970-01-01T00:00:00.000Z\",\"outcome\":\"EXECUTED\",\"previousHash\":\"h\"," +
            "\"tenantId\":\"a\"}"
        assertEquals(canonical, String(CanonicalJson.bytes(ChainedAuditWriter.content(without, "h")), Charsets.UTF_8))
        assertEquals(
            "1269c091e2c81a60fa698957fead059c389a97f5f05e5f40a89ff0f167bab99d",
            ChainedAuditWriter.eventHash(without, "h"),
        )
    }

    /**
     * @spec SPEC-268 Zeitpunkte auf Millisekunden
     * @spec SPEC-123 Manipulationserkennung a) (1) bis (3)
     */
    @Test
    fun `kanonischer Inhalt mit allen Feldern gleicht dem festen Vektor, Zeit nach SPEC-268, Zahl und Kennzeichen typisiert`() {
        val full = draft(
            occurredAt = Instant.parse("2026-12-03T10:00:00.999999Z"),
            drift = Drift("kc", "OUTSIDE_MAPPING", count = 3, found = false),
            governance = Governance(
                transition = "CREATE",
                stage = 2,
                validFrom = Instant.parse("2026-12-03T10:00:00.123456Z"),
                approver = Approver("iss", "p", "i"),
                before = mapOf("approvalRequired" to false, "owners" to listOf("a\nb")),
                after = emptyMap(),
            ),
            ref = ObjectRef("MAPPING", "t", "kc", 1),
            outcome = "REJECTED",
            reasonCode = "X",
            rulePackage = "anzeige" to "1.0.0",
        )
        val canonical = "{\"action\":\"DRIFT_REPORTED\",\"actor\":{\"issuer\":\"system\"," +
            "\"principalId\":\"provisioning-worker\"},\"auditId\":\"00000000-0000-0000-0000-000000000001\"," +
            "\"correlationId\":\"corr\",\"drift\":{\"count\":3,\"finding\":\"OUTSIDE_MAPPING\",\"found\":false," +
            "\"targetId\":\"kc\"},\"governance\":{\"approver\":{\"identityId\":\"i\",\"issuer\":\"iss\"," +
            "\"principalId\":\"p\"},\"before\":{\"approvalRequired\":false,\"owners\":[\"a\\nb\"]},\"stage\":2," +
            "\"transition\":\"CREATE\",\"validFrom\":\"2026-12-03T10:00:00.123Z\"}," +
            "\"objectRef\":{\"id\":\"kc\",\"kind\":\"MAPPING\",\"typeId\":\"t\",\"version\":1}," +
            "\"occurredAt\":\"2026-12-03T10:00:00.999Z\",\"outcome\":\"REJECTED\",\"previousHash\":\"h\"," +
            "\"reasonCode\":\"X\",\"rulePackageId\":\"anzeige\",\"rulePackageVersion\":\"1.0.0\",\"tenantId\":\"a\"}"
        assertEquals(canonical, String(CanonicalJson.bytes(ChainedAuditWriter.content(full, "h")), Charsets.UTF_8))
        assertEquals(
            "657bdf65718cbebaa25fddbc9b6048e2ce5757c381773c913f7d88381cabc7b1",
            ChainedAuditWriter.eventHash(full, "h"),
        )
    }

    /** @spec SPEC-123 Manipulationserkennung a) (1) */
    @Test
    fun `drift und governance gehen in den Hash ein, jedes Feld aendert ihn`() {
        val base = draft(drift = Drift("kc", "ACCOUNT_REPLACED"))
        val variants = listOf(
            draft(),
            base,
            draft(drift = Drift("kc", "ACCOUNT_MISSING")),
            draft(drift = Drift("kc", "ACCOUNT_REPLACED", count = 1)),
            draft(drift = Drift("kc", "ACCOUNT_REPLACED", found = true)),
            draft(governance = Governance("CREATE")),
            draft(governance = Governance("END")),
            draft(governance = Governance("END", endReason = "REVOKED")),
        )
        assertEquals(variants.size, variants.map { ChainedAuditWriter.eventHash(it, "h") }.toSet().size)
    }

    /**
     * Ein Wert, der kein JSON-Wert ist, weist der Typ mit einer `IllegalArgumentException` ab;
     * die Spezifikation nennt Kennungen, codierte Werte, Kennzeichen und Zeitpunkte.
     *
     * @spec SPEC-314 Nr. 4 b)
     */
    @Test
    fun `before und after tragen nur JSON-Werte`() {
        assertThrows<IllegalArgumentException> { Governance("CREATE", before = mapOf("a" to 1.5)) }
        assertThrows<IllegalArgumentException> { Governance("CREATE", after = mapOf("a" to listOf(Any()))) }
    }
}
