package io.github.pt9912.openiam.blf.archive.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SecretRef
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ArchiveDatabaseConfigurationTest {
    private val configuration = ArchiveDatabaseConfiguration(
        server = "localhost",
        port = 5432,
        database = "archive",
        schema = "archive",
        writer = SecretRef("archive", "writer"),
        purger = SecretRef("archive", "purger"),
    )

    /**
     * @spec SPEC-416 Voreinstellung des Verbindungsbudgets beträgt fünf Sekunden.
     * @spec SPEC-417 Voreinstellung des Anweisungsbudgets beträgt dreißig Sekunden.
     */
    @Test
    fun setztDieVoreingestelltenZeitbudgets() {
        assertEquals(Duration.ofSeconds(5), configuration.connectTimeout)
        assertEquals(Duration.ofSeconds(30), configuration.statementTimeout)
    }

    /** @spec SPEC-416 Eine Sekunde ist zulässig und der Wert direkt darunter ist ein Konfigurationsfehler. */
    @Test
    fun prueftDieInklusiveUntergrenzeDesVerbindungsbudgets() {
        val minimum = Duration.ofSeconds(1)
        configuration.copy(connectTimeout = minimum).check()

        val failure = assertThrows(BlfException::class.java) {
            configuration.copy(connectTimeout = minimum.minusNanos(1)).check()
        }

        assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, failure.code)
    }

    /** @spec SPEC-417 Eine Sekunde ist zulässig und der Wert direkt darunter ist ein Konfigurationsfehler. */
    @Test
    fun prueftDieInklusiveUntergrenzeDesAnweisungsbudgets() {
        val minimum = Duration.ofSeconds(1)
        configuration.copy(statementTimeout = minimum).check()

        val failure = assertThrows(BlfException::class.java) {
            configuration.copy(statementTimeout = minimum.minusNanos(1)).check()
        }

        assertEquals(ErrorCode.ARCHIVE_CONFIGURATION_INVALID, failure.code)
    }
}
