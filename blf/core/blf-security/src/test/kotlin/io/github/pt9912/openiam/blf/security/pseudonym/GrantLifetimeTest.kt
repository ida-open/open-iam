package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Die Konfiguration verwendet für beide Phasen dieselbe Grenze. */
class GrantLifetimeTest {
    /** @spec SPEC-247 · Standard der Frist und beide eingeschlossenen Ränder */
    @Test
    fun `eine Minute bis zu einem Tag sind einschließlich beider Grenzen konfigurierbar`() {
        assertEquals(Duration.ofHours(1), GrantLifetime.DEFAULT)
        GrantLifetime.validate(Duration.ofMinutes(1))
        GrantLifetime.validate(Duration.ofHours(24))
    }

    /** @spec SPEC-236 Nr. 6 · beide Überschreitungen stoppen den Start */
    @Test
    fun `außerhalb der Grenzen meldet der Aufbau den Konfigurationsfehler`() {
        for (limit in listOf(Duration.ofSeconds(59), Duration.ofDays(1).plusSeconds(1))) {
            val rejection = assertThrows<InitializationFailed> { GrantLifetime.validate(limit) }
            assertEquals(ErrorCode.PSEUDONYMIZATION_CONFIGURATION_INVALID, rejection.code)
        }
    }
}
