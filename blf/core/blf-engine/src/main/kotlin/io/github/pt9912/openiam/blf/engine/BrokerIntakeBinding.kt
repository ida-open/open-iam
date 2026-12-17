package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BrokerVerification
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LocalEventConsumer
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.SubscriptionRequest
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** Rollen der transaktionalen Fachverarbeitung, die eine Brokerkomposition einzeln binden kann. */
enum class BrokerKernelRole(internal val subscriptionSuffix: String) {
    RECALCULATION("recalculation"),
    PROCESS("process"),
}

/** Geprüfte Nachricht mit Urhebern und Zeitpunkt aus der persistenten Outbox (SPEC-402 Nr. 3). */
data class VerifiedBrokerEvent(
    val tenantId: TenantId,
    val eventId: UUID,
    val type: String,
    val body: ByteArray,
    val occurredAt: Instant,
    val causes: CauseSet,
)

/** Transaktionaler Rollenanschluss für Fachverarbeitung nach erfolgreicher Eingangsprüfung. */
fun interface BrokerRoleHandler {
    /** Nimmt bei Bedarf vor der Trace-Abfrage die fachlich erforderlichen ersten Sperren. */
    fun beforeTrace(tx: Transaction, tenantId: TenantId) = Unit

    /**
     * ACK bestätigt die Fachverarbeitung erst mit dem Commit. RETRY rollt die Transaktion zurück. `UnreadableEvent`
     * rollt sie zurück und weist die Nachricht als nicht lesbar ab (SPEC-429 Nr. 6).
     */
    fun receive(tx: Transaction, event: VerifiedBrokerEvent): IntakeResult
}

internal sealed interface IntakeRoleBinding {
    val types: Set<String>

    data class Kernel(override val types: Set<String>, val handler: BrokerRoleHandler) : IntakeRoleBinding

    class Consumers(val participants: List<RegisteredBrokerConsumer>) : IntakeRoleBinding {
        override val types = participants.flatMap { it.types }.toSet()
    }
}

internal data class RegisteredBrokerConsumer(val id: String, val types: Set<String>, val port: LocalEventConsumer)

/** Bindung eines Brokerprozesses für die Konfigurationsphase nach SPEC-428 Nr. 3 a). */
class BrokerIntakeBinding(
    installationId: String,
    declarations: ProcessDeclarations,
    request: InitializationRequest,
    kernelHandlers: Map<BrokerKernelRole, BrokerRoleHandler> = emptyMap(),
    localConsumers: List<LocalEventConsumer> = emptyList(),
    retentionDays: Int = DEFAULT_RETENTION_DAYS,
) {
    internal val knownTypes = CORE_EVENTS + declarations.eventTypes.map { it.type }
    internal val retention: Duration
    internal val roles: Map<String, IntakeRoleBinding>

    init {
        if (!INSTALLATION_ID.matches(installationId)) {
            throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = "INSTALLATION_ID")
        }
        if (retentionDays <= 0) {
            throw InitializationFailed(ErrorCode.EVENT_CONFIGURATION_INVALID, parameter = "EVENT_CAUSES_RETENTION")
        }
        retention = Duration.ofDays(retentionDays.toLong())
        val consumers = consumerBindings(request, localConsumers)
        roles = buildMap {
            for ((role, handler) in kernelHandlers) {
                val types = if (role == BrokerKernelRole.RECALCULATION) CORE_EVENTS else knownTypes
                put("blf_${installationId}_${role.subscriptionSuffix}", IntakeRoleBinding.Kernel(types, handler))
            }
            if (consumers.isNotEmpty()) put("blf_${installationId}_consumer", IntakeRoleBinding.Consumers(consumers))
        }
    }

    /** Abonnementnamen und Typen werden für die Brokerprüfung aus derselben Bindung gelesen wie beim Eingang. */
    fun verification(durability: Durability): BrokerVerification = BrokerVerification(
        roles.map { (name, role) -> SubscriptionRequest(name, role.types.sorted()) },
        durability,
    )

    private fun consumerBindings(
        request: InitializationRequest,
        ports: List<LocalEventConsumer>,
    ): List<RegisteredBrokerConsumer> {
        val proposed = request.brokerConsumers?.consumerIds
        if (proposed == null && ports.isEmpty()) return emptyList()
        val registered = ports.map { RegisteredBrokerConsumer(it.consumerId, it.types.toSet(), it) }
        val ids = registered.map { it.id }.toSet()
        if (proposed.isNullOrEmpty() || proposed.size != ports.size || proposed.toSet() != ids ||
            ids.size != ports.size || registered.any {
                !CONSUMER_ID.matches(it.id) || it.types.isEmpty() || !knownTypes.containsAll(it.types)
            }
        ) {
            throw InitializationFailed(ErrorCode.EVENT_CONFIGURATION_INVALID, parameter = "brokerConsumers")
        }
        return registered
    }

    companion object {
        const val DEFAULT_RETENTION_DAYS = 30
        private val INSTALLATION_ID = Regex("[A-Za-z0-9_-]{1,64}")
        private val CONSUMER_ID = Regex("[a-z0-9-]{1,64}")
        private val CORE_EVENTS = setOf("ObjectChanged.v2", "RelationChanged.v2")
    }
}
