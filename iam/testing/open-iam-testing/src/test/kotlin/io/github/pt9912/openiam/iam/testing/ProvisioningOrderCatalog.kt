package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.iam.testing.memory.BatchDefect
import io.github.pt9912.openiam.iam.testing.memory.CommandDefect
import io.github.pt9912.openiam.iam.testing.memory.OrderDefect
import io.github.pt9912.openiam.iam.testing.memory.PageDefect
import io.github.pt9912.openiam.iam.testing.memory.ReleaseDefect

/**
 * Welche Szenarien von `provisioning-order` (`POR-SC`) je Verletzung des Doubles rot werden müssen; die Menge ist
 * gleich, nicht Teilmenge. Eine Verletzung färbt mehr als ihr Szenario, wo andere Szenarien ihre Wirkung im Aufbau oder
 * beim Lesen brauchen; welche, zeigt die Zeile.
 */
internal object ProvisioningOrderCatalog {
    private fun rows(vararg rows: Pair<OrderDefect, List<Int>>) =
        rows.associate { (defect, n) -> defect to GovernanceCatalog.numbers("POR-SC", *n.toIntArray()) }

    val defects: Map<OrderDefect, Set<String>> = rows(
        OrderDefect.ORDER_STARTS_AT_ZERO to listOf(1, 4),
        OrderDefect.TYPE_PERMISSION_NEEDS_ORDER to listOf(2, 8),
        OrderDefect.LIST_REQUIRES_SHARED_OBJECT to listOf(2),
        OrderDefect.READ_UNCHECKED to listOf(1),
        OrderDefect.READ_DECIDE_PERMISSION_ACCEPTED to listOf(1),
        OrderDefect.READ_FOREIGN_TENANT to listOf(1),
        OrderDefect.READ_UNREADABLE_VISIBLE to listOf(1, 2, 3),
        OrderDefect.READ_UNKNOWN_AS_NOT_FOUND to listOf(1),
        OrderDefect.READ_HIDDEN_AS_NOT_FOUND to listOf(1),
        OrderDefect.VIEW_REASON_DROPPED to listOf(1, 4, 5, 6, 7, 8, 9, 10, 13),
        OrderDefect.VIEW_SUPERSEDED_DROPPED to listOf(1, 4, 7, 9),
        OrderDefect.VIEW_ATTEMPTS_ZEROED to listOf(1),
        OrderDefect.VIEW_READ_RETRIES_SWAPPED to listOf(1),
        OrderDefect.VIEW_TYPE_DROPPED to listOf(1, 4, 5, 6, 7, 8, 9, 10, 13),
        OrderDefect.VIEW_CREATED_AT_EPOCH to listOf(1, 4, 5, 6, 7, 8, 9, 10, 13),
        OrderDefect.LIST_LSB_SIGNED to listOf(2),
        OrderDefect.LIST_IGNORES_SHARED_TYPE to listOf(2),
        OrderDefect.LIST_REQUIRES_TYPE_WIDE_READ to listOf(2),
        OrderDefect.LIST_LIMIT_BEFORE_PERMISSION to listOf(3),
        OrderDefect.DECIDE_ORDER_PERMISSION_IGNORED to listOf(5),
        OrderDefect.OWN_IDENTITY_ONLY to listOf(5),
        OrderDefect.OWN_PERSON_LABEL_MATCH to listOf(5),
        OrderDefect.LIST_UNCHECKED to listOf(2, 3),
        OrderDefect.LIST_DECIDE_PERMISSION_ACCEPTED to listOf(2),
        OrderDefect.LIST_FOREIGN_TENANT to listOf(2),
        OrderDefect.FILTER_IGNORES_TARGET to listOf(2, 3, 4),
        OrderDefect.FILTER_IGNORES_STATE to listOf(2, 4),
        OrderDefect.FILTER_IGNORES_SUBJECT to listOf(2),
        OrderDefect.FILTER_ANY_OF to listOf(2, 4),
        OrderDefect.UNREADABLE_LISTED to listOf(2, 3),
        OrderDefect.RESTRICTED_NEVER_SET to listOf(2, 3),
        OrderDefect.RESTRICTED_ALWAYS_SET to listOf(2, 3),
        OrderDefect.LIMIT_COUNTS_UNREADABLE to listOf(3),
        OrderDefect.DECIDE_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        OrderDefect.DECIDE_UNCHECKED to listOf(4, 5, 6),
        OrderDefect.DECIDE_FOREIGN_TENANT to listOf(4),
        OrderDefect.DECIDE_CONDITION_BEFORE_PERMISSION to listOf(5),
        OrderDefect.RENEW_PAIR_BY_TARGET_ONLY to listOf(4),
        OrderDefect.RENEW_PAIR_BY_SUBJECT_ONLY to listOf(4),
        OrderDefect.RENEW_NEWEST_IGNORES_RENEWED to listOf(4),
        OrderDefect.FOUR_EYES_BEFORE_CONDITION to listOf(5),
        OrderDefect.RESUME_ONLY_RETRIES_EXHAUSTED to listOf(4),
        OrderDefect.DECIDE_READ_PERMISSION_ACCEPTED to listOf(4, 6),
        OrderDefect.VERSION_UNCHECKED to listOf(5),
        OrderDefect.RESUME_ANY_STATE to listOf(4, 5),
        OrderDefect.DISCARD_ANY_STATE to listOf(4),
        OrderDefect.RENEW_ANY_STATE to listOf(4),
        OrderDefect.RESUME_KEEPS_STATE to listOf(4, 5),
        OrderDefect.RESUME_KEEPS_ATTEMPTS to listOf(4),
        OrderDefect.DISCARD_KEEPS_STATE to listOf(4, 6, 10),
        OrderDefect.DECISION_KEEPS_VERSION to listOf(4, 5),
        OrderDefect.DECISION_CHANGES_OTHERS to listOf(4),
        OrderDefect.RENEW_NOT_NEWEST_ALLOWED to listOf(4),
        OrderDefect.RENEW_NO_NEW_ORDER to listOf(4),
        OrderDefect.RENEW_NEW_ORDER_NOT_PENDING to listOf(4),
        OrderDefect.RENEW_CHANGES_OLD to listOf(4),
        OrderDefect.PRIVILEGE_RESUME_ALLOWED to listOf(4),
        OrderDefect.SCOPE_RESUME_ALLOWED to listOf(4),
        OrderDefect.SUPERSEDED_RESUME_ALLOWED to listOf(4),
        OrderDefect.PRIVILEGE_DISCARD_REJECTED to listOf(4),
        OrderDefect.CONDITION_BEFORE_VERSION to listOf(5),
        OrderDefect.CONDITION_BEFORE_STATE to listOf(5),
        OrderDefect.NO_IDENTITY_ACCEPTED to listOf(5),
        OrderDefect.CONDITION_IGNORES_KIND to listOf(5),
        OrderDefect.CONDITION_IGNORES_STATE to listOf(5),
        OrderDefect.CONDITION_IGNORES_EVER_ACTIVE to listOf(5),
        OrderDefect.OWN_PERSON_ALLOWED to listOf(5),
        OrderDefect.OWN_PERSON_ONLY_RESUME to listOf(5),
        OrderDefect.OWN_PERSON_AFTER_REASON to listOf(5),
    )

