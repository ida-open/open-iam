package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.iam.testing.memory.AssignmentDefect
import io.github.pt9912.openiam.iam.testing.memory.ChangeDefect
import io.github.pt9912.openiam.iam.testing.memory.GrantDefect
import io.github.pt9912.openiam.iam.testing.memory.OfferRuleDefect
import io.github.pt9912.openiam.iam.testing.memory.RoleRuleDefect

/**
 * Welche Szenarien der Ports von Zugriff und Rollen je Verletzung des Doubles rot werden müssen. Die Nummern des
 * Änderungsvorschlags teilen `role-catalog` und `access-offer`; ein Szenario, das eine Verletzung nur durch seinen
 * Aufbau färbt, steht mit seiner Nummer dabei.
 */
internal object AccessCatalog {
    private fun numbers(prefix: String, vararg n: Int): Set<String> = n.map { "%s-%02d".format(prefix, it) }.toSet()

    private val shared: Map<ChangeDefect, List<Int>> = mapOf(
        ChangeDefect.PROPOSE_UNCHECKED to listOf(4, 7),
        ChangeDefect.DECIDE_UNCHECKED to listOf(4),
        ChangeDefect.WITHDRAW_UNCHECKED to listOf(4),
        ChangeDefect.GET_UNCHECKED to listOf(4),
        ChangeDefect.LIST_LIMIT_BEFORE_PERMISSION to listOf(8),
        ChangeDefect.LIST_LIMIT_AFTER_EXISTENCE to listOf(8),
        ChangeDefect.LIST_UNCHECKED to listOf(4, 8),
        ChangeDefect.EXISTENCE_BEFORE_PERMISSION to listOf(4),
        ChangeDefect.PROPOSE_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        ChangeDefect.WITHDRAW_EXISTENCE_BEFORE_PERMISSION to listOf(4, 7),
        ChangeDefect.DECIDE_FOUR_EYES_BEFORE_STATE to listOf(5),
        ChangeDefect.LIST_SIGNED_ORDER to listOf(8),
        ChangeDefect.DECIDE_EXISTENCE_BEFORE_PERMISSION to listOf(4, 7),
        ChangeDefect.CREATE_APPLIED_AT_PROPOSAL to listOf(1, 2, 5),
        ChangeDefect.UPDATE_APPLIED_AT_PROPOSAL to listOf(1, 2, 6, 7),
        ChangeDefect.DELETE_APPLIED_AT_PROPOSAL to listOf(1),
        ChangeDefect.REJECT_APPLIES to listOf(2, 6),
        ChangeDefect.APPROVE_KEEPS_OLD_DEFINITION to listOf(2),
        ChangeDefect.APPROVE_KEEPS_DELETED to listOf(2),
        ChangeDefect.UPDATE_KEEPS_VERSION to listOf(2),
        ChangeDefect.APPROVE_REASSIGNS_ID to listOf(2),
        ChangeDefect.DECISION_UNSTAMPED to listOf(2),
        ChangeDefect.REQUESTED_BY_IS_DECIDER to listOf(2),
        ChangeDefect.FOUR_EYES_UNCHECKED to listOf(3),
        ChangeDefect.SAME_PERSON_MAY_APPROVE to listOf(3),
        ChangeDefect.NO_IDENTITY_REQUIRED to listOf(3),
        ChangeDefect.FOUR_EYES_ON_REJECT to listOf(3),
        ChangeDefect.WITHDRAW_BY_ANYONE to listOf(5, 7),
        ChangeDefect.APPROVE_IGNORES_STATE to listOf(5),
        ChangeDefect.REJECT_IGNORES_STATE to listOf(5),
        ChangeDefect.WITHDRAW_IGNORES_STATE to listOf(5),
        ChangeDefect.PENDING_UNLIMITED to listOf(6),
        ChangeDefect.PENDING_BLOCKS_ONLY_UPDATE to listOf(6),
        ChangeDefect.PENDING_STAYS_AFTER_WITHDRAW to listOf(6),
        ChangeDefect.PENDING_BLOCKS_CREATE to listOf(6, 9, 10),
        ChangeDefect.DECIDE_VERSION_UNCHECKED to listOf(7),
        ChangeDefect.DECIDE_VERSION_AFTER_STATE to listOf(7),
        ChangeDefect.DECIDE_VERSION_AFTER_FOUR_EYES to listOf(7),
        ChangeDefect.DECIDE_UNKNOWN_AS_DENIED to listOf(7),
        ChangeDefect.DECIDE_UNKNOWN_WITHOUT_READ_NOT_FOUND to listOf(7),
        ChangeDefect.UPDATE_VERSION_UNCHECKED to listOf(7),
        ChangeDefect.DELETE_VERSION_UNCHECKED to listOf(7),
        ChangeDefect.WITHDRAW_VERSION_UNCHECKED to listOf(7),
        ChangeDefect.LIST_UNSORTED to listOf(8),
        ChangeDefect.LIST_LIMIT_IGNORED to listOf(8),
        ChangeDefect.LIST_CURSOR_AT_LIMIT to listOf(8),
        ChangeDefect.LIST_NO_CURSOR to listOf(8),
        ChangeDefect.LIST_FOREIGN_TENANT to listOf(8),
        ChangeDefect.GET_FOREIGN_TENANT to listOf(8),
        ChangeDefect.COMMAND_NOT_REPLAYED to listOf(9),
        ChangeDefect.COMMAND_CONFLICT_UNCHECKED to listOf(9),
        ChangeDefect.COMMAND_SHARED_BETWEEN_PRINCIPALS to listOf(9),
        ChangeDefect.COMMAND_SHARED_BETWEEN_OPERATIONS to listOf(9),
        ChangeDefect.PENDING_STAYS_AFTER_REJECT to listOf(6),
        ChangeDefect.PENDING_STAYS_AFTER_APPLY to listOf(6, 7),
        ChangeDefect.COMMAND_EMPTY_ACCEPTED to listOf(9),
        ChangeDefect.COMMAND_ANY_CHARACTERS to listOf(9),
        ChangeDefect.COMMAND_NO_MAXIMUM to listOf(9),
        ChangeDefect.COMMAND_MAXIMUM_TOO_SHORT to listOf(9),
        ChangeDefect.DECIDE_REPLAY_RECHECKS_STATE to listOf(9),
        ChangeDefect.WITHDRAW_OTHER_WRONG_CODE to listOf(5, 7),
        ChangeDefect.WITHDRAW_BY_SAME_PERSON to listOf(5),
        ChangeDefect.WITHDRAW_STATE_BEFORE_AUTHOR to listOf(5, 7),
        ChangeDefect.WITHDRAW_VERSION_BEFORE_AUTHOR to listOf(7),
        ChangeDefect.WITHDRAW_STATE_BEFORE_VERSION to listOf(7),
        ChangeDefect.WITHDRAW_UNKNOWN_AS_DENIED to listOf(7),
        ChangeDefect.WITHDRAW_UNKNOWN_WITHOUT_READ_NOT_FOUND to listOf(7),
        ChangeDefect.WITHDRAW_AUTHOR_IGNORES_ISSUER to listOf(5),
        ChangeDefect.WITHDRAW_VERSION_WRONG_CODE to listOf(7),
        ChangeDefect.PROPOSE_VERSION_WRONG_CODE to listOf(7),
        ChangeDefect.PROPOSE_VERSION_BEFORE_PERMISSION to listOf(7),
        ChangeDefect.PROPOSE_PENDING_BEFORE_VERSION to listOf(7),
        ChangeDefect.PROPOSE_DEFINITION_BEFORE_VERSION to listOf(7),
        ChangeDefect.PROPOSE_UNKNOWN_AS_VERSION_CONFLICT to listOf(7),
        ChangeDefect.BASE_VERSION_ZERO to listOf(1, 7),
        ChangeDefect.BASE_VERSION_FIXED_ONE to listOf(7),
        ChangeDefect.CREATE_CARRIES_BASE_VERSION to listOf(1),
        ChangeDefect.LIMIT_DEFAULT_UNBOUNDED to listOf(8),
        ChangeDefect.LIMIT_ZERO_ACCEPTED to listOf(8),
        ChangeDefect.LIMIT_NEGATIVE_ACCEPTED to listOf(8),
        ChangeDefect.LIMIT_ABOVE_MAX_ACCEPTED to listOf(8),
        ChangeDefect.LIMIT_MAX_REJECTED to listOf(8),
        ChangeDefect.LIMIT_ONE_REJECTED to listOf(8),
    )

