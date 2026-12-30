package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymKeys
import io.github.pt9912.openiam.blf.testing.memory.MemoryPseudonymizationRuns
import io.github.pt9912.openiam.blf.testing.memory.PseudonymDefect
import io.github.pt9912.openiam.blf.testing.memory.ReidentificationPersonDefect
import io.github.pt9912.openiam.blf.testing.memory.RepetitionDefect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import java.time.Duration

/**
 * Jeder Fall der Ports von Pseudonymisierung und Ablage wird rot, wenn das Testdouble die Zusage bricht, die er prüft:
 * je Verletzung der Port, in den sie eingespielt ist, und genau die Fälle, die rot werden müssen.
 * Die Menge ist gleich, nicht Teilmenge: ein weiterer roter Fall nennt eine Kopplung, ein fehlender einen Fall, der die
 * Zusage nicht prüft.
 */
class PseudonymViolationTest {
    private class Violation(
        val portId: String,
        val defect: Enum<*>,
        val failing: Set<String>,
        val verdict: Verdict,
    )

    private fun v(portId: String, defect: Enum<*>, vararg failing: String, verdict: Verdict = Verdict.FAIL) =
        Violation(portId, defect, failing.toSet(), verdict)

    private val violations: List<Violation> by lazy {
        catalog + codeViolations + personViolations + repetitionViolations
    }

