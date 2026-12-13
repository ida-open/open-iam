package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.testing.memory.PolicyQueryDefect
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

/**
 * Jedes Szenario von `PolicyQueryPort` wird rot, wenn das Testdouble die Zusage bricht, die es prüft:
 * je Verletzung genau die Szenarien, die rot werden müssen. Die Menge ist gleich, nicht Teilmenge:
 * ein weiteres rotes Szenario nennt eine Kopplung, ein fehlendes ein Szenario, das die Zusage nicht prüft. Eine
 * Kopplung ist gewollt, wo ein Szenario dieselbe Hilfe oder dieselbe Frage nutzt:
 * - `CHECK_PERMISSION_WITHOUT_ACTIVE`: `PQP-SC-01` bis `-04` und `-06` rufen `checkModel` im Mandanten, solange kein
 *   Modell aktiv ist; `PQP-SC-05` ruft es zudem für die Installation, die kein aktives Modell trägt.
 * - `CHECK_PERMISSION_UNCHECKED`, `SIMULATE_PERMISSION_UNCHECKED`: `PQP-SC-05` und `PQP-SC-13` fragen auch ohne die
 *   Erlaubnis, mit ungültiger Form bzw. zu langem Stapel.
 * - `REF_UNKNOWN_ACCEPTED`: `PQP-SC-04` und `PQP-SC-12` fragen mit unbekannter Referenz, einmal ohne aktives Modell,
 *   einmal mit der Erlaubnis.
 * - `SIM_REVERSED`: jedes Szenario mit mehreren verschiedenen Einträgen; `SIM_DROPS_LAST`: jedes, das die Länge der
 *   Antwort liest (`PQP-SC-06`, `-07` bis `-13`).
 * - `SIM_ACTIVATES_DRAFT`: Der Entwurf nennt die Erlaubnis `policy.model.simulate` nicht, ein Aufruf danach ist
 *   `ACCESS_DENIED` (`PQP-SC-05`, `-12`, `-13`).
 * - `ISO-10` ruft `checkModel` und `simulate` unter vier Geltungsräumen: `CHECK_PERMISSION_WITHOUT_ACTIVE`
 *   (Verwaltungskontext ohne aktiven Stand), `REF_DIGEST_IGNORED`, `REF_SCOPE_IGNORED`, `REF_UNKNOWN_ACCEPTED` (fremde
 *   Stände), `SIM_DROPS_LAST` und `SIM_ACTIVE_WITHOUT_MODEL` (Antwort von `simulate`), `CHECK_PERMISSION_UNCHECKED`
 *   (B trägt die Erlaubnis nicht), `SIMULATE_PERMISSION_UNCHECKED` (B) und `SIMULATE_WITHOUT_ACTIVE` (C), dazu
 *   `CHECK_MODEL_FALLS_BACK` und `SIMULATE_FALLS_BACK`: allein `ISO-10` fragt unter C ohne Stand, während B die
 *   Erlaubnis nicht und A sie trägt.
 * - `PROCESS_INCOMPLETE`: allein `PQP-SC-10` fragt für einen Prozess und liest `complete`.
 * - `BATCH_EMPTY_REJECTED`: `PQP-SC-51` ruft `simulate` mit leerer Liste.
 */
class PolicyQueryViolationTest {
    private companion object {
        /** Diese Liste gilt `checkModel` und `simulate`; ab `PQP-SC-14` hält die andere Liste die Verletzungen. */
        const val LAST_OF_THIS_LIST = 13
    }

    /** Ob die Kennung ein Szenario von `checkModel` oder `simulate` nennt (`PQP-SC-01` bis `-13`). */
    private fun ofThisList(fixtureId: String) =
        (fixtureId.removePrefix("PQP-SC-").toIntOrNull() ?: 0) in 1..LAST_OF_THIS_LIST

    private class Violation(val defect: PolicyQueryDefect, val failing: Set<String>)

    /** Eine Zahl nennt `PQP-SC-<Zahl>`, ein Text eine Kennung wie `ISO-10`. */
    private fun v(defect: PolicyQueryDefect, vararg failing: Any) =
        Violation(defect, failing.map { if (it is Int) "PQP-SC-%02d".format(it) else it.toString() }.toSet())

