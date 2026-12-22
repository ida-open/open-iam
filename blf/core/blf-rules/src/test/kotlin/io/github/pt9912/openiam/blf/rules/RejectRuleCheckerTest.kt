package io.github.pt9912.openiam.blf.rules

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.RulePackageReader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RejectRuleCheckerTest {
    private val article = schema("article", "section")
    private val section = schema("section", "department")
    private val department = schema("department")
    private val snapshots = listOf(article, section, department).associateBy { it.typeId }

    private fun schema(type: String, next: String? = null) = SchemaSnapshot(
        type, "", listOf(
            PropertyDefinition("blank", DataType.BOOLEAN),
            PropertyDefinition("calculated", DataType.BOOLEAN, calculated = true),
            PropertyDefinition("title", DataType.TEXT),
        ), next?.let { listOf(RelationDefinition(it, it, 0, 1)) }.orEmpty(),
    )

    private fun attr(name: String, vararg path: String): String {
        val steps = if (path.isEmpty()) "" else ",\"path\":[${path.joinToString { "\"$it\"" }}]"
        return """{"op":"attr","source":"resource","name":"$name"$steps}"""
    }

    private fun call(op: String, vararg args: String) = """{"op":"$op","args":[${args.joinToString()}]}"""

    private fun reject(type: String, condition: String? = null) =
        """{"ruleId":"checking","typeId":"$type","effect":{"kind":"REJECT","code":"CheckArticle"}${
            condition?.let { ",\"when\":$it" }.orEmpty()
        }}"""

    private fun check(vararg rules: String, definitions: Map<String, SchemaSnapshot> = snapshots): CheckedPackage {
        val refs = definitions.keys.joinToString { "\"$it\"" }
        val file = """{"formatVersion":"1","packageId":"qualitaet","version":"1","schemaRefs":[$refs],"rules":[${rules.joinToString()}]}"""
        val content = RulePackageReader.read(file.toByteArray(), null).content
        return RuleChecker.checkTyped(content, definitions::get, null)
    }

    /**
     * @spec SPEC-461 Nr. 1 und Nr. 3 f)
     * @spec SPEC-460 Nr. 3 c)
     */
    @Test
    fun `Lesewege einer Validierung werden getrennt von den Abhaengigkeiten der berechneten Felder gesammelt`() {
        val terminal = department.copy(
            propertyDefinitions = department.propertyDefinitions + PropertyDefinition("available", DataType.BOOLEAN),
        )
        val definitions = snapshots + (terminal.typeId to terminal)
        val expr = call("and", attr("blank"), attr("available", "section", "department"))
        val calculated = """{"ruleId":"calculation","typeId":"article","effect":{"kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"calculated","value":${attr("blank")}}}"""
        val checked = check(reject("article", expr), calculated, definitions = definitions)
        val reads = checked.validationReads.getValue("checking").map { Triple(it.typeId, it.attributeId, it.path) }
        assertEquals(2, reads.size)
        assertEquals(
            setOf(
                Triple("article", "blank", emptyList<String>()),
                Triple("department", "available", listOf("section", "department")),
            ),
            reads.toSet(),
        )
        assertEquals(listOf("calculation"), checked.graph.map { it.ruleId })
        assertEquals(
            listOf(Triple("article", "blank", emptyList<String>())),
            checked.graph.single().readPaths.map { Triple(it.typeId, it.attributeId, it.path) },
        )
        val unconditional = check(reject("article")).validationReads
        assertEquals(setOf("checking"), unconditional.keys)
        assertTrue(unconditional.getValue("checking").isEmpty())
    }

    /**
     * @spec SPEC-461 Nr. 3
     * @spec SPEC-253 Nr. 10 d)
     */
    @Test
    fun `verwaltete Typen koennen keine Validierungsregel tragen`() {
        for (type in listOf("role", "account", "org_unit", "access_offer")) {
            val failure = assertThrows<BlfException> { check(reject(type), definitions = mapOf(type to schema(type))) }
            assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, failure.code)
            assertTrue(failure.message.orEmpty().contains("qualitaet/checking $.rules[0].typeId"))
        }
    }

    /** @spec SPEC-461 Nr. 3 f) die konkrete direkt und indirekt gelesene berechnete Position */
    @Test
    fun `berechnete Attribute sind auch in einem verschachtelten Ausdruck und am Pfadende unzulaessig`() {
        val cases = listOf(
            attr("calculated") to ".when.name",
            call("not", call("isNull", attr("calculated", "section"))) to ".when.args[0].args[0].name",
            call("and", attr("blank"), attr("calculated", "section", "department")) to ".when.args[1].name",
        )
        for ((condition, path) in cases) {
            val failure = assertThrows<BlfException> { check(reject("article", condition)) }
            assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, failure.code)
            assertTrue(failure.message.orEmpty().contains("qualitaet/checking $.rules[0]$path"), failure.message)
        }
    }

    /** @spec SPEC-238 Nr. 1 */
    @Test
    fun `geschuetzte Werte gelten in der Validierung allein im erlaubten Attributkontext`() {
        val protected = PropertyDefinition("label", DataType.TEXT, pseudonymization = Pseudonymization.DETERMINISTIC)
        val schema = article.copy(
            propertyDefinitions = article.propertyDefinitions + protected,
            relationDefinitions = article.relationDefinitions + RelationDefinition("previous", "article", 0, 1),
        )
        val definitions = snapshots + (schema.typeId to schema)
        val direct = attr("label")
        val prior = attr("label", "previous")
        for (condition in listOf(call("exists", direct), call("isNull", prior), call("eq", direct, prior), call("ne", prior, direct))) {
            assertTrue(check(reject("article", condition), definitions = definitions).validationReads.getValue("checking").isNotEmpty())
        }
        val literal = """{"op":"literal","type":"TEXT","value":"label"}"""
        val invalid = listOf(call("eq", direct, literal), call("isNull", call("lower", direct)))
        val paths = listOf(".when.args[0]", ".when.args[0].args[0]")
        for ((condition, path) in invalid.zip(paths)) {
            val failure = assertThrows<BlfException> { check(reject("article", condition), definitions = definitions) }
            assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, failure.code)
            assertTrue(failure.message.orEmpty().contains("qualitaet/checking $.rules[0]$path"), failure.message)
        }
    }

    /**
     * @spec SPEC-461 Nr. 1
     * @spec SPEC-460 Nr. 3 c) und Nr. 5
     */
    @Test
    fun `die Bedingung ist boolesch und liest nur gueltige Pfade`() {
        val cases = listOf(attr("title") to ".when", attr("blank", "unknown") to ".when.path[0]")
        for ((condition, path) in cases) {
            val failure = assertThrows<BlfException> { check(reject("article", condition)) }
            assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, failure.code)
            assertTrue(failure.message.orEmpty().contains("qualitaet/checking $.rules[0]$path"), failure.message)
        }
    }
}
