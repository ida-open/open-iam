package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchemaFile
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.HexFormat
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.schema.CoreSchema

class ReferenzschemaOfflineProfileTest {
    @TempDir
    lateinit var directory: Path

    /** @spec SPEC-256 Nr. 6 Das Standardprofil und die explizite Legacy-Ableitung schreiben dieselben Schemabytes. */
    @Test
    fun `Ohne Profilangabe wird dieselbe Modulergänzung wie für legacy geschrieben`() {
        val default = writeProfile("standard.yaml")
        val explicit = writeProfile("legacy.yaml", "legacy")

        assertArrayEquals(default, explicit)
        assertArtifact(Referenzschema.legacy(), default)
        val tables = schemaTables(default)
        assertTrue("iam_provisioning_order" in tables)
        assertTrue("blf_command" in tables)
        assertTrue(tables.keys.filterIsInstance<String>().none { it.startsWith("obj_") })
    }

    /**
     * @spec SPEC-256 Nr. 2 Das neutrale Profil schreibt Objekt- und Historientabelle des Messpersonentyps.
     * @spec SPEC-256 Nr. 6 Wiederholte Ableitungen desselben Modellprofils schreiben bytegleiche Dateien.
     */
    @Test
    fun `Das Modellprofil schreibt den neutralen Messpersonentyp reproduzierbar`() {
        val first = writeProfile("modell.yaml", "modell")
        val second = writeProfile("modell-wiederholt.yaml", "modell")

        assertArrayEquals(first, second)
        assertArtifact(BlfModelComposition.schema(), first)
        val tables = schemaTables(first)
        val objectTables = tables.keys.filterIsInstance<String>().filter { it.startsWith("obj_") }.toSet()
        assertEquals(setOf("obj_blf_messperson", "obj_blf_messperson_history"), objectTables)
        val person = tables["obj_blf_messperson"] as Map<*, *>
        val columns = person["columns"] as Map<*, *>
        val attributes = columns.keys.filterIsInstance<String>().filter { it.startsWith("a_") }.toSet()
        assertEquals(setOf("a_x_given_name", "a_x_family_name", "a_x_email", "a_x_display_name"), attributes)
        assertEquals(listOf("tenant_id", "id"), person["primary_key"])
        val history = tables["obj_blf_messperson_history"] as Map<*, *>
        assertEquals(listOf("tenant_id", "id", "version"), history["primary_key"])
    }

    /** @spec SPEC-256 Nr. 6 Der Berechnungsstand entspricht bytegenau der kanonischen Ein-Tabellen-Datei. */
    @Test
    fun `Das Berechnungsstandprofil schreibt ausschließlich die neutrale Standtabelle`() {
        val first = writeProfile("berechnungsstand.yaml", "recalculation-stand")
        val second = writeProfile("berechnungsstand-wiederholt.yaml", "recalculation-stand")
        val fixture = checkNotNull(javaClass.getResourceAsStream("/persistenz/ddl/berechnungsstand/schema.yaml"))
            .use { it.readAllBytes() }

        assertArrayEquals(first, second)
        assertArrayEquals(fixture, first)
        assertArtifact(Referenzschema.recalculationStands(), first)
        val tables = schemaTables(first)
        assertEquals(setOf("blf_recalculation_stand"), tables.keys)
        val stand = tables["blf_recalculation_stand"] as Map<*, *>
        assertEquals(listOf("tenant_id", "object_id", "package_id", "attribute_id"), stand["primary_key"])
    }

    /** @spec SPEC-256 Nr. 6 Das Profil der Vermerke entspricht bytegenau dem Ziel des Migrationspaars. */
    @Test
    fun `Das Vermerkprofil schreibt ausschließlich die Tabelle der Vermerke`() {
        val written = writeProfile("vermerke.yaml", "recalculation-block")
        val fixture = checkNotNull(javaClass.getResourceAsStream("/persistenz/ddl/vermerk-upgrade/after.yaml"))
            .use { it.readAllBytes() }

        assertArrayEquals(fixture, written)
        assertEquals(setOf("blf_recalculation_block"), schemaTables(written).keys)
    }

    /** @spec SPEC-256 Nr. 6 Das Profil des Nachweises entspricht bytegenau der kanonischen Ein-Tabellen-Datei. */
    @Test
    fun `Das Profil des Nachweises schreibt ausschließlich seine Tabelle`() {
        val written = writeProfile("nachweis.yaml", "module-origin")
        val fixture = checkNotNull(javaClass.getResourceAsStream("/persistenz/ddl/modulherkunft/schema.yaml"))
            .use { it.readAllBytes() }

        assertArrayEquals(fixture, written)
        assertEquals(setOf("blf_installation_module_origin"), schemaTables(written).keys)
    }

