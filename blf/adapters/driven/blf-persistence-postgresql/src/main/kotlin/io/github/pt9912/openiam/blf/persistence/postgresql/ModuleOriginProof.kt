package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.Sha256
import java.sql.Connection

/**
 * Nachweis der Herkunft der Modultabellen in der Datenhaltung (SPEC-256 Nr. 1). Eine Zeile führt die Zuordnung und die
 * Prüfsumme des Bestandskatalogs, mit dem sie bereitgestellt wurde. Geschrieben wird sie allein in der Transaktion
 * einer Bereitstellung; Start und Austragen lesen sie.
 */
internal object ModuleOriginProof {
    const val TABLE = "blf_installation_module_origin"

    /**
     * Der geltende Nachweis oder `null`, wenn keiner eingerichtet ist. Eine zweite Zeile, eine falsche Prüfsumme, eine
     * nicht kanonische Zuordnung und ein anderer Stand des Bestandskatalogs sind eine Ausnahme.
     */
    fun read(database: RecordSql): PostgresModuleInventory? {
        val (manifest, recorded, digest) = row(database) ?: return null
        val stand = ReplayCatalogReader(database).inventory().digest
        check(recorded == stand) { "Nachweis der Modultabellen gehört zu einem anderen Stand" }
        check(digest == digest(manifest, stand)) { "Nachweis der Modultabellen ist verändert" }
        return PostgresModuleInventory.parse(manifest)
    }

    /** Zuordnung, Stand und Prüfsumme der einen Zeile; `null` ohne Zeile, auch wenn der Bestandskatalog fehlt. */
    private fun row(database: RecordSql): Triple<String, String, String>? =
        database.query("SELECT manifest, stand, digest FROM $TABLE", emptyList()) { rows ->
            if (!rows.next()) return@query null
            val row = Triple(checkNotNull(rows.text(1)), checkNotNull(rows.text(2)), checkNotNull(rows.text(3)))
            check(!rows.next()) { "Nachweis der Modultabellen ist mehrdeutig" }
            row
        }

    fun exists(database: RecordSql): Boolean =
        database.query("SELECT 1 FROM pg_catalog.pg_class WHERE oid = pg_catalog.to_regclass(?)",
            listOf(TABLE), RecordRows::next)

    /**
     * Anweisungen, die [modules] nach dem DDL derselben Transaktion prüfen und als Nachweis eintragen. Tabellen mit
     * einem Präfix des Frameworks (SPEC-256 Nr. 5) in public und alle weiteren sichtbaren Tabellen mit
     * einem solchen Präfix stehen im Adaptergrundschema oder in [modules]. Fehlt eine Zuordnung oder
     * eine genannte Tabelle, bricht die Transaktion mit den Namen der betroffenen Tabellen ab.
     */
    fun publication(replay: PostgresReplayInventory, modules: PostgresModuleInventory): String {
        require(modules.matches(replay)) { "Modultabellen und Bestandskatalog führen verschiedene Typen oder Relationen" }
        val known = (modules.tables + PostgresSchema.baseTableNames()).joinToString { "'$it'" }
        val stand = replay.digest
        return buildString {
            appendLine("LOCK TABLE ${(modules.tables + TABLE).joinToString()} IN ACCESS EXCLUSIVE MODE;")
            appendLine("DO \$origin\$ DECLARE unassigned text; BEGIN")
            appendLine("SELECT string_agg(c.relname, ', ' ORDER BY c.relname) " +
                "INTO unassigned FROM pg_catalog.pg_class c")
            appendLine("WHERE c.relkind IN ('r', 'p')")
            appendLine("AND (c.relnamespace = pg_catalog.to_regnamespace('public')")
            appendLine("OR pg_catalog.pg_table_is_visible(c.oid))")
            appendLine("AND c.relname ~ '^(obj|rel|pfm|pfv|blf|iam|ext)_' AND c.relname <> ALL (ARRAY[$known]);")
            appendLine("IF unassigned IS NOT NULL THEN")
            appendLine("RAISE EXCEPTION 'Modultabellen ohne Zuordnung: %', unassigned; END IF; END \$origin\$;")
            appendLine("DELETE FROM $TABLE;")
            appendLine("INSERT INTO $TABLE (singleton, manifest, stand, digest)")
            appendLine("VALUES (TRUE, '${modules.manifest}', '$stand', '${digest(modules.manifest, stand)}');")
        }
    }

