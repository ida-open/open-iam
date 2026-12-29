package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.UnreadableEvent
import io.github.pt9912.openiam.blf.process.ProcessKernel
import io.github.pt9912.openiam.blf.process.StepOutcome
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.function.Executable

/** Der Schreiber stellt die Felder, aus denen der Prozesskern das Objekt bestimmt. */
class FrameworkStartTest {
    private val subject = UUID.fromString("6f1c2a9e-3b57-4d0a-9c1e-8a4f2b7d5e10")
    private val other = UUID(12, 14)
    private val emitted = "Fertig.v1"

    private data class Event(val name: String, val field: String, val type: String, val ownAggregate: Boolean)

    private val events = listOf(
        Event("IdentityLifecycleChanged.v1", "identityId", "identity", true),
        Event("RoleChanged.v1", "roleId", "role", true),
        Event("AccessRequestChanged.v1", "identityId", "identity", false),
        Event("SodConflictDetected.v1", "identityId", "identity", true),
        Event("DeputyshipChanged.v1", "representedIdentityId", "identity", false),
        Event("AccessOfferChanged.v1", "offerId", "access_offer", true),
        Event("AccessGrantChanged.v1", "identityId", "identity", false),
        Event("ServiceIdentityResponsibilityLost.v1", "serviceIdentityId", "identity", true),
    )

    private fun world(type: String) = ProcessWorld(
        eventTypes = listOf(EventTypeDeclaration(type, false), EventTypeDeclaration(emitted, true)),
        literalFields = mapOf("identityId" to subject, "roleId" to other),
    )

    private fun Event.definition() =
        """{"formatVersion":"1","packageId":"p","version":"1","schemaRefs":["$type"],
           "rules":[{"ruleId":"regel","typeId":"$type","when":{"op":"literal","type":"BOOLEAN","value":true},
             "effect":{"kind":"DECIDE","decision":"SEEN","explanation":"test"}}],
           "processes":[{"id":"lauf","trigger":{"eventType":"$name"},
             "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"regel"}]}]}"""

    private fun ProcessWorld.append(
        tenant: TenantId, name: String, aggregate: UUID, payload: Map<String, Any>, expected: UUID?,
    ) {
        val id = UUID.randomUUID()
        val draft = EventDraft(id, name, aggregate, 1, clock.now(), "start", (expected ?: aggregate).toString(),
            payload, ProcessWorld.CAUSES)
        satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
            eventWriter().append(tx, tenant, draft)
            val row = satz.records.find(tx, tenant, ProcessKernel.TABLE, RecordQuery(limit = 2)).records.single()
            assertEquals(RecordValue.Uuid(id), row.fields["trigger_event_id"], name)
            assertEquals(expected?.let(RecordValue::Uuid), row.fields["subject_id"], name)
        }
        assertEquals(id, outboxRows(tenant).single().eventId, name)
    }

    /**
     * @spec SPEC-440 Nr. 6 h)
     * @spec SPEC-465 Nr. 4
     */
    @Test
    fun `die Regel erhält das Objekt der Zeile aus dem Commit des Schreibers`() = assertAll(events.map { event ->
        Executable {
            val world = world(event.name)
            val tenant = world.tenant("objekt", event.definition())
            val kernel = world.kernel()
            world.satz.unit.execute(TransactionScope.Tenant(tenant)) { tx ->
                world.objects.insert(tx, tenant, ObjectInstance(tenant, subject, event.type, "1", 1, emptyMap()),
                    causes = mapOf("\$id" to ProcessWorld.CAUSES))
            }
            world.append(tenant, event.name, if (event.ownAggregate) subject else other,
                mapOf(event.field to subject.toString()), subject)
            val observed = mutableListOf<UUID?>()
            world.beforeEvaluation = { observed.add(it) }
            assertEquals(StepOutcome.STEPPED, kernel.step(kernel.claim(tenant).single()), event.name)
            assertEquals(listOf(subject), observed, event.name)
            assertEquals("COMPLETED", world.field(world.instances(tenant).single(), "status"))
        }
    })

    /**
     * @spec SPEC-440 Nr. 6 h)
     * @spec SPEC-465 Nr. 4
     */
    @Test
    fun `ein fehlendes oder unlesbares Objekt bricht die Schreibtransaktion ab`() = assertAll(events.flatMap { event ->
        listOf(null, "unlesbar", subject.toString().uppercase()).map { value ->
            Executable {
                val world = world(event.name)
                val tenant = world.tenant("fehler", event.definition())
                val payload = value?.let { mapOf(event.field to it) }.orEmpty()
                val failure = assertThrows<UnreadableEvent>("$event $value") {
                    world.append(tenant, event.name, if (event.ownAggregate) subject else other, payload, subject)
                }
                assertEquals(event.field, failure.field)
                assertTrue(world.instances(tenant).isEmpty())
                assertTrue(world.outboxRows(tenant).isEmpty())
            }
        }
    })

    /**
     * @spec SPEC-440 Nr. 6 h)
     * @spec SPEC-465 Nr. 4
     * @spec SPEC-462 Nr. 2 b)
     */
    @Test
    fun `ohne Objekt wirkt der Literalbefehl einmal und das Ereignis nennt die Instanz`() {
        val types = listOf("SourceRunHeld.v1", "RecertificationCampaignChanged.v1", "RecertificationEscalated.v1")
        assertAll(types.map { type ->
            Executable {
                val world = world(type)
                val tenant = world.tenant("objektlos", """{"formatVersion":"1","packageId":"p","version":"1",
                    "processes":[{"id":"lauf","trigger":{"eventType":"$type"},"steps":[
                    {"stepId":"zuweisen","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE","fields":{
                    "identityId":{"op":"literal","type":"UUID","value":"$subject"},
                    "roleId":{"op":"literal","type":"UUID","value":"$other"}}},
                    {"stepId":"melden","type":"EMIT_EVENT","eventType":"$emitted"}]}]}""")
                val kernel = world.kernel()
                val field = if (type == "SourceRunHeld.v1") "runId" else "campaignId"
                world.append(tenant, type, other, mapOf(field to other.toString()), null)
                repeat(2) { assertEquals(StepOutcome.STEPPED, kernel.step(kernel.claim(tenant).single())) }
                assertTrue(kernel.claim(tenant).isEmpty())
                assertEquals(listOf(tenant to subject), world.assigned)
                val row = world.instances(tenant).single()
                assertNull(row.fields["subject_id"])
                assertEquals("COMPLETED", world.field(row, "status"))
                val event = world.outboxRows(tenant).single { it.type == emitted }
                assertEquals(row.fields["instance_id"], RecordValue.Uuid(event.aggregateId))
                val payload = (JsonReader.read(event.body.decodeToString()) as Map<*, *>)["payload"] as Map<*, *>
                assertEquals(setOf("instanceId", "definitionId"), payload.keys)
                assertEquals(event.aggregateId.toString(), payload["instanceId"])
            }
        })
    }
}
