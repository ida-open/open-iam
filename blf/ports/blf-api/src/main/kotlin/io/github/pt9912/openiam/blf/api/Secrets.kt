package io.github.pt9912.openiam.blf.api

/** Referenz auf ein Secret; sie nennt nie den Wert (SPEC-095 f)). */
data class SecretRef(val scope: String, val name: String)

/** Wert eines Secrets; die Textform nennt keinen Wert (SPEC-095 f) (3)). */
sealed interface SecretValue {
    class ClientCredentials(val clientId: String, val clientSecret: String) : SecretValue {
        override fun toString(): String = "ClientCredentials(clientId=$clientId)"
    }
}

/**
 * Driven Port der Zugangsdaten (SPEC-095 f)): Der Aufrufer löst eine Referenz je Versuch auf und hält den Wert nicht
 * darüber hinaus. Die Art `CLIENT_CREDENTIALS` ist die einzige, die der Port heute liefert.
 */
fun interface SecretProvider {
    fun resolve(ref: SecretRef): SecretValue
}
