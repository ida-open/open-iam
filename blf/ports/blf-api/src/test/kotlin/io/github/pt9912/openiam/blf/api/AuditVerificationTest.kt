package io.github.pt9912.openiam.blf.api

import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Form von `ChainVerification` und `Finding`. */
class AuditVerificationTest {
    private val id = UUID(0, 1)

    /** @spec SPEC-222 Nr. 4 g) */
    @Test
    fun `NOT_EXECUTED traegt allein tenantId`() {
        val notExecuted = ChainVerification(TenantId("a"), VerificationResult.NOT_EXECUTED)
        assertEquals(TenantId("a"), notExecuted.tenantId)
        assertEquals(emptyList<Finding>(), notExecuted.findings)
        assertNull(ChainVerification(null, VerificationResult.NOT_EXECUTED).tenantId)
    }

    /**
     * Der Fall hält fest, dass `NOT_EXECUTED` keine weiteren Felder trägt; die Abweisung mit
     * `IllegalArgumentException` gilt so im Code, die Spezifikation nennt sie nicht.
     *
     * @spec SPEC-222 Nr. 4 g)
     */
    @Test
    fun `NOT_EXECUTED mit einem weiteren Feld oder einem Befund ist ungueltig`() {
        val tenant = TenantId("a")
        val state = VerificationResult.NOT_EXECUTED
        assertThrows<IllegalArgumentException> { ChainVerification(tenant, state, checkedFromAuditId = id) }
        assertThrows<IllegalArgumentException> { ChainVerification(tenant, state, checkedToAuditId = id) }
        assertThrows<IllegalArgumentException> { ChainVerification(tenant, state, unprotectedFromAuditId = id) }
        assertThrows<IllegalArgumentException> {
            ChainVerification(tenant, state, findings = listOf(Finding(FindingCode.CHAIN_BROKEN)))
        }
    }

    /**
     * @spec SPEC-222 Nr. 4
     * @spec SPEC-222 Nr. 4 c)
     */
    @Test
    fun `OK und FINDINGS tragen jedes Feld`() {
        val findings = listOf(Finding(FindingCode.HASH_MISMATCH, auditId = id))
        for (result in listOf(VerificationResult.OK, VerificationResult.FINDINGS)) {
            val verification = ChainVerification(TenantId("a"), result, id, id, id, findings)
            assertEquals(id, verification.checkedFromAuditId)
            assertEquals(id, verification.checkedToAuditId)
            assertEquals(id, verification.unprotectedFromAuditId)
            assertEquals(findings, verification.findings)
        }
    }

    /** @spec SPEC-222 Nr. 4 e) und f) */
    @Test
    fun `die Schwere eines Befunds folgt seinem Code nach SPEC-222 Nr 4 e und f`() {
        val manipulation = setOf(
            FindingCode.TENANT_RECORD_MISSING,
            FindingCode.HASH_MISMATCH, FindingCode.CHAIN_BROKEN, FindingCode.CHECKPOINT_HEAD_MISMATCH,
            FindingCode.CHECKPOINT_SIGNATURE_INVALID, FindingCode.CHECKPOINT_KEY_UNKNOWN,
            FindingCode.CHECKPOINT_SEQUENCE_GAP, FindingCode.CHECKPOINT_NEWEST_MISSING,
        )
        val notice = setOf(FindingCode.RESTORE_GAP, FindingCode.CHECKPOINT_OVERDUE, FindingCode.KEY_COMPROMISED_WINDOW)
        assertEquals(FindingCode.entries.toSet(), manipulation + notice)
        for (code in FindingCode.entries) {
            val expected = if (code in manipulation) FindingSeverity.MANIPULATION else FindingSeverity.NOTICE
            assertEquals(expected, Finding(code).severity, "$code")
        }
    }

    /** @spec SPEC-482 Nr. 5 */
    @Test
    fun `der Bericht ohne Restore fuehrt keine Pruefung`() {
        val report = InitializationReport(ArchiveReport.Enabled(false), 0)
        assertNull(report.auditVerification)
    }
}
