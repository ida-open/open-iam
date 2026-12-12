package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BackgroundWork
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.TAIL
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.TENANT
import io.github.pt9912.openiam.referenzanwendung.CalculationGraphFixture.Companion.id
import java.nio.file.Path
import java.sql.Connection
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** PostgreSQL sperrt im Nachholen offener Neuberechnungen Quellen nach Typ und zählt eine Änderung einmal. */
class RecalculationCatchupDurchstichTest {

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
