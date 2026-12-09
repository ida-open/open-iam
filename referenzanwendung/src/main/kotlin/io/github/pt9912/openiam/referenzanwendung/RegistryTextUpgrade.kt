package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.Sha256
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.util.Properties

/** Der vor der Initialisierung installierte und an den Registry-Katalog gebundene DDL-Übergang. */
object RegistryTextUpgrade {
    fun prepare(
        directory: Path,
        revision: String,
        sourceConnections: () -> Connection,
        targetConnections: () -> Connection,
    ) = prepareBound(directory, revision, RegistryTextUpgradePlan(directory), sourceConnections, targetConnections)

    internal fun prepareBound(
        directory: Path,
        revision: String,
        plan: CatalogBoundUpgradePlan,
        sourceConnections: () -> Connection,
        targetConnections: () -> Connection,
    ) {
        require(revision.matches(Regex("[A-Za-z0-9._-]{1,128}"))) { "Ungültige Migrationsrevision" }
        val source = sourceConnections().use {
            plan.checkCatalog(it, target = false)
            catalogDigest(it, plan.tables)
        }
        val target = targetConnections().use {
            plan.checkCatalog(it, target = true)
            catalogDigest(it, plan.tables)
        }
        Files.writeString(directory.resolve("upgrade.properties"), listOf(
            "revision=$revision",
            "source.schema=${plan.sourceDigest}",
            "source.catalog=$source",
            "target.schema=${plan.targetDigest}",
            "target.catalog=$target",
            "ddl=${plan.ddlDigest}",
            "report=${plan.reportDigest}",
        ).joinToString("\n", postfix = "\n"))
    }

    fun install(directory: Path, connections: () -> Connection) =
        installBound(directory, RegistryTextUpgradePlan(directory), connections)

    internal fun installBound(directory: Path, plan: CatalogBoundUpgradePlan, connections: () -> Connection) {
        val manifest = Properties()
        Files.newBufferedReader(directory.resolve("upgrade.properties")).use(manifest::load)
        fun required(key: String) = requireNotNull(manifest.getProperty(key)?.takeIf(String::isNotBlank)) { key }
        val revision = required("revision")
        require(required("source.schema") == plan.sourceDigest) { "Abweichende Ausgangsdatei: $revision" }
        require(required("target.schema") == plan.targetDigest) { "Abweichende Zieldatei: $revision" }
        require(required("ddl") == plan.ddlDigest && required("report") == plan.reportDigest) {
            "Abweichendes Upgrade-Skript oder Generatorbericht: $revision"
        }
        val source = required("source.catalog")
        val target = required("target.catalog")
        connections().use { connection ->
            require(connection.autoCommit)
            connection.autoCommit = false
            try {
                val lockedTables = (plan.catalogTables(connection) + plan.tables).sorted().joinToString { "public.$it" }
                connection.createStatement().use { statement ->
                    statement.execute("SET LOCAL search_path TO public")
                    statement.execute("LOCK TABLE $lockedTables IN ACCESS EXCLUSIVE MODE")
                    plan.checkCatalog(connection, target = false)
                    check(source == catalogDigest(connection, plan.tables)) { "Abweichender Ausgangskatalog: $revision" }
                    statement.execute(plan.ddl)
                    plan.checkCatalog(connection, target = true)
                    check(target == catalogDigest(connection, plan.tables)) { "Abweichender Zielkatalog: $revision" }
                }
                connection.commit()
            } catch (failure: Exception) {
                runCatching { connection.rollback() }.exceptionOrNull()?.let(failure::addSuppressed)
                throw failure
            }
        }
    }

    fun catalogDigest(connection: Connection, directory: Path): String =
        catalogDigest(connection, RegistryTextUpgradePlan(directory).tables)

    /** Prüfsumme über Tabellen, Spalten, Constraints und Indizes der genannten Tabellen im Schema `public`. */
    fun catalogDigest(connection: Connection, tables: Collection<String>): String {
        val names = connection.createArrayOf("text", tables.toTypedArray())
        try {
            return connection.prepareStatement(catalogQuery).use { statement ->
                statement.setArray(1, names)
                statement.executeQuery().use { rows ->
                    Sha256.hex(buildString {
                        while (rows.next()) appendLine(rows.getString(1))
                    })
                }
            }
        } finally {
            names.free()
        }
    }

    private val catalogQuery = """
            WITH managed AS (
                SELECT c.oid, c.relname, c.relkind, c.relispartition
                FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
                WHERE n.nspname = 'public' AND c.relname = ANY (?)
            )
            SELECT definition FROM (
                SELECT jsonb_build_array('table', m.relname, m.relkind, m.relispartition)::text definition FROM managed m
                UNION ALL
                SELECT jsonb_build_array('column', m.relname, a.attname, format_type(a.atttypid, a.atttypmod),
                    a.attnotnull, a.attidentity, a.attgenerated, nc.nspname, col.collname,
                    pg_get_expr(d.adbin, d.adrelid))::text
                FROM managed m JOIN pg_attribute a ON a.attrelid = m.oid
                LEFT JOIN pg_collation col ON col.oid = a.attcollation
                LEFT JOIN pg_namespace nc ON nc.oid = col.collnamespace
                LEFT JOIN pg_attrdef d ON d.adrelid = m.oid AND d.adnum = a.attnum
                WHERE a.attnum > 0 AND NOT a.attisdropped
                UNION ALL
                SELECT jsonb_build_array('constraint', m.relname, c.conname, c.convalidated,
                    pg_get_constraintdef(c.oid))::text
                FROM managed m JOIN pg_constraint c ON c.conrelid = m.oid
                UNION ALL
                SELECT jsonb_build_array('index', m.relname, i.indisvalid, i.indisready,
                    pg_get_indexdef(i.indexrelid))::text
                FROM managed m JOIN pg_index i ON i.indrelid = m.oid
            ) physical_catalog ORDER BY definition COLLATE "C"
        """.trimIndent()
}
