package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.Expr
import java.math.BigDecimal
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Zellen B1 bis B3, B5, B7, B8 und die Werte von E3 direkt am [MutationConditionReader] (SPEC-386 Nr. 4 a)); [LH-FA-50]
 * g). Ein Glied hat fünf Stände: wahr (`W`), falsch (`F`), offen (`O`, ein Name `call.*`), fehlend (`M`, ein nicht
 * gesetzter Name) und unbestimmt (`U`, ein Name mit `UndeterminedValue`). Die Erwartungen kommen aus dem Wortlaut:
 * fehlende und unbestimmte Werte wie in SPEC-385 Nr. 4, ohne Kurzschluss, offene Teile nach den drei Werten, Zahlen
 * nach SPEC-460 Nr. 7, jedes Argument ausgewertet nach SPEC-460 Nr. 10 b).
 */
class MutationConditionMatrixTest {
    private var steps = 0
    private val values = mutableMapOf<String, ObjectValue>("u" to UndeterminedValue)
    private val reader =
        MutationConditionReader(values::get, { it.startsWith("call.") }, { null }, emptySet()) { steps++ }

    private val states = mapOf(
        "W" to Expr.Literal(AttributeType.BOOLEAN, TypedValue.Bool(true)),
        "F" to Expr.Literal(AttributeType.BOOLEAN, TypedValue.Bool(false)),
        "O" to Expr.Attr("call.flag"),
        "M" to Expr.Attr("m"),
        "U" to Expr.Attr("u"),
    )
    private val open = MutationCondition.Open("call.flag")
    private val unknown = MutationCondition.Fixed(UndeterminedValue)
    private val missing = MutationCondition.Fixed(null)

    private fun call(op: String, vararg args: Expr) = Expr.Call(op, args.toList())

    private fun fixed(value: Boolean) = MutationCondition.Fixed(TypedValue.Bool(value))

    private fun int(value: Long) = Expr.Literal(AttributeType.INTEGER, TypedValue.Integer(value))

    private fun dec(value: String) = Expr.DecimalLiteral(ObjectValue.Decimal(BigDecimal(value)))

    /**
     * Erwartung nach SPEC-385 Nr. 4, SPEC-460 Nr. 10 a) und SPEC-386 Nr. 4 a) für `and` bzw. `or` über die Stände [a]
     * und [b].
     */
    private fun expected(op: String, a: String, b: String): MutationCondition {
        if (a == "U" || b == "U") return unknown
        if (a == "M" || b == "M") return missing
        val absorbing = if (op == "and") "F" else "W"
        if (a == absorbing || b == absorbing) return fixed(op == "or")
        return when (listOf(a, b).count { it == "O" }) {
            0 -> fixed(op == "and")
            1 -> open
            else -> MutationCondition.Call(op, listOf(open, open))
        }
    }

    /**
     * B1: SPEC-386 Nr. 4 a) mit SPEC-385 Nr. 4 — `and` und `or` über jedes Paar der fünf Stände in beiden
     * Reihenfolgen: mit `U` unbestimmt, sonst mit `M` fehlend, auch neben einem absorbierenden Glied; sonst nach den
     * drei Werten.
     *
     * @spec SPEC-386 Nr. 4 a)
     * @spec SPEC-385 Nr. 4
     * @spec SPEC-460 Nr. 10 a) fehlendes Argument in and und or
     */
    @Test
    fun `and und or ueber jedes Paar der fuenf Staende`() {
        for (op in listOf("and", "or")) for (a in states.keys) for (b in states.keys) {
            val actual = reader.read(call(op, states.getValue(a), states.getValue(b)))
            assertEquals(expected(op, a, b), actual, "$op($a, $b)")
        }
    }

    /**
     * B2: SPEC-386 Nr. 4 a), SPEC-385 Nr. 4, SPEC-340 Nr. 7 — `not` über W, F, O, M, U; über `M` fehlt das Ergebnis
     * (SPEC-460 Nr. 10 a)).
     *
     * @spec SPEC-460 Nr. 10 a) fehlendes Argument in not
     * @spec SPEC-386 Nr. 4 a)
     * @spec SPEC-385 Nr. 4
     * @spec SPEC-340 Nr. 7 b)
     */
    @Test
    fun `not ueber die fuenf Staende`() {
        val expected = mapOf(
            "W" to fixed(false), "F" to fixed(true), "O" to MutationCondition.Call("not", listOf(open)),
            "M" to missing, "U" to unknown,
        )
        for ((state, result) in expected) assertEquals(result, reader.read(call("not", states.getValue(state))), state)
    }

