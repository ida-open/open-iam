package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.TransactionFailed
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Savepoint
import java.sql.Statement
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresPolicyBudgetTest {
    /**
     * Der Fall prüft, dass `TransactionFailed` mit der Art `UNAVAILABLE` den Aufrufer erreicht. Die Ausnahme der
     * Wiederherstellung als Ursache und die der Policy als unterdrückte Ausnahme gelten so im Code; die Stelle nennt
     * allein, dass für `TransactionFailed` SPEC-441 Nr. 2 gilt.
     *
     * @spec SPEC-382 Nr. 1 b)
     */
    @Test
    fun `fehlgeschlagene Wiederherstellung erreicht den Transaktionsträger trotz Policy-Fehler`() {
        val recovery = SQLException("Verbindung unterbrochen", "08006")
        val original = BlfException(ErrorCode.POLICY_UNAVAILABLE)
        val budget = PostgresPolicyBudget(connection(recovery), 1_000)
        val failure = assertThrows<TransactionFailed> { budget.read { throw original } }
        assertEquals(TransactionFailed.Kind.UNAVAILABLE, failure.kind)
        assertSame(recovery, failure.cause)
        assertSame(original, recovery.suppressed.single())
    }

    /**
     * Scheitert nach einem Fehler der Datenhaltung oder einem eingestuften Konflikt auch das Zurückrollen, erreicht der
     * erste Fehler den Träger; der des Zurückrollens ist seine unterdrückte Ausnahme. Ein Konflikt bleibt ein Konflikt.
     *
     * @spec SPEC-382 Nr. 1 b)
     */
    @Test
    fun `der erste Fehler der Datenhaltung behält den Vorrang vor dem des Zurückrollens`() {
        val conflict = TransactionFailed(TransactionFailed.Kind.CONFLICT, SQLException("Deadlock", "40P01"))
        for (original in listOf(conflict, SQLException("Funktion fehlt", "42883"))) {
            val recovery = SQLException("Verbindung unterbrochen", "08006")
            val budget = PostgresPolicyBudget(connection(recovery), 1_000)
            assertSame(original, assertThrows<Exception> { budget.read { throw original } })
            assertSame(recovery, original.suppressed.single())
        }
    }

    /**
     * Der Fall prüft, dass der Verbindungsfehler als `SQLException` den Träger erreicht und nicht als Policy-Fehler
     * endet; er prüft nicht, auf welche `TransactionFailed` der Träger ihn abbildet.
     *
     * @spec SPEC-382 Nr. 1 b)
     */
    @Test
    fun `Verbindungsverlust behält die native SQL-Ausnahme auch bei zurückgesetztem Savepoint`() {
        val original = SQLException("Verbindung unterbrochen", "08006")
        val budget = PostgresPolicyBudget(connection(), 1_000)
        assertSame(original, assertThrows<SQLException> { budget.read { throw original } })
    }

    private fun connection(recovery: SQLException? = null): Connection = proxy(Connection::class.java) { method ->
        when (method) {
            "setSavepoint" -> proxy(Savepoint::class.java) { error("kein Savepoint-Aufruf: $it") }
            "createStatement" -> statement(Statement::class.java)
            "prepareStatement" -> statement(PreparedStatement::class.java)
            "releaseSavepoint" -> null
            "rollback" -> if (recovery != null) throw recovery else null
            else -> error("kein JDBC-Aufruf: $method")
        }
    }

    private fun <T : Statement> statement(type: Class<T>): T = proxy(type) { method ->
        when (method) {
            "executeQuery" -> proxy(ResultSet::class.java) { operation ->
                when (operation) {
                    "next" -> true
                    "getLong" -> 0L
                    "close" -> null
                    else -> error("kein ResultSet-Aufruf: $operation")
                }
            }
            "setString", "close" -> null
            else -> error("kein Statement-Aufruf: $method")
        }
    }

    private fun <T> proxy(type: Class<T>, call: (String) -> Any?): T =
        type.cast(Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, method, _ -> call(method.name) })
}
