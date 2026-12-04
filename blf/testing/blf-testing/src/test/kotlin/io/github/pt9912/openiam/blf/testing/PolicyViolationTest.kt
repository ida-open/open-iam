package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.PolicyDefect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

/**
 * Jeder Fall der Policy-Ports und der Systemrollen wird rot, wenn das Testdouble die Zusage bricht, die er prüft
 * (SPEC-299 Nr. 2 c)): je Verletzung der Port, in den sie eingespielt ist, und genau die Fälle, die rot werden müssen.
 * Die Menge ist gleich, nicht Teilmenge: ein weiterer roter Fall nennt eine Kopplung, ein fehlender einen Fall, der die
 * Zusage nicht prüft. Eine Kopplung ist gewollt, wo ein Fall dieselbe Frage nach einer Änderung wiederholt
 * (`POLICY_DECISION_CACHED`) oder dieselbe Hilfe nutzt (`KEY_SHORT`: die Länge prüft jeder Abruf eines Schlüssels).
 */
class PolicyViolationTest {
    private class Violation(
        val portId: String,
        val defect: PolicyDefect,
        val failing: Set<String>,
        val erroring: Set<String> = emptySet(),
    )

    private fun v(portId: String, defect: PolicyDefect, vararg failing: String) =
        Violation(portId, defect, failing.toSet())

    /** Ein `java.lang.Error` des Adapters: der Fall ist `ERROR`, nicht `FAIL`. */
    private fun errors(portId: String, defect: PolicyDefect, vararg erroring: String) =
        Violation(portId, defect, emptySet(), erroring.toSet())

