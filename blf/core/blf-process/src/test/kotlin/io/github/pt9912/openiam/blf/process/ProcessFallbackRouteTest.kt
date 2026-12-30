package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.AuditProcessSelection.Reason
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CandidateStepInputs
import io.github.pt9912.openiam.blf.api.CandidateSubject
import io.github.pt9912.openiam.blf.api.CommandRejected
import io.github.pt9912.openiam.blf.api.CommandResult
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessCommandContext
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis
import io.github.pt9912.openiam.blf.api.StepRef
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.function.Executable

/** Die gesperrte Auswertung und die Ereignisgrundlage können auf verschiedenen Wegen zum selben Entzug führen. */
class ProcessFallbackRouteTest : OriginalStateFixture() {
    private val revoke = assign("entzug", lit("$subject"), lit("$role"), "END_ASSIGNMENT")
    private val source = "quelle"
    private val write = update("kopie", "ziel" to attr(source))
    private val collision = ErrorCode.UNIQUENESS_VIOLATED.name
    private var existing = true

    override fun rejection(type: String, context: ProcessCommandContext, identity: UUID) = null

    override fun outcomeOf(fields: Map<String, ObjectValue>) =
        if (!existing && "roleId" in fields) CommandResult.Outcome.NO_EFFECT else super.outcomeOf(fields)

    private fun command(vararg commands: String) {
        steps = commands.joinToString(",", "[", "]")
    }

    private fun <T> each(cases: List<T>, run: ProcessFallbackRouteTest.(T) -> Unit) =
        assertAll(cases.map { input -> Executable { ProcessFallbackRouteTest().run(input) } })

    private fun collide() {
        rejectFields = { ctx, _ -> if (ctx.stepId == "kopie") CommandRejected(collision) else null }
    }

    /**
     * R15d. O liest eine offene ausgelassene Position. Der nächste Befehl beendet eine vorhandene Zuweisung.
     * @spec SPEC-401 Nr. 4 k) (4), (5) und a) (5)
     * @spec SPEC-123 REVOKED_IN_DOUBT
     * @spec LH-FA-04
     * @spec LH-FA-50
     */
    @Test
    fun `hinter der offenen Regel zählt nur der bestehende Entzug`() = each(listOf("alt", "fehler", "fehlt")) { old ->
        val present = old != "fehlt"
        existing = present
        val unit = other(OTHER, 1, "name" to "a")
        reached = mapOf("einheit" to { listOf(unit) })
        val copy = update("kopie", "ziel" to call("concat", attr(source), attr("name", "einheit")))
        command(copy, rule("frage"), branch("frage", "entzug", "END"), revoke)
        conditions = mapOf("frage" to equal("ziel", "gesucht"))
        ruleCondition = call("eq", attr("ziel"), lit("gesucht"))
        val id = first(source to "frei", "ziel" to old)
        version(2, mapOf(source to "belegt", "ziel" to old), p3)
        collide()
        steps(id)
        assertTrue(entries(id).single().omitted)
        related.clear()
        if (present) {
            steps(id)
            assertTrue(applied.isEmpty())
            assertEquals("entzug", instance(id).currentStep)
            assertEquals(null, instance(id).results.single().decisionId)
            steps(id)
            assertEquals(ProcessKernel.COMPLETED, instance(id).status)
            assertEquals(0L, instance(id).stepAttempts)
            assertEquals(TypedValue.Text("$role"), applied.single()["roleId"])
            assertEquals(listOf(Reason.REVOKED_IN_DOUBT, Reason.REVOKED_IN_DOUBT),
                selections().drop(1).map { checkNotNull(it.processSelection).basisReason })
        } else {
            assertEquals(StepOutcome.FAILED, stepAssign(id))
            assertTrue(applied.isEmpty())
            assertEquals(Reason.PROVENANCE_MISSING, selections().last().processSelection?.basisReason)
        }
    }

