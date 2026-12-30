package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.ProposedChange
import io.github.pt9912.openiam.blf.api.RelationAddition
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class RuntimeSimulationTest : RuleRuntimeFixture() {
    /**
     * @spec SPEC-025 Simulation am gedachten Stand
     * @spec SPEC-456 Nr. 3 b) und 5 Datentypen, Entfernen und Relation
     */
    @Test
    fun `alle Wertformen und die Relation gelten allein für die Simulation`() {
        val decimal = DecimalDefinition(6, 2)
        extra = listOf(
            PropertyDefinition("number", DataType.DECIMAL, decimal = decimal),
            PropertyDefinition("day", DataType.DATE), PropertyDefinition("time", DataType.DATETIME),
            PropertyDefinition("idref", DataType.UUID),
            PropertyDefinition("state", DataType.ENUM, enumValues = listOf("OK")),
            PropertyDefinition("texts", DataType.LIST, elementType = DataType.TEXT),
            PropertyDefinition("numbers", DataType.LIST, elementType = DataType.INTEGER),
            PropertyDefinition("decimals", DataType.LIST, elementType = DataType.DECIMAL, decimal = decimal),
        )
        val changes = mapOf(
            "code" to null, "blank" to no(), "score" to TypedValue.Integer(2),
            "day" to ObjectValue.Date(LocalDate.EPOCH), "time" to ObjectValue.DateTime(Instant.EPOCH),
            "number" to ObjectValue.Decimal(BigDecimal("1.20")), "state" to TypedValue.Text("OK"),
            "idref" to TypedValue.Text(first.id.toString()), "texts" to ObjectValue.TextList(listOf("a")),
            "numbers" to ObjectValue.IntegerList(listOf(1L)),
            "decimals" to ObjectValue.DecimalList(listOf(BigDecimal("1.20"))),
        )
        val rules = changes.keys.map { name ->
            val condition = when (name) {
                "code" -> call("isNull", attr(name))
                "blank" -> call("not", attr(name))
                else -> call("exists", attr(name))
            }
            rule(name, decide, condition)
        }
        install(*rules.toTypedArray(), rule("linked", notify, call("exists", attr("code", "peer"))))
        val before = remains()
        for (invalid in listOf("idref" to TypedValue.Text("1-2-3-4-5"), "state" to TypedValue.Text("UNKNOWN"))) {
            failed(ErrorCode.SCHEMA_VALIDATION_FAILED) { runtime.evaluate(allowed, simulate(invalid)) }
        }
        val change = ProposedChange(changes, listOf(RelationAddition("peer", peer.id)), emptyList())
        val result = runtime.evaluate(allowed, query.copy(simulate = true, change = change))
        assertEquals(changes.keys.toList() + "linked", result.trace.matchedRuleIds)
        assertFalse(result.trace.persisted)
        assertNull(result.trace.processBasis)
        assertTrue(runtime.evaluate(allowed, query.copy(simulate = true)).trace.effects.isEmpty())
        assertEquals(before, remains())
    }

    /**
     * @spec SPEC-456 Nr. 3 b) und Nr. 6 unzulässige Eingaben vor der Rechnung, nach den Rechten
     */
    @Test
    fun `ungültige Änderung erreicht den Ausdruck nicht`() {
        extra = listOf(PropertyDefinition("derived", DataType.TEXT, calculated = true))
        install(rule("broken", decide, call("or", bad, flag)))
        for (pair in listOf("unknown" to null, "derived" to clear, "blank" to clear, "secret" to old,
            "code" to UndeterminedValue)) {
            failed(ErrorCode.SCHEMA_VALIDATION_FAILED) { runtime.evaluate(allowed, simulate(pair)) }
        }
        failure = { q -> PolicyDecision(PolicyDecision.Outcome.HIDE).takeIf { q.resource.attributeId == "blank" } }
        failed(ErrorCode.ACCESS_DENIED) { runtime.evaluate(allowed, simulate("score" to clear)) }
    }

    /**
     * @spec SPEC-456 Nr. 2, Nr. 3 und Nr. 6 c) Kandidat und Regelwahl
     * @spec SPEC-238 Nr. 1 b) und c) Lesesicht, Vergleich des Klartexts und Token ohne Eintrag
     */
    @Test
    fun `der Vergleich liest die Formen des Vorschlags und des Gegenübers`() {
        link("peer", first, peer, 1)
        val same = call("eq", attr("secret"), attr("secret", "peer"))
        val token = call("eq", attr("token"), attr("token"))
        install(rule("first", decide, same), rule("second", notify, token), rule("check", deny, same),
            rule("other", deny, token))
        val values = mapOf("secret" to clear, "token" to clear)
        val validation = input.copy(properties = values)
        val simulation = simulate("secret" to clear, "token" to clear)
        failed(ErrorCode.SCHEMA_VALIDATION_FAILED) { runtime.evaluate(allowed, simulation.copy(ruleId = "unknown")) }
        assertTrue(event.isEmpty())
        val before = remains()
        assertEquals(listOf(denied("pack", "check"), denied("pack", "other")),
            runtime.validate(allowed, validation).rejections)
        assertEquals(listOf("first", "second"), runtime.evaluate(allowed, simulation).trace.matchedRuleIds)
        assertEquals(2, data.views)
        assertTrue(data.reads.isNotEmpty())
        assertEquals(setOf(peer.id to replacement.form), data.reads.toSet())
        assertEquals(setOf("secret", "token"), event.toSet())
        assertEquals(4, state.audit.size)
        assertTrue(state.audit.all { it.action == "PSEUDONYM_QUERY" && it.outcome == "EXECUTED" })
        assertEquals(before, remains())
    }

    /**
     * @spec SPEC-456 Nr. 2 b) ein Typbefund hebt weder das Recht noch den Vergleich eines anderen Arguments auf
     * @spec SPEC-238 Nr. 3 e) Audit trotz Typbefund
     */
    @Test
    fun `der unabhängige Vergleich neben dem Typbefund verlangt das Recht und liest die Formen`() {
        link("peer", first, peer, 1)
        val same = call("eq", attr("secret"), attr("secret", "peer"))
        install(rule("mixed", deny, call("and", flag, same)), rule("extra", deny))
        val wrong = input.copy(properties = mapOf("blank" to clear, "secret" to clear))
        val blind = allowed.copy(permissions = allowed.permissions - "pseudonym.query")
        failed(ErrorCode.ACCESS_DENIED, 1) { runtime.validate(blind, wrong) }
        assertTrue(event.isEmpty())
        val result = runtime.validate(allowed, wrong)
        assertFalse(result.valid)
        assertEquals("TYPE_MISMATCH", result.schemaViolations.single().code)
        assertEquals(listOf(denied("pack", "extra")), result.rejections)
        assertEquals(listOf("secret"), event)
        assertEquals(listOf(peer.id to replacement.form), data.reads.toList())
        assertEquals(listOf("REJECTED", "EXECUTED"), state.audit.map { it.outcome })
    }

    /**
     * @spec SPEC-456 Nr. 3 b) und 6 c) unpassender Typ nach dem Abfragerecht, Audit vor der Antwort
     * @spec SPEC-238 Nr. 3 e) Fehlercode der Abweisung
     */
    @Test
    fun `eine unzulässige Vorgabe verlangt das Abfragerecht vor der Typprüfung`() {
        val same = call("eq", attr("secret"), attr("secret"))
        install(rule("effect", decide, same), rule("check", deny, same))
        val blind = allowed.copy(permissions = allowed.permissions - "pseudonym.query")
        val invalid = simulate("secret" to yes())
        for (value in listOf(yes(), clear)) {
            failed(ErrorCode.ACCESS_DENIED, 1) { runtime.evaluate(blind, simulate("secret" to value)) }
            failed(ErrorCode.ACCESS_DENIED, 1) {
                runtime.validate(blind, input.copy(properties = mapOf("secret" to value)))
            }
        }
        failed(ErrorCode.SCHEMA_VALIDATION_FAILED, 1) { runtime.evaluate(allowed, invalid) }
        assertEquals(List(4) { "ACCESS_DENIED" } + "SCHEMA_VALIDATION_FAILED", state.audit.map { it.reasonCode })
        assertTrue(state.audit.all { it.action == "PSEUDONYM_QUERY" && it.outcome == "REJECTED" })
        assertTrue(event.isEmpty())
    }
}
