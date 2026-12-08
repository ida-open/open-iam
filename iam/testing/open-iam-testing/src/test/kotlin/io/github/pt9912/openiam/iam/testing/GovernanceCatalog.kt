package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.iam.testing.memory.CommandDefect
import io.github.pt9912.openiam.iam.testing.memory.DeputyDefect
import io.github.pt9912.openiam.iam.testing.memory.PageDefect
import io.github.pt9912.openiam.iam.testing.memory.ReportDefect
import io.github.pt9912.openiam.iam.testing.memory.SodDefect

/**
 * Welche Szenarien der Ports der Governance je Verletzung des Doubles rot werden müssen; die Menge ist gleich, nicht
 * Teilmenge. Eine Verletzung färbt mehr als ihr Szenario, wo andere Szenarien ihre Wirkung im Aufbau oder beim
 * Lesen brauchen; welche, steht in der Zeile.
 */
internal object GovernanceCatalog {
    internal fun numbers(prefix: String, vararg n: Int): Set<String> = n.map { "%s-%02d".format(prefix, it) }.toSet()

    /** `deputy`. */
    val deputies: Map<DeputyDefect, Set<String>> = mapOf(
        DeputyDefect.EXPIRES_EARLY to listOf(10),
        DeputyDefect.INITIAL_VERSION_ZERO to listOf(1, 7),
        DeputyDefect.AUTOMATIC_VERSION_UNCHANGED to listOf(10, 11, 12),
        DeputyDefect.APPOINT_REVEALS_UNREADABLE_IDENTITY to listOf(3),
        DeputyDefect.PAST_START_REJECTED to listOf(5),
        DeputyDefect.END_VERSION_BEFORE_STATE to listOf(7),
        DeputyDefect.APPOINT_OBJECT_READ_DISCLOSES_TYPE to listOf(3),
        DeputyDefect.END_OBJECT_READ_DISCLOSES_TYPE to listOf(7),
        DeputyDefect.END_READ_SUFFICES_TO_DISCLOSE to listOf(7),
        DeputyDefect.END_ACCEPTS_STALE_VERSION to listOf(7),
        DeputyDefect.LIST_FOREIGN_EMPTY to listOf(8),
        DeputyDefect.SKIPS_DEPUTY_EXPIRATION to listOf(10, 13),
        DeputyDefect.DEPUTY_IGNORES_DEPARTURE to listOf(11),
        DeputyDefect.DEPUTY_IGNORES_APPOINTER_HOLD to listOf(11),
        DeputyDefect.DEPUTY_IGNORES_MANAGER_CHANGE to listOf(12),
        DeputyDefect.MANAGER_CHANGE_ENDS_SELF to listOf(12),
        DeputyDefect.DEPUTY_AUDIT_MISSING to listOf(13),
        DeputyDefect.DEPUTY_AUDIT_WRONG_SYSTEM_ACTOR to listOf(13),
        DeputyDefect.DEPUTY_AUDIT_WRONG_OUTCOME to listOf(13),
        DeputyDefect.DEPUTY_EVENT_MISSING to listOf(13),
        DeputyDefect.DEPUTY_EVENT_OMITS_SCHEDULED_CAUSE to listOf(13),
        DeputyDefect.DEPUTY_EVENT_OMITS_SCHEDULED_PERSON to listOf(13),
        DeputyDefect.APPOINT_UNCHECKED to listOf(3, 9),
        DeputyDefect.APPOINT_EXISTENCE_BEFORE_PERMISSION to listOf(3),
        DeputyDefect.CONDITION_BEFORE_EXISTENCE to listOf(3),
        DeputyDefect.NO_IDENTITY_ACCEPTED to listOf(3),
        DeputyDefect.CONDITION_IGNORES_STATE to listOf(3),
        DeputyDefect.CONDITION_IGNORES_EVER_ACTIVE to listOf(3),
        DeputyDefect.CONDITION_IGNORES_KIND to listOf(3),
        DeputyDefect.ANY_CALLER_MAY_APPOINT to listOf(2),
        DeputyDefect.FORMER_MANAGER_MAY_APPOINT to listOf(2),
        DeputyDefect.ANY_MANAGER_MAY_APPOINT to listOf(2, 7),
        DeputyDefect.SELF_APPOINTMENT_ALLOWED to listOf(4),
        DeputyDefect.SELF_NOT_CHECKED_FOR_MANAGER to listOf(4),
        DeputyDefect.DEPUTY_KIND_UNCHECKED to listOf(5),
        DeputyDefect.DEPUTY_LEFT_ACCEPTED to listOf(5),
        DeputyDefect.SAME_IDENTITY_ACCEPTED to listOf(5),
        DeputyDefect.REPRESENTED_LEFT_ACCEPTED to listOf(5),
        DeputyDefect.TO_BEFORE_FROM_ACCEPTED to listOf(5),
        DeputyDefect.TO_EQUALS_FROM_ACCEPTED to listOf(5),
        DeputyDefect.TO_BEFORE_NOW_ACCEPTED to listOf(5),
        DeputyDefect.TO_EQUALS_NOW_ACCEPTED to listOf(5),
        DeputyDefect.DURATION_UNCHECKED to listOf(5),
        DeputyDefect.DURATION_LIMIT_EXCLUSIVE to listOf(5),
        DeputyDefect.DURATION_FROM_NOW to listOf(5, 8),
        DeputyDefect.RESULT_PARTIES_SWAPPED to listOf(1, 2, 4, 13),
        DeputyDefect.RESULT_VALID_TO_SHIFTED to listOf(1, 5, 6, 10, 12, 13),
        DeputyDefect.APPOINTED_AT_EPOCH to listOf(1, 5),
        DeputyDefect.FROM_IGNORED to listOf(1, 2, 5, 6, 7, 8, 9, 12),
        DeputyDefect.OVERLAP_UNCHECKED to listOf(6),
        DeputyDefect.OVERLAP_ENDS_INCLUSIVE to listOf(6, 8, 12),
        DeputyDefect.OVERLAP_ONLY_SAME_DEPUTY to listOf(6),
        DeputyDefect.OVERLAP_BY_DEPUTY to listOf(6),
        DeputyDefect.OVERLAP_COUNTS_ENDED to listOf(6, 11, 13),
        DeputyDefect.APPOINTED_AS_ALWAYS_SELF to listOf(2, 5, 12),
        DeputyDefect.APPOINTED_BY_WITHOUT_IDENTITY to listOf(1, 2, 13),
        DeputyDefect.END_UNCHECKED to listOf(7),
        DeputyDefect.END_ONLY_REPRESENTED to listOf(7),
        DeputyDefect.END_ONLY_DEPUTY to listOf(6, 7, 9, 13),
        DeputyDefect.END_PARTY_NEEDS_PERMISSION to listOf(6, 7, 9, 13),
        DeputyDefect.END_MANAGER_NEEDS_NO_PERMISSION to listOf(7),
        DeputyDefect.END_ANY_PERMISSION_HOLDER to listOf(7),
        DeputyDefect.END_EXISTENCE_BEFORE_PERMISSION to listOf(7),
        DeputyDefect.END_ALLOWS_ENDED to listOf(7),
        DeputyDefect.END_VERSION_UNCHECKED to listOf(7),
        DeputyDefect.END_WRONG_REASON to listOf(7),
        DeputyDefect.END_KEEPS_STATE to listOf(6, 7, 9, 13),
        DeputyDefect.END_KEEPS_VERSION to listOf(7),
        DeputyDefect.END_UNSTAMPED to listOf(7),
        DeputyDefect.END_ENDS_ALL_OF_REPRESENTED to listOf(7),
        DeputyDefect.END_ENDS_ALL_ACTIVE_OF_REPRESENTED to listOf(7),
        DeputyDefect.MANAGER_LEFT_EFFECTIVE to listOf(7),
        DeputyDefect.CONDITION_BEFORE_PERMISSION to listOf(3),
        DeputyDefect.GET_UNCHECKED to listOf(8),
        DeputyDefect.GET_PARTY_NEEDS_PERMISSION to listOf(1, 7, 8, 9, 10, 11, 12, 13),
        DeputyDefect.GET_DEPUTY_NOT_PARTY to listOf(8),
        DeputyDefect.GET_EXISTENCE_BEFORE_PERMISSION to listOf(8),
        DeputyDefect.GET_FOREIGN_TENANT to listOf(8),
        DeputyDefect.LIST_UNCHECKED to listOf(8),
        DeputyDefect.LIST_ONLY_AS_REPRESENTED to listOf(8),
        DeputyDefect.LIST_ONLY_AS_DEPUTY to listOf(1, 8, 9),
        DeputyDefect.LIST_ALL_IDENTITIES to listOf(5, 8),
        DeputyDefect.LIST_FOREIGN_TENANT to listOf(8),
    ).mapValues { (_, n) -> numbers("DEP-SC", *n.toIntArray()) }

