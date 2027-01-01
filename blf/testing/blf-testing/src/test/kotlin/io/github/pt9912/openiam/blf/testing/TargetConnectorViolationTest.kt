package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.ConnectorCheck.*
import io.github.pt9912.openiam.blf.testing.ConnectorDefect.*
import io.github.pt9912.openiam.blf.provisioning.api.Operation
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/**
 * Jede Prüfung des Connector-Vertrags wird rot, wenn der Fake-Connector die Zusage bricht, die sie prüft: je Verletzung
 * genau die Zeilen des Nachweises und genau die Fälle des Berichts, die ihr gelten. Die Mengen sind gleich, nicht
 * Teilmengen.
 */
class TargetConnectorViolationTest {
    private val updating = setOf(
        OPERATION, FIELD_ENTRIES, FIELD_CLEARED, FIELD_WHEN_EMPTY, DUPLICATE_ENTRY, ENTRY_LIMIT, SECRET_WRITTEN,
        KEPT_TOGETHER, KEPT_SEPARATE, KEPT_REPLACED,
    )
    private val withoutMembers = setOf(LAST_MEMBER, MEMBERS_WHEN_EMPTY)
    private val membership = setOf(ADD_ONE_MEMBER, REMOVE_ONE_MEMBER, CHANGE_BETWEEN)
    private val applying = setOf(CREDENTIAL_APPLY, CREDENTIAL_ERROR_APPLY)
    private val emptying = setOf(FIELD_CLEARED, FIELD_WHEN_EMPTY)
    private val kept = setOf(KEPT_TOGETHER, KEPT_SEPARATE)
    private val credentials = applying + setOf(
        CREDENTIAL_READ, CREDENTIAL_LIST, CREDENTIAL_ERROR_READ, CREDENTIAL_ERROR_LIST,
    )
    private val creation = setOf(CREATE_AFTER_READ, CREATE_BETWEEN, CREATE_LATE)

    private val listed = setOf(
        INVENTORY_PAGES, ConnectorCheck.INVENTORY_INCOMPLETE, ConnectorCheck.INVENTORY_UNREADABLE, ACTIVE_ABSENT,
        SECRET_FIELD, UNLISTED_FIELD, STATE_NOT_SHOWN,
    )

