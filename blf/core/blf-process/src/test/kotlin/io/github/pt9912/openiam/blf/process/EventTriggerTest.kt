package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.UnreadableEvent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/** Auslösendes Objekt, `typeId` und `change` aus Umschlag und Inhalt der Zeile. */
class EventTriggerTest {

    /** @spec SPEC-465 Nr. 4 */
    @Test
    fun `die Instanzkennung steht allein ohne Objekt für das Aggregat`() {
        val instance = UUID(7, 3)
        fun read(aggregate: UUID, payload: String): EventTrigger {
            val json = """{"aggregateId":"$aggregate","payload":{$payload},"correlationId":"c"}"""
            return EventTrigger.read(UUID(1, 1), "Gemeldet.v1", json.toByteArray(), at, Events.CAUSES, null, true)
        }
        val origin = """"instanceId":"$instance""""
        assertNull(read(instance, origin).subjectId)
        assertEquals(objectId, read(objectId, origin).subjectId)
        assertEquals(instance, read(instance, """$origin,"typeId":"ticket"""").subjectId)
        for (invalid in listOf("", """"instanceId":"falsch"""", """$origin,"typeId":42""")) {
            assertThrows<UnreadableEvent> { read(objectId, invalid) }
        }
        for (aggregate in listOf("", """"aggregateId":"falsch",""")) {
            val json = """{$aggregate"payload":{$origin},"correlationId":"c"}"""
            assertThrows<UnreadableEvent> {
                EventTrigger.read(UUID(1, 1), "Gemeldet.v1", json.toByteArray(), at, Events.CAUSES, null, true)
            }
        }
    }

    private val at = Instant.parse("2026-12-03T10:00:00.123Z")
    private val objectId = UUID.fromString("00000000-0000-0000-0000-0000000000a1")
    private val assignmentId = UUID.fromString("00000000-0000-0000-0000-0000000000c1")

    /**
     * @spec SPEC-465 Nr. 4
     * @spec SPEC-440 Nr. 6 h)
     */
    @Test
    fun `ObjectChanged v2 - das Objekt ist aggregateId, typeId und change stehen in payload`() {
        val entry = Events.objectChanged(objectId, "identity", "UPDATED", "corr", at)

        val trigger = EventTrigger.of(entry)

        assertEquals(
            listOf<Any?>(objectId, "identity", "UPDATED", "corr", at, entry.eventId, Events.CAUSES),
            listOf(trigger.subjectId, trigger.typeId, trigger.change, trigger.correlationId, trigger.occurredAt, trigger.eventId, trigger.causes),
        )
    }

    /**
     * Quelle, Ziel und Aggregat tragen verschiedene Kennungen.
     *
     * @spec SPEC-465 Nr. 4
     */
    @Test
    fun `RelationChanged v2 liest die Quelle, die Relationsart und die Änderung`() {
        val entry = Events.entry(
            "RelationChanged.v2", assignmentId,
            mapOf(
                "relationTypeId" to "member_of", "change" to "DELETED", "sourceId" to objectId.toString(),
                "targetId" to UUID(0, 0xb1).toString(),
            ),
            "corr", at,
        )

        val trigger = EventTrigger.of(entry)

        assertEquals(
            listOf<Any?>(objectId, null, "DELETED", "member_of", null),
            listOf(trigger.subjectId, trigger.typeId, trigger.change, trigger.relationTypeId, trigger.objectVersion),
        )
    }

    /**
     * @spec SPEC-465 Nr. 4
     * @spec SPEC-440 Nr. 6 h)
     */
    @Test
    fun `RoleAssignmentChanged v1 liest das ausloesende Objekt allein aus payload identityId`() {
        val identityId = UUID.fromString("00000000-0000-0000-0000-0000000000b1")
        val routingKey = "00000000-0000-0000-0000-0000000000b2"
        val entry = Events.entry(
            "RoleAssignmentChanged.v1", assignmentId,
            mapOf(
                "assignmentId" to assignmentId.toString(), "identityId" to identityId.toString(),
                "roleId" to UUID.randomUUID().toString(), "state" to "ACTIVE", "validFrom" to "2026-12-03T10:00:00.123Z",
            ),
            "corr", at, key = routingKey,
        )

        // Der abweichende Routing-Schlüssel lässt eine Ableitung aus der Outbox-Spalte in der Probe auffallen.
        val trigger = EventTrigger.of(entry)

        assertEquals(listOf<Any?>(identityId, "identity", null, "RoleAssignmentChanged.v1"), listOf(trigger.subjectId, trigger.typeId, trigger.change, trigger.type))
    }

    /**
     * @spec SPEC-465 Nr. 4
     * @spec SPEC-440 Nr. 6 h)
     */
    @Test
    fun `ein Typ ohne Objekt oder ohne Erzeuger hat kein ausloesendes Objekt`() {
        val entry = Events.entry("RecertificationEscalated.v1", assignmentId, mapOf("campaignId" to assignmentId.toString()), "corr", at)

        assertNull(EventTrigger.of(entry).subjectId)
    }

    /**
     * Fehlt einer Outbox-Zeile `RoleAssignmentChanged.v1` das Pflichtfeld `payload.identityId`, ist sie nicht lesbar:
     * `EventTrigger.of`, das Lesen der Zeile ohne Messaging-Adapter, wirft `UnreadableEvent`, eine Ausnahme ohne
     * Fehlercode. Dass dabei keine Instanz entsteht und die Ausnahme den Schreiber in seiner Transaktion erreicht,
     * prüft `ProcessKernelTest` „eine nicht lesbare Zeile legt keine Instanz an und erreicht den Schreiber“; den
     * Brokerweg prüft `ProcessBrokerIntakeTest` in `blf-testing`.
     *
     * @spec SPEC-440 Nr. 6 h)
     * @spec SPEC-465 Nr. 4
     */
    @Test
    fun `ein Inhalt ohne payload des Typs ist ein Fehler des Schreibers`() {
        val entry = Events.entry("RoleAssignmentChanged.v1", assignmentId, mapOf("state" to "ACTIVE"), "corr", at)

        val failure = assertThrows<UnreadableEvent> { EventTrigger.of(entry) }
        assertEquals("identityId", failure.field)
    }

    /**
     * Die Ereignisversion kommt aus `aggregateVersion` des Umschlags allein bei `ObjectChanged.v2`; bei einem anderen
     * Typ fehlt sie.
     *
     * @spec SPEC-124
     * @spec SPEC-465 Nr. 1
     */
    @Test
    fun `die Ereignisversion ist aggregateVersion eines ObjectChanged v2`() {
        val changed = Events.objectChanged(objectId, "identity", "UPDATED", "corr", at, aggregateVersion = 9)
        val first = Events.objectChanged(objectId, "identity", "CREATED", "corr", at, aggregateVersion = 1)
        val other = Events.entry(
            "RoleAssignmentChanged.v1", assignmentId, mapOf("identityId" to objectId.toString()), "corr", at,
            aggregateVersion = 9,
        )

        assertEquals(9L, EventTrigger.of(changed).objectVersion)
        assertEquals(1L, EventTrigger.of(first).objectVersion)
        assertNull(EventTrigger.of(other).objectVersion)
    }

    /**
     * Fehlt ein Feld, das der Kern liest, oder verletzt es seine Form, ist der Inhalt nicht lesbar; die Ausnahme nennt
     * das Feld. Eine UUID gilt allein in ihrer kanonischen Schreibweise. Gelesen wird wie auf dem Brokerweg, ohne
     * Objekt aus der Zeile.
     *
     * @spec SPEC-465 Nr. 1
     * @spec SPEC-465 Nr. 4
     * @spec SPEC-429 Nr. 6
     */
    @Test
    fun `ein fehlendes oder ungueltiges Feld, das der Kern liest, macht den Inhalt nicht lesbar`() {
        val objectChanged = mapOf(
            "aggregateId" to objectId.toString(), "aggregateVersion" to 9L, "correlationId" to "corr",
            "payload" to mapOf("typeId" to "identity", "change" to "UPDATED"),
        )
        val role = objectChanged - "aggregateVersion" + ("payload" to mapOf("identityId" to objectId.toString()))
        val relation = objectChanged + ("payload" to mapOf(
            "change" to "CREATED", "sourceId" to objectId.toString(), "relationTypeId" to "x_abteilung",
        ))
        fun payload(base: Map<String, Any>, change: Map<String, Any?>) =
            base + ("payload" to ((base["payload"] as Map<*, *>) + change).filterValues { it != null })
        fun read(type: String, body: ByteArray) =
            EventTrigger.read(UUID.randomUUID(), type, body, at, Events.CAUSES, aggregateId = null)
        fun json(map: Map<String, Any?>) = CanonicalJson.bytes(map.filterValues { it != null })
        val cases = listOf(
            Triple(OBJECT, "kein JSON".toByteArray(), "body"),
            Triple(OBJECT, byteArrayOf(0x7b, 0xff.toByte(), 0x7d), "body"),
            Triple(OBJECT, "[1]".toByteArray(), "body"),
            Triple(OBJECT, json(objectChanged + ("correlationId" to null)), "correlationId"),
            Triple(OBJECT, json(objectChanged + ("correlationId" to 1L)), "correlationId"),
            Triple(OBJECT, json(objectChanged + ("payload" to null)), "payload"),
            Triple(OBJECT, json(objectChanged + ("payload" to "x")), "payload"),
            Triple(OBJECT, json(objectChanged + ("aggregateId" to null)), "aggregateId"),
            Triple(OBJECT, json(objectChanged + ("aggregateId" to "1-0-0-0-1")), "aggregateId"),
            Triple(OBJECT, json(objectChanged + ("aggregateId" to objectId.toString().uppercase())), "aggregateId"),
            Triple(OBJECT, json(objectChanged + ("aggregateVersion" to null)), "aggregateVersion"),
            Triple(OBJECT, json(objectChanged + ("aggregateVersion" to 0L)), "aggregateVersion"),
            Triple(OBJECT, json(objectChanged + ("aggregateVersion" to -1L)), "aggregateVersion"),
            Triple(OBJECT, json(objectChanged + ("aggregateVersion" to "9")), "aggregateVersion"),
            Triple(OBJECT, String(json(objectChanged), Charsets.UTF_8)
                .replace("\"aggregateVersion\":9", "\"aggregateVersion\":9.5").toByteArray(), "aggregateVersion"),
            Triple(OBJECT, json(payload(objectChanged, mapOf("typeId" to null))), "typeId"),
            Triple(OBJECT, json(payload(objectChanged, mapOf("typeId" to 1L))), "typeId"),
            Triple(OBJECT, json(payload(objectChanged, mapOf("change" to null))), "change"),
            Triple(OBJECT, json(payload(objectChanged, mapOf("change" to "MOVED"))), "change"),
            Triple(ROLE, json(payload(role, mapOf("identityId" to null))), "identityId"),
            Triple(ROLE, json(payload(role, mapOf("identityId" to "nicht-uuid"))), "identityId"),
            Triple(ROLE, json(payload(role, mapOf("identityId" to objectId.toString().uppercase()))), "identityId"),
            Triple(RELATION, json(payload(relation, mapOf("change" to "UPDATED"))), "change"),
            Triple(RELATION, json(payload(relation, mapOf("change" to null))), "change"),
            Triple(RELATION, json(payload(relation, mapOf("sourceId" to null))), "sourceId"),
            Triple(RELATION, json(payload(relation, mapOf("relationTypeId" to null))), "relationTypeId"),
        )

        assertEquals(9L, read(OBJECT, json(objectChanged)).objectVersion)
        assertEquals(objectId, read(OBJECT, json(objectChanged)).subjectId)
        assertEquals(objectId, read(ROLE, json(role)).subjectId)
        assertEquals("CREATED", read(RELATION, json(relation)).change)
        for ((type, body, field) in cases) {
            val failure = assertThrows<UnreadableEvent>("$type $field ${String(body, Charsets.ISO_8859_1)}") {
                read(type, body)
            }
            assertEquals(field, failure.field, String(body, Charsets.ISO_8859_1))
        }
    }

    private companion object {
        const val OBJECT = "ObjectChanged.v2"
        const val ROLE = "RoleAssignmentChanged.v1"
        const val RELATION = "RelationChanged.v2"
    }
}
