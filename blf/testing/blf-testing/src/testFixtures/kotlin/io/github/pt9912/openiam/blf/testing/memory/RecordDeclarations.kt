package io.github.pt9912.openiam.blf.testing.memory

import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.schema.CoreSchema

/** Spaltentypen nach SPEC-470 Nr. 4. */
enum class RecordColumnType { TEXT, BIGINTEGER, DECIMAL, BOOLEAN, DATE, DATETIME, UUID, JSON }

/** Eine Spalte: Typ, `required`, `max_length` (Zeichen) und bei `decimal` Stellen und Nachkommastellen. */
data class RecordColumn(
    val type: RecordColumnType,
    val required: Boolean,
    val maxLength: Int?,
    val precision: Int?,
    val scale: Int?,
)

/** Ein Index ohne `tenant_id`: [equality] ist ein Index `type: equality` nach SPEC-470 Nr. 6. */
data class RecordIndex(val name: String, val columns: List<String>, val unique: Boolean, val equality: Boolean)

/** Ein Fremdschlüssel mit `restrict` aus der Spalte [column] auf den Primärschlüssel von [target]. */
data class RecordReference(val name: String, val column: String, val target: String)

/** Eine deklarierte Tabelle; [key] und die Spalten der Indizes ohne `tenant_id`; [key] ist leer bei `[tenant_id]`. */
data class RecordTable(
    val name: String,
    val installation: Boolean,
    val columns: Map<String, RecordColumn>,
    val key: List<String>,
    val indices: Map<String, RecordIndex>,
    val references: List<RecordReference>,
)

/**
 * Die Tabellen, die [MemoryRecordStore] bedient (SPEC-446 Nr. 2): die Schemaressourcen
 * `META-INF/open-iam/schema/<Artefakt>.yaml` des Classpath und die Deklarationen des Aufrufers, alle im Format nach
 * SPEC-470 Nr. 9. Eine Tabelle deklariert genau eine Quelle.
 *
 * Bedient wird allein der geschlossene Satz von Formen, den die Probetabellen der Fälle (SPEC-441 Nr. 9) belegen:
 * Primärschlüssel aus einer oder mehreren Spalten, in einer Mandantentabelle auch allein aus `tenant_id` (ein Satz je
 * Mandant, [RecordTable.key] leer); Ordnung von `text`, `biginteger`, `uuid` und `datetime` in
 * Schlüssel und Index; Index ohne und mit Eindeutigkeit; `json` allein im eindeutigen Index `type: equality` über
 * `(tenant_id, <json>)`; Fremdschlüssel mit `restrict` aus `(tenant_id, <Spalte>)` auf einen Primärschlüssel
 * `(tenant_id, <Spalte>)`; `required`; `max_length` an `text`. Jede andere Form weist das Laden mit einer
 * `IllegalArgumentException` ab, die Quelle und Tabelle nennt.
 */
class RecordDeclarations private constructor(
    val tables: Map<String, RecordTable>,
    private val sourceTables: Map<String, Set<String>>,
) {
    /** Tabellen der tatsächlichen gebundenen Ressourcenquelle. */
    internal fun resourceTables(artifact: String): Set<String> =
        requireNotNull(sourceTables["$RESOURCE_DIRECTORY$artifact.yaml"]) { "Modulressource fehlt" }

    companion object {
        const val RESOURCE_DIRECTORY = "META-INF/open-iam/schema/"

        /** Die Schemaressourcen aus [classLoader] und dazu [declarations] (Quelle auf Text). */
        fun load(
            classLoader: ClassLoader = RecordDeclarations::class.java.classLoader,
            declarations: Map<String, String> = emptyMap(),
        ): RecordDeclarations = of(resources(classLoader) + declarations)

        /** Allein [declarations] (Quelle auf Text), ohne Schemaressourcen. */
        fun of(declarations: Map<String, String>): RecordDeclarations {
            val tables = LinkedHashMap<String, RecordTable>()
            val sourceTables = LinkedHashMap<String, Set<String>>()
            for ((source, text) in declarations) {
                val declared = DeclarationReader.read(text, source)
                sourceTables[source] = declared.map { it.name }.toSet()
                for (table in declared) {
                    require(tables.put(table.name, table) == null) { "$source: Tabelle doppelt deklariert: ${table.name}" }
                }
            }
            for (table in tables.values) {
                for (reference in table.references) {
                    val target = tables[reference.target]
                    require(target != null && !target.installation && target.key.size == 1) {
                        "${table.name}.${reference.name}: Ziel ist keine Mandantentabelle mit Schlüssel aus einer Spalte"
                    }
                    require(table.columns.getValue(reference.column).type == target.columns.getValue(target.key[0]).type) {
                        "${table.name}.${reference.name}: Typ der Spalte passt nicht zum Ziel"
                    }
                }
            }
            return RecordDeclarations(tables, sourceTables)
        }

        private fun resources(classLoader: ClassLoader): Map<String, String> {
            val found = sortedMapOf<String, String>()
            for (url in classLoader.getResources(RESOURCE_DIRECTORY.trimEnd('/')).toList()) {
                for (name in ResourceListing.yamlFiles(url)) {
                    val path = RESOURCE_DIRECTORY + name
                    val text = classLoader.getResources(path).toList()
                    require(text.size == 1) { "$path liegt ${text.size}-mal im Classpath" }
                    found[path] = text.single().readText(Charsets.UTF_8)
                }
            }
            return found
        }
    }
}

