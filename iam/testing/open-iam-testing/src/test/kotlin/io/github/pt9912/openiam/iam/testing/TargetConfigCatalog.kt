package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.iam.testing.memory.CommandDefect
import io.github.pt9912.openiam.iam.testing.memory.PageDefect
import io.github.pt9912.openiam.iam.testing.memory.TargetConfigDefect

/**
 * Welche Szenarien von `target-mapping` (`MAP-SC`) und `target-adoption` (`ADP-SC`) je Verletzung des Doubles rot
 * werden müssen; die Menge ist gleich, nicht Teilmenge. Eine Verletzung färbt mehr als ihr Szenario, wo andere
 * Szenarien ihre Wirkung im Aufbau brauchen (Freigabe, Neuableitung, Vorlegen). Eine Verletzung des Inhalts der
 * Erstübernahme oder des Ausschaltens trifft allein `target-adoption`: [mappingNotApplicable].
 */
internal object TargetConfigCatalog {
    private fun map(vararg rows: Pair<TargetConfigDefect, List<Int>>) =
        rows.associate { (defect, n) -> defect to GovernanceCatalog.numbers("MAP-SC", *n.toIntArray()) }

    private fun adoption(vararg rows: Pair<TargetConfigDefect, List<Int>>) =
        rows.associate { (defect, n) -> defect to GovernanceCatalog.numbers("ADP-SC", *n.toIntArray()) }

    /** Die Verletzungen, die `target-mapping` nicht trifft: sie betreffen Inhalt, `releasedFields` und Ausschalten. */
    val mappingNotApplicable: Set<TargetConfigDefect> = setOf(
        TargetConfigDefect.DISABLE_FOREIGN_TENANT,
        TargetConfigDefect.DISABLE_NEEDS_IDENTITY,
        TargetConfigDefect.CONTENT_UNCHECKED,
        TargetConfigDefect.CONTENT_AFTER_VERSION,
        TargetConfigDefect.CONTENT_AFTER_PENDING,
        TargetConfigDefect.ADOPT_RELEASED_FIELDS_NOT_EMPTY,
        TargetConfigDefect.DISABLE_UNCHECKED,
        TargetConfigDefect.DISABLE_ALLOWS_APPROVE_PERMISSION,
        TargetConfigDefect.DISABLE_KEEPS_ENABLED,
        TargetConfigDefect.DISABLE_KEEPS_VERSION,
        TargetConfigDefect.DISABLE_BUMPS_WHEN_OFF,
        TargetConfigDefect.DISABLE_KEEPS_PENDING,
        TargetConfigDefect.DISABLE_EXPIRES_MAPPING,
        TargetConfigDefect.DISABLE_KEEPS_DERIVATION,
        TargetConfigDefect.DISABLE_SUPERSEDES_MAPPING,
        TargetConfigDefect.DISABLE_EXISTENCE_BEFORE_PERMISSION,
    )

