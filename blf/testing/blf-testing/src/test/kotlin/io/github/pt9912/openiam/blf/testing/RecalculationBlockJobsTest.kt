package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.testing.BlockBaselineWorld.Companion.causes
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Aufträge, die zu einem Vermerk beitragen, und unbekannte Urheber auf dem Weg des Läufers bis zu Wert, Vermerk,
 * Urhebermenge der Position und Audit. `calc` trägt vorher `alt`, die Berechnung ergibt `neu`; die Position von `calc`
 * trägt den Anleger.
 */
internal class RecalculationBlockJobsTest {
    private val old = TypedValue.Text("alt")
    private val new = TypedValue.Text("neu")
    private val creator = causes("anleger")
    private val first = UUID(0, 101)
    private val second = UUID(0, 102)
    private val advantage = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED)
    private val limit = RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED)
    private val outcomes = listOf(advantage to JobOutcome.COMPLETED, limit to JobOutcome.RETRY)

    private fun world(blocked: Boolean = false) = BlockBaselineWorld(DataType.TEXT, null).apply {
        seed(if (blocked) UndeterminedValue else old, new, creator)
    }

    private fun BlockBaselineWorld.rejections() =
        world.state.audit.filter { it.outcome == "REJECTED" }.map { it.reasonCode }

    /**
     * Gewinn und überschrittene Grenze machen den Wert unbestimmt, legen den Vermerk mit dem Auftrag und seinen
     * Urhebern an und stehen als `REJECTED` im Audit; der Auftrag ist abgeschlossen bzw. wird wiederholt.
     *
     * @spec SPEC-386 Nr. 9 a) (3) Auftrag nach Abweisung und Grenze
     * @spec SPEC-402 Nr. 8 unbestimmter Wert einer Berechnung mit unbekannten Urhebern
     */
    @Test
    fun `der erste Gewinn aus einem Auftrag mit unbekannten Urhebern vermerkt ihn`() {
        for ((verdict, outcome) in outcomes) {
            val test = world().apply { this.verdict = verdict }
            assertEquals(outcome, test.calculate(first, causes(unknown = true)))
            assertTrue(test.checked.single().unknown)
            assertEquals(UndeterminedValue, test.value())
            val block = checkNotNull(test.block())
            assertEquals(listOf(RecalculationBlockJob(first, causes(unknown = true))), block.jobs)
            assertEquals(causes(unknown = true) to old, block.causes to block.baseline)
            assertEquals(causes("anleger", unknown = true).actors, test.position().actors)
            assertTrue(test.position().unknown)
            assertEquals(listOf(verdict.code.name), test.rejections())
        }
    }

    /**
     * Bei `POLICY_UNAVAILABLE` bleiben Wert, Vermerk und Urhebermenge; der Auftrag wird wiederholt.
     *
     * @spec SPEC-386 Nr. 9 a) (3) Schreibfreiheit bei POLICY_UNAVAILABLE
     */
    @Test
    fun `eine nicht verfügbare Prüfung schreibt bei unbekannten Urhebern nichts`() {
        val test = world().apply { verdict = RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE) }
        assertEquals(JobOutcome.RETRY, test.calculate(first, causes(unknown = true)))
        assertEquals(old, test.value())
        assertNull(test.block())
        assertEquals(creator, test.position())
        assertEquals(emptyList<String?>(), test.rejections())
    }

    /**
     * Eine Wiederholung desselben Auftrags mit unveränderten Urhebern schreibt weder Vermerk noch Urhebermenge und
     * steht erneut im Audit.
     *
     * @spec SPEC-386 Nr. 9 a) (3) Wiederholung mit unveränderten causes
     */
    @Test
    fun `die Wiederholung desselben Auftrags schreibt weder Vermerk noch Urhebermenge`() {
        for ((verdict, outcome) in outcomes) {
            val test = world(blocked = true).apply { this.verdict = verdict }
            val seeded = test.seedBlock(old, causes("erste"), listOf(RecalculationBlockJob(first, causes("erste"))))
            assertEquals(outcome, test.calculate(first, causes("erste")))
            assertEquals(seeded, test.block())
            assertEquals(creator, test.position())
            assertEquals(listOf(verdict.code.name), test.rejections())
        }
    }

    /**
     * Ein weiterer Auftrag ergänzt Urheber, Eingaben und Aufträge des Vermerks und die Urhebermenge allein um die
     * eigenen Urheber; die bisherigen des Vermerks kommen nicht hinzu.
     *
     * @spec SPEC-386 Nr. 9 a) (2) Auftrag, der noch nicht beitrug
     */
    @Test
    fun `ein weiterer Auftrag ergaenzt Vermerk und Urhebermenge um seine Urheber`() {
        for ((verdict, outcome) in outcomes) {
            val test = world(blocked = true).apply { this.verdict = verdict }
            val known = RecalculationBlockJob(first, causes("erste"))
            val seeded = test.seedBlock(old, causes("erste"), listOf(known), input = "frueher")
            test.openCause(second, "src", causes("zweite"))
            assertEquals(outcome, test.calculate(second, causes("zweite")))
            val block = checkNotNull(test.block())
            assertEquals(listOf(known, RecalculationBlockJob(second, causes("zweite"))), block.jobs)
            assertEquals(causes("erste", "zweite"), block.causes)
            assertEquals(listOf("frueher", "src"), block.inputs.map { it.attributeId })
            assertEquals(seeded.version + 1, block.version)
            assertEquals(causes("anleger", "zweite"), test.position())
        }
    }

    /**
     * Auch wenn der Vermerk schon unbekannte Urheber führt, nimmt die Urhebermenge die eines weiteren Auftrags auf.
     *
     * @spec SPEC-386 Nr. 9 a) (2) unknown eines weiteren Auftrags
     */
    @Test
    fun `unbekannte Urheber eines weiteren Auftrags gelangen in die Urhebermenge`() {
        val test = world(blocked = true).apply { verdict = advantage }
        val unknown = causes(unknown = true)
        test.seedBlock(old, unknown, listOf(RecalculationBlockJob(first, unknown)))
        assertFalse(test.position().unknown)
        test.calculate(second, unknown)
        assertTrue(test.position().unknown)
        assertEquals(listOf(first, second), test.block()?.jobs?.map { it.jobId })
    }

    /**
     * Trägt ein beitragender Auftrag weitere Urheber, ergänzt er seinen Eintrag, den Vermerk und die Urhebermenge
     * allein um sie: um einen Handelnden, um unbekannte Urheber.
     *
     * @spec SPEC-386 Nr. 9 a) (2) weitere Urheber desselben Auftrags
     */
    @Test
    fun `weitere Urheber desselben Auftrags ergaenzen allein das Neue`() {
        val cases = listOf<Pair<CauseSet, CauseSet>>(
            causes("erste", "weitere") to causes("anleger", "weitere"),
            causes("erste", unknown = true) to causes("anleger", unknown = true),
        )
        for ((now, position) in cases) {
            val test = world(blocked = true).apply { verdict = advantage }
            val seeded = test.seedBlock(old, causes("erste"), listOf(RecalculationBlockJob(first, causes("erste"))))
            test.calculate(first, now)
            val block = checkNotNull(test.block())
            assertEquals(listOf(RecalculationBlockJob(first, now)), block.jobs)
            assertEquals(now to seeded.version + 1, block.causes to block.version)
            assertEquals(position, test.position())
        }
    }

    /**
     * Ein Auftrag ohne Gewinn lässt den haltenden Vermerk und die Urhebermenge; der Wert bleibt unbestimmt.
     *
     * @spec SPEC-386 Nr. 9 a) (2) haltender Vermerk
     */
    @Test
    fun `ein Auftrag ohne Gewinn aendert den haltenden Vermerk nicht`() {
        val test = world(blocked = true).apply { verdict = RightsCheck.Allow(emptySet()) }
        val seeded = test.seedBlock(old, causes(unknown = true))
        assertEquals(JobOutcome.COMPLETED, test.calculate(second, causes("zweite")))
        assertTrue(test.checked.single().unknown)
        assertEquals(seeded to UndeterminedValue, test.block() to test.value())
        assertEquals(creator, test.position())
    }

    /**
     * Sind alle Eingaben neu geschrieben, prüft die Berechnung ohne die Urheber des Vermerks, bestimmt den Wert und
     * beendet ihn; die Urhebermenge behält die unbekannten Urheber, die allein sie führt.
     *
     * @spec SPEC-386 Nr. 9 a) (2) Ende nach neu geschriebenen Eingaben
     * @spec SPEC-402 Nr. 8 Urhebermenge behält unknown
     */
    @Test
    fun `nach neu geschriebenen Eingaben endet ein Vermerk mit unbekannten Urhebern`() {
        val test = BlockBaselineWorld(DataType.TEXT, null).apply {
            seed(UndeterminedValue, new, causes("anleger"))
            unite(causes(unknown = true))
            verdict = RightsCheck.Allow(emptySet())
        }
        test.seedBlock(old, causes(unknown = true), rewritten = true)
        assertEquals(JobOutcome.COMPLETED, test.calculate(second, causes("zweite")))
        assertFalse(test.checked.single().unknown)
        assertEquals(new to null, test.value() to test.block())
        assertEquals(causes("anleger", "zweite", unknown = true), test.position())
    }

    /**
     * Ergibt die Berechnung `baseline`, endet ein Vermerk mit unbekannten Urhebern ohne Prüfung.
     *
     * @spec SPEC-386 Nr. 9 a) (2) Ende mit baseline
     */
    @Test
    fun `mit dem Ausgangswert endet ein Vermerk mit unbekannten Urhebern`() {
        val test = world(blocked = true).apply { verdict = advantage }
        test.seedBlock(new, causes(unknown = true))
        assertEquals(JobOutcome.COMPLETED, test.calculate(second, causes("zweite")))
        assertEquals(new to null, test.value() to test.block())
        assertEquals(0, test.checked.size)
    }

    /**
     * Unbekannte Urheber allein in der Urhebermenge der Position gehen nicht in die Prüfung ein.
     *
     * @spec SPEC-386 Nr. 8 b) Urhebermenge außerhalb der Prüfung
     */
    @Test
    fun `unbekannte Urheber der Position gehen nicht in die Pruefung ein`() {
        val test = BlockBaselineWorld(DataType.TEXT, null).apply {
            seed(old, new, causes(unknown = true))
            verdict = RightsCheck.Allow(emptySet())
        }
        test.calculate(first, causes("erste"))
        assertFalse(test.checked.single().unknown)
        assertEquals(new, test.value())
    }

    /**
     * Ein Gewinn und eine überschrittene Grenze machen allein das rechterelevante `calc` unbestimmt. Das nicht
     * rechterelevante `note` derselben Berechnung erhält seinen neuen Wert mit seiner Urhebermenge und keinen Vermerk.
     *
     * @spec SPEC-386 Nr. 9 a) allein das Attribut wird unbestimmt
     * @spec SPEC-004 j) Ergebnisumfang der Berechnung
     */
    @Test
    fun `eine Abweisung laesst den Wert eines nicht rechterelevanten Attributs bestehen`() {
        for ((verdict, outcome) in outcomes) {
            val test = BlockBaselineWorld(DataType.TEXT, null, noteSource = "src").apply {
                seed(old, new, creator)
                this.verdict = verdict
            }
            assertEquals(outcome, test.calculate(first, causes("erste")))
            assertEquals(UndeterminedValue to new, test.value() to test.value("note"))
            assertEquals(old to null, test.block()?.baseline to test.block("note"))
            assertEquals(causes("anleger", "erste"), test.position("note"))
            assertEquals(listOf(verdict.code.name), test.rejections())
        }
    }

    /**
     * Liest `note` das abgewiesene `calc`, trägt es den Wert aus dem gespeicherten Stand und nicht den abgewiesenen.
     *
     * @spec SPEC-386 Nr. 9 a) abgewiesener Wert wirkt nirgends
     */
    @Test
    fun `ein abgewiesener Wert gelangt nicht ueber ein anderes Attribut in den Stand`() {
        val test = BlockBaselineWorld(DataType.TEXT, null, noteSource = "calc").apply {
            seed(old, new, creator)
            verdict = advantage
        }
        assertEquals(JobOutcome.COMPLETED, test.calculate(first, causes("erste")))
        assertEquals(UndeterminedValue to old, test.value() to test.value("note"))
    }

    /**
     * Liest `calc` das Attribut `note`, ist auch `note` rechterelevant: Die Abweisung macht es unbestimmt und legt
     * seinen Vermerk an.
     *
     * @spec SPEC-386 Nr. 1 transitiv gelesene Attribute
     * @spec SPEC-386 Nr. 9 a) unbestimmter Wert
     */
    @Test
    fun `eine Abweisung haelt auch die Eingabe des rechterelevanten Attributs zurueck`() {
        val test = BlockBaselineWorld(DataType.TEXT, null, noteSource = "src", calcSource = "note").apply {
            seed(old, new, creator)
            verdict = advantage
        }
        assertEquals(JobOutcome.COMPLETED, test.calculate(first, causes("erste")))
        assertEquals(UndeterminedValue, test.value("note"))
        assertEquals(listOf(first), test.block("note")?.jobs?.map { it.jobId })
    }
}
