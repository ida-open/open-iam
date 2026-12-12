package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditKeyProvider
import io.github.pt9912.openiam.blf.api.AuditSigningKey
import io.github.pt9912.openiam.blf.api.AuditVerificationCheckpoint
import io.github.pt9912.openiam.blf.api.ChainVerification
import io.github.pt9912.openiam.blf.api.FindingCode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.referenzanwendung.komposition.AuditVerificationComposition
import java.nio.file.Path
import java.security.KeyFactory
import java.security.spec.X509EncodedKeySpec
import java.time.Instant
import java.util.Base64
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** Die festen Signaturen bleiben durch die PostgreSQL-Serialisierung und das Rücklesen gültig. */
class AuditCheckpointPostgresSignaturesTest {
    @TempDir
    lateinit var work: Path

    @Test
    fun `feste Ed25519- und ECDSA-Signaturen bestehen für beide Geltungsräume mit und ohne Gap`() {
        val resource = checkNotNull(javaClass.getResource("/audit-checkpoint-signatures.tsv"))
        val vectors = resource.readText().trim().lines().map(::parse)
        val scopes = listOf(false, true)
        val combinations = AuditKeyAlgorithm.entries.flatMap { algorithm ->
            scopes.flatMap { tenant -> scopes.map { gap -> Triple(algorithm, tenant, gap) } }
        }.toSet()
        assertEquals(combinations.size, vectors.size)
        assertEquals(combinations, vectors.map { it.kind }.toSet())
        val schema = PostgresSchema.derive(emptyList(), javaClass.classLoader, emptyList())
        val db = AuditVerifierPostgresFixture(installDerivedSchema("audit_verify_fixed_signatures", schema, work))
        for (vector in vectors) verifyRoundTrip(db, vector)
    }

    private fun verifyRoundTrip(db: AuditVerifierPostgresFixture, vector: FixedVector) {
        val checkpoint = vector.checkpoint
        val expected = listOf(FindingCode.CHECKPOINT_SEQUENCE_GAP, FindingCode.CHECKPOINT_HEAD_MISMATCH)
        val unsignedChange = checkpoint.copy(signedAt = checkpoint.signedAt.plusNanos(1))
        // Die synthetische Sequenz und der synthetische Kopf haben eine eigene erwartete Diagnose.
        assertEquals(expected, saveAndVerify(db, vector, checkpoint).findings.map { it.code }, vector.kind.toString())
        assertEquals(
            listOf(FindingCode.CHECKPOINT_SIGNATURE_INVALID) + expected,
            saveAndVerify(db, vector, unsignedChange).findings.map { it.code },
            vector.kind.toString(),
        )
    }

    private fun saveAndVerify(
        db: AuditVerifierPostgresFixture, vector: FixedVector, checkpoint: AuditCheckpoint,
    ): ChainVerification {
        db.clear()
        val tenantId = checkpoint.tenantId
        tenantId?.let { db.tenant(it, TenantState.ACTIVE) }
        val scope = tenantId?.let { TransactionScope.Tenant(it) } ?: TransactionScope.Installation
        db.save(scope, checkpoint)
        assertEquals(checkpoint, db.checkpoints(scope).single())
        db.unit.execute(scope) { tx ->
            assertEquals(
                AuditVerificationCheckpoint.Readable(checkpoint), db.storage.verificationCheckpoints(tx, scope).single(),
            )
        }
        val keys = object : AuditKeyProvider {
            override fun keys(scope: TransactionScope): List<AuditSigningKey> {
                assertEquals(tenantId, scope.auditTenant())
                return listOf(vector.publicKey)
            }

            override fun sign(scope: TransactionScope, keyId: String, data: ByteArray): ByteArray =
                error("Der Prüfbestand enthält allein den öffentlichen Schlüssel")
        }
        val verifier = AuditVerificationComposition(db::connect, AUDIT_VERIFY_INSTALLATION, keys) { true }.verifier
        return if (tenantId == null) verifier.verifyInstallationChain(checkpoint.sequence)
        else verifier.verifyChain(tenantId, checkpoint.sequence)
    }

    private data class FixedVector(val checkpoint: AuditCheckpoint, val publicKey: AuditSigningKey) {
        val kind get() = Triple(publicKey.algorithm, checkpoint.tenantId != null, checkpoint.gap != null)
    }

    private fun parse(row: String): FixedVector {
        val (algorithmText, tenant, gap, encoded, signature) = row.split('\t')
        val algorithm = AuditKeyAlgorithm.valueOf(algorithmText)
        val checkpoint = fixture.copy(
            tenantId = fixture.tenantId.takeIf { tenant.toBooleanStrict() },
            gap = fixture.gap.takeIf { gap.toBooleanStrict() },
            signature = signature,
        )
        val jcaName = if (algorithm == AuditKeyAlgorithm.ED25519) "Ed25519" else "EC"
        val public = KeyFactory.getInstance(jcaName).generatePublic(X509EncodedKeySpec(Base64.getDecoder().decode(encoded)))
        return FixedVector(
            checkpoint, AuditSigningKey(checkpoint.tenantId, checkpoint.keyId, algorithm, public, Instant.EPOCH),
        )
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
