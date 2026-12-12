package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.Subject
import io.github.pt9912.openiam.blf.api.TestOutcome
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.DecisionFixture.AT
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.ISSUER
import io.github.pt9912.openiam.blf.policy.ModelFixture.PRINCIPAL
import io.github.pt9912.openiam.blf.policy.ModelFixture.accepted
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.obj
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

/**
 * Dieselbe Präzedenz in Modellprüfung (Prüffälle) und Entscheidung: Typfragen und ein konkretes Verbot, und die
 * Aufwandsgrenze nach einer Erlaubnis. Das Dokument trägt `name` = `Ada Lovelace`.
 */
class TypeQuestionPrecedenceTest {
    @Test
    fun `Typfragen und konkretes Verbot haben in Compiler und Policy dieselbe Praezedenz`() {
        val rules = listOf(
            rule("unbedingt_lesen", "object.read"),
            rule("objektverbot", "object.read", op("exists", attr("resource", "name")), prohibited = true),
            rule("typ_unbekannt", "object.update", op("isNull", attr("resource", "name"))),
        )
        val model = ModelFixture.model(rules, emptyList(), listOf(
            case("objektverbot", "object.read", "DENY"),
            case("typverbot", "object.read", "DENY", kind = "ALL_OF_TYPE"),
            case("moeglich", "object.read", "ALLOW", kind = "ANY_OF_TYPE"),
            case("kein_typrecht", "object.update", "DENY", kind = "ALL_OF_TYPE"),
        ))
        ModelFixture.check(model).accepted()
        assertEquals(Outcome.DENY, decide(model, "object.read", DecisionFixture.objectResource()).outcome)
        assertEquals(Outcome.DENY, decide(model, "object.read", type(ResourceKind.ALL_OF_TYPE)).outcome)
        assertEquals(Outcome.ALLOW, decide(model, "object.read", type(ResourceKind.ANY_OF_TYPE)).outcome)
        assertEquals(Outcome.DENY, decide(model, "object.update", type(ResourceKind.ALL_OF_TYPE)).outcome)
    }

    @Test
    fun `Auswertungsgrenze hat nach einer Erlaubnis Vorrang in Compiler und Policy`() {
        val rules = listOf(rule("erlaubt", "object.read"), rule("zweite_regel", "object.read", permits("read")))
        val permissions = (0..10_000).map { "p-$it" }
        val trial = ModelFixture.check(ModelFixture.model(rules, emptyList(),
            listOf(case("limit", "object.read", "ALLOW", permissions = permissions))))
        assertEquals(TestOutcome.FAILED, trial.testResults.single().actual)
        assertFalse(trial.testResults.single().passed)
        val accepted = ModelFixture.model(rules, emptyList(), listOf(case("klein", "object.read", "ALLOW")))
        ModelFixture.check(accepted).accepted()
        val call = Call(AT, permissions.toSet(), "korrelation")
        val decision = decide(accepted, "object.read", DecisionFixture.objectResource(), call)
        assertEquals(Outcome.FAILED, decision.outcome)
        assertEquals(ErrorCode.POLICY_LIMIT_EXCEEDED, decision.code)
    }

    private fun type(kind: ResourceKind) = Resource(kind, "document")

    /** Entscheidung für den Principal ohne Identität und Rolle, mit [call] als Aufruf. */
    private fun decide(model: Map<String, Any>, action: String, resource: Resource, call: Call? = null) =
        DecisionFixture.decide(model, DecisionFixture.request(action, resource,
            Subject(Principal(ISSUER, PRINCIPAL, "USER"), emptySet()), call), document())

    private fun document() =
        DecisionFixture.state().put("document", DOCUMENT, "name" to TypedValue.Text("Ada Lovelace")).view()

    private fun rule(id: String, action: String, condition: Any? = null, prohibited: Boolean = false):
        Map<String, Any> {
        val fields = mapOf("ruleId" to id, "effect" to if (prohibited) "PROHIBITION" else "ALLOWANCE",
            "actions" to listOf(action), "resource" to mapOf("typeId" to "document"))
        return if (condition == null) fields else fields + ("condition" to condition)
    }

    private fun permits(permission: String) = op("containsItem", attr("call", "permissions"), text(permission))

    private fun case(
        id: String, action: String, expected: String, kind: String = "OBJECT",
        permissions: List<String> = listOf("read"),
    ): Map<String, Any> {
        val state = ModelFixture.state(objects = listOf(obj("document", DOCUMENT, mapOf("name" to "Ada Lovelace"))))
        val resource =
            if (kind == "OBJECT") ModelFixture.objectResource() else mapOf("kind" to kind, "typeId" to "document")
        val request = mapOf("action" to action, "principal" to mapOf("issuer" to ISSUER, "principalId" to "probe"),
            "resource" to resource)
        return mapOf("caseId" to id, "expected" to expected, "state" to state, "request" to request,
            "call" to mapOf("time" to "2099-01-01T00:00:00Z", "permissions" to permissions))
    }
}
