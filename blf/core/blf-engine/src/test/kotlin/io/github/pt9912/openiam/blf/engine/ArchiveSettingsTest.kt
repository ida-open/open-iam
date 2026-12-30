package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ArchivePolicy
import io.github.pt9912.openiam.blf.api.AuditDecisionJustification
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ArchiveSettingsTest {
    private val flag = "archive.disabled"
    private val key = "archive.disabledJustification"
    private val reference = "Z9.-_:/a"
    private val off = ArchivePolicy(true, reference)
    private val config = mapOf(flag to "true", key to reference)

    /**
     * @spec SPEC-411 Nr. 10 a) · Schlüssel, Richtlinienobjekt, Widerspruch und Standard
     */
    @Test
    fun `Konfiguration und Code wirken einzeln und gemeinsam nur übereinstimmend`() {
        val active = ArchiveSettings(emptyMap(), null)
        assertFalse(active.disabled)
        assertNull(active.validate(null, true, true, true))
        assertNull(ArchiveSettings(mapOf(flag to "false"), ArchivePolicy()).validate(null, true, true, true))
        for (settings in listOf(ArchiveSettings(config, null), ArchiveSettings(emptyMap(), off), ArchiveSettings(config, off))) {
            assertTrue(settings.disabled)
            assertEquals(AuditDecisionJustification(reference), settings.validate("Werk", false, false, false))
        }
        reject(flag, ArchiveSettings(config, ArchivePolicy(false, reference)))
        reject(flag, ArchiveSettings(mapOf(flag to "false", key to reference), off))
        reject(flag, ArchiveSettings(mapOf(flag to "kein Wahrheitswert"), null))
        reject(key, ArchiveSettings(config, off.copy(justification = "andere")))
        reject(key, ArchiveSettings(config, ArchivePolicy(true)))
        reject(key, ArchiveSettings(mapOf(key to reference), null), bound = true)
        reject(key, ArchiveSettings(emptyMap(), ArchivePolicy(false, reference)), bound = true)
    }

    /** @spec SPEC-411 Nr. 10 a) · jede Bindung schließt die Abschaltung aus */
    @Test
    fun `jede einzelne Bindung ist mit Abschaltung ungültig`() {
        for (binding in 0..2) {
            val failure = assertThrows<InitializationFailed> {
                ArchiveSettings(config, null).validate("Werk", binding == 0, binding == 1, binding == 2)
            }
            assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, failure.code)
            assertEquals(flag, failure.parameter)
        }
    }

    /** @spec SPEC-411 Nr. 10 a) · Länge und Zeichen der Referenz in Konfiguration und Code */
    @Test
    fun `die Referenz ist weder Freitext noch ein leerer oder zu langer Verweis`() {
        val alphabet = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789._:/-"
        for (reason in listOf("x", alphabet, reference.repeat(16))) {
            val configured = ArchiveSettings(mapOf(flag to "true", key to reason), null)
            val policy = ArchiveSettings(emptyMap(), ArchivePolicy(true, reason))
            for (settings in listOf(configured, policy)) {
                assertEquals(reason, settings.validate("Werk", false, false, false)?.justification)
            }
        }
        for (invalid in listOf(null, "", "x".repeat(129), " ", "ä", "a\nb", "a+b", "a ")) {
            val configured = if (invalid == null) mapOf(flag to "true") else mapOf(flag to "true", key to invalid)
            reject(key, ArchiveSettings(configured, null))
            reject(key, ArchiveSettings(emptyMap(), ArchivePolicy(true, invalid)))
        }
    }

    /** @spec SPEC-354 · Pflicht, Länge und Alphabet bei Abschaltung */
    @Test
    fun `die Kennung der Installation ist bei Abschaltung Pflicht`() {
        val settings = ArchiveSettings(config, off)
        for (id in listOf("A", "aZ9_".repeat(15) + "-012")) {
            assertEquals(reference, settings.validate(id, false, false, false)?.justification)
        }
        for (id in listOf(null, "", "ä", "xx.yy", "x".repeat(65))) {
            val failure = assertThrows<InitializationFailed> { settings.validate(id, false, false, false) }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
            assertEquals("INSTALLATION_ID", failure.parameter)
        }
    }

    private fun reject(parameter: String, settings: ArchiveSettings, bound: Boolean = false) {
        val failure = assertThrows<InitializationFailed> { settings.validate("Werk", bound, bound, false) }
        assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, failure.code)
        assertEquals(parameter, failure.parameter)
    }
}
