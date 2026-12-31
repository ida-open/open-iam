package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.Connection

/**
 * Der Veröffentlichungsstand hat einen Schreiber. Die Sperre gilt vom Ermitteln der Eigentümer bis zum Commit.
 * Bindungen, Arbeit und Werkzeuge teilen den Schutz vor einem Altwechsel ohne bestimmbare Eigentümer.
 * Die gemeinsam genutzten Schlüssel entstammen [AdvisoryLockKeys] wie bei [PostgresModuleUseStore].
 */
object ModuleSchemaExclusion {
    private const val EXCLUSIVE = "pg_try_advisory_xact_lock"
    private const val SHARED = "pg_try_advisory_xact_lock_shared"

    /** Schützt eine Änderung an bestehenden Tabellen in der offenen Upgrade-Transaktion. */
    fun forTables(connection: Connection, tables: Collection<String>) {
        val affected = tables.toSet() - PostgresSchema.baseTableNames()
        if (affected.isEmpty()) return
        publication(connection)
        val database = JdbcRecordSql(connection)
        // PostgreSQL sucht eine nicht ausdrücklich eingeordnete temporäre Tabelle noch vor public.
        val shadowed = database.query(
            "SELECT 1 FROM (VALUES (?), (?)) AS proof(name) WHERE pg_catalog.to_regclass(name) " +
                "IS DISTINCT FROM pg_catalog.to_regclass('public.' || name)",
            listOf(ModuleOriginProof.TABLE, "blf_installation_replay_catalog"), RecordRows::next,
        )
        check(!shadowed) { "Abweichendes Schema für den Modulnachweis oder den Bestandskatalog" }
        val inventory = if (ModuleOriginProof.exists(database)) {
            database.execute("LOCK TABLE ${ModuleOriginProof.TABLE} IN ACCESS SHARE MODE NOWAIT", emptyList())
            ModuleOriginProof.read(database)
        } else null
        val artifacts = inventory?.let {
            check(it.tables.containsAll(affected)) { "Tabellen des Upgrades fehlen im Modulnachweis" }
            it.owners().filter { (_, table) -> table in affected }.mapTo(sortedSetOf()) { owner -> owner.first }
        }
        acquire(connection, artifacts)
    }

    /** Der Aufrufer kennt beide Seiten der Zuordnung oder migriert einen Altbestand ohne Unterlage. */
    @JvmName("before")
    internal fun before(connection: Connection, artifacts: Set<String>?) {
        publication(connection)
        acquire(connection, artifacts)
    }

    /** Beim Übernehmen gilt die sortierte Vereinigung der bisherigen und der eingelesenen Namen. */
    internal fun beforeAdoption(
        connection: Connection,
        declared: Set<String>,
        read: () -> PostgresModuleInventory?,
    ): PostgresModuleInventory? {
        publication(connection)
        val previous = read()
        acquire(connection, declared + previous?.artifactNames.orEmpty())
        return previous
    }

    /** Hält den Bestand bereits für die erste Kataloglesung bis zum Transaktionsende fest. */
    internal fun publication(connection: Connection) {
        check(!connection.autoCommit)
        check(connection.tryLock(EXCLUSIVE, AdvisoryLockKeys.modulePublication())) { "Bereitstellung belegt" }
    }

    private fun acquire(connection: Connection, artifacts: Set<String>?) {
        check(connection.tryLock(if (artifacts == null) EXCLUSIVE else SHARED, AdvisoryLockKeys.moduleSchema())) {
            "Modulbestand belegt"
        }
        for (name in artifacts.orEmpty().sorted()) {
            check(connection.tryLock(EXCLUSIVE, AdvisoryLockKeys.module(name))) { "Modul belegt: $name" }
        }
    }

    /** Die Ersteinrichtung erhält dieselben Transaktionssperren im erzeugten Skript. */
    internal fun script(artifacts: Set<String>?): String = buildString {
        fun attempt(function: String, key: Long) {
            appendLine("IF NOT $function('$key'::bigint) THEN RAISE EXCEPTION 'Modulbestand belegt'; END IF;")
        }
        appendLine("DO \$modules\$ BEGIN")
        attempt(EXCLUSIVE, AdvisoryLockKeys.modulePublication())
        attempt(if (artifacts == null) EXCLUSIVE else SHARED, AdvisoryLockKeys.moduleSchema())
        for (name in artifacts.orEmpty().sorted()) attempt(EXCLUSIVE, AdvisoryLockKeys.module(name))
        appendLine("END \$modules\$;")
    }
}
