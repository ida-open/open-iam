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
)

sealed interface MutationVerdict {
    data object Allow : MutationVerdict

    data class Reject(val code: ErrorCode) : MutationVerdict
}

/** Prüft nach Berechtigung und Version innerhalb der Mutationstransaktion (SPEC-366 Nr. 1 a)). */
fun interface MutationGuard {
    fun check(tx: Transaction, context: WriteContext, change: MutationChange): MutationVerdict
}

/** Bindung eines Anwendungsfalls des führenden Moduls durch die Installationskomposition (SPEC-440 Nr. 6). */
data class ManagedCreation(
    val typeId: String,
    val operation: String,
    val permission: String,
    val auditDraft: (AuditEventDraft) -> AuditEventDraft,
    val bind: (ManagedObjectCreator) -> Unit,
)

/** Der gebundene Eingang übernimmt die fachlichen Werte eines Anwendungsfalls des führenden Moduls. */
fun interface ManagedObjectCreator {
    fun create(context: SecurityContext, commandId: String, values: Map<String, ObjectValue>): ObjectWriteResult
}
