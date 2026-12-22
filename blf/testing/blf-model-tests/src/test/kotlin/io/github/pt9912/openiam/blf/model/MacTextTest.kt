package io.github.pt9912.openiam.blf.model

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class MacTextTest {
    /** @spec SPEC-362 Nr. 5 · SPEC-346 Nr. 2 b) Base64url ohne Füllzeichen von genau 32 Bytes */
    @Test
    fun `32 Bytes haben genau einen Text aus 43 Zeichen`() {
        for (bytes in listOf(ByteArray(32), ByteArray(32) { -1 }, ByteArray(32) { (it * 37).toByte() })) {
            val text = MacText.of(bytes)
            assertEquals(43, text.length)
            assertTrue(MacText.isCanonical(text))
            assertArrayEquals(bytes, MacText.bytes(text))
        }
        assertEquals("_".repeat(42) + "8", MacText.of(ByteArray(32) { -1 }))
        for (size in listOf(31, 33)) assertThrows<IllegalArgumentException> { MacText.of(ByteArray(size)) }
    }

    /** @spec SPEC-362 Nr. 5 jeder andere Text ist außerhalb der Form */
    @Test
    fun `Hex, andere Längen, Füllzeichen, fremde Zeichen und Restbits sind keine Suchwerte`() {
        val valid = "A".repeat(43)
        assertTrue(MacText.isCanonical(valid))
        for (invalid in listOf("", "x", "a".repeat(64), "A".repeat(42), "A".repeat(44), "$valid=", "A".repeat(42) + "=",
            "+" + "A".repeat(42), "A".repeat(42) + "B", "$valid\n")) {
            assertFalse(MacText.isCanonical(invalid), invalid)
            assertThrows<IllegalArgumentException> { MacText.bytes(invalid) }
        }
    }
}
