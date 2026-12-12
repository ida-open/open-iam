package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.PARENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.accepted
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.obj
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Regeln eines Prozesses im Modell `process-profile`: Das geschützte Attribut `name` des Dokuments schreibt allein
 * der Prozess `workflow`/`confirm`, solange `name` `sichtbar` ist; `relation.create` über `document_unit` zu einer
 * Einheit mit `name` = `oben` erlauben die Regeln beider Prozesse, ein Verbot trifft den Prozess `workflow`/`other`;
 * `relation.delete` verbietet ein Verbot ohne Prozess für jeden. Die Prüffälle des Modells bestehen.
 */
class ProcessRuleDecisionTest {
    private val x = mapOf("packageId" to "workflow", "definitionId" to "confirm")
    private val y = x + ("definitionId" to "other")

    @Test
    fun `nur passende Prozessregeln erlauben Schreiben und das allgemeine Verbot gilt weiterhin`() {
        val model = processModel()
        ModelFixture.check(model).accepted()
        val confirm = PolicyProcess("workflow", "confirm")
        val other = confirm.copy(definitionId = "other")
        val wrongPackage = confirm.copy(packageId = "other-package")
        val attribute = Resource(ResourceKind.OBJECT, "document", DOCUMENT, attributeId = "name", explicit = true)
        assertEquals(Outcome.ALLOW, decide(model, "attribute.write", attribute, confirm))
        assertEquals(Outcome.DENY, decide(model, "attribute.write", attribute, wrongPackage))
        assertEquals(Outcome.DENY, decide(model, "attribute.write", attribute))
        val relation = DecisionFixture.relationResource("document_unit", PARENT)
        assertEquals(Outcome.ALLOW, decide(model, "relation.create", relation, confirm))
        assertEquals(Outcome.DENY, decide(model, "relation.create", relation, other))
        assertEquals(Outcome.DENY, decide(model, "relation.create", relation))
        assertEquals(Outcome.DENY, decide(model, "relation.delete", relation, confirm))
    }

    /** Entscheidung mit dem Prozess [process] als Subjekt, ohne ihn mit dem Principal der Fixtur. */
    private fun decide(model: Map<String, Any>, action: String, resource: Resource, process: PolicyProcess? = null):
        Outcome {
        val subject = process?.let { Subject(null, emptySet(), process = it) } ?: DecisionFixture.subject()
        val state = DecisionFixture.state().put("document", DOCUMENT, "name" to TypedValue.Text("sichtbar"))
            .put("org_unit", PARENT, "name" to TypedValue.Text("oben"))
        return DecisionFixture.outcome(model, DecisionFixture.request(action, resource, subject), state)
    }

    private fun processModel(): Map<String, Any> {
        val attribute = rule("write_confirm", "attribute.write") +
            mapOf("process" to x, "attributes" to listOf("name"), "condition" to equals("resource", "name", "sichtbar"))
        val scopedDeny = relation("deny_other", "relation.create", "PROHIBITION") + ("process" to y)
        val allDeny = relation("deny_delete", "relation.delete", "PROHIBITION")
        val rules = listOf(attribute, scopedDeny, allDeny,
            relation("create_confirm", "relation.create") + ("process" to x),
            relation("create_other", "relation.create") + ("process" to y),
            relation("delete_confirm", "relation.delete") + ("process" to x))
        val cases = listOf(case("x-attribute", "ALLOW", "attribute.write", x),
            case("y-attribute", "DENY", "attribute.write", y), case("principal", "DENY", "attribute.write"),
            case("x-create", "ALLOW", "relation.create", x), case("y-create", "DENY", "relation.create", y),
            case("all-delete", "DENY", "relation.delete", x))
        val protected = listOf(mapOf("typeId" to "document", "attributeId" to "name", "onDenied" to "DENY"))
        return ModelFixture.model(rules, protected, cases)
    }

    private fun rule(id: String, action: String, effect: String = "ALLOWANCE"): Map<String, Any> =
        mapOf("ruleId" to id, "actions" to listOf(action), "effect" to effect,
            "resource" to mapOf("typeId" to "document"))

    private fun relation(id: String, action: String, effect: String = "ALLOWANCE") =
        rule(id, action, effect) + mapOf("relationTypes" to listOf("document_unit"),
            "target" to mapOf("condition" to equals("target", "name", "oben")))

    private fun equals(source: String, attribute: String, value: String) =
        op("eq", attr(source, attribute), text(value))

    private fun case(id: String, expected: String, action: String, process: Map<String, String>? = null):
        Map<String, Any> {
        val state = ModelFixture.state(objects = listOf(obj("document", DOCUMENT, mapOf("name" to "sichtbar")),
            obj("org_unit", PARENT, mapOf("name" to "oben"))))
        val request = mutableMapOf<String, Any>("resource" to ModelFixture.objectResource(), "action" to action)
        if (process == null) {
            request["principal"] = mapOf("issuer" to ModelFixture.ISSUER, "principalId" to ModelFixture.PRINCIPAL)
        } else {
            request["process"] = process
        }
        if (action == "attribute.write") request["attributeId"] = "name"
        if (action.startsWith("relation.")) {
            request["relationTypeId"] = "document_unit"
            request["targetRef"] = PARENT.toString()
        }
        return mapOf("caseId" to id, "expected" to expected, "request" to request, "state" to state)
    }
}
