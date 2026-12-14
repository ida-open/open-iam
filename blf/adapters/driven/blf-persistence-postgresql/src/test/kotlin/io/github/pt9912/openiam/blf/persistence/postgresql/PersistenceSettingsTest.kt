package io.github.pt9912.openiam.blf.persistence.postgresql

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Duration

class PersistenceSettingsTest {
    /**
     * @spec SPEC-514 Zahl der Verbindungen
     * @spec SPEC-515 Wartegrenze
     * @spec SPEC-530 Höchstalter
     */
    @Test
    fun `die Grundeinstellung ist die der Spezifikation`() {
        val settings = PersistenceSettings()
        assertEquals(10, settings.connections)
        assertEquals(Duration.ofSeconds(30), settings.connectionWait)
        assertEquals(Duration.ofMinutes(30), settings.connectionMaxLifetime)
    }

    /**
     * Die Ausnahme `IllegalArgumentException` mit dem Code am Anfang der Meldung gilt so im Code; die Stellen nennen
     * den Code `INSTALLATION_CONFIGURATION_INVALID`, nicht den Ausnahmetyp.
     *
     * @spec SPEC-514 Untergrenze 1
     * @spec SPEC-515 mehr als 0
     * @spec SPEC-530 mehr als 0
     */
    @Test
    fun `die Untergrenzen sind gueltig, ein Wert darunter ist INSTALLATION_CONFIGURATION_INVALID`() {
        PersistenceSettings(connections = 1, connectionWait = Duration.ofNanos(1), connectionMaxLifetime = Duration.ofNanos(1))

        val invalid = listOf(
            { PersistenceSettings(connections = 0) },
            { PersistenceSettings(connections = -1) },
            { PersistenceSettings(connectionWait = Duration.ZERO) },
            { PersistenceSettings(connectionWait = Duration.ofSeconds(-1)) },
            { PersistenceSettings(connectionMaxLifetime = Duration.ZERO) },
            { PersistenceSettings(connectionMaxLifetime = Duration.ofSeconds(-1)) },
        )
        invalid.forEach { build ->
            val failure = assertThrows(IllegalArgumentException::class.java) { build() }
            assertTrue(failure.message.orEmpty().startsWith("INSTALLATION_CONFIGURATION_INVALID: "))
        }
    }

    @Test
    fun `die Meldung nennt den Wert, der ungueltig ist`() {
        val names = mapOf(
            "PERSISTENCE_CONNECTIONS" to { PersistenceSettings(connections = 0) },
            "PERSISTENCE_CONNECTION_WAIT" to { PersistenceSettings(connectionWait = Duration.ZERO) },
            "PERSISTENCE_CONNECTION_MAX_LIFETIME" to { PersistenceSettings(connectionMaxLifetime = Duration.ZERO) },
        )
        names.forEach { (name, build) ->
            assertTrue(assertThrows(IllegalArgumentException::class.java) { build() }.message.orEmpty().contains("$name ist"))
        }
    }
}
