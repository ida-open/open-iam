package io.github.pt9912.openiam.referenzanwendung

import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.sql.SQLException
import java.util.HexFormat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.schema.CoreSchema

class RegistryTextUpgradeTest {
    @TempDir
    lateinit var directory: Path

    /** @spec SPEC-256 Nr. 2 b) Der Plan bindet die Ausgangs- und Zielschemadatei über ihre getrennten Digests. */
    @Test
    fun `Der Plan übernimmt die gebundenen Dateien und die gemeinsame Tabelle`() {
        val artifacts = writeUpgrade()

        val plan = RegistryTextUpgradePlan(directory)

        assertEquals(setOf("obj_note"), plan.tables)
        assertEquals(artifacts.getValue("up.sql"), plan.ddl)
        assertEquals(digest(artifacts.getValue("source.yaml")), plan.sourceDigest)
        assertEquals(digest(artifacts.getValue("target.yaml")), plan.targetDigest)
        assertEquals(digest(artifacts.getValue("up.sql")), plan.ddlDigest)
        assertEquals(digest(artifacts.getValue("report.json")), plan.reportDigest)
    }

    /** @spec SPEC-256 Nr. 2 b) Mit gebundenem Ausgang und Ziel erreicht der Installer den Verbindungseingang. */
    @Test
    fun `Die gültige Artefaktbindung erreicht genau den ersten Verbindungsbezug`() {
        writeManifest(writeUpgrade())
        val boundary = SQLException("Ende am Verbindungsbezug der Testinstallation")
        var requests = 0

        val failure = assertThrows<SQLException> {
            RegistryTextUpgrade.install(directory) {
                requests++
                throw boundary
            }
        }

        assertSame(boundary, failure)
        assertEquals(1, requests)
    }

    /**
     * @spec SPEC-256 Nr. 2 b) Abweichende Ausgangs- oder Zielschemadigests enden vor dem Verbindungsbezug.
     * Der bestehende Dateivertrag bindet auch DDL und Generatorbericht.
     */
    @Test
    fun `Jede einzeln abweichende Dateibindung endet vor dem Verbindungsbezug`() {
        val artifacts = writeUpgrade()

        for (binding in listOf("source.schema", "target.schema", "ddl", "report")) {
            writeManifest(artifacts, mismatched = binding)

            assertThrows<IllegalArgumentException>(binding) {
                RegistryTextUpgrade.install(directory) { throw AssertionError("Verbindung für $binding angefordert") }
            }
        }
    }

    /** Der Dateiübergang braucht den Generatorbeleg für die vorhandene Texttypänderung. */
    @Test
    fun `Der Installer weist einen Plan ohne Konvertierungsbeleg vor der Verbindung ab`() {
        writeManifest(writeUpgrade(conversion = false))

        val failure = assertThrows<IllegalArgumentException> {
            RegistryTextUpgrade.install(directory) { throw AssertionError("Verbindung für unvollständigen Plan") }
        }

        assertTrue(failure.message.orEmpty().contains("text-to-json-string"))
    }

    /** @spec SPEC-256 Nr. 2 c) Die neutrale Zielprojektion führt je geeigneter Historie die nullable Herkunftsspalte. */
    @Test
    fun `Die Quellen und Ziele enthalten beide geeigneten Historien in Namensreihenfolge`() {
        val yaml = neutralSchema(listOf(
            table("obj_note_history"),
            table("note_history"),
            table("obj_sketch_history", key = "[tenant_id, id]"),
            table("obj_label_history"),
        ))

        ObjectVersionProvenanceUpgrade.project(directory, yaml)

        val source = projectedTables("source.yaml")
        val target = projectedTables("target.yaml")
        val expected = listOf("obj_label_history", "obj_note_history")
        assertEquals(expected, source.keys.toList())
        assertEquals(expected, target.keys.toList())
        val key = listOf("tenant_id", "id", "version")
        val columns = mapOf(
            "id" to mapOf("type" to "uuid", "required" to true),
            "tenant_id" to mapOf("type" to "text", "required" to true),
            "version" to mapOf("type" to "biginteger", "required" to true),
        )
        for (name in expected) {
            assertEquals(mapOf("primary_key" to key, "columns" to columns), source.getValue(name))
            val historical = target.getValue(name) as Map<*, *>
            assertEquals(key, historical["primary_key"])
            assertEquals(columns + ("provenance" to mapOf("type" to "json")), historical["columns"])
        }
    }

