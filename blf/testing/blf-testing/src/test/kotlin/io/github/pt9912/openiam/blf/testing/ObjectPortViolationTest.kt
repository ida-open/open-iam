package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectDeletion
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ObjectModel.ITEM
import io.github.pt9912.openiam.blf.testing.memory.ObjectPortDefect
import io.github.pt9912.openiam.blf.testing.memory.memoryObjectPorts
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory

/**
 * Jedes Szenario der Objekt-Ports wird rot, wenn das Testdouble die Zusage bricht, die es prüft:
 * je Verletzung der Port, in den sie eingespielt ist, und genau die Szenarien, die rot werden müssen. Die Menge ist
 * gleich, nicht Teilmenge: ein weiteres rotes Szenario nennt eine Kopplung, ein fehlendes ein Szenario, das die
 * Zusage nicht prüft. Eine Kopplung ist gewollt, wo ein Szenario den Zustand, den eine andere Zusage herstellt, als
 * Aufbau braucht: OCP-SC-01 bis -19 prüfen die anfängliche Version 1 (`CMD_CREATE_STARTS_AT_ZERO`). Die
 * erwartete Versionsänderung baut auf `update` auf, und die Relationen eines Szenarios bauen auf `createRelation`
 * und der Version 1 der Relation auf. `OCP-SC-17` bis `-19` bauen zusätzlich auf
 * die Fehler vor der Pseudonymisierung (`CMD_CREATE_RIGHT_UNCHECKED`, `CMD_UPDATE_RIGHT_UNCHECKED`,
 * `CMD_UNKNOWN_ATTRIBUTE_ACCEPTED`, `CMD_VERSION_UNCHECKED`, `CMD_VERSION_ONLY_LOWER_REJECTED`,
 * `CMD_RELATION_TARGET_MISSING_NOT_FOUND`) und auf die Relation der Anlage und der Änderung
 * (`CMD_CREATE_IGNORES_RELATIONS`, `CMD_UPDATE_RELATION_FAILURE_KEEPS_PROPERTIES`) auf. OCP-SC-20 bis -25
 * beobachten den Objekt- und Relationsstand bei Pseudonymisierungsfehlern, OCP-SC-20 und -21 dazu die Wächter
 * (`CMD_GUARD_*`) samt den nicht genannten Attributen (`CMD_UPDATE_DROPS_UNNAMED`). OCP-SC-26 baut auf dem
 * Vergleich und der erfolgten Aufzeichnung eines Befehls auf.
 */
class ObjectPortViolationTest {
    private class Violation(val portId: String, val defect: ObjectPortDefect, val failing: Set<String>)

    private val startsAtOne = (1..19).toList().toIntArray()

    private fun cmd(defect: ObjectPortDefect, vararg scenarios: Int) =
        Violation(ObjectCommandScenarios.PORT_ID, defect, scenarios.map { "OCP-SC-%02d".format(it) }.toSet())

    private fun qry(defect: ObjectPortDefect, vararg scenarios: Int) =
        Violation(ObjectQueryScenarios.PORT_ID, defect, scenarios.map { "OQP-SC-%02d".format(it) }.toSet())

