package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import java.security.AlgorithmParameters
import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.PublicKey
import java.security.interfaces.ECPublicKey
import java.security.interfaces.EdECPublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

/** Schlüsselformen und Vergleich für Übernahme und Regelpaketfreigabe. */
internal object ApprovalKeys {
    fun validAllowlist(entries: List<AllowlistEntry>): Boolean = try {
        entries.map(AllowlistEntry::keyId).toSet().size == entries.size &&
            entries.groupBy(::canonicalKeyValue).values.all { matching ->
                matching.map(AllowlistEntry::principal).toSet().size == 1
            }
    } catch (_: GeneralSecurityException) {
        false
    } catch (_: IllegalArgumentException) {
        false
    }

    private fun canonicalKeyValue(entry: AllowlistEntry): Any {
        val key = publicKey(entry)
        require(key.encoded.contentEquals(decode(entry.publicKey))) { "Schlüssel nicht in kanonischer SPKI-Form" }
        return value(key)
    }

    fun publicKey(entry: AllowlistEntry): PublicKey {
        val spec = X509EncodedKeySpec(decode(entry.publicKey))
        return when (entry.algorithm) {
            KeyAlgorithm.ED25519 -> KeyFactory.getInstance("Ed25519").generatePublic(spec)
            KeyAlgorithm.ECDSA_P256 -> (KeyFactory.getInstance("EC").generatePublic(spec) as ECPublicKey).also {
                if (it.params.curve != P256.curve || it.params.order != P256.order) {
                    throw GeneralSecurityException("keine Kurve P-256")
                }
            }
        }
    }

    /** Der Schlüssel als Kurvenpunkt, unabhängig von seiner Darstellung. */
    fun value(key: PublicKey): Any = when (key) {
        is EdECPublicKey -> key.point.let { it.isXOdd to it.y }
        is ECPublicKey -> key.w
        else -> throw GeneralSecurityException("Schlüsselart nicht zugelassen")
    }

    /** Base64 mit Standard-Alphabet und Auffüllzeichen, in kanonischer Form (SPEC-463 Nr. 6 c)). */
    fun decode(base64: String): ByteArray {
        val bytes = Base64.getDecoder().decode(base64)
        require(Base64.getEncoder().encodeToString(bytes) == base64) { "Base64 nicht in kanonischer Form" }
        return bytes
    }

    private val P256: ECParameterSpec = AlgorithmParameters.getInstance("EC")
        .apply { init(ECGenParameterSpec("secp256r1")) }
        .getParameterSpec(ECParameterSpec::class.java)
}
