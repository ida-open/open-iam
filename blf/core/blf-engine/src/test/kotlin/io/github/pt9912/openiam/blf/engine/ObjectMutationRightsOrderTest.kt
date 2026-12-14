package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditRightsChange
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CalculatedAttributeRef
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ModelStand
import io.github.pt9912.openiam.blf.api.MutationAuthorizationStep
import io.github.pt9912.openiam.blf.api.MutationCaller
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.MutationVerdict
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectWriteResult
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RightsChange
import io.github.pt9912.openiam.blf.api.RightsChangeGuard
import io.github.pt9912.openiam.blf.api.RightsChangeHandle
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Phasen eines rechtewirksamen Objektbefehls nach SPEC-440 Nr. 5: Rechtezähler im vorbereiteten Modus a),
 * `RightsChangeGuard.open` vor dem ersten Lesen eines Objekts d), Version g) und `MutationGuard` i) vor
 * `RightsChangeGuard.check` k), Schreiben und Mitschreiben l) danach.
 */
class ObjectMutationRightsOrderTest {
    private val tenant = TenantId("t")
    private val state = InMemoryState().apply { tenants += tenant }
    private val phases = mutableListOf<String>()
    private val base = PermissionAuthorization(state)
    private val authorization = object : AuthorizationStep by base, MutationAuthorizationStep {
        override fun beginMutation(tx: Transaction, context: SecurityContext): Caller {
            phases += "Mandant"
            return base.resolve(tx, context, LockMode.SHARED)
        }

        override fun completeMutation(tx: Transaction, context: SecurityContext, caller: Caller): MutationCaller {
            phases += "Principal"
            return MutationCaller(caller, ActorRecord(caller.principal.issuer, caller.principal.principalId))
        }
    }
    private val memory = InMemoryObjects(state)
    private val objects = object : ObjectStore by memory {
        override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
            memory.find(tx, tenantId, typeId, objectId, forUpdate).also { phases += "Objekt" }
    }
    private val counters = object : CounterStore {
        override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?):
            Long {
            requireOwnTenant(tx, tenantId)
            assertEquals(CounterKey.Rights, counter)
            phases += "Rechtezähler $mode"
            return 0
        }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
    }
    private val participant = object : MutationParticipant {
        override fun lock(tx: Transaction, tenantId: TenantId, targets: MutationTargets) {
            requireOwnTenant(tx, tenantId)
            phases += "Teilnehmersperre"
        }

        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) {
            requireOwnTenant(tx, tenantId)
            phases += "Mitschreiben"
            state.participated += changes.map { tenantId to it }
        }
    }
    private var permit = true
    private val guard = MutationGuard { _, _, _ ->
        phases += "MutationGuard"
        if (permit) MutationVerdict.Allow else MutationVerdict.Reject(ErrorCode.ACCESS_DENIED)
    }
    private var advantage = false
    private val rightsGuard = object : RightsChangeGuard {
        override fun open(tx: Transaction, tenantId: TenantId): RightsChangeHandle {
            requireOwnTenant(tx, tenantId)
            phases += "Rechte öffnen"
            return object : RightsChangeHandle {}
        }

        override fun check(
            tx: Transaction, handle: RightsChangeHandle, change: RightsChange, actors: List<ActorRecord>,
        ): RightsCheck {
            phases += "Rechte prüfen"
            return if (advantage) RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED) else RightsCheck.Allow(setOf(0))
        }
    }
    private val snapshot = SchemaSnapshot("note", "", listOf(PropertyDefinition("title", DataType.TEXT)), emptyList())
    private val catalog = CatalogView { snapshot.takeIf { schema -> schema.typeId == it } }
    private val model = ObjectMutationModel(
        ModelStand("policy", "1", 1), setOf(CalculatedAttributeRef("note", "title")), emptySet(),
    )
    private val rights = ObjectMutationRights(
        RuleStands(catalog, ProcessDeclarations(emptyList())),
        { tx, tenant -> requireOwnTenant(tx, tenant); model },
        { tx, tenant -> requireOwnTenant(tx, tenant); RecalculationRights(null, emptyMap()) },
        rightsGuard,
    )
    private val port = ObjectComponent(
        InMemoryUnitOfWork(state), objects, OutboxEventWriter(InMemoryOutbox(state)), authorization,
        InMemoryAudit(state), catalog, listOf(participant), { Instant.EPOCH }, ledger = InMemoryLedger(state),
        counters = counters, guards = listOf(guard), rightsMutation = rights,
    )
    private val caller = SecurityContext(
        principalId = "writer", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("object.create", "object.update"), authenticatedAt = Instant.EPOCH,
        correlationId = UUID.randomUUID().toString(),
    )

    private fun created(): ObjectWriteResult =
        port.create(caller, ObjectCreation("create", "note", mapOf("title" to TypedValue.Text("Alt")))).also {
            phases.clear()
        }

    private fun update(created: ObjectWriteResult, expectedVersion: Long = created.version) =
        ObjectUpdate("update", "note", created.objectId, expectedVersion, mapOf("title" to TypedValue.Text("Neu")))

    private val opening = listOf("Rechtezähler ADVANCE", "Mandant", "Teilnehmersperre", "Principal")

    /** Das Audit einer fachlichen Abweisung schreibt eine eigene Transaktion mit geteilter Sperre (SPEC-442). */
    private val auditTransaction = listOf("Rechtezähler SHARED")

    /** Rot, wenn der Guard nach dem ersten Lesen öffnet oder vor `MutationGuard` prüft. */
    @Test
    fun `zulässige Änderung öffnet vor dem Objekt und prüft nach Version und MutationGuard`() {
        val created = created()
        assertEquals(2L, port.update(caller, update(created)).version)
        assertEquals(
            opening + listOf("Rechte öffnen", "Objekt", "MutationGuard", "Rechte prüfen", "Mitschreiben"),
            phases,
        )
    }

    /** Rot, wenn die Rechteprüfung der Versionsprüfung vorausgeht. */
    @Test
    fun `veraltete Version endet vor der Rechteprüfung`() {
        val created = created()
        advantage = true
        val failure = assertThrows<BlfException> { port.update(caller, update(created, expectedVersion = 0)) }
        assertEquals(ErrorCode.OBJECT_VERSION_CONFLICT, failure.code)
        assertEquals(opening + listOf("Rechte öffnen", "Objekt"), phases)
    }

    /** Rot, wenn die Rechteprüfung dem `MutationGuard` vorausgeht. */
    @Test
    fun `Abweisung des MutationGuard endet vor der Rechteprüfung`() {
        val created = created()
        advantage = true
        permit = false
        val failure = assertThrows<BlfException> { port.update(caller, update(created)) }
        assertEquals(ErrorCode.ACCESS_DENIED, failure.code)
        assertEquals(opening + listOf("Rechte öffnen", "Objekt", "MutationGuard") + auditTransaction, phases)
    }

    /** Rot, wenn eine Wirkung vor der Rechteprüfung geschrieben wird oder die Abweisung ohne Audit bleibt. */
    @Test
    fun `Abweisung zu eigenen Gunsten hinterlässt allein ihr Audit`() {
        val created = created()
        val objectsBefore = state.objects.toMap()
        val outboxBefore = state.outbox.toList()
        val participatedBefore = state.participated.toList()
        val commandsBefore = state.commands.toMap()
        val historyBefore = state.history.toList()
        advantage = true
        val failure = assertThrows<BlfException> { port.update(caller, update(created)) }
        assertEquals(ErrorCode.OWN_ADVANTAGE_REJECTED, failure.code)
        assertEquals(
            opening + listOf("Rechte öffnen", "Objekt", "MutationGuard", "Rechte prüfen") + auditTransaction, phases,
        )
        assertEquals(objectsBefore, state.objects)
        assertEquals(outboxBefore, state.outbox)
        assertEquals(participatedBefore, state.participated)
        assertEquals(commandsBefore, state.commands)
        assertEquals(historyBefore, state.history)
        val audit = state.audit.last()
        assertEquals(listOf("REJECTED", "OWN_ADVANTAGE_REJECTED"), listOf(audit.outcome, audit.reasonCode))
        assertEquals(AuditRightsChange(listOf("title"), emptyList()), audit.rightsChange)
    }
}
