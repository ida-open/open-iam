package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

class TextListCommandTest {
    private val tenant = TenantId("a")
    private val state = InMemoryState().apply { tenants += tenant }
    private val authorization = PermissionAuthorization(state)
    private val snapshot = SchemaSnapshot(
        "item", "", listOf(PropertyDefinition("labels", DataType.LIST, elementType = DataType.TEXT)), emptyList(),
    )
    private val component = ObjectComponent(
        InMemoryUnitOfWork(state), InMemoryObjects(state), OutboxEventWriter(InMemoryOutbox(state)), authorization,
        InMemoryAudit(state), StubCatalog(listOf(snapshot)), emptyList(), { Instant.EPOCH },
        ledger = InMemoryLedger(state), counters = SharedCounter,
    )
    private val principal = SecurityContext(
        "p1", "USER", "https://idp.example", tenant.value, null, setOf("object.create", "object.read"),
        Instant.EPOCH, UUID.randomUUID().toString(),
    )

    @Test
    fun `einzelne Surrogate sind kein Replay eines gespeicherten Fragezeichens`() {
        val created = component.create(principal, command("same", "?"))
        val before = authorization.questions.size

        for (invalid in listOf("\uD800", "\uDC00")) {
            val conflict = assertThrows<BlfException> { component.create(principal, command("same", invalid)) }
            assertEquals(ErrorCode.COMMAND_ID_CONFLICT, conflict.code)
        }

        assertEquals(before, authorization.questions.size)
        assertEquals(command("same", "?").properties, component.get(principal, "item", created.objectId).properties)
        assertEquals(1, state.outbox.size)
    }

    @Test
    fun `eine neue Textliste weist einzelne Surrogate ab und behaelt ein gueltiges Paar im Replay`() {
        val failure = assertThrows<BlfException> { component.create(principal, command("new", "x\uD800")) }
        assertEquals(ErrorCode.SCHEMA_VALIDATION_FAILED, failure.code)
        assertEquals(0, state.objects.size)
        assertEquals(0, state.commands.size)

        val valid = command("new", "x\uD83D\uDE80y")
        val created = component.create(principal, valid)
        assertEquals(created, component.create(principal, valid))
        assertEquals(valid.properties, authorization.questions.last().resource.proposed)
        assertEquals(valid.properties, component.get(principal, "item", created.objectId).properties)
        assertEquals(1, state.outbox.size)
    }

    private fun command(id: String, text: String) =
        ObjectCreation(id, "item", mapOf("labels" to ObjectValue.TextList(listOf(text))))
}