    private val catalog = listOf(
        v("pseudonym-key", PseudonymDefect.KEYS_DROP_DESTROYED, "PKP-CT-01", "PKP-CT-04", "PKP-CT-05"),
        v("pseudonym-key", PseudonymDefect.KEYS_DROP_STATE_TIMES, "PKP-CT-01", "PKP-CT-05"),
        v("pseudonym-key", PseudonymDefect.KEYS_IGNORE_TENANT, "PKP-CT-02", "PKP-CT-04", "ISO-01"),
        v("pseudonym-key", PseudonymDefect.KEY_STATE_IGNORES_TENANT, "PKP-CT-02", "PKP-CT-05", "ISO-01"),
        v("pseudonym-key", PseudonymDefect.KEY_OPS_IGNORE_TENANT, "PKP-CT-02"),
        v("pseudonym-key", PseudonymDefect.KEY_SHARED_ACROSS_TENANTS, "ISO-01"),
        v("pseudonym-key", PseudonymDefect.KEYS_EMPTY_ON_UNREACHABLE, "PKP-CT-03"),
        v("pseudonym-key", PseudonymDefect.DESTROY_IGNORES_CONFIRMATION, "PKP-CT-04"),
        v("pseudonym-key", PseudonymDefect.DESTROY_PENDING_DESTROYS, "PKP-CT-04"),
        v("pseudonym-key", PseudonymDefect.DESTROY_KEEPS_KEYS_USABLE, "PKP-CT-04"),
        v("pseudonym-key", PseudonymDefect.DESTROY_REACHES_OTHER_TENANT, "PKP-CT-04", "PKP-CT-05"),
        v("pseudonym-key", PseudonymDefect.ACTIVE_KEY_IGNORES_REVOCATION, "PKP-CT-05"),
        v("pseudonym-key", PseudonymDefect.ACTIVE_KEY_EMPTY_WHEN_NONE, "PKP-CT-05"),
        v("pseudonym-key", PseudonymDefect.ACTIVE_KEY_IGNORES_RETIREMENT, "PKP-CT-05"),
        v("pseudonym-key", PseudonymDefect.RETIRED_KEY_BECOMES_UNREADABLE, "PKP-CT-05"),
        v("pseudonym-key", PseudonymDefect.ACTIVE_KEY_IGNORES_DESTRUCTION, "PKP-CT-05"),
        v("pseudonym-key", PseudonymDefect.ACTIVE_KEY_IGNORES_SIZE, "PKP-CT-05"),
        v("pseudonym-key", PseudonymDefect.KEY_STATE_UNKNOWN_EMPTY, "PKP-CT-02", "PKP-CT-05", "ISO-01"),
        v("pseudonym-key", PseudonymDefect.KEY_STATE_DESTROYED_THROWS, "PKP-CT-05"),
        v("pseudonym-key", PseudonymDefect.DESTROY_NOT_IDEMPOTENT, "PKP-CT-04"),
        v("pseudonym-vault", PseudonymDefect.VAULT_DUPLICATE_TOKEN_REPLACES, "VLT-CT-02", "ISO-04"),
        v("pseudonym-vault", PseudonymDefect.VAULT_DUPLICATE_LOOKUP_ACCEPTED, "VLT-CT-02", "ISO-04"),
        v("pseudonym-vault", PseudonymDefect.VAULT_DUPLICATE_SILENT, "VLT-CT-02", "ISO-04"),
        v("pseudonym-vault", PseudonymDefect.VAULT_UNIQUE_ACROSS_TENANTS, "VLT-CT-05", "ISO-01", "ISO-02", "ISO-04"),
        v(
            "pseudonym-vault", PseudonymDefect.VAULT_CONTEXT_TENANT_WINS,
            "VLT-CT-07", "ISO-01", "ISO-02", "ISO-03", "ISO-06",
        ),
        v("pseudonym-vault", PseudonymDefect.VAULT_SCOPE_NOT_CHECKED, "VLT-CT-07", "ISO-03"),
        v("pseudonym-vault", PseudonymDefect.VAULT_INSERT_ACCEPTS_ZERO_REFS, "VLT-CT-06"),
        v("pseudonym-vault", PseudonymDefect.VAULT_INSERT_ACCEPTS_NEGATIVE_REFS, "VLT-CT-06"),
        v(
            "pseudonym-vault", PseudonymDefect.VAULT_INSERT_REJECTS_ONE_REF,
            "VLT-CT-01", "VLT-CT-02", "VLT-CT-03", "VLT-CT-05", "VLT-CT-06", "ISO-01", "ISO-02", "ISO-04", "ISO-06",
        ),
        v("pseudonym-vault", PseudonymDefect.VAULT_ERASE_ACCEPTS_ZERO_LIMIT, "VLT-CT-06"),
        v("pseudonym-vault", PseudonymDefect.VAULT_ERASE_ACCEPTS_NEGATIVE_LIMIT, "VLT-CT-06"),
        v("pseudonym-vault", PseudonymDefect.VAULT_ERASE_REJECTS_LIMIT_ONE, "VLT-CT-06"),
        v(
            "pseudonym-vault", PseudonymDefect.VAULT_GET_IGNORES_ATTRIBUTE,
            "VLT-CT-01", "VLT-CT-06", "VLT-CT-07", "ISO-01",
        ),
        v("pseudonym-vault", PseudonymDefect.VAULT_FIND_IGNORES_KEY_ID, "VLT-CT-01"),
        v("pseudonym-vault", PseudonymDefect.VAULT_KEEPS_FIRST_LOOKUP_ONLY, "VLT-CT-01", "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_ADDREF_NO_INCREMENT, "VLT-CT-03", "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_RELEASE_KEEPS_AT_ZERO, "VLT-CT-03", "VLT-CT-06", "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_RELEASE_REMOVES_AT_ONE, "VLT-CT-03", "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_RESEAL_KEEPS_OLD_LOOKUPS, "VLT-CT-04", "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_RESEAL_RESETS_REF_COUNT, "VLT-CT-04", "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_WRITES_ESCAPE_TRANSACTION, "VLT-CT-05", "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_ERASE_ALL_TENANTS, "VLT-CT-05", "VLT-CT-06"),
        v("pseudonym-vault", PseudonymDefect.VAULT_DUPLICATE_WRONG_CODE, "VLT-CT-02", "VLT-CT-06", "ISO-04"),
        v("pseudonym-vault", PseudonymDefect.VAULT_DUPLICATE_WITHOUT_CONTEXT, "VLT-CT-02", "VLT-CT-06", "ISO-04"),
        v("pseudonym-vault", PseudonymDefect.VAULT_ADDREF_UNKNOWN_SILENT, "VLT-CT-06", "ISO-03"),
        v("pseudonym-vault", PseudonymDefect.VAULT_RESEAL_UNKNOWN_SILENT, "VLT-CT-06", "ISO-03"),
        v("pseudonym-vault", PseudonymDefect.VAULT_FAILURE_MESSAGE_LEAKS_SEALED, "VLT-CT-06", "ISO-03"),
        v("pseudonym-vault", PseudonymDefect.VAULT_RELEASE_UNKNOWN_THROWS, "VLT-CT-06", "ISO-03"),
        v("pseudonym-vault", PseudonymDefect.VAULT_RELEASE_IGNORES_ATTRIBUTE, "VLT-CT-06"),
        v("pseudonym-vault", PseudonymDefect.VAULT_RESEAL_ACCEPTS_FOREIGN_LOOKUP, "VLT-CT-02", "VLT-CT-06"),
        v("pseudonym-vault", PseudonymDefect.VAULT_ERASE_IGNORES_LIMIT, "VLT-CT-06"),
        v("pseudonym-vault", PseudonymDefect.VAULT_ERASE_COUNT_IS_LIMIT, "VLT-CT-05", "VLT-CT-06"),
        v("pseudonym-vault", PseudonymDefect.VAULT_ERASE_ONE_OVER_LIMIT, "VLT-CT-06"),
        v("pseudonym-vault", PseudonymDefect.VAULT_ERASE_ONE_UNDER_LIMIT, "VLT-CT-06"),
        v("pseudonym-vault", PseudonymDefect.VAULT_RESEAL_REJECTS_OWN_LOOKUP, "VLT-CT-04", "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_BOUND_DROPS_LOOKUP, "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_BOUND_DROPS_REF_COUNT, "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_BOUND_THROWS_FOR_UNKNOWN, "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_BOUND_PLACEHOLDER_FOR_UNKNOWN, "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_BOUND_LOCKS_UNKNOWN, "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_BOUND_SCOPE_NOT_CHECKED, "VLT-CT-07", "ISO-03"),
        v("pseudonym-vault", PseudonymDefect.VAULT_BOUND_WITHOUT_LOCK, "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_BOUND_STALE, "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_ADDREF_IGNORES_BINDING, "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_RELEASE_IGNORES_BINDING, "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_RESEAL_IGNORES_BINDING, "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_ERASE_IGNORES_BINDING, "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_GET_WAITS_FOR_BINDING, "VLT-CT-07"),
        v("pseudonym-vault", PseudonymDefect.VAULT_FIND_WAITS_FOR_BINDING, "VLT-CT-07"),
        v(
            "pseudonym-vault", PseudonymDefect.VAULT_GET_THROWS_FOR_UNKNOWN,
            "VLT-CT-01", "VLT-CT-02", "VLT-CT-03", "VLT-CT-05", "VLT-CT-06", "VLT-CT-07", "ISO-01", "ISO-03",
            "ISO-06",
        ),
        v(
            "pseudonym-vault", PseudonymDefect.VAULT_GET_PLACEHOLDER_FOR_UNKNOWN,
            "VLT-CT-01", "VLT-CT-02", "VLT-CT-03", "VLT-CT-05", "VLT-CT-06", "VLT-CT-07", "ISO-01", "ISO-03",
            "ISO-06",
        ),
        v(
            "pseudonym-vault", PseudonymDefect.VAULT_FIND_THROWS_FOR_UNKNOWN,
            "VLT-CT-01", "VLT-CT-03", "VLT-CT-04", "VLT-CT-05", "VLT-CT-06", "ISO-06",
        ),
        v(
            "pseudonym-vault", PseudonymDefect.VAULT_READ_THROWS_FOR_FOREIGN,
            "VLT-CT-01", "VLT-CT-05", "ISO-01", "ISO-03", "ISO-06",
        ),
        v("lookup-key", PseudonymDefect.LOOKUP_MAC_NOT_STABLE, "LKP-CT-01", "LKP-CT-02"),
        v("lookup-key", PseudonymDefect.LOOKUP_MAC_SHORT, "LKP-CT-01"),
        v("lookup-key", PseudonymDefect.LOOKUP_MAC_IGNORES_INPUT, "LKP-CT-01"),
        v("lookup-key", PseudonymDefect.LOOKUP_ACTIVE_NOT_READABLE, "LKP-CT-01", "LKP-CT-02"),
        v("lookup-key", PseudonymDefect.LOOKUP_ROTATION_DROPS_FORMER, "LKP-CT-02", "ISO-01"),
        v("lookup-key", PseudonymDefect.LOOKUP_ROTATION_CHANGES_MAC, "LKP-CT-02"),
        v("lookup-key", PseudonymDefect.LOOKUP_IGNORES_TENANT, "LKP-CT-03", "ISO-01"),
        v("lookup-key", PseudonymDefect.LOOKUP_SHARED_ACROSS_TENANTS, "ISO-01"),
        v("lookup-key", PseudonymDefect.LOOKUP_EMPTY_ON_UNREACHABLE, "LKP-CT-03"),
        v("lookup-key", PseudonymDefect.LOOKUP_MAC_WORKS_UNREACHABLE, "LKP-CT-03"),
        v("deletion-log-archive", PseudonymDefect.ARCHIVE_LAST_WINS, "DLA-CT-01", "ISO-04"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_LAST_WINS, "DMA-CT-01", "ISO-04"),
        v("deletion-log-archive", PseudonymDefect.ARCHIVE_DUPLICATE_LISTED, "DLA-CT-01", "ISO-04"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_DUPLICATE_LISTED, "DMA-CT-01", "ISO-04"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_PAYLOAD_IGNORED, "DMA-CT-01"),
        v(
            "deletion-log-archive", PseudonymDefect.ARCHIVE_SINCE_EXCLUSIVE,
            "DLA-CT-01", "DLA-CT-02", "ISO-01", "ISO-04", "ISO-06",
        ),
        v("deletion-log-archive", PseudonymDefect.ARCHIVE_DELETION_CURSOR_SIGNED_UUID, "DLA-CT-01"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_MARK_UTF16_ORDER, "DMA-CT-01"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_MARK_SIGNED_BYTES, "DMA-CT-01"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_MARK_NORMALIZED, "DMA-CT-01"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_MARK_CURSOR_UTF16, "DMA-CT-01"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_MARK_IGNORES_DIGEST_ORDER, "DMA-CT-01"),
        v("deletion-log-archive", PseudonymDefect.ARCHIVE_TIE_BY_INSERTION, "DLA-CT-01"),
        v(
            "deletion-log-archive", PseudonymDefect.ARCHIVE_CURSOR_ALWAYS,
            "DLA-CT-01", "DLA-CT-02", "ISO-01", "ISO-04", "ISO-06",
        ),
        v(
            "durable-mark-archive", PseudonymDefect.ARCHIVE_CURSOR_ALWAYS,
            "DMA-CT-01", "DMA-CT-02", "DMA-CT-03", "ISO-01", "ISO-03", "ISO-04",
        ),
        v("deletion-log-archive", PseudonymDefect.ARCHIVE_IGNORES_LIMIT, "DLA-CT-01"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_IGNORES_LIMIT, "DMA-CT-01"),
        v("deletion-log-archive", PseudonymDefect.ARCHIVE_IGNORES_TENANT, "DLA-CT-01", "ISO-01", "ISO-04", "ISO-06"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_IGNORES_TENANT, "DMA-CT-01", "DMA-CT-02", "ISO-01", "ISO-04"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_IGNORES_CATEGORY, "DMA-CT-01"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_SET_BEFORE_CLEAR, "DMA-CT-01"),
        v("deletion-log-archive", PseudonymDefect.ARCHIVE_WRITES_ON_FAILURE, "DLA-CT-02"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_WRITES_ON_FAILURE, "DMA-CT-03"),
        v("deletion-log-archive", PseudonymDefect.ARCHIVE_EMPTY_ON_UNREADABLE, "DLA-CT-02"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_EMPTY_ON_UNREADABLE, "DMA-CT-03"),
        v("pseudonym-key", PseudonymDefect.KEYS_ERROR_ON_UNREACHABLE, "PKP-CT-03", verdict = Verdict.ERROR),
        v("lookup-key", PseudonymDefect.LOOKUP_LIST_ERROR_ON_UNREACHABLE, "LKP-CT-03", verdict = Verdict.ERROR),
        v("lookup-key", PseudonymDefect.LOOKUP_MAC_ERROR_ON_UNREACHABLE, "LKP-CT-03", verdict = Verdict.ERROR),
        v(
            "deletion-log-archive", PseudonymDefect.ARCHIVE_APPEND_ERROR_ON_FAILURE, "DLA-CT-02", verdict = Verdict.ERROR,
        ),
        v(
            "deletion-log-archive", PseudonymDefect.ARCHIVE_LIST_ERROR_ON_UNREADABLE, "DLA-CT-02", verdict = Verdict.ERROR,
        ),
        v(
            "durable-mark-archive", PseudonymDefect.ARCHIVE_APPEND_ERROR_ON_FAILURE, "DMA-CT-03", verdict = Verdict.ERROR,
        ),
        v(
            "durable-mark-archive", PseudonymDefect.ARCHIVE_LIST_ERROR_ON_UNREADABLE, "DMA-CT-03", verdict = Verdict.ERROR,
        ),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_PURGE_ALL_TENANTS, "DMA-CT-02", "ISO-03"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_PURGE_ONE_CATEGORY, "DMA-CT-02"),
        v("durable-mark-archive", PseudonymDefect.ARCHIVE_PURGE_NOT_IDEMPOTENT, "DMA-CT-02"),
        v("reidentification", PseudonymDefect.REID_EXPIRED_VIEW_ONLY, "PSEUDO-E2E-006.24"),
        v("reidentification", PseudonymDefect.REID_DECIDE_EXPIRY_VIEW_ONLY, "PSEUDO-E2E-006.24"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_EXPIRY_VIEW_ONLY, "PSEUDO-E2E-006.24"),
        v("reidentification", PseudonymDefect.REID_READ_OBSERVES_EXPIRY_BEFORE_PERMISSION, "PSEUDO-E2E-006.23"),
        v("reidentification", PseudonymDefect.REID_DECIDE_OBSERVES_EXPIRY_BEFORE_PERMISSION, "PSEUDO-E2E-006.23"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_OBSERVES_EXPIRY_BEFORE_PERMISSION, "PSEUDO-E2E-006.23"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_OBSERVES_EXPIRY_BEFORE_OWNER, "PSEUDO-E2E-006.23"),
        v("reidentification", PseudonymDefect.REID_SELF_APPROVAL, "PSEUDO-E2E-006.2", "PSEUDO-E2E-006.15"),
        v("reidentification", PseudonymDefect.REID_SELF_REJECTED, "PSEUDO-E2E-006.2"),
        v("reidentification", PseudonymDefect.REID_SAME_PERSON_REJECTED, "PSEUDO-E2E-006.19"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_ALL_ATTRIBUTES, "PSEUDO-E2E-006.1", "PSEUDO-E2E-006.6"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_BY_REQUESTER, "PSEUDO-E2E-006.1"),
        v(
            "reidentification", PseudonymDefect.REID_APPROVE_ALL_ATTRIBUTES,
            "PSEUDO-E2E-006.1", "PSEUDO-E2E-006.6", "PSEUDO-E2E-006.13",
        ),
        v("reidentification", ReidentificationPersonDefect.PERSON_CHECKED_UNBOUND, "PSEUDO-E2E-006.19"),
        v("reidentification", PseudonymDefect.REID_PLAIN_REQUESTED_IDENTITY, "PSEUDO-E2E-006.1"),
        v("reidentification", PseudonymDefect.REID_PLAIN_APPROVED_PERSON, "PSEUDO-E2E-006.1"),
        v("reidentification", PseudonymDefect.REID_EXPIRY_FROM_REQUEST, "PSEUDO-E2E-006.3"),
        v(
            "reidentification", PseudonymDefect.REID_EXPIRED_NOT_MARKED,
            "PSEUDO-E2E-006.2", "PSEUDO-E2E-006.3", "PSEUDO-E2E-006.12", "PSEUDO-E2E-006.15",
            "PSEUDO-E2E-006.24",
        ),
        v("reidentification", PseudonymDefect.REID_EXECUTE_IGNORES_EXPIRY, "PSEUDO-E2E-006.3", "PSEUDO-E2E-006.24"),
        v(
            "reidentification", PseudonymDefect.REID_EXECUTE_REPEATABLE,
            "PSEUDO-E2E-006.1", "PSEUDO-E2E-006.4", "PSEUDO-E2E-006.12", "PSEUDO-E2E-006.16", "PSEUDO-E2E-006.18",
        ),
        v(
            "reidentification", PseudonymDefect.REID_EXECUTE_BY_ANY_PRINCIPAL,
            "PSEUDO-E2E-006.5", "PSEUDO-E2E-006.10", "PSEUDO-E2E-006.12", "PSEUDO-E2E-006.13", "PSEUDO-E2E-006.16",
            "PSEUDO-E2E-006.23",
        ),
        v(
            "reidentification", PseudonymDefect.REID_DECIDE_WITHOUT_PERMISSION,
            "PSEUDO-E2E-006.2", "PSEUDO-E2E-006.5", "PSEUDO-E2E-006.15", "PSEUDO-E2E-006.17",
            "PSEUDO-E2E-006.18", "PSEUDO-E2E-006.23",
        ),
        v(
            "reidentification", PseudonymDefect.REID_REQUEST_WITHOUT_PERMISSION,
            "PSEUDO-E2E-006.5", "PSEUDO-E2E-006.17", "PSEUDO-E2E-006.18",
        ),
        v(
            "reidentification", PseudonymDefect.REID_APPROVE_AFTER_REJECT,
            "PSEUDO-E2E-006.7", "PSEUDO-E2E-006.15", "PSEUDO-E2E-006.18",
        ),
        v("reidentification", PseudonymDefect.REID_REJECT_AFTER_APPROVE, "PSEUDO-E2E-006.7"),
        v("reidentification", PseudonymDefect.REID_STABLE_REIDENTIFIED, "PSEUDO-E2E-006.6"),
        v("reidentification", PseudonymDefect.REID_IGNORES_TENANT, "PSEUDO-E2E-006.8", "PSEUDO-E2E-006.12"),
        v("reidentification", PseudonymDefect.REID_READ_WITHOUT_PERMISSION, "PSEUDO-E2E-006.8", "PSEUDO-E2E-006.23"),
        v("pseudonymization-run", PseudonymDefect.RUN_LIST_UNSORTED, "PSEUDO-E2E-009.1", "PSEUDO-E2E-009.6"),
        v(
            "pseudonymization-run", PseudonymDefect.RUN_CURSOR_ALWAYS,
            "PSEUDO-E2E-009.1", "PSEUDO-E2E-009.2", "PSEUDO-E2E-009.6",
        ),
        v("pseudonymization-run", PseudonymDefect.RUN_LIMIT_UNCHECKED, "PSEUDO-E2E-009.2"),
        v(
            "pseudonymization-run", PseudonymDefect.RUN_IGNORES_TENANT,
            "PSEUDO-E2E-009.1", "PSEUDO-E2E-009.4", "PSEUDO-E2E-009.6",
        ),
        v("pseudonymization-run", PseudonymDefect.RUN_LOOKUP_BEFORE_PERMISSION, "PSEUDO-E2E-009.3"),
        v(
            "pseudonymization-run", PseudonymDefect.RUN_RESUME_WITH_READ_PERMISSION,
            "PSEUDO-E2E-009.3", "PSEUDO-E2E-009.8", "PSEUDO-E2E-009.9",
        ),
        v(
            "pseudonymization-run", PseudonymDefect.RUN_RESUME_ANY_STATE,
            "PSEUDO-E2E-009.4", "PSEUDO-E2E-009.9", "PSEUDO-E2E-009.11",
        ),
        v("pseudonymization-run", PseudonymDefect.RUN_RESUME_RESETS_PROCESSED, "PSEUDO-E2E-009.4"),
        v("pseudonymization-run", PseudonymDefect.RUN_RESUME_RESETS_UNREADABLE, "PSEUDO-E2E-009.4"),
        v(
            "reidentification", PseudonymDefect.REID_EXPIRY_INCLUSIVE,
            "PSEUDO-E2E-006.2", "PSEUDO-E2E-006.3", "PSEUDO-E2E-006.24",
        ),
        v(
            "reidentification", PseudonymDefect.REID_READ_NOT_REQUIRED,
            "PSEUDO-E2E-006.9", "PSEUDO-E2E-006.12", "PSEUDO-E2E-006.18", "PSEUDO-E2E-006.22",
            "PSEUDO-E2E-006.23",
        ),
        v("reidentification", PseudonymDefect.REID_OBJECT_TENANT_IGNORED, "PSEUDO-E2E-006.9"),
        v("reidentification", PseudonymDefect.REID_COMPARES_ID_ONLY, "PSEUDO-E2E-006.10", "PSEUDO-E2E-006.12"),
        v(
            "reidentification", PseudonymDefect.REID_COMMAND_ID_IGNORED,
            "PSEUDO-E2E-006.11", "PSEUDO-E2E-006.18", "PSEUDO-E2E-006.21", "PSEUDO-E2E-006.22",
        ),
        v(
            "reidentification", PseudonymDefect.REID_COMMAND_CONFLICT_IGNORED,
            "PSEUDO-E2E-006.11", "PSEUDO-E2E-006.18", "PSEUDO-E2E-006.21", "PSEUDO-E2E-006.22",
        ),
        v("reidentification", PseudonymDefect.COMMAND_ID_FORM_UNCHECKED, "PSEUDO-E2E-006.11", "PSEUDO-E2E-006.17"),
        v(
            "pseudonymization-run", PseudonymDefect.RUN_COMMAND_ID_IGNORED,
            "PSEUDO-E2E-009.5", "PSEUDO-E2E-009.9", "PSEUDO-E2E-009.10", "PSEUDO-E2E-009.11",
        ),
        v(
            "pseudonymization-run", PseudonymDefect.RUN_COMMAND_CONFLICT_IGNORED,
            "PSEUDO-E2E-009.5", "PSEUDO-E2E-009.9", "PSEUDO-E2E-009.10", "PSEUDO-E2E-009.11",
        ),
        v("pseudonymization-run", PseudonymDefect.RUN_DEFAULT_LIMIT_WRONG, "PSEUDO-E2E-009.2"),
        v("deletion-log-archive", PseudonymDefect.ARCHIVE_TIE_BY_SIGNED_UUID, "DLA-CT-01"),
        v("deletion-log-archive", PseudonymDefect.ARCHIVE_TIE_BY_LOW_BITS_SIGNED, "DLA-CT-01"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_IGNORES_TENANT, "PSEUDO-E2E-006.12"),
        v("reidentification", PseudonymDefect.REID_EXPIRES_EARLY, "PSEUDO-E2E-006.3"),
        v("reidentification", PseudonymDefect.REID_APPROVE_EXPIRY_INCLUSIVE, "PSEUDO-E2E-006.3", "PSEUDO-E2E-006.24"),
        v(
            "reidentification", PseudonymDefect.REID_REJECT_EXPIRY_INCLUSIVE,
            "PSEUDO-E2E-006.2", "PSEUDO-E2E-006.3", "PSEUDO-E2E-006.24",
        ),
        v("reidentification", PseudonymDefect.REID_STABLE_AT_EXECUTE, "PSEUDO-E2E-006.6"),
        v("reidentification", PseudonymDefect.REID_STABLE_WRONG_CODE, "PSEUDO-E2E-006.6"),
        v("reidentification", PseudonymDefect.REID_STABLE_ALL_ONLY, "PSEUDO-E2E-006.6"),
        v("reidentification", PseudonymDefect.REID_STABLE_BY_OBJECT, "PSEUDO-E2E-006.6"),
        v(
            "reidentification", PseudonymDefect.REID_EXECUTE_OTHER_PRINCIPAL_DENIED_CODE,
            "PSEUDO-E2E-006.5", "PSEUDO-E2E-006.10", "PSEUDO-E2E-006.12", "PSEUDO-E2E-006.13", "PSEUDO-E2E-006.16",
            "PSEUDO-E2E-006.23",
        ),
        v(
            "reidentification", PseudonymDefect.REID_EXECUTE_UNAPPROVED_ACCESS_DENIED,
            "PSEUDO-E2E-006.2", "PSEUDO-E2E-006.7", "PSEUDO-E2E-006.12", "PSEUDO-E2E-006.13", "PSEUDO-E2E-006.16",
        ),
        v("reidentification", PseudonymDefect.REID_EXECUTE_STATE_BEFORE_PERMISSION, "PSEUDO-E2E-006.12", "PSEUDO-E2E-006.23"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_STATE_BEFORE_OWNER, "PSEUDO-E2E-006.12", "PSEUDO-E2E-006.23"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_LOST_BEFORE_OWNER, "PSEUDO-E2E-006.13", "PSEUDO-E2E-006.16"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_LOST_BEFORE_STATE, "PSEUDO-E2E-006.13", "PSEUDO-E2E-006.16"),
        v("reidentification", PseudonymDefect.REID_REQUEST_REJECTS_LOST, "PSEUDO-E2E-006.13"),
        v("reidentification", PseudonymDefect.REID_DECIDE_REJECTS_LOST, "PSEUDO-E2E-006.13"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_LOST_PARTIAL, "PSEUDO-E2E-006.13"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_LOST_MARKS_USED, "PSEUDO-E2E-006.13"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_LOST_WRONG_CODE, "PSEUDO-E2E-006.13"),
        v("pseudonymization-run", PseudonymDefect.RUN_LIST_SIGNED_ORDER, "PSEUDO-E2E-009.6"),
        v("pseudonymization-run", PseudonymDefect.RUN_LIST_LOW_BITS_SIGNED, "PSEUDO-E2E-009.6"),
        v("pseudonymization-run", PseudonymDefect.RUN_CURSOR_SIGNED, "PSEUDO-E2E-009.6"),
    )

