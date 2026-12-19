package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal

/** Zahlen in Ausdrücken nach SPEC-460 Nr. 4, 6, 7 und 10. */
class NumericExpressionsTest {
    private class Abweisung(val path: String) : RuntimeException(path)

    private val fail: (String, String) -> Nothing = { path, _ -> throw Abweisung(path) }

    private fun int(value: Long) = TypedValue.Integer(value)

    private fun dec(text: String) = ObjectValue.Decimal(BigDecimal(text))

    private fun call(op: String, vararg args: Expr) = Expr.Call(op, args.toList())

    private val any = Expr.Attr("x")

    private fun scale(value: Long) = Expr.Literal(AttributeType.INTEGER, TypedValue.Integer(value))

    private fun type(op: String, vararg args: DataType, element: DataType? = null, given: Expr.Call? = null) =
        NumericExpressions.resultType(given ?: call(op, *args.map { any }.toTypedArray()), args.toList(), element, fail)

    private fun rejectedAt(block: () -> Unit) = assertThrows<Abweisung> { block() }.path

    private fun evaluationError(block: () -> Unit) =
        assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { block() }.code)

    private fun eval(op: String, vararg args: ObjectValue) = NumericExpressions.evaluate(op, args.toList())

    /**
     * SPEC-460 Nr. 4: `INTEGER` ist `-?(0|[1-9][0-9]*)` im Bereich von 64 Bit, sonst ist das Literal abgewiesen.
     *
     * @spec SPEC-460 Nr. 4
     */
    @Test
    fun `ein INTEGER-Literal hat die Textform und liegt im Bereich von 64 Bit`() {
        assertEquals(int(0), NumericExpressions.integerLiteral("0", "p"))
        assertEquals(int(-42), NumericExpressions.integerLiteral("-42", "p"))
        assertEquals(int(Long.MAX_VALUE), NumericExpressions.integerLiteral("9223372036854775807", "p"))
        assertEquals(int(Long.MIN_VALUE), NumericExpressions.integerLiteral("-9223372036854775808", "p"))
        listOf("9223372036854775808", "-9223372036854775809", "01", "+1", "1.0", "", "1e3").forEach { text ->
            assertEquals("p", assertThrows<PackageFormatException>(text) { NumericExpressions.integerLiteral(text, "p") }.path)
        }
    }

    /**
     * SPEC-460 Nr. 4: `DECIMAL` ist `-?(0|[1-9][0-9]*)(\.[0-9]+)?`; nachgestellte Nullen ändern den Wert nicht.
     *
     * @spec SPEC-460 Nr. 4
     */
    @Test
    fun `ein DECIMAL-Literal hat die Textform nach SPEC-460`() {
        assertEquals(dec("1.5"), NumericExpressions.decimalLiteral("1.50", "p"))
        assertEquals(dec("-0.25"), NumericExpressions.decimalLiteral("-0.25", "p"))
        assertEquals(dec("7"), NumericExpressions.decimalLiteral("7", "p"))
        listOf(".5", "1.", "01.5", "1e3", "+1.5", "1,5", "").forEach { text ->
            assertEquals("p", assertThrows<PackageFormatException>(text) { NumericExpressions.decimalLiteral(text, "p") }.path)
        }
    }

    /**
     * SPEC-460 Nr. 6: die Zahl der Argumente je numerischer Funktion und Ordnung nach der Tabelle der Signaturen.
     *
     * @spec SPEC-460 Nr. 6
     */
    @Test
    fun `die Stelligkeiten folgen der Tabelle der Signaturen`() {
        assertEquals(
            mapOf(
                "add" to 2..2, "sub" to 2..2, "mul" to 2..2, "div" to 2..2, "abs" to 1..1,
                "min" to 1..Int.MAX_VALUE, "max" to 1..Int.MAX_VALUE, "round" to 1..2, "floor" to 1..1, "ceil" to 1..1,
                "toNumber" to 1..1,
            ),
            NumericExpressions.arithmetic,
        )
        assertEquals(mapOf("lt" to 2..2, "le" to 2..2, "gt" to 2..2, "ge" to 2..2), NumericExpressions.ordering)
        assertTrue(NumericExpressions.isNumber(DataType.INTEGER) && NumericExpressions.isNumber(DataType.DECIMAL))
        assertFalse(NumericExpressions.isNumber(DataType.TEXT))
    }

    /**
     * SPEC-460 Nr. 6: `add`, `sub`, `mul` ergeben `INTEGER`, wenn beide `INTEGER` sind, sonst `DECIMAL`; `div` immer
     * `DECIMAL`; `abs` den Typ des Arguments; `floor` und `ceil` `INTEGER`; `toNumber` aus `TEXT` `DECIMAL`.
     *
     * @spec SPEC-460 Nr. 6
     */
    @Test
    fun `die Ergebnistypen der Rechenarten`() {
        listOf("add", "sub", "mul").forEach { op ->
            assertEquals(DataType.INTEGER, type(op, DataType.INTEGER, DataType.INTEGER), op)
            assertEquals(DataType.DECIMAL, type(op, DataType.INTEGER, DataType.DECIMAL), op)
            assertEquals(DataType.DECIMAL, type(op, DataType.DECIMAL, DataType.INTEGER), op)
        }
        assertEquals(DataType.DECIMAL, type("div", DataType.INTEGER, DataType.INTEGER))
        assertEquals(DataType.INTEGER, type("abs", DataType.INTEGER))
        assertEquals(DataType.DECIMAL, type("abs", DataType.DECIMAL))
        assertEquals(DataType.INTEGER, type("floor", DataType.DECIMAL))
        assertEquals(DataType.INTEGER, type("ceil", DataType.DECIMAL))
        assertEquals(DataType.DECIMAL, type("toNumber", DataType.TEXT))
    }

    /**
     * SPEC-460 Nr. 5 und 6: Ein Argument, das keine Zahl ist, weist die Übergabe mit dem Pfad des Arguments ab.
     *
     * @spec SPEC-460 Nr. 5 und 6
     */
    @Test
    fun `ein Argument ohne Zahl ist mit seinem Pfad abgewiesen`() {
        assertEquals(".args[0]", rejectedAt { type("add", DataType.TEXT, DataType.INTEGER) })
        assertEquals(".args[1]", rejectedAt { type("div", DataType.INTEGER, DataType.BOOLEAN) })
        assertEquals(".args[0]", rejectedAt { type("floor", DataType.DATE) })
        assertEquals(".args[0]", rejectedAt { type("toNumber", DataType.INTEGER) })
        assertEquals(".args[2]", rejectedAt { type("min", DataType.INTEGER, DataType.DECIMAL, DataType.TEXT) })
    }

    /**
     * SPEC-460 Nr. 6: `round` ohne zweites Argument ergibt `INTEGER`, mit einem Literal `INTEGER` von 0 bis 18 `DECIMAL`;
     * ein anderer Wert, ein anderer Typ oder ein Ausdruck an zweiter Stelle ist abgewiesen.
     *
     * @spec SPEC-460 Nr. 6
     */
    @Test
    fun `round verlangt als zweites Argument ein INTEGER-Literal von 0 bis 18`() {
        assertEquals(DataType.INTEGER, type("round", DataType.DECIMAL))
        listOf(0L, 18L).forEach { value ->
            val call = call("round", any, scale(value))
            assertEquals(DataType.DECIMAL, type("round", DataType.DECIMAL, DataType.INTEGER, given = call), value.toString())
        }
        listOf(
            call("round", any, scale(19)),
            call("round", any, scale(-1)),
            call("round", any, any),
            call("round", any, Expr.Literal(AttributeType.TEXT, TypedValue.Text("2"))),
        ).forEach { call ->
            assertEquals(".args[1]", rejectedAt { type("round", DataType.DECIMAL, DataType.INTEGER, given = call) })
        }
    }

    /**
     * SPEC-460 Nr. 6: `min` und `max` nehmen mindestens zwei Zahlen (`INTEGER`, wenn alle `INTEGER`) oder eine Sammlung
     * von Zahlen (Typ ihrer Elemente); ein einzelnes Argument, das keine numerische Liste ist, ist abgewiesen.
     *
     * @spec SPEC-460 Nr. 6
     */
    @Test
    fun `min und max nehmen Zahlen oder eine numerische Sammlung`() {
        listOf("min", "max").forEach { op ->
            assertEquals(DataType.INTEGER, type(op, DataType.INTEGER, DataType.INTEGER), op)
            assertEquals(DataType.DECIMAL, type(op, DataType.INTEGER, DataType.DECIMAL), op)
            assertEquals(DataType.INTEGER, type(op, DataType.LIST, element = DataType.INTEGER), op)
            assertEquals(DataType.DECIMAL, type(op, DataType.LIST, element = DataType.DECIMAL), op)
            assertEquals(".args[0]", rejectedAt { type(op, DataType.LIST, element = DataType.TEXT) })
            assertEquals(".args[0]", rejectedAt { type(op, DataType.LIST) })
            assertEquals(".args[0]", rejectedAt { type(op, DataType.INTEGER, element = DataType.INTEGER) })
        }
    }

    /**
     * SPEC-460 Nr. 7: Verglichen wird der Zahlenwert (`1.0` gleicht `1`); ein Text ist keine Zahl und gleicht keiner.
     * `equal` ist `eq` für jeden Typ: Nach Nr. 6 und Nr. 8 vergleicht `eq` zwei `TEXT` nach Codepunkten, ohne
     * Normalisierung, sodass `é` als ein Codepunkt nicht `e` mit Akzentzeichen gleicht.
     *
     * @spec SPEC-460 Nr. 7 und 8 Zahlenvergleich und Textgleichheit ohne Normalisierung
     */
    @Test
    fun `Vergleich nach dem Zahlenwert ueber INTEGER und DECIMAL`() {
        assertTrue(NumericExpressions.equal(int(1), dec("1.0")))
        assertFalse(NumericExpressions.equal(int(1), dec("1.000000000000000001")))
        assertEquals(1, NumericExpressions.compare(int(2), dec("1.5"))!!.coerceIn(-1, 1))
        assertEquals(-1, NumericExpressions.compare(dec("-2.5"), int(-2))!!.coerceIn(-1, 1))
        assertNull(NumericExpressions.compare(TypedValue.Text("1"), int(1)))
        assertNull(NumericExpressions.compare(int(1), TypedValue.Text("1")))
        assertFalse(NumericExpressions.equal(int(1), TypedValue.Text("1")))
        assertTrue(NumericExpressions.equal(TypedValue.Text("a"), TypedValue.Text("a")))
        assertFalse(NumericExpressions.equal(TypedValue.Text("a"), TypedValue.Text("b")))
        assertFalse(NumericExpressions.equal(TypedValue.Text("\u00e9"), TypedValue.Text("e\u0301")))
    }

    /**
     * SPEC-460 Nr. 6: `lt`, `le`, `gt`, `ge` bewerten die Ordnung, Gleichheit gehört zu `le` und `ge`.
     *
     * @spec SPEC-460 Nr. 6
     */
    @Test
    fun `die Ordnung bewertet kleiner, gleich und groesser`() {
        val expected = mapOf(
            "lt" to listOf(true, false, false), "le" to listOf(true, true, false),
            "gt" to listOf(false, false, true), "ge" to listOf(false, true, true),
        )
        expected.forEach { (op, results) ->
            assertEquals(results, listOf(-1, 0, 1).map { NumericExpressions.ordered(op, it) }, op)
        }
    }

    /**
     * SPEC-460 Nr. 6 und 7 a): `add`, `sub`, `mul` rechnen exakt, `INTEGER` mit `INTEGER` bleibt `INTEGER`; ein
     * `INTEGER`-Ergebnis außerhalb von 64 Bit ist `EVALUATION_ERROR`.
     *
     * @spec SPEC-460 Nr. 6 und 7 a)
     */
    @Test
    fun `Grundrechenarten exakt und INTEGER in 64 Bit`() {
        assertEquals(int(5), eval("add", int(2), int(3)))
        assertEquals(int(-1), eval("sub", int(2), int(3)))
        assertEquals(int(6), eval("mul", int(2), int(3)))
        assertEquals(dec("0.3"), eval("add", dec("0.1"), dec("0.2")))
        assertEquals(dec("5.5"), eval("add", int(2), dec("3.5")))
        assertTrue(eval("add", int(2), dec("3.0")) is ObjectValue.Decimal)
        assertEquals(int(Long.MAX_VALUE), eval("add", int(Long.MAX_VALUE - 1), int(1)))
        evaluationError { eval("add", int(Long.MAX_VALUE), int(1)) }
        evaluationError { eval("sub", int(Long.MIN_VALUE), int(1)) }
        evaluationError { eval("mul", int(Long.MAX_VALUE), int(2)) }
    }

    /**
     * SPEC-460 Nr. 7 a) und b): `div` ergibt `DECIMAL`, gerundet auf 18 Nachkommastellen, bei genau der Hälfte von null
     * weg; eine Division durch null ist `EVALUATION_ERROR`.
     *
     * @spec SPEC-460 Nr. 7 a) und b)
     */
    @Test
    fun `div rundet auf 18 Stellen von null weg und weist die Division durch null ab`() {
        assertEquals(dec("0.5"), eval("div", int(1), int(2)))
        assertEquals(dec("2"), eval("div", int(4), int(2)))
        assertTrue(eval("div", int(4), int(2)) is ObjectValue.Decimal)
        assertEquals(dec("0.333333333333333333"), eval("div", int(1), int(3)))
        assertEquals(dec("0.666666666666666667"), eval("div", int(2), int(3)))
        val half = int(2_000_000_000_000_000_000)
        assertEquals(dec("0.000000000000000001"), eval("div", int(1), half))
        assertEquals(dec("-0.000000000000000001"), eval("div", int(-1), half))
        evaluationError { eval("div", int(1), int(0)) }
        evaluationError { eval("div", dec("1.5"), dec("0.0")) }
    }

    /**
     * SPEC-460 Nr. 7 b): `round` rundet auf die verlangten Stellen, ohne zweites Argument auf eine Ganzzahl, bei genau der
     * Hälfte von null weg; `floor` nach minus, `ceil` nach plus unendlich; `abs` behält den Typ.
     *
     * @spec SPEC-460 Nr. 7 b)
     */
    @Test
    fun `round, floor, ceil und abs`() {
        assertEquals(int(3), eval("round", dec("2.5")))
        assertEquals(int(-3), eval("round", dec("-2.5")))
        assertEquals(int(2), eval("round", dec("2.49")))
        assertEquals(int(7), eval("round", int(7)))
        assertEquals(dec("1.01"), eval("round", dec("1.005"), int(2)))
        assertEquals(dec("-1.01"), eval("round", dec("-1.005"), int(2)))
        assertEquals(dec("3"), eval("round", dec("2.5"), int(0)))
        assertTrue(eval("round", dec("2.5"), int(0)) is ObjectValue.Decimal)
        assertEquals(int(-2), eval("floor", dec("-1.5")))
        assertEquals(int(1), eval("floor", dec("1.5")))
        assertEquals(int(-1), eval("ceil", dec("-1.5")))
        assertEquals(int(2), eval("ceil", dec("1.5")))
        assertEquals(int(4), eval("ceil", int(4)))
        assertEquals(int(3), eval("abs", int(-3)))
        assertEquals(dec("1.5"), eval("abs", dec("-1.5")))
        evaluationError { eval("abs", int(Long.MIN_VALUE)) }
    }

    /**
     * SPEC-460 Nr. 6 und 10: `min` und `max` über Zahlen (`INTEGER`, wenn alle `INTEGER`) oder über eine Sammlung; einer
     * leeren Sammlung fehlt das Ergebnis.
     *
     * @spec SPEC-460 Nr. 6 und 10 Ergebnis von min und max, auch bei leerer Sammlung
     */
    @Test
    fun `min und max ueber Zahlen und Sammlungen, eine leere Sammlung ergibt keinen Wert`() {
        assertEquals(int(2), eval("min", int(3), int(2)))
        assertEquals(int(3), eval("max", int(3), int(2)))
        assertEquals(dec("1.5"), eval("min", int(3), dec("1.5")))
        assertEquals(dec("3"), eval("max", int(3), dec("1.5")))
        assertTrue(eval("max", int(3), dec("1.5")) is ObjectValue.Decimal)
        assertEquals(int(1), eval("min", ObjectValue.IntegerList(listOf(3, 1, 2))))
        assertEquals(int(3), eval("max", ObjectValue.IntegerList(listOf(3, 1, 2))))
        val decimals = ObjectValue.DecimalList(listOf(BigDecimal("0.5"), BigDecimal("-1.25")))
        assertEquals(dec("-1.25"), eval("min", decimals))
        assertEquals(dec("0.5"), eval("max", decimals))
        assertNull(eval("min", ObjectValue.IntegerList(emptyList())))
        assertNull(eval("max", ObjectValue.DecimalList(emptyList())))
    }

    /**
     * SPEC-460 Nr. 6 und 7 a): `toNumber` liest `-?[0-9]+(\.[0-9]+)?` als `DECIMAL`, jeden anderen Text nicht.
     *
     * @spec SPEC-460 Nr. 6 und 7 a)
     */
    @Test
    fun `toNumber liest allein die Zahlentextform`() {
        assertEquals(dec("12.5"), eval("toNumber", TypedValue.Text("12.50")))
        assertEquals(dec("-0.5"), eval("toNumber", TypedValue.Text("-0.5")))
        assertEquals(dec("7"), eval("toNumber", TypedValue.Text("007")))
        listOf("1.", ".5", "1e3", "", " 1", "+1", "1,5").forEach { text ->
            evaluationError { eval("toNumber", TypedValue.Text(text)) }
        }
    }

    /**
     * SPEC-460 Nr. 7 a): Ein `DECIMAL` mit mehr als 38 Stellen (ohne führende und abschließende Nullen) ist
     * `EVALUATION_ERROR`; 38 Stellen sind zulässig, im Ergebnis wie in einer Sammlung.
     *
     * @spec SPEC-460 Nr. 7 a)
     */
    @Test
    fun `ein DECIMAL hat hoechstens 38 Stellen`() {
        val digits38 = dec("9999999999999999999999999999999999999.9")
        assertEquals(digits38, eval("mul", digits38, int(1)))
        evaluationError { eval("add", digits38, dec("0.01")) }
        NumericExpressions.checkDigits(ObjectValue.DecimalList(listOf(digits38.value, BigDecimal("0.10"))))
        NumericExpressions.checkDigits(null)
        evaluationError {
            NumericExpressions.checkDigits(ObjectValue.DecimalList(listOf(BigDecimal("0.1"), BigDecimal("1${"0".repeat(37)}.1"))))
        }
        evaluationError { NumericExpressions.checkDigits(dec("0.${"1".repeat(39)}")) }
    }

    /**
     * SPEC-460 Nr. 7 a): Die Grenze von 38 Stellen gilt für jedes `DECIMAL`-Ergebnis. `toNumber` liest einen Text mit 39
     * Stellen nicht; führende und abschließende Nullen zählen nicht mit. `div` mit 21 Vorkommastellen ergibt mit 18
     * Nachkommastellen 39 Stellen. `min` und `max` liefern ein Argument bzw. Element, auch nach `DECIMAL` gewandelt, ohne
     * Stellengrenze; erst ein daraus berechneter Wert hält sie.
     *
     * @spec SPEC-460 Nr. 7 a)
     */
    @Test
    fun `jedes DECIMAL-Ergebnis haelt die 38 Stellen`() {
        val digits38 = "1".repeat(38)
        assertEquals(dec(digits38), eval("toNumber", TypedValue.Text(digits38)))
        assertEquals(dec(digits38), eval("toNumber", TypedValue.Text("000$digits38.000")))
        assertEquals(dec("1${"0".repeat(60)}"), eval("toNumber", TypedValue.Text("1${"0".repeat(60)}")))
        evaluationError { eval("toNumber", TypedValue.Text("1".repeat(39))) }
        evaluationError { eval("toNumber", TypedValue.Text("${"1".repeat(20)}.${"1".repeat(19)}")) }

        assertEquals(dec("33333333333333333333.333333333333333333"), eval("div", dec("1${"0".repeat(20)}"), int(3)))
        evaluationError { eval("div", dec("1${"0".repeat(21)}"), int(3)) }

        val wide = ObjectValue.DecimalList(listOf(BigDecimal("1"), BigDecimal("1".repeat(39))))
        val digits39 = dec("1".repeat(39))
        assertEquals(digits39, eval("max", wide))
        assertEquals(dec("1"), eval("min", wide))
        assertEquals(digits39, eval("min", ObjectValue.DecimalList(listOf(digits39.value))))
        assertEquals(digits39, eval("max", digits39, int(1)))
        assertEquals(dec("-${"1".repeat(39)}"), eval("min", int(1), dec("-${"1".repeat(39)}")))
        evaluationError { eval("add", checkNotNull(eval("max", wide)), int(0)) }
    }
}
