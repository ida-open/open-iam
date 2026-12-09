package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import java.sql.Connection
import java.sql.SQLException
import java.util.concurrent.TimeUnit

/** Der Savepoint hält SQL-Abbruch und lokales Statement-Limit im Lesegang der Policy. */
internal class PostgresPolicyBudget(private val connection: Connection, timeoutMillis: Long) {
    private val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMillis)
    private var previous = 0L
    private var configured = 0L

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

    fun beforeRead() {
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
}
