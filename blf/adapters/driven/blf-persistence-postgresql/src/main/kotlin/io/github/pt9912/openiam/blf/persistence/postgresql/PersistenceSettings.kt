package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import java.time.Duration

/**
 * Einstellungen des Vorrats der Verbindungen (SPEC-441 Nr. 2 h)): [connections] ist `PERSISTENCE_CONNECTIONS`
 * (SPEC-514), [connectionWait] `PERSISTENCE_CONNECTION_WAIT` (SPEC-515), [connectionMaxLifetime]
 * `PERSISTENCE_CONNECTION_MAX_LIFETIME` (SPEC-530). Mindestens eine Verbindung, beide Zeiten mehr als 0; sonst ist
 * die Konstruktion [InitializationFailed] mit `INSTALLATION_CONFIGURATION_INVALID` und dem Namen als `parameter`.
 */
data class PersistenceSettings(
    val connections: Int = PERSISTENCE_CONNECTIONS,
    val connectionWait: Duration = PERSISTENCE_CONNECTION_WAIT,
    val connectionMaxLifetime: Duration = PERSISTENCE_CONNECTION_MAX_LIFETIME,
) {
    init {
        requireValid(connections >= 1, "PERSISTENCE_CONNECTIONS")
        requireValid(connectionWait.isPositive, "PERSISTENCE_CONNECTION_WAIT")
        requireValid(connectionMaxLifetime.isPositive, "PERSISTENCE_CONNECTION_MAX_LIFETIME")
    }

    private fun requireValid(valid: Boolean, parameter: String) {
        if (!valid) throw InitializationFailed(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, parameter = parameter)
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
