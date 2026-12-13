package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.util.UUID

/** Signierbarer Modellstand mit Objektänderung und einer mittelbar von deren Eingabe abhängigen Ansicht. */
internal fun modelWithWritePermission(id: UUID): ByteArray {
    val type = BlfModelComposition.TYPE
    val resource = mapOf("typeId" to type)
    val writes = mapOf(
        "ruleId" to "bearbeitung", "effect" to "ALLOWANCE", "actions" to listOf("object.create", "object.update"),
        "resource" to resource,
    )
    val condition = mapOf("op" to "or", "args" to listOf(
        equalsResource("x_display_name", BlfModelMeasurement.EXPECTED), equalsResource("x_email", "alt@example.test"),
    ))
    val reads = mapOf(
        "ruleId" to "anzeige", "effect" to "ALLOWANCE", "actions" to listOf("object.read"),
        "resource" to resource, "condition" to condition,
    )
    val case = mapOf(
        "caseId" to "objekt_bearbeiten", "expected" to "ALLOW",
        "state" to mapOf(
            "identities" to emptyList<Any>(), "principals" to emptyList<Any>(), "relations" to emptyList<Any>(),
            "roles" to emptyList<Any>(), "records" to emptyList<Any>(),
            "objects" to listOf(mapOf("typeId" to type, "objectId" to id.toString(),
                "attributes" to emptyMap<String, Any>(), "undetermined" to emptyList<String>())),
        ),
        "request" to mapOf(
            "principal" to mapOf("issuer" to "https://messung.example", "principalId" to "steuerung"),
            "action" to "object.update",
            "resource" to mapOf("kind" to "OBJECT", "typeId" to type, "objectId" to id.toString()),
        ),
    )
    val model = mapOf("rules" to listOf(writes, reads), "testCases" to listOf(case),
        "protectedAttributes" to emptyList<Any>())
    return CanonicalJson.write(mapOf("formatVersion" to "1", "packageId" to "modell-mit-schreibrecht",
        "version" to "1.0.0", "policyModel" to model)).toByteArray()
}

private fun equalsResource(attributeId: String, value: String) = mapOf(
    "op" to "eq", "args" to listOf(
        mapOf("op" to "attr", "source" to "resource", "name" to attributeId),
        mapOf("op" to "literal", "type" to "TEXT", "value" to value),
    ),
)
