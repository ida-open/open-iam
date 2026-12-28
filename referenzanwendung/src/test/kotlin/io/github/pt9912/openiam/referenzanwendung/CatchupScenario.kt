package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.JsonReader

typealias ScenarioFields = Map<*, *>

fun ScenarioFields.fields(key: String) = get(key) as ScenarioFields

/** Das Szenario nutzt Objekte mit geschlossenen Feldern, Listen, Konstanten und eindeutige Varianten. */
object CatchupScenario {
    private val schema = read("scenario.schema")
    val actions = mapOf(
        "PAUSE_CONSUMER" to "role",
        "RESUME_CONSUMER" to "role",
        "ADVANCE_CLOCK" to "duration",
        "PURGE_OUTBOX" to "sentUntil",
        "RUN_WORK" to "work",
    )

    fun load() = read("E2E-042").also { validate(schema, it) }

    fun read(name: String): ScenarioFields =
        checkNotNull(javaClass.getResourceAsStream("/e2e/$name.json")).bufferedReader().use {
            JsonReader.read(it.readText()) as ScenarioFields
        }

    fun validate(rule: ScenarioFields, value: Any?) {
        when {
            "const" in rule -> require(value == rule["const"])
            "oneOf" in rule -> require((rule["oneOf"] as List<*>).count { choice ->
                try {
                    validate(choice as ScenarioFields, value)
                    true
                } catch (_: IllegalArgumentException) {
                    false
                }
            } == 1)
            rule["type"] == "object" -> {
                require(value is ScenarioFields)
                val properties = rule.fields("properties")
                require(value.keys.containsAll(rule["required"] as List<*>))
                require(rule["additionalProperties"] == false && properties.keys.containsAll(value.keys))
                value.forEach { (key, item) -> validate(properties[key] as ScenarioFields, item) }
            }
            rule["type"] == "array" -> {
                require(value is List<*> && value.size >= rule["minItems"] as Long)
                value.forEach { validate(rule.fields("items"), it) }
            }
            rule["type"] == "string" -> require(value is String && Regex(rule["pattern"] as String).containsMatchIn(value))
            rule["type"] == "integer" -> require(value is Long && value >= rule["minimum"] as Long)
            else -> error("Unbekannte Schemaregel: $rule")
        }
    }
}