    /** Die neutrale Projektion endet ohne geeignete Objekthistorie vor dem Schreiben ihrer Dateien. */
    @Test
    fun `Eine Tabelle mit abweichendem Historienprimärschlüssel reicht für die Projektion nicht aus`() {
        assertThrows<IllegalArgumentException> {
            ObjectVersionProvenanceUpgrade.project(
                directory, neutralSchema(listOf(table("obj_note_history", key = "[tenant_id, id]"))),
            )
        }

        assertNoProjection()
    }

    /** @spec SPEC-256 Nr. 2 c) Eine Pflichtspalte eignet sich nicht für die nullable Zielprojektion. */
    @Test
    fun `Eine Historie mit verpflichtender Herkunft wird vor dem Schreiben abgewiesen`() {
        assertThrows<IllegalArgumentException> {
            ObjectVersionProvenanceUpgrade.project(
                directory, neutralSchema(listOf(table("obj_note_history", provenance = "{ required: true, type: json }"))),
            )
        }

        assertNoProjection()
    }

    private fun assertNoProjection() {
        assertFalse(Files.exists(directory.resolve("source.yaml")))
        assertFalse(Files.exists(directory.resolve("target.yaml")))
    }

    private fun writeUpgrade(conversion: Boolean = true): Map<String, String> {
        val ddl = "ALTER TABLE obj_note ALTER COLUMN a_label TYPE jsonb USING to_jsonb(a_label);"
        val diagnostic = if (conversion) {
            """{"code":"PG_TYPE_CONVERSION_APPLIED","operationId":"label",
                "message":"Applied conversion 'text-to-json-string' from overlay entry label"}"""
        } else {
            ""
        }
        val report = """
            {
              "status":"ok","dialect":"POSTGRESQL",
              "summary":{"planHasImplicitCommitDdl":false,"planRequiresExclusiveAccess":true},
              "operations":[{"id":"label","kind":"AlterColumnType","rendered":true,"skipped":false,
                             "path":["obj_note","columns","a_label"]}],
              "diagnostics":[$diagnostic],
              "statements":[{"sql":"$ddl"}]
            }
        """.trimIndent()
        return mapOf(
            "source.yaml" to registrySchema("text"),
            "target.yaml" to registrySchema("json"),
            "up.sql" to ddl,
            "report.json" to report,
        ).onEach { (name, value) -> Files.writeString(directory.resolve(name), value) }
    }

    private fun writeManifest(artifacts: Map<String, String>, mismatched: String? = null) {
        val boundFiles = mapOf(
            "source.schema" to "source.yaml", "target.schema" to "target.yaml", "ddl" to "up.sql", "report" to "report.json",
        )
        val hashes = boundFiles.mapValues { (binding, file) ->
            val value = artifacts.getValue(file)
            digest(if (binding == mismatched) "$value\n" else value)
        }
        val manifest = mapOf(
            "revision" to "note-text-1",
            "source.catalog" to digest("Ausgangskatalog"),
            "target.catalog" to digest("Zielkatalog"),
        ) + hashes
        Files.writeString(directory.resolve("upgrade.properties"), manifest.entries.joinToString("\n") { (k, v) -> "$k=$v" })
    }

    private fun registrySchema(type: String) = """
        name: "open-iam"
        schema_format: "1.1"
        tables:
          obj_note:
            columns:
              a_label: { type: $type }
              id: { required: true, type: uuid }
              schema_version: { required: true, type: text }
              tenant_id: { required: true, type: text }
              version: { required: true, type: biginteger }
            primary_key: [tenant_id, id]
        version: "1.0.0"
    """.trimIndent()

    private fun neutralSchema(tables: List<String>) =
        "name: \"open-iam\"\nschema_format: \"1.1\"\ntables:\n" + tables.joinToString("\n") +
            "\nversion: \"1.0.0\"\n"

    private fun table(name: String, key: String = "[tenant_id, id, version]", provenance: String = "{ type: json }") = """
        |  $name:
        |    columns:
        |      id: { required: true, type: uuid }
        |      provenance: $provenance
        |      schema_version: { required: true, type: text }
        |      state: { required: true, type: json }
        |      tenant_id: { required: true, type: text }
        |      version: { required: true, type: biginteger }
        |    primary_key: $key
    """.trimMargin()

    private fun projectedTables(name: String): Map<*, *> {
        val yaml = Load(LoadSettings.builder().setSchema(CoreSchema()).build())
        val document = yaml.loadFromString(Files.readString(directory.resolve(name))) as Map<*, *>
        return document["tables"] as Map<*, *>
    }

    private fun digest(value: String): String =
        HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.encodeToByteArray()))
}
