package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.Sha256
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings
import org.snakeyaml.engine.v2.schema.CoreSchema

/** Artefakte des unter exklusiver Katalogprüfung installierten Übergangs. */
internal interface CatalogBoundUpgradePlan {
    val ddl: String
    val tables: Set<String>
    val sourceDigest: String
    val targetDigest: String
    val ddlDigest: String
    val reportDigest: String
    fun catalogTables(connection: Connection): Set<String> = tables
    fun checkCatalog(connection: Connection, target: Boolean) = Unit
}

/** Bindet die neutralen Dateien an den zulässigen Teil des PostgreSQL-Migrationsplans. */
internal class RegistryTextUpgradePlan(directory: Path) : CatalogBoundUpgradePlan {
    private val source = Files.readString(directory.resolve("source.yaml"))
    private val target = Files.readString(directory.resolve("target.yaml"))
    private val reportText = Files.readString(directory.resolve("report.json"))
    override val ddl: String = Files.readString(directory.resolve("up.sql"))
    override val tables: Set<String> = tablesOf(source).also {
        require(it == tablesOf(target)) { "Geänderte Tabellenmenge" }
    }
    override val sourceDigest: String = Sha256.hex(source)
    override val targetDigest: String = Sha256.hex(target)
    override val ddlDigest: String = Sha256.hex(ddl)
    override val reportDigest: String = Sha256.hex(reportText)

    init {
        val report = JsonReader.read(reportText) as Map<*, *>
        require(report["status"] == "ok" && report["dialect"] == "POSTGRESQL") { "Unbrauchbarer PostgreSQL-Plan" }
        val summary = report["summary"] as Map<*, *>
        require(summary["planHasImplicitCommitDdl"] == false && summary["planRequiresExclusiveAccess"] == true) {
            "Der Plan braucht transaktionale DDL und exklusiven Zugang"
        }
        val operations = report["operations"] as List<*>
        require(operations.isNotEmpty() && operations.all { allowedOperation(it as Map<*, *>) }) {
            "Operation außerhalb des Registry-Text-Übergangs"
        }
        requireTextConversions(operations, report["diagnostics"] as List<*>)
        val statements = (report["statements"] as List<*>).map { (it as Map<*, *>)["sql"] as String }
        require(statements.isNotEmpty() && statements.all(::allowedStatement)) { "Unzulässige DDL-Anweisung" }
        require(ddl == statements.joinToString("\n\n")) { "Up-DDL weicht vom Generatorbericht ab" }
    }

    private fun requireTextConversions(operations: List<*>, diagnostics: List<*>) {
        val changes = operations.filterIsInstance<Map<*, *>>().filter { it["kind"] == "AlterColumnType" }
        val conversions = diagnostics.filterIsInstance<Map<*, *>>().filter {
            it["code"] == "PG_TYPE_CONVERSION_APPLIED" &&
                (it["message"] as? String)?.startsWith("Applied conversion 'text-to-json-string' from overlay entry ") == true
        }.map { it["operationId"] }.toSet()
        require(changes.isNotEmpty() && changes.all { it["id"] in conversions }) {
            "Typänderung ohne text-to-json-string"
        }
    }

    private fun allowedOperation(operation: Map<*, *>): Boolean =
        operation["kind"] in allowedOperations && operation["rendered"] == true && operation["skipped"] == false &&
            (operation["path"] as List<*>).firstOrNull() in tables

    private fun allowedStatement(sql: String): Boolean =
        sql.endsWith(';') && sql.count { it == ';' } == 1 && allowedPrefixes.any(sql::startsWith)

    private fun tablesOf(yaml: String): Set<String> {
        val schema = Load(LoadSettings.builder().setSchema(CoreSchema()).setAllowDuplicateKeys(false).build())
        val document = schema.loadFromString(yaml) as Map<*, *>
        require(document["name"] == "open-iam" && document["schema_format"] in setOf("1.0", "1.1"))
        val names = (document["tables"] as Map<*, *>).keys.map { it as String }.toSortedSet()
        require(names.isNotEmpty() && names.all(tableName::matches))
        return names
    }

    private companion object {
        val tableName = Regex("[a-z][a-z0-9_]{0,62}")
        val allowedOperations = setOf("AlterColumnType", "DropIndex", "AddIndex")
        val allowedPrefixes = listOf("ALTER TABLE ", "DROP INDEX ", "CREATE INDEX ")
    }
}
