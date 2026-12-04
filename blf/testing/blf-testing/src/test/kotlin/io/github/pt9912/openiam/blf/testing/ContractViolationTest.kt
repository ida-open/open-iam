package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.Defect
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.assertThrows

/**
 * Jeder Fall wird rot, wenn das Testdouble die Zusage bricht, die er prüft (SPEC-299 Nr. 2 c)): je Verletzung der
 * Port, in den sie eingespielt ist, und genau die Fälle, die rot werden müssen. Die Menge ist gleich, nicht Teilmenge:
 * ein weiterer roter Fall nennt eine Kopplung, ein fehlender einen Fall, der die Zusage nicht prüft.
 */
class ContractViolationTest {
    private class Violation(val portId: String, val defect: Defect, val failing: Set<String>)

    private fun v(portId: String, defect: Defect, vararg failing: String) = Violation(portId, defect, failing.toSet())

    private val violations = listOf(
        v("unit-of-work", Defect.ABORT_ERROR_WRAPPED, "PERS-CT-01"),
        v("unit-of-work", Defect.NO_ROLLBACK, "PERS-CT-01", "PERS-CT-03"),
        v("unit-of-work", Defect.COMMIT_FAILURE_SWALLOWED, "PERS-CT-03"),
        v("unit-of-work", Defect.COMMIT_APPLIED_ON_UNAVAILABLE, "PERS-CT-03"),
        v("unit-of-work", Defect.COMMIT_WRONG_KIND, "PERS-CT-03"),
        v("unit-of-work", Defect.LOCK_NOT_HELD, "ISO-07"),
        v("unit-of-work", Defect.LOCK_IGNORES_TENANT, "ISO-07"),
        v("unit-of-work", Defect.LOCK_NO_PRIORITY, "ISO-07"),
        v("unit-of-work", Defect.REGISTRY_READS_BEFORE_LOCK, "ISO-07"),
        v("object-store", Defect.NO_ROLLBACK, "PERS-CT-01", "PERS-CT-18"),
        v("object-store", Defect.STALE_VERSION_ACCEPTED, "PERS-CT-04"),
        v("object-store", Defect.DELETE_STALE_VERSION_ACCEPTED, "PERS-CT-04"),
        v("object-store", Defect.IGNORES_TENANT_READ, "ISO-01", "ISO-03"),
        v(
            "object-store", Defect.IGNORES_TENANT_SELECTION,
            "PERS-CT-18", "ISO-01", "ISO-02", "ISO-03", "ISO-04", "PERS-CT-22", "ISO-06",
        ),
        v("object-store", Defect.IGNORES_TENANT_WRITE, "ISO-02", "ISO-03", "PERS-CT-22", "ISO-06"),
        v("object-store", Defect.SCOPE_NOT_CHECKED, "PERS-CT-18"),
        v("object-store", Defect.ARGUMENT_TENANT_IGNORED, "PERS-CT-18"),
        v("object-store", Defect.UNIQUE_NOT_ENFORCED_ON_INSERT, "PERS-CT-04", "ISO-04"),
        v("object-store", Defect.UNIQUE_NOT_ENFORCED_ON_UPDATE, "PERS-CT-04"),
        v("object-store", Defect.FORM_UNIQUE_NOT_ENFORCED, "PERS-CT-04", "ISO-04"),
        v("object-store", Defect.UNIQUE_ACROSS_TENANTS, "PERS-CT-18", "ISO-02", "ISO-04"),
        v("object-store", Defect.UNIQUE_VIOLATION_LEAKS_VALUE, "PERS-CT-04", "ISO-04"),
        v("object-store", Defect.HISTORY_NOT_WRITTEN_ON_UPDATE, "PERS-CT-01", "ISO-01", "PERS-CT-20"),
        v("object-store", Defect.HISTORY_KEEPS_LATEST_ONLY, "PERS-CT-01", "ISO-01", "PERS-CT-20"),
        v(
            "object-store", Defect.FORMS_DROPPED,
            "PERS-CT-01", "PERS-CT-04", "ISO-02", "ISO-04", "PERS-CT-21", "PERS-CT-22",
        ),
        v("object-store", Defect.FORMS_KEEP_OLD, "PERS-CT-01", "ISO-02", "PERS-CT-21"),
        v("object-store", Defect.FORMS_CLEARED_BY_UNMENTIONED, "ISO-02", "PERS-CT-21"),
        v("object-store", Defect.DELETE_NOTHING, "PERS-CT-01", "PERS-CT-04", "PERS-CT-18", "PERS-CT-20"),
        v("object-store", Defect.DELETE_KEEPS_HISTORY, "PERS-CT-01", "PERS-CT-04", "PERS-CT-20"),
        v("object-store", Defect.DELETE_KEEPS_FORMS, "PERS-CT-04"),
        v("object-store", Defect.REFERENCED_DELETE_ALLOWED, "PERS-CT-04"),
        v("object-store", Defect.PAGE_ORDER_SIGNED, "ISO-01", "ISO-02", "PERS-CT-20"),
        v("object-store", Defect.PAGE_AFTER_INCLUSIVE, "ISO-01", "ISO-02", "PERS-CT-20"),
        v("object-store", Defect.PAGE_IGNORES_LIMIT, "ISO-01", "ISO-02", "PERS-CT-20"),
        v("object-store", Defect.PAGE_IGNORES_AFTER, "ISO-01", "PERS-CT-20"),
        v("object-store", Defect.PAGE_BY_VALUE_IGNORES_AFTER, "ISO-02"),
        v("object-store", Defect.PAGE_BY_VALUE_DUPLICATES, "ISO-02"),
        v(
            "object-store", Defect.FORM_TABLE_SEARCHES_COLUMN,
            "PERS-CT-01", "PERS-CT-04", "ISO-02", "PERS-CT-21", "PERS-CT-22",
        ),
        v("object-store", Defect.COLUMN_IGNORES_ATTRIBUTE, "PERS-CT-20"),
        v("object-store", Defect.COLUMN_SEARCHES_FORM_TABLE, "ISO-02", "PERS-CT-20"),
        v("object-store", Defect.REMOVE_FORMS_IGNORES_LIMIT, "ISO-02", "PERS-CT-21"),
        v("object-store", Defect.REMOVE_FORMS_ALL_KEYS, "PERS-CT-01", "ISO-02", "PERS-CT-21"),
        v("object-store", Defect.REMOVE_FORMS_COUNT_IS_LIMIT, "PERS-CT-01", "ISO-02", "ISO-03"),
        v("object-store", Defect.DELETION_NOT_PENDING, "PERS-CT-01", "PERS-CT-18", "PERS-CT-22", "ISO-06"),
        v("object-store", Defect.PENDING_NEWEST_FIRST, "PERS-CT-22", "ISO-06"),
        v("object-store", Defect.PENDING_IGNORES_LIMIT, "PERS-CT-22", "ISO-06"),
        v("object-store", Defect.CONFIRM_KEEPS_PENDING, "PERS-CT-01", "PERS-CT-22", "ISO-06"),
        v("object-store", Defect.CONFIRM_REMOVES_ALL, "PERS-CT-22", "ISO-06"),
        v("object-store", Defect.ERASE_IGNORES_LIMIT, "ISO-03", "PERS-CT-22"),
        v("object-store", Defect.ERASE_KEEPS_HISTORY, "ISO-03", "PERS-CT-22"),
        v("object-store", Defect.ERASE_KEEPS_FORMS, "ISO-03", "PERS-CT-22"),
        v("object-store", Defect.ERASE_REMOVES_PENDING, "PERS-CT-22", "ISO-06"),
        v("object-store", Defect.ERASE_COUNT_IS_LIMIT, "ISO-03", "PERS-CT-22"),
        v("object-store", Defect.ERASE_REMOVES_LOG, "PERS-CT-22"),
        v("object-store", Defect.ERASE_COUNTS_VERSIONS, "PERS-CT-22"),
        v("object-store", Defect.ERASE_COUNTS_FORMS, "PERS-CT-01", "ISO-03", "PERS-CT-22", "ISO-06"),
        v("object-store", Defect.VERSIONS_NEWEST_FIRST, "PERS-CT-01", "ISO-01", "PERS-CT-20"),
        v("object-store", Defect.VERSIONS_IGNORE_TYPE, "PERS-CT-20"),
        v("object-store", Defect.FORM_TABLE_IGNORES_PSEUDONYMIZED, "PERS-CT-21"),
        v("object-store", Defect.PAGE_AFTER_NEEDS_OBJECT, "PERS-CT-20"),
        v("object-store", Defect.PENDING_TIE_REVERSED, "PERS-CT-22"),
        v("object-store", Defect.PENDING_TIE_SIGNED, "PERS-CT-22"),
        v("object-store", Defect.DELETION_RERECORD_OVERWRITES, "PERS-CT-22"),
        v("object-store", Defect.DELETION_REPENDS_CONFIRMED, "PERS-CT-22"),
        v("relation-store", Defect.NO_ROLLBACK, "PERS-CT-01", "PERS-CT-18"),
        v("relation-store", Defect.STALE_VERSION_ACCEPTED, "PERS-CT-04"),
        v("relation-store", Defect.IGNORES_TENANT_READ, "ISO-01", "ISO-05"),
        v("relation-store", Defect.IGNORES_TENANT_SELECTION, "PERS-CT-18", "ISO-01"),
        v("relation-store", Defect.IGNORES_TENANT_WRITE, "ISO-03"),
        v("relation-store", Defect.SCOPE_NOT_CHECKED, "PERS-CT-18"),
        v("relation-store", Defect.ARGUMENT_TENANT_IGNORED, "PERS-CT-18"),
        v("relation-store", Defect.TARGET_NOT_REQUIRED, "PERS-CT-04", "ISO-05"),
        v("relation-store", Defect.TARGET_IN_ANY_TENANT, "ISO-05"),
        v("relation-store", Defect.MAX_ONE_NOT_ENFORCED, "PERS-CT-04"),
        v("relation-store", Defect.PAGE_ORDER_SIGNED, "ISO-01"),
        v("relation-store", Defect.PAGE_AFTER_INCLUSIVE, "ISO-01"),
        v("relation-store", Defect.PAGE_IGNORES_LIMIT, "ISO-01"),
        v("relation-store", Defect.BETWEEN_IGNORES_TARGET, "ISO-01"),
        v("relation-store", Defect.BETWEEN_IGNORES_SOURCE, "ISO-01"),
        v("relation-store", Defect.BY_TARGET_IGNORES_AFTER, "ISO-01"),
        v("relation-store", Defect.BY_SOURCE_IGNORES_AFTER, "ISO-01"),
        v("relation-store", Defect.ERASE_IGNORES_LIMIT, "ISO-03"),
        v("relation-store", Defect.ERASE_COUNT_IS_LIMIT, "PERS-CT-01", "ISO-03"),
        v("outbox-store", Defect.NO_ROLLBACK, "PERS-CT-01", "PERS-CT-18"),
        v("outbox-store", Defect.CHANGES_VALUE, "PERS-CT-01", "PERS-CT-05", "PERS-CT-13", "ISO-01", "ISO-06"),
        v("outbox-store", Defect.IGNORES_TENANT_READ, "ISO-01", "ISO-03"),
        v("outbox-store", Defect.IGNORES_TENANT_SELECTION, "PERS-CT-13", "ISO-01", "ISO-03", "ISO-06"),
        v("outbox-store", Defect.IGNORES_TENANT_WRITE, "PERS-CT-18", "PERS-CT-23", "ISO-01", "ISO-03"),
        v("outbox-store", Defect.SCOPE_NOT_CHECKED, "PERS-CT-18"),
        v("outbox-store", Defect.PAGE_ORDER_SIGNED, "PERS-CT-13"),
        v("outbox-store", Defect.PAGE_AFTER_INCLUSIVE, "PERS-CT-13", "ISO-06"),
        v("outbox-store", Defect.PAGE_IGNORES_LIMIT, "PERS-CT-13", "ISO-06"),
        v("outbox-store", Defect.PAGE_IGNORES_AFTER, "PERS-CT-13", "ISO-06"),
        v("outbox-store", Defect.ERASE_IGNORES_LIMIT, "ISO-03"),
        v("outbox-store", Defect.ERASE_COUNT_IS_LIMIT, "PERS-CT-01", "ISO-03"),
        v("outbox-store", Defect.PURGE_IGNORES_LIMIT, "PERS-CT-05", "PERS-CT-23"),
        v("outbox-store", Defect.PURGE_IGNORES_AGE, "PERS-CT-05", "PERS-CT-23"),
        v("outbox-store", Defect.PURGE_COUNT_IS_LIMIT, "PERS-CT-01", "PERS-CT-05", "PERS-CT-23", "ISO-03"),
        v("outbox-store", Defect.OUTBOX_HANDLED_AGAIN_TRUE, "PERS-CT-13"),
        v("outbox-store", Defect.OUTBOX_HANDLED_AGAIN_OVERWRITES, "PERS-CT-13"),
        v("outbox-store", Defect.OUTBOX_SENT_AGAIN_TRUE, "PERS-CT-05"),
        v("outbox-store", Defect.OUTBOX_SENT_AGAIN_OVERWRITES, "PERS-CT-05"),
        v("outbox-store", Defect.OUTBOX_SENT_KEEPS_CONTENT, "PERS-CT-05"),
        v("outbox-store", Defect.OUTBOX_SENT_DROPS_DIGEST, "PERS-CT-05"),
        v("outbox-store", Defect.OUTBOX_SENT_DROPS_CAUSES, "PERS-CT-05"),
        v("outbox-store", Defect.OUTBOX_TRACE_NULL_WITHOUT_CAUSES, "PERS-CT-05"),
        v("outbox-store", Defect.OUTBOX_UNHANDLED_IGNORES_SENT, "PERS-CT-13"),
        v("outbox-store", Defect.OUTBOX_UNHANDLED_IGNORES_HANDLED, "PERS-CT-13"),
        v("outbox-store", Defect.OUTBOX_UNSENT_SKIPS_HANDLED, "PERS-CT-13"),
        v("outbox-store", Defect.OUTBOX_UNSENT_DROPS_HANDLED_AT, "PERS-CT-13"),
        v("outbox-store", Defect.OUTBOX_UNSENT_NEWEST_FIRST, "PERS-CT-13", "ISO-01", "ISO-06"),
        v("outbox-store", Defect.OUTBOX_UNSENT_AFTER_BY_TIME, "PERS-CT-13"),
        v("outbox-store", Defect.OUTBOX_PURGE_REMOVES_UNSENT, "PERS-CT-01", "PERS-CT-05", "PERS-CT-23", "ISO-03"),
        v("recalculation-store", Defect.NO_ROLLBACK, "PERS-CT-01", "PERS-CT-18"),
        v("recalculation-store", Defect.STALE_VERSION_ACCEPTED, "PERS-CT-06"),
        v("recalculation-store", Defect.FOR_UPDATE_NOT_LOCKED, "PERS-CT-06"),
        v("recalculation-store", Defect.FOR_UPDATE_READS_BEFORE_LOCK, "PERS-CT-06"),
        v("recalculation-store", Defect.DUE_IGNORES_NEXT_RUN, "PERS-CT-12", "ISO-06"),
        v("recalculation-store", Defect.DUE_IGNORES_LEASE, "PERS-CT-12"),
        v("recalculation-store", Defect.DUE_IGNORES_LIMIT, "PERS-CT-12"),
        v("recalculation-store", Defect.DUE_IGNORES_LOCKS, "PERS-CT-12"),
        v("recalculation-store", Defect.DUE_ORDER_BY_JOB_ID, "PERS-CT-12"),
        v("recalculation-store", Defect.DUE_TIE_BY_SIGNED_ID, "PERS-CT-12"),
        v("recalculation-store", Defect.DUE_IGNORES_TENANT, "PERS-CT-12", "ISO-06"),
        v("recalculation-store", Defect.IGNORES_TENANT_READ, "PERS-CT-12", "ISO-01", "ISO-03"),
        v(
            "recalculation-store", Defect.IGNORES_TENANT_SELECTION,
            "PERS-CT-12", "PERS-CT-24", "PERS-CT-26", "ISO-01", "ISO-02", "ISO-03", "ISO-06",
        ),
        v(
            "recalculation-store", Defect.IGNORES_TENANT_WRITE,
            "PERS-CT-12", "PERS-CT-26", "ISO-01", "ISO-02", "ISO-03", "ISO-06",
        ),
        v("recalculation-store", Defect.SCOPE_NOT_CHECKED, "PERS-CT-18"),
        v("recalculation-store", Defect.ARGUMENT_TENANT_IGNORED, "PERS-CT-18"),
        v("recalculation-store", Defect.PAGE_ORDER_SIGNED, "PERS-CT-12", "PERS-CT-24", "PERS-CT-25"),
        v("recalculation-store", Defect.PAGE_AFTER_INCLUSIVE, "PERS-CT-12"),
        v("recalculation-store", Defect.PAGE_IGNORES_LIMIT, "PERS-CT-12"),
        v("recalculation-store", Defect.PAGE_IGNORES_AFTER, "PERS-CT-12"),
        v("recalculation-store", Defect.ERASE_IGNORES_LIMIT, "PERS-CT-26", "ISO-03"),
        v("recalculation-store", Defect.ERASE_COUNT_IS_LIMIT, "PERS-CT-26", "ISO-03"),
        v("recalculation-store", Defect.ERASE_KEEPS_SIDE_RECORDS, "PERS-CT-01", "PERS-CT-18", "PERS-CT-26", "ISO-03"),
        v("recalculation-store", Defect.LIST_IGNORES_STATUS, "PERS-CT-12", "PERS-CT-24", "ISO-02"),
        v("recalculation-store", Defect.LIST_IGNORES_OBJECT, "PERS-CT-12"),
        v("recalculation-store", Defect.COUNT_PENDING_COUNTS_ALL, "PERS-CT-12", "PERS-CT-24", "ISO-01"),
        v("recalculation-store", Defect.COUNT_QUARANTINED_COUNTS_ALL, "PERS-CT-12", "PERS-CT-24", "ISO-01"),
        v("recalculation-store", Defect.UNFINISHED_IGNORES_OBJECTS, "PERS-CT-12"),
        v("recalculation-store", Defect.UNFINISHED_INCLUDES_COMPLETED, "PERS-CT-12", "PERS-CT-24"),
        v("recalculation-store", Defect.UNFINISHED_EXCLUDES_QUARANTINED, "PERS-CT-12", "PERS-CT-24", "ISO-02"),
        v("recalculation-store", Defect.OPEN_CAUSES_IGNORES_OBJECTS, "PERS-CT-12"),
        v("recalculation-store", Defect.REMOVE_OPEN_CAUSES_ALL_OBJECTS, "PERS-CT-12"),
        v("recalculation-store", Defect.UNATTACHED_INCLUDES_ATTACHED, "PERS-CT-12", "PERS-CT-25"),
        v("recalculation-store", Defect.COMPLETE_JOB_FIRST_ENTRY_ONLY, "PERS-CT-12", "PERS-CT-24"),
        v("recalculation-store", Defect.COMPLETE_JOB_KEEPS_EMPTY_ENTRY, "PERS-CT-12", "PERS-CT-24"),
        v("recalculation-store", Defect.COMPLETE_JOB_REMOVES_OTHER_JOBS, "PERS-CT-12", "PERS-CT-24"),
        v("recalculation-store", Defect.ATTACH_IGNORES_CHANGE, "PERS-CT-12", "PERS-CT-25"),
        v("recalculation-store", Defect.ATTACH_OVERWRITES, "PERS-CT-12"),
        v("recalculation-store", Defect.ATTACH_EMPTY_KEEPS_ENTRY, "PERS-CT-12"),
        v("recalculation-store", Defect.ACTIVATION_DUPLICATE_OVERWRITES, "PERS-CT-12"),
        v("recalculation-store", Defect.ACTIVATION_UPDATE_IGNORES_TYPE, "PERS-CT-12"),
        v("recalculation-store", Defect.ACTIVATIONS_INCLUDE_COMPLETED, "PERS-CT-12"),
        v("recalculation-store", Defect.BLOCK_FIND_IGNORES_ATTRIBUTE, "PERS-CT-12"),
        v("recalculation-store", Defect.BLOCKS_OF_IGNORES_OBJECT, "PERS-CT-12"),
        v("recalculation-store", Defect.BLOCK_REMOVE_IGNORES_ATTRIBUTE, "PERS-CT-12"),
        v("outbox-store", Defect.OUTBOX_MARK_HANDLED_FIRST_ROW, "PERS-CT-13", "PERS-CT-23", "ISO-03"),
        v(
            "outbox-store", Defect.OUTBOX_MARK_SENT_FIRST_ROW,
            "PERS-CT-01", "PERS-CT-05", "PERS-CT-13", "PERS-CT-23", "ISO-03",
        ),
        v("outbox-store", Defect.OUTBOX_UNHANDLED_IGNORES_LIMIT, "PERS-CT-13", "ISO-06"),
        v("recalculation-store", Defect.COUNT_PENDING_MERGES_RULE_VERSIONS, "PERS-CT-12", "PERS-CT-24", "ISO-01"),
        v(
            "recalculation-store", Defect.COUNT_QUARANTINED_MERGES_RULE_VERSIONS,
            "PERS-CT-12", "PERS-CT-24", "ISO-01", "ISO-02",
        ),
        v("recalculation-store", Defect.UNFINISHED_FIRST_OBJECT_ONLY, "PERS-CT-12"),
        v("recalculation-store", Defect.OPEN_CAUSES_FIRST_OBJECT_ONLY, "PERS-CT-12", "PERS-CT-25"),
        v("recalculation-store", Defect.UNATTACHED_IGNORES_AFTER, "PERS-CT-12", "PERS-CT-25"),
        v("recalculation-store", Defect.UNATTACHED_AFTER_INCLUSIVE, "PERS-CT-12", "PERS-CT-25"),
        v("recalculation-store", Defect.UNATTACHED_IGNORES_LIMIT, "PERS-CT-12", "PERS-CT-25"),
        v("recalculation-store", Defect.BLOCKS_IGNORES_AFTER, "PERS-CT-12", "PERS-CT-25"),
        v("recalculation-store", Defect.BLOCKS_AFTER_INCLUSIVE, "PERS-CT-12", "PERS-CT-25"),
        v("recalculation-store", Defect.BLOCKS_IGNORES_LIMIT, "PERS-CT-12", "PERS-CT-25"),
        v("recalculation-store", Defect.ACTIVATION_STALE_ACCEPTED, "PERS-CT-12"),
        v("recalculation-store", Defect.BLOCK_PUT_STALE_ACCEPTED, "PERS-CT-12", "PERS-CT-25"),
        v("recalculation-store", Defect.BLOCK_REMOVE_STALE_ACCEPTED, "PERS-CT-12"),
        v("outbox-store", Defect.OUTBOX_TRACE_IGNORES_EVENT, "PERS-CT-05", "PERS-CT-23", "ISO-01", "ISO-03"),
        v("recalculation-store", Defect.UNFINISHED_EXCLUDES_IN_PROGRESS, "PERS-CT-12", "PERS-CT-24"),
        v("recalculation-store", Defect.BLOCK_FIND_IGNORES_OBJECT, "PERS-CT-12"),
        v("recalculation-store", Defect.BLOCK_REMOVE_IGNORES_OBJECT, "PERS-CT-12"),
        v("recalculation-store", Defect.ACTIVATION_UPDATE_IGNORES_SEQUENCE, "PERS-CT-12", "ISO-03"),
        v("outbox-store", Defect.OUTBOX_PURGE_EXCLUSIVE, "PERS-CT-23"),
        v("outbox-store", Defect.OUTBOX_MARK_UNKNOWN_THROWS, "PERS-CT-13", "PERS-CT-23", "ISO-03"),
        v("recalculation-store", Defect.COUNT_PENDING_COUNTS_IN_PROGRESS, "PERS-CT-12", "PERS-CT-24"),
        v("recalculation-store", Defect.UNFINISHED_INCLUDES_DISCARDED, "PERS-CT-24"),
        v("recalculation-store", Defect.LIST_HIDES_FINISHED, "PERS-CT-12", "PERS-CT-24"),
        v("recalculation-store", Defect.COMPLETE_JOB_SETS_COMPLETED, "PERS-CT-24"),
        v("recalculation-store", Defect.COMPLETE_JOB_REMOVES_JOB, "PERS-CT-24"),
        v("recalculation-store", Defect.ERASE_COUNTS_NESTED, "PERS-CT-26"),
        v("recalculation-store", Defect.ERASE_LEAVES_HALF, "PERS-CT-01", "PERS-CT-18", "PERS-CT-26", "ISO-03"),
        v("recalculation-store", Defect.KEY_TEXT_ORDER_UTF16, "PERS-CT-25"),
        v("recalculation-store", Defect.KEY_MISSING_LAST, "PERS-CT-25"),
        v("recalculation-store", Defect.ADD_OPEN_CAUSE_OVERWRITES, "PERS-CT-25"),
        v("recalculation-store", Defect.UNATTACHED_AFTER_NEEDS_ENTRY, "PERS-CT-25"),
        v("recalculation-store", Defect.BLOCKS_AFTER_NEEDS_ENTRY, "PERS-CT-25"),
        v("recalculation-store", Defect.BLOCK_PUT_NULL_OVERWRITES, "PERS-CT-25"),
        v("recalculation-store", Defect.BLOCK_PUT_EXPECTED_CREATES, "PERS-CT-25", "ISO-03"),
        v("recalculation-store", Defect.BLOCK_PUT_KEEPS_INPUTS, "PERS-CT-25"),
        v("outbox-store", Defect.OUTBOX_SENT_KEEPS_HEADERS, "PERS-CT-05"),
        v("outbox-store", Defect.OUTBOX_SENT_KEEPS_TRACE_CONTEXT, "PERS-CT-05"),
        v("recalculation-store", Defect.ACTIVATION_KEY_WITHOUT_PACKAGE, "PERS-CT-12"),
        v("recalculation-store", Defect.OPEN_CAUSE_KEY_WITHOUT_CHANGE, "PERS-CT-25"),
        v("recalculation-store", Defect.OPEN_CAUSE_KEY_WITHOUT_OBJECT, "PERS-CT-25"),
        v("recalculation-store", Defect.OPEN_CAUSE_KEY_WITHOUT_ATTRIBUTE, "PERS-CT-25"),
        v("recalculation-store", Defect.OPEN_CAUSE_KEY_WITHOUT_RELATION, "PERS-CT-25"),
        v("recalculation-store", Defect.OPEN_CAUSE_KEY_WITHOUT_TARGET, "PERS-CT-25"),
        v("record-store", Defect.NO_ROLLBACK, "PERS-CT-01"),
        v("record-store", Defect.STALE_VERSION_ACCEPTED, "PERS-CT-09"),
        v("record-store", Defect.UPDATE_CREATES_RECORD, "PERS-CT-09"),
        v("record-store", Defect.LOCK_NOT_HELD, "PERS-CT-09"),
        v("record-store", Defect.LOCK_NO_PRIORITY, "PERS-CT-09"),
        v("record-store", Defect.LOCK_NO_REENTRY, "PERS-CT-09"),
        v("record-store", Defect.NULLS_FIRST, "PERS-CT-10"),
        v("record-store", Defect.IGNORES_TO_BOUND, "PERS-CT-10"),
        v("record-store", Defect.CASE_INSENSITIVE, "PERS-CT-14"),
        v("record-store", Defect.IGNORES_TENANT_READ, "ISO-01", "ISO-03", "ISO-04"),
        v("record-store", Defect.IGNORES_TENANT_SELECTION, "ISO-02"),
        v("record-store", Defect.IGNORES_TENANT_WRITE, "ISO-03"),
        v("tenant-registry", Defect.NO_ROLLBACK, "PERS-CT-01", "PERS-CT-18"),
        v("tenant-registry", Defect.CHANGES_VALUE, "PERS-CT-01", "PERS-CT-11", "PERS-CT-18"),
        v("tenant-registry", Defect.REGISTRY_FIND_FOREIGN_SET, "PERS-CT-11", "PERS-CT-18"),
        v("tenant-registry", Defect.REGISTRY_INSERT_FOREIGN_SET, "PERS-CT-11", "PERS-CT-18"),
        v("tenant-registry", Defect.REGISTRY_UPDATE_FOREIGN_SET, "PERS-CT-11", "PERS-CT-18"),
        v("tenant-registry", Defect.REGISTRY_LIST_IN_TENANT, "PERS-CT-11", "PERS-CT-18"),
        v("tenant-registry", Defect.REGISTRY_FIND_NOT_IN_INSTALLATION, "PERS-CT-11", "PERS-CT-18"),
        v("tenant-registry", Defect.REGISTRY_LIST_CASE_INSENSITIVE, "PERS-CT-11"),
        v("tenant-registry", Defect.REGISTRY_SCOPE_ERROR_UNTYPED, "PERS-CT-11", "PERS-CT-18"),
        v("tenant-registry", Defect.LOCK_NOT_HELD, "PERS-CT-11", "ISO-07"),
        v("tenant-registry", Defect.LOCK_NO_PRIORITY, "PERS-CT-11", "ISO-07"),
        v("tenant-registry", Defect.LOCK_IGNORES_TENANT, "ISO-07"),
        v("tenant-registry", Defect.STALE_VERSION_ACCEPTED, "PERS-CT-11"),
        v("tenant-registry", Defect.REGISTRY_DROPS_LOCKS, "PERS-CT-01", "PERS-CT-11", "ISO-07"),
        v("tenant-registry", Defect.REGISTRY_READS_BEFORE_LOCK, "ISO-07"),
        v("audit-log", Defect.NO_ROLLBACK, "PERS-CT-01", "PERS-CT-07"),
        v("audit-log", Defect.HEAD_NOT_LOCKED, "PERS-CT-07"),
        v("audit-log", Defect.CHAIN_SHARED, "ISO-06"),
        v("audit-chain-store", Defect.NO_ROLLBACK, "PERS-CT-01", "PERS-CT-07", "PERS-CT-18"),
        v("audit-chain-store", Defect.HEAD_NOT_LOCKED, "PERS-CT-07"),
        v("audit-chain-store", Defect.CHAIN_SHARED, "PERS-CT-16", "PERS-CT-18", "ISO-01", "ISO-03", "ISO-06"),
        v("audit-chain-store", Defect.IGNORES_TENANT_READ, "PERS-CT-16", "PERS-CT-18", "ISO-01", "ISO-03", "ISO-06"),
        v("audit-chain-store", Defect.IGNORES_TENANT_WRITE, "ISO-03"),
        v("audit-chain-store", Defect.SCOPE_NOT_CHECKED, "PERS-CT-18", "ISO-01", "ISO-03"),
        v("audit-chain-store", Defect.RECORDS_IGNORE_AFTER, "PERS-CT-16"),
        v("audit-chain-store", Defect.RECORDS_IGNORE_LIMIT, "PERS-CT-16"),
        v("audit-chain-store", Defect.ARCHIVE_DROPS_RECORDS, "PERS-CT-16"),
        v("audit-chain-store", Defect.REMOVE_NOTHING, "PERS-CT-16", "ISO-03"),
        v("audit-chain-store", Defect.REMOVE_BEYOND, "PERS-CT-16", "ISO-03"),
        v("audit-chain-store", Defect.CHECKPOINTS_IN_SAVE_ORDER, "PERS-CT-16"),
        v("audit-chain-store", Defect.CHECKPOINTS_SORTED_AS_TEXT, "PERS-CT-16"),
        v("audit-chain-store", Defect.CHECKPOINT_TENANT_NOT_CHECKED, "PERS-CT-16"),
        v("audit-chain-store", Defect.UNKNOWN_THROUGH_ACCEPTED, "PERS-CT-16"),
        v("audit-chain-store", Defect.REMOVE_RESETS_HEAD, "PERS-CT-16"),
        v("counter-store", Defect.NO_ROLLBACK, "PERS-CT-01", "PERS-CT-18"),
        v(
            "counter-store", Defect.COUNTER_NOT_ADVANCED,
            "PERS-CT-01", "PERS-CT-02", "PERS-CT-15", "PERS-CT-18", "ISO-01", "ISO-03",
        ),
        v("counter-store", Defect.COUNTER_EXPECTED_IGNORED, "PERS-CT-02", "PERS-CT-15", "ISO-03"),
        v("counter-store", Defect.COUNTER_ADVANCE_RETURNS_OLD, "PERS-CT-15"),
        v("counter-store", Defect.COUNTER_EXPECTED_AFTER_ADVANCE, "PERS-CT-02", "PERS-CT-15"),
        v("counter-store", Defect.LOCK_NOT_HELD, "PERS-CT-02"),
        v("counter-store", Defect.LOCK_NO_PRIORITY, "PERS-CT-02"),
        v("counter-store", Defect.IGNORES_TENANT_READ, "PERS-CT-15", "PERS-CT-18", "ISO-01", "ISO-03"),
        v("counter-store", Defect.IGNORES_TENANT_WRITE, "ISO-03"),
        v("counter-store", Defect.ERASE_COUNT_IS_LIMIT, "ISO-03"),
        v("counter-store", Defect.SCOPE_NOT_CHECKED, "PERS-CT-18"),
        v("command-store", Defect.NO_ROLLBACK, "PERS-CT-01", "PERS-CT-18", "PERS-CT-19"),
        v("command-store", Defect.LOCK_NOT_HELD, "PERS-CT-08"),
        v("command-store", Defect.COMMAND_LOCK_ONLY_EXISTING, "PERS-CT-08"),
        v("command-store", Defect.IGNORES_TENANT_READ, "ISO-01", "ISO-03"),
        v("command-store", Defect.IGNORES_TENANT_WRITE, "PERS-CT-17", "ISO-03"),
        v("command-store", Defect.DROP_DIGESTS_NOOP, "PERS-CT-17", "ISO-03"),
        v("command-store", Defect.DROP_DIGESTS_KEEPS_MAC_KEY, "PERS-CT-17", "ISO-03"),
        v("command-store", Defect.REMOVE_BY_CALLER_ALL_CALLERS, "ISO-03"),
        v("command-store", Defect.PURGE_REMOVES_ALL_CALLERS, "PERS-CT-17", "ISO-03"),
        v("command-store", Defect.PURGE_IGNORES_LIMIT, "PERS-CT-17", "ISO-03"),
        v("command-store", Defect.PURGE_IGNORES_AGE, "PERS-CT-17", "ISO-03"),
        v("command-store", Defect.ERASE_COUNT_IS_LIMIT, "ISO-03"),
        v("command-store", Defect.COMMAND_KEY_TENANT_IGNORED, "PERS-CT-19"),
        v("command-store", Defect.SCOPE_NOT_CHECKED, "PERS-CT-18", "PERS-CT-19"),
        v("secret", Defect.SCOPE_IGNORED, "SPV-CT-01"),
        v("secret", Defect.VALUE_CACHED, "SPV-CT-02"),
        v("secret", Defect.EMPTY_ON_UNKNOWN, "SPV-CT-03"),
        v("secret", Defect.VALUE_IN_MESSAGE, "SPV-CT-03"),
        v("secret", Defect.EMPTY_ON_UNREACHABLE, "SPV-CT-03"),
        v("secret", Defect.UNREACHABLE_VALUE_IN_MESSAGE, "SPV-CT-03"),
        v("clock", Defect.CLOCK_CACHED, "CLK-CT-01"),
    )