/** Die Dateinamen `*.yaml` unmittelbar unter einem Verzeichnis des Classpath, aus einem Verzeichnis oder einem JAR. */
private object ResourceListing {
    fun yamlFiles(url: java.net.URL): List<String> = when (url.protocol) {
        "file" -> java.io.File(url.toURI()).listFiles().orEmpty().filter { it.isFile }.map { it.name }
        "jar" -> {
            val connection = url.openConnection() as java.net.JarURLConnection
            connection.useCaches = false
            val prefix = connection.entryName.trimEnd('/') + "/"
            connection.jarFile.use { jar ->
                jar.entries().toList().map { it.name }
                    .filter { it.startsWith(prefix) && it.length > prefix.length && '/' !in it.substring(prefix.length) }
                    .map { it.substring(prefix.length) }
            }
        }
        else -> throw IllegalArgumentException("Classpath-Eintrag ${url.protocol} ist nicht lesbar: $url")
    }.filter { it.endsWith(".yaml") }.sorted()
}

/** Liest eine Deklaration nach SPEC-470 Nr. 9 und weist jede Form ab, die das Double nicht bedient. */
private object DeclarationReader {
    private const val TENANT = "tenant_id"
    private const val INSTALLATION_PREFIX = "blf_installation_"
    private val ORDERED = setOf(
        RecordColumnType.TEXT, RecordColumnType.BIGINTEGER, RecordColumnType.UUID, RecordColumnType.DATETIME,
    )

    fun read(text: String, source: String): List<RecordTable> {
        val settings = LoadSettings.builder().setLabel(source).setSchema(CoreSchema()).build()
        val root = Load(settings).loadFromString(text).mapping(source, "Dokument")
            .keysWithin(source, "name", "schema_format", "tables", "version")
        val format = root["schema_format"]
        require(format == "1.0" || format == "1.1") { "$source: schema_format muss 1.0 oder 1.1 sein" }
        require(root["name"] == "open-iam" && root["version"] == "1.0.0") { "$source: ungültiger Dokumentkopf" }
        val tables = root["tables"].mapping(source, "tables")
        require(tables.isNotEmpty()) { "$source: tables ist leer" }
        return tables.map { (name, value) -> table("$source: $name", name, value, equality = format == "1.1") }
    }

    private fun table(where: String, name: String, value: Any?, equality: Boolean): RecordTable {
        val fields = value.mapping(where, "Tabelle").keysWithin(where, "columns", "primary_key", "indices", "constraints")
        val columns = fields["columns"].mapping(where, "columns").mapValues { (column, spec) ->
            column("$where.$column", spec)
        }
        val installation = name.startsWith(INSTALLATION_PREFIX)
        val tenant = if (installation) emptyList() else listOf(TENANT)
        if (installation) {
            require(TENANT !in columns) { "$where: Installationstabelle mit tenant_id" }
        } else {
            require(columns[TENANT] == RecordColumn(RecordColumnType.TEXT, true, 64, null, null)) {
                "$where: tenant_id fehlt oder hat eine andere Form"
            }
        }
        val key = fields["primary_key"].names(where, "primary_key")
        require(key.take(tenant.size) == tenant && key.distinct() == key) {
            "$where: Primärschlüssel ohne tenant_id an erster Stelle oder mit doppelter Spalte"
        }
        val business = key.drop(tenant.size)
        business.forEach { column ->
            val spec = requireNotNull(columns[column]) { "$where: Schlüsselspalte $column fehlt" }
            require(spec.required) { "$where: Schlüsselspalte $column ohne required" }
            require(spec.type in ORDERED) { "$where: Schlüsselspalte $column vom Typ ${spec.type} hat keine Probetabelle" }
        }
        val indices = fields.list(where, "indices").map { index(where, it, columns, tenant, equality) }
        require(indices.map { it.name }.distinct().size == indices.size) { "$where: Indexname doppelt" }
        val references = fields.list(where, "constraints").map { reference(where, it, columns, installation) }
        return RecordTable(name, installation, columns, business, indices.associateBy { it.name }, references)
    }

    private fun column(where: String, value: Any?): RecordColumn {
        val fields = value.mapping(where, "Spalte")
        val type = RecordColumnType.entries.firstOrNull { it.name.lowercase() == fields["type"] }
        requireNotNull(type) { "$where: Typ ist unbekannt" }
        val allowed = when (type) {
            RecordColumnType.TEXT -> arrayOf("type", "required", "max_length")
            RecordColumnType.DECIMAL -> arrayOf("type", "required", "precision", "scale")
            RecordColumnType.DATETIME -> arrayOf("type", "required", "timezone")
            else -> arrayOf("type", "required")
        }
        fields.keysWithin(where, *allowed)
        if (type == RecordColumnType.DATETIME) require(fields["timezone"] == true) { "$where: timezone muss wahr sein" }
        val required = fields.flag(where, "required")
        val length = if ("max_length" in fields) fields["max_length"].integer(where, "max_length", 1) else null
        val precision = if (type == RecordColumnType.DECIMAL) fields["precision"].integer(where, "precision", 1) else null
        val scale = if (type == RecordColumnType.DECIMAL) fields["scale"].integer(where, "scale", 0) else null
        require(precision == null || scale!! <= precision) { "$where: scale liegt über precision" }
        return RecordColumn(type, required, length, precision, scale)
    }

