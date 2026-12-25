package io.github.pt9912.openiam.referenzanwendung

import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertTrue

/**
 * Hält nach [armed] die erste Anweisung an, die [match] nach ihrer Ausführung trifft, mit [afterCommit] das Ende ihrer
 * Transaktion. [match] erhält den Text, die Sperrart des Rechtezählers derselben Transaktion (`null` ohne Sperre) und
 * die gebundenen Werte. [conflicts] sammelt die Abbrüche, die PostgreSQL wegen Verklemmung oder Serialisierung meldet.
 */
internal class Sperrhalt(
    private val match: (sql: String, mode: String?, values: List<Any?>) -> Boolean,
    private val afterCommit: Boolean = false,
) {
    val conflicts = CopyOnWriteArrayList<String>()
    private val reached = CountDownLatch(1)
    private val release = CountDownLatch(1)

    @Volatile
    private var armed = false

    @Volatile
    var haltedMode: String? = null
        private set

    fun armed() = apply { armed = true }

    fun await() = assertTrue(reached.await(LIMIT, TimeUnit.SECONDS), "Der Haltepunkt wird nicht erreicht")

    fun resume() = release.countDown()

    private fun halt() {
        reached.countDown()
        check(release.await(LIMIT, TimeUnit.SECONDS)) { "Der Haltepunkt wird nicht freigegeben" }
    }

    fun observe(connection: Connection): Connection = Observed(connection)

    private inner class Observed(private val target: Connection) : Connection by target {
        private var mode: String? = null
        private var haltAtCommit = false

        override fun prepareStatement(sql: String): PreparedStatement = Statement(target.prepareStatement(sql), sql)

        override fun commit() {
            target.commit()
            mode = null
            if (haltAtCommit) {
                haltAtCommit = false
                halt()
            }
        }

        override fun rollback() {
            mode = null
            haltAtCommit = false
            target.rollback()
        }

        fun executed(sql: String, values: List<Any?>) {
            RIGHTS.find(sql)?.let { mode = it.groupValues[1] }
            if (!armed || !match(sql, mode, values)) return
            armed = false
            haltedMode = mode
            if (afterCommit) haltAtCommit = true else halt()
        }

        private inner class Statement(
            private val statement: PreparedStatement,
            private val sql: String,
        ) : PreparedStatement by statement {
            private val values = sortedMapOf<Int, Any?>()

            override fun setString(index: Int, value: String?) {
                values[index] = value
                statement.setString(index, value)
            }

            override fun setObject(index: Int, value: Any?) {
                values[index] = value
                statement.setObject(index, value)
            }

            override fun executeQuery(): ResultSet = ran { statement.executeQuery() }

            override fun execute(): Boolean = ran { statement.execute() }

            override fun executeUpdate(): Int = ran { statement.executeUpdate() }

            private fun <T> ran(action: () -> T): T = try {
                action().also { executed(sql, values.values.toList()) }
            } catch (failure: SQLException) {
                if (failure.sqlState in ABORTED) conflicts += "${failure.sqlState}: $sql"
                throw failure
            }
        }
    }

    private companion object {
        const val LIMIT = 10L
        val RIGHTS = Regex("/\\* rights:(\\w+) \\*/")
        val ABORTED = setOf("40001", "40P01")
    }
}
