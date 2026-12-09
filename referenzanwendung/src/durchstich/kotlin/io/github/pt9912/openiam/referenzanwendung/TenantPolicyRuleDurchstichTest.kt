package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ModelContentError
import io.github.pt9912.openiam.blf.api.PackageRef
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.PolicyProcess
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.PackageEnvelope
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.DOCUMENT
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.DOCUMENT_ID
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.DOCUMENT_LINK
import io.github.pt9912.openiam.referenzanwendung.TenantPolicyGraphFixture.Companion.PARENT
import java.math.BigDecimal
import java.nio.file.Path
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TenantPolicyRuleDurchstichTest {
    private lateinit var url: String

    @BeforeAll
    fun schema(@TempDir work: Path) {
        url = installDerivedSchema("tenant_policy_rules", TenantPolicyGraphFixture.schema(), work)
    }

    @Test
    fun `nur passende Prozessregeln erlauben Schreiben und das allgemeine Verbot gilt weiterhin`() {
        val app = prepare("process")
        app.install(RuleExamples.processModel())
        val x = PolicyProcess("workflow", "confirm")
        val y = x.copy(definitionId = "other")
        val wrongPackage = x.copy(packageId = "other-package")
        val attribute = Resource(ResourceKind.OBJECT, DOCUMENT, DOCUMENT_ID, attributeId = "name", explicit = true)
        assertEquals(Outcome.ALLOW, app.decide("attribute.write", attribute, process = x).outcome)
        assertEquals(Outcome.DENY, app.decide("attribute.write", attribute, process = wrongPackage).outcome)
        assertEquals(Outcome.DENY, app.decide("attribute.write", attribute).outcome)
        val relation = Resource(ResourceKind.OBJECT, DOCUMENT, DOCUMENT_ID, relationTypeId = DOCUMENT_LINK, targetId = PARENT)
        assertEquals(Outcome.ALLOW, app.decide("relation.create", relation, process = x).outcome)
        assertEquals(Outcome.DENY, app.decide("relation.create", relation, process = y).outcome)
        assertEquals(Outcome.DENY, app.decide("relation.create", relation).outcome)
        assertEquals(Outcome.DENY, app.decide("relation.delete", relation, process = x).outcome)
    }

    @Test
    fun `Compiler und echter Aufruf vergleichen Zeitpunkte an der Mikrosekundengrenze`() {
        val app = prepare("datetime")
        app.install(RuleExamples.timeModel())
        assertEquals(Outcome.DENY, app.decide(at = Instant.parse("2099-01-01T00:00:00.099999Z")).outcome)
        assertEquals(Outcome.ALLOW, app.decide(at = Instant.parse("2099-01-01T00:00:00.100000Z")).outcome)
        assertEquals(Outcome.ALLOW, app.decide(at = Instant.parse("2099-01-01T00:00:00.100001Z")).outcome)
        assertEquals(Outcome.DENY, app.decide().outcome)
    }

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

    @Test
    fun `signierte Modellprüffälle halten die registrierte Dezimalgrenze auch in Listen ein`() {
        val app = prepare("numeric-boundary")
        app.install(RuleExamples.numericModel())
        val invalid = listOf(
            RuleExamples.numericModel(deniedAmount = "10000.00") to "amount",
            RuleExamples.numericModel(deniedAmount = "0.001") to "amount",
            RuleExamples.numericModel(deniedAmounts = listOf("10000.00")) to "amounts",
            RuleExamples.numericModel(deniedAmounts = listOf("0.001")) to "amounts",
        )
        for ((bytes, attribute) in invalid) {
            val envelope = PackageEnvelope.read(bytes)
            val ref = PackageRef(envelope.packageId, envelope.version, envelope.digest)
            val report = app.transactions.execute(app.scope) {
                app.policy.checkCandidate(it, app.scope, ref, envelope.canonical)
            }
            val code = ErrorCode.RULE_PACKAGE_REJECTED
            val path = "$.policyModel.testCases[1].state.objects[0].attributes.$attribute"
            assertEquals(path, report.contentErrors.single().fieldPath)
            assertEquals(code, assertThrows<BlfException> { app.submit(bytes) }.code)
        }
    }

    @Test
    fun `fehlendes und leeres Relationsziel nennen Fachcode Regel und Feldpfad`() {
        val app = prepare("target-code")
        for (target in listOf(null, emptyMap<String, Any>())) {
            val bytes = RuleExamples.incompleteTarget(target)
            val envelope = PackageEnvelope.read(bytes)
            val ref = PackageRef(envelope.packageId, envelope.version, envelope.digest)
            val report = app.transactions.execute(app.scope) {
                app.policy.checkCandidate(it, app.scope, ref, envelope.canonical)
            }
            val code = ErrorCode.POLICY_RELATION_TARGET_MISSING
            val path = "$.policyModel.rules[0].target"
            assertEquals(listOf(ModelContentError(code, "incomplete", path)), report.contentErrors)
            val failure = assertThrows<BlfException> { app.submit(bytes) }
            assertEquals(code, failure.code)
            assertTrue(failure.message.orEmpty().contains("incomplete $path"))
        }
    }

    private fun prepare(name: String) = TenantPolicyGraphFixture(url, TenantId(name)).also { it.prepare() }
}

