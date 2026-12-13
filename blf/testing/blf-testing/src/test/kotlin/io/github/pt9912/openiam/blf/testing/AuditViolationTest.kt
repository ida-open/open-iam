package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.AuditDefect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

/**
 * Jeder Fall der Ports von Audit-Prüfpunkten und Ausstellern wird rot, wenn das Testdouble die Zusage bricht, die er
 * prüft: je Verletzung der Port, in den sie eingespielt ist, und genau die Fälle, die rot werden
 * müssen. Die Menge ist gleich, nicht Teilmenge: ein weiterer roter Fall nennt eine Kopplung, ein fehlender einen Fall,
 * der die Zusage nicht prüft. Eine Kopplung ist gewollt, wo ein Fall vor dem Ausfall den Bestand liest (`AKP-CT-03`)
 * oder eine Signatur am Ende des Falls zeigt, dass der Aufbau noch arbeitet (`AKP-CT-02` bis `AKP-CT-04`).
 */
class AuditViolationTest {
    private class Violation(
        val portId: String,
        val defect: AuditDefect,
        val failing: Set<String>,
        val verdict: Verdict,
    )

    private fun key(defect: AuditDefect, vararg failing: String, verdict: Verdict = Verdict.FAIL) =
        Violation("audit-key", defect, failing.toSet(), verdict)

    private val violations = listOf(
        key(AuditDefect.KEYS_IGNORE_SCOPE, "AKP-CT-02", "AKP-CT-03", "AKP-CT-04", "ISO-01"),
        key(AuditDefect.SIGN_IGNORES_SCOPE, "AKP-CT-02", "ISO-01"),
        key(AuditDefect.KEYS_EMPTY_ON_UNREACHABLE, "AKP-CT-03"),
        key(AuditDefect.SIGN_SILENT_ON_UNREACHABLE, "AKP-CT-03"),
        key(AuditDefect.TENANT_KEYS_ERROR_ON_UNREACHABLE, "AKP-CT-03", verdict = Verdict.ERROR),
        key(AuditDefect.INSTALLATION_KEYS_ERROR_ON_UNREACHABLE, "AKP-CT-03", verdict = Verdict.ERROR),
        key(AuditDefect.TENANT_SIGN_ERROR_ON_UNREACHABLE, "AKP-CT-03", verdict = Verdict.ERROR),
        key(AuditDefect.INSTALLATION_SIGN_ERROR_ON_UNREACHABLE, "AKP-CT-03", verdict = Verdict.ERROR),
        key(AuditDefect.SIGN_UNKNOWN_KEY_EMPTY, "AKP-CT-02", "ISO-01"),
        key(AuditDefect.SIGN_UNKNOWN_KEY_ERROR, "AKP-CT-02", "ISO-01"),
        key(AuditDefect.SIGN_OTHER_DATA, "AKP-CT-01", "AKP-CT-02", "AKP-CT-03", "AKP-CT-04", "ISO-01"),
        key(AuditDefect.KEYS_DROP_INACTIVE, "AKP-CT-04"),
        key(AuditDefect.KEYS_DROP_STATE_TIMES, "AKP-CT-04"),
        key(AuditDefect.KEYS_SWAP_REVOKED_COMPROMISED, "AKP-CT-04"),
        key(AuditDefect.KEYS_DROP_VALID_UNTIL, "AKP-CT-04"),
        key(AuditDefect.KEYS_DROP_VALID_FROM, "AKP-CT-04"),
        key(AuditDefect.KEYS_TENANT_ID_MISSING, "AKP-CT-04"),
        key(AuditDefect.KEYS_INSTALLATION_TENANT_ID_SET, "AKP-CT-04"),
        key(AuditDefect.KEYS_WRONG_ALGORITHM, "AKP-CT-01", "AKP-CT-02", "AKP-CT-03", "AKP-CT-04", "ISO-01"),
        key(AuditDefect.KEY_SHARED_ACROSS_SCOPES, "ISO-01"),
        key(AuditDefect.SIGN_EMPTY_DATA, "AKP-CT-01"),
        key(AuditDefect.SIGN_INSTALLATION_ECDSA_FOREIGN, "AKP-CT-01"),
        key(AuditDefect.SIGN_INSTALLATION_ECDSA_RAW, "AKP-CT-01"),
        key(AuditDefect.KEY_INSTALLATION_INVALID_SPKI, "AKP-CT-01"),
        key(AuditDefect.KEY_INSTALLATION_WRONG_CURVE, "AKP-CT-01"),
        key(AuditDefect.SIGN_DISTINGUISHES_FOREIGN, "AKP-CT-02", "ISO-01"),
        key(AuditDefect.KEYS_THROW_WITHOUT_KEYS, "AKP-CT-04"),
    )

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen`() = violations.map {
        DynamicTest.dynamicTest("${it.portId} ${it.defect}") {
            assertTrue(it.failing.isNotEmpty(), "${it.defect} färbt keinen Fall rot")
            val report = AuditMemoryContracts.ports.getValue(it.portId)(it.defect)
            val detail = (report.failures + report.errors).joinToString("\n") { f -> "${f.fixtureId}: ${f.detail}" }
            val failed = (report.failures + report.errors).associate { it.fixtureId to it.verdict }
            assertEquals(it.failing.associateWith { _ -> it.verdict }, failed, detail)
        }
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `jeder Fall jedes Ports ist durch eine Verletzung gedeckt`() = AuditMemoryContracts.ports.keys.map { port ->
        DynamicTest.dynamicTest(port) {
            val covered = violations.filter { it.portId == port }.flatMap { it.failing }.toSet()
            val all = AuditMemoryContracts.ports.getValue(port)(null).cases.map { it.fixtureId }.toSet()
            assertEquals(all, covered, "Fälle ohne Verletzung, die sie rot färbt: ${all - covered}")
        }
    }

    @TestFactory
    fun `jede eingespielte Verletzung ist in einem Port verbaut`() = AuditDefect.entries.map { defect ->
        DynamicTest.dynamicTest(defect.name) {
            assertTrue(violations.any { it.defect == defect }, "$defect ist nirgends eingespielt")
        }
    }
}
