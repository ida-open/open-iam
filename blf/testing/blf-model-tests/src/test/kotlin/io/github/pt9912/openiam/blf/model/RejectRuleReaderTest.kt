package io.github.pt9912.openiam.blf.model

import io.github.pt9912.openiam.blf.api.AttributeType
import io.github.pt9912.openiam.blf.api.TypedValue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RejectRuleReaderTest {
    private fun read(effect: String, condition: String? = null): Rule = RulePackageReader.read(
        """{"formatVersion":"1","packageId":"qualitaet","version":"1","schemaRefs":["article"],"rules":[
            {"ruleId":"checking","typeId":"article",
            "effect":$effect${condition?.let { ",\"when\":$it" }.orEmpty()}}]}"""
            .toByteArray(), null,
    ).content.rules.single()

    private val effect = """{"kind":"REJECT","code":"CheckArticle"}"""

    /** @spec SPEC-461 Nr. 1 die konstante Wirkung und der optionale Bedingungsausdruck einer Validierung */
    @Test
    fun `liest Validierung mit oder ohne Bedingung`() {
        assertEquals(Rule("checking", "article", Effect.Reject("CheckArticle")), read(effect))
        val condition = """{"op":"literal","type":"BOOLEAN","value":false}"""
        assertEquals(
            Rule("checking", "article", Effect.Reject("CheckArticle"),
                Expr.Literal(AttributeType.BOOLEAN, TypedValue.Bool(false))),
            read(effect, condition),
        )
    }

    /** @spec SPEC-460 Nr. 3 c) die Pfadform eines weiteren Objekts im Ausdruck der Regel */
    @Test
    fun `liest einen deklarierten mehrstufigen Pfad in der Bedingung`() {
        val condition = """{"op":"attr","source":"resource","name":"blank","path":["section","department"]}"""
        assertEquals(Expr.Attr("blank", listOf("section", "department")), read(effect, condition).condition)
    }

    /** @spec SPEC-461 Nr. 1 der Code einer Validierung besteht aus einer einzigen zulässigen Konstante */
    @Test
    fun `weist nicht zur Validierung gehoerende Wirkungsfelder und ungueltige Codes ab`() {
        val invalidEffects = listOf(
            """{"kind":"REJECT"}""" to ".code",
            """{"kind":"REJECT","code":"invalid code"}""" to ".code",
            """{"kind":"REJECT","code":"${"A".repeat(65)}"}""" to ".code",
            """{"kind":"REJECT","code":{"op":"literal","type":"TEXT","value":"CheckArticle"}}""" to ".code",
            """{"kind":"REJECT","code":"CheckArticle","attributeId":"name"}""" to ".attributeId",
        )
        for ((invalid, suffix) in invalidEffects) {
            assertEquals("$.rules[0].effect$suffix", assertThrows<PackageFormatException> { read(invalid) }.path)
        }
        val longest = "C" + "_".repeat(63)
        assertEquals(Effect.Reject(longest), read("""{"kind":"REJECT","code":"$longest"}""").effect)
    }
}