    private val violations = listOf(
        cmd(ObjectPortDefect.CMD_RELATION_WRONG_SOURCE_ACCEPTED, 8),
        cmd(ObjectPortDefect.CMD_RELATION_WRONG_TARGET_ACCEPTED, 8),
        cmd(ObjectPortDefect.CMD_REMOVE_RELATION_WRONG_SOURCE_ACCEPTED, 5),
        cmd(ObjectPortDefect.CMD_MISSING_RELATION_DISCLOSED_WITHOUT_TYPE_READ, 5, 9),
        cmd(ObjectPortDefect.CMD_REMOVE_TARGET_UNCHECKED, 5, 9),
        cmd(ObjectPortDefect.CMD_REMOVE_ASKS_RELATION_RIGHT_FIRST, 5),
        cmd(ObjectPortDefect.CMD_DELETE_RELATION_ASKS_RIGHT_FIRST, 9),
        cmd(ObjectPortDefect.CMD_REMOVE_MESSAGE_REVEALS_OTHER_SOURCE, 5),
        cmd(ObjectPortDefect.CMD_DELETE_NAMES_REMOVED_RELATIONS, 7),
        cmd(ObjectPortDefect.CMD_DELETE_ASKS_TARGET_READ, 7),
        qry(ObjectPortDefect.QRY_LIST_TYPE_FORM_UNCHECKED, 4),
        qry(ObjectPortDefect.QRY_LIST_UNKNOWN_TYPE_BEFORE_PERMISSION, 4),
        qry(ObjectPortDefect.QRY_LIST_PAGE_BEFORE_PERMISSION, 4),
        qry(ObjectPortDefect.QRY_RELATIONS_TYPE_FORM_UNCHECKED, 6),
        qry(ObjectPortDefect.QRY_RELATIONS_UNKNOWN_TYPE_BEFORE_PERMISSION, 6),
        qry(ObjectPortDefect.QRY_RELATIONS_PAGE_BEFORE_PERMISSION, 6),
        qry(ObjectPortDefect.QRY_RELATIONS_OTHER_END_UNREADABLE_COUNTS, 6),
        qry(ObjectPortDefect.QRY_RELATIONS_CURSOR_FOR_UNREADABLE, 6),
        cmd(ObjectPortDefect.CMD_UNDECLARED_REMOVAL_READ_UNCHECKED, 5, 9),
        cmd(ObjectPortDefect.CMD_UNDECLARED_REMOVAL_AFTER_VERSION, 5),
        cmd(ObjectPortDefect.CMD_UNDECLARED_RELATION_CREATE_ALLOWED, 12),
        cmd(ObjectPortDefect.CMD_UPDATE_READ_UNCHECKED, 11),
        cmd(ObjectPortDefect.CMD_DELETE_READ_UNCHECKED, 11),
        cmd(ObjectPortDefect.CMD_CREATE_RELATION_READ_UNCHECKED, 11),
        cmd(ObjectPortDefect.CMD_DELETE_RELATION_READ_UNCHECKED, 9),
        cmd(ObjectPortDefect.CMD_CREATE_ASKS_READ, 11),
        cmd(ObjectPortDefect.CMD_CREATE_ASKS_ATTRIBUTE_READ, 11),
        cmd(ObjectPortDefect.CMD_UPDATE_ATTRIBUTE_READ_UNCHECKED, 11, 14),
        cmd(ObjectPortDefect.CMD_UPDATE_HIDE_ACCEPTED, 11, 14),
        cmd(ObjectPortDefect.CMD_UPDATE_REMOVED_ATTRIBUTE_UNCHECKED, 11),
        cmd(ObjectPortDefect.CMD_UPDATE_ATTRIBUTE_WRITE_UNCHECKED, 11),
        cmd(ObjectPortDefect.CMD_CREATE_ATTRIBUTE_WRITE_UNCHECKED, 11),
        cmd(ObjectPortDefect.CMD_CID_REPLAY_READ_UNCHECKED, 14),
        cmd(ObjectPortDefect.CMD_CID_REPLAY_RIGHT_UNCHECKED, 14),
        cmd(ObjectPortDefect.CMD_CID_REPLAY_ATTRIBUTE_WRITE_UNCHECKED, 14),
        cmd(ObjectPortDefect.CMD_CID_REPLAY_TARGET_UNCHECKED, 14),
        cmd(ObjectPortDefect.CMD_REMOVE_HIDDEN_TARGET_INVALID, 5, 9),
        cmd(ObjectPortDefect.CMD_REMOVE_TARGET_AFTER_ADDITION, 5),
        cmd(ObjectPortDefect.CMD_MISSING_RELATION_ONLY_SOURCE_TYPE, 9),
        qry(ObjectPortDefect.QRY_GET_ATTRIBUTE_UNCHECKED, 1),
        qry(ObjectPortDefect.QRY_GET_HIDE_DENIES, 1),
        qry(ObjectPortDefect.QRY_RELATION_MISSING_ONLY_SOURCE_TYPE, 5),
        qry(ObjectPortDefect.QRY_RELATION_UNDECLARED_UNCHECKED, 5),
        cmd(ObjectPortDefect.CMD_CID_UNCHECKED, 13),
        cmd(ObjectPortDefect.CMD_CID_LENGTH_127, 13),
        cmd(ObjectPortDefect.CMD_CID_LENGTH_129, 13),
        cmd(ObjectPortDefect.CMD_CID_EMPTY_ACCEPTED, 13),
        cmd(ObjectPortDefect.CMD_CID_MIN_2, 13),
        cmd(ObjectPortDefect.CMD_CID_NOT_RECORDED, 14, 26),
        cmd(ObjectPortDefect.CMD_CID_CONFLICT_IGNORED, 14, 26),
        cmd(ObjectPortDefect.CMD_CID_REPLAY_REAPPLIES, 14, 26),
        cmd(ObjectPortDefect.CMD_CID_SHARED_ACROSS_OPERATIONS, 14),
        cmd(ObjectPortDefect.CMD_CID_SHARED_ACROSS_PRINCIPALS, 14),
        cmd(ObjectPortDefect.CMD_CID_IGNORES_ISSUER, 14),
        cmd(ObjectPortDefect.CMD_CID_IGNORES_TENANT, 14),
        cmd(ObjectPortDefect.CMD_CID_RECORDS_REJECTION, 14),
        cmd(ObjectPortDefect.CMD_CID_CONTENT_WITHOUT_VERSION, 14),
        cmd(ObjectPortDefect.CMD_READY_UNCHECKED, 15),
        cmd(ObjectPortDefect.CMD_SUSPENDED_ALLOWED, 15),
        cmd(ObjectPortDefect.CMD_DELETED_AS_SUSPENDED, 15),
        cmd(ObjectPortDefect.CMD_CREATE_RIGHT_UNCHECKED, 11, 17, 18, 19),
        cmd(ObjectPortDefect.CMD_UPDATE_RIGHT_UNCHECKED, 11, 17, 18, 19),
        cmd(ObjectPortDefect.CMD_DELETE_RIGHT_UNCHECKED, 11),
        cmd(ObjectPortDefect.CMD_RELATION_CREATE_RIGHT_UNCHECKED, 11),
        cmd(ObjectPortDefect.CMD_RELATION_DELETE_RIGHT_UNCHECKED, 5, 9, 11),
        cmd(ObjectPortDefect.CMD_PERMISSION_AFTER_EXISTENCE, 11),
        cmd(ObjectPortDefect.CMD_PERMISSION_AFTER_VERSION, 11),
        cmd(ObjectPortDefect.CMD_UNKNOWN_TYPE_BEFORE_PERMISSION, 11),
        cmd(ObjectPortDefect.CMD_UNKNOWN_ATTRIBUTE_ACCEPTED, 12, 17, 18, 19),
        cmd(ObjectPortDefect.CMD_CALCULATED_ATTRIBUTE_ACCEPTED, 12),
        cmd(ObjectPortDefect.CMD_SCHEMA_VERSION_UNCHECKED, 1, 12),
        cmd(ObjectPortDefect.CMD_SCHEMA_VERSION_MUTATES, 1),
        cmd(ObjectPortDefect.CMD_RESULT_SCHEMA_VERSION_EMPTY, 1, 3),
        cmd(ObjectPortDefect.CMD_CREATE_STARTS_AT_ZERO, *startsAtOne),
        cmd(ObjectPortDefect.CMD_CREATE_IGNORES_RELATIONS, 2, 10, 17, 18, 19, 20, 21, 22, 23, 24, 25),
        cmd(ObjectPortDefect.CMD_CREATE_RESULT_NO_RELATIONS, 2, 10),
        cmd(ObjectPortDefect.CMD_CREATE_RELATIONS_BUMP_VERSION, 2, 6, 10),
        cmd(ObjectPortDefect.CMD_UPDATE_NO_VERSION_BUMP, 3, 4, 5, 6, 12, 14, 16, 17, 21, 23, 26),
        cmd(ObjectPortDefect.CMD_UPDATE_BUMPS_BY_TWO, 3, 4, 5, 6, 12, 14, 16, 17, 21, 23, 26),
        cmd(ObjectPortDefect.CMD_UPDATE_NOOP_BUMPS, 3, 5, 10, 11),
        cmd(ObjectPortDefect.CMD_UPDATE_NULL_ABSENT_BUMPS, 3),
        cmd(ObjectPortDefect.CMD_UPDATE_NULL_KEEPS_VALUE, 3, 17),
        cmd(ObjectPortDefect.CMD_UPDATE_DROPS_UNNAMED, 3, 4, 5, 17, 20, 21, 23),
        cmd(ObjectPortDefect.CMD_UPDATE_RELATION_BUMPS_VERSION, 5, 10, 21),
        cmd(ObjectPortDefect.CMD_UPDATE_RELATION_FAILURE_KEEPS_PROPERTIES, 5, 17, 18, 19, 20, 21, 23, 26),
        cmd(ObjectPortDefect.CMD_VERSION_UNCHECKED, 4, 6, 7, 14, 17, 18, 19),
        cmd(ObjectPortDefect.CMD_VERSION_ONLY_LOWER_REJECTED, 4, 6, 7, 14, 17, 18, 19),
        cmd(ObjectPortDefect.CMD_VERSION_ONLY_HIGHER_REJECTED, 4, 6),
        cmd(ObjectPortDefect.CMD_MISSING_IS_VERSION_CONFLICT, 4, 6, 11),
        cmd(ObjectPortDefect.CMD_OBJECT_IGNORES_TENANT, 4, 6, 16),
        cmd(ObjectPortDefect.CMD_RELATION_REMOVE_VERSION_UNCHECKED, 5),
        cmd(ObjectPortDefect.CMD_CARDINALITY_MIN_UNCHECKED, 10),
        cmd(ObjectPortDefect.CMD_CARDINALITY_MIN_BEFORE_ADD, 6, 10),
        cmd(ObjectPortDefect.CMD_CARDINALITY_MAX_UNCHECKED, 8, 10),
        cmd(ObjectPortDefect.CMD_CARDINALITY_MAX_PLUS_ONE, 8, 10),
        cmd(ObjectPortDefect.CMD_DELETE_VERSION_UNCHECKED, 6, 7, 14, 16),
        cmd(ObjectPortDefect.CMD_DELETE_VERSION_UNCHANGED, 6, 7, 14),
        cmd(ObjectPortDefect.CMD_DELETE_KEEPS_OBJECT, 6, 14, 16),
        cmd(ObjectPortDefect.CMD_DELETE_KEEPS_OUTGOING, 7),
        cmd(ObjectPortDefect.CMD_DELETE_SELF_REFERENCE_BLOCKS, 7),
        cmd(ObjectPortDefect.CMD_DELETE_IGNORES_REFERENCES, 7),
        cmd(ObjectPortDefect.CMD_DELETE_CASCADES_INCOMING, 7),
        cmd(ObjectPortDefect.CMD_DELETE_REFERENCED_BEFORE_VERSION, 6, 7, 14, 16),
        cmd(ObjectPortDefect.CMD_DELETE_REMOVES_OUTGOING_BEFORE_CHECK, 7),
        cmd(ObjectPortDefect.CMD_DELETE_REFERENCED_NAMES_READABLE, 7),
        cmd(ObjectPortDefect.CMD_DELETE_REFERENCED_NAMES_HIDDEN, 7),
        cmd(ObjectPortDefect.CMD_DELETE_REFERENCED_NAMES_ALL, 7),
        cmd(ObjectPortDefect.CMD_RELATION_STARTS_AT_ZERO, 2, 5, 7, 8, 9, 10, 14),
        cmd(ObjectPortDefect.CMD_RELATION_EXISTING_DUPLICATES, 5, 8),
        cmd(ObjectPortDefect.CMD_RELATION_MISSING_SOURCE_INVALID, 8),
        cmd(ObjectPortDefect.CMD_RELATION_TARGET_MISSING_NOT_FOUND, 2, 5, 8, 17, 18, 19),
        cmd(ObjectPortDefect.CMD_RELATION_TARGET_UNREADABLE_ACCEPTED, 8),
        cmd(ObjectPortDefect.CMD_RELATION_TARGET_UNREADABLE_DISTINGUISHABLE, 8),
        cmd(ObjectPortDefect.CMD_RELATION_TARGET_OTHER_TENANT_ACCEPTED, 2),
        cmd(ObjectPortDefect.CMD_RELATION_BUMPS_OBJECT_VERSION, 7, 8, 9, 11, 13, 14, 15),
        cmd(ObjectPortDefect.CMD_RELATION_DELETE_VERSION_UNCHECKED, 9),
        cmd(ObjectPortDefect.CMD_RELATION_DELETE_VERSION_UNCHANGED, 9),
        cmd(ObjectPortDefect.CMD_RELATION_DELETE_KEEPS_RELATION, 7, 9, 14),
        cmd(ObjectPortDefect.CMD_RELATION_MISSING_DENIED, 9),
        qry(ObjectPortDefect.QRY_READY_UNCHECKED, 7),
        qry(ObjectPortDefect.QRY_SUSPENDED_ALLOWED, 7),
        qry(ObjectPortDefect.QRY_GET_IGNORES_TENANT, 1),
        qry(ObjectPortDefect.QRY_GET_UNREADABLE_ACCEPTED, 1),
        qry(ObjectPortDefect.QRY_GET_UNREADABLE_NOT_FOUND, 1),
        qry(ObjectPortDefect.QRY_GET_MISSING_UNPRIVILEGED_NOT_FOUND, 1),
        qry(ObjectPortDefect.QRY_GET_SCHEMA_VERSION_EMPTY, 1),
        qry(ObjectPortDefect.QRY_ORDER_UNSORTED, 2, 6),
        qry(ObjectPortDefect.QRY_ORDER_SIGNED, 2, 6),
        qry(ObjectPortDefect.QRY_CURSOR_INCLUSIVE, 2, 3, 4, 6),
        qry(ObjectPortDefect.QRY_CURSOR_MALFORMED_ACCEPTED, 3, 6),
        qry(ObjectPortDefect.QRY_CURSOR_MUST_EXIST, 2, 6),
        qry(ObjectPortDefect.QRY_LIMIT_UNCHECKED, 3, 6),
        qry(ObjectPortDefect.QRY_LIMIT_MAX_EXCLUSIVE, 3, 6),
        qry(ObjectPortDefect.QRY_LIMIT_ABOVE_MAX_ACCEPTED, 3, 6),
        qry(ObjectPortDefect.QRY_LIMIT_ZERO_ACCEPTED, 3, 6),
        qry(ObjectPortDefect.QRY_LIMIT_ONE_REJECTED, 2, 3, 6),
        qry(ObjectPortDefect.QRY_LIST_DEFAULT_LIMIT_WRONG, 3),
        qry(ObjectPortDefect.QRY_LIST_IGNORES_LIMIT, 2, 3, 4, 6),
        qry(ObjectPortDefect.QRY_LIST_IGNORES_TENANT, 2),
        qry(ObjectPortDefect.QRY_LIST_NO_PRECONDITION, 4),
        qry(ObjectPortDefect.QRY_LIST_SHOWS_UNREADABLE, 4),
        qry(ObjectPortDefect.QRY_LIST_UNREADABLE_COUNTS, 4),
        qry(ObjectPortDefect.QRY_LIST_CURSOR_ALWAYS, 2, 3, 4, 6),
        qry(ObjectPortDefect.QRY_LIST_CURSOR_FOR_UNREADABLE, 4),
        qry(ObjectPortDefect.QRY_LIST_CURSOR_IS_NEXT_ID, 2, 3, 4),
        qry(ObjectPortDefect.QRY_RELATION_IGNORES_TENANT, 5, 6),
        qry(ObjectPortDefect.QRY_RELATION_HIDDEN_READABLE, 5, 6),
        qry(ObjectPortDefect.QRY_RELATION_MISSING_DENIED, 5),
        qry(ObjectPortDefect.QRY_RELATION_MISSING_UNPRIVILEGED_NOT_FOUND, 5),
        qry(ObjectPortDefect.QRY_RELATION_SOURCE_UNREADABLE_ACCEPTED, 5, 6),
        qry(ObjectPortDefect.QRY_RELATION_TARGET_UNREADABLE_ACCEPTED, 5, 6),
        qry(ObjectPortDefect.QRY_RELATION_OTHER_END_UNREADABLE_SHOWN, 6),
        qry(ObjectPortDefect.QRY_RELATIONS_BOTH_ENDS_ACCEPTED, 6),
        qry(ObjectPortDefect.QRY_RELATIONS_NO_END_ACCEPTED, 6),
        qry(ObjectPortDefect.QRY_RELATIONS_END_IGNORED, 6),
        qry(ObjectPortDefect.QRY_RELATIONS_END_UNREADABLE_ACCEPTED, 6),
        cmd(ObjectPortDefect.CMD_CREATE_DUPLICATE_TARGETS, 2),
        cmd(ObjectPortDefect.CMD_UNKNOWN_RELATION_TYPE_DENIED, 5, 9),
        cmd(ObjectPortDefect.CMD_DELETE_ASKS_RELATION_RIGHT, 7),
        cmd(ObjectPortDefect.CMD_RELATION_MAX_BEFORE_EXISTING, 8),
        qry(ObjectPortDefect.QRY_GET_IGNORES_TYPE, 1),
        qry(ObjectPortDefect.QRY_LIST_IGNORES_TYPE, 2),
        qry(ObjectPortDefect.QRY_RELATION_TYPE_IGNORED, 5),
        qry(ObjectPortDefect.QRY_RELATIONS_TYPE_IGNORED, 6),
        cmd(ObjectPortDefect.CMD_PSEUDO_PROVIDER_FAILURE_UNMAPPED, 20),
        cmd(ObjectPortDefect.CMD_PSEUDO_VAULT_FAILURE_UNMAPPED, 21, 24),
        cmd(ObjectPortDefect.CMD_PSEUDO_FAILURE_EXPOSES_ADAPTER_MESSAGE, 20, 21),
        cmd(ObjectPortDefect.CMD_GUARD_SEES_CLEAR_TEXT, 20, 21),
        cmd(ObjectPortDefect.CMD_GUARD_SECOND_SEES_CLEAR_TEXT, 20, 21),
        cmd(ObjectPortDefect.CMD_GUARD_BEFORE_PSEUDONYMIZATION, 20, 21),
        cmd(ObjectPortDefect.CMD_GUARD_SEES_NEW_FORM_FOR_EQUAL, 20),
        cmd(ObjectPortDefect.CMD_GUARD_NAMES_UNCOMPARED, 20, 21),
        cmd(ObjectPortDefect.CMD_GUARD_OMITS_DIFFERENT, 20, 21),
        cmd(ObjectPortDefect.CMD_GUARD_OMITS_UNNAMED, 20, 21),
        cmd(ObjectPortDefect.CMD_PSEUDO_SEAL_ROW_IGNORED, 22),
        cmd(ObjectPortDefect.CMD_PSEUDO_VAULT_FIND_BEFORE_SEAL_ROW, 22),
        cmd(ObjectPortDefect.CMD_PSEUDO_SEAL_ROW_END_IGNORED, 22),
        cmd(ObjectPortDefect.CMD_PSEUDO_REUSE_WITHOUT_VAULT, 22, 23),
        cmd(ObjectPortDefect.CMD_PSEUDO_SEAL_BUDGET_ROLLED_BACK, 24),
        cmd(ObjectPortDefect.CMD_PSEUDO_SEAL_ROW_ESCAPES_TRANSACTION, 24),
        cmd(ObjectPortDefect.CMD_PSEUDO_LOOKUP_CONFLICT_NOT_RETRIED, 25),
        cmd(ObjectPortDefect.CMD_PSEUDO_LOOKUP_CONFLICT_RETRIED_TWICE, 25),
        cmd(ObjectPortDefect.CMD_PSEUDO_REPLAY_WITHOUT_RECORDED_MAC, 26),
        cmd(ObjectPortDefect.CMD_PSEUDO_REPLAY_WITH_CURRENT_MAC, 26),
        cmd(ObjectPortDefect.CMD_PSEUDO_FALLS_BACK_TO_CLEAR_TEXT, 17, 18, 19, 22, 23, 24),
        cmd(ObjectPortDefect.CMD_PSEUDO_FAILURE_KEEPS_PARTIAL_STATE, 17, 18, 19, 20, 21, 22, 23, 24, 25),
        cmd(ObjectPortDefect.CMD_PSEUDO_UNAVAILABLE_IS_REPLAYED, 17, 18, 19, 20, 21, 22, 23, 24, 25),
        cmd(ObjectPortDefect.CMD_PSEUDO_MESSAGE_NAMES_CLEAR_TEXT, 17, 18, 19, 20, 21, 22, 23, 24, 25),
        cmd(ObjectPortDefect.CMD_PSEUDO_BEFORE_PERMISSION, 17, 18, 19),
        cmd(ObjectPortDefect.CMD_PSEUDO_BEFORE_VERSION, 17, 18, 19),
        cmd(ObjectPortDefect.CMD_PSEUDO_BEFORE_SCHEMA, 17, 18, 19),
        cmd(ObjectPortDefect.CMD_PSEUDO_BEFORE_RELATIONS, 17, 18, 19),
        cmd(ObjectPortDefect.CMD_PSEUDO_COMMAND_MAC_BEFORE_CHECKS, 17),
        cmd(ObjectPortDefect.CMD_PSEUDO_REQUIRES_KEY_FOR_RETAINED, 17, 21, 23),
        cmd(ObjectPortDefect.CMD_PSEUDO_REQUIRES_KEY_FOR_REMOVAL, 17),
        cmd(ObjectPortDefect.CMD_PSEUDO_STABLE_NEEDS_VAULT, 17, 23),
        cmd(ObjectPortDefect.CMD_PSEUDO_MISSING_OLD_VAULT_BLOCKS, 19),
        cmd(ObjectPortDefect.CMD_PSEUDO_RETIRED_KEY_ACCEPTED, 17),
        cmd(ObjectPortDefect.CMD_PSEUDO_BLOCKS_PLAIN_MUTATIONS, 17, 18, 19, 24),
        cmd(ObjectPortDefect.CMD_PSEUDO_NO_ACTIVE_MAC_ACCEPTED, 17),
        cmd(ObjectPortDefect.CMD_PSEUDO_TOKENIZED_WITHOUT_MAC, 17),
        cmd(ObjectPortDefect.CMD_PSEUDO_VAULT_NOT_NEEDED, 17, 22, 23),
        cmd(ObjectPortDefect.CMD_PSEUDO_REVOKED_KEY_ACCEPTED, 17),
        cmd(ObjectPortDefect.CMD_PSEUDO_COMPROMISED_KEY_ACCEPTED, 17),
        cmd(ObjectPortDefect.CMD_PSEUDO_DESTROYED_KEY_ACCEPTED, 17),
        cmd(ObjectPortDefect.CMD_PSEUDO_SHORT_KEY_ACCEPTED, 17),
        cmd(ObjectPortDefect.CMD_PSEUDO_SHORT_KEY_BOUNDARY, 17),
        cmd(ObjectPortDefect.CMD_PSEUDO_LIMIT_UNCHECKED, 18, 22, 24),
        cmd(ObjectPortDefect.CMD_PSEUDO_LIMIT_ONE_EARLY, 18, 22, 24),
        cmd(ObjectPortDefect.CMD_PSEUDO_LIMIT_ONE_LATE, 18, 22, 24),
        cmd(ObjectPortDefect.CMD_PSEUDO_LIMIT_ALSO_ON_REUSE, 18),
        cmd(ObjectPortDefect.CMD_PSEUDO_LIMIT_ALSO_DETERMINISTIC, 18),
        cmd(ObjectPortDefect.CMD_PSEUDO_LIMIT_SHARED_ACROSS_TENANTS, 18),
        cmd(ObjectPortDefect.CMD_PSEUDO_NEW_KEY_KEEPS_LIMIT, 18, 24),
        cmd(ObjectPortDefect.CMD_PSEUDO_MISSING_RETIRED_IGNORED, 19),
        cmd(ObjectPortDefect.CMD_PSEUDO_MISSING_REVOKED_IGNORED, 19),
        cmd(ObjectPortDefect.CMD_PSEUDO_MISSING_COMPROMISED_IGNORED, 19),
        cmd(ObjectPortDefect.CMD_PSEUDO_MISSING_ACTIVATED_IGNORED, 19),
        cmd(ObjectPortDefect.CMD_PSEUDO_MISSING_UNUSED_COUNTS, 19),
        cmd(ObjectPortDefect.CMD_PSEUDO_MISSING_UNRECORDED_COUNTS, 19),
        cmd(ObjectPortDefect.CMD_PSEUDO_MISSING_DESTROYED_COUNTS, 19),
        cmd(ObjectPortDefect.CMD_PSEUDO_MISSING_ONLY_STABLE, 19),
    )

