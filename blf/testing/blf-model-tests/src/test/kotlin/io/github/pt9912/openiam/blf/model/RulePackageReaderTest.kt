package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RulePackageReaderTest {
    /** Die Befehle der Fälle: beide Felder Pflicht. */
    private val declarations = ProcessDeclarations(
        listOf(
            CommandDeclaration(
                "ASSIGN_ROLE",
                listOf(FieldDeclaration("identityId", AttributeType.UUID, true), FieldDeclaration("roleId", AttributeType.UUID, true)), candidate = true,
            ),
        ),
    )

    /** Datei `onboarding.json` aus SPEC-464, Wort für Wort. */
    private val onboarding = """
        {
          "formatVersion": "1",
          "packageId": "onboarding",
          "version": "1.0.0",
          "schemaRefs": ["identity"],
          "rules": [
            {
              "ruleId": "display_name", "typeId": "identity",
              "effect": {
                "kind": "SET_CALCULATED_ATTRIBUTE", "attributeId": "x_display_name",
                "value": {"op": "concat", "args": [
                  {"op": "attr", "source": "resource", "name": "x_given_name"},
                  {"op": "literal", "type": "TEXT", "value": " "},
                  {"op": "attr", "source": "resource", "name": "x_family_name"}
                ]}
              }
            },
            {
              "ruleId": "family_name_blank", "typeId": "identity",
              "when": {"op": "eq", "args": [
                {"op": "trim", "args": [{"op": "coalesce", "args": [
                  {"op": "attr", "source": "resource", "name": "x_family_name"},
                  {"op": "literal", "type": "TEXT", "value": ""}
                ]}]},
                {"op": "literal", "type": "TEXT", "value": ""}
              ]},
              "effect": {"kind": "REJECT", "code": "FAMILY_NAME_BLANK"}
            },
            {
              "ruleId": "joins_finance", "typeId": "identity",
              "when": {"op": "eq", "args": [
                {"op": "attr", "source": "resource", "name": "x_department"},
                {"op": "literal", "type": "TEXT", "value": "finance"}
              ]},
              "effect": {"kind": "DECIDE", "decision": "FINANCE", "explanation": "Abteilung ist finance"}
            }
          ],
          "processes": [
            {
              "id": "finance_onboarding",
              "trigger": {"eventType": "ObjectChanged.v2", "typeId": "identity", "change": "CREATED"},
              "steps": [
                {"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "joins_finance"},
                {"stepId": "route", "type": "BRANCH", "on": "check", "then": "assign", "otherwise": "END"},
                {"stepId": "assign", "type": "APPLY_COMMAND", "commandType": "ASSIGN_ROLE", "fields": {
                  "identityId": {"op": "attr", "source": "resource", "name": "${'$'}id"},
                  "roleId": {"op": "literal", "type": "UUID", "value": "6f1c2a9e-3b57-4d0a-9c1e-8a4f2b7d5e10"}
                }}
              ]
            }
          ]
        }
    """.trimIndent()

    private val calculated = """
        {"formatVersion": "1", "packageId": "anzeige", "version": "1.0.0", "metadata": {"a": "b"},
         "schemaRefs": ["identity"],
         "rules": [{"ruleId": "display_name", "typeId": "identity",
           "effect": {"kind": "SET_CALCULATED_ATTRIBUTE", "attributeId": "display_name",
             "value": {"op": "concat", "args": [{"op": "attr", "source": "resource", "name": "given_name"},
               {"op": "literal", "type": "TEXT", "value": " "}, {"op": "attr", "source": "resource", "name": "family_name"}]}}}]}
    """.trimIndent()

    private fun reject(text: String): PackageFormatException =
        assertThrows { RulePackageReader.read(text.toByteArray(Charsets.UTF_8), declarations) }

    /** Ersetzt im Paket [calculated] die Zeichenkette [from] durch [to]; die Probe muss genau einmal greifen. */
    private fun variant(from: String, to: String): String {
        check(calculated.split(from).size == 2) { "Probe greift nicht genau einmal: $from" }
        return calculated.replace(from, to)
    }

    /** @spec SPEC-464 Digest des Beispiels onboarding.json */
    @Test
    fun `kanonische Form und Digest gleichen dem Beispiel aus SPEC-464`() {
        val json = PackageJson.parse(onboarding.toByteArray(Charsets.UTF_8))
        assertEquals("sha256:5b1b911e6c3abffc0ff223dcf5dd37634e86c04f75924121188101f07c48f4b3", Jcs.digest(json))
    }

    @Test
    fun `Leerraum und Reihenfolge der Schluessel aendern den Digest nicht, ein Wert schon`() {
        val reordered = """{"version":"1.0.0","packageId":"anzeige","formatVersion":"1","metadata":{"a":"b"},""" +
            """"rules":[{"typeId":"identity","ruleId":"display_name","effect":{"attributeId":"display_name",""" +
            """"kind":"SET_CALCULATED_ATTRIBUTE","value":{"args":[{"name":"given_name","op":"attr","source":"resource"},""" +
            """{"op":"literal","value":" ","type":"TEXT"},{"op":"attr","source":"resource","name":"family_name"}],""" +
            """"op":"concat"}}}],"schemaRefs":["identity"]}"""
        val first = RulePackageReader.read(calculated.toByteArray(), declarations)
        assertEquals(first.digest, RulePackageReader.read(reordered.toByteArray(), declarations).digest)
        assertEquals(first.digest, RulePackageReader.read(first.canonical.toByteArray(), declarations).digest)
        val other = RulePackageReader.read(variant("\"value\": \" \"", "\"value\": \"-\"").toByteArray(), declarations)
        assertEquals(false, first.digest == other.digest)
    }

    @Test
    fun `liest Regel des berechneten Attributs`() {
        val read = RulePackageReader.read(calculated.toByteArray(), declarations)
        val rule = read.content.rules.single()
        assertEquals("anzeige", read.content.packageId)
        assertEquals(mapOf("a" to "b"), read.content.metadata)
        assertEquals(
            Effect.SetCalculated(
                "display_name",
                Expr.Call(
                    "concat",
                    listOf(Expr.Attr("given_name"), Expr.Literal(AttributeType.TEXT, TypedValue.Text(" ")), Expr.Attr("family_name")),
                ),
            ),
            rule.effect,
        )
    }

    @Test
    fun `Maskierung von Steuerzeichen in der kanonischen Form nach RFC 8785`() {
        val json = PackageJson.parse("[\"a\\u0008\\t\\n\\u000c\\r\\u0001\\/\\\"\\\\\\u00e9\"]".toByteArray())
        assertEquals("[\"a\\b\\t\\n\\f\\r\\u0001/\\\"\\\\é\"]", Jcs.write(json))
    }

    @Test
    fun `Verstoesse gegen SPEC-463 Nr 2 weisen mit Feldpfad ab`() {
        val cases = mapOf(
            variant("\"version\": \"1.0.0\"", "\"version\": 1") to "$.version",
            variant("\"version\": \"1.0.0\"", "\"version\": null") to "$.version",
            variant("\"metadata\": {\"a\": \"b\"}", "\"metadata\": {\"a\": \"b\", \"a\": \"c\"}") to "$.metadata.a",
            variant("\"metadata\": {\"a\": \"b\"}", "\"metadata\": {\"a-b\": \"c\"}") to "$.metadata",
            variant("\"metadata\": {\"a\": \"b\"}", "\"metadata\": {\"a\": \"\u007F\"}") to "$.metadata.a",
            variant("\"metadata\": {\"a\": \"b\"}", "\"metadata\": {\"a\": \"\\u007f\"}") to "$.metadata.a",
            variant("\"metadata\": {\"a\": \"b\"}", "\"metadata\": {\"a\": \"\\ud800\"}") to "$.metadata.a",
            variant("\"metadata\": {\"a\": \"b\"}", "\"metadata\": {\"a\": \"b\"}, \"digest\": \"x\"") to "$.digest",
            variant("\"formatVersion\": \"1\"", "\"formatVersion\": \"2\"") to "$.formatVersion",
            variant("\"packageId\": \"anzeige\"", "\"packageId\": \"an zeige\"") to "$.packageId",
        )
        cases.forEach { (text, path) -> assertEquals(path, reject(text).path, text) }
        assertEquals("$", assertThrows<PackageFormatException> { RulePackageReader.read(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + calculated.toByteArray(), declarations) }.path)
        assertEquals("$", assertThrows<PackageFormatException> { RulePackageReader.read(byteArrayOf(0x22, 0xC3.toByte(), 0x22), declarations) }.path)
        assertEquals("$", reject("$calculated {}").path)
    }

    /**
     * @spec SPEC-460 Nr. 2 Knotenform und erlaubte Operationsnamen
     * @spec SPEC-460 Nr. 3 c) Nicht leerer Relationspfad
     */
    @Test
    fun `was der Weg nicht traegt, weist das Lesen ab`() {
        val cases = mapOf(
            variant("\"kind\": \"SET_CALCULATED_ATTRIBUTE\"", "\"kind\": \"REJECT\"") to
                "$.rules[0].effect.attributeId",
            variant("{\"op\": \"concat\"", "{\"op\": \"size\"") to "$.rules[0].effect.value.args",
            variant("{\"op\": \"concat\"", "{\"op\": \"eval\"") to "$.rules[0].effect.value.op",
            variant("\"name\": \"given_name\"", "\"name\": \"given_name\", \"path\": []") to
                "$.rules[0].effect.value.args[0].path",
            variant("\"type\": \"TEXT\", \"value\": \" \"", "\"type\": \"DATE\", \"value\": \"1\"") to
                "$.rules[0].effect.value.args[1].value",
            variant("\"typeId\": \"identity\",", "\"typeId\": \"identity\", \"when\": {},") to "$.rules[0].when",
        )
        cases.forEach { (text, path) -> assertEquals(path, reject(text).path, text) }
    }

    /**
     * @spec SPEC-253 Nr. 2
     * @spec SPEC-461 Nr. 2
     */
    @Test
    fun `Wirkungsziel liest auch eine Attributkennung mit Grossbuchstaben`() {
        val longest = "a" + "B".repeat(39)
        for (name in listOf("displayName", longest)) {
            assertFalse(RulePackageReader.IDENTIFIER.matches(name))
            val valid = variant("\"attributeId\": \"display_name\"", "\"attributeId\": \"$name\"")
            val read = RulePackageReader.read(valid.toByteArray(), declarations).content
            assertEquals(name, (read.rules.single().effect as Effect.SetCalculated).attributeId)
        }
        for (name in listOf("Display-Name", longest + "B")) {
            val invalid = variant("\"attributeId\": \"display_name\"", "\"attributeId\": \"$name\"")
            assertEquals("$.rules[0].effect.attributeId", reject(invalid).path)
        }
    }

    /** @spec SPEC-463 Nr. 1 c) Abbruchliste für Definitionen, auch ohne Definition im neuen Paket */
    @Test
    fun `Abbruchliste nennt auch entfernte Definitionen`() {
        fun read(fields: String) = RulePackageReader.read(
            """{"formatVersion":"1","packageId":"prozesse","version":"2"$fields}""".toByteArray(),
            null,
        ).content
        val withAborts = read(""", "processAborts":[{"definitionId":"entfernt"},{"definitionId":"neu"}]""")
        assertEquals(emptyList<ProcessDefinition>(), withAborts.processes)
        assertEquals(listOf("entfernt", "neu"), withAborts.processAborts)
        assertEquals(emptyList<String>(), read(""", "processAborts":[]""").processAborts)
        assertEquals(emptyList<String>(), read("").processAborts)
    }

    /** @spec SPEC-463 Nr. 1 c) Abbruchlistenform, Nr. 2 unbekannte Felder */
    @Test
    fun `Abbruchliste prueft Liste, Eintrag und Kennung`() {
        val cases = listOf(
            "{}" to "$.processAborts",
            "[true]" to "$.processAborts[0]",
            "[{}]" to "$.processAborts[0].definitionId",
            """[{"definitionId":false}]""" to "$.processAborts[0].definitionId",
            """[{"definitionId":"a b"}]""" to "$.processAborts[0].definitionId",
            """[{"definitionId":"a","extra":"b"}]""" to "$.processAborts[0].extra",
        )
        for ((aborts, path) in cases) {
            val bytes = """{"formatVersion":"1","packageId":"prozesse","version":"2","processAborts":$aborts}"""
                .toByteArray()
            val failure = assertThrows<PackageFormatException> { RulePackageReader.read(bytes, null) }
            assertEquals(path, failure.path)
            assertEquals(true, failure.processDefinition)
        }
    }

    /** [onboarding] ohne die Validierungsregel für Prozessfälle. */
    private val decide = onboarding.replace(
        onboarding.substring(onboarding.indexOf("    {\n      \"ruleId\": \"family_name_blank\""), onboarding.indexOf("    {\n      \"ruleId\": \"joins_finance\"")),
        "",
    )

    /** @spec SPEC-464 DECIDE und Prozessschritte aus onboarding.json */
    @Test
    fun `liest Regel DECIDE und Prozessdefinition aus SPEC-464`() {
        val content = RulePackageReader.read(onboarding.toByteArray(), declarations).content
        assertEquals(Effect.Reject("FAMILY_NAME_BLANK"),
            content.rules.single { it.ruleId == "family_name_blank" }.effect)
        val rule = content.rules.single { it.ruleId == "joins_finance" }
        assertEquals(Effect.Decide("FINANCE", "Abteilung ist finance"), rule.effect)
        val process = content.processes.single()
        assertEquals(Trigger("ObjectChanged.v2", "identity", "CREATED"), process.trigger)
        assertEquals(
            listOf(
                Step.EvaluateRule("check", null, "joins_finance"),
                Step.Branch("route", "check", "assign", "END"),
                Step.ApplyCommand(
                    "assign",
                    null,
                    "ASSIGN_ROLE",
                    mapOf(
                        "identityId" to Expr.Attr(Expr.Attr.ID),
                        "roleId" to Expr.Literal(AttributeType.UUID, TypedValue.Text("6f1c2a9e-3b57-4d0a-9c1e-8a4f2b7d5e10")),
                    ),
                ),
            ),
            process.steps,
        )
    }

    /** @spec SPEC-462 Nr. 2 a) */
    @Test
    fun `die Rollenzuweisung hat mit und ohne Typangabe den festen Objekttyp identity`() {
        val roleEvent = EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false)
        val bound = declarations.copy(eventTypes = listOf(roleEvent))
        val expected = Trigger(roleEvent.type, "identity", change = null)
        for (fields in listOf("", """, "typeId": "identity"""")) {
            val read = RulePackageReader.read(withTrigger(roleEvent.type, fields), bound)
            assertEquals(expected.copy(implicitType = fields.isEmpty()), read.content.processes.single().trigger)
        }
    }

    @Test
    fun `ein Rollenereignis mit unzulaessigen Filtern oder ohne Erzeuger ist eine ungueltige Prozessdefinition`() {
        val roleEvent = EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false)
        val bound = declarations.copy(eventTypes = listOf(roleEvent))
        val wrongFields = mapOf(
            """, "typeId": "role"""" to "typeId",
            """, "relationTypeId": "member_of"""" to "relationTypeId",
            """, "change": "CREATED"""" to "change",
        )
        for ((fields, errorField) in wrongFields) {
            assertInvalidTrigger(withTrigger(roleEvent.type, fields), bound, errorField)
        }
        assertInvalidTrigger(withTrigger(roleEvent.type), declarations, "eventType")
        assertInvalidTrigger(withTrigger(roleEvent.type), bound.copy(eventTypes = listOf(roleEvent.copy(declared = true))), "eventType")
        assertInvalidTrigger(withTrigger("ObjectChanged.v2"), bound, "typeId")
    }

    /** @spec SPEC-462 Nr. 2 */
    @Test
    fun `RelationChanged liest Relationsart und Änderung und nennt keinen Objekttyp`() {
        val type = "RelationChanged.v2"
        for ((fields, expected) in mapOf(
            "" to Trigger(type, null, null),
            """, "relationTypeId": "member_of"""" to Trigger(type, null, null, "member_of"),
            """, "relationTypeId": "member_of", "change": "DELETED"""" to Trigger(type, null, "DELETED", "member_of"),
        )) {
            val read = RulePackageReader.read(withTrigger(type, fields), declarations)
            assertEquals(expected, read.content.processes.single().trigger)
        }
        for ((fields, errorField) in mapOf(
            """, "typeId": "identity"""" to "typeId",
            """, "relationTypeId": "Member"""" to "relationTypeId",
            """, "change": "UPDATED"""" to "change",
        )) assertInvalidTrigger(withTrigger(type, fields), declarations, errorField)
    }

    private fun withTrigger(eventType: String, fields: String = ""): ByteArray {
        val before = """{"eventType": "ObjectChanged.v2", "typeId": "identity", "change": "CREATED"}"""
        check(decide.split(before).size == 2)
        return decide.replace(before, """{"eventType": "$eventType"$fields}""").toByteArray()
    }

    /** @spec SPEC-462 Nr. 2 a) */
    @Test
    fun `ohne Prozesskern bleibt die Struktur des Ausloesers und der Schrittfolge geprueft`() {
        val roleEvent = "RoleAssignmentChanged.v1"
        val read = RulePackageReader.read(withTrigger(roleEvent), declarations = null)
        assertEquals(Trigger(roleEvent, "identity", change = null, implicitType = true), read.content.processes.single().trigger)
        assertInvalidTrigger(withTrigger(roleEvent, """, "typeId": "role""""), null, "typeId")
    }

    private fun assertInvalidTrigger(file: ByteArray, bound: ProcessDeclarations?, field: String) {
        val failure = assertThrows<PackageFormatException> { RulePackageReader.read(file, bound) }
        assertEquals("$.processes[0].trigger.$field", failure.path)
        assertEquals(true, failure.processDefinition)
    }

    private fun declaring(vararg fields: FieldDeclaration) =
        ProcessDeclarations(listOf(CommandDeclaration("ASSIGN_ROLE", fields.toList(), candidate = true)))

    private val identityId = FieldDeclaration("identityId", AttributeType.UUID, true)
    private val roleId = FieldDeclaration("roleId", AttributeType.UUID, true)

    @Test
    fun `die Felder eines Befehls nennt die Deklaration, ein optionales darf fehlen`() {
        val optional = declaring(identityId, roleId, FieldDeclaration("validFrom", AttributeType.TEXT, false))
        assertEquals(
            RulePackageReader.read(decide.toByteArray(), declarations).content,
            RulePackageReader.read(decide.toByteArray(), optional).content,
        )
        fun path(declared: ProcessDeclarations) =
            assertThrows<PackageFormatException> { RulePackageReader.read(decide.toByteArray(), declared) }.path
        assertEquals("$.processes[0].steps[2].fields.extra", path(declaring(identityId, roleId, FieldDeclaration("extra", AttributeType.TEXT, true))))
        assertEquals("$.processes[0].steps[2].fields.roleId", path(declaring(identityId)))
        assertEquals("$.processes[0].steps[2].fields.identityId", path(declaring(roleId)))
        assertEquals("$.processes[0].steps[2].commandType", path(ProcessDeclarations(emptyList())))
    }

    /**
     * Unter `ObjectChanged.v2` weist das Lesen einen Befehl ab, dessen Deklaration nicht `candidate` ist, mit
     * `processDefinition`; unter einem anderen Auslöser liest es dieselbe Definition mit derselben Deklaration.
     *
     * @spec SPEC-401 Nr. 3 b) fehlende Bindung des Kandidaten-Handlers ist PROCESS_DEFINITION_INVALID
     */
    @Test
    fun `unter ObjectChanged verlangt ein Befehl eine Deklaration mit candidate`() {
        val plain = ProcessDeclarations(listOf(CommandDeclaration("ASSIGN_ROLE", listOf(identityId, roleId))))
        val failure = assertThrows<PackageFormatException> { RulePackageReader.read(decide.toByteArray(), plain) }
        assertEquals("$.processes[0].steps[2].commandType", failure.path)
        assertEquals(true, failure.processDefinition)

        val roleEvent = EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false)
        val read = RulePackageReader.read(withTrigger(roleEvent.type), plain.copy(eventTypes = listOf(roleEvent)))
        assertEquals("RoleAssignmentChanged.v1", read.content.processes.single().trigger.eventType)
    }

    @Test
    fun `Verstoesse in einer Prozessdefinition tragen processDefinition`() {
        fun probe(from: String, to: String): String {
            check(decide.split(from).size == 2) { "Probe greift nicht genau einmal: $from" }
            return decide.replace(from, to)
        }
        val cases = mapOf(
            probe("\"then\": \"assign\"", "\"then\": \"check\"") to "$.processes[0].steps[1]",
            probe("\"on\": \"check\"", "\"on\": \"assign\"") to "$.processes[0].steps[1].on",
            probe("\"commandType\": \"ASSIGN_ROLE\"", "\"commandType\": \"DELETE_OBJECT\"") to "$.processes[0].steps[2].commandType",
            probe("\"type\": \"EVALUATE_RULE\"", "\"type\": \"INVOKE_ACTIVITY\"") to "$.processes[0].steps[0].type",
            probe("\"change\": \"CREATED\"", "\"change\": \"MOVED\"") to "$.processes[0].trigger.change",
            probe("\"6f1c2a9e", "\"6F1C2A9E") to "$.processes[0].steps[2].fields.roleId.value",
        )
        cases.forEach { (text, path) ->
            val failure = reject(text)
            assertEquals(path, failure.path, text)
            assertEquals(true, failure.processDefinition, text)
        }
    }

    @Test
    fun `Wartefristen folgen kanonischem Text und der geschlossenen Grenze`() {
        fun timer(duration: String): ByteArray = """
            {"formatVersion":"1","packageId":"p","version":"1","schemaRefs":["identity"],"rules":[],
             "processes":[{"id":"d","trigger":{"eventType":"ObjectChanged.v2","typeId":"identity"},
              "steps":[{"stepId":"warten","type":"WAIT_FOR_TIMER","durationSeconds":$duration}]}]}
        """.trimIndent().toByteArray()

        for (limit in listOf(1L, 315_360_000L)) {
            val result = RulePackageReader.read(timer("\"$limit\""), null)
            assertEquals(Step.WaitForTimer("warten", null, limit), result.content.processes.single().steps.single())
        }
        for (invalid in listOf("0", "01", "315360001", "0.5")) {
            val failure = assertThrows<PackageFormatException> { RulePackageReader.read(timer("\"$invalid\""), null) }
            assertEquals("$.processes[0].steps[0].durationSeconds", failure.path)
        }
        assertThrows<PackageFormatException> { RulePackageReader.read(timer("1"), null) }
    }

    @Test
    fun `falsche Zahl der Argumente, doppelte ruleId und zu tiefe Ausdruecke weisen ab`() {
        val oneArg = variant(
            "{\"op\": \"literal\", \"type\": \"TEXT\", \"value\": \" \"}, {\"op\": \"attr\", \"source\": \"resource\", \"name\": \"family_name\"}",
            "",
        ).replace("\"given_name\"},", "\"given_name\"}")
        assertEquals("$.rules[0].effect.value.args", reject(oneArg).path)
        val rule = calculated.substringAfter("\"rules\": [").substringBeforeLast("]}")
        assertEquals("$.rules", reject(calculated.replace(rule, "$rule, $rule")).path)
        var deep = "{\"op\": \"attr\", \"source\": \"resource\", \"name\": \"given_name\"}"
        repeat(RulePackageReader.MAX_EXPRESSION_DEPTH) { deep = "{\"op\": \"trim\", \"args\": [$deep]}" }
        val tooDeep = calculated.replace(calculated.substringAfter("\"value\": ").substringBeforeLast("}}]}"), deep)
        assertEquals("$.rules[0].effect.value", reject(tooDeep).path)
    }

    private val assetCommands = ProcessDeclarations(listOf(CommandDeclaration(
        "UPDATE_OBJECT", listOf(
            FieldDeclaration("typeId", AttributeType.TEXT, true),
            FieldDeclaration("objectId", AttributeType.UUID, true),
        ), candidate = true,
    )))

    private fun related(name: String, path: String, source: String = "resource") =
        """{"op":"attr","source":"$source","name":"$name","path":$path}"""

    private val category = """["category","group"]"""

    private fun relationPackage(
        condition: String = related("enabled", category),
        field: String = related(Expr.Attr.ID, category),
        property: String = related("title", category),
    ): ByteArray = """
        {"formatVersion":"1","packageId":"assets","version":"1","schemaRefs":["asset"],
         "rules":[{"ruleId":"check","typeId":"asset","when":$condition,
                   "effect":{"kind":"DECIDE","decision":"CHECK","explanation":"Katalog"}}],
         "processes":[{"id":"refresh","trigger":{"eventType":"ObjectChanged.v2","typeId":"asset"},
           "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"check"},
           {"stepId":"update","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
             "typeId":{"op":"literal","type":"TEXT","value":"asset"},"objectId":$field,
             "properties":{"title":$property}}}]}]}
    """.toByteArray()

    /**
     * @spec SPEC-460 Nr. 3 a) und c)
     * @spec SPEC-461 Nr. 1
     * @spec SPEC-462 Nr. 4
     */
    @Test
    fun `Paket liest die Relationspfade in DECIDE und beiden Befehlsfeldformen`() {
        val content = RulePackageReader.read(
            relationPackage(condition = """{"op":"not","args":[${related("enabled", category)}]}"""),
            assetCommands,
        ).content
        val path = listOf("category", "group")
        assertEquals(Expr.Call("not", listOf(Expr.Attr("enabled", path))), content.rules.single().condition)
        val command = content.processes.single().steps.last() as Step.ApplyCommand
        assertEquals(mapOf(
            "typeId" to Expr.Literal(AttributeType.TEXT, TypedValue.Text("asset")),
            "objectId" to Expr.Attr(Expr.Attr.ID, path),
            "properties.title" to Expr.Attr("title", path),
        ), command.fields)
    }

    private fun assertRelationFormRejected(expression: String, suffix: String) {
        val contexts = listOf(
            relationPackage(condition = expression) to "$.rules[0].when",
            relationPackage(field = expression) to "$.processes[0].steps[1].fields.objectId",
            relationPackage(property = expression) to "$.processes[0].steps[1].fields.properties.title",
        )
        for ((bytes, at) in contexts) {
            val failure = assertThrows<PackageFormatException> { RulePackageReader.read(bytes, assetCommands) }
            assertEquals(at + suffix, failure.path, expression)
            assertEquals(at.startsWith("$.processes"), failure.processDefinition)
        }
    }

    /** @spec SPEC-460 Nr. 2, Nr. 3 a) und c) */
    @Test
    fun `Relationspfad hat in allen drei Ausdruckskontexten dieselben Formgrenzen`() {
        assertRelationFormRejected(related("title", "[]"), ".path")
        assertRelationFormRejected(related("title", "true"), ".path")
        assertRelationFormRejected(related("title", """["category",true]"""), ".path[1]")
        assertRelationFormRejected(related("title", """["Bad Name"]"""), ".path[0]")
        assertRelationFormRejected(related("title", category, source = "subject"), ".source")
        assertRelationFormRejected("""{"op":"foreign","args":[${related("title", category)}]}""", ".op")
        assertRelationFormRejected("""{"op":"not","args":[]}""", ".args")
    }

    /**
     * @spec SPEC-006
     * @spec SPEC-460 Nr. 11
     */
    @Test
    fun `die Ausdruckstiefe umfasst den Relationspfad in Regel und Befehlsfeldern`() {
        val limit = RulePackageReader.MAX_EXPRESSION_DEPTH
        fun path(length: Int) = List(length) { "\"category\"" }.joinToString(",", "[", "]")
        fun read(condition: String, field: String, property: String) =
            RulePackageReader.read(relationPackage(condition, field, property), assetCommands).content
        val atLimit = path(limit - 1)
        val accepted = read(related("enabled", atLimit), related(Expr.Attr.ID, atLimit), related("title", atLimit))
        val command = accepted.processes.single().steps.last() as Step.ApplyCommand
        assertEquals(limit, RulePackageReader.depth(checkNotNull(accepted.rules.single().condition)))
        assertEquals(limit, RulePackageReader.depth(command.fields.getValue("objectId")))
        assertEquals(limit, RulePackageReader.depth(command.fields.getValue("properties.title")))
        assertRelationFormRejected(related("title", path(limit)), "")
        assertRelationFormRejected("""{"op":"trim","args":[${related("title", atLimit)}]}""", "")
    }

}
