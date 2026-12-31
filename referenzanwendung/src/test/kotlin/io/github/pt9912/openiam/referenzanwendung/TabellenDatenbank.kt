package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.lang.reflect.Proxy
import java.math.BigDecimal
import java.sql.Connection
import java.sql.ParameterMetaData
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.ResultSetMetaData
import java.sql.SQLException
import java.sql.Savepoint
import java.sql.Statement
import java.sql.Timestamp
import java.sql.Types
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID
import java.util.concurrent.Semaphore
import org.snakeyaml.engine.v2.api.Load
import org.snakeyaml.engine.v2.api.LoadSettings

private typealias Aufruf = (Array<out Any?>) -> Any?

/**
 * Tabellenbestand für die JDBC-Speicher der Komposition. Tabellen, Spalten, Schlüssel und Indizes stammen aus der
 * übergebenen Schemadatei. Transaktionen laufen nacheinander; ein Commit setzt den Bestand, ein Rollback verwirft ihn.
 * Primärschlüssel und Pflichtspalten gelten. Grenze: Fremdschlüssel, weitere eindeutige Indizes und Prüfbedingungen
 * wertet der Bestand nicht aus. Eine nicht unterstützte Anweisung ist ein Fehler, außer bei den Leseabfragen der
 * Audit-Kette: Sie erkennt der Bestand am Anfang ihres SQL und wertet den Rest nicht aus.
 */
internal class TabellenDatenbank(schema: ByteArray) {
    private val tables = readTables(schema)
    private var committed: Map<String, List<Zeile>> = tables.mapValues { emptyList() }
    private val turn = Semaphore(1)

    /** Festgeschriebene Zeilen der Tabelle. */
    fun rows(table: String): List<Zeile> = snapshot().getValue(table)

    /** Festgeschriebener Bestand aller Tabellen. */
    fun snapshot(): Map<String, List<Zeile>> {
        turn.acquire()
        return try { committed } finally { turn.release() }
    }

    fun open(): Connection = Sitzung().connection

    private inner class Sitzung {
        private var autoCommit = true
        private var state: Map<String, List<Zeile>>? = null

        val connection: Connection = jdbc(Connection::class.java, mapOf(
            "isValid" to { true },
            "getAutoCommit" to { autoCommit },
            "setAutoCommit" to { autoCommit = it.single() as Boolean },
            "setTransactionIsolation" to { },
            "prepareStatement" to { Anweisung(it.first() as String).statement },
            "createStatement" to { plainStatement() },
            "createArrayOf" to { args -> array((args[1] as Array<*>).clone()) },
            "setSavepoint" to { Marke(current()) },
            "releaseSavepoint" to { },
            "commit" to { finish { committed = it } },
            "rollback" to { args -> if (args.isEmpty()) finish { } else state = (args.single() as Marke).state },
            "close" to { finish { } },
        ))

        private fun array(values: Array<*>) = jdbc(java.sql.Array::class.java, mapOf("getArray" to { values }, "free" to { }))

        private fun current(): Map<String, List<Zeile>> = state ?: run {
            turn.acquire()
            committed.also { state = it }
        }

        private fun finish(apply: (Map<String, List<Zeile>>) -> Unit) {
            state?.let {
                apply(it)
                state = null
                turn.release()
            }
        }

        private fun run(sql: String, parameters: List<Any?>): Ergebnis {
            val result = SqlLauf(tables, current(), sql, parameters).execute()
            state = result.state
            if (autoCommit) finish { committed = it }
            return result
        }

        private fun plainStatement(): Statement = jdbc(Statement::class.java, mapOf(
            "executeQuery" to { resultSet(run(it.single() as String, emptyList())) },
            "execute" to { args -> check((args.single() as String).startsWith("SET TRANSACTION")).let { false } },
            "close" to { },
        ))

        private inner class Anweisung(private val sql: String) {
            private val values = sortedMapOf<Int, Any?>()
            private val batch = mutableListOf<List<Any?>>()
            private val setters: Map<String, Aufruf> = SETTERS.associateWith { { args -> bind(args, args[1]) } }
            val statement: PreparedStatement = jdbc(PreparedStatement::class.java, setters + mapOf(
                "setNull" to { bind(it, null) },
                "setArray" to { bind(it, ((it[1] as java.sql.Array).array as Array<*>).toList()) },
                "executeQuery" to { resultSet(run(sql, parameters())) },
                "executeUpdate" to { run(sql, parameters()).count },
                "execute" to { run(sql, parameters()).let { true } },
                "addBatch" to { batch += parameters() },
                "executeBatch" to { batch.map { run(sql, it).count }.toIntArray().also { batch.clear() } },
                "getParameterMetaData" to { PARAMETERS },
                "setFetchSize" to { },
                "setQueryTimeout" to { },
                "close" to { },
            ))

            private fun bind(args: Array<out Any?>, value: Any?) {
                values[args[0] as Int] = if (value is Timestamp) value.toInstant().atOffset(ZoneOffset.UTC) else value
            }

            private fun parameters(): List<Any?> = values.values.toList()
        }
    }

