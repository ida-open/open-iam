package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.ProcessStatus
import io.github.pt9912.openiam.blf.api.SubscriptionRequest
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.PROCESS_SUBSCRIPTION
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.SUBSCRIPTION
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.TENANT
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.id
import java.nio.file.Path
import java.time.Duration
import java.time.Instant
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
    fun `Eingang und Prozessbereinigung halten dieselbe Aufbewahrungsfrist`(@TempDir work: Path) {
        var now: Instant? = null
        CalculationGraphFixture(
            "prozess_broker_frist", work, broker = true, processEventsFromBroker = true,
            clock = Clock { now ?: Instant.now() }, retentionDays = 1,
        ).use { graph ->
            val receivedAt = Instant.ofEpochSecond(Instant.now().epochSecond)
            now = receivedAt
            graph.change(3, "durch Broker", "frist")
            val row = graph.deliveries(id(3)).single()
            assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(row, subscription = PROCESS_SUBSCRIPTION))
            assertTrue(graph.signals.counts.isEmpty())
            val expiresAt = receivedAt.plus(Duration.ofDays(1))
            now = expiresAt.minusSeconds(1)
            assertEquals(0, graph.app.processes.runDue(BackgroundWork.PROCESS_CLEANUP, WorkScope.Tenant(TENANT)).processed)

            now = expiresAt
            assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(row, sent = false, subscription = PROCESS_SUBSCRIPTION))
            assertEquals("CAUSES_MISSING", graph.signals.counts.single().attributes["code"])
            assertEquals(1, graph.app.processes.runDue(BackgroundWork.PROCESS_CLEANUP, WorkScope.Tenant(TENANT)).processed)
            assertEquals(1, graph.processes().size)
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
