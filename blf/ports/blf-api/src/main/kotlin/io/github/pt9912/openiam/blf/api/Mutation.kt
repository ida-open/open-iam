package io.github.pt9912.openiam.blf.api

import java.util.UUID

/** Typen aus der Befehlsform, bevor die Komponenten Objekt- oder Relationszustand lesen (SPEC-440 Nr. 5 d)). */
data class MutationTargets(
    val objectTypeId: String?,
    val relationTypeIds: Set<String> = emptySet(),
    val deletesObject: Boolean = false,
    val createsObject: Boolean = false,
)

/** Identität eines Endpunkts aus dem Sperrplan, vor dem Sperren seiner Objektzeile. */
data class MutationObjectReference(val typeId: String, val objectId: UUID)

/** Objekt- und Relationsänderungen vor der Wirkung oder als ausgeführtes Delta des Schreibers. */
data class MutationChange(
    val objects: List<PlannedObjectChange> = emptyList(),
    val addedRelations: List<RelationRef> = emptyList(),
    val removedRelations: List<RelationRef> = emptyList(),
    val comparedPseudonymAttributes: Map<MutationObjectReference, Set<String>> = emptyMap(),
    /** Auch unveränderte Eingaben des Prozessbefehls zählen für die Standlesung. */
    val requestedAttributes: Map<MutationObjectReference, Set<String>> = emptyMap(),
    val requestedAdditions: List<RelationRef> = emptyList(),
    val requestedRemovals: List<RelationRef> = emptyList(),
)

/** Fachfolgen eines Mutationsteilnehmers, deren Objekt- und Relationswirkung die Object-Komponente verarbeitet. */
data class RemovalEffect(
    val objects: List<MutationObjectReference> = emptyList(),
    val relations: List<RemovedRelation> = emptyList(),
    val assignments: List<PlannedAssignmentChange> = emptyList(),
    val records: List<PlannedRecordChange> = emptyList(),
    val pending: List<PlannedPendingChange> = emptyList(),
    val identityMembership: IdentityMembershipChange = IdentityMembershipChange(emptyList(), emptyList()),
    val auditEvents: List<AuditEventDraft> = emptyList(),
)

/** [ownAudit] bezeichnet die fachlich zugehörige Aktion des Teilnehmers. */
data class RemovedRelation(val relation: RelationRef, val ownAudit: Boolean)

sealed interface MutationVerdict {
    data object Allow : MutationVerdict

    data class Reject(val code: ErrorCode) : MutationVerdict
}

/** Prüft nach Berechtigung und Version innerhalb der Mutationstransaktion (SPEC-366 Nr. 1 a)). */
interface MutationGuard {
    /** Stände der Prüfung vor dem ersten Aufruf von check, auch bei leerem Bestand (SPEC-366 Nr. 1 a)). */
    fun stands(tenantId: TenantId, change: MutationChange): List<StandKey>

    fun check(tx: Transaction, context: WriteContext, change: MutationChange): MutationVerdict
}

/** Bindung eines Anwendungsfalls des führenden Moduls durch die Installationskomposition (SPEC-440 Nr. 6). */
data class ModuleObjectCreation(
    val typeId: String,
    val operation: String,
    val managedPermission: String? = null,
    val auditDraft: ((AuditEventDraft) -> AuditEventDraft)? = null,
    val bind: (BoundObjectCreator) -> Unit,
)

/** Der gebundene Eingang übernimmt die fachlichen Werte eines Anwendungsfalls des führenden Moduls. */
fun interface BoundObjectCreator {
    fun create(context: SecurityContext, commandId: String, values: Map<String, ObjectValue>): ObjectWriteResult
}
