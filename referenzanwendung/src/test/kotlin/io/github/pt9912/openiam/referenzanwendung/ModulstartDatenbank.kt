package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.archive.postgresql.startProbeArchive
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryLookupKeys
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Statement
import java.sql.Types
import javax.sql.rowset.RowSetMetaDataImpl
import javax.sql.rowset.RowSetProvider

/** Eine Installation mit der Verzeichnistabelle für die JDBC-Probe der Starttransaktion. */
internal class ModulstartDatenbank {
    private val startThread = Thread.currentThread()
    @Volatile
    var bindingValid = true
    var startThreadBindingValid = true
    var directoryMissing = false
    var confirmations = 0
    var protections = 0
    val artifacts = mutableSetOf<String>()
    val layoutTables = mutableMapOf<String, Boolean>()

    /** Zeilen des Bestandskatalogs und des Nachweises der Modultabellen je Tabelle; leer ohne Bereitstellung. */
    val installed = mutableMapOf<String, List<String>>()

    fun open(onClose: () -> Unit = {}): Connection {
        val pending = mutableSetOf<String>()
        var autoCommit = true
        var binding = false
        return jdbc(Connection::class.java) { method, args ->
            when (method) {
                "isValid" -> if (binding) confirmBinding() else true
                "getAutoCommit" -> autoCommit
                "setAutoCommit" -> { autoCommit = args.single() as Boolean }
                "setTransactionIsolation" -> check(args.single() == Connection.TRANSACTION_READ_COMMITTED)
                "prepareStatement" -> {
                    val sql = args.single() as String
                    if (sql == "SELECT pg_try_advisory_lock_shared(?)") binding = true
                    statement(sql, pending)
                }
                "createStatement" -> layoutStatement()
                "commit" -> {
                    artifacts.addAll(pending)
                    pending.clear()
                }
                "rollback" -> pending.clear()
                "close" -> onClose()
                else -> error("Unerwarteter JDBC-Aufruf beim Start: $method")
            }
        }
    }

    private fun confirmBinding(): Boolean {
        if (Thread.currentThread() === startThread) confirmations++
        return bindingValid && (Thread.currentThread() !== startThread || startThreadBindingValid)
    }

    private fun statement(sql: String, pending: MutableSet<String>): PreparedStatement {
        var parameter: Any? = null
        return jdbc(PreparedStatement::class.java) { method, args ->
            when (method) {
                "setString", "setLong", "setInt" -> {
                    check(args.first() == 1)
                    parameter = args.last()
                }
                "executeQuery" -> query(sql, parameter, pending)
                "execute" -> {
                    check(sql in setOf("SELECT pg_advisory_xact_lock(?)", "SELECT pg_advisory_xact_lock_shared(?)") && parameter is Long)
                    true
                }
                "executeUpdate" -> {
                    check(sql == "INSERT INTO $TABLE (module_name) VALUES (?) ON CONFLICT (module_name) DO NOTHING")
                    val artifact = parameter as String
                    if (artifact !in artifacts && pending.add(artifact)) 1 else 0
                }
                "close" -> Unit
                else -> error("Unerwarteter Aufruf der Startanweisung: $method")
            }
        }
    }

    private fun query(sql: String, parameter: Any?, pending: Set<String>): ResultSet = when {
        sql.startsWith("SELECT 1 FROM pg_catalog.unnest(ARRAY[") -> result("shadowed")
        sql == "SELECT pg_try_advisory_lock_shared(?)" -> result("bound", "1")
        sql == "SELECT pg_try_advisory_xact_lock_shared(?)" -> {
            if (Thread.currentThread() === startThread) protections++
            result("protected", "1")
        }
        sql == "SELECT sequence, audit_id, event_hash, installation_id, root_hash " +
            "FROM blf_installation_audit_head WHERE singleton = TRUE" -> row(null)
        sql == "SELECT manifest, digest FROM $REPLAY WHERE singleton" -> row(installed[REPLAY])
        sql == "SELECT manifest, stand, digest FROM $ORIGIN" -> row(installed[ORIGIN])
        sql.startsWith("SELECT ") && sql.endsWith(" FROM blf_tenant ORDER BY convert_to(tenant_id, 'UTF8')") ->
            result("tenant_id")
        else -> metadataQuery(sql, parameter, pending)
    }

    private fun metadataQuery(sql: String, parameter: Any?, pending: Set<String>): ResultSet = when {
        sql.startsWith("SELECT a.attname FROM pg_index") && parameter == ARCHIVE -> primaryKey(parameter)
        sql.startsWith("SELECT a.attname FROM pg_catalog.pg_index") -> primaryKey(parameter)
        sql.startsWith("SELECT conname FROM pg_catalog.pg_constraint") && parameter == TABLE ->
            result("conname", "blf_installation_module_pkey")
        else -> moduleQuery(sql, parameter, pending)
    }

