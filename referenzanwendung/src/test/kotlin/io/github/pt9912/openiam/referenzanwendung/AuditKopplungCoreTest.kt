package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditDecisionJustification
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditHead
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.PolicyChange
import io.github.pt9912.openiam.blf.api.PolicyChangeParameter
import io.github.pt9912.openiam.blf.api.PolicyChangeValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.persistence.postgresql.Kettenglieder
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import java.time.Instant
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertThrowsExactly
import org.junit.jupiter.api.Test

/**
 * Kopplung der Audit-Fälle der Integration der Persistenz an den Core: [Kettenglieder] schreibt für dieselben Entwürfe
 * und denselben Kopf dieselben Glieder wie [ChainedAuditWriter] — Vorgänger, Hash und Zeit, in beiden Ketten, bei
 * leerem und bei belegtem Kopf — und bricht an denselben Entwürfen ab, ohne ein Glied zu schreiben. Die Kopie
 * `audit/checkpoint-signatures.tsv` bei den Fixtures gleicht Byte für Byte der Testdatei des Core.
 */
class AuditKopplungCoreTest {
    @Test
    fun `beide Schreiber legen für dieselben Entwürfe dieselben Glieder in beiden Ketten an`() {
        for (scope in listOf(tenantScope, TransactionScope.Installation)) {
            for (head in listOf(AuditHead(null, null), AuditHead(UUID(0, 99), "a".repeat(64)))) {
                val drafts = drafts(scope)
                val (core, probe) = writers(INSTALLATION).map { writer ->
                    Log(head).also { writer(it).append(tx(scope), scope, drafts) }
                }
                assertEquals(drafts.size, core.records.size, "$scope $head")
                assertEquals(core.records, probe.records, "$scope $head")
                core.records.forEach {
                    val event = it.event
                    assertEquals(
                        ChainedAuditWriter.eventHash(event.draft, event.previousHash),
                        Kettenglieder.hash(event.draft, event.previousHash),
                    )
                }
            }
        }
    }

    /** @spec SPEC-440 Nr. 6 d) */
    @Test
    fun `beide Schreiber weisen eine zu große I-JSON-Zahl mit IllegalArgumentException ab`() {
        val valid = drafts(tenantScope).first()
        val tooLarge = valid.copy(objectRef = valid.objectRef.copy(version = 9_007_199_254_740_992L))
        for (writer in writers(INSTALLATION)) {
            assertThrowsExactly(IllegalArgumentException::class.java) {
                writer(unusedLog).append(tx(tenantScope), tenantScope, listOf(valid, tooLarge))
            }
        }
    }

    /**
     * @spec SPEC-440 Nr. 6 d)
     * @spec SPEC-441 Nr. 2 g)
     */
    @Test
    fun `beide Schreiber weisen ein Ereignis aus einer fremden Kette mit ScopeViolation ab`() {
        for (scope in listOf(tenantScope, TransactionScope.Installation)) {
            val valid = drafts(scope).first()
            val foreign = when (scope) {
                is TransactionScope.Tenant -> valid.copy(tenantId = TenantId("other-tenant"))
                TransactionScope.Installation -> valid.copy(installationId = "other-installation")
            }
            for (writer in writers(INSTALLATION)) {
                assertThrowsExactly(ScopeViolation::class.java) {
                    writer(unusedLog).append(tx(scope), scope, listOf(valid, foreign))
                }
            }
        }
    }

    @Test
    fun `beide Schreiber weisen fehlende Installation und fremde Transaktion ab`() {
        val valid = drafts(tenantScope).first()
        for (writer in writers(null)) {
            val log = Log(AuditHead(null, null))
            val failure = assertThrows(BlfException::class.java) {
                writer(log).append(tx(TransactionScope.Installation), TransactionScope.Installation,
                    drafts(TransactionScope.Installation))
            }
            assertEquals(ErrorCode.INSTALLATION_CONFIGURATION_INVALID, failure.code)
            assertThrows(ScopeViolation::class.java) {
                writer(log).append(tx(TransactionScope.Tenant(TenantId("other"))), tenantScope, listOf(valid))
            }
            assertEquals(emptyList<AuditRecord>(), log.records)
        }
    }