    /**
     * Z4 und Z7. Am zweiten Befehl fehlt die ausgelassene Pflichtangabe. Sein Ziel ist END.
     * @spec SPEC-401 Nr. 4 k) (5)
     * @spec SPEC-123 rejectedCode
     * @spec LH-FA-04
     */
    @Test
    fun `bei fehlender ausgelassener Angabe bleibt auch der Fehlercode aus`() {
        val give = assign("dritte", lit("$otherRole"), attr("ziel"), next = "END")
        command(write, rule("frage"), branch("frage", "dritte", "entzug"), give, revoke)
        conditions = mapOf("frage" to equal("aktion", "ja"))
        ruleCondition = call("eq", attr("aktion"), lit("ja"))
        val id = first(source to "$otherRole", "aktion" to "ja")
        version(2, mapOf(source to "$role", "aktion" to "ja"), p3)
        collide()
        steps(id, 3)
        assertEquals(ProcessKernel.COMPLETED, instance(id).status)
        assertTrue(applied.isEmpty())
        val skipped = checkNotNull(selections().last().processSelection)
        assertEquals(Reason.REJECTED_FALLBACK, skipped.basisReason)
        assertTrue(skipped.omitted)
        assertEquals(null, skipped.rejectedCode)
    }

    /**
     * Z1 und R11. Ob der Entzug hinter dem Warten nötig wird, steht beim Wechsel noch nicht fest.
     * @spec SPEC-401 Nr. 4 k) (1), (7)
     * @spec LH-FA-04
     * @spec LH-FA-50
     */
    @Test
    fun `die Vorschau nach dem Wegwechsel schließt den Entzug hinter dem Warten nicht aus`() {
        val timer = """{"stepId":"pause","type":"WAIT_FOR_TIMER","durationSeconds":"60"}"""
        command(rule("frage"), branch("frage", "kopie", "pause"),
            update("kopie", "ziel" to attr(source), next = "END"), timer, rule("zusatz"),
            branch("zusatz", "entzug", "END", "mehr"), revoke)
        conditions = listOf("frage", "zusatz").associateWith { equal(source, "neu") }
        ruleCondition = call("eq", attr(source), lit("neu"))
        val id = first(source to "alt")
        version(2, mapOf(source to "neu"), p3)
        steps(id)
        assertEquals("kopie", instance(id).currentStep)
        collide()
        steps(id)
        assertEquals("pause", instance(id).currentStep)
        assertTrue(instance(id).branchReturns.single().afterRejection)
        assertEquals(0L, instance(id).stepAttempts)
        assertEquals(collision, selections().single().processSelection?.rejectedCode)
        assertTrue(applied.isEmpty())
    }

    /**
     * Z1 und R11. Die Regel hinter dem neuen Warteziel ist noch nicht fällig.
     * @spec SPEC-401 Nr. 4 c), e), k) (1), (7)
     * @spec LH-FA-04
     */
    @Test
    fun `hinter dem neuen Warteziel bleibt die Regel bis zur Fortsetzung unangetastet`() =
        each(listOf("0", "1", "2")) { divisor ->
            val timer = """{"stepId":"pause","type":"WAIT_FOR_TIMER","durationSeconds":"60"}"""
            val extra = """{"stepId":"zusatz","type":"EVALUATE_RULE","ruleId":"extra"}"""
            command(rule("frage"), branch("frage", "kopie", "pause"),
                update("kopie", "ziel" to attr(source), next = "END"), timer, extra,
                branch("zusatz", "entzug", "END", "mehr"), revoke)
            conditions = mapOf("frage" to equal(source, "neu"), "zusatz" to equal("teiler", "1"))
            ruleCondition = call("eq", attr(source), lit("neu"))
            extraCondition = call("eq", attr("teiler"), lit("1"))
            val id = first(source to "alt", "teiler" to divisor)
            version(2, mapOf(source to "neu", "teiler" to divisor), p3)
            steps(id)
            assertEquals("kopie", instance(id).currentStep)
            collide()
            steps(id)
            assertEquals("pause", instance(id).currentStep)
            assertTrue(instance(id).branchReturns.single().afterRejection)
            assertEquals(0L, instance(id).stepAttempts)
            assertEquals(collision, selections().single().processSelection?.rejectedCode)
            assertTrue(applied.isEmpty())
            assertTrue(trace.none { it.startsWith("zusatz@") })
        }

