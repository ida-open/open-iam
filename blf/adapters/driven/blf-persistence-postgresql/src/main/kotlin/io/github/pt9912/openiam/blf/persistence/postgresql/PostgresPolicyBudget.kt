package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TransactionFailed
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.sql.CallableStatement
import java.sql.Connection
import java.sql.DatabaseMetaData
import java.sql.PreparedStatement
import java.sql.SQLException
import java.sql.Savepoint
import java.sql.Statement
import java.util.concurrent.TimeUnit

/**
 * Der Savepoint hält SQL-Abbruch und lokales Statement-Limit im Lesegang der Policy. Scheitert das Zurückrollen, behält
 * ein Fehler der Datenhaltung oder ein `TransactionFailed` des Lesegangs den Vorrang; nach jeder anderen Ausnahme endet
 * er mit dem eingestuften Fehler des Zurückrollens.
 */
internal class PostgresPolicyBudget(
    private val connection: Connection,
    timeoutMillis: Long,
    private val checkStatement: (Method, Array<out Any?>) -> Unit = { _, _ -> },
) {
    private val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMillis)
    private var previous = 0L
    private var configured = 0L

    val statements: Connection = proxy(Connection::class.java) { method, arguments ->
        checkStatement(method, arguments)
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
        checkStatement(method, arguments)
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
        var reading = false
        try {
            previous = configuredTimeout()
            configured = previous
            beforeRead()
            reading = true
            val result = work()
            reading = false
            restoreTimeout()
            connection.releaseSavepoint(savepoint)
            return result
        } catch (failure: Exception) {
            recover(savepoint, failure)
            if (failure is SQLException && isPolicyReadFailure(failure, reading)) {
                throw BlfException(ErrorCode.POLICY_UNAVAILABLE)
            }
            throw failure
        }
    }

    private fun recover(savepoint: Savepoint, failure: Exception) {
        try {
            connection.rollback(savepoint)
            connection.releaseSavepoint(savepoint)
        } catch (recovery: SQLException) {
            if (failure is SQLException || failure is TransactionFailed) {
                failure.addSuppressed(recovery)
                throw failure
            }
            recovery.addSuppressed(failure)
            throw PostgresUnitOfWork.classify(recovery)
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

    companion object {
        /** Abbruchsignale der Verbindung und Transaktion bleiben beim Transaktionsträger. */
        fun isPolicyReadFailure(failure: SQLException, reading: Boolean): Boolean {
            val state = failure.sqlState ?: return false
            if (state == "57014") return true
            return reading && state.take(2) !in TRANSACTION_STATES &&
                PostgresUnitOfWork.classify(failure).kind != TransactionFailed.Kind.CONFLICT
        }

        private val TRANSACTION_STATES = setOf("08", "25", "2D", "3B", "40", "57")
        private val STATEMENT_FACTORIES = setOf("createStatement", "prepareStatement", "prepareCall", "getMetaData")
        private val STATEMENT_READS = setOf("getMoreResults", "getMetaData", "getParameterMetaData")
    }
}