    /** `sod-exception`. */
    val sodExceptions: Map<SodDefect, Set<String>> = mapOf(
        SodDefect.EXPIRES_EARLY to listOf(6),
        SodDefect.INITIAL_VERSION_ZERO to listOf(1),
        SodDefect.SKIPS_EXPIRATION to listOf(6, 7, 9),
        SodDefect.NO_EXPIRATION_NOTICE to listOf(6),
        SodDefect.EXPIRATION_NOTICE_WITHOUT_CONFLICT to listOf(9),
        SodDefect.EXPIRATION_OMITS_CAUSE to listOf(6),
        SodDefect.EXPIRATION_OMITS_PERSON to listOf(6),
        SodDefect.EXPIRATION_EVENT_OMITS_CAUSE to listOf(6),
        SodDefect.EXPIRATION_ENDS_ASSIGNMENTS to listOf(6),
        SodDefect.EXPIRATION_REMOVES_ASSIGNMENT_RELATION to listOf(6),
        SodDefect.CONFLICT_AUDIT_MISSING to listOf(6),
        SodDefect.CONFLICT_EVENT_MISSING to listOf(6),
        SodDefect.EXCEPTION_AUDIT_MISSING to listOf(7, 8),
        SodDefect.EXCEPTION_AUDIT_WRONG_OUTCOME to listOf(7, 8),
        SodDefect.EXCEPTION_IGNORES_DEPARTURE to listOf(8),
        SodDefect.DEPARTURE_STORES_EXPIRED to listOf(8),
        SodDefect.APPROVE_UNCHECKED to listOf(2, 4),
        SodDefect.EXISTENCE_BEFORE_PERMISSION to listOf(2),
        SodDefect.NO_IDENTITY_ACCEPTED to listOf(2),
        SodDefect.VALID_UNTIL_SHIFTED to listOf(1, 3, 5, 7, 8),
        SodDefect.GRANTED_AT_EPOCH to listOf(1),
        SodDefect.IDENTITY_ID_IS_PRIMARY to listOf(1),
        SodDefect.DETECTED_AT_EPOCH to listOf(5, 6),
        SodDefect.CONDITION_IGNORES_STATE to listOf(2),
        SodDefect.CONDITION_IGNORES_EVER_ACTIVE to listOf(2),
        SodDefect.CONDITION_IGNORES_KIND to listOf(2),
        SodDefect.SELF_UNCHECKED to listOf(2),
        SodDefect.SELF_BY_IDENTITY_ONLY to listOf(2),
        SodDefect.SELF_BEFORE_CONDITION to listOf(2),
        SodDefect.SELF_AFTER_INPUT to listOf(2),
        SodDefect.JUSTIFICATION_EMPTY_ACCEPTED to listOf(3),
        SodDefect.JUSTIFICATION_NO_MAXIMUM to listOf(3),
        SodDefect.JUSTIFICATION_MAXIMUM_TOO_SHORT to listOf(3),
        SodDefect.JUSTIFICATION_DROPPED to listOf(1, 3),
        SodDefect.UNTIL_EQUALS_NOW_ACCEPTED to listOf(3),
        SodDefect.UNTIL_BEFORE_NOW_ACCEPTED to listOf(3),
        SodDefect.DURATION_UNCHECKED to listOf(3),
        SodDefect.DURATION_LIMIT_EXCLUSIVE to listOf(3),
        SodDefect.RULE_UNKNOWN_ACCEPTED to listOf(2, 3),
        SodDefect.RULE_IGNORES_PACKAGE to listOf(3),
        SodDefect.RULE_INACTIVE_ACCEPTED to listOf(3),
        SodDefect.IDENTITY_UNKNOWN_ACCEPTED to listOf(3),
        SodDefect.IDENTITY_LEFT_ACCEPTED to listOf(3),
        SodDefect.FOREIGN_TENANT_ACCEPTED to listOf(3),
        SodDefect.IDENTITY_IDS_ONLY_NAMED to listOf(1, 4, 5),
        SodDefect.PERSON_ID_IS_IDENTITY to listOf(1),
        SodDefect.STATE_NOT_ACTIVE to listOf(1, 2, 5, 6, 7, 8, 9),
        SodDefect.GRANTED_BY_UNSTAMPED to listOf(1, 6),
        SodDefect.CONFLICTS_UNCHECKED to listOf(5),
        SodDefect.CONFLICT_ONE_ROLE to listOf(5),
        SodDefect.CONFLICT_ACROSS_PERSONS to listOf(1, 4, 5, 8),
        SodDefect.CONFLICT_CLOSED_INTERVALS to listOf(5),
        SodDefect.CONFLICT_COUNTS_ENDED to listOf(5),
        SodDefect.CONFLICT_ENDS_INCLUSIVE to listOf(5),
        SodDefect.CONFLICT_ONLY_PERSON_IDENTITY to listOf(5),
        SodDefect.CONFLICT_STAYS_AFTER_END to listOf(5),
        SodDefect.CONFLICT_ROLE_IDS_EMPTY to listOf(5, 6),
        SodDefect.CAUSE_REF_IS_PACKAGE to listOf(5, 6),
        SodDefect.EXCEPTIONS_ALL to listOf(1, 3, 5),
        SodDefect.EXCEPTIONS_IGNORE_RULE to listOf(5),
        SodDefect.EXCEPTIONS_IGNORE_PACKAGE to listOf(5),
        SodDefect.EXCEPTIONS_IGNORE_IDENTITIES to listOf(1, 3, 5),
        SodDefect.EXCEPTIONS_NONE to listOf(1, 4, 5, 6, 8),
        SodDefect.CONFLICTS_FOREIGN_TENANT to listOf(5),
        SodDefect.CONFLICTS_UNSORTED to listOf(5),
        SodDefect.CONFLICTS_SIGNED_ORDER to listOf(5),
    ).mapValues { (_, n) -> numbers("SOD-SC", *n.toIntArray()) }