    /**
     * Z4 und Z7. Die frühere Lesung im Entzug ist weder Eingabe noch Weiche der letzten Regel.
     * @spec SPEC-401 Nr. 4 k) (1), (4), (5)
     * @spec SPEC-123 Auswahl beim Weiterlaufen
     * @spec LH-FA-04
     */
    @Test
    fun `die letzte Regel liest nur den eigenen Teiler und kein früheres Befehlsfeld`() =
        each(listOf(true, false)) { later ->
            val end = assign("nehmen", lit("$subject"), attr("ziel"), "END_ASSIGNMENT")
            if (later) command(write, end, rule("zusatz"), revoke) else command(write, end, rule("zusatz"))
            conditions = mapOf("zusatz" to equal("teiler", "1"))
            ruleCondition = call("eq", attr("teiler"), lit("1"))
            val id = first(source to "$otherRole", "teiler" to "1")
            version(2, mapOf(source to "$role", "teiler" to "0"), p3)
            collide()
            steps(id, 2)
            assertEquals(TypedValue.Text("$otherRole"), applied.single()["roleId"])
            assertEquals("zusatz", instance(id).currentStep)
            assertEquals(null, selections().last().processSelection?.rejectedCode)
            val before = selections().size
            if (later) {
                steps(id)
                assertEquals("entzug", instance(id).currentStep)
                assertEquals(0L, instance(id).stepAttempts)
                assertEquals(before + 1, selections().size)
                assertEquals(ErrorCode.EVALUATION_ERROR.name, selections().last().processSelection?.rejectedCode)
            } else {
                assertEquals(StepOutcome.RETRY, stepAssign(id))
                assertEquals(1L, instance(id).stepAttempts)
                assertEquals(before, selections().size)
            }
        }

    /**
     * Z4 und Z7. Die gelaufene Weiche liest die ausgelassene Angabe und bestimmt den Weg zur letzten Regel.
     * @spec SPEC-401 Nr. 4 k) (4), (5)
     * @spec SPEC-123 Auswahl beim Weiterlaufen
     * @spec LH-FA-04
     */
    @Test
    fun `die Eingabe der Weiche zählt beim Fehler der folgenden Regel`() {
        val extra = """{"stepId":"zusatz","type":"EVALUATE_RULE","ruleId":"extra","next":"END"}"""
        command(write, rule("frage"), branch("frage", "zusatz", "entzug"), extra, revoke)
        conditions = mapOf("frage" to equal("ziel", "ja"), "zusatz" to equal("teiler", "1"))
        ruleCondition = call("eq", attr("ziel"), lit("ja"))
        extraCondition = call("eq", attr("teiler"), lit("1"))
        val id = first(source to "ja", "ziel" to "nein", "teiler" to "1")
        version(2, mapOf(source to "neu", "ziel" to "nein", "teiler" to "0"), p3)
        collide()
        steps(id, 2)
        assertEquals("zusatz", instance(id).currentStep)
        steps(id)
        assertEquals(ProcessKernel.COMPLETED, instance(id).status)
        assertEquals(0L, instance(id).stepAttempts)
        val selection = checkNotNull(selections().last().processSelection)
        assertEquals("zusatz", selection.stepId)
        assertEquals(Reason.REJECTED_FALLBACK, selection.basisReason)
        assertEquals(null, selection.rejectedCode)
        assertTrue(applied.isEmpty())
    }

    /**
     * Z4 und Z7. Die Weiche zählt auch bei erfolgreicher Folgeauswertung bis zur Fremdnennung ihrer Eingabe.
     * @spec SPEC-401 Nr. 4 k) (4), (5)
     * @spec SPEC-123 Auswahl beim Weiterlaufen
     * @spec LH-FA-04
     */
    @Test
    fun `die Eingabe der Weiche zählt auch beim Erfolg der folgenden Regel`() =
        each(listOf("ohne", "notiz", "ziel")) { change ->
            val extra = """{"stepId":"zusatz","type":"EVALUATE_RULE","ruleId":"extra"}"""
            command(write, rule("frage"), branch("frage", "zusatz", "entzug"), extra,
                branch("zusatz", "entzug", "END", "mehr"), revoke)
            conditions = mapOf("frage" to equal("ziel", "ja"), "zusatz" to equal("teiler", "1"))
            ruleCondition = call("eq", attr("ziel"), lit("ja"))
            extraCondition = call("eq", attr("teiler"), lit("1"))
            val id = first(source to "ja", "ziel" to "nein", "teiler" to "1")
            val locked = mapOf(source to "neu", "ziel" to "nein", "teiler" to "2")
            version(2, locked, p3)
            collide()
            steps(id, 2)
            assertEquals("zusatz", instance(id).currentStep)
            assertTrue(entries(id).single().omitted)
            val before = selections().size
            if (change != "ohne") version(3, locked + (change to "ja"), p3)
            steps(id)
            val result = instance(id).results.single { it.stepId == "zusatz" }
            assertEquals(change != "ziel", result.matched)
            checkNotNull(result.decisionId)
            assertEquals(0L, instance(id).stepAttempts)
            assertTrue(applied.isEmpty())
            if (change == "ziel") {
                assertEquals(before, selections().size)
            } else {
                val selected = checkNotNull(selections().drop(before).single().processSelection)
                assertEquals("zusatz", selected.stepId)
                assertEquals(ProcessDecisionBasis.Candidate.O, selected.candidate)
                assertEquals(ProcessDecisionBasis.Candidate.O, result.processBasis?.candidate)
                assertEquals(Reason.REJECTED_FALLBACK, selected.basisReason)
                assertEquals(null, selected.rejectedCode)
                assertEquals("entzug", instance(id).currentStep)
                steps(id)
                assertEquals(TypedValue.Text("$role"), applied.single()["roleId"])
            }
            assertEquals(ProcessKernel.COMPLETED, instance(id).status)
        }

