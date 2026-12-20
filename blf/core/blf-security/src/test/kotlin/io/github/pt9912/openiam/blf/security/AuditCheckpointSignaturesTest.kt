package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.Sha256
import java.security.KeyFactory
import java.security.spec.X509EncodedKeySpec
import java.time.Instant
import java.util.Base64
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Feste Prüfdaten für beide Verfahren mit unabhängiger UTF-8-Projektion und öffentlichen SPKI-Schlüsseln. */
class AuditCheckpointSignaturesTest {
    /** @spec SPEC-222 Nr. 2 c) */
    @Test
    fun `feste Signaturen decken Mandant Installation Gap und alle Felder ab`() {
        val vectors = checkNotNull(javaClass.getResource("/audit-checkpoint-signatures.tsv")).readText().trim().lines()
        assertEquals(8, vectors.size)
        for (row in vectors) verify(row)
    }

    private fun verify(row: String) {
        val (algorithmText, tenant, gap, encoded, signature) = row.split('\t')
        val algorithm = AuditKeyAlgorithm.valueOf(algorithmText)
        val checkpoint = fixture.copy(
            tenantId = fixture.tenantId.takeIf { tenant.toBoolean() },
            gap = fixture.gap.takeIf { gap.toBoolean() },
            signature = signature,
        )
        val jcaName = if (algorithm == AuditKeyAlgorithm.ED25519) "Ed25519" else "EC"
        val public = KeyFactory.getInstance(jcaName).generatePublic(X509EncodedKeySpec(Base64.getDecoder().decode(encoded)))
        val key = AuditSigningKey(checkpoint.tenantId, checkpoint.keyId, algorithm, public, Instant.EPOCH)
        assertTrue(AuditCheckpointSignatures.verifies(checkpoint, key, AuditCheckpointSignatures.bytes(checkpoint)))
        if (checkpoint.gap == null) return
        for (mutation in mutations(checkpoint)) {
            val samePublicMaterial = key.copy(tenantId = mutation.tenantId, keyId = mutation.keyId)
            assertFalse(AuditCheckpointSignatures.verifies(
                mutation, samePublicMaterial, AuditCheckpointSignatures.bytes(mutation),
            ), "$algorithm ${mutation.tenantId} ${mutation.sequence} ${mutation.gap}")
        }
    }

    private fun mutations(cp: AuditCheckpoint): List<AuditCheckpoint> {
        val gap = checkNotNull(cp.gap)
        return listOf(
            cp.copy(tenantId = TenantId("audit-b")), cp.copy(sequence = cp.sequence - 1),
            cp.copy(headAuditId = UUID(0, 9)), cp.copy(headHash = "3".repeat(64)),
            cp.copy(anchorHash = "4".repeat(64)), cp.copy(keyId = "Schlüssel-🙂"),
            cp.copy(signedAt = cp.signedAt.minusNanos(1)), cp.copy(gap = null),
            cp.copy(gap = gap.copy(fromSequence = gap.fromSequence + 1)),
            cp.copy(gap = gap.copy(toSequence = gap.toSequence + 1)),
            cp.copy(gap = gap.copy(from = gap.from.plusNanos(1))),
            cp.copy(gap = gap.copy(to = gap.to.plusNanos(1))),
        )
    }

    /**
     * Die Formatfunktion liefert die erwarteten Bytevektoren für die Folgenummern und die Installationskette.
     * Bei unzulässigen Zeichen im Schlüsselbezeichner wirft sie beim Bilden der Bytes eine `IllegalArgumentException`.
     *
     * @spec SPEC-222 Nr. 2 c) Long-Darstellung der Folgenummer
     */
    @Test
    fun `Prüfpunktbytes unterscheiden benachbarte Long-Werte und weisen ungültigen Unicode ab`() {
        val vectors = mapOf(
            9_007_199_254_740_992L to "75d558948ab82d1d035f1c2aab147f7f1e5ebc77310b91297e05aa7ad57fe0d0",
            9_007_199_254_740_993L to "1990ce48c156433c79530bc4f90d0da2148287aead86c471d6765964be6adb5f",
            Long.MAX_VALUE to "87048d971a6d26284c3260fd64275e8f2d54c555e73ccf7e50e0ccb5fa2ad45a",
        )
        for ((sequence, hash) in vectors) {
            assertEquals(hash, Sha256.hex(AuditCheckpointSignatures.bytes(fixture.copy(sequence = sequence))))
        }
        for (keyId in listOf("\uD800", "\uFDD0", "\uFFFF")) {
            assertThrows(IllegalArgumentException::class.java) {
                AuditCheckpointSignatures.bytes(fixture.copy(keyId = keyId))
            }
        }
        val installation = fixture.copy(tenantId = null)
        assertEquals("ac32f9afa0911f507b10cc27e03fd9d5c5ce5c787cb3bb1b506cf20dc6b60506",
            Sha256.hex(AuditCheckpointSignatures.bytes(installation)))
        assertEquals("cc916005c4d5eecf5ade62aa9eb57122dac8a328804c4542e2d018f3ed2c85a5",
            Sha256.hex(AuditCheckpointSignatures.bytes(installation.copy(gap = null))))
    }

    private companion object {
        val fixture = AuditCheckpoint(
            TenantId("audit-a"), 9_007_199_254_740_993L, UUID(0, 8), "1".repeat(64), "2".repeat(64),
            Instant.parse("2026-12-10T00:00:02.123456789Z"), "Schlüssel-😀",
            AuditGap(
                9_007_199_254_740_991L, 9_007_199_254_740_992L,
                Instant.parse("2026-12-10T00:00:01.000000000Z"), Instant.parse("2026-12-10T00:00:02.000000001Z"),
            ), "",
        )
    }
}