    /**
     * B3: SPEC-460 Nr. 10 c) und d), SPEC-340 Nr. 7 und 7 b) — `exists`, `isNull` und `coalesce(·, x)` bestimmen einen
     * fehlenden Wert als falsch, wahr und `x`; ein unbestimmter ist in allen drei unbekannt.
     *
     * @spec SPEC-460 Nr. 10 c) und d)
     * @spec SPEC-340 Nr. 7 b)
     */
    @Test
    fun `exists isNull und coalesce ueber fehlend und unbestimmt`() {
        val x = Expr.Literal(AttributeType.TEXT, TypedValue.Text("x"))
        val missing = Expr.Attr("m")
        val undetermined = Expr.Attr("u")
        assertEquals(fixed(false), reader.read(call("exists", missing)))
        assertEquals(fixed(true), reader.read(call("isNull", missing)))
        assertEquals(MutationCondition.Fixed(TypedValue.Text("x")), reader.read(call("coalesce", missing, x)))
        assertEquals(unknown, reader.read(call("exists", undetermined)))
        assertEquals(unknown, reader.read(call("isNull", undetermined)))
        assertEquals(unknown, reader.read(call("coalesce", undetermined, x)))
    }

    /**
     * B5: SPEC-460 Nr. 7 und `AGENTS.md` §3.9 — `eq`, `ne`, `lt`, `le`, `gt`, `ge` über jede Paarung aus `INTEGER` und
     * `DECIMAL`, je kleiner, gleich und größer, vergleichen den Zahlenwert; gleich auch in zwei Kodierungen (`1` und
     * `1.0`, `1.5` und `1.50`).
     *
     * @spec SPEC-460 Nr. 7
     */
    @Test
    fun `Vergleiche ueber INTEGER und DECIMAL nach dem Zahlenwert`() {
        val pairs = listOf(
            int(1) to int(2), int(2) to int(2), int(3) to int(2),
            dec("1.5") to dec("2.5"), dec("1.5") to dec("1.50"), dec("3.5") to dec("2.5"),
            int(1) to dec("1.5"), int(1) to dec("1.0"), int(2) to dec("1.5"),
            dec("1.5") to int(2), dec("2.0") to int(2), dec("2.5") to int(2),
        )
        for ((left, right) in pairs) {
            val order = number(left).compareTo(number(right))
            val expected = mapOf(
                "eq" to (order == 0), "ne" to (order != 0), "lt" to (order < 0), "le" to (order <= 0),
                "gt" to (order > 0), "ge" to (order >= 0),
            )
            for ((op, result) in expected) {
                assertEquals(fixed(result), reader.read(call(op, left, right)), "$op($left, $right)")
            }
        }
    }

    private fun number(expr: Expr): BigDecimal = when (expr) {
        is Expr.Literal -> BigDecimal.valueOf((expr.value as TypedValue.Integer).value)
        is Expr.DecimalLiteral -> expr.value.value
        else -> error("keine Zahl")
    }

    /**
     * B7: SPEC-186 Nr. 3 und 7, SPEC-460 Nr. 7 und 7 b) — `add`, `sub`, `mul`, `div` über (INTEGER, INTEGER),
     * (INTEGER, DECIMAL) und (DECIMAL, DECIMAL) in einem Vergleich, aus Literalen und aus gelesenen Werten; `div` rundet
     * genau die Hälfte an der 19. Nachkommastelle von null weg, positiv und negativ.
     *
     * @spec SPEC-186 Nr. 3 und 7
     * @spec SPEC-460 Nr. 7 und 7 b)
     */
    @Test
    fun `Arithmetik im Vergleich nach dem Zahlenwert`() {
        values["i"] = TypedValue.Integer(6)
        values["d"] = ObjectValue.Decimal(BigDecimal("1.5"))
        val i = Expr.Attr("i")
        val d = Expr.Attr("d")
        val cases = listOf(
            call("add", int(6), int(4)) to dec("10"), call("sub", i, int(4)) to int(2),
            call("mul", i, int(4)) to int(24), call("div", i, int(4)) to dec("1.5"),
            call("add", i, dec("1.5")) to dec("7.5"), call("sub", int(6), d) to dec("4.5"),
            call("mul", i, d) to int(9), call("div", int(6), d) to int(4),
            call("add", d, dec("1.5")) to int(3), call("sub", d, dec("0.5")) to int(1),
            call("mul", d, d) to dec("2.25"), call("div", d, dec("0.5")) to int(3),
            call("div", int(1), int(2_000_000_000_000_000_000)) to dec("0.000000000000000001"),
            call("div", int(-1), int(2_000_000_000_000_000_000)) to dec("-0.000000000000000001"),
        )
        for ((expression, result) in cases) {
            assertEquals(fixed(true), reader.read(call("eq", expression, result)), "$expression")
        }
    }

