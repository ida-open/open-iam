package io.github.pt9912.openiam.blf.api

import java.lang.reflect.Modifier
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

/**
 * Die Typen der Ergebnisse von `PolicyQueryPort` tragen die Felder der Spezifikation: Der Test liest
 * die Feldnamen von `PackageRef`, `ModelCheckReport`, `ModelContentError`, `ModelTestResult`, `RightsRelevant`,
 * `SimulationResult`, `PolicyLimits`, `PathStep`, `MatchedRule`, `QueryDecision`, `ObjectResult` und `IdentityResult`
 * und die Namen der Aufzählungen `TestExpectation`, `TestOutcome` und `PathDirection`; dass `model` und `active` fehlen
 * können, belegen die Konstruktoren mit `null`. Wann sie fehlen, Typen und Reihenfolge der Felder liest er nicht.
 */
class PolicyQueryTypesTest {
    private fun fieldsOf(type: Class<*>) =
        type.declaredFields.filterNot { Modifier.isStatic(it.modifiers) }.map { it.name }.toSet()

    /** @spec SPEC-387 Nr. 9 */
    @Test
    fun `ein Stand und der Bericht eines Modells nennen die Felder der Spezifikation`() {
        assertEquals(setOf("packageId", "version", "digest"), fieldsOf(PackageRef::class.java))
        assertEquals(
            setOf("contentErrors", "testResults", "rightsRelevant"), fieldsOf(ModelCheckReport::class.java),
        )
        assertEquals(setOf("code", "ruleId", "fieldPath"), fieldsOf(ModelContentError::class.java))
        assertEquals(
            setOf("caseId", "expected", "actual", "passed"), fieldsOf(ModelTestResult::class.java),
        )
        assertEquals(
            setOf("attributeIds", "relationTypeIds", "permissions"), fieldsOf(RightsRelevant::class.java),
        )
    }

    /** @spec SPEC-387 Nr. 1 und Nr. 9 */
    @Test
    fun `ein Ergebnis von simulate und die Grenzen nennen die Felder der Spezifikation`() {
        assertEquals(setOf("draft", "active", "differs"), fieldsOf(SimulationResult::class.java))
        assertEquals(setOf("depth", "effort"), fieldsOf(PolicyLimits::class.java))
        assertEquals(setOf("relationId", "direction", "fromId", "toId"), fieldsOf(PathStep::class.java))
        assertEquals(
            setOf("ruleId", "effect", "roleId", "assignmentId", "permission", "path", "undisclosed"),
            fieldsOf(MatchedRule::class.java),
        )
    }

    /** @spec SPEC-387 Nr. 1 */
    @Test
    fun `die Entscheidung und die Listen nennen die Felder der Spezifikation`() {
        assertEquals(
            setOf("outcome", "code", "complete", "unconsidered", "model"), fieldsOf(QueryDecision::class.java),
        )
        val lists = setOf("items", "nextCursor", "restrictedToReadable", "complete", "unconsidered", "model")
        assertEquals(lists, fieldsOf(ObjectResult::class.java))
        assertEquals(lists, fieldsOf(IdentityResult::class.java))
    }

    /** @spec SPEC-387 Nr. 9 c) und f) */
    @Test
    fun `model der Entscheidung und der beiden Listen und active von simulate koennen fehlen`() {
        val ref = PackageRef("p", "1", "d")
        val decision = QueryDecision(QueryOutcome.DENY, complete = true)
        assertNull(decision.model)
        assertNull(ObjectResult(emptyList<UUID>(), null, true, true, emptyList(), null).model)
        assertNull(IdentityResult(emptyList(), null, true, true, emptyList(), null).model)
        assertNull(SimulationResult(decision.copy(model = ref), null, true).active)
        assertEquals(ref, SimulationResult(decision.copy(model = ref), decision, true).draft.model)
    }

    /** @spec SPEC-387 Nr. 9 b) */
    @Test
    fun `die Inhaltsfehler eines Modells nennen die beiden Codes der Spezifikation`() {
        assertEquals("POLICY_RELATION_TARGET_MISSING", ErrorCode.valueOf("POLICY_RELATION_TARGET_MISSING").name)
        assertEquals("RULE_PACKAGE_REJECTED", ErrorCode.valueOf("RULE_PACKAGE_REJECTED").name)
    }

    /** @spec SPEC-387 Nr. 9 b) */
    @Test
    fun `ein Prueffall erwartet nie FAILED, ein Ergebnis kennt es`() {
        assertEquals(listOf("ALLOW", "DENY", "HIDE"), TestExpectation.entries.map { it.name })
        assertEquals(listOf("ALLOW", "DENY", "HIDE", "FAILED"), TestOutcome.entries.map { it.name })
    }

    /**
     * Die leere Liste für einen leeren Weg legt die Spezifikation nicht fest; sie gilt so im Code.
     *
     * @spec SPEC-387 Nr. 9 e)
     */
    @Test
    fun `eine zutreffende Regel ohne Beziehungsweg traegt keinen path, eine mit leerem Weg eine leere Liste`() {
        val withoutPath = MatchedRule(ruleId = "r", effect = RuleEffect.ALLOWANCE)
        assertNull(withoutPath.path)
        assertEquals(emptyList<PathStep>(), withoutPath.copy(path = emptyList()).path)
    }

    /** @spec SPEC-387 Nr. 9 */
    @Test
    fun `die Richtungen eines Wegschritts sind FORWARD und REVERSE`() {
        assertEquals(listOf("FORWARD", "REVERSE"), PathDirection.entries.map { it.name })
    }
}
