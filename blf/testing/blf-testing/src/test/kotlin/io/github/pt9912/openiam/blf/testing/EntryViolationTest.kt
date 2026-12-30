package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.EntryDefect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

/**
 * Jedes Szenario der Einstiegs-Ports des Kerns wird rot, wenn das Testdouble die Zusage bricht, die es prüft:
 * je Verletzung der Port, in den sie eingespielt ist, und genau die Szenarien, die rot werden
 * müssen. Die Menge ist gleich, nicht Teilmenge: ein weiteres rotes Szenario nennt eine Kopplung, ein fehlendes ein
 * Szenario, das die Zusage nicht prüft. Eine Kopplung ist gewollt, wo ein Szenario dieselbe Frage nach einer Änderung
 * wiederholt (`JOB_DISCARD_NOT_APPLIED`: `resume` und `discard` lesen den Zustand nach `discard`) oder ein Mandant die
 * Einheiten eines anderen bearbeitet (`WORK_TENANT_SCOPE_LEAKS`).
 */
class EntryViolationTest {
    private class Violation(val portId: String, val defect: EntryDefect, val failing: Set<String>)

    private fun work(defect: EntryDefect, vararg failing: String) =
        Violation("background-work", defect, failing.toSet())

    private fun job(defect: EntryDefect, vararg failing: String) =
        Violation("recalculation-job", defect, failing.toSet())

    private fun life(defect: EntryDefect, vararg failing: String) =
        Violation("framework-lifecycle", defect, failing.toSet())

