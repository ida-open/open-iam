package io.github.pt9912.openiam.blf.catalog

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.model.Effect
import io.github.pt9912.openiam.blf.model.Expr
import io.github.pt9912.openiam.blf.model.RulePackageReader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RejectRuleCatalogTest {
    private val fixture = CatalogFixture()
    private val catalog = fixture.catalog()

    private fun file(version: String, attribute: String) = """
        {"formatVersion":"1","packageId":"qualitaet","version":"$version","schemaRefs":["identity"],
         "rules":[{"ruleId":"name_required","typeId":"identity","when":{"op":"isNull","args":[
           {"op":"attr","source":"resource","name":"$attribute"}]},
           "effect":{"kind":"REJECT","code":"NameRequired"}}]}
    """.toByteArray()

    private fun submit(file: ByteArray) = catalog.submit(fixture.context(), file, fixture.approval(file)).stand

    /** @spec SPEC-461 Nr. 1 und Nr. 3 eine gültige deklarierte Validierungsregel */
    @Test
    fun `regulaer signierte Validierungsregel wird entgegengenommen und als Paketstand aktiviert`() {
        val stand = submit(file("1", "given_name"))
        catalog.activate(fixture.context(), stand.packageId, stand.version, stand.digest)
        fixture.read { tx ->
            assertEquals(listOf(stand), catalog.activeStands(tx, fixture.tenant))
            val content = checkNotNull(catalog.standContent(tx, fixture.tenant, stand.packageId, stand.version))
            assertEquals(stand, content.stand)
            val rule = RulePackageReader.read(content.canonical.toByteArray(), null).content.rules.single()
            assertEquals(Effect.Reject("NameRequired"), rule.effect)
            assertEquals(Expr.Call("isNull", listOf(Expr.Attr("given_name"))), rule.condition)
        }
        assertEquals(listOf("EXECUTED", "EXECUTED"), fixture.audit.map { it.outcome })
    }

    /** @spec SPEC-461 Nr. 3 f) die Typprüfung bei der Übergabe einer Validierungsregel */
    @Test
    fun `regulaer signierte unzulaessige Regel wird mit Ausdruckspfad abgewiesen und der gueltige Stand bleibt`() {
        val active = submit(file("1", "given_name"))
        catalog.activate(fixture.context(), active.packageId, active.version, active.digest)
        val before = fixture.records.rows
        val failure = assertThrows<BlfException> { submit(file("2", "display_name")) }
        assertEquals(ErrorCode.RULE_PACKAGE_REJECTED, failure.code)
        assertTrue(failure.message.orEmpty().contains("qualitaet/name_required $.rules[0].when.args[0].name"),
            failure.message)
        assertEquals(before, fixture.records.rows)
        fixture.read { tx ->
            assertEquals(listOf(active), catalog.activeStands(tx, fixture.tenant))
        }
        assertEquals("REJECTED", fixture.audit.last().outcome)
        assertEquals(ErrorCode.RULE_PACKAGE_REJECTED.name, fixture.audit.last().reasonCode)
    }
}
