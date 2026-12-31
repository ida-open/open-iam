package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.MessageIntakePort
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.BrokerKernelRole
import io.github.pt9912.openiam.blf.engine.BrokerMessageIntake
import io.github.pt9912.openiam.blf.engine.BrokerRoleHandler
import io.github.pt9912.openiam.blf.engine.LifecycleWorkAdmission

/** Adapterkonfiguration des gemeinsamen Brokereingangs der Referenzkomposition. */
data class CalculationMessaging(
    val publisher: MessagePublisher,
    val observability: ObservabilityPort,
    val retentionDays: Int = BrokerIntakeBinding.DEFAULT_RETENTION_DAYS,
    val durability: Durability = Durability.REQUIRED,
)

internal class ReferenceBrokerReception(
    private val config: CalculationMessaging,
    installationId: String,
    declarations: ProcessDeclarations,
    roles: Map<BrokerKernelRole, BrokerRoleHandler>,
    unitOfWork: UnitOfWork,
    outbox: OutboxStore,
    clock: Clock,
    ready: () -> Boolean = { true },
) : AutoCloseable {
    private val lifecycle = LifecycleWorkAdmission()
    private val binding = BrokerIntakeBinding(
        installationId, declarations, InitializationRequest(), roles,
        retentionDays = config.retentionDays,
    )
    private val intake = BrokerMessageIntake(binding, unitOfWork, outbox, clock, config.observability, lifecycle)
    val port = MessageIntakePort { subscription, message ->
        if (ready()) intake.receive(subscription, message) else IntakeResult.RETRY
    }

    fun start() {
        lifecycle.transitionTo(LifecycleState.INITIALIZING)
        verifyBroker()
        lifecycle.transitionTo(LifecycleState.READY)
        intake.startWorkers()
    }

    fun verifyBroker(): BrokerVerdict = intake.verifyBroker(config.publisher, config.durability)

    /** Ab dem Aufruf nimmt der Eingang keine Zustellung mehr an; angenommene laufen bis [close] weiter. */
    fun stopAccepting() {
        lifecycle.transitionTo(LifecycleState.SHUTTING_DOWN)
        intake.stopWorkers()
    }

    override fun close() {
        lifecycle.transitionTo(LifecycleState.SHUTTING_DOWN)
        intake.stopWorkers()
        lifecycle.transitionTo(LifecycleState.CLOSED)
    }
}