    private val violations = listOf(
        v("policy-data-source", PolicyDefect.VIEW_FIND_IGNORES_TENANT, "PDS-CT-01", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_PAGE_IGNORES_TENANT, "PDS-CT-01", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_PAGE_SIGNED_ORDER, "PDS-CT-01"),
        v("policy-data-source", PolicyDefect.VIEW_PAGE_AFTER_INCLUSIVE, "PDS-CT-01", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_PAGE_IGNORES_LIMIT, "PDS-CT-01", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_RELATIONS_AFTER_INCLUSIVE, "PDS-CT-02", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_RELATIONS_SKIP, "PDS-CT-02", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_RELATIONS_IGNORE_TENANT, "PDS-CT-02", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_COUNT_OFF_BY_ONE, "PDS-CT-02", "PDS-CT-05", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_IGNORES_END, "PDS-CT-02", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_DORMANT_IGNORED, "PDS-CT-03"),
        v("policy-data-source", PolicyDefect.VIEW_DORMANT_WITHOUT_SOURCE, "PDS-CT-03", "ISO-01"),
        v("policy-data-source", PolicyDefect.VIEW_UNDETERMINED_MISSING, "PDS-CT-04"),
        v("policy-data-source", PolicyDefect.VIEW_PSEUDONYM_AS_TEXT, "PDS-CT-04"),
        v("policy-data-source", PolicyDefect.VIEW_STALE_SNAPSHOT, "PDS-CT-05"),
        v("policy-data-source", PolicyDefect.VIEW_INSTALLATION_SEES_TENANTS, "PDS-CT-05"),
        v("system-role", PolicyDefect.ROLE_IGNORES_ISSUER, "SRP-CT-01", "ISO-01"),
        v("system-role", PolicyDefect.ROLE_IGNORES_TENANT, "SRP-CT-01", "ISO-01", "ISO-03"),
        v("system-role", PolicyDefect.ROLE_REVOKE_ALL_TENANTS, "ISO-03"),
        v("system-role", PolicyDefect.ROLE_CACHED, "SRP-CT-02", "SRP-CT-03", "ISO-03"),
        v("system-role", PolicyDefect.ROLE_ON_OUTAGE, "SRP-CT-03"),
        v("system-role", PolicyDefect.ROLE_STALE_ON_OUTAGE, "SRP-CT-03"),
        errors("system-role", PolicyDefect.ROLE_ERROR_ON_OUTAGE, "SRP-CT-03"),
        v("cursor-key", PolicyDefect.KEY_CURRENT_STALE, "CKP-CT-01", "ISO-01", "ISO-03"),
        v("cursor-key", PolicyDefect.KEY_EARLIER_DROPPED, "CKP-CT-01", "ISO-01", "ISO-03"),
        v("cursor-key", PolicyDefect.KEY_IGNORES_TENANT, "CKP-CT-02", "ISO-01", "ISO-03"),
        v("cursor-key", PolicyDefect.KEY_CURRENT_IGNORES_TENANT, "ISO-01", "ISO-03"),
        v("cursor-key", PolicyDefect.KEY_CURRENT_FOREIGN_WITHOUT_OWN, "ISO-01"),
        v("cursor-key", PolicyDefect.KEY_PUT_REPLACES_IN_ALL_TENANTS, "ISO-01", "ISO-03"),
        v("cursor-key", PolicyDefect.KEY_SHORT, "CKP-CT-01", "CKP-CT-02", "CKP-CT-03", "ISO-01", "ISO-03"),
        v("cursor-key", PolicyDefect.KEY_STALE_ON_OUTAGE, "CKP-CT-03"),
        v("cursor-key", PolicyDefect.KEY_SUBSTITUTE_ON_OUTAGE, "CKP-CT-03"),
        errors("cursor-key", PolicyDefect.KEY_ERROR_ON_OUTAGE, "CKP-CT-03"),
        v(
            "policy", PolicyDefect.POLICY_ALLOW_BY_DEFAULT,
            "POL-CT-01", "POL-CT-03", "POL-CT-04", "POL-CT-07", "POL-CT-08", "POL-CT-09", "POL-CT-10", "POL-CT-11",
            "POL-CT-13", "POL-CT-15", "POL-CT-17", "POL-CT-18", "POL-CT-19", "ISO-01", "ISO-03",
        ),
        v("policy", PolicyDefect.POLICY_FAIL_OPEN, "POL-CT-02", "POL-CT-18"),
        v("policy", PolicyDefect.POLICY_UNAVAILABLE_AS_DENY, "POL-CT-02", "POL-CT-18"),
        v(
            "policy", PolicyDefect.POLICY_DECISION_CACHED,
            "POL-CT-02", "POL-CT-03", "POL-CT-07", "POL-CT-11", "POL-CT-18", "POL-CT-19", "ISO-03",
        ),
        v("policy", PolicyDefect.POLICY_IGNORES_TENANT, "POL-CT-04", "POL-CT-11", "POL-CT-19", "ISO-03"),
        v("policy", PolicyDefect.POLICY_INACTIVE_ALLOWED, "POL-CT-05"),
        v("policy", PolicyDefect.POLICY_EXPLICIT_IGNORED, "POL-CT-07"),
        v("policy", PolicyDefect.POLICY_UNKNOWN_VALUE_ALLOWS, "POL-CT-08", "POL-CT-19", "ISO-01"),
        v("policy", PolicyDefect.POLICY_UNKNOWN_VALUE_NOT_PROHIBITING, "POL-CT-19"),
        v("policy", PolicyDefect.POLICY_PERMISSIONS_ALLOW, "POL-CT-09"),
        v("policy", PolicyDefect.POLICY_BATCH_REVERSED, "POL-CT-10", "ISO-01"),
        v("policy", PolicyDefect.POLICY_HIDE_AS_DENY, "POL-CT-10"),
        v("policy", PolicyDefect.POLICY_DELETE_ALL_TENANTS, "POL-CT-11", "ISO-03"),
        v("policy", PolicyDefect.POLICY_DELETE_NOOP, "POL-CT-11"),
        v("policy", PolicyDefect.POLICY_DELETE_NOT_IDEMPOTENT, "POL-CT-11", "ISO-03"),
        v("policy", PolicyDefect.POLICY_INSTALLATION_FROM_TENANTS, "POL-CT-12"),
        v("policy", PolicyDefect.POLICY_REQUIRES_CALL_IGNORED, "POL-CT-13"),
        v("policy", PolicyDefect.POLICY_ALL_OF_IGNORES_OBJECT_PROHIBITION, "POL-CT-14"),
        v("policy", PolicyDefect.POLICY_ALL_OF_FROM_OBJECT, "POL-CT-15"),
        v("policy", PolicyDefect.POLICY_ANY_OF_NEEDS_TYPEWIDE, "POL-CT-15"),
        v("policy", PolicyDefect.POLICY_PROPOSED_IGNORED, "POL-CT-16", "POL-CT-19"),
        v("policy", PolicyDefect.POLICY_PROCESS_ANY, "POL-CT-17", "POL-CT-18"),
        v("policy", PolicyDefect.POLICY_PRINCIPAL_MATCHES_PROCESS, "POL-CT-17"),
        v("policy", PolicyDefect.POLICY_UNAVAILABLE_AS_ERROR, "POL-CT-02", "POL-CT-18"),
        v("policy", PolicyDefect.POLICY_TRANSACTION_FAILS_ON_OUTAGE, "POL-CT-02", "POL-CT-18"),
        v("policy", PolicyDefect.POLICY_BATCH_TOO_FEW_ON_OUTAGE, "POL-CT-02"),
        v("policy", PolicyDefect.POLICY_BATCH_TOO_MANY_ON_OUTAGE, "POL-CT-02"),
        v("policy", PolicyDefect.POLICY_VIEW_THROWS_ON_OUTAGE),
        v("policy", PolicyDefect.POLICY_THROWS_ON_OUTAGE),
        v("policy", PolicyDefect.POLICY_READS_OBJECT_ACROSS_TENANTS, "ISO-01"),
        v("policy", PolicyDefect.POLICY_REVOKE_ALL_TENANTS, "ISO-03"),
        v("policy", PolicyDefect.VIEW_FIND_IGNORES_TENANT, "ISO-01"),
    )

    @TestFactory
    fun `eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen`() = violations.map {
        DynamicTest.dynamicTest("${it.portId} ${it.defect}") {
            val report = PolicyMemoryContracts.ports.getValue(it.portId)(it.defect)
            val detail = (report.failures + report.errors).joinToString("\n") { f -> "${f.fixtureId}: ${f.detail}" }
            assertEquals(it.erroring, report.errors.map { f -> f.fixtureId }.toSet(), "nicht beobachtbar: $detail")
            assertEquals(it.failing, report.failures.map { failure -> failure.fixtureId }.toSet(), detail)
        }
    }

    @TestFactory
    fun `jeder Fall jedes Ports ist durch eine Verletzung gedeckt`() = PolicyMemoryContracts.ports.keys.map { port ->
        DynamicTest.dynamicTest(port) {
            val covered = violations.filter { it.portId == port }.flatMap { it.failing }.toSet()
            val all = PolicyMemoryContracts.ports.getValue(port)(null).cases.map { it.fixtureId }.toSet()
            assertEquals(all, covered, "Fälle ohne Verletzung, die sie rot färbt: ${all - covered}")
        }
    }

    @TestFactory
    fun `jede eingespielte Verletzung ist in einem Port verbaut`() = PolicyDefect.entries.map { defect ->
        DynamicTest.dynamicTest(defect.name) {
            assertTrue(violations.any { it.defect == defect }, "$defect ist nirgends eingespielt")
        }
    }
}
