package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.iam.api.Endpoint
import io.github.pt9912.openiam.iam.api.TargetTimeouts
import io.github.pt9912.openiam.iam.connector.keycloak.KeycloakTarget
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import java.time.Duration

/** Konfiguration der Basiskomposition ohne Datenbank. */
class BasiskompositionTest {
    @Test
    fun `das Schreibbudget des Ziels keycloak folgt den Zeitgrenzen seines Connectors`() {
        val timeouts = TargetTimeouts(connect = Duration.ofSeconds(2), request = Duration.ofSeconds(200))
        val connector = KeycloakTarget({ _ -> error("nicht aufgerufen") }, timeouts = timeouts)

        val binding = Basiskomposition.keycloak(Endpoint("https", "ziel.invalid", 443), connector)

        assertSame(timeouts, binding.timeouts)
    }
}