    @Test
    fun `die Signaturvektoren der Integration gleichen der Testdatei des Core`() {
        val kopie = checkNotNull(javaClass.getResourceAsStream("/persistenz/audit/checkpoint-signatures.tsv")).use {
            it.readAllBytes()
        }
        val kern = checkNotNull(javaClass.getResourceAsStream("/kern/audit-checkpoint-signatures.tsv")).use {
            it.readAllBytes()
        }
        assertArrayEquals(kern, kopie)
    }

    private fun writers(installation: String?): List<(AuditLog) -> AuditWriter> = listOf(
        { log -> ChainedAuditWriter(log, installation) { AT } },
        { log -> Kettenglieder(log, installation) { AT } },
    )

    private fun drafts(scope: TransactionScope): List<AuditEventDraft> {
        val base = AuditEventDraft(
            tenantId = (scope as? TransactionScope.Tenant)?.tenantId,
            installationId = INSTALLATION.takeIf { scope == TransactionScope.Installation },
            auditId = UUID(0, 1), actor = Actor("system", "bootstrap"), action = "OBJECT_CREATE",
            objectRef = ObjectRef("OBJECT", "type", "probe\u0000", 3), occurredAt = Instant.parse(OCCURRED),
            correlationId = "kopplung", outcome = "EXECUTED",
        )
        val policy = base.copy(
            auditId = UUID(0, 2), action = "SECURITY_POLICY_RELAXED", objectRef = ObjectRef("SECURITY_POLICY", null,
                "issuer:test", 1),
            policyChange = PolicyChange(
                PolicyChangeParameter.TOKEN_RSA_MIN_BITS, "issuer:test", PolicyChangeValue.RsaMinBits(3000),
                PolicyChangeValue.RsaMinBits(3072), "decision-test",
            ),
        )
        if (scope == TransactionScope.Installation) {
            val archive = base.copy(
                auditId = UUID(0, 3), action = "ARCHIVE_DISABLED", objectRef = ObjectRef("ARCHIVE", null, INSTALLATION,
                    null),
                archiveChange = AuditDecisionJustification("decision-archive"),
            )
            return listOf(base, policy, archive)
        }
        val drift = base.copy(
            auditId = UUID(0, 4), action = "DRIFT_REPORTED", reasonCode = "rejection-code",
            rulePackageId = "rule-package", rulePackageVersion = "1.0",
            drift = Drift("kc", "ACCOUNT_REPLACED", count = 3, identityId = "identity", found = false),
        )
        val governance = base.copy(
            auditId = UUID(0, 5), action = "ROLE_CHANGE", decisionId = UUID(0, 991),
            governance = Governance(
                "CHANGE", before = mapOf("owners" to listOf("a\nb=c")), after = mapOf("maxAssignmentDays" to 30L),
            ),
        )
        return listOf(base, policy, drift, governance)
    }

    private fun tx(scope: TransactionScope) = object : Transaction {
        override val scope: TransactionScope = scope
    }

    private val unusedLog = object : AuditLog {
        override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord =
            throw AssertionError("AuditLog.append bei ungültigem Paket für $scope")
    }

    /** Port mit einem Kopf je Lauf: `seal` erhält den Kopf, das gesiegelte Glied wird der neue Kopf. */
    private class Log(private var head: AuditHead) : AuditLog {
        val records = mutableListOf<AuditRecord>()

        override fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord =
            seal(head).also {
                records += it
                head = AuditHead(it.event.draft.auditId, it.event.eventHash)
            }
    }

    private companion object {
        const val INSTALLATION = "kopplung-installation"
        const val OCCURRED = "2026-12-03T10:00:00.123456Z"
        val AT: Instant = Instant.parse("2026-12-03T10:00:01.789Z")
        val tenantScope = TransactionScope.Tenant(TenantId("kopplung-tenant"))
    }
}
