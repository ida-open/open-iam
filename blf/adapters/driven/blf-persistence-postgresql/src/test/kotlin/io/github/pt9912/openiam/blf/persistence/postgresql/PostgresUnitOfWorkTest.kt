package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.SQLException
import java.sql.Statement
import java.time.Duration

class PostgresUnitOfWorkTest {
    /**
     * Ein Fehler, den `work` weiterreicht: Serialisierung, Deadlock und Sperrzeitgrenze sind `CONFLICT`, eine nicht
     * übersetzte Eindeutigkeitsverletzung und jeder andere Fehler `UNAVAILABLE`; die Ursache trägt den SQL-Zustand.
     *
     * @spec SPEC-441 Nr. 2 d) und h) (5)
     */
    @Test
    fun `Serialisierung, Deadlock und Sperrzeitgrenze sind CONFLICT, anderes auch 23505 UNAVAILABLE`() {
        val expected = listOf("40001", "40P01", "55P03").associateWith { TransactionFailed.Kind.CONFLICT } +
            listOf("23505", "08006", "23503", null).associateWith { TransactionFailed.Kind.UNAVAILABLE }
        for ((state, kind) in expected) {
            val cause = SQLException("probe", state)
            val failure = assertThrows(TransactionFailed::class.java) {
                PostgresUnitOfWork({ connection(mutableListOf()) }).execute(TransactionScope.Installation) { throw cause }
            }
            assertEquals(kind, failure.kind, state)
            assertSame(cause, failure.cause)
        }
    }

    /**
     * Nach dem Senden des Commits: `40001` ist `CONFLICT`, `23505`, ein Fehler der Verbindung und ein Fehler ohne
     * SQL-Zustand sind `OUTCOME_UNKNOWN`.
     *
     * @spec SPEC-441 Nr. 2 d) und h) (5)
     */
    @Test
    fun `ein Fehler des Commits ist OUTCOME_UNKNOWN, ein Serialisierungsfehler CONFLICT`() {
        val expected = mapOf("40001" to TransactionFailed.Kind.CONFLICT) +
            listOf("23505", "08006", null).associateWith { TransactionFailed.Kind.OUTCOME_UNKNOWN }
        for ((state, kind) in expected) {
            val cause = SQLException("probe", state)
            val failure = assertThrows(TransactionFailed::class.java) {
                PostgresUnitOfWork({ connection(mutableListOf(), cause) }).execute(TransactionScope.Installation) { }
            }
            assertEquals(kind, failure.kind, state)
            assertSame(cause, failure.cause)
        }
    }

    private fun connection(
        commits: MutableList<String>, commitFailure: SQLException? = null,
    ): Connection = Proxy.newProxyInstance(
        Connection::class.java.classLoader,
        arrayOf(Connection::class.java),
    ) { _, method, _ ->
        when (method.name) {
            "isValid" -> true
            "getAutoCommit" -> true
            "commit", "rollback" -> {
                commits += method.name
                if (method.name == "commit" && commitFailure != null) throw commitFailure
                null
            }
            "close", "setAutoCommit", "setTransactionIsolation" -> null
            "createStatement" -> statement()
            else -> error("nicht erwartet: ${method.name}")
        }
    } as Connection

    /** Anweisung, die den Modus der Transaktion setzt. */
    private fun statement(): Statement = Proxy.newProxyInstance(
        Statement::class.java.classLoader, arrayOf(Statement::class.java),
    ) { _, method, _ -> if (method.name == "execute") false else null } as Statement

    /** @spec SPEC-441 Nr. 2 a) und h) (2) */
    @Test
    fun `der Vorrat bedient Transaktionen nacheinander, nach Commit wie nach Rollback`() {
        val events = mutableListOf<String>()
        var opened = 0
        val pool = PostgresConnectionPool({ opened++; connection(events) }, PersistenceSettings(1, Duration.ofMillis(50), Duration.ofMinutes(1)))
        val unitOfWork = PostgresUnitOfWork(pool)

        assertEquals(1, unitOfWork.execute(TransactionScope.Installation) { 1 })
        assertThrows(IllegalStateException::class.java) { unitOfWork.execute(TransactionScope.Installation) { error("work") } }
        assertEquals(2, unitOfWork.execute(TransactionScope.Installation) { 2 })

        assertEquals(1, opened)
        assertEquals(listOf("commit", "rollback", "commit"), events.filter { it == "commit" || it == "rollback" }.take(3))
    }

    /** @spec SPEC-441 Nr. 2 h) (3) */
    @Test
    fun `ohne freie Verbindung ist die Transaktion UNAVAILABLE und work laeuft nicht`() {
        val pool = PostgresConnectionPool({ connection(mutableListOf()) }, PersistenceSettings(1, Duration.ofMillis(50), Duration.ofMinutes(1)))
        val unitOfWork = PostgresUnitOfWork(pool)
        pool()
        var ran = false

        val failure = assertThrows(TransactionFailed::class.java) { unitOfWork.execute(TransactionScope.Installation) { ran = true } }

        assertEquals(TransactionFailed.Kind.UNAVAILABLE, failure.kind)
        assertTrue(!ran)
    }

    /**
     * Schreibende Instanz und beide aus ihr gebildeten Lesewege teilen den Vermerk der offenen Transaktion: In jedem
     * Paar endet der verschachtelte Aufruf mit einer `IllegalStateException`, bevor er eine Verbindung holt und bevor
     * `work` läuft. Nach der äußeren Transaktion und in einem anderen Faden läuft er.
     *
     * @spec SPEC-441 Nr. 2 b)
     */
    @Test
    fun `eine offene Transaktion schliesst jede Instanz derselben Komposition aus`() {
        var asked = 0
        val writing = PostgresUnitOfWork({ asked++; connection(mutableListOf()) })
        val instances = listOf(writing, writing.rightsSnapshot(), writing.readOnlySnapshot())
        for (outer in listOf(writing, writing.readOnlySnapshot())) for (inner in instances) {
            asked = 0
            var ran = false
            outer.execute(TransactionScope.Installation) {
                assertThrows(IllegalStateException::class.java) {
                    inner.execute(TransactionScope.Installation) { ran = true }
                }
                assertEquals(1, asked)
                assertTrue(!ran)
                val peer = Thread { writing.execute(TransactionScope.Installation) { ran = true } }
                peer.start()
                peer.join()
                assertTrue(ran)
            }
            assertEquals(2, asked)
            assertEquals(3, writing.execute(TransactionScope.Installation) { 3 })
        }
    }

    /** @spec SPEC-441 Nr. 2 h) (1) */
    @Test
    fun `eine Quelle der Komposition liefert die Verbindung je Transaktion`() {
        val events = mutableListOf<String>()
        var asked = 0
        val unitOfWork = PostgresUnitOfWork({ asked++; connection(events) })

        unitOfWork.execute(TransactionScope.Installation) { }
        unitOfWork.execute(TransactionScope.Installation) { }

        assertEquals(2, asked)
    }
}
