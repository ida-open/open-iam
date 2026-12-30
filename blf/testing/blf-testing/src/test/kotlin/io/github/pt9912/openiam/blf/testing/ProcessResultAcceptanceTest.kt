package io.github.pt9912.openiam.blf.testing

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
import io.github.pt9912.openiam.blf.model.RulePackageReader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Übergabe signierter Pakete mit Regelbezügen über den Katalog. */
internal class ProcessResultAcceptanceTest {
    private val world = KatalogWelt()
    private val keys = Freigabe()
    private val commands = ProcessDeclarations(listOf(
        CommandDeclaration("UPDATE_OBJECT", listOf(FieldDeclaration("typeId", AttributeType.TEXT, true),
            FieldDeclaration("objectId", AttributeType.UUID, true)), candidate = true),
        CommandDeclaration("ASSIGN_ROLE", listOf(FieldDeclaration("identityId", AttributeType.UUID, true),
            FieldDeclaration("roleId", AttributeType.UUID, true)), candidate = true),
    ))
    private val snapshot = SchemaSnapshot("note", "1", listOf(
        PropertyDefinition("done", DataType.BOOLEAN), PropertyDefinition("number", DataType.INTEGER),
        PropertyDefinition("title", DataType.TEXT), PropertyDefinition("computed", DataType.BOOLEAN, calculated = true),
        PropertyDefinition("secret", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
    ), emptyList())
    private val catalog = world.Instanz(keys.eintraege, commands, listOf(snapshot))
    private val scope = world.tenant().also { catalog.allowlist.apply(it, keys.eintraege) }

    private val result = """{"op":"result","stepId":"r1"}"""
    private val uuid = """{"op":"literal","type":"UUID","value":"00000000-0000-0000-0000-000000000001"}"""
    private val text = """{"op":"literal","type":"TEXT","value":"note"}"""
    private val decision = """{"kind":"DECIDE","decision":"YES","explanation":"ok"}"""
    private val rule = """{"ruleId":"test","typeId":"note","effect":$decision}"""
    private val property = "$.processes[0].steps[2].fields.properties."

    private fun file(expression: String, attribute: String = "done", rules: String = rule) =
        """{"formatVersion":"1","packageId":"check","version":"1","schemaRefs":["note"],"rules":[$rules],
        "processes":[{"id":"note_process","trigger":{"eventType":"ObjectChanged.v2","typeId":"note"},
          "steps":[{"stepId":"r1","type":"EVALUATE_RULE","ruleId":"test"},
                   {"stepId":"path","type":"BRANCH","on":"r1","then":"c1","otherwise":"later"},
                   {"stepId":"c1","type":"APPLY_COMMAND","commandType":"UPDATE_OBJECT","fields":{
                     "typeId":$text,"objectId":$uuid,"properties":{"$attribute":$expression}}},
                   {"stepId":"later","type":"EVALUATE_RULE","ruleId":"test"},
                   {"stepId":"c2","type":"APPLY_COMMAND","commandType":"ASSIGN_ROLE","fields":{
                     "identityId":{"op":"if","args":[$result,$uuid,{"op":"attr","source":"resource","name":"${'$'}id"}]},
                     "roleId":$uuid}}]}]}""".encodeToByteArray()

    private fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString()}]}"""

    private fun submit(bytes: ByteArray) = catalog.submit(scope, bytes, keys.nachweis(scope.tenantId, bytes))

    private fun rejected(bytes: ByteArray, path: String, code: ErrorCode = ErrorCode.PROCESS_DEFINITION_INVALID) {
        val failure = assertThrows<BlfException> { submit(bytes) }
        assertEquals(code, failure.code, failure.message)
        assertTrue(failure.message.orEmpty().contains(path), "$path in ${failure.message}")
    }

    /**
     * @spec SPEC-460 Nr. 2, 5 und 6
     * @spec SPEC-462 Nr. 3 und 4
     */
    @Test
    fun `der Katalog nimmt Boolesche Regelbezüge im Attribut und in der Auswahl der Identität an`() {
        val nested = call("and", call("not", call("isNull", result)), call("coalesce", result, result))
        val stand = submit(file(nested))
        assertEquals(stand, catalog.activate(scope, stand))
        assertEquals(stand, catalog.load(scope, stand))
    }

    /**
     * @spec SPEC-460 Nr. 2
     * @spec SPEC-462 Nr. 3
     */
    @Test
    fun `der Bezug verlangt einen früheren Regelschritt und genau das Feld stepId`() {
        val prefix = property + "done.args[0]."
        for (id in listOf("later", "c1", "path", "absent", "")) {
            rejected(file(call("not", result.replace("r1", id))), prefix + "stepId")
        }
        rejected(file(call("not", """{"op":"result"}""")), prefix + "stepId")
        rejected(file(call("not", """{"op":"result","stepId":"r1","args":[]}""")), prefix + "args")
    }

    /** @spec SPEC-460 Nr. 2 */
    @Test
    fun `Regelbedingungen und Berechnungen weisen result mit dem Ausdruckspfad ab`() {
        val decisionRule = """{"ruleId":"test","typeId":"note","effect":$decision,"when":$result}"""
        val calculated = """{"ruleId":"copy","typeId":"note","effect":{"kind":"SET_CALCULATED_ATTRIBUTE",
            "attributeId":"computed","value":$result}}"""
        rejected(file(result, rules = decisionRule), "$.rules[0].when.op", ErrorCode.RULE_PACKAGE_REJECTED)
        rejected(file(result, rules = "$rule,$calculated"), "$.rules[1].effect.value.op", ErrorCode.RULE_PACKAGE_REJECTED)
    }

    /**
     * @spec SPEC-460 Nr. 5 und 6
     * @spec SPEC-186 Nr. 5
     */
    @Test
    fun `Typprüfung weist falschen Feldtyp Addition exists und geschützten Zweig ab`() {
        val one = """{"op":"literal","type":"INTEGER","value":"1"}"""
        val secret = """{"op":"attr","source":"resource","name":"secret"}"""
        rejected(file(result, "title"), property + "title")
        rejected(file(call("add", result, one), "number"), property + "number")
        rejected(file(call("exists", result)), property + "done.args[0]")
        rejected(file(call("if", result, secret, text), "title"), property + "title.args[1]")
    }

    /** @spec SPEC-460 Nr. 11 */
    @Test
    fun `das Regelresultat zählt an der absoluten Tiefengrenze mit`() {
        val deepest = (1 until RulePackageReader.MAX_EXPRESSION_DEPTH).fold(result) { arg, _ -> call("not", arg) }
        rejected(file(call("not", deepest)), property + "done")
        submit(file(deepest))
    }
}
