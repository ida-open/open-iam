package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.Connection
import java.sql.SQLException

/**
 * Bereitstellung des Bestandsnachweises in derselben Transaktion wie das DDL der Installation. Ein übergebenes DDL, das
 * diese Transaktion beendet, bricht den Aufruf mit `IllegalStateException` ab ([ProvisioningScript]).
 */
object PostgresReplayCatalogSetup {
    /** Ausschluss der vorgesehenen Artefakte vor dem ersten DDL, in der Transaktion von [newInstallation]. */
    fun beforeInstallation(modules: PostgresModuleInventory?): String =
        ModuleSchemaExclusion.script(modules?.artifactNames, modules?.tables.orEmpty())

    /**
     * Bereitstellungsanweisungen für eine neue Installation mit vollständiger Schemadeklaration. Mit [modules] entsteht
     * dazu der Nachweis der Modultabellen; ohne ihn bleibt jedes Modul eingetragen (SPEC-256 Nr. 1).
     */
    fun newInstallation(
        inventory: PostgresReplayInventory, modules: PostgresModuleInventory? = null,
    ): String = buildString {
        append(ModuleSchemaExclusion.script(modules?.artifactNames, inventory.tables + modules?.tables.orEmpty()))
        appendLine("LOCK TABLE blf_installation_replay_catalog IN ACCESS EXCLUSIVE MODE;")
        append(lockAndCheck(inventory))
        appendLine("INSERT INTO blf_installation_replay_catalog (singleton, manifest, digest)")
        appendLine("VALUES (TRUE, '${inventory.manifest}', '${inventory.digest}');")
        if (modules != null) append(ModuleOriginProof.publication(inventory, modules))
    }

    /**
     * Übernimmt eine ältere Sicherung ohne Katalog. [backupManifest] stammt aus ihren Installationsunterlagen,
     * [migrationManifest] aus der zu übernehmenden Schemafassung. Die Verbindung gehört diesem Migrationsschritt.
     */
    fun adopt(connection: Connection, backupManifest: String, migrationManifest: String, catalogDdl: String) {
        val installed = PostgresReplayInventory.parse(backupManifest)
        if (PostgresReplayInventory.parse(migrationManifest).manifest != installed.manifest) invalidReplayCatalog()
        transaction(connection) {
            ModuleSchemaExclusion.before(connection, null, installed.tables)
            connection.createStatement().use { statement ->
                statement.execute(lockAndCheck(installed))
                ProvisioningScript.execute(connection, catalogDdl)
                statement.execute(newInstallation(installed))
            }
        }
    }

    /**
     * Richtet den Nachweis der Modultabellen für einen Bestand mit eingerichtetem Bestandskatalog ein.
     * [backupManifest] stammt aus den Unterlagen des installierten Stands, [migrationManifest] aus der zu übernehmenden
     * Zuordnung. [originDdl] legt allein die Tabelle des Nachweises an und läuft, wenn sie fehlt. Ein noch gültiger
     * Nachweis gibt seine Zuordnungen weiter; einen ungültigen ersetzt die Übernahme.
     */
    fun adoptModules(connection: Connection, backupManifest: String, migrationManifest: String, originDdl: String) {
        val installed = PostgresModuleInventory.parse(backupManifest)
        check(PostgresModuleInventory.parse(migrationManifest).manifest == installed.manifest) {
            "Zuordnung der Modultabellen weicht vom Inventar des installierten Stands ab"
        }
        transaction(connection) {
            val database = JdbcRecordSql(connection)
            val previous = ModuleSchemaExclusion.beforeAdoption(connection, installed) {
                if (ModuleOriginProof.exists(database)) {
                    val table = ModuleOriginProof.TABLE
                    database.execute("LOCK TABLE $table IN ACCESS SHARE MODE NOWAIT", emptyList())
                    validProof(database)
                } else null
            }
            if (!ModuleOriginProof.exists(database)) ProvisioningScript.execute(connection, originDdl)
            PublicModuleTables.requireSame(connection, PublicModuleTables.proof + installed.tables)
            ModuleOriginProof.publish(connection, previous, installed)
        }
    }

