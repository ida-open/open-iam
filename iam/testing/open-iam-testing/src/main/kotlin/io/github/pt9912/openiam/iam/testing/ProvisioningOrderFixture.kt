package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.iam.api.ProvisioningOrderPort
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState
import io.github.pt9912.openiam.iam.api.ProvisioningOrderView
import java.time.Instant
import java.util.UUID

/**
 * Ein Provisionierungsauftrag des Mandanten A für die Fixture. [subjectId] ist die Identität des Quellobjekts,
 * [reasonCode] der Ursachencode des Auftrags (`lastReasonCode`). [readable] falsch: Der Policy fehlt `object.read` am
 * Quellobjekt für jeden Principal (SPEC-483 Nr. 1), der Auftrag ist nicht erlaubt. [attempts] und [readRetries] sind
 * die Zähler (SPEC-119 Nr. 3).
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
}

/** Aufbau der Szenarien von `ProvisioningOrderPort`: der Port des Aufrufers und die Mittel für den Zustand. */
class ProvisioningOrderSubject(val port: ProvisioningOrderPort, val fixture: ProvisioningOrderFixture)
