package io.github.pt9912.openiam.blf.persistence.postgresql

import java.sql.Connection
import java.time.Duration
import java.time.Instant

/**
 * Eine Formtabelle der Werte des Zielschemas: [name] ist die `pfv_`, [objects] die Tabelle ihres Fremdschlüssels,
 * [generatedDdl] legt allein [name] mit Fremdschlüssel und Index an.
 */
data class ValueFormTable(val name: String, val objects: String, val generatedDdl: String) {
    init {
        require(NAME.matches(name) && OBJECTS.matches(objects)) { "Ungültige Formtabelle der Werte" }
    }

    private companion object {
        val NAME = Regex("pfv_[0-9a-f]{16}")
        val OBJECTS = Regex("obj_[a-z][a-z0-9_]*")
    }
}

/**
 * Ausgang des Laufs: [installed] nennt die angelegten Tabellen, [deferred] die, deren `pfm_` oder Objekttabelle dem
 * Bestand fehlt. Beide sind leer, wenn jede Formtabelle der Werte schon bestand.
 */
data class ValueFormUpgradeResult(val installed: List<String>, val deferred: List<String>)

/** Übernahme des Bestands in die Formtabellen der Werte bei angehaltener Anwendung (SPEC-256 Nr. 9 f)). */
object PostgresValueFormUpgrade {
    /**
     * Legt fehlende [tables] mit vorhandenen Quelltabellen an und füllt sie in derselben Transaktion.
     * Findet die erste Kataloglesung unter der Veröffentlichungssperre alle [tables], entfällt die Bestandsprüfung.
     * Sonst führen laufende Prozesse, offene `ObjectChanged.v2` oder Widersprüche zum Abbruch vor jeder Änderung.
     * Die `IllegalStateException` nennt Art und Zahl, keine Werte. [retention] ist die Aufbewahrungsfrist der
     * Ereignisse (SPEC-418), [now] der Prüfzeitpunkt. Mit `READ COMMITTED` sieht die Prüfung nach der Tabellensperre
     * jeden abgewarteten Commit. [connection] gehört dem Aufrufer und beginnt im Auto-Commit-Modus.
     */
    fun install(
        connection: Connection, tables: List<ValueFormTable>, retention: Duration, now: Instant,
    ): ValueFormUpgradeResult {
        require(connection.autoCommit)
        require(tables.isNotEmpty()) { "Keine Formtabelle der Werte" }
        require(retention >= Duration.ofDays(1)) { "Aufbewahrungsfrist unter einem Tag" }
        connection.transactionIsolation = Connection.TRANSACTION_READ_COMMITTED
        connection.autoCommit = false
        try {
            val result = ValueFormUpgradeRun(connection).run(tables, now.minus(retention))
            connection.commit()
            return result
        } catch (failure: Exception) {
            runCatching { connection.rollback() }.exceptionOrNull()?.let(failure::addSuppressed)
            throw failure
        }
    }
}

/** Ein Lauf in der offenen Transaktion von [connection]. */
private class ValueFormUpgradeRun(private val connection: Connection) {
    private val database = JdbcRecordSql(connection)

    fun run(tables: List<ValueFormTable>, sentUntil: Instant): ValueFormUpgradeResult {
        database.execute("SET LOCAL search_path TO public", emptyList())
        ModuleSchemaExclusion.publication(connection)
        val before = PostgresCatalogDigest.tables(connection)
        val missing = tables.filter { it.name !in before }.sortedBy { it.name }
        if (missing.isEmpty()) return ValueFormUpgradeResult(emptyList(), emptyList())
        val sources = missing.flatMap { listOf(it.objects, "${it.objects}_history", it.forms, it.name) }
        PublicModuleTables.requireSame(connection, sources + listOf(INSTANCES, EXPECTED, "blf_outbox"))
        ModuleSchemaExclusion.forTables(connection, missing.map { it.objects }.filter { it in before })
        check(connection.tryLock("pg_try_advisory_xact_lock", AdvisoryLockKeys.valueFormUpgrade())) {
            "Übernahme der Wertformen belegt"
        }
        val qualified = before.sorted().joinToString { "public.${identifier(it)}" }
        database.execute("LOCK TABLE $qualified IN ACCESS EXCLUSIVE MODE", emptyList())
        val stock = PostgresCatalogDigest.tables(connection)
        requireIdle(stock, sentUntil)
        val (ready, deferred) = missing.partition { it.objects in stock && it.forms in stock }
        deferred.filter { "${it.objects}_history" in stock }.forEach(::requireNoForms)
        val attributes = ready.associateWith(::attributeId)
        ready.forEach { install(it, attributes[it], sources) }
        if (ready.isNotEmpty()) {
            ModuleOriginProof.extend(connection) { ready.fold(it) { known, table -> known.withForms(table.objects, table.name) } }
        }
        return ValueFormUpgradeResult(ready.map { it.name }, deferred.map { it.name })
    }

