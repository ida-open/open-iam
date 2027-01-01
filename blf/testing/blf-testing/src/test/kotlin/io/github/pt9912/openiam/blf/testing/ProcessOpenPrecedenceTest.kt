package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditProcessSelection.Reason
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ProcessDecisionBasis.Candidate
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.engine.EngineLimits
import io.github.pt9912.openiam.blf.testing.ProcessPseudonymKernelWorld.State
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Kern und Auswertung, wenn der fällige Befehl oder die Regel davor auf O eine offene Position liest und ein anderer
 * Ausdruck desselben Schritts auf O für sich scheitert. Auf N scheitert keiner.
 */
internal class ProcessOpenPrecedenceTest {
    /** [condition] ist auf N wahr und scheitert auf O an [event], dem Wert von `wert` in der Ereignisversion. */
    private class Failing(
        val name: String, val condition: String, val event: ObjectValue, val limits: EngineLimits = EngineLimits(),
    )

    /** Die Uhr der Auswertung läuft in ihr nur, solange es wahr ist. */
    private var late = false
    private var nanos = 0L
    private val same = call("eq", attr("wert"), text(NEW))
    private val failing = listOf(
        Failing("Aufwand", same, TypedValue.Text("x".repeat(5_000)), EngineLimits(maxValueBytes = 4_000)),
        Failing("Zeit", same, TypedValue.Text(OLD), EngineLimits(maxDuration = 1, nanoTime = {
            if (late) nanos += 10_000_000
            nanos
        })),
        Failing("Fehler", call("ge", call("toNumber", attr("wert")), call("toNumber", text(NEW))), TypedValue.Text(OLD)),
        Failing("unbestimmt", same, UndeterminedValue),
    )

    /** Beide Ausdrücke in beiden Reihenfolgen. */
    private fun orders(open: String, failing: String) = listOf(open to failing, failing to open)

    /** Der Auftrag steht vor der Wahl an [late], dem Schritt, der auf O scheitert; mit [open] ist `note` auf O offen. */
    private fun chosen(case: Failing, step: String, open: Boolean, condition: String, end: String, keep: String) =
        ProcessPseudonymKernelWorld("secret", original = OriginalPseudonymProcess(
            Pseudonymization.DETERMINISTIC, OLD, OLD, content(if (open) COMPARED else text(OLD), condition, end, keep),
            limits = case.limits, onEvent = mapOf("wert" to case.event),
        )).apply {
            late = false
            order(OLD)
            contribute("wert", U)
            foreign(NEW)
            assertEquals("frage", advance().step, case.name)
            beforeProtection = true
            beforeCandidate = { id, version -> late = id == step && version == 1L }
        }

    private fun ProcessPseudonymKernelWorld.ends(name: String) {
        assertEquals("COMPLETED", advance().status, name)
        assertEquals(1, ended, name)
        assertTrue(endedBy.last().actors.any { it.principalId == U.principalId }, "$name: ${endedBy.last()}")
        assertEquals(0L, state().attempts, name)
    }

    /**
     * Der Entzug wählt N; die Regel des Wegs bzw. ein Feld des Entzugs liest die offene Position.
     *
     * @spec SPEC-401 Nr. 4 a) (5) Vorrang der offenen Position, erster Ausgang
     * @spec SPEC-457 Nr. 2
     */
    @Test
    fun `der Entzug auf N wirkt trotz eines Fehlers neben der offenen Position`() {
        for (case in failing) {
            for ((first, second) in orders(call("ne", attr("note"), text("zz")), case.condition)) {
                chosen(case, "frage", true, call("and", first, second), end(), KEEP).apply {
                    assertEquals(State("beenden", "RUNNING", 0), advance(), case.name)
                    ends("Regel, ${case.name}")
                }
            }
            for ((first, second) in orders(call("eq", attr("note"), text("zz")), case.condition)) {
                chosen(case, "beenden", true, TRUE, end(first, second), KEEP).apply {
                    assertEquals(State("beenden", "RUNNING", 0), advance(), case.name)
                    ends("Feld, ${case.name}")
                }
            }
        }
    }