    /** Die Form des Vorschlags ist ein eigenes Szenario: `ROL-SC-13` bei Rollen, `OFR-SC-12` bei Angeboten. */
    private val forms = setOf(
        ChangeDefect.FORM_AFTER_PERMISSION, ChangeDefect.FORM_CREATE_ID_IGNORED,
        ChangeDefect.FORM_CREATE_VERSION_IGNORED, ChangeDefect.FORM_ID_MISSING_ACCEPTED,
        ChangeDefect.FORM_VERSION_MISSING_ACCEPTED, ChangeDefect.FORM_PROPOSAL_MISSING_ACCEPTED,
        ChangeDefect.FORM_DELETE_PROPOSAL_IGNORED,
    )

    private val evidenceRules = setOf(
        ChangeDefect.REJECT_APPLIES, ChangeDefect.COMMAND_NOT_REPLAYED, ChangeDefect.DECIDE_REPLAY_RECHECKS_STATE,
        ChangeDefect.UPDATE_APPLIED_AT_PROPOSAL, ChangeDefect.UPDATE_KEEPS_VERSION,
    )

    /** Der Änderungsvorschlag von `role-catalog`; ein offener CREATE-Vorschlag steht in 11 für die dritte Person. */
    val roleChanges: Map<ChangeDefect, Set<String>> = shared.mapValues { (defect, n) ->
        val extra = when (defect) {
            ChangeDefect.PENDING_BLOCKS_CREATE -> listOf(11)
            ChangeDefect.APPROVE_KEEPS_OLD_DEFINITION,
            ChangeDefect.REQUESTED_BY_IS_DECIDER,
            ChangeDefect.PENDING_STAYS_AFTER_APPLY,
            in evidenceRules -> listOf(15)
            else -> emptyList()
        }
        numbers("ROL-SC", *(n + extra).toIntArray())
    } + forms.associateWith { numbers("ROL-SC", 13) }

