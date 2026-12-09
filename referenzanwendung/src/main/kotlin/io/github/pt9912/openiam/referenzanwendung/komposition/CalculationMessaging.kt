package io.github.pt9912.openiam.referenzanwendung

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
import io.github.pt9912.openiam.blf.engine.CalculationBrokerRole
import io.github.pt9912.openiam.blf.engine.LifecycleWorkAdmission

/** Bindung des Adapters für den Calculation-Eingang der Referenzkomposition. */
data class CalculationMessaging(
    val publisher: MessagePublisher,
    val observability: ObservabilityPort,
    val retentionDays: Int = BrokerIntakeBinding.DEFAULT_RETENTION_DAYS,
    val durability: Durability = Durability.REQUIRED,
)

internal class CalculationReception(
    private val config: CalculationMessaging,
    installationId: String,
    declarations: ProcessDeclarations,
    role: CalculationBrokerRole,
    unitOfWork: UnitOfWork,
    outbox: OutboxStore,
    clock: Clock,
) : AutoCloseable {
    private val lifecycle = LifecycleWorkAdmission()
    private val binding = BrokerIntakeBinding(
        installationId, declarations, InitializationRequest(), mapOf(BrokerKernelRole.RECALCULATION to role),
        retentionDays = config.retentionDays,
    )
    private val intake = BrokerMessageIntake(binding, unitOfWork, outbox, clock, config.observability, lifecycle)
    val port: MessageIntakePort = intake

    fun start() {
        lifecycle.transitionTo(LifecycleState.INITIALIZING)
        verifyBroker()
        lifecycle.transitionTo(LifecycleState.READY)
        intake.startWorkers()
    }

    fun verifyBroker(): BrokerVerdict = intake.verifyBroker(config.publisher, config.durability)

    override fun close() {
        lifecycle.transitionTo(LifecycleState.SHUTTING_DOWN)
        intake.stopWorkers()
        lifecycle.transitionTo(LifecycleState.CLOSED)
    }
}