    private class Marke(val state: Map<String, List<Zeile>>) : Savepoint {
        override fun getSavepointId() = 1
        override fun getSavepointName() = "marke"
    }

    private fun resultSet(result: Ergebnis): ResultSet {
        var position = -1
        var wasNull = false
        fun value(column: Any?): Any? {
            val index = if (column is Int) column - 1 else result.columns.indexOfFirst { it.first == column }
            return result.rows[position][index].also { wasNull = it == null }
        }
        fun number(column: Any?): Number = value(column) as Number? ?: 0L
        return jdbc(ResultSet::class.java, mapOf(
            "next" to { ++position < result.rows.size },
            "wasNull" to { wasNull },
            "findColumn" to { args -> result.columns.indexOfFirst { it.first == args.single() } + 1 },
            "getMetaData" to { metadata(result.columns) },
            "getString" to { value(it.single())?.toString() },
            "getLong" to { number(it.single()).toLong() },
            "getInt" to { number(it.single()).toInt() },
            "getBoolean" to { value(it.single()) as Boolean? ?: false },
            "getBigDecimal" to { args -> value(args.single())?.let { BigDecimal(it.toString()) } },
            "getObject" to { value(it.first()) },
            "getTimestamp" to { args -> (value(args.first()) as OffsetDateTime?)?.let { Timestamp.from(it.toInstant()) } },
            "close" to { },
        ))
    }

    private fun metadata(columns: List<Pair<String, String>>): ResultSetMetaData {
        val name: Aufruf = { columns[it.single() as Int - 1].first }
        return jdbc(ResultSetMetaData::class.java, mapOf(
            "getColumnCount" to { columns.size },
            "getColumnName" to name,
            "getColumnLabel" to name,
            "getColumnTypeName" to { columns[it.single() as Int - 1].second },
            "getColumnType" to { if (columns[it.single() as Int - 1].second == "text") Types.VARCHAR else Types.OTHER },
            "getPrecision" to { 0 },
            "getScale" to { 0 },
        ))
    }

    private companion object {
        val SETTERS = setOf("setString", "setLong", "setInt", "setBoolean", "setObject", "setBigDecimal", "setTimestamp")
        val TYPES = mapOf("text" to "text", "biginteger" to "int8", "decimal" to "numeric", "boolean" to "bool",
            "date" to "date", "datetime" to "timestamptz", "uuid" to "uuid", "json" to "jsonb")

        val PARAMETERS: ParameterMetaData = jdbc(ParameterMetaData::class.java, mapOf(
            "getParameterTypeName" to { "text" },
            "getParameterType" to { Types.OTHER },
        ))

        /** Der JDBC-Vertrag [type] mit den genannten Methoden; der Aufruf einer anderen ist ein Fehler. */
        fun <T> jdbc(type: Class<T>, calls: Map<String, Aufruf>): T =
            type.cast(Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, args ->
                val call = calls[method.name] ?: error("Unerwarteter Aufruf ${type.simpleName}.${method.name}")
                call(args ?: emptyArray())
            })

