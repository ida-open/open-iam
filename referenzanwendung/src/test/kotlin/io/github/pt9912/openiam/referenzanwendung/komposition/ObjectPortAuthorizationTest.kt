package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CallerIdentity
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CommandStore
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.IdentityKind
import io.github.pt9912.openiam.blf.api.InstallationPolicyRequest
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectCommandPort
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PolicyPort
import io.github.pt9912.openiam.blf.api.PolicyReadView
import io.github.pt9912.openiam.blf.api.PolicyRequest
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCommandStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresPolicyDataSource
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class ObjectPortAuthorizationTest {
    private val tenant = TenantId("werkstatt")
    private val principal = Principal("https://idp.example", "bearbeiterin", "person")
    private val actor = Actor(principal.issuer, principal.principalId)
    private val identityId = UUID(0, 7)
    private val time = Instant.parse("2026-03-05T07:00:00Z")
    private val clock = Clock { time }
    private val context = SecurityContext(
        principal.principalId, "person", principal.issuer, tenant.value, identityId.toString(),
        emptySet(), time.minusSeconds(1), UUID(0, 9).toString(),
    )
    private val unit = CompositionReadProbe(listOf(Tenant(tenant, TenantState.ACTIVE, 1, time)))
    private val item = SchemaSnapshot(
        "item", "", listOf(PropertyDefinition("name", DataType.TEXT, required = true)),
        emptyList(),
    )
    private val resolutions = mutableListOf<Resolution>()
    private val commandLocks = mutableListOf<Pair<Transaction, CommandKey>>()
    private val rightsLocks = mutableListOf<Transaction>()

    /** @spec SPEC-012 Die Policy-Abweisung bleibt am Aufrufer neutral. Die Anlage erreicht keinen Schreibport. */
    @Test
    fun `Policy verweigert die Anlage mit neutralem Fehler vor den Schreibwirkungen`() {
        val identity = person(active = true)
        val policy = PolicyProbe(PolicyDecision.Outcome.DENY)
        val command = itemCreation("anlage-policy")

        val transaction = assertDenied(bindPort(identity, policy), command, identity)

        val asked = policy.questions.single()
        assertSame(transaction, asked.view.transaction)
        assertEquals(TransactionScope.Tenant(tenant), asked.view.scope)
        val request = asked.request
        assertEquals(tenant, request.tenantId)
        assertEquals("object.create", request.action)
        assertEquals(principal, request.subject.principal)
        assertEquals(identity, request.subject.identity)
        assertEquals(ResourceKind.NEW, request.resource.kind)
        assertEquals(item.typeId, request.resource.typeId)
        assertEquals(command.properties, request.resource.proposed)
    }

    /** @spec SPEC-012 Die inaktive Identität erhält die neutrale Abweisung vor Policy- und Schreibwirkung. */
    @Test
    fun `Inaktive Identität erhält bei der Anlage denselben Fehler ohne Policyfrage`() {
        val identity = person(active = false)
        val policy = PolicyProbe(PolicyDecision.Outcome.ALLOW)

        assertDenied(bindPort(identity, policy), itemCreation("anlage-inaktiv"), identity)

        assertTrue(policy.questions.isEmpty())
    }

    private fun itemCreation(commandId: String) = ObjectCreation(
        commandId, item.typeId, mapOf("name" to TypedValue.Text("Mappe")),
    )

    private fun person(active: Boolean) = CallerIdentity(identityId.toString(), IdentityKind.PERSON, active)

    private fun bindPort(identity: CallerIdentity, policy: PolicyProbe): ObjectCommandPort {
        val assignments = mapOf((tenant to actor) to identity)
        val step = DefaultAuthorizationStep(unit, policy, PostgresPolicyDataSource(listOf(item)), clock)
        val authorization = IdentityReadAuthorization(step) { tx, tenantId, owner, claimed, at ->
            val resolved = assignments.getValue(tenantId to owner)
            resolutions += Resolution(tx, tenantId, owner, claimed, at, resolved)
            resolved to ActorRecord(owner.issuer, owner.principalId, identityId, identityId)
        }
        return ObjectComponent(
            unit, objects,
            EventWriter { _, _, _ -> throw AssertionError("Outbox-Zugriff nach abgewiesener Anlage") },
            authorization, audit, CatalogView { id -> item.takeIf { it.typeId == id } }, emptyList(), clock,
            ids = { UUID(0, 10) }, ledger = DefaultCommandLedger(commands, clock), counters = counters,
        )
    }

    private fun assertDenied(port: ObjectCommandPort, command: ObjectCreation, identity: CallerIdentity): Transaction {
        val failure = assertThrows<BlfException> { port.create(context, command) }
        assertEquals(BlfException::class.java, failure.javaClass)
        assertEquals(ErrorCode.ACCESS_DENIED, failure.code)
        assertEquals("ACCESS_DENIED", failure.message)
        assertNull(failure.cause)
        assertTrue(failure.suppressed.isEmpty())

        val tx = unit.transactions.single()
        assertEquals(TransactionScope.Tenant(tenant), tx.scope)
        assertEquals(listOf(CompositionReadProbe.Find(tx, tenant, LockMode.SHARED)), unit.finds)
        assertEquals(listOf(tx), rightsLocks)
        val key = CommandKey(
            tenant, CommandCaller.Principal(actor.issuer, actor.principalId),
            "ObjectCommandPort.create", command.commandId,
        )
        assertEquals(listOf(tx to key), commandLocks)
        assertEquals(listOf(Resolution(tx, tenant, actor, identity.identityId, time, identity)), resolutions)
        return tx
    }

    private val objects = object : ObjectStore by PostgresObjectStore() {
        override fun insert(
            tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
            equalityForms: Map<String, List<EqualityForm>>,
            causes: StandCauses,
        ) = throw AssertionError("Objektspeicherung nach abgewiesener Anlage")
    }

    private val audit = object : AuditWriter {
        override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) =
            throw AssertionError("Fachlicher Audit-Zugriff nach abgewiesener Anlage")
    }

    private val commands = object : CommandStore by PostgresCommandStore() {
        override fun lock(tx: Transaction, tenantId: TenantId, key: CommandKey): CommandRecord? {
            assertEquals(tenant, tenantId)
            commandLocks += tx to key
            return null
        }

        override fun put(tx: Transaction, tenantId: TenantId, record: CommandRecord) =
            throw AssertionError("Befehlsbuchänderung nach abgewiesener Anlage")
    }

    private val counters = object : CounterStore by PostgresCounterStore() {
        override fun lock(
            tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?,
        ): Long {
            assertEquals(tenant, tenantId)
            assertEquals(CounterKey.Rights, counter)
            assertEquals(CounterMode.SHARED, mode)
            assertNull(expected)
            rightsLocks += tx
            return 0
        }
    }

    private data class Resolution(
        val transaction: Transaction,
        val tenant: TenantId,
        val actor: Actor,
        val claimed: String?,
        val at: Instant,
        val identity: CallerIdentity,
    )

    private class PolicyProbe(private val outcome: PolicyDecision.Outcome) : PolicyPort {
        val questions = mutableListOf<PolicyQuestion>()

        override fun decide(view: PolicyReadView, request: PolicyRequest): PolicyDecision {
            questions += PolicyQuestion(view, request)
            return PolicyDecision(outcome)
        }

        override fun decideBatch(view: PolicyReadView, requests: List<PolicyRequest>) =
            requests.map { decide(view, it) }

        override fun decideInstallation(view: PolicyReadView, request: InstallationPolicyRequest): PolicyDecision =
            throw AssertionError("Mandantengebundene Objektanlage")

        override fun deleteTenant(tenantId: TenantId) = throw AssertionError("Objektanlage löscht keinen Mandanten")
    }

    private data class PolicyQuestion(val view: PolicyReadView, val request: PolicyRequest)
}
