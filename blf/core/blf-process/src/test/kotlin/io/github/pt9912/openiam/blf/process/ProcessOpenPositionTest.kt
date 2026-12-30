package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditProcessSelection
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Echte Schritte am Prozesskern. [opened] gibt dem zweiten Befehl eine gespeicherte offene Position. */
internal class ProcessOpenPositionTest : OriginalStateFixture() {
    private val extra = """{"op":"result","stepId":"zusatz"}"""
    private val write = update("kopieren", "label" to attr("source"))
    private val identity get() = lit(subject.toString())
    private val roleText get() = lit(role.toString())

    /** @spec SPEC-401 Nr. 4 a) (5) O16 a): Der Gegenzweig endet direkt, ohne den fälligen Befehl zu erreichen. */
    @Test
    fun `das unmittelbare Ende des anderen Zweigs laesst das geaenderte Feld offen`() {
        steps = process(write, rule("frage"), branch("frage", "weiter", "END"),
            update("weiter", "kopie" to lit("abweichend")))
        conditions = mapOf("frage" to equal("label", "neu"))
        val id = opened()
        steps(id, 2)
        assertEquals(OriginalValue.Open, entries(id).last().value)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) O18 b): Auch eine je Weg verschiedene Identität des gemeinsamen Befehls zählt. */
    @Test
    fun `die Identitaet am gemeinsamen Ziel liest ein nur auf einem Weg vorhandenes Ergebnis`() {
        val no = """{"op":"literal","type":"BOOLEAN","value":false}"""
        val target = call("if", call("coalesce", extra, no), lit(OTHER.toString()), identity)
        steps = process(write, rule("frage"), branch("frage", "normal", "zusatz"),
            rule("zusatz"), assign("normal", target, roleText))
        conditions = mapOf("frage" to equal("label", "neu"))
        val id = opened()
        resultSteps = mapOf("identityId" to listOf("zusatz"))
        steps(id)
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertTrue(applied.isEmpty())
        assertEquals(id, followUps(id).single().followUpOf?.instanceId)
    }

    /** @spec SPEC-401 Nr. 4 a) (5), e): O10 a) Die Sperre des gelaufenen Ziels gilt auch bei offener Regel. */
    @Test
    fun `der gesperrte Rueckweg auf N endet ohne Folgeinstanz`() {
        steps = process(write, rule("frage"), branch("frage", "normal", "anders"),
            assign("normal", identity, roleText, next = "halt"), assign("anders", identity, roleText))
        conditions = mapOf("frage" to equal("label", "falsch"))
        val id = opened()
        steps(id)
        conditions = mapOf("frage" to equal("label", "neu"))
        val limit = ProcessInstance.BranchReturn("weg", "normal", 3)
        store(id, "branch_returns" to ProcessInstances.encodeBranchReturns(listOf(limit)))
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertTrue(followUps(id).isEmpty())
        assertTrue(applied.isEmpty())
    }

    /** @spec SPEC-401 Nr. 4 a) (5), f) O11 d): Ein schon angelegtes Kind behält seinen Schlüssel. */
    @Test
    fun `ein vorhandener Ausloeser bekommt keine zweite Folgeinstanz`() {
        steps = process(write, assign("vergeben", identity, attr("label")))
        val id = opened(true)
        val event = checkNotNull(versions.getValue(4).provenance?.objectEvent).eventId
        val child = UUID.randomUUID()
        rows[child.toString()] = Record(rows.getValue(id.toString()).fields + mapOf(
            "instance_id" to RecordValue.Uuid(child),
            "start_key" to TypedValue.Text(StartKey.followUp(id, event)),
            "status" to TypedValue.Text(ProcessKernel.COMPLETED),
            "follow_up_of" to ProcessInstances.encodeFollowUpOf(ProcessInstance.FollowUpOf(id, "vergeben")),
            "trigger_event_id" to RecordValue.Uuid(event),
            "trigger_object_version" to TypedValue.Integer(4),
        ))
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(child, followUps(id).single().instanceId)
        assertNull(selections().last().processSelection?.followUpInstanceId)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) O11 c): Auch der abgewiesene Entzug führt zur Folgeinstanz bei Betroffenheit. */
    @Test
    fun `die Vorbereitung des betroffenen Entzugs weist N ab und legt das Kind im Fehlerabschluss an`() {
        steps = process(write, assign("entzug", identity, attr("label"), "END_ASSIGNMENT"))
        val id = opened(true)
        blocked += "p3"
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertTrue(applied.isEmpty())
        assertEquals(followUps(id).single().instanceId, selections().last().processSelection?.followUpInstanceId)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) O1: Der gelöschte Knoten ist auch bei vorhandenem Ersatzwert offen. */
    @Test
    fun `der geloeschte Knoten gibt dem Ereignis keinen Ersatzwert`() {
        val unit = other(UUID(0, 7), 1, "name" to "zentrale")
        reached = mapOf("einheit" to { listOf(unit) })
        steps = process(update("pfad", "label" to
            call("coalesce", call("concat", attr("name", "einheit"), attr("source")), attr("source"))),
            update("weiter", "kopie" to attr("label")))
        val id = first("label" to "0", "source" to "alt")
        version(2, mapOf("label" to "0", "source" to "neu"), p3)
        steps(id)
        related.clear()
        reached = mapOf("einheit" to { emptyList() })
        steps(id)
        assertEquals(OriginalValue.Open, entries(id).last().value)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) O16 d), O18 c): Ein Ergebnis eines möglichen oder eines ausgeschlossenen Wegs. */
    @Test
    fun `das Ergebnis nur eines moeglichen Wegs ist offen und das eines ausgeschlossenen fehlt`() {
        for (possible in listOf(true, false)) {
            rows.clear()
            versions.clear()
            commands.clear()
            steps = process(write, rule("anfang"), rule("frage"), branch("frage", "weiter", "zusatz"),
                rule("zusatz"), update("weiter", "kopie" to call("coalesce", lit("wert"), call("toText", extra))))
            conditions = mapOf("anfang" to equal("label", "neu"),
                "frage" to if (possible) equal("label", "neu") else equal("source", "alt"))
            val id = opened()
            resultSteps = mapOf("properties.kopie" to listOf("zusatz"))
            steps(id, if (possible) 3 else 4)
            assertEquals(if (possible) OriginalValue.Open else OriginalValue.Version(latest().version),
                entries(id).last().value)
        }
    }

    private fun opened(added: Boolean = false, source: String = "neu"): UUID {
        val id = first("label" to "0", "source" to "alt")
        version(2, mapOf("label" to "0", "source" to source), p3)
        steps(id)
        storeEntries(id, entries(id).map { it.copy(value = OriginalValue.Open) })
        if (added) version(4, mapOf("label" to "zuletzt", "source" to "neu"), p3.copy(personId = subject))
        applied.clear()
        commands.clear()
        return id
    }

    /** @spec SPEC-401 Nr. 4 a) (5) O8: Der Entzug von N wirkt auch bei hinzugekommener Identität. */
    @Test
    fun `der Entzug des gesperrten Stands wirkt trotz offener Position`() {
        for (command in listOf("END_ASSIGNMENT", "DELETE_RELATION")) {
            rows.clear()
            versions.clear()
            steps = process(write, assign("entzug", identity, attr("label"), command))
            val id = opened(true)
            steps(id)
            assertEquals(TypedValue.Text("zuletzt"), applied.single().getValue("roleId"))
            assertEquals(ProcessDecisionBasis.Candidate.N, selections().last().processSelection?.candidate)
            assertTrue(followUps(id).isEmpty())
        }
    }

    /**
     * @spec SPEC-401 Nr. 4 a) (5) O9: Weder der gesperrte noch ein möglicher Befehl nennt die neue Identität.
     * @spec SPEC-123 FOREIGN_CHANGE
     */
    @Test
    fun `ein bekannter Empfaenger bleibt auch bei offenem Rollenfeld entscheidbar`() {
        steps = process(write, assign("erlaubt", identity, attr("label")))
        val id = opened()
        steps(id)
        assertEquals(TypedValue.Text("neu"), applied.single().getValue("roleId"))
        assertEquals(AuditProcessSelection.Reason.FOREIGN_CHANGE, selections().last().processSelection?.basisReason)
        assertTrue(followUps(id).isEmpty())
    }

    /**
     * @spec SPEC-401 Nr. 4 a) (5), f) O11: Fehlende Herkunft, Anlage im Fehlerabschluss
     * @spec SPEC-123 Kennung der Folgeinstanz allein am Commit der Anlage
     * @spec SPEC-124 followUpOf
     */
    @Test
    fun `der Fehlerabschluss schreibt die Folgeinstanz und ihr Audit`() {
        steps = process(write, assign("gesperrt", identity, attr("label")))
        val id = opened(true)
        val before = latest()
        completionLocks.clear()
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertEquals(ProcessKernel.FAILED, instance(id).status)
        assertEquals(before, latest())
        assertEquals(listOf("correlation:c-1", "correlation:c-4", "instance"), completionLocks.takeLast(3))
        assertTrue(applied.isEmpty())
        assertTrue(commands.isEmpty())
        val child = followUps(id).single()
        assertEquals(ProcessInstance.FollowUpOf(id, "gesperrt"), child.followUpOf)
        assertEquals(before.version, child.triggerObjectVersion)
        val audit = selections().last()
        assertEquals(AuditProcessSelection.Reason.PROVENANCE_MISSING, audit.processSelection?.basisReason)
        assertEquals(child.instanceId, audit.processSelection?.followUpInstanceId)
        assertEquals("REJECTED", audit.outcome)
        assertNull(audit.processSelection?.candidate)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) O10 b): Hinter der offenen Identität kann jede hinzugekommene stehen. */
    @Test
    fun `eine offene Identitaet zaehlt auch wenn N jemand anderen nennt`() {
        steps = process(write, assign("unklar", attr("label"), roleText))
        val id = opened()
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertTrue(applied.isEmpty())
        assertEquals(id, followUps(id).single().followUpOf?.instanceId)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) O11 c): Vorbereitung weist N ab und der Commit bleibt ohne Wirkung. */
    @Test
    fun `die Abweisung von N faellt nicht auf ein offenes O zurueck`() {
        steps = process(write, assign("vergeben", identity, attr("label")))
        val id = opened()
        blocked += "p3"
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertTrue(applied.isEmpty())
        assertTrue(commands.isEmpty())
        assertTrue(followUps(id).isEmpty())
    }

    /** @spec SPEC-401 Nr. 4 a) (5) O12: Die eigene Kopie übernimmt U, auch bei einer wirkungslosen Schreibung. */
    @Test
    fun `auch eine wirkungslose Kopie fuehrt den fremden Urheber allein fuer die Wahl`() {
        steps = process(write, assign("vergeben", lit(p3.identityId.toString()), attr("label")))
        for (prior in listOf("0", "neu")) {
            rows.clear()
            versions.clear()
            commands.clear()
            val id = first("source" to "alt", "label" to "0")
            version(2, mapOf("source" to "neu", "label" to "0"), p3)
            if (prior == "neu") version(3, mapOf("source" to "neu", "label" to prior), p1)
            steps(id)
            assertEquals(if (prior == "neu") causes(p3) else null, entries(id).single().adoptedCauses)
            steps(id)
            assertEquals(AuditProcessSelection.Reason.ADDED_IDENTITY, selections().last().processSelection?.basisReason)
            assertEquals(TypedValue.Text("alt"), applied.last().getValue("roleId"))
            assertEquals(causes(p1), prepared.last())
        }
    }

    /** @spec SPEC-401 Nr. 4 g) O17: Ein fehlender Eintrag erlaubt selbst den Entzug nicht. */
    @Test
    fun `fehlende Eigenbelege und unmoegliche Version gehen dem Entzug vor`() {
        steps = process(write, assign("entzug", identity, attr("label"), "END_ASSIGNMENT"))
        for (outside in listOf(true, false)) {
            rows.clear()
            versions.clear()
            val id = opened()
            storeEntries(id, if (outside) entries(id).map { it.copy(version = 99L) } else emptyList())
            assertEquals(StepOutcome.FAILED, stepAssign(id))
            assertTrue(applied.isEmpty())
            assertTrue(followUps(id).isEmpty())
        }
    }

    /** @spec SPEC-401 Nr. 4 a) (5) O9, O18: Beide Ziele zählen, auch hinter Timer und Ereignis. */
    @Test
    fun `der ungenommene Zweig erreicht die neue Identitaet hinter Timer und Ereignis`() {
        steps = process(write, rule("frage"), branch("frage", "normal", "warten"),
            assign("normal", identity, roleText, next = "halt"),
            """{"stepId":"warten","type":"WAIT_FOR_TIMER","durationSeconds":"60"}""",
            """{"stepId":"meldung","type":"EMIT_EVENT","eventType":"Gemeldet.v1"}""",
            assign("fremd", lit(p3.identityId.toString()), roleText))
        conditions = mapOf("frage" to equal("label", "neu"))
        val id = opened()
        steps(id)
        assertEquals("normal", instance(id).currentStep)
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertTrue(applied.isEmpty())
        assertEquals(id, followUps(id).single().followUpOf?.instanceId)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) O18: Das Zusammenlaufen vervielfacht keine Regelauswertung. */
    @Test
    fun `hinter wieder vereinigten Wegen wird jede Regel hoechstens einmal ausgewertet`() {
        val chain = (1..18).flatMap { i ->
            val to = if (i == 18) "vergeben" else "test${i + 1}"
            listOf(rule("test$i"), branch("test$i", "links$i", "rechts$i", "wahl$i"),
                rule("links$i", to), rule("rechts$i", to))
        }
        steps = process(write, *chain.toTypedArray(), assign("vergeben", identity, roleText))
        conditions = (1..18).associate { "test$it" to equal("label", "neu") }
        val id = opened()
        val point = instance(id).copy(currentStep = "vergeben")
        trace.clear()
        assertTrue(peek(id, point).open)
        val decisions = trace.filter { it.startsWith("links") || it.startsWith("rechts") }.filter { it.endsWith("@1") }
        assertEquals(36, decisions.distinct().size)
        assertEquals(36, decisions.size)
    }

    /** @spec SPEC-401 Nr. 4 a) (5) O16: Das Feld steht fest, wenn der nicht durchlaufene Weg denselben Wert trägt. */
    @Test
    fun `der unsichere Weg haelt einen auf O vorhandenen Wert und markiert die Abweichung offen`() {
        steps = process(write, rule("frage"), branch("frage", "weiter", "halt"),
            update("weiter", "gleich" to lit("alt"), "anders" to lit("neu")),
            update("danach", "kontrolle" to attr("anders")))
        conditions = mapOf("frage" to equal("label", "neu"))
        val id = first("label" to "0", "source" to "alt", "gleich" to "alt", "anders" to "0")
        version(2, mapOf("label" to "0", "source" to "neu", "gleich" to "x", "anders" to "0"), p3)
        steps(id)
        storeEntries(id, entries(id).map { it.copy(value = OriginalValue.Open) })
        steps(id, 2)
        val values = entries(id).associate { it.attributeId to it.value }
        assertEquals(OriginalValue.Version(latest().version), values["gleich"])
        assertEquals(TypedValue.Text("alt"), latest().properties["gleich"])
        assertEquals(OriginalValue.Open, values["anders"])
        steps(id)
        assertEquals(OriginalValue.Open, entries(id).last().value)
    }

    /** @spec SPEC-401 Nr. 4 a) (5), f) O11 b): Dem gesperrten Stand fehlt das Ereignis für den Auslöser. */
    @Test
    fun `kein erfundenes Ereignis bei einem fehlenden Ausloeser`() {
        steps = process(write, assign("vergeben", identity, attr("label")))
        val id = opened(true)
        val current = versions.getValue(4)
        versions[4] = current.copy(provenance = checkNotNull(current.provenance).copy(objectEvent = null))
        assertEquals(StepOutcome.FAILED, stepAssign(id))
        assertTrue(followUps(id).isEmpty())
        assertNull(selections().last().processSelection?.followUpInstanceId)
    }

    /** @spec SPEC-401 Nr. 4 a) (5), f) O11: Ein fehlgeschlagenes Audit hinterlässt weder Kind noch Statuswechsel. */
    @Test
    fun `scheitert die Auswahl im Audit bleibt auch die Folgeinstanz aus`() {
        steps = process(write, assign("vergeben", identity, attr("label")))
        val id = opened(true)
        selectionFailure = true
        assertThrows(RuntimeException::class.java) { stepAssign(id) }
        assertTrue(followUps(id).isEmpty())
        assertEquals(ProcessKernel.RUNNING, instance(id).status)
        assertTrue(applied.isEmpty())
    }

    /** @spec SPEC-401 Nr. 4 a) (5) O16 b): Ein offenes Ziel lässt die Herkunft des geschriebenen Werts offen. */
    @Test
    fun `ist die Objektkennung offen dann ist die Wirkung auf O offen`() {
        steps = process(write, update("offen", "ziel" to lit("text"), at = attr("label")))
        val id = first("label" to "0", "source" to "alt")
        version(2, mapOf("label" to "0", "source" to subject.toString()), p1)
        steps(id)
        storeEntries(id, entries(id).map { it.copy(value = OriginalValue.Open) })
        steps(id)
        assertEquals(OriginalValue.Open, entries(id).last().value)
    }
}