    val mapping: Map<TargetConfigDefect, Set<String>> = map(
        TargetConfigDefect.PROPOSE_UNCHECKED to listOf(4, 7, 8),
        TargetConfigDefect.PROPOSE_EXISTENCE_BEFORE_PERMISSION to listOf(4, 7),
        TargetConfigDefect.OTHER_KIND_PERMISSION_ACCEPTED to listOf(4),
        TargetConfigDefect.TENANT_IGNORED to listOf(4),
        TargetConfigDefect.REJECT_FOREIGN_TENANT to listOf(4),
        TargetConfigDefect.WITHDRAW_FOREIGN_TENANT to listOf(4),
        TargetConfigDefect.RESUME_FOREIGN_TENANT to listOf(4),
        TargetConfigDefect.APPROVE_CONDITION_BEFORE_PERMISSION to listOf(4, 7),
        TargetConfigDefect.REJECT_CONDITION_BEFORE_PERMISSION to listOf(4, 7),
        TargetConfigDefect.FOUR_EYES_BY_PERSON_LABEL to listOf(3),
        TargetConfigDefect.PROPOSE_NEEDS_IDENTITY to listOf(3),
        TargetConfigDefect.WITHDRAW_NEEDS_IDENTITY to listOf(3),
        TargetConfigDefect.VERSION_UNCHECKED to listOf(6, 7),
        TargetConfigDefect.VERSION_AFTER_PENDING to listOf(6),
        TargetConfigDefect.PENDING_UNCHECKED to listOf(6),
        TargetConfigDefect.PENDING_PER_KIND to listOf(6),
        TargetConfigDefect.PROPOSE_APPLIES to listOf(1, 2, 3, 4, 5, 6, 8),
        TargetConfigDefect.BASE_VERSION_ZERO to listOf(2),
        TargetConfigDefect.APPROVE_UNCHECKED to listOf(4, 8),
        TargetConfigDefect.REJECT_UNCHECKED to listOf(4, 8),
        TargetConfigDefect.APPROVE_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.REJECT_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.APPROVE_VERSION_UNCHECKED to listOf(7),
        TargetConfigDefect.REJECT_VERSION_UNCHECKED to listOf(7),
        TargetConfigDefect.WITHDRAW_VERSION_UNCHECKED to listOf(7),
        TargetConfigDefect.DECIDE_STATE_BEFORE_VERSION to listOf(7),
        TargetConfigDefect.WITHDRAW_STATE_BEFORE_VERSION to listOf(7),
        TargetConfigDefect.WITHDRAW_IGNORES_STATE to listOf(5),
        TargetConfigDefect.CHANGE_OF_OTHER_KIND_FOUND to listOf(7),
        TargetConfigDefect.APPROVE_IGNORES_STATE to listOf(5, 7),
        TargetConfigDefect.REJECT_IGNORES_STATE to listOf(5),
        TargetConfigDefect.FOUR_EYES_UNCHECKED to listOf(3),
        TargetConfigDefect.FOUR_EYES_PRINCIPAL_ONLY to listOf(3),
        TargetConfigDefect.FOUR_EYES_BEFORE_STATE to listOf(5, 7),
        TargetConfigDefect.FOUR_EYES_BEFORE_CONDITION to listOf(3),
        TargetConfigDefect.CONDITION_BEFORE_VERSION to listOf(7),
        TargetConfigDefect.NO_IDENTITY_ACCEPTED to listOf(3),
        TargetConfigDefect.REJECT_NO_IDENTITY_ACCEPTED to listOf(3),
        TargetConfigDefect.CONDITION_IGNORES_KIND to listOf(3),
        TargetConfigDefect.CONDITION_IGNORES_STATE to listOf(3),
        TargetConfigDefect.CONDITION_IGNORES_EVER_ACTIVE to listOf(3),
        TargetConfigDefect.APPROVE_KEEPS_STAND to listOf(2, 3, 5, 6, 8, 9),
        TargetConfigDefect.APPROVE_VERSION_NOT_INCREMENTED to listOf(2, 3, 5, 6, 8, 9),
        TargetConfigDefect.REJECT_APPLIES to listOf(2, 5, 6, 8),
        TargetConfigDefect.APPROVE_CHANGES_OTHER_KIND to listOf(2),
        TargetConfigDefect.NO_DERIVATION to listOf(2, 4, 5, 8, 9),
        TargetConfigDefect.DERIVATION_OLDEST_RETURNED to listOf(2, 9),
        TargetConfigDefect.MAPPING_CONTENT_CHANGED to listOf(2),
        TargetConfigDefect.REQUESTED_AT_EPOCH to listOf(1),
        TargetConfigDefect.REQUESTED_BY_WITHOUT_IDENTITY to listOf(1, 3),
        TargetConfigDefect.DERIVATION_OF_OTHER_KIND to listOf(2, 9),
        TargetConfigDefect.DERIVATION_AT_REJECT to listOf(2),
        TargetConfigDefect.WITHDRAW_UNCHECKED to listOf(4, 8),
        TargetConfigDefect.WITHDRAW_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.WITHDRAW_BY_PERSON to listOf(5),
        TargetConfigDefect.WITHDRAW_ANY_PRINCIPAL to listOf(5),
        TargetConfigDefect.WITHDRAW_AUTHOR_BEFORE_STATE to listOf(5),
        TargetConfigDefect.WITHDRAW_AUTHOR_BEFORE_VERSION to listOf(5, 7),
        TargetConfigDefect.READ_UNCHECKED to listOf(4),
        TargetConfigDefect.READ_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.OPEN_CHANGE_UNCHECKED to listOf(4),
        TargetConfigDefect.OPEN_CHANGE_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.OPEN_CHANGE_OF_OTHER_KIND to listOf(1),
        TargetConfigDefect.DERIVATION_UNCHECKED to listOf(4),
        TargetConfigDefect.DERIVATION_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.DERIVATION_READ_PROPOSE_DENIED to listOf(4),
        TargetConfigDefect.RESUME_UNCHECKED to listOf(4),
        TargetConfigDefect.RESUME_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.RESUME_NEEDS_IDENTITY to listOf(9),
        TargetConfigDefect.RESUME_SUPERSEDED_ACCEPTED to listOf(9),
        TargetConfigDefect.RESUME_WITHOUT_FAILURES_ACCEPTED to listOf(9),
        TargetConfigDefect.RESUME_OF_OTHER_KIND_FOUND to listOf(9),
    )

