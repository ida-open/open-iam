package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.referenzanwendung.RecalculationPriorityFixture.Companion.FIRST
import io.github.pt9912.openiam.referenzanwendung.RecalculationPriorityFixture.Companion.SECOND
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/** E2E-053: konkurrierende Rückschreibvorgänge am PostgreSQL-Auftragsspeicher der Basiskomposition. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RecalculationPriorityPostgresTest {
    private lateinit var url: String

    @BeforeAll
    fun schema(@TempDir work: Path) {
        val schema = Referenzschema.registry(RecalculationPriorityFixture.registry)
        url = installDerivedSchema("priority_probe", schema, work)
    }

    @Test
    fun `neuer Gleichwert sperrt nur den betroffenen alten Schreibvorgang nach pausierter Vorbereitung`() =
        RecalculationPriorityFixture(url, "priority-race").use { fixture ->
            val id = fixture.seedObject()
            val old = fixture.activate("1", mapOf(FIRST to "old", SECOND to "removed"))
            val new = fixture.activate("2", mapOf(FIRST to "stored"))
            assertTrue(old.sequence < new.sequence)
            val older = fixture.enqueue(id, old.version)
            val newer = fixture.enqueue(id, new.version)
            val taken = fixture.claim()
            val objectBefore = fixture.values(id)
            val eventsBefore = fixture.events()
            assertTrue(fixture.markers(id).isEmpty())
            val pause = PauseBeforePriorityCompletion()
            fixture.replica(pause::observe).use { replica ->
                Executors.newSingleThreadExecutor().use { threads ->
                    val oldResult = threads.submit<JobOutcome> {
                        replica.recalculation.process(taken.getValue(older.jobId))
                    }
                    try {
                        pause.awaitPreparation()
                        assertEquals(JobOutcome.COMPLETED, fixture.run(taken.getValue(newer.jobId)))
                        assertEquals(mapOf(FIRST to new.sequence), fixture.markers(id))
                        assertEquals(objectBefore, fixture.values(id))
                        assertEquals(eventsBefore, fixture.events())
                        assertEquals(setOf(older.jobId), fixture.open(id))
                    } finally {
                        pause.release()
                    }
                    assertEquals(JobOutcome.COMPLETED, oldResult.get(PauseBeforePriorityCompletion.WAIT_SECONDS,
                        TimeUnit.SECONDS))
                }
            }
            assertEquals(mapOf(FIRST to new.sequence), fixture.markers(id))
            assertEquals(objectBefore, fixture.values(id))
            assertEquals(eventsBefore, fixture.events())
            assertEquals(RecalculationStatus.COMPLETED, fixture.row(older)?.status)
            assertEquals(RecalculationStatus.COMPLETED, fixture.row(newer)?.status)
            assertTrue(fixture.open(id).isEmpty())
        }

    @Test
    fun `alter Auftrag schreibt weitergefuehrtes Attribut solange der Nachfolger aussteht`() =
        RecalculationPriorityFixture(url, "priority-pending").use { fixture ->
            val id = fixture.seedObject()
            val old = fixture.activate("1", mapOf(FIRST to "old", SECOND to "removed"))
            val new = fixture.activate("2", mapOf(FIRST to "new"))
            val older = fixture.enqueue(id, old.version)
            val newer = fixture.enqueue(id, new.version)
            val before = fixture.events()
            val taken = fixture.claim()
            assertEquals(JobOutcome.COMPLETED, fixture.run(taken.getValue(older.jobId)))
            val saved = fixture.values(id)
            assertEquals(mapOf(FIRST to TypedValue.Text("old"), SECOND to TypedValue.Text("keep")), saved.properties)
            assertEquals(2L, saved.version)
            assertEquals(mapOf(FIRST to old.sequence), fixture.markers(id))
            assertEquals(before.size + 1, fixture.events().size)
            assertEquals(RecalculationStatus.IN_PROGRESS, fixture.row(newer)?.status)
            assertEquals(setOf(newer.jobId), fixture.open(id))

            assertEquals(JobOutcome.COMPLETED, fixture.run(taken.getValue(newer.jobId)))
            assertEquals(TypedValue.Text("new"), fixture.values(id).properties[FIRST])
            assertEquals(mapOf(FIRST to new.sequence), fixture.markers(id))
            assertFalse(fixture.erase(id, saved.version))
            assertEquals(mapOf(FIRST to new.sequence), fixture.markers(id))
            assertTrue(fixture.erase(id, fixture.values(id).version))
            assertTrue(fixture.markers(id).isEmpty())
        }

    @Test
    fun `d migrate fuegt leere Marker hinzu und erhaelt alte Auftraege mit und ohne Paketquittung`(@TempDir work: Path) {
        val current = Referenzschema.registry(RecalculationPriorityFixture.registry).toByteArray()
        val before = current.decodeToString().replace(
            Regex("(?m)^  blf_recalculation_stand:\\n(?:    [^\\n]*\\n)+"),
            "",
        ).encodeToByteArray()
        check(!before.contentEquals(current))
        val ddl = generatePostgresDdl(Files.createDirectory(work.resolve("before")), before)
        val oldUrl = installProbeDdl("priority_upgrade_probe", ddl)
        RecalculationPriorityFixture(oldUrl, "priority-upgrade").use { fixture ->
            val id = fixture.seedObject()
            val first = fixture.activate("1", mapOf(FIRST to "first"))
            fixture.activate("2", mapOf(FIRST to "future"))
            val available = fixture.enqueue(id, first.version)
            val missing = fixture.enqueue(id, "9")
            val jobsBefore = listOf(fixture.row(available), fixture.row(missing))
            val eventsBefore = fixture.events()
            val valueBefore = fixture.values(id)
            val (up, _) = generatePostgresMigration(Files.createDirectory(work.resolve("migration")), before, current)
            DriverManager.getConnection(oldUrl).use { connection -> connection.createStatement().use { it.execute(up) } }
            assertEquals(jobsBefore, listOf(fixture.row(available), fixture.row(missing)))
            assertTrue(fixture.markers(id).isEmpty())
            val taken = fixture.claim()

            assertEquals(JobOutcome.RETRY, fixture.run(taken.getValue(missing.jobId)))
            assertEquals(RecalculationStatus.PENDING, fixture.row(missing)?.status)
            assertEquals(1, fixture.row(missing)?.attempts)
            assertEquals(valueBefore, fixture.values(id))
            assertEquals(eventsBefore, fixture.events())
            assertTrue(fixture.markers(id).isEmpty())
            assertEquals(setOf(missing.jobId, available.jobId), fixture.open(id))
            assertEquals(JobOutcome.COMPLETED, fixture.run(taken.getValue(available.jobId)))
            assertEquals(mapOf(FIRST to first.sequence), fixture.markers(id))
            assertEquals(setOf(missing.jobId), fixture.open(id))
        }
    }
}
