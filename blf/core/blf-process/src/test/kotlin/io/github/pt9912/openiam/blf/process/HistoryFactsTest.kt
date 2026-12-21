package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ProcessFieldProvenance
import io.github.pt9912.openiam.blf.api.ProcessPositionRead
import io.github.pt9912.openiam.blf.api.ProcessWriteProvenance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Historische Herkunft des tatsächlichen lokalen Versionsdurchlaufs mit neutralen Textfeldern. */
internal class HistoryFactsTest {
    private val objectId = UUID(0, 1)
    private val processId = UUID(0, 2)
    private val event = note(1, "old", "empty")
    private val source = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
    private val unrelated = CauseSet.of(setOf(CauseOrigin.DRIFT), emptySet())

    /** @spec SPEC-401 Nr. 4 i) */
    @Test
    fun `gebundene Positionsmenge unterscheidet relevante Beruehrung und Weitergabe`() {
        val changed = note(2, "new", "empty")
        val later = note(3, "new", "annotation")
        val history = history(
            version(changed, source, setOf("title")), version(later, unrelated, setOf("summary")),
        )
        assertEquals(listOf(source), history.checkedForeign(setOf("title")).contributions)
        assertEquals(listOf(unrelated), history.checkedForeign(setOf("summary")).contributions)
        assertEquals(emptyList<CauseSet>(), history.checkedForeign(emptySet()).contributions)
    }

    /** @spec SPEC-401 Nr. 4 i) */
    @Test
    fun `gueltige alte Textversion behaelt ihre eindeutige sichtbare Herkunft`() {
        val changed = note(2, "new", "empty")
        val later = note(3, "new", "annotation")
        val history = history(version(changed, source, null), version(later, unrelated, null))
        assertEquals(listOf(source), history.checkedForeign(setOf("title")).contributions)
        assertEquals(listOf(unrelated), history.checkedForeign(setOf("summary")).contributions)
    }

    /** @spec SPEC-401 Nr. 4 i) */
    @Test
    fun `belegte neutrale Feldtransformation folgt ihrem gebundenen frueheren Wert`() {
        val changed = note(2, "new", "empty")
        val derived = note(3, "new", "new")
        val proof = ProcessFieldProvenance("summary", listOf(ProcessPositionRead("note", objectId, 2, "title")),
            emptyList(), emptyList())
        val write = ProcessWriteProvenance(processId, "summarize", "note-command", listOf(proof))
        val history = history(version(changed, source, setOf("title")),
            version(derived, source, setOf("summary"), write))
        // Der historische fachliche Feldvertrag liefert getrennt die bestätigte Zuordnung und den O-Vergleich.
        history.original { own, _, _, _, _ ->
            assertEquals(write, own)
            mapOf("summary" to false)
        }
        assertEquals(listOf(source), history.checkedForeign(setOf("summary")).contributions)
    }

    /** @spec SPEC-401 Nr. 4 i) */
    @Test
    fun `unbelegte erforderliche Feldherkunft ergibt keinen geprueften Ausgang`() {
        val changed = note(2, "new", "empty")
        val history = history(ObjectVersionWithProvenance(changed, null))
        assertThrows<ProcessStandwahl.ProvenanceMissing> { history.checkedForeign(setOf("title")) }
        assertEquals(emptyList<CauseSet>(), history.checkedForeign(emptySet()).contributions)
    }

    private fun history(vararg rows: ObjectVersionWithProvenance): ProcessVersionHistory {
        val initial = version(event, source, emptySet())
        val all = (listOf(initial) + rows).associateBy { it.instance.version }
        return ProcessVersionHistory(all, event, rows.last().instance, processId, emptySet()) { emptySet() }
    }

    private fun version(
        instance: ObjectInstance, causes: CauseSet, changed: Set<String>?, write: ProcessWriteProvenance? = null,
    ) = ObjectVersionWithProvenance(instance, ObjectVersionProvenance(causes, processWrite = write,
        changedAttributeIds = changed))

    private fun note(version: Long, title: String, summary: String) = ObjectInstance(
        TenantId("note"), objectId, "note", "1", version,
        mapOf("title" to TypedValue.Text(title), "summary" to TypedValue.Text(summary)),
    )
}
