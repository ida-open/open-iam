package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.Expr
import java.math.BigDecimal
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class NumericEvaluationTest {
    private val resource = ObjectInstance(TenantId("numerical"), UUID(0, 1), "number", "1", 1, emptyMap())

    @Test
    fun `Division rundet halbe Werte bei beiden Vorzeichen auf 18 Stellen von null weg`() {
        val denominator = integer(2_000_000_000_000_000_000L)
        val rounded = ObjectValue.Decimal(BigDecimal("0.000000000000000001"))
        assertEquals(rounded, evaluate(call("div", integer(1), denominator)))
        assertEquals(ObjectValue.Decimal(rounded.value.negate()), evaluate(call("div", integer(-1), denominator)))
    }

    @Test
    fun `explizite Rundungsstellen null und achtzehn liefern Dezimalwerte`() {
        assertEquals(ObjectValue.Decimal(BigDecimal("3")), evaluate(call("round", decimal("2.50"), integer(0))))
        assertEquals(ObjectValue.Decimal(BigDecimal("-3")), evaluate(call("round", decimal("-2.50"), integer(0))))
        val lastPlace = ObjectValue.Decimal(BigDecimal("0.000000000000000001"))
        assertEquals(lastPlace, evaluate(call("round", decimal("0.0000000000000000005"), integer(18))))
        assertEquals(ObjectValue.Decimal(lastPlace.value.negate()),
            evaluate(call("round", decimal("-0.0000000000000000005"), integer(18))))
    }

    @Test
    fun `Ganzzahlgrenzen und Fehler im ungewählten Zweig bleiben explizite Auswertungsfehler`() {
        val zeroDivisor = call("div", integer(1), integer(0))
        val chosen = Expr.Literal(AttributeType.BOOLEAN, TypedValue.Bool(true))
        val failures = listOf(
            call("add", integer(Long.MAX_VALUE), integer(1)),
            call("sub", integer(Long.MIN_VALUE), integer(1)),
            call("mul", integer(Long.MAX_VALUE), integer(2)),
            call("abs", integer(Long.MIN_VALUE)),
            call("floor", decimal("-9223372036854775808.1")),
            call("ceil", decimal("9223372036854775807.1")),
            call("mul", decimal("9".repeat(38)), decimal("9")),
            zeroDivisor,
            call("toNumber", Expr.Literal(AttributeType.TEXT, TypedValue.Text("1,23"))),
            call("if", chosen, decimal("1.0"), zeroDivisor),
        )
        for (expr in failures) {
            assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { evaluate(expr) }.code, expr.op)
        }
    }

    private fun evaluate(expr: Expr) = Evaluator.evaluate(expr, resource, emptyMap())

    private fun call(op: String, vararg args: Expr) = Expr.Call(op, args.toList())

    private fun integer(value: Long) = Expr.Literal(AttributeType.INTEGER, TypedValue.Integer(value))

    private fun decimal(value: String) = Expr.DecimalLiteral(ObjectValue.Decimal(BigDecimal(value)))
}