        fun readTables(schema: ByteArray): Map<String, Tabelle> {
            val root = Load(LoadSettings.builder().build()).loadFromString(schema.decodeToString()) as Map<*, *>
            return (checkNotNull(root["tables"]) as Map<*, *>).entries.associate { (name, body) ->
                val declared = (body as Map<*, *>)["columns"] as Map<*, *>
                val columns = declared.entries.associate { (column, form) ->
                    column as String to TYPES.getValue((form as Map<*, *>)["type"] as String)
                }
                val required = declared.filterValues { (it as Map<*, *>)["required"] == true }.keys.map { it as String }.toSet()
                val indices = (body["indices"] as List<*>?).orEmpty().map { it as Map<*, *> }
                    .associate { it["name"] as String to names(it["columns"]) }
                name as String to Tabelle(name, columns, required, names(body["primary_key"]), indices)
            }
        }

        private fun names(value: Any?): List<String> = (value as List<*>).map { it as String }
    }
}

/** Bestand nach der Anweisung, Zahl der geschriebenen Zeilen und das Abfrageergebnis mit Namen und Typ je Spalte. */
internal class Ergebnis(
    val state: Map<String, List<Zeile>>,
    val count: Int = 0,
    val columns: List<Pair<String, String>> = emptyList(),
    val rows: List<List<Any?>> = emptyList(),
)

