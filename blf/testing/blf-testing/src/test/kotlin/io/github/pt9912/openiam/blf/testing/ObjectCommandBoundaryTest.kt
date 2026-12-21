package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryStandCauseStore
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Grenzen des Objektports vor dem Schreiben: Textlänge in Codepunkten und verwaltete Typen. */
internal class ObjectCommandBoundaryTest {
    private val tenant = TenantId("registry-a")
    private val world = EngineWorld(tenant)
    private val participated = mutableListOf<ObjectChange>()
    private val participant = object : MutationParticipant {
        override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) {
            participated += changes
        }
    }
    private val snapshots = listOf(
        SchemaSnapshot(OBJECT, "", listOf(
            PropertyDefinition("name", DataType.TEXT, required = true),
            PropertyDefinition("glyph", DataType.TEXT, size = SizeDefinition(null, 1)),
        ), emptyList()),
        SchemaSnapshot(MANAGED, "", listOf(PropertyDefinition("name", DataType.TEXT, required = true)), emptyList()),
    )
    private val now = Instant.parse("2026-12-01T10:00:00Z")
    private val component = ObjectComponent(
        world.memoryUnitOfWork, world.objects, OutboxEventWriter(world.outbox), world.authorization, world.audit,
        CatalogView { typeId -> snapshots.singleOrNull { it.typeId == typeId } }, listOf(participant), { now },
        ledger = world.ledger { now }, counters = world.counters, isManagedType = { it == MANAGED },
        standCauses = MemoryStandCauseStore(),
    )
    private val context = SecurityContext(
        "registry-principal", "USER", "https://idp.example", tenant.value, null,
        setOf("object.create", "object.update", "object.read"), Instant.EPOCH, UUID(0, 7).toString(),
    )

    /**
     * @spec SPEC-460 Nr. 8
     * @spec SPEC-254 Nr. 5
     * @spec SPEC-443 Nr. 3
     */
    @Test
    fun `der Objektport misst Text in Codepunkten und weist ein einzelnes Surrogat ab`() {
        for ((name, value) in listOf("nullzeichen" to "\u0000", "zeichen" to "😀")) {
            val properties = mapOf("name" to TypedValue.Text(name), "glyph" to TypedValue.Text(value))
            val result = component.create(context, ObjectCreation(name, OBJECT, properties))
            assertEquals(TypedValue.Text(value), component.get(context, OBJECT, result.objectId).properties["glyph"])
        }
        val tooLong = mapOf("name" to TypedValue.Text("zu-lang"), "glyph" to TypedValue.Text("😀\u0000"))
        val denied = assertThrows<BlfException> { component.create(context, ObjectCreation("zu-lang", OBJECT, tooLong)) }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, denied.code)
        val replacement = ObjectCreation("surrogat-replay", OBJECT,
            mapOf("name" to TypedValue.Text("surrogat-replay"), "glyph" to TypedValue.Text("?")))
        component.create(context, replacement)
        val malformed = replacement.copy(properties = replacement.properties + ("glyph" to TypedValue.Text("\uD800")))
        val fresh = assertThrows<BlfException> { component.create(context, malformed.copy(commandId = "surrogat")) }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, fresh.code)
        val replay = assertThrows<BlfException> { component.create(context, malformed) }
        assertEquals(ErrorCode.COMMAND_ID_CONFLICT, replay.code)
    }

    /** @spec SPEC-440 Nr. 5 e) bis h) */
    @Test
    fun `verwalteter Typ weist direkte Befehle nach Berechtigung vor Version und Schema ab`() {
        val managed = ObjectInstance(tenant, UUID(0, 1), MANAGED, "", 1, mapOf("name" to TypedValue.Text("Einheit")))
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> world.objects.insertFixture(tx, tenant, managed) }
        val inaccessible = context.copy(permissions = emptySet())
        val create = ObjectCreation("managed-create", MANAGED, managed.properties)
        val stale = ObjectUpdate("managed-update", MANAGED, managed.id, 0, mapOf("name" to TypedValue.Text("changed")))
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { component.create(inaccessible, create) }.code)
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { component.update(inaccessible, stale) }.code)
        assertEquals(ErrorCode.MANAGED_TYPE_WRITE_REJECTED,
            assertThrows<BlfException> { component.create(context, create.copy(properties = emptyMap())) }.code)
        assertEquals(ErrorCode.MANAGED_TYPE_WRITE_REJECTED,
            assertThrows<BlfException> { component.update(context, stale) }.code)
        val state = world.state
        assertEquals(mapOf(Triple(tenant, MANAGED, managed.id) to managed), state.objects)
        assertEquals(listOf(managed), state.history)
        val rejected = state.audit.filter { it.reasonCode == ErrorCode.MANAGED_TYPE_WRITE_REJECTED.name }
        assertEquals(listOf("OBJECT_CREATE", "OBJECT_UPDATE"), rejected.map { it.action })
        assertTrue(rejected.all { it.outcome == "REJECTED" })
        assertEquals(emptyList<Any>(), state.outbox)
        assertEquals(emptyList<Any>(), participated)
        assertEquals(emptyMap<Any, Any>(), state.commands)
    }

    private companion object {
        const val OBJECT = "contract_object"
        const val MANAGED = "org_unit"
    }
}
