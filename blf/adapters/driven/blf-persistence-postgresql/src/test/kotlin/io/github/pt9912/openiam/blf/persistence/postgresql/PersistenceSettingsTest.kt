package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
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
     * Der kleinste gültige Wert je Einstellung gilt; ein Wert darunter ist `InitializationFailed` mit dem Code und dem
     * Namen genau dieser Einstellung in `parameter`. Die Prüfung steht im Bau der Einstellungen, vor dem Vorrat, der sie
     * erhält; eine Verbindung ist dann nicht geöffnet.
     *
     * @spec SPEC-441 Nr. 2 h) (1) · ungültiger Wert einer Einstellung des Vorrats
     * @spec SPEC-514 Untergrenze 1
     * @spec SPEC-515 mehr als 0
     * @spec SPEC-530 mehr als 0
     */
    @Test
    fun `die Untergrenzen sind gueltig, ein Wert darunter ist INSTALLATION_CONFIGURATION_INVALID`() {
        PersistenceSettings(connections = 1, connectionWait = Duration.ofNanos(1), connectionMaxLifetime = Duration.ofNanos(1))

        val invalid = listOf<Pair<String, () -> PersistenceSettings>>(
            "PERSISTENCE_CONNECTIONS" to { PersistenceSettings(connections = 0) },
            "PERSISTENCE_CONNECTIONS" to { PersistenceSettings(connections = -1) },
            "PERSISTENCE_CONNECTION_WAIT" to { PersistenceSettings(connectionWait = Duration.ZERO) },
            "PERSISTENCE_CONNECTION_WAIT" to { PersistenceSettings(connectionWait = Duration.ofSeconds(-1)) },
            "PERSISTENCE_CONNECTION_MAX_LIFETIME" to { PersistenceSettings(connectionMaxLifetime = Duration.ZERO) },
            "PERSISTENCE_CONNECTION_MAX_LIFETIME" to
                { PersistenceSettings(connectionMaxLifetime = Duration.ofSeconds(-1)) },
        )
        invalid.forEach { (name, build) ->
            val failure = assertThrows(InitializationFailed::class.java) { build() }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
            assertEquals(name, failure.parameter)
        }
    }
}
