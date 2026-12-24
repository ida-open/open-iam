package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.persistence.postgresql.ValueFormTable
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import org.snakeyaml.engine.v2.api.Dump
import org.snakeyaml.engine.v2.api.DumpSettings
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.schema.CoreSchema

/**
 * Bestimmt die Formtabellen der Werte aus der neutralen Schemadatei der Anwendung. Beide Angaben sind Pflicht; ein
 * Vorgabewert besteht nicht, weil die Referenzanwendung kein stabiles Attribut führt.
 */
internal class ValueFormUpgradePlan(schemaFile: String?, retentionDays: String?) {
    private val document = document(Files.readString(Path.of(required(schemaFile, SCHEMA))))
    private val tables = checkNotNull(document["tables"] as? Map<*, *>) { "Die Schemadatei führt keine Tabellen" }

    /** Je Formtabelle der Werte die Tabelle ihres Fremdschlüssels. */
    private val objects: Map<String, String> =
        tables.keys.map { it as String }.filter { it.startsWith(PREFIX) }.sorted().associateWith(::objectTable)

    /** Aufbewahrungsfrist der Ereignisse in ganzen Tagen, mindestens einer (SPEC-418). */
    val retention: Duration = Duration.ofDays(
        checkNotNull(required(retentionDays, RETENTION).toIntOrNull()?.takeIf { it >= 1 }) {
            "$RETENTION muss eine ganze Zahl ab 1 sein"
        }.toLong(),
    )

    init {
        check(objects.isNotEmpty()) { "Die Schemadatei führt keine Formtabelle der Werte ($PREFIX)" }
    }

    /**
     * Schreibt je Formtabelle der Werte ein Verzeichnis ihres Namens mit dem Schemapaar des Generators: `before.yaml`
     * führt die Tabelle des Fremdschlüssels, `after.yaml` dazu die Formtabelle.
     */
    fun writePairs(directory: Path) {
        for ((name, target) in objects) {
            val pair = Files.createDirectories(directory.resolve(name))
            Files.writeString(pair.resolve("before.yaml"), schema(target))
            Files.writeString(pair.resolve("after.yaml"), schema(target, name))
        }
    }

    /** Die Formtabellen mit dem DDL, das der Generator je Paar als `up.sql` daneben legte. */
    fun tables(directory: Path): List<ValueFormTable> = objects.map { (name, target) ->
        ValueFormTable(name, target, Files.readString(directory.resolve(name).resolve("up.sql")))
    }

    private fun objectTable(name: String): String {
        val forms = "pfm_${name.removePrefix(PREFIX)}"
        check(forms in tables) { "Die Schemadatei führt $name ohne $forms" }
        val constraints = (tables[name] as? Map<*, *>)?.get("constraints") as? List<*>
        val target = constraints.orEmpty().map { it as Map<*, *> }.singleOrNull { it["type"] == "foreign_key" }
            ?.let { it["references"] as? Map<*, *> }?.get("table")
        check(target is String && target in tables) {
            "Die Schemadatei führt $name ohne die Tabelle ihres Fremdschlüssels"
        }
        return target
    }

    private fun schema(vararg names: String): String =
        Dump(DumpSettings.builder().build()).dumpToString(document + ("tables" to names.associateWith { tables[it] }))

    private fun document(text: String): Map<Any?, Any?> {
        val parser = Load(LoadSettings.builder().setSchema(CoreSchema()).setAllowDuplicateKeys(false).build())
        val document = parser.loadFromString(text) as? Map<*, *>
        check(document != null && document["name"] == "open-iam" && document["schema_format"] in setOf("1.0", "1.1")) {
            "Keine neutrale Schemadatei"
        }
        return document.toMap()
    }

    private fun required(value: String?, name: String): String =
        checkNotNull(value?.takeIf(String::isNotBlank)) { "$name fehlt" }

    companion object {
        const val SCHEMA = "OPENIAM_VALUE_FORM_UPGRADE_SCHEMA"
        const val RETENTION = "OPENIAM_VALUE_FORM_UPGRADE_RETENTION_DAYS"
        private const val PREFIX = "pfv_"
    }
}