    /** Die `commandId` von `decide` (06), `resumeTarget` (10) und `confirmAccountRelease` (16); die Geltung je
     * Operation färbt 10 und 16. */
    val commands: Map<CommandDefect, Set<String>> = CommandDefect.entries.associateWith {
        if (it == CommandDefect.SHARED_BETWEEN_OPERATIONS) GovernanceCatalog.numbers("POR-SC", 10, 16)
        else GovernanceCatalog.numbers("POR-SC", 6, 10, 16)
    }

    /** Seiten und `limit` von `list`; die Berechtigung geht der Formprüfung voraus. */
    val pages: Map<PageDefect, Set<String>> = listOf(
        PageDefect.UNSORTED to listOf(2),
        PageDefect.SIGNED_ORDER to listOf(2),
        PageDefect.LIMIT_IGNORED to listOf(3),
        PageDefect.CURSOR_AT_LIMIT to listOf(3),
        PageDefect.NO_CURSOR to listOf(3),
        PageDefect.DEFAULT_UNBOUNDED to listOf(3),
        PageDefect.ZERO_ACCEPTED to listOf(3),
        PageDefect.NEGATIVE_ACCEPTED to listOf(3),
        PageDefect.ABOVE_MAX_ACCEPTED to listOf(3),
        PageDefect.MAX_REJECTED to listOf(3),
        PageDefect.ONE_REJECTED to listOf(3),
    ).associate { (defect, n) -> defect to GovernanceCatalog.numbers("POR-SC", *n.toIntArray()) }