    /** Ohne das Prozessmodul fehlen dessen Tabellen; dann läuft keine Instanz, und kein Ereignis ist dort vermerkt. */
    private fun requireIdle(stock: Set<String>, sentUntil: Instant) {
        val running = if (INSTANCES in stock) count("SELECT count(*) FROM $INSTANCES WHERE status = 'RUNNING'") else 0
        val processed = if (EXPECTED in stock) {
            " AND NOT EXISTS (SELECT 1 FROM $EXPECTED e WHERE e.tenant_id = o.tenant_id AND e.event_id = o.event_id)"
        } else ""
        val limit = sentUntil.postgresTimestamp()
        val open = count(OPEN_EVENTS + processed, limit.utcMicros, limit.submicroNanos)
        check(running == 0L && open == 0L) {
            "Übernahme abgebrochen, der Bestand ist unverändert: $running laufende Prozessinstanzen (RUNNING), " +
                "$open offene Ereignisse (ObjectChanged.v2)"
        }
    }

    /** Eine Form in der Historie belegt, dass das Attribut schon stabil war, seine `pfm_` also fehlt. */
    private fun requireNoForms(table: ValueFormTable) {
        val attribute = historyKey(table) ?: return
        val sql = "SELECT count(*) FROM ${table.objects}_history WHERE state ->> ? ~ ?"
        val found = count(sql, attribute, STABLE_FORM)
        check(found == 0L) {
            "Übernahme abgebrochen, der Bestand ist unverändert: $found Formen in der Historie ohne die Formtabelle " +
                "${table.forms} oder die Tabelle ${table.objects}"
        }
    }

    private fun attributeId(table: ValueFormTable): String? = historyKey(table) ?: run {
        val rows = count("SELECT count(*) FROM ${table.forms}")
        check(rows == 0L) {
            "Übernahme abgebrochen, der Bestand ist unverändert: $rows Formen in ${table.forms} ohne ihr Attribut in " +
                "${table.objects}_history"
        }
        null
    }

    /** Der Name der Tabelle entsteht aus der `attributeId` wie deklariert; die Historie führt sie als Schlüssel. */
    private fun historyKey(table: ValueFormTable): String? {
        val typeId = table.objects.removePrefix("obj_")
        val sql = "SELECT DISTINCT jsonb_object_keys(state) FROM ${table.objects}_history"
        return database.query(sql, emptyList()) { rows ->
            buildList { while (rows.next()) add(checkNotNull(rows.text(1))) }
        }.singleOrNull { RegisteredTableNames.valueForms(typeId, it) == table.name }
    }

    /** Ohne [attributeId] führt der Bestand keinen Wert des Attributs; die Tabelle bleibt leer. */
    private fun install(table: ValueFormTable, attributeId: String?, sources: List<String>) {
        ProvisioningScript.execute(connection, table.generatedDdl)
        PublicModuleTables.requireSame(connection, PublicModuleTables.proof + sources)
        check(table.name in PostgresCatalogDigest.tables(connection)) { "Das DDL legte ${table.name} nicht an." }
        if (attributeId == null) return
        val into = "INSERT INTO ${table.name} (tenant_id, id, value_form, key_id, form)"
        val column = RegisteredTableNames.column(attributeId)
        database.update("$into SELECT f.tenant_id, f.id, o.$column, f.key_id, f.form FROM ${table.forms} f " +
            "JOIN ${table.objects} o ON o.tenant_id = f.tenant_id AND o.id = f.id WHERE o.$column ~ ?",
            listOf(STABLE_FORM))
        database.update("$into SELECT h.tenant_id, h.id, h.state ->> ?, " +
            "split_part(h.state ->> ?, '.', 2), h.state ->> ? FROM ${table.objects}_history h " +
            "JOIN ${table.objects} o ON o.tenant_id = h.tenant_id AND o.id = h.id " +
            "WHERE h.version < o.version AND h.state ->> ? ~ ? " +
            "ON CONFLICT (tenant_id, id, value_form, key_id) DO NOTHING",
            List(4) { attributeId } + STABLE_FORM)
    }

    private fun count(sql: String, vararg parameters: Any): Long = database.query(sql, parameters.toList()) { rows ->
        check(rows.next())
        checkNotNull(rows.integer(1))
    }

    private val ValueFormTable.forms: String get() = "pfm_${name.removePrefix("pfv_")}"

    private companion object {
        const val INSTANCES = "blf_process_instance"
        const val EXPECTED = "blf_expected_event"

        /** `D1.<keyId>.<mac>` (SPEC-237 Nr. 3); jeder andere Text bleibt außen vor (SPEC-241 Nr. 1). */
        const val STABLE_FORM = "^D1[.][A-Za-z0-9_-]{1,64}[.][A-Za-z0-9_-]{43}$"

        /**
         * Nach dem Versand ist `type` leer; eine solche Zeile zählt mit. Ein versandtes Ereignis endet mit der
         * Aufbewahrungsfrist (SPEC-402 Nr. 3 c)); die Parameter sind der letzte abgelaufene Versandzeitpunkt.
         */
        const val OPEN_EVENTS = "SELECT count(*) FROM blf_outbox o " +
            "WHERE (o.type IS NULL OR o.type = 'ObjectChanged.v2') AND o.handled_at IS NULL " +
            "AND (o.sent_at IS NULL OR (o.sent_at, COALESCE(o.sent_at_submicro, 0)) > (?, ?))"
    }
}
