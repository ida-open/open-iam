package io.github.pt9912.openiam.blf.persistence.postgresql

import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.api.lowlevel.Parse
import org.snakeyaml.engine.v2.events.CollectionStartEvent
import org.snakeyaml.engine.v2.events.DocumentEndEvent
import org.snakeyaml.engine.v2.events.DocumentStartEvent
import org.snakeyaml.engine.v2.events.Event
import org.snakeyaml.engine.v2.events.NodeEvent
import org.snakeyaml.engine.v2.events.ScalarEvent
import org.snakeyaml.engine.v2.exceptions.YamlEngineException
import org.snakeyaml.engine.v2.schema.CoreSchema

/** Liest die geschlossene Schlüssel- und Wertemenge von SPEC-470 aus einer YAML-1.2-Ressource. */
internal object SchemaYamlReader {
    fun read(text: String, source: String): Map<String, SchemaTable> {
        val settings = LoadSettings.builder().setLabel(source).setSchema(CoreSchema()).build()
        try {
            require(!text.startsWith('\uFEFF')) { "UTF-8 mit Byte Order Mark" }
            Parse(settings).parseString(text).forEach(::checkEvent)
            return document(Load(settings).loadFromString(text))
        } catch (failure: YamlEngineException) {
            throw IllegalArgumentException("Ungültige Schemaressource $source: ${failure.message}", failure)
        } catch (failure: IllegalArgumentException) {
            throw IllegalArgumentException("Ungültige Schemaressource $source: ${failure.message}", failure)
        }
    }

    private fun checkEvent(event: Event) {
        when (event) {
            is DocumentStartEvent -> require(!event.isExplicit && event.tags.isEmpty() && event.specVersion.isEmpty) {
                "Dokumentmarken und Direktiven sind unzulässig"
            }
            is DocumentEndEvent -> require(!event.isExplicit) { "Dokumentmarken sind unzulässig" }
            is ScalarEvent -> checkNode(event, event.tag.isPresent)
            is CollectionStartEvent -> checkNode(event, event.tag.isPresent)
            is NodeEvent -> checkNode(event, false)
            else -> Unit
        }
    }

    private fun checkNode(event: NodeEvent, tagged: Boolean) {
        require(event.anchor.isEmpty && !tagged) { "Anker, Aliase und Tags sind unzulässig" }
    }

    private fun document(value: Any?): Map<String, SchemaTable> {
        val root = value.mapping("Dokument").keysWithin("name", "schema_format", "tables", "version")
        val format = root["schema_format"]
        require(format == "1.0" || format == "1.1") { "schema_format muss 1.0 oder 1.1 sein" }
        require(root["name"] == "open-iam" && root["version"] == "1.0.0") { "Ungültiger Dokumentkopf" }
        return root["tables"].mapping("tables").mapValues { (name, value) -> table(name, value, equalityAllowed = format == "1.1") }
            .also { require(it.isNotEmpty()) { "tables ist leer" } }
    }

    private fun table(name: String, value: Any?, equalityAllowed: Boolean): SchemaTable {
        val fields = value.mapping(name).keysWithin("columns", "primary_key", "constraints", "indices")
        val columns = fields["columns"].mapping("$name.columns").mapValues { (column, value) ->
            column("$name.$column", value)
        }
        return SchemaTable(
            columns = columns,
            primaryKey = fields["primary_key"].names("$name.primary_key"),
            indices = fields.optionalList("indices").map { index(it, equalityAllowed) },
            constraints = fields.optionalList("constraints").map { constraint(name, it) },
        )
    }

