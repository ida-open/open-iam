package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.AuditDrivingDefect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

class AuditDrivingViolationTest {
    private data class Violation(val port: String, val defect: AuditDrivingDefect, val fixtures: Set<String>)

    private fun query(defect: AuditDrivingDefect, vararg fixtures: String) =
        Violation(AuditQueryContract.PORT_ID, defect, fixtures.toSet())

    private fun verify(defect: AuditDrivingDefect, vararg fixtures: String) =
        Violation(AuditVerifierContract.PORT_ID, defect, fixtures.toSet())

    private fun retention(defect: AuditDrivingDefect, fixture: String) =
        Violation(AuditRetentionContract.PORT_ID, defect, setOf(fixture))

    private fun rejection(defect: AuditDrivingDefect, fixture: String) =
        Violation(IssuerRejectionContract.PORT_ID, defect, setOf(fixture))

    private fun keyRecord(defect: AuditDrivingDefect, fixture: String) =
        Violation(IssuerKeyRecordContract.PORT_ID, defect, setOf(fixture))

    private val violations = listOf(
        query(AuditDrivingDefect.QUERY_NO_ARCHIVE, "AUQ-SC-01"),
        query(AuditDrivingDefect.QUERY_EXTRA_CURSOR, "AUQ-SC-01"),
        query(AuditDrivingDefect.QUERY_IGNORES_TENANT, "AUQ-SC-01", "AUQ-SC-02"),
        query(AuditDrivingDefect.QUERY_FIRST_FOR_MISSING, "AUQ-SC-02"),
        query(AuditDrivingDefect.QUERY_CURSOR_BEFORE_POLICY, "AUQ-SC-02"),
        query(AuditDrivingDefect.QUERY_EXPOSE_FIELD, "AUQ-SC-03"),
        query(AuditDrivingDefect.QUERY_FAILED_AS_HIDE, "AUQ-SC-03"),
        query(AuditDrivingDefect.QUERY_READ_BEFORE_POLICY, "AUQ-SC-02"),
        query(AuditDrivingDefect.QUERY_READ_FOREIGN_BEFORE_POLICY, "AUQ-SC-02"),
        query(AuditDrivingDefect.QUERY_REDACT_ALL_DATES, "AUQ-SC-03"),
        query(AuditDrivingDefect.QUERY_ORDER_BY_ID, "AUQ-SC-01"),
        query(AuditDrivingDefect.QUERY_ORDER_BY_TIME, "AUQ-SC-01"),
        verify(AuditDrivingDefect.VERIFY_ACTIVE_ONLY, "AVR-SC-01", "AVR-SC-04"),
        verify(AuditDrivingDefect.VERIFY_WRONG_INSTALLATION_SCOPE, "AVR-SC-01", "AVR-SC-02"),
        verify(AuditDrivingDefect.VERIFY_WRONG_UNPROTECTED, "AVR-SC-01"),
        verify(AuditDrivingDefect.VERIFY_SKIP_HEAD, "AVR-SC-02"),
        verify(AuditDrivingDefect.VERIFY_SKIP_LATEST, "AVR-SC-02"),
        verify(AuditDrivingDefect.VERIFY_SETUP_LOSES_EARLIER_CHECKPOINT, "AVR-SC-02"),
        verify(AuditDrivingDefect.VERIFY_IGNORE_MISSING_TENANT, "AVR-SC-04"),
        verify(AuditDrivingDefect.VERIFY_OK_WITHOUT_KEYS, "AVR-SC-03"),
        verify(AuditDrivingDefect.VERIFY_NOTICE_AS_OK, "AVR-SC-02"),
        verify(AuditDrivingDefect.VERIFY_LAST_PREPARED_CHAIN, "AVR-SC-01", "AVR-SC-02"),
        retention(AuditDrivingDefect.RETAIN_WRONG_HEAD, "ART-SC-01"),
        retention(AuditDrivingDefect.RETAIN_WRONG_ANCHOR, "ART-SC-01"),
        retention(AuditDrivingDefect.RETAIN_DELETE_UNEXPIRED, "ART-SC-01"),
        retention(AuditDrivingDefect.RETAIN_CHECKS_OLD_HEAD, "ART-SC-01"),
        retention(AuditDrivingDefect.RETAIN_DELETE_WITHOUT_KEY, "ART-SC-02"),
        retention(AuditDrivingDefect.RETAIN_VERIFY_WITHOUT_COMMIT, "ART-SC-02"),
        retention(AuditDrivingDefect.RETAIN_KEEP_DELETED, "ART-SC-03"),
        retention(AuditDrivingDefect.RETAIN_NO_REMOVAL_RECORD, "ART-SC-03"),
        retention(AuditDrivingDefect.RETAIN_DELETE_OUTSIDE_PREFIX, "ART-SC-01"),
        retention(AuditDrivingDefect.RETAIN_ARCHIVE_YOUNG_WITHOUT_KEY, "ART-SC-02"),
        rejection(AuditDrivingDefect.REJECT_WRONG_OBJECT, "IRP-SC-01"),
        rejection(AuditDrivingDefect.REJECT_SHARED_LIMIT, "IRP-SC-02"),
        rejection(AuditDrivingDefect.REJECT_ONE_TOO_MANY, "IRP-SC-02"),
        rejection(AuditDrivingDefect.REJECT_WINDOW_INCLUSIVE, "IRP-SC-02"),
        rejection(AuditDrivingDefect.REJECT_IGNORE_WRITE_FAILURE, "IRP-SC-03"),
        keyRecord(AuditDrivingDefect.RECORD_IGNORE_ARCHIVE, "IKR-SC-01"),
        keyRecord(AuditDrivingDefect.RECORD_IGNORE_TENANT, "IKR-SC-01"),
        keyRecord(AuditDrivingDefect.RECORD_IGNORE_ISSUER, "IKR-SC-01"),
        keyRecord(AuditDrivingDefect.RECORD_IGNORE_VALUE, "IKR-SC-01"),
        keyRecord(AuditDrivingDefect.RECORD_FALSE_ON_UNREADABLE, "IKR-SC-02"),
    )

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `jede Verletzung faerbt genau den erwarteten Fall rot`() = violations.map { violation ->
        DynamicTest.dynamicTest("${violation.port} ${violation.defect}") {
            val report = AuditDrivingMemoryContracts.ports.getValue(violation.port)(violation.defect)
            val detail = (report.failures + report.errors).joinToString("\n") { "${it.fixtureId}: ${it.detail}" }
            assertEquals(emptyList<String>(), report.errors.map { it.fixtureId }, detail)
            assertEquals(violation.fixtures, report.failures.map { it.fixtureId }.toSet(), detail)
        }
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `jeder Fall hat eine Gegenprobe`() = AuditDrivingMemoryContracts.expectedFixtures.map { (port, fixtures) ->
        DynamicTest.dynamicTest(port) {
            val proven = violations.filter { it.port == port }.flatMap { it.fixtures }.toSet()
            assertEquals(fixtures.toSet(), proven)
        }
    }

    @org.junit.jupiter.api.Test
    fun `jede Abweichung ist genau einmal im Katalog`() {
        assertEquals(AuditDrivingDefect.entries.toSet(), violations.map { it.defect }.toSet())
        assertEquals(AuditDrivingDefect.entries.size, violations.size)
    }
}
