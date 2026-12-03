package io.github.pt9912.openiam.blf.persistence.postgresql

import java.time.Duration

/**
 * Einstellungen des Vorrats der Verbindungen (SPEC-441 Nr. 2 h)): [connections] ist `PERSISTENCE_CONNECTIONS`
 * (SPEC-514), [connectionWait] `PERSISTENCE_CONNECTION_WAIT` (SPEC-515), [connectionMaxLifetime]
 * `PERSISTENCE_CONNECTION_MAX_LIFETIME` (SPEC-530). Ein ungültiger Wert ist `INSTALLATION_CONFIGURATION_INVALID`.
 */
data class PersistenceSettings(
    val connections: Int = PERSISTENCE_CONNECTIONS,
    val connectionWait: Duration = PERSISTENCE_CONNECTION_WAIT,
    val connectionMaxLifetime: Duration = PERSISTENCE_CONNECTION_MAX_LIFETIME,
) {
    init {
        require(connections >= 1) { "INSTALLATION_CONFIGURATION_INVALID: PERSISTENCE_CONNECTIONS ist mindestens 1" }
        require(connectionWait.isPositive) {
            "INSTALLATION_CONFIGURATION_INVALID: PERSISTENCE_CONNECTION_WAIT ist mehr als 0"
        }
        require(connectionMaxLifetime.isPositive) {
            "INSTALLATION_CONFIGURATION_INVALID: PERSISTENCE_CONNECTION_MAX_LIFETIME ist mehr als 0"
        }
    }

    companion object {
        /** `PERSISTENCE_CONNECTIONS` (SPEC-514). */
        const val PERSISTENCE_CONNECTIONS = 10

        /** `PERSISTENCE_CONNECTION_WAIT` (SPEC-515). */
        val PERSISTENCE_CONNECTION_WAIT: Duration = Duration.ofSeconds(30)

        /** `PERSISTENCE_CONNECTION_MAX_LIFETIME` (SPEC-530). */
        val PERSISTENCE_CONNECTION_MAX_LIFETIME: Duration = Duration.ofMinutes(30)
    }
}
