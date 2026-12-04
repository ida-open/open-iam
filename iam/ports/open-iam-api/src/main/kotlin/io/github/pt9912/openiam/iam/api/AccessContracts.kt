package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/**
 * Vertrag, über den `open-iam-access` und `open-iam-governance` in der Transaktion des Aufrufers Ruheeinträge von
 * Stellungen schreiben und entfernen (SPEC-341 Nr. 1 d)); Umsetzung `open-iam-identity`. Eine Stellung ist eine der
 * Arten `ROLE_OWNER`, `ROLE_APPROVER`, `OFFER_APPROVER` und `REVIEWER`; `RELATION` trägt der Vertrag nicht, Relationen
 * schreibt `MutationParticipant` (SPEC-340 Nr. 1).
 *
 * Grenze: Die Spezifikation beschreibt die Wirkung, nicht Operation, Parameter und Ergebnis. [record]
 * nennt den Principal, dessen Stellung entsteht, und die Identität, deren Austritt oder Zuordnung den Eintrag erzeugt;
 * [ref] ist bei `ROLE_OWNER` und `ROLE_APPROVER` die `roleId`, bei `OFFER_APPROVER` die `offerId`, bei `REVIEWER` die
 * `campaignId`, als Text (SPEC-340 Nr. 1).
 */
interface DormancyRecorder {
    /** Schreibt den Eintrag einer Stellung, die für eine Identität in `DISABLED` mit `LEFT` oder `DELETED` entsteht. */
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
 * `assignmentRevision` benannter Identitäten erhöhen (SPEC-341 Nr. 1 e) und Nr. 9); Umsetzung `open-iam-identity`. Die
 * Umsetzung erhöht mehrere Zähler aufsteigend nach `identityId`.
 *
 * Grenze: Die Spezifikation beschreibt die Wirkung, nicht Operation, Parameter und Ergebnis; wie ein
 * unterlegener Schreiber das erfährt (Nr. 9: „liest neu und wiederholt“), nennt sie nicht.
 */
fun interface AssignmentRevision {
    fun advance(tx: Transaction, tenantId: TenantId, identityIds: Set<UUID>)
}
