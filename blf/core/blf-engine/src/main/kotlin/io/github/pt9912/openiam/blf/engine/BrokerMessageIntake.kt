package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.InitializationParticipant
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.MessageIntakePort
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.ActivityBarrier
import io.github.pt9912.openiam.blf.model.FrameworkLog
import io.github.pt9912.openiam.blf.model.UnreadableEvent
import java.util.UUID

/** Nachrichteneingang nach SPEC-429 Nr. 6 und SPEC-402 Nr. 3. */
class BrokerMessageIntake(
    private val binding: BrokerIntakeBinding,
    private val unitOfWork: UnitOfWork,
    private val outbox: OutboxStore,
    private val clock: Clock,
    observability: ObservabilityPort,
    lifecycle: LifecycleWorkAdmission,
) : MessageIntakePort, InitializationParticipant {
    private val admission = BrokerIntakeAdmission(lifecycle)
    private val brokerCheck = Any()
    private val signals = BrokerIntakeSignals(observability, clock)
    private val barrier = ActivityBarrier(FrameworkLog(observability, clock, BrokerMessageIntake::class.java.name))

    /** Prüfung mit dem gebundenen Adapter und der Dauerhaftigkeit dieser Initialisierung (SPEC-429 Nr. 9). */
    fun verifyBroker(publisher: MessagePublisher, durability: Durability): BrokerVerdict = synchronized(brokerCheck) {
        if (admission.isBrokerVerified()) return BrokerVerdict.VERIFIED
        publisher.verify(binding.verification(durability)).also {
            if (it == BrokerVerdict.VERIFIED) admission.brokerVerified()
        }
    }

    override fun startWorkers() = admission.start()

    override fun stopWorkers() = admission.stop()

    /** Annahmen, die nach einem Aufnahmestopp noch zu Ende laufen. */
    fun pendingDeliveries(): Int = admission.pending()

    override fun receive(subscription: String, message: InboundMessage): IntakeResult {
        if (!admission.enter()) return IntakeResult.RETRY
        var result = IntakeResult.RETRY
        try {
            barrier.check("MessageIntakePort.receive")
            result = receiveAdmitted(subscription, message)
        } finally {
            result = admission.finish(result)
        }
        return result
    }

    private fun receiveAdmitted(subscription: String, message: InboundMessage): IntakeResult {
        val role = binding.roles[subscription] ?: return IntakeResult.RETRY
        return try {
            if (message.type !in binding.knownTypes) reject(IntakeRejection.UNREADABLE)
            if (message.type !in role.types) return IntakeResult.ACKNOWLEDGE
            val delivery = BrokerDelivery.read(message)
            val checked = unitOfWork.execute(TransactionScope.Tenant(delivery.tenantId)) { tx ->
                if (role is IntakeRoleBinding.Kernel) role.handler.beforeTrace(tx, delivery.tenantId)
                val event = verify(tx, delivery)
                if (role is IntakeRoleBinding.Kernel && kernel(role.handler, tx, event) != IntakeResult.ACKNOWLEDGE) {
                    throw RetryDelivery()
                }
                event
            }
            if (role is IntakeRoleBinding.Consumers) deliverToConsumers(role, delivery, checked)
            else IntakeResult.ACKNOWLEDGE
        } catch (rejection: RejectedDelivery) {
            val type = if (rejection.reason == IntakeRejection.UNREADABLE) "unreadable" else message.type
            signals.rejected(type, rejection.reason)
            IntakeResult.ACKNOWLEDGE
        } catch (failure: RuntimeException) {
            IntakeResult.RETRY
        }
    }

    /** Nicht lesbarer Inhalt aus dem Handler ist eine endgültige Abweisung als `unreadable` (SPEC-429 Nr. 6). */
    private fun kernel(handler: BrokerRoleHandler, tx: Transaction, event: VerifiedBrokerEvent): IntakeResult = try {
        handler.receive(tx, event)
    } catch (unreadable: UnreadableEvent) {
        reject(IntakeRejection.UNREADABLE)
    }

    private fun verify(tx: Transaction, delivery: BrokerDelivery): VerifiedBrokerEvent {
        val trace = outbox.trace(tx, delivery.tenantId, delivery.eventId) ?: reject(IntakeRejection.CAUSES_MISSING)
        val causes = trace.causes ?: reject(IntakeRejection.CAUSES_MISSING)
        if (trace.sentAt?.let { clock.now() >= it.plus(binding.retention) } == true) {
            reject(IntakeRejection.CAUSES_MISSING)
        }
        if (trace.messageDigest == null || trace.messageDigest != delivery.digest()) {
            reject(IntakeRejection.EVENT_MESSAGE_MISMATCH)
        }
        return VerifiedBrokerEvent(
            delivery.tenantId, delivery.eventId, delivery.type, delivery.body, trace.occurredAt, causes,
        )
    }

    private fun deliverToConsumers(
        role: IntakeRoleBinding.Consumers,
        delivery: BrokerDelivery,
        checked: VerifiedBrokerEvent,
    ): IntakeResult {
        var complete = true
        for (consumer in role.participants) {
            if (checked.type !in consumer.types) continue
            val result = try {
                consumer.port.receive(delivery.hull())
            } catch (failure: RuntimeException) {
                IntakeResult.RETRY
            }
            if (result != IntakeResult.ACKNOWLEDGE) {
                signals.deliveryFailed(consumer.id, checked)
                complete = false
            }
        }
        return if (complete) IntakeResult.ACKNOWLEDGE else IntakeResult.RETRY
    }

    private class RetryDelivery : RuntimeException()
}

/** Aufnahme, Quittungsentscheid und Lifecycle-Wechsel verwenden dieselbe Sperre. */
private class BrokerIntakeAdmission(private val lifecycle: LifecycleWorkAdmission) {
    private var started = false
    private var stopped = false
    private var count = 0
    private var verified = false

    fun start() = lifecycle.coordinate { state ->
        if (state == LifecycleState.READY && !stopped) started = true
    }

    fun stop() = lifecycle.coordinate {
        stopped = true
    }

    fun brokerVerified() = lifecycle.coordinate {
        verified = true
    }

    fun isBrokerVerified(): Boolean = lifecycle.coordinate { verified }

    fun enter(): Boolean = lifecycle.coordinate { state ->
        if (state != LifecycleState.READY || !started || stopped || !verified) return@coordinate false
        count++
        true
    }

    fun finish(result: IntakeResult): IntakeResult = lifecycle.coordinate { state ->
        count--
        if (state == LifecycleState.CLOSED) IntakeResult.RETRY else result
    }

    fun pending(): Int = lifecycle.coordinate { count }
}
