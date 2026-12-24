package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.ProcessStatus
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.SubscriptionRequest
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.PROCESS_SUBSCRIPTION
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.SUBSCRIPTION
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.TENANT
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.id
import java.nio.file.Path
import java.nio.file.Files
import java.time.Duration
import java.time.Instant
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Der Referenz-Brokereingang routet dieselbe verifizierte Nachricht getrennt an Prozess und Neuberechnung. */
@ExtendWith(ReferenzStartarchiv::class)
class ProzessBrokerDurchstichTest {
    /**
     * @spec SPEC-429 Nr. 5 d) Prozess und Calculation abonnieren die gebundenen Typen und nehmen dasselbe Ereignis rollenbezogen auf
     * @spec SPEC-124 Doppelte Aufnahme erzeugt keine zweite Prozessinstanz
     * @spec SPEC-492 Nr. 6 `EVENT_PROCESSING` ohne Wirkung bei gebundenem Messaging-Adapter
     */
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
            assertEquals(WorkResult(0, false),
                graph.app.eventProcessing.runDue(BackgroundWork.EVENT_PROCESSING, WorkScope.Tenant(TENANT)))
            assertNull(graph.deliveries(id(3)).single().handledAt)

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

    /** @spec SPEC-005 Nr. 6 a)–c) Verspätete Zustellung verwendet Outbox-Zeitpunkt bei beiden Prozessadapterbindungen. */
    @Test
    fun `verspaetete Nachricht startet die erst spaeter wirksame Definition nicht`(@TempDir work: Path) {
        val adapter = object : ProcessExecution {
            override fun wake(execution: ProcessExecutionRef) = Unit
            override fun cancel(execution: ProcessExecutionRef) = Unit
        }
        for ((name, execution) in listOf("lokal" to null, "adapter" to adapter)) {
            var now = Instant.now().plusSeconds(5)
            CalculationGraphFixture(
                "prozess_wirkbeginn_$name", Files.createDirectory(work.resolve(name)), broker = true,
                processEventsFromBroker = true, clock = Clock { now }, processExecution = execution,
            ).use { graph ->
                graph.change(3, "vor Wirkbeginn", "prozess")
                val before = graph.deliveries(id(3)).single()
                now = now.plusSeconds(2)
                val type = CalculationGraphFixture.TYPE
                val file = """{"formatVersion":"1","packageId":"future","version":"1","schemaRefs":["$type"],
                    "processes":[{"id":"future","trigger":{"eventType":"ObjectChanged.v2","typeId":"$type","change":"UPDATED"},
                    "steps":[{"stepId":"wait","type":"WAIT_FOR_TIMER","durationSeconds":"30"}]}]}""".toByteArray()
                graph.activateAdditional(file)
                assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(before, subscription = PROCESS_SUBSCRIPTION))
                assertTrue(graph.processes(definitionId = "future").isEmpty())
                graph.change(5, "am Wirkbeginn", "prozess")
                val at = graph.deliveries(id(5)).single()
                assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(at, subscription = PROCESS_SUBSCRIPTION))
                assertEquals(id(5), graph.processes(definitionId = "future").single().subjectId)
            }
        }
    }

    /**
     * @spec SPEC-402 Nr. 3 e) Empfang am Fristende wird ohne neue Instanz mit CAUSES_MISSING quittiert
     * @spec SPEC-462 Nr. 6 e) Bereinigung erst ab Ablauf der Vormerkung
     */
    @Test
    fun `Eingang und Prozessbereinigung halten dieselbe Aufbewahrungsfrist`(@TempDir work: Path) {
        val activatedAt = Instant.ofEpochSecond(Instant.now().epochSecond)
        var now = activatedAt
        CalculationGraphFixture(
            "prozess_broker_frist", work, broker = true, processEventsFromBroker = true,
            clock = Clock { now }, retentionDays = 1,
        ).use { graph ->
            val receivedAt = activatedAt.plusSeconds(1)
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

}