    /**
     * B7: SPEC-460 Nr. 10 a) und e), SPEC-340 Nr. 7 — fehlt ein Argument der Arithmetik, fehlt ihr Ergebnis und das des
     * Vergleichs darüber; ein unbestimmtes Argument macht den Vergleich unbestimmt.
     *
     * @spec SPEC-460 Nr. 10 a) und e)
     * @spec SPEC-340 Nr. 7 b)
     */
    @Test
    fun `Arithmetik mit fehlendem oder unbestimmtem Argument ist unbekannt`() {
        assertEquals(missing, reader.read(call("add", Expr.Attr("m"), int(1))))
        assertEquals(missing, reader.read(call("gt", call("add", Expr.Attr("m"), int(1)), int(0))))
        assertEquals(unknown, reader.read(call("gt", call("mul", int(2), Expr.Attr("u")), int(0))))
    }

    /**
     * B8: SPEC-460 Nr. 10 b), SPEC-385 Nr. 6, SPEC-386 Nr. 5 — neben einem absorbierenden Glied wird jedes Argument
     * ausgewertet und jeder seiner Knoten gezählt: bei einem Knoten drei, bei drei Knoten fünf Schritte.
     *
     * @spec SPEC-460 Nr. 10 b)
     * @spec SPEC-385 Nr. 6 Zählung ausgewerteter Knoten im Vergleich
     */
    @Test
    fun `absorbierendes Glied zaehlt jeden Knoten des anderen`() {
        values["n"] = TypedValue.Integer(1)
        val single = states.getValue("O")
        val triple = call("eq", Expr.Attr("n"), int(1))
        for ((op, absorbing) in listOf("and" to states.getValue("F"), "or" to states.getValue("W"))) {
            steps = 0
            reader.read(call(op, absorbing, single))
            assertEquals(3, steps, "$op mit einem Knoten")
            steps = 0
            reader.read(call(op, absorbing, triple))
            assertEquals(5, steps, "$op mit drei Knoten")
        }
    }

    /**
     * E3 (Werte): SPEC-460 Nr. 7 a) — ein `INTEGER`-Ergebnis auf den Rändern von 64 Bit und ein `DECIMAL`-Ergebnis mit
     * 38 Stellen sind Werte; eins darüber bzw. darunter, 39 Stellen und die Division durch null sind
     * `EVALUATION_ERROR`.
     *
     * @spec SPEC-460 Nr. 7 a)
     */
    @Test
    fun `Raender von 64 Bit und 38 Stellen`() {
        values["max"] = TypedValue.Integer(Long.MAX_VALUE - 1)
        values["min"] = TypedValue.Integer(Long.MIN_VALUE + 1)
        values["wide"] = ObjectValue.Decimal(BigDecimal("1" + "0".repeat(36) + "1"))
        values["zero"] = TypedValue.Integer(0)
        val integer = { value: Long -> MutationCondition.Fixed(TypedValue.Integer(value)) }
        assertEquals(integer(Long.MAX_VALUE), reader.read(call("add", Expr.Attr("max"), int(1))))
        assertEquals(integer(Long.MIN_VALUE), reader.read(call("sub", Expr.Attr("min"), int(1))))
        val digits38 = MutationCondition.Fixed(ObjectValue.Decimal(BigDecimal("1" + "0".repeat(36) + "2")))
        assertEquals(digits38, reader.read(call("add", Expr.Attr("wide"), int(1))))
        val failing = listOf(
            call("add", Expr.Attr("max"), int(2)), call("sub", Expr.Attr("min"), int(2)),
            call("add", Expr.Attr("wide"), dec("0.1")), call("div", int(1), Expr.Attr("zero")),
        )
        for (expression in failing) {
            val failure = assertThrows<BlfException>("$expression") { reader.read(expression) }
            assertEquals(ErrorCode.EVALUATION_ERROR, failure.code, "$expression")
        }
    }

