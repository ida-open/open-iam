package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateNodeReads
import io.github.pt9912.openiam.blf.api.CandidateRead
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandReplay
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RejectedStand
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.RecordedFieldInputs
import io.github.pt9912.openiam.blf.model.RejectedRulePackageLoad
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Einträge in `originalState` am Prozesskern mit rechnender Auswertung ([OriginalStateFixture]): was der Commit eines
 * `UPDATE_OBJECT` festhält und welchen Wert ein späterer Schritt daraus auf O liest.
 */
internal class ProcessOriginalStateRecordingTest : OriginalStateFixture() {
    private val p4 = actor("p4", UUID(0, 9))
    private val lesen = update("lesen", "gelesen" to attr("label"))

    private fun entry(
        id: UUID, step: String, version: Long, value: OriginalValue?, attribute: String = "label",
        causes: CauseSet = causes(p1), adopted: CauseSet? = null, visit: Int = 0,
    ) = OriginalStateEntry("$id:$step:$visit", attribute, version, value, causes, adopted)

    private fun position(name: String, version: Long) = OriginalRead.Position("identity", subject, version, name)

    private fun expression(path: String, vararg reads: OriginalRead) = OriginalInput.Expression(path, reads.toList())

    private fun inputs(vararg inputs: OriginalInput) = OriginalValue.Inputs(inputs.toList())

    /**
     * Ein Dritter hat das Attribut schon auf den Wert gesetzt, den der Schritt schreibt. O trägt danach ihn, nicht den
     * der Ereignisversion.
     *
     * @spec SPEC-401 Nr. 4 a) (1) Eintrag auch bei NO_EFFECT
     * @spec SPEC-124
     */
    @Test
    fun `ein Schritt ohne Wirkung haelt den Wert von O fest`() {
        steps = process(update("schreiben", "label" to lit("neu")), lesen)
        val id = first("label" to "alt")
        version(2, mapOf("label" to "neu"), p3)
        steps(id)

        assertEquals(2L, versions.lastKey())
        assertEquals(listOf(entry(id, "schreiben", 2, OriginalValue.Version(2))), entries(id))
        assertEquals("neu", onO(id, "gelesen"))
    }

    /**
     * Die Regel trifft allein auf N zu; der Weg von O endet vor dem Schritt. Das Literal steht nicht auf O. Liest O
     * später die Position, zählen die Urheber des Eintrags: Sie stammen aus dem Weg von O.
     *
     * @spec SPEC-401 Nr. 4 a) (1), (3) O erreicht den Schritt nicht
     * @spec SPEC-402 Nr. 7 d), e)
     */
    @Test
    fun `ein Schritt, den O nicht erreicht, laesst O unveraendert und haelt die Urheber seines Wegs fest`() {
        steps = process(rule("pruefen"), branch("pruefen", "schreiben", "lesen"),
            update("schreiben", "label" to lit("fest")), lesen)
        conditions = mapOf("pruefen" to equal("enabled", "ja"))
        readBy = { step, version -> causes(p2).takeIf { step == "pruefen" && version == 1L } }
        val id = first("label" to "alt", "enabled" to "nein")
        version(2, mapOf("label" to "alt", "enabled" to "ja"), p3)
        steps(id, 2)

        assertEquals("fest", (latest().properties["label"] as TypedValue.Text).value)
        assertEquals(entry(id, "schreiben", 3, null, causes = causes(p1, p2)), entries(id).single())
        readBy = { _, _ -> null }
        assertEquals("alt", onO(id, "gelesen"))
        assertEquals(causes(p1, p2), peek(id).o.causes)
    }

    /**
     * O nennt ein anderes Objekt, N das auslösende, und umgekehrt. Im ersten Fall bleibt O unverändert, im zweiten trägt
     * O seinen Wert, obwohl das auslösende Objekt keine Version erhält.
     *
     * @spec SPEC-401 Nr. 4 a) (1), (2) Position von O oder N am auslösenden Objekt
     */
    @Test
    fun `der Eintrag haelt fest, wenn allein einer der Kandidaten das ausloesende Objekt nennt`() {
        steps = process(update("schreiben", "label" to lit("fest"), at = call("coalesce", attr("partner"), attr("${'$'}id"))),
            lesen)
        val only = first("label" to "alt", "partner" to OTHER.toString())
        version(2, mapOf("label" to "alt"), p3)
        steps(only)
        assertEquals(listOf(entry(only, "schreiben", 3, null)), entries(only))
        assertEquals("alt", onO(only, "gelesen"))

        versions.clear()
        rows.clear()
        val reverse = first("label" to "alt")
        version(2, mapOf("label" to "alt", "partner" to OTHER.toString()), p3)
        steps(reverse)
        assertEquals(2L, versions.lastKey())
        assertEquals(listOf(entry(reverse, "schreiben", 2, inputs())), entries(reverse))
        assertEquals("fest", onO(reverse, "gelesen"))
    }

