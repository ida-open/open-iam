package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import java.security.GeneralSecurityException
import java.security.KeyPair
import java.security.PublicKey
import java.security.Signature
import java.time.format.DateTimeFormatterBuilder
import java.util.Base64

/**
 * Signierte Bytes eines Prüfpunkts in ASCII-Feldreihenfolge und UTF-8 (SPEC-222 Nr. 2), unabhängig vom Signierer des
 * Core, und Signatur in Base64url mit Ed25519 oder ECDSA P-256. Die festen Vektoren des Core bestehen gegen diese
 * Bytes; das hält `AuditCheckpointSignaturenIntegrationTest`.
 */
internal object PruefpunktBytes {
    private val time = DateTimeFormatterBuilder().appendInstant(9).toFormatter()

    fun of(cp: AuditCheckpoint): ByteArray {
        val fields = mutableListOf("\"anchorHash\":\"${cp.anchorHash}\"")
        cp.gap?.let {
            fields += "\"gap\":{\"from\":\"${time.format(it.from)}\",\"fromSequence\":\"${it.fromSequence}\"," +
                "\"to\":\"${time.format(it.to)}\",\"toSequence\":\"${it.toSequence}\"}"
        }
        fields += "\"headAuditId\":\"${cp.headAuditId}\""
        fields += "\"headHash\":\"${cp.headHash}\""
        fields += "\"keyId\":\"${cp.keyId}\""
        fields += "\"sequence\":\"${cp.sequence}\""
        fields += "\"signedAt\":\"${time.format(cp.signedAt)}\""
        cp.tenantId?.let { fields += "\"tenantId\":\"${it.value}\"" }
        return fields.joinToString(",", "{", "}").encodeToByteArray()
    }

    fun sign(cp: AuditCheckpoint, algorithm: AuditKeyAlgorithm, pair: KeyPair): AuditCheckpoint {
        val signature = Signature.getInstance(name(algorithm))
        signature.initSign(pair.private)
        signature.update(of(cp))
        return cp.copy(signature = Base64.getUrlEncoder().withoutPadding().encodeToString(signature.sign()))
    }

    fun verifies(cp: AuditCheckpoint, algorithm: AuditKeyAlgorithm, key: PublicKey): Boolean = try {
        val signature = Signature.getInstance(name(algorithm))
        signature.initVerify(key)
        signature.update(of(cp))
        signature.verify(Base64.getUrlDecoder().decode(cp.signature))
    } catch (_: GeneralSecurityException) {
        false
    }

    private fun name(algorithm: AuditKeyAlgorithm) =
        if (algorithm == AuditKeyAlgorithm.ED25519) "Ed25519" else "SHA256withECDSA"
}