    /** Ein ungültiger Nachweis zählt nicht; ein Lesefehler der Datenbank bricht die Übernahme ab. */
    private fun validProof(database: RecordSql): PostgresModuleInventory? = try {
        ModuleOriginProof.read(database)
    } catch (_: IllegalStateException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    /**
     * Führt das [ddl] einer Migration aus, die allein Modultabellen ändert, und schreibt einen bestehenden Nachweis in
     * derselben Transaktion fort. Der Bestandskatalog bleibt. Liefert, ob ein Nachweis besteht; einen fehlenden legt der
     * Aufruf nicht an.
     */
    fun migrateModules(connection: Connection, modules: PostgresModuleMigration, ddl: String): Boolean {
        var proven = false
        transaction(connection) {
            val database = JdbcRecordSql(connection)
            val tables = modules.previous.tables + modules.target.tables
            val artifacts = modules.previous.artifactNames + modules.target.artifactNames
            ModuleSchemaExclusion.before(connection, artifacts, tables)
            val previous = installedModules(database, modules)
            ProvisioningScript.execute(connection, ddl)
            PublicModuleTables.requireSame(connection, PublicModuleTables.proof + tables)
            if (previous != null) ModuleOriginProof.publish(connection, previous, modules.target)
            proven = previous != null
        }
        return proven
    }

    /** Der geltende Nachweis, sofern [modules] von ihm ausgeht; `null`, wenn keiner eingerichtet ist. */
    private fun installedModules(database: RecordSql, modules: PostgresModuleMigration?): PostgresModuleInventory? {
        if (!ModuleOriginProof.exists(database)) return null
        database.execute("LOCK TABLE ${ModuleOriginProof.TABLE} IN ACCESS EXCLUSIVE MODE", emptyList())
        val installed = ModuleOriginProof.read(database) ?: return null
        check(installed.manifest == modules?.previous?.manifest) {
            "Die Migration nennt nicht die nachgewiesene Zuordnung der Modultabellen"
        }
        return installed
    }

    /**
     * Stellt bekannte Layouts unter Schreiberausschluss um. Das DDL und der Katalogwechsel teilen eine Transaktion.
     * [previous] und [target] gehören zu den unabhängig dokumentierten Ausgangs- und Zielständen der Migration.
     * Besteht ein Nachweis der Modultabellen, nennt [modules] seine Zuordnung und die des Ziels; er wird in derselben
     * Transaktion fortgeschrieben.
     */
    fun migrate(
        connection: Connection, previous: PostgresReplayInventory, target: PostgresReplayInventory, ddl: String,
        modules: PostgresModuleMigration? = null,
    ) {
        transaction(connection) {
            val affected = modules?.let { it.previous.artifactNames + it.target.artifactNames }
            val tables = previous.tables + target.tables +
                modules?.previous?.tables.orEmpty() + modules?.target?.tables.orEmpty()
            ModuleSchemaExclusion.before(connection, affected, tables)
            val proven = installedModules(JdbcRecordSql(connection), modules)
            connection.createStatement().use { statement ->
                statement.execute("LOCK TABLE blf_installation_replay_catalog IN ACCESS EXCLUSIVE MODE")
                val installed = ReplayCatalogReader(JdbcRecordSql(connection)).inventory()
                if (installed.manifest != previous.manifest) invalidReplayCatalog()
                statement.execute(lockAndCheck(previous))
                ProvisioningScript.execute(connection, ddl)
                PublicModuleTables.requireSame(connection, PublicModuleTables.proof + tables)
                val removed = previous.tables - target.tables
                for (table in removed) requireRetired(connection, table)
                statement.execute(lockAndCheck(target))
            }
            val update = "UPDATE blf_installation_replay_catalog SET manifest = ?, digest = ? WHERE singleton"
            connection.prepareStatement(update).use {
                it.setString(1, target.manifest)
                it.setString(2, target.digest)
                if (it.executeUpdate() != 1) invalidReplayCatalog()
            }
            if (proven != null) ModuleOriginProof.publish(connection, proven, checkNotNull(modules).target)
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

    private val PostgresReplayInventory.tables get() = objects.values.toSet() + relations.values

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
