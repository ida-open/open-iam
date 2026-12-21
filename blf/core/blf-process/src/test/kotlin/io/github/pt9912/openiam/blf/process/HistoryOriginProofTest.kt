package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** Lokale technische Herkunftsherleitung bei neutralen Positionsdaten. */
internal class HistoryOriginProofTest {
    private val source = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())
    private val event = HistoricalPosition(1, "title")
    private val changed = HistoricalPosition(2, "title")
    private val carried = HistoricalPosition(3, "title")
    private val derived = HistoricalPosition(3, "summary")
    private val facts = mapOf(
        event to HistoricalFact.Event,
        changed to HistoricalFact.Foreign(source),
        carried to HistoricalFact.Carried,
        derived to HistoricalFact.Own(setOf(changed)),
    )
    private val roots = setOf(carried, derived)
    private val steps = linkedMapOf(
        carried to OriginStep(HistoricalFact.Carried, setOf(changed)),
        derived to OriginStep(HistoricalFact.Own(setOf(changed)), setOf(changed)),
        changed to OriginStep(HistoricalFact.Foreign(source), setOf(event), source),
        event to OriginStep(HistoricalFact.Event, emptySet()),
    )

    /** @spec SPEC-401 Nr. 4 i) */
    @Test
    fun `vollstaendige gemeinsame Herkunft wird einmal gebunden`() {
        val first = verify(OriginResolution(roots, steps))
        val reordered = verify(OriginResolution(linkedSetOf(derived, carried), steps.entries.reversed()
            .associate { it.key to it.value }))
        assertEquals(listOf(source), first?.contributions)
        assertEquals(listOf(source), reordered?.contributions)
    }

    /** @spec SPEC-401 Nr. 4 i) */
    @Test
    fun `leere Wurzelmenge und Ereignisgrundlage liefern keine Fremdbeitraege`() {
        val empty = CheckedHistoryOrigin.verify(1, 3, emptySet(), OriginResolution(emptySet(), emptyMap()),
            facts::get)
        val base = CheckedHistoryOrigin.verify(1, 1, setOf("title"), OriginResolution(setOf(event),
            mapOf(event to OriginStep(HistoricalFact.Event, emptySet()))), facts::get)
        assertEquals(emptyList<CauseSet>(), empty?.contributions)
        assertEquals(emptyList<CauseSet>(), base?.contributions)
    }

    /** @spec SPEC-401 Nr. 4 i) */
    @Test
    fun `unvollstaendige neutrale Herkunftsgraphen erhalten keinen Pruefwert`() {
        assertNull(verify(OriginResolution(setOf(carried), steps)))
        assertNull(verify(OriginResolution(roots, steps - changed)))
        assertNull(verify(OriginResolution(roots, steps + (derived to steps.getValue(derived).copy(
            successors = emptySet(),
        )))))
        assertNull(verify(OriginResolution(roots, steps + (carried to steps.getValue(carried).copy(
            successors = setOf(carried),
        )))))
        val unrelated = HistoricalPosition(1, "unrelated")
        assertNull(verify(OriginResolution(roots, steps + (unrelated to OriginStep(HistoricalFact.Event, emptySet())))))
        assertNull(CheckedHistoryOrigin.verify(1, 3, setOf("title", "summary"), OriginResolution(roots, steps),
            (facts - changed)::get))
    }

    private fun verify(resolution: OriginResolution) =
        CheckedHistoryOrigin.verify(1, 3, setOf("title", "summary"), resolution, facts::get)
}