    /** Der Änderungsvorschlag von `access-offer`; die Löschung eines Angebots steht auch in 11 (eigener Zugriff). */
    val offerChanges: Map<ChangeDefect, Set<String>> = shared.mapValues { (defect, n) ->
        val extra = when (defect) {
            ChangeDefect.DELETE_APPLIED_AT_PROPOSAL -> listOf(11)
            in evidenceRules -> listOf(13)
            else -> emptyList()
        }
        numbers("OFR-SC", *(n + extra).toIntArray())
    } + forms.associateWith { numbers("OFR-SC", 12) }

    private val ownerRules = setOf(
        RoleRuleDefect.OWNER_PERSON_UNCHECKED, RoleRuleDefect.OWNER_PERSON_COMPARED_BY_PRINCIPAL,
        RoleRuleDefect.OWNER_NEEDS_NO_IDENTITY, RoleRuleDefect.APPROVE_OWNER_PERSON_UNCHECKED,
        RoleRuleDefect.APPROVE_OWNER_COMPARED_BY_PRINCIPAL,
    )
    private val changeRules = setOf(
        RoleRuleDefect.CHANGE_STALE, RoleRuleDefect.CHANGE_UNKNOWN_AS_DENIED, RoleRuleDefect.CHANGE_DENIED_WHEN_CLOSED,
        RoleRuleDefect.CHANGE_UNCHECKED, RoleRuleDefect.CHANGE_ANY_ROLE_PERMISSION,
        RoleRuleDefect.CHANGE_EXISTENCE_BEFORE_PERMISSION,
    )
    private val ownRoleRules = RoleRuleDefect.entries.filter { it.name.startsWith("OWN_ROLE") }.toSet()

    /** Die Definition einer Rolle (10), die dritte Person unter `owners` (11), `change` (12), die eigene Rolle (14). */
    val roleRules: Map<RoleRuleDefect, Set<String>> = RoleRuleDefect.entries.associateWith {
        when (it) {
            in ownerRules -> numbers("ROL-SC", 11)
            in changeRules -> numbers("ROL-SC", 12)
            in ownRoleRules -> numbers("ROL-SC", 14)
            else -> numbers("ROL-SC", 10)
        }
    }

    private val ownGrantRules = OfferRuleDefect.entries.filter { it.name.startsWith("OWN_GRANT") }.toSet()

    /** Die Definition eines Angebots (10) und der eigene Zugriff des Freigebenden (11). */
    val offerRules: Map<OfferRuleDefect, Set<String>> = OfferRuleDefect.entries.associateWith {
        if (it in ownGrantRules) numbers("OFR-SC", 11) else numbers("OFR-SC", 10)
    }