    private fun moduleQuery(sql: String, parameter: Any?, pending: Set<String>): ResultSet = when {
        sql == "SELECT * FROM $ARCHIVE WHERE FALSE" -> result("state_key")
        sql == "SELECT * FROM $ARCHIVE WHERE TRUE AND state_key = ?" -> result("state_key")
        sql == "SELECT * FROM $LOCK WHERE FALSE" -> result("lock_key")
        sql == "SELECT * FROM $LOCK WHERE TRUE AND lock_key = ?" -> result("lock_key")
        sql == "SELECT * FROM $TABLE WHERE FALSE" -> result("module_name")
        sql == "SELECT * FROM $TABLE WHERE TRUE AND module_name = ?" ->
            result("module_name", (parameter as String).takeIf { it in (artifacts + pending) })
        sql == "SELECT count(*) FROM $TABLE WHERE TRUE" -> count(artifacts + pending)
        sql == "SELECT * FROM $TABLE WHERE TRUE ORDER BY module_name ASC NULLS LAST LIMIT ?" ->
            result("module_name", (artifacts + pending).sorted())
        else -> error("Unerwartete Startabfrage: $sql")
    }

    private fun primaryKey(table: Any?): ResultSet = when (table) {
        ARCHIVE -> result("attname", "state_key")
        LOCK -> result("attname", "lock_key")
        TABLE -> if (directoryMissing) result("attname") else result("attname", "module_name")
        else -> error("Unerwartete Primärschlüsselabfrage: $table")
    }

    private fun layoutStatement(): Statement = jdbc(Statement::class.java) { method, args ->
        when (method) {
            "executeQuery" -> {
                val sql = args.single() as String
                val table = layoutTables.keys.single { sql == "SELECT 1 FROM public.$it LIMIT 1" }
                result("presence", "1".takeIf { layoutTables.getValue(table) })
            }
            "close" -> Unit
            else -> error("Unerwartete Layoutabfrage: $method")
        }
    }

    private fun result(column: String, value: String? = null): ResultSet = result(column, listOfNotNull(value))

    private fun result(column: String, values: List<String>): ResultSet =
        RowSetProvider.newFactory().createCachedRowSet().apply {
            setMetaData(RowSetMetaDataImpl().apply {
                columnCount = 1
                setColumnName(1, column)
                setColumnType(1, Types.VARCHAR)
                setColumnTypeName(1, "text")
            })
            for (value in values.asReversed()) {
                moveToInsertRow()
                updateString(1, value)
                insertRow()
                moveToCurrentRow()
            }
            beforeFirst()
        }

    /** Eine Zeile mit den Textspalten [values] oder keine. */
    private fun row(values: List<String>?): ResultSet =
        RowSetProvider.newFactory().createCachedRowSet().apply {
            val width = values?.size ?: 1
            setMetaData(RowSetMetaDataImpl().apply {
                columnCount = width
                for (index in 1..width) setColumnType(index, Types.VARCHAR)
            })
            if (values != null) {
                moveToInsertRow()
                values.forEachIndexed { index, value -> updateString(index + 1, value) }
                insertRow()
                moveToCurrentRow()
            }
            beforeFirst()
        }

    private fun count(names: Set<String>): ResultSet =
        RowSetProvider.newFactory().createCachedRowSet().apply {
            setMetaData(RowSetMetaDataImpl().apply {
                columnCount = 1
                setColumnName(1, "count")
                setColumnType(1, Types.BIGINT)
                setColumnTypeName(1, "int8")
            })
            moveToInsertRow()
            updateLong(1, names.size.toLong())
            insertRow()
            moveToCurrentRow()
            beforeFirst()
        }

    private fun <T> jdbc(type: Class<T>, call: (String, Array<out Any?>) -> Any?): T =
        type.cast(Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, args ->
            call(method.name, args ?: emptyArray())
        })

    companion object {
        val lookupKeys get() = MemoryLookupKeys(null)
        fun archive() = startProbeArchive()
        val registry = TypeRegistry.register("referenzanwendung", listOf(SchemaAbleitungTestTypes))
        const val REPLAY = "blf_installation_replay_catalog"
        const val ORIGIN = "blf_installation_module_origin"
        private const val ARCHIVE = "blf_installation_archive_state"
        private const val TABLE = "blf_installation_module"
        private const val LOCK = "blf_installation_module_lock"
    }
}
