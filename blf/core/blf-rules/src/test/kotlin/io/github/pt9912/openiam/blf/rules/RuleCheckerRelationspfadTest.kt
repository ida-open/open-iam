package io.github.pt9912.openiam.blf.rules

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.RulePackage
import io.github.pt9912.openiam.blf.model.RulePackageReader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Relationspfade in `DECIDE`, Befehlsfeldern und am Auslöser `RelationChanged.v2` gegen die registrierten Typen. */
class RuleCheckerRelationspfadTest {
    private fun attr(name: String) = """{"op": "attr", "source": "resource", "name": "$name"}"""

    private fun pathAttribute(name: String, vararg path: String): String {
        val jsonPath = path.joinToString(",") { "\"$it\"" }
        return """{"op":"attr","source":"resource","name":"$name","path":[$jsonPath]}"""
    }

    private fun literal(type: String, value: String) = """{"op": "literal", "type": "$type", "value": "$value"}"""

    private fun call(op: String, vararg args: String) = """{"op": "$op", "args": [${args.joinToString()}]}"""

    private val assets = SchemaSnapshot(
        "asset", "", listOf(
            PropertyDefinition("title", DataType.TEXT),
            PropertyDefinition("labels", DataType.LIST, elementType = DataType.TEXT),
        ), listOf(
            RelationDefinition("related_asset", "asset", 0, 1),
            RelationDefinition("category", "category", 0, 1),
            RelationDefinition("categories", "category", 0, null),
        ),
    )
    private val category = SchemaSnapshot(
        "category", "", emptyList(), listOf(RelationDefinition("group", "group", 0, 1)),
    )
    private val group = SchemaSnapshot(
        "group", "", listOf(
            PropertyDefinition("enabled", DataType.BOOLEAN),
            PropertyDefinition("title", DataType.TEXT),
            PropertyDefinition("labels", DataType.LIST, elementType = DataType.TEXT),
        ), emptyList(),
    )
    private val assetSnapshots = listOf(assets, category, group).associateBy { it.typeId }
    private val assetCommands = ProcessDeclarations(listOf(
        CommandDeclaration("UPDATE_OBJECT", listOf(
            FieldDeclaration("typeId", AttributeType.TEXT, true),
            FieldDeclaration("objectId", AttributeType.UUID, true),
        ), candidate = true),
        CommandDeclaration("CREATE_RELATION", listOf(
            FieldDeclaration("relationTypeId", AttributeType.TEXT, true),
            FieldDeclaration("sourceId", AttributeType.UUID, true),
            FieldDeclaration("targetId", AttributeType.UUID, true),
        ), candidate = true),
    ))

    private fun relatedPackage(
        condition: String = pathAttribute("enabled", "category", "group"),
        field: String = pathAttribute(Expr.Attr.ID, "related_asset"),
        property: String = pathAttribute("title", "category", "group"),
    ): RulePackage = RulePackageReader.read("""
        {"formatVersion":"1","packageId":"assets","version":"1","schemaRefs":["asset"],
         "rules":[{"ruleId":"check","typeId":"asset","when":$condition,
                   "effect":{"kind":"DECIDE","decision":"CHECK","explanation":"Katalog"}}],
         "processes":[{"id":"refresh","trigger":{"eventType":"ObjectChanged.v2","typeId":"asset"},
           "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"check"},
           {"stepId":"update","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
             "typeId":{"op":"literal","type":"TEXT","value":"asset"},"objectId":$field,
             "properties":{"title":$property,
                           "labels":${pathAttribute("title", "categories", "group")}}}}]}]}
    """.toByteArray(), assetCommands).content

    /**
     * @spec SPEC-460 Nr. 3 c), Nr. 5 und Nr. 6
     * @spec SPEC-461 Nr. 1 und 4
     * @spec SPEC-462 Nr. 4
     */
    @Test
    fun `DECIDE und Befehlsfelder werden auf den registrierten Endtypen ihrer Pfade geprüft`() {
        val condition = call("and", pathAttribute("enabled", "category", "group"),
            call("containsItem", pathAttribute("title", "categories", "group"), literal("TEXT", "Katalog")))
        val checked = RuleChecker.checkTyped(relatedPackage(condition), assetSnapshots::get, assetCommands)
        assertTrue(checked.graph.isEmpty())
    }

