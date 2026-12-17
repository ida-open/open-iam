package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.MessageIntakePort
import io.github.pt9912.openiam.blf.api.MessagePublisher
import io.github.pt9912.openiam.blf.api.OutboundMessage
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.BrokerKernelRole
import io.github.pt9912.openiam.blf.engine.BrokerMessageIntake
import io.github.pt9912.openiam.blf.engine.BrokerRoleHandler
import io.github.pt9912.openiam.blf.engine.LifecycleWorkAdmission
import io.github.pt9912.openiam.blf.engine.VerifiedBrokerEvent
import io.github.pt9912.openiam.blf.testing.memory.EngineDefect
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.time.Instant
import java.util.UUID

/**
 * Mittel von `MSG-CT-15` mit der Umsetzung [BrokerMessageIntake] aus `blf-engine` über den Speichern des Testkits: Die
 * Prozessrolle verarbeitet `ObjectChanged.v2` und `RelationChanged.v2`; ihre Verarbeitung wirkt je `eventId` einmal und
 * zählt die Wirkung. [EngineDefect.INTAKE_IGNORES_TYPE] und [EngineDefect.INTAKE_IGNORES_BODY] setzen vor der Umsetzung
 * `type` bzw. `body` der Nachricht auf den Stand der Outbox; der Prüfwert sieht die Änderung dann nicht.
 */
internal class MemoryPendingIntake(defect: EngineDefect?) : PendingIntake, AutoCloseable {
    private val world = EngineWorld(TENANT)
    private val observability = MemoryObservability(null)
    private val binding = BrokerIntakeBinding(
        INSTALLATION, ProcessDeclarations(emptyList(), emptyList()), InitializationRequest(),
        mapOf(BrokerKernelRole.PROCESS to EffectHandler()),
    )
    private val port = BrokerMessageIntake(
        binding, world.memoryUnitOfWork, world.outbox, { OCCURRED }, observability,
        LifecycleWorkAdmission().apply { transitionTo(LifecycleState.READY) },
    )

    override val intake: MessageIntakePort = when (defect) {
        EngineDefect.INTAKE_IGNORES_TYPE -> MessageIntakePort { subscription, message ->
            port.receive(subscription, InboundMessage(stored(message).type, message.headers, message.body))
        }
        EngineDefect.INTAKE_IGNORES_BODY -> MessageIntakePort { subscription, message ->
            port.receive(subscription, InboundMessage(message.type, message.headers, stored(message).body))
        }
        else -> port
    }

    override val types: List<String> =
        binding.verification(Durability.REQUIRED).subscriptions.single { it.name == PROCESS }.types

    override fun ready(publisher: MessagePublisher, durability: Durability) {
        port.verifyBroker(publisher, durability)
        port.startWorkers()
    }

    override fun pending(): OutboundMessage {
        val subject = UUID.randomUUID()
        val draft = EventDraft(
            UUID.randomUUID(), OBJECT, subject, 1, OCCURRED, UUID(0, 7).toString(), subject.toString(),
            mapOf("typeId" to ModellWelt.TYPE, "change" to "CREATED"), CAUSES,
        )
        val schema = checkNotNull(ModellWelt.REGISTRY.snapshot(ModellWelt.TYPE)).version
        val row = brokerEventRow(TENANT, draft, schema)
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { world.outbox.append(it, TENANT, row) }
        return OutboundMessage(row.eventId, TENANT, row.type, row.key, row.headers, row.body)
    }

    override fun effects(eventId: UUID): Int = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) {
        world.counters.lock(it, TENANT, effect(eventId), CounterMode.READ).toInt()
    }

    override fun rejections(code: String): Int {
        observability.export()
        return observability.received().filterIsInstance<ReceivedSignal.Counter>()
            .filter { it.name == "blf.events.rejected" && it.attributes["code"] == code }
            .sumOf { it.delta.toInt() }
    }

    override fun close() = observability.close()

    private fun stored(message: InboundMessage) = world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) {
        val id = UUID.fromString(message.headers.getValue(MessagingContract.MESSAGE_ID_HEADER))
        world.outbox.unhandled(it, TENANT, UNHANDLED).single { row -> row.eventId == id }
    }

    /** Wirkt je `eventId` einmal: Die erste Verarbeitung zählt hoch, jede weitere quittiert ohne Wirkung. */
    private inner class EffectHandler : BrokerRoleHandler {
        override fun beforeTrace(tx: Transaction, tenantId: TenantId) = Unit

        override fun receive(tx: Transaction, event: VerifiedBrokerEvent): IntakeResult {
            val key = effect(event.eventId)
            if (world.counters.lock(tx, TENANT, key, CounterMode.READ) == 0L) {
                world.counters.lock(tx, TENANT, key, CounterMode.ADVANCE)
            }
            return IntakeResult.ACKNOWLEDGE
        }
    }

    private companion object {
        const val INSTALLATION = "Pending_Probe"
        const val PROCESS = "blf_Pending_Probe_process"
        const val OBJECT = "ObjectChanged.v2"
        const val UNHANDLED = 100
        val TENANT = TenantId("pending-intake")
        val OCCURRED: Instant = Instant.parse("2030-01-02T03:04:05.123456Z")
        val CAUSES = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "fixture")))

        fun effect(eventId: UUID) = CounterKey.Package("effect-$eventId")
    }
}
