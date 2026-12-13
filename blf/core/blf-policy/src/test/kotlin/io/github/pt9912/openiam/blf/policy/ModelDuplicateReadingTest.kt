package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.STATE
import io.github.pt9912.openiam.blf.policy.ModelFixture.case
import io.github.pt9912.openiam.blf.policy.ModelFixture.check
import io.github.pt9912.openiam.blf.policy.ModelFixture.edge
import io.github.pt9912.openiam.blf.policy.ModelFixture.identity
import io.github.pt9912.openiam.blf.policy.ModelFixture.model
import io.github.pt9912.openiam.blf.policy.ModelFixture.obj
import io.github.pt9912.openiam.blf.policy.ModelFixture.readRule
import io.github.pt9912.openiam.blf.policy.ModelFixture.rejected
import io.github.pt9912.openiam.blf.policy.ModelFixture.rule
import io.github.pt9912.openiam.blf.policy.ModelFixture.state
import io.github.pt9912.openiam.blf.policy.ModelFixture.violation
import org.junit.jupiter.api.Test

/**
 * Ein Doppel liest die Werte, die es vergleicht, und sonst nichts: Trägt der doppelte Eintrag einen weiteren Verstoß
 * an einem anderen Feld, nennt der Bericht das Doppel und den weiteren Verstoß.
 *
 * @spec SPEC-387 Nr. 9 b) (4)
 */
class ModelDuplicateReadingTest {
    private val rules = "$.policyModel.rules"
    private val protectedList = "$.policyModel.protectedAttributes"
    private val cases = "$.policyModel.testCases"

    @Test
    fun `doppelte ruleId neben einem weiteren Verstoss der Regel`() {
        val second = rule("read_doc", "nope") + ("permission" to "doc.read")
        check(model(rules = listOf(readRule(), second))).rejected(
            violation("$rules[1].actions[0]", "read_doc"), violation("$rules[1].ruleId", "read_doc"),
        )
    }

    @Test
    fun `doppelter Schluessel geschuetzter Attribute neben einem Verstoss von onDenied`() {
        val first = mapOf("typeId" to "document", "attributeId" to "name", "onDenied" to "HIDE")
        check(model(protected = listOf(first, first + ("onDenied" to "MAYBE")))).rejected(
            violation("$protectedList[1]"), violation("$protectedList[1].onDenied"),
        )
    }

    @Test
    fun `doppelte caseId neben einem weiteren Verstoss des Prueffalls`() {
        check(model(cases = listOf(case(), case(expected = "MAYBE")))).rejected(
            violation("$cases[1].caseId"), violation("$cases[1].expected"),
        )
    }

    @Test
    fun `doppelte Eintraege der Ausgangslage neben einem weiteren Verstoss des Eintrags`() {
        val object0 = obj("document", DOCUMENT)
        check(model(cases = listOf(case(state = state(objects = listOf(
            object0, object0 + ("attributes" to mapOf("rank" to "x")),
        )))))).rejected(violation("$STATE.objects[1]"), violation("$STATE.objects[1].attributes.rank"))
        val identity = identity()
        check(model(cases = listOf(case(state = state(identities = listOf(
            identity, identity + ("kind" to "nope"),
        )))))).rejected(violation("$STATE.identities[1].identityId"), violation("$STATE.identities[1].kind"))
        val relation = edge("document_unit", DOCUMENT, ModelFixture.UNIT)
        check(model(cases = listOf(case(state = state(relations = listOf(
            relation, relation + ("dormant" to "x"),
        )))))).rejected(violation("$STATE.relations[1]"), violation("$STATE.relations[1].dormant"))
    }
}
