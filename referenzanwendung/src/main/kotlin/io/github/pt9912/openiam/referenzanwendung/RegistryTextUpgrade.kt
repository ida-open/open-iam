package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.persistence.postgresql.ModuleSchemaExclusion
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCatalogDigest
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
        val (revision, source, target) = readBinding(directory, plan)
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

    internal data class BoundCatalogs(val revision: String, val sourceCatalog: String, val targetCatalog: String)

    internal fun readBinding(directory: Path, plan: CatalogBoundUpgradePlan): BoundCatalogs {
        val manifest = Properties()
        Files.newBufferedReader(directory.resolve("upgrade.properties")).use(manifest::load)
        fun required(key: String) = requireNotNull(manifest.getProperty(key)?.takeIf(String::isNotBlank)) { key }
        val revision = required("revision")
        require(required("source.schema") == plan.sourceDigest) { "Abweichende Ausgangsdatei: $revision" }
        require(required("target.schema") == plan.targetDigest) { "Abweichende Zieldatei: $revision" }
        require(required("ddl") == plan.ddlDigest && required("report") == plan.reportDigest) {
            "Abweichendes Upgrade-Skript oder Generatorbericht: $revision"
        }
        return BoundCatalogs(revision, required("source.catalog"), required("target.catalog"))
    }

    private class JdbcUpgradeSession(
        private val connection: Connection,
        private val plan: CatalogBoundUpgradePlan,
    ) : UpgradeInstallSession {
        override var autoCommit: Boolean
            get() = connection.autoCommit
            set(value) { connection.autoCommit = value }

        override fun catalogTables(): Set<String> {
            connection.createStatement().use { it.execute("SET LOCAL search_path TO public") }
            return plan.catalogTables(connection)
        }

        override fun checkCatalog(target: Boolean) = plan.checkCatalog(connection, target)

        override fun digest(): String = RegistryTextUpgrade.catalogDigest(connection, plan.tables)

        override fun withExclusiveAccess(tables: List<String>, install: (UpgradeDdl) -> Unit) {
            ModuleSchemaExclusion.forTables(connection, plan.tables)
            val qualified = tables.joinToString { "public.$it" }
            connection.createStatement().use { statement ->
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
    fun catalogDigest(connection: Connection, tables: Collection<String>): String =
        PostgresCatalogDigest.read(connection, tables)
}
