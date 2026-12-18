package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/**
 * Vertrag, über den `open-iam-access` und `open-iam-governance` in der Transaktion des Aufrufers Ruheeinträge von
 * Stellungen schreiben und entfernen (SPEC-341 Nr. 1 d)); Umsetzung `open-iam-identity`. Eine Stellung ist eine der
 * Arten `ROLE_OWNER`, `ROLE_APPROVER`, `OFFER_APPROVER` und `REVIEWER`; `RELATION` ist ein Programmfehler, Relationen
 * schreibt `MutationParticipant` (SPEC-340 Nr. 1, SPEC-341 Nr. 11). Jede Operation läuft in der Transaktion des
 * Aufrufers und liefert nichts.
 */
interface DormancyRecorder {
    /**
     * Schreibt den Eintrag einer Stellung, die für eine Identität in `DISABLED` mit `LEFT` oder `DELETED` entsteht;
     * je [ref] und Principal besteht höchstens einer, ein bestehender erhält eine höhere `version`
     * (SPEC-341 Nr. 11 a)).
     */
    fun record(
        tx: Transaction,
        tenantId: TenantId,
        identityId: UUID,
        kind: DormantLinkKind,
        ref: String,
        principal: Actor,
    )

    /** Entfernt die Einträge zu [ref] beim Löschen einer Rolle oder eines Angebots, beim Schließen einer Kampagne. */
    fun remove(tx: Transaction, tenantId: TenantId, kind: DormantLinkKind, ref: String)
}

/**
 * Vertrag, über den `open-iam-access` und `open-iam-governance` in der Transaktion des Aufrufers die
 * `assignmentRevision` benannter Identitäten erhöhen oder ohne Erhöhung sperren (SPEC-341 Nr. 1 e), Nr. 9 und Nr. 11);
 * Umsetzung `open-iam-identity`. [advance] erhöht je Identität den Zähler um 1, aufsteigend nach `identityId`, unter
 * einer ausschließlichen Sperre bis zum Ende der Transaktion. Kann die Datenhaltung das nicht gewähren, ist das
 * `TransactionFailed` mit `CONFLICT`; der Vertrag fängt es nicht ab und meldet dem Aufrufer sonst nichts (SPEC-341
 * Nr. 11 b)). [lock] sperrt die Zähler in derselben Ordnung ausschließlich bis zum Ende der Transaktion, auch einen,
 * der noch nicht besteht, und schreibt nichts (SPEC-341 Nr. 11 c)).
 */
interface AssignmentRevision {
    fun advance(tx: Transaction, tenantId: TenantId, identityIds: List<UUID>)

    fun lock(tx: Transaction, tenantId: TenantId, identityIds: List<UUID>)
}