private object RuleExamples {
    private val x = mapOf("packageId" to "workflow", "definitionId" to "confirm")
    private val y = x + ("definitionId" to "other")
    private val principal = mapOf("issuer" to "https://idp.example", "principalId" to "operator")
    private val protected = listOf(mapOf("typeId" to DOCUMENT, "attributeId" to "name", "onDenied" to "DENY"))

    fun processModel(): ByteArray {
        val attribute = rule("write_confirm", "attribute.write") +
            mapOf("process" to x, "attributes" to listOf("name"), "condition" to equalsText("resource", "name", "sichtbar"))
        val scopedDeny = relation("deny_other", "relation.create", "PROHIBITION") + ("process" to y)
        val allDeny = relation("deny_delete", "relation.delete", "PROHIBITION")
        val rules = listOf(attribute, scopedDeny, allDeny, relation("create_confirm", "relation.create") + ("process" to x),
            relation("create_other", "relation.create") + ("process" to y),
            relation("delete_confirm", "relation.delete") + ("process" to x))
        val cases = listOf(case("x-attribute", "ALLOW", "attribute.write", x), case("y-attribute", "DENY", "attribute.write", y),
            case("principal", "DENY", "attribute.write"), case("x-create", "ALLOW", "relation.create", x),
            case("y-create", "DENY", "relation.create", y), case("all-delete", "DENY", "relation.delete", x))
        return encode("process-profile", rules, cases)
    }

    fun timeModel(): ByteArray {
        val time = mapOf("op" to "attr", "source" to "call", "name" to "time")
        val limit = mapOf("op" to "literal", "type" to "DATETIME", "value" to "2099-01-01T00:00:00.1Z")
        val condition = mapOf("op" to "ge", "args" to listOf(time, limit))
        val before = case("before", "DENY", "object.read", at = "2099-01-01T00:00:00.099999Z")
        val equal = case("equal", "ALLOW", "object.read", at = "2099-01-01T00:00:00.100000Z")
        return encode("time-profile", listOf(rule("clock", "object.read") + ("condition" to condition)), listOf(before, equal))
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

    fun incompleteTarget(target: Map<String, Any>?): ByteArray {
        val descriptor = rule("incomplete", "relation.create")
        val rule = if (target == null) descriptor else descriptor + ("target" to target)
        return encode("incomplete-target", listOf(rule), listOf(case("control", "DENY", "object.read")))
    }

    private fun encode(id: String, rules: List<Map<String, Any>>, cases: List<Map<String, Any>>): ByteArray =
        CanonicalJson.write(mapOf("formatVersion" to "1", "packageId" to id, "version" to "1",
            "policyModel" to mapOf("rules" to rules, "protectedAttributes" to protected, "testCases" to cases))).toByteArray()

    private fun rule(id: String, action: String, effect: String = "ALLOWANCE"): Map<String, Any> =
        mapOf("ruleId" to id, "actions" to listOf(action), "effect" to effect, "resource" to mapOf("typeId" to DOCUMENT))

    private fun relation(id: String, action: String, effect: String = "ALLOWANCE") =
        rule(id, action, effect) + mapOf("relationTypes" to listOf(DOCUMENT_LINK), "target" to
            mapOf("condition" to equalsText("target", "name", "oben")))

    private fun equalsText(source: String, attribute: String, value: String) = mapOf("op" to "eq", "args" to listOf(
        mapOf("op" to "attr", "source" to source, "name" to attribute),
        mapOf("op" to "literal", "type" to "TEXT", "value" to value),
    ))

    private fun case(
        id: String, expected: String, action: String, process: Map<String, String>? = null, at: String? = null,
        amount: String? = null, amounts: List<String>? = null,
    ): Map<String, Any> {
        val attributes = mutableMapOf<String, Any>("name" to "sichtbar")
        if (amount != null) attributes["amount"] = amount
        if (amounts != null) attributes["amounts"] = amounts
        val obj = mapOf("typeId" to DOCUMENT, "objectId" to DOCUMENT_ID.toString(), "attributes" to attributes)
        val target = mapOf("typeId" to "org_unit", "objectId" to PARENT.toString(), "attributes" to mapOf("name" to "oben"))
        val resource = mapOf("kind" to "OBJECT", "typeId" to DOCUMENT, "objectId" to DOCUMENT_ID.toString())
        val request = mutableMapOf<String, Any>("resource" to resource, "action" to action)
        if (process == null) request["principal"] = principal else request["process"] = process
        if (action == "attribute.write") request["attributeId"] = "name"
        if (action.startsWith("relation.")) {
            request["relationTypeId"] = DOCUMENT_LINK
            request["targetRef"] = PARENT.toString()
        }
        val fixture = mapOf("caseId" to id, "expected" to expected, "request" to request,
            "state" to mapOf("objects" to listOf(obj, target)))
        return if (at == null) fixture else fixture + ("call" to mapOf("time" to at, "permissions" to emptyList<String>()))
    }
}
