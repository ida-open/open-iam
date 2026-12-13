package io.github.pt9912.openiam.blf.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import java.security.KeyPairGenerator
import java.util.Base64
import java.util.HexFormat

/**
 * Die vier Arten von `SecretValue` und ihre Textform.
 *
 * @spec SPEC-095 f)
 */
class SecretValueTest {
    /** @spec SPEC-095 f) (3) */
    @Test
    fun `die Textform der Art PASSWORD nennt die Art und kein Passwort`() {
        val text = SecretValue.Password("test-passwort-4711").toString()

        assertEquals("Password", text)
    }

    /** @spec SPEC-095 f) (3) */
    @Test
    fun `die Textform der Art BEARER_TOKEN nennt die Art und kein Token`() {
        val text = SecretValue.BearerToken("test-token-4711").toString()

        assertEquals("BearerToken", text)
    }

    /** @spec SPEC-095 f) (3) */
    @Test
    fun `die Textform der Art CLIENT_CREDENTIALS nennt die Art, weder clientId noch Geheimnis`() {
        val text = SecretValue.ClientCredentials("test-client", "test-geheimnis-4711").toString()

        assertEquals("ClientCredentials", text)
        assertFalse(text.contains("test-client"))
        assertFalse(text.contains("test-geheimnis-4711"))
    }

    /** @spec SPEC-095 f) (3) */
    @Test
    fun `die Textform der Art KEY_AND_CERTIFICATE_CHAIN nennt keinen Teil des Schluessels`() {
        val key = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair().private

        val text = SecretValue.KeyAndCertificateChain(key, emptyList()).toString()

        assertEquals("KeyAndCertificateChain(certificates=0)", text)
        assertFalse(text.contains(key.toString()))
        assertFalse(text.contains(Base64.getEncoder().encodeToString(key.encoded)))
        assertFalse(text.contains(HexFormat.of().formatHex(key.encoded)))
    }

    @Test
    fun `jede Art traegt ihre Felder`() {
        val credentials = SecretValue.ClientCredentials("test-client", "test-geheimnis-4711")

        assertEquals("test-passwort-4711", SecretValue.Password("test-passwort-4711").password)
        assertEquals("test-token-4711", SecretValue.BearerToken("test-token-4711").token)
        assertEquals("test-client", credentials.clientId)
        assertEquals("test-geheimnis-4711", credentials.clientSecret)
    }
}