    /**
     * Das Speicher-Double meldet bei einer lesbaren, einer verborgenen oder beiden Quellen den Fehlercode als Text.
     * @spec SPEC-126 Die Abweisung enthält keine Angaben zu den Quellen, unabhängig vom Leserecht.
     */
    @Test
    fun `das Double weist die Loeschung bei lesbaren und verborgenen Quellen mit dem Standardtext ab`() {
        assertReferenced(readable = true, hidden = false)
        assertReferenced(readable = false, hidden = true)
        assertReferenced(readable = true, hidden = true)
    }

    private fun assertReferenced(readable: Boolean, hidden: Boolean) = with(memoryObjectPorts(null)) {
        declareObjectModel()
        val setup = admin()
        val target = create(setup, "target")
        val visible = mutableSetOf(target.objectId)
        if (readable) {
            val source = create(setup, "readable").objectId
            link(setup, source, target.objectId)
            visible.add(source)
        }
        if (hidden) link(setup, create(setup, "hidden").objectId, target.objectId)
        val deleter = fixture.principal(A, "deleter", ObjectRights(readObjects = visible, delete = setOf(ITEM)))
        val failure = assertThrows(BlfException::class.java) {
            commands.delete(deleter, ObjectDeletion(commandId(), ITEM, target.objectId, target.version))
        }
        assertEquals(ErrorCode.OBJECT_REFERENCED, failure.code)
        assertEquals(ErrorCode.OBJECT_REFERENCED.name, failure.message)
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @Test
    fun `fehlende Fehlersteuerung steht bei genau den abhängigen Szenarien`() {
        val report = ObjectCommandScenarios.run(ObjectPortMemoryContracts.ADAPTER) {
            val subject = memoryObjectPorts(null)
            val plain = object : ObjectPortFixture by subject.fixture {}
            ObjectPortsSubject(subject.commands, subject.queries, plain)
        }
        report.assertPassed()
        val affected = report.cases.filter { it.partial.orEmpty().contains("Fixture ohne Ausfallsteuerung") }
        assertEquals(setOf("OCP-SC-20", "OCP-SC-21", "OCP-SC-24", "OCP-SC-25"), affected.map { it.fixtureId }.toSet())
        val unobserved = report.cases.filter { it.partial.orEmpty().contains("Fixture ohne Tresorbeobachtung") }
        assertEquals(listOf("OCP-SC-22"), unobserved.map { it.fixtureId })
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `eine eingespielte Verletzung faerbt genau die Szenarien rot, die ihre Zusage pruefen`() = violations.map {
        DynamicTest.dynamicTest("${it.portId} ${it.defect}") {
            assertTrue(it.failing.isNotEmpty(), "${it.defect} färbt kein Szenario rot")
            val report = ObjectPortMemoryContracts.ports.getValue(it.portId)(it.defect)
            val detail = (report.failures + report.errors).joinToString("\n") { f -> "${f.fixtureId}: ${f.detail}" }
            assertEquals(emptyList<String>(), report.errors.map { f -> f.fixtureId }, "nicht beobachtbar: $detail")
            assertEquals(it.failing, report.failures.map { failure -> failure.fixtureId }.toSet(), detail)
        }
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `jedes Szenario ist durch eine Verletzung gedeckt`() = ObjectPortMemoryContracts.ports.keys.map { port ->
        DynamicTest.dynamicTest(port) {
            val covered = violations.filter { it.portId == port }.flatMap { it.failing }.toSet()
            val all = ObjectPortMemoryContracts.ports.getValue(port)(null).cases.map { it.fixtureId }.toSet()
            assertEquals(all, covered, "Szenarien ohne Verletzung, die sie rot färbt: ${all - covered}")
        }
    }

    @TestFactory
    fun `jede eingespielte Verletzung ist in einem Port verbaut`() = ObjectPortDefect.entries.map { defect ->
        DynamicTest.dynamicTest(defect.name) {
            assertTrue(violations.count { it.defect == defect } == 1, "$defect ist nicht genau einmal eingespielt")
        }
    }

    @TestFactory
    fun `der Port einer Verletzung folgt dem Praefix ihres Namens`() = violations.map {
        DynamicTest.dynamicTest(it.defect.name) {
            val prefix = mapOf(ObjectCommandScenarios.PORT_ID to "CMD_", ObjectQueryScenarios.PORT_ID to "QRY_")
            assertTrue(it.defect.name.startsWith(prefix.getValue(it.portId)), "${it.defect} in ${it.portId}")
        }
    }
}