    private val violations = listOf(
        v(PolicyQueryDefect.RIGHTS_UNSORTED, 1),
        v(PolicyQueryDefect.RIGHTS_DUPLICATES, 1),
        v(PolicyQueryDefect.RIGHTS_ATTRIBUTES_MISSING, 1),
        v(PolicyQueryDefect.RIGHTS_RELATIONS_MISSING, 1),
        v(PolicyQueryDefect.RIGHTS_PERMISSIONS_MISSING, 1),
        v(PolicyQueryDefect.ERRORS_DROPPED, 2),
        v(PolicyQueryDefect.ERRORS_WITHOUT_RULE_ID, 2),
        v(PolicyQueryDefect.ERRORS_WITHOUT_FIELD_PATH, 2),
        v(PolicyQueryDefect.ERRORS_CODE_GENERIC, 2),
        v(PolicyQueryDefect.ERRORS_LEAK_VALUE, 2),
        v(PolicyQueryDefect.ERRORS_UNSORTED, 2),
        v(PolicyQueryDefect.ERRORS_DESCENDING, 2),
        v(PolicyQueryDefect.ERRORS_DUPLICATES, 2),
        v(PolicyQueryDefect.ERRORS_UTF16_ORDER, 2),
        v(PolicyQueryDefect.ERRORS_MISSING_LAST, 2),
        v(PolicyQueryDefect.ERRORS_CODE_BEFORE_FIELD, 2),
        v(PolicyQueryDefect.ERRORS_CODE_BY_ORDINAL, 2),
        v(PolicyQueryDefect.RESULTS_WITH_CONTENT_ERRORS, 2),
        v(PolicyQueryDefect.RESULTS_SORTED, 3),
        v(PolicyQueryDefect.RESULTS_PASSED_ALWAYS, 3),
        v(PolicyQueryDefect.RESULTS_FAILED_PASSES, 3),
        v(PolicyQueryDefect.RESULTS_ACTUAL_IS_EXPECTED, 3),
        v(PolicyQueryDefect.RESULTS_FAILED_AS_DENY, 3),
        v(PolicyQueryDefect.RESULTS_HIDE_AS_DENY, 3),
        v(PolicyQueryDefect.RESULTS_HIDE_PASSES, 3),
        v(PolicyQueryDefect.CHECK_PERMISSION_UNCHECKED, 4, 5, "ISO-10"),
        v(PolicyQueryDefect.CHECK_PERMISSION_WITHOUT_ACTIVE, 1, 2, 3, 4, 5, 6, "ISO-10"),
        v(PolicyQueryDefect.CHECK_FORM_BEFORE_PERMISSION, 5),
        v(PolicyQueryDefect.PERMISSION_PROHIBITION_IGNORED, 4, 12),
        v(PolicyQueryDefect.REF_DIGEST_IGNORED, 5, "ISO-10"),
        v(PolicyQueryDefect.REF_VERSION_IGNORED, 5),
        v(PolicyQueryDefect.REF_SCOPE_IGNORED, 5, "ISO-10"),
        v(PolicyQueryDefect.REF_RULE_PACKAGE_ACCEPTED, 5),
        v(PolicyQueryDefect.REF_UNKNOWN_ACCEPTED, 4, 5, 12, "ISO-10"),
        v(PolicyQueryDefect.REF_LENGTH_SHORT, 6),
        v(PolicyQueryDefect.REF_PATTERN_NARROW, 6),
        v(PolicyQueryDefect.SIM_REVERSED, 7, 8, 9, 10, 11),
        v(PolicyQueryDefect.SIM_DROPS_LAST, 6, 7, 8, 9, 10, 11, 12, 13, "ISO-10"),
        v(PolicyQueryDefect.SIM_DIFFERS_NEVER, 7, 8, 9),
        v(PolicyQueryDefect.SIM_DIFFERS_ALWAYS, 7, 9),
        v(PolicyQueryDefect.SIM_ACTIVE_FROM_DRAFT, 7, 8, 9),
        v(PolicyQueryDefect.SIM_ACTIVE_WITHOUT_MODEL, 7, "ISO-10"),
        v(PolicyQueryDefect.SIM_ACTIVATES_DRAFT, 5, 8, 12, 13),
        v(PolicyQueryDefect.SIM_ACTIVE_ALWAYS_PRESENT, 9),
        v(PolicyQueryDefect.SIM_ABSENT_NOT_DIFFERS, 9),
        v(PolicyQueryDefect.SIM_ACTIVE_ABSENT_WITHOUT_RULE, 9),
        v(PolicyQueryDefect.SIM_DRAFT_WITHOUT_MODEL, 7),
        v(PolicyQueryDefect.SIM_DRAFT_MODEL_IS_ACTIVE, 7),
        v(PolicyQueryDefect.PROCESS_RULE_FOR_PRINCIPALS, 10),
        v(PolicyQueryDefect.PROCESS_ANY, 10),
        v(PolicyQueryDefect.PROCESS_PLAIN_ALLOWANCE, 10),
        v(PolicyQueryDefect.PROCESS_PROHIBITION_SKIPPED, 10),
        v(PolicyQueryDefect.PROCESS_PROHIBITION_ANY, 10),
        v(PolicyQueryDefect.PROCESS_INCOMPLETE, 10),
        v(PolicyQueryDefect.UNDECIDABLE_THROWS, 11),
        v(PolicyQueryDefect.UNDECIDABLE_ALLOWS, 11),
        v(PolicyQueryDefect.UNDECIDABLE_CODE_LOST, 11),
        v(PolicyQueryDefect.UNDECIDABLE_CODE_ACCESS_DENIED, 11),
        v(PolicyQueryDefect.UNDECIDABLE_BEHIND_ALLOWANCE, 3, 11),
        v(PolicyQueryDefect.SIMULATE_WITHOUT_ACTIVE, 12, "ISO-10"),
        v(PolicyQueryDefect.SIMULATE_PERMISSION_UNCHECKED, 12, 13, "ISO-10"),
        v(PolicyQueryDefect.SIMULATE_FORM_BEFORE_PERMISSION, 12),
        v(PolicyQueryDefect.SIMULATE_BATCH_BEFORE_PERMISSION, 13),
        v(PolicyQueryDefect.CHECK_MODEL_FALLS_BACK, "ISO-10"),
        v(PolicyQueryDefect.SIMULATE_FALLS_BACK, "ISO-10"),
        v(PolicyQueryDefect.BATCH_UNLIMITED, 13),
        v(PolicyQueryDefect.BATCH_REJECTS_MAX, 13),
        v(PolicyQueryDefect.BATCH_MAX_PLUS_ONE, 13),
        v(PolicyQueryDefect.BATCH_EMPTY_REJECTED, 13, 51),
    )

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `eine eingespielte Verletzung faerbt genau die Szenarien rot, die ihre Zusage pruefen`() = violations.map {
        DynamicTest.dynamicTest("${it.defect}") {
            val report = PolicyQueryMemoryContracts.run(it.defect)
            val detail = (report.failures + report.errors).joinToString("\n") { f -> "${f.fixtureId}: ${f.detail}" }
            assertEquals(emptyList<String>(), report.errors.map { f -> f.fixtureId }, "nicht beobachtbar: $detail")
            assertEquals(it.failing, report.failures.map { failure -> failure.fixtureId }.toSet(), detail)
        }
    }

    /** @spec SPEC-299 Nr. 2 c) */
    @TestFactory
    fun `jedes Szenario ist durch eine Verletzung gedeckt`() = listOf(
        DynamicTest.dynamicTest(PolicyQueryScenarios.PORT_ID) {
            val covered = violations.flatMap { it.failing }.filter(::ofThisList).toSet()
            val all = PolicyQueryMemoryContracts.run(null).cases.map { it.fixtureId }.toSet()
                .filter(::ofThisList).toSet()
            assertEquals(all, covered, "Szenarien ohne Verletzung, die sie rot färbt: ${all - covered}")
        },
    )

    @TestFactory
    fun `jede eingespielte Verletzung ist verbaut`() = PolicyQueryDefect.entries.map { defect ->
        DynamicTest.dynamicTest(defect.name) {
            assertTrue(violations.any { it.defect == defect }, "$defect ist nirgends eingespielt")
        }
    }
}
