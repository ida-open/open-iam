package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.schema.CoreSchema

/** Bindet die neutral erzeugte Historienergänzung vor der Adapterinitialisierung an beide PostgreSQL-Kataloge. */
object ObjectVersionProvenanceUpgrade {
    /** Projiziert die Historientabellen des gebundenen Schemas auf ihren Schlüssel und die Herkunftsspalte. */
    fun project(directory: Path, schema: String) {
        val history = schemaTables(schema).filterKeys { it is String && historyName.matches(it) }
        require(history.isNotEmpty()) { "Das neutrale Schema enthält keine Objekthistorien" }
        val tables = history.keys.map { it as String }.toSortedSet()
        require(history.values.all { table ->
            table is Map<*, *> && table["primary_key"] == historyKey &&
                (table["columns"] as? Map<*, *>)?.get("provenance") == provenanceColumn
        }) { "Eine Historiendeklaration führt den Schlüssel oder die nullable Herkunftsspalte nicht" }
        Files.writeString(directory.resolve("source.yaml"), projection(tables, target = false))
        Files.writeString(directory.resolve("target.yaml"), projection(tables, target = true))
    }

    fun prepare(
        directory: Path,
        revision: String,
        sourceConnections: () -> Connection,
        targetConnections: () -> Connection,
    ) = RegistryTextUpgrade.prepareBound(directory, revision, ProvenancePlan(directory),
        sourceConnections, targetConnections)

    fun install(directory: Path, connections: () -> Connection) =
        RegistryTextUpgrade.installBound(directory, ProvenancePlan(directory), connections)

    private class ProvenancePlan(directory: Path) : CatalogBoundUpgradePlan {
        private val source = Files.readString(directory.resolve("source.yaml"))
        private val target = Files.readString(directory.resolve("target.yaml"))
        private val reportText = Files.readString(directory.resolve("report.json"))
        override val ddl: String = Files.readString(directory.resolve("up.sql"))
        override val tables = schemaTables(target).keys.map { it as String }.toSortedSet()
        override val sourceDigest: String = Sha256.hex(source)
        override val targetDigest: String = Sha256.hex(target)
        override val ddlDigest: String = Sha256.hex(ddl)
        override val reportDigest: String = Sha256.hex(reportText)

        init {
            require(tables.isNotEmpty() && tables.all(historyName::matches))
            require(source == projection(tables, target = false) && target == projection(tables, target = true)) {
                "Die Neutraldateien beschreiben eine andere Änderung als die nullable Herkunftsspalte"
            }
            validatePlan()
        }

        private fun validatePlan() {
            val report = JsonReader.read(reportText) as Map<*, *>
            require(report["status"] == "ok" && report["dialect"] == "POSTGRESQL")
            val summary = report["summary"] as Map<*, *>
            require(summary["planHasImplicitCommitDdl"] == false)
            val operations = (report["operations"] as List<*>).map { it as Map<*, *> }
            require(operations.size == tables.size && operations.all {
                it["kind"] == "AddColumn" && it["rendered"] == true && it["skipped"] == false
            }) { "Der Plan enthält Operationen außerhalb der Herkunftsergänzung" }
            val sql = (report["statements"] as List<*>).map { (it as Map<*, *>)["sql"] as String }
            val changed = sql.map { statement ->
                requireNotNull(provenanceStatement.matchEntire(statement.trim())) {
                    "Nur die nullable Herkunftsspalte gehört zu diesem Übergang"
                }.groupValues[1]
            }
            require(changed.size == tables.size && changed.toSet() == tables && ddl == sql.joinToString("\n\n")) {
                "Das Upgrade-Skript weicht vom gebundenen Satz der Historientabellen ab"
            }
        }

        override fun checkCatalog(connection: Connection, target: Boolean) {
            val names = connection.createArrayOf("text", tables.toTypedArray())
            try {
                connection.prepareStatement(historyCatalog).use { statement ->
                    statement.setArray(1, names)
                    statement.executeQuery().use { rows ->
                        val remaining = tables.toMutableSet()
                        while (rows.next()) {
                            check(remaining.remove(rows.getString("relname")))
                            val type = rows.getString("provenance_type")
                            val valid = if (target) {
                                type == "jsonb" && rows.getBoolean("simple_nullable")
                            } else type == null
                            check(valid) { "Die Historie entspricht nicht dem erwarteten Herkunftsstand" }
                        }
                        check(remaining.isEmpty()) { "Eine Historientabelle mit dem erwarteten Schlüssel fehlt" }
                    }
                }
            } finally {
                names.free()
            }
        }
    }

    private fun schemaTables(schema: String): Map<*, *> {
        val parser = Load(LoadSettings.builder().setSchema(CoreSchema()).setAllowDuplicateKeys(false).build())
        val document = parser.loadFromString(schema) as Map<*, *>
        require(document["name"] == "open-iam" && document["schema_format"] in setOf("1.0", "1.1"))
        return document["tables"] as Map<*, *>
    }

    private fun projection(tables: Set<String>, target: Boolean): String = buildString {
        appendLine("name: \"open-iam\"")
        appendLine("schema_format: \"1.1\"")
        appendLine("tables:")
        for (table in tables.sorted()) {
            appendLine("  $table:")
            appendLine("    columns:")
            appendLine("      id: { required: true, type: uuid }")
            if (target) appendLine("      provenance: { type: json }")
            appendLine("      tenant_id: { required: true, type: text }")
            appendLine("      version: { required: true, type: biginteger }")
            appendLine("    primary_key: [tenant_id, id, version]")
        }
        appendLine("version: \"1.0.0\"")
    }

    private val historyName = Regex("obj_[a-z0-9_]{1,51}_history")
    private val historyKey = listOf("tenant_id", "id", "version")
    private val provenanceColumn = mapOf("type" to "json")
    private val provenanceStatement = Regex(
        """(?i)ALTER\s+TABLE\s+(?:(?:"public"|public)\.)?"?(obj_[a-z0-9_]+_history)"?\s+""" +
            """ADD\s+COLUMN\s+"?provenance"?\s+jsonb(?:\s+NULL)?\s*;""",
    )
    private val historyCatalog = """
        SELECT history.relname, format_type(provenance.atttypid, provenance.atttypmod) AS provenance_type,
            NOT provenance.attnotnull AND NOT provenance.atthasdef AND provenance.attidentity = ''
                AND provenance.attgenerated = '' AS simple_nullable
        FROM pg_class history JOIN pg_namespace scope ON scope.oid = history.relnamespace
        JOIN pg_constraint history_key ON history_key.conrelid = history.oid AND history_key.contype = 'p'
        LEFT JOIN pg_attribute provenance ON provenance.attrelid = history.oid
            AND provenance.attname = 'provenance' AND NOT provenance.attisdropped
        WHERE scope.nspname = 'public' AND history.relkind = 'r' AND history.relname = ANY (?)
            AND pg_get_constraintdef(history_key.oid) = 'PRIMARY KEY (tenant_id, id, version)'
        ORDER BY history.relname
    """.trimIndent()
}
