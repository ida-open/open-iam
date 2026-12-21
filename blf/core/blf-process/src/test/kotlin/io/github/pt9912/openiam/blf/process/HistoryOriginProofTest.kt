package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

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
    fun `Literalfeld und getrennte Fremdbeitraege behalten ihre fachliche Form`() {
        val literal = HistoricalPosition(3, "literal")
        val additional = HistoricalPosition(3, "category")
        val previous = HistoricalPosition(2, "category")
        val base = HistoricalPosition(1, "category")
        val unknown = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
        val localFacts = facts + mapOf(
            literal to HistoricalFact.Own(emptySet()), additional to HistoricalFact.Foreign(unknown),
            previous to HistoricalFact.Carried, base to HistoricalFact.Event,
        )
        val localSteps = steps + mapOf(
            literal to OriginStep(HistoricalFact.Own(emptySet()), emptySet()),
            additional to OriginStep(HistoricalFact.Foreign(unknown), setOf(previous), unknown),
            previous to OriginStep(HistoricalFact.Carried, setOf(base)),
            base to OriginStep(HistoricalFact.Event, emptySet()),
        )
        val result = CheckedHistoryOrigin.verify(1, 3, setOf("title", "summary", "literal", "category"),
            OriginResolution(roots + literal + additional, localSteps), localFacts::get)
        assertEquals(setOf(source, unknown), result?.contributions?.toSet())
    }

    /** @spec SPEC-401 Nr. 4 i) */
    @Test
    fun `unvollstaendige neutrale Herkunftsgraphen erhalten keinen Pruefwert`() {
        assertNull(verify(OriginResolution(setOf(carried), steps)))
        assertNull(verify(OriginResolution(roots, steps - changed)))
        val other = CauseSet.of(setOf(CauseOrigin.DRIFT), emptySet())
        assertNull(verify(OriginResolution(roots, steps + (changed to steps.getValue(changed).copy(
            contribution = other,
        )))))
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

    /** @spec SPEC-401 Nr. 4 i) */
    @Test
    fun `gebundene Beitraege und Ursprungssammlung sind abgeloest`() {
        val actor = ActorRecord("note-issuer", "note-author")
        val inputOrigins = linkedSetOf(CauseOrigin.OPERATION)
        val inputActors = linkedSetOf(actor)
        val input = CauseSet.of(inputOrigins, inputActors)
        val foreignOrigins = linkedSetOf(CauseOrigin.DRIFT)
        val foreign = CauseSet.of(foreignOrigins, emptySet())
        val localFacts = facts + (changed to HistoricalFact.Foreign(foreign))
        val localStep = OriginStep(HistoricalFact.Foreign(foreign), setOf(event), foreign)
        val proof = checkNotNull(CheckedHistoryOrigin.verify(1, 3, setOf("title", "summary"),
            OriginResolution(roots, steps + (changed to localStep)), localFacts::get))
        val original = CheckedCandidateCauses(input, emptyList())
        val locked = CheckedCandidateCauses(input, proof.contributions)
        inputOrigins.clear()
        inputActors.clear()
        foreignOrigins.add(CauseOrigin.OPERATION)
        assertEquals(setOf(CauseOrigin.DRIFT), proof.contributions.single().origins)
        assertEquals(setOf(CauseOrigin.OPERATION), original.causes.origins)
        assertEquals(setOf(actor), original.causes.actors)
        assertEquals(emptyList<CauseSet>(), original.foreignContributions)
        assertEquals(setOf(CauseOrigin.OPERATION, CauseOrigin.DRIFT), locked.causes.origins)
        assertEquals(setOf(actor), locked.causes.actors)
        assertThrows<UnsupportedOperationException> { (locked.causes.origins as MutableSet).clear() }
        assertThrows<UnsupportedOperationException> { (original.causes.actors as MutableSet).clear() }
        assertThrows<UnsupportedOperationException> { (proof.contributions.single().origins as MutableSet).clear() }
    }

    private fun verify(resolution: OriginResolution) =
        CheckedHistoryOrigin.verify(1, 3, setOf("title", "summary"), resolution, facts::get)
}