    /**
     * SPEC-386 Nr. 4 a) mit SPEC-385 Nr. 4 und SPEC-460 Nr. 10 a) — neben einem offenen Teil: `coalesce` über einen
     * fehlenden Wert bleibt als Restausdruck stehen; ein fehlender Wert ergibt in der Arithmetik, in `eq` und in `and`
     * neben einem absorbierenden Glied einen fehlenden (B1 mit drei Gliedern); ein unbestimmter macht jede Funktion
     * unbekannt, auch `or` neben einem absorbierenden Glied und `and` und `or` neben einem fehlenden; ein bestimmtes
     * Glied von `and`, das kein Wahrheitswert ist, ist ein Typfehler (SPEC-385 Nr. 6).
     *
     * @spec SPEC-386 Nr. 4 a)
     * @spec SPEC-385 Nr. 4 übernommene Behandlung fehlender und unbestimmter Werte
     * @spec SPEC-460 Nr. 10 a)
     */
    @Test
    fun `offener Teil neben fehlendem und unbestimmtem Wert`() {
        val issuer = Expr.Attr("call.issuer")
        val missing = Expr.Attr("m")
        val coalesced = MutationCondition.Call("coalesce", listOf(MutationCondition.Open("call.issuer"), MutationCondition.Fixed(null)))
        assertEquals(coalesced, reader.read(call("coalesce", issuer, missing)))
        assertEquals(this.missing, reader.read(call("add", call("toNumber", issuer), missing)))
        assertEquals(this.missing, reader.read(call("eq", issuer, missing)))
        assertEquals(unknown, reader.read(call("eq", issuer, Expr.Attr("u"))))
        val o = states.getValue("O")
        assertEquals(this.missing, reader.read(call("and", states.getValue("F"), o, Expr.Attr("m"))))
        assertEquals(unknown, reader.read(call("or", states.getValue("W"), o, Expr.Attr("u"))))
        assertEquals(unknown, reader.read(call("and", o, Expr.Attr("m"), Expr.Attr("u"))))
        assertEquals(unknown, reader.read(call("or", o, Expr.Attr("u"), Expr.Attr("m"))))
        values["t"] = TypedValue.Text("kein Wahrheitswert")
        val failure = assertThrows<BlfException> { reader.read(call("and", states.getValue("O"), Expr.Attr("t"))) }
        assertEquals(ErrorCode.POLICY_UNAVAILABLE, failure.code)
    }

    /**
     * Die Probe liest direkt einen Wert. Text auf der Grenze bleibt ein Wert, darüber folgt `POLICY_LIMIT_EXCEEDED`
     * (SPEC-385 Nr. 6). Ein gelesener `DECIMAL` mit 38 und mit 39 Stellen bleibt ein Wert, auch im Vergleich und
     * unter `isNull`, `coalesce`, `if`, `min` und `max`; `add` darüber berechnet einen Wert und ergibt bei 39 Stellen
     * `EVALUATION_ERROR` (SPEC-460 Nr. 7 a)).
     *
     * @spec SPEC-385 Nr. 6 Grenze der Textgröße beim Lesen eines Knotens
     * @spec SPEC-460 Nr. 7 a) gelesener Wert über 38 Stellen im Vergleich
     */
    @Test
    fun `Grenzen je Knoten gelten fuer gelesene Werte`() {
        values["d38"] = ObjectValue.Decimal(BigDecimal("1" + "0".repeat(37)).add(BigDecimal.ONE))
        values["d39"] = ObjectValue.Decimal(BigDecimal("1" + "0".repeat(38)).add(BigDecimal.ONE))
        values["t1"] = TypedValue.Text("a".repeat(1_048_576))
        values["t2"] = TypedValue.Text("a".repeat(1_048_577))
        assertEquals(values["d38"], (reader.read(Expr.Attr("d38")) as MutationCondition.Fixed).value)
        assertEquals(values["t1"], (reader.read(Expr.Attr("t1")) as MutationCondition.Fixed).value)
        for (name in listOf("d38", "d39")) {
            val read = Expr.Attr(name)
            assertEquals(values[name], (reader.read(read) as MutationCondition.Fixed).value, name)
            val passing = listOf(
                call("eq", read, read), call("gt", read, int(0)), call("not", call("isNull", read)),
                call("eq", call("coalesce", read, int(0)), read),
                call("eq", call("if", call("gt", read, int(0)), read, int(0)), read),
                call("eq", call("max", read, int(0)), read), call("eq", call("min", read, read), read),
            )
            for (expression in passing) assertEquals(fixed(true), reader.read(expression), "$name: $expression")
        }
        assertEquals(fixed(true), reader.read(call("gt", call("add", Expr.Attr("d38"), int(0)), int(0))))
        val sum = call("add", Expr.Attr("d39"), int(0))
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { reader.read(sum) }.code)
        assertEquals(ErrorCode.POLICY_LIMIT_EXCEEDED, assertThrows<BlfException> { reader.read(Expr.Attr("t2")) }.code)
    }
}