    /** Die Zusagen zu den Fehlercodes und zur `commandId`: Initialisierung, Identität, Ausfall, Form, Wiederholung. */
    private val codeViolations = listOf(
        v("reidentification", PseudonymDefect.COMMAND_ID_MAX_129, "PSEUDO-E2E-006.17", "PSEUDO-E2E-006.11"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_MAX_129, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.COMMAND_ID_MAX_127, "PSEUDO-E2E-006.17", "PSEUDO-E2E-006.11"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_MAX_127, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.COMMAND_ID_EMPTY_ACCEPTED, "PSEUDO-E2E-006.17", "PSEUDO-E2E-006.11"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_EMPTY_ACCEPTED, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.COMMAND_ID_MIN_TWO, "PSEUDO-E2E-006.17"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_MIN_TWO, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.COMMAND_ID_UNICODE_WORD, "PSEUDO-E2E-006.17"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_UNICODE_WORD, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.COMMAND_ID_WIDE_RANGE, "PSEUDO-E2E-006.17"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_WIDE_RANGE, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.COMMAND_ID_NO_COLON, "PSEUDO-E2E-006.17"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_NO_COLON, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.COMMAND_ID_LINE_END_ACCEPTED, "PSEUDO-E2E-006.17"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_LINE_END_ACCEPTED, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.COMMAND_ID_FIRST_CHAR_ONLY, "PSEUDO-E2E-006.17", "PSEUDO-E2E-006.11"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_FIRST_CHAR_ONLY, "PSEUDO-E2E-009.8"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_FORM_UNCHECKED, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.REID_REQUEST_FORM_UNCHECKED, "PSEUDO-E2E-006.17", "PSEUDO-E2E-006.11"),
        v("reidentification", PseudonymDefect.REID_DECIDE_FORM_UNCHECKED, "PSEUDO-E2E-006.17"),
        v("reidentification", PseudonymDefect.REID_REQUEST_PERMISSION_BEFORE_FORM, "PSEUDO-E2E-006.17"),
        v("reidentification", PseudonymDefect.REID_DECIDE_PERMISSION_BEFORE_FORM, "PSEUDO-E2E-006.17"),
        v("pseudonymization-run", PseudonymDefect.RUN_RESUME_PERMISSION_BEFORE_FORM, "PSEUDO-E2E-009.8"),
        v("pseudonymization-run", PseudonymDefect.RUN_RESUME_FORM_BEFORE_CONTEXT, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.REID_REQUEST_READY_UNCHECKED, "PSEUDO-E2E-006.14", "PSEUDO-E2E-006.20"),
        v("reidentification", PseudonymDefect.REID_READ_READY_UNCHECKED, "PSEUDO-E2E-006.14", "PSEUDO-E2E-006.20"),
        v("reidentification", PseudonymDefect.REID_DECIDE_READY_UNCHECKED, "PSEUDO-E2E-006.14", "PSEUDO-E2E-006.20"),
        v("reidentification", PseudonymDefect.REID_EXECUTE_READY_UNCHECKED, "PSEUDO-E2E-006.14", "PSEUDO-E2E-006.20"),
        v("reidentification", PseudonymDefect.REID_READY_AFTER_PERMISSION, "PSEUDO-E2E-006.14"),
        v("reidentification", PseudonymDefect.REID_READY_AFTER_TENANT, "PSEUDO-E2E-006.14"),
        v("reidentification", PseudonymDefect.REID_READY_AFTER_FORM, "PSEUDO-E2E-006.14"),
        v("reidentification", PseudonymDefect.REID_READY_AFTER_LOOKUP, "PSEUDO-E2E-006.14"),
        v(
            "reidentification", PseudonymDefect.REID_IDENTITY_UNCHECKED,
            "PSEUDO-E2E-006.15", "PSEUDO-E2E-006.18", "PSEUDO-E2E-006.19",
        ),
        v(
            "reidentification", PseudonymDefect.REID_IDENTITY_CHECKED_UNBOUND,
            "PSEUDO-E2E-006.1", "PSEUDO-E2E-006.2", "PSEUDO-E2E-006.3", "PSEUDO-E2E-006.4", "PSEUDO-E2E-006.5",
            "PSEUDO-E2E-006.6", "PSEUDO-E2E-006.7", "PSEUDO-E2E-006.9", "PSEUDO-E2E-006.10", "PSEUDO-E2E-006.11",
            "PSEUDO-E2E-006.12", "PSEUDO-E2E-006.13", "PSEUDO-E2E-006.14", "PSEUDO-E2E-006.15", "PSEUDO-E2E-006.16",
            "PSEUDO-E2E-006.17", "PSEUDO-E2E-006.18", "PSEUDO-E2E-006.20", "PSEUDO-E2E-006.21", "PSEUDO-E2E-006.22",
            "PSEUDO-E2E-006.23", "PSEUDO-E2E-006.24",
        ),
        v("reidentification", PseudonymDefect.REID_IDENTITY_ON_REJECT, "PSEUDO-E2E-006.15"),
        v(
            "reidentification", PseudonymDefect.REID_IDENTITY_ON_REQUEST,
            "PSEUDO-E2E-006.15", "PSEUDO-E2E-006.18", "PSEUDO-E2E-006.19", "PSEUDO-E2E-006.20",
        ),
        v("reidentification", PseudonymDefect.REID_IDENTITY_ON_EXECUTE, "PSEUDO-E2E-006.15"),
        v("reidentification", PseudonymDefect.REID_IDENTITY_BEFORE_PERMISSION, "PSEUDO-E2E-006.15"),
        v("reidentification", PseudonymDefect.REID_IDENTITY_BEFORE_STATE, "PSEUDO-E2E-006.15"),
        v("reidentification", PseudonymDefect.REID_IDENTITY_AFTER_FOUR_EYES, "PSEUDO-E2E-006.15", "PSEUDO-E2E-006.19"),
        v(
            "reidentification", PseudonymDefect.REID_IDENTITY_INACTIVE_MISSING_CODE,
            "PSEUDO-E2E-006.15", "PSEUDO-E2E-006.20",
        ),
        v(
            "reidentification", PseudonymDefect.REID_IDENTITY_INACTIVE_ACCEPTED,
            "PSEUDO-E2E-006.15", "PSEUDO-E2E-006.20",
        ),
        v("reidentification", PseudonymDefect.REID_IDENTITY_LEAVING_ACCEPTED, "PSEUDO-E2E-006.15"),
        v("reidentification", PseudonymDefect.REID_IDENTITY_ANY_KIND, "PSEUDO-E2E-006.15", "PSEUDO-E2E-006.19"),
        v("reidentification", PseudonymDefect.REID_IDENTITY_ABSENT_ACCEPTED, "PSEUDO-E2E-006.15", "PSEUDO-E2E-006.20"),
        v("reidentification", PseudonymDefect.REID_REPEAT_SKIPS_IDENTITY, "PSEUDO-E2E-006.18"),
        v("reidentification", PseudonymDefect.REID_UNAVAILABLE_IGNORED, "PSEUDO-E2E-006.16"),
        v("reidentification", PseudonymDefect.REID_PROVIDER_DOWN_IGNORED, "PSEUDO-E2E-006.16"),
        v("reidentification", PseudonymDefect.REID_UNAVAILABLE_WRONG_CODE, "PSEUDO-E2E-006.16"),
        v("reidentification", PseudonymDefect.REID_UNAVAILABLE_MARKS_USED, "PSEUDO-E2E-006.16"),
        v("reidentification", PseudonymDefect.REID_UNAVAILABLE_BEFORE_PERMISSION, "PSEUDO-E2E-006.16"),
        v("reidentification", PseudonymDefect.REID_RESOLUTION_BEFORE_STATE_WITH_SAME_CODE, "PSEUDO-E2E-006.16"),
        v("reidentification", PseudonymDefect.REID_REPEAT_SKIPS_PERMISSION, "PSEUDO-E2E-006.18", "PSEUDO-E2E-006.22"),
        v("reidentification", PseudonymDefect.REID_REPEAT_SKIPS_READ_RIGHT, "PSEUDO-E2E-006.18", "PSEUDO-E2E-006.22"),
        v("reidentification", PseudonymDefect.REID_REPEAT_PERMISSION_BEFORE_CONTENT, "PSEUDO-E2E-006.18"),
        v(
            "reidentification", PseudonymDefect.REID_REPEAT_REVALIDATES_STATE,
            "PSEUDO-E2E-006.18", "PSEUDO-E2E-006.11", "PSEUDO-E2E-006.21", "PSEUDO-E2E-006.22",
        ),
        v(
            "reidentification", PseudonymDefect.REID_COMMAND_KEY_WITHOUT_PRINCIPAL,
            "PSEUDO-E2E-006.18", "PSEUDO-E2E-006.11",
        ),
        v("reidentification", PseudonymDefect.REID_COMMAND_KEY_WITHOUT_ISSUER, "PSEUDO-E2E-006.18"),
        v("reidentification", PseudonymDefect.REID_COMMAND_KEY_WITHOUT_TENANT, "PSEUDO-E2E-006.18"),
        v("reidentification", PseudonymDefect.REID_ERROR_RECORDED, "PSEUDO-E2E-006.18"),
        v("pseudonymization-run", PseudonymDefect.RUN_LIST_READY_UNCHECKED, "PSEUDO-E2E-009.7"),
        v("pseudonymization-run", PseudonymDefect.RUN_READ_READY_UNCHECKED, "PSEUDO-E2E-009.7"),
        v("pseudonymization-run", PseudonymDefect.RUN_RESUME_READY_UNCHECKED, "PSEUDO-E2E-009.7"),
        v("pseudonymization-run", PseudonymDefect.RUN_READY_AFTER_PERMISSION, "PSEUDO-E2E-009.7"),
        v("pseudonymization-run", PseudonymDefect.RUN_READY_AFTER_TENANT, "PSEUDO-E2E-009.7"),
        v("pseudonymization-run", PseudonymDefect.RUN_READY_AFTER_FORM, "PSEUDO-E2E-009.7"),
        v("pseudonymization-run", PseudonymDefect.RUN_READY_AFTER_LOOKUP, "PSEUDO-E2E-009.7"),
        v("pseudonymization-run", PseudonymDefect.RUN_REPEAT_SKIPS_PERMISSION, "PSEUDO-E2E-009.9"),
        v("pseudonymization-run", PseudonymDefect.RUN_REPEAT_PERMISSION_BEFORE_CONTENT, "PSEUDO-E2E-009.9"),
        v(
            "pseudonymization-run", PseudonymDefect.RUN_COMMAND_KEY_WITHOUT_PRINCIPAL,
            "PSEUDO-E2E-009.9", "PSEUDO-E2E-009.11",
        ),
        v("pseudonymization-run", PseudonymDefect.RUN_COMMAND_KEY_WITHOUT_ISSUER, "PSEUDO-E2E-009.9"),
        v("pseudonymization-run", PseudonymDefect.RUN_COMMAND_KEY_WITHOUT_TENANT, "PSEUDO-E2E-009.9"),
        v(
            "pseudonymization-run", PseudonymDefect.RUN_ERROR_RECORDED,
            "PSEUDO-E2E-009.9", "PSEUDO-E2E-009.4", "PSEUDO-E2E-009.11",
        ),
        v("reidentification", PseudonymDefect.REID_COMMAND_KEY_WITHOUT_OPERATION, "PSEUDO-E2E-006.18"),
        v("reidentification", PseudonymDefect.REID_RETENTION_IGNORED, "PSEUDO-E2E-006.18"),
        v("reidentification", PseudonymDefect.REID_RETENTION_TOO_SHORT, "PSEUDO-E2E-006.18"),
        v("reidentification", PseudonymDefect.COMMAND_ID_NO_UNDERSCORE, "PSEUDO-E2E-006.17"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_NO_UNDERSCORE, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.COMMAND_ID_NO_UPPER_Z, "PSEUDO-E2E-006.17"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_NO_UPPER_Z, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.COMMAND_ID_NO_LOWER_Z, "PSEUDO-E2E-006.17"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_NO_LOWER_Z, "PSEUDO-E2E-009.8"),
        v("reidentification", PseudonymDefect.COMMAND_ID_NO_UPPER_A, "PSEUDO-E2E-006.17"),
        v("pseudonymization-run", PseudonymDefect.COMMAND_ID_NO_UPPER_A, "PSEUDO-E2E-009.8"),
    )

