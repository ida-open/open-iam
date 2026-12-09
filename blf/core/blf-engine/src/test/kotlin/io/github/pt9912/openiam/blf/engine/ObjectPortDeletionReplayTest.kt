package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.testing.ObjectRights
import io.github.pt9912.openiam.blf.testing.RelationDeclaration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Der echte Ledger entzieht bei erfolgreicher Löschung die werttragenden Digests (SPEC-443 Nr. 7). */
class ObjectPortDeletionReplayTest {
    private val fixture = ObjectPortKernelFixture().apply {
        declareType("item", setOf("name", "note"))
        declareRelation(RelationDeclaration("link", "item", "item"))
    }
    private val tenant = TenantId("replay-delete")
    private val rights = ObjectRights(
        readTypes = setOf("item"), create = setOf("item"), update = setOf("item"), delete = setOf("item"),
        createRelation = setOf("link"),
    )
    private val context = fixture.principal(tenant, "operator", rights)
    private val component = fixture.component
    private val state = fixture.state
    private val values = mapOf("name" to TypedValue.Text("name"))

    @Test
    fun `Löschen entzieht Wertdigests und lässt Kennungsreplay mit gleichem Ergebnis zu`() {
        val create = ObjectCreation("source", "item", values)
        val id = component.create(context, create).objectId
        val target = component.create(context, ObjectCreation("target", "item", values)).objectId
        val value = ObjectUpdate("value", "item", id, 1, mapOf("note" to TypedValue.Text("value")))
        component.update(context, value)
        val nullOnly = ObjectUpdate("null-only", "item", id, 2, mapOf("note" to null))
        val removalOfValue = component.update(context, nullOnly)
        val link = RelationCreation("link", "link", id, target)
        val relation = component.createRelation(context, link)
        val delete = ObjectDeletion("delete", "item", id, 3)
        val deleted = component.delete(context, delete)
        val before = state.snapshot()

        conflict { component.create(context, create) }
        conflict { component.update(context, value) }
        assertEquals(removalOfValue, component.update(context, nullOnly))
        assertEquals(relation, component.createRelation(context, link))
        assertEquals(deleted, component.delete(context, delete))
        assertEquals(before.outbox, state.outbox)
        assertEquals(before.audit, state.audit)
        assertTrue(state.objects.values.none { it.id == id })
        val digests = state.commands.values.associate { it.key.commandId to it.digest }
        assertEquals(setOf("source", "value"), digests.filterValues { it == null }.keys)
    }

    @Test
    fun `ein Altbestand mit Objekt-Subject wird auch bei unbekanntem Wertanteil entzogen`() {
        val id = component.create(context, ObjectCreation("source", "item", values)).objectId
        val empty = ObjectUpdate("old", "item", id, 1, emptyMap())
        component.update(context, empty)
        val legacyKey = state.commands.keys.single { it.commandId == empty.commandId }
        val legacy = state.commands.getValue(legacyKey).copy(subjects = listOf(id))
        state.commands[legacyKey] = legacy
        component.delete(context, ObjectDeletion("delete", "item", id, 1))

        conflict { component.update(context, empty) }
        assertEquals(legacy.copy(digest = null, macKeyId = null), state.commands[legacyKey])
    }

    @Test
    fun `Rollback der Löschung hält den alten Digest beim Objekt`() {
        val creation = ObjectCreation("source", "item", values)
        val stored = component.create(context, creation)
        val before = state.snapshot()
        fixture.audit.failWith = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, assertThrows<BlfException> {
            component.delete(context, ObjectDeletion("delete", "item", stored.objectId, 1))
        }.code)
        assertEquals(before.commands, state.commands)
        assertEquals(before.objects, state.objects)
        assertEquals(before.deletions, state.deletions)
        assertEquals(before.outbox, state.outbox)
        fixture.audit.failWith = null
        assertEquals(stored, component.create(context, creation))
    }

    private fun conflict(work: () -> Any) {
        assertEquals(ErrorCode.COMMAND_ID_CONFLICT, assertThrows<BlfException> { work() }.code)
    }
}
