package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.sql.Connection

/** Der unabhängig gebundene physische Katalog und die neutrale Schemadatei einer Seite des Upgrades. */
data class StandCauseUpgradeCatalog(val tables: Set<String>, val schemaDigest: String, val catalogDigest: String)

/** Der gebundene Auftrag des externen Einrichters (SPEC-256 Nr. 2 b)). */
data class StandCauseUpgradeBinding(
    val revision: String,
    val source: StandCauseUpgradeCatalog,
    val target: StandCauseUpgradeCatalog,
    val extension: StandCauseUpgradeCatalog,
    val ddlDigest: String,
    val snapshotDigest: String,
    val layoutManifest: String,
) {
    internal fun completion(): String = CanonicalJson.write(listOf(
        revision, source.schemaDigest, source.catalogDigest, target.schemaDigest, target.catalogDigest,
        extension.schemaDigest, extension.catalogDigest, ddlDigest, snapshotDigest, Sha256.hex(layoutManifest),
    ))
}

/** Externer DDL- und Abschlussweg in der Transaktion der Bestandskennzeichnung (SPEC-402 Nr. 7 j)). */
object PostgresStandCauseUpgrade {
    /**
     * Prüft den gebundenen Ausgangskatalog und installiert das neutrale DDL bei altem Schema. Liefert die Zahl
     * neu kennzeichnender Mandanten, beim gebundenen Abschluss 0. Ein Ziellayout ohne passenden Abschlussbeleg
     * ist kein ausgeführtes Upgrade.
     * Der Aufrufer hält das Wartungsfenster.
     */
    fun install(
        tx: Transaction, binding: StandCauseUpgradeBinding, generatedDdl: String, snapshotTypes: Set<String>,
        setup: () -> Int,
    ): Int {
        if (!prepare(tx, binding, generatedDdl, snapshotTypes)) return 0
        val result = setup()
        complete(tx, binding)
        return result
    }

    private fun prepare(
        tx: Transaction, binding: StandCauseUpgradeBinding, generatedDdl: String, snapshotTypes: Set<String>,
    ): Boolean {
        if (tx.scope != TransactionScope.Installation) throw ScopeViolation()
        require(Sha256.hex(generatedDdl) == binding.ddlDigest) { "DDL weicht vom gebundenen Upgrade ab" }
        val expected = PostgresReplayInventory.parse(binding.layoutManifest)
        require(expected.objects.keys.containsAll(snapshotTypes)) {
            "Installationsinventur ist für den Snapshot unvollständig"
        }
        val connection = tx.jdbc(null)
        val database = JdbcRecordSql(connection)
        database.execute("SET LOCAL search_path TO public", emptyList())
        database.execute("SELECT pg_advisory_xact_lock(?)", listOf(AdvisoryLockKeys.standCauseUpgrade()))
        val tables = PostgresCatalogDigest.tables(connection)
        if (COMPLETION in tables) {
            requireCompletion(database, binding)
            checkExtension(connection, binding.extension, tables)
            return false
        }
        check(tables == binding.source.tables) { "Abweichende Ausgangstabellen" }
        val qualified = tables.sorted().joinToString { "public.${identifier(it)}" }
        database.execute("LOCK TABLE $qualified IN ACCESS EXCLUSIVE MODE", emptyList())
        checkCatalog(connection, binding.source)
        val installed = ReplayCatalogReader(database).inventory()
        check(installed.manifest == expected.manifest) { "Abweichende installierte Objekt- und Relationsinventur" }
        connection.createStatement().use { it.execute(generatedDdl) }
        checkCatalog(connection, binding.target)
        return true
    }

    /** Hält den Abschluss derselben Einrichtung im selben Commit und prüft erneut den Zielkatalog. */
    private fun complete(tx: Transaction, binding: StandCauseUpgradeBinding) {
        if (tx.scope != TransactionScope.Installation) throw ScopeViolation()
        val connection = tx.jdbc(null)
        checkCatalog(connection, binding.target)
        checkExtension(connection, binding.extension, binding.target.tables)
        JdbcRecordSql(connection).update(
            "INSERT INTO $COMPLETION (singleton, binding) VALUES (TRUE, ?)", listOf(binding.completion()),
        )
    }

    private fun requireCompletion(database: RecordSql, binding: StandCauseUpgradeBinding) {
        database.query("SELECT binding FROM $COMPLETION WHERE singleton", emptyList()) { rows ->
            check(rows.next() && rows.text(1) == binding.completion() && !rows.next()) {
                "Ziellayout ohne passenden Abschlussbeleg; die Einrichtung ist nicht anwendbar"
            }
        }
    }

    private fun checkCatalog(connection: Connection, expected: StandCauseUpgradeCatalog) {
        check(PostgresCatalogDigest.tables(connection) == expected.tables &&
            PostgresCatalogDigest.read(connection, expected.tables) == expected.catalogDigest) {
            "Abweichender physischer Katalog"
        }
    }

    private fun checkExtension(connection: Connection, extension: StandCauseUpgradeCatalog, tables: Set<String>) {
        check(tables.containsAll(extension.tables) &&
            PostgresCatalogDigest.read(connection, extension.tables) == extension.catalogDigest) {
            "Abweichender physischer Katalog der Urheberträger"
        }
    }

    private const val COMPLETION = "blf_installation_stand_cause_upgrade"
}
