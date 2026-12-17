package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.model.JsonReader
import java.time.Instant
import java.util.UUID

/**
 * Was ein Ereignis der Outbox für Prozesse bedeutet (SPEC-465 Nr. 4, SPEC-462 Nr. 2): Typ, `typeId` und `change` des
 * Auslösers und das auslösende Objekt; [subjectId] fehlt bei einem Ereignis ohne Objekt. [objectVersion] ist die
 * `aggregateVersion` des Umschlags eines `ObjectChanged.v2`, eine Ganzzahl ab 1 (SPEC-465 Nr. 1); sie fehlt bei jedem
 * anderen Typ.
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
) {
    companion object {
        const val OBJECT_CHANGED = "ObjectChanged.v2"
        const val ROLE_ASSIGNMENT_CHANGED = "RoleAssignmentChanged.v1"

        /** Objekttyp der Ereignisse `RoleAssignmentChanged.v1` (SPEC-465 Nr. 4: Objekt ist `identityId`). */
        const val IDENTITY = "identity"

        /**
         * Liest [entry] nach SPEC-465: Umschlag aus der Zeile, `correlationId` und `payload` aus dem Inhalt.
         * `ObjectChanged.v2` hat `aggregateId` als Objekt, `RoleAssignmentChanged.v1` `payload.identityId`; ein anderer
         * Typ hat kein Objekt. Ein Inhalt ohne die Felder des Typs ist ein Fehler des Schreibers, bei
         * `ObjectChanged.v2` auch ein Umschlag ohne `aggregateVersion` ab 1.
         */
        fun of(entry: OutboxEntry): EventTrigger = read(
            entry.eventId, entry.type, entry.body, entry.occurredAt, entry.causes, entry.aggregateId,
        )

        fun read(
            eventId: UUID, type: String, body: ByteArray, occurredAt: Instant, causes: CauseSet, aggregateId: UUID?,
        ): EventTrigger {
            val envelope = JsonReader.read(String(body, Charsets.UTF_8)) as Map<*, *>
            val payload = envelope["payload"] as Map<*, *>
            fun trigger(typeId: String?, change: String?, subjectId: UUID?, version: Long? = null) = EventTrigger(
                eventId, type, typeId, change, subjectId, occurredAt, envelope["correlationId"] as String, causes,
                version,
            )
            return when (type) {
                OBJECT_CHANGED -> trigger(
                    payload["typeId"] as String, payload["change"] as String,
                    aggregateId ?: UUID.fromString(envelope["aggregateId"] as String),
                    (envelope["aggregateVersion"] as? Long)?.takeIf { it >= 1 }
                        ?: throw IllegalArgumentException("aggregateVersion ist eine Ganzzahl ab 1"),
                )
                ROLE_ASSIGNMENT_CHANGED -> trigger(IDENTITY, null, UUID.fromString(payload["identityId"] as String))
                "RelationChanged.v2" -> trigger(null, payload["change"] as String, null)
                else -> trigger(null, null, null)
            }
        }
    }
}