    /**
     * Die Verletzungen von `resumeTarget` (07 bis 10). `STATE_KEPT` und `SET_IGNORES_STATE` färben auch 10, weil die
     * Wiederholung die Wirkung der ersten Aufrufe im Aufbau braucht; `READ_PERMISSION_ACCEPTED` färbt 10 über den Fall
     * „Wiederholung ohne Berechtigung“.
     */
    val batches: Map<BatchDefect, Set<String>> = listOf(
        BatchDefect.SET_IGNORES_STATE to listOf(7, 10),
        BatchDefect.ITEMS_KEEP_INSERTION_ORDER to listOf(7),
        BatchDefect.ACCEPT_KEEPS_VERSION to listOf(7),
        BatchDefect.REQUIRES_READ_FOR_RESUME to listOf(8),
        BatchDefect.EMPTY_SET_SKIPS_CONDITION to listOf(9),
        BatchDefect.TYPE_PERMISSION_NOT_BOUND_TO_MAPPING to listOf(8),
        BatchDefect.TYPE_REQUIRES_WHOLE_TYPE to listOf(8),
        BatchDefect.SET_IGNORES_REASON to listOf(7),
        BatchDefect.SET_ONLY_RETRIES_EXHAUSTED to listOf(7),
        BatchDefect.SET_ALL_PERMANENT_REASONS to listOf(7),
        BatchDefect.SET_ALL_TARGETS to listOf(7, 8, 9),
        BatchDefect.SUPERSEDED_RESUMED to listOf(7),
        BatchDefect.SUPERSEDED_TRANSPORT_RESUMED to listOf(7),
        BatchDefect.COUNTERS_KEPT to listOf(7),
        BatchDefect.STATE_KEPT to listOf(7, 8, 9, 10),
        BatchDefect.REJECTED_NOT_LISTED to listOf(7, 8, 9),
        BatchDefect.REJECTED_CODE_DROPPED to listOf(8, 9),
        BatchDefect.UNREADABLE_LISTED to listOf(8),
        BatchDefect.RESTRICTED_NEVER_SET to listOf(8),
        BatchDefect.PERMISSION_UNCHECKED to listOf(8, 9, 10),
        BatchDefect.READ_PERMISSION_ACCEPTED to listOf(8, 10),
        BatchDefect.MAPPING_NOT_REQUIRED to listOf(8),
        BatchDefect.EMPTY_SET_NEEDS_NO_PERMISSION to listOf(8, 9),
        BatchDefect.FOREIGN_TENANT to listOf(8),
        BatchDefect.ORDER_PERMISSION_IGNORED to listOf(8, 9),
        BatchDefect.NONE_PERMITTED_AS_RESULT to listOf(8),
        BatchDefect.CONDITION_BEFORE_PERMISSION to listOf(9),
        BatchDefect.NO_IDENTITY_ACCEPTED to listOf(9),
        BatchDefect.CONDITION_IGNORES_KIND to listOf(9),
        BatchDefect.CONDITION_IGNORES_STATE to listOf(9),
        BatchDefect.CONDITION_IGNORES_EVER_ACTIVE to listOf(9),
        BatchDefect.OWN_PERSON_ALLOWED to listOf(9),
        BatchDefect.OWN_PERSON_AS_RESULT to listOf(9),
        BatchDefect.OWN_PERSON_ABORTS_ALL to listOf(9),
        BatchDefect.OWN_PERSON_AFTER_REASON to listOf(9),
        BatchDefect.PERSON_BEFORE_CONDITION to listOf(9),
        BatchDefect.REPLAY_RERUNS to listOf(10),
        BatchDefect.SET_ACROSS_TENANTS to listOf(8),
        BatchDefect.OWN_PERSON_BEFORE_ORDER_PERMISSION to listOf(9),
        BatchDefect.RESTRICTED_ALWAYS_SET to listOf(7, 8, 9),
    ).associate { (defect, n) -> defect to GovernanceCatalog.numbers("POR-SC", *n.toIntArray()) }

