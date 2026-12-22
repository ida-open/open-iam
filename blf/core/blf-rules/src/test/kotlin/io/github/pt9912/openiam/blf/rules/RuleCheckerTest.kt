package io.github.pt9912.openiam.blf.rules

import io.github.pt9912.openiam.blf.api.AttributeDeclaration
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.AttributeRead
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.DecimalDefinition
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.EventTypeDeclaration
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.RulePackage
import io.github.pt9912.openiam.blf.model.PackageFormatException
import io.github.pt9912.openiam.blf.model.RulePackageReader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RuleCheckerTest {
    /** Die Befehle der Fälle: beide Felder Pflicht. */
    private val declarations = ProcessDeclarations(
        listOf(
            CommandDeclaration(
                "ASSIGN_ROLE",
                listOf(FieldDeclaration("identityId", AttributeType.UUID, true), FieldDeclaration("roleId", AttributeType.UUID, true)), candidate = true,
            ),
        ),
    )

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
            declarations,
        ).content

    private fun code(block: () -> Unit): ErrorCode = assertThrows<BlfException> { block() }.code

    /** @spec SPEC-460 Nr. 4, 5, 6 und 9 */
    @Test
    fun `Sammlung und Datumsoperationen liefern ihre registrierten Ergebnistypen`() {
        val schema = identity.copy(propertyDefinitions = identity.propertyDefinitions + listOf(
            PropertyDefinition("total", DataType.INTEGER, calculated = true),
            PropertyDefinition("day", DataType.DATE),
            PropertyDefinition("time", DataType.DATETIME),
            PropertyDefinition("due", DataType.DATE, calculated = true),
            PropertyDefinition("state", DataType.ENUM, enumValues = listOf("OPEN", "CLOSED")),
            PropertyDefinition("phase", DataType.ENUM, enumValues = listOf("OPEN", "CLOSED")),
        ))
        val ints = """{"op":"literal","type":"LIST<INTEGER>","value":["1","2"]}"""
        val dates = """{"op":"literal","type":"LIST<DATE>","value":["2026-02-28"]}"""
        val states = """{"op":"literal","type":"LIST<ENUM>","value":["OPEN"]}"""
        val day = attr("day")
        val time = attr("time")
        val one = literal("INTEGER", "1")
        val months = literal("TEXT", "MONTHS")
        val hours = literal("TEXT", "HOURS")
        val valid = listOf(
            "total" to call("size", ints), "total" to call("size", call("distinct", dates)),
            "flag" to call("isEmpty", dates), "flag" to call("in", day, dates),
            "flag" to call("containsItem", ints, literal("DECIMAL", "1.0")),
            "flag" to call("in", literal("DECIMAL", "1.0"), ints),
            "flag" to call("in", one, """{"op":"literal","type":"LIST<DECIMAL>","value":["1.0"]}"""),
            "flag" to call("in", attr("state"), states),
            "due" to call("dateAdd", day, one, months), "total" to call("dateDiff", time, time, hours),
        )
        valid.forEach { (target, expr) ->
            assertEquals(target, RuleChecker.check(pkg(rule("test", target, expr)), { schema }, declarations)
                .single().writes.attributeId)
        }
        val invalid = listOf(
            "total" to call("size", one), "flag" to call("in", literal("TEXT", "1"), ints),
            "flag" to call("eq", attr("state"), attr("phase")),
            "flag" to call("containsItem", """{"op":"literal","type":"LIST<ENUM>","value":["FOREIGN"]}""", attr("state")),
            "due" to call("dateAdd", day, one, hours), "total" to call("dateDiff", day, time, months),
            "due" to call("dateAdd", day, one, attr("given_name")),
        )
        invalid.forEach { (target, expr) ->
            val failure = assertThrows<BlfException> {
                RuleChecker.check(pkg(rule("test", target, expr)), { schema }, declarations)
            }
            assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, failure.code)
            assertTrue(failure.message.orEmpty().contains(".effect.value"), failure.message)
        }
    }

    /** @spec SPEC-460 Nr. 5 und Nr. 6 */
    @Test
    fun `Textaufrufe melden ihren Ergebnistyp und den Pfad eines falschen Argumenttyps`() {
        val count = PropertyDefinition("count", DataType.INTEGER, calculated = true)
        val schema = identity.copy(propertyDefinitions = identity.propertyDefinitions + count)
        val expression = call("length", attr("given_name"))
        val packageWithCount = pkg(rule("text_length", "count", expression))
        assertEquals("count", RuleChecker.check(packageWithCount, { schema }, declarations).single().writes.attributeId)

        val wrongStart = call("substring", attr("given_name"), literal("TEXT", "eins"))
        val error = assertThrows<BlfException> {
            RuleChecker.check(pkg(rule("slice", "display_name", wrongStart)), snapshots, declarations)
        }
        assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, error.code)
        assertTrue(error.message.orEmpty().contains(".effect.value.args[1]"))
    }

    /** @spec SPEC-460 Nr. 5 und Nr. 6 */
    @Test
    fun `toText nimmt Skalare an und meldet das Listenargument am Ausdruckspfad`() {
        val textValue = call("toText", literal("INTEGER", "42"))
        RuleChecker.check(pkg(rule("render", "display_name", textValue)), snapshots, declarations)

        val tags = PropertyDefinition("tags", DataType.LIST, elementType = DataType.TEXT)
        val schema = identity.copy(propertyDefinitions = identity.propertyDefinitions + tags)
        val error = assertThrows<BlfException> {
            RuleChecker.check(pkg(rule("render", "display_name", call("toText", attr("tags")))), { schema }, declarations)
        }
        assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, error.code)
        assertTrue(error.message.orEmpty().contains(".effect.value.args[0]"))
    }

    /**
     * @spec SPEC-461 Nr. 2 b)
     * @spec SPEC-027
     */
    @Test
    fun `liefert den dependencyGraph aus den attr-Knoten`() {
        val graph = RuleChecker.check(
            pkg(rule("display_name", "display_name", """{"op": "concat", "args": [${attr("given_name")}, ${attr("family_name")}]}""")),
            snapshots,
            declarations,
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

    /**
     * @spec SPEC-461 Nr. 2 a) und b)
     * @spec SPEC-027
     * @spec SPEC-460 Nr. 3 c)
     * @spec SPEC-011
     */
    @Test
    fun `Relationspfad führt den Endtyp und erhält Zyklen über Typgrenzen`() {
        val first = identity.copy(relationDefinitions = listOf(RelationDefinition("unit", "unit", 0, 1)))
        val second = identity.copy("unit", relationDefinitions = listOf(RelationDefinition("member", "identity", 0, 1)))
        val definitions = mapOf(first.typeId to first, second.typeId to second)
        val reference = pathAttribute("given_name", "unit")
        val checked = RuleChecker.check(pkg(rule("source", "display_name", reference)), definitions::get, declarations)
        assertEquals(setOf(AttributeRead("unit", "given_name", listOf("unit"))), checked.single().readPaths)
        assertEquals(setOf(AttributeRef("unit", "given_name")), checked.single().reads)
        val circular = pkg(
            rule("source", "display_name", pathAttribute("sort_name", "unit")),
            rule("target", "sort_name", pathAttribute("display_name", "member"), "unit"),
            schemaRefs = """["identity", "unit"]""",
        )
        assertEquals(ErrorCode.RULE_CYCLE_DETECTED, code { RuleChecker.check(circular, definitions::get, declarations) })
    }

    /**
     * @spec SPEC-460 Nr. 3 c), Nr. 5 und Nr. 11
     * @spec SPEC-186 Nr. 3
     */
    @Test
    fun `unbekannte Relationen und unpassende Endtypen werden vor der Aktivierung abgewiesen`() {
        val first = identity.copy(relationDefinitions = listOf(
            RelationDefinition("unit", "unit", 0, 1), RelationDefinition("many", "unit", 0, null),
        ))
        val second = identity.copy("unit")
        val definitions = mapOf(first.typeId to first, second.typeId to second)
        val broken = listOf(pathAttribute("given_name", "unknown"), pathAttribute("active", "unit"),
            pathAttribute("given_name", "many"))
        broken.forEach { expression ->
            assertEquals(ErrorCode.RULE_PACKAGE_REJECTED,
                code { RuleChecker.check(pkg(rule("source", "display_name", expression)), definitions::get, declarations) })
        }
        assertThrows<PackageFormatException> { pkg(rule("source", "display_name", pathAttribute("given_name"))) }
        assertThrows<PackageFormatException> {
            pkg(rule("source", "display_name", pathAttribute("given_name", *Array(32) { "unit" })))
        }
    }

    /**
     * @spec SPEC-460 Nr. 3 c) und Nr. 5
     * @spec SPEC-461 Nr. 2 b)
     */
    @Test
    fun `Mehrfachpfade behalten im Graph den Endtyp und prüfen den Elementtyp des Ziels`() {
        val calculated = PropertyDefinition("amounts", DataType.LIST, elementType = DataType.DECIMAL, calculated = true)
        val root = identity.copy(
            propertyDefinitions = identity.propertyDefinitions + calculated,
            relationDefinitions = listOf(RelationDefinition("many", "unit", 0, null)),
        )
        val terminal = SchemaSnapshot("unit", "", listOf(PropertyDefinition("amount", DataType.DECIMAL)), emptyList())
        val definitions = mapOf(root.typeId to root, terminal.typeId to terminal)
        val path = pathAttribute("amount", "many")
        val matched = pkg(rule("source", "amounts", path))
        val checked = RuleChecker.check(matched, definitions::get, declarations)
        assertEquals(setOf(AttributeRead("unit", "amount", listOf("many"))), checked.single().readPaths)

        val wrongType = root.copy(propertyDefinitions = listOf(calculated.copy(elementType = DataType.INTEGER)))
        val scalarPath = root.copy(relationDefinitions = listOf(RelationDefinition("many", "unit", 0, 1)))
        for (invalid in listOf(wrongType, scalarPath)) {
            val mismatch = definitions + (invalid.typeId to invalid)
            assertEquals(ErrorCode.RULE_PACKAGE_REJECTED,
                code { RuleChecker.check(matched, mismatch::get, declarations) })
        }
    }

    /**
     * Ein numerisch unzulässiges Argument weist das Paket ab und nennt den Pfad des Arguments unter `effect.value`: das
     * Lesen bei einem Dezimaltext mit führender Null, die Prüfung bei Rundungsstellen über 18 oder aus einem Attribut,
     * bei Text statt Zahl und bei `min` mit einem skalaren Argument. Beide Fehlerarten führt die Einreichung als
     * `RULE_PACKAGE_REJECTED`; eine `PackageFormatException` hier betrifft keine Prozessdefinition.
     *
     * @spec SPEC-460 Nr. 4, Nr. 5 und Nr. 6
     */
    @Test
    fun `numerisch unzulässige Argumente nennen ihren Ausdruckspfad`() {
        val numbers = SchemaSnapshot("rechnung", "", listOf(
            PropertyDefinition("quantity", DataType.INTEGER, required = true),
            PropertyDefinition("total", DataType.DECIMAL, decimal = DecimalDefinition(6, 2), calculated = true),
        ), emptyList())
        val definitions = mapOf(numbers.typeId to numbers)
        val quantity = """{"op": "attr", "source": "resource", "name": "quantity"}"""
        val bad = listOf(
            call("add", literal("DECIMAL", "01.0"), literal("INTEGER", "1")) to ".args[0].value",
            call("round", literal("DECIMAL", "2.50"), literal("INTEGER", "19")) to ".args[1]",
            call("round", literal("DECIMAL", "2.50"), quantity) to ".args[1]",
            call("sub", literal("TEXT", "2"), literal("INTEGER", "1")) to ".args[0]",
            call("min", literal("INTEGER", "1")) to ".args[0]",
        )
        for ((value, path) in bad) {
            val failure = assertThrows<RuntimeException> {
                val read = pkg(rule("r", "total", value, typeId = "rechnung"), schemaRefs = "[\"rechnung\"]")
                RuleChecker.check(read, definitions::get, declarations)
            }
            when (failure) {
                is BlfException -> assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, failure.code, path)
                is PackageFormatException -> assertFalse(failure.processDefinition, path)
                else -> throw failure
            }
            assertTrue(failure.message.orEmpty().contains(".effect.value$path"), failure.message)
        }
    }

    private fun pathAttribute(name: String, vararg path: String): String {
        val jsonPath = path.joinToString(",") { "\"$it\"" }
        return """{"op":"attr","source":"resource","name":"$name","path":[$jsonPath]}"""
    }

    /**
     * @spec SPEC-460 Nr. 5 und Nr. 6
     * @spec SPEC-461 Nr. 2
     * @spec SPEC-463 Nr. 1 b) und Nr. 5
     */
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
        ).map { code { RuleChecker.check(it, snapshots, declarations) } }
        assertEquals(List(8) { ErrorCode.RULE_PACKAGE_REJECTED }, codes)
    }

    /**
     * @spec SPEC-461 Nr. 2 a)
     * @spec SPEC-011
     */
    @Test
    fun `direkte und transitive Zyklen weisen mit RULE_CYCLE_DETECTED ab`() {
        val direct = pkg(rule("r", "display_name", """{"op": "trim", "args": [${attr("display_name")}]}"""))
        val transitive = pkg(
            rule("a", "display_name", """{"op": "trim", "args": [${attr("sort_name")}]}"""),
            rule("b", "sort_name", """{"op": "trim", "args": [${attr("display_name")}]}"""),
        )
        assertEquals(listOf(ErrorCode.RULE_CYCLE_DETECTED, ErrorCode.RULE_CYCLE_DETECTED), listOf(direct, transitive).map { code { RuleChecker.check(it, snapshots, declarations) } })
        val chain = pkg(
            rule("a", "display_name", """{"op": "trim", "args": [${attr("sort_name")}]}"""),
            rule("b", "sort_name", """{"op": "trim", "args": [${attr("given_name")}]}"""),
        )
        assertEquals(2, RuleChecker.check(chain, snapshots, declarations).size)
    }

    /**
     * @spec SPEC-461 Nr. 2 a)
     * @spec SPEC-011
     */
    @Test
    fun `ueber mehrere Pakete hoechstens ein Schreiber je Attribut und kein Zyklus`() {
        val first = RuleChecker.check(pkg(rule("a", "display_name", """{"op": "trim", "args": [${attr("sort_name")}]}"""), packageId = "p1"), snapshots, declarations)
        val sameTarget = RuleChecker.check(pkg(rule("b", "display_name", attr("given_name")), packageId = "p2"), snapshots, declarations)
        val closing = RuleChecker.check(pkg(rule("b", "sort_name", attr("display_name")), packageId = "p2"), snapshots, declarations)
        assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, code { RuleChecker.checkTogether(first + sameTarget) })
        assertEquals(ErrorCode.RULE_CYCLE_DETECTED, code { RuleChecker.checkTogether(first + closing) })
    }

    private val decide = """{"ruleId": "berichte", "typeId": "identity", "when": {"op": "eq", "args": [${attr("given_name")},
        {"op": "literal", "type": "TEXT", "value": "Ada"}]}, "effect": {"kind": "DECIDE", "decision": "B", "explanation": "x"}}"""

    private fun process(
        ruleId: String,
        identityId: String,
        declared: ProcessDeclarations = declarations,
        trigger: String = """{"eventType": "ObjectChanged.v2", "typeId": "identity"}""",
    ) = RulePackageReader.read(
        """{"formatVersion": "1", "packageId": "p", "version": "1", "schemaRefs": ["identity"], "rules": [$decide,
        ${rule("display_name", "display_name", attr("given_name"))}],
        "processes": [{"id": "zuweisen", "trigger": $trigger, "steps": [
          {"stepId": "check", "type": "EVALUATE_RULE", "ruleId": "$ruleId"},
          {"stepId": "assign", "type": "APPLY_COMMAND", "commandType": "ASSIGN_ROLE", "fields": {"identityId": $identityId,
            "roleId": {"op": "literal", "type": "UUID", "value": "6f1c2a9e-3b57-4d0a-9c1e-8a4f2b7d5e10"}}}]}]}""".toByteArray(),
        declared,
    ).content

    /**
     * Dass der Graph keinen Eintrag der DECIDE-Regel führt, gilt so im Code; die Spezifikation führt den Graphen bei
     * den berechneten Attributen (SPEC-461 Nr. 2 b)) und nennt für DECIDE, dass sie nichts schreibt.
     *
     * @spec SPEC-462 Nr. 3 und Nr. 4
     * @spec SPEC-461 Nr. 4
     */
    @Test
    fun `DECIDE steht nicht im Graph, eine Definition nennt DECIDE und Felder vom Typ UUID`() {
        val graph = RuleChecker.check(process("berichte", attr("${'$'}id")), snapshots, declarations)
        assertEquals(listOf("display_name"), graph.map { it.ruleId })
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code { RuleChecker.check(process("display_name", attr("${'$'}id")), snapshots, declarations) })
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code { RuleChecker.check(process("berichte", attr("given_name")), snapshots, declarations) })
    }

    /**
     * @spec SPEC-462 Nr. 2 und Nr. 3
     * @spec SPEC-465 Nr. 4
     */
    @Test
    fun `eine geladene Definition bindet die DECIDE-Regel an identity und verlangt ihren Ereigniserzeuger`() {
        val bound = declarations.copy(eventTypes = listOf(EventTypeDeclaration("RoleAssignmentChanged.v1", declared = false)))
        val loaded = process("berichte", attr("${'$'}id"), bound, """{"eventType": "RoleAssignmentChanged.v1"}""")

        assertEquals(listOf("display_name"), RuleChecker.check(loaded, snapshots, bound).map { it.ruleId })
        val error = assertThrows<BlfException> { RuleChecker.check(loaded, snapshots, declarations) }
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, error.code)
        assertTrue(error.message.orEmpty().contains("trigger.eventType"))
    }

    private fun declaring(identityId: AttributeType, roleId: AttributeType) = ProcessDeclarations(
        listOf(
            CommandDeclaration(
                "ASSIGN_ROLE",
                listOf(FieldDeclaration("identityId", identityId, true), FieldDeclaration("roleId", roleId, true)), candidate = true,
            ),
        ),
    )

    /**
     * Mit der Deklaration der Spezifikation (`identityId` und `roleId` als `UUID`) weist die Prüfung `given_name`
     * (`TEXT`) für `identityId` ab. Die abweichenden Deklarationen sind Gegenproben dafür, dass der Typ eines Felds aus
     * den `ProcessDeclarations` kommt: Mit `identityId` als `TEXT` gilt `given_name`, mit `roleId` als `TEXT` gilt das
     * UUID-Literal nicht.
     *
     * @spec SPEC-457 Nr. 3
     * @spec SPEC-462 Nr. 4
     * @spec SPEC-401 Nr. 1 a)
     */
    @Test
    fun `den Typ eines Feldes nennt die Deklaration des Befehls`() {
        val textual = declaring(AttributeType.TEXT, AttributeType.UUID)
        // given_name ist TEXT: nach der Deklaration `identityId` TEXT gültig, nach der mit UUID nicht.
        assertEquals(listOf("display_name"), RuleChecker.check(process("berichte", attr("given_name"), textual), snapshots, textual).map { it.ruleId })
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code { RuleChecker.check(process("berichte", attr("given_name")), snapshots, declarations) })
        // roleId ist ein UUID-Literal: nach der Deklaration TEXT nicht gültig.
        val wrong = declaring(AttributeType.UUID, AttributeType.TEXT)
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, code { RuleChecker.check(process("berichte", attr("${'$'}id"), wrong), snapshots, wrong) })
    }

    private fun literal(type: String, value: String) = """{"op": "literal", "type": "$type", "value": "$value"}"""

    private fun call(op: String, vararg args: String) = """{"op": "$op", "args": [${args.joinToString()}]}"""

    private val id = """{"op": "attr", "source": "resource", "name": "${'$'}id"}"""

    private fun graphOf(attributeId: String, value: String) = RuleChecker.check(pkg(rule("r", attributeId, value)), snapshots, declarations)

    /** Meldung der Abweisung eines Wertausdrucks für [attributeId]: Paket/Regel, Pfad und Grund. */
    private fun rejection(attributeId: String, value: String): String =
        assertThrows<BlfException> { graphOf(attributeId, value) }.message!!

    private fun assertRejected(message: String, attributeId: String, value: String) {
        val actual = rejection(attributeId, value)
        assertEquals("p/r $message", actual)
    }

    /** @spec SPEC-460 Nr. 5 und Nr. 6 */
    @Test
    fun `coalesce, eq und ne verlangen Argumente gleichen Typs`() {
        val text = attr("given_name")
        val flag = attr("active")
        assertEquals(1, graphOf("display_name", call("coalesce", text, literal("TEXT", "x"))).size)
        assertEquals(1, graphOf("flag", call("eq", flag, flag)).size)
        assertEquals(1, graphOf("flag", call("ne", text, text)).size)
        assertRejected(
            "${'$'}.rules[0].effect.value: Argumente verschiedenen Typs", "display_name", call("coalesce", text, flag),
        )
        assertRejected("${'$'}.rules[0].effect.value: Argumente verschiedenen Typs", "flag", call("eq", text, flag))
        assertRejected("${'$'}.rules[0].effect.value: Argumente verschiedenen Typs", "flag", call("ne", flag, text))
    }

    /**
     * @spec SPEC-460 Nr. 5 und Nr. 6
     * @spec SPEC-461 Nr. 2
     */
    @Test
    fun `coalesce hat den Typ seiner Argumente, eq und ne haben BOOLEAN`() {
        val text = attr("given_name")
        assertRejected("${'$'}.rules[0].effect.value: Typ passt nicht zum Attribut", "flag", call("coalesce", text, text))
        assertRejected("${'$'}.rules[0].effect.value: Typ passt nicht zum Attribut", "display_name", call("eq", text, text))
        assertRejected("${'$'}.rules[0].effect.value: Typ passt nicht zum Attribut", "display_name", call("ne", text, text))
    }

    /**
     * @spec SPEC-460 Nr. 5 und Nr. 6
     * @spec SPEC-461 Nr. 2
     */
    @Test
    fun `if verlangt eine BOOLEAN-Bedingung und Zweige gleichen Typs und hat den Typ der Zweige`() {
        val text = attr("given_name")
        val flag = attr("active")
        assertEquals(1, graphOf("display_name", call("if", flag, text, text)).size)
        assertEquals(1, graphOf("flag", call("if", flag, flag, flag)).size)
        assertRejected(
            "${'$'}.rules[0].effect.value.args[0]: Bedingung ist nicht BOOLEAN", "display_name", call("if", text, text, text),
        )
        assertRejected("${'$'}.rules[0].effect.value: Zweige verschiedenen Typs", "display_name", call("if", flag, text, flag))
        assertRejected("${'$'}.rules[0].effect.value: Typ passt nicht zum Attribut", "flag", call("if", flag, text, text))
    }

    /**
     * @spec SPEC-460 Nr. 5 und Nr. 6
     * @spec SPEC-461 Nr. 2
     */
    @Test
    fun `and, or und not verlangen BOOLEAN und haben den Typ BOOLEAN`() {
        val text = attr("given_name")
        val flag = attr("active")
        for (op in listOf("and", "or")) {
            assertEquals(1, graphOf("flag", call(op, flag, flag)).size)
            assertRejected("${'$'}.rules[0].effect.value: Argument ist nicht BOOLEAN", "flag", call(op, flag, text))
            assertRejected("${'$'}.rules[0].effect.value: Typ passt nicht zum Attribut", "display_name", call(op, flag, flag))
        }
        assertEquals(1, graphOf("flag", call("not", flag)).size)
        assertRejected("${'$'}.rules[0].effect.value: Argument ist nicht BOOLEAN", "flag", call("not", text))
        assertRejected("${'$'}.rules[0].effect.value: Typ passt nicht zum Attribut", "display_name", call("not", flag))
    }

    /**
     * @spec SPEC-460 Nr. 5 und Nr. 6
     * @spec SPEC-461 Nr. 2
     */
    @Test
    fun `isNull und exists haben den Typ BOOLEAN, exists verlangt einen attr-Knoten`() {
        val text = attr("given_name")
        assertEquals(1, graphOf("flag", call("isNull", text)).size)
        assertEquals(1, graphOf("flag", call("exists", text)).size)
        assertRejected("${'$'}.rules[0].effect.value: Typ passt nicht zum Attribut", "display_name", call("isNull", text))
        assertRejected(
            "${'$'}.rules[0].effect.value.args[0]: exists verlangt einen attr-Knoten", "flag", call("exists", call("trim", text)),
        )
        assertRejected(
            "${'$'}.rules[0].effect.value.args[0]: kein Attribut des Typs", "flag", call("exists", attr("unknown")),
        )
    }

    private val counter = SchemaSnapshot("zaehler", "", listOf(
        PropertyDefinition("flag", DataType.BOOLEAN), PropertyDefinition("rank", DataType.INTEGER),
        PropertyDefinition("amount", DataType.DECIMAL, decimal = DecimalDefinition(20, 2)),
        PropertyDefinition("label", DataType.TEXT),
        PropertyDefinition("count", DataType.INTEGER, calculated = true),
        PropertyDefinition("total", DataType.DECIMAL, decimal = DecimalDefinition(30, 2), calculated = true),
        PropertyDefinition("ok", DataType.BOOLEAN, calculated = true),
    ), emptyList())

    /** Prüfung einer Regel auf `zaehler`, die [value] nach [attributeId] schreibt. */
    private fun counterChecked(attributeId: String, value: String): CheckedPackage {
        val read = pkg(rule("r", attributeId, value, typeId = "zaehler"), schemaRefs = "[\"zaehler\"]")
        return RuleChecker.checkTyped(read, { id: String -> counter.takeIf { id == "zaehler" } }, declarations)
    }

    private fun counterRejection(attributeId: String, value: String): String =
        assertThrows<BlfException> { counterChecked(attributeId, value) }.message!!

    /**
     * Z1 bis Z3 in Regeln: `if` (zweites und drittes Argument) und `coalesce` nehmen `INTEGER` und `DECIMAL` in jeder
     * Stellung an und haben den Typ `DECIMAL`. Das zeigt das Ziel: Ein berechnetes Attribut `DECIMAL` nimmt den Wert,
     * eines vom Typ `INTEGER` nicht; zwei Zweige `INTEGER` gehen in ein `INTEGER`. `add` über das Ergebnis hat den Typ
     * `DECIMAL`, `eq` und `lt` vergleichen es mit `INTEGER` und `DECIMAL`. `INTEGER` mit `TEXT` bleibt ein Verstoß am
     * Knoten des Aufrufs. Jeder Aufruf `if` und `coalesce` vom Typ `DECIMAL` steht in `decimalChoices`, einer vom Typ
     * `INTEGER` nicht.
     *
     * @spec SPEC-460 Nr. 5 Umwandlung bei if und coalesce
     * @spec SPEC-460 Nr. 6 if, coalesce, add
     * @spec SPEC-461 Nr. 2
     */
    @Test
    fun `if und coalesce mischen INTEGER und DECIMAL zum Typ DECIMAL`() {
        val flag = attr("flag")
        val rank = attr("rank")
        val amount = attr("amount")
        val decimals = listOf(
            call("if", flag, rank, amount), call("if", flag, amount, rank), call("coalesce", rank, amount),
            call("coalesce", amount, rank, rank),
        )
        for (value in decimals) {
            assertEquals(1, counterChecked("total", value).graph.size, value)
            assertEquals(
                "p/r ${'$'}.rules[0].effect.value: Typ passt nicht zum Attribut", counterRejection("count", value),
            )
            assertEquals(
                "p/r ${'$'}.rules[0].effect.value: Typ passt nicht zum Attribut",
                counterRejection("count", call("add", value, literal("INTEGER", "1"))),
            )
            assertEquals(1, counterChecked("ok", call("eq", value, literal("INTEGER", "1"))).graph.size, value)
            assertEquals(1, counterChecked("ok", call("lt", value, literal("DECIMAL", "1.5"))).graph.size, value)
        }
        assertEquals(1, counterChecked("count", call("if", flag, rank, literal("INTEGER", "2"))).graph.size)
        assertEquals(1, counterChecked("count", call("coalesce", rank, rank)).graph.size)
        assertEquals(
            "p/r ${'$'}.rules[0].effect.value: Zweige verschiedenen Typs",
            counterRejection("total", call("if", flag, rank, attr("label"))),
        )
        assertEquals(
            "p/r ${'$'}.rules[0].effect.value: Argumente verschiedenen Typs",
            counterRejection("total", call("coalesce", rank, attr("label"))),
        )
        val read = pkg(rule("r", "total", call("if", flag, call("if", flag, rank, rank), amount), typeId = "zaehler"),
            schemaRefs = "[\"zaehler\"]")
        val choices = RuleChecker.checkTyped(read, { id: String -> counter.takeIf { id == "zaehler" } }, declarations)
            .decimalChoices
        val outer = (read.rules.single().effect as Effect.SetCalculated).value as Expr.Call
        assertTrue(choices.single() === outer)
    }

    /** @spec SPEC-460 Nr. 5 */
    @Test
    fun `ein Fehler in einem verschachtelten Argument nennt seinen Pfad`() {
        val text = attr("given_name")
        assertRejected(
            "${'$'}.rules[0].effect.value.args[1].args[1]: kein Attribut des Typs",
            "display_name",
            call("concat", text, call("concat", text, attr("unknown"))),
        )
    }

    /**
     * Dass `$id` nicht als gelesenes Attribut des Graphen gilt, ist der Ist-Zustand des Codes;
     * die Spezifikation nennt `$id` als Objektkennung.
     *
     * @spec SPEC-460 Nr. 3 a)
     */
    @Test
    fun `das Attribut id hat den Typ UUID und gilt nicht als gelesenes Attribut`() {
        val graph = graphOf("flag", call("eq", id, id))
        assertEquals(emptySet<AttributeRef>(), graph.single().reads)
        assertRejected("${'$'}.rules[0].effect.value: Argumente verschiedenen Typs", "flag", call("eq", id, attr("given_name")))
        assertTrue(rejection("display_name", id).endsWith("Typ passt nicht zum Attribut"))
    }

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

    /** @spec SPEC-460 Nr. 3 c) und Nr. 5 */
    @Test
    fun `die vorhandene Prüfung geschützter Relationsattribute gilt auch für Befehlsfelder`() {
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