    /**
     * N schreibt, allein O führt möglicherweise zum Entzug.
     *
     * @spec SPEC-401 Nr. 4 a) (5) Vorrang der offenen Position, Entzug im Zweifel
     */
    @Test
    fun `der Entzug im Zweifel wirkt trotz eines Fehlers neben der offenen Position`() {
        val open = call("eq", attr("note"), text("zz"))
        for (case in failing) {
            val rules = orders(open, case.condition).map { (first, second) ->
                Triple("frage", call("and", first, second), KEEP)
            }
            val fields = orders(call("if", open, attr("target"), attr("target")), call("if", case.condition, attr("target"), attr("target")))
                .map { (first, second) -> Triple("behalten", open, keep(first, call("if", call("eq", second, second), text("a"), text("b")))) }
            for ((step, condition, keep) in rules + fields) chosen(case, step, true, condition, end(), keep).apply {
                assertEquals("behalten", advance().step, case.name)
                assertEquals(State("beenden", "RUNNING", 0), advance(), "$step, ${case.name}")
                assertEquals(Reason.REVOKED_IN_DOUBT to Candidate.O, selections().last())
                ends("$step, ${case.name}")
            }
        }
    }

    /** @spec SPEC-457 Nr. 2 Ohne offene Position scheitert der Versuch */
    @Test
    fun `ohne offene Position zaehlt derselbe Fehler als Versuch`() {
        for (case in failing) {
            val rule = call("and", call("ne", attr("note"), text("zz")), case.condition)
            val field = end(call("eq", attr("note"), text("zz")), case.condition)
            for ((step, condition, end) in listOf(Triple("frage", rule, end()), Triple("beenden", TRUE, field))) {
                chosen(case, step, false, condition, end, KEEP).apply {
                    assertEquals("beenden", advance().step, case.name)
                    assertEquals(State("beenden", "RUNNING", 1), advance(), "$step, ${case.name}")
                    assertEquals(0, ended, case.name)
                }
            }
        }
    }

    private companion object {
        const val OLD = "ereignis"
        const val NEW = "42"
        val U = ActorRecord("iss", "person-u")

        fun attr(name: String, path: Boolean = false) =
            """{"op":"attr","source":"resource","name":"$name"${if (path) ""","path":["partner"]""" else ""}}"""
        fun text(value: String) = """{"op":"literal","type":"TEXT","value":"$value"}"""
        fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString(",")}]}"""
        val TRUE = call("eq", text("a"), text("a"))

        /** Auf O sind die Eingaben des Vergleichs nicht lesbar, und `note` bleibt offen. */
        val COMPARED = call("if", call("eq", attr("secret"), attr("secret", true)), attr("wert"), text("andere"))
        private const val ROLE = """{"op":"literal","type":"UUID","value":"00000000-0000-0000-0000-000000000022"}"""

        /** Der Entzug; seine beiden Felder lesen je eine der Bedingungen, ohne dass sie den Wert ändern. */
        fun end(first: String = TRUE, second: String = TRUE) =
            """{"stepId":"beenden","type":"APPLY_COMMAND","commandType":"END_ASSIGNMENT","next":"END","fields":{
               "identityId":${call("if", first, attr("target"), attr("target"))},"roleId":${call("if", second, ROLE, ROLE)}}}"""

        fun keep(objectId: String, title: String) =
            """{"stepId":"behalten","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
               "typeId":${text("account")},"objectId":$objectId,"properties":{"title":$title}}}"""
        val KEEP = keep(attr("target"), text("bleibt"))

        fun content(note: String, condition: String, end: String, keep: String) =
            """{"formatVersion":"1","packageId":"pflege","version":"1","schemaRefs":["account","auftrag"],
               "rules":[{"ruleId":"test","typeId":"auftrag","when":$condition,
                 "effect":{"kind":"DECIDE","decision":"JA","explanation":"ok"}}],
               "processes":[{"id":"pflegen",
                 "trigger":{"eventType":"ObjectChanged.v2","typeId":"auftrag","change":"CREATED"},
                 "steps":[{"stepId":"kopieren","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                     "typeId":${text("auftrag")},"objectId":${attr("\$id")},"properties":{"note":$note}}},
                   {"stepId":"frage","type":"EVALUATE_RULE","ruleId":"test"},
                   {"stepId":"weg","type":"BRANCH","on":"frage","then":"beenden","otherwise":"behalten"},
                   $end,$keep]}]}"""
    }
}
