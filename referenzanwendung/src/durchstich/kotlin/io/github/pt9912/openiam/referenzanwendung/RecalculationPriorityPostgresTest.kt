package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.referenzanwendung.RecalculationPriorityFixture.Companion.FIRST
import io.github.pt9912.openiam.referenzanwendung.RecalculationPriorityFixture.Companion.SECOND
import java.nio.file.Path
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

/** E2E-053: konkurrierende Rückschreibvorgänge am PostgreSQL-Auftragsspeicher der Basiskomposition. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ReferenzStartarchiv::class)
class RecalculationPriorityPostgresTest {
    private lateinit var url: String

    @BeforeAll
    fun schema(@TempDir work: Path) {
        val schema = Referenzschema.registry(RecalculationPriorityFixture.registry)
        url = installDerivedSchema("priority_probe", schema, work)
    }

    /** @spec SPEC-004 j) Atomarer Vorrang bei Bestätigung desselben Werts */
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
                    pause.arm()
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

    /** @spec SPEC-004 j) Älterer Abschluss vor dem neueren */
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
            fixture.assertVersionProvenance(older, saved.version)
            assertEquals(mapOf(FIRST to old.sequence), fixture.markers(id))
            assertEquals(before.size + 1, fixture.events().size)
            assertEquals(RecalculationStatus.IN_PROGRESS, fixture.row(newer)?.status)
            assertEquals(setOf(newer.jobId), fixture.open(id))

            assertEquals(JobOutcome.COMPLETED, fixture.run(taken.getValue(newer.jobId)))
            assertEquals(TypedValue.Text("new"), fixture.values(id).properties[FIRST])
            val expected = mapOf(FIRST to new.sequence)
            fixture.rejectStaleMarkers(id, old.sequence)
            assertEquals(expected, fixture.markers(id))
            assertFalse(fixture.erase(id, saved.version))
            assertEquals(mapOf(FIRST to new.sequence), fixture.markers(id))
            assertTrue(fixture.erase(id, fixture.values(id).version))
            assertTrue(fixture.markers(id).isEmpty())
        }

}