    /**
     * @spec SPEC-460 Nr. 3 c) und Nr. 5
     * @spec SPEC-462 Nr. 4
     */
    @Test
    fun `Registrierungsfehler und Endtypverstöße nennen den jeweiligen Ausdruckspfad`() {
        val badRelation = pathAttribute("title", "category", "unknown")
        val badAttribute = pathAttribute("unknown", "category", "group")
        for ((expr, suffix) in listOf(badRelation to ".path[1]", badAttribute to "")) {
            assertRelatedRejection(relatedPackage(condition = expr), ErrorCode.RULE_PACKAGE_REJECTED,
                "$.rules[0].when$suffix")
            assertRelatedRejection(relatedPackage(field = expr), ErrorCode.PROCESS_DEFINITION_INVALID,
                "$.processes[0].steps[1].fields.objectId$suffix")
            assertRelatedRejection(relatedPackage(property = expr), ErrorCode.PROCESS_DEFINITION_INVALID,
                "$.processes[0].steps[1].fields.properties.title$suffix")
        }
        val missing = assetSnapshots - "group"
        val unconditional = """{"op":"literal","type":"BOOLEAN","value":true}"""
        assertRelatedRejection(relatedPackage(), ErrorCode.RULE_PACKAGE_REJECTED,
            "$.rules[0].when.path[1]", missing)
        assertRelatedRejection(relatedPackage(condition = unconditional,
            field = pathAttribute(Expr.Attr.ID, "category", "group")), ErrorCode.PROCESS_DEFINITION_INVALID,
            "$.processes[0].steps[1].fields.objectId.path[1]", missing)
        assertRelatedRejection(relatedPackage(condition = unconditional),
            ErrorCode.PROCESS_DEFINITION_INVALID, "$.processes[0].steps[1].fields.properties.title.path[1]", missing)
        assertRelatedRejection(relatedPackage(condition = pathAttribute("title", "category", "group")),
            ErrorCode.RULE_PACKAGE_REJECTED, "$.rules[0].when")
        assertRelatedRejection(relatedPackage(field = pathAttribute(Expr.Attr.ID, "categories")),
            ErrorCode.PROCESS_DEFINITION_INVALID, "$.processes[0].steps[1].fields.objectId")
        assertRelatedRejection(relatedPackage(property = pathAttribute("title", "categories", "group")),
            ErrorCode.PROCESS_DEFINITION_INVALID, "$.processes[0].steps[1].fields.properties.title")
        assertRelatedRejection(relatedPackage(property = pathAttribute("labels", "categories", "group")),
            ErrorCode.PROCESS_DEFINITION_INVALID, "$.processes[0].steps[1].fields.properties.title.name")
    }

    /**
     * @spec SPEC-238 Nr. 1
     * @spec SPEC-460 Nr. 3 c) und Nr. 5
     */
    @Test
    fun `ein pseudonymisierter Wert ist in einem Befehlsfeld unzulässig`() {
        val protected = group.copy(propertyDefinitions = group.propertyDefinitions.map { property ->
            if (property.attributeId == "title") property.copy(pseudonymization = Pseudonymization.DETERMINISTIC)
            else property
        })
        val schemas = assetSnapshots + (protected.typeId to protected)
        assertRelatedRejection(relatedPackage(), ErrorCode.PROCESS_DEFINITION_INVALID,
            "$.processes[0].steps[1].fields.properties.title.name", schemas)
    }

