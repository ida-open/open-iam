package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Die Auswertung zählt Schritte und Bytes einschließlich der Grenze. */
internal class EngineLimitsTest {
    private val source = ObjectInstance(
        TenantId("boundary"), UUID(0, 7), "person", "", 1, mapOf("name" to TypedValue.Text("öa")),
    )
    private val name = Expr.Attr("name")
    private val literal = Expr.Literal(AttributeType.TEXT, TypedValue.Text("Ä"))
    private val call = Expr.Call("concat", listOf(name, literal))

    /** @spec SPEC-043 g) Standardgrenzen und Parameter einer ungültigen Einstellung */
    @Test
    fun `Start nimmt die fünf Vorgaben und nennt jeden unzulässigen Parameter`() {
        val defaults = EngineLimits()
        assertEquals(100_000, defaults.maxSteps)
        assertEquals(32, defaults.maxDepth)
        assertEquals(1_000L, defaults.maxDuration)
        assertEquals(1_048_576L, defaults.maxInputBytes)
        assertEquals(1_048_576L, defaults.maxValueBytes)
        assertEquals(1, EngineLimits(maxDepth = 1).maxDepth)
        assertEquals(32, EngineLimits(maxDepth = 32).maxDepth)
        val invalid = mapOf<String, (Int) -> EngineLimits>(
            "maxSteps" to { EngineLimits(maxSteps = it) },
            "maxDepth" to { EngineLimits(maxDepth = it) },
            "maxDuration" to { EngineLimits(maxDuration = it.toLong()) },
            "maxInputBytes" to { EngineLimits(maxInputBytes = it.toLong()) },
            "maxValueBytes" to { EngineLimits(maxValueBytes = it.toLong()) },
        )
        for ((key, build) in invalid) {
            for (n in if (key == "maxDepth") listOf(-1, 0, 33) else listOf(-1, 0)) {
                val failure = assertThrows<InitializationFailed> { build(n) }
                assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
                assertEquals(key, failure.parameter)
            }
        }
    }

    /**
     * @spec SPEC-043 b), f) Eingabe und Zwischenwerte in UTF-8-Bytes
     * @spec SPEC-047 Fehlercode und Name der ersten überschrittenen Grenze
     * @spec SPEC-172 concat, attr, gelesener Wert und Literal zählen vier Schritte
     * @spec SPEC-174 Das auslösende Objekt trägt ein Feld mit drei Bytes
     * @spec SPEC-208 Die Ausgabe trägt fünf Bytes
     */
    @Test
    fun `jede feste Grenze lässt exakt ihren Verbrauch zu und nennt sich bei eins weniger`() {
        fun run(limits: EngineLimits) = Evaluator.evaluate(call, source, emptyMap(), budget = limits.budget())
        val at = EngineLimits(maxSteps = 4, maxDepth = 2, maxInputBytes = 3, maxValueBytes = 5)
        assertEquals(TypedValue.Text("öaÄ"), run(at))
        for ((label, limits) in mapOf(
            "maxSteps" to EngineLimits(maxSteps = 3), "maxDepth" to EngineLimits(maxDepth = 1),
            "maxInputBytes" to EngineLimits(maxInputBytes = 2), "maxValueBytes" to EngineLimits(maxValueBytes = 4),
        )) {
            val failure = assertThrows<EvaluationBudgetExceeded> { run(limits) }
            assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, failure.code)
            assertEquals(label, failure.limit)
            assertEquals("limit=$label", failure.message)
        }
    }

    /**
     * @spec SPEC-043 d) monotone Laufzeit ohne Zeit zwischen den Feldern eines Schritts
     * @spec SPEC-173 genau an der Grenze gültig, eine Nanosekunde danach EVALUATION_TIMEOUT
     */
    @Test
    fun `die Zeit mehrerer Felder summiert sich allein während der Rechnung`() {
        var time = 0L
        val limits = EngineLimits(maxDuration = 1) { time }
        val budget = limits.budget { time += 500_000L }
        repeat(2) {
            time += 50_000_000L
            assertEquals(TypedValue.Text("Ä"), Evaluator.evaluate(literal, source, emptyMap(), budget = budget))
        }
        val exceeded = limits.budget { time += 1_000_001L }
        val failure = assertThrows<BlfException> { Evaluator.evaluate(literal, source, emptyMap(), budget = exceeded) }
        assertEquals(ErrorCode.EVALUATION_TIMEOUT, failure.code)
        assertEquals(ErrorCode.EVALUATION_TIMEOUT.name, failure.message)
        val third = assertThrows<BlfException> { Evaluator.evaluate(literal, source, emptyMap(), budget = budget) }
        assertEquals(ErrorCode.EVALUATION_TIMEOUT, third.code)
    }
}
