package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCatalogDigest
import io.github.pt9912.openiam.blf.persistence.postgresql.StandCauseUpgradeBinding
import io.github.pt9912.openiam.blf.persistence.postgresql.StandCauseUpgradeCatalog
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.schema.CoreSchema

/** Bindet die tatsächliche Installation, das unabhängige Ausgangsinventar und die neutrale Ergänzung. */
internal class StandCauseUpgradePlan(
    private val directory: Path, val profile: StandCauseUpgradeProfile,
) : CatalogBoundUpgradePlan {
    private val source = Files.readString(directory.resolve("source.yaml"))
    private val target = Files.readString(directory.resolve("target.yaml"))
    private val extension = Files.readString(directory.resolve("extension.yaml"))
    private val sourceTables = tables(source)
    private val targetTables = tables(target)
    private val extensionTables = tables(extension)
    private val layoutManifest = Files.readString(directory.resolve("layout.manifest"))
    override val tables = targetTables.keys
    override val ddl = Files.readString(directory.resolve("up.sql"))
    override val sourceDigest = Sha256.hex(source)
    override val targetDigest = Sha256.hex(target)
    override val ddlDigest = Sha256.hex(ddl)
    override val reportDigest = Sha256.hex(
        CanonicalJson.write(listOf(extension, layoutManifest, snapshotBinding(profile))),
    )

    init {
        require(extension == Referenzschema.standCauses().toByteArray().decodeToString()) {
            "Abweichende Schemaergänzung"
        }
        require(sourceTables.keys.intersect(extensionTables.keys).isEmpty() &&
            sourceTables + extensionTables == targetTables) {
            "Zielschema entspricht nicht der Ergänzung des Ausgangsschemas"
        }
    }

    override fun catalogTables(connection: Connection): Set<String> = PostgresCatalogDigest.tables(connection)

    override fun checkCatalog(connection: Connection, target: Boolean) {
        val expected = if (target) targetTables.keys else sourceTables.keys
        check(catalogTables(connection) == expected) { "Physischer Tabellenbestand entspricht nicht der Schemadatei" }
        connection.prepareStatement(
            "SELECT manifest, digest FROM blf_installation_replay_catalog WHERE singleton",
        ).use {
            it.executeQuery().use { rows ->
                check(rows.next() && rows.getString(1) == layoutManifest &&
                    rows.getString(2) == Sha256.hex(layoutManifest) && !rows.next()) {
                    "Abweichender installierter Objekt- und Relationskatalog"
                }
            }
        }
    }

    fun binding(): StandCauseUpgradeBinding {
        val bound = RegistryTextUpgrade.readBinding(directory, this)
        return StandCauseUpgradeBinding(
            bound.revision, StandCauseUpgradeCatalog(sourceTables.keys, sourceDigest, bound.sourceCatalog),
            StandCauseUpgradeCatalog(targetTables.keys, targetDigest, bound.targetCatalog), ddlDigest, reportDigest,
            layoutManifest,
        )
    }

    private fun tables(text: String): Map<String, Any?> {
        val parser = Load(LoadSettings.builder().setSchema(CoreSchema()).setAllowDuplicateKeys(false).build())
        val document = parser.loadFromString(text) as Map<*, *>
        require(document["name"] == "open-iam" && document["schema_format"] in setOf("1.0", "1.1"))
        return (document["tables"] as Map<*, *>).entries.associate { (name, value) ->
            val key = name as String
            require(key.matches(Regex("[a-z][a-z0-9_]{0,62}"))) { "Ungültiger Tabellenbezeichner" }
            key to value
        }
    }

    private fun snapshotBinding(profile: StandCauseUpgradeProfile) =
        profile.snapshots.sortedBy { it.typeId }.map { snapshot ->
            listOf(snapshot.typeId, snapshot.version, snapshot.propertyDefinitions.map { it.attributeId }.sorted(),
                snapshot.relationDefinitions.map { it.relationId }.sorted())
        }
}