    @TestFactory
    fun `eine eingespielte Verletzung faerbt genau die Faelle rot, die ihre Zusage pruefen`() = violations.map {
        DynamicTest.dynamicTest("${it.portId} ${it.defect}") {
            val report = MemoryContracts.ports.getValue(it.portId)(it.defect, MemoryContracts.fastTiming)
            val detail = (report.failures + report.errors).joinToString("\n") { f -> "${f.fixtureId}: ${f.detail}" }
            assertEquals(emptyList<String>(), report.errors.map { f -> f.fixtureId }, "nicht beobachtbar: $detail")
            val failing = report.failures.map { failure -> failure.fixtureId }.toSet()
            assertEquals(it.failing, failing, detail)
        }
    }

    @TestFactory
    fun `jeder Fall jedes Ports ist durch eine Verletzung gedeckt`() = MemoryContracts.ports.keys.map { port ->
        DynamicTest.dynamicTest(port) {
            val covered = violations.filter { it.portId == port }.flatMap { it.failing }.toSet()
            val run = MemoryContracts.ports.getValue(port)(null, MemoryContracts.fastTiming)
            val all = run.cases.map { it.fixtureId }.toSet()
            assertEquals(all, covered, "Fälle ohne Verletzung, die sie rot färbt: ${all - covered}")
        }
    }

