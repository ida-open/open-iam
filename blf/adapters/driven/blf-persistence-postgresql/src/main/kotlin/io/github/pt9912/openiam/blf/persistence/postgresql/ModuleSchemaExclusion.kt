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
        if (affected.isNotEmpty()) publication(connection)
        PublicModuleTables.requireSame(connection, tables)
        if (affected.isEmpty()) return
        val database = JdbcRecordSql(connection)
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

    /** Die Prozessaktivierung prüft ihre Quellen und Ziele vor der Sperre ihrer Tabellen. */
    @JvmName("before")
    internal fun beforeProcessActivation(connection: Connection, artifacts: Set<String>) {
        before(connection, artifacts, setOf(
            "blf_rule_package_state", "blf_rule_package_lifecycle", "blf_rule_package_receipt",
            "blf_process_instance", "blf_process_abort", "blf_process_effective",
        ))
    }

    /** Der Aufrufer kennt beide Seiten der Zuordnung oder migriert einen Altbestand ohne Unterlage. */
    internal fun before(connection: Connection, artifacts: Set<String>?, tables: Collection<String>) {
        publication(connection)
        PublicModuleTables.requireSame(connection, tables)
        acquire(connection, artifacts)
    }

    /** Beim Übernehmen gilt die sortierte Vereinigung der bisherigen und der eingelesenen Namen. */
    internal fun beforeAdoption(
        connection: Connection,
        declared: PostgresModuleInventory,
        read: () -> PostgresModuleInventory?,
    ): PostgresModuleInventory? {
        publication(connection)
        val previous = read()
        PublicModuleTables.requireSame(connection, declared.tables + previous?.tables.orEmpty())
        acquire(connection, declared.artifactNames + previous?.artifactNames.orEmpty())
        return previous
    }

    /** Hält den Bestand bereits für die erste Kataloglesung bis zum Transaktionsende fest. */
    internal fun publication(connection: Connection) {
        check(!connection.autoCommit)
        check(connection.tryLock(EXCLUSIVE, AdvisoryLockKeys.modulePublication())) { "Bereitstellung belegt" }
        PublicModuleTables.requireSame(connection, PublicModuleTables.proof)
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
    internal fun script(artifacts: Set<String>?, tables: Collection<String>): String = buildString {
        fun attempt(function: String, key: Long) {
            appendLine("IF NOT $function('$key'::bigint) THEN RAISE EXCEPTION 'Modulbestand belegt'; END IF;")
        }
        appendLine("DO \$modules\$ BEGIN")
        attempt(EXCLUSIVE, AdvisoryLockKeys.modulePublication())
        attempt(if (artifacts == null) EXCLUSIVE else SHARED, AdvisoryLockKeys.moduleSchema())
        for (name in artifacts.orEmpty().sorted()) attempt(EXCLUSIVE, AdvisoryLockKeys.module(name))
        val sources = if (artifacts == null) setOf("blf_installation_replay_catalog") else PublicModuleTables.proof
        appendLine(PublicModuleTables.guard(sources + tables))
        appendLine("END \$modules\$;")
    }
}

/**
 * Dieselben Namen bezeichnen in den Anweisungen und in public dieselben Tabellen. Auch bei einer fehlenden
 * Tabelle darf keine fremde einspringen. PostgreSQL sucht implizit zuerst im temporären Schema.
 */
internal object PublicModuleTables {
    val proof = setOf(ModuleOriginProof.TABLE, "blf_installation_replay_catalog") + ManifestTables.reserved
    private const val ERROR = "Abweichendes Schema für eine Tabelle der Modulinstallation"

    fun requireSame(connection: Connection, tables: Collection<String>) {
        if (tables.isEmpty()) return
        check(!JdbcRecordSql(connection).query(shadowed(tables), emptyList(), RecordRows::next)) { ERROR }
    }

    fun guard(tables: Collection<String>): String =
        "IF EXISTS (${shadowed(tables)}) THEN RAISE EXCEPTION '$ERROR'; END IF;"

    private fun shadowed(tables: Collection<String>): String {
        val names = tables.toSortedSet().joinToString { "'${identifier(it)}'" }
        return "SELECT 1 FROM pg_catalog.unnest(ARRAY[$names]) AS candidate(name) " +
            "WHERE pg_catalog.to_regclass(name) IS DISTINCT FROM pg_catalog.to_regclass('public.' || name)"
    }
}
