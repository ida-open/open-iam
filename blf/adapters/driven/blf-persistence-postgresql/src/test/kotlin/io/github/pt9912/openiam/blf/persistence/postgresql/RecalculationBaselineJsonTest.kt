package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RecalculationBaselineJsonTest {
    /** @spec SPEC-441 Nr. 6 i) · abwesender Ausgangswert und getrennte skalare Wertformen */
    @Test
    fun `Abwesende und skalare Ausgangswerte erhalten ihre Form`() {
        assertNull(RecalculationBaselineJson.read(null))
        assertNull(RecalculationBaselineJson.write(null))
        val scalarForms = listOf(
            "false" to TypedValue.Bool(false),
            Long.MIN_VALUE.toString() to TypedValue.Integer(Long.MIN_VALUE),
            "\"T1.bound-form\"" to TypedValue.Text("T1.bound-form"),
            """{"pseudonymForm":"T1.bound-form"}""" to PseudonymizedValue("T1.bound-form"),
        )

        for ((stored, expected) in scalarForms) {
            assertEquals(expected, RecalculationBaselineJson.read(stored), stored)
            val encoded = requireNotNull(RecalculationBaselineJson.write(expected))
            assertEquals(JsonReader.read(stored), JsonReader.read(encoded), stored)
        }
    }

    /** @spec SPEC-441 Nr. 6 i) · portable Wertformen einschließlich geordneter und leerer Listen */
    @Test
    fun `Portable Ausgangswerte erhalten Typ Reihenfolge und leere Listen`() {
        val values = listOf(
            portable("decimal", "\"2.50\"") to ObjectValue.Decimal(BigDecimal("2.50")),
            portable("date", "\"2026-03-05\"") to ObjectValue.Date(LocalDate.of(2026, 3, 5)),
            portable("dateTime", "\"2026-03-05T07:00:00.123456789Z\"") to
                ObjectValue.DateTime(Instant.parse("2026-03-05T07:00:00.123456789Z")),
            portable("textList", """["zwei","eins","zwei"]""") to ObjectValue.TextList(listOf("zwei", "eins", "zwei")),
            portable("integerList", "[7,-2,7]") to ObjectValue.IntegerList(listOf(7L, -2L, 7L)),
            portable("decimalList", """["-2.00","1.40","-2.00"]""") to
                ObjectValue.DecimalList(listOf(BigDecimal("-2.00"), BigDecimal("1.40"), BigDecimal("-2.00"))),
            portable("textList", "[]") to ObjectValue.TextList(emptyList()),
            portable("integerList", "[]") to ObjectValue.IntegerList(emptyList()),
            portable("decimalList", "[]") to ObjectValue.DecimalList(emptyList()),
        )

        for ((stored, expected) in values) {
            assertEquals(expected, RecalculationBaselineJson.read(stored), stored)
            assertEquals(expected, roundTrip(expected), stored)
        }
    }

    /** @spec SPEC-001 · Dezimalgleichheit nach Wert sowie Vergleich nach Listenreihenfolge und -länge */
    @Test
    fun `Zulässige Dezimaldarstellungen gelten gleich und Listenpositionen bleiben erhalten`() {
        val decimal = portable("decimal", "\"1.4\"")
        val alternate = portable("decimal", "\"1.400\"")
        val list = portable("decimalList", """["1.40","-2.00","1.4"]""")
        val listAlternate = portable("decimalList", """["1.4","-2","1.400"]""")
        val reordered = portable("decimalList", """["-2","1.4","1.4"]""")
        val shortened = portable("decimalList", """["1.4","-2"]""")

        assertEquals(RecalculationBaselineJson.read(decimal), RecalculationBaselineJson.read(alternate))
        assertEquals(RecalculationBaselineJson.read(list), RecalculationBaselineJson.read(listAlternate))
        assertNotEquals(RecalculationBaselineJson.read(list), RecalculationBaselineJson.read(reordered))
        assertNotEquals(RecalculationBaselineJson.read(list), RecalculationBaselineJson.read(shortened))
    }

    /** @spec SPEC-441 Nr. 6 i) · Unicode-Skalarwerte im Text und in Textlisten */
    @Test
    fun `Text und Textliste bewahren Nullzeichen und Zeichen der Zusatzebene`() {
        val text = "eins\u0000🚀"
        val scalar = TypedValue.Text(text)
        val list = ObjectValue.TextList(listOf(text, "zwei"))
        val escapedScalar = """ "eins\u0000\uD83D\uDE80" """
        val escapedList = portable("textList", """["eins\u0000\uD83D\uDE80","zwei"]""")

        assertEquals(scalar, RecalculationBaselineJson.read(escapedScalar))
        assertEquals(list, RecalculationBaselineJson.read(escapedList))
        assertEquals(scalar, roundTrip(scalar))
        assertEquals(list, roundTrip(list))
    }

    /** @spec SPEC-441 Nr. 6 i) · unbestimmte oder ungültige Textwerte sind kein speicherbarer Ausgangswert */
    @Test
    fun `Unbestimmte Werte und ungültiges Unicode im Text werden abgewiesen`() {
        val malformed = "\uD83D"
        for (invalid in listOf(UndeterminedValue, TypedValue.Text(malformed), ObjectValue.TextList(listOf(malformed)))) {
            assertThrows<IllegalArgumentException> { RecalculationBaselineJson.write(invalid) }
        }
        assertThrows<IllegalStateException> { RecalculationBaselineJson.read(""" "\uD83D" """) }
        val invalidList = portable("textList", """["\uD83D"]""")
        assertThrows<IllegalStateException> { RecalculationBaselineJson.read(invalidList) }
    }

    /** @spec SPEC-441 Nr. 6 i) · fehlerhafte gespeicherte Formen werden als Fehler gelesen */
    @Test
    fun `Ungültige Kennung Feldform und Listenelemente werden getrennt abgewiesen`() {
        val invalid = listOf(
            "[]",
            """{"portableBaselineV1":"date"}""",
            """{"portableBaselineV1":"date","value":"2026-03-05","extra":true}""",
            """{"pseudonymForm":1}""",
            portable("unknown", "\"1.4\""),
            portable("decimal", "7"),
            portable("decimal", "\"eins\""),
            portable("date", "\"2026-02-30\""),
            portable("dateTime", "\"2026-03-05\""),
            portable("textList", "\"eins\""),
            portable("textList", "[1]"),
            portable("integerList", """["1"]"""),
            portable("decimalList", """["eins"]"""),
        )

        for (stored in invalid) {
            assertThrows<IllegalStateException>(stored) { RecalculationBaselineJson.read(stored) }
        }
    }

    private fun roundTrip(value: ObjectValue) = RecalculationBaselineJson.read(RecalculationBaselineJson.write(value))

    private fun portable(type: String, payload: String) = """{"portableBaselineV1":"$type","value":$payload}"""
}