    private val violations: Map<ConnectorDefect, Set<ConnectorCheck>> = mapOf(
        CREATE_WITHOUT_EFFECT to creation + OPERATION,
        UPDATE_WITHOUT_EFFECT to updating,
        ADD_WITHOUT_EFFECT to setOf(OPERATION, ADD_ONE_MEMBER, CHANGE_BETWEEN),
        REMOVE_WITHOUT_EFFECT to
            withoutMembers + setOf(OPERATION, REMOVE_ONE_MEMBER, CHANGE_BETWEEN),
        DISABLE_WITHOUT_EFFECT to setOf(OPERATION),
        ENABLE_WITHOUT_EFFECT to setOf(OPERATION),
        DELETE_WITHOUT_EFFECT to setOf(OPERATION),
        CLEARS_UNNAMED_FIELD to updating,
        UPDATE_CLEARS_MEMBERS to setOf(OPERATION),
        CLEARS_FIELD_WITH_OTHER_OPERATION to membership + withoutMembers + OPERATION,
        CREATE_DROPS_FIELD to setOf(OPERATION),
        CREATE_DROPS_MEMBERS to setOf(OPERATION),
        EFFECT_AS_RETRYABLE to updating - KEPT_TOGETHER + membership + withoutMembers,
        ABSENT_AS_UNREADABLE to creation + OPERATION,
        HIDES_MEMBER_IN_READ to setOf(OPERATION, ADD_ONE_MEMBER, REMOVE_ONE_MEMBER),
        SEVERAL_ENTRIES_AS_RETRYABLE to setOf(FIELD_ENTRIES),
        REMOVED_ENTRY_AS_RETRYABLE to setOf(FIELD_ENTRIES, DUPLICATE_ENTRY),
        READS_BEFORE_REJECTING to setOf(UNDESCRIBED),
        SENDS_UNDESCRIBED to setOf(UNDESCRIBED),
        OTHER_CODE_FOR_UNDESCRIBED to setOf(UNDESCRIBED),
        ACTIVE_CONSTANT to setOf(OPERATION),
        ACTIVE_WITHOUT_DISABLE to emptying + withoutMembers + setOf(OPERATION, ACTIVE_ABSENT),
        ACTIVE_WITHOUT_DISABLE_IN_LIST to setOf(ACTIVE_ABSENT),
        NEVER_COMPLETE to setOf(INVENTORY_PAGES, ConnectorCheck.INVENTORY_INCOMPLETE),
        LISTS_TWICE to listed - setOf(ConnectorCheck.INVENTORY_INCOMPLETE, ConnectorCheck.INVENTORY_UNREADABLE),
        ENDLESS_LIST to listed + CREDENTIAL_LIST,
        LIST_UNREADABLE to listed + setOf(CREDENTIAL_LIST, CREDENTIAL_ERROR_LIST),
        COMPLETE_ON_EVERY_PAGE to setOf(INVENTORY_PAGES),
        COMPLETE_DESPITE_GAP to setOf(ConnectorCheck.INVENTORY_INCOMPLETE),
        UNREADABLE_AS_EMPTY_PAGE to setOf(ConnectorCheck.INVENTORY_UNREADABLE, CREDENTIAL_ERROR_LIST),
        CREDENTIAL_IN_READ to setOf(CREDENTIAL_READ),
        CREDENTIAL_IN_LIST to setOf(CREDENTIAL_LIST),
        CREDENTIAL_IN_APPLY to setOf(CREDENTIAL_APPLY),
        CREDENTIAL_IN_EXCEPTION to setOf(CREDENTIAL_ERROR_READ),
        CREDENTIAL_IN_REASON to setOf(CREDENTIAL_ERROR_READ, CREDENTIAL_ERROR_APPLY),
        CREDENTIAL_IN_LOG to credentials,
        SECRET_IN_VERSION_TAG to setOf(SECRET_FIELD),
        SECRET_WITHHELD to updating - SECRET_WRITTEN + setOf(FIELD_READ, SECRET_FIELD, UNLISTED_FIELD),
        SECRET_WITHHELD_IN_LIST to setOf(SECRET_FIELD, UNLISTED_FIELD),
        EMPTY_IDENTITY to setOf(IDENTITY, CONTEXT),
        SHORT_VERSION to setOf(VERSION),
        OTHER_TARGET_KIND to setOf(TARGET_KIND),
        IDENTITY_PER_CALL to setOf(IDENTITY),
        VERSION_PER_CALL to setOf(VERSION),
        VERSION_PER_INSTANCE to setOf(CONTEXT),
        WRITES_FIRST_ENTRY to setOf(FIELD_ENTRIES),
        KEEPS_REMOVED_ENTRY to
            setOf(OPERATION, FIELD_ENTRIES, DUPLICATE_ENTRY, ENTRY_LIMIT, SECRET_WRITTEN, KEPT_REPLACED),
        HIDES_DUPLICATED_ENTRY to setOf(DUPLICATE_ENTRY),
        LEAVES_SECOND_OCCURRENCE_UNSEEN to setOf(DUPLICATE_ENTRY),
        SENDS_BEFORE_REJECTING_LIMIT to setOf(ENTRY_LIMIT),
        DROPS_SECOND_PAGE to setOf(ENTRY_PAGE, DUPLICATE_ENTRY),
        OTHER_CODE_FOR_REFUSAL to setOf(MEMBERS_WHEN_EMPTY),
        LAST_MEMBER_REMOVED_DESPITE_REJECTION to setOf(MEMBERS_WHEN_EMPTY),
        LEAVES_SECOND_OCCURRENCE to setOf(DUPLICATE_ENTRY),
        IGNORES_EMPTY_SET to emptying + kept,
        TRUNCATES_ABOVE_LIMIT to setOf(ENTRY_LIMIT),
        OTHER_CODE_ABOVE_LIMIT to setOf(ENTRY_LIMIT),
        SHORT_SET_AFTER_LOST_PAGE to setOf(ENTRY_PAGE),
        OTHER_CODE_FOR_LOST_PAGE to setOf(ENTRY_PAGE),
        HIDES_ALL_VALUE to emptying + kept,
        SHOWS_NOTHING_VALUE to emptying,
        WRITES_REMEMBERED_MEMBERS to setOf(ADD_ONE_MEMBER, REMOVE_ONE_MEMBER, CHANGE_BETWEEN),
        REMOVES_FOREIGN_MEMBER to setOf(REMOVE_ONE_MEMBER),
        IGNORES_VERSION to setOf(CHANGE_BETWEEN),
        CREATE_OVERWRITES to creation,
        CREATE_REPORTS_APPLIED to setOf(CREATE_AFTER_READ, CREATE_BETWEEN),
        LOST_ANSWER_AS_RETRYABLE to setOf(CREATE_LATE),
        SHOWS_UNLISTED_FIELD to setOf(UNLISTED_FIELD),
        UNLISTED_FIELD_IN_LIST to setOf(UNLISTED_FIELD),
        DROPS_IDENTITY_FIELD to updating + applying + UNLISTED_FIELD,
        KEPT_VALUE_APPLIED to kept + setOf(KEPT_REPLACED, FIELD_WHEN_EMPTY),
        KEPT_VALUE_BLOCKS_OTHERS to setOf(KEPT_TOGETHER),
        KEPT_VALUE_CLEARED_DESPITE_REJECTION to kept + setOf(KEPT_REPLACED, FIELD_WHEN_EMPTY),
        KEPT_VALUE_CLEARED_UNSEEN to kept + setOf(KEPT_REPLACED, FIELD_WHEN_EMPTY),
        KEPT_VALUE_HIDDEN_AFTER_REJECTION to kept + setOf(KEPT_REPLACED, FIELD_WHEN_EMPTY),
        UNKNOWN_STATE_AS_FOUND to setOf(STATE_NOT_SHOWN),
        UNKNOWN_STATE_AS_ACTIVE to setOf(STATE_NOT_SHOWN),
        UNKNOWN_STATE_SPOILS_PAGE to setOf(STATE_NOT_SHOWN),
        UNKNOWN_STATE_OMITS_OBJECT to setOf(STATE_NOT_SHOWN),
        LIST_WITHOUT_ACTIVE to setOf(STATE_NOT_SHOWN),
        CREATES_DRAFT to creation + OPERATION,
        UPDATES_DRAFT to updating,
        ADDS_IN_DRAFT to setOf(OPERATION, ADD_ONE_MEMBER, CHANGE_BETWEEN),
        REMOVES_IN_DRAFT to withoutMembers + setOf(OPERATION, REMOVE_ONE_MEMBER, CHANGE_BETWEEN),
        DISABLES_DRAFT to setOf(OPERATION),
        ENABLES_DRAFT to setOf(OPERATION),
        DELETES_DRAFT to setOf(OPERATION),
        FIXED_VALUE_CLEARING_APPLIED to setOf(FIELD_WHEN_EMPTY),
        FIXED_VALUE_CHANGE_APPLIED to setOf(FIELD_WHEN_EMPTY),
        FIXED_VALUE_CHANGED_DESPITE_REJECTION to setOf(FIELD_WHEN_EMPTY),
        CREDENTIAL_IN_LIST_REASON to setOf(CREDENTIAL_ERROR_LIST),
        REFUSED_READ_AS_ABSENT to setOf(CREDENTIAL_ERROR_READ),
        REFUSAL_AS_APPLIED to setOf(FIELD_WHEN_EMPTY, CREDENTIAL_ERROR_APPLY),
        READS_NOTHING to ConnectorCheck.entries.toSet() - setOf(
            INVENTORY_PAGES, ConnectorCheck.INVENTORY_INCOMPLETE, ConnectorCheck.INVENTORY_UNREADABLE,
            CREDENTIAL_LIST, CREDENTIAL_ERROR_LIST, IDENTITY, VERSION, TARGET_KIND, CONTEXT, CHANGE_BETWEEN,
        ),
        SENDS_NOTHING to updating + creation + membership + withoutMembers + applying,
        APPLIES_NOTHING to updating + creation + membership + withoutMembers + applying,
        UNKNOWN_WITHOUT_SENDING to creation + OPERATION,
        SHOWS_REJECTED_SET to setOf(ENTRY_LIMIT),
        SECRET_IN_APPLY to setOf(SECRET_WRITTEN),
        CREDENTIAL_IN_WRITE_REASON to setOf(CREDENTIAL_ERROR_APPLY),
        UPDATES_FIRST_FIELD to setOf(OPERATION),
        UPDATE_ENABLES to setOf(OPERATION),
        LOCK_WITH_GAP to setOf(CHANGE_BETWEEN, CREATE_BETWEEN, CREATE_LATE),
        READS_BEFORE_LOCK to setOf(CHANGE_BETWEEN, CREATE_BETWEEN),
        ATTEMPT_AS_CONFLICT to setOf(CHANGE_BETWEEN, CREATE_BETWEEN),
        ATTEMPT_DROPS_WRITE to setOf(CHANGE_BETWEEN, CREATE_BETWEEN),
        READS_INSTEAD_OF_WRITING to
            updating + membership + withoutMembers + applying + setOf(CREATE_BETWEEN, CREATE_LATE),
    )

