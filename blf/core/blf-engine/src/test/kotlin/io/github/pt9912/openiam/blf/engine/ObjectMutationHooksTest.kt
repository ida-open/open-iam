package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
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
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ObjectMutationHooksTest {
    private val tenant = TenantId("t")
    private val state = InMemoryState().apply { tenants += tenant }
    private val phases = mutableListOf<String>()
    private val base = PermissionAuthorization(state)
    private var contextRejected = false
    private val authorization = object : AuthorizationStep by base, MutationAuthorizationStep {
        override fun beginMutation(tx: Transaction, context: SecurityContext): Caller {
            phases += "Mandant"
            return base.resolve(tx, context, LockMode.SHARED)
        }

        override fun completeMutation(tx: Transaction, context: SecurityContext, caller: Caller): MutationCaller {
            phases += "Principal"
            if (contextRejected) throw BlfException(ErrorCode.IDENTITY_CONTEXT_MISMATCH)
            return MutationCaller(caller, ActorRecord(caller.principal.issuer, caller.principal.principalId))
        }
    }

    private val memory = InMemoryObjects(state)
    private val objects = object : ObjectStore by memory {
        override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean) =
            memory.find(tx, tenantId, typeId, objectId, forUpdate).also { phases += "Objekt" }
    }
    private val store = InMemoryLedger(state)
    private val ledger = object : CommandLedger by store {
        override fun lookup(tx: Transaction, key: CommandKey, digest: ((String?) -> String)?) =
            store.lookup(tx, key, digest).also { if (it == null) phases += "Ledger" }.let {
                if (it != null) phases += "Wiederholung"
                it
            }
    }
    private val recorder = object : MutationParticipant {
        override fun lock(tx: Transaction, tenantId: TenantId, targets: MutationTargets) {
            requireOwnTenant(tx, tenantId)
            assertEquals("note", targets.objectTypeId)
            phases += "Teilnehmersperre"
        }

        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) {
            requireOwnTenant(tx, tenantId)
            phases += "Mitschreiben"
            state.participated += changes.map { tenantId to it }
        }
    }
    private var permit = true
    private val guard = MutationGuard { _, _, change ->
        assertEquals("note", change.objects.single().after?.typeId)
        phases += "Guard"
        if (permit) MutationVerdict.Allow else MutationVerdict.Reject(ErrorCode.ACCESS_DENIED)
    }
    private val snapshot = SchemaSnapshot("note", "", listOf(PropertyDefinition("title", DataType.TEXT)), emptyList())
    private val port = ObjectComponent(
        InMemoryUnitOfWork(state), objects, OutboxEventWriter(InMemoryOutbox(state)), authorization,
        InMemoryAudit(state), CatalogView { snapshot.takeIf { schema -> schema.typeId == it } }, listOf(recorder),
        { Instant.EPOCH }, ledger = ledger, counters = SharedCounter, guards = listOf(guard),
        versionProvenance = memory,
        standCauses = InMemoryStandCauses(state),
    )
    private val caller = SecurityContext(
        principalId = "writer", principalType = "USER", issuer = "https://idp.example", tenantId = tenant.value,
        identityId = null, permissions = setOf("object.create", "object.update"), authenticatedAt = Instant.EPOCH,
        correlationId = UUID.randomUUID().toString(),
    )
    private val creation = ObjectCreation("create", "note", mapOf("title" to TypedValue.Text("Alt")))

    @Test
    fun `neuer Befehl sperrt Teilnehmer vor Objektlesung und Guard geht dem Mitschreiben voraus`() {
        val created = port.create(caller, creation)
        assertEquals(listOf("Mandant", "Ledger", "Teilnehmersperre", "Principal", "Guard", "Mitschreiben"), phases)
        phases.clear()

        val updated = port.update(caller, ObjectUpdate("update", "note", created.objectId, created.version,
            mapOf("title" to TypedValue.Text("Neu"))))
        assertEquals(listOf("Mandant", "Ledger", "Teilnehmersperre", "Principal", "Objekt", "Guard", "Mitschreiben"),
            phases)
        assertEquals(2L, updated.version)
        assertEquals(TypedValue.Text("Neu"), state.participated.last().second.after.properties.getValue("title"))
    }

    @Test
    fun `verweigerter Guard veraendert weder Objekt noch Mitschreibung`() {
        val created = port.create(caller, creation)
        val before = state.objects.toMap()
        val previousOutbox = state.outbox.toList()
        permit = false
        phases.clear()

        val rejected = assertThrows<BlfException> {
            port.update(caller, ObjectUpdate("update", "note", created.objectId, created.version,
                mapOf("title" to TypedValue.Text("Verweigert"))))
        }
        assertEquals(ErrorCode.ACCESS_DENIED, rejected.code)
        assertEquals(listOf("Mandant", "Ledger", "Teilnehmersperre", "Principal", "Objekt", "Guard"), phases)
        assertEquals(before, state.objects)
        assertEquals(previousOutbox, state.outbox)
        assertEquals(1, state.participated.size)
        assertEquals("REJECTED", state.audit.last().outcome)
    }

    @Test
    fun `Wiederholung prueft den Kontext und durchlaeuft keine Mutationsteilnehmer`() {
        val created = port.create(caller, creation)
        permit = false
        phases.clear()
        assertEquals(created, port.create(caller, creation))
        assertEquals(listOf("Mandant", "Principal", "Wiederholung"), phases)
        assertEquals(1, state.participated.size)
        contextRejected = true
        phases.clear()

        val rejected = assertThrows<BlfException> {
            port.create(caller, creation.copy(properties = mapOf("title" to TypedValue.Text("Andere Eingabe"))))
        }
        assertEquals(ErrorCode.IDENTITY_CONTEXT_MISMATCH, rejected.code)
        assertEquals(listOf("Mandant", "Principal"), phases)
        assertTrue(state.objects.size == 1)
    }
}
