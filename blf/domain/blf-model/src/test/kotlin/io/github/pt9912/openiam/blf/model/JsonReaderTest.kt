package io.github.pt9912.openiam.blf.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal

class JsonReaderTest {
    @Test
    fun `liest, was CanonicalJson schreibt`() {
        val value = mapOf(
            "a" to listOf(1L, -2L, true, false, null, "x\"y\\z\u0001ä"),
            "b" to mapOf("c" to emptyList<Any>(), "d" to emptyMap<String, Any>()),
        )
        assertEquals(value, JsonReader.read(CanonicalJson.write(value)))
    }

    @Test
    fun `liest Leerraum, Escapes und Zahlen mit Bruch`() {
        val value = JsonReader.read(" { \"s\" : \"\\u00e4\\n\\/\" , \"n\" : [ 0 , 1.5 , -2e3 ] } ")
        assertEquals(mapOf("s" to "ä\n/", "n" to listOf(0L, BigDecimal("1.5"), BigDecimal("-2e3"))), value)
    }

    @Test
    fun `weist ungültige Eingaben ab`() {
        val invalid = listOf(
            "", "{", "[1,]", "{\"a\":1,}", "01", "1.", "\"a", "\"\u0001\"", "tru", "{\"a\":1}x", "{\"a\":1,\"a\":2}",
            "\"\\x\"", "\"\\u12\"", "{a:1}", "[1 2]",
        )
        for (text in invalid) {
            assertThrows<IllegalArgumentException>(text) { JsonReader.read(text) }
        }
    }

    @Test
    fun `begrenzt die Verschachtelung`() {
        JsonReader.read("[".repeat(JsonReader.MAX_DEPTH) + "]".repeat(JsonReader.MAX_DEPTH))
        assertThrows<IllegalArgumentException> {
            JsonReader.read("[".repeat(JsonReader.MAX_DEPTH + 2) + "]".repeat(JsonReader.MAX_DEPTH + 2))
        }
    }
}