    /** `access-report`. */
    val reports: Map<ReportDefect, Set<String>> = mapOf(
        ReportDefect.GRANT_VALIDITY_DROPPED to listOf(10),
        ReportDefect.ROLE_BEFORE_ACCESS to listOf(6, 9),
        ReportDefect.EXPIRED_GRANT_SHOWN to listOf(10),
        ReportDefect.REPORT_REMOVES_EXPIRED_RELATION to listOf(10),
        ReportDefect.PREEXISTING_MISSING to listOf(9),
        ReportDefect.PREEXISTING_HAS_VERSION to listOf(9),
        ReportDefect.REPORT_EXCEPTIONS_MISSING to listOf(9),
        ReportDefect.REPORT_EXCEPTIONS_AT_EXPIRY to listOf(9),
        ReportDefect.BY_IDENTITY_UNCHECKED to listOf(4),
        ReportDefect.BY_ROLE_UNCHECKED to listOf(4),
        ReportDefect.BY_OFFER_UNCHECKED to listOf(4),
        ReportDefect.EXPORT_UNCHECKED to listOf(4),
        ReportDefect.BY_IDENTITY_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        ReportDefect.BY_ROLE_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        ReportDefect.BY_OFFER_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        ReportDefect.EXPORT_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        ReportDefect.BY_IDENTITY_UNKNOWN_EMPTY to listOf(4),
        ReportDefect.BY_ROLE_UNKNOWN_EMPTY to listOf(4),
        ReportDefect.BY_OFFER_UNKNOWN_EMPTY to listOf(4),
        ReportDefect.EXPORT_UNKNOWN_EMPTY to listOf(4),
        ReportDefect.FOREIGN_TENANT to listOf(4),
        ReportDefect.IDENTITY_ONLY_ROLES to listOf(1, 2, 6, 8, 9),
        ReportDefect.IDENTITY_ONLY_ACCESS to listOf(1, 2, 3, 6, 8, 9),
        ReportDefect.IDENTITY_ALL to listOf(1, 2, 3, 6),
        ReportDefect.ROLE_ALL_ROLES to listOf(2, 3, 8, 9),
        ReportDefect.OFFER_ALL_GRANTS to listOf(2),
        ReportDefect.ENDED_SHOWN to listOf(3, 5),
        ReportDefect.EXPIRED_SHOWN to listOf(3),
        ReportDefect.EXPIRED_AT_BOUNDARY_SHOWN to listOf(3),
        ReportDefect.SCHEDULED_AS_ACTIVE to listOf(3),
        ReportDefect.PLANNED_AS_ACTIVE to listOf(3),
        ReportDefect.TARGET_ID_MISSING to listOf(1, 3),
        ReportDefect.RELATION_TYPE_MISSING to listOf(1, 2, 3, 6, 7, 10),
        ReportDefect.VALID_FROM_DROPPED to listOf(1, 3),
        ReportDefect.ASSIGNMENT_ID_IS_ROLE_ID to listOf(1, 6, 8),
        ReportDefect.ROLE_NAME_MISSING to listOf(1),
        ReportDefect.ORDER_WITHOUT_ASSIGNMENT_ID to listOf(6),
        ReportDefect.OFFER_NAME_MISSING to listOf(1, 2),
        ReportDefect.OFFER_ID_MISSING to listOf(1, 2, 6),
        ReportDefect.IDENTITY_KIND_PERSON to listOf(1),
        ReportDefect.ORIGIN_NOT_DIRECT to listOf(1),
        ReportDefect.VALID_TO_DROPPED to listOf(3),
        ReportDefect.VERSION_CONSTANT to listOf(8),
        ReportDefect.GRANT_VERSION_ZERO to listOf(8),
        ReportDefect.READ_BUMPS_VERSION to listOf(1, 5, 6, 7, 8, 9),
        ReportDefect.EXPORT_NO_FIELD_ACCEPTED to listOf(7),
        ReportDefect.EXPORT_TWO_FIELDS_ACCEPTED to listOf(7),
        ReportDefect.EXPORT_TENANT_WRONG to listOf(7),
        ReportDefect.EXPORT_GENERATED_AT_WRONG to listOf(7),
        ReportDefect.EXPORT_FILTER_DROPPED to listOf(7),
        ReportDefect.EXPORT_WITHOUT_ACCESS to listOf(6, 7, 9),
    ).mapValues { (_, n) -> numbers("RPT-SC", *n.toIntArray()) }