    val adoption: Map<TargetConfigDefect, Set<String>> = adoption(
        TargetConfigDefect.PROPOSE_UNCHECKED to listOf(4, 7, 8, 11),
        TargetConfigDefect.PROPOSE_EXISTENCE_BEFORE_PERMISSION to listOf(4, 7),
        TargetConfigDefect.OTHER_KIND_PERMISSION_ACCEPTED to listOf(4),
        TargetConfigDefect.TENANT_IGNORED to listOf(4, 10),
        TargetConfigDefect.REJECT_FOREIGN_TENANT to listOf(4),
        TargetConfigDefect.WITHDRAW_FOREIGN_TENANT to listOf(4),
        TargetConfigDefect.RESUME_FOREIGN_TENANT to listOf(4),
        TargetConfigDefect.DISABLE_FOREIGN_TENANT to listOf(10),
        TargetConfigDefect.APPROVE_CONDITION_BEFORE_PERMISSION to listOf(4, 7),
        TargetConfigDefect.REJECT_CONDITION_BEFORE_PERMISSION to listOf(4, 7),
        TargetConfigDefect.FOUR_EYES_BY_PERSON_LABEL to listOf(3),
        TargetConfigDefect.PROPOSE_NEEDS_IDENTITY to listOf(3),
        TargetConfigDefect.WITHDRAW_NEEDS_IDENTITY to listOf(3),
        TargetConfigDefect.DISABLE_NEEDS_IDENTITY to listOf(10),
        TargetConfigDefect.CONTENT_UNCHECKED to listOf(11),
        TargetConfigDefect.CONTENT_AFTER_VERSION to listOf(11),
        TargetConfigDefect.CONTENT_AFTER_PENDING to listOf(11),
        TargetConfigDefect.VERSION_UNCHECKED to listOf(6, 7),
        TargetConfigDefect.VERSION_AFTER_PENDING to listOf(6),
        TargetConfigDefect.PENDING_UNCHECKED to listOf(6),
        TargetConfigDefect.PENDING_PER_KIND to listOf(6),
        TargetConfigDefect.PROPOSE_APPLIES to listOf(1, 2, 3, 4, 5, 6, 8, 10),
        TargetConfigDefect.BASE_VERSION_ZERO to listOf(2, 10),
        TargetConfigDefect.APPROVE_UNCHECKED to listOf(4, 8),
        TargetConfigDefect.REJECT_UNCHECKED to listOf(4, 8),
        TargetConfigDefect.APPROVE_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.REJECT_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.APPROVE_VERSION_UNCHECKED to listOf(7),
        TargetConfigDefect.REJECT_VERSION_UNCHECKED to listOf(7),
        TargetConfigDefect.WITHDRAW_VERSION_UNCHECKED to listOf(7),
        TargetConfigDefect.DECIDE_STATE_BEFORE_VERSION to listOf(7),
        TargetConfigDefect.WITHDRAW_STATE_BEFORE_VERSION to listOf(7),
        TargetConfigDefect.WITHDRAW_IGNORES_STATE to listOf(5),
        TargetConfigDefect.CHANGE_OF_OTHER_KIND_FOUND to listOf(7),
        TargetConfigDefect.APPROVE_IGNORES_STATE to listOf(5, 7, 10),
        TargetConfigDefect.REJECT_IGNORES_STATE to listOf(5),
        TargetConfigDefect.FOUR_EYES_UNCHECKED to listOf(3),
        TargetConfigDefect.FOUR_EYES_PRINCIPAL_ONLY to listOf(3),
        TargetConfigDefect.FOUR_EYES_BEFORE_STATE to listOf(5, 7),
        TargetConfigDefect.FOUR_EYES_BEFORE_CONDITION to listOf(3),
        TargetConfigDefect.CONDITION_BEFORE_VERSION to listOf(7),
        TargetConfigDefect.NO_IDENTITY_ACCEPTED to listOf(3),
        TargetConfigDefect.REJECT_NO_IDENTITY_ACCEPTED to listOf(3),
        TargetConfigDefect.CONDITION_IGNORES_KIND to listOf(3),
        TargetConfigDefect.CONDITION_IGNORES_STATE to listOf(3),
        TargetConfigDefect.CONDITION_IGNORES_EVER_ACTIVE to listOf(3),
        TargetConfigDefect.APPROVE_KEEPS_STAND to listOf(2, 3, 5, 6, 8, 9, 10),
        TargetConfigDefect.APPROVE_VERSION_NOT_INCREMENTED to listOf(2, 3, 5, 6, 8, 9, 10),
        TargetConfigDefect.REJECT_APPLIES to listOf(2, 5, 6, 8),
        TargetConfigDefect.APPROVE_CHANGES_OTHER_KIND to listOf(2, 10),
        TargetConfigDefect.NO_DERIVATION to listOf(2, 4, 5, 8, 9, 10),
        TargetConfigDefect.DERIVATION_OLDEST_RETURNED to listOf(2, 9),
        TargetConfigDefect.MAPPING_CONTENT_CHANGED to listOf(10),
        TargetConfigDefect.REQUESTED_AT_EPOCH to listOf(1),
        TargetConfigDefect.REQUESTED_BY_WITHOUT_IDENTITY to listOf(1, 3),
        TargetConfigDefect.ADOPT_RELEASED_FIELDS_NOT_EMPTY to listOf(1),
        TargetConfigDefect.DERIVATION_OF_OTHER_KIND to listOf(2, 9, 10),
        TargetConfigDefect.DERIVATION_AT_REJECT to listOf(2),
        TargetConfigDefect.WITHDRAW_UNCHECKED to listOf(4, 8),
        TargetConfigDefect.WITHDRAW_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.WITHDRAW_BY_PERSON to listOf(5),
        TargetConfigDefect.WITHDRAW_ANY_PRINCIPAL to listOf(5),
        TargetConfigDefect.WITHDRAW_AUTHOR_BEFORE_STATE to listOf(5),
        TargetConfigDefect.WITHDRAW_AUTHOR_BEFORE_VERSION to listOf(5, 7),
        TargetConfigDefect.READ_UNCHECKED to listOf(4),
        TargetConfigDefect.READ_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.OPEN_CHANGE_UNCHECKED to listOf(4),
        TargetConfigDefect.OPEN_CHANGE_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.OPEN_CHANGE_OF_OTHER_KIND to listOf(1),
        TargetConfigDefect.DERIVATION_UNCHECKED to listOf(4),
        TargetConfigDefect.DERIVATION_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.DERIVATION_READ_PROPOSE_DENIED to listOf(4),
        TargetConfigDefect.RESUME_UNCHECKED to listOf(4),
        TargetConfigDefect.RESUME_EXISTENCE_BEFORE_PERMISSION to listOf(4),
        TargetConfigDefect.RESUME_NEEDS_IDENTITY to listOf(9),
        TargetConfigDefect.RESUME_SUPERSEDED_ACCEPTED to listOf(9),
        TargetConfigDefect.RESUME_WITHOUT_FAILURES_ACCEPTED to listOf(9),
        TargetConfigDefect.RESUME_OF_OTHER_KIND_FOUND to listOf(9),
        TargetConfigDefect.DISABLE_UNCHECKED to listOf(10),
        TargetConfigDefect.DISABLE_ALLOWS_APPROVE_PERMISSION to listOf(10),
        TargetConfigDefect.DISABLE_KEEPS_ENABLED to listOf(10),
        TargetConfigDefect.DISABLE_KEEPS_VERSION to listOf(10),
        TargetConfigDefect.DISABLE_BUMPS_WHEN_OFF to listOf(10),
        TargetConfigDefect.DISABLE_KEEPS_PENDING to listOf(10),
        TargetConfigDefect.DISABLE_EXPIRES_MAPPING to listOf(10),
        TargetConfigDefect.DISABLE_KEEPS_DERIVATION to listOf(10),
        TargetConfigDefect.DISABLE_SUPERSEDES_MAPPING to listOf(10),
        TargetConfigDefect.DISABLE_EXISTENCE_BEFORE_PERMISSION to listOf(10),
    )

