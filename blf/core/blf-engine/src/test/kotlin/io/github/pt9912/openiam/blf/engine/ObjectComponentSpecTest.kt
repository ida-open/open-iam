package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.ObjectWriter
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationQuery
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/**
 * Die Felder und Operationen der Objekt-Ports nach SPEC-440 Nr. 1, soweit die Object-Komponente sie trägt: die
 * `schemaVersion` im Ergebnis und ihre Abweisung (Nr. 2 g)) und das Enden der nicht umgesetzten Operationen, bevor sie
 * etwas schreiben.
 */
class ObjectComponentSpecTest {
    private val state = InMemoryState().apply { tenants += TenantId("a") }
    private val catalog = CatalogView { typeId ->
        if (typeId != "identity") {
            null
        } else {
            SchemaSnapshot("identity", "sha256:one", listOf(
                PropertyDefinition("given_name", DataType.TEXT, required = true),
                PropertyDefinition("due_at", DataType.DATETIME),
            ), emptyList())
        }
    }
    private val component = ObjectComponent(
        InMemoryUnitOfWork(state), InMemoryObjects(state), OutboxEventWriter(InMemoryOutbox(state)),
        PermissionAuthorization(state), InMemoryAudit(state), catalog, listOf(RecordingParticipant(state)),
        { Instant.parse("2026-12-01T10:00:00Z") },
        ledger = InMemoryLedger(state), counters = SharedCounter,
    )
    private val writer = SecurityContext(
        principalId = "p1", principalType = "USER", issuer = "https://idp.example", tenantId = "a", identityId = null,
        permissions = setOf("object.create", "object.update", "object.read"), authenticatedAt = Instant.EPOCH,
        correlationId = UUID.randomUUID().toString(),
    )
    private val name = mapOf("given_name" to TypedValue.Text("Ada"))

    @Test
    fun `das Ergebnis und die gelesene Instanz tragen die Version des Snapshots, Mandant und Kennung`() {
        val created = component.create(writer, ObjectCreation("c-1", "identity", name))
        assertEquals("sha256:one", created.schemaVersion)
        assertEquals(emptyList<Any>(), created.relations + created.decisions)
        val read = component.get(writer, "identity", created.objectId)
        assertEquals(TenantId("a"), read.tenantId)
        assertEquals(created.objectId, read.id)
        assertEquals("sha256:one", read.schemaVersion)
    }

    @Test
    fun `der Writer gibt Subjekt, Aenderung und Auditentwurf vor dem Append an den Aufrufer`() {
        val tenant = TenantId("a")
        val actor = ActorRecord(writer.issuer, writer.principalId)
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(actor))
        val now = Instant.parse("2026-12-01T10:00:00Z")
        val context = WriteContext(tenant, causes, listOf(actor), writer.correlationId,
            WritePath.OBJECT_COMMAND, WriteValidations.APPLY)
        val target: ObjectWriter = EngineObjectWriter(InMemoryObjects(state), catalog,
            OutboxEventWriter(InMemoryOutbox(state)), { now }, UUID::randomUUID, recalculation = null)
        val firstTime = ObjectValue.DateTime(Instant.parse("2026-12-01T10:00:00.123456135Z"))
        val changes = listOf(ObjectWriteChange.Create("identity", null, name + ("due_at" to firstTime)))

        InMemoryUnitOfWork(state).execute(TransactionScope.Tenant(tenant)) { tx ->
            assertEquals(CounterMode.SHARED, target.prepare(tx, tenant, changes))
            val handle = target.open(tx, context, changes)
            assertEquals(null, handle.before)
            val applied = target.apply(handle)
            val result = applied.results.single()
            val event = applied.auditEvents.single()
            assertTrue(result.changed)
            assertEquals(listOf(result.result.objectId), applied.subjects)
            assertEquals(result.result.objectId, applied.changes.single().after.id)
            assertEquals(listOf("OBJECT_CREATE", result.result.objectId.toString(), writer.correlationId),
                listOf(event.action, event.objectRef.id, event.correlationId))
            assertTrue(state.audit.isEmpty() && state.commands.isEmpty() && state.participated.isEmpty())
            assertEquals(listOf("object", "outbox"), state.writes)
            assertThrows<IllegalArgumentException> { target.apply(handle) }

            val sameTime = ObjectValue.DateTime(Instant.parse("2026-12-01T10:00:00.123456987Z"))
            val update = ObjectWriteChange.Update("identity", result.result.objectId, 1, null,
                mapOf("due_at" to sameTime))
            val noOp = target.apply(target.open(tx, context, listOf(update)))
            assertEquals(false, noOp.results.single().changed)
            assertEquals(result.result, noOp.results.single().result)
            assertEquals(listOf("object", "outbox"), state.writes)
        }
    }

    @Test
    fun `eine fremde schemaVersion weist ohne Mutation ab, die des Snapshots und keine gelten`() {
        val other = assertThrows<BlfException> {
            component.create(writer, ObjectCreation("c-1", "identity", name, schemaVersion = "sha256:two"))
        }
        assertEquals(ErrorCode.UNSUPPORTED_CONTRACT_VERSION, other.code)
        assertTrue(state.objects.isEmpty() && state.outbox.isEmpty())
        val created = component.create(writer, ObjectCreation("c-2", "identity", name, schemaVersion = "sha256:one"))
        val stale = assertThrows<BlfException> {
            component.update(
                writer,
                ObjectUpdate("c-3", "identity", created.objectId, 1, name, schemaVersion = "sha256:"),
            )
        }
        assertEquals(ErrorCode.UNSUPPORTED_CONTRACT_VERSION, stale.code)
        assertEquals(1, state.history.size)
    }

    @Test
    fun `die nicht umgesetzten Operationen enden ohne zu schreiben, Relationen im Command ebenso`() {
        val id = UUID.randomUUID()
        val relation = RelationAddition("member_of", id)
        val calls = listOf<() -> Any?>(
            { component.delete(writer, ObjectDeletion("c-1", "identity", id, 1)) },
            { component.createRelation(writer, RelationCreation("c-1", "member_of", id, id)) },
            { component.deleteRelation(writer, RelationDeletion("c-1", "member_of", id, 1)) },
            { component.list(writer, "identity", null, null) },
            { component.getRelation(writer, "member_of", id) },
            { component.listRelations(writer, RelationQuery("member_of", sourceId = id)) },
            { component.create(writer, ObjectCreation("c-1", "identity", name, relations = listOf(relation))) },
            { component.update(writer, ObjectUpdate("c-1", "identity", id, 1, name, addRelations = listOf(relation))) },
            {
                val removal = listOf(RelationToRemove("member_of", id, 1))
                component.update(writer, ObjectUpdate("c-1", "identity", id, 1, name, removeRelations = removal))
            },
        )
        calls.forEach { assertThrows<UnsupportedOperationException> { it() } }
        assertTrue(state.writes.isEmpty(), "${state.writes}")
    }
}
