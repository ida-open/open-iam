package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.Connection
import java.sql.SQLException

/** Bereitstellung des Bestandsnachweises in derselben Transaktion wie das DDL der Installation. */
object PostgresReplayCatalogSetup {
    /** Bereitstellungsanweisungen für eine neue Installation mit vollständiger Schemadeklaration. */
    fun newInstallation(inventory: PostgresReplayInventory): String = buildString {
        appendLine("LOCK TABLE blf_installation_replay_catalog IN ACCESS EXCLUSIVE MODE;")
        append(lockAndCheck(inventory))
        appendLine("INSERT INTO blf_installation_replay_catalog (singleton, manifest, digest)")
        appendLine("VALUES (TRUE, '${inventory.manifest}', '${inventory.digest}');")
    }

    /**
     * Übernimmt eine ältere Sicherung ohne Katalog. [backupManifest] stammt aus ihren Installationsunterlagen,
     * [migrationManifest] aus der zu übernehmenden Schemafassung. Die Verbindung gehört diesem Migrationsschritt.
     */
    fun adopt(connection: Connection, backupManifest: String, migrationManifest: String, catalogDdl: String) {
        val installed = PostgresReplayInventory.parse(backupManifest)
        if (PostgresReplayInventory.parse(migrationManifest).manifest != installed.manifest) invalidReplayCatalog()
        transaction(connection) {
            connection.createStatement().use { statement ->
                statement.execute(lockAndCheck(installed))
                statement.execute(catalogDdl)
                statement.execute(newInstallation(installed))
            }
        }
    }

    /**
     * Stellt bekannte Layouts unter Schreiberausschluss um. Das DDL und der Katalogwechsel teilen eine Transaktion.
     * [previous] und [target] gehören zu den unabhängig dokumentierten Ausgangs- und Zielständen der Migration.
     */
    fun migrate(
        connection: Connection, previous: PostgresReplayInventory, target: PostgresReplayInventory, ddl: String,
    ) {
        transaction(connection) {
            connection.createStatement().use { statement ->
                statement.execute("LOCK TABLE blf_installation_replay_catalog IN ACCESS EXCLUSIVE MODE")
                val installed = ReplayCatalogReader(JdbcRecordSql(connection)).inventory()
                if (installed.manifest != previous.manifest) invalidReplayCatalog()
                statement.execute(lockAndCheck(previous))
                statement.execute(ddl)
                val removed = (previous.objects.values + previous.relations.values).toSet() -
                    (target.objects.values + target.relations.values).toSet()
                for (table in removed) requireRetired(connection, table)
                statement.execute(lockAndCheck(target))
            }
            val update = "UPDATE blf_installation_replay_catalog SET manifest = ?, digest = ? WHERE singleton"
            connection.prepareStatement(update).use {
                it.setString(1, target.manifest)
                it.setString(2, target.digest)
                if (it.executeUpdate() != 1) invalidReplayCatalog()
            }
        }
    }

    private fun requireRetired(connection: Connection, table: String) {
        val point = connection.setSavepoint()
        try {
            connection.createStatement().use { it.execute("SELECT 1 FROM $table WHERE FALSE") }
            invalidReplayCatalog()
        } catch (failure: SQLException) {
            if (failure.sqlState != "42P01") throw failure
            connection.rollback(point)
            connection.releaseSavepoint(point)
        }
    }

    private fun transaction(connection: Connection, work: () -> Unit) {
        require(connection.autoCommit) { "Die Bereitstellung braucht eine eigene Verbindung" }
        connection.autoCommit = false
        try {
            work()
            connection.commit()
        } catch (failure: Exception) {
            runCatching { connection.rollback() }.exceptionOrNull()?.let(failure::addSuppressed)
            throw failure
        }
    }

    private fun lockAndCheck(inventory: PostgresReplayInventory): String = buildString {
        val tables = (inventory.objects.values + inventory.relations.values).sorted()
        if (tables.isNotEmpty()) appendLine("LOCK TABLE ${tables.joinToString()} IN ACCESS EXCLUSIVE MODE;")
        for (table in inventory.objects.values) {
            appendLine("SELECT tenant_id, id FROM $table WHERE FALSE;")
        }
        for (table in inventory.relations.values) {
            appendLine("SELECT tenant_id, source_id, target_id FROM $table WHERE FALSE;")
        }
    }
}
