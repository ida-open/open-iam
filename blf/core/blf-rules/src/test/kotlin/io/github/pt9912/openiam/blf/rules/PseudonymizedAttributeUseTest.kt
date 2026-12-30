package io.github.pt9912.openiam.blf.rules

import io.github.pt9912.openiam.blf.api.AttributeRead
import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.CommandDeclaration
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.FieldDeclaration
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.RulePackageReader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

/**
 * Verwendung pseudonymisierter Attribute in Regeln und Befehlsfeldern, je Fall für beide Arten der Pseudonymisierung.
 * `secret` und `other` sind pseudonymisiert, `name` ist ein gewöhnliches Attribut desselben Typs. Verglichen wird die
 * ganze Meldung einer Abweisung; sie nennt weder ein Literal noch den Ausdruck. Jeder Ausdruck einer Regel steht im
 * `when` von `DECIDE` und von `REJECT` und als Wert eines berechneten Attributs.
 */
class PseudonymizedAttributeUseTest {
    private val declarations = ProcessDeclarations(listOf(
        CommandDeclaration("CREATE_OBJECT", listOf(FieldDeclaration("typeId", AttributeType.TEXT, true)),
            candidate = true),
        CommandDeclaration("UPDATE_OBJECT", listOf(
            FieldDeclaration("typeId", AttributeType.TEXT, true),
            FieldDeclaration("objectId", AttributeType.UUID, true),
        ), candidate = true),
        CommandDeclaration("NOTE", listOf(
            FieldDeclaration("text", AttributeType.TEXT, false), FieldDeclaration("flag", AttributeType.BOOLEAN, false),
        ), candidate = true),
    ))

    private fun forEachKind(case: (Pseudonymization) -> Unit) =
        listOf(Pseudonymization.DETERMINISTIC, Pseudonymization.TOKENIZED).forEach(case)

    private fun person(kind: Pseudonymization) = SchemaSnapshot("person", "1", listOf(
        PropertyDefinition("secret", DataType.TEXT, pseudonymization = kind),
        PropertyDefinition("other", DataType.TEXT, pseudonymization = kind),
        PropertyDefinition("name", DataType.TEXT),
        PropertyDefinition("active", DataType.BOOLEAN),
        PropertyDefinition("known", DataType.BOOLEAN, calculated = true),
        PropertyDefinition("label", DataType.TEXT, calculated = true),
    ), listOf(RelationDefinition("boss", "person", 0, 1), RelationDefinition("team", "person", 0, null),
        RelationDefinition("peer", "person", 0, 1), RelationDefinition("external", "external", 0, 1)))

    private fun attr(name: String, vararg path: String): String {
        val steps = if (path.isEmpty()) "" else ""","path":[${path.joinToString { "\"$it\"" }}]"""
        return """{"op":"attr","source":"resource","name":"$name"$steps}"""
    }

    private fun text(value: String) = """{"op":"literal","type":"TEXT","value":"$value"}"""

