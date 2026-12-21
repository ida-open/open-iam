package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Versionsherkunft im Geltungsraum der Objektpersistenz (SPEC-441 Nr. 4 f). */
interface ObjectVersionProvenanceStore {
    fun read(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long, throughVersion: Long,
    ): List<ObjectVersionWithProvenance>

    fun record(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
        provenance: ObjectVersionProvenance,
    )
}

data class ObjectVersionWithProvenance(
    val instance: ObjectInstance,
    val provenance: ObjectVersionProvenance?,
)

data class ObjectVersionProvenance(
    val causes: CauseSet,
    val objectEvent: ObjectVersionEvent? = null,
    val processWrite: ProcessWriteProvenance? = null,
    val changedAttributeIds: Set<String>?,
) {
    /** Bestandsherkunft ohne aufgezeichnete Positionsmenge. */
    constructor(
        causes: CauseSet, objectEvent: ObjectVersionEvent? = null, processWrite: ProcessWriteProvenance? = null,
    ) : this(causes, objectEvent, processWrite, null)

    /** Erhält die Positionsmenge auch beim Kopieren über die frühere JVM-Signatur. */
    fun copy(
        causes: CauseSet = this.causes, objectEvent: ObjectVersionEvent? = this.objectEvent,
        processWrite: ProcessWriteProvenance? = this.processWrite,
    ) = ObjectVersionProvenance(causes, objectEvent, processWrite, changedAttributeIds)
}

data class ObjectVersionEvent(val eventId: UUID, val occurredAt: Instant, val correlationId: String)

data class ProcessWriteProvenance(
    val instanceId: UUID,
    val stepId: String,
    val commandId: String,
    val fields: List<ProcessFieldProvenance>,
)

data class ProcessFieldProvenance(
    val attributeId: String,
    val reads: List<ProcessPositionRead>,
    val decisions: List<ProcessDecisionProvenance>,
    val branches: List<ProcessBranchProvenance>,
)

data class ProcessPositionRead(val typeId: String, val objectId: UUID, val version: Long, val attributeId: String)

enum class ProvenanceRuleState { MATCHED, NOT_MATCHED, NOT_EVALUATED }

data class ProcessDecisionProvenance(
    val stepId: String,
    val ruleState: ProvenanceRuleState,
    val decisionId: UUID?,
) {
    init {
        require((ruleState == ProvenanceRuleState.NOT_EVALUATED) == (decisionId == null))
    }
}

data class ProcessBranchProvenance(
    val stepId: String,
    val pathChanges: Long,
    val targetStepId: String,
    val ruleState: ProvenanceRuleState,
    val decisionId: UUID?,
) {
    init {
        require(pathChanges >= 0)
        require((ruleState == ProvenanceRuleState.NOT_EVALUATED) == (decisionId == null))
    }
}