    /**
     * Das Modellprofil nennt jede Tabelle seines Schemas außerhalb des Adaptergrundschemas bei ihrem Artefakt; das
     * Legacy-Profil führt Rollen und Konten ohne Artefakt und schreibt keinen Nachweis.
     *
     * @spec SPEC-256 Nr. 1 · Zuordnung der Ersteinrichtung je Artefakt mit Objekt- und Historientabelle
     */
    @Test
    fun `Die Ersteinrichtung des Modellprofils führt den Nachweis, die des Legacy-Profils nicht`() {
        writeProfile("legacy.yaml", "legacy")
        val script = directory.resolve("replay-layouts.sql")
        assertFalse("blf_installation_module_origin" in Files.readString(script))
        assertFalse(Files.exists(directory.resolve("module-tables.manifest")))

        writeProfile("modell.yaml", "modell")
        val manifest = Files.readString(directory.resolve("module-tables.manifest"))
        assertTrue(manifest in Files.readString(script))
        val owners = manifest.lines().filter { it.startsWith("table ") }.map { it.split(' ') }.groupBy({ it[1] }, { it[4] })
        assertEquals(setOf("blf-catalog", "blf-engine", "referenzanwendung"), owners.keys)
        assertEquals(setOf("obj_blf_messperson", "obj_blf_messperson_history"), owners["referenzanwendung"]?.toSet())
        assertEquals(setOf("blf_installation_module", "blf_installation_module_lock", "blf_installation_archive_state"),
            owners["blf-engine"]?.toSet())
    }

    @Test
    fun `Die Herkunftsprojektion wählt die Legacy-Ressource oder die explizite Modelldatei`() {
        val legacy = Files.createDirectory(directory.resolve("legacy-projektion"))
        val blank = Files.createDirectory(directory.resolve("leere-angabe"))
        val model = Files.createDirectory(directory.resolve("modell-projektion"))
        val schema = Files.write(directory.resolve("modell.yaml"), BlfModelComposition.schema().toByteArray())

        Referenzschema.projectProvenance(null) { legacy }
        Referenzschema.projectProvenance(" ") { blank }
        Referenzschema.projectProvenance(schema.toString()) { model }

        assertProjection(legacy, setOf("obj_account_history", "obj_identity_history", "obj_role_history"))
        assertProjection(model, setOf("obj_blf_messperson_history"))
        for (file in listOf("source.yaml", "target.yaml")) {
            assertArrayEquals(Files.readAllBytes(legacy.resolve(file)), Files.readAllBytes(blank.resolve(file)))
        }
    }

    private fun assertProjection(path: Path, expectedTables: Set<String>) {
        val source = schemaTables(Files.readAllBytes(path.resolve("source.yaml")))
        val target = schemaTables(Files.readAllBytes(path.resolve("target.yaml")))
        assertEquals(expectedTables, source.keys)
        assertEquals(expectedTables, target.keys)
        for (name in expectedTables) {
            val old = source[name] as Map<*, *>
            val next = target[name] as Map<*, *>
            val sourceColumns = old["columns"] as Map<*, *>
            val targetColumns = next["columns"] as Map<*, *>
            assertEquals(listOf("tenant_id", "id", "version"), old["primary_key"])
            assertEquals(old["primary_key"], next["primary_key"])
            assertEquals(setOf("id", "tenant_id", "version"), sourceColumns.keys)
            assertEquals(mapOf("type" to "json"), targetColumns["provenance"])
            assertEquals(sourceColumns, targetColumns.filterKeys { it != "provenance" })
        }
    }

    private fun writeProfile(fileName: String, vararg profile: String): ByteArray {
        val path = directory.resolve(fileName)
        Referenzschema.main(arrayOf(path.toString(), *profile))
        return Files.readAllBytes(path)
    }

    private fun assertArtifact(expected: PostgresSchemaFile, bytes: ByteArray) {
        assertArrayEquals(expected.toByteArray(), bytes)
        val digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))
        assertEquals("sha256:$digest", expected.persistenceSchemaDigest)
    }

    private fun schemaTables(bytes: ByteArray): Map<*, *> {
        val parser = Load(LoadSettings.builder().setSchema(CoreSchema()).build())
        val document = parser.loadFromString(bytes.decodeToString()) as Map<*, *>
        return document["tables"] as Map<*, *>
    }
}
