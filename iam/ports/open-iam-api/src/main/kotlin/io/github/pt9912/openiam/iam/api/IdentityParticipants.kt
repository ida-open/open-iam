package io.github.pt9912.openiam.iam.api

import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/**
 * Vertrag, über den `open-iam-identity` in seiner Transaktion die Anlässe des Lebenszyklus und der Organisation meldet
 * (SPEC-341 Nr. 1 b)); Umsetzung `open-iam-access` und `open-iam-governance`. Für das Löschen gilt allein
 * [IdentityRemovalParticipant]. Jede Operation läuft in der Transaktion des Aufrufers.
 *
 * Grenze: SPEC-341 Nr. 1 b) nennt die Anlässe, nicht Operationen und Parameter; Namen und Parameter legt dieser
 * Vertrag je Anlass fest.
 */
interface IdentityLifecycleParticipant {
    fun firstActivation(tx: Transaction, tenantId: TenantId, identityId: UUID)

    fun exit(tx: Transaction, tenantId: TenantId, identityId: UUID)

    fun securityHold(tx: Transaction, tenantId: TenantId, identityId: UUID)

    /** Setzen, Ändern oder Entfernen der Vorgesetzten: [previousManagerId] und [managerId] fehlen, wo es keine gab. */
    fun managerChanged(
        tx: Transaction,
        tenantId: TenantId,
        identityId: UUID,
        previousManagerId: UUID?,
        managerId: UUID?,
    )

    /** Darf die Benennung mit einer `BlfException` abweisen (SPEC-338 Nr. 4). */
    fun responsibleNamed(tx: Transaction, tenantId: TenantId, serviceId: UUID, responsibleId: UUID)

    /** Zuordnen eines Principals (SPEC-346 Nr. 9); [previousIdentityId] fehlt bei einer neuen Zuordnung. */
    fun principalLinked(tx: Transaction, tenantId: TenantId, identityId: UUID, previousIdentityId: UUID?)
}

/**
 * Vertrag, den `open-iam-identity` in der Transaktion eines Löschens aufruft (SPEC-314 Nr. 1); Umsetzung
 * `open-iam-access`, `open-iam-governance` und `open-iam-provisioning`.
 *
 * Grenze: Die Spezifikation nennt weder Operation noch Parameter; dieser Vertrag führt sie als Einzige.
 */
fun interface IdentityRemovalParticipant {
    fun removeIdentity(tx: Transaction, tenantId: TenantId, identityId: UUID)
}

/**
 * Vertrag, über den `open-iam-provisioning` seine Vermerke an die Ablage übergibt (SPEC-362 Nr. 5 a)); Umsetzung
 * `open-iam-identity`. [record] läuft in der Transaktion des Anlasses, bei `CLEAR` samt `ClosedMark`; [closed] sagt, ob
 * der Vermerk beendet ist.
 */
interface DurableMarkLedger {
    fun record(tx: Transaction, tenantId: TenantId, entry: MarkEntry)

    fun closed(tx: Transaction, tenantId: TenantId, category: MarkCategory, markId: String): Boolean
}
