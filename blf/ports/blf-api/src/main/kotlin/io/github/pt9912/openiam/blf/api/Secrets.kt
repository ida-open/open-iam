package io.github.pt9912.openiam.blf.api

import java.security.PrivateKey
import java.security.cert.X509Certificate

/** Referenz auf ein Secret; sie nennt nie den Wert (SPEC-095 f)). */
data class SecretRef(val scope: String, val name: String)

/**
 * Wert eines Secrets, eine der vier Arten nach SPEC-095 f). Keine Art ist eine `data class`, und die Textform jeder Art
 * nennt die Art und nie einen geheimen Wert (SPEC-095 f) (3)); bei `ClientCredentials` nennt sie die `clientId`, die
 * öffentliche Kennung des Clients.
 */
sealed interface SecretValue {
    /** Art `PASSWORD`. */
    class Password(val password: String) : SecretValue {
        override fun toString(): String = "Password"
    }

    /** Art `BEARER_TOKEN`. */
    class BearerToken(val token: String) : SecretValue {
        override fun toString(): String = "BearerToken"
    }

    /** Art `CLIENT_CREDENTIALS`. */
    class ClientCredentials(val clientId: String, val clientSecret: String) : SecretValue {
        override fun toString(): String = "ClientCredentials(clientId=$clientId)"
    }

    /** Art `KEY_AND_CERTIFICATE_CHAIN`: das eigene Zertifikat steht zuerst in [certificateChain]. */
    class KeyAndCertificateChain(
        val privateKey: PrivateKey,
        val certificateChain: List<X509Certificate>,
    ) : SecretValue {
        override fun toString(): String = "KeyAndCertificateChain(certificates=${certificateChain.size})"
    }
}

/**
 * Driven Port der Zugangsdaten (SPEC-095 f)): Der Aufrufer löst eine Referenz je Versuch auf und hält den Wert nicht
 * darüber hinaus. `resolve` liefert eine der vier Arten von [SecretValue].
 */
fun interface SecretProvider {
    fun resolve(ref: SecretRef): SecretValue
}
