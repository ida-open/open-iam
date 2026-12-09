package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RelationEvaluationBudgetTest {
    private val tenant = TenantId("path")
    private val source = ObjectInstance(tenant, UUID(0, 1), "person", "", 1, emptyMap())

    @Test
    fun `Tiefe zählt Relationsschritte vor dem Zugriff auf das Pfadbild`() {
        val attr = Expr.Attr("name", List(RulePackageReader.MAX_EXPRESSION_DEPTH) { "next" })
        assertLimit("maxDepth") { Evaluator.evaluate(attr, source) }
    }

    @Test
    fun `das vorbereitete Pfadbild trägt Ergebnis und Eingabebytes`() {
        val attr = Expr.Attr("name", listOf("next"))
        val target = source.copy(properties = mapOf("name" to TypedValue.Text("Ende")))
        val prepared = ResolvedRelationPath(target, 4L)
        assertEquals(TypedValue.Text("Ende"), Evaluator.evaluate(attr, source, mapOf(attr.path to prepared)))
        assertLimit("maxInputBytes") {
            Evaluator.evaluate(attr, source, mapOf(attr.path to prepared.copy(inputBytes = 1_048_577L)))
        }
    }

    @Test
    fun `deterministische Grenzen nennen beim Überschreiten ihren Namen`() {
        val budget = ExpressionBudget(maxSteps = 2, maxInputBytes = 4, maxValueBytes = 4)
        val target = source.copy(properties = mapOf("name" to TypedValue.Text("ä")))
        repeat(2) {
            budget.input(target)
            budget.step()
        }
        budget.value(TypedValue.Text("ää"))
        assertLimit("maxInputBytes") { budget.input(target) }
        assertLimit("maxSteps") { budget.step() }
        assertLimit("maxValueBytes") { budget.value(TypedValue.Text("äää")) }
    }

    private fun assertLimit(limit: String, work: () -> Unit) {
        val failure = assertThrows<EvaluationBudgetExceeded> { work() }
        assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, failure.code)
        assertEquals(limit, failure.limit)
    }
}
