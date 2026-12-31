package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CurrentModuleLayout
import io.github.pt9912.openiam.blf.api.ObservabilityPort
import io.github.pt9912.openiam.blf.api.TypeModuleProvider
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresModuleInventory
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresModuleMigration
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationBlockUpgrade
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRegisteredObjectStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStandUpgrade
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresProcessActivationUpgrade
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayCatalogSetup
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresReplayInventory
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchema
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresSchemaFile
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresStandCauseConfirmationUpgrade
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresValueFormUpgrade
import io.github.pt9912.openiam.referenzanwendung.komposition.StandCauseUpgrade
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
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

    /**
     * Zuordnung der Tabellen aus [registry] zu ihren Artefakten für den Nachweis der Bereitstellung (SPEC-256 Nr. 1).
     * [typeArtifacts] ist dieselbe Angabe wie in der Komposition; [previous] nennt frühere Layouts, deren Tabellen im
     * Bestand fortbestehen.
     */
    fun moduleInventory(
        registry: TypeRegistry,
        typeArtifacts: Map<Class<out TypeModuleProvider>, ReferenceTypeArtifact> = emptyMap(),
        previous: Collection<CurrentModuleLayout> = emptyList(),
    ): PostgresModuleInventory = referenceModuleInventory(registry, module, typeArtifacts, previous)

    /** Neutrale Modulergänzung zur installierten Legacy-Basis. */
    fun legacy(): PostgresSchemaFile = PostgresSchema.deriveExtension(
        javaClass.classLoader, module,
        setOf("blf_command", "blf_policy_revision", "blf_recalculation_job", "blf_recalculation_stand",
            "blf_installation_replay_catalog", ORIGIN_TABLE, "blf_package_counter", "blf_stand_cause", "blf_stand_cause_setup",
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

    /** Neutrale Tabelle der Vermerke für das Upgrade ihrer beitragenden Aufträge. */
    fun recalculationBlocks(): PostgresSchemaFile =
        PostgresSchema.deriveExtension(javaClass.classLoader, emptyList(), setOf("blf_recalculation_block"))

    /** Installiert das erzeugte DDL der Vermerke; liefert, ob die Spalte `jobs` fehlte. */
    fun installRecalculationBlocks(ddl: Path, connections: () -> Connection): Boolean {
        val generated = Files.readString(ddl)
        return connections().use { PostgresRecalculationBlockUpgrade.install(it, generated) }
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
    ) = StandCauseUpgradePlan(directory, standCauseProfile(profile)).prepare(revision, sourceConnections, targetConnections)

    /** Installiert den vorbereiteten Einrichtungsplan; liefert die Zahl neu kennzeichnender Mandanten. */
    fun installStandCauses(
        directory: Path, profile: String, connections: () -> Connection,
        observability: ObservabilityPort? = null, clock: Clock = Clock(Instant::now),
    ): Int = StandCauseUpgrade.install(StandCauseUpgradePlan(directory, standCauseProfile(profile)), connections,
        clock, observability)

    /**
     * Übernimmt den Bestand in die fehlenden Formtabellen der Werte. [directory] führt das erzeugte DDL je Tabelle;
     * die Angaben und die Schemadatei sind geprüft, bevor die Verbindung entsteht. Liefert die Meldung des Laufs.
     */
    internal fun installValueForms(
        directory: Path, schemaFile: String?, retentionDays: String?, connections: () -> Connection,
        clock: Clock = Clock(Instant::now),
    ): String {
        val plan = ValueFormUpgradePlan(schemaFile, retentionDays)
        val tables = plan.tables(directory)
        val result = connections().use { PostgresValueFormUpgrade.install(it, tables, plan.retention, clock.now()) }
        val installed = when {
            result.installed.isNotEmpty() -> "Formtabellen der Werte eingerichtet: ${result.installed.joinToString()}"
            result.deferred.isEmpty() -> "Formtabellen der Werte bereits eingerichtet"
            else -> "Keine Formtabelle der Werte eingerichtet"
        }
        if (result.deferred.isEmpty()) return installed
        return "$installed\nAufgabe der übrigen Migration: ${result.deferred.joinToString()}"
    }

    private fun standCauseProfile(profile: String): StandCauseUpgradeProfile = when (profile) {
        "legacy" -> StandCauseUpgradeProfile(emptyList(), PostgresObjectStore(), legacy = true)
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
            "replay-catalog-upgrade", "module-origin-upgrade", "module-origin-migrate" -> installationProof(profile, path)
            "registry-upgrade-plan" -> RegistryTextUpgrade.prepare(path, requiredEnv("OPENIAM_REGISTRY_PLAN_REVISION"),
                connection("OPENIAM_REGISTRY_PLAN_SOURCE_JDBC_URL"), connection("OPENIAM_REGISTRY_PLAN_TARGET_JDBC_URL"))
            "registry-upgrade" -> RegistryTextUpgrade.install(path, connection("OPENIAM_REGISTRY_UPGRADE_JDBC_URL"))
            "provenance-upgrade-projection" -> projectProvenance(System.getenv("OPENIAM_PROVENANCE_UPGRADE_SCHEMA")) { path }
            "provenance-upgrade-plan" -> ObjectVersionProvenanceUpgrade.prepare(path, requiredEnv("OPENIAM_PROVENANCE_UPGRADE_REVISION"),
                connection("OPENIAM_PROVENANCE_UPGRADE_SOURCE_JDBC_URL"), connection("OPENIAM_PROVENANCE_UPGRADE_TARGET_JDBC_URL"))
            "provenance-upgrade" -> ObjectVersionProvenanceUpgrade.install(path, connection("OPENIAM_PROVENANCE_UPGRADE_JDBC_URL"))
            "recalculation-stand-upgrade" -> installRecalculationStands(path, connection("OPENIAM_RECALCULATION_UPGRADE_JDBC_URL"))
            "recalculation-block-upgrade" -> {
                val added = installRecalculationBlocks(path, connection("OPENIAM_RECALCULATION_BLOCK_UPGRADE_JDBC_URL"))
                println("Aufträge der Vermerke " + if (added) "eingerichtet" else "bereits eingerichtet")
            }
            "process-activation-upgrade" -> installProcessActivation(path, connection("OPENIAM_PROCESS_ACTIVATION_UPGRADE_JDBC_URL"))
            "stand-cause-upgrade-plan", "stand-cause-upgrade", "stand-cause-confirmation-upgrade" ->
                standCauseUpgrade(profile, path)
            "value-form-upgrade-plan", "value-form-upgrade" -> valueForms(profile, path)
            else -> writeSchema(profile, path)
        }
    }

    private fun standCauseUpgrade(profile: String, path: Path) {
        when (profile) {
            "stand-cause-confirmation-upgrade" -> {
                val ddl = Files.readString(path)
                val added = connection("OPENIAM_STAND_CAUSE_CONFIRMATION_UPGRADE_JDBC_URL")().use {
                    PostgresStandCauseConfirmationUpgrade.install(it, ddl)
                }
                println("Bestätigungsfelder " + if (added) "eingerichtet" else "bereits eingerichtet")
            }
            "stand-cause-upgrade-plan" -> prepareStandCauses(
                path, causeProfile(), requiredEnv("OPENIAM_STAND_CAUSE_UPGRADE_REVISION"),
                connection("OPENIAM_STAND_CAUSE_SOURCE_JDBC_URL"), connection("OPENIAM_STAND_CAUSE_TARGET_JDBC_URL"),
            )
            "stand-cause-upgrade" -> {
                val count = installStandCauses(path, causeProfile(), connection("OPENIAM_STAND_CAUSE_UPGRADE_JDBC_URL"))
                println("Neu kennzeichnende Mandanten: $count")
            }
            else -> error("Unbekanntes Upgrade der Urheberträger")
        }
    }

    private fun valueForms(profile: String, directory: Path) {
        val schemaFile = System.getenv(ValueFormUpgradePlan.SCHEMA)
        val retentionDays = System.getenv(ValueFormUpgradePlan.RETENTION)
        if (profile == "value-form-upgrade-plan") {
            ValueFormUpgradePlan(schemaFile, retentionDays).writePairs(directory)
        } else {
            val database = connection("OPENIAM_VALUE_FORM_UPGRADE_JDBC_URL")
            println(installValueForms(directory, schemaFile, retentionDays, database))
        }
    }

    private fun connection(variable: String): () -> Connection = { ToolConnection.open(variable, requiredEnv(variable)) }

    /** Einrichtung und Fortschreibung von Bestandskatalog und Nachweis der Modultabellen. */
    private fun installationProof(profile: String, ddl: Path) = when (profile) {
        "replay-catalog-upgrade" -> adoptReplayCatalog(ddl)
        "module-origin-upgrade" -> adoptModuleOrigin(ddl)
        else -> migrateModules(ddl)
    }

    private fun adoptReplayCatalog(ddl: Path) {
        connection("OPENIAM_REPLAY_CATALOG_JDBC_URL")().use { connection ->
            PostgresReplayCatalogSetup.adopt(connection,
                Files.readString(Path.of(requiredEnv("OPENIAM_BACKUP_LAYOUT_MANIFEST"))),
                Files.readString(Path.of(requiredEnv("OPENIAM_MIGRATION_LAYOUT_MANIFEST"))), Files.readString(ddl))
        }
    }

    private fun adoptModuleOrigin(ddl: Path) {
        connection("OPENIAM_MODULE_ORIGIN_JDBC_URL")().use { connection ->
            PostgresReplayCatalogSetup.adoptModules(connection, manifest("OPENIAM_BACKUP_MODULE_MANIFEST"),
                manifest("OPENIAM_MIGRATION_MODULE_MANIFEST"), Files.readString(ddl))
        }
        println("Nachweis der Modultabellen eingerichtet")
    }

    private fun migrateModules(ddl: Path) {
        val modules = PostgresModuleMigration(
            PostgresModuleInventory.parse(manifest("OPENIAM_BACKUP_MODULE_MANIFEST")),
            PostgresModuleInventory.parse(manifest("OPENIAM_MIGRATION_MODULE_MANIFEST")),
        )
        val proven = connection("OPENIAM_MODULE_ORIGIN_JDBC_URL")().use {
            PostgresReplayCatalogSetup.migrateModules(it, modules, Files.readString(ddl))
        }
        println(if (proven) "Schema und Nachweis der Modultabellen fortgeschrieben"
            else "Schema fortgeschrieben; ein Nachweis der Modultabellen fehlt")
    }

    private fun manifest(variable: String): String = Files.readString(Path.of(requiredEnv(variable)))

    private fun writeSchema(profile: String, path: Path) {
        val schema = when (profile) {
            "legacy" -> legacy()
            "modell" -> BlfModelComposition.schema()
            "recalculation-stand" -> recalculationStands()
            "recalculation-block" -> recalculationBlocks()
            "process-activation" -> processActivation()
            "stand-cause-confirmation" -> PostgresSchema.deriveExtension(
                javaClass.classLoader, emptyList(), setOf("blf_stand_cause"),
            )
            "stand-causes" -> standCauses()
            "replay-catalog" -> PostgresSchema.deriveExtension(javaClass.classLoader, emptyList(),
                setOf("blf_installation_replay_catalog"))
            "module-origin" -> PostgresSchema.deriveExtension(javaClass.classLoader, emptyList(), setOf(ORIGIN_TABLE))
            else -> error("Unbekanntes Schemaprofil")
        }
        Files.write(path, schema.toByteArray())
        val inventory = if (profile == "legacy") legacyInventory() else schema.replayInventory
        if (inventory != null) {
            Files.writeString(path.resolveSibling("replay-layouts.manifest"), inventory.manifest)
            val modules = if (profile == "modell") BlfModelComposition.moduleInventory() else null
            if (modules != null) Files.writeString(path.resolveSibling("module-tables.manifest"), modules.manifest)
            Files.writeString(path.resolveSibling("replay-locks.sql"),
                PostgresReplayCatalogSetup.beforeInstallation(modules))
            Files.writeString(path.resolveSibling("replay-layouts.sql"),
                PostgresReplayCatalogSetup.newInstallation(inventory, modules))
        }
    }

    private const val ORIGIN_TABLE = "blf_installation_module_origin"

    private fun causeProfile() = System.getenv("OPENIAM_STAND_CAUSE_UPGRADE_PROFILE") ?: "legacy"

    private fun legacyInventory() = LegacyStandCauseSetup.inventory()

    private fun requiredEnv(name: String): String = checkNotNull(System.getenv(name)) { "$name fehlt" }
}
