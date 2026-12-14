package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.AuditCheckpoint
import io.github.pt9912.openiam.blf.api.AuditGap
import io.github.pt9912.openiam.blf.api.AuditKeyAlgorithm
import io.github.pt9912.openiam.blf.api.AuditVerificationCheckpoint
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenzTestumgebung.Companion.GRUNDSCHEMA
import java.security.KeyFactory
import java.security.PublicKey
import java.security.spec.X509EncodedKeySpec
import java.sql.DriverManager
import java.time.Instant
import java.util.Base64
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.extension.ExtendWith

/**
 * Die festen Signaturen aus `audit/checkpoint-signatures.tsv` bleiben durch die PostgreSQL-Serialisierung und das
 * Rücklesen gültig, auf einer Kopie des DDL-Fixtures `grundschema`. Die Datei gleicht der Testdatei des Core
 * `audit-checkpoint-signatures.tsv`; `AuditKopplungCoreTest` der Referenzanwendung hält das. Geprüft wird jede
 * Signatur mit JCA über die Bytes aus [PruefpunktBytes].
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MitPersistenzUmgebung::class)
class AuditCheckpointSignaturenIntegrationTest {
    private lateinit var url: String
    private val unit = PostgresUnitOfWork { DriverManager.getConnection(url) }
    private val storage = PostgresAuditChainStore(INSTALLATION)

    @BeforeAll
    fun prepare(umgebung: PersistenzTestumgebung) {
        url = umgebung.datenbank(GRUNDSCHEMA, mandanten = false)
    }

    /**
     * @spec SPEC-222 Nr. 2 c) · Signaturprojektion beider Ketten mit und ohne Gap
     * @spec SPEC-441 Nr. 7 · vollständiger gespeicherter Prüfpunkt im Lese- und Prüfpfad
     */
    @Test
    fun `feste Ed25519- und ECDSA-Signaturen bestehen für beide Geltungsräume mit und ohne Gap`() {
        val resource = checkNotNull(javaClass.getResource("/audit/checkpoint-signatures.tsv"))
        val vectors = resource.readText().trim().lines().map(::parse)
        val scopes = listOf(false, true)
        val combinations = AuditKeyAlgorithm.entries.flatMap { algorithm ->
            scopes.flatMap { tenant -> scopes.map { gap -> Triple(algorithm, tenant, gap) } }
        }.toSet()
        assertEquals(combinations.size, vectors.size)
        assertEquals(combinations, vectors.map { it.kind }.toSet())
        for (vector in vectors) verifyRoundTrip(vector)
    }

    private fun verifyRoundTrip(vector: FixedVector) {
        val checkpoint = vector.checkpoint
        val read = saveAndRead(checkpoint)
        assertTrue(PruefpunktBytes.verifies(read, vector.algorithm, vector.publicKey), vector.kind.toString())
        val unsignedChange = checkpoint.copy(signedAt = checkpoint.signedAt.plusNanos(1))
        val changed = saveAndRead(unsignedChange)
        assertFalse(PruefpunktBytes.verifies(changed, vector.algorithm, vector.publicKey), vector.kind.toString())
    }

    private fun saveAndRead(checkpoint: AuditCheckpoint): AuditCheckpoint {
        clear()
        val scope = checkpoint.tenantId?.let { TransactionScope.Tenant(it) } ?: TransactionScope.Installation
        unit.execute(scope) { storage.saveCheckpoint(it, scope, checkpoint) }
        assertEquals(checkpoint, unit.execute(scope) { storage.checkpoints(it, scope) }.single())
        unit.execute(scope) { tx ->
            assertEquals(
                AuditVerificationCheckpoint.Readable(checkpoint), storage.verificationCheckpoints(tx, scope).single(),
            )
        }
        return unit.execute(scope) { storage.checkpoints(it, scope) }.single()
    }

    private fun clear() = DriverManager.getConnection(url).use { connection ->
        connection.createStatement().use {
            it.execute(
                "TRUNCATE blf_audit_head, blf_audit_checkpoint, blf_installation_audit_head, " +
                    "blf_installation_audit_checkpoint",
            )
        }
    }

    private data class FixedVector(
        val checkpoint: AuditCheckpoint, val algorithm: AuditKeyAlgorithm, val publicKey: PublicKey,
    ) {
        val kind get() = Triple(algorithm, checkpoint.tenantId != null, checkpoint.gap != null)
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
        val spec = X509EncodedKeySpec(Base64.getDecoder().decode(encoded))
        val public = KeyFactory.getInstance(jcaName).generatePublic(spec)
        return FixedVector(checkpoint, algorithm, public)
    }

    private companion object {
        const val INSTALLATION = "contract-installation"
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
