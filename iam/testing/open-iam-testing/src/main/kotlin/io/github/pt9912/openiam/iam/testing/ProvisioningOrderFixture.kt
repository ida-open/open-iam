package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.iam.api.ProvisioningOrderPort
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState
import io.github.pt9912.openiam.iam.api.ProvisioningOrderView
import io.github.pt9912.openiam.iam.api.ReleaseBasis
import java.time.Instant
import java.util.UUID

/**
 * Ein Provisionierungsauftrag des Mandanten A für die Fixture. [subjectId] ist die Identität des Quellobjekts,
 * [reasonCode] der Ursachencode des Auftrags (`lastReasonCode`). [readable] falsch: Der Policy fehlt `object.read` am
 * Quellobjekt für jeden Principal (SPEC-483 Nr. 1), der Auftrag ist nicht erlaubt. [attempts] und [readRetries] sind
 * die Zähler (SPEC-119 Nr. 3). [decidable] falsch: Die Policy erteilt `provisioning.order.decide` am Quellobjekt für
 * keinen Principal (SPEC-483 Nr. 1).
 */
data class OrderSeed(
    val orderId: UUID,
    val targetId: String,
    val subjectId: UUID,
    val state: ProvisioningOrderState,
    val reasonCode: String? = null,
    val superseded: Boolean = false,
    val readable: Boolean = true,
    val createdAt: Instant = FIXED_NOW,
    val attempts: Int = 0,
    val readRetries: Int = 0,
    val decidable: Boolean = true,
)

/**
 * Die Mittel des Aufrufers für `ProvisioningOrderPort` (SPEC-299 Nr. 2 d)): Aufträge entstehen aus der Verarbeitung der
 * Sollzustände, nicht über den Port; die Fixture legt sie im Mandanten A an. [reset] stellt die Mandanten A und B und
 * nichts sonst bereit und stellt die Uhr auf [FIXED_NOW]. Die Berechtigungen eines Aufrufs teilt
 * `SecurityContext.permissions` zu.
 */
interface ProvisioningOrderFixture : AccessFixture {
    /** Legt den Auftrag an und liefert seine Sicht (`version` 1, die übrigen Felder aus [OrderSeed]). */
    fun order(seed: OrderSeed): ProvisioningOrderView

    /** Der Zustand des Auftrags; `null`, wo er fehlt. */
    fun orderState(orderId: UUID): ProvisioningOrderState?

    /** Legt im Mandanten A eine gespeicherte Abbildung des Ziels an (SPEC-483 Nr. 6 a)), Quelltyp `identity`. */
    fun storedMapping(targetId: String)

    /** Legt im Mandanten B eine gespeicherte Abbildung desselben Ziels an (SPEC-483 Nr. 1, Nr. 6 a)). */
    fun storedMappingInTenantB(targetId: String)

    /** Der Lebenszyklus der Identität ist `DELETED` (SPEC-125 i)); sie wurde mit [identity] angelegt. */
    fun deleted(identityId: UUID)

    /**
     * Legt das Paar aus [identityId] und [targetId] im Mandanten A an, in der Form [kind]. [orderPersons] sind die
     * Personen (`subjectPersonIds`), die ein Auftrag des Paars beim Anlegen festhielt (SPEC-483 Nr. 9 c)).
     */
    fun pair(identityId: UUID, targetId: String, kind: PairKind, orderPersons: Set<String> = emptySet())

    /** Die Freigabe zum Löschen für Identität und Ziel (SPEC-483 Nr. 9 d)); `null`, wo keine gilt. */
    fun release(identityId: UUID, targetId: String): ReleaseRecord?
}

/** Die Form eines Paars aus Identität und Ziel für die Freigabe zum Löschen (SPEC-125 i), SPEC-483 Nr. 9 b)). */
enum class PairKind {
    /** Das Ziel ist entfernt und nicht neu freigegeben; das Paar hat ein `account`, nicht bestätigt. */
    REMOVED,

    /**
     * Das Paar ist belegt nie verwaltet (SPEC-125 i) (3)): kein `account`, `everManaged` falsch, kein
     * `AccountCreation`, und sein einziger Auftrag ist `DISCARDED` ohne unbekannten Ausgang, sodass das Paar ein
     * „Paar mit Auftrag“ ist (SPEC-483 Nr. 9 b)); das Ziel besteht.
     */
    NEVER_MANAGED,

    /**
     * Das Ziel ist entfernt und nicht neu freigegeben; das Paar ist sonst belegt nie verwaltet wie bei [NEVER_MANAGED]:
     * ohne `account`, mit einem Auftrag in `DISCARDED`.
     */
    REMOVED_NEVER_MANAGED,

    /** Das Ziel ist entfernt und danach neu freigegeben; das Paar hat ein aktives `account`, nicht bestätigt. */
    REMOVED_AND_GRANTED_AGAIN,

    /** Das Paar ist bestätigt (SPEC-125 i) (1)); das Ziel besteht. */
    CONFIRMED,

    /** Das Paar ist bestätigt (SPEC-125 i) (1)); das Ziel ist entfernt und nicht neu freigegeben. */
    CONFIRMED_AND_REMOVED,

    /** Das Ziel besteht; das Paar hat ein aktives `account`, nicht bestätigt. */
    ACTIVE,

    /** Das Ziel besteht; das Paar hat kein `account`, aber einen Auftrag mit Sollzustand `ACTIVE` in `PENDING`. */
    OPEN_ORDER,
}

/** Die Freigabe zum Löschen, wie die Ablage sie hält (SPEC-483 Nr. 9 d)): Grundlage, Bestätigender, Zeitpunkt. */
data class ReleaseRecord(val basis: ReleaseBasis, val confirmedBy: String, val confirmedAt: Instant)

/** Aufbau der Szenarien von `ProvisioningOrderPort`: der Port des Aufrufers und die Mittel für den Zustand. */
class ProvisioningOrderSubject(val port: ProvisioningOrderPort, val fixture: ProvisioningOrderFixture)
