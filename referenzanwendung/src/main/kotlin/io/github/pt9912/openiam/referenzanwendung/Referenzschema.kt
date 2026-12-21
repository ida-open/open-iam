package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStandUpgrade
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresProcessActivationUpgrade
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayCatalogSetup
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayInventory
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchemaFile
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant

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
        setOf("blf_command", "blf_policy_revision", "blf_recalculation_job", "blf_recalculation_stand",
            "blf_installation_replay_catalog", "blf_package_counter", "blf_stand_cause", "blf_stand_cause_setup",
            "blf_installation_stand_cause_upgrade"),
    )

    /** Neutrale Ein-Tabellen-Ergänzung für das Upgrade des Berechnungsstands. */
    fun recalculationStands(): PostgresSchemaFile =
        PostgresSchema.deriveExtension(javaClass.classLoader, emptyList(), setOf("blf_recalculation_stand"))

    /** Installiert das erzeugte DDL nach der transaktionalen Prüfung der offenen Altaufträge. */
    fun installRecalculationStands(ddl: Path, connections: () -> Connection) {
        val generated = Files.readString(ddl)
        connections().use { PostgresRecalculationStandUpgrade.install(it, generated) }
    }

    /** Neutrale Ergänzung der beiden Prozessaktivierungstabellen für den Entwicklungsaltbestand. */
    fun processActivation(): PostgresSchemaFile = PostgresSchema.deriveModuleExtension(
        javaClass.classLoader, "blf-process", setOf("blf_process_abort", "blf_process_effective"),
    )

    fun installProcessActivation(ddl: Path, connections: () -> Connection) {
        val generated = Files.readString(ddl)
        connections().use { PostgresProcessActivationUpgrade.install(it, generated) }
    }

    /** Die neutrale Ergänzung der beiden Trägertabellen und des installationsbezogenen Abschlusses. */
    fun standCauses(): PostgresSchemaFile = PostgresSchema.deriveExtension(
        javaClass.classLoader, emptyList(),
        setOf("blf_stand_cause", "blf_stand_cause_setup", "blf_installation_stand_cause_upgrade"),
    )

    /** Bindet die tatsächlichen Kataloge des Einrichtungsplans. */
    fun prepareStandCauses(
        directory: Path, profile: String, revision: String,
        sourceConnections: () -> Connection, targetConnections: () -> Connection,
    ) = RegistryTextUpgrade.prepareBound(
        directory, revision, StandCauseUpgradePlan(directory, standCauseProfile(profile)), sourceConnections, targetConnections,
    )

    /** Installiert den vorbereiteten Einrichtungsplan; liefert die Zahl neu kennzeichnender Mandanten. */
    fun installStandCauses(
        directory: Path, profile: String, connections: () -> Connection,
        observability: ObservabilityPort? = null, clock: Clock = Clock(Instant::now),
    ): Int = StandCauseUpgrade.install(StandCauseUpgradePlan(directory, standCauseProfile(profile)), connections,
        clock, observability)

    private fun standCauseProfile(profile: String): StandCauseUpgradeProfile = when (profile) {
        "legacy" -> StandCauseUpgradeProfile(
            Basiskomposition.registry().snapshots.filter { it.typeId in LEGACY_OBJECT_TYPES }, PostgresObjectStore(),
        )
        "modell" -> StandCauseUpgradeProfile(listOf(BlfModelComposition.snapshot),
            PostgresRegisteredObjectStore(listOf(BlfModelComposition.snapshot)))
        "registry" -> Basiskomposition.registry().snapshots.let {
            StandCauseUpgradeProfile(it, PostgresRegisteredObjectStore(it))
        }
        else -> error("Unbekanntes Einrichtungsprofil")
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
        val path = Path.of(args.first())
        when (profile) {
            "replay-catalog-upgrade" -> adoptReplayCatalog(path)
            "registry-upgrade-plan" -> RegistryTextUpgrade.prepare(path, requiredEnv("OPENIAM_REGISTRY_PLAN_REVISION"),
                connection("OPENIAM_REGISTRY_PLAN_SOURCE_JDBC_URL"), connection("OPENIAM_REGISTRY_PLAN_TARGET_JDBC_URL"))
            "registry-upgrade" -> RegistryTextUpgrade.install(path, connection("OPENIAM_REGISTRY_UPGRADE_JDBC_URL"))
            "provenance-upgrade-projection" -> projectProvenance(System.getenv("OPENIAM_PROVENANCE_UPGRADE_SCHEMA")) { path }
            "provenance-upgrade-plan" -> ObjectVersionProvenanceUpgrade.prepare(path, requiredEnv("OPENIAM_PROVENANCE_UPGRADE_REVISION"),
                connection("OPENIAM_PROVENANCE_UPGRADE_SOURCE_JDBC_URL"), connection("OPENIAM_PROVENANCE_UPGRADE_TARGET_JDBC_URL"))
            "provenance-upgrade" -> ObjectVersionProvenanceUpgrade.install(path, connection("OPENIAM_PROVENANCE_UPGRADE_JDBC_URL"))
            "recalculation-stand-upgrade" -> installRecalculationStands(path, connection("OPENIAM_RECALCULATION_UPGRADE_JDBC_URL"))
            "process-activation-upgrade" -> installProcessActivation(path, connection("OPENIAM_PROCESS_ACTIVATION_UPGRADE_JDBC_URL"))
            "stand-cause-upgrade-plan" -> prepareStandCauses(
                path, causeProfile(), requiredEnv("OPENIAM_STAND_CAUSE_UPGRADE_REVISION"),
                connection("OPENIAM_STAND_CAUSE_SOURCE_JDBC_URL"), connection("OPENIAM_STAND_CAUSE_TARGET_JDBC_URL"),
            )
            "stand-cause-upgrade" -> {
                val count = installStandCauses(path, causeProfile(), connection("OPENIAM_STAND_CAUSE_UPGRADE_JDBC_URL"))
                println("Neu kennzeichnende Mandanten: $count")
            }
            else -> writeSchema(profile, path)
        }
    }

    private fun connection(variable: String): () -> Connection = { DriverManager.getConnection(requiredEnv(variable)) }

    private fun adoptReplayCatalog(ddl: Path) {
        connection("OPENIAM_REPLAY_CATALOG_JDBC_URL")().use { connection ->
            PostgresReplayCatalogSetup.adopt(connection,
                Files.readString(Path.of(requiredEnv("OPENIAM_BACKUP_LAYOUT_MANIFEST"))),
                Files.readString(Path.of(requiredEnv("OPENIAM_MIGRATION_LAYOUT_MANIFEST"))), Files.readString(ddl))
        }
    }

    private fun writeSchema(profile: String, path: Path) {
        val schema = when (profile) {
            "legacy" -> legacy()
            "modell" -> BlfModelComposition.schema()
            "recalculation-stand" -> recalculationStands()
            "process-activation" -> processActivation()
            "stand-causes" -> standCauses()
            "replay-catalog" -> PostgresSchema.deriveExtension(javaClass.classLoader, emptyList(),
                setOf("blf_installation_replay_catalog"))
            else -> error("Unbekanntes Schemaprofil")
        }
        Files.write(path, schema.toByteArray())
        val inventory = if (profile == "legacy") legacyInventory() else schema.replayInventory
        if (inventory != null) {
            Files.writeString(path.resolveSibling("replay-layouts.manifest"), inventory.manifest)
            Files.writeString(path.resolveSibling("replay-layouts.sql"), PostgresReplayCatalogSetup.newInstallation(inventory))
        }
    }

    private fun causeProfile() = System.getenv("OPENIAM_STAND_CAUSE_UPGRADE_PROFILE") ?: "legacy"

    private val LEGACY_OBJECT_TYPES = setOf("identity", "role", "account")

    private fun legacyInventory() = PostgresReplayInventory.layouts(
        LEGACY_OBJECT_TYPES, listOf("role_assignment", "account_of", "identity_responsible"),
    )

    private fun requiredEnv(name: String): String = checkNotNull(System.getenv(name)) { "$name fehlt" }
}