    /**
     * Die Verletzungen von `releasableTargets` (11, 12) und `confirmAccountRelease` (13 bis 16). Die
     * `SET_`-Verletzungen bestimmen die Ziele nach `SPEC-483` Nr. 9 b) für beide Operationen;
     * `CONDITION_BEFORE_PERMISSION` färbt 14 und 15, weil die Bedingung ohne Identität auch der Zielliste vorausgeht.
     */
    val releases: Map<ReleaseDefect, Set<String>> = listOf(
        ReleaseDefect.LIST_UNCHECKED to listOf(12),
        ReleaseDefect.LIST_ORDERS_BY_UTF16 to listOf(11),
        ReleaseDefect.INCLUDES_RELEASED_TARGETS to listOf(13),
        ReleaseDefect.DUPLICATE_TARGETS_ACCEPTED to listOf(14),
        ReleaseDefect.RELEASE_ACTOR_CONTEXT_DROPPED to listOf(13),
        ReleaseDefect.RELEASE_REMOVES_ACCOUNT to listOf(13),
        ReleaseDefect.RELEASE_REMOVES_TARGET to listOf(13),
        ReleaseDefect.RELEASE_CHANGES_PAIR to listOf(13),
        ReleaseDefect.RELEASE_CHANGES_ACCOUNT_EXTERNAL_ID to listOf(13),
        ReleaseDefect.RELEASE_CHANGES_TARGET_BINDING to listOf(13),
        ReleaseDefect.RELEASE_CHANGES_PAIR_VERSION to listOf(13),
        ReleaseDefect.LIST_ORDER_PERMISSION_ACCEPTED to listOf(12),
        ReleaseDefect.LIST_EXISTENCE_BEFORE_PERMISSION to listOf(12),
        ReleaseDefect.LIST_FOREIGN_TENANT to listOf(12),
        ReleaseDefect.LIST_UNKNOWN_EMPTY to listOf(12),
        ReleaseDefect.LIST_NEEDS_CONDITION to listOf(12),
        ReleaseDefect.LIST_UNSORTED to listOf(11),
        ReleaseDefect.LIST_NUMERIC_ORDER to listOf(11),
        ReleaseDefect.LIST_NOT_DELETED_LISTED to listOf(11),
        ReleaseDefect.SET_CONFIRMED_LISTED to listOf(11, 13, 14, 15, 16),
        ReleaseDefect.SET_ACTIVE_LISTED to listOf(11, 13, 14, 15, 16),
        ReleaseDefect.SET_OPEN_ORDER_LISTED to listOf(11, 13, 14, 15, 16),
        ReleaseDefect.SET_REGRANTED_LISTED to listOf(11, 13, 14, 15, 16),
        ReleaseDefect.SET_CONFIRMED_REMOVED_LISTED to listOf(11, 13, 14, 15, 16),
        ReleaseDefect.SET_REMOVED_NEVER_AS_NEVER to listOf(11, 13),
        ReleaseDefect.LIST_OTHER_IDENTITIES to listOf(11, 12, 13),
        ReleaseDefect.LIST_WRITES to listOf(11, 12),
        ReleaseDefect.CONFIRM_UNCHECKED to listOf(15, 16),
        ReleaseDefect.CONFIRM_ORDER_PERMISSION_ACCEPTED to listOf(15, 16),
        ReleaseDefect.CONFIRM_EXISTENCE_BEFORE_PERMISSION to listOf(15),
        ReleaseDefect.CONFIRM_FOREIGN_TENANT to listOf(15),
        ReleaseDefect.CONDITION_BEFORE_PERMISSION to listOf(14, 15),
        ReleaseDefect.NO_IDENTITY_ACCEPTED to listOf(15),
        ReleaseDefect.CONDITION_IGNORES_KIND to listOf(15),
        ReleaseDefect.CONDITION_IGNORES_STATE to listOf(15),
        ReleaseDefect.CONDITION_IGNORES_EVER_ACTIVE to listOf(15),
        ReleaseDefect.NOT_DELETED_ACCEPTED to listOf(14),
        ReleaseDefect.SUBSET_ACCEPTED to listOf(14),
        ReleaseDefect.SUPERSET_ACCEPTED to listOf(14),
        ReleaseDefect.EMPTY_ACCEPTED to listOf(14),
        ReleaseDefect.ANY_KIND_ACCEPTED to listOf(13, 14),
        ReleaseDefect.CONDITION_BEFORE_INVALID to listOf(14),
        ReleaseDefect.PERSON_BEFORE_INVALID to listOf(14),
        ReleaseDefect.PERSON_BEFORE_CONDITION to listOf(15),
        ReleaseDefect.OWN_PERSON_ALLOWED to listOf(15),
        ReleaseDefect.OWN_IDENTITY_ONLY to listOf(15),
        ReleaseDefect.ORDER_PERSONS_IGNORED to listOf(15),
        ReleaseDefect.ORDER_PERSONS_UNNAMED to listOf(15),
        ReleaseDefect.RELEASE_ONLY_FIRST to listOf(13, 15),
        ReleaseDefect.BASIS_ALWAYS_REMOVED to listOf(13),
        ReleaseDefect.CONFIRMED_BY_DROPPED to listOf(13, 15),
        ReleaseDefect.CONFIRMED_AT_EPOCH to listOf(13),
        ReleaseDefect.CONFIRM_DISCARDS_ORDERS to listOf(13),
        ReleaseDefect.REPLAY_RERUNS to listOf(16),
        ReleaseDefect.CONTENT_AS_SET to listOf(16),
        ReleaseDefect.RELEASE_FOR_ALL_IDENTITIES to listOf(13),
        ReleaseDefect.LIST_REJECTS_OWN_PERSON to listOf(12),
    ).associate { (defect, n) -> defect to GovernanceCatalog.numbers("POR-SC", *n.toIntArray()) }
}
