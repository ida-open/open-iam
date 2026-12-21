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
import java.sql.Connection
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** PostgreSQL belegt Aufträge aus abgelaufenen oder entfernten Outbox-Zeilen. */
@ExtendWith(ReferenzStartarchiv::class)
class RecalculationCatchupDurchstichTest {
    /** @spec LH-FA-03.a Nr. 5 Nachholen abgelaufener und entfernter Ereignisse */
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

    /** @spec SPEC-486 Nr. 1 Ruhender Mandant und bearbeitbarer Rest */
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

    /** @spec SPEC-441 Nr. 4 b) Ordnung der gesperrten Objektzeilen */
    @Test
    fun `PostgreSQL sperrt Quellen nach Typ auch bei umgekehrter Kennungsreihenfolge`(@TempDir work: Path) {
        CalculationGraphFixture("catchup_lock_order", work, broker = true, leafRule = true).use { graph ->
            // calculationleaf sortiert vor calculationnode, seine Kennung dagegen nach der der Node.
            graph.seedLeaf(20)
            graph.seedDetachedInput(source = 3, change = 90)
            graph.seedDetachedInput(source = 20, change = 91)
            val pool = Executors.newSingleThreadExecutor()
            try {
                graph.connection().use { blocker ->
                    blocker.autoCommit = false
                    blocker.lockRow("obj_calculationleaf", "id", 20)
                    val worker = pool.submit<WorkResult> { graph.catchup() }
                    graph.awaitWaiters("SELECT * FROM obj_calculationleaf%FOR UPDATE", 1)
                    // NOWAIT erlaubt eine sichere Aussage auch beim Bruch der Sperrreihenfolge.
                    graph.connection().use { probe ->
                        probe.lockRow("obj_calculationnode", "id", 3, nowait = true)
                    }
                    blocker.rollback()
                    assertEquals(WorkResult(2, false), worker.get(5, TimeUnit.SECONDS))
                }
            } finally {
                pool.shutdownNow()
            }
        }
    }

    /** @spec LH-FA-03.a Nr. 5 Entfernen offener Ursachen ohne verbleibende Quelle */
    @Test
    fun `zwei Nachholläufe zählen einen offenen Anlass ohne Quellenzeile einmal`(@TempDir work: Path) {
        CalculationGraphFixture("catchup_missing_source", work, broker = true).use { graph ->
            graph.seedDetachedInput(source = 99, change = 90, relationType = TAIL, target = 3)
            val pool = Executors.newFixedThreadPool(2)
            try {
                graph.connection().use { blocker ->
                    blocker.autoCommit = false
                    blocker.lockRow("blf_open_input_cause", "change_id", 90)
                    val first = pool.submit<WorkResult> { graph.catchup() }
                    graph.awaitWaiters("DELETE FROM blf_open_input_cause%", 1)
                    val second = pool.submit<WorkResult> { graph.catchup() }
                    graph.awaitWaiters("%", 2)
                    blocker.rollback()
                    assertEquals(WorkResult(1, false), first.get(5, TimeUnit.SECONDS))
                    assertEquals(WorkResult(0, false), second.get(5, TimeUnit.SECONDS))
                }
            } finally {
                pool.shutdownNow()
            }
            assertTrue(graph.inputs(99).isEmpty())
            assertTrue(graph.list().isEmpty())
        }
    }

    private fun Connection.lockRow(table: String, key: String, identifier: Int, nowait: Boolean = false) {
        val suffix = if (nowait) " NOWAIT" else ""
        prepareStatement("SELECT 1 FROM $table WHERE tenant_id = ? AND $key = ? FOR UPDATE$suffix").use { query ->
            query.setString(1, TENANT.value)
            query.setObject(2, id(identifier))
            query.executeQuery().use { assertTrue(it.next()) }
        }
    }

    private fun CalculationGraphFixture.awaitWaiters(query: String, count: Int) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        connection().use { observer ->
            observer.prepareStatement(
                "SELECT count(*) FROM pg_stat_activity " +
                    "WHERE datname = current_database() AND wait_event_type = 'Lock' AND query LIKE ?",
            ).use { statement ->
                statement.setString(1, query)
                while (System.nanoTime() < deadline) {
                    val waiting = statement.executeQuery().use { rows ->
                        check(rows.next())
                        rows.getInt(1)
                    }
                    if (waiting >= count) return
                    Thread.sleep(10)
                }
            }
        }
        error("PostgreSQL meldet weniger als $count wartende Zugriffe für $query")
    }

    private fun CalculationGraphFixture.catchup(scope: WorkScope = WorkScope.AllTenants) =
        app.recalculationCatchup.runDue(BackgroundWork.RECALCULATION_CATCHUP, scope)
}