    /**
     * Der Wegwechsel hält nichts fest, der Befehl des neuen Wegs genau seinen Eintrag mit der erhöhten Wegwechselzahl.
     *
     * @spec SPEC-401 Nr. 4 a) (1) Wegwechsel
     */
    @Test
    fun `ein Wegwechsel haelt nichts fest`() {
        steps = process(rule("pruefen"), branch("pruefen", "ja", "nein"),
            update("ja", "label" to lit("j"), next = "halt"), update("nein", "label" to lit("n")))
        conditions = mapOf("pruefen" to equal("enabled", "ja"))
        val id = first("label" to "alt", "enabled" to "ja")
        steps(id)
        version(2, mapOf("label" to "alt", "enabled" to "nein"), p3)
        steps(id)
        assertEquals("nein" to 1L, instance(id).currentStep to instance(id).pathChanges)
        assertEquals(emptyList<OriginalStateEntry>(), entries(id))

        steps(id)
        assertEquals(listOf(entry(id, "nein", 3, null, visit = 1)), entries(id))
    }

    /**
     * Ein abgewiesener Befehl hält nichts fest. Scheitert der Commit nach der Schreibung, fehlen Version und Eintrag;
     * der neue Versuch schreibt beide einmal.
     *
     * @spec SPEC-401 Nr. 4 a) (1) gescheiterter Schritt
     */
    @Test
    fun `ein gescheiterter Schritt haelt nichts fest und sein neuer Versuch einmal`() {
        steps = process(update("schreiben", "label" to attr("source")), lesen)
        val rejected = first("label" to "alt", "source" to "a")
        blocked += "p1"
        stepAssign(rejected)
        assertEquals(ProcessKernel.FAILED, instance(rejected).status)
        assertEquals(emptyList<OriginalStateEntry>(), entries(rejected))

        blocked.clear()
        rows.clear()
        val id = first("label" to "alt", "source" to "a")
        version(2, mapOf("label" to "alt", "source" to "b"), p3)
        selectionFailure = true
        assertEquals(StepOutcome.RETRY, stepAssign(id))
        assertTrue("apply" in trace)
        assertEquals(2L to emptyList<OriginalStateEntry>(), versions.lastKey() to entries(id))

        store(id, "next_run_at" to RecordValue.DateTime(now))
        steps(id)
        assertEquals(3L to 1, versions.lastKey() to entries(id).size)
    }

    /** @spec SPEC-401 Nr. 4 a) (1) Replay des Befehls */
    @Test
    fun `ein Replay haelt nichts fest`() {
        steps = process(update("schreiben", "label" to lit("neu")), lesen)
        val id = first("label" to "alt")
        commands[CommandKey(tenant, CommandCaller.Process(id), "ProcessCommands.execute", "$id:schreiben:0")] =
            CommandReplay(emptyList(), """{"outcome":"APPLIED","resourceId":"$subject"}""")
        steps(id)

        assertEquals("lesen", instance(id).currentStep)
        assertEquals(emptyList<String>(), trace.filter { it == "apply" })
        assertEquals(emptyList<OriginalStateEntry>(), entries(id))
    }

    /**
     * O und N erreichen den Schritt über verschiedene Zweige und schreiben denselben Wert.
     *
     * @spec SPEC-401 Nr. 4 a) (2) gleicher Wert in der Version nach dem Schritt
     */
    @Test
    fun `gleicher Wert auf verschiedenen Wegen gilt auf O`() {
        steps = process(rule("pruefen"), branch("pruefen", "links", "rechts"), rule("links", "schreiben"),
            rule("rechts"), update("schreiben", "label" to lit("fest")), lesen)
        conditions = mapOf("pruefen" to equal("enabled", "ja"))
        val id = first("label" to "alt", "enabled" to "nein")
        version(2, mapOf("label" to "alt", "enabled" to "ja"), p3)
        steps(id, 3)

        val choice = peek(id)
        assertEquals(listOf("rechts") to listOf("links"),
            choice.o.path.filter { it != "pruefen" && it != "schreiben" && it != "lesen" } to
                choice.gewaehlt.path.filter { it != "pruefen" && it != "schreiben" && it != "lesen" })
        assertEquals(OriginalValue.Version(3), entries(id).single().value)
        assertEquals("fest", onO(id, "gelesen"))
    }

    /**
     * Trägt allein die Ereignisversion den Wert von O, nennt der Eintrag sie.
     *
     * @spec SPEC-401 Nr. 4 a) (2) gleicher Wert in der Ereignisversion
     */
    @Test
    fun `der Eintrag nennt die Ereignisversion, wenn allein sie den Wert traegt`() {
        steps = process(update("schreiben", "label" to attr("source")), lesen)
        val id = first("label" to "gleich", "source" to "gleich")
        version(2, mapOf("label" to "gleich", "source" to "fremd"), p3)
        steps(id)
        assertEquals(listOf(entry(id, "schreiben", 3, OriginalValue.Version(1))), entries(id))
        assertEquals("gleich", onO(id, "gelesen"))
    }

