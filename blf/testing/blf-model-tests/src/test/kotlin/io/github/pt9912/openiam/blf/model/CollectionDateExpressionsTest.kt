package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDate
import java.time.Instant

/** @spec SPEC-460 Nr. 3 c), 4, 6 und 9 */
class CollectionDateExpressionsTest {
    private fun read(json: String) = RulePackageReader.readPolicyExpression(PackageJson.parse(json.toByteArray()), "$.value")

    /** @spec SPEC-460 Nr. 4 */
    @Test
    fun `jede Elementart ist auch in der leeren Sammlung typisiert`() {
        val forms = mapOf(
            DataType.TEXT to "\"a\"", DataType.INTEGER to "\"1\"", DataType.DECIMAL to "\"1.5\"",
            DataType.BOOLEAN to "true", DataType.DATE to "\"2024-02-29\"", DataType.DATETIME to "\"2024-02-29T03:04:05.000001Z\"",
            DataType.UUID to "\"00000000-0000-4000-8000-000000000001\"", DataType.ENUM to "\"OPEN\"",
        )
        for ((type, value) in forms) {
            for (items in listOf("", value)) {
                val result = read("""{"op":"literal","type":"LIST<$type>","value":[$items]}""") as Expr.ListLiteral
                assertEquals(type, result.value.elementType)
                assertEquals(if (items.isEmpty()) 0 else 1, result.value.elements.size)
            }
        }
        listOf("LIST<LIST<TEXT>>", "LIST<UNKNOWN>").forEach { type ->
            assertEquals("$.value.type", assertThrows<PackageFormatException> {
                read("""{"op":"literal","type":"$type","value":[]}""")
            }.path)
        }
        listOf("null", "false", "\"nicht-zahl\"").forEach { value ->
            assertThrows<PackageFormatException> { read("""{"op":"literal","type":"LIST<INTEGER>","value":[$value]}""") }
        }
    }

    /** @spec SPEC-460 Nr. 3 d) */
    @Test
    fun `Name gilt je Quelle und Kontext`() {
        val forms = mapOf("resource" to "offerId", "target" to "relationTypeId", "subject" to "approvalRequired",
            "principal" to "principalId", "call" to "proof.attestation.keyBound")
        forms.forEach { (source, name) ->
            assertFalse(RulePackageReader.IDENTIFIER.matches(name), name)
            val expression = read("""{"op":"attr","source":"$source","name":"$name"}""") as Expr.Attr
            assertEquals(if (source == "resource") name else "$source.$name", expression.name)
            assertEquals("$.value.name", assertThrows<PackageFormatException> {
                read("""{"op":"attr","source":"$source","name":"Invalid-Name"}""")
            }.path)
        }
        val longest = "a" + "B".repeat(39)
        for (source in listOf("resource", "target", "subject")) {
            val expression = read("""{"op":"attr","source":"$source","name":"$longest"}""") as Expr.Attr
            assertEquals(if (source == "resource") longest else "$source.$longest", expression.name)
            assertEquals("$.value.name", assertThrows<PackageFormatException> {
                read("""{"op":"attr","source":"$source","name":"${longest}B"}""")
            }.path)
        }
        assertThrows<PackageFormatException> { read("""{"op":"attr","source":"resource","name":"${'$'}id"}""") }
    }

    private fun integer(n: Long) = TypedValue.Integer(n)
    private fun day(s: String) = ObjectValue.Date(LocalDate.parse(s))
    private fun at(s: String) = ObjectValue.DateTime(Instant.parse(s))
    private fun add(value: ObjectValue, amount: Long, unit: String) =
        DateExpressions.evaluate("dateAdd", listOf(value, integer(amount), TypedValue.Text(unit)))
    private fun diff(left: ObjectValue, right: ObjectValue, unit: String) =
        DateExpressions.evaluate("dateDiff", listOf(left, right, TypedValue.Text(unit)))