/** Führt eine Anweisung auf dem Bestand aus. */
internal class SqlLauf(
    private val tables: Map<String, Tabelle>,
    private val state: Map<String, List<Zeile>>,
    private val sql: String,
    private val parameters: List<Any?>,
) {
    private val words = SqlWorte(sql)

    fun execute(): Ergebnis = catalog() ?: auditTenantIds() ?: auditPage() ?: installationCheckpoints() ?: statement()

    private fun statement(): Ergebnis = connectionQuery() ?: when {
        words.take("SELECT") -> if (words.peek().startsWith("pg_advisory")) Ergebnis(state) else select()
        words.take("INSERT", "INTO") -> insert()
        words.take("UPDATE") -> update()
        words.take("DELETE", "FROM") -> delete()
        words.take("WITH", "affected", "AS", "MATERIALIZED", "(", "SELECT") ->
            if ("jsonb_exists(jobs, ?)" in sql) completeJob() else deleteAffected()
        words.take("WITH", "proposed", "AS") -> writeStands()
        else -> words.unsupported()
    }

    /** Beim Abschluss entfällt ein Eingang genau dann, wenn der letzte zugehörige Auftrag endet. */
    private fun completeJob(): Ergebnis {
        val table = tables.values.single { it.name.endsWith("_open_input_cause") }
        val remaining = rows(table).mapNotNull { row ->
            if (row["tenant_id"] != parameters[1] || row["jobs"] == null) return@mapNotNull row
            val jobs = (JsonReader.read(row.getValue("jobs") as String) as List<*>).map { it as String }
            if (parameters[2] !in jobs) return@mapNotNull row
            val rest = jobs - parameters[0]
            if (rest.isEmpty()) null else row + ("jobs" to CanonicalJson.write(rest))
        }
        return Ergebnis(replaced(table, remaining))
    }

    /** Die gemeinsame Schreibbedingung der berechneten Positionen in PostgresRecalculationStandWrites. */
    private fun writeStands(): Ergebnis {
        val table = tables.values.single { it.name.endsWith("_recalculation_stand") }
        val fields = listOf("tenant_id", "object_id", "package_id", "sequence")
        val key = fields.zip(parameters).toMap()
        val sequence = parameters[3] as Long
        val writes = (parameters[4] as List<*>).map { attribute ->
            stored(table, key + ("attribute_id" to attribute))
        }
        val (existing, rest) = rows(table).partition { row ->
            writes.any { next -> table.key.all { column -> row[column] == next[column] } }
        }
        if (existing.any { (it["sequence"] as Long) > sequence }) return Ergebnis(state)
        return Ergebnis(replaced(table, rest + writes), writes.size)
    }

    /** Katalogabfragen der Speicher nach Tabelle, Schlüssel, Index und Name der Schlüsselbedingung. */
    private fun catalog(): Ergebnis? {
        if (sql.startsWith("SELECT 1 FROM pg_catalog.unnest(ARRAY[")) return Ergebnis(state)
        if (sql.startsWith("SELECT to_regclass('")) {
            val present = sql.substringAfter("'").substringBefore("'") in tables
            return Ergebnis(state, columns = listOf("present" to "bool"), rows = listOf(listOf(present)))
        }
        val table = { tables.getValue(parameters.first() as String) }
        val schema = when (parameters.firstOrNull()) {
            "blf_installation_module", "blf_installation_module_lock" -> "pg_catalog."
            else -> ""
        }
        val names = when {
            sql.startsWith("SELECT conname FROM ${schema}pg_constraint") -> listOf("${table().name}_pkey")
            !sql.startsWith("SELECT a.attname FROM ${schema}pg_index") -> return null
            "i.indisprimary" in sql -> table().key
            else -> table().indices.getValue(parameters[1] as String)
        }
        return Ergebnis(state, columns = listOf("attname" to "text"), rows = names.map(::listOf))
    }

    /** Seite einer Audit-Kette hinter einem Ereignis; ohne Ereignis der Seite eine Zeile allein mit der Position. */
    private fun auditPage(): Ergebnis? {
        if (!sql.trimStart().startsWith("WITH requested AS")) return null
        val table = tables.getValue(checkNotNull(Regex("LEFT JOIN ([a-z_]+) ON audit_id").find(sql)).groupValues[1])
        val owner = if (table.name == "blf_audit") "tenant_id" else "installation_id"
        val (after, key, limit) = parameters
        val chain = rows(table).filter { "UNION ALL" in sql || it[owner] == key }
            .sortedWith(compareBy({ it["sequence"] as Long }, { it[owner] as String }))
        val cursor = chain.indexOfFirst { it["audit_id"] == after }
        val position = chain.getOrNull(cursor)?.get("sequence")
        val page = chain.drop(cursor + 1).take(limit as Int)
        return joined(listOf("cursor_sequence" to "int8"), listOf(position), table, page)
    }

    private fun auditTenantIds(): Ergebnis? {
        if (!sql.startsWith("WITH RECURSIVE events AS")) return null
        val heads = state.getValue("blf_audit_head").filter { it["audit_id"] != null }
        val ids = (heads + state.getValue("blf_audit") + state.getValue("blf_audit_checkpoint"))
            .map { it.getValue("tenant_id") as String }.distinct().sorted()
        return Ergebnis(state, columns = listOf("tenant_id" to "text"), rows = ids.map { listOf(it) })
    }

    /** Prüfpunkte der Installation mit ihrer Bindung; ohne Kopf oder Prüfpunkt eine Zeile ohne Prüfpunkt. */
    private fun installationCheckpoints(): Ergebnis? {
        if (!sql.startsWith("SELECT head.installation_id AS bound_id")) return null
        val head = state.getValue("blf_installation_audit_head").singleOrNull()
        val bound = listOf(head?.get("installation_id"), head?.get("root_hash"))
        val table = tables.getValue("blf_installation_audit_checkpoint")
        val found = if (bound == parameters) rows(table).sortedBy { it["sequence"] as Long } else emptyList()
        return joined(listOf("bound_id" to "text", "bound_root" to "text"), bound, table, found)
    }

    /** Die Werte [left] vor jeder Zeile von [table], ohne Zeile einmal mit leeren Spalten. */
    private fun joined(columns: List<Pair<String, String>>, left: List<Any?>, table: Tabelle, rows: List<Zeile>) =
        Ergebnis(state, columns = columns + table.columns.toList(),
            rows = rows.ifEmpty { listOf(emptyMap()) }.map { row -> left + table.columns.keys.map(row::get) })

    private fun table(): Tabelle = tables[words.next()] ?: words.unsupported()

    private fun select(): Ergebnis {
        // Die Auswahlliste steht vor dem Tabellennamen, der ihre Spalten bestimmt.
        val from = Regex("\\bFROM ([a-z0-9_]+)").find(sql)?.groupValues?.get(1)
        val table = tables[from] ?: words.unsupported()
        val expressions = SqlAusdruecke(words, table)
        val counted = words.take("count", "(", "*", ")")
        val selection = when {
            counted -> emptyList()
            words.take("*") -> table.columns.map { (name, type) -> Triple(name, type, Ausdruck(type) { it.row[name] }) }
            else -> words.list {
                val name = words.peek().substringAfterLast('.')
                val expression = expressions.operand()
                Triple(if (words.take("AS")) words.next() else name, expression.type ?: "text", expression)
            }
        }
        words.require("FROM", table.name)
        if (words.peek().length == 1 && words.peek()[0].isLetter()) words.next()
        val matching = filtered(table, expressions).second
        val ordered = ordered(matching, expressions)
        val limit = if (words.take("LIMIT")) expressions.operand().eval(Lage(emptyMap(), parameters)) as Number else null
        if (words.take("FOR")) {
            if (!words.take("UPDATE") && !words.take("SHARE")) words.unsupported()
            words.take("SKIP", "LOCKED")
        }
        words.end()
        val found = if (limit == null) ordered else ordered.take(limit.toInt())
        if (counted) return Ergebnis(state, columns = listOf("count" to "int8"), rows = listOf(listOf(found.size.toLong())))
        return Ergebnis(state, columns = selection.map { it.first to it.second },
            rows = found.map { row -> selection.map { it.third.eval(Lage(row, parameters)) } })
    }

    private fun filtered(table: Tabelle, expressions: SqlAusdruecke): Pair<List<Zeile>, List<Zeile>> {
        val condition = if (words.take("WHERE")) expressions.condition() else return emptyList<Zeile>() to rows(table)
        val (matching, others) = rows(table).partition { condition.eval(Lage(it, parameters)) == true }
        return others to matching
    }

    private fun ordered(rows: List<Zeile>, expressions: SqlAusdruecke): List<Zeile> {
        if (!words.take("ORDER", "BY")) return rows
        val order = words.list {
            val expression = expressions.operand()
            val descending = words.take("DESC").also { if (!it) words.take("ASC") }
            val nullsFirst = if (words.take("NULLS", "FIRST")) true else if (words.take("NULLS", "LAST")) false else descending
            Comparator<Zeile> { a, b ->
                val left = expression.eval(Lage(a, parameters))
                val right = expression.eval(Lage(b, parameters))
                when {
                    left == null && right == null -> 0
                    left == null -> if (nullsFirst) -1 else 1
                    right == null -> if (nullsFirst) 1 else -1
                    else -> compareSql(left, right) * if (descending) -1 else 1
                }
            }
        }
        return rows.sortedWith(order.reduce { first, second -> first.then(second) })
    }

    private fun insert(): Ergebnis {
        val table = table()
        val expressions = SqlAusdruecke(words, table)
        words.require("(")
        val columns = words.list { words.next() }
        words.require(")", "VALUES", "(")
        val values = words.list(expressions::operand).map { it.eval(Lage(emptyMap(), parameters)) }
        words.require(")")
        check(columns.size == values.size) { sql }
        val row = stored(table, table.columns.keys.associateWith { null } + columns.zip(values))
        val target = conflictTarget(table)
        val conflict = target.isNotEmpty()
        val key = target.ifEmpty { table.key }
        val existing = rows(table).firstOrNull { stored -> key.all { stored[it] == row[it] } }
        if (existing == null) {
            return Ergebnis(replaced(table, rows(table) + row), 1)
        }
        if (!conflict) throw SQLException("Schlüssel von ${table.name} ist belegt", "23505")
        if (words.take("DO", "NOTHING")) return Ergebnis(state).also { words.end() }
        words.require("DO", "UPDATE", "SET")
        val changed = assignments(table, expressions, Lage(existing, parameters, row))
        words.end()
        return Ergebnis(replaced(table, rows(table).map { if (it === existing) changed else it }), 1)
    }

    private fun conflictTarget(table: Tabelle): List<String> {
        if (!words.take("ON", "CONFLICT", "(")) return emptyList<String>().also { words.end() }
        val target = words.list { words.next() }
        words.require(")")
        val job = table.name.endsWith("_recalculation_job") && target.size == 6 &&
            target.all { it in table.columns } && words.at("DO", "NOTHING")
        check(job || target.toSet() == table.key.toSet()) { "Unbekanntes Konfliktziel: $sql" }
        return target
    }

    private fun assignments(table: Tabelle, expressions: SqlAusdruecke, state: Lage): Zeile {
        val changes = words.list {
            val column = words.next()
            words.require("=")
            column to expressions.operand().eval(state)
        }
        return stored(table, state.row + changes)
    }

    private fun update(): Ergebnis {
        val table = table()
        words.require("SET")
        val expressions = SqlAusdruecke(words, table)
        val changes = words.list {
            val column = words.next()
            words.require("=")
            column to expressions.operand()
        }
        val condition = if (words.take("WHERE")) expressions.condition() else words.unsupported()
        words.end()
        var count = 0
        val next = rows(table).map { row ->
            val state = Lage(row, parameters)
            if (condition.eval(state) != true) row else {
                count++
                stored(table, row + changes.map { (column, value) -> column to value.eval(state) })
            }
        }
        return Ergebnis(replaced(table, next), count)
    }

    private fun delete(): Ergebnis {
        val table = table()
        val (others, matching) = filtered(table, SqlAusdruecke(words, table))
        val returned = if (words.take("RETURNING")) words.list { words.next() } else emptyList()
        words.end()
        return Ergebnis(replaced(table, others), matching.size, returned.map { it to table.columns.getValue(it) },
            if (returned.isEmpty()) emptyList() else matching.map { row -> returned.map(row::get) })
    }

    /** Gesperrte Auswahl mit anschließendem `DELETE` derselben Zeilen über den vollständigen Primärschlüssel. */
    private fun deleteAffected(): Ergebnis {
        val selected = words.list { words.next() }
        words.require("FROM")
        val table = table()
        val expressions = SqlAusdruecke(words, table)
        val (others, matching) = filtered(table, expressions)
        ordered(matching, expressions)
        words.require("FOR", "UPDATE", ")", "DELETE", "FROM", table.name, "AS")
        val alias = words.next()
        words.require("USING", "affected", "WHERE")
        val joined = buildSet {
            do {
                val column = words.next().removePrefix("$alias.")
                words.require("=", "affected.$column")
                add(column)
            } while (words.take("AND"))
        }
        words.end()
        check(joined == table.key.toSet() && selected.containsAll(joined)) { "Verknüpfung ohne vollen Schlüssel: $sql" }
        return Ergebnis(replaced(table, others), matching.size)
    }

    private fun rows(table: Tabelle) = state.getValue(table.name)
    private fun replaced(table: Tabelle, rows: List<Zeile>) = state + (table.name to rows)

    private fun stored(table: Tabelle, row: Zeile): Zeile {
        val converted = row.mapValues { (column, value) ->
            value?.let { convert(table.columns[column] ?: error("Unbekannte Spalte $column: $sql"), it) }
        }
        table.required.firstOrNull { converted[it] == null }?.let { throw SQLException("${table.name}.$it fehlt", "23502") }
        return converted
    }

    private fun convert(type: String, value: Any): Any = when (type) {
        "int8" -> (value as Number).toLong()
        "timestamptz" -> value as? OffsetDateTime ?: Instant.parse(value as String).atOffset(ZoneOffset.UTC)
        "uuid" -> value as? UUID ?: UUID.fromString(value as String)
        "bool" -> value as Boolean
        "text", "jsonb" -> value as String
        else -> value
    }

    private fun connectionQuery(): Ergebnis? = when {
        // Der Tresor bestätigt in dieser Testdatenbank die Referenz auf eine schon gebundene Form.
        sql == "SELECT blf_vault.add_ref(?, ?, ?, ?)" ->
            Ergebnis(state, columns = listOf("add_ref" to "bool"), rows = listOf(listOf(true)))
        sql == "SELECT setting FROM pg_settings WHERE name = 'statement_timeout'" ->
            Ergebnis(state, columns = listOf("setting" to "int8"), rows = listOf(listOf(0L)))
        sql == "SELECT set_config('statement_timeout', ?, true)" -> Ergebnis(state)
        sql == "SELECT pg_try_advisory_lock_shared(?)" || sql == "SELECT pg_try_advisory_xact_lock_shared(?)" ->
            Ergebnis(state, columns = listOf("locked" to "bool"), rows = listOf(listOf(true)))
        sql == "SELECT pg_advisory_unlock_shared(?)" ->
            Ergebnis(state, columns = listOf("pg_advisory_unlock_shared" to "bool"), rows = listOf(listOf(true)))
        else -> null
    }
}
