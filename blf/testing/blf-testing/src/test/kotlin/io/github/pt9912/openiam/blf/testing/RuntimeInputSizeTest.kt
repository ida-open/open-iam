package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.engine.EngineLimits
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class RuntimeInputSizeTest : RuleRuntimeFixture() {
    init {
        limits = EngineLimits(maxInputBytes = 128)
        failure = { q -> PolicyDecision(PolicyDecision.Outcome.HIDE).takeIf { q.resource.attributeId == "blank" } }
    }

    /**
     * @spec SPEC-456 Nr. 6 a) und b) Größe allein der gelesenen Werte am Ausgangsobjekt
     * @spec SPEC-043 a) und b) Text und Boolean
     * @spec LH-QA-07 Keine Aussage über die Belegung einer verborgenen Position
     */
    @Test
    fun `das verborgene Nebenfeld ändert die Eingabegröße am Ausgangsobjekt nicht`() = boundary(false)

    /**
     * @spec SPEC-456 Nr. 6 a) und b) das Recht am Pfadziel gilt auch für fehlende Werte
     * @spec SPEC-186 Nr. 3 jeder erreichte Weg
     * @spec LH-QA-07 Keine Aussage über die Belegung einer verborgenen Position
     */
    @Test
    fun `das verborgene Nebenfeld ändert die Eingabegröße am Pfadziel nicht`() = boundary(true)

    private fun boundary(related: Boolean) {
        val path = if (related) arrayOf("peer") else emptyArray()
        val code = call("exists", attr("code", *path))
        val hidden = call("exists", attr("blank", *path))
        install(rule("check", deny, code), rule("decide", decide, code))
        val targets = listOf(null, no(), yes()).flatMapIndexed { index, blank ->
            listOf(128, 129).map { size ->
                val key = 10L * index + size
                val field = blank?.let { listOf("blank" to it) }.orEmpty()
                val value = TypedValue.Text(('a' + index).toString().repeat(size))
                val target = seed("article", key, "code" to value, *field.toTypedArray())
                val root = if (!related) target else seed("article", key + 100, "blank" to yes()).also {
                    link("peer", it, target, key)
                }
                checkReading(root.id, size)
                root.id
            }
        }
        val both = call("and", code, hidden)
        install(rule("check", deny, both), rule("decide", decide, both), version = "2")
        for (root in targets) {
            checkBoth(ErrorCode.ACCESS_DENIED, validation = input.copy(objectId = root),
                evaluation = query.copy(objectId = root))
            failed(ErrorCode.ACCESS_DENIED) { runtime.evaluate(allowed, query.copy(objectId = root, simulate = true)) }
        }
    }

    private fun checkReading(id: UUID, size: Int) {
        val validation = input.copy(objectId = id)
        val evaluation = query.copy(objectId = id)
        if (size == 128) {
            assertEquals(listOf(denied("pack", "check")), runtime.validate(allowed, validation).rejections)
            for (request in listOf(evaluation, evaluation.copy(simulate = true))) {
                val trace = runtime.evaluate(allowed, request).trace
                assertEquals(listOf("decide"), trace.matchedRuleIds)
                assertFalse(trace.persisted)
            }
        } else {
            checkBoth(ErrorCode.EVALUATION_BUDGET_EXCEEDED, validation = validation, evaluation = evaluation)
            failed(ErrorCode.EVALUATION_BUDGET_EXCEEDED) { runtime.evaluate(allowed, evaluation.copy(simulate = true)) }
        }
    }

    /**
     * @spec SPEC-238 Nr. 3 e) gleiches Abfrageaudit mit und ohne verborgenes Nebenfeld
     * @spec SPEC-456 Nr. 6 c) der Vergleich zählt nur seine Eingaben
     */
    @Test
    fun `das Audit einer Abfrage an der Grenze verrät kein Nebenfeld am Ziel`() {
        val condition = call("and", call("exists", attr("code", "peer")), call("eq", attr("secret"), attr("secret")))
        install(rule("check", deny, condition), rule("decide", decide, condition))
        val one = seed("article", 3, "code" to TypedValue.Text("a".repeat(125)))
        val two = seed("article", 4, "code" to TypedValue.Text("b".repeat(125)), "blank" to no())
        link("peer", first, one, 1)
        link("peer", peer, two, 2)
        for (id in listOf(first.id, peer.id)) {
            val result = runtime.validate(allowed, input.copy(objectId = id, properties = mapOf("secret" to clear)))
            assertEquals(listOf(denied("pack", "check")), result.rejections)
            val simulation = runtime.evaluate(allowed, simulate("secret" to clear).copy(objectId = id))
            assertEquals(listOf("decide"), simulation.trace.matchedRuleIds)
        }
        assertEquals(4, state.audit.size)
        assertTrue(state.audit.all { it.action == "PSEUDONYM_QUERY" && it.outcome == "EXECUTED" })
    }

    /** @spec SPEC-186 Nr. 3 ein gelesener Name je Pfad, verschiedene Pfade zum selben Objekt */
    @Test
    fun `eine Wiederholung kostet keine zweite Eingabe aber ein zweiter Pfad zählt`() {
        val target = seed("article", 3, "code" to TypedValue.Text("a".repeat(128)))
        link("peer", first, target, 1)
        link("readers", first, target, 2)
        val direct = call("exists", attr("code", "peer"))
        val other = call("isEmpty", attr("code", "readers"))
        install(rule("twice", decide, call("and", direct, direct)))
        assertEquals(listOf("twice"), runtime.evaluate(allowed, query).trace.matchedRuleIds)
        install(rule("both", decide, call("and", direct, other)), version = "2")
        failed(ErrorCode.EVALUATION_BUDGET_EXCEEDED) { runtime.evaluate(allowed, query) }
    }

    /** @spec SPEC-461 Nr. 2 eigener Eingabeumfang der Berechnung und der anschließenden Entscheidung */
    @Test
    fun `die Entscheidung zählt das Ergebnis der Berechnung als eigene Eingabe`() {
        extra = listOf(PropertyDefinition("derived", DataType.TEXT, calculated = true))
        val text = call("concat", attr("code"), attr("code"))
        val effect = """{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"derived","value":$text}"""
        install(rule("compute", effect), rule("decide", decide, call("exists", attr("derived"))))
        val atLimit = simulate("code" to TypedValue.Text("x".repeat(64)))
        assertEquals(listOf("decide"), runtime.evaluate(allowed, atLimit).trace.matchedRuleIds)
        failed(ErrorCode.EVALUATION_BUDGET_EXCEEDED) {
            runtime.evaluate(allowed, simulate("code" to TypedValue.Text("x".repeat(65))))
        }
    }
}
