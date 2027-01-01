package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class ObjectPositionCommandTest {
    /** @spec SPEC-440 Nr. 2 c) und d) Ausdrückliche Entfernung und ausgelassene Pseudonymposition am Objektport */
    @Test
    fun `regulärer Objektbefehl unterscheidet leere Nennung und ausgelassene optionale Position`() {
        val tenant = TenantId("a")
        val snapshot = SchemaSnapshot("note", "", listOf(
            PropertyDefinition("title", DataType.TEXT),
            PropertyDefinition("mail", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
        ), emptyList())
        val state = InMemoryState().apply { tenants += tenant }
        val port = ObjectComponent(
            InMemoryUnitOfWork(state), InMemoryObjects(state), OutboxEventWriter(InMemoryOutbox(state)),
            PermissionAuthorization(state), InMemoryAudit(state), { type -> snapshot.takeIf { it.typeId == type } },
            emptyList(), { Instant.EPOCH }, ledger = InMemoryLedger(state), counters = SharedCounter,
        )
        val writer = SecurityContext(
            principalId = "p1", principalType = "USER", issuer = "https://idp.example", tenantId = "a",
            identityId = null, permissions = setOf("object.read", "object.update"), authenticatedAt = Instant.EPOCH,
            correlationId = UUID(0, 3).toString(),
        )
        val id = UUID(0, 5)
        val key = Triple(tenant, "note", id)
        state.objects[key] = ObjectInstance(tenant, id, "note", "", 1,
            mapOf("title" to TypedValue.Text("T"), "mail" to PseudonymizedValue("D1.test.AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA")))
        fun remove(command: String, version: Long) =
            port.update(writer, ObjectUpdate(command, "note", id, version, mapOf("mail" to null)))
        assertEquals(2L, remove("entfernen", 1).version)
        val first = state.objects.getValue(key)
        assertFalse("mail" in first.properties)
        assertEquals(setOf("mail"), state.versionProofs[first]?.changedAttributeIds)
        assertEquals(3L, remove("leer", 2).version)
        val second = state.objects.getValue(key)
        assertEquals(first.properties, second.properties)
        assertEquals(setOf("mail"), state.versionProofs[second]?.changedAttributeIds)
        assertEquals(3L, remove("leer", 2).version)
        assertEquals(3L, port.update(writer, ObjectUpdate("ausgelassen", "note", id, 3, emptyMap())).version)
        assertEquals(listOf(2L, 3L), state.history.map { it.second }.filter { it.id == id }.map { it.version })
    }
}