    /**
     * Z4 und Z7. Eine abgeschlossene Wirkung bestimmt den Weg zur erfolgreichen letzten Regel nicht.
     * @spec SPEC-401 Nr. 4 k) (4), (5)
     * @spec SPEC-123 Auswahl beim Weiterlaufen
     * @spec LH-FA-04
     */
    @Test
    fun `der frühere Entzug sperrt die andere Eingabe der erfolgreichen Regel nicht`() {
        val end = assign("nehmen", lit("$subject"), attr("ziel"), "END_ASSIGNMENT")
        command(write, end, rule("zusatz"), branch("zusatz", "entzug", "END"), revoke)
        conditions = mapOf("zusatz" to equal("teiler", "1"))
        ruleCondition = call("eq", attr("teiler"), lit("1"))
        val id = first(source to "$otherRole", "teiler" to "1")
        version(2, mapOf(source to "$role", "teiler" to "2"), p3)
        collide()
        steps(id, 2)
        assertEquals(TypedValue.Text("$otherRole"), applied.single()["roleId"])
        assertEquals("zusatz", instance(id).currentStep)
        val before = selections().size
        steps(id)
        assertEquals(ProcessKernel.COMPLETED, instance(id).status)
        assertEquals(false, instance(id).results.single { it.stepId == "zusatz" }.matched)
        assertEquals(0L, instance(id).stepAttempts)
        assertEquals(before, selections().size)
        assertEquals(1, applied.size)
    }

    /**
     * Z1 und R11. Die Nachprüfung einer Eigenschreibung endet wie die Wahl vor einer ausstehenden Wirkung.
     * @spec SPEC-401 Nr. 4 a) (6), c), k) (1)
     * @spec LH-FA-04
     */
    @Test
    fun `der Beleg der Kopie greift der Regel hinter dem Timer nicht vor`() =
        each(listOf(false to false, false to true, true to false, true to true)) { (withList, onO) ->
            val timer = """{"stepId":"pause","type":"WAIT_FOR_TIMER","durationSeconds":"60"}"""
            val extra = """{"stepId":"zusatz","type":"EVALUATE_RULE","ruleId":"extra"}"""
            command(rule("frage"), branch("frage", "kopie", "pause"),
                update("kopie", "ziel" to attr(source), next = "entzug"), timer, extra,
                branch("zusatz", "entzug", "END", "mehr"), revoke)
            conditions = mapOf("frage" to equal(source, "neu"), "zusatz" to equal("teiler", "1"))
            ruleCondition = call("eq", attr(source), lit("neu"))
            extraCondition = call("eq", attr("teiler"), lit("1"))
            val id = first(source to if (onO) "neu" else "alt", "teiler" to "0")
            if (!withList) store(id, "original_state" to null)
            if (onO) {
                steps(id)
                version(2, mapOf(source to "alt", "teiler" to "0"), p2)
            } else {
                version(2, mapOf(source to "neu", "teiler" to "0"), p3)
                steps(id)
            }
            assertEquals("kopie", instance(id).currentStep)
            steps(id)
            assertEquals("entzug", instance(id).currentStep)
            assertEquals(TypedValue.Text("neu"), versions.getValue(3).instance.properties["ziel"])
            assertEquals("kopie", versions.getValue(3).provenance?.processWrite?.stepId)
            if (onO) version(4, mapOf(source to "neu", "ziel" to "neu", "teiler" to "0"), p3)
            steps(id)
            assertEquals(ProcessKernel.COMPLETED, instance(id).status)
            assertEquals(0L, instance(id).stepAttempts)
            assertEquals(2, applied.size)
            assertEquals(TypedValue.Text("$role"), applied.last()["roleId"])
            assertTrue(trace.none { it.startsWith("zusatz@") })
        }

