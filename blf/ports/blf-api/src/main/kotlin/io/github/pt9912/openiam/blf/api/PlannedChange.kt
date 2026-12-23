package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Objekt- und Beziehungsdelta über der Lesesicht des Aufrufers (SPEC-388 Nr. 1 b)). */
data class PlannedChange(
    val objects: List<PlannedObjectChange>,
    val relations: List<PlannedRelationChange>,
)

/**
 * Anlage bei fehlendem Vorherstand, Wegfall bei fehlendem Nachherstand. Mandant, Typ und Kennung bleiben gleich.
 * [afterEqualityForms] nennt je `DETERMINISTIC`-Attribut, dessen Wert die Änderung setzt, die Gleichheitsformen, die
 * die Mutation gebildet hat, aufsteigend nach `keyId`; ein entferntes und jedes nicht genannte Attribut fehlt darin
 * (SPEC-388 Nr. 1 b)).
 */
data class PlannedObjectChange(
    val before: ObjectInstance?,
    val after: ObjectInstance?,
    val afterEqualityForms: Map<String, List<EqualityForm>>,
)

/** Zustandsänderung am fachlichen Tripel, einschließlich Anlage, Wegfall oder Wechsel des Ruhens. */
data class PlannedRelationChange(val relation: RelationRef, val before: RelationState?, val after: RelationState?)

data class RelationState(val dormant: Boolean)

/**
 * Vorgesehene Änderung samt Prüfkontext und Deltas für den Rechtevergleich (SPEC-388 Nr. 1 b)). [unknown] ist die
 * Angabe derselben `CauseSet`, aus der die übergebenen Handelnden stammen. Mit [unknown] prüft
 * `RECALCULATION_WRITE` gegen jede Identität des Mandanten; in jedem Kontext außer `RECALCULATION_WRITE` und
 * `PROCESSING` ist es `IllegalArgumentException`.
 */
data class RightsChange(
    val at: Instant,
    val context: RightsCheckContext,
    val unknown: Boolean,
    val planned: PlannedChange,
    val roles: List<PlannedRoleChange>,
    val assignments: List<PlannedAssignmentChange>,
    val records: List<PlannedRecordChange>,
    val identityMembership: IdentityMembershipChange,
    val excludedRequestId: String?,
    val accessException: RightsAccessException?,
)

enum class RightsCheckContext {
    COMMAND,
    PROCESSING,
    RECALCULATION_WRITE,
    PROCESS_REQUEST_DECISION,
    CONFIRM_UNDETERMINED,
}

data class PlannedRoleChange(val roleId: String, val before: RoleState?, val after: RoleState?)

data class RoleState(val permissions: Set<String>, val owners: List<Responsible>)

data class PlannedAssignmentChange(val assignmentId: String, val before: AssignmentState?, val after: AssignmentState?)

data class AssignmentState(
    val identityId: UUID,
    val roleId: String,
    val validFrom: Instant,
    val validTo: Instant?,
    val ended: Boolean,
)

data class PlannedRecordChange(
    val kind: RecordKind,
    val recordId: String,
    val before: RecordState?,
    val after: RecordState?,
)

data class RecordState(val fields: Map<String, String>, val links: RecordLinks)

/** Änderung eines vorgemerkten Zugriffs oder einer offenen Anfrage (SPEC-388 Nr. 1 b)). */
data class PlannedPendingChange(val pendingId: String, val before: PendingState?, val after: PendingState?)

sealed interface PendingState {
    data class RoleRequest(val identityId: UUID, val roleId: String, val validFrom: Instant?,
        val validTo: Instant?) : PendingState

    data class AccessRequest(val relation: RelationRef, val validTo: Instant?) : PendingState

    data class ScheduledAccess(val relation: RelationRef, val validTo: Instant?) : PendingState
}

/** Begrenzte Ausnahme für Zustimmende und Vertretene bei Zugriffen (SPEC-425 Nr. 3 f), g)). */
data class RightsAccessException(val beneficiaryId: UUID, val relation: RelationRef, val exemptPersonIds: Set<UUID>)
