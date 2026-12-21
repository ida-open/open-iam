package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.archive.postgresql.startProbeArchive
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.testing.memory.MemoryLookupKeys
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Types
import javax.sql.rowset.RowSetMetaDataImpl
import javax.sql.rowset.RowSetProvider

/** Eine Installation mit der Verzeichnistabelle für die JDBC-Probe der Starttransaktion. */
internal class ModulstartDatenbank {
    val artifacts = mutableSetOf<String>()

    fun open(onClose: () -> Unit = {}): Connection {
        val pending = mutableSetOf<String>()
        var autoCommit = true
        return jdbc(Connection::class.java) { method, args ->
            when (method) {
                "isValid" -> true
                "getAutoCommit" -> autoCommit
                "setAutoCommit" -> { autoCommit = args.single() as Boolean }
                "setTransactionIsolation" -> check(args.single() == Connection.TRANSACTION_READ_COMMITTED)
                "prepareStatement" -> statement(args.single() as String, pending)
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

    private fun statement(sql: String, pending: MutableSet<String>): PreparedStatement {
        var parameter: Any? = null
        return jdbc(PreparedStatement::class.java) { method, args ->
            when (method) {
                "setString", "setLong" -> {
                    check(args.first() == 1)
                    parameter = args.last()
                }
                "executeQuery" -> query(sql, parameter)
                "execute" -> {
                    check(sql == "SELECT pg_advisory_xact_lock(?)" && parameter is Long)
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

    private fun query(sql: String, parameter: Any?): ResultSet = when {
        sql.startsWith("SELECT ") && sql.endsWith(" FROM blf_tenant ORDER BY convert_to(tenant_id, 'UTF8')") ->
            result("tenant_id")
        sql.startsWith("SELECT a.attname FROM pg_index") && parameter == TABLE ->
            result("attname", "module_name")
        sql.startsWith("SELECT conname FROM pg_constraint") && parameter == TABLE ->
            result("conname", "blf_installation_module_pkey")
        sql == "SELECT * FROM $TABLE WHERE FALSE" -> result("module_name")
        else -> error("Unerwartete Startabfrage: $sql")
    }

    private fun result(column: String, value: String? = null): ResultSet =
        RowSetProvider.newFactory().createCachedRowSet().apply {
            setMetaData(RowSetMetaDataImpl().apply {
                columnCount = 1
                setColumnName(1, column)
                setColumnType(1, Types.VARCHAR)
                setColumnTypeName(1, "text")
            })
            if (value != null) {
                moveToInsertRow()
                updateString(1, value)
                insertRow()
                moveToCurrentRow()
            }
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
        private const val TABLE = "blf_installation_module"
    }
}
