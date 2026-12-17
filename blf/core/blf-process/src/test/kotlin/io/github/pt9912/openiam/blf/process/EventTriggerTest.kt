package io.github.pt9912.openiam.blf.process

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

/** Auslösendes Objekt, `typeId` und `change` aus Umschlag und Inhalt der Zeile. */
class EventTriggerTest {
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

    @Test
    fun `ein Inhalt ohne payload des Typs ist ein Fehler des Schreibers`() {
        val entry = Events.entry("RoleAssignmentChanged.v1", assignmentId, mapOf("state" to "ACTIVE"), "corr", at)

        assertThrows<RuntimeException> { EventTrigger.of(entry) }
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
     * Ein Umschlag von `ObjectChanged.v2` ohne `aggregateVersion`, mit einem Wert unter 1 oder mit einem Wert, der keine
     * Ganzzahl ist, ist ein Fehler des Schreibers.
     *
     * @spec SPEC-465 Nr. 1
     */
    @Test
    fun `ObjectChanged v2 ohne aggregateVersion ab 1 ist ein Fehler des Schreibers`() {
        val changed = Events.objectChanged(objectId, "identity", "UPDATED", "corr", at, aggregateVersion = 9)
        val text = String(changed.body, Charsets.UTF_8)
        fun read(body: String) =
            EventTrigger.read(changed.eventId, changed.type, body.toByteArray(), at, Events.CAUSES, objectId)
        val bodies = mapOf(
            "fehlt" to text.replace("\"aggregateVersion\":9,", ""),
            "null" to text.replace("\"aggregateVersion\":9", "\"aggregateVersion\":0"),
            "negativ" to text.replace("\"aggregateVersion\":9", "\"aggregateVersion\":-1"),
            "Text" to text.replace("\"aggregateVersion\":9", "\"aggregateVersion\":\"9\""),
            "Bruch" to text.replace("\"aggregateVersion\":9", "\"aggregateVersion\":9.5"),
        )

        assertEquals(9L, read(text).objectVersion)
        for ((name, body) in bodies) {
            assertNotEquals(text, body, name)
            assertThrows<IllegalArgumentException>(name) { read(body) }
        }
    }
}