    private fun column(name: String, value: Any?): SchemaColumn {
        val fields = value.mapping(name)
        val type = SchemaColumnType.entries.firstOrNull { it.name.lowercase() == fields["type"] }
        requireNotNull(type) { "$name.type ist unbekannt" }
        val ordinaryKeys = arrayOf("type", "required")
        when (type) {
            SchemaColumnType.TEXT -> fields.keysWithin(*ordinaryKeys, "max_length")
            SchemaColumnType.DECIMAL -> fields.keysWithin(*ordinaryKeys, "precision", "scale")
            SchemaColumnType.DATETIME -> fields.keysWithin(*ordinaryKeys, "timezone")
            else -> fields.keysWithin(*ordinaryKeys)
        }
        if (type == SchemaColumnType.DATETIME) require(fields["timezone"] == true) { "$name.timezone muss wahr sein" }
        val length = if ("max_length" in fields) fields["max_length"].integer("$name.max_length", 1) else null
        val decimal = if (type == SchemaColumnType.DECIMAL) decimal(fields, name) else null
        return SchemaColumn(type, fields.flag("required"), length, decimal)
    }

    private fun decimal(fields: Map<String, Any?>, name: String): SchemaDecimal {
        val precision = fields["precision"].integer("$name.precision", 1)
        val scale = fields["scale"].integer("$name.scale", 0)
        require(scale <= precision) { "$name.scale liegt über precision" }
        return SchemaDecimal(precision, scale)
    }

    private fun index(value: Any?, equalityAllowed: Boolean): SchemaIndex {
        val fields = value.mapping("Index").keysWithin("name", "columns", "unique", "type")
        require("type" !in fields || equalityAllowed && fields["type"] == "equality") {
            "Indexart ist unbekannt oder in diesem Schemaformat unzulässig"
        }
        return SchemaIndex(
            fields["name"].text("Indexname"), fields["columns"].names("Indexspalten"), fields.flag("unique"),
            equality = fields["type"] == "equality",
        )
    }

    private fun constraint(table: String, value: Any?): SchemaConstraint {
        val fields = value.mapping("Constraint")
        val name = fields["name"].text("Constraintname")
        return when (fields["type"]) {
            "check" -> throw IllegalArgumentException("$table.$name: SQL-CHECK ist in Schemaressourcen unzulässig")
            "foreign_key" -> foreignKey(name, fields.keysWithin("name", "type", "columns", "references"))
            else -> throw IllegalArgumentException("$name.type ist unbekannt")
        }
    }

    private fun foreignKey(name: String, fields: Map<String, Any?>): SchemaConstraint.ForeignKey {
        val reference = fields["references"].mapping("$name.references").keysWithin("columns", "on_delete", "table")
        require(reference["on_delete"] == "restrict") { "$name.on_delete muss restrict sein" }
        return SchemaConstraint.ForeignKey(
            name,
            fields["columns"].names("$name.columns"),
            reference["table"].text("$name.references.table"),
            reference["columns"].names("$name.references.columns"),
        )
    }

    private fun Any?.mapping(path: String): Map<String, Any?> {
        require(this is Map<*, *>) { "$path muss eine Zuordnung sein" }
        return entries.associate { (key, value) -> key.text("Schlüssel in $path") to value }
    }

    private fun Map<String, Any?>.keysWithin(vararg allowed: String): Map<String, Any?> {
        val unknown = keys - allowed.toSet()
        require(unknown.isEmpty()) { "Unbekannte Schlüssel: ${unknown.sorted().joinToString()}" }
        return this
    }

    private fun Map<String, Any?>.optionalList(key: String): List<*> {
        if (key !in this) return emptyList<Any>()
        val list = this[key] as? List<*>
        require(!list.isNullOrEmpty()) { "$key muss eine nichtleere Liste sein oder fehlen" }
        return list
    }

    private fun Map<String, Any?>.flag(key: String): Boolean {
        if (key !in this) return false
        require(this[key] == true) { "$key muss wahr sein oder fehlen" }
        return true
    }

    private fun Any?.text(path: String): String {
        require(this is String && isNotEmpty()) { "$path muss nichtleerer Text sein" }
        return this
    }

    private fun Any?.names(path: String): List<String> {
        require(this is List<*> && isNotEmpty()) { "$path muss eine nichtleere Liste sein" }
        return map { it.text(path) }
    }

    private fun Any?.integer(path: String, minimum: Int): Int {
        require(this is Int && this >= minimum) { "$path muss eine ganze Zahl ab $minimum sein" }
        return this
    }
}
