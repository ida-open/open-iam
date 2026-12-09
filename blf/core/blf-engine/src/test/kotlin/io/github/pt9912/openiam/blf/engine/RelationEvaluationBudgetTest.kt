package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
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
    fun `Tiefe zählt Relationsschritte vor dem Zugriff auf den Leser`() {
        val attr = Expr.Attr("name", List(RulePackageReader.MAX_EXPRESSION_DEPTH) { "next" })
        val error = assertThrows<BlfException> {
            Evaluator.evaluate(attr, source) { _, _, _ -> error("tiefer Pfad wurde gelesen") }
        }
        assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, error.code)
    }

    @Test
    fun `gelesene Objekte belasten die gemeinsame Eingabegrenze mit UTF-8-Bytes`() {
        val budget = ExpressionBudget(maxSteps = 2, maxInputBytes = 4)
        val target = source.copy(properties = mapOf("name" to TypedValue.Text("ä")))
        repeat(2) { budget.input(target); budget.step() }
        assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, assertThrows<BlfException> { budget.input(target) }.code)
        assertEquals(ErrorCode.EVALUATION_BUDGET_EXCEEDED, assertThrows<BlfException> { budget.step() }.code)
    }
}