    /**
     * Die Zusagen zu Person und genannter Identität: `006.19` (dieselbe Person) und `006.20` (`MISMATCH`).
     * Kopplungen: `PERSON_ANY_ASSIGNED_DENIED` färbt auch `006.20`, weil dort zwei zugeordnete Principals freigeben und
     * es gelingen muss; die Verletzungen der Bedingung (`REID_IDENTITY_*`) färben `006.19` und `006.20`, wo diese
     * Szenarien Zuordnungen und Freigaben ohne Zuordnung nutzen.
     */
    private val personViolations = listOf(
        v("reidentification", ReidentificationPersonDefect.PERSON_UNCHECKED, "PSEUDO-E2E-006.19"),
        v("reidentification", ReidentificationPersonDefect.PERSON_BY_IDENTITY, "PSEUDO-E2E-006.19"),
        v("reidentification", ReidentificationPersonDefect.PERSON_NOT_RECORDED, "PSEUDO-E2E-006.19"),
        v("reidentification", ReidentificationPersonDefect.PERSON_NO_IDENTITY_TODAY, "PSEUDO-E2E-006.19"),
        v("reidentification", ReidentificationPersonDefect.PERSON_NO_PRINCIPAL_TODAY, "PSEUDO-E2E-006.19"),
        v(
            "reidentification", ReidentificationPersonDefect.PERSON_ANY_ASSIGNED_DENIED,
            "PSEUDO-E2E-006.19", "PSEUDO-E2E-006.20",
        ),
        v("reidentification", ReidentificationPersonDefect.PERSON_WRONG_CODE, "PSEUDO-E2E-006.19"),
        v("reidentification", ReidentificationPersonDefect.PERSON_BEFORE_CONDITION, "PSEUDO-E2E-006.19"),
        v("reidentification", ReidentificationPersonDefect.ACTOR_RECORD_PLAIN, "PSEUDO-E2E-006.19"),
        v("reidentification", ReidentificationPersonDefect.ACTOR_PERSON_IS_IDENTITY, "PSEUDO-E2E-006.19"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_UNCHECKED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_REQUEST_UNCHECKED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_READ_UNCHECKED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_DECIDE_UNCHECKED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_EXECUTE_UNCHECKED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_UNBOUND_ACCEPTED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_NO_ROW_ACCEPTED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_BY_PERSON, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_REJECTS_ASSIGNED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.ABSENT_BEFORE_NAMED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.INACTIVE_BEFORE_NAMED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.ABSENT_STATUS_UNCHECKED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.INACTIVE_STATUS_UNCHECKED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISSING_TENANT_LATE, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.LOOKUP_BEFORE_MISSING_TENANT, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_WRONG_CODE, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_AFTER_PERMISSION, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_BEFORE_READY, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_READ_AFTER_PERMISSION, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_EXECUTE_AFTER_PERMISSION, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_READ_BEFORE_READY, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_EXECUTE_BEFORE_READY, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_REQUEST_RECORDED, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_DECIDE_APPLIES, "PSEUDO-E2E-006.20"),
        v("reidentification", ReidentificationPersonDefect.MISMATCH_EXECUTE_USES, "PSEUDO-E2E-006.20"),
    )

