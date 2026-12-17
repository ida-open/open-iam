package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.time.Instant
import java.util.UUID

/** Zeilen der Outbox in Hüllform, wie `EventWriter` sie anhängt. */
internal object Events {
    val CAUSES = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("test", "x")))

    fun entry(
        type: String,
        aggregateId: UUID,
        payload: Map<String, Any>,
        correlationId: String,
        occurredAt: Instant,
        eventId: UUID = UUID.randomUUID(),
        envelopeOccurredAt: Instant = occurredAt,
        key: String = aggregateId.toString(),
        aggregateVersion: Long = 1,
        causes: CauseSet = CAUSES,
    ): OutboxEntry {
        val body = CanonicalJson.bytes(
            mapOf(
                "tenantId" to "t1",
                "eventId" to eventId.toString(),
                "type" to type,
                "aggregateId" to aggregateId.toString(),
                "aggregateVersion" to aggregateVersion,
                "occurredAt" to envelopeOccurredAt.toString(),
                "correlationId" to correlationId,
                "payload" to payload,
            ),
        )
        return OutboxEntry(
            eventId, aggregateId, occurredAt, type, key, emptyMap(), null, body, Sha256.hex(body),
            causes,
        )
    }

    fun objectChanged(
        objectId: UUID, typeId: String, change: String, correlationId: String, occurredAt: Instant,
        aggregateVersion: Long = 1, causes: CauseSet = CAUSES,
    ) = entry(
        "ObjectChanged.v2", objectId, mapOf("typeId" to typeId, "change" to change), correlationId, occurredAt,
        aggregateVersion = aggregateVersion, causes = causes,
    )
}
