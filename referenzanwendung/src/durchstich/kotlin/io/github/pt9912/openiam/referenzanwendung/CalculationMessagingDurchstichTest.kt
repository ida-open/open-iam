package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.api.ObjectUpdate
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RelationCreation
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.RelationToRemove
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SubscriptionRequest
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.DUPLICATE
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.FOREIGN
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.PREFIX
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.SUBSCRIPTION
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.TAIL
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.TYPE
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.caller
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.causes
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.id
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.text
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** E2E-002 für Aufträge und Rückschreiben in beiden Calculation-Kompositionen. */
class CalculationMessagingDurchstichTest {
    @Test
    fun `lokaler Commit und Calculation-Eingang ergeben dieselben Aufträge und Werte`(@TempDir work: Path) {
        val local = CalculationGraphFixture("calculation_e2e_local", Files.createDirectory(work.resolve("local")), false)
            .use(::stablePaths)
        val remote = CalculationGraphFixture("calculation_e2e_broker", Files.createDirectory(work.resolve("broker")), true)
            .use(::stablePaths)
        assertEquals(local, remote)
    }

    private fun stablePaths(graph: CalculationGraphFixture): List<List<TypedValue.Text?>> = with(graph) {
        if (broker) assertEquals(
            listOf(SubscriptionRequest(SUBSCRIPTION, listOf("ObjectChanged.v2", "RelationChanged.v2"))),
            publisher.requests.single().subscriptions,
        )
        assertEquals(2L, change(3, "erstes", "anna").version)
        assertEquals(2L, change(5, "zweites", "bert").version)
        val rolledUp = deliveries(id(3)).single()
        val second = deliveries(id(5)).single()
        if (broker) {
            assertTrue(list().isEmpty())
            assertEquals(listOf(null, null), inputs(3, 5).map { it.jobs })
            concurrentlyDeliver(graph, rolledUp)
            assertEquals(IntakeResult.ACKNOWLEDGE, deliver(second))
        }
        checkJob(graph, rolledUp, id(3), 2, "anna", 3)
        checkJob(graph, second, id(5), 2, "bert", 5)
        assertEquals(2, list().size)
        drain()
        val changed = values(graph)
        assertEquals(listOf(text("erstes"), text("erstes"), text("zweites")), changed)
        if (broker) assertEquals(IntakeResult.ACKNOWLEDGE, deliver(rolledUp, sent = false))
        assertEquals(2, list().size)
        assertTrue(inputs(3, 5).isEmpty())

        val (missing, restored) = relationRoundtrip(graph)
        assertEquals(changed, restored)
        val completed = list().filter { it.status == RecalculationStatus.COMPLETED }
        assertEquals(4, completed.size)
        val audit = writeBackAudit()
        val trace = AuditEvaluation("route", "1", matchedRuleIds = listOf("summary", "copy", "alternate"))
        assertEquals(List(3) { listOf(trace) }, audit.map { it.evaluations })
        assertTrue(audit.all { event -> completed.any { it.jobId.toString() == event.correlationId } })
        assertTrue(list(FOREIGN).isEmpty())
        assertNull(value(6, "summary"))
        assertEquals(text("alt"), value(1, "summary", FOREIGN))

        replayWithNewRoute(graph, rolledUp)
        listOf(changed, missing, restored)
    }

    private fun relationRoundtrip(graph: CalculationGraphFixture) = with(graph) {
        val deletion = commands.deleteRelation(caller("clara"), RelationDeletion("remove", TAIL, id(13), 1))
        assertEquals(2L, deletion.version)
        val removed = deliveries(id(13)).single()
        if (broker) {
            assertEquals(2, list().size)
            val pending = inputs(2).single()
            assertEquals(id(3), pending.targetId)
            assertEquals(TAIL, pending.relationTypeId)
            assertNull(pending.jobs)
            assertEquals(IntakeResult.ACKNOWLEDGE, deliver(removed))
        }
        checkJob(graph, removed, id(13), 2, "clara", 2)
        drain()
        val missing = values(graph)
        assertEquals(listOf(null, null, text("zweites")), missing)

        val addition = commands.createRelation(caller("dora"), RelationCreation("restore", TAIL, id(2), id(3)))
        val added = deliveries(addition.relationId).single()
        if (broker) assertEquals(IntakeResult.ACKNOWLEDGE, deliver(added))
        checkJob(graph, added, addition.relationId, 1, "dora", 2)
        drain()
        val restored = values(graph)
        missing to restored
    }

    private fun replayWithNewRoute(graph: CalculationGraphFixture, rolledUp: OutboxEntry) = with(graph) {
        val later = commands.createRelation(caller("emil"), RelationCreation("new-root", PREFIX, id(6), id(2)))
        if (broker) assertEquals(IntakeResult.ACKNOWLEDGE, deliver(deliveries(later.relationId).single()))
        val withNewRoot = list()
        assertTrue(withNewRoot.any { it.causeId == later.relationId && it.objectId == id(6) })
        if (broker) assertEquals(IntakeResult.ACKNOWLEDGE, deliver(rolledUp, sent = false))
        assertEquals(withNewRoot, list())
        drain()
        assertEquals(text("erstes"), value(6, "summary"))
    }

    @Test
    fun `gemeinsame Pfadlöschung konvergiert bei unterschiedlichen Aufgabenmengen`(@TempDir work: Path) {
        val local = CalculationGraphFixture(
            "calculation_batch_local", Files.createDirectory(work.resolve("local")), false, repeatedPrefix = true,
        ).use(::deleteTwoSteps)
        val remote = CalculationGraphFixture(
            "calculation_batch_broker", Files.createDirectory(work.resolve("broker")), true, repeatedPrefix = true,
        ).use(::deleteTwoSteps)
        assertEquals(local, remote)
    }

