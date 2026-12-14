package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream

/** Persistierte Eingabe für den Broker-Empfang nach SPEC-402 Nr. 3 g) und SPEC-465. */
internal fun brokerEventRow(tenant: TenantId, draft: EventDraft, schemaVersion: String? = null): OutboxEntry {
    require((draft.type == ObjectComponent.OBJECT_CHANGED) == (schemaVersion != null))
    val id = draft.eventId.toString()
    val envelope = mutableMapOf<String, Any>(
        "tenantId" to tenant.value,
        "eventId" to id,
        "type" to draft.type,
        "aggregateId" to draft.aggregateId.toString(),
        "aggregateVersion" to draft.aggregateVersion,
        "occurredAt" to AuditJson.timestamp(draft.occurredAt),
        "correlationId" to draft.correlationId,
        "payload" to draft.payload,
    )
    schemaVersion?.let { envelope["schemaVersion"] = it }
    val body = CanonicalJson.bytes(envelope)
    return OutboxEntry(draft.eventId, draft.aggregateId, draft.occurredAt, draft.type, draft.key,
        mapOf("tenantId" to tenant.value, "messageId" to id), null, body, brokerFixtureDigest(draft.type, tenant, id, body),
        draft.causes)
}

/** Prüfwert der vier längenpräfixierten Felder nach SPEC-402 Nr. 3 g). */
internal fun brokerFixtureDigest(type: String, tenant: TenantId, eventId: String, body: ByteArray): String {
    val bytes = ByteArrayOutputStream()
    DataOutputStream(bytes).use { output ->
        for (part in listOf(type.encodeToByteArray(), tenant.value.encodeToByteArray(), eventId.encodeToByteArray(), body)) {
            output.writeLong(part.size.toLong())
            output.write(part)
        }
    }
    return Sha256.hex(bytes.toByteArray())
}
