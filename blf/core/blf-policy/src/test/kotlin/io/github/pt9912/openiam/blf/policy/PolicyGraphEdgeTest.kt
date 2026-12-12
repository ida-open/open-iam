package io.github.pt9912.openiam.blf.policy

import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.policy.DecisionFixture.OTHER_TENANT
import io.github.pt9912.openiam.blf.policy.DecisionFixture.TENANT
import io.github.pt9912.openiam.blf.policy.ModelFixture.DOCUMENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.IDENTITY
import io.github.pt9912.openiam.blf.policy.ModelFixture.PARENT
import io.github.pt9912.openiam.blf.policy.ModelFixture.UNIT
import io.github.pt9912.openiam.blf.policy.ModelFixture.accepted
import io.github.pt9912.openiam.blf.policy.ModelFixture.attr
import io.github.pt9912.openiam.blf.policy.ModelFixture.obj
import io.github.pt9912.openiam.blf.policy.ModelFixture.op
import io.github.pt9912.openiam.blf.policy.ModelFixture.step
import io.github.pt9912.openiam.blf.policy.ModelFixture.text
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/**
 * Wegauswertung des Graphmodells `graph-policy` (POL-E2E-001, -004, -006, -011): Lesen eines Dokuments mit der
 * Berechtigung [PERMISSION] über `document_unit`, eine oder mehrere `org_unit_parent` und `identity_unit` rückwärts,
 * wenn `subject.department` `review` ist. Die Prüffälle des Modells bestehen.
 */
class PolicyGraphEdgeTest {
    private val model = GraphModel.model()

    @Test
    fun `ruhende oder fremde Kante ersetzt keinen wirksamen Weg`() {
        ModelFixture.check(model).accepted()
        val policy = DecisionFixture.policy(DecisionFixture.Catalog(
            mapOf(TENANT to DecisionFixture.stand(model), OTHER_TENANT to DecisionFixture.stand(model)),
        ))
        fun decide(state: DecisionFixture.State, tenant: TenantId = TENANT) =
            policy.decide(state.view(tenant), DecisionFixture.request(subject = subject, tenant = tenant)).outcome
        assertEquals(Outcome.DENY, decide(graph(dormant = true)))
        assertEquals(Outcome.ALLOW, decide(graph()))
        assertEquals(Outcome.DENY, decide(graph(parent = false)))
        assertEquals(Outcome.ALLOW, decide(graph(), OTHER_TENANT))
    }

    private val subject = DecisionFixture.subject(roles = listOf(DecisionFixture.grant(PERMISSION)))

    /**
     * Dokument, Einheit [UNIT] unter [PARENT] und die Identität in [PARENT] mit `department` = `review`; [dormant]
     * lässt `document_unit` ruhen, ohne [parent] fehlt `org_unit_parent`.
     */
    private fun graph(dormant: Boolean = false, parent: Boolean = true) = DecisionFixture.state()
        .put("document", DOCUMENT, "name" to TypedValue.Text("sichtbar"))
        .put("org_unit", UNIT, "name" to TypedValue.Text("unten"))
        .put("org_unit", PARENT, "name" to TypedValue.Text("oben"))
        .put("identity", IDENTITY, "department" to TypedValue.Text("review"))
        .link("document_unit", DOCUMENT, UNIT, dormant)
        .link("identity_unit", IDENTITY, PARENT)
        .apply { if (parent) link("org_unit_parent", UNIT, PARENT) }

    /** Regeln und Prüffälle des Graphmodells `graph-policy`. */
    private object GraphModel {
        private val sourcePath = listOf(step("document_unit"), step("org_unit_parent", repeat = "ONE_OR_MORE"),
            step("identity_unit", "REVERSE"))
        private val targetPath =
            listOf(step("org_unit_parent", repeat = "ZERO_OR_MORE"), step("identity_unit", "REVERSE"))

        fun model(): Map<String, Any> = ModelFixture.model(
            listOf(readRule(), targetRule(), prohibition()), emptyList(),
            listOf(case("role-and-path", "ALLOW"), case("without-role", "DENY", assigned = false),
                case("without-subject", "DENY", principalLinked = false), case("dormant-edge", "DENY", dormant = true),
                case("target", "ALLOW", target = true), case("prohibition", "DENY", target = true, forbid = true)),
        )

        private fun readRule() = rule("read", "object.read") + mapOf(
            "permission" to PERMISSION, "path" to sourcePath,
            "condition" to op("eq", attr("subject", "department"), text("review")),
        )

        private fun targetRule() = rule("relate", "relation.create") + mapOf(
            "permission" to PERMISSION, "relationTypes" to listOf("document_unit"),
            "target" to mapOf("typeId" to "org_unit", "path" to targetPath,
                "condition" to op("eq", attr("target", "name"), text("oben"))),
        )

        private fun prohibition() = rule("block", "relation.create", "PROHIBITION") + mapOf(
            "target" to mapOf("condition" to op("eq", attr("resource", "name"), text("verboten"))),
        )

        private fun rule(id: String, action: String, effect: String = "ALLOWANCE"): Map<String, Any> =
            mapOf("ruleId" to id, "actions" to listOf(action), "effect" to effect,
                "resource" to mapOf("typeId" to "document"))

        private fun case(
            name: String, expected: String, assigned: Boolean = true, principalLinked: Boolean = true,
            dormant: Boolean = false, target: Boolean = false, forbid: Boolean = false,
        ): Map<String, Any> {
            val principal = mapOf("issuer" to ModelFixture.ISSUER, "principalId" to ModelFixture.PRINCIPAL)
            val identity = ModelFixture.identity(attributes = mapOf("department" to "review"))
            val role = ModelFixture.role(listOf(PERMISSION), if (assigned) listOf(IDENTITY) else emptyList())
            val state = ModelFixture.state(
                identities = listOf(identity), roles = listOf(role),
                principals = if (principalLinked) listOf(ModelFixture.principal()) else emptyList(),
                objects = listOf(obj("document", DOCUMENT, mapOf("name" to if (forbid) "verboten" else "sichtbar")),
                    obj("org_unit", UNIT, mapOf("name" to "unten")), obj("org_unit", PARENT, mapOf("name" to "oben"))),
                relations = listOf(ModelFixture.edge("document_unit", DOCUMENT, UNIT, dormant),
                    ModelFixture.edge("org_unit_parent", UNIT, PARENT),
                    ModelFixture.edge("identity_unit", IDENTITY, PARENT)),
            )
            val request = mapOf("principal" to principal, "action" to if (target) "relation.create" else "object.read",
                "resource" to ModelFixture.objectResource())
            val relation = mapOf("relationTypeId" to "document_unit", "targetRef" to PARENT.toString())
            return mapOf("caseId" to name, "expected" to expected, "state" to state,
                "request" to if (target) request + relation else request)
        }
    }

    private companion object {
        const val PERMISSION = "document:read"
    }
}
