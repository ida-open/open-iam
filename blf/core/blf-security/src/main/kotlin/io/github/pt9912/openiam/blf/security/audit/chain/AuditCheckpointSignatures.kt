package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.security.AlgorithmParameters
import java.security.GeneralSecurityException
import java.security.Signature
import java.security.interfaces.ECPublicKey
import java.security.interfaces.EdECPublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.time.Instant
import java.time.format.DateTimeFormatterBuilder
import java.util.Base64

/** Kanonische Signaturprojektion für Erzeugung und Prüfung nach SPEC-222 Nr. 2 c). */
object AuditCheckpointSignatures {
    private val hashFormat = Regex("[0-9a-f]{64}")
    private val utcNanos = DateTimeFormatterBuilder().appendInstant(9).toFormatter()
    private val p256 by lazy {
        AlgorithmParameters.getInstance("EC").apply { init(ECGenParameterSpec("secp256r1")) }
            .getParameterSpec(ECParameterSpec::class.java)
    }

    fun bytes(checkpoint: AuditCheckpoint): ByteArray = CanonicalJson.bytes(buildMap<String, Any> {
        require(hashFormat.matches(checkpoint.headHash) && hashFormat.matches(checkpoint.anchorHash))
        put("sequence", checkpoint.sequence.toString())
        put("headAuditId", checkpoint.headAuditId.toString())
        put("headHash", checkpoint.headHash)
        put("anchorHash", checkpoint.anchorHash)
        put("signedAt", timestamp(checkpoint.signedAt))
        put("keyId", ijson(checkpoint.keyId))
        checkpoint.tenantId?.let { put("tenantId", ijson(it.value)) }
        checkpoint.gap?.let { put("gap", gapFields(it)) }
    })

    /**
     * Befund zur Signatur eines Prüfpunkts der Kette von [tenantId], ohne Befund `null` (SPEC-222 Nr. 4 e) und h));
     * [matches] sind die Schlüssel des Geltungsraums mit seiner `keyId`.
     */
    internal fun failure(
        checkpoint: AuditCheckpoint, tenantId: TenantId?, matches: List<AuditSigningKey>,
    ): FindingCode? {
        val data = try {
            bytes(checkpoint)
        } catch (_: IllegalArgumentException) {
            null
        }
        val key = matches.singleOrNull()
        return when {
            data == null || checkpoint.tenantId != tenantId -> FindingCode.CHECKPOINT_SIGNATURE_INVALID
            matches.isEmpty() -> FindingCode.CHECKPOINT_KEY_UNKNOWN
            key == null || !verifies(checkpoint, key, data) -> FindingCode.CHECKPOINT_SIGNATURE_INVALID
            else -> null
        }
    }

    internal fun verifies(checkpoint: AuditCheckpoint, key: AuditSigningKey, data: ByteArray): Boolean {
        if (!matchesAlgorithm(key)) return false
        return try {
            val algorithm = when (key.algorithm) {
                AuditKeyAlgorithm.ED25519 -> "Ed25519"
                AuditKeyAlgorithm.ECDSA_P256 -> "SHA256withECDSA"
            }
            val signature = Signature.getInstance(algorithm)
            signature.initVerify(key.publicKey)
            signature.update(data)
            signature.verify(Base64.getUrlDecoder().decode(checkpoint.signature))
        } catch (_: GeneralSecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun matchesAlgorithm(key: AuditSigningKey): Boolean = when (key.algorithm) {
        AuditKeyAlgorithm.ED25519 -> (key.publicKey as? EdECPublicKey)?.params?.name == "Ed25519"
        AuditKeyAlgorithm.ECDSA_P256 -> (key.publicKey as? ECPublicKey)?.params?.let {
            it.curve == p256.curve && it.generator == p256.generator &&
                it.order == p256.order && it.cofactor == p256.cofactor
        } == true
    }

    private fun gapFields(gap: AuditGap): Map<String, String> = mapOf(
        "fromSequence" to gap.fromSequence.toString(), "toSequence" to gap.toSequence.toString(),
        "from" to timestamp(gap.from), "to" to timestamp(gap.to),
    )

    private fun timestamp(value: Instant): String = utcNanos.format(value).also {
        require(it.length == 30) { "Prüfpunktzeit außerhalb von RFC 3339" }
    }

    private fun ijson(value: String): String {
        require(value.codePoints().noneMatch(::invalidCodePoint)) { "Prüfpunktzeichenkette außerhalb von I-JSON" }
        return value
    }

    private fun invalidCodePoint(codePoint: Int): Boolean =
        codePoint in 0xD800..0xDFFF || codePoint in 0xFDD0..0xFDEF || (codePoint and 0xFFFF) >= 0xFFFE
}
