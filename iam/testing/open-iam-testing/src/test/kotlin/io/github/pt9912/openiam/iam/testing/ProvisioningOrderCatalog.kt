package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.iam.testing.memory.CommandDefect
import io.github.pt9912.openiam.iam.testing.memory.OrderDefect
import io.github.pt9912.openiam.iam.testing.memory.PageDefect

/**
 * Welche Szenarien von `provisioning-order` (`POR-SC`) je Verletzung des Doubles rot werden müssen; die Menge ist
 * gleich, nicht Teilmenge. Eine Verletzung färbt mehr als ihr Szenario, wo andere Szenarien ihre Wirkung im Aufbau oder
 * beim Lesen brauchen; welche, zeigt die Zeile.
 */
internal object ProvisioningOrderCatalog {
    private fun rows(vararg rows: Pair<OrderDefect, List<Int>>) =
        rows.associate { (defect, n) -> defect to GovernanceCatalog.numbers("POR-SC", *n.toIntArray()) }

    val defects: Map<OrderDefect, Set<String>> = rows(
        OrderDefect.READ_UNCHECKED to listOf(1),
        OrderDefect.READ_DECIDE_PERMISSION_ACCEPTED to listOf(1),
        OrderDefect.READ_FOREIGN_TENANT to listOf(1),
        OrderDefect.READ_UNREADABLE_VISIBLE to listOf(1, 2, 3),
        OrderDefect.READ_UNKNOWN_AS_NOT_FOUND to listOf(1),
        OrderDefect.READ_HIDDEN_AS_NOT_FOUND to listOf(1),
        OrderDefect.VIEW_REASON_DROPPED to listOf(1, 4, 5, 6),
        OrderDefect.VIEW_SUPERSEDED_DROPPED to listOf(1, 4),
        OrderDefect.VIEW_ATTEMPTS_ZEROED to listOf(1),
        OrderDefect.VIEW_READ_RETRIES_SWAPPED to listOf(1),
        OrderDefect.VIEW_TYPE_DROPPED to listOf(1, 4, 5, 6),
        OrderDefect.VIEW_CREATED_AT_EPOCH to listOf(1, 4, 5, 6),
        OrderDefect.LIST_LSB_SIGNED to listOf(2),
        OrderDefect.LIST_UNCHECKED to listOf(2),
        OrderDefect.LIST_DECIDE_PERMISSION_ACCEPTED to listOf(2),
        OrderDefect.LIST_FOREIGN_TENANT to listOf(2),
        OrderDefect.FILTER_IGNORES_TARGET to listOf(2, 3, 4),
        OrderDefect.FILTER_IGNORES_STATE to listOf(2, 4),
        OrderDefect.FILTER_IGNORES_SUBJECT to listOf(2),
        OrderDefect.FILTER_ANY_OF to listOf(2, 4),
        OrderDefect.UNREADABLE_LISTED to listOf(2, 3),
        OrderDefect.RESTRICTED_NEVER_SET to listOf(2, 3),
        OrderDefect.RESTRICTED_ALWAYS_SET to listOf(2),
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
        OrderDefect.DISCARD_KEEPS_STATE to listOf(4, 6),
        OrderDefect.DECISION_KEEPS_VERSION to listOf(4),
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

    /** Die `commandId` (`POR-SC-06`); die Geltung je Operation färbt nichts: der Port hat eine gefahrene Operation. */
    val commands: Map<CommandDefect, Set<String>> = CommandDefect.entries.associateWith {
        if (it == CommandDefect.SHARED_BETWEEN_OPERATIONS) emptySet() else GovernanceCatalog.numbers("POR-SC", 6)
    }

    /** Seiten und `limit` von `list`; die Reihenfolge gegen Berechtigung und Existenz legt die Spezifikation nicht fest. */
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
}
