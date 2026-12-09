package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.ProcessStatus
import io.github.pt9912.openiam.blf.api.SubscriptionRequest
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.PROCESS_SUBSCRIPTION
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.SUBSCRIPTION
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.id
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Der Referenz-Brokereingang routet dieselbe verifizierte Nachricht getrennt an Prozess und Neuberechnung. */
class ProzessBrokerDurchstichTest {
    @Test
    fun `derselbe Brokereingang bindet Prozess und Calculation je Rolle`(@TempDir work: Path) {
        CalculationGraphFixture("prozess_broker_rollen", work, broker = true, processEventsFromBroker = true).use { graph ->
            val coreTypes = listOf("ObjectChanged.v2", "RelationChanged.v2")
            assertEquals(
                setOf(SubscriptionRequest(SUBSCRIPTION, coreTypes),
                    SubscriptionRequest(PROCESS_SUBSCRIPTION, coreTypes + "RoleAssignmentChanged.v1")),
                graph.publisher.requests.single().subscriptions.toSet(),
            )
            graph.change(3, "durch Broker", "prozess")
            val row = graph.deliveries(id(3)).single()
            assertTrue(graph.processes().isEmpty())
            assertTrue(graph.list().isEmpty())

            assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(row, subscription = PROCESS_SUBSCRIPTION))
            val instance = graph.processes().single()
            assertEquals(id(3), instance.subjectId)
            assertEquals(ProcessStatus.RUNNING, instance.status)
            assertTrue(graph.list().isEmpty())

            assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(row, sent = false))
            assertEquals(row.aggregateId, graph.list().single().causeId)
            assertEquals(instance.instanceId, graph.processes().single().instanceId)
            assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(row, sent = false, subscription = PROCESS_SUBSCRIPTION))
            assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(row, sent = false))
            assertEquals(instance.instanceId, graph.processes().single().instanceId)
            assertEquals(1, graph.list().size)
        }
    }

    @Test
    fun `Broker-Prozessbetrieb verlangt einen Intake vor dem Start`() {
        val missing = assertThrows<InitializationFailed> {
            Basiskomposition(connections = { error("Verbindungen erst nach der Bindungsprüfung") }, processEventsFromBroker = true)
        }
        assertEquals(ErrorCode.PORT_NOT_CONFIGURED, missing.code)
        assertEquals("MessageIntakePort", missing.port)
    }
}
