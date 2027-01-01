package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Beim Aufruf von `applied` stehen alle Ereignisse der Operation in der Outbox. Grenze: Der Teilnehmer ist ein Double,
 * das den Stand der Outbox aufzeichnet; er sperrt nicht.
 *
 * @spec SPEC-440 Nr. 5 l) Ereignisse über `EventWriter` vor `MutationParticipant.applied`
 */
internal class RelationEventsBeforeParticipantTest : RelationCommandsFixture() {
    private val relation = "RelationChanged.v2"
    private val changed = "ObjectChanged.v2"

    /** Ruft [call] und vergleicht die Arten der neuen Ereignisse mit dem Stand, den der Teilnehmer sah. */
    private fun <T> seen(label: String, types: List<String>, call: () -> T): T {
        val before = state.outbox.size
        outboxWhenApplied.clear()
        val result = call()
        assertEquals(types, state.outbox.drop(before).map { it.second.type }, label)
        assertEquals(state.outbox.map { it.second }, outboxWhenApplied.single(), label)
        return result
    }

    @Test
    fun `am Objektport sind die Ereignisse vor dem Teilnehmer angehaengt`() {
        val port = component(counters = PortCounter)
        val caller = portCaller(tenant)
        val added = seen("createRelation", listOf(relation)) {
            port.createRelation(caller, RelationCreation("anlegen", LINK, n.id, p.id))
        }
        seen("deleteRelation", listOf(relation)) {
            port.deleteRelation(caller, RelationDeletion("entfernen", LINK, added.relationId, 1))
        }
        val title = mapOf("title" to TypedValue.Text("neu"))
        seen("create", listOf(changed, relation)) {
            port.create(caller,
                ObjectCreation("objekt", "note", title, relations = listOf(RelationAddition(LINK, p.id))))
        }
        seen("update", listOf(changed, relation)) {
            port.update(caller, ObjectUpdate("aendern", "note", n.id, 1, title,
                addRelations = listOf(RelationAddition(LINK, q.id))))
        }
        seen("delete", listOf(changed, relation)) { port.delete(caller, ObjectDeletion("loeschen", "note", n.id, 2)) }
    }

    @Test
    fun `am Relationsbefehl eines Prozesses sind die Ereignisse vor dem Teilnehmer angehaengt`() {
        seen(CREATE, listOf(relation)) { run(CREATE, fields(LINK, n.id, p.id)) }
        seen(REPLACE, listOf(relation, relation)) { run(REPLACE, fields(LINK, n.id, q.id, previous = p.id)) }
        seen(DELETE, listOf(relation)) { run(DELETE, fields(LINK, n.id, q.id)) }
    }
}
