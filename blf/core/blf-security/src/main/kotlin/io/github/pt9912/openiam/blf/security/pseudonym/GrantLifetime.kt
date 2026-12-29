package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import java.time.Duration

/** Eine Komposition bindet die Frist einmal beim Aufbau. */
object GrantLifetime {
    val DEFAULT: Duration = Duration.ofHours(1)

    fun validate(ttl: Duration) {
        if (ttl < Duration.ofMinutes(1) || ttl > Duration.ofHours(24)) {
            throw InitializationFailed(
                ErrorCode.PSEUDONYMIZATION_CONFIGURATION_INVALID, parameter = "REIDENTIFICATION_GRANT_TTL",
            )
        }
    }
}
