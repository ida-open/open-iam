package io.github.pt9912.openiam.blf.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CanonicalJsonTest {
    @Test
    fun `Schluessel sortiert, ohne Leerzeichen, Steuerzeichen maskiert`() {
        val json = CanonicalJson.write(mapOf("b" to 1L, "a" to listOf("x\"y", null, true), "c" to "\n"))
        assertEquals("""{"a":["x\"y",null,true],"b":1,"c":"\n"}""", json)
    }

    @Test
    fun `Maskierung nach RFC 8785, Kurzformen fuer b t n f r, sonst u00xx, DEL und Schraegstrich unmaskiert`() {
        val text = "\b\t\n\u000C\r\u0001\u001f\u007f/\\\"é"
        assertEquals("\"\\b\\t\\n\\f\\r\\u0001\\u001f\u007f/\\\\\\\"é\"", CanonicalJson.write(text))
    }

    @Test
    fun `ein fremder Wert ist ein Fehler`() {
        assertThrows<IllegalArgumentException> { CanonicalJson.write(mapOf("a" to 1.5)) }
    }

    @Test
    fun `SHA-256 der leeren Zeichenfolge`() {
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", Sha256.hex(""))
    }
}
