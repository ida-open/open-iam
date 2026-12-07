package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.oracle
import java.time.Instant
import java.util.UUID

/** Der bereits sichtbare Stand von Audit und Outbox vor einem Port-Aufruf. */
internal class AccessObservations(private val reads: FixtureReads) {
    private val audit = reads.auditEvents().toList()
    private val outbox = reads.outbox().map { it.eventId }.toSet()

    fun newAudit(): List<AuditEventDraft> {
        val current = reads.auditEvents()
        oracle(current.take(audit.size) == audit) { "die Audit-Kette verliert Einträge" }
        return current.drop(audit.size)
    }

    fun newOutbox(): List<OutboxEntry> {
        val current = reads.outbox()
        oracle(current.map { it.eventId }.containsAll(outbox)) { "die ungesendete Outbox verliert Einträge" }
        return current.filter { it.eventId !in outbox }
    }

    fun unchanged() {
        oracle(newAudit().isEmpty() && newOutbox().isEmpty()) { "der Aufruf ohne Übergang erzeugt Audit oder Outbox" }
    }
}

internal fun AuditEventDraft.checkAccessAudit(
    action: String,
    kind: String,
    id: UUID,
    actor: Actor,
    outcome: String = "SUCCESS",
) {
    oracle(tenantId == ContractTenants.A && this.action == action && objectRef.kind == kind &&
        objectRef.id == id.toString() && this.actor == actor && this.outcome == outcome && governance != null) {
        "Audit zu $action: ${this.action}, ${objectRef.kind}, ${objectRef.id}, ${this.outcome}"
    }
}

internal fun List<OutboxEntry>.checkAccessEvent(
    type: String,
    key: UUID,
    field: String,
    id: UUID,
    version: Long,
    details: Map<String, Any> = emptyMap(),
    correlationId: String? = null,
) {
    val event = singleOrNull { it.type == type && it.aggregateId == id }
    oracle(event != null && event.key == key.toString()) {
        "$type fehlt, ist doppelt oder hat einen falschen Schlüssel"
    }
    val row = requireNotNull(event)
    val body = row.readEnvelope()
    val expectedEnvelope = mapOf(
        "tenantId" to ContractTenants.A.value,
        "type" to row.type,
        "eventId" to row.eventId.toString(),
        "aggregateId" to row.aggregateId.toString(),
        "aggregateVersion" to version,
        "occurredAt" to AuditJson.timestamp(row.occurredAt),
        "correlationId" to (correlationId ?: body["correlationId"]),
        "payload" to body["payload"],
    )
    oracle(body == expectedEnvelope && body["correlationId"] is String) { "$type hat einen unpassenden Umschlag" }
    val rawPayload = body["payload"] as? Map<*, *>
    val payload = rawPayload?.mapValues { (key, value) ->
        if (key in setOf("validFrom", "validTo") && value is String) {
            runCatching { Instant.parse(value) }.getOrNull()
        } else value
    }
    oracle(payload == details + (field to id.toString())) {
        "$type hat unpassende Pflichtfelder, Werte oder vertrauliche Zusatzfelder"
    }
}

internal fun OutboxEntry.readEnvelope(): Map<*, *> {
    val value = runCatching { JsonReader.read(body.decodeToString(throwOnInvalidSequence = true)) }.getOrNull()
    oracle(value is Map<*, *>) { "$type enthält kein gültiges DomainEvent-Objekt" }
    return value as Map<*, *>
}