    /**
     * Kopie, Literal, `max` mit Pfad und Pfadwert allein. Danach ändern sich der Pfad und die Angaben erneut; O behält,
     * was der Schritt auf O ergab.
     *
     * @spec SPEC-401 Nr. 4 a) (1), (2) keine spätere Änderung ändert O
     */
    @Test
    fun `O traegt den eigenen Wert, wenn sich Pfad und Angaben danach aendern`() {
        steps = process(
            update("schreiben", "kopie" to attr("source"), "literal" to lit("fest"), "pfad" to attr("name", "einheit"),
                "hoch" to call("max", attr("name", "einheit"), attr("source"))),
            update("lesen", "a" to attr("kopie"), "b" to attr("literal"), "c" to attr("pfad"), "d" to attr("hoch")),
        )
        var unit = other(OTHER, 1, "name" to "1")
        reached = mapOf("einheit" to { listOf(unit) })
        val start = arrayOf("kopie" to "0", "literal" to "0", "pfad" to "0", "hoch" to "0")
        val id = first(*start, "source" to "3")
        version(2, start.toMap() + ("source" to "5"), p3)
        steps(id)
        unit = other(OTHER, 2, "name" to "9")
        version(4, latest().properties.mapValues { (it.value as TypedValue.Text).value } + ("source" to "7"), p3)

        assertEquals(listOf("3", "fest", "1", "3"), listOf("a", "b", "c", "d").map { onO(id, it) })
        assertEquals(inputs(expression("args[0]", OriginalRead.Position(UNIT, OTHER, 1, "name")),
            expression("args[1]", position("source", 1))), entries(id).single { it.attributeId == "hoch" }.value)
    }

    /**
     * Der gespeicherte Text nennt weder den Wert auf O noch den auf N noch die gespeicherte Form.
     *
     * @spec SPEC-124 kein Attributwert, auch keine Form
     * @spec SPEC-401 Nr. 4 a) (2) pseudonymisiertes Attribut
     */
    @Test
    fun `ein pseudonymisiertes Attribut steht allein mit seinen Eingaben im Eintrag`() {
        masked += "label"
        steps = process(update("schreiben", "label" to attr("source")), lesen)
        val id = first("label" to "anfang", "source" to "klarwert-o")
        version(2, mapOf("label" to "anfang", "source" to "klarwert-n"), p3)
        steps(id)

        assertEquals(listOf(entry(id, "schreiben", 3, inputs(expression("", position("source", 1))))), entries(id))
        val stored = (rows.getValue(id.toString()).fields.getValue("original_state") as RecordValue.Json).value
        assertEquals(emptyList<String>(), listOf("klarwert", "anfang", FORM).filter { it in stored })
    }

    /**
     * Der zweite Schritt kopiert die geschriebene Position. Sein Eintrag verweist auf den ersten; Wert und Urheber sind
     * die von O.
     *
     * @spec SPEC-401 Nr. 4 a) (2), (3) früherer Eintrag
     */
    @Test
    fun `die Kopie einer geschriebenen Position traegt Wert und Urheber von O`() {
        steps = process(update("schreiben", "kopie" to attr("source")), update("zweiter", "label" to attr("kopie")), lesen)
        readBy = { step, version -> causes(p2).takeIf { step == "schreiben" && version == 1L } }
        val start = mapOf("kopie" to "0", "label" to "0")
        val id = first("kopie" to "0", "label" to "0", "source" to "alt")
        version(2, start + ("source" to "fremd"), p3)
        steps(id)
        readBy = { _, _ -> null }
        assertEquals(causes(p1, p2), entries(id).single().causes)
        steps(id)

        assertEquals(entry(id, "zweiter", 4, inputs(expression("", OriginalRead.Entry("$id:schreiben:0", "kopie"))),
            causes = causes(p1, p2)), entries(id).last())
        assertEquals("alt", onO(id, "gelesen"))
        assertEquals("fremd", (peek(id).gewaehlt.values?.get("properties.gelesen") as TypedValue.Text).value)
    }