    /** @spec SPEC-460 Nr. 9 */
    @Test
    fun `Kalenderende und volle Einheiten folgen UTC`() {
        assertEquals(day("2026-02-28"), add(day("2026-01-31"), 1, "MONTHS"))
        assertEquals(day("2025-02-28"), add(day("2024-02-29"), 1, "YEARS"))
        assertEquals(day("2026-01-31"), add(day("2026-02-01"), -1, "DAYS"))
        assertEquals(day("2026-01-18"), add(day("2026-01-25"), -1, "WEEKS"))
        assertEquals(integer(0), diff(day("2026-01-31"), day("2026-02-28"), "MONTHS"))
        assertEquals(integer(-1), diff(day("2026-03-31"), day("2026-02-28"), "MONTHS"))
        val start = at("2026-01-01T10:00:00.000001Z")
        val next = at("2026-02-01T10:00:00.000000Z")
        assertEquals(integer(0), diff(start, next, "MONTHS"))
        assertEquals(integer(0), diff(next, start, "MONTHS"))
        assertEquals(at("2026-01-01T11:00:00.000001Z"), add(start, 1, "HOURS"))
        assertEquals(at("2026-01-01T09:59:00.000001Z"), add(start, -1, "MINUTES"))
        assertEquals(integer(1), diff(start, add(start, 1, "SECONDS"), "SECONDS"))
    }

    /** @spec SPEC-460 Nr. 9 */
    @Test
    fun `Ergebnisjahr und Kalenderform werden geprueft`() {
        listOf(day("0001-01-01") to -1L, day("9999-12-31") to 1L).forEach { (value, amount) ->
            assertEquals(ErrorCode.EVALUATION_ERROR, assertThrows<BlfException> { add(value, amount, "DAYS") }.code)
        }
        assertThrows<PackageFormatException> { read("""{"op":"literal","type":"DATE","value":"2026-02-29"}""") }
        assertThrows<PackageFormatException> { read("""{"op":"literal","type":"DATETIME","value":"2026-01-01T00:00:00.0000001Z"}""") }
    }

    /** @spec SPEC-460 Nr. 3 c), 4, 6 */
    @Test
    fun `jede Elementart liefert dieselbe Sammlungsrelation mit leerem und mehrfachem Wert`() {
        val pairs = mapOf(
            DataType.TEXT to (TypedValue.Text("b") to TypedValue.Text("a")),
            DataType.INTEGER to (integer(2) to integer(1)),
            DataType.DECIMAL to (ObjectValue.Decimal("2.00".toBigDecimal()) to ObjectValue.Decimal("1.0".toBigDecimal())),
            DataType.BOOLEAN to (TypedValue.Bool(true) to TypedValue.Bool(false)),
            DataType.DATE to (day("2026-03-01") to day("2026-02-28")),
            DataType.DATETIME to (at("2026-03-01T00:00:00Z") to at("2026-02-28T23:59:59Z")),
            DataType.UUID to (TypedValue.Text("00000000-0000-4000-8000-000000000002") to
                TypedValue.Text("00000000-0000-4000-8000-000000000001")),
            DataType.ENUM to (TypedValue.Text("OPEN") to TypedValue.Text("CLOSED")),
        )
        for ((type, pair) in pairs) {
            val (larger, smaller) = pair
            val values = ExpressionCollection(type, listOf(larger, smaller, larger))
            val empty = ExpressionCollection(type, emptyList())
            fun invoke(op: String, vararg args: ExpressionValue) = CollectionExpressions.evaluate(op, args.toList()) {}
            assertEquals(ExpressionCollection(type, listOf(smaller, larger, larger)),
                CollectionExpressions.sorted(type, values.elements))
            assertEquals(ExpressionCollection(type, listOf(larger, smaller)), invoke("distinct", values))
            assertEquals(TypedValue.Integer(3).expressionValue(), invoke("size", values))
            assertEquals(TypedValue.Bool(true).expressionValue(), invoke("isEmpty", empty))
            assertEquals(TypedValue.Bool(true).expressionValue(),
                invoke("containsItem", values, ExpressionValue.Portable(smaller)))
            assertEquals(TypedValue.Bool(false).expressionValue(),
                invoke("in", ExpressionValue.Portable(smaller), empty))
        }
    }

}
