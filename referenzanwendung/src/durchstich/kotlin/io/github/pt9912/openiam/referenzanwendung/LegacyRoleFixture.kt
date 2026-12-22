package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.testing.insertFixture
import java.util.UUID

/**
 * Der lokale Prüfaufbau legt eine Legacy-Rolle mit Versionshistorie und Urhebern ihrer Anlage an. Er schreibt die
 * Spalten selbst: `permissions` ist dort der Text eines JSON-Arrays, das die Komposition als Liste liest.
 */
internal fun insertLegacyRole(
    tx: Transaction, tenant: TenantId, id: UUID, name: String, permission: String, approvalRequired: Boolean?,
) {
    val properties = buildMap {
        put("name", TypedValue.Text(name))
        put("permissions", TypedValue.Text("[\"$permission\"]"))
        approvalRequired?.let { put("approval_required", TypedValue.Bool(it)) }
    }
    PostgresObjectStore().insertFixture(tx, tenant, ObjectInstance(tenant, id, "role", "", 1, properties))
}
