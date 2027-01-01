package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.ObjectCreation
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.ObjectWriteChange
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.WriteContext
import io.github.pt9912.openiam.blf.api.WritePath
import io.github.pt9912.openiam.blf.api.WriteValidations
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Handelnde eines Schreibvorgangs: Zwei Einträge in `actors` gehen beide in Wächter und Rechtevergleich ein, der erste
 * stellt den `actor` jedes Audit-Ereignisses. Der zweite steht in der Menge der Urheber vor dem ersten.
 *
 * @spec SPEC-440 Nr. 6 b) mehrere Handelnde und `actor` je Weg
 */
internal class ObjectWriterActorsTest : ObjectCommandsFixture() {
    private val first = ActorRecord("https://idp.example", "z-erster")
    private val second = ActorRecord("https://andere.example", "a-zweiter")
    private val write = WriteContext(
        tenant, CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(second, first)), listOf(first, second), "korrelation",
        WritePath.LEADING_MODULE, WriteValidations.APPLY,
    )
    private val writer = EngineObjectWriter(
        objects, catalog, OutboxEventWriter(InMemoryOutbox(state)), { Instant.EPOCH }, UUID::randomUUID, null,
        versionProvenance = memoryObjects, rights = rights, standCauses = InMemoryStandCauses(state),
    )
    private val expected = Actor("https://idp.example", "z-erster")
    private val level = mapOf("level" to TypedValue.Integer(5))

    @Test
    fun `zwei Handelnde gehen in Waechter und Rechtevergleich ein und der erste steht im Audit`() {
        rightsAnswer = RightsCheck.Allow(setOf(0, 1), emptyList())
        val changes = listOf(
            ObjectWriteChange.Create("note", "3", level), ObjectWriteChange.Update("note", stored.id, 1, "3", level),
        )
        for (change in changes) unitOfWork.execute(scope) { tx ->
            guarded.clear()
            checked.clear()
            val prepared = checkNotNull(writer.prepareMutation(tx, tenant, listOf(change), emptySet()))
            val handle = writer.open(tx, write, listOf(change))
            val planned = writer.plan(handle)
            val hooks = ObjectMutationHooks(listOf(participant), listOf(guard))
            assertEquals(null, hooks.rejection(tx, write) { MutationChange(listOf(planned)) })
            assertEquals(listOf(first, second), guarded.single().first)

            val rejection = ObjectRejectionTarget(tenant, expected, "korrelation", { Instant.EPOCH },
                UUID::randomUUID, "OBJECT_UPDATE", "note", null)
            val result = rights.check(tx, prepared, rightsGuard.open(tx, tenant), Instant.EPOCH, write, planned,
                RelationPlan(emptyList(), emptyList()), rejection)
            assertEquals(listOf(first, second), checked.single().second)
            val both = listOf(first.copy(checked = true), second.copy(checked = true))
            assertEquals(both, result.write.actors)
            assertEquals(both.toSet(), result.write.causes.actors.toSet())

            val applied = writer.afterObjectWrite(handle, result.write, result.audit, rightsChecked = true) { }.first
            assertEquals(listOf(expected), applied.auditEvents.map { it.actor })
            assertEquals(both.toSet(), state.outbox.last().second.causes.actors.toSet())
        }
    }

    /** `apply` des Vertrags und die Ereignisse zu Relation und Löschung nennen ebenfalls den ersten. */
    @Test
    fun `der erste Handelnde steht in jedem Ereignis des Schreibers`() {
        unitOfWork.execute(scope) { tx ->
            val change = ObjectWriteChange.Update("note", stored.id, 1, "3", level)
            val relation = RelationInstance(tenant, UUID(0, 11), "link", stored.id, other.id, 1)
            val events = writer.apply(writer.open(tx, write, listOf(change))).auditEvents + listOf(
                writer.effects.relation(tx, relation, write),
                writer.effects.relation(tx, relation, write, deletionEvent = UUID(0, 12)),
                writer.effects.deletedObject(tx, stored, write),
            )
            assertEquals(listOf("OBJECT_UPDATE", "RELATION_CREATE", "RELATION_DELETE", "OBJECT_DELETE"),
                events.map { it.action })
            assertEquals(setOf(expected), events.map { it.actor }.toSet())
        }
    }

    /** Am Objektport ist der Principal der Handelnde und der einzige Urheber. */
    @Test
    fun `am Objektport steht der Principal im Audit und in den Urhebern`() {
        val port = component(counters = PortCounter)
        val caller = portCaller(tenant)
        val principal = ActorRecord("https://idp.example", "principal")
        val created = port.create(caller, ObjectCreation("anlegen", "note", level))
        val next = mapOf("level" to TypedValue.Integer(6))
        port.update(caller, ObjectUpdate("aendern", "note", created.objectId, 1, next))
        assertEquals(List(2) { Actor("https://idp.example", "principal") }, state.audit.map { it.actor })
        assertEquals(List(2) { listOf(principal) }, checked.map { it.second })
        assertEquals(List(2) { setOf(principal.copy(checked = true)) },
            state.outbox.map { it.second.causes.actors.toSet() })
    }

    /** Am Prozessbefehl handelt der Prozess; die Urheber der Instanz stehen allein in `causes`. */
    @Test
    fun `am Prozessbefehl steht der Prozess im Audit und steht nicht in den Urhebern`() {
        for ((command, fields) in listOf(CREATE to create("level" to TypedValue.Integer(5)),
            UPDATE to update("level" to TypedValue.Integer(5)))) {
            run(command, fields)
            assertEquals(Actor("system", "process"), state.audit.last().actor, command)
            assertEquals(causes.actors.map { it.principalId }.toSet(),
                state.outbox.last().second.causes.actors.map { it.principalId }.toSet(), command)
        }
    }
}