    private val switching = setOf(Operation.DISABLE, Operation.ENABLE)
    private val update = setOf(Operation.UPDATE)

    /** Je Verletzung mit roter Zeile `OPERATION` die Operationen, an denen sie rot ist. */
    private val operations: Map<ConnectorDefect, Set<Operation>> = mapOf(
        CREATE_WITHOUT_EFFECT to setOf(Operation.CREATE),
        UPDATE_WITHOUT_EFFECT to update,
        ADD_WITHOUT_EFFECT to setOf(Operation.ADD_MEMBER),
        REMOVE_WITHOUT_EFFECT to setOf(Operation.REMOVE_MEMBER),
        DISABLE_WITHOUT_EFFECT to setOf(Operation.DISABLE),
        ENABLE_WITHOUT_EFFECT to setOf(Operation.ENABLE),
        DELETE_WITHOUT_EFFECT to setOf(Operation.DELETE),
        CREATES_DRAFT to setOf(Operation.CREATE),
        UPDATES_DRAFT to update,
        ADDS_IN_DRAFT to setOf(Operation.ADD_MEMBER),
        REMOVES_IN_DRAFT to setOf(Operation.REMOVE_MEMBER),
        DISABLES_DRAFT to setOf(Operation.DISABLE),
        ENABLES_DRAFT to setOf(Operation.ENABLE),
        DELETES_DRAFT to setOf(Operation.DELETE),
        ACTIVE_WITHOUT_DISABLE to ConnectorCase.MEMBER_OPERATIONS + Operation.CREATE + Operation.UPDATE,
        DROPS_IDENTITY_FIELD to switching + Operation.UPDATE + Operation.DELETE,
        READS_NOTHING to Operation.entries.toSet(),
        SENDS_NOTHING to Operation.entries.toSet(),
        READS_INSTEAD_OF_WRITING to Operation.entries.toSet(),
        APPLIES_NOTHING to Operation.entries.toSet(),
        UNKNOWN_WITHOUT_SENDING to setOf(Operation.CREATE),
        CLEARS_UNNAMED_FIELD to update,
        UPDATE_CLEARS_MEMBERS to update,
        CLEARS_FIELD_WITH_OTHER_OPERATION to ConnectorCase.MEMBER_OPERATIONS + switching,
        CREATE_DROPS_FIELD to setOf(Operation.CREATE),
        CREATE_DROPS_MEMBERS to setOf(Operation.CREATE),
        EFFECT_AS_RETRYABLE to Operation.entries.toSet(),
        ABSENT_AS_UNREADABLE to setOf(Operation.CREATE, Operation.DELETE),
        HIDES_MEMBER_IN_READ to setOf(Operation.ADD_MEMBER),
        ACTIVE_CONSTANT to setOf(Operation.DISABLE, Operation.UPDATE),
        SECRET_WITHHELD to setOf(Operation.CREATE, Operation.UPDATE) + switching,
        KEEPS_REMOVED_ENTRY to update,
        UPDATES_FIRST_FIELD to update,
        UPDATE_ENABLES to update,
    )

