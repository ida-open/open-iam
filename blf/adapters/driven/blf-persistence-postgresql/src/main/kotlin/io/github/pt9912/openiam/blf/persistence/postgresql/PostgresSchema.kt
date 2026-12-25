package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.model.Sha256
import java.net.URL
import java.nio.ByteBuffer

internal const val INSTALLATION_TABLE_PREFIX = "blf_installation_"

/** Kanonische Schemadatei und ihr Digest nach SPEC-256 Nr. 6. */
class PostgresSchemaFile internal constructor(
    private val bytes: ByteArray, val replayInventory: PostgresReplayInventory? = null,
) {
    val persistenceSchemaDigest: String = "sha256:${Sha256.hex(bytes)}"

    fun toByteArray(): ByteArray = bytes.copyOf()
}

/** Leitet PostgreSQL-Schemadateien aus registrierten Typen und versionierten Schemaressourcen ab (SPEC-256). */
object PostgresSchema {
    /**
     * [snapshots] stammen aus der Typregistratur. [resourceArtifacts] nennt die Artefaktnamen der gebundenen
     * Module mit Schemaressource nach SPEC-446. Aus [classLoader] werden allein diese Ressourcen gelesen.
     * Eine fehlende oder ungültige Ressource oder eine Namenskollision beendet die Ableitung mit einer Ausnahme.
     */
    @JvmStatic
    fun derive(
        snapshots: Collection<SchemaSnapshot>,
        classLoader: ClassLoader,
        resourceArtifacts: Collection<String>,
    ): PostgresSchemaFile {
        val tables = baseTables().toMutableMap()
        tables.addAllTables(SnapshotSchemaTables.derive(snapshots))
        tables.addAllTables(moduleTables(classLoader, resourceArtifacts))
        SchemaTableValidation.validate(tables)
        return PostgresSchemaFile(CanonicalSchemaYaml.write(tables), PostgresReplayInventory.fromSnapshots(snapshots))
    }

    /** Leitet die Schemaergänzung einer bestehenden Datenbank aus Modulen und gewählten Adaptertabellen ab. */
    fun deriveExtension(
        classLoader: ClassLoader,
        resourceArtifacts: Collection<String>,
        baseTableNames: Set<String>,
    ): PostgresSchemaFile {
        val base = baseTables()
        require(base.keys.containsAll(baseTableNames)) { "Unbekannte Tabelle des Adaptergrundschemas" }
        val modules = moduleTables(classLoader, resourceArtifacts)
        require(base.keys.intersect(modules.keys).isEmpty()) { "Modulressource deklariert eine Adaptertabelle" }
        val tables = base.filterKeys { it in baseTableNames } + modules
        SchemaTableValidation.validate(tables)
        return PostgresSchemaFile(CanonicalSchemaYaml.write(tables))
    }

    /** Leitet eine ausgewählte Teilmenge deklarierter Modultabellen für einen Schemaübergang ab. */
    fun deriveModuleExtension(
        classLoader: ClassLoader, resourceArtifact: String, tableNames: Set<String>,
    ): PostgresSchemaFile {
        val module = recordModuleTables(classLoader, listOf(resourceArtifact))
        require(tableNames.isNotEmpty() && module.keys.containsAll(tableNames)) { "Unbekannte Tabelle der Modulressource" }
        val tables = module.filterKeys { it in tableNames }
        SchemaTableValidation.validate(tables)
        return PostgresSchemaFile(CanonicalSchemaYaml.write(tables))
    }

    /** Die Tabellen der Modulressourcen; Tabellen des Adaptergrundschemas sind reserviert. */
    internal fun recordModuleTables(
        classLoader: ClassLoader,
        resourceArtifacts: Collection<String>,
    ): Map<String, SchemaTable> {
        val modules = moduleTables(classLoader, resourceArtifacts)
        val collisions = modules.keys.intersect(baseTables().keys)
        require(collisions.isEmpty()) { "Modulressource deklariert Tabellen des Grundschemas: ${collisions.sorted()}" }
        val installation = modules.filterKeys { it.startsWith(INSTALLATION_TABLE_PREFIX) }
        require(installation.values.none { "tenant_id" in it.columns }) { "Installationstabelle führt tenant_id" }
        return modules
    }

    /** Die Tabellen des Adaptergrundschemas; keine gehört einem Modul. */
    internal fun baseTableNames(): Set<String> = baseTables().keys

    private fun baseTables(): Map<String, SchemaTable> {
        val base = checkNotNull(PostgresSchema::class.java.getResource("/META-INF/open-iam/postgresql-base.yaml")) {
            "Grundschema des PostgreSQL-Adapters fehlt"
        }
        val tables = read(base).toMutableMap()
        for ((name, checks) in baseChecks) {
            val table = tables.getValue(name)
            tables[name] = table.copy(constraints = table.constraints + checks)
        }
        return tables
    }

    private val baseChecks = mapOf(
        ModuleOriginProof.TABLE to listOf(
            SchemaConstraint.IsTrue("ck_blf_installation_module_origin_singleton", "singleton"),
        ),
        "blf_installation_replay_catalog" to listOf(
            SchemaConstraint.IsTrue("ck_blf_installation_replay_singleton", "singleton"),
        ),
        "blf_installation_stand_cause_upgrade" to listOf(
            SchemaConstraint.IsTrue("ck_blf_installation_stand_cause_upgrade_singleton", "singleton"),
        ),
        "blf_installation_audit_head" to listOf(
            SchemaConstraint.IsTrue("ck_blf_installation_audit_singleton", "singleton"),
        ),
        "blf_outbox" to listOf(
            outboxSubmicroCheck("handled_at"), outboxSubmicroCheck("occurred_at"), outboxSubmicroCheck("sent_at"),
        ),
    )

    private fun outboxSubmicroCheck(timestampColumn: String): SchemaConstraint.BigintRange {
        val column = "${timestampColumn}_submicro"
        return SchemaConstraint.BigintRange("ck_blf_outbox_$column", column, 0, NANOS_PER_MICROSECOND - 1L)
    }

    private fun moduleTables(
        classLoader: ClassLoader,
        resourceArtifacts: Collection<String>,
    ): Map<String, SchemaTable> {
        val tables = mutableMapOf<String, SchemaTable>()
        for (artifact in resourceArtifacts.sorted()) {
            require(artifactName.matches(artifact)) { "Ungültiger Artefaktname einer Schemaressource: $artifact" }
            val resource = "META-INF/open-iam/schema/$artifact.yaml"
            val matches = classLoader.getResources(resource).toList()
            require(matches.size == 1) {
                "Genau eine Schemaressource für $artifact erwartet, gefunden: ${matches.size}"
            }
            val moduleTables = read(matches.single())
            require(moduleTables.keys.all { it.startsWith("blf_") || it.startsWith("iam_") }) {
                "Schemaressource $artifact: Modultabellen beginnen mit blf_ oder iam_"
            }
            tables.addAllTables(moduleTables)
        }
        return tables
    }

    private fun read(url: URL): Map<String, SchemaTable> {
        val bytes = url.openStream().use { it.readBytes() }
        val yaml = Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString()
        return SchemaYamlReader.read(yaml, url.toExternalForm())
    }

    private fun MutableMap<String, SchemaTable>.addAllTables(additions: Map<String, SchemaTable>) {
        for ((name, table) in additions) {
            require(putIfAbsent(name, table) == null) { "Tabelle in mehr als einer Schemaquelle vorhanden: $name" }
        }
    }

    private val artifactName = Regex("[a-zA-Z0-9_][a-zA-Z0-9_.-]*")
}
