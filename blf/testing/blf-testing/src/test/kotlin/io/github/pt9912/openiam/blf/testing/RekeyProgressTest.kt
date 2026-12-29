package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditReidentificationPhase
import io.github.pt9912.openiam.blf.api.AuditReidentificationPurpose
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RekeyProgressTest {
    /**
     * C12 und C7 · Umfang aus eigener Lesetransaktion, leere Werte zählen im Fortschritt.
     * @spec SPEC-241 Nr. 2 c), e)
     * @spec SPEC-239 Nr. 7 b)
     * @spec SPEC-484 Nr. 3
     * @spec SPEC-123
     * @spec LH-FA-33 Boundary (Wechsel des Schlüssels, rückführbar) · Fortschritt und Audit
     * @spec LH-RB-12 · Audit ohne Klartext und Form
     */
    @Test
    fun `fünf Objekte mit drei Werten haben getrennte Zähler und genau ein Migrationsereignis`() {
        with(RekeyWorld()) {
            val first = checkNotNull(put(1))
            put(2, null)
            put(3)
            put(4, null)
            put(5)
            rotate()
            val run = current()
            assertNull(run.total)
            assertNull(run.unreadable)
            for (n in listOf(2L, 4L, 5L)) {
                group()
                val view = current()
                assertEquals(n, view.processed)
                assertEquals(5L, view.total)
                assertEquals(0L, view.unreadable)
                assertEquals(if (n < 5) PseudonymizationRunStatus.RUNNING else PseudonymizationRunStatus.COMPLETED, view.status)
                assertEquals(if (n < 5) emptyList() else listOf(3L), migrations())
            }
            assertEquals(4, pages.size)
            assertTrue(reads.none { it === pages.first().first })
            assertEquals(listOf(null, null, UUID(0, 2), UUID(0, 4)), pages.map { it.second })
            val progress = events().mapNotNull { it.pseudonymizationRun }
            assertEquals(listOf(0L, 5L), progress.map { it.processed })
            assertEquals(listOf(null, 5L), progress.map { it.total })
            assertEquals(listOf(null, 0L), progress.map { it.unreadable })
            val migration = events().single { it.action == "REIDENTIFICATION" }
            assertEquals(Actor("system", "pseudonymization-run"), migration.actor)
            assertEquals(run.runId.toString(), migration.objectRef.id)
            assertEquals("EXECUTED", migration.outcome)
            assertEquals(AuditReidentificationPhase.MIGRATION, migration.reidentification?.phase)
            assertEquals(AuditReidentificationPurpose.MIGRATION, migration.reidentification?.purpose)
            assertTrue(events().none { "synthetic-" in it.toString() || first in it.toString() })
        }
    }

    /**
     * C13
     * @spec SPEC-241 Nr. 2 e)
     */
    @Test
    fun `Zuwachs hinter dem Cursor hebt die Gesamtzahl an und die letzte Gruppe senkt sie bei Löschung`() {
        for (change in listOf("grow", "remove", "before")) with(RekeyWorld()) {
            for (i in 1L..5L) put(i, null)
            rotate()
            group()
            val original = when (change) {
                "grow" -> { put(6); put(7); null }
                "remove" -> { remove(4); remove(5); null }
                else -> entry(checkNotNull(put(0)))
            }
            repeat(3) {
                if (current().status != PseudonymizationRunStatus.COMPLETED) group()
                assertTrue(current().processed <= checkNotNull(current().total))
            }
            val expected = when (change) {
                "grow" -> 7L
                "remove" -> 3L
                else -> 5L
            }
            assertEquals(expected, current().processed)
            assertEquals(expected, current().total)
            assertEquals(PseudonymizationRunStatus.COMPLETED, current().status)
            if (original != null) {
                assertEquals("v2", original.sealKeyId)
                assertTrue(original.sealed.contentEquals(entry(original.token).sealed))
                assertEquals(listOf(0L), migrations())
            }
        }
    }

    /**
     * C15
     * @spec SPEC-241 Nr. 2 e)
     */
    @Test
    fun `ein leerer Typ ist mit der ersten Gruppe abgeschlossen`() {
        with(RekeyWorld()) {
            rotate()
            group()
            assertEquals(PseudonymizationRunStatus.COMPLETED, current().status)
            assertEquals(0L, current().processed)
            assertEquals(0L, current().total)
            assertEquals(0L, current().unreadable)
            assertEquals(listOf(0L), migrations())
        }
    }

    /**
     * C14, C20 und C7 · Die Wiederaufnahme eröffnet einen eigenen Abschnitt für das Migrationsereignis.
     * @spec SPEC-241 Nr. 2 c), e), f)
     * @spec SPEC-239 Nr. 7 b)
     * @spec SPEC-484 Nr. 4
     */
    @Test
    fun `erst die erste erfolgreiche Gruppe fixiert Gesamtzahl und Zähler über die Wiederaufnahme hinweg`() {
        for (committed in listOf(true, false)) with(RekeyWorld()) {
            put(1)
            rotate()
            destroyed += "v0"
            for (i in 2L..5L) put(i)
            if (committed) group()
            limit = true
            exhaust()
            assertEquals(PseudonymizationRunStatus.QUARANTINED, current().status)
            val previous = current()
            val total = if (committed) 5L else null
            val lost = if (committed) 1L else null
            val opened = if (committed) 1L else 0L
            assertEquals(total, previous.total)
            assertEquals(lost, previous.unreadable)
            assertEquals(listOf(opened), migrations())
            limit = false
            put(6)
            resume()
            assertEquals(previous.copy(status = PseudonymizationRunStatus.PENDING), current())
            group()
            assertEquals(if (committed) 5L else 6L, current().total)
            assertEquals(if (committed) 4L else 2L, current().processed)
            assertEquals(1L, current().unreadable)
            if (!committed) group()
            group()
            assertEquals(6L, current().processed)
            assertEquals(1L, current().unreadable)
            assertEquals(listOf(opened, 5L - opened), migrations())
            val audit = events().filter { it.action == "PSEUDONYMIZATION_RUN" }
            assertEquals(listOf("EXECUTED", "QUARANTINED", "RESUMED", "EXECUTED"), audit.map { it.outcome })
            assertEquals(listOf(null, total, total, 6L), audit.map { it.pseudonymizationRun?.total })
            assertEquals(listOf(null, lost, lost, 1L), audit.map { it.pseudonymizationRun?.unreadable })
            assertEquals(listOf(0L, previous.processed, previous.processed, 6L), audit.map { it.pseudonymizationRun?.processed })
        }
    }
}
