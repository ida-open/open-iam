package io.github.pt9912.openiam.blf.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/** Die Typen der Ergebnisse von `PolicyQueryPort` (SPEC-387 Nr. 9) tragen die Felder und Namen der Spezifikation. */
class PolicyQueryTypesTest {
    @Test
    fun `die Inhaltsfehler eines Modells nennen die beiden Codes der Spezifikation`() {
        assertEquals("POLICY_RELATION_TARGET_MISSING", ErrorCode.valueOf("POLICY_RELATION_TARGET_MISSING").name)
        assertEquals("RULE_PACKAGE_REJECTED", ErrorCode.valueOf("RULE_PACKAGE_REJECTED").name)
    }

    @Test
    fun `ein Prueffall erwartet nie FAILED, ein Ergebnis kennt es`() {
        assertEquals(listOf("ALLOW", "DENY", "HIDE"), TestExpectation.entries.map { it.name })
        assertEquals(listOf("ALLOW", "DENY", "HIDE", "FAILED"), TestOutcome.entries.map { it.name })
    }

    @Test
    fun `eine zutreffende Regel ohne Beziehungsweg traegt keinen path, eine mit leerem Weg eine leere Liste`() {
        val withoutPath = MatchedRule(ruleId = "r", effect = RuleEffect.ALLOWANCE)
        assertNull(withoutPath.path)
        assertEquals(emptyList<PathStep>(), withoutPath.copy(path = emptyList()).path)
    }

    @Test
    fun `die Richtungen eines Wegschritts sind FORWARD und REVERSE`() {
        assertEquals(listOf("FORWARD", "REVERSE"), PathDirection.entries.map { it.name })
    }
}
