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
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.ObjectWriter
import io.github.pt9912.openiam.blf.api.PropertyDefinition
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

/** Snapshot-Version am Objektport und Ergebnis des internen `ObjectWriter`. */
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

    /**
     * Die Anlage ohne Versionsangabe und der Leseaufruf liefern die Version des Snapshots.
     *
     * @spec SPEC-440 Nr. 1 und Nr. 2 g) Snapshot-Version in Ergebnis und gelesener Instanz
     */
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

    /**
     * Der Writer liefert Ergebnis, Subjekt und Auditentwurf. Die Outbox erhält den Eintrag, der Aufrufer erhält das
     * Audit zum Anhängen. Bei gleicher Zeit in der Speicherauflösung liefert der Writer das vorhandene Ergebnis.
     *
     * @spec SPEC-440 Nr. 6 a), c) und e) Schreibresultat, Subjekt und zurückgegebener Auditentwurf ohne Audit-Append
     */
    @Test
    fun `der Writer gibt Subjekt, Aenderung und Auditentwurf vor dem Append an den Aufrufer`() {
        val tenant = TenantId("a")
        val actor = ActorRecord(writer.issuer, writer.principalId)
        val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(actor))
        val now = Instant.parse("2026-12-01T10:00:00Z")
        val context = WriteContext(tenant, causes, listOf(actor), writer.correlationId,
            WritePath.OBJECT_COMMAND, WriteValidations.APPLY)
        val target: ObjectWriter = EngineObjectWriter(InMemoryObjects(state), catalog,
            OutboxEventWriter(InMemoryOutbox(state)), { now }, UUID::randomUUID, recalculation = null,
            standCauses = InMemoryStandCauses(state))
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

    /**
     * Anlage und Änderung mit fremder Snapshot-Version ergeben `UNSUPPORTED_CONTRACT_VERSION`. Nach der ersten
     * Abweisung sind Objekt- und Outbox-Bestand leer. Nach der Anlage und dem abgewiesenen Änderungsversuch
     * enthält die Historie einen Eintrag.
     *
     * @spec SPEC-440 Nr. 2 g) Fremde und passende schemaVersion
     */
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

}

internal class ObjectMutationBindingTest : ObjectCommandsFixture() {
    /**
     * @spec SPEC-300 Nr. 3 e) Die Sperrwahl am Objektport setzt die Möglichkeit der Vorprüfung voraus.
     */
    @Test
    fun `gebundene Sperrwahl braucht die Mandantenregistry`() {
        component()
        component(bound = null, tenants = null)
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, assertThrows<BlfException> { component(tenants = null) }.code)
    }
}
