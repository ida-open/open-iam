package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditPrincipalLink
import io.github.pt9912.openiam.blf.api.AuditedAuthorizationRejection
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import io.github.pt9912.openiam.referenzanwendung.Basiskomposition
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class IdentityReadAuthorizationTest {
    private val tenant = TenantId("werkstatt")
    private val other = TenantId("labor")
    private val time = Instant.parse("2026-03-05T07:00:00Z")
    private val principal = Principal("https://idp.example", "arbeit", "person")
    private val actor = Actor(principal.issuer, principal.principalId)
    private val identityId = UUID(0, 7)
    private val identity = CallerIdentity(identityId.toString(), IdentityKind.PERSON, true)
    private val actorRecord = ActorRecord(actor.issuer, actor.principalId, identityId, identityId)
    private val correlationId = UUID(0, 9).toString()
    private val tx = LocalTransaction(TransactionScope.Tenant(tenant))
    private val order = mutableListOf<String>()
    private val delegate = ContextBinding(time, order)
    private val requests = mutableListOf<Resolution>()
    private val resolutions = mutableMapOf<TenantId, Pair<CallerIdentity?, ActorRecord>>()
    private var resolutionFailure: BlfException? = null
    private val authorization = IdentityReadAuthorization(delegate, ::resolveActor)

    private fun resolveActor(
        transaction: Transaction, id: TenantId, actualActor: Actor, claimed: String?, at: Instant,
    ): Pair<CallerIdentity?, ActorRecord> {
        order += "Identität"
        requests += Resolution(transaction, id, actualActor, claimed, at)
        resolutionFailure?.let { throw it }
        return resolutions.getValue(id)
    }

    /** @spec SPEC-346 Nr. 3 d) Der Aufrufer übernimmt die Identität der gebundenen Auflösung. */
    @Test
    fun `Lesesicht übernimmt die Auflösung für jeden gebundenen Mandanten`() {
        val alternateId = UUID(0, 12)
        val alternate = CallerIdentity(alternateId.toString(), IdentityKind.SERVICE, true)
        val otherTx = LocalTransaction(TransactionScope.Tenant(other))
        resolutions[tenant] = identity to actorRecord
        resolutions[other] = alternate to actorRecord.copy(identityId = alternateId, personId = alternateId)

        val first = authorization.resolve(tx, context(claimed = identity.identityId), LockMode.NONE)
        val second = authorization.resolve(otherTx, context(other, alternate.identityId), LockMode.SHARED)

        assertEquals(identity, first.identity)
        assertEquals(alternate, second.identity)
        assertEquals(listOf(LockMode.NONE, LockMode.SHARED), delegate.locks)
        assertEquals(listOf("Kontext", "Identität", "Kontext", "Identität"), order)
        assertEquals(
            listOf(
                Resolution(tx, tenant, actor, identity.identityId, time),
                Resolution(otherTx, other, actor, alternate.identityId, time),
            ),
            requests,
        )
    }

    /**
     * @spec SPEC-346 Nr. 3 d) Der Aufrufer erhält die aufgelöste Identität.
     * @spec SPEC-348 Nr. 4 Der Urheber kommt aus derselben Transaktion.
     */
    @Test
    fun `Mutation bindet zuerst den Kontext und übernimmt danach Identität und Urheber`() {
        resolutions[tenant] = identity to actorRecord
        val context = context(claimed = identity.identityId)

        val bound = authorization.beginMutation(tx, context)

        assertEquals(listOf(LockMode.SHARED), delegate.locks)
        assertTrue(requests.isEmpty())

        val resolved = authorization.completeMutation(tx, context, bound)

        assertEquals(bound.copy(identity = identity), resolved.caller)
        assertEquals(actorRecord, resolved.actor)
        assertEquals(listOf(Resolution(tx, tenant, actor, identity.identityId, time)), requests)
        assertEquals(listOf("Kontext", "Identität"), order)
    }

    /** @spec SPEC-346 Nr. 3 d) Ein Principal ohne Zuordnung bleibt ohne Identität. */
    @Test
    fun `Ohne Zuordnung und ohne Identitätsangabe bleibt die Lesesicht ohne Identität`() {
        resolutions[tenant] = null to ActorRecord(actor.issuer, actor.principalId)

        val resolved = authorization.resolve(tx, context(), LockMode.NONE)

        assertNull(resolved.identity)
        assertEquals(listOf(Resolution(tx, tenant, actor, null, time)), requests)
    }

    /**
     * @spec SPEC-346 Nr. 3 e) Die fachliche Abweisung trägt einen Audit-Entwurf.
     * @spec SPEC-349 Nr. 3 c) Der Entwurf enthält die Identität nur in Kennungsform.
     * @spec SPEC-341 Nr. 10 Kanonische Schreibweise der Identitätskennung.
     */
    @Test
    fun `Fachliche Abweisungen halten den Grund und übernehmen nur kanonische Kennungen in den Auditentwurf`() {
        val claimedId = UUID.fromString("a1000000-0000-0000-0000-000000000001")
        val cases = listOf(
            Rejection(ErrorCode.IDENTITY_CONTEXT_MISMATCH, claimedId.toString(), claimedId),
            Rejection(ErrorCode.IDENTITY_CONTEXT_MISMATCH, "A1000000-0000-0000-0000-000000000001", null),
            Rejection(ErrorCode.ACCESS_DENIED, identity.identityId, identityId),
        )
        for (case in cases) {
            resolutionFailure = BlfException(case.code)

            val failure = assertThrows<AuditedAuthorizationRejection> {
                authorization.resolve(tx, context(claimed = case.claimed), LockMode.NONE)
            }
            val draft = failure.event

            assertEquals(case.code, failure.code)
            assertEquals(tenant, draft.tenantId)
            assertEquals(actor, draft.actor)
            assertEquals("IDENTITY_CONTEXT_REJECTED", draft.action)
            assertEquals(ObjectRef("TENANT", null, tenant.value, null), draft.objectRef)
            assertEquals(time, draft.occurredAt)
            assertEquals(correlationId, draft.correlationId)
            assertEquals("REJECTED", draft.outcome)
            assertEquals(case.code.name, draft.reasonCode)
            assertEquals(AuditPrincipalLink.ContextRejected(case.expected), draft.principalLink)
        }
        assertEquals(cases.map { Resolution(tx, tenant, actor, it.claimed, time) }, requests)
    }

    /** @spec SPEC-346 Nr. 2 b) Der Fehler des nicht verfügbaren Suchschlüssels bleibt erhalten. */
    @Test
    fun `Nicht verfügbarer Suchschlüssel erreicht den Aufrufer ohne Auditentwurf`() {
        val unavailable = BlfException(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE)
        resolutionFailure = unavailable

        val observed = assertThrows<BlfException> { authorization.resolve(tx, context(), LockMode.NONE) }

        assertEquals(ErrorCode.PRINCIPAL_KEY_UNAVAILABLE, observed.code)
        assertFalse(observed is AuditedAuthorizationRejection)
        assertEquals(listOf(Resolution(tx, tenant, actor, null, time)), requests)
    }

    /** @spec SPEC-346 Nr. 3 d) Der Objektport legt der Policy die aufgelöste Identität in derselben Transaktion vor. */
    @Test
    fun `Objektport entscheidet erst nach der Auflösung mit der zugeordneten Identität`() {
        val unitOfWork = CompositionReadProbe(emptyList())
        val clock = Clock { time }
        val model = Basiskomposition.IDENTITY
        val stored = ObjectInstance(
            tenant, identityId, model.typeId, model.version, 1, mapOf("x_given_name" to TypedValue.Text("Ada")),
        )
        val storedReads = mutableListOf<Transaction>()
        val store = object : ObjectStore by PostgresObjectStore() {
            override fun find(
                tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
            ): ObjectInstance? {
                storedReads += tx
                return stored.takeIf { it.tenantId == tenantId && it.typeId == typeId && it.id == objectId }
            }
        }
        val counters = object : CounterStore by PostgresCounterStore() {
            override fun lock(
                tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
            ): Long {
                order += "$counter $mode"
                return 0
            }
        }
        val decisions = mutableListOf<PolicyCall>()
        val authorizationStep = object : AuthorizationStep by delegate {
            override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
                order += "Policy"
                decisions += PolicyCall(tx, caller, questions.single())
                return listOf(PolicyDecision(PolicyDecision.Outcome.ALLOW))
            }
        }
        val objects = ObjectComponent(
            unitOfWork,
            store,
            EventWriter { _, _, _ -> throw AssertionError("Objektlesen schreibt kein Ereignis") },
            IdentityReadAuthorization(authorizationStep, ::resolveActor),
            ChainedAuditWriter(PostgresAuditLog(), clock),
            CatalogView { id -> model.takeIf { id == it.typeId } },
            emptyList(),
            clock,
            ledger = DefaultCommandLedger(PostgresCommandStore(), clock),
            counters = counters,
        )
        resolutions[tenant] = identity to actorRecord

        val observed = objects.get(context(claimed = identity.identityId), stored.typeId, stored.id)

        val readTx = unitOfWork.transactions.single()
        assertEquals(stored, observed)
        assertEquals(listOf("Rights SHARED", "Kontext", "Identität", "Policy", "Policy"), order)
        assertEquals(listOf(Resolution(readTx, tenant, actor, identity.identityId, time)), requests)
        assertEquals(listOf(readTx), storedReads)
        assertEquals(listOf("object.read", "attribute.read"), decisions.map { it.question.action })
        val policyCall = decisions.first()
        assertEquals(readTx, policyCall.transaction)
        assertEquals(Caller(tenant, principal, Call(time, setOf("object.read"), correlationId), identity), policyCall.caller)
        assertEquals("object.read", policyCall.question.action)
        assertEquals(stored.typeId, policyCall.question.resource.typeId)
        assertEquals(stored.id, policyCall.question.resource.objectId)
    }

    private fun context(id: TenantId = tenant, claimed: String? = null): SecurityContext =
        SecurityContext(
            principal.principalId, "person", principal.issuer, id.value, claimed, setOf("object.read"),
            time.minusSeconds(1), correlationId,
        )

    private class LocalTransaction(override val scope: TransactionScope) : Transaction

    private class ContextBinding(private val time: Instant, private val order: MutableList<String>) : AuthorizationStep {
        val locks = mutableListOf<LockMode>()

        override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
            order += "Kontext"
            locks += lock
            return Caller(
                TenantId(checkNotNull(context.tenantId)), Principal(context.issuer, context.principalId, context.principalType),
                Call(time, context.permissions, context.correlationId),
            )
        }

        override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>) =
            throw AssertionError("Die Probe ruft nur die Identitätsauflösung auf")
    }

    private data class Resolution(
        val transaction: Transaction,
        val tenant: TenantId,
        val actor: Actor,
        val claimed: String?,
        val at: Instant,
    )

    private data class PolicyCall(val transaction: Transaction, val caller: Caller, val question: Question)

    private data class Rejection(val code: ErrorCode, val claimed: String, val expected: UUID?)
}