    /** `role-assignment`: Die Verletzungen, die mehr als ein Szenario färben, tragen ihren Aufbau in der Zeile. */
    val assignments: Map<AssignmentDefect, Set<String>> = mapOf(
        AssignmentDefect.ASSIGN_UNCHECKED to listOf(4),
        AssignmentDefect.REVOKE_UNCHECKED to listOf(4),
        AssignmentDefect.LIST_UNCHECKED to listOf(4, 7),
        AssignmentDefect.VALIDATES_BEFORE_PERMISSION to listOf(2, 4),
        AssignmentDefect.ALLOWS_APPROVAL_REQUIRED to listOf(2),
        AssignmentDefect.IGNORES_IDENTITY_KIND to listOf(2),
        AssignmentDefect.ALLOWS_EXISTING to listOf(2),
        AssignmentDefect.REJECTS_AFTER_ENDED to listOf(1, 2),
        AssignmentDefect.ALLOWS_SELF to listOf(2),
        AssignmentDefect.SELF_BY_IDENTITY_ONLY to listOf(2),
        AssignmentDefect.SELF_AFTER_APPROVAL_CHECK to listOf(2),
        AssignmentDefect.IGNORES_UNASSIGNABLE to listOf(2),
        AssignmentDefect.UNKNOWN_ROLE_ACCEPTED to listOf(2),
        AssignmentDefect.UNKNOWN_IDENTITY_ACCEPTED to listOf(2),
        AssignmentDefect.TO_EQUALS_FROM_ACCEPTED to listOf(2),
        AssignmentDefect.TO_NOT_AFTER_NOW_ACCEPTED to listOf(2),
        AssignmentDefect.TO_BEFORE_FROM_ACCEPTED to listOf(2),
        AssignmentDefect.DURATION_UNCHECKED to listOf(2),
        AssignmentDefect.DURATION_OPEN_END_ACCEPTED to listOf(2),
        AssignmentDefect.DURATION_LIMIT_EXCLUSIVE to listOf(2),
        AssignmentDefect.DURATION_FROM_NOW to listOf(2),
        AssignmentDefect.STATE_ALWAYS_ACTIVE to listOf(1, 8),
        AssignmentDefect.STATE_IGNORES_EVER_ACTIVE to listOf(1),
        AssignmentDefect.VALID_FROM_NOT_NOW to listOf(1),
        AssignmentDefect.ORIGIN_NOT_DIRECT to listOf(1),
        AssignmentDefect.ORIGIN_WITHOUT_PRINCIPAL to listOf(1),
        AssignmentDefect.REVOKE_UNCHECKED_STATE to listOf(5),
        AssignmentDefect.REVOKE_WRONG_REASON to listOf(3),
        AssignmentDefect.REVOKE_KEEPS_STATE to listOf(1, 2, 3, 4, 5, 6, 7),
        AssignmentDefect.REVOKE_ALL_OF_IDENTITY to listOf(3, 6, 7),
        AssignmentDefect.REVOKE_ALL_OF_ROLE to listOf(3),
        AssignmentDefect.REVOKE_VERSION_UNCHECKED to listOf(5),
        AssignmentDefect.REVOKE_KEEPS_VERSION to listOf(3),
        AssignmentDefect.REVOKE_FOREIGN_ASSIGNMENT to listOf(5),
        AssignmentDefect.REVOKE_ONLY_ACTIVE to listOf(3),
        AssignmentDefect.LIST_UNSORTED to listOf(7),
        AssignmentDefect.LIST_SIGNED_ORDER to listOf(7),
        AssignmentDefect.REVOKE_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        AssignmentDefect.LIST_EXISTENCE_BEFORE_PERMISSION to listOf(4, 7),
        AssignmentDefect.LIST_LIMIT_IGNORED to listOf(7),
        AssignmentDefect.LIST_CURSOR_AT_LIMIT to listOf(7),
        AssignmentDefect.LIST_ALL_IDENTITIES to listOf(2, 3, 5, 7),
        AssignmentDefect.LIST_FOREIGN_TENANT to listOf(7),
        AssignmentDefect.COMMAND_NOT_REPLAYED to listOf(6),
        AssignmentDefect.COMMAND_CONFLICT_UNCHECKED to listOf(6),
        AssignmentDefect.COMMAND_SHARED_BETWEEN_PRINCIPALS to listOf(6),
        AssignmentDefect.COMMAND_SHARED_BETWEEN_OPERATIONS to listOf(6),
        AssignmentDefect.ALLOWS_EXISTING_SCHEDULED to listOf(2),
        AssignmentDefect.UNKNOWN_ROLE_NOT_FOUND_WITHOUT_READ to listOf(2),
        AssignmentDefect.UNKNOWN_ROLE_DENIED_WITH_READ to listOf(2),
        AssignmentDefect.UNKNOWN_IDENTITY_NOT_FOUND_WITHOUT_READ to listOf(2),
        AssignmentDefect.UNKNOWN_IDENTITY_DENIED_WITH_READ to listOf(2),
        AssignmentDefect.UNKNOWN_ROLE_CHECKED_FIRST to listOf(2),
        AssignmentDefect.FOREIGN_TENANT_IDENTITY_ACCEPTED to listOf(2),
        AssignmentDefect.LIST_INCLUDES_ENDED to listOf(3, 7),
        AssignmentDefect.LIST_ONLY_ACTIVE to listOf(7),
        AssignmentDefect.LIST_UNKNOWN_IDENTITY_EMPTY to listOf(7),
        AssignmentDefect.LIST_UNKNOWN_DENIED_WITH_READ to listOf(7),
        AssignmentDefect.LIST_KNOWN_WITHOUT_ASSIGNMENT_NOT_FOUND to listOf(2, 7),
        AssignmentDefect.LIST_LIMIT_BEFORE_PERMISSION to listOf(7),
        AssignmentDefect.LIST_LIMIT_AFTER_EXISTENCE to listOf(7),
        AssignmentDefect.LIMIT_DEFAULT_UNBOUNDED to listOf(7),
        AssignmentDefect.LIMIT_ZERO_ACCEPTED to listOf(7),
        AssignmentDefect.LIMIT_NEGATIVE_ACCEPTED to listOf(7),
        AssignmentDefect.LIMIT_ABOVE_MAX_ACCEPTED to listOf(7),
        AssignmentDefect.LIMIT_MAX_REJECTED to listOf(7),
        AssignmentDefect.LIMIT_ONE_REJECTED to listOf(7),
        AssignmentDefect.VERSION_STARTS_AT_ZERO to listOf(1, 8),
        AssignmentDefect.VERSION_SCHEDULED_STARTS_AT_ZERO to listOf(1, 8),
        AssignmentDefect.REVOKE_STEPS_BY_TWO to listOf(3),
        AssignmentDefect.CAUSES_ORIGIN_NOT_COMMAND to listOf(1),
        AssignmentDefect.CAUSES_ACTOR_WITHOUT_IDENTITY to listOf(1),
        AssignmentDefect.CAUSES_ACTOR_NOT_CALLER to listOf(1),
    ).mapValues { (_, n) -> numbers("ASG-SC", *n.toIntArray()) }

