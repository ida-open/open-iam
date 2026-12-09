package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.referenzanwendung.RecalculationPriorityFixture.Companion.FIRST
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

/** Der Schemaeinstieg prüft historische Aufträge und Cursor vor dem generierten DDL. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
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

    @Test
    fun `hoehere erledigte Berechnung stoppt das Upgrade fuer offene Jobs und historische Cursor`() =
        RecalculationPriorityFixture(installProbeDdl("priority_conflict_probe", oldDdl), "priority-conflict").use { fixture ->
            val id = fixture.seedObject()
            val first = fixture.activate("1", mapOf(FIRST to "older"))
            val second = fixture.activate("2", mapOf(FIRST to "stored"))
            val older = fixture.enqueue(id, first.version)
            val newer = fixture.enqueue(id, second.version)
            fixture.legacyState(newer, RecalculationStatus.COMPLETED)
            val objectBefore = fixture.values(id)
            val eventsBefore = fixture.events()
            val cursorBefore = fixture.activations()
            val openStatuses = listOf(
                RecalculationStatus.PENDING, RecalculationStatus.IN_PROGRESS, RecalculationStatus.QUARANTINED,
            )
            for (status in openStatuses) {
                fixture.legacyState(older, status)
                val jobsBefore = listOf(fixture.row(older), fixture.row(newer))
                val error = assertThrows<IllegalStateException> { install(fixture) }
                assertTrue(error.message.orEmpty().contains(older.jobId.toString()))
                assertTrue(error.message.orEmpty().contains(newer.jobId.toString()))
                assertEquals(jobsBefore, listOf(fixture.row(older), fixture.row(newer)))
                assertEquals(setOf(older.jobId), fixture.open(id))
                assertEquals(cursorBefore, fixture.activations())
                assertEquals(objectBefore, fixture.values(id))
                assertEquals(eventsBefore, fixture.events())
                assertFalse(tableExists(fixture))
            }

            fixture.legacyState(older, RecalculationStatus.COMPLETED)
            val jobsBefore = listOf(fixture.row(older), fixture.row(newer))
            val error = assertThrows<IllegalStateException> { install(fixture) }
            assertTrue(error.message.orEmpty().contains("Aktivierungsgruppe"))
            assertTrue(error.message.orEmpty().contains(newer.jobId.toString()))
            assertEquals(cursorBefore, fixture.activations())
            assertEquals(jobsBefore, listOf(fixture.row(older), fixture.row(newer)))
            assertEquals(objectBefore, fixture.values(id))
            assertFalse(tableExists(fixture))

            fixture.moveLegacyCursor(cursorBefore.single { it.sequence == first.sequence }, id)
            install(fixture)
            assertTrue(tableExists(fixture))
            assertTrue(fixture.markers(id).isEmpty())
            assertEquals(jobsBefore, listOf(fixture.row(older), fixture.row(newer)))
        }

    @Test
    fun `vorinstallierte leere Zieltabelle verdeckt keinen Vorrangkonflikt im Altbestand`() {
        val url = installProbeDdl("priority_existing_target_probe", oldDdl + "\n" + Files.readString(patchDdl))
        RecalculationPriorityFixture(url, "priority-existing-target").use { fixture ->
            val id = fixture.seedObject()
            val old = fixture.activate("1", mapOf(FIRST to "older"))
            val current = fixture.activate("2", mapOf(FIRST to "stored"))
            val older = fixture.enqueue(id, old.version)
            val newer = fixture.enqueue(id, current.version)
            fixture.legacyState(newer, RecalculationStatus.COMPLETED)
            val jobsBefore = listOf(fixture.row(older), fixture.row(newer))
            val objectBefore = fixture.values(id)
            val cursorBefore = fixture.activations()
            val eventsBefore = fixture.events()
            assertTrue(fixture.markers(id).isEmpty())

            val failure = assertThrows<IllegalStateException> { install(fixture) }
            assertTrue(failure.message.orEmpty().contains("Offener Auftrag " + older.jobId))
            assertTrue(failure.message.orEmpty().contains("Abschluss " + newer.jobId))
            assertEquals(jobsBefore, listOf(fixture.row(older), fixture.row(newer)))
            assertEquals(setOf(older.jobId), fixture.open(id))
            assertEquals(objectBefore, fixture.values(id))
            assertEquals(cursorBefore, fixture.activations())
            assertEquals(eventsBefore, fixture.events())
            assertTrue(fixture.markers(id).isEmpty())

            fixture.legacyState(older, RecalculationStatus.COMPLETED)
            val finishedJobs = listOf(fixture.row(older), fixture.row(newer))
            val activationFailure = assertThrows<IllegalStateException> { install(fixture) }
            assertTrue(activationFailure.message.orEmpty().contains("Aktivierungsgruppe"))
            assertTrue(activationFailure.message.orEmpty().contains("Abschluss " + newer.jobId))
            assertEquals(finishedJobs, listOf(fixture.row(older), fixture.row(newer)))
            assertEquals(cursorBefore, fixture.activations())
            assertEquals(objectBefore, fixture.values(id))
            assertTrue(fixture.markers(id).isEmpty())
        }
    }

    @Test
    fun `fehlende historische Quittung sperrt den nicht entscheidbaren Vorrang`() =
        RecalculationPriorityFixture(installProbeDdl("priority_ambiguous_probe", oldDdl), "priority-ambiguous").use { fixture ->
            val id = fixture.seedObject()
            val old = fixture.activate("1", mapOf(FIRST to "stored"))
            val current = fixture.activate("2", mapOf(FIRST to "current"))
            val finished = fixture.enqueue(id, old.version)
            val pending = fixture.enqueue(id, current.version)
            fixture.legacyState(finished, RecalculationStatus.COMPLETED)
            fixture.removeReceipt(old)
            val value = fixture.values(id)
            val before = listOf(fixture.row(finished), fixture.row(pending))
            val failure = assertThrows<IllegalStateException> { install(fixture) }
            assertTrue(failure.message.orEmpty().contains(finished.jobId.toString()))
            assertTrue(failure.message.orEmpty().contains(pending.jobId.toString()))
            assertEquals(before, listOf(fixture.row(finished), fixture.row(pending)))
            assertEquals(value, fixture.values(id))
            assertEquals(setOf(pending.jobId), fixture.open(id))
            assertFalse(tableExists(fixture))
        }

    @Test
    fun `vorhandener unvollstaendiger Zielstand bricht ab und bleibt unveraendert`() =
        RecalculationPriorityFixture(installProbeDdl("priority_partial_probe", oldDdl), "priority-partial").use { fixture ->
            fixture.connection().use { connection ->
                connection.createStatement().use { it.execute("CREATE VIEW blf_recalculation_stand AS SELECT 1 AS fixture") }
            }
            val failure = assertThrows<IllegalStateException> { install(fixture) }
            assertTrue(failure.message.orEmpty().contains("bereits vorhanden"))
            assertTrue(failure.message.orEmpty().contains("Workerstart bleibt gesperrt"))
            fixture.connection().use { connection ->
                connection.createStatement().use { statement ->
                    statement.executeQuery("SELECT fixture FROM blf_recalculation_stand").use { rows ->
                        assertTrue(rows.next())
                        assertEquals(1, rows.getInt(1))
                    }
                }
            }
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
