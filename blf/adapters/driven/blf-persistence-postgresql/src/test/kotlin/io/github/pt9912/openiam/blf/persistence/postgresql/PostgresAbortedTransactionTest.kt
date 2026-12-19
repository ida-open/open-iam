package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.lang.reflect.Proxy
import java.sql.CallableStatement
import java.sql.Connection
import java.sql.DatabaseMetaData
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Statement
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** Der Abbruchzustand der `JdbcTransaction` an einer Verbindung ohne Datenbank (SPEC-441 Nr. 2 a)). */
class PostgresAbortedTransactionTest {
    private val events = mutableListOf<String>()
    private val unitOfWork = PostgresUnitOfWork({ connection() })

    /**
     * Anweisung, vorbereitete Anweisung, Aufruf, Ergebnis und Metadaten der übergebenen Verbindung laufen durch.
     * Nach der `SQLException` einer Anweisung, die `work` fängt, erreicht keine Anweisung die Verbindung mehr, und die
     * normale Rückkehr von `work` endet mit einer `IllegalStateException` ohne `commit`.
     *
     * @spec SPEC-441 Nr. 2 a)
     */
    @Test
    fun `eine SQLException einer Anweisung bricht die Transaktion ab, auch wenn work sie faengt`() {
        assertThrows<IllegalStateException> {
            unitOfWork.execute(TransactionScope.Installation) { tx ->
                val connection = tx.jdbc(null)
                connection.createStatement().use { statement ->
                    assertTrue(statement.execute("SELECT 1"))
                    assertSame(connection, statement.connection)
                }
                connection.prepareCall("CALL probe()").use { it.execute() }
                assertEquals("probe", connection.metaData.url)
                connection.prepareStatement("SELECT 2").use { statement ->
                    statement.executeQuery().use { rows -> assertTrue(rows.next()) }
                    assertThrows<SQLException> { statement.executeUpdate() }
                    assertThrows<IllegalStateException> { statement.executeQuery() }
                }
                assertThrows<IllegalStateException> { connection.createStatement() }
                assertThrows<IllegalStateException> { tx.jdbc(null) }
                assertThrows<IllegalStateException> { (tx as JdbcTransaction).withinPolicyBudget(1_000) { 1 } }
            }
        }
        assertEquals(listOf("rollback"), events)
    }

    /**
     * Ein `CONFLICT`, das ein Speicher selbst meldet, bricht ab; an einer fremden Transaktion bleibt es unverändert.
     *
     * @spec SPEC-441 Nr. 2 a)
     */
    @Test
    fun `ein selbst gemeldetes CONFLICT bricht die Transaktion ab`() {
        val conflict = TransactionFailed(TransactionFailed.Kind.CONFLICT)
        assertThrows<IllegalStateException> {
            unitOfWork.execute(TransactionScope.Installation) { tx -> assertSame(conflict, tx.aborting(conflict)) }
        }
        assertSame(conflict, ProbeTransaction(TransactionScope.Installation).aborting(conflict))
        assertEquals(listOf("rollback"), events)
    }

    /** Eine Transaktion ohne Abbruch schreibt fest. */
    @Test
    fun `ohne Abbruch schreibt execute fest`() {
        assertEquals(1, unitOfWork.execute(TransactionScope.Installation) { tx -> tx.jdbc(null).let { 1 } })
        assertEquals(listOf("commit"), events)
    }

    private fun connection(): Connection = fake(Connection::class.java) { name ->
        when (name) {
            "createStatement" -> fake(Statement::class.java) { statement(it, true) }
            "prepareCall" -> fake(CallableStatement::class.java) { statement(it, false) }
            "prepareStatement" -> fake(PreparedStatement::class.java) { prepared(it) }
            "getMetaData" -> fake(DatabaseMetaData::class.java) { "probe" }
            "commit", "rollback" -> events.add(name).let { null }
            "close", "setAutoCommit", "setTransactionIsolation" -> null
            else -> error("nicht erwartet: $name")
        }
    }

    private fun statement(name: String, executed: Boolean): Any? = when (name) {
        "execute" -> executed
        "getConnection" -> raw
        "close" -> null
        else -> error("nicht erwartet: $name")
    }

    private fun prepared(name: String): Any? = when (name) {
        "executeQuery" -> fake(ResultSet::class.java) { if (it == "next") true else null }
        "executeUpdate" -> throw SQLException("probe", "23505")
        else -> statement(name, true)
    }

    private val raw: Connection by lazy { connection() }

    private fun <T> fake(type: Class<T>, answer: (String) -> Any?): T =
        type.cast(Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, _ -> answer(method.name) })
}