    private fun assertRelatedRejection(
        pkg: RulePackage, expected: ErrorCode, path: String, schemas: Map<String, SchemaSnapshot> = assetSnapshots,
    ) {
        val failure = assertThrows<BlfException> { RuleChecker.check(pkg, schemas::get, assetCommands) }
        assertEquals(expected, failure.code)
        assertTrue(failure.message.orEmpty().contains("$path:"), failure.message)
    }

    /** @spec SPEC-462 Nr. 4 */
    @Test
    fun `Relationsbefehl bindet die Relationsart weiterhin als Textliteral`() {
        fun read(relation: String) = RulePackageReader.read("""
            {"formatVersion":"1","packageId":"assets","version":"1","schemaRefs":["asset"],
             "processes":[{"id":"refresh","trigger":{"eventType":"ObjectChanged.v2","typeId":"asset"},
               "steps":[{"stepId":"relate","type":"APPLY_COMMAND","commandType":"CREATE_RELATION","fields":{
                "relationTypeId":$relation,"sourceId":${attr(Expr.Attr.ID)},
                "targetId":${pathAttribute(Expr.Attr.ID, "category")}}}]}]}
        """.toByteArray(), assetCommands).content
        assertTrue(RuleChecker.check(read(literal("TEXT", "category")), assetSnapshots::get, assetCommands).isEmpty())
        assertRelatedRejection(read(pathAttribute("title", "category", "group")),
            ErrorCode.PROCESS_DEFINITION_INVALID, "$.processes[0].steps[0].fields.relationTypeId")
    }

    /**
     * Der Objekttyp von `RelationChanged.v2` ist der Quelltyp der Relationsart: Regel und `resource` prüfen gegen ihn.
     * Ohne Relationsart steht er nicht fest; dann ist allein ein Befehl ohne `resource` zulässig.
     *
     * @spec SPEC-462 Nr. 2 b)
     */
    @Test
    fun `RelationChanged prüft Regel und resource gegen den Quelltyp der Relationsart`() {
        val rule = """{"stepId":"check","type":"EVALUATE_RULE","ruleId":"%s"}"""
        fun command(source: String) = """{"stepId":"relate","type":"APPLY_COMMAND","commandType":"CREATE_RELATION",
            "fields":{"relationTypeId":${literal("TEXT", "category")},"sourceId":$source,
            "targetId":${literal("UUID", "00000000-0000-0000-0000-000000000001")}}}"""
        fun read(relation: String?, step: String) = RulePackageReader.read("""
            {"formatVersion":"1","packageId":"assets","version":"1","schemaRefs":["group","category","asset"],
             "rules":[{"ruleId":"asset_rule","typeId":"asset",
                 "effect":{"kind":"DECIDE","decision":"A","explanation":"Quelle"}},
               {"ruleId":"category_rule","typeId":"category",
                 "effect":{"kind":"DECIDE","decision":"C","explanation":"Ziel"}}],
             "processes":[{"id":"edge","trigger":{"eventType":"RelationChanged.v2"
                 ${relation?.let { ""","relationTypeId":"$it"""" }.orEmpty()}},"steps":[$step]}]}
        """.toByteArray(), assetCommands).content
        fun accepted(pkg: RulePackage) = RuleChecker.check(pkg, assetSnapshots::get, assetCommands)
        val constant = command(literal("UUID", "00000000-0000-0000-0000-000000000002"))
        val subject = command(attr(Expr.Attr.ID))

        accepted(read("category", rule.format("asset_rule")))
        accepted(read("category", command(pathAttribute(Expr.Attr.ID, "related_asset"))))
        accepted(read(null, constant))
        val invalid = ErrorCode.PROCESS_DEFINITION_INVALID
        val step = "$.processes[0].steps[0]"
        assertRelatedRejection(read("category", rule.format("category_rule")), invalid, "$step.ruleId")
        assertRelatedRejection(read(null, rule.format("asset_rule")), invalid, "$step.ruleId")
        assertRelatedRejection(read(null, subject), invalid, "$step.fields.sourceId")
        assertRelatedRejection(read("fremd", constant), invalid, "$.processes[0].trigger.relationTypeId")
    }
}
