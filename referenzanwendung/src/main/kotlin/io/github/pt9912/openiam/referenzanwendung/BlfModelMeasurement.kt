package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.time.Instant
import java.util.UUID

/** Die Steuerung lädt beide echten Modellstände und das Regelpaket über die produktiven Ports. */
class BlfModelMeasurement(
    private val app: BlfModelComposition,
    private val tenant: TenantId,
    private val keys: Freigabe = Freigabe(app.installationId),
) {
    fun initialize(): RuleStand {
        app.initialize(Tenant(tenant, TenantState.ACTIVE, 1, Instant.EPOCH))
        app.allowlist.apply(TransactionScope.Tenant(tenant), keys.eintraege)
        val control = activate(MODEL_CONTROL, models(control = true))
        val rules = checkNotNull(javaClass.getResourceAsStream("/regelpakete/anzeigename-blf-messung.json"))
            .use { it.readBytes() }
        activate(RULE_PACKAGE, rules)
        return control
    }

    /** Ersetzt das Kontrollmodell nach der Einrichtung des Bestands. */
    fun activateMeasurement(): RuleStand = activate(MODEL_RUN, models(control = false))

    fun context(): SecurityContext = SecurityContext(
        principalId = "steuerung", principalType = "USER", issuer = "https://messung.example",
        tenantId = tenant.value, identityId = null, permissions = setOf(PERMISSION),
        authenticatedAt = Instant.now(), correlationId = UUID.randomUUID().toString(),
    )

    private fun activate(packageId: String, bytes: ByteArray): RuleStand {
        val caller = context()
        val stand = app.catalog.submit(caller, bytes, keys.nachweis(tenant, bytes)).stand
        check(stand.packageId == packageId)
        return app.catalog.activate(caller, stand.packageId, stand.version, stand.digest)
    }

    companion object {
        const val INSTALLATION = "blf-modell-messung"
        const val RULE_PACKAGE = "anzeigename-blf-messung"
        const val MODEL_CONTROL = "messung-kontrollmodell"
        const val MODEL_RUN = "messung-folgemodell"
        const val EXPECTED = "Vorname1 Familie1"
        private const val CASE_OBJECT = "00000000-0000-0000-0000-000000000001"
        private const val PERMISSION = "messung"

        internal fun models(control: Boolean): ByteArray {
            val permission = callPermission()
            val resource = mapOf("typeId" to BlfModelComposition.TYPE)
            val rules = if (control) listOf(
                rule("bestandsanlage", listOf("object.create", "object.read"), resource, permission),
                rule("katalogpflege", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT", permission),
            ) else listOf(
                rule("anzeigenamen_lesen", listOf("object.read"), resource,
                    operation("and", permission, operation("eq", attribute("resource", "x_display_name"), text(EXPECTED)))),
            )
            val cases = if (control) listOf(testCase("anlage", "object.create", "ALLOW", display = null))
            else listOf(testCase("richtiger_name", "object.read", "ALLOW", EXPECTED),
                testCase("anderer_name", "object.read", "DENY", "Anderer Name"))
            val model = mapOf("rules" to rules, "testCases" to cases, "protectedAttributes" to emptyList<Any>())
            val name = if (control) MODEL_CONTROL else MODEL_RUN
            return CanonicalJson.write(mapOf("formatVersion" to "1", "packageId" to name, "version" to "1.0.0",
                "policyModel" to model)).toByteArray()
        }

        /** Rechte für Typ, Teilmenge, fehlende Erlaubnis, geschütztes Feld und objektabhängige Auswahl. */
        fun queryMatrix(): ByteArray {
            val type = BlfModelComposition.TYPE
            val resource = mapOf("typeId" to type)
            fun permission(id: Int) = operation("containsItem", attribute("call", "permissions"), text("query-$id"))
            val local = operation("eq", attribute("resource", "x_family_name"), text("X"))
            val objectRules = listOf(1, 4, 5).map { rule("read_$it", listOf("object.read"), resource, permission(it)) }
            val noType = rule("read_none", listOf("object.read"), resource, permission(3)) +
                ("effect" to "PROHIBITION")
            val partial = rule("read_x", listOf("object.read"), resource, operation("and", permission(2), local))
            val field = rule("given_x", listOf("attribute.read"), resource, operation("and", permission(5), local)) +
                ("attributes" to listOf("x_given_name"))
            val normal = listOf(1, 2, 4).map {
                rule("given_$it", listOf("attribute.read"), resource, permission(it)) +
                    ("attributes" to if (it == 4) listOf("x_given_name") else listOf("x_given_name", "x_email"))
            }
            val create = rule("setup", listOf("object.create"), resource, callPermission())
            val checks = listOf(testCase("aufbau", "object.create", "ALLOW", null))
            val model = mapOf(
                "rules" to objectRules + noType + partial + field + normal + create,
                "testCases" to checks,
                "protectedAttributes" to listOf("x_email", "x_given_name").map {
                    mapOf("typeId" to type, "attributeId" to it, "onDenied" to "HIDE")
                },
            )
            return CanonicalJson.write(mapOf("formatVersion" to "1", "packageId" to "abfrage-modell", "version" to "1",
                "policyModel" to model)).toByteArray()
        }

        private fun testCase(id: String, action: String, expected: String, display: String?): Map<String, Any> {
            val type = BlfModelComposition.TYPE
            val resource = if (display == null) mapOf("kind" to "NEW", "typeId" to type)
                else mapOf("kind" to "OBJECT", "typeId" to type, "objectId" to CASE_OBJECT)
            val objects = if (display == null) emptyList() else listOf(mapOf(
                "typeId" to type, "objectId" to CASE_OBJECT, "attributes" to mapOf("x_display_name" to display),
                "undetermined" to emptyList<String>(),
            ))
            val principal = mapOf("issuer" to "https://messung.example", "principalId" to "steuerung")
            return mapOf(
                "caseId" to id, "expected" to expected,
                "state" to mapOf(
                    "identities" to emptyList<Any>(), "principals" to emptyList<Any>(), "objects" to objects,
                    "relations" to emptyList<Any>(), "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
                ),
                "request" to mapOf("principal" to principal, "action" to action, "resource" to resource),
                "call" to mapOf("time" to "2026-01-01T00:00:00Z", "permissions" to listOf(PERMISSION)),
            )
        }

        private fun rule(id: String, actions: List<String>, resource: Any, condition: Any) =
            mapOf("ruleId" to id, "effect" to "ALLOWANCE", "actions" to actions,
                "resource" to resource, "condition" to condition)

        private fun attribute(source: String, name: String) = mapOf("op" to "attr", "source" to source, "name" to name)
        private fun callPermission() = operation("containsItem", attribute("call", "permissions"), text(PERMISSION))
        private fun text(value: String) = mapOf("op" to "literal", "type" to "TEXT", "value" to value)
        private fun operation(op: String, vararg args: Any) = mapOf("op" to op, "args" to args.toList())
    }
}
