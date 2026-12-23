package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** Pfade der `attr`-Knoten eines Ausdrucks. */
internal class ExpressionNodesTest {
    private val a = Expr.Attr("a")
    private val b = Expr.Attr("b", listOf("unit"))
    private val literal = Expr.Literal(AttributeType.TEXT, TypedValue.Text("x"))

    /** @spec SPEC-124 expressionPath je Stufe `args[<i>]` ab 0, leer für den Ausdruck selbst */
    @Test
    fun `jeder Knoten hat seinen Pfad von der Wurzel, auch ein wiederholter`() {
        assertEquals(listOf(AttributeNode("", a)), a.attributeNodes())
        assertEquals(emptyList<AttributeNode>(), literal.attributeNodes())
        val nested = Expr.Call("coalesce", listOf(a, Expr.Call("concat", listOf(b, literal, a)), a))
        assertEquals(
            listOf("args[0]" to a, "args[1].args[0]" to b, "args[1].args[2]" to a, "args[2]" to a),
            nested.attributeNodes().map { it.expressionPath to it.attr },
        )
    }
}
