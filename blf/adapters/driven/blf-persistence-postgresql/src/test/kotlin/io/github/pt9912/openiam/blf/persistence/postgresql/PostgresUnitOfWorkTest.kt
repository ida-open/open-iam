package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.SQLException
import java.time.Duration

class PostgresUnitOfWorkTest {
    /**
     * Die Zuordnung der Zustände `40001`, `40P01`, `55P03` und `23505` zu den Ursachen und jedes andere als
     * `UNAVAILABLE` gilt so im Code; die Stelle nennt die Ursachen, nicht die Zustände.
     *
     * @spec SPEC-441 Nr. 2 d)
     */
    @Test
    fun `Konflikte und gleichzeitiges Anlegen desselben Schluessels sind CONFLICT, anderes UNAVAILABLE`() {
        val kinds = listOf("40001", "40P01", "55P03", "23505", "08006", "23503", null).map { state ->
            PostgresUnitOfWork.classify(SQLException("probe", state)).kind
        }
        assertEquals(
            List(4) { TransactionFailed.Kind.CONFLICT } + List(3) { TransactionFailed.Kind.UNAVAILABLE },
            kinds,
        )
    }

    private fun connection(commits: MutableList<String>): Connection = Proxy.newProxyInstance(
        Connection::class.java.classLoader,
        arrayOf(Connection::class.java),
    ) { _, method, _ ->
        when (method.name) {
            "isValid" -> true
            "getAutoCommit" -> true
            "commit", "rollback" -> {
                commits += method.name
                null
            }
            "close", "setAutoCommit", "setTransactionIsolation" -> null
            else -> error("nicht erwartet: ${method.name}")
        }
    } as Connection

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
