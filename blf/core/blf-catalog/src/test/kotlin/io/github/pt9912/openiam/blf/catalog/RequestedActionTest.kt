package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.rules.RuleChecker
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RequestedActionTest {
    private val declarations = ProcessDeclarations(emptyList())
    private val article = SchemaSnapshot("article", "", listOf(
        PropertyDefinition("ready", DataType.BOOLEAN),
        PropertyDefinition("secret", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC),
        PropertyDefinition("label", DataType.TEXT, calculated = true),
    ), emptyList())
    private val fixture = CatalogFixture()
    private val catalog = fixture.catalog(identity = article, declarations = declarations)
    private val action = """"kind":"REQUEST_ACTION","action":"Send_1""""
    private val ready = """{"op":"attr","source":"resource","name":"ready"}"""

    private fun file(effect: String, condition: String? = null, type: String = "article"): ByteArray {
        val whenPart = condition?.let { """"when":$it,""" }.orEmpty()
        val refs = if (type == "article") """"article"""" else """"article","$type""""
        return """{"formatVersion":"1","packageId":"hinweis","version":"1","schemaRefs":[$refs],
          "rules":[{"ruleId":"notify","typeId":"$type",$whenPart"effect":{$effect}}],
          "processes":[{"id":"send","trigger":{"eventType":"ObjectChanged.v2","typeId":"article"},
          "steps":[{"stepId":"check","type":"EVALUATE_RULE","ruleId":"notify"}]}]}""".toByteArray()
    }

    private fun submit(bytes: ByteArray) = catalog.submit(fixture.context(), bytes, fixture.approval(bytes))

    /**
     * @spec SPEC-461 Nr. 1 Name und optionale Bedingung
     * @spec SPEC-462 Nr. 3 Zulassung derselben Regel am Regelschritt
     */
    @Test
    fun `der Katalog laesst Aktionen von einem bis zu 64 Zeichen am Regelschritt zu`() {
        for (name in listOf("A", "b" + "0".repeat(62) + "_")) for (condition in listOf(null, ready)) {
            val file = file(action.replace("Send_1", name), condition)
            val read = RulePackageReader.read(file, declarations).content.rules.single()
            assertEquals(Effect.RequestAction(name), read.effect)
            assertEquals(condition != null, read.condition != null)
            assertEquals("hinweis", submit(file).stand.packageId)
        }
    }

    /**
     * @spec SPEC-461 Nr. 1 genau eine Wirkung, action und boolesche Bedingung
     * @spec SPEC-238 Nr. 1 Vergleich eines pseudonymisierten Attributs mit einem Literal
     */
    @Test
    fun `die Uebergabe weist falsche Aktionsnamen fremde Felder und unzulaessige Bedingungen ab`() {
        val secret = """{"op":"attr","source":"resource","name":"secret"}"""
        val text = """{"op":"literal","type":"TEXT","value":"x"}"""
        val malformed = listOf("", "A".repeat(65), "a-b", "_a", "1a").map {
            file(action.replace("Send_1", it)) to "effect.action"
        } + listOf(
            file(""""kind":"REQUEST_ACTION"""") to "effect.action",
            file(""""kind":"REQUEST_ACTION","action":$text""") to "effect.action",
            file("""$action,"decision":"Extra"""") to "effect.decision",
            file(action, text) to "when",
            file(action, """{"op":"eq","args":[$secret,$text]}""") to "when",
        )
        for ((bytes, path) in malformed) {
            val failure = assertThrows<BlfException> { submit(bytes) }
            assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, failure.code)
            val message = checkNotNull(failure.message)
            assertTrue("notify" in message && "$.rules[0].$path" in message, message)
        }
        assertEquals(0, fixture.stored())
    }

    /** @spec SPEC-462 Nr. 3 Wirkung und Typ der Regel am Regelschritt */
    @Test
    fun `der Schritt weist Validierung Berechnung und eine Aktion eines anderen Typs ab`() {
        val calculated = """"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"label",
            "value":{"op":"literal","type":"TEXT","value":"a"}"""
        for (effect in listOf(""""kind":"REJECT","code":"Stop"""", calculated)) {
            val failure = assertThrows<BlfException> { submit(file(effect)) }
            assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, failure.code)
            assertTrue("$.processes[0].steps[0].ruleId" in checkNotNull(failure.message))
        }
        val other = article.copy(typeId = "other")
        val definitions = listOf(article, other).associateBy { it.typeId }
        val wrong = RulePackageReader.read(file(action, type = "other"), declarations)
        val failure = assertThrows<BlfException> { RuleChecker.check(wrong.content, definitions::get, declarations) }
        assertEquals(ErrorCode.PROCESS_DEFINITION_INVALID, failure.code)
        assertTrue("$.processes[0].steps[0].ruleId" in checkNotNull(failure.message))
    }
}
