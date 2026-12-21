package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.DOCUMENT
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.DOCUMENT_ID
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.PARENT
import java.math.BigDecimal
import java.nio.file.Path
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.io.TempDir

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TenantPolicyRuleDurchstichTest {
    private lateinit var url: String

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("tenant_policy_rules", TenantPolicyGraphFixture.schema(), work)
    }

    /** @spec SPEC-384 Nr. 2 d) Vergleich von call.time */
    @Test
    fun `Compiler und echter Aufruf vergleichen Zeitpunkte an der Mikrosekundengrenze`() {
        val app = prepare("datetime")
        app.install(RuleExamples.timeModel())
        assertEquals(Outcome.DENY, app.decide(at = Instant.parse("2099-01-01T00:00:00.099999Z")).outcome)
        assertEquals(Outcome.ALLOW, app.decide(at = Instant.parse("2099-01-01T00:00:00.100000Z")).outcome)
        assertEquals(Outcome.ALLOW, app.decide(at = Instant.parse("2099-01-01T00:00:00.100001Z")).outcome)
        assertEquals(Outcome.DENY, app.decide().outcome)
    }

    /** @spec SPEC-460 Nr. 9 */
    @Test
    fun `Compiler und echter Aufruf verwenden UTC Monatsende in der Zeitbedingung`() {
        val app = prepare("datetime-add")
        app.install(RuleExamples.dateModel())
        assertEquals(Outcome.DENY, app.decide(at = Instant.parse("2099-02-28T00:00:00.099999Z")).outcome)
        assertEquals(Outcome.ALLOW, app.decide(at = Instant.parse("2099-02-28T00:00:00.100000Z")).outcome)
        assertEquals(Outcome.ALLOW, app.decide(at = Instant.parse("2099-02-28T00:00:00.100001Z")).outcome)
    }

    /** @spec SPEC-460 Nr. 7 Vergleich nach Zahlenwert */
    @Test
    fun `signiertes Modell vergleicht Dezimalwerte aus PostgreSQL nach ihrem Zahlenwert`() {
        val model = RuleExamples.numericModel()
        for ((key, amount, expected) in listOf(
            Triple("numeric-equal", "0.00", Outcome.ALLOW),
            Triple("numeric-distinct", "0.01", Outcome.DENY),
        )) {
            val fixture = TenantPolicyGraphFixture(url, TenantId(key))
            fixture.prepare(BigDecimal(amount))
            fixture.install(model)
            assertEquals(expected, fixture.decide().outcome)
        }
    }

    private fun prepare(name: String) = TenantPolicyGraphFixture(url, TenantId(name)).also { it.prepare() }
}

private object RuleExamples {
    private val principal = mapOf("issuer" to "https://idp.example", "principalId" to "operator")
    private val protected = listOf(mapOf("typeId" to DOCUMENT, "attributeId" to "name", "onDenied" to "DENY"))

    fun timeModel(): ByteArray {
        val time = mapOf("op" to "attr", "source" to "call", "name" to "time")
        val limit = mapOf("op" to "literal", "type" to "DATETIME", "value" to "2099-01-01T00:00:00.1Z")
        val condition = mapOf("op" to "ge", "args" to listOf(time, limit))
        val before = case("before", "DENY", "object.read", at = "2099-01-01T00:00:00.099999Z")
        val equal = case("equal", "ALLOW", "object.read", at = "2099-01-01T00:00:00.100000Z")
        return encode("time-profile", listOf(rule("clock", "object.read") + ("condition" to condition)), listOf(before, equal))
    }

    fun dateModel(): ByteArray {
        val time = mapOf("op" to "attr", "source" to "call", "name" to "time")
        val base = mapOf("op" to "literal", "type" to "DATETIME", "value" to "2099-01-31T00:00:00.1Z")
        val one = mapOf("op" to "literal", "type" to "INTEGER", "value" to "1")
        val months = mapOf("op" to "literal", "type" to "TEXT", "value" to "MONTHS")
        val limit = mapOf("op" to "dateAdd", "args" to listOf(base, one, months))
        val condition = mapOf("op" to "ge", "args" to listOf(time, limit))
        val before = case("before", "DENY", "object.read", at = "2099-02-28T00:00:00.099999Z")
        val equal = case("equal", "ALLOW", "object.read", at = "2099-02-28T00:00:00.100000Z")
        return encode("date-profile", listOf(rule("clock", "object.read") + ("condition" to condition)), listOf(before, equal))
    }

    fun numericModel(
        deniedAmount: String = "9999.99", deniedAmounts: List<String> = listOf("-9999.99", "9999.99"),
    ): ByteArray {
        val value = mapOf("op" to "attr", "source" to "resource", "name" to "amount")
        val one = mapOf("op" to "literal", "type" to "INTEGER", "value" to "1")
        val equal = mapOf("op" to "literal", "type" to "DECIMAL", "value" to "1.00")
        val sum = mapOf("op" to "add", "args" to listOf(value, one))
        val condition = mapOf("op" to "eq", "args" to listOf(sum, equal))
        return encode("numeric-profile", listOf(rule("amount", "object.read") + ("condition" to condition)), listOf(
            case("numeric-equal", "ALLOW", "object.read", amount = "0.00"),
            case("numeric-distinct", "DENY", "object.read", amount = deniedAmount, amounts = deniedAmounts),
        ))
    }

    private fun encode(id: String, rules: List<Map<String, Any>>, cases: List<Map<String, Any>>): ByteArray =
        CanonicalJson.write(mapOf("formatVersion" to "1", "packageId" to id, "version" to "1",
            "policyModel" to mapOf("rules" to rules, "protectedAttributes" to protected, "testCases" to cases))).toByteArray()

    private fun rule(id: String, action: String, effect: String = "ALLOWANCE"): Map<String, Any> =
        mapOf("ruleId" to id, "actions" to listOf(action), "effect" to effect, "resource" to mapOf("typeId" to DOCUMENT))

    private fun case(
        id: String, expected: String, action: String, at: String? = null,
        amount: String? = null, amounts: List<String>? = null,
    ): Map<String, Any> {
        val attributes = mutableMapOf<String, Any>("name" to "sichtbar")
        if (amount != null) attributes["amount"] = amount
        if (amounts != null) attributes["amounts"] = amounts
        val obj = mapOf("typeId" to DOCUMENT, "objectId" to DOCUMENT_ID.toString(), "attributes" to attributes,
            "undetermined" to emptyList<String>())
        val target = mapOf("typeId" to "org_unit", "objectId" to PARENT.toString(), "attributes" to mapOf("name" to "oben"),
            "undetermined" to emptyList<String>())
        val resource = mapOf("kind" to "OBJECT", "typeId" to DOCUMENT, "objectId" to DOCUMENT_ID.toString())
        val request = mapOf("resource" to resource, "action" to action, "principal" to principal)
        val fixture = mapOf("caseId" to id, "expected" to expected, "request" to request,
            "state" to mapOf("identities" to emptyList<Any>(), "principals" to emptyList<Any>(),
                "objects" to listOf(obj, target), "relations" to emptyList<Any>(), "roles" to emptyList<Any>(),
                "records" to emptyList<Any>()))
        return if (at == null) fixture else fixture + ("call" to mapOf("time" to at, "permissions" to emptyList<String>()))
    }
}
