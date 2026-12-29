package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Nicht beendete Zuweisung oder offene ASSIGN-Anfrage mit den Berechtigungen ihres Lesestands (SPEC-388 Nr. 1 e)). */
sealed interface RoleAssignmentCandidate {
    data class Assignment(
        val assignmentId: String,
        val roleId: String,
        val permissions: Set<String>,
        val validFrom: Instant,
        val validTo: Instant?,
    ) : RoleAssignmentCandidate

    data class OpenAssignRequest(
        val requestId: String,
        val roleId: String,
        val permissions: Set<String>,
        val validFrom: Instant?,
        val validTo: Instant?,
    ) : RoleAssignmentCandidate
}

/** Rollen und Zuweisungen des Mandanten im Lesestand des Aufrufers (SPEC-388 Nr. 1 e)). */
interface EffectiveRoleSource {
    /** Nicht beendete Zuweisungen innerhalb ihres Gültigkeitsintervalls zu [at]. */
    fun effective(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): List<RoleGrant>

    /** Einschließlich künftiger Zuweisungen und ASSIGN-Anfragen im Zustand REQUESTED oder APPROVED. */
    fun unended(tx: Transaction, tenantId: TenantId, identityId: UUID): List<RoleAssignmentCandidate>
}

/** Vorgemerkte Zugriffe und offene ASSIGN-Anfragen im Lesestand des Mandanten (SPEC-388 Nr. 1 e)). */
interface PlannedRelationSource {
    /**
     * Vorgemerkte Zugriffe mit Ende bis einschließlich [at] tragen nichts bei. Entfernt die mit [excludedRequestId]
     * benannte Anfrage vor der Vereinigung gleicher Tripel.
     */
    fun planned(
        tx: Transaction, tenantId: TenantId, identityId: UUID, excludedRequestId: String?, at: Instant,
    ): List<RelationRef>
}

/** Verantwortliche Identität einer Rolle; [dormant] gilt, wenn alle beitragenden Stellungen ruhen. */
data class Responsible(val identityId: UUID, val dormant: Boolean)

/** Zahl und Einträge der Identitäten in den owners einer Rolle. */
data class OwnersOfRole(val count: Long, val owners: List<Responsible>)

/** Rolle, für die eine Identität verantwortlich ist; [dormant] gilt, wenn alle beitragenden Stellungen ruhen. */
data class ResponsibleRole(val roleId: String, val dormant: Boolean)

/** Zahl und Einträge der Rollen, für die eine Identität verantwortlich ist. */
data class RolesOfIdentity(val count: Long, val roles: List<ResponsibleRole>)

/** Jede Rolle-Identität-Zuordnung im Mandanten einmal je Richtung, auch ruhende (SPEC-388 Nr. 1 e)). */
interface ResponsibilitySource {
    fun ownersOf(tx: Transaction, tenantId: TenantId, roleId: String): OwnersOfRole

    fun rolesOf(tx: Transaction, tenantId: TenantId, identityId: UUID): RolesOfIdentity
}
