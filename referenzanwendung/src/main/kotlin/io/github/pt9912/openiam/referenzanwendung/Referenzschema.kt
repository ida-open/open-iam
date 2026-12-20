package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStandUpgrade
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayCatalogSetup
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayInventory
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchemaFile
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager

/** Schemaquellen des gemeinsamen Aufbaus für Durchstich und Messung. */
object Referenzschema {
    /** Die Artefakte, deren Schemaressource das Schema der Installation bindet. */
    val module = listOf(
        "blf-catalog", "blf-engine", "blf-process", "blf-security", "open-iam-access", "open-iam-identity", "open-iam-provisioning",
    )

    /** Vollständiges Schema für dieselbe Registry, die die produktive Komposition bindet. */
    fun registry(registry: TypeRegistry): PostgresSchemaFile =
        PostgresSchema.derive(registry.snapshots, javaClass.classLoader, module)

    /** Neutrale Modulergänzung zur installierten Legacy-Basis. */
    fun legacy(): PostgresSchemaFile = PostgresSchema.deriveExtension(
        javaClass.classLoader, module,
        setOf("blf_command", "blf_policy_revision", "blf_recalculation_job", "blf_recalculation_stand", "blf_installation_replay_catalog"),
    )

    /** Neutrale Ein-Tabellen-Ergänzung für das Upgrade des Berechnungsstands. */
    fun recalculationStands(): PostgresSchemaFile =
        PostgresSchema.deriveExtension(javaClass.classLoader, emptyList(), setOf("blf_recalculation_stand"))

    /** Installiert das erzeugte DDL nach der transaktionalen Prüfung der offenen Altaufträge. */
    fun installRecalculationStands(ddl: Path, connections: () -> Connection) {
        val generated = Files.readString(ddl)
        connections().use { PostgresRecalculationStandUpgrade.install(it, generated) }
    }

    internal fun projectProvenance(configuredSchema: String?, destination: () -> Path) {
        val neutral = configuredSchema?.takeIf(String::isNotBlank)?.let {
            Files.readString(Path.of(it))
        } ?: checkNotNull(javaClass.getResource("/schema/legacy-history-provenance.yaml")).readText()
        ObjectVersionProvenanceUpgrade.project(destination(), neutral)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val profile = args.getOrElse(1) { "legacy" }
        if (profile == "replay-catalog-upgrade") {
            DriverManager.getConnection(requiredEnv("OPENIAM_REPLAY_CATALOG_JDBC_URL")).use { connection ->
                PostgresReplayCatalogSetup.adopt(connection,
                    Files.readString(Path.of(requiredEnv("OPENIAM_BACKUP_LAYOUT_MANIFEST"))),
                    Files.readString(Path.of(requiredEnv("OPENIAM_MIGRATION_LAYOUT_MANIFEST"))),
                    Files.readString(Path.of(args.first())))
            }
            return
        }
        if (profile == "registry-upgrade-plan") {
            RegistryTextUpgrade.prepare(Path.of(args.first()), requiredEnv("OPENIAM_REGISTRY_PLAN_REVISION"),
                { DriverManager.getConnection(requiredEnv("OPENIAM_REGISTRY_PLAN_SOURCE_JDBC_URL")) },
                { DriverManager.getConnection(requiredEnv("OPENIAM_REGISTRY_PLAN_TARGET_JDBC_URL")) })
            return
        }
        if (profile == "registry-upgrade") {
            RegistryTextUpgrade.install(Path.of(args.first())) {
                DriverManager.getConnection(requiredEnv("OPENIAM_REGISTRY_UPGRADE_JDBC_URL"))
            }
            return
        }
        if (profile == "provenance-upgrade-projection") {
            projectProvenance(System.getenv("OPENIAM_PROVENANCE_UPGRADE_SCHEMA")) { Path.of(args.first()) }
            return
        }
        if (profile == "provenance-upgrade-plan") {
            ObjectVersionProvenanceUpgrade.prepare(
                Path.of(args.first()), requiredEnv("OPENIAM_PROVENANCE_UPGRADE_REVISION"),
                { DriverManager.getConnection(requiredEnv("OPENIAM_PROVENANCE_UPGRADE_SOURCE_JDBC_URL")) },
                { DriverManager.getConnection(requiredEnv("OPENIAM_PROVENANCE_UPGRADE_TARGET_JDBC_URL")) },
            )
            return
        }
        if (profile == "provenance-upgrade") {
            ObjectVersionProvenanceUpgrade.install(Path.of(args.first())) {
                DriverManager.getConnection(requiredEnv("OPENIAM_PROVENANCE_UPGRADE_JDBC_URL"))
            }
            return
        }
        if (profile == "recalculation-stand-upgrade") {
            installRecalculationStands(Path.of(args.first())) {
                DriverManager.getConnection(requiredEnv("OPENIAM_RECALCULATION_UPGRADE_JDBC_URL"))
            }
            return
        }
        val schema = when (profile) {
            "legacy" -> legacy()
            "modell" -> BlfModelComposition.schema()
            "recalculation-stand" -> recalculationStands()
            "replay-catalog" -> PostgresSchema.deriveExtension(javaClass.classLoader, emptyList(),
                setOf("blf_installation_replay_catalog"))
            else -> error("Unbekanntes Schemaprofil")
        }
        val path = Path.of(args.first())
        Files.write(path, schema.toByteArray())
        val inventory = if (profile == "legacy") legacyInventory() else schema.replayInventory
        if (inventory != null) {
            Files.writeString(path.resolveSibling("replay-layouts.manifest"), inventory.manifest)
            Files.writeString(path.resolveSibling("replay-layouts.sql"), PostgresReplayCatalogSetup.newInstallation(inventory))
        }
    }
    private fun legacyInventory() = PostgresReplayInventory.layouts(
        listOf("identity", "role", "account"), listOf("role_assignment", "account_of", "identity_responsible"),
    )

    private fun requiredEnv(name: String): String = checkNotNull(System.getenv(name)) { "$name fehlt" }
}