    /** Verletzungen, die erst ein Ziel zeigt, das das Entfernen des letzten Mitglieds abweist. */
    private val refusing = setOf(OTHER_CODE_FOR_REFUSAL, LAST_MEMBER_REMOVED_DESPITE_REJECTION)

    /** Verletzungen eines Connectors, der vor dem Schreiben eine Sperre nimmt. */
    private val locking = setOf(LOCK_WITH_GAP, READS_BEFORE_LOCK, ATTEMPT_AS_CONFLICT, ATTEMPT_DROPS_WRITE)

    /**
     * @spec SPEC-682 Nr. 2
     * @spec SPEC-299 Nr. 2 c)
     * @spec PTC-CT-01
     * @spec PTC-CT-02
     * @spec PTC-CT-04
     * @spec PTC-CT-05
     * @spec PTC-CT-06
     * @spec PTC-CT-07
     * @spec PTC-CT-12
     * @spec PTC-CT-19
     * @spec PTC-CT-22
     * @spec PTC-CT-38
     */
    @TestFactory
    fun `eine eingespielte Verletzung färbt genau die Prüfungen rot, die ihre Zusage prüfen`(): List<DynamicTest> =
        violations.map { (defect, failing) ->
            dynamicTest(defect.name) {
                val world = FakeConnectorWorld(
                    defect, lastMemberRemovable = defect !in refusing, locking = defect in locking,
                )
                val run = world.run()
                val bad = checkNotNull(run.evidence).rows.filter {
                    it.result == RowResult.FAIL || it.result == RowResult.ERROR
                }
                val rows = bad.associate { (it.fixtureId to it.row) to it.result }
                assertEquals(failing.associate { (it.fixtureId to it.label) to RowResult.FAIL }, rows, "$bad")
                val broken = bad.filter { it.row == OPERATION.label }.mapNotNull { it.operation }.toSet()
                assertEquals(operations[defect].orEmpty(), broken)
                val cases = run.report.cases.filter { it.verdict != Verdict.PASS }
                    .associate { it.fixtureId to it.verdict }
                assertEquals(failing.associate { it.fixtureId to Verdict.FAIL }, cases)
            }
        }

    /** @spec SPEC-299 Nr. 2 c) */
    @Test
    fun `jede Prüfung ist durch eine Verletzung gedeckt und jede Verletzung eingespielt`() {
        assertEquals(ConnectorCheck.entries.toSet(), violations.values.flatten().toSet())
        assertEquals(ConnectorDefect.entries.toSet(), violations.keys)
    }
}
