package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.SizeDefinition
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Grenzen des Objektports vor dem Schreiben: Textlänge in Codepunkten und verwaltete Typen. */
internal class ObjectCommandBoundaryTest {
    private val tenant = TenantId("registry-a")
    private val state = InMemoryState().apply { tenants += tenant }
    private val unitOfWork = InMemoryUnitOfWork(state)
    private val objects = InMemoryObjects(state)
    private val snapshots = listOf(
        SchemaSnapshot(OBJECT, "", listOf(
            PropertyDefinition("name", DataType.TEXT, required = true),
            PropertyDefinition("glyph", DataType.TEXT, size = SizeDefinition(null, 1)),
        ), emptyList()),
        SchemaSnapshot(MANAGED, "", listOf(PropertyDefinition("name", DataType.TEXT, required = true)), emptyList()),
    )
    private val component = ObjectComponent(
        unitOfWork, objects, OutboxEventWriter(InMemoryOutbox(state)), PermissionAuthorization(state),
        InMemoryAudit(state), CatalogView { typeId -> snapshots.singleOrNull { it.typeId == typeId } },
        listOf(RecordingParticipant(state)), { Instant.parse("2026-12-01T10:00:00Z") },
        ledger = InMemoryLedger(state), counters = SharedCounter, isManagedType = { it == MANAGED },
    )
    private val context = SecurityContext(
        "registry-principal", "USER", "https://idp.example", tenant.value, null,
        setOf("object.create", "object.update", "object.read"), Instant.EPOCH, UUID(0, 7).toString(),
    )

    @Test
    fun `der Objektport zählt Codepunkte vor der verlustfreien Textablage`() {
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

    @Test
    fun `verwalteter Typ weist direkte Befehle nach Berechtigung vor Version und Schema ab`() {
        val managed = ObjectInstance(tenant, UUID(0, 1), MANAGED, "", 1, mapOf("name" to TypedValue.Text("Einheit")))
        unitOfWork.execute(TransactionScope.Tenant(tenant)) { tx -> objects.insert(tx, tenant, managed) }
        val inaccessible = context.copy(permissions = emptySet())
        val create = ObjectCreation("managed-create", MANAGED, managed.properties)
        val stale = ObjectUpdate("managed-update", MANAGED, managed.id, 0, mapOf("name" to TypedValue.Text("changed")))
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { component.create(inaccessible, create) }.code)
        assertEquals(ErrorCode.ACCESS_DENIED, assertThrows<BlfException> { component.update(inaccessible, stale) }.code)
        assertEquals(ErrorCode.MANAGED_TYPE_WRITE_REJECTED,
            assertThrows<BlfException> { component.create(context, create.copy(properties = emptyMap())) }.code)
        assertEquals(ErrorCode.MANAGED_TYPE_WRITE_REJECTED,
            assertThrows<BlfException> { component.update(context, stale) }.code)
        assertEquals(mapOf(Triple(tenant, MANAGED, managed.id) to managed), state.objects)
        assertEquals(listOf(tenant to managed), state.history)
        val rejected = state.audit.filter { it.reasonCode == ErrorCode.MANAGED_TYPE_WRITE_REJECTED.name }
        assertEquals(listOf("OBJECT_CREATE", "OBJECT_UPDATE"), rejected.map { it.action })
        assertTrue(rejected.all { it.outcome == "REJECTED" })
        assertEquals(emptyList<Any>(), state.outbox)
        assertEquals(emptyList<Any>(), state.participated)
        assertEquals(emptyMap<Any, Any>(), state.commands)
    }

    private companion object {
        const val OBJECT = "contract_object"
        const val MANAGED = "org_unit"
    }
}
