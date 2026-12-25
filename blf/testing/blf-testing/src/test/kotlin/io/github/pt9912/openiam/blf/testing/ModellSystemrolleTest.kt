package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.PolicyDecision.Outcome
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.Resource
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.security.DefaultAuthorizationStep
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.DOCUMENT
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.DOCUMENT_ID
import io.github.pt9912.openiam.blf.testing.ModellWelt.Companion.REGISTRY
import io.github.pt9912.openiam.blf.testing.memory.MemorySystemRoles
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Systemrolle im aktiven Modell über `DefaultAuthorizationStep` mit `TenantModelPolicy` ([ModellWelt]) und dem Double
 * [MemorySystemRoles] als `SystemRoleProvider`: Allein eine Regel mit `principal.systemRoles` erlaubt `object.read`.
 */
class ModellSystemrolleTest {
    /**
     * Die Systemrolle gilt je Entscheidung: Nach dem Entzug weist der Schritt die nächste Frage desselben Aufrufers in
     * derselben Transaktion ab. `object.read` ist keine vorbehaltene Aktion; über sie entscheidet allein das Modell.
     *
     * @spec SPEC-382 Nr. 3 und Nr. 6
     * @spec SPEC-460 Nr. 3 b) principal.systemRoles
     */
    @Test
    fun `eine Bedingung liest die Systemrolle je Entscheidung vom Provider`() {
        val welt = ModellWelt()
        val keys = Freigabe()
        val scope = welt.tenant(keys)
        welt.install(scope, keys, model())
        val version = checkNotNull(REGISTRY.snapshot(DOCUMENT)).version
        welt.put(scope, listOf(ObjectInstance(
            scope.tenantId, DOCUMENT_ID, DOCUMENT, version, 1, mapOf("name" to TypedValue.Text("sichtbar")),
        )))
        val roles = MemorySystemRoles(null)
        val step = DefaultAuthorizationStep(welt.welt.tenants, welt.policy, welt.policyData, welt.clock, roles.provider)
        val question = listOf(Question("object.read", Resource(ResourceKind.OBJECT, DOCUMENT, DOCUMENT_ID)))
        welt.unit.execute(scope) { tx ->
            val caller = step.resolve(tx, welt.context(scope), LockMode.SHARED)
            fun denied() = assertThrows<BlfException> { step.authorize(tx, caller, question) }.code

            assertEquals(ErrorCode.ACCESS_DENIED, denied())
            roles.assign(scope.tenantId, caller.principal.issuer, caller.principal.principalId)
            assertEquals(Outcome.ALLOW, step.authorize(tx, caller, question).single().outcome)
            roles.revoke(scope.tenantId, caller.principal.issuer, caller.principal.principalId)
            assertEquals(ErrorCode.ACCESS_DENIED, denied())
        }
    }

    /** Modell mit der Erlaubnis für die Systemrolle und einem Prüffall ohne sie. */
    private fun model(): ByteArray {
        val rule = mapOf(
            "ruleId" to "lesen_mit_rolle", "actions" to listOf("object.read"), "effect" to "ALLOWANCE",
            "resource" to mapOf("typeId" to DOCUMENT),
            "condition" to mapOf("op" to "containsItem", "args" to listOf(
                mapOf("op" to "attr", "source" to "principal", "name" to "systemRoles"),
                mapOf("op" to "literal", "type" to "TEXT", "value" to "security-officer"),
            )),
        )
        val state = mapOf(
            "identities" to emptyList<Any>(), "principals" to emptyList<Any>(),
            "objects" to listOf(mapOf("typeId" to DOCUMENT, "objectId" to DOCUMENT_ID.toString(),
                "attributes" to mapOf("name" to "sichtbar"), "undetermined" to emptyList<String>())),
            "relations" to emptyList<Any>(), "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
        )
        val request = mapOf(
            "action" to "object.read",
            "principal" to mapOf("issuer" to KatalogWelt.ISSUER, "principalId" to "operator"),
            "resource" to mapOf("kind" to "OBJECT", "typeId" to DOCUMENT, "objectId" to DOCUMENT_ID.toString()),
        )
        val case = mapOf("caseId" to "ohne_rolle", "expected" to "DENY", "request" to request, "state" to state)
        return CanonicalJson.write(mapOf(
            "formatVersion" to "1", "packageId" to "systemrolle", "version" to "1",
            "policyModel" to mapOf(
                "rules" to listOf(rule), "protectedAttributes" to emptyList<Any>(), "testCases" to listOf(case),
            ),
        )).toByteArray()
    }
}