    private fun index(
        where: String,
        value: Any?,
        columns: Map<String, RecordColumn>,
        tenant: List<String>,
        equalityAllowed: Boolean,
    ): RecordIndex {
        val fields = value.mapping(where, "Index").keysWithin(where, "name", "columns", "unique", "type")
        val name = fields["name"].text(where, "Indexname")
        val names = fields["columns"].names(where, "Indexspalten")
        val unique = fields.flag(where, "unique")
        val equality = "type" in fields
        require(!equality || equalityAllowed && fields["type"] == "equality") {
            "$where.$name: Indexart ist unbekannt oder in diesem Schemaformat unzulässig"
        }
        require(names.take(tenant.size) == tenant && names.size > tenant.size && names.distinct() == names) {
            "$where.$name: Index ohne tenant_id an erster Stelle oder ohne fachliche Spalte"
        }
        val own = names.drop(tenant.size)
        own.forEach { column -> requireNotNull(columns[column]) { "$where.$name: Spalte $column fehlt" } }
        if (equality) {
            val json = own.size == 1 && columns.getValue(own[0]).type == RecordColumnType.JSON
            require(unique && tenant.isNotEmpty() && json) {
                "$where.$name: Index type: equality hat allein als eindeutiger über (tenant_id, json) eine Probetabelle"
            }
        } else {
            own.forEach { column ->
                val type = columns.getValue(column).type
                require(type in ORDERED) { "$where.$name: Indexspalte $column vom Typ $type hat keine Probetabelle" }
            }
        }
        return RecordIndex(name, own, unique, equality)
    }

    private fun reference(
        where: String,
        value: Any?,
        columns: Map<String, RecordColumn>,
        installation: Boolean,
    ): RecordReference {
        val fields = value.mapping(where, "Constraint")
        val name = fields["name"].text(where, "Constraintname")
        require(fields["type"] == "foreign_key") { "$where.$name: Constraint ${fields["type"]} hat keine Probetabelle" }
        fields.keysWithin(where, "name", "type", "columns", "references")
        val target = fields["references"].mapping(where, "$name.references")
            .keysWithin(where, "columns", "on_delete", "table")
        require(target["on_delete"] == "restrict") { "$where.$name: on_delete muss restrict sein" }
        val own = fields["columns"].names(where, "$name.columns")
        val referenced = target["columns"].names(where, "$name.references.columns")
        require(!installation && own.size == 2 && own[0] == TENANT && referenced.size == 2 && referenced[0] == TENANT) {
            "$where.$name: Fremdschlüssel hat allein aus (tenant_id, <Spalte>) auf (tenant_id, <Spalte>) eine Probetabelle"
        }
        require(own[1] in columns) { "$where.$name: Spalte ${own[1]} fehlt" }
        return RecordReference(name, own[1], target["table"].text(where, "$name.references.table"))
    }

    private fun Any?.mapping(where: String, what: String): Map<String, Any?> {
        require(this is Map<*, *>) { "$where: $what muss eine Zuordnung sein" }
        return entries.associate { (key, value) -> key.text(where, "Schlüssel in $what") to value }
    }

    private fun Map<String, Any?>.keysWithin(where: String, vararg allowed: String): Map<String, Any?> {
        val unknown = keys - allowed.toSet()
        require(unknown.isEmpty()) { "$where: unbekannte Schlüssel ${unknown.sorted().joinToString()}" }
        return this
    }

    private fun Map<String, Any?>.list(where: String, key: String): List<*> {
        if (key !in this) return emptyList<Any>()
        val list = this[key] as? List<*>
        require(!list.isNullOrEmpty()) { "$where: $key muss eine nichtleere Liste sein oder fehlen" }
        return list
    }

    private fun Map<String, Any?>.flag(where: String, key: String): Boolean {
        if (key !in this) return false
        require(this[key] == true) { "$where: $key muss wahr sein oder fehlen" }
        return true
    }

    private fun Any?.text(where: String, what: String): String {
        require(this is String && isNotEmpty()) { "$where: $what muss nichtleerer Text sein" }
        return this
    }

    private fun Any?.names(where: String, what: String): List<String> {
        require(this is List<*> && isNotEmpty()) { "$where: $what muss eine nichtleere Liste sein" }
        return map { it.text(where, what) }
    }

    private fun Any?.integer(where: String, what: String, minimum: Int): Int {
        require(this is Int && this >= minimum) { "$where: $what muss eine ganze Zahl ab $minimum sein" }
        return this
    }
}
