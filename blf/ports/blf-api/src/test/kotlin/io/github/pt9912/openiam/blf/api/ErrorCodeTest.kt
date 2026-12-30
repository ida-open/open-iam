package io.github.pt9912.openiam.blf.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Die Fehlercodes der Verweisfunktionen, der führenden Quelle, des Mandantenkontexts, der Gleichheitsauswahl, der
 * Zuordnung, der Konfiguration der Pseudonymisierung, der Betreiberbindung und der IAM-Ports (Mandanten,
 * Verantwortliche, Lebenszyklus, Principals, Quellen) stehen in der Menge; ihre Namen sind der Wert nach außen.
 */
class ErrorCodeTest {
    private val referenceCodes = listOf(
        "REFERENCE_STATE_CHANGED",
        "REFERENCE_NAME_IN_USE",
        "CONNECTOR_CONFIGURATION_INVALID",
        "PRINCIPAL_KEY_UNAVAILABLE",
    )

    private val sourceCodes = listOf(
        "SOURCE_UNAVAILABLE",
        "SOURCE_FORMAT_INVALID",
        "SOURCE_LIMIT_EXCEEDED",
        "SOURCE_COLUMN_MISSING",
    )

    private val iamPortCodes = listOf(
        "TENANT_ID_INVALID",
        "TENANT_TRANSITION_INVALID",
        "RESPONSIBLE_INVALID",
        "MANAGER_INVALID",
        "LIFECYCLE_TRANSITION_INVALID",
        "LIFECYCLE_REASON_INVALID",
        "PRINCIPAL_LINK_INVALID",
        "PRINCIPAL_OPENING_INVALID",
        "SOURCE_CONFIGURATION_INVALID",
    )

    private val queryCodes = listOf(
        "TENANT_CONTEXT_AMBIGUOUS",
        "QUERY_ATTRIBUTE_NOT_INDEXED",
        "PSEUDONYM_QUERY_UNSUPPORTED",
    )

    private val identityCodes = listOf("IDENTITY_CONTEXT_MISMATCH")

    private val pseudonymCodes = listOf("PSEUDONYMIZATION_CONFIGURATION_INVALID")

    private val bindingCodes = listOf("OPERATOR_BINDING_INVALID", "OPERATOR_BINDING_ACTOR_MISSING")

    /**
     * Die neun Codes stehen je in der Fehlercode-Tabelle ihrer Festlegung.
     *
     * @spec SPEC-302
     * @spec SPEC-345
     * @spec SPEC-120
     * @spec SPEC-350
     * @spec SPEC-368
     */
    @Test
    fun `die Codes der IAM-Ports sind in der Menge und tragen ihren Namen`() {
        iamPortCodes.forEach { assertEquals(it, ErrorCode.valueOf(it).name) }
    }

    /** @spec SPEC-358 Nr. 1 */
    @Test
    fun `die Codes von SPEC-358 sind in der Menge und tragen ihren Namen`() {
        sourceCodes.forEach { assertEquals(it, ErrorCode.valueOf(it).name) }
    }

    /**
     * @spec SPEC-302
     * @spec SPEC-292
     * @spec SPEC-238 Nr. 3
     */
    @Test
    fun `die Codes von SPEC-302 SPEC-292 und SPEC-238 sind in der Menge und tragen ihren Namen`() {
        queryCodes.forEach { assertEquals(it, ErrorCode.valueOf(it).name) }
    }

    /** @spec SPEC-368 */
    @Test
    fun `die Codes der Betreiberbindung sind in der Menge und tragen ihren Namen`() {
        bindingCodes.forEach { assertEquals(it, ErrorCode.valueOf(it).name) }
    }

    /** @spec SPEC-346 Nr. 3 */
    @Test
    fun `die Codes von SPEC-346 sind in der Menge und tragen ihren Namen`() {
        identityCodes.forEach { assertEquals(it, ErrorCode.valueOf(it).name) }
    }

    /**
     * Die vier Codes stehen in der Menge. `PRINCIPAL_KEY_UNAVAILABLE` nennt SPEC-350 auch für das Entfernen von
     * Verweisen.
     *
     * @spec SPEC-501 Nr. 2
     * @spec SPEC-501 Nr. 6
     * @spec SPEC-501 Nr. 7 c)
     * @spec SPEC-350
     */
    @Test
    fun `die Codes von SPEC-501 sind in der Menge und tragen ihren Namen`() {
        referenceCodes.forEach { assertEquals(it, ErrorCode.valueOf(it).name) }
    }

    /** @spec SPEC-236 Nr. 6 */
    @Test
    fun `der Code zur Konfiguration der Pseudonymisierung ist in der Menge und trägt seinen Namen`() {
        pseudonymCodes.forEach { assertEquals(it, ErrorCode.valueOf(it).name) }
    }

    /** @spec SPEC-204 Nr. 2 Namen der Fehlercodes und Muster des Bezeichners */
    @Test
    fun `jeder Code hat einen eindeutigen Namen im Muster des Fehlerkatalogs`() {
        val names = ErrorCode.entries.map { it.name }
        assertEquals(names.size, names.toSet().size)
        val pattern = Regex("[A-Z][A-Z0-9_]*")
        (names + listOf("X", "X1", "X_")).forEach { assertTrue(pattern.matches(it), it) }
        listOf("", "1X", "x", "X-").forEach { assertFalse(pattern.matches(it), it) }
    }

    /** @spec SPEC-204 Nr. 2 Standardmeldung für jeden Fehlercode */
    @Test
    fun `eine BlfException ohne Meldung traegt den Namen des Codes`() {
        ErrorCode.entries.forEach { assertEquals(it.name, BlfException(it).message) }
    }
}
