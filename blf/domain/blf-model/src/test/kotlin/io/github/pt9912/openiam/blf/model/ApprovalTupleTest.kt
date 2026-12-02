package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ApprovalTupleTest {
    private val digest = "sha256:5b1b911e6c3abffc0ff223dcf5dd37634e86c04f75924121188101f07c48f4b3"

    @Test
    fun `die Bytes des Erstellers aus SPEC-464 haben 183 Byte und den dort genannten SHA-256`() {
        val tuple = ApprovalTuple("iam-prod", TransactionScope.Tenant(TenantId("acme")), "onboarding", "1.0.0", digest, "2026-1")
        val bytes = tuple.bytes(ApprovalRole.AUTHOR, "2026-11-28T10:00:00.000Z")
        assertEquals(183, bytes.size)
        assertEquals("a3cf92a2532cbde9bdb4687e30584163574732d224bc38bde15a2f0de173cfa8", Sha256.hex(bytes))
    }

    @Test
    fun `die Rolle steht an zweiter Stelle, bei der Installation entfaellt der Mandant`() {
        val tuple = ApprovalTuple("iam-prod", TransactionScope.Installation, "modell", "2", digest, "p")
        assertEquals(
            """["rule-package","APPROVER","iam-prod","INSTALLATION","modell","2","$digest","p","2026-11-28T10:00:00.000Z"]""",
            tuple.bytes(ApprovalRole.APPROVER, "2026-11-28T10:00:00.000Z").decodeToString(),
        )
    }
}
