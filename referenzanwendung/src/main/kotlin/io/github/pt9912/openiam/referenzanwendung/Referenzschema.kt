package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecalculationStandUpgrade
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresProcessActivationUpgrade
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
        "blf-catalog", "blf-process", "blf-security", "open-iam-access", "open-iam-identity", "open-iam-provisioning",
    )

    /** Vollständiges Schema für dieselbe Registry, die die produktive Komposition bindet. */
    fun registry(registry: TypeRegistry): PostgresSchemaFile =
        PostgresSchema.derive(registry.snapshots, javaClass.classLoader, module)

    /** Neutrale Modulergänzung zur installierten Legacy-Basis. */
    fun legacy(): PostgresSchemaFile = PostgresSchema.deriveExtension(
        javaClass.classLoader, module,
        setOf("blf_command", "blf_policy_revision", "blf_recalculation_job", "blf_recalculation_stand"),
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

    internal fun projectProvenance(configuredSchema: String?, destination: () -> Path) {
        val neutral = configuredSchema?.takeIf(String::isNotBlank)?.let {
            Files.readString(Path.of(it))
        } ?: checkNotNull(javaClass.getResource("/schema/legacy-history-provenance.yaml")).readText()
        ObjectVersionProvenanceUpgrade.project(destination(), neutral)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val profile = args.getOrElse(1) { "legacy" }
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
        if (profile == "process-activation-upgrade") {
            installProcessActivation(Path.of(args.first())) {
                DriverManager.getConnection(requiredEnv("OPENIAM_PROCESS_ACTIVATION_UPGRADE_JDBC_URL"))
            }
            return
        }
        val schema = when (profile) {
            "legacy" -> legacy()
            "modell" -> BlfModelComposition.schema()
            "recalculation-stand" -> recalculationStands()
            "process-activation" -> processActivation()
            else -> error("Unbekanntes Schemaprofil")
        }
        Files.write(Path.of(args.first()), schema.toByteArray())
    }
    private fun requiredEnv(name: String): String = checkNotNull(System.getenv(name)) { "$name fehlt" }
}
