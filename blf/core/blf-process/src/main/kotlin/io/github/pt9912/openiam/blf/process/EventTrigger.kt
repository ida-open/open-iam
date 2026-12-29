package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.model.FrameworkEvent
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.UnreadableEvent
import java.nio.charset.CharacterCodingException
import java.time.Instant
import java.util.UUID

/**
 * Was ein Ereignis der Outbox für Prozesse bedeutet (SPEC-465 Nr. 4, SPEC-462 Nr. 2): Typ, `typeId` und `change` des
 * Auslösers und das auslösende Objekt; [subjectId] fehlt bei einem Ereignis ohne Objekt. [objectVersion] ist die
 * `aggregateVersion` des Umschlags eines `ObjectChanged.v2`, eine Ganzzahl ab 1 (SPEC-465 Nr. 1); sie fehlt bei jedem
 * anderen Typ. [relationTypeId] steht allein bei `RelationChanged.v2`; [typeId] fehlt dort, der Objekttyp folgt aus der
 * Relationsart des Auslösers.
 */
internal data class EventTrigger(
    val eventId: UUID,
    val type: String,
    val typeId: String?,
    val change: String?,
    val subjectId: UUID?,
    val occurredAt: Instant,
    val correlationId: String,
    val causes: CauseSet,
    val objectVersion: Long? = null,
    val relationTypeId: String? = null,
    val declared: Boolean = false,
) {
    val canStart: Boolean
        get() = subjectId != null || declared || FrameworkEvent.of(type)?.let { it.field == null } == true

    companion object {
        const val OBJECT_CHANGED = "ObjectChanged.v2"
        const val RELATION_CHANGED = "RelationChanged.v2"

        /**
         * Liest [entry] nach SPEC-465: Umschlag aus der Zeile, `correlationId` und `payload` aus dem Inhalt.
         * `ObjectChanged.v2` hat `aggregateId` als Objekt, `RelationChanged.v2` die Quelle `payload.sourceId`.
         * Bei deklarierten Typen unterscheidet die Kennung der Instanz ein fehlendes Objekt von einem gelöschten.
         * Fehlt ein Feld, das der Kern liest, oder verletzt es seine Form, wirft das Lesen [UnreadableEvent]: kein
         * UTF-8-JSON-Objekt, `correlationId` kein Text, `payload` kein Objekt; bei `ObjectChanged.v2` `aggregateId`
         * keine UUID, `aggregateVersion` keine Ganzzahl ab 1, `typeId` kein Text, `change` außerhalb von `CREATED`,
         * `UPDATED`, `DELETED`; bei [FrameworkEvent] das Objektfeld keine UUID; bei `RelationChanged.v2`
         * `sourceId` keine UUID, `relationTypeId` kein Text, `change` außerhalb von `CREATED`, `DELETED`. Eine UUID
         * gilt allein in ihrer kanonischen Schreibweise.
         */
        fun of(entry: OutboxEntry, declared: Boolean = false): EventTrigger = read(
            entry.eventId, entry.type, entry.body, entry.occurredAt, entry.causes, entry.aggregateId, declared,
        )

        fun read(
            eventId: UUID, type: String, body: ByteArray, occurredAt: Instant, causes: CauseSet, aggregateId: UUID?,
            declared: Boolean = false,
        ): EventTrigger {
            val envelope = envelope(body)
            val payload = envelope["payload"] as? Map<*, *> ?: throw UnreadableEvent("payload")
            val correlationId = envelope["correlationId"] as? String ?: throw UnreadableEvent("correlationId")
            fun trigger(
                typeId: String?, change: String?, subjectId: UUID?, version: Long? = null, relation: String? = null,
            ) = EventTrigger(
                eventId, type, typeId, change, subjectId, occurredAt, correlationId, causes, version, relation,
                declared,
            )
            FrameworkEvent.of(type)?.let { event ->
                val subject = event.field?.let { uuid(payload[it], it) }
                return trigger(event.subjectType, null, subject)
            }
            return when (type) {
                OBJECT_CHANGED -> trigger(
                    payload["typeId"] as? String ?: throw UnreadableEvent("typeId"),
                    change(payload, setOf("CREATED", "UPDATED", "DELETED")),
                    aggregateId ?: uuid(envelope["aggregateId"], "aggregateId"),
                    version(envelope),
                )
                RELATION_CHANGED -> trigger(
                    null, change(payload, setOf("CREATED", "DELETED")), uuid(payload["sourceId"], "sourceId"),
                    relation = payload["relationTypeId"] as? String ?: throw UnreadableEvent("relationTypeId"),
                )
                else -> if (declared) {
                    val aggregate = aggregateId ?: uuid(envelope["aggregateId"], "aggregateId")
                    val instance = uuid(payload["instanceId"], "instanceId")
                    val subjectType = subjectType(payload)
                    trigger(subjectType, null, aggregate.takeUnless { it == instance && subjectType == null })
                } else trigger(null, null, null)
            }
        }

        private fun subjectType(payload: Map<*, *>): String? {
            if (!payload.containsKey("typeId")) return null
            return payload["typeId"] as? String ?: throw UnreadableEvent("typeId")
        }

        private fun envelope(body: ByteArray): Map<*, *> {
            val json = try {
                JsonReader.read(body.decodeToString(throwOnInvalidSequence = true))
            } catch (failure: CharacterCodingException) {
                throw UnreadableEvent("body")
            } catch (failure: IllegalArgumentException) {
                throw UnreadableEvent("body")
            }
            return json as? Map<*, *> ?: throw UnreadableEvent("body")
        }

        private fun version(envelope: Map<*, *>): Long =
            (envelope["aggregateVersion"] as? Long)?.takeIf { it >= 1 } ?: throw UnreadableEvent("aggregateVersion")

        private fun change(payload: Map<*, *>, allowed: Set<String>): String =
            payload["change"].takeIf { it in allowed } as? String ?: throw UnreadableEvent("change")

        private fun uuid(value: Any?, field: String): UUID {
            val text = value as? String ?: throw UnreadableEvent(field)
            val id = try {
                UUID.fromString(text)
            } catch (failure: IllegalArgumentException) {
                throw UnreadableEvent(field)
            }
            if (id.toString() != text) throw UnreadableEvent(field)
            return id
        }
    }
}
