package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEvaluation
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
import io.github.pt9912.openiam.blf.api.RightsCheck
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.JobOutcome
import io.github.pt9912.openiam.blf.engine.ObjectComponent
import io.github.pt9912.openiam.blf.testing.BlockBaselineWorld.Companion.causes
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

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
    private val model = AuditEvaluation("vermerk-policy", "1", matchedRuleIds = emptyList())
    private val rule = AuditEvaluation("vermerk", "1", matchedRuleIds = listOf("calc"))
    private val advantage = RightsCheck.Reject(ErrorCode.OWN_ADVANTAGE_REJECTED, emptyList())
    private val limit = RightsCheck.Reject(ErrorCode.POLICY_LIMIT_EXCEEDED, emptyList())
    private val outcomes = listOf(advantage to JobOutcome.COMPLETED, limit to JobOutcome.RETRY)

    private fun world(blocked: Boolean = false) = BlockBaselineWorld(DataType.TEXT, null).apply {
        seed(if (blocked) UndeterminedValue else old, new, creator)
    }

    /**
     * @spec SPEC-123 Ausgewertete Regeln a) bis c) Schreiben, Teilvermerk und Abweisung ohne Änderung des Objekts
     * @spec SPEC-388 Nr. 1 a) Übernahme beider Antworten im Audit der Neuberechnung
     */
    @Test
    fun `Regel und Modell stehen beim Schreiben und beim Halten im Audit`() {
        val allowed = RightsCheck.Allow(setOf(0), listOf(model))
        val denied = advantage.copy(evaluations = listOf(model))
        val written = world().apply { verdict = allowed }
        assertEquals(JobOutcome.COMPLETED, written.calculate(first, creator))
        assertEquals(new, written.value())
        assertEquals(listOf(rule, model), written.world.state.audit.single().evaluations)

        val held = world(blocked = true).apply { verdict = denied }
        held.seedBlock(old)
        val version = held.version()
        assertEquals(JobOutcome.COMPLETED, held.calculate(first, creator))
        assertEquals(version, held.version())
        assertEquals(listOf(denied.code.name), held.rejections())
        assertEquals(listOf(rule, model), held.world.state.audit.single().evaluations)

        val partial = BlockBaselineWorld(DataType.TEXT, null, noteSource = "src", calcSource = "note").apply {
            seed(UndeterminedValue, new, creator, note = old)
            seedBlock(TypedValue.Text("vorher"), input = "note")
            verdict = allowed
        }
        assertEquals(JobOutcome.COMPLETED, partial.calculate(first, creator))
        assertEquals(2, partial.checked.size)
        assertEquals(UndeterminedValue to new, partial.value() to partial.value("note"))
        assertEquals(listOf(ErrorCode.OWN_ADVANTAGE_REJECTED.name), partial.rejections())
        val both = rule.copy(matchedRuleIds = listOf("calc", "note"))
        assertEquals(listOf(both, model), partial.world.state.audit.single().evaluations)
    }

    private fun BlockBaselineWorld.rejections() =
        world.state.audit.filter { it.outcome == "REJECTED" }.map { it.reasonCode }

    /**
     * V1: Das Compare-and-Set eines Vermerks geht einmal verloren, beim Anlegen, beim Ersetzen durch einen weiteren
     * Auftrag, beim Entfernen nach einer bestandenen Prüfung und beim Löschen des Objekts. Der erste Versuch schreibt
     * nichts, der zweite gelingt; der ersetzte Vermerk führt beide Aufträge mit ihren Urhebern.
     *
     * @spec SPEC-441 Nr. 6 d) `false` ist CONFLICT mit Wiederholung
     */
    @Test
    fun `ein verlorenes Compare-and-Set eines Vermerks wird wiederholt`() {
        val put = world().apply { verdict = advantage; lostBlockWrites = 1 }
        assertEquals(JobOutcome.COMPLETED, put.calculate(first, creator))
        assertEquals(1 to 2, put.lostSoFar to put.checked.size)
        assertEquals(UndeterminedValue to 1L, put.value() to checkNotNull(put.block()).version)
        assertEquals(listOf("OWN_ADVANTAGE_REJECTED"), put.rejections())

        val replaced = world(blocked = true).apply { verdict = advantage }
        val known = RecalculationBlockJob(first, causes("erste"))
        val seeded = replaced.seedBlock(old, causes("erste"), listOf(known))
        replaced.lostBlockWrites = 1
        assertEquals(JobOutcome.COMPLETED, replaced.calculate(second, causes("zweite")))
        assertEquals(1 to 2, replaced.lostSoFar to replaced.checked.size)
        val block = checkNotNull(replaced.block())
        assertEquals(listOf(known, RecalculationBlockJob(second, causes("zweite"))), block.jobs)
        assertEquals(causes("erste", "zweite") to seeded.version + 1, block.causes to block.version)
        assertEquals(listOf("OWN_ADVANTAGE_REJECTED"), replaced.rejections())

        val removed = world(blocked = true)
        removed.seedBlock(old, rewritten = true)
        removed.verdict = RightsCheck.Allow(setOf(0), emptyList())
        removed.lostBlockWrites = 1
        assertEquals(JobOutcome.COMPLETED, removed.calculate(first, creator))
        assertEquals(1, removed.lostSoFar)
        assertEquals(new, removed.value())
        assertNull(removed.block())

        val deleted = world()
        deleted.seedBlock(old)
        deleted.lostBlockWrites = 1
        deleted.delete()
        assertEquals(1, deleted.lostSoFar)
        assertNull(deleted.value())
        assertNull(deleted.block())
    }

    /**
     * V2: Geht das Entfernen des Vermerks bei jedem Versuch der Löschung verloren, endet sie nach der Höchstzahl ohne
     * Wirkung.
     *
     * @spec SPEC-441 Nr. 6 d)
     * @spec SPEC-441 Nr. 2 e) Ergebnis nach TRANSACTION_MAX_ATTEMPTS
     */
    @Test
    fun `ein stets verlorenes Compare-and-Set beim Loeschen ist PERSISTENCE_UNAVAILABLE`() {
        val test = world()
        val block = test.seedBlock(old)
        test.lostBlockWrites = 100
        val failure = assertThrows<BlfException> { test.delete() }
        assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
        assertEquals(ObjectComponent.TRANSACTION_MAX_ATTEMPTS, test.lostSoFar)
        assertEquals(old to block, test.value() to test.block())
        assertTrue(test.world.state.audit.isEmpty() && test.world.state.outbox.isEmpty())
    }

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
        val test = world().apply { verdict = RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, emptyList()) }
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
        val test = world(blocked = true).apply { verdict = RightsCheck.Allow(emptySet(), emptyList()) }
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
            verdict = RightsCheck.Allow(emptySet(), emptyList())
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
            verdict = RightsCheck.Allow(emptySet(), emptyList())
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

    /**
     * Hat der neuere Paketstand `note` neben einer Abweisung oder überschrittenen Grenze geschrieben, lässt ein
     * Auftrag des älteren Stands seine Ergebnisse aus und endet; auch Wiederholungen beider ändern das Objekt nicht.
     *
     * @spec SPEC-004 j) Vorrang beim Rückschreiben und Berechnungsstand
     */
    @Test
    fun `ein Auftrag des aelteren Stands ueberschreibt den Wert des neueren nicht`() {
        for ((verdict, outcome) in outcomes) {
            val test = BlockBaselineWorld(DataType.TEXT, null, noteSource = "src").apply {
                seed(old, new, creator)
                this.verdict = verdict
                activateSecond("zweiter Stand")
            }
            assertEquals(outcome, test.calculate(second, causes("erste"), version = "2"))
            assertEquals(mapOf("calc" to 2L, "note" to 2L), test.completed())
            val written = test.version()
            repeat(2) {
                assertEquals(JobOutcome.COMPLETED, test.calculate(first, causes("erste")))
                assertEquals(TypedValue.Text("zweiter Stand"), test.value("note"))
                assertEquals(outcome, test.calculate(second, causes("erste"), version = "2"))
            }
            assertEquals(written to UndeterminedValue, test.version() to test.value())
            assertEquals(TypedValue.Text("zweiter Stand"), test.value("note"))
        }
    }

    /**
     * Der Berechnungsstand steht nach jedem Ausgang, der Werte schreibt, bestätigt oder unbestimmt setzt, für beide
     * Attribute fest, auch neben einem Vermerk, der `calc` zurückhält. Bei `POLICY_UNAVAILABLE` steht er für keines
     * fest.
     *
     * @spec SPEC-004 j) Berechnungsstand je gesichertem und unbestimmt gesetztem Attribut
     * @spec SPEC-004 j) festgeschriebene Berechnung mit höherer Aktivierungsfolge
     */
    @Test
    fun `jeder schreibende Ausgang haelt den Berechnungsstand fest`() {
        val allow = RightsCheck.Allow(emptySet(), emptyList())
        val both = mapOf("calc" to 1L, "note" to 1L)
        fun run(verdict: RightsCheck, before: TypedValue = old, note: TypedValue? = null) =
            BlockBaselineWorld(DataType.TEXT, null, noteSource = "src").apply {
                seed(before, new, creator, note)
                this.verdict = verdict
                calculate(first, causes("erste"))
            }
        assertEquals(both, run(allow).completed())
        assertEquals(both, run(advantage).completed())
        assertEquals(both, run(limit).completed())
        assertEquals(emptyMap<String, Long>(), run(RightsCheck.Reject(ErrorCode.POLICY_UNAVAILABLE, emptyList())).completed())
        val confirmed = run(allow, before = new, note = new)
        assertEquals(1L to both, confirmed.version() to confirmed.completed())
        for (verdict in listOf(allow, advantage, limit)) {
            val held = BlockBaselineWorld(DataType.TEXT, null, noteSource = "src").apply {
                seed(UndeterminedValue, new, creator)
                seedBlock(old, causes("frueher"))
                this.verdict = verdict
                calculate(second, causes("zweite"))
            }
            assertEquals(UndeterminedValue to new, held.value() to held.value("note"))
            assertEquals(both, held.completed())
        }
    }

    /**
     * Hielt der Vermerk das Ergebnis des neueren Stands zurück, lässt ein Auftrag des älteren `calc` aus. Sein
     * Ergebnis gleicht dem Ausgangswert und beendet den Vermerk nicht.
     *
     * @spec SPEC-004 j) festgeschriebene Berechnung mit höherer Aktivierungsfolge
     */
    @Test
    fun `ein Auftrag des aelteren Stands beendet den Vermerk des neueren nicht`() {
        for (verdict in listOf(RightsCheck.Allow(emptySet(), emptyList()), advantage, limit)) {
            val test = BlockBaselineWorld(DataType.TEXT, null, noteSource = "src").apply {
                seed(UndeterminedValue, old, creator)
                seedBlock(old, causes("frueher"))
                this.verdict = verdict
                activateSecond("zweiter Stand", calc = "neu")
            }
            test.calculate(second, causes("zweite"), version = "2")
            val held = checkNotNull(test.block())
            assertEquals(JobOutcome.COMPLETED, test.calculate(first, causes("erste")))
            assertEquals(held to UndeterminedValue, test.block() to test.value())
        }
    }

    /**
     * Liest `note` das abgewiesene `calc`, rechnet der Folgeauftrag `note` auf den unbestimmten Wert. Kehrt die
     * Eingabe zum Ausgangswert zurück, endet der Vermerk, und ein weiterer Folgeauftrag bestimmt `note` wieder.
     *
     * @spec SPEC-386 Nr. 9 a) (2) Ende mit baseline
     * @spec LH-FA-03.a Neuberechnung nach der Änderung eines berechneten Werts
     */
    @Test
    fun `ein Folgeauftrag rechnet das Attribut neu, das das abgewiesene liest`() {
        for ((verdict, outcome) in outcomes) {
            val test = BlockBaselineWorld(DataType.TEXT, null, noteSource = "calc").apply {
                seed(old, new, creator)
                this.verdict = verdict
            }
            assertEquals(outcome, test.calculate(first, causes("erste")))
            assertEquals(UndeterminedValue to old, test.value() to test.value("note"))
            assertTrue(test.calculateDue() > 0)
            assertEquals(UndeterminedValue to UndeterminedValue, test.value() to test.value("note"))

            test.update(old)
            assertTrue(test.calculateDue() > 1)
            assertEquals(old to old, test.value() to test.value("note"))
            assertNull(test.block())
            assertEquals(0, test.calculateDue())
        }
    }
}
