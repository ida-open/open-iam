package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.AllowlistEntry
import io.github.pt9912.openiam.blf.api.KeyAlgorithm
import io.github.pt9912.openiam.blf.model.ActingPrincipal
import io.github.pt9912.openiam.blf.model.AuditJson
import java.security.AlgorithmParameters
import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.PublicKey
import java.security.interfaces.ECPublicKey
import java.security.interfaces.EdECPublicKey
import java.security.spec.ECFieldFp
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.ECPoint
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

/** Schlüsselformen und Vergleich für Übernahme und Regelpaketfreigabe. */
internal object ApprovalKeys {
    fun validAllowlist(entries: List<AllowlistEntry>): Boolean = try {
        entries.all(::permittedCharacters) && entries.map(AllowlistEntry::keyId).toSet().size == entries.size &&
            entries.groupBy(::canonicalKeyValue).values.all { matching ->
                matching.map(AllowlistEntry::principal).toSet().size == 1
            }
    } catch (_: GeneralSecurityException) {
        false
    } catch (_: IllegalArgumentException) {
        false
    }

    /** Zeichen von `keyId` und `principal`, die ein Audit-Ereignis bzw. ein Principal führen kann (SPEC-336 Nr. 1). */
    private fun permittedCharacters(entry: AllowlistEntry): Boolean =
        AuditJson.isIJsonText(entry.keyId) && entry.principal?.let(ActingPrincipal::hasPermittedCharacters) != false

    private fun canonicalKeyValue(entry: AllowlistEntry): Any {
        val key = publicKey(entry)
        require(key.encoded.contentEquals(decode(entry.publicKey))) { "Schlüssel nicht in kanonischer SPKI-Form" }
        val pointValid = when (key) {
            is EdECPublicKey -> Ed25519PublicPoint.isValid(key.point)
            is ECPublicKey -> validP256Point(key)
            else -> false
        }
        require(pointValid) { "Ungültiger öffentlicher Kurvenpunkt" }
        return value(key)
    }

    private fun validP256Point(key: ECPublicKey): Boolean {
        val point = key.w
        if (point == ECPoint.POINT_INFINITY) return false
        val curve = key.params.curve
        val p = (curve.field as ECFieldFp).p
        val x = point.affineX
        val y = point.affineY
        if (x.signum() < 0 || x >= p || y.signum() < 0 || y >= p) return false
        return (y * y).mod(p) == (x * x * x + curve.a * x + curve.b).mod(p)
    }

    fun publicKey(entry: AllowlistEntry): PublicKey {
        val spec = X509EncodedKeySpec(decode(entry.publicKey))
        return when (entry.algorithm) {
            KeyAlgorithm.ED25519 -> KeyFactory.getInstance("Ed25519").generatePublic(spec)
            KeyAlgorithm.ECDSA_P256 -> (KeyFactory.getInstance("EC").generatePublic(spec) as ECPublicKey).also {
                if (!sameParameters(it.params, P256)) {
                    throw GeneralSecurityException("keine Kurve P-256")
                }
            }
        }
    }

    private fun sameParameters(left: ECParameterSpec, right: ECParameterSpec): Boolean =
        left.curve == right.curve && left.generator == right.generator &&
            left.order == right.order && left.cofactor == right.cofactor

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