    /** Die `commandId` von `deputy` (`DEP-SC-09`): jede Verletzung färbt allein dieses Szenario. */
    val deputyCommands: Map<CommandDefect, Set<String>> = CommandDefect.entries.associateWith { numbers("DEP-SC", 9) }

    /**
     * Die `commandId` von `sod-exception` (`SOD-SC-04`). Die Geltung je Operation färbt nichts: der Port hat eine
     * schreibende Operation, der Teil-Vermerk des Szenarios nennt es.
     */
    val sodCommands: Map<CommandDefect, Set<String>> = CommandDefect.entries.associateWith {
        if (it == CommandDefect.SHARED_BETWEEN_OPERATIONS) emptySet() else numbers("SOD-SC", 4)
    }

    /** Die Seiten von `deputy` (`DEP-SC-08`) einschließlich Berechtigung vor `limit`. */
    val deputyPages: Map<PageDefect, Set<String>> = PageDefect.entries.associateWith { numbers("DEP-SC", 8) }

    /**
     * Die Seiten von `sod-exception`: `limit` und Cursor; die Ordnung färbt `SodDefect`. `LIMIT_AFTER_EXISTENCE` fehlt:
     * Ein fremder Mandant ist hier eine leere Seite, ohne Abweisung, die der Prüfung vorausginge.
     */
    val sodPages: Map<PageDefect, Set<String>> = listOf(
        PageDefect.LIMIT_IGNORED, PageDefect.CURSOR_AT_LIMIT, PageDefect.NO_CURSOR, PageDefect.DEFAULT_UNBOUNDED,
        PageDefect.ZERO_ACCEPTED, PageDefect.NEGATIVE_ACCEPTED, PageDefect.ABOVE_MAX_ACCEPTED,
        PageDefect.MAX_REJECTED, PageDefect.ONE_REJECTED, PageDefect.LIMIT_BEFORE_PERMISSION,
    ).associateWith { numbers("SOD-SC", 5) }

    /** Die Seiten von `access-report` (`RPT-SC-06`); `limit` und Berechtigung stehen in `RPT-SC-04`. */
    val reportPages: Map<PageDefect, Set<String>> = PageDefect.entries.associateWith {
        when (it) {
            PageDefect.NO_CURSOR -> numbers("RPT-SC", 6, 7)
            PageDefect.UNSORTED, PageDefect.SIGNED_ORDER -> numbers("RPT-SC", 6, 9)
            PageDefect.ZERO_ACCEPTED -> numbers("RPT-SC", 4, 6)
            PageDefect.LIMIT_BEFORE_PERMISSION, PageDefect.LIMIT_AFTER_EXISTENCE -> numbers("RPT-SC", 4)
            else -> numbers("RPT-SC", 6)
        }
    }
}
