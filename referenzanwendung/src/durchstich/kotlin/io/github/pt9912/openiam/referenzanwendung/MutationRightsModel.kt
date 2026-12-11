package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.CanonicalJson

internal object MutationRightsModel {
    const val TYPE = "rights_probe"
    const val LINK = "rights_probe_identity"
    const val OTHER_LINK = "rights_probe_other"
    const val PERMISSION = "probe:read"

    /**
     * Regelpaket des Prüftyps. [readAllowedAfter] setzt eine Leseregel über [LINK] mit Bedingung auf `summary`,
     * [plainRead] eine ohne Wertbedingung; [group] erlaubt `object.update` an einer Identität über ein Objekt des
     * Prüftyps, das über [LINK] auf sie und über [OTHER_LINK] auf den Handelnden zeigt. [prohibitions] setzt zwei
     * Verbote: Lesen eines Objekts des Prüftyps, das über [LINK] auf den Handelnden zeigt, und Ändern einer Identität
     * über ein Objekt wie bei [group].
     */
    fun bytes(
        version: String, readAllowedAfter: Boolean?, plainRead: Boolean = false, group: Boolean = false,
        prohibitions: Boolean = false,
    ): ByteArray {
        val rules = buildList {
            add(rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"))
            add(rule("write", listOf("object.create", "object.update", "object.delete", "attribute.write"), resource()))
            add(rule("link", listOf("relation.create", "relation.delete"), resource()) + mapOf("target" to "ANY"))
            add(rule("target", listOf("object.read"), mapOf("typeId" to "identity")))
            if (plainRead) add(rule("plain", listOf("object.read"), resource()) + mapOf(
                "permission" to PERMISSION, "path" to listOf(step(LINK, "FORWARD")),
            ))
            if (group) add(rule("group", listOf("object.update"), mapOf("typeId" to "identity")) + mapOf(
                "permission" to PERMISSION, "path" to listOf(step(LINK, "REVERSE"), step(OTHER_LINK, "FORWARD")),
            ))
            if (prohibitions) {
                add(rule("deny_link", listOf("object.read"), resource(), "PROHIBITION") + mapOf(
                    "permission" to PERMISSION, "path" to listOf(step(LINK, "FORWARD")),
                ))
                add(rule("deny_group", listOf("object.update"), mapOf("typeId" to "identity"), "PROHIBITION") + mapOf(
                    "permission" to PERMISSION, "path" to listOf(step(LINK, "REVERSE"), step(OTHER_LINK, "FORWARD")),
                ))
            }
            if (readAllowedAfter != null) {
                val expected = if (readAllowedAfter) "nachher" else "niemals"
                add(rule("read", listOf("object.read"), resource()) + mapOf(
                    "permission" to PERMISSION,
                    "path" to listOf(mapOf("relation" to LINK, "direction" to "FORWARD", "repeat" to "ONCE")),
                    "condition" to mapOf("op" to "eq", "args" to listOf(
                        mapOf("op" to "attr", "source" to "resource", "name" to "summary"),
                        mapOf("op" to "literal", "type" to "TEXT", "value" to expected),
                    )),
                ))
            }
        }
        val model = mapOf("rules" to rules, "testCases" to listOf(writeCase()), "protectedAttributes" to emptyList<String>())
        return CanonicalJson.write(mapOf(
            "formatVersion" to "1", "packageId" to "mutation-policy", "version" to version, "policyModel" to model,
        )).toByteArray()
    }

    fun calculation(): ByteArray = """
        {"formatVersion":"1","packageId":"relation-preview","version":"1","schemaRefs":["$TYPE","identity"],
         "rules":[{"ruleId":"summary","typeId":"$TYPE","effect":{
           "kind":"SET_CALCULATED_ATTRIBUTE","attributeId":"summary",
           "value":{"op":"attr","source":"resource","name":"x_given_name","path":["$LINK"]}
         }}]}
    """.trimIndent().toByteArray()

    private fun resource() = mapOf("typeId" to TYPE)

    private fun step(relation: String, direction: String) =
        mapOf("relation" to relation, "direction" to direction, "repeat" to "ONCE")

    private fun rule(id: String, actions: List<String>, resource: Any, effect: String = "ALLOWANCE") =
        mapOf("ruleId" to id, "effect" to effect, "actions" to actions, "resource" to resource)

    private fun writeCase(): Map<String, Any> {
        val objectId = "00000000-0000-0000-0000-000000000075"
        val state = mapOf("objects" to listOf(resource() + mapOf("objectId" to objectId, "attributes" to
            mapOf("name" to "vorher"))))
        val request = mapOf(
            "principal" to mapOf("issuer" to "https://idp.example", "principalId" to "probe"),
            "action" to "object.update",
            "resource" to resource() + mapOf("kind" to "OBJECT", "objectId" to objectId),
        )
        return mapOf("caseId" to "write", "expected" to "ALLOW", "state" to state, "request" to request)
    }
}
