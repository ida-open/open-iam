package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ProcessStatus
import io.github.pt9912.openiam.blf.api.ProcessExecution
import io.github.pt9912.openiam.blf.api.ProcessExecutionRef
import io.github.pt9912.openiam.blf.api.SubscriptionRequest
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.model.JsonReader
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
        CalculationGraphFixture("prozess_broker_rollen", work, broker = true, withProcess = true).use { graph ->
            val coreTypes = listOf("ObjectChanged.v2", "RelationChanged.v2")
            assertEquals(
                setOf(SubscriptionRequest(SUBSCRIPTION, coreTypes),
                    SubscriptionRequest(PROCESS_SUBSCRIPTION, (coreTypes + IAM_PROCESS_EVENTS).sorted())),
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

    /**
     * Der Schritt hängt mit Broker allein an; erst die Zustellung weckt die wartende Instanz, und die zweite
     * Zustellung derselben Nachricht ändert sie nicht mehr.
     *
     * @spec SPEC-429 Nr. 5 d)
     * @spec SPEC-124 Doppelte Aufnahme
     */
    @Test
    fun `ein erzeugtes Ereignis weckt über den Broker einmal`(@TempDir work: Path) {
        val declared = "Gemeldet.v1"
        CalculationGraphFixture("prozess_broker_ereignis", work, broker = true, withProcess = true,
            declaredEventTypes = listOf(declared)).use { graph ->
            assertTrue(graph.publisher.requests.single().subscriptions.single { it.name == PROCESS_SUBSCRIPTION }
                .types.contains(declared))
            val trigger = """"trigger":{"eventType":"ObjectChanged.v2","typeId":"${CalculationGraphFixture.TYPE}",
                "change":"UPDATED"}"""
            graph.activateAdditional("""{"formatVersion":"1","packageId":"meldung","version":"1",
                "schemaRefs":["${CalculationGraphFixture.TYPE}"],"processes":[
                {"id":"sender",$trigger,"steps":[{"stepId":"melden","type":"EMIT_EVENT","eventType":"$declared"}]},
                {"id":"empfaenger",$trigger,"steps":[
                  {"stepId":"warten","type":"WAIT_FOR_EVENT","eventType":"$declared","timeoutSeconds":"3600"},
                  {"stepId":"danach","type":"WAIT_FOR_TIMER","durationSeconds":"3600"}]},
                {"id":"start","trigger":{"eventType":"$declared"},"steps":[
                  {"stepId":"ruhen","type":"WAIT_FOR_TIMER","durationSeconds":"3600"}]}]}""".toByteArray())
            graph.change(3, "Auslöser", "prozess")
            val change = graph.deliveries(id(3)).single()
            assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(change, subscription = PROCESS_SUBSCRIPTION))
            fun run() {
                repeat(20) {
                    val work = graph.app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(TENANT))
                    if (work.processed == 0) return
                }
                error("Schritte enden nicht")
            }
            fun receiver() = graph.processes(definitionId = "empfaenger").single()
            run()
            assertEquals(ProcessStatus.COMPLETED, graph.processes(definitionId = "sender").single().status)
            assertEquals("warten", receiver().currentStep)

            val event = graph.deliveries(id(3)).single { it.type == declared }
            assertTrue(graph.processes(definitionId = "start").isEmpty())
            assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(event, subscription = PROCESS_SUBSCRIPTION))
            run()
            val begun = graph.processes(definitionId = "start").single()
            assertEquals(id(3), begun.subjectId)
            val woken = receiver()
            assertEquals("danach", woken.currentStep)
            assertEquals(IntakeResult.ACKNOWLEDGE,
                graph.deliver(event, sent = false, subscription = PROCESS_SUBSCRIPTION))
            run()
            assertEquals(woken, receiver())
            assertEquals(begun, graph.processes(definitionId = "start").single())
        }
    }

    /**
     * Nach dem Löschen bleibt das Objekt der Instanz das des Ereignisses, mit Version 1 und dem Typ des Auslösers.
     *
     * @spec SPEC-465 Nr. 4
     */
    @Test
    fun `ein nach dem Auslöser gelöschtes Objekt bleibt im Ereignis`(@TempDir work: Path) {
        val declared = "Gemeldet.v1"
        CalculationGraphFixture("prozess_ereignis_geloescht", work, broker = false,
            declaredEventTypes = listOf(declared)).use { graph ->
            val type = CalculationGraphFixture.TYPE
            graph.activateAdditional("""{"formatVersion":"1","packageId":"meldung","version":"1","schemaRefs":["$type"],
                "processes":[{"id":"sender",
                "trigger":{"eventType":"ObjectChanged.v2","typeId":"$type","change":"UPDATED"},
                "steps":[{"stepId":"melden","type":"EMIT_EVENT","eventType":"$declared"}]}]}""".toByteArray())
            graph.change(7, "Auslöser", "prozess")
            graph.commands.delete(CalculationGraphFixture.caller(), ObjectDeletion("loeschen", type, id(7), 2))
            graph.app.processes.runDue(BackgroundWork.PROCESS_STEP, WorkScope.Tenant(TENANT))

            val event = graph.deliveries(id(7)).single { it.type == declared }
            val body = JsonReader.read(event.body.decodeToString()) as Map<*, *>
            assertEquals(id(7).toString() to 1L, body["aggregateId"] to body["aggregateVersion"])
            assertEquals(type, (body["payload"] as Map<*, *>)["typeId"])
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
                withProcess = true, clock = Clock { now }, processExecution = execution,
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
            "prozess_broker_frist", work, broker = true, withProcess = true,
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
