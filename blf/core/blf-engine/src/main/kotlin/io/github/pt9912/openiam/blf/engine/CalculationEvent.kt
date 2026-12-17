package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.JsonReader
import java.util.UUID

internal data class RelationInput(val relationTypeId: String, val targetId: UUID)

internal data class CalculationChange(
    val tenantId: TenantId,
    val id: UUID,
    val version: Long,
    val source: ReadObject,
    val causes: CauseSet,
    val relation: RelationInput? = null,
)

/** Liest die fachliche Ursache aus der zuvor gegen den Outbox-Prüfwert bestätigten Nachricht. */
internal class CalculationEvent private constructor(val change: CalculationChange, private val created: Boolean) {
    fun matches(input: OpenInputCause): Boolean =
        input.objectId == change.source.id && input.causeId == change.id && input.causeVersion == change.version &&
            input.relationTypeId == change.relation?.relationTypeId && input.targetId == change.relation?.targetId &&
            (input.attributeId != null || created || change.relation != null)

    companion object {
        const val RELATION_CHANGED = "RelationChanged.v2"

        fun read(event: VerifiedBrokerEvent, causes: CauseSet, stands: RuleStands): CalculationEvent? {
            val body = runCatching { JsonReader.read(event.body.decodeToString(throwOnInvalidSequence = true)) }
                .getOrNull() as? Map<*, *> ?: reject(IntakeRejection.UNREADABLE)
            if (body["eventId"] != event.eventId.toString() || body["tenantId"] != event.tenantId.value ||
                body["type"] != event.type
            ) reject(IntakeRejection.EVENT_MESSAGE_MISMATCH)
            val payload = body["payload"] as? Map<*, *> ?: reject(IntakeRejection.UNREADABLE)
            val id = uuid(body["aggregateId"])
            val version = body["aggregateVersion"] as? Long ?: reject(IntakeRejection.UNREADABLE)
            if (version < 1) reject(IntakeRejection.UNREADABLE)
            if (event.type == ObjectComponent.OBJECT_CHANGED && payload["change"] == "DELETED") return null
            val change = when (event.type) {
                RELATION_CHANGED -> relation(event, stands, payload, id, version, causes)
                ObjectComponent.OBJECT_CHANGED -> objectChanged(event, payload, id, version, causes)
                else -> reject(IntakeRejection.UNREADABLE)
            }
            return CalculationEvent(change, payload["change"] == "CREATED")
        }

        private fun relation(
            event: VerifiedBrokerEvent, stands: RuleStands, payload: Map<*, *>,
            id: UUID, version: Long, causes: CauseSet,
        ): CalculationChange {
            val relationType = payload["relationTypeId"] as? String ?: reject(IntakeRejection.UNREADABLE)
            val type = stands.relation(relationType)?.sourceTypeId ?: reject(IntakeRejection.UNREADABLE)
            if (payload["change"] !in setOf("CREATED", "DELETED")) reject(IntakeRejection.UNREADABLE)
            if (uuid(payload["relationId"]) != id || payload["version"] != version) {
                reject(IntakeRejection.EVENT_MESSAGE_MISMATCH)
            }
            return CalculationChange(
                event.tenantId, id, version, ReadObject(type, uuid(payload["sourceId"])), causes,
                RelationInput(relationType, uuid(payload["targetId"])),
            )
        }

        private fun objectChanged(
            event: VerifiedBrokerEvent, payload: Map<*, *>, id: UUID, version: Long, causes: CauseSet,
        ): CalculationChange {
            val type = payload["typeId"] as? String ?: reject(IntakeRejection.UNREADABLE)
            if (payload["change"] !in setOf("CREATED", "UPDATED")) reject(IntakeRejection.UNREADABLE)
            return CalculationChange(event.tenantId, id, version, ReadObject(type, id), causes)
        }

        private fun uuid(value: Any?): UUID {
            val text = value as? String ?: reject(IntakeRejection.UNREADABLE)
            val id = try {
                UUID.fromString(text)
            } catch (failure: IllegalArgumentException) {
                reject(IntakeRejection.UNREADABLE)
            }
            if (id.toString() != text) reject(IntakeRejection.UNREADABLE)
            return id
        }
    }
}