    /**
     * Allein O liest die Angabe von U (`p3`), N schreibt denselben Wert. Vergibt der nächste Schritt U die Rolle aus
     * der Position, trägt O dessen Urheber, auch wenn die Menge unbestimmt ist. Ohne die Angabe wirkt der Schritt.
     *
     * @spec SPEC-401 Nr. 4 a) (3)
     * @spec SPEC-402 Nr. 7 d)
     * @spec SPEC-124 unknown in causes eines Eintrags
     */
    @Test
    fun `die Urheber eines Eintrags zaehlen fuer O, sobald es die Position liest`() {
        fun run(by: CauseSet?): UUID {
            versions.clear()
            rows.clear()
            commands.clear()
            applied.clear()
            readBy = { step, version -> by.takeIf { step == "schreiben" && version == 1L } }
            val id = first("label" to "alt", "source" to "x")
            version(2, mapOf("label" to "alt", "source" to "x", "notiz" to "n"), p1)
            steps(id)
            stepAssign(id)
            return id
        }
        steps = process(update("schreiben", "label" to attr("source")),
            assign("vergeben", lit(p3.identityId.toString()), attr("label")))

        assertEquals("halt", instance(run(null)).currentStep)
        assertEquals(2, applied.size)
        val known = run(causes(p3))
        assertEquals(ProcessKernel.FAILED to 1, instance(known).status to applied.size)
        assertEquals(causes(p1, p3), entries(known).single().causes)

        run(CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true))
        assertTrue(prepared.last().unknown)
    }

    /**
     * Eine Regel, die eine geschriebene Position auf O liest, trägt die Urheber des Eintrags in ihrem Resultat.
     *
     * @spec SPEC-402 Nr. 7 d) in jeder Stufe
     */
    @Test
    fun `eine Regel fuehrt die Urheber des gelesenen Eintrags`() {
        steps = process(update("schreiben", "label" to attr("source")), rule("pruefen"),
            update("lesen", "gelesen" to lit("fest")))
        conditions = mapOf("pruefen" to equal("label", "x"))
        readBy = { step, version -> causes(p3).takeIf { step == "schreiben" && version == 1L } }
        val id = first("label" to "alt", "source" to "x")
        version(2, mapOf("label" to "alt", "source" to "x", "notiz" to "n"), p1)
        steps(id, 2)
        val choice = peek(id)
        assertEquals(causes(p1, p3), (choice.o.results.single().causes as ResultCauses.Known).causes)
    }

    /** @spec SPEC-457 Nr. 6 c) bis e) Beide Träger melden dieselben unvollständigen oder falsch zugeordneten Bezüge. */
    @Test
    fun `auch uebereinstimmende Kandidatenangaben muessen zum Feld passen`() {
        val result = """{"op":"result","stepId":"pruefen"}"""
        val target = call("if", result, lit(subject.toString()), lit(OTHER.toString()))
        steps = process(rule("pruefen"), assign("vergeben", target, lit(role.toString())))
        for (fields in listOf(emptyMap(), mapOf("roleId" to listOf("pruefen")))) {
            rows.clear()
            versions.clear()
            commands.clear()
            val id = first("label" to "wert")
            steps(id)
            resultSteps = fields
            assertEquals(StepOutcome.FAILED, stepAssign(id))
            assertTrue(applied.isEmpty())
        }
    }

    /**
     * @spec SPEC-124 Eintrag eines übersprungenen Regelschritts ohne `matched`
     * @spec SPEC-401 Nr. 4 a) (5) Fehlender oder fremder Eintrag beim Zurücklesen
     */
    @Test
    fun `nur ein vorhandener Eintrag ohne Ergebnis erlaubt den Ersatzwert auf O`() {
        val result = call("toText", """{"op":"result","stepId":"pruefen"}""")
        steps = process(rule("pruefen"), update("schreiben", "label" to call("coalesce", result, lit("Ersatz"))), lesen)
        conditions = mapOf("pruefen" to equal("enabled", "ja"))
        fun prepared(value: OriginalValue): UUID {
            rows.clear()
            versions.clear()
            commands.clear()
            resultSteps = mapOf("properties.label" to listOf("pruefen"))
            val id = first("label" to "0", "enabled" to "ja")
            version(2, mapOf("label" to "0", "enabled" to "nein"), p3)
            steps(id, 2)
            assertEquals(inputs(OriginalInput.Result("pruefen", true)), entries(id).single().value)
            storeEntries(id, entries(id).map { it.copy(value = value) })
            resultSteps = emptyMap()
            return id
        }
        assertEquals("Ersatz", onO(prepared(inputs(OriginalInput.Result("pruefen", null))), "gelesen"))
        for (bad in listOf(inputs(), inputs(OriginalInput.Result("andere", true)))) {
            val id = prepared(bad)
            steps(id)
            assertEquals(OriginalValue.Open, entries(id).last().value)
            assertEquals(TypedValue.Text("false"), latest().properties["gelesen"])
        }
    }

    /**
     * Ein Feld aus Pfadwert, abwesender Position, früherem Eintrag und Regelergebnis. Alle vier stehen im Eintrag; O
     * ergibt danach denselben Wert aus ihnen, obwohl sich jede Quelle geändert hat. Die Regel trifft auf O zu und auf N
     * nicht; der Eintrag nennt das Ergebnis auf O.
     *
     * @spec SPEC-124 OriginalInput und OriginalRead
     * @spec SPEC-401 Nr. 4 a) (2)
     */
    @Test
    fun `der Eintrag nennt jede Art von Eingabe und ergibt denselben Wert erneut`() {
        steps = process(rule("pruefen"), update("schreiben", "kopie" to attr("source")),
            update("zweiter", "label" to call("coalesce", attr("name", "einheit"), attr("fehlt"), attr("kopie"),
                call("toText", """{"op":"result","stepId":"pruefen"}"""))), lesen)
        conditions = mapOf("pruefen" to equal("enabled", "ja"))
        resultSteps = mapOf("properties.label" to listOf("pruefen"))
        var unit = other(OTHER, 1)
        reached = mapOf("einheit" to { listOf(unit) })
        val start = mapOf("kopie" to "0", "label" to "0", "enabled" to "ja")
        val id = first(*start.toList().toTypedArray(), "source" to "alt")
        version(2, start + mapOf("source" to "fremd", "enabled" to "nein"), p3)
        steps(id, 3)
        assertEquals(inputs(
            expression("args[0]", OriginalRead.Position(UNIT, OTHER, 1, "name")),
            expression("args[1]", position("fehlt", 1)),
            expression("args[2]", OriginalRead.Entry("$id:schreiben:0", "kopie")),
            OriginalInput.Result("pruefen", true),
        ), entries(id).last().value)

        unit = other(OTHER, 2, "name" to "heute")
        version(5, start + mapOf("source" to "neu", "fehlt" to "da", "enabled" to "nein"), p3)
        resultSteps = emptyMap()
        recordedInputs.clear()
        assertEquals("alt", onO(id, "gelesen"))
        val used = recordedInputs.single { it.paths.isNotEmpty() }
        assertEquals(mapOf("kopie" to TypedValue.Text("alt")), used.subject.properties)
        assertEquals(listOf(1L), used.paths.getValue(listOf("einheit")).map { it.version })
        assertEquals(mapOf("pruefen" to true), used.results)
    }

    /**
     * N übernimmt ohne Wirkung eine fremde Änderung: am gelesenen Attribut, über die Regel seines Wegs und über einen
     * früheren Eintrag. Mit Wirkung, ohne fremde Änderung und bei Wirkung von O fehlt das Feld.
     *
     * @spec SPEC-124 adoptedCauses
     * @spec SPEC-401 Nr. 4 a) (5)
     */
    @Test
    fun `adoptedCauses nennt die Urheber der ohne Wirkung uebernommenen Aenderungen`() {
        fun adopted(id: UUID) = entries(id).map { it.adoptedCauses }
        fun fresh() { versions.clear(); rows.clear(); commands.clear() }
        steps = process(rule("pruefen"), branch("pruefen", "schreiben", "halt"),
            update("schreiben", "kopie" to attr("source")), update("zweiter", "label" to attr("kopie")))
        conditions = mapOf("pruefen" to equal("enabled", "ja"))
        val start = mapOf("kopie" to "0", "label" to "0", "enabled" to "ja", "source" to "alt")
        val array = start.toList().toTypedArray()

        val direct = first(*array)
        version(2, start + mapOf("source" to "fremd", "kopie" to "fremd"), p3)
        steps(direct, 2)
        assertEquals(listOf(causes(p3)), adopted(direct))

        fresh()
        val way = first(*array, "enabled" to "nein")
        version(2, start + ("kopie" to "alt"), p3)
        steps(way, 2)
        assertEquals(listOf(causes(p3)), adopted(way))

        fresh()
        val earlier = first(*array)
        version(2, start + ("source" to "fremd"), p3)
        version(3, start + mapOf("source" to "fremd", "kopie" to "fremd", "label" to "fremd"), p4)
        steps(earlier, 3)
        assertEquals(listOf(causes(p3), causes(p3, p4)), adopted(earlier))

        fresh()
        val effect = first(*array)
        version(2, start + ("source" to "fremd"), p3)
        steps(effect, 3)
        assertEquals(listOf(null, null), adopted(effect))

        fresh()
        val same = first(*array, "kopie" to "alt")
        steps(same, 2)
        assertEquals(listOf<CauseSet?>(null), adopted(same))

        fresh()
        val original = first(*array, "kopie" to "alt")
        version(2, start + mapOf("source" to "fremd", "kopie" to "alt"), p2)
        steps(original, 2)
        assertEquals(AuditProcessSelection.Reason.ADDED_IDENTITY, selections().last().processSelection?.basisReason)
        assertEquals(listOf<CauseSet?>(null), adopted(original))
        assertEquals(2L, versions.lastKey())
    }

    /**
     * Zwei Schritte schreiben dieselbe Position mit verschiedenem Wert. O trägt den jüngeren, die Urheber beider zählen.
     *
     * @spec SPEC-401 Nr. 4 a) (1), (3) mehrere Einträge einer Position
     */
    @Test
    fun `mehrere Schritte an derselben Position gelten in Commit-Reihenfolge`() {
        steps = process(update("schreiben", "label" to attr("eins")), update("zweiter", "label" to attr("zwei")), lesen)
        val read = mapOf("schreiben" to p2, "zweiter" to p3)
        readBy = { step, version -> read[step]?.takeIf { version == 1L }?.let { causes(it) } }
        val id = first("label" to "0", "eins" to "a", "zwei" to "b")
        version(2, mapOf("label" to "0", "eins" to "c", "zwei" to "d"), p4)
        steps(id, 2)
        assertEquals(listOf(3L, 4L), entries(id).map { it.version })
        assertEquals("b", onO(id, "gelesen"))
        assertEquals(causes(p1, p2, p3), peek(id).o.causes)
    }

    /**
     * Je `attr`-Knoten ein Eintrag mit seinem Pfad, je erreichtem Weg eine Lesung; danach ergibt jedes Feld auf O
     * denselben Wert.
     *
     * @spec SPEC-124 expressionPath und reads
     */
    @Test
    fun `jeder Knoten steht mit seinem Pfad und jeder Weg mit seiner Lesung im Eintrag`() {
        val source = attr("source")
        val fields = mapOf(
            "wurzel" to source,
            "tief" to call("concat", attr("fest"), call("concat", source, lit("z"))),
            "doppelt" to call("concat", source, source),
            "wege" to call("concat", attr("name", "gruppen"), source),
            "leer" to call("coalesce", attr("name", "nichts"), source),
        )
        steps = process(update("schreiben", *fields.toList().toTypedArray()),
            update("lesen", *fields.keys.map { "g$it" to attr(it) }.toTypedArray()))
        val (a, b) = other(OTHER, 1, "name" to "a") to other(UUID(0, 7), 4)
        reached = mapOf("gruppen" to { listOf(a, b, a) }, "nichts" to { emptyList() })
        val start = fields.keys.associateWith { "0" } + ("fest" to "f")
        val id = first(*start.toList().toTypedArray(), "source" to "o")
        version(2, start + ("source" to "n"), p3)
        steps(id)

        val (one, two) = OriginalRead.Position(UNIT, OTHER, 1, "name") to OriginalRead.Position(UNIT, UUID(0, 7), 4, "name")
        val own = position("source", 1)
        assertEquals(mapOf(
            "wurzel" to inputs(expression("", own)),
            "tief" to inputs(expression("args[0]", position("fest", 1)), expression("args[1].args[0]", own)),
            "doppelt" to inputs(expression("args[0]", own), expression("args[1]", own)),
            "wege" to inputs(expression("args[0]", one, two, one), expression("args[1]", own)),
            "leer" to inputs(expression("args[0]"), expression("args[1]", own)),
        ), entries(id).associate { it.attributeId to it.value })
        reached = mapOf("gruppen" to { emptyList() }, "nichts" to { listOf(a) })
        assertEquals(listOf("o", "f+o+z", "o+o", "a|-|a+o", "o"), fields.keys.map { onO(id, "g$it") })
    }

    /**
     * Ein Eintrag, dessen Eingaben nicht je Knoten genau einen Eintrag nennen, der offen ist oder dessen Lesung nicht
     * auflöst, macht die Position offen. N schreibt und die Kopie bleibt auf O offen.
     *
     * @spec SPEC-124 unbekannter Pfad, fehlender oder doppelter Eintrag
     * @spec SPEC-401 Nr. 4 a) (5) O1, O5
     */
    @Test
    fun `ein unstimmiger Eintrag macht die Position offen`() {
        steps = process(update("schreiben", "label" to call("coalesce", attr("fehlt"), attr("source"))), lesen,
            update("danach", "gelesen" to attr("source")))
        val missing = expression("args[0]", position("fehlt", 1))
        val own = expression("args[1]", position("source", 1))
        val cases = mapOf(
            "unbekannter Pfad" to inputs(missing, own.copy(expressionPath = "args[2]")),
            "zusätzlicher unbekannter Pfad" to inputs(missing, own, own.copy(expressionPath = "args[2]")),
            "fehlender Eintrag" to inputs(own),
            "doppelter Eintrag" to inputs(missing, missing, own),
            "fremdes Attribut" to inputs(missing.copy(reads = listOf(position("source", 1))), own),
            "zwei Lesungen" to inputs(missing, own.copy(reads = own.reads + own.reads)),
            "keine Lesung" to inputs(missing.copy(reads = emptyList()), own),
            "unbekannte Version" to inputs(missing, own.copy(reads = listOf(position("source", 9)))),
            "unbekannter früherer Eintrag" to
                inputs(missing, own.copy(reads = listOf(OriginalRead.Entry("fremd", "source")))),
            "doppeltes Ergebnis" to inputs(missing, own, OriginalInput.Result("x", true), OriginalInput.Result("x", true)),
            "offen" to OriginalValue.Open,
        )
        fun prepared(value: OriginalValue?): UUID {
            versions.clear()
            rows.clear()
            commands.clear()
            val id = first("label" to "0", "source" to "o")
            version(2, mapOf("label" to "0", "source" to "n"), p3)
            steps(id)
            assertEquals(inputs(missing, own), entries(id).single().value)
            if (value != null) storeEntries(id, entries(id).map { it.copy(value = value) })
            return id
        }
        assertEquals("o", onO(prepared(null), "gelesen"))
        for ((name, value) in cases) {
            val id = prepared(value)
            applied.clear()
            stepAssign(id)
            assertEquals(ProcessKernel.RUNNING, instance(id).status, name)
            assertEquals(OriginalValue.Open, entries(id).last().value, name)
            assertEquals(TypedValue.Text("n"), latest().properties["gelesen"], name)

            val unread = prepared(value)
            store(unread, "current_step" to TypedValue.Text("danach"))
            steps(unread)
        }
    }

    /**
     * Die Auswertung meldet je eigener Lauf Lesungen, die nicht zu den Knoten des Felds passen, darunter eine in der
     * Fremdversion, die es am auslösenden Objekt gibt. Der Schritt endet vor der Schreibung; Version und Eintrag
     * fehlen.
     *
     * @spec SPEC-457 Nr. 6 e), g) Prüfung der Lesungen vor der Fachwirkung
     */
    @Test
    fun `unpassende Lesungen beenden den Schritt vor der Schreibung`() {
        steps = process(update("schreiben",
            "label" to call("concat", call("coalesce", attr("fehlt"), attr("name", "einheit")), attr("source"))), lesen)
        val unit = other(OTHER, 1)
        reached = mapOf("einheit" to { listOf(unit, unit) })
        fun List<CandidateNodeReads>.at(index: Int, change: (List<CandidateRead>) -> List<CandidateRead>) =
            mapIndexed { i, node -> if (i == index) CandidateNodeReads(node.expressionPath, change(node.reads)) else node }
        fun direct(change: (CandidateRead) -> CandidateRead) =
            { nodes: List<CandidateNodeReads> -> nodes.at(2) { it.map(change) } }
        val cases = mapOf<String, (List<CandidateNodeReads>) -> List<CandidateNodeReads>>(
            "fremdes Attribut" to direct { it.copy(attributeId = "label") },
            "fremder Typ" to direct { it.copy(typeId = UNIT) },
            "fremde Kennung" to direct { it.copy(objectId = OTHER) },
            "andere Version" to direct { it.copy(version = 2) },
            "zwei Lesungen" to { nodes -> nodes.at(2) { it + it } },
            "keine Lesung" to { nodes -> nodes.at(2) { emptyList() } },
            "fremdes Attribut am zweiten Weg" to { nodes -> nodes.at(1) { listOf(it[0], it[1].copy(attributeId = "label")) } },
            "fehlender Knoten" to { nodes -> nodes.dropLast(1) },
            "doppelter Knoten" to { nodes -> nodes + nodes.last() },
        )
        fun prepared(): UUID {
            versions.clear()
            rows.clear()
            commands.clear()
            trace.clear()
            val id = first("label" to "0", "source" to "o")
            version(2, mapOf("label" to "0", "source" to "n"), p3)
            return id
        }
        for ((name, change) in cases) {
            val id = prepared()
            reported = { field, nodes -> if (field == "properties.label") change(nodes) else nodes }
            val choice = peek(id)
            assertEquals(ErrorCode.CAUSES_MISSING, assertThrows(BlfException::class.java, {
                checkNotNull(choice.recording).prepare(choice.gewaehlt, "$id:schreiben:0", false, emptyList())
            }, name).code, name)
            assertEquals(StepOutcome.FAILED, stepAssign(id), name)
            assertFalse("apply" in trace, name)
            assertEquals(2L to emptyList<OriginalStateEntry>(), versions.lastKey() to entries(id), name)
        }
        reported = { _, nodes -> nodes }
        val id = prepared()
        steps(id)
        assertEquals(1, entries(id).size)
    }

    /**
     * Läuft die erneute Auswertung in ihre Zeitgrenze, ist die Position offen und N wirkt.
     *
     * @spec SPEC-401 Nr. 4 a) (5) erneute Auswertung scheitert
     * @spec SPEC-401 Nr. 4 a) (5) O5
     */
    @Test
    fun `eine Zeitueberschreitung der erneuten Auswertung macht die Position offen`() {
        steps = process(update("schreiben", "label" to attr("source")), lesen)
        val id = first("label" to "0", "source" to "o")
        version(2, mapOf("label" to "0", "source" to "n"), p3)
        steps(id)
        recordedFailure = BlfException(ErrorCode.EVALUATION_TIMEOUT)
        stepAssign(id)
        assertEquals(ProcessKernel.RUNNING, instance(id).status)
        assertEquals(OriginalValue.Open, entries(id).last().value)
        assertEquals(TypedValue.Text("n"), latest().properties["gelesen"])
    }

    /**
     * Fehlt der gebundene Stand bei der erneuten Auswertung oder ist er nicht nachgewiesen, scheitert der Schritt mit
     * diesem Code als gezählter Versuch; die Position ist nicht offen, und nach dem Fehler wirkt der neue Versuch.
     *
     * @spec SPEC-401 Nr. 4 a) (5) gebundener Stand fehlt oder ist nicht nachgewiesen
     * @spec SPEC-457 Nr. 2
     */
    @Test
    fun `ein Fehler des gebundenen Stands macht die Position nicht offen`() {
        steps = process(update("schreiben", "label" to attr("source")), lesen)
        val failures = listOf(BlfException(ErrorCode.RULE_SNAPSHOT_UNAVAILABLE),
            RejectedRulePackageLoad(RejectedStand("p", "1", read.digest), ErrorCode.RULE_PACKAGE_INTEGRITY_FAILED))
        for (failure in failures) {
            versions.clear()
            rows.clear()
            commands.clear()
            appended.clear()
            val id = first("label" to "0", "source" to "o")
            version(2, mapOf("label" to "0", "source" to "n"), p3)
            steps(id)
            appended.clear()
            recordedFailure = failure
            assertEquals(failure.code, assertThrows(BlfException::class.java) { peek(id) }.code)
            assertEquals(StepOutcome.RETRY, stepAssign(id), failure.code.name)
            assertEquals(TypedValue.Integer(1), rows.getValue(id.toString()).fields["step_attempts"], failure.code.name)
            assertEquals(0, selections().size, failure.code.name)

            recordedFailure = null
            store(id, "next_run_at" to RecordValue.DateTime(now))
            assertEquals("o", onO(id, "gelesen"))
            steps(id)
        }
    }

    /**
     * Eine eigene Version ohne Eintrag, wie sie ein Kern ohne `originalState` hinterlässt, und ein Eintrag mit einer
     * Version nach der gesperrten lassen die Herkunft unbelegt.
     *
     * @spec SPEC-401 Nr. 4 a) (1), g)
     */
    @Test
    fun `eine eigene Version ohne Eintrag und ein Eintrag nach dem gesperrten Stand bleiben unbelegt`() {
        steps = process(update("schreiben", "label" to attr("source")), lesen)
        val id = first("label" to "0", "source" to "o")
        steps(id)
        val written = entries(id)
        storeEntries(id, emptyList())
        assertThrows(ProcessStandwahl.ProvenanceMissing::class.java) { peek(id) }
        storeEntries(id, written.map { it.copy(version = 9) })
        assertThrows(ProcessStandwahl.ProvenanceMissing::class.java) { peek(id) }
        storeEntries(id, written)
        assertEquals("o", onO(id, "gelesen"))
    }

    /**
     * Das Feld liest die geschriebene Position selbst und über einen Pfad zurück zum Objekt. Alle Auswertungen liegen
     * vor der Schreibung; der Eintrag nennt die Version, die der Befehl schrieb. Der nächste Schritt liest in eigener
     * Transaktion den neuen Stand.
     *
     * @spec SPEC-457 Nr. 5 a)
     * @spec SPEC-401 Nr. 4 a) (1) Auswertung vor der Schreibung
     */
    @Test
    fun `nach der Schreibung wertet der Schritt nichts mehr aus`() {
        steps = process(update("schreiben", "label" to call("concat", attr("label"), attr("label", "zurueck"))),
            update("lesen", "gelesen" to call("concat", attr("label"), attr("label", "zurueck"))))
        reached = mapOf("zurueck" to { listOf(latest()) })
        val id = first("label" to "a")
        version(2, mapOf("label" to "a", "notiz" to "n"), p3)
        steps(id)
        assertEquals(listOf("schreiben@1", "schreiben@2", "apply"), trace)
        assertEquals(listOf(entry(id, "schreiben", 3, OriginalValue.Version(3))), entries(id))

        val writing = evaluatedIn.map { it.first }.distinct().single()
        evaluatedIn.clear()
        steps(id)
        assertEquals("a+a+a+a", (latest().properties["gelesen"] as TypedValue.Text).value)
        assertFalse(evaluatedIn.any { it.first === writing })
        assertEquals(1, evaluatedIn.map { System.identityHashCode(it.first) }.distinct().size)
    }

    /**
     * Neue Instanz und Folgeinstanz beginnen mit leerer Liste. Eine Instanz ohne Liste bleibt nach ihrer Schreibung ohne
     * und liest O nach der bisherigen Regel.
     *
     * @spec SPEC-401 Nr. 4 a) (6)
     * @spec SPEC-124 originalState der Folgeinstanz
     */
    @Test
    fun `eine neue Instanz beginnt mit leerer Liste und eine ohne Liste bleibt ohne`() {
        steps = process(update("schreiben", "label" to attr("source")), lesen)
        val id = first("label" to "0", "source" to "o")
        assertEquals(emptyList<OriginalStateEntry>(), entries(id))
        version(2, mapOf("label" to "0", "source" to "n"), p2)
        steps(id)
        assertEquals(1, entries(id).size)
        assertEquals(emptyList<OriginalStateEntry>(), entries(followUps(id).single().instanceId))

        versions.clear()
        rows.clear()
        commands.clear()
        val old = first("label" to "0", "source" to "o")
        store(old, "original_state" to null)
        version(2, mapOf("label" to "0", "source" to "n"), p3)
        steps(old)
        assertEquals(null, instance(old).originalState)
        assertEquals("0", onO(old, "gelesen"))
        assertEquals(emptyList<RecordedFieldInputs>(), recordedInputs)
    }
}
