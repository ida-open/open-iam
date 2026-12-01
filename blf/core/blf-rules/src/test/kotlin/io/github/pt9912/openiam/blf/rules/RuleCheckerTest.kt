package io.github.pt9912.openiam.blf.rules

import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.RulePackage
import io.github.pt9912.openiam.blf.model.RulePackageReader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RuleCheckerTest {
    private val identity = SchemaSnapshot(
        "identity",
        listOf(
            AttributeDeclaration("given_name", AttributeType.TEXT, required = true),
            AttributeDeclaration("family_name", AttributeType.TEXT, required = true),
            AttributeDeclaration("active", AttributeType.BOOLEAN, required = false),
            AttributeDeclaration("display_name", AttributeType.TEXT, required = false, calculated = true),
            AttributeDeclaration("sort_name", AttributeType.TEXT, required = false, calculated = true),
            AttributeDeclaration("flag", AttributeType.BOOLEAN, required = false, calculated = true),
        ).associateBy { it.attributeId },
    )
    private val snapshots = { typeId: String -> identity.takeIf { typeId == "identity" } }

    private fun attr(name: String) = """{"op": "attr", "source": "resource", "name": "$name"}"""

    private fun rule(ruleId: String, attributeId: String, value: String, typeId: String = "identity") =
        """{"ruleId": "$ruleId", "typeId": "$typeId", "effect": {"kind": "SET_CALCULATED_ATTRIBUTE", "attributeId": "$attributeId", "value": $value}}"""

    private fun pkg(vararg rules: String, packageId: String = "p", schemaRefs: String = "[\"identity\"]"): RulePackage =
        RulePackageReader.read(
            """{"formatVersion": "1", "packageId": "$packageId", "version": "1", "schemaRefs": $schemaRefs, "rules": [${rules.joinToString()}]}"""
                .toByteArray(),
        ).content

    private fun code(block: () -> Unit): ErrorCode = assertThrows<BlfException> { block() }.code

    @Test
    fun `liefert den dependencyGraph aus den attr-Knoten`() {
        val graph = RuleChecker.check(
            pkg(rule("display_name", "display_name", """{"op": "concat", "args": [${attr("given_name")}, ${attr("family_name")}]}""")),
            snapshots,
        )
        assertEquals(
            listOf(
                RuleDependency(
                    "p", "display_name",
                    setOf(AttributeRef("identity", "given_name"), AttributeRef("identity", "family_name")),
                    AttributeRef("identity", "display_name"),
                ),
            ),
            graph,
        )
    }

    @Test
    fun `Typ, Ziel und Bezug auf die Snapshots werden geprueft`() {
        val text = """{"op": "concat", "args": [${attr("given_name")}, ${attr("family_name")}]}"""
        val codes = listOf(
            pkg(rule("r", "flag", text)),
            pkg(rule("r", "given_name", text)),
            pkg(rule("r", "display_name", attr("unknown"))),
            pkg(rule("r", "display_name", """{"op": "concat", "args": [${attr("given_name")}, ${attr("active")}]}""")),
            pkg(rule("r", "display_name", """{"op": "if", "args": [${attr("given_name")}, ${attr("given_name")}, ${attr("given_name")}]}""")),
            pkg(rule("r", "display_name", text, typeId = "account"), schemaRefs = "[\"identity\", \"account\"]"),
            pkg(rule("r", "display_name", text), schemaRefs = "[]"),
            pkg(rule("r", "flag", """{"op": "exists", "args": [{"op": "trim", "args": [${attr("given_name")}]}]}""")),
        ).map { code { RuleChecker.check(it, snapshots) } }
        assertEquals(List(8) { ErrorCode.RULE_PACKAGE_REJECTED }, codes)
    }

    @Test
    fun `direkte und transitive Zyklen weisen mit RULE_CYCLE_DETECTED ab`() {
        val direct = pkg(rule("r", "display_name", """{"op": "trim", "args": [${attr("display_name")}]}"""))
        val transitive = pkg(
            rule("a", "display_name", """{"op": "trim", "args": [${attr("sort_name")}]}"""),
            rule("b", "sort_name", """{"op": "trim", "args": [${attr("display_name")}]}"""),
        )
        assertEquals(listOf(ErrorCode.RULE_CYCLE_DETECTED, ErrorCode.RULE_CYCLE_DETECTED), listOf(direct, transitive).map { code { RuleChecker.check(it, snapshots) } })
        val chain = pkg(
            rule("a", "display_name", """{"op": "trim", "args": [${attr("sort_name")}]}"""),
            rule("b", "sort_name", """{"op": "trim", "args": [${attr("given_name")}]}"""),
        )
        assertEquals(2, RuleChecker.check(chain, snapshots).size)
    }

    @Test
    fun `ueber mehrere Pakete hoechstens ein Schreiber je Attribut und kein Zyklus`() {
        val first = RuleChecker.check(pkg(rule("a", "display_name", """{"op": "trim", "args": [${attr("sort_name")}]}"""), packageId = "p1"), snapshots)
        val sameTarget = RuleChecker.check(pkg(rule("b", "display_name", attr("given_name")), packageId = "p2"), snapshots)
        val closing = RuleChecker.check(pkg(rule("b", "sort_name", attr("display_name")), packageId = "p2"), snapshots)
        assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, code { RuleChecker.checkTogether(first + sameTarget) })
        assertEquals(ErrorCode.RULE_CYCLE_DETECTED, code { RuleChecker.checkTogether(first + closing) })
    }

    private val decide = """{"ruleId": "berichte", "typeId": "identity", "when": {"op": "eq", "args": [${attr("given_name")},
        {"op": "literal", "type": "TEXT", "value": "Ada"}]}, "effect": {"kind": "DECIDE", "decision": "B", "explanation": "x"}}"""

    private fun process(ruleId: String, identityId: String) = RulePackageReader.read(
        """{"formatVersion": "1", "packageId": "p", "version": "1", "schemaRefs": ["identity"], "rules": [$decide,
        ${rule("display_name", "display_name", attr("given_name"))}],
        "processes": [{"id": "zuweisen", "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity"}, "steps": [
          {"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "$ruleId"},
          {"stepId": "assign", "type": "APPLY_COMMAND", "commandType": "ASSIGN_ROLE", "fields": {"identityId": $identityId,
            "roleId": {"op": "literal", "type": "UUID", "value": "6f1c2a9e-3b57-4d0a-9c1e-8a4f2b7d5e10"}}}]}]}""".toByteArray(),
    ).content

    @Test
    fun `DECIDE steht nicht im Graph, eine Definition nennt DECIDE und Felder vom Typ UUID`() {
        val graph = RuleChecker.check(process("berichte", attr("${'$'}id")), snapshots)
        assertEquals(listOf("display_name"), graph.map { it.ruleId })
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code { RuleChecker.check(process("display_name", attr("${'$'}id")), snapshots) })
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code { RuleChecker.check(process("berichte", attr("given_name")), snapshots) })
    }
}
