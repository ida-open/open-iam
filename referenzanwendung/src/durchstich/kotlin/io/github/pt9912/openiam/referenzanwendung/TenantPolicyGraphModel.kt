package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.DOCUMENT
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.DOCUMENT_ID
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.DOCUMENT_LINK
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.IDENTITY
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.PARENT
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.PERMISSION
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.ROLE
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.UNIT
import java.util.UUID

internal object TenantPolicyGraphModel {
    private val sourcePath = listOf(step(DOCUMENT_LINK), step("org_unit_parent", repeat = "ONE_OR_MORE"),
        step("identity_unit", "REVERSE"))
    private val targetPath = listOf(step("org_unit_parent", repeat = "ZERO_OR_MORE"), step("identity_unit", "REVERSE"))

    fun bytes(): ByteArray {
        val rules = listOf(readRule(), targetRule(), prohibition())
        val cases = listOf(case("role-and-path", "ALLOW"), case("without-role", "DENY", assigned = false),
            case("without-subject", "DENY", principalLinked = false), case("dormant-edge", "DENY", dormant = true),
            case("target", "ALLOW", target = true), case("prohibition", "DENY", target = true, forbid = true))
        return CanonicalJson.write(mapOf("formatVersion" to "1", "packageId" to "graph-policy", "version" to "1",
            "policyModel" to mapOf("rules" to rules, "protectedAttributes" to emptyList<String>(), "testCases" to cases)))
            .toByteArray()
    }

    private fun readRule() = rule("read", "object.read") + mapOf(
        "permission" to PERMISSION, "path" to sourcePath,
        "condition" to eq(attr("subject", "x_department"), literal("review")),
    )

    private fun targetRule() = rule("relate", "relation.create") + mapOf(
        "permission" to PERMISSION, "relationTypes" to listOf(DOCUMENT_LINK),
        "target" to mapOf("typeId" to "org_unit", "path" to targetPath, "condition" to eq(attr("target", "name"), literal("oben"))),
    )

    private fun prohibition() = rule("block", "relation.create", "PROHIBITION") + mapOf(
        "target" to mapOf("condition" to eq(attr("resource", "name"), literal("verboten"))),
    )

    private fun rule(id: String, action: String, effect: String = "ALLOWANCE"): Map<String, Any> =
        mapOf("ruleId" to id, "actions" to listOf(action), "effect" to effect, "resource" to mapOf("typeId" to DOCUMENT))

    private fun case(
        name: String, expected: String, assigned: Boolean = true, principalLinked: Boolean = true,
        dormant: Boolean = false, target: Boolean = false, forbid: Boolean = false,
    ): Map<String, Any> {
        val subject = mapOf("issuer" to "https://idp.example", "principalId" to "operator")
        val identity = mapOf("identityId" to IDENTITY.toString(), "kind" to "PERSON", "active" to true,
            "attributes" to mapOf("x_department" to "review"))
        val role = mapOf("roleId" to ROLE.toString(), "permissions" to listOf(PERMISSION), "owners" to emptyList<String>(),
            "assignedTo" to if (assigned) listOf(IDENTITY.toString()) else emptyList())
        val state = mapOf("identities" to listOf(identity), "roles" to listOf(role),
            "principals" to if (principalLinked) {
                listOf(subject + mapOf("identityId" to IDENTITY.toString(), "systemRoles" to emptyList<String>()))
            } else emptyList(),
            "objects" to listOf(obj(DOCUMENT, DOCUMENT_ID, if (forbid) "verboten" else "sichtbar"),
                obj("org_unit", UNIT, "unten"), obj("org_unit", PARENT, "oben")),
            "relations" to listOf(edge(DOCUMENT_LINK, DOCUMENT_ID, UNIT, dormant),
                edge("org_unit_parent", UNIT, PARENT), edge("identity_unit", IDENTITY, PARENT)),
            "records" to emptyList<Any>())
        val request = mapOf("principal" to subject, "action" to if (target) "relation.create" else "object.read",
            "resource" to mapOf("kind" to "OBJECT", "typeId" to DOCUMENT, "objectId" to DOCUMENT_ID.toString()))
        return mapOf("caseId" to name, "expected" to expected, "state" to state, "request" to
            if (target) request + mapOf("relationTypeId" to DOCUMENT_LINK, "targetRef" to PARENT.toString()) else request)
    }

    private fun obj(type: String, id: UUID, name: String) =
        mapOf("typeId" to type, "objectId" to id.toString(), "attributes" to mapOf("name" to name),
            "undetermined" to emptyList<String>())

    private fun edge(relation: String, from: UUID, to: UUID, dormant: Boolean = false) =
        mapOf("relationTypeId" to relation, "sourceId" to from.toString(), "targetId" to to.toString(), "dormant" to dormant)

    private fun step(relation: String, direction: String = "FORWARD", repeat: String = "ONCE") =
        mapOf("relation" to relation, "direction" to direction, "repeat" to repeat)

    private fun eq(left: Map<String, Any>, right: Map<String, Any>) = mapOf("op" to "eq", "args" to listOf(left, right))

    private fun attr(source: String, name: String) = mapOf("op" to "attr", "source" to source, "name" to name)

    private fun literal(value: String) = mapOf("op" to "literal", "type" to "TEXT", "value" to value)
}