    @TestFactory
    fun `jede eingespielte Verletzung ist in einem Port verbaut`() = Defect.entries.map { defect ->
        DynamicTest.dynamicTest(defect.name) {
            assertTrue(violations.any { it.defect == defect }, "$defect ist nirgends eingespielt")
        }
    }

    /** `UnitOfWork`, die den Beginn jeder Transaktion um [delay] verzögert (kalter Verbindungsvorrat). */
    private class SlowStart(private val delegate: UnitOfWork, private val delay: Duration) : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            Thread.sleep(delay.toMillis())
            return delegate.execute(scope, work)
        }
    }

    @Test
    fun `eine langsame Verbindung laesst eine nicht gehaltene Sperre nicht als wartend gelten`() {
        val timing = ContractTiming(waitWindow = Duration.ofMillis(100), deadline = Duration.ofSeconds(5))
        val subject = MemoryPersistence(Defect.LOCK_NOT_HELD, timing).tenantRegistry()
        val slow = SlowStart(subject.unitOfWork, Duration.ofMillis(300))
        val locks = LockSubject(
            slow, ContractTenants.A, timing, conflictAllowed = false, reentry = false,
            acquire = { tx, mode -> subject.store.find(tx, ContractTenants.A, mode) },
        )
        assertThrows<ContractViolation> { locks.sharedHoldsExclusive() }
    }
}
