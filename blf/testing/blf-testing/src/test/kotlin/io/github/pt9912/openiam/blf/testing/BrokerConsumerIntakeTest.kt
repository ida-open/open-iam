package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.BrokerConsumers
import io.github.pt9912.openiam.blf.api.BrokerVerdict
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Durability
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.InboundMessage
import io.github.pt9912.openiam.blf.api.InitializationRequest
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.LocalEventConsumer
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.LogLevel
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.blf.engine.BrokerMessageIntake
import io.github.pt9912.openiam.blf.engine.LifecycleWorkAdmission
import io.github.pt9912.openiam.blf.engine.OutboxEventWriter
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.testing.memory.MemoryBroker
import io.github.pt9912.openiam.blf.testing.memory.MemoryObservability
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class BrokerConsumerIntakeTest {
    private val world = EngineWorld(TENANT)
    private val observability = MemoryObservability(null)

    @AfterEach
    fun close() = observability.close()

    /**
     * @spec SPEC-492 Nr. 2
     * @spec SPEC-492 Nr. 8 c)
     * @spec SPEC-492 Nr. 8 g)
     */
    @Test
    fun `passende Verbraucher erhalten die Hülle auch nach Mandantensperre`() {
        val first = ConsumerProbe("first", RELATION)
        val foreign = ConsumerProbe("foreign", OBJECT)
        val second = ConsumerProbe("second", RELATION)
        val port = intake(first, foreign, second)
        val message = sentMessage()
        world.memoryUnitOfWork.execute(TransactionScope.Installation) { tx ->
            val current = checkNotNull(world.tenants.find(tx, TENANT, LockMode.EXCLUSIVE))
            world.tenants.update(tx, current.copy(state = TenantState.SUSPENDED, version = current.version + 1),
                current.version)
        }
        val trace = mapOf("traceparent" to "00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01",
            "tracestate" to "probe=synthetisch")
        val received = InboundMessage(message.type, message.headers + trace + ("transport" to "fixture"), message.body)
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(SUBSCRIPTION, received))
        for (consumer in listOf(first, second)) {
            val hull = consumer.received.single()
            assertEquals(RELATION, hull.type)
            assertEquals(message.headers + trace, hull.headers)
            assertArrayEquals(message.body, hull.body)
        }
        assertTrue(foreign.received.isEmpty())
        assertTrue(signals().isEmpty())
    }

    /**
     * @spec SPEC-402 Nr. 3 h)
     * @spec SPEC-492 Nr. 8 c)
     */
    @Test
    fun `abgewiesene Hülle erreicht keinen erklärten Verbraucher`() {
        val consumer = ConsumerProbe("matching", RELATION)
        val port = intake(consumer)
        val message = sentMessage()
        val changed = InboundMessage(RELATION, message.headers, message.body + 0.toByte())
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(SUBSCRIPTION, changed))
        assertTrue(consumer.received.isEmpty())
        assertEquals(listOf(ReceivedSignal.Counter("blf.events.rejected", 1,
            mapOf("event_type" to RELATION, "code" to "EVENT_MESSAGE_MISMATCH"))),
            signals().filterIsInstance<ReceivedSignal.Counter>())
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(SUBSCRIPTION, message))
        assertArrayEquals(message.body, consumer.received.single().body)
    }

    /**
     * @spec SPEC-492 Nr. 8 c)
     * @spec SPEC-492 Nr. 8 e)
     * @spec SPEC-493
     */
    @Test
    fun `RETRY und Ausnahme signalisieren je einen Fehlschlag bis alle Verbraucher bestätigen`() {
        val retry = ConsumerProbe("retry", RELATION) { attempt ->
            if (attempt == 1) IntakeResult.RETRY else IntakeResult.ACKNOWLEDGE
        }
        val failing = ConsumerProbe("failing", RELATION) { attempt ->
            if (attempt == 1) error(EXCEPTION_DETAIL)
            IntakeResult.ACKNOWLEDGE
        }
        val acknowledged = ConsumerProbe("ack", RELATION)
        val port = intake(retry, failing, acknowledged)
        val payloadTarget = UUID.fromString("0995d18c-4c69-4bb2-a7de-5068b5aade20")
        val message = sentMessage(target = payloadTarget)
        val body = message.body.decodeToString()
        val payload = (JsonReader.read(body) as Map<*, *>)["payload"] as Map<*, *>
        assertEquals(payloadTarget.toString(), payload["targetId"])
        assertEquals(IntakeResult.RETRY, port.receive(SUBSCRIPTION, message))
        assertEquals(listOf(1, 1, 1), listOf(retry, failing, acknowledged).map { it.received.size })
        val signal = signals()
        val expected = listOf(retry, failing).map { mapOf("consumer" to it.consumerId, "event_type" to RELATION) }
        val counters = expected.map { ReceivedSignal.Counter("blf.events.delivery.failed", 1, it) }
        assertEquals(counters.groupingBy { it }.eachCount(),
            signal.filterIsInstance<ReceivedSignal.Counter>().groupingBy { it }.eachCount())
        val warnings = signal.filterIsInstance<ReceivedSignal.Log>()
        val warningFields = expected.map { it + mapOf("event_id" to message.headers.getValue("messageId"),
            "tenant_id" to TENANT.value, "correlation_id" to CORRELATION) }
        assertEquals(warningFields.groupingBy { it }.eachCount(), warnings.groupingBy { it.fields }.eachCount())
        for (warning in warnings) {
            assertEquals(LogLevel.WARN, warning.level)
            assertFalse(warning.message.contains(EXCEPTION_DETAIL))
            assertFalse(warning.message.contains(body))
            assertFalse(warning.message.contains(payloadTarget.toString()), "targetId im WARN-Freitext")
        }
        assertEquals(IntakeResult.ACKNOWLEDGE, port.receive(SUBSCRIPTION, message))
        assertEquals(listOf(2, 2, 2), listOf(retry, failing, acknowledged).map { it.received.size })
        assertEquals(signal, signals())
    }

    private fun intake(vararg consumers: ConsumerProbe): BrokerMessageIntake {
        val binding = BrokerIntakeBinding(
            "Consumer_Probe", ProcessDeclarations(emptyList()),
            InitializationRequest(brokerConsumers = BrokerConsumers(consumers.map { it.consumerId })),
            localConsumers = consumers.toList(),
        )
        val lifecycle = LifecycleWorkAdmission().apply { transitionTo(LifecycleState.INITIALIZING) }
        val port = BrokerMessageIntake(binding, world.memoryUnitOfWork, world.outbox, { NOW }, observability, lifecycle)
        MemoryBroker(port, null).use { broker ->
            assertEquals(BrokerVerdict.VERIFIED, port.verifyBroker(broker, Durability.REQUIRED))
        }
        lifecycle.transitionTo(LifecycleState.READY)
        port.startWorkers()
        return port
    }

    private fun sentMessage(target: UUID = UUID.randomUUID()): InboundMessage =
        world.memoryUnitOfWork.execute(TransactionScope.Tenant(TENANT)) { tx ->
            val event = UUID.randomUUID()
            val relation = UUID.randomUUID()
            val source = UUID.randomUUID()
            val draft = EventDraft(event, RELATION, relation, 1, NOW, CORRELATION, source.toString(),
                mapOf("relationId" to relation.toString(), "relationTypeId" to ModellWelt.DOCUMENT_LINK, "sourceId" to source.toString(),
                    "targetId" to target.toString(), "version" to 1L, "change" to "CREATED"),
                CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("https://idp.example", "fixture"))))
            OutboxEventWriter(world.outbox).append(tx, TENANT, draft)
            val row = world.outbox.unsent(tx, TENANT, null, 2).single()
            assertTrue(world.outbox.markSent(tx, TENANT, event, NOW))
            InboundMessage(row.type, row.headers, row.body)
        }

    private fun signals(): List<ReceivedSignal> {
        observability.export()
        return observability.received()
    }

    private class ConsumerProbe(
        override val consumerId: String,
        type: String,
        private val response: (Int) -> IntakeResult = { IntakeResult.ACKNOWLEDGE },
    ) : LocalEventConsumer {
        override val types = setOf(type)
        val received = mutableListOf<InboundMessage>()

        override fun receive(message: InboundMessage): IntakeResult {
            received += message
            return response(received.size)
        }
    }

    private companion object {
        const val OBJECT = "ObjectChanged.v2"
        const val RELATION = "RelationChanged.v2"
        const val SUBSCRIPTION = "blf_Consumer_Probe_consumer"
        const val CORRELATION = "42dfccb4-1283-4ee2-8fc7-cbedcf944fde"
        const val EXCEPTION_DETAIL = "fixture-exception-message"
        val TENANT = TenantId("consumer-probe")
        val NOW: Instant = Instant.parse("2030-01-02T03:04:05Z")
    }
}
