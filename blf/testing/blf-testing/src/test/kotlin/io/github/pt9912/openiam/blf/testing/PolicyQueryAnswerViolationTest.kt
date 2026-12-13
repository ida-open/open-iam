package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.PolicyQueryAnswerDefect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

/**
 * Jedes Szenario von `check`, `explain`, `objects` und `identities` und die Vollständigkeit von `rightsRelevant` wird
 * rot, wenn das Testdouble die Zusage bricht, die es prüft: je Verletzung genau die Szenarien, die
 * rot werden müssen. Die Menge ist gleich, nicht Teilmenge: ein weiteres rotes Szenario nennt eine Kopplung, ein
 * fehlendes ein Szenario, das die Zusage nicht prüft. Die Verletzungen von `checkModel` und `simulate` hält
 * [PolicyQueryViolationTest]. Eine Kopplung ist gewollt, wo ein Szenario dieselbe Hilfe oder dieselbe Frage nutzt:
 * - `LIST_DESCENDING`: jedes Listen-Szenario, dessen Orakel die Reihenfolge der gelisteten Kennungen liest.
 * - `LIST_POSSIBLE_DROPPED`: jedes Listen-Szenario über eine andere Identität bzw. über Identitäten, weil deren
 *   Kandidaten `POSSIBLE` tragen (SPEC-387 Nr. 11 a)), und `PQP-SC-51`, dessen `identities` die Kandidaten nennt.
 * - `DECISION_ALLOWANCE_BEATS_PROHIBITION`, `LIST_PROHIBITION_IGNORED`: jedes Szenario mit einem Verbot, dessen Orakel
 *   die Entscheidung liest (`PQP-SC-19` liest `matched` und `reason`, nicht `outcome`).
 * - `QUERY_FOR_SELF`: jedes Szenario, das über den Aufrufer fragt und `policy.query` nicht vergibt.
 * - `QUERY_UNCHECKED`, `QUERY_FAILS_THE_CALL`, `CHECK_QUERY_BEFORE_FORM`: jedes Szenario, dessen Orakel einen Eintrag
 *   oder eine Liste ohne `policy.query` liest (`PQP-SC-16`, `-38`, `-45`, `-46` bis `-49`).
 * - `SELF_AS_ABSENT`: jedes Szenario, dessen Orakel `ALLOW` oder `complete` des Handelnden liest; über den Handelnden
 *   steht ohne Regel mit `call.*` kein `POSSIBLE`.
 * - `CHECK_DROPS_LAST`: jedes Szenario, das die Länge oder den letzten Eintrag der Antwort von `check` liest.
 * - `INACTIVE_CODE`: Eine Liste liest den `code` der Entscheidung eines Kandidaten als Scheitern des Abrufs; mit einem
 *   Code an der nicht aktiven Identität (`PQP-SC-25`, `-32`, `-51`) scheitert sie.
 * - `LIMIT_CODE_LOST`, `LIMIT_FAILED_ALLOWS`: Dasselbe Feld trägt in `PQP-SC-28`, `-35` und `-50` den Code des
 *   Scheiterns; ohne ihn scheitert der Abruf nicht.
 * - `PATH_MISSING`, `PATH_FROM_IDENTITY`, `PATH_DIRECTION_LOST`: jedes Szenario, dessen Orakel `path` liest
 *   (`PQP-SC-22`, `-42`, `-43`).
 * - `DEPTH_ZERO`, `DEPTH_PLUS_ONE`: jedes Szenario, dessen Orakel `limits.depth` eines Wegs liest (`PQP-SC-21`, `-43`).
 * - `LIST_NOT_RESTRICTED`, `DECISION_WITHOUT_MODEL`, `LIST_WITHOUT_MODEL`: Allein die Szenarien, deren Orakel das Feld
 *   liest (`expectPage` bzw. `expectDecision`).
 * - `NO_MODEL_ALLOWS`, `NO_MODEL_NAMES_MODEL`, `DECISION_WITHOUT_MODEL`: `ISO-10` liest `model` und `DENY` unter C, das
 *   keinen aktiven Stand trägt.
 * - `NO_MODEL_LISTS`, `NO_MODEL_IDENTITIES_EMPTY`, `QUERY_UNCHECKED`: `ISO-10` fragt `objects` über `SELF` und
 *   `identities` unter C ohne Stand (leer ohne `model` bzw. `ACCESS_DENIED`).
 * - `LIST_DESCENDING`, `LIST_WITHOUT_MODEL`, `LIST_POSSIBLE_DROPPED`: `ISO-10` liest `objects` und `identities` unter B
 *   mit zwei Kandidaten in aufsteigender Reihenfolge, mit `model` und mit dem abwesenden Kandidaten (`POSSIBLE`).
 * - `ACTIVE_FALLS_BACK_CHECK`, `_EXPLAIN`, `_OBJECTS`, `_IDENTITIES`: je Operation allein `ISO-10`, das sie unter C
 *   ohne aktiven Stand fragt.
 * - `CHECK_REVERSED`: `PQP-SC-50` liest die Reihenfolge der Einträge, die sich in `unconsidered` unterscheiden.
 * - `LIST_UNREADABLE_LISTED`: `PQP-SC-40` lässt neben dem Aufrufer allein lesbare Kandidaten gelten.
 * - `DEPTH_OBJECT_SIDE_ONLY`: allein `PQP-SC-43` hat eine Seite der Identität mit Tiefe über 0; `PQP-SC-21` bleibt
 *   grün.
 */