    private fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString()}]}"""

    private val secret = attr("secret")
    private val name = attr("name")
    private val no = """{"op":"literal","type":"BOOLEAN","value":false}"""
    private val zero = """{"op":"literal","type":"INTEGER","value":"0"}"""
    private val texts = """{"op":"literal","type":"LIST<TEXT>","value":["x"]}"""

    private fun check(kind: Pseudonymization, body: String): List<RuleDependency> = checkTyped(kind, body).graph

    private fun checkTyped(kind: Pseudonymization, body: String): CheckedPackage {
        val file = """{"formatVersion":"1","packageId":"p","version":"1","schemaRefs":["person"],$body}"""
        val content = RulePackageReader.read(file.toByteArray(), declarations).content
        val person = person(kind)
        val external = SchemaSnapshot("external", "1", person.propertyDefinitions, emptyList())
        return RuleChecker.checkTyped(content, listOf(person, external).associateBy { it.typeId }::get, declarations)
    }

    private fun condition(expr: String) = """"rules":[{"ruleId":"r","typeId":"person","when":$expr,
        "effect":{"kind":"DECIDE","decision":"D","explanation":"x"}}]"""

    private fun validation(expr: String) = """"rules":[{"ruleId":"r","typeId":"person","when":$expr,
        "effect":{"kind":"REJECT","code":"C"}}]"""

    private fun calculated(target: String, expr: String) = """"rules":[{"ruleId":"r","typeId":"person",
        "effect":{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"$target","value":$expr}}]"""

    private fun command(type: String, fields: String) = """"processes":[{"id":"w",
        "trigger":{"eventType":"ObjectChanged.v2","typeId":"person"},
        "steps":[{"stepId":"s","type":"APPLY_COMMAND","commandType":"$type","fields":{$fields}}]}]"""

    /** `CREATE_OBJECT` und `UPDATE_OBJECT`, die `attributeId` auf den Ausdruck setzen. */
    private fun objectCommands(attributeId: String, expr: String): List<String> {
        val fields = """"typeId":${text("person")},"properties":{"$attributeId":$expr}"""
        return listOf(command("CREATE_OBJECT", fields),
            command("UPDATE_OBJECT", """"objectId":${attr("${'$'}id")},$fields"""))
    }

    private fun assertRejected(
        kind: Pseudonymization, body: String, code: ErrorCode, path: String, reason: String = PROTECTED,
    ) {
        val hint = "$kind $body"
        val failure = assertThrows<BlfException>(hint) { check(kind, body) }
        val subject = if (code == ErrorCode.PROCESS_DEFINITION_INVALID) "p/w" else "p/r"
        assertEquals(code to "$subject $path: $reason", failure.code to failure.message, hint)
    }

    /** Weist einen Ausdruck vom Typ `BOOLEAN` in jeder Stelle einer Regel mit dem Pfad [at] ab. */
    private fun assertRuleRejected(kind: Pseudonymization, expr: String, at: String, reason: String = PROTECTED) {
        val rejected = ErrorCode.RULE_PACKAGE_REJECTED
        assertRejected(kind, condition(expr), rejected, "$.rules[0].when$at", reason)
        assertRejected(kind, validation(expr), rejected, "$.rules[0].when$at", reason)
        assertRejected(kind, calculated("known", expr), rejected, "$.rules[0].effect.value$at", reason)
    }

    /**
     * @spec SPEC-238 Nr. 1 exists, isNull, eq und ne mit demselben Attribut
     * @spec SPEC-186 Nr. 5
     * @spec SPEC-027 dependencyGraph
     */
    @Test
    fun `Existenz und Gleichheit desselben Attributs sind in Regeln zulaessig`() = forEachKind { kind ->
        val exists = call("exists", secret)
        val same = call("eq", secret, secret)
        val allowed = listOf(
            exists, call("isNull", secret), same, call("ne", secret, secret), call("if", exists, attr("active"), no),
            call("if", same, no, attr("active")), call("coalesce", same, no), call("and", exists, same),
        )
        for (expr in allowed) {
            assertEquals(emptyList<RuleDependency>(), check(kind, condition(expr)), expr)
            val rejecting = checkTyped(kind, validation(expr))
            assertEquals(emptyList<RuleDependency>(), rejecting.graph, expr)
            val validated = rejecting.validationReads.getValue("r")
            assertEquals(true, AttributeRead("person", "secret", emptyList()) in validated, expr)
            val rule = check(kind, calculated("known", expr)).single()
            assertEquals(AttributeRef("person", "known"), rule.writes)
            assertEquals(true, AttributeRef("person", "secret") in rule.reads, expr)
        }
        val label = check(kind, calculated("label", call("if", exists, text("ja"), text("nein")))).single()
        assertEquals(setOf(AttributeRef("person", "secret")), label.reads)
    }

    /**
     * @spec SPEC-238 Nr. 1 Vergleich mit einem Text-Literal, Ausdruckspfad
     * @spec SPEC-186 Nr. 5
     */
    @Test
    fun `der Vergleich mit einem Literal wird am geschuetzten Argument abgewiesen`() = forEachKind { kind ->
        for (op in listOf("eq", "ne")) {
            assertRuleRejected(kind, call(op, secret, text("Klartext")), ".args[0]")
            assertRuleRejected(kind, call(op, text("Klartext"), secret), ".args[1]")
            assertRuleRejected(kind, call("not", call(op, text("Klartext"), secret)), ".args[0].args[1]")
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 Vergleich mit einem anderen Attribut
     * @spec SPEC-186 Nr. 5
     */
    @Test
    fun `der Vergleich mit einem anderen Attribut wird abgewiesen`() = forEachKind { kind ->
        for (op in listOf("eq", "ne")) {
            assertRuleRejected(kind, call(op, secret, attr("other")), ".args[0]")
            assertRuleRejected(kind, call(op, attr("other"), secret), ".args[0]")
            assertRuleRejected(kind, call(op, secret, name), ".args[0]")
            assertRuleRejected(kind, call(op, name, secret), ".args[1]")
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 jeder andere Operator
     * @spec SPEC-186 Nr. 5
     */
    @Test
    fun `die Ordnung wird auch mit demselben Attribut abgewiesen`() = forEachKind { kind ->
        for (op in listOf("lt", "le", "gt", "ge")) {
            check(kind, condition(call(op, name, name)))
            assertRuleRejected(kind, call(op, secret, secret), ".args[0]")
            assertRuleRejected(kind, call(op, name, secret), ".args[1]")
        }
    }

    /**
     * Jede Operation der Regelsprache ist hier eingeordnet. Je Argumentstelle, die einen `TEXT` nimmt, steht das
     * gewöhnliche Attribut als angenommene Gegenprobe und an derselben Stelle das pseudonymisierte. Operationen mit
     * eigenem Fall, darunter `dateAdd` und `dateDiff` mit ihrer Einheit, nennt `ownCase`.
     *
     * @spec SPEC-238 Nr. 1 jede Ausdrucksfunktion, jeder andere Operator
     * @spec SPEC-186 Nr. 5 geschlossene Menge
     */
    @Test
    fun `jede Operation auf Text weist den geschuetzten Wert an jeder Argumentstelle ab`() = forEachKind { kind ->
        val textual = mapOf(
            "concat" to listOf(name, name, name), "lower" to listOf(name), "upper" to listOf(name),
            "trim" to listOf(name), "length" to listOf(name), "substring" to listOf(name, zero),
            "contains" to listOf(name, name), "startsWith" to listOf(name, name), "endsWith" to listOf(name, name),
            "replaceLiteral" to listOf(name, name, name), "toText" to listOf(name), "toNumber" to listOf(name),
            "in" to listOf(name, texts), "containsItem" to listOf(texts, name),
        )
        val ownCase = setOf("exists", "isNull", "eq", "ne", "lt", "le", "gt", "ge", "if", "coalesce",
            "dateAdd", "dateDiff")
        val withoutText = setOf(
            "and", "or", "not", "add", "sub", "mul", "div", "abs", "min", "max", "round", "floor", "ceil",
            "size", "isEmpty", "distinct",
        )
        assertEquals(RulePackageReader.OPERATIONS.keys, textual.keys + ownCase + withoutText)
        for ((op, args) in textual) {
            check(kind, condition(call("isNull", call(op, *args.toTypedArray()))))
            for (index in args.indices.filter { args[it] == name }) {
                val protected = args.toMutableList().also { it[index] = secret }
                assertRuleRejected(kind, call("isNull", call(op, *protected.toTypedArray())), ".args[0].args[$index]")
            }
        }
    }

    /**
     * Die Einheit ist ein Literal: Mit ihm sind beide Operationen angenommen, ein gewöhnliches Attribut an derselben
     * Stelle ist als Einheit ungültig, das pseudonymisierte ist als unzulässige Verwendung abgewiesen.
     *
     * @spec SPEC-238 Nr. 1 jede Ausdrucksfunktion
     * @spec SPEC-186 Nr. 5 geschlossene Menge
     */
    @Test
    fun `die Einheit von dateAdd und dateDiff nimmt den geschuetzten Wert nicht`() = forEachKind { kind ->
        val day = """{"op":"literal","type":"DATE","value":"2026-01-31"}"""
        val one = """{"op":"literal","type":"INTEGER","value":"1"}"""
        for ((op, second) in listOf("dateAdd" to one, "dateDiff" to day)) {
            fun use(unit: String) = call("isNull", call(op, day, second, unit))
            check(kind, condition(use(text("DAYS"))))
            assertRuleRejected(kind, use(name), ".args[0].args[2]", "ungültige literale Einheit")
            assertRuleRejected(kind, use(secret), ".args[0].args[2]")
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 jede andere Verwendung: if und coalesce
     * @spec SPEC-186 Nr. 5
     */
    @Test
    fun `if und coalesce geben den geschuetzten Wert nicht weiter`() = forEachKind { kind ->
        val exists = call("exists", secret)
        val passed = mapOf(
            call("if", exists, secret, text("x")) to 1, call("if", exists, text("x"), secret) to 2,
            call("if", exists, secret, secret) to 1, call("coalesce", secret, text("x")) to 0,
            call("coalesce", text("x"), secret) to 1, call("coalesce", secret, secret) to 0,
        )
        for ((expr, index) in passed) {
            assertRejected(kind, calculated("label", expr), ErrorCode.RULE_PACKAGE_REJECTED,
                "$.rules[0].effect.value.args[$index]")
            assertRuleRejected(kind, call("isNull", expr), ".args[0].args[$index]")
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 Eingabe eines berechneten Attributs
     * @spec SPEC-186 Nr. 5
     */
    @Test
    fun `der geschuetzte Wert ist kein Ergebnis einer Regel`() = forEachKind { kind ->
        val rejected = ErrorCode.RULE_PACKAGE_REJECTED
        check(kind, calculated("label", name))
        assertRejected(kind, calculated("label", secret), rejected, "$.rules[0].effect.value")
        assertRejected(kind, condition(secret), rejected, "$.rules[0].when")
        assertRejected(kind, validation(secret), rejected, "$.rules[0].when")
    }

    /** @spec SPEC-238 Nr. 1 Existenz und Vergleich desselben Attributs im berechneten Wert */
    @Test
    fun `einfache Pfade zum selben geschuetzten Attribut tragen den Vergleich und den Lesegraphen`() =
        forEachKind { kind ->
            val boss = attr("secret", "boss")
            val peer = attr("secret", "peer")
            val nested = attr("secret", "boss", "peer")
            val allowed = listOf(
                call("exists", boss), call("isNull", nested), call("eq", secret, boss),
                call("ne", boss, secret), call("eq", boss, peer), call("ne", peer, boss),
            )
            for (expr in allowed) {
                val rule = check(kind, calculated("known", expr)).single()
                val paths = listOf(emptyList(), listOf("boss"), listOf("peer"), listOf("boss", "peer"))
                    .filter { attr("secret", *it.toTypedArray()) in expr }
                assertEquals(paths.map { AttributeRead("person", "secret", it) }.toSet(), rule.readPaths.toSet(), expr)
            }
        }

    /** @spec SPEC-238 Nr. 1 Nur einzelne Werte desselben Attributs, auch über Pfade. */
    @Test
    fun `ein Pfad gibt weder fremde Attribute noch Sammlungen oder Ausdruecke frei`() = forEachKind { kind ->
        val boss = attr("secret", "boss")
        val team = attr("secret", "team")
        val rejected = ErrorCode.RULE_PACKAGE_REJECTED
        val path = "$.rules[0].effect.value"
        val cells = mapOf(
            call("eq", boss, text("x")) to ".args[0]",
            call("ne", boss, attr("secret", "external")) to ".args[0]",
            call("lt", boss, boss) to ".args[0]",
            call("isNull", call("lower", boss)) to ".args[0].args[0]",
            call("eq", team, team) to ".args[0].name",
            call("exists", team) to ".args[0].name",
            call("isNull", call("size", team)) to ".args[0].args[0].name",
            call("isNull", call("distinct", team)) to ".args[0].args[0].name",
            call("isEmpty", team) to ".args[0].name",
            call("isNull", call("size", team)) to ".args[0].args[0].name",
            call("containsItem", team, secret) to ".args[0].name",
        )
        for ((expr, at) in cells) {
            assertRejected(kind, calculated("known", expr), rejected, "$path$at")
            assertRejected(kind, condition(expr), rejected, "$.rules[0].when$at")
            assertRejected(kind, validation(expr), rejected, "$.rules[0].when$at")
            assertRejected(kind, command("NOTE", """"flag":$expr"""), ErrorCode.PROCESS_DEFINITION_INVALID,
                "$.processes[0].steps[0].fields.flag$at")
        }
        for (body in objectCommands("secret", boss)) {
            assertRejected(kind, body, ErrorCode.PROCESS_DEFINITION_INVALID,
                "$.processes[0].steps[0].fields.properties.secret")
        }
        assertRejected(kind, command("NOTE", """"text":$boss"""), ErrorCode.PROCESS_DEFINITION_INVALID,
            "$.processes[0].steps[0].fields.text")
        assertRejected(kind, calculated("label", boss), rejected, path)
    }

    /** @spec SPEC-238 Nr. 1 Lesewege der Validierung für Existenz und Vergleich desselben Attributs */
    @Test
    fun `Validierungen lesen geschuetzte Einzelwerte entlang der genannten Pfade`() = forEachKind { kind ->
        val boss = attr("secret", "boss")
        val peer = attr("secret", "peer")
        val nested = attr("secret", "boss", "peer")
        val allowed = listOf(
            call("exists", boss), call("isNull", nested), call("exists", nested), call("isNull", peer),
            call("eq", secret, boss), call("ne", boss, secret), call("eq", boss, secret),
            call("eq", boss, peer), call("ne", peer, boss),
        )
        for (expr in allowed) {
            val result = checkTyped(kind, validation(expr))
            val paths = listOf(emptyList(), listOf("boss"), listOf("peer"), listOf("boss", "peer"))
                .filter { attr("secret", *it.toTypedArray()) in expr }
            val reads = paths.map { AttributeRead("person", "secret", it) }.toSet()
            assertEquals(mapOf("r" to reads), result.validationReads, expr)
        }
    }

    /**
     * @spec SPEC-461 Nr. 3 f) Verbot berechneter Attribute neben einem zulässigen Vergleich
     * @spec SPEC-238 Nr. 1
     */
    @Test
    fun `eine Validierung darf neben dem Vergleich kein berechnetes Attribut lesen`() = forEachKind { kind ->
        val comparison = call("eq", secret, attr("secret", "boss"))
        for (calculated in listOf(attr("known"), attr("known", "boss"))) {
            assertRejected(kind, validation(call("and", comparison, calculated)), ErrorCode.RULE_PACKAGE_REJECTED,
                "$.rules[0].when.args[1].name", "berechnetes Attribut in einer Validierung")
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 Einzelpfade in DECIDE und APPLY_COMMAND
     * @spec SPEC-460 Nr. 5
     */
    @Test
    fun `einzelne Werte am Pfad sind in Entscheidung und Befehl zulaessig`() = forEachKind { kind ->
        val boss = attr("secret", "boss")
        val peer = attr("secret", "peer")
        val allowed = listOf(
            call("exists", boss), call("isNull", attr("secret", "boss", "peer")), call("eq", secret, boss),
            call("ne", boss, secret), call("eq", boss, peer), call("ne", peer, boss),
        )
        for (expr in allowed) {
            val chosen = call("if", expr, text("x"), text("y"))
            val bodies = listOf(condition(expr), command("NOTE", """"flag":$expr,"text":$chosen""")) +
                objectCommands("active", expr) + objectCommands("name", chosen)
            for (body in bodies) assertDoesNotThrow(body) { check(kind, body) }
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 Ausdruck einer Prozessdefinition
     * @spec SPEC-186 Nr. 5
     * @spec SPEC-460 Nr. 5 Fehlercode und Ausdruckspfad in einer Prozessdefinition
     */
    @Test
    fun `ein Befehlsfeld liest den geschuetzten Wert nicht`() = forEachKind { kind ->
        val cells = listOf(
            Triple("text", secret, ""), Triple("text", call("lower", secret), ".args[0]"),
            Triple("text", call("coalesce", name, secret), ".args[1]"),
            Triple("flag", call("eq", secret, text("Klartext")), ".args[0]"),
            Triple("flag", call("eq", name, secret), ".args[1]"),
        )
        for ((field, expr, at) in cells) {
            assertRejected(kind, command("NOTE", """"$field":$expr"""), ErrorCode.PROCESS_DEFINITION_INVALID,
                "$.processes[0].steps[0].fields.$field$at")
        }
    }

    /**
     * @spec SPEC-401 Nr. 1 e) (5) Ein PseudonymizedValue passt nicht zum Typ des Attributs
     * @spec SPEC-238 Nr. 1 Ausdruck einer Prozessdefinition
     * @spec SPEC-186 Nr. 5
     */
    @Test
    fun `properties liest den geschuetzten Wert nicht, auch nicht fuer dasselbe Attribut`() = forEachKind { kind ->
        val cells = listOf(
            Triple("name", secret, ""), Triple("secret", secret, ""), Triple("other", secret, ""),
            Triple("name", call("trim", secret), ".args[0]"),
            Triple("secret", call("if", call("exists", secret), secret, text("x")), ".args[1]"),
        )
        for ((attributeId, expr, at) in cells) {
            for (body in objectCommands(attributeId, expr)) {
                assertRejected(kind, body, ErrorCode.PROCESS_DEFINITION_INVALID,
                    "$.processes[0].steps[0].fields.properties.$attributeId$at")
            }
        }
    }

    /** @spec SPEC-401 Nr. 1 e) (2) */
    @Test
    fun `ein pseudonymisiertes Ziel nimmt Literal und gewoehnliches Attribut`() = forEachKind { kind ->
        for (expr in listOf(text("x"), name, call("lower", name))) {
            for (body in objectCommands("secret", expr)) assertDoesNotThrow(body) { check(kind, body) }
        }
    }

    /**
     * @spec SPEC-238 Nr. 1 exists, isNull, eq und ne mit demselben Attribut
     * @spec SPEC-186 Nr. 5
     */
    @Test
    fun `Existenz und Gleichheit sind in Befehlsfeldern zulaessig`() = forEachKind { kind ->
        val tests = listOf(call("exists", secret), call("isNull", secret), call("eq", secret, secret),
            call("ne", secret, secret))
        for (test in tests) {
            val chosen = call("if", test, name, text("x"))
            val bodies = listOf(command("NOTE", """"flag":$test,"text":$chosen""")) +
                objectCommands("active", test) + objectCommands("name", chosen)
            for (body in bodies) assertDoesNotThrow(body) { check(kind, body) }
        }
    }

    private companion object {
        const val PROTECTED = "unzulässige Verwendung eines pseudonymisierten Attributs"
    }
}
