package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/** Zustand des Lebenszyklus einer Identität (SPEC-224 Nr. 1), geschlossene Menge. */
enum class DirectoryState { PLANNED, ACTIVE, DISABLED, DELETED }

/** Grund des Lebenszyklus (SPEC-224 Nr. 1), geschlossene Menge. */
enum class DirectoryReason { LEFT, TEMPORARY_ABSENCE, SECURITY_HOLD }

/** `reason` ist bei `DISABLED` gesetzt, bei `DELETED` `LEFT`, sonst `null`. */
data class DirectoryLifecycle(val state: DirectoryState, val reason: DirectoryReason?)

/**
 * Lesender Vertrag auf die Identitätsverwaltung (SPEC-341 Nr. 1 a)), im Umfang, den die Provisionierung liest: Zustand mit
 * Grund und die Personen einer Identität. Umsetzung `open-iam-identity`; beide Aufrufe laufen in der Transaktion des
 * Aufrufers.
 */
interface IdentityDirectory {
    /** Zustand und Grund; `null`, wenn die Identität keinen Datensatz des Lebenszyklus führt. */
    fun lifecycle(tx: Transaction, tenantId: TenantId, identityId: UUID): DirectoryLifecycle?

    /** Die Personen der Identität (SPEC-348 Nr. 5), für die Prüfung der Vier-Augen-Regel an einem Auftrag. */
    fun personIds(tx: Transaction, tenantId: TenantId, identityId: UUID): List<String>
}