    /** Die `commandId` (`SPEC-443`): jede Verletzung färbt Szenario 08; das Ausschalten (10) prüft die Form. */
    val mappingCommands: Map<CommandDefect, Set<String>> =
        CommandDefect.entries.associateWith { GovernanceCatalog.numbers("MAP-SC", 8) }

    val adoptionCommands: Map<CommandDefect, Set<String>> = CommandDefect.entries.associateWith {
        val form = it in setOf(
            CommandDefect.EMPTY_ACCEPTED, CommandDefect.ANY_CHARACTERS, CommandDefect.NO_MAXIMUM,
            CommandDefect.MAXIMUM_TOO_SHORT,
        )
        GovernanceCatalog.numbers("ADP-SC", *(if (form) intArrayOf(8, 10) else intArrayOf(8)))
    }

    /** `limit` von `readDerivation` (Szenario 09); die Seitenbildung der Listen führt kein Fehleintrag des Aufbaus. */
    val pages: Set<PageDefect> = setOf(
        PageDefect.ZERO_ACCEPTED, PageDefect.NEGATIVE_ACCEPTED, PageDefect.ABOVE_MAX_ACCEPTED,
        PageDefect.MAX_REJECTED, PageDefect.ONE_REJECTED,
    )

    val mappingPages: Map<PageDefect, Set<String>> = pages.associateWith { GovernanceCatalog.numbers("MAP-SC", 9) }

    val adoptionPages: Map<PageDefect, Set<String>> = pages.associateWith { GovernanceCatalog.numbers("ADP-SC", 9) }
}
