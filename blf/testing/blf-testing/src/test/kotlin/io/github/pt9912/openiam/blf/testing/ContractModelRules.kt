package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.DataType
import io.github.pt9912.openiam.blf.api.PropertyDefinition
import io.github.pt9912.openiam.blf.api.RelationDefinition
import io.github.pt9912.openiam.blf.api.SchemaSnapshot

/** Modellregeln und Typen der abstrakten Festlegungen aus PolicyContract. */
internal object ContractModelRules {
    private const val TYPE = PolicyFixtures.TYPE
    const val KEY = "contract_key"
    const val SUBJECT = "contract_subject"
    private val key = PropertyDefinition(KEY, DataType.UUID)
    val types = listOf(
        SchemaSnapshot(TYPE, OBJECT_SCHEMA, listOf(key, PropertyDefinition("level", DataType.INTEGER)) +
            listOf("name", "restricted", "other", "secret").map { PropertyDefinition(it, DataType.TEXT) },
            listOf(RelationDefinition("member", TYPE, 0, null), RelationDefinition(SUBJECT, "identity", 0, null))),
        SchemaSnapshot("identity", OBJECT_SCHEMA, listOf(key, PropertyDefinition("name", DataType.TEXT)), emptyList()),
    )

    fun rule(index: Int, entry: Determination): Map<String, Any> = buildMap {
        val action = entry.action
        put("ruleId", "rule_$index")
        put("effect", entry.effect.name)
        put("actions", listOf(action))
        put("resource", entry.typeId?.let { mapOf("typeId" to it) } ?: "TENANT")
        if (action.startsWith("relation.")) {
            put("target", "ANY")
            entry.relationTypeId?.let { put("relationTypes", listOf(it)) }
        } else if (entry.relationTypeId != null) {
            require(entry.targetId == PolicyFixtures.first)
            put("path", listOf(step(entry.relationTypeId), step(SUBJECT)))
        }
        if (action.startsWith("attribute.")) entry.attributeId?.let { put("attributes", listOf(it)) }
        entry.process?.let { put("process", mapOf("packageId" to it.packageId, "definitionId" to it.definitionId)) }
        condition(entry)?.let { put("condition", it) }
    }

    private fun condition(entry: Determination): Map<String, Any>? {
        val conditions = buildList {
            entry.objectId?.let { add(equal("resource", KEY, "UUID", it.toString())) }
            entry.identityId?.let { add(equal("subject", KEY, "UUID", it)) }
            entry.principal?.let {
                add(equal("principal", "issuer", "TEXT", it.issuer))
                add(equal("principal", "principalId", "TEXT", it.principalId))
            }
            if (entry.requiresCall) add(operation("exists", attr("call", "time")))
            if (!entry.action.startsWith("attribute.")) entry.attributeId?.let { id ->
                val value = attr("resource", id)
                val missing = mapOf("op" to "literal", "type" to "BOOLEAN", "value" to false)
                add(operation("coalesce", operation("eq", value, value), missing))
            }
        }
        return conditions.reduceOrNull { a, b -> operation("and", a, b) }
    }

    private fun step(id: String) = mapOf("relation" to id, "direction" to "FORWARD", "repeat" to "ONCE")
    private fun attr(source: String, name: String) = mapOf("op" to "attr", "source" to source, "name" to name)
    private fun operation(op: String, vararg args: Map<String, Any>) = mapOf("op" to op, "args" to args.toList())
    private fun equal(source: String, name: String, type: String, value: String) =
        operation("eq", attr(source, name), mapOf("op" to "literal", "type" to type, "value" to value))
}
