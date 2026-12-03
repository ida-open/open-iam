package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.model.JsonReader
import java.time.Instant
import java.util.UUID

/**
 * Was ein Ereignis der Outbox für Prozesse bedeutet (SPEC-465 Nr. 4, SPEC-462 Nr. 2): Typ, `typeId` und `change` des
 * Auslösers und das auslösende Objekt; [subjectId] fehlt bei einem Ereignis ohne Objekt.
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
) {
    companion object {
        const val OBJECT_CHANGED = "ObjectChanged.v2"
        const val ROLE_ASSIGNMENT_CHANGED = "RoleAssignmentChanged.v1"

        /** Objekttyp der Ereignisse `RoleAssignmentChanged.v1` (SPEC-465 Nr. 4: Objekt ist `identityId`). */
        const val IDENTITY = "identity"

        /**
         * Liest [entry] nach SPEC-465: Umschlag aus der Zeile, `correlationId` und `payload` aus dem Inhalt.
         * `ObjectChanged.v2` hat `aggregateId` als Objekt, `RoleAssignmentChanged.v1` `payload.identityId`; ein anderer
         * Typ hat kein Objekt. Ein Inhalt ohne die Felder des Typs ist ein Fehler des Schreibers.
         */
        fun of(entry: OutboxEntry): EventTrigger {
            val envelope = JsonReader.read(String(entry.body, Charsets.UTF_8)) as Map<*, *>
            val payload = envelope["payload"] as Map<*, *>
            fun trigger(typeId: String?, change: String?, subjectId: UUID?) = EventTrigger(
                entry.eventId, entry.type, typeId, change, subjectId, entry.occurredAt,
                envelope["correlationId"] as String, entry.causes,
            )
            return when (entry.type) {
                OBJECT_CHANGED -> trigger(payload["typeId"] as String, payload["change"] as String, entry.aggregateId)
                ROLE_ASSIGNMENT_CHANGED -> trigger(IDENTITY, null, UUID.fromString(payload["identityId"] as String))
                else -> trigger(null, null, null)
            }
        }
    }
}
