package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.CanonicalJson

internal object MutationRightsModel {
    const val TYPE = "rights_probe"
    const val LINK = "rights_probe_identity"
    const val PERMISSION = "probe:read"

    fun bytes(version: String, readAllowedAfter: Boolean?): ByteArray {
        val rules = buildList {
            add(rule("control", listOf("rulepackage.submit", "rulepackage.activate"), "TENANT"))
            add(rule("write", listOf("object.create", "object.update", "attribute.write"), resource()))
            add(rule("link", listOf("relation.create"), resource()) + mapOf("target" to "ANY"))
            add(rule("target", listOf("object.read"), mapOf("typeId" to "identity")))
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

    private fun rule(id: String, actions: List<String>, resource: Any) =
        mapOf("ruleId" to id, "effect" to "ALLOWANCE", "actions" to actions, "resource" to resource)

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