    private val violations = listOf(
        work(EntryDefect.WORK_PROCESSES_ALL, "BGW-SC-02", "BGW-SC-06"),
        work(EntryDefect.WORK_ISSUER_EMPTY_PROCESSED, "BGW-SC-01"),
        work(EntryDefect.WORK_ISSUER_REQUIRES_TENANT, "BGW-SC-01", "BGW-SC-02"),
        work(EntryDefect.WORK_ISSUER_OVER_LIMIT, "BGW-SC-02"),
        work(EntryDefect.WORK_ISSUER_HIDES_REST, "BGW-SC-02"),
        work(EntryDefect.WORK_ISSUER_REPORTS_WITHOUT_PROCESSING, "BGW-SC-02"),
        work(EntryDefect.WORK_ISSUER_ACCEPTS_TENANT, "BGW-SC-05"),
        work(EntryDefect.WORK_ISSUER_ACCEPTS_ALL_TENANTS, "BGW-SC-05"),
        work(EntryDefect.WORK_ISSUER_REJECTS_AFTER_PROCESSING, "BGW-SC-05"),
        work(EntryDefect.WORK_ISSUER_UNOWNED_INSTALLATION, "BGW-SC-05"),
        work(EntryDefect.WORK_GROUP_SHORT, "BGW-SC-02", "BGW-SC-06"),
        work(EntryDefect.WORK_GROUP_PLUS_ONE, "BGW-SC-02", "BGW-SC-06"),
        work(EntryDefect.WORK_MORE_AT_EXACT_GROUP, "BGW-SC-02"),
        work(EntryDefect.WORK_MORE_ALWAYS, "BGW-SC-01", "BGW-SC-02"),
        work(EntryDefect.WORK_MORE_NEVER, "BGW-SC-02", "BGW-SC-06"),
        work(EntryDefect.WORK_NO_LEASE, "BGW-SC-03"),
        work(EntryDefect.WORK_TENANT_SCOPE_LEAKS, "BGW-SC-02", "BGW-SC-06", "BGW-SC-07"),
        work(EntryDefect.WORK_SUSPENDED_PROCESSES, "BGW-SC-04", "BGW-SC-06"),
        work(EntryDefect.WORK_SUSPENDED_STOPS_ALL, "BGW-SC-04"),
        work(EntryDefect.WORK_SUSPENDED_CATCHUP_RUNS, "BGW-SC-04"),
        work(EntryDefect.WORK_SUSPENDED_ACTIVATION_RUNS, "BGW-SC-04"),
        work(EntryDefect.WORK_SUSPENDED_EVENTS_RUN, "BGW-SC-04"),
        work(EntryDefect.WORK_SUSPENDED_PSEUDONYMIZATION_RUNS, "BGW-SC-04"),
        work(EntryDefect.WORK_RESTING_REPORTS_MORE, "BGW-SC-04"),
        work(EntryDefect.WORK_SKIPS_KEY_RECONCILIATION, "BGW-SC-04"),
        work(EntryDefect.WORK_SUSPENDED_THROWS, "BGW-SC-04", "BGW-SC-06"),
        work(EntryDefect.WORK_DELETION_PENDING_PROCESSES, "BGW-SC-04"),
        work(EntryDefect.WORK_FOREIGN_ACCEPTED, "BGW-SC-05"),
        work(EntryDefect.WORK_SCOPE_UNCHECKED, "BGW-SC-05"),
        work(EntryDefect.WORK_INSTALLATION_REFUSED, "BGW-SC-05"),
        work(EntryDefect.WORK_ALL_PROCESSES_DELETED, "BGW-SC-06"),
        work(EntryDefect.WORK_ALL_PROCESSES_SUSPENDED, "BGW-SC-04", "BGW-SC-06"),
        work(EntryDefect.WORK_ALL_UNORDERED, "BGW-SC-06", "BGW-SC-07"),
        work(EntryDefect.WORK_ALL_ONE_GROUP_TOTAL, "BGW-SC-06", "BGW-SC-07"),
        work(EntryDefect.WORK_ALL_MIXES_TENANTS, "BGW-SC-06"),
        work(EntryDefect.WORK_ALL_STOPS_AT_FAILURE, "BGW-SC-07"),
        work(EntryDefect.WORK_ALL_SWALLOWS_FAILURE, "BGW-SC-07"),
        work(EntryDefect.WORK_ALL_ONLY_PERSISTENCE, "BGW-SC-07"),
        work(EntryDefect.WORK_SINGLE_LEAKS_FAILURE, "BGW-SC-07"),
        work(EntryDefect.WORK_ALL_PROCESSED_LAST_ONLY, "BGW-SC-06"),
        work(EntryDefect.WORK_ALL_MORE_LAST_ONLY, "BGW-SC-06"),
        work(EntryDefect.WORK_READY_UNCHECKED, "BGW-SC-08"),
        work(EntryDefect.WORK_READY_AFTER_TENANT, "BGW-SC-08"),
        work(EntryDefect.WORK_READY_AFTER_WORK, "BGW-SC-08"),
        work(EntryDefect.WORK_UNKNOWN_TENANT_SILENT, "BGW-SC-09"),
        work(EntryDefect.WORK_DELETED_TENANT_SILENT, "BGW-SC-09"),
        job(EntryDefect.JOB_LIST_OMITS_DISCARDED_WITHOUT_STATUS, "RJP-SC-01", "RJP-SC-03", "RJP-SC-04", "RJP-SC-07"),
        job(EntryDefect.JOB_LIST_OMITS_DISCARDED_WITH_STATUS, "RJP-SC-03"),
        job(EntryDefect.JOB_LIST_RETURNS_OLD_DISCARDED_STATUS, "RJP-SC-07"),
        job(EntryDefect.JOB_LIST_DISCARDED_IGNORES_TENANT, "RJP-SC-03"),
        job(EntryDefect.JOB_LIST_DISCARDED_RESUME_RIGHT_ONLY, "RJP-SC-03"),
        job(EntryDefect.JOB_LIST_DISCARDED_READ_RIGHT_ONLY, "RJP-SC-03"),
        job(EntryDefect.JOB_LIST_IGNORES_TENANT, "RJP-SC-01", "RJP-SC-03", "RJP-SC-06"),
        job(EntryDefect.JOB_LIST_SIGNED_ORDER, "RJP-SC-01"),
        job(EntryDefect.JOB_LIST_UNSORTED, "RJP-SC-01"),
        job(EntryDefect.JOB_LIST_CURSOR_INCLUSIVE, "RJP-SC-01", "RJP-SC-02", "RJP-SC-04"),
        job(EntryDefect.JOB_LIST_IGNORES_LIMIT, "RJP-SC-01", "RJP-SC-02", "RJP-SC-04"),
        job(EntryDefect.JOB_LIST_LIMIT_UNCHECKED, "RJP-SC-02"),
        job(EntryDefect.JOB_LIST_LIMIT_MAX_EXCLUSIVE, "RJP-SC-02"),
        job(EntryDefect.JOB_LIST_LIMIT_ABOVE_MAX_ACCEPTED, "RJP-SC-02"),
        job(EntryDefect.JOB_LIST_LIMIT_ZERO_ACCEPTED, "RJP-SC-02"),
        job(EntryDefect.JOB_LIST_LIMIT_ONE_REJECTED, "RJP-SC-01", "RJP-SC-02", "RJP-SC-04"),
        job(EntryDefect.JOB_LIST_DEFAULT_LIMIT_WRONG, "RJP-SC-02"),
        job(EntryDefect.JOB_LIST_CURSOR_ALWAYS, "RJP-SC-01", "RJP-SC-02", "RJP-SC-04"),
        job(EntryDefect.JOB_LIST_CURSOR_FOR_FORBIDDEN, "RJP-SC-04"),
        job(EntryDefect.JOB_LIST_FILTER_EITHER, "RJP-SC-03"),
        job(EntryDefect.JOB_LIST_IGNORES_STATUS, "RJP-SC-03"),
        job(EntryDefect.JOB_LIST_IGNORES_OBJECT_FILTER, "RJP-SC-03"),
        job(EntryDefect.JOB_LIST_SHOWS_FORBIDDEN, "RJP-SC-03", "RJP-SC-04"),
        job(EntryDefect.JOB_LIST_RESUME_RIGHT_ONLY, "RJP-SC-03", "RJP-SC-04"),
        job(EntryDefect.JOB_LIST_READ_RIGHT_ONLY, "RJP-SC-03", "RJP-SC-04"),
        job(EntryDefect.JOB_LIST_RESTRICTED_NEVER, "RJP-SC-03", "RJP-SC-04"),
        job(EntryDefect.JOB_LIST_RESTRICTED_ALWAYS, "RJP-SC-01", "RJP-SC-03", "RJP-SC-04"),
        job(EntryDefect.JOB_ACT_STATE_BEFORE_PERMISSION, "RJP-SC-05"),
        job(EntryDefect.JOB_ACT_RESUME_RIGHT_ONLY, "RJP-SC-05"),
        job(EntryDefect.JOB_ACT_READ_RIGHT_ONLY, "RJP-SC-05"),
        job(EntryDefect.JOB_ACT_RIGHT_AT_ANY_OBJECT, "RJP-SC-05"),
        job(EntryDefect.JOB_ACT_IGNORES_TENANT, "RJP-SC-06"),
        job(EntryDefect.JOB_ACT_UNKNOWN_IS_NOT_FOUND, "RJP-SC-06"),
        job(EntryDefect.JOB_ACT_MESSAGE_REVEALS_REASON, "RJP-SC-06"),
        job(EntryDefect.JOB_RESUME_ANY_STATE, "RJP-SC-05", "RJP-SC-07"),
        job(EntryDefect.JOB_DISCARD_ANY_STATE, "RJP-SC-05", "RJP-SC-07"),
        job(EntryDefect.JOB_RESUME_KEEPS_ATTEMPTS, "RJP-SC-07"),
        job(EntryDefect.JOB_RESUME_DISCARDED, "RJP-SC-07"),
        job(EntryDefect.JOB_DISCARD_DISCARDED_SUCCEEDS, "RJP-SC-07"),
        job(EntryDefect.JOB_DISCARD_NOT_APPLIED, "RJP-SC-07", "RJP-SC-08", "RJP-SC-09"),
        job(EntryDefect.JOB_CMD_NOT_RECORDED, "RJP-SC-08"),
        job(EntryDefect.JOB_CMD_CONFLICT_IGNORED, "RJP-SC-08"),
        job(EntryDefect.JOB_CMD_SHARED_ACROSS_OPERATIONS, "RJP-SC-08"),
        job(EntryDefect.JOB_CMD_SHARED_ACROSS_PRINCIPALS, "RJP-SC-08"),
        job(EntryDefect.JOB_CMD_IGNORES_ISSUER, "RJP-SC-08"),
        job(EntryDefect.JOB_CMD_IGNORES_TENANT, "RJP-SC-08"),
        job(EntryDefect.JOB_CMD_RECORDS_REJECTION, "RJP-SC-08"),
        job(EntryDefect.JOB_CMD_FORM_UNCHECKED, "RJP-SC-09"),
        job(EntryDefect.JOB_CMD_LENGTH_127, "RJP-SC-09"),
        job(EntryDefect.JOB_CMD_LENGTH_129, "RJP-SC-09"),
        job(EntryDefect.JOB_CMD_EMPTY_ACCEPTED, "RJP-SC-09"),
        job(EntryDefect.JOB_CMD_MIN_LENGTH_2, "RJP-SC-09"),
        job(EntryDefect.JOB_READY_UNCHECKED, "RJP-SC-10"),
        job(EntryDefect.JOB_READY_AFTER_PERMISSION, "RJP-SC-10"),
        job(EntryDefect.JOB_SUSPENDED_ALLOWED, "RJP-SC-11"),
        job(EntryDefect.JOB_SUSPENDED_LIST_ALLOWED, "RJP-SC-11"),
        job(EntryDefect.JOB_SUSPENDED_AFTER_PERMISSION, "RJP-SC-11"),
        job(EntryDefect.JOB_DELETED_AS_SUSPENDED, "RJP-SC-11"),
        life(
            EntryDefect.LIFE_PROBE_OPEN,
            "FLC-SC-01", "FLC-SC-04", "FLC-SC-05", "FLC-SC-07", "FLC-SC-14", "FLC-SC-17", "FLC-SC-19", "FLC-SC-23",
        ),
        life(EntryDefect.LIFE_REPORT_NOT_KEPT, "FLC-SC-02", "FLC-SC-13"),
        life(EntryDefect.LIFE_SAME_REQUEST_INVALID, "FLC-SC-02", "FLC-SC-13"),
        life(EntryDefect.LIFE_OTHER_REQUEST_ACCEPTED, "FLC-SC-03"),
        life(EntryDefect.LIFE_STATE_INVALID_AS_INITIALIZATION_FAILED, "FLC-SC-03", "FLC-SC-05", "FLC-SC-07"),
        life(EntryDefect.LIFE_ARCHIVE_RETURNS_MESSAGING_CODE, "FLC-SC-04"),
        life(EntryDefect.LIFE_ARCHIVE_INVALID_REFERENCE, "FLC-SC-04"),
        life(EntryDefect.LIFE_ARCHIVE_IGNORES_ENABLED_REFERENCE, "FLC-SC-04"),
        life(EntryDefect.LIFE_ARCHIVE_REJECTS_LONGEST_REFERENCE, "FLC-SC-04"),
        life(EntryDefect.LIFE_CONSUMERS_RETURN_MESSAGING_CODE, "FLC-SC-04"),
        life(EntryDefect.LIFE_FAILURE_KEEPS_INITIALIZING, "FLC-SC-04"),
        life(EntryDefect.LIFE_FAILURE_CLOSES, "FLC-SC-04"),
        life(EntryDefect.LIFE_FAILURE_DROPS_SUBJECT, "FLC-SC-04"),
        life(EntryDefect.LIFE_SHUTDOWN_KEEPS_READY, "FLC-SC-05", "FLC-SC-06", "FLC-SC-20", "FLC-SC-22"),
        life(EntryDefect.LIFE_UNFINISHED_ZERO, "FLC-SC-05", "FLC-SC-20", "FLC-SC-21", "FLC-SC-22"),
        life(EntryDefect.LIFE_UNFINISHED_OFF_BY_ONE, "FLC-SC-05", "FLC-SC-06", "FLC-SC-20", "FLC-SC-21", "FLC-SC-22"),
        life(EntryDefect.LIFE_SHUTDOWN_TWICE_THROWS, "FLC-SC-05"),
        life(EntryDefect.LIFE_REINIT_AFTER_CLOSED, "FLC-SC-05"),
        life(EntryDefect.LIFE_DURING_INITIALIZING_ACCEPTED, "FLC-SC-07"),
        life(EntryDefect.LIFE_READY_EARLY, "FLC-SC-07"),
        life(EntryDefect.LIFE_VERIFICATION_IN_RESTORE_ORDER, "FLC-SC-08"),
        life(EntryDefect.LIFE_REPORT_DROPS_RESTORE_ID, "FLC-SC-08"),
        life(EntryDefect.LIFE_REPORT_DROPS_CONSUMERS, "FLC-SC-04"),
        life(EntryDefect.LIFE_REPORT_UNBOUND_CONSUMERS, "FLC-SC-08"),
        life(EntryDefect.LIFE_VERIFICATION_WITHOUT_RESTORE, "FLC-SC-02"),
        life(
            EntryDefect.LIFE_VERIFICATION_ABSENT,
            "FLC-SC-08", "FLC-SC-09", "FLC-SC-10", "FLC-SC-11", "FLC-SC-12", "FLC-SC-17",
        ),
        life(
            EntryDefect.LIFE_VERIFICATION_NO_INSTALLATION,
            "FLC-SC-08", "FLC-SC-09", "FLC-SC-10", "FLC-SC-11", "FLC-SC-12",
        ),
        life(
            EntryDefect.LIFE_VERIFICATION_INSTALLATION_NEEDS_SEQUENCE,
            "FLC-SC-09", "FLC-SC-10", "FLC-SC-11", "FLC-SC-12",
        ),
        life(
            EntryDefect.LIFE_VERIFICATION_NAMED_TENANTS_ONLY,
            "FLC-SC-08", "FLC-SC-09", "FLC-SC-10", "FLC-SC-11", "FLC-SC-12",
        ),
        life(
            EntryDefect.LIFE_VERIFICATION_TENANT_ID_MISSING,
            "FLC-SC-08", "FLC-SC-09", "FLC-SC-10", "FLC-SC-11", "FLC-SC-12",
        ),
        life(EntryDefect.LIFE_FINDING_DROPPED, "FLC-SC-10", "FLC-SC-11"),
        life(EntryDefect.LIFE_FINDING_RESULT_OK, "FLC-SC-10", "FLC-SC-11"),
        life(EntryDefect.LIFE_FINDING_MIXES_TENANTS, "FLC-SC-10", "FLC-SC-11"),
        life(EntryDefect.LIFE_FINDING_WRONG_CODE, "FLC-SC-10", "FLC-SC-11"),
        life(EntryDefect.LIFE_FINDING_FAILS_INITIALIZATION, "FLC-SC-10", "FLC-SC-11"),
        life(EntryDefect.LIFE_FINDING_NOT_READY, "FLC-SC-10", "FLC-SC-11"),
        life(EntryDefect.LIFE_RESTORE_GAP_AS_MANIPULATION, "FLC-SC-09", "FLC-SC-10", "FLC-SC-11", "FLC-SC-12"),
        life(
            EntryDefect.LIFE_VERIFICATION_DUPLICATES_CHAIN,
            "FLC-SC-08", "FLC-SC-09", "FLC-SC-10", "FLC-SC-11", "FLC-SC-12",
        ),
        life(EntryDefect.LIFE_NOT_EXECUTED_AS_OK, "FLC-SC-12"),
        life(EntryDefect.LIFE_NOT_EXECUTED_DROPS_CHAIN, "FLC-SC-12"),
        life(EntryDefect.LIFE_NOT_EXECUTED_MIXES, "FLC-SC-12"),
        life(EntryDefect.LIFE_NOT_EXECUTED_FAILS_INITIALIZATION, "FLC-SC-12"),
        life(EntryDefect.LIFE_PARTICIPANT_BINDS_EAGERLY, "FLC-SC-13", "FLC-SC-14"),
        life(EntryDefect.LIFE_PARTICIPANT_REVERSES_BINDINGS, "FLC-SC-13", "FLC-SC-18"),
        life(EntryDefect.LIFE_PARTICIPANT_IGNORES_REQUIRED, "FLC-SC-14"),
        life(EntryDefect.LIFE_PARTICIPANT_WRONG_REQUIRED_NAME, "FLC-SC-14"),
        life(EntryDefect.LIFE_PARTICIPANT_STORED_EARLY, "FLC-SC-13"),
        life(EntryDefect.LIFE_PARTICIPANT_RESTORES_BEFORE_AUDIT, "FLC-SC-15"),
        life(EntryDefect.LIFE_PARTICIPANT_MARKS_FIRST_TENANT, "FLC-SC-16", "FLC-SC-17"),
        life(EntryDefect.LIFE_PARTICIPANT_MARKS_BEFORE_DELETION, "FLC-SC-16"),
        life(EntryDefect.LIFE_PARTICIPANT_MARKS_WHEN_DISABLED, "FLC-SC-18"),
        life(EntryDefect.LIFE_PARTICIPANT_IGNORES_MARK_ERROR, "FLC-SC-17"),
        life(EntryDefect.LIFE_PARTICIPANT_READS_POLICIES_AGAIN, "FLC-SC-18", "FLC-SC-19", "FLC-SC-23"),
        life(EntryDefect.LIFE_PARTICIPANT_ACKNOWLEDGES_EARLY, "FLC-SC-17", "FLC-SC-18", "FLC-SC-19"),
        life(EntryDefect.LIFE_PARTICIPANT_STARTS_EARLY, "FLC-SC-20", "FLC-SC-21", "FLC-SC-22"),
        life(EntryDefect.LIFE_PARTICIPANT_LATE_START, "FLC-SC-20"),
        life(EntryDefect.LIFE_PARTICIPANT_ADMISSION_UNTIL_STOP, "FLC-SC-22"),
        life(EntryDefect.LIFE_PARTICIPANT_OMITS_STOP, "FLC-SC-20"),
        life(EntryDefect.LIFE_PARTICIPANT_SKIPS_AUDIT_RESTORE, "FLC-SC-15"),
        life(EntryDefect.LIFE_PARTICIPANT_SKIPS_DELETION_REPLAY, "FLC-SC-16"),
        life(EntryDefect.LIFE_PARTICIPANT_SKIPS_ISSUER_SETTINGS, "FLC-SC-18"),
        life(EntryDefect.LIFE_PARTICIPANT_SKIPS_ISSUER_AUDIT, "FLC-SC-18", "FLC-SC-19"),
        life(EntryDefect.LIFE_PARTICIPANT_READS_POLICIES_LATE, "FLC-SC-18", "FLC-SC-23"),
        life(EntryDefect.LIFE_PARTICIPANT_SKIPS_ISSUER_VALIDATION, "FLC-SC-23"),
        life(EntryDefect.LIFE_PARTICIPANT_DELIVERS_LATE_START, "FLC-SC-20"),
    )

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `eine eingespielte Verletzung faerbt genau die Szenarien rot, die ihre Zusage pruefen`() = violations.map {
        DynamicTest.dynamicTest("${it.portId} ${it.defect}") {
            assertTrue(it.failing.isNotEmpty(), "${it.defect} färbt kein Szenario rot")
            val report = EntryMemoryContracts.ports.getValue(it.portId)(it.defect)
            val detail = (report.failures + report.errors).joinToString("\n") { f -> "${f.fixtureId}: ${f.detail}" }
            assertEquals(emptyList<String>(), report.errors.map { f -> f.fixtureId }, "nicht beobachtbar: $detail")
            assertEquals(it.failing, report.failures.map { failure -> failure.fixtureId }.toSet(), detail)
        }
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `jedes Szenario jedes Ports ist durch eine Verletzung gedeckt`() = EntryMemoryContracts.ports.keys.map { port ->
        DynamicTest.dynamicTest(port) {
            val covered = violations.filter { it.portId == port }.flatMap { it.failing }.toSet()
            val all = EntryMemoryContracts.ports.getValue(port)(null).cases.map { it.fixtureId }.toSet()
            assertEquals(all, covered, "Szenarien ohne Verletzung, die sie rot färbt: ${all - covered}")
        }
    }

    @TestFactory
    fun `jede eingespielte Verletzung ist in einem Port verbaut`() = EntryDefect.entries.map { defect ->
        DynamicTest.dynamicTest(defect.name) {
            assertTrue(violations.any { it.defect == defect }, "$defect ist nirgends eingespielt")
        }
    }

    @TestFactory
    fun `der Port einer Verletzung folgt dem Praefix ihres Namens`() = violations.map {
        DynamicTest.dynamicTest(it.defect.name) {
            val prefix = mapOf(
                "background-work" to "WORK_", "recalculation-job" to "JOB_", "framework-lifecycle" to "LIFE_",
            )
            assertTrue(it.defect.name.startsWith(prefix.getValue(it.portId)), "${it.defect} in ${it.portId}")
        }
    }
}
