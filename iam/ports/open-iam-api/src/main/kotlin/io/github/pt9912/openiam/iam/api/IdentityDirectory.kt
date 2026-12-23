package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.time.Instant
import java.util.UUID

/** Zustand des Lebenszyklus einer Identität (SPEC-224 Nr. 1), geschlossene Menge. */
enum class DirectoryState { PLANNED, ACTIVE, DISABLED, DELETED }

/** Grund des Lebenszyklus (SPEC-224 Nr. 1), geschlossene Menge. */
enum class DirectoryReason { LEFT, TEMPORARY_ABSENCE, SECURITY_HOLD }

/** `reason` ist bei `DISABLED` gesetzt, bei `DELETED` `LEFT`, sonst `null`. */
data class DirectoryLifecycle(val state: DirectoryState, val reason: DirectoryReason?)

/**
 * Was die Zuweisungsschranke über eine Identität liest (SPEC-309 Nr. 2 und Nr. 3 b)): Art, Zustand mit Grund,
 * `everActive` und ob eine Dienstidentität eine wirksame Verantwortliche hat (SPEC-338 Nr. 3); bei `PERSON` ist
 * [responsibleEffective] falsch.
 */
data class DirectoryAssignee(
    val kind: IdentityKind,
    val lifecycle: DirectoryLifecycle,
    val everActive: Boolean,
    val responsibleEffective: Boolean,
)

/**
 * Lesender Vertrag auf die Identitätsverwaltung (SPEC-341 Nr. 1 a)), im Umfang, den Provisionierung und
 * Zuweisungsschranke lesen: Zustand mit Grund, die Personen einer Identität und ihre Angaben für die Schranke.
 * Umsetzung `open-iam-identity`; jeder Aufruf läuft in der Transaktion des Aufrufers.
 */
interface IdentityDirectory {
    /** Zustand und Grund; `null`, wenn die Identität keinen Datensatz des Lebenszyklus führt. */
    fun lifecycle(tx: Transaction, tenantId: TenantId, identityId: UUID): DirectoryLifecycle?

    /** Die Personen der Identität (SPEC-348 Nr. 5), für die Prüfung der Vier-Augen-Regel an einem Auftrag. */
    fun personIds(tx: Transaction, tenantId: TenantId, identityId: UUID): List<String>

    /** Alle Identitäten der genannten Person im gebundenen Mandantenbestand. */
    fun members(tx: Transaction, tenantId: TenantId, personId: UUID): Set<UUID>

    /**
     * Angaben für die Zuweisungsschranke, die Wirksamkeit der Verantwortlichen zu [at]; `null`, wenn die Identität
     * keinen Datensatz des Lebenszyklus führt.
     */
    fun assignee(tx: Transaction, tenantId: TenantId, identityId: UUID, at: Instant): DirectoryAssignee?
}
