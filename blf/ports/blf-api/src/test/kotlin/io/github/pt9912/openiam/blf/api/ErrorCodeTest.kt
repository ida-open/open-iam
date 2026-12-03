package io.github.pt9912.openiam.blf.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Die Fehlercodes der Verweisfunktionen (SPEC-501) stehen in der Menge; ihre Namen sind der Wert nach außen. */
class ErrorCodeTest {
    private val referenceCodes = listOf(
        "REFERENCE_STATE_CHANGED",
        "REFERENCE_NAME_IN_USE",
        "CONNECTOR_CONFIGURATION_INVALID",
        "PRINCIPAL_KEY_UNAVAILABLE",
    )

    @Test
    fun `die Codes von SPEC-501 sind in der Menge und tragen ihren Namen`() {
        referenceCodes.forEach { assertEquals(it, ErrorCode.valueOf(it).name) }
    }

    @Test
    fun `jeder Code hat einen eindeutigen Namen aus Grossbuchstaben und Unterstrichen`() {
        val names = ErrorCode.entries.map { it.name }
        assertEquals(names.size, names.toSet().size)
        assertTrue(names.all { Regex("[A-Z][A-Z_]*[A-Z]").matches(it) }, "$names")
    }

    @Test
    fun `eine BlfException ohne Meldung traegt den Namen des Codes`() {
        referenceCodes.forEach { assertEquals(it, BlfException(ErrorCode.valueOf(it)).message) }
    }
}
