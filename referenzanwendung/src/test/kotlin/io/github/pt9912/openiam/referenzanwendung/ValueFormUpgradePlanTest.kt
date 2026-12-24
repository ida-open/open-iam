package io.github.pt9912.openiam.referenzanwendung

import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import org.snakeyaml.engine.v2.api.Dump
import org.snakeyaml.engine.v2.api.DumpSettings
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.schema.CoreSchema

/** Schemadatei und Pflichtangaben der Übernahme in die Formtabellen der Werte, ohne Datenbank und ohne Generator. */
class ValueFormUpgradePlanTest {
    @TempDir
    lateinit var directory: Path

    /**
     * Die Schemadatei führt drei Formtabellen an zwei Typen; je Paar gleicht der Inhalt dem Migrationspaar der
     * Fixtures.
     *
     * @spec SPEC-256 Nr. 9 e) · die Formtabelle der Werte mit der Tabelle ihres Fremdschlüssels
     */
    @Test
    fun `Je Formtabelle entsteht das Schemapaar des Generators und ihr DDL gehört zu ihrem Typ`() {
        val plan = ValueFormUpgradePlan(valueFormSchema(directory, valueFormDocument(PAIRS.keys)), "45")
        plan.writePairs(directory)
        for ((pair, table) in PAIRS) {
            for (file in listOf("before.yaml", "after.yaml")) {
                val written = read(Files.readString(directory.resolve("$table/$file")))
                assertEquals(fixture("$pair/$file"), written, "$pair/$file")
            }
            Files.writeString(directory.resolve("$table/up.sql"), "DDL $table")
        }

        assertEquals(PAIRS.map { (pair, table) ->
            val type = if (pair == "formtabelle-code") "contract_other_object" else "contract_object"
            Triple(table, "obj_$type", "DDL $table")
        }.toSet(), plan.tables(directory).map { Triple(it.name, it.objects, it.generatedDdl) }.toSet())
        assertEquals(Duration.ofDays(45), plan.retention)
    }

    /** @spec SPEC-256 Nr. 9 e) · jede `pfv_` steht neben ihrer `pfm_` und verweist auf ihre Objekttabelle */
    @Test
    fun `Eine Schemadatei ohne vollständige Formtabelle scheitert vor der Verbindung`() {
        val document = valueFormDocument()
        val forms = VALUE_FORMS.replace("pfv_", "pfm_")
        val cases = mapOf(
            document.without(VALUE_FORMS) to "Die Schemadatei führt keine Formtabelle der Werte (pfv_)",
            document.without(forms) to "Die Schemadatei führt $VALUE_FORMS ohne $forms",
            document.without("obj_contract_object") to
                "Die Schemadatei führt $VALUE_FORMS ohne die Tabelle ihres Fremdschlüssels",
        )
        for ((given, message) in cases) assertRejected(message, valueFormSchema(directory, given), "30")
    }

    /** @spec SPEC-418 · ganze Tage, mindestens 1; der Lauf kennt keinen Vorgabewert */
    @Test
    fun `Eine fehlende oder ungültige Pflichtangabe scheitert vor der Verbindung`() {
        val schema = valueFormSchema(directory, valueFormDocument())
        for (missing in listOf(null, "", " ")) {
            assertRejected("OPENIAM_VALUE_FORM_UPGRADE_SCHEMA fehlt", missing, "30")
            assertRejected("OPENIAM_VALUE_FORM_UPGRADE_RETENTION_DAYS fehlt", schema, missing)
        }
        for (invalid in listOf("0", "-1", "30.5", "P30D")) {
            assertRejected("OPENIAM_VALUE_FORM_UPGRADE_RETENTION_DAYS muss eine ganze Zahl ab 1 sein", schema, invalid)
        }
    }

    /** Das DDL liegt bereit; eine Verbindung wäre ein anderer Fehler. */
    private fun assertRejected(message: String, schema: String?, retention: String?) {
        Files.writeString(Files.createDirectories(directory.resolve(VALUE_FORMS)).resolve("up.sql"), "SELECT 1")
        val failure = assertThrows<IllegalStateException>(message) {
            Referenzschema.installValueForms(directory, schema, retention, { error("Verbindung geöffnet") })
        }
        assertEquals(message, failure.message)
    }

    private fun Map<String, Any?>.without(table: String): Map<String, Any?> =
        this + ("tables" to (getValue("tables") as Map<*, *>).minus(table))

    private companion object {
        val PAIRS = mapOf(
            "formtabelle-code" to "pfv_f1a6d5bd07066fc7",
            "formtabelle-email" to VALUE_FORMS,
            "formtabelle-mobilephone" to "pfv_1eac591393b67cac",
        )
    }
}

/** Formtabelle der Werte von `contract_object.email`. */
internal const val VALUE_FORMS = "pfv_5cf046f4c2662027"

/** Das Schema `formtabellen-vorher` der Persistenz mit den Formtabellen der Migrationspaare [pairs]. */
internal fun valueFormDocument(pairs: Collection<String> = listOf("formtabelle-email")): Map<String, Any?> {
    val before = fixture("formtabellen-vorher/schema.yaml")
    val tables = pairs.fold(before.getValue("tables") as Map<*, *>) { result, pair ->
        result + (fixture("$pair/after.yaml").getValue("tables") as Map<*, *>)
    }
    return before + ("tables" to tables)
}

/** Schreibt [document] als Schemadatei nach [directory] und liefert ihren Pfad. */
internal fun valueFormSchema(directory: Path, document: Map<String, Any?>): String =
    Files.writeString(directory.resolve("schema.yaml"), Dump(DumpSettings.builder().build()).dumpToString(document))
        .toString()

private fun fixture(path: String): Map<String, Any?> {
    val resource = ValueFormUpgradePlanTest::class.java.getResource("/persistenz/ddl/$path")
    return read(checkNotNull(resource) { "$path fehlt" }.readText())
}

private fun read(text: String): Map<String, Any?> =
    (Load(LoadSettings.builder().setSchema(CoreSchema()).build()).loadFromString(text) as Map<*, *>)
        .mapKeys { (key, _) -> key as String }
