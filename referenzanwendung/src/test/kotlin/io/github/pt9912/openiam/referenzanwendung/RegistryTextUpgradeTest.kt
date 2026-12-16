package io.github.pt9912.openiam.referenzanwendung

import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.sql.SQLException
import java.util.HexFormat
import java.util.Properties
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

    /** Der Plan berechnet getrennte Digests der neutralen Dateien, der DDL und des Generatorberichts. */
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

    /** @spec SPEC-256 Nr. 2 b) Der gebundene Auftrag enthält Revision, Schema- und Katalogdigests beider Stände. */
    @Test
    fun `Die Vorbereitung bindet den gelesenen Ausgangs- und Zielkatalog an den echten Dateiplan`() {
        val artifacts = writeUpgrade()
        val plan = RegistryTextUpgradePlan(directory)
        val sourceDigest = digest("Ausgangskatalog")
        val targetDigest = digest("Zielkatalog")
        val events = mutableListOf<String>()

        RegistryTextUpgrade.prepareWithCatalogs(
            directory, "note-text-1", plan,
            sourceCatalog = {
                events += "Quelle geöffnet"
                UpgradeSessionProbe("Quelle", events, listOf(sourceDigest))
            },
            targetCatalog = {
                events += "Ziel geöffnet"
                UpgradeSessionProbe("Ziel", events, listOf(targetDigest))
            },
        )

        assertEquals(listOf(
            "Quelle geöffnet", "Quelle prüft Ausgang", "Quelle liest Digest", "Quelle geschlossen",
            "Ziel geöffnet", "Ziel prüft Ziel", "Ziel liest Digest", "Ziel geschlossen",
        ), events)
        val expected = mapOf(
            "revision" to "note-text-1",
            "source.schema" to digest(artifacts.getValue("source.yaml")),
            "source.catalog" to sourceDigest,
            "target.schema" to digest(artifacts.getValue("target.yaml")),
            "target.catalog" to targetDigest,
            "ddl" to digest(artifacts.getValue("up.sql")),
            "report" to digest(artifacts.getValue("report.json")),
        )
        val manifest = Properties()
        Files.newBufferedReader(directory.resolve("upgrade.properties")).use(manifest::load)
        assertEquals(expected, manifest.stringPropertyNames().associateWith(manifest::getProperty))
    }

    /** Die Installationssitzung liest die Katalogstände vor und nach der gebundenen DDL. */
    @Test
    fun `Die Installation liest beide Kataloge in derselben Sitzung vor und nach der gebundenen DDL`() {
        val artifacts = writeUpgrade()
        writeManifest(artifacts)
        val plan = RegistryTextUpgradePlan(directory)
        val events = mutableListOf<String>()
        val session = UpgradeSessionProbe(
            "Installation", events, listOf(digest("Ausgangskatalog"), digest("Zielkatalog")),
        )

        RegistryTextUpgrade.installWithSession(directory, plan) {
            events += "Installation geöffnet"
            session
        }

        assertEquals(listOf(
            "Installation geöffnet", "Installation liest autoCommit", "Installation setzt autoCommit=false",
            "Installation liest Tabellen", "Installation fordert exklusiv obj_note an",
            "Installation prüft Ausgang", "Installation liest Digest", "Installation führt DDL aus",
            "Installation prüft Ziel", "Installation liest Digest", "Installation beendet exklusiven Arbeitsblock",
            "Installation bestätigt", "Installation geschlossen",
        ), events)
        assertEquals(listOf(artifacts.getValue("up.sql")), session.statements)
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
            assertEquals(mapOf("primary_key" to key, "columns" to columns), source[name])
            val historical = target[name] as Map<*, *>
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

    /** Der Projektionseingang weist eine verpflichtende Herkunftsspalte vor dem Schreiben zurück. */
    @Test
    fun `Eine Historie mit verpflichtender Herkunft wird vor dem Schreiben abgewiesen`() {
        assertThrows<IllegalArgumentException> {
            ObjectVersionProvenanceUpgrade.project(
                directory, neutralSchema(listOf(table("obj_note_history", provenance = "{ required: true, type: json }"))),
            )
        }

        assertNoProjection()
    }

    private class UpgradeSessionProbe(
        private val name: String,
        private val events: MutableList<String>,
        digests: List<String>,
    ) : UpgradeInstallSession {
        private val catalogDigests = digests.iterator()
        val statements = mutableListOf<String>()

        override var autoCommit = true
            get() {
                events += "$name liest autoCommit"
                return field
            }
            set(value) {
                events += "$name setzt autoCommit=$value"
                field = value
            }

        override fun catalogTables(): Set<String> {
            events += "$name liest Tabellen"
            return setOf("obj_note")
        }

        override fun checkCatalog(target: Boolean) {
            val state = if (target) "Ziel" else "Ausgang"
            events += "$name prüft $state"
        }

        override fun digest(): String {
            events += "$name liest Digest"
            return catalogDigests.next()
        }

        override fun withExclusiveAccess(tables: List<String>, install: (UpgradeDdl) -> Unit) {
            events += "$name fordert exklusiv ${tables.joinToString()} an"
            install(UpgradeDdl { ddl ->
                events += "$name führt DDL aus"
                statements += ddl
            })
            events += "$name beendet exklusiven Arbeitsblock"
        }

        override fun commit() {
            events += "$name bestätigt"
        }

        override fun rollback() {
            events += "$name rollt zurück"
        }

        override fun close() {
            events += "$name geschlossen"
        }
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
