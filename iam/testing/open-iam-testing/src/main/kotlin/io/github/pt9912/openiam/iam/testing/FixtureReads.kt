package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.iam.api.AssignmentEndReason
import io.github.pt9912.openiam.iam.api.AssignmentState
import java.util.UUID

/** Physischer Stand der Zuweisung, auch zwischen Fälligkeit und Worker-Aufruf (SPEC-315 Nr. 6). */
data class AssignmentRecord(val state: AssignmentState, val endReason: AssignmentEndReason?, val version: Long)

/** Ausstehende Neuberechnung einer Rolle mit den Urhebern ihrer Freigabe (SPEC-308 Nr. 5 b)). */
data class RoleRecalculationJobView(val roleId: UUID, val causes: CauseSet)

/** Beobachtungen nach dem Aufruf (SPEC-299 Nr. 2 d) (2) b)). Jede Lesemethode lässt den Zustand unverändert. */
interface FixtureReads {
    fun grantRecord(grantId: UUID): GrantRecord?
    fun assignmentRecord(assignmentId: UUID): AssignmentRecord?
    fun relationExists(relation: ResourceRef.Relation): Boolean
    /** Ereignisse des Mandanten in Kettenreihenfolge. */
    fun auditEvents(): List<AuditEventDraft>
    /** Ungesendete Zeilen der Outbox des Mandanten. */
    fun outbox(): List<OutboxEntry>

    /** Ausstehende Rollenaufträge des Mandanten. Gleiche Sichten bleiben je Auftrag erhalten (SPEC-299). */
    fun pendingRoleRecalculationJobs(): List<RoleRecalculationJobView>
}
