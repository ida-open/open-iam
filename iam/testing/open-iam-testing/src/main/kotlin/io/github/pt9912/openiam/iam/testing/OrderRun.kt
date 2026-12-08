package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.ContractError
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.OrderDecision
import io.github.pt9912.openiam.iam.api.OrderFilter
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState
import io.github.pt9912.openiam.iam.api.ProvisioningOrderState.QUARANTINED
import io.github.pt9912.openiam.iam.api.ProvisioningOrderView
import java.util.UUID

internal const val ORDER_OBJECT_READ = "object.read"
internal const val ORDER_READ = "provisioning.order.read"
internal const val ORDER_DECIDE = "provisioning.order.decide"

/** Der Ablauf eines Falls von `ProvisioningOrderPort`: Aufbau, Aufrufer und die Aufrufe mit Voreinstellung. */
internal class OrderRun(subject: ProvisioningOrderSubject) {
    val fixture = subject.fixture
    val port = subject.port
    val cast: Cast
    var counter = 0
    private var next = 0x500L

    init {
        fixture.reset()
        cast = Cast(fixture)
    }

    fun cmd() = "cmd-${++counter}"

    /** Der Aufrufer: eine Person, deren Identität keinem Quellobjekt der Aufträge entspricht. */
    val caller = cast.other
    val subject = cast.proposer.identityId

    fun reading() = caller.context(ORDER_READ, ORDER_OBJECT_READ)

    fun typeFixture(): ProvisioningOrderTypeFixture = fixture as? ProvisioningOrderTypeFixture
        ?: throw ContractError("Der Vertragsfall benötigt ProvisioningOrderTypeFixture für unterscheidbare Quelltypen")

    fun deciding() = caller.context(ORDER_DECIDE)

    fun seed(
        state: ProvisioningOrderState = QUARANTINED,
        target: String = "t-1",
        subject: UUID = this.subject,
        reason: String? = "RETRIES_EXHAUSTED",
        id: UUID = uuid(next++),
        readable: Boolean = true,
        superseded: Boolean = false,
        createdAt: java.time.Instant = FIXED_NOW,
        attempts: Int = 0,
        readRetries: Int = 0,
        decidable: Boolean = true,
    ): ProvisioningOrderView = fixture.order(
        OrderSeed(id, target, subject, state, reason, superseded, readable, createdAt, attempts, readRetries,
            decidable),
    )

    fun view(id: UUID) = port.read(reading(), id)

    fun decide(
        view: ProvisioningOrderView,
        decision: OrderDecision,
        ctx: SecurityContext = deciding(),
        version: Long = view.version,
        commandId: String = cmd(),
    ) = port.decide(ctx, view.orderId, decision, version, commandId)

    fun list(filter: OrderFilter = OrderFilter(null, null, null), cursor: String? = null, limit: Int? = null) =
        port.list(reading(), filter, cursor, limit)

    /** Die Abweisung lässt Zustand und `version` des Auftrags unverändert. */
    fun refused(what: String, before: ProvisioningOrderView, call: () -> Any?) =
        expectRejected(what, call).also {
            oracle(view(before.orderId) == before) { "$what ändert den Auftrag: ${view(before.orderId)}" }
        }
}