    private fun deleteTwoSteps(graph: CalculationGraphFixture) = with(graph) {
        val prefix = id(17)
        val tail = id(13)
        // Vor dem Entfernen von 2 → 2 erreichen 1 und 2 den letzten Schritt auch über zwei Präfixe.
        commands.update(caller("batch"), ObjectUpdate(
            "cut-edges", TYPE, id(2), 1, emptyMap(),
            removeRelations = listOf(RelationToRemove(PREFIX, prefix, 1), RelationToRemove(TAIL, tail, 1)),
        ))
        val prefixEvent = deliveries(prefix).single()
        val tailEvent = deliveries(tail).single()
        if (broker) {
            assertTrue(list().isEmpty())
            assertEquals(setOf(prefixEvent.eventId, tailEvent.eventId), inputs(2).map { it.eventId }.toSet())
            assertTrue(inputs(2).none { it.jobs != null })
            assertEquals(IntakeResult.ACKNOWLEDGE, deliver(tailEvent))
            assertTrue(list().isEmpty())
            assertEquals(IntakeResult.ACKNOWLEDGE, deliver(prefixEvent))
        }

        val plannedCauses = if (broker) listOf(prefix) else listOf(prefix, tail)
        val expected = plannedCauses.flatMap { cause -> listOf(1, 2).map { JobKey(id(it), RuleVersion("route", "1"), cause, 2) } }
        val scheduled = list()
        val scheduledKeys = scheduled.map { JobKey(it.objectId, it.ruleVersion, it.causeId, it.causeVersion) }
        assertEquals(expected.toSet(), scheduledKeys.toSet())
        assertEquals(expected.size, scheduled.size)
        assertTrue(scheduled.all { it.causes == causes("batch") })
        val open = inputs(2)
        assertEquals(plannedCauses.toSet(), open.map { it.causeId }.toSet())
        for (input in open) {
            assertEquals(causes("batch"), input.causes)
            assertEquals(scheduled.filter { it.causeId == input.causeId }.map { it.jobId }.toSet(), input.jobs?.toSet())
        }
        drain()
        if (broker) {
            for (event in listOf(prefixEvent, tailEvent)) {
                assertEquals(IntakeResult.ACKNOWLEDGE, deliver(event, sent = false))
            }
        }
        assertEquals(scheduled.map { it.jobId }.toSet(), list().map { it.jobId }.toSet())
        assertTrue(inputs(2).isEmpty())
        listOf(value(1, "summary"), value(2, "summary")).also { assertEquals(listOf(null, null), it) }
    }

    private data class JobKey(val root: UUID, val stand: RuleVersion, val cause: UUID, val version: Long)

    @Test
    fun `verspätete Zustellung nach Quellenlöschung überlässt die Wirkung ihren Pfadlöschungen`(@TempDir work: Path) {
        CalculationGraphFixture("calculation_late_source", work, true).use { graph ->
            graph.change(2, "vor der Löschung", "anna")
            val earlier = graph.deliveries(id(2)).single()
            assertEquals(earlier.eventId, graph.inputs(2).single().eventId)

            graph.commands.update(caller("bert"), ObjectUpdate(
                "clear-references", TYPE, id(1), 1, emptyMap(),
                removeRelations = listOf(RelationToRemove(PREFIX, id(11), 1), RelationToRemove(DUPLICATE, id(12), 1)),
            ))
            graph.commands.delete(caller("clara"), ObjectDeletion("delete-source", TYPE, id(2), 2))
            val objectDeleted = graph.deliveries(id(2)).single { it.eventId != earlier.eventId }
            val outgoingDeleted = graph.deliveries(id(13)).single()
            assertEquals(outgoingDeleted.eventId, graph.inputs(2).single().eventId)
            assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(objectDeleted))
            assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(earlier))
            assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(outgoingDeleted))
            assertTrue(graph.list().isEmpty())
            assertTrue(graph.inputs(2).isEmpty())

            for (cause in listOf(id(12), id(11))) {
                val removal = graph.deliveries(cause).single()
                assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(removal))
                checkJob(graph, removal, cause, 2, "bert", 1)
            }
            graph.drain()
            assertNull(graph.value(1, "summary"))
            assertNull(graph.value(1, "copy"))
            assertTrue(graph.inputs(1, 2).isEmpty())
            assertTrue(graph.list().all { it.status == RecalculationStatus.COMPLETED })
        }
    }

    private fun checkJob(
        graph: CalculationGraphFixture, row: OutboxEntry, cause: UUID, version: Long, actor: String, source: Int,
    ) {
        val job = graph.list().single { it.causeId == cause && it.causeVersion == version }
        assertEquals(id(1), job.objectId)
        assertEquals(RuleVersion("route", "1"), job.ruleVersion)
        assertEquals(causes(actor), job.causes)
        val input = graph.inputs(source).single { it.eventId == row.eventId }
        assertEquals(causes(actor), input.causes)
        assertEquals(listOf(job.jobId), input.jobs)
    }

    private fun concurrentlyDeliver(graph: CalculationGraphFixture, row: OutboxEntry) {
        Executors.newFixedThreadPool(2).use { workers ->
            val start = CountDownLatch(1)
            val receipts = List(2) {
                workers.submit<IntakeResult> {
                    assertTrue(start.await(5, TimeUnit.SECONDS))
                    graph.deliver(row)
                }
            }
            start.countDown()
            assertEquals(List(2) { IntakeResult.ACKNOWLEDGE }, receipts.map { it.get(10, TimeUnit.SECONDS) })
        }
    }

    private fun values(graph: CalculationGraphFixture) =
        listOf("summary", "copy", "alternate").map { graph.value(1, it) as TypedValue.Text? }
}