    /** `access-grant`. */
    val grants: Map<GrantDefect, Set<String>> = mapOf(
        GrantDefect.UNCHECKED_PERMISSION to listOf(3, 4),
        GrantDefect.PERMISSION_IGNORES_SOURCE to listOf(3),
        GrantDefect.PERMISSION_IGNORES_RELATION to listOf(3),
        GrantDefect.PERMISSION_IGNORES_TARGET to listOf(3),
        GrantDefect.FOREIGN_GRANT_VISIBLE to listOf(2),
        GrantDefect.FOREIGN_GRANT_REVEALED to listOf(2),
        GrantDefect.FOREIGN_GRANT_TEXT to listOf(2),
        GrantDefect.DENIED_SCOPED_GRANT_REMOVES_RELATION to listOf(3),
        GrantDefect.DENIED_SCOPED_GRANT_WRITES_OUTBOX to listOf(3),
        GrantDefect.VERSION_UNCHECKED to listOf(4),
        GrantDefect.VERSION_CONFLICT_ONLY_BELOW to listOf(4),
        GrantDefect.VERSION_BEFORE_PERMISSION to listOf(4, 5),
        GrantDefect.ALLOWS_ENDED to listOf(2),
        GrantDefect.ONLY_ACTIVE to listOf(1),
        GrantDefect.UNKNOWN_ACCEPTED to listOf(2),
        GrantDefect.WRONG_REASON to listOf(1, 2, 6),
        GrantDefect.KEEPS_STATE to listOf(1, 2, 3, 5, 6),
        GrantDefect.KEEPS_VERSION to listOf(1, 2, 4, 6),
        GrantDefect.ALL_OF_IDENTITY to listOf(1),
        GrantDefect.ALL_OF_RELATION to listOf(1),
        GrantDefect.ALL_OF_TARGET to listOf(1),
        GrantDefect.COMMAND_NOT_REPLAYED to listOf(5),
        GrantDefect.COMMAND_CONFLICT_UNCHECKED to listOf(5),
        GrantDefect.COMMAND_SHARED_BETWEEN_PRINCIPALS to listOf(5),
        GrantDefect.VERSION_STEP_TWO to listOf(1, 2, 4, 6),
    ).mapValues { (_, n) -> numbers("GRT-SC", *n.toIntArray()) }
}
