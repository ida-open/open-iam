package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.ObjectVersionEvent
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ProcessBranchProvenance
import io.github.pt9912.openiam.blf.api.ProcessDecisionProvenance
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessPositionRead
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.ProvenanceRuleState
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.SQLException
import java.time.Instant
import java.util.UUID

/** Kanonische Urhebertextform und technische Bezüge in der JSON-Spalte der Objekthistorie. */
internal object ObjectVersionProvenanceJson {
    fun encode(value: ObjectVersionProvenance): String = recordJson(mapOf(
        "causes" to CauseSetCodec.write(value.causes),
        "objectEvent" to value.objectEvent?.let {
            mapOf("eventId" to it.eventId.toString(), "occurredAt" to it.occurredAt.toString(),
                "correlationId" to it.correlationId)
        },
        "processWrite" to value.processWrite?.let {
            mapOf("instanceId" to it.instanceId.toString(), "stepId" to it.stepId, "commandId" to it.commandId,
                "fields" to it.fields.map(::encodeField))
        },
    ) + value.changedAttributeIds?.let { mapOf("changedAttributeIds" to it.sorted()) }.orEmpty())

    fun decode(encoded: String): ObjectVersionProvenance = try {
        val value = JsonReader.read(encoded) as Map<*, *>
        ObjectVersionProvenance(
            CauseSetCodec.read(value.string("causes")),
            (value["objectEvent"] as Map<*, *>?)?.let {
                ObjectVersionEvent(it.uuid("eventId"), Instant.parse(it.string("occurredAt")),
                    it.string("correlationId"))
            },
            (value["processWrite"] as Map<*, *>?)?.let {
                ProcessWriteProvenance(it.uuid("instanceId"), it.string("stepId"), it.string("commandId"),
                    it.entries("fields").map(::decodeField))
            },
            if ("changedAttributeIds" in value) {
                (value["changedAttributeIds"] as List<*>).map { it as String }.toSet()
            } else null,
        )
    } catch (_: RuntimeException) {
        throw SQLException("Ungültige Versionsherkunft", "22000")
    }

    private fun encodeField(field: ProcessFieldProvenance): Map<String, Any> = mapOf(
        "attributeId" to field.attributeId,
        "reads" to field.reads.map {
            mapOf("typeId" to it.typeId, "objectId" to it.objectId.toString(), "version" to it.version,
                "attributeId" to it.attributeId)
        },
        "decisions" to field.decisions.map {
            mapOf("stepId" to it.stepId, "ruleState" to it.ruleState.name, "decisionId" to it.decisionId?.toString())
        },
        "branches" to field.branches.map {
            mapOf("stepId" to it.stepId, "pathChanges" to it.pathChanges, "targetStepId" to it.targetStepId,
                "ruleState" to it.ruleState.name, "decisionId" to it.decisionId?.toString())
        },
    )

    private fun decodeField(value: Map<*, *>): ProcessFieldProvenance = ProcessFieldProvenance(
        value.string("attributeId"),
        value.entries("reads").map {
            ProcessPositionRead(it.string("typeId"), it.uuid("objectId"), it.long("version"), it.string("attributeId"))
        },
        value.entries("decisions").map {
            ProcessDecisionProvenance(it.string("stepId"), it.ruleState(), it.decisionId())
        },
        value.entries("branches").map {
            ProcessBranchProvenance(it.string("stepId"), it.long("pathChanges"), it.string("targetStepId"),
                it.ruleState(), it.decisionId())
        },
    )

    private fun Map<*, *>.entries(key: String) = (get(key) as List<*>).map { it as Map<*, *> }
    private fun Map<*, *>.string(key: String) = get(key) as String
    private fun Map<*, *>.long(key: String) = get(key) as Long
    private fun Map<*, *>.uuid(key: String) = UUID.fromString(string(key))
    private fun Map<*, *>.ruleState() = ProvenanceRuleState.valueOf(string("ruleState"))
    private fun Map<*, *>.decisionId() = (get("decisionId") as String?)?.let(UUID::fromString)
}
