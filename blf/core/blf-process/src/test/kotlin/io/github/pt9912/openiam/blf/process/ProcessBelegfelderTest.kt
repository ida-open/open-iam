package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * `original_state`, `own_writes`, `start_revision` und `block_waits` am Prozesskern aus [StandwahlFixture]: Der Kern
 * legt allein `original_state` an und verlängert es um die Einträge eines `UPDATE_OBJECT`; sonst ändert er keines der
 * vier Felder und nennt sie in keiner Ausgabe.
 */
class ProcessBelegfelderTest : StandwahlFixture() {
    /**
     * Die Anlage schreibt `original_state` als leere Liste, der ausgeführte `UPDATE_OBJECT` seinen Eintrag, der
     * Regelschritt nichts. Die drei anderen Spalten schreibt keiner.
     *
     * @spec SPEC-401 Nr. 4 a) (6)
     * @spec SPEC-124
     */
    @Test
    fun `eine neue Instanz fuehrt auch nach einem UPDATE_OBJECT allein original_state`() {
        steps = WEGE_UPDATE
        version(1, mapOf("dept" to "berichte"), p1)

        val id = start(1, p1, correlation = "c-1")
        repeat(2) {
            assertEquals(setOf("original_state"), belegspalten(id))
            assertEquals(emptyList<OriginalStateEntry>(), instance(id).originalState)
            assertEquals(StepOutcome.STEPPED, stepAssign(id))
        }

        assertEquals(1, applied.size)
        assertEquals(setOf("original_state"), belegspalten(id))
        assertEquals(1, instance(id).originalState?.size)
        assertEquals("halt", instance(id).currentStep)
    }

    /**
     * Die Folgeinstanz entsteht mit leerem `original_state` und ohne die drei anderen Spalten, auch wenn ihre
     * Elterninstanz alle vier trägt.
     *
     * @spec SPEC-401 Nr. 4 a) (6)
     * @spec SPEC-124
     */
    @Test
    fun `eine Folgeinstanz uebernimmt keines der Belegfelder`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        stellen(id)
        version(2, mapOf("dept" to "berichte", "owner" to p3.identityId.toString()), p3)

        assertEquals(StepOutcome.STEPPED, stepAssign(id))