    /** Das gestellte Regelwerk kann bei der offenen Lesung oder am Teiler der Zusatzregel scheitern. */
    override fun candidateInputs(
        step: StepRef, candidate: CandidateSubject, results: Map<String, Boolean>,
    ): CandidateStepInputs {
        if (step.stepId == "frage" && candidate.instance.properties["ziel"] == TypedValue.Text("fehler")) {
            throw BlfException(ErrorCode.EVALUATION_ERROR)
        }
        if (step.stepId == "zusatz" && candidate.instance.properties["teiler"] == TypedValue.Text("0")) {
            throw BlfException(ErrorCode.EVALUATION_ERROR)
        }
        return super.candidateInputs(step, candidate, results)
    }

    /**
     * Z3. U hat nur den Teiler geändert. Erst danach nimmt N den Weg mit der Zusatzregel.
     * @spec SPEC-401 Nr. 4 k) (3)
     * @spec LH-FA-50
     */
    @Test
    fun `der Urheber der auf N gescheiterten Zusatzregel zählt auch ohne Lesebeleg`() =
        each(listOf(true, false)) { visit ->
            val additional = """{"stepId":"zusatz","type":"EVALUATE_RULE","ruleId":"extra","next":"entzug"}"""
            command(rule("frage"), branch("frage", "zusatz", "entzug"), additional, revoke)
            conditions = mapOf("frage" to equal("weg", "neu"), "zusatz" to equal("teiler", "1"))
            ruleCondition = call("eq", attr("weg"), lit("neu"))
            extraCondition = call("eq", attr("teiler"), lit("1"))
            val id = first("weg" to "alt", "teiler" to "1")
            steps(id)
            assertEquals("entzug", instance(id).currentStep)
            version(2, mapOf("weg" to "alt", "teiler" to "0"), p2)
            if (visit) version(3, mapOf("weg" to "neu", "teiler" to "0"), p3)
            rejectFields = { ctx, _ ->
                if (p2 in ctx.causes.actors) CommandRejected(ErrorCode.OWN_ADVANTAGE_REJECTED.name) else null
            }
            if (visit) {
                assertEquals(StepOutcome.RETRY, stepAssign(id))
                assertEquals(causes(p1, p2, p3), contexts.single().causes)
                assertEquals(1L, instance(id).stepAttempts)
                assertTrue(applied.isEmpty())
            } else {
                steps(id)
                assertEquals(ProcessKernel.COMPLETED, instance(id).status)
                assertEquals(causes(p1), contexts.single().causes)
                assertEquals(TypedValue.Text("$role"), applied.single()["roleId"])
            }
        }

    /**
     * Z3 und R16c. Eine eigene Schreibung mit einem festen Wert folgt auf die Fremdänderung von U.
     * @spec SPEC-401 Nr. 4 k) (3)
     * @spec SPEC-124 adoptedCauses
     * @spec LH-FA-50
     */
    @Test
    fun `nach einem eigenen Literal zählt bei gescheitertem N die frühere Fremdänderung weiterhin`() =
        each(listOf(true, false)) { end ->
            val initial = update("fest", "q" to lit("$otherRole"))
            if (end) command(initial, assign("entzug", attr("p"), attr("q"), "END_ASSIGNMENT"))
            else command(initial, update("beide", "ziel" to call("concat", attr("p"), attr("q"))), revoke)
            val id = first("q" to "alt", "p" to "$role")
            version(2, mapOf("q" to "fremd", "p" to "$role"), p2)
            steps(id)
            assertEquals(TypedValue.Text("$otherRole"), latest().properties["q"])
            version(4, mapOf("q" to "$otherRole"), p3)
            if (end) {
                rejectFields = { ctx, _ ->
                    if (p2 in ctx.causes.actors) CommandRejected(ErrorCode.OWN_ADVANTAGE_REJECTED.name) else null
                }
                assertEquals(StepOutcome.RETRY, stepAssign(id))
                assertEquals(causes(p1, p2, p3), contexts.last().causes)
                assertEquals(1, applied.size)
            } else {
                steps(id)
                val entry = entries(id).last()
                assertTrue(entry.omitted)
                assertEquals(causes(p2, p3), entry.adoptedCauses)
                assertEquals(1, applied.size)
                steps(id)
                assertEquals(ProcessKernel.COMPLETED, instance(id).status)
            }
        }
}
