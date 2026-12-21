package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.referenzanwendung.RecalculationPriorityFixture.Companion.FIRST
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/**
 * Der Schemaeinstieg prüft historische Aufträge vor dem generierten DDL und erhält sie für den Worker der
 * Neuberechnung. Die Prüfungen des Adapters ohne Worker hält `BerechnungsstandUpgradeIntegrationTest` der Persistenz.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(ReferenzStartarchiv::class)
class RecalculationStandUpgradePostgresTest {
    private lateinit var oldDdl: String
    private lateinit var patchDdl: Path

    @BeforeAll
    fun schema(@TempDir work: Path) {
        val current = Referenzschema.registry(RecalculationPriorityFixture.registry).toByteArray()
        val before = current.decodeToString().replace(
            Regex("""(?m)^  blf_recalculation_stand:\n(?:    [^\n]*\n)+"""),
            "",
        ).encodeToByteArray()
        check(!before.contentEquals(current))
        oldDdl = generatePostgresDdl(Files.createDirectory(work.resolve("before")), before)
        val migration = Files.createDirectory(work.resolve("marker"))
        generatePostgresDdl(migration, Referenzschema.recalculationStands().toByteArray())
        patchDdl = migration.resolve("schema.sql")
    }

    @Test
    fun `d migrate erhaelt alte Auftraege mit und ohne Paketquittung`() =
        RecalculationPriorityFixture(installProbeDdl("priority_upgrade_probe", oldDdl), "priority-upgrade").use { fixture ->
            val id = fixture.seedObject()
            val first = fixture.activate("1", mapOf(FIRST to "first"))
            fixture.activate("2", mapOf(FIRST to "future"))
            val available = fixture.enqueue(id, first.version)
            val missing = fixture.enqueue(id, "9")
            val jobsBefore = listOf(fixture.row(available), fixture.row(missing))
            val eventsBefore = fixture.events()
            val valueBefore = fixture.values(id)
            assertFalse(tableExists(fixture))
            install(fixture)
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
            val expected = mapOf(FIRST to first.sequence)
            assertEquals(expected, fixture.markers(id))
            assertEquals(setOf(missing.jobId), fixture.open(id))
            val jobsAfter = listOf(fixture.row(available), fixture.row(missing))
            val objectAfter = fixture.values(id)
            val cursorsAfter = fixture.activations()
            val eventsAfter = fixture.events()

            val failure = assertThrows<IllegalStateException> { install(fixture) }
            assertTrue(failure.message.orEmpty().contains("Offener Auftrag " + missing.jobId))
            assertTrue(failure.message.orEmpty().contains("Abschluss " + available.jobId))
            assertEquals(jobsAfter, listOf(fixture.row(available), fixture.row(missing)))
            assertEquals(objectAfter, fixture.values(id))
            assertEquals(cursorsAfter, fixture.activations())
            assertEquals(eventsAfter, fixture.events())
            assertEquals(setOf(missing.jobId), fixture.open(id))
            assertEquals(expected, fixture.markers(id))
        }

    private fun install(fixture: RecalculationPriorityFixture) =
        Referenzschema.installRecalculationStands(patchDdl, fixture::connection)

    private fun tableExists(fixture: RecalculationPriorityFixture): Boolean = fixture.connection().use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT to_regclass('public.blf_recalculation_stand') IS NOT NULL").use { rows ->
                check(rows.next())
                rows.getBoolean(1)
            }
        }
    }
}
