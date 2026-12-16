package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.Sha256
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.util.Properties

/** Kataloglesungen auf der Verbindung, die ein konkreter Upgrade-Plan verwendet. */
internal interface UpgradeCatalog : AutoCloseable {
    fun checkCatalog(target: Boolean)
    fun digest(): String
}

/** Verbindung und Schreibzugang der Upgrade-Transaktion. */
internal interface UpgradeInstallSession : UpgradeCatalog {
    var autoCommit: Boolean
    fun catalogTables(): Set<String>
    fun withExclusiveAccess(tables: List<String>, install: (UpgradeDdl) -> Unit)
    fun commit()
    fun rollback()
}

/** Führt die DDL auf dem Statement aus, das den exklusiven Zugang anfordert. */
internal fun interface UpgradeDdl {
    fun execute(ddl: String)
}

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
    ) = prepareWithCatalogs(
        directory, revision, plan,
        sourceCatalog = { JdbcUpgradeSession(sourceConnections(), plan) },
        targetCatalog = { JdbcUpgradeSession(targetConnections(), plan) },
    )

    internal fun prepareWithCatalogs(
        directory: Path,
        revision: String,
        plan: CatalogBoundUpgradePlan,
        sourceCatalog: () -> UpgradeCatalog,
        targetCatalog: () -> UpgradeCatalog,
    ) {
        require(revision.matches(Regex("[A-Za-z0-9._-]{1,128}"))) { "Ungültige Migrationsrevision" }
        val source = sourceCatalog().use {
            it.checkCatalog(target = false)
            it.digest()
        }
        val target = targetCatalog().use {
            it.checkCatalog(target = true)
            it.digest()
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

    internal fun installBound(directory: Path, plan: CatalogBoundUpgradePlan, connections: () -> Connection) =
        installWithSession(directory, plan) { JdbcUpgradeSession(connections(), plan) }

    internal fun installWithSession(
        directory: Path,
        plan: CatalogBoundUpgradePlan,
        openSession: () -> UpgradeInstallSession,
    ) {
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
        openSession().use { session ->
            require(session.autoCommit)
            session.autoCommit = false
            try {
                val lockedTables = (session.catalogTables() + plan.tables).sorted()
                session.withExclusiveAccess(lockedTables) { statement ->
                    session.checkCatalog(target = false)
                    check(source == session.digest()) { "Abweichender Ausgangskatalog: $revision" }
                    statement.execute(plan.ddl)
                    session.checkCatalog(target = true)
                    check(target == session.digest()) { "Abweichender Zielkatalog: $revision" }
                }
                session.commit()
            } catch (failure: Exception) {
                runCatching { session.rollback() }.exceptionOrNull()?.let(failure::addSuppressed)
                throw failure
            }
        }
    }

    private class JdbcUpgradeSession(
        private val connection: Connection,
        private val plan: CatalogBoundUpgradePlan,
    ) : UpgradeInstallSession {
        override var autoCommit: Boolean
            get() = connection.autoCommit
            set(value) { connection.autoCommit = value }

        override fun catalogTables(): Set<String> = plan.catalogTables(connection)

        override fun checkCatalog(target: Boolean) = plan.checkCatalog(connection, target)

        override fun digest(): String = RegistryTextUpgrade.catalogDigest(connection, plan.tables)

        override fun withExclusiveAccess(tables: List<String>, install: (UpgradeDdl) -> Unit) {
            val qualified = tables.joinToString { "public.$it" }
            connection.createStatement().use { statement ->
                statement.execute("SET LOCAL search_path TO public")
                statement.execute("LOCK TABLE $qualified IN ACCESS EXCLUSIVE MODE")
                install(UpgradeDdl { ddl -> statement.execute(ddl) })
            }
        }

        override fun commit() = connection.commit()

        override fun rollback() = connection.rollback()

        override fun close() = connection.close()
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
