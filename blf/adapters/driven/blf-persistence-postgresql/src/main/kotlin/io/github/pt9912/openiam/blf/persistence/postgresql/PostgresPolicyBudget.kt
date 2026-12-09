package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.CallableStatement
import java.sql.Connection
import java.sql.DatabaseMetaData
import java.sql.PreparedStatement
import java.sql.SQLException
import java.sql.Statement
import java.util.concurrent.TimeUnit

/** Der Savepoint hält SQL-Abbruch und lokales Statement-Limit im Lesegang der Policy. */
internal class PostgresPolicyBudget(private val connection: Connection, timeoutMillis: Long) {
    private val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMillis)
    private var previous = 0L
    private var configured = 0L

    val statements: Connection = proxy(Connection::class.java) { method, arguments ->
        if (method.name in STATEMENT_FACTORIES) beforeRead()
        when (val result = invoke(connection, method, arguments)) {
            is CallableStatement -> statement(CallableStatement::class.java, result)
            is PreparedStatement -> statement(PreparedStatement::class.java, result)
            is Statement -> statement(Statement::class.java, result)
            is DatabaseMetaData -> proxy(DatabaseMetaData::class.java) { query, parameters ->
                beforeRead()
                invoke(result, query, parameters)
            }
            else -> result
        }
    }

    private fun <T : Statement> statement(type: Class<T>, handle: T): T = proxy(type) { method, arguments ->
        if (method.name.startsWith("execute") || method.name in STATEMENT_READS) beforeRead()
        invoke(handle, method, arguments)
    }

    private fun <T> proxy(type: Class<T>, operation: (Method, Array<out Any?>) -> Any?): T =
        type.cast(Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, arguments ->
            operation(method, arguments ?: emptyArray())
        })

    private fun invoke(target: Any, method: Method, arguments: Array<out Any?>): Any? = try {
        method.invoke(target, *arguments)
    } catch (failure: InvocationTargetException) {
        throw failure.targetException
    }

    fun <T> read(work: () -> T): T {
        val savepoint = connection.setSavepoint()
        try {
            previous = configuredTimeout()
            configured = previous
            beforeRead()
            val result = work()
            restoreTimeout()
            connection.releaseSavepoint(savepoint)
            return result
        } catch (failure: Exception) {
            try {
                connection.rollback(savepoint)
                connection.releaseSavepoint(savepoint)
            } catch (recovery: SQLException) {
                failure.addSuppressed(recovery)
                throw failure
            }
            if (failure is SQLException && failure.sqlState == "57014") {
                throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            }
            throw failure
        }
    }

    private fun beforeRead() {
        val remaining = deadline - System.nanoTime()
        if (remaining <= 0L) throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
        val millis = TimeUnit.NANOSECONDS.toMillis(remaining).coerceAtLeast(1L)
        val effective = if (previous == 0L) millis else minOf(previous, millis)
        if (effective != configured) setTimeout(effective)
    }

    private fun restoreTimeout() {
        if (configured != previous) setTimeout(previous)
    }

    private fun configuredTimeout(): Long = connection.createStatement().use { statement ->
        statement.executeQuery("SELECT setting FROM pg_settings WHERE name = 'statement_timeout'").use { rows ->
            check(rows.next())
            rows.getLong(1)
        }
    }

    private fun setTimeout(millis: Long) {
        connection.prepareStatement("SELECT set_config('statement_timeout', ?, true)").use { statement ->
            statement.setString(1, millis.toString())
            statement.executeQuery().close()
        }
        configured = millis
    }
    private companion object {
        val STATEMENT_FACTORIES = setOf("createStatement", "prepareStatement", "prepareCall", "getMetaData")
        val STATEMENT_READS = setOf("getMoreResults", "getMetaData", "getParameterMetaData")
    }
}
