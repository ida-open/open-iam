package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCatalogDigest
import io.github.pt9912.openiam.blf.persistence.postgresql.StandCauseUpgradeBinding
import io.github.pt9912.openiam.blf.persistence.postgresql.StandCauseUpgradeCatalog
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.util.Properties
import java.sql.Connection
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.schema.CoreSchema

internal class StandCauseUpgradeProfile(
    val snapshots: Collection<SchemaSnapshot>, val objects: ObjectStoreReads, val legacy: Boolean = false,
)

internal data class StandCauseSetupType(val typeId: String, val version: String, val members: Set<String>)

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
    val setupTypes: List<StandCauseSetupType> = if (profile.legacy) {
        LegacyStandCauseSetup.types(sourceTables, layoutManifest, sourceDigest)
    } else profile.snapshots.sortedBy { it.typeId }.map { snapshot ->
        StandCauseSetupType(snapshot.typeId, snapshot.version, (snapshot.propertyDefinitions.map { it.attributeId } +
            snapshot.relationDefinitions.map { it.relationId }).toSet())
    }
    override val reportDigest = Sha256.hex(CanonicalJson.write(listOf(extension, layoutManifest,
        setupTypes.map { listOf(it.typeId, it.version, it.members.sorted()) })))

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

    fun prepare(revision: String, sourceConnections: () -> Connection, targetConnections: () -> Connection) {
        RegistryTextUpgrade.prepareBound(directory, revision, this, sourceConnections, targetConnections)
        val extensionCatalog = targetConnections().use { PostgresCatalogDigest.read(it, extensionTables.keys) }
        Files.writeString(directory.resolve("upgrade.properties"), "extension.catalog=$extensionCatalog\n",
            StandardOpenOption.APPEND)
    }

    fun binding(): StandCauseUpgradeBinding {
        val bound = RegistryTextUpgrade.readBinding(directory, this)
        val manifest = Properties()
        Files.newBufferedReader(directory.resolve("upgrade.properties")).use(manifest::load)
        val extensionDigest = requireNotNull(manifest.getProperty("extension.catalog")) { "Ergänzungskatalog fehlt" }
        require(extensionDigest.matches(Regex("[0-9a-f]{64}"))) { "Ungültiger Ergänzungskatalogdigest" }
        return StandCauseUpgradeBinding(
            bound.revision, StandCauseUpgradeCatalog(sourceTables.keys, sourceDigest, bound.sourceCatalog),
            StandCauseUpgradeCatalog(targetTables.keys, targetDigest, bound.targetCatalog),
            StandCauseUpgradeCatalog(extensionTables.keys, Sha256.hex(extension), extensionDigest),
            ddlDigest, reportDigest, layoutManifest,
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

}