    /** Die Zusagen zur Wiederholung bei Mandantenzustand, gelöschtem Objekt, Aufbewahrung (`RepetitionViolations`). */
    private val repetitionViolations = RepetitionViolations.all.map { (portId, defect, failing) ->
        Violation(portId, defect, failing, Verdict.FAIL)
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen`() = violations.map {
        DynamicTest.dynamicTest("${it.portId} ${it.defect}") {
            val report = PseudonymContracts.run(it.portId, it.defect, MemoryContracts.fastTiming)
            val detail = (report.failures + report.errors).joinToString("\n") { f -> "${f.fixtureId}: ${f.detail}" }
            val failed = (report.failures + report.errors).associate { it.fixtureId to it.verdict }
            assertEquals(it.failing.associateWith { _ -> it.verdict }, failed, detail)
        }
    }

    /**
     * Eine auf die Bindung wartende Lesung verletzt den Fall an der Prüfung, die sie nennt.
     *
     * @spec SPEC-236 Nr. 8 j) · Lesungen warten nicht auf die Bindung
     */
    @TestFactory
    fun `eine wartende Lesung des Tresors wird an ihrer eigenen Prüfung rot`() = mapOf(
        "get" to PseudonymDefect.VAULT_GET_WAITS_FOR_BINDING,
        "find" to PseudonymDefect.VAULT_FIND_WAITS_FOR_BINDING,
    ).map { (read, defect) ->
        DynamicTest.dynamicTest(read) {
            val failure = PseudonymContracts.run("pseudonym-vault", defect, MemoryContracts.fastTiming).failures.single()
            assertEquals("VLT-CT-07", failure.fixtureId)
            assertTrue(failure.detail.orEmpty().startsWith("$read neben gebundenem Eintrag"), failure.detail)
        }
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `jeder Fall jedes Ports ist durch eine Verletzung gedeckt`() = PseudonymContracts.ports.keys.map { port ->
        DynamicTest.dynamicTest(port) {
            val covered = violations.filter { it.portId == port }.flatMap { it.failing }.toSet()
            val run = PseudonymContracts.ports.getValue(port)(null, MemoryContracts.fastTiming)
            val all = run.cases.map { it.fixtureId }
            assertEquals(all.toSet(), covered, "Fälle ohne Verletzung, die sie rot färbt: ${all.toSet() - covered}")
        }
    }

    @TestFactory
    fun `jede eingespielte Verletzung ist in einem Port verbaut`() =
        (PseudonymDefect.entries + ReidentificationPersonDefect.entries + RepetitionDefect.entries).map { defect ->
            DynamicTest.dynamicTest(defect.name) {
                assertTrue(violations.any { it.defect == defect }, "$defect ist nirgends eingespielt")
            }
        }

    /** @spec SPEC-299 Nr. 2 c) */
    @Test
    fun `eine Wiederholung erneuert auch die kuerzeste Aufbewahrung nicht`() {
        fun report(defect: RepetitionDefect?) = PseudonymizationRunScenarios.run(MemoryContracts.ADAPTER) {
            val memory = MemoryPseudonymizationRuns(null, defect, commandIdRetention = Duration.ofDays(1))
            PseudonymizationRunSubject(memory, memory)
        }
        report(null).assertPassed()
        val renewed = report(RepetitionDefect.RUN_RETENTION_FROM_REPEAT)
        assertTrue(renewed.errors.isEmpty())
        assertEquals(listOf("PSEUDO-E2E-009.11"), renewed.failures.map { it.fixtureId })
    }

    /** @spec SPEC-236 Nr. 1 b) */
    @Test
    fun `eine Verwahrung ohne Bestaetigung der Vernichtung besteht die Faelle von PseudonymKeyProvider`() {
        PseudonymKeyContract.run("memory-immediate") {
            MemoryPseudonymKeys(null, confirmationRequired = false).let { PseudonymKeySubject(it, it) }
        }.assertPassed()
    }
}