        val followUp = followUps(id).single()
        assertEquals(setOf("original_state"), belegspalten(followUp.instanceId))
        assertEquals(emptyList<OriginalStateEntry>(), followUp.originalState)
    }

    /**
     * Übernahme, Regelschritt, Wegwechsel und Beginn eines Warteschritts lassen die vier Felder der Instanz stehen; auch
     * die übernommene Instanz trägt sie. `UPDATE_OBJECT` hängt an `original_state` an und lässt den Bestand stehen.
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `Uebernahme und jeder Schritt lassen die Belegfelder stehen`() {
        steps = WEGE_UPDATE
        version(1, mapOf("dept" to "berichte"), p1)
        val id = start(1, p1, correlation = "c-1")
        stellen(id)

        val claimed = kernel.claim(tenant).single()
        assertEquals(BELEG, beleg(claimed))
        assertEquals(BELEG, beleg(instance(id)))
        assertEquals(StepOutcome.STEPPED, kernel.step(claimed))
        assertEquals("t_cmd" to BELEG, instance(id).currentStep to beleg(instance(id)))

        version(2, mapOf("dept" to "vertrieb"), p3)
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        assertEquals("o_cmd" to BELEG, instance(id).currentStep to beleg(instance(id)))
        assertEquals(1L, instance(id).pathChanges)
        assertEquals(StepOutcome.STEPPED, stepAssign(id))
        val entries = checkNotNull(instance(id).originalState)
        assertEquals(listOf("belegbefehl", "$id:o_cmd:1"), entries.map { it.commandId })
        val extended = listOf(entries) + BELEG.drop(1)
        assertEquals("halt" to STATE + entries.last(), instance(id).currentStep to entries)
        assertEquals(extended, beleg(instance(id)))

        assertEquals(emptyList<ProcessInstance>(), kernel.claim(tenant), "die Übernahme beginnt die Wartezeit")
        assertEquals(extended, beleg(instance(id)))
    }

    /**
     * Ein gescheiterter Versuch und der endgültige Fehlschlag lassen die vier Felder der Instanz stehen.
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `ein gescheiterter Schritt laesst die Belegfelder stehen`() {
        steps = WEGE_UPDATE
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        stellen(id)

        prepareFailure = IllegalStateException("eingespielt")
        stepAssign(id)
        assertEquals(ProcessKernel.RUNNING to BELEG, instance(id).status to beleg(instance(id)))

        rows[id.toString()] = Record(
            rows.getValue(id.toString()).fields + ("next_run_at" to RecordValue.DateTime(now)),
        )
        prepareFailure = CommandRejected("OWN_ADVANTAGE_REJECTED")
        stepAssign(id)
        assertEquals(ProcessKernel.FAILED to BELEG, instance(id).status to beleg(instance(id)))
    }

    /**
     * Das Ende ohne Versuch wegen einer ungültigen gespeicherten Urhebermenge lässt die vier Felder der Instanz stehen.
     *
     * @spec SPEC-124
     * @spec SPEC-454 Nr. 11
     */
    @Test
    fun `das Ende wegen ungueltiger Urhebermenge laesst die Belegfelder stehen`() {
        version(1, mapOf("dept" to "berichte"), p1)
        val id = started(1, p1)
        stellen(id)
        val row = rows.getValue(id.toString()).fields
        val broken = """[{"causes":{},"decisionId":"${UUID(0, 4)}","matched":true,"stepId":"check"}]"""
        rows[id.toString()] = Record(row + ("results" to RecordValue.Json(broken)))

        assertEquals(emptyList<ProcessInstance>(), kernel.claim(tenant))
        assertEquals(ProcessKernel.FAILED to BELEG, instance(id).status to beleg(instance(id)))
    }

    /**
     * Ein ausgeführter und ein endgültig gescheiterter Schritt an Instanzen mit allen vier Feldern: Weder der Kontext,
     * aus dem der Befehl seine Ereignisse bildet, noch ein Audit-Ereignis noch ein Logeintrag des Kerns nennt eines.
     *
     * @spec SPEC-124
     */
    @Test
    fun `Befehlskontext, Audit und Log eines Schritts nennen keines der Belegfelder`() {
        steps = WEGE_UPDATE
        version(1, mapOf("dept" to "berichte"), p1)
        val done = started(1, p1)
        stellen(done)
        version(2, mapOf("dept" to "berichte", "owner" to "anders"), p3)
        val lines = mutableListOf<String>()
        val logger = Logger.getLogger(ProcessKernel::class.java.name)
        val collector = object : java.util.logging.Handler() {
            override fun publish(record: LogRecord) { lines += record.message }
            override fun flush() = Unit
            override fun close() = Unit
        }
        logger.addHandler(collector)
        try {
            assertEquals(StepOutcome.STEPPED, stepAssign(done))
            val failed = start(1, p1, correlation = "c-2")
            assertEquals(StepOutcome.STEPPED, stepAssign(failed))
            stellen(failed)
            version(3, mapOf("dept" to "vertrieb"))
            stepAssign(failed)
            assertEquals(ProcessKernel.FAILED, instance(failed).status)
        } finally {
            logger.removeHandler(collector)
        }

        assertEquals(1, contexts.size)
        assertEquals(listOf("EXECUTED", "REJECTED"), selections().map { it.outcome })
        assertEquals(1, lines.size)
        for (output in contexts.map { it.toString() } + appended.map { it.toString() } + lines) {
            assertEquals(emptyList<String>(), KENNZEICHEN.filter { it in output }, output)
        }
    }

    /** Die Spalten der Belegfelder, die die Zeile von [id] nennt. */
    private fun belegspalten(id: UUID) = rows.getValue(id.toString()).fields.keys intersect SPALTEN.keys

    /** Stellt alle vier Felder an der Zeile von [id]. */
    private fun stellen(id: UUID) {
        rows[id.toString()] = Record(rows.getValue(id.toString()).fields + SPALTEN)
    }

    private fun beleg(instance: ProcessInstance) =
        listOf(instance.originalState, instance.ownWrites, instance.startRevision, instance.blockWaits)
}

private val STATE = listOf(OriginalStateEntry("belegbefehl", "belegposition", 4, OriginalValue.Open, Events.CAUSES))
private val WRITES = listOf(OwnWrite(ContributionSite(UUID(0, 1), attributeId = "belegstelle"), 770055))
private val BELEG = listOf(STATE, WRITES, 990077L, 880066L)

/** Namen und Inhalte, an denen eine Ausgabe der vier Felder erkennbar ist. */
private val KENNZEICHEN = listOf(
    "originalState", "ownWrites", "startRevision", "blockWaits", "original_state", "own_writes", "start_revision",
    "block_waits", "belegbefehl", "belegposition", "belegstelle", "770055", "990077", "880066",
)
private val SPALTEN = mapOf(
    "original_state" to ProcessEvidenceJson.encodeOriginalState(STATE),
    "own_writes" to ProcessEvidenceJson.encodeOwnWrites(WRITES),
    "start_revision" to TypedValue.Integer(990077),
    "block_waits" to TypedValue.Integer(880066),
)
