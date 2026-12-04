package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

/** Wirksame Rolle einer Identität (`Subject.roles`, SPEC-382 Nr. 1 c)). */
data class EffectiveRole(val roleId: String, val assignmentId: String, val permissions: Set<String>)

/**
 * Nicht beendete Zuweisung oder offene Anfrage `ASSIGN` einer Identität mit ihrem Gültigkeitszeitraum (SPEC-386 Nr. 7);
 * [assignmentId] fehlt bei einer Anfrage, [validUntil] bei einer unbefristeten Zuweisung.
 */
data class UnendedAssignment(
    val roleId: String,
    val assignmentId: String?,
    val permissions: Set<String>,
    val validFrom: Instant,
    val validUntil: Instant?,
    val openRequest: Boolean,
)

/**
 * Vertrag der Rollen einer Identität (SPEC-388 Nr. 1), Umsetzung `open-iam-access`; beide Operationen laufen in [tx]
 * und lesen allein Rollen und Zuweisungen von [tenantId]. Die Signaturen sind eine Lesart von SPEC-388 Nr. 1.
 */
interface EffectiveRoleSource {
    /** Wirksame Rollen von [identityId] zum Zeitpunkt [at]. */
    fun effective(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): List<EffectiveRole>

    /** Alle nicht beendeten Zuweisungen und offenen Anfragen `ASSIGN` von [identityId], auch noch nicht begonnene. */
    fun unended(tx: Transaction, tenantId: TenantId, identityId: UUID): List<UnendedAssignment>
}

/**
 * Vertrag der vorgemerkten Beziehungen (SPEC-388 Nr. 1), Umsetzung `open-iam-access`: je Identität die Beziehungen aus
 * vorgemerkten Zugriffen und offenen Anfragen `ASSIGN` auf Zugriffe, gelesen in [tx] für [tenantId]. Die Signatur ist
 * eine Lesart von SPEC-388 Nr. 1.
 */
interface PlannedRelationSource {
    fun planned(tx: Transaction, tenantId: TenantId, identityId: UUID): List<RelationRef>
}

/** Verantwortliche Identität einer Rolle; [dormant] ist wahr für eine ruhende Beziehung (SPEC-388 Nr. 7 c)). */
data class Responsible(val identityId: UUID, val dormant: Boolean)

/** Zahl und Einträge der Identitäten in den `owners` einer Rolle. */
data class OwnersOfRole(val count: Long, val owners: List<Responsible>)

/** Rolle, für die eine Identität verantwortlich ist; [dormant] ist wahr für eine ruhende Beziehung. */
data class ResponsibleRole(val roleId: String, val dormant: Boolean)

/** Zahl und Einträge der Rollen, für die eine Identität verantwortlich ist. */
data class RolesOfIdentity(val count: Long, val roles: List<ResponsibleRole>)

/**
 * Vertrag der Verantwortlichen (SPEC-388 Nr. 1), Umsetzung `open-iam-access`: die Identitäten zu den `owners` einer
 * Rolle und die Rollen zu einer Identität, je mit Zahl und dem Kennzeichen ruhend, gelesen in [tx] für [tenantId]. Die
 * Signaturen sind eine Lesart von SPEC-388 Nr. 1: Die Zeile nennt weder Seiten noch eine Ordnung.
 */
interface ResponsibilitySource {
    fun ownersOf(tx: Transaction, tenantId: TenantId, roleId: String): OwnersOfRole

    fun rolesOf(tx: Transaction, tenantId: TenantId, identityId: UUID): RolesOfIdentity
}