    /**
     * Schreibt einen bestehenden Nachweis nach dem DDL der offenen Transaktion fort. Ohne Nachweis bleibt es dabei;
     * einen ersten Nachweis richtet allein die Übernahme ein. [change] ergänzt allein Tabellen eines Artefakts, das der
     * Nachweis nennt. Liefert, ob ein Nachweis besteht.
     */
    fun extend(connection: Connection, change: (PostgresModuleInventory) -> PostgresModuleInventory): Boolean {
        val database = JdbcRecordSql(connection)
        val previous = (if (exists(database)) read(database) else null) ?: return false
        write(connection, database, change(previous))
        return true
    }

    /** [extend] um die Ressourcentabellen [tables] des Artefakts [artifact]. */
    fun extendResources(connection: Connection, artifact: String, tables: Set<String>): Boolean =
        extend(connection) { it.withResources(artifact, tables) }

    /** Trägt [target] zum geltenden Bestandskatalog ein; [previous] ist die bis dahin geltende oder `null`. */
    fun publish(connection: Connection, previous: PostgresModuleInventory?, target: PostgresModuleInventory) {
        val database = JdbcRecordSql(connection)
        val added = target.owners() - previous?.owners().orEmpty()
        val registered = if (added.isEmpty()) null else registeredArtifacts(connection, database)
        write(connection, database, target)
        requireKeptOwners(database, previous, target, registered)
    }

    private fun write(connection: Connection, database: RecordSql, modules: PostgresModuleInventory) {
        PublicModuleTables.requireSame(connection, modules.tables)
        val replay = ReplayCatalogReader(database).inventory()
        connection.createStatement().use { it.execute(publication(replay, modules)) }
    }

    /**
     * Eine bestehende Tabelle behält ihre Artefakte. Eine neu zugeordnete Tabelle mit Zeilen verlangt, dass ihr Artefakt
     * im Modulverzeichnis steht; sonst fielen Daten einem ausgetragenen Modul zu. Ohne geltende Zuordnung ist jede neu.
     * Ein Bestand, der noch kein Verzeichnis führt, hat kein ausgetragenes Modul.
     */
    private fun requireKeptOwners(
        database: RecordSql, previous: PostgresModuleInventory?, target: PostgresModuleInventory,
        registered: Set<String>?,
    ) {
        val installed = previous?.owners().orEmpty()
        val lost = (installed - target.owners()).filter { (_, table) -> table in target.tables }
        check(lost.isEmpty()) { "Bestehende Modultabellen verlören ihr Artefakt: ${names(lost)}" }
        val added = target.owners() - installed
        if (registered == null) return
        val stray = added.filter { (artifact, table) -> artifact !in registered && occupied(database, table) }
        check(stray.isEmpty()) { "Belegte Tabellen fielen einem nicht eingetragenen Modul zu: ${names(stray)}" }
    }

    private fun names(owners: Collection<Pair<String, String>>): String =
        owners.map { (artifact, table) -> "$table ($artifact)" }.sorted().joinToString()

    /**
     * Hält den gemeinsamen Schlüssel vor der Tabellensperre der Veröffentlichung bis zum Transaktionsende. Die
     * Transaktion gehört dem Bereitstellungsschritt auf seiner Verbindung, und er erhält die `SQLException` des Servers.
     */
    private fun registeredArtifacts(connection: Connection, database: RecordSql): Set<String>? {
        val sql = "SELECT 1 FROM pg_catalog.pg_class WHERE oid = pg_catalog.to_regclass(?)"
        if (!database.query(sql, listOf("public.${ManifestTables.DIRECTORY}"), RecordRows::next)) return null
        val directory = PostgresInstallationManifestStore(javaClass.classLoader, emptyList())
        val tx = JdbcTransaction(TransactionScope.Installation, connection)
        try {
            return directory.read(tx).readComplete().artifactNames
        } catch (failure: TransactionFailed) {
            throw failure.cause ?: failure
        } finally {
            tx.closed = true
        }
    }

    private fun occupied(database: RecordSql, table: String): Boolean =
        database.query("SELECT 1 FROM public.${identifier(table)} LIMIT 1", emptyList(), RecordRows::next)

    private fun digest(manifest: String, stand: String): String = Sha256.hex("$stand\n$manifest")
}
