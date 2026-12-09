package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.RelationDeletion
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.engine.BrokerIntakeBinding
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.FOREIGN
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.TAIL
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.TENANT
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.caller
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.id
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.text
import java.nio.file.Path
import java.time.Duration
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** PostgreSQL belegt Aufträge aus abgelaufenen oder entfernten Outbox-Zeilen. */
class RecalculationCatchupDurchstichTest {
    @Test
    fun `Nachholen bindet abgelaufene und entfernte Änderungen in begrenzten Gruppen`(@TempDir work: Path) {
        var now = Instant.parse("2026-01-10T12:00:00Z")
        CalculationGraphFixture(
            "recalculation_catchup", work, broker = true, clock = Clock { now }, cleanupBatchSize = 1,
        ).use { graph ->
            graph.change(3, "neuer Wert", "anna")
            val outdated = graph.deliveries(id(3)).single()
            graph.commands.deleteRelation(caller("clara"), RelationDeletion("remove", TAIL, id(15), 1))
            val removed = graph.deliveries(id(15)).single()
            graph.change(5, "ungesendet", "bert")
            val unsent = graph.deliveries(id(5)).single()
            graph.markSent(removed, now.minusSeconds(1))
            graph.markSent(outdated, now)

            val retention = Duration.ofDays(BrokerIntakeBinding.DEFAULT_RETENTION_DAYS.toLong())
            now = now.plus(retention).minusSeconds(1)
            assertEquals(1, graph.purgeSent(now.minus(retention)))
            assertEquals(WorkResult(1, false), graph.catchup())
            assertEquals(id(15), graph.list().single().causeId)
            now = now.plusSeconds(1)
            assertEquals(WorkResult(1, false), graph.catchup())
            val jobs = graph.list().associateBy { it.causeId }
            assertEquals(setOf(id(3), id(15)), jobs.keys)
            assertEquals(setOf("anna"), jobs.getValue(id(3)).causes.actors.map { it.principalId }.toSet())
            assertEquals(setOf("clara"), jobs.getValue(id(15)).causes.actors.map { it.principalId }.toSet())
            assertTrue(graph.inputs(2, 3, 4).filter { it.changeId in setOf(outdated.eventId, removed.eventId) }
                .all { it.jobs?.size == 1 })
            assertNull(graph.inputs(5).single { it.changeId == unsent.eventId }.jobs)
            assertEquals(WorkResult(0, false), graph.catchup())

            for (late in listOf(outdated, removed)) {
                assertEquals(IntakeResult.ACKNOWLEDGE, graph.deliver(late, sent = false))
            }
            assertEquals(2, graph.signals.counts.count { it.attributes.values.contains("CAUSES_MISSING") })
            assertEquals(jobs.keys, graph.list().map { it.causeId }.toSet())
            graph.drain()
            assertEquals(text("neuer Wert"), graph.value(1, "summary"))
            assertNull(graph.value(1, "alternate"))
            assertTrue(graph.list(FOREIGN).isEmpty())
        }
    }

    @Test
    fun `gesperrter Mandant ruht und ein fälliger Rest wird angezeigt`(@TempDir work: Path) {
        var now = Instant.parse("2026-01-10T12:00:00Z")
        CalculationGraphFixture(
            "recalculation_catchup_groups", work, broker = true, clock = Clock { now }, cleanupBatchSize = 1,
        ).use { graph ->
            graph.change(3, "links", "anna")
            graph.change(5, "rechts", "bert")
            for (number in listOf(3, 5)) graph.markSent(graph.deliveries(id(number)).single(), now)
            now = now.plus(Duration.ofDays(BrokerIntakeBinding.DEFAULT_RETENTION_DAYS.toLong()))
            assertEquals(WorkResult(0, false), graph.catchup(WorkScope.Tenant(FOREIGN)))
            assertEquals(WorkResult(1, true), graph.catchup())
            graph.suspendTenant(TENANT)
            assertEquals(WorkResult(0, false), graph.catchup(WorkScope.Tenant(TENANT)))
            assertEquals(WorkResult(0, false), graph.catchup())
            assertEquals(1, graph.list().size)
        }
    }

    private fun CalculationGraphFixture.catchup(scope: WorkScope = WorkScope.AllTenants) =
        app.recalculationCatchup.runDue(BackgroundWork.RECALCULATION_CATCHUP, scope)
}
