package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/**
 * Vertrag, über den `open-iam-access` die Berechtigungsnamen kennt, die in einem Mehrnutzerziel oder in einem
 * Service-Account-Ziel Zuordnungen tragen (SPEC-309 Nr. 8 f)); Umsetzung `open-iam-provisioning`. Der Aufruf läuft in
 * der Transaktion des Aufrufers. Ist `account` registriert, ist der Vertrag Pflicht; ohne `account` hat keine Rolle
 * Mehrnutzer- oder Service-Account-Rechte (SPEC-309 Nr. 8 f)).
 *
 * Grenze: SPEC-309 Nr. 8 f) legt Operationen, Parameter und Ergebnis fest; `permissions` und `identityIds` sind dort
 * ohne Typ, hier `Set<String>` bzw. `Set<UUID>`.
 */
interface MultiUserTargetPermissions {
    /** Die Namen mit Rechten in einem Mehrnutzerziel (Nr. 8 a)); mit [identityId] auch die nach Nr. 8 b). */
    fun permissions(tx: Transaction, tenantId: TenantId, identityId: UUID?): Set<String>

    /** Die Identitäten, für die ein Name aus [permissions] in einem Service-Account-Ziel Rechte hat (Nr. 8 b)). */
    fun serviceAccountIdentities(tx: Transaction, tenantId: TenantId, permissions: Set<String>): Set<UUID>
}

/**
 * Vertrag, über den `open-iam-provisioning` bei der Freigabe einer Abbildung und beim Zuordnen eines Service-Accounts
 * fragt, ob eine nicht beendete Zuweisung mit `DIRECT` oder `RULE` besteht (SPEC-309 Nr. 8 f)); Umsetzung
 * `open-iam-access`. Ist `role` registriert, ist der Vertrag Pflicht.
 */
fun interface UnapprovedAssignments {
    /**
     * Wahr, wenn eine nicht beendete Zuweisung mit `DIRECT` oder `RULE` besteht; die Spezifikation führt dazu
     * allein die Signatur. [identityIds] fehlt: ohne Einschränkung auf Identitäten.
     */
    fun exists(tx: Transaction, tenantId: TenantId, permissions: Set<String>, identityIds: Set<UUID>?): Boolean
}