class PolicyQueryAnswerViolationTest {
    private class Violation(val defect: PolicyQueryAnswerDefect, val failing: Set<String>)

    /** Eine Zahl nennt `PQP-SC-<Zahl>`, ein Text eine Kennung wie `ISO-10`. */
    private fun v(defect: PolicyQueryAnswerDefect, vararg failing: Any) =
        Violation(defect, failing.map { if (it is Int) "PQP-SC-%02d".format(it) else it.toString() }.toSet())

    private val violations = listOf(
        v(PolicyQueryAnswerDefect.RIGHTS_OWNERS_MISSING, 1),
        v(PolicyQueryAnswerDefect.RIGHTS_ROLE_OWNER_MISSING, 1),
        v(PolicyQueryAnswerDefect.RIGHTS_REVIEWER_MISSING, 1),
        v(PolicyQueryAnswerDefect.RIGHTS_REVIEWER_AS_ATTRIBUTE, 1),
        v(PolicyQueryAnswerDefect.RIGHTS_CALCULATED_DIRECT_ONLY, 1),
        v(PolicyQueryAnswerDefect.RIGHTS_CALCULATED_MISSING, 1),
        v(PolicyQueryAnswerDefect.RIGHTS_UNREAD_CALCULATED, 1),
        v(PolicyQueryAnswerDefect.ASK_OWN_AS_ABSENT, 14, 16, 20, 38),
        v(PolicyQueryAnswerDefect.SELF_AS_ABSENT, 14, 15, 16, 20, 38, 41, 43, 50, 51, "ISO-10"),
        v(PolicyQueryAnswerDefect.ABSENT_CALLER_RULES_CONSIDERED, 15, 20, 24, 31, 41, 50),
        v(PolicyQueryAnswerDefect.ABSENT_ALLOW_STAYS, 15, 16, 18, 20, 38),
        v(PolicyQueryAnswerDefect.ABSENT_COMPLETE, 15, 20, 24, 31, 38, 39, 40),
        v(PolicyQueryAnswerDefect.UNCONSIDERED_UNSORTED, 15, 24, 31),
        v(PolicyQueryAnswerDefect.UNCONSIDERED_OTHER_ACTIONS, 15, 24, 31, 50),
        v(PolicyQueryAnswerDefect.UNCONSIDERED_OTHER_TYPES, 15, 24, 31),
        v(PolicyQueryAnswerDefect.UNCONSIDERED_ALLOWANCE_COUNTS, 15, 24, 31),
        v(PolicyQueryAnswerDefect.UNCONSIDERED_PROHIBITION_MISSING, 15, 24, 31),
        v(PolicyQueryAnswerDefect.UNCONSIDERED_PROHIBITION_KEEPS_ALLOW, 15, 24, 31, 38, 39, 40),
        v(PolicyQueryAnswerDefect.DECISION_HIDE_AS_DENY, 14, 15),
        v(PolicyQueryAnswerDefect.DECISION_ALLOWANCE_BEATS_PROHIBITION, 14, 15, 16, 23, 24, 30, 31),
        v(PolicyQueryAnswerDefect.DECISION_WITHOUT_MODEL, 14, 15, 18, 20, "ISO-10"),
        v(PolicyQueryAnswerDefect.QUERY_UNCHECKED, 16, 20, 29, 36, 38, 45, 46, 47, 48, 49, "ISO-10"),
        v(PolicyQueryAnswerDefect.QUERY_FOR_SELF, 14, 16, 19, 20, 21, 22, 24, 29, 37, 38, 39, 41, 42, 43, 44, 45, 46,
            48, 50, 51, "ISO-10"),
        v(PolicyQueryAnswerDefect.QUERY_PROHIBITION_IGNORED, 16),
        v(PolicyQueryAnswerDefect.QUERY_FAILS_THE_CALL, 16, 38, 45),
        v(PolicyQueryAnswerDefect.INACTIVE_IGNORED, 18, 25, 32, 38, 50),
        v(PolicyQueryAnswerDefect.INACTIVE_STATUS_MISSING, 18, 50),
        v(PolicyQueryAnswerDefect.INACTIVE_STATUS_ON_ACTIVE, 18, 50),
        v(PolicyQueryAnswerDefect.INACTIVE_REASON, 18, 50),
        v(PolicyQueryAnswerDefect.INACTIVE_CODE, 18, 25, 32, 51),
        v(PolicyQueryAnswerDefect.CHECK_REVERSED, 14, 15, 16, 18, 38, 50),
        v(PolicyQueryAnswerDefect.CHECK_DROPS_LAST, 14, 15, 16, 17, 18, 37, 38, 44, 45, 50, 51, "ISO-10"),
        v(PolicyQueryAnswerDefect.CHECK_BATCH_UNLIMITED, 17),
        v(PolicyQueryAnswerDefect.CHECK_BATCH_REJECTS_MAX, 17),
        v(PolicyQueryAnswerDefect.CHECK_BATCH_MAX_PLUS_ONE, 17),
        v(PolicyQueryAnswerDefect.CHECK_BATCH_EMPTY_REJECTED, 17),
        v(PolicyQueryAnswerDefect.MATCHED_ONLY_DECIDING, 19),
        v(PolicyQueryAnswerDefect.MATCHED_FIRST_ONLY, 19, 22, 41),
        v(PolicyQueryAnswerDefect.MATCHED_OBJECT_IGNORED, 19),
        v(PolicyQueryAnswerDefect.REASON_ALWAYS, 19),
        v(PolicyQueryAnswerDefect.REASON_NEVER, 19),
        v(PolicyQueryAnswerDefect.REASON_ON_ALLOW, 19),
        v(PolicyQueryAnswerDefect.DEPTH_ZERO, 21, 43),
        v(PolicyQueryAnswerDefect.DEPTH_PLUS_ONE, 21, 43),
        v(PolicyQueryAnswerDefect.LIMIT_DEPTH_OFF_BY_ONE, 21),
        v(PolicyQueryAnswerDefect.LIMIT_EFFORT_OFF_BY_ONE, 21),
        v(PolicyQueryAnswerDefect.LIMIT_CODE_LOST, 21, 28, 35, 50),
        v(PolicyQueryAnswerDefect.LIMIT_FAILED_ALLOWS, 21, 50),
        v(PolicyQueryAnswerDefect.PATH_MISSING, 22, 42, 43),
        v(PolicyQueryAnswerDefect.PATH_ON_PLAIN, 22),
        v(PolicyQueryAnswerDefect.PATH_FROM_IDENTITY, 22, 42, 43),
        v(PolicyQueryAnswerDefect.PATH_DIRECTION_LOST, 22, 42),
        v(PolicyQueryAnswerDefect.PATH_NOT_REQUIRED, 22),
        v(PolicyQueryAnswerDefect.PATH_END_NOT_CHECKED, 22),
        v(PolicyQueryAnswerDefect.LIST_UNSORTED, 23, 30),
        v(PolicyQueryAnswerDefect.LIST_DESCENDING, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 37, 39, 40,
            "ISO-10"),
        v(PolicyQueryAnswerDefect.LIST_UNREADABLE_LISTED, 23, 28, 30, 35, 40),
        v(PolicyQueryAnswerDefect.LIST_PROHIBITION_IGNORED, 23, 24, 30, 31),
        v(PolicyQueryAnswerDefect.LIST_NOT_RESTRICTED, 23, 24, 26, 30, 31, 33, 37, 39, 40),
        v(PolicyQueryAnswerDefect.LIST_WITHOUT_MODEL, 23, 24, 26, 30, 31, 33, 37, 39, 40, "ISO-10"),
        v(PolicyQueryAnswerDefect.LIST_POSSIBLE_DROPPED, 23, 24, 25, 26, 27, 28, 30, 31, 32, 33, 34, 35, 39, 40, 46,
            47, 51, "ISO-10"),
        v(PolicyQueryAnswerDefect.LIST_SELF_AS_ABSENT, 24, 37, 39),
        v(PolicyQueryAnswerDefect.LIST_CALLER_IDENTITY_AS_ABSENT, 31),
        v(PolicyQueryAnswerDefect.LIST_OWN_IDENTITY_AS_ABSENT, 24, 39),
        v(PolicyQueryAnswerDefect.PAGE_CURSOR_NEVER, 26, 27, 33, 34),
        v(PolicyQueryAnswerDefect.PAGE_CURSOR_ALWAYS, 23, 26, 27, 30, 33, 34),
        v(PolicyQueryAnswerDefect.PAGE_CURSOR_ON_FULL_PAGE, 26, 27, 33, 34),
        v(PolicyQueryAnswerDefect.PAGE_REPEATS_LAST, 26, 27, 33, 34),
        v(PolicyQueryAnswerDefect.PAGE_EMPTY_HAS_CURSOR, 26, 33),
        v(PolicyQueryAnswerDefect.LIMIT_ZERO_ACCEPTED, 26, 33, 46, 47),
        v(PolicyQueryAnswerDefect.LIMIT_NEGATIVE_ACCEPTED, 26, 33),
        v(PolicyQueryAnswerDefect.LIMIT_ABOVE_MAX_ACCEPTED, 26, 33, 46, 47),
        v(PolicyQueryAnswerDefect.LIMIT_MAX_REJECTED, 26, 33, 46, 47),
        v(PolicyQueryAnswerDefect.LIMIT_DEFAULT_UNBOUNDED, 26, 33),
        v(PolicyQueryAnswerDefect.LIMIT_DEFAULT_PLUS_ONE, 26, 33),
        v(PolicyQueryAnswerDefect.SCAN_UNBOUNDED, 27, 34),
        v(PolicyQueryAnswerDefect.SCAN_PLUS_ONE, 27, 34),
        v(PolicyQueryAnswerDefect.SCAN_MINUS_ONE, 27, 34),
        v(PolicyQueryAnswerDefect.SCAN_EMPTY_PAGE_ENDS, 27, 34),
        v(PolicyQueryAnswerDefect.FAIL_PARTIAL, 28, 35),
        v(PolicyQueryAnswerDefect.FAIL_CODE_GENERIC, 28, 35),
        v(PolicyQueryAnswerDefect.FAIL_READABILITY_SKIPPED, 28, 35),
        v(PolicyQueryAnswerDefect.FAIL_UNREADABLE_DECIDED, 28, 35),
        v(PolicyQueryAnswerDefect.FORM_ATTRIBUTE_UNCHECKED, 29, 36, 46, 47),
        v(PolicyQueryAnswerDefect.FORM_CALCULATED_UNCHECKED, 29, 36),
        v(PolicyQueryAnswerDefect.FORM_RELATION_TYPE_UNCHECKED, 29, 36),
        v(PolicyQueryAnswerDefect.FORM_TARGET_UNCHECKED, 29, 36),
        v(PolicyQueryAnswerDefect.NO_MODEL_ALLOWS, 37, "ISO-10"),
        v(PolicyQueryAnswerDefect.NO_MODEL_LISTS, 37, 48, "ISO-10"),
        v(PolicyQueryAnswerDefect.NO_MODEL_NAMES_MODEL, 37, 48, "ISO-10"),
        v(PolicyQueryAnswerDefect.ABSENT_WITHOUT_RULE_COMPLETE, 38, 39, 40),
        v(PolicyQueryAnswerDefect.REFUSED_COMPLETE, 38),
        v(PolicyQueryAnswerDefect.FAILED_COMPLETE, 50),
        v(PolicyQueryAnswerDefect.FAILED_MATCHED, 50),
        v(PolicyQueryAnswerDefect.FAILED_REASON, 50),
        v(PolicyQueryAnswerDefect.FAILED_UNCONSIDERED_EMPTY, 50),
        v(PolicyQueryAnswerDefect.INACTIVE_COMPLETE, 38, 50),
        v(PolicyQueryAnswerDefect.INACTIVE_MATCHED, 50),
        v(PolicyQueryAnswerDefect.INACTIVE_UNCONSIDERED_EMPTY, 50),
        v(PolicyQueryAnswerDefect.INACTIVE_LIMITS, 50),
        v(PolicyQueryAnswerDefect.MATCHED_UNSORTED, 41),
        v(PolicyQueryAnswerDefect.MATCHED_CASE_INSENSITIVE, 41),
        v(PolicyQueryAnswerDefect.MATCHED_UTF16_ORDER, 41),
        v(PolicyQueryAnswerDefect.MATCHED_PERMISSION_LOST, 41),
        v(PolicyQueryAnswerDefect.MATCHED_PERMISSION_INVENTED, 41),
        v(PolicyQueryAnswerDefect.MATCHED_ROLE_ON_PLAIN, 41),
        v(PolicyQueryAnswerDefect.MATCHED_PER_PERMISSION, 41),
        v(PolicyQueryAnswerDefect.MATCHED_UNCONSIDERED_LISTED, 41, 50),
        v(PolicyQueryAnswerDefect.PATH_REVERSE_SWAPPED, 22, 42),
        v(PolicyQueryAnswerDefect.DEPTH_IS_PATH_LENGTH, 43),
        v(PolicyQueryAnswerDefect.SIDE_WITH_MORE_RELATIONS, 43),
        v(PolicyQueryAnswerDefect.CHECK_FORM_UNCHECKED, 44, 45),
        v(PolicyQueryAnswerDefect.EXPLAIN_FORM_UNCHECKED, 44, 45),
        v(PolicyQueryAnswerDefect.CHECK_FORM_AS_ENTRY, 44, 45),
        v(PolicyQueryAnswerDefect.CHECK_QUERY_BEFORE_FORM, 16, 38, 45),
        v(PolicyQueryAnswerDefect.EXPLAIN_FORM_BEFORE_QUERY, 45),
        v(PolicyQueryAnswerDefect.LIST_FORM_BEFORE_QUERY, 46, 47),
        v(PolicyQueryAnswerDefect.NO_MODEL_IDENTITIES_EMPTY, 49, "ISO-10"),
        v(PolicyQueryAnswerDefect.NO_MODEL_OTHER_EMPTY, 48),
        v(PolicyQueryAnswerDefect.CALLER_INACTIVE_ALLOWED, 51),
        v(PolicyQueryAnswerDefect.CALLER_INACTIVE_OWN_ALLOWED, 51),
        v(PolicyQueryAnswerDefect.CALLER_INACTIVE_AS_DENY, 51),
        v(PolicyQueryAnswerDefect.CALLER_INACTIVE_AFTER_FORM, 46, 47, 51),
        v(PolicyQueryAnswerDefect.ACTIVE_FALLS_BACK_CHECK, "ISO-10"),
        v(PolicyQueryAnswerDefect.ACTIVE_FALLS_BACK_EXPLAIN, "ISO-10"),
        v(PolicyQueryAnswerDefect.ACTIVE_FALLS_BACK_OBJECTS, "ISO-10"),
        v(PolicyQueryAnswerDefect.ACTIVE_FALLS_BACK_IDENTITIES, "ISO-10"),
        v(PolicyQueryAnswerDefect.DEPTH_OBJECT_SIDE_ONLY, 43),
        v(PolicyQueryAnswerDefect.LIST_CALLER_ONLY_COMPLETE, 40),
        v(PolicyQueryAnswerDefect.LIST_IGNORES_TENANT, "ISO-10"),
    )

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `eine eingespielte Verletzung faerbt genau die Szenarien rot, die ihre Zusage pruefen`() = violations.map {
        DynamicTest.dynamicTest("${it.defect}") {
            val report = PolicyQueryMemoryContracts.run(null, it.defect)
            val detail = (report.failures + report.errors).joinToString("\n") { f -> "${f.fixtureId}: ${f.detail}" }
            assertEquals(emptyList<String>(), report.errors.map { f -> f.fixtureId }, "nicht beobachtbar: $detail")
            assertEquals(it.failing, report.failures.map { failure -> failure.fixtureId }.toSet(), detail)
        }
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `jedes Szenario ab PQP-SC-14 und ISO-10 ist durch eine Verletzung gedeckt`() = listOf(
        DynamicTest.dynamicTest(PolicyQueryScenarios.PORT_ID) {
            val covered = violations.flatMap { it.failing }.toSet()
            val all = PolicyQueryMemoryContracts.run(null).cases.map { it.fixtureId }.toSet()
                .filter { (it.removePrefix("PQP-SC-").toIntOrNull() ?: FIRST_OF_THIS_LIST) >= FIRST_OF_THIS_LIST }
                .toSet()
            assertEquals(all, covered - "PQP-SC-01", "Szenarien ohne Verletzung, die sie rot färbt: ${all - covered}")
        },
    )

    @TestFactory
    fun `jede eingespielte Verletzung ist verbaut`() = PolicyQueryAnswerDefect.entries.map { defect ->
        DynamicTest.dynamicTest(defect.name) {
            assertTrue(violations.any { it.defect == defect }, "$defect ist nirgends eingespielt")
        }
    }

    private companion object {
        /** `PQP-SC-01` liest zusätzlich `rightsRelevant`; ab `PQP-SC-14` gilt allein diese Liste. */
        const val FIRST_OF_THIS_LIST = 14
    }
}
