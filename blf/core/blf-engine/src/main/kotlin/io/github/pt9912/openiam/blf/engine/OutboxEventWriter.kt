package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.ProcessStarter
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson

/**
 * Umsetzung von [EventWriter] (SPEC-440 Nr. 6 h)): bildet aus dem [EventDraft] den `DomainEvent` nach SPEC-003 als
 * kanonisches JSON, `occurredAt` in der Form nach SPEC-268, und hängt die Zeile über [outbox] an. Mit [processes]
 * ruft er danach in derselben Transaktion `ProcessStarter` mit der Zeile, die er angehängt hat; ohne hängt er allein
 * an.
 *
 * Grenze: ohne `schemaVersion` (SPEC-465 Nr. 1).
 */
class OutboxEventWriter(
    private val outbox: OutboxStore,
    private val processes: ProcessStarter? = null,
) : EventWriter {
    override fun append(tx: Transaction, tenantId: TenantId, event: EventDraft) {
        require(event.aggregateVersion >= 1) { "aggregateVersion ist eine Ganzzahl ab 1 (SPEC-465 Nr. 1)" }
        val messageId = event.eventId.toString()
        val body = CanonicalJson.bytes(
            mapOf(
                "tenantId" to tenantId.value,
                "eventId" to messageId,
                "type" to event.type,
                "aggregateId" to event.aggregateId.toString(),
                "aggregateVersion" to event.aggregateVersion,
                "occurredAt" to AuditJson.timestamp(event.occurredAt),
                "correlationId" to event.correlationId,
                "payload" to event.payload,
            ),
        )
        val entry = OutboxEntry(
            eventId = event.eventId,
            aggregateId = event.aggregateId,
            occurredAt = event.occurredAt,
            type = event.type,
            key = event.key,
            headers = mapOf("tenantId" to tenantId.value, "messageId" to messageId),
            traceContext = null,
            body = body,
            messageDigest = OutboxMessageDigest.hex(event.type, tenantId.value, messageId, body),
            causes = event.causes,
        )
        outbox.append(tx, tenantId, entry)
        processes?.start(tx, tenantId, entry)
    }
}
