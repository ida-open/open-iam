package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.JsonReader
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import org.junit.jupiter.api.Assertions.assertEquals

/** Der gepinnte Generator erzeugt die DDL und bindet das Overlay an die beiden Registry-Schemadateien. */
internal class RegistryTextUpgradePlanProbe(private val directory: Path) {
    fun packageUpgrade(source: ByteArray, target: ByteArray): Upgrade {
        val oldUrl = freshDatabase("registry_text_old", source)
        val newUrl = freshDatabase("registry_text_fresh", target)
        Files.write(directory.resolve("source.yaml"), source)
        Files.write(directory.resolve("target.yaml"), target)
        assertEquals(8, migrate())
        val missing = diagnostic("PG_USING_OVERLAY_MISSING")
        val sourceFingerprint = fingerprint(missing, "sourceFingerprint")
        val targetFingerprint = fingerprint(missing, "targetFingerprint")
        writeOverlay(sourceFingerprint, targetFingerprint, null)
        assertEquals(8, migrate(overlayOption))
        val hash = requireNotNull(Regex("'([0-9a-f]{64})'").find(diagnostic("OVERLAY_HASH_MISSING"))).groupValues[1]
        writeOverlay(sourceFingerprint, targetFingerprint, hash)
        assertEquals(0, migrate(overlayOption), Files.readString(directory.resolve("generator.log")))
        RegistryTextUpgrade.prepare(directory, "slice-270-probe",
            { DriverManager.getConnection(oldUrl) }, { DriverManager.getConnection(newUrl) })
        val manifest = java.util.Properties()
        Files.newBufferedReader(directory.resolve("upgrade.properties")).use(manifest::load)
        return Upgrade(oldUrl, newUrl, manifest.getProperty("source.catalog"), manifest.getProperty("target.catalog"))
    }

    private fun freshDatabase(database: String, schema: ByteArray): String =
        installProbeDdl(database, generatePostgresDdl(directory, schema))

    private fun migrate(vararg arguments: String): Int = runSchemaGenerator(directory,
        "migrate", "--source=/probe/target.yaml", "--target=file:/probe/source.yaml", "--dialect=postgresql",
        "--target-version=19", "--strict", "--output=/probe/up.sql", "--report=/probe/report.json",
        "--report-format=json", *arguments,
    )

    private fun diagnostic(code: String): String {
        val report = JsonReader.read(Files.readString(directory.resolve("report.json"))) as Map<*, *>
        val diagnostics = report["diagnostics"] as List<*>
        val diagnostic = diagnostics.filterIsInstance<Map<*, *>>().first { it["code"] == code }
        return diagnostic["message"] as String
    }

    private fun fingerprint(message: String, field: String): String =
        requireNotNull(Regex("$field '([0-9a-f]{64})'").find(message)).groupValues[1]

    private fun writeOverlay(source: String, target: String, hash: String?) {
        val entries = listOf("bounded", "unbounded", "plain").joinToString(",\n") { column ->
            """{"kind":"type-conversion","id":"$column","table":"obj_registry_text_upgrade","column":"a_$column",
                "conversion":"text-to-json-string","reviewedByUser":true}"""
        }
        val field = hash?.let { "\"overlayHash\":\"$it\"," }.orEmpty()
        Files.writeString(directory.resolve("overlay.json"), """
            {"formatVersion":"migration-overlay.v1","overlayKind":"type-conversion","dialect":"postgresql",
             "sourceFingerprint":"$source","targetFingerprint":"$target",$field
             "createdAt":"2026-12-09T00:00:00Z","createdByVersion":"1.18.0","entries":[$entries]}
        """.trimIndent())
    }

    data class Upgrade(val oldUrl: String, val newUrl: String, val sourceCatalog: String, val targetCatalog: String)

    companion object {
        private const val overlayOption = "--migration-overlay=/probe/overlay.json"

        fun catalog(url: String, directory: Path): String = DriverManager.getConnection(url).use {
            RegistryTextUpgrade.catalogDigest(it, directory)
        }
    }
}
