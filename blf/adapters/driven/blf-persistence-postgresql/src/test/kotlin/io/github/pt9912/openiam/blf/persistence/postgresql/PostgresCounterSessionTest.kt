package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterSessionTest.Call.ACQUIRE
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterSessionTest.Call.AUTO_COMMIT
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterSessionTest.Call.DISCARD
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterSessionTest.Call.READ
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterSessionTest.Call.RELEASE
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterSessionTest.Call.RESTORE
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterSessionTest.Call.ROLLBACK
import java.sql.SQLException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PostgresCounterSessionTest {
    @Test
    fun `Lesesitzung hält die Sperre bis nach Rücknahme und Wiederherstellung`() {
        val session = Session()
        val snapshot = Any()

        val result = withCounterSession(session) { session.read(snapshot, leavesTransaction = true) }

        assertSame(snapshot, result)
        assertEquals(listOf(AUTO_COMMIT, ACQUIRE, READ, AUTO_COMMIT, ROLLBACK, RESTORE, RELEASE), session.calls)
    }

    @Test
    fun `Beendete Lesetransaktion gibt die Sperre ohne weitere Rücknahme frei`() {
        val session = Session()

        withCounterSession(session) { session.read(Unit, leavesTransaction = false) }

        assertEquals(listOf(AUTO_COMMIT, ACQUIRE, READ, AUTO_COMMIT, RESTORE, RELEASE), session.calls)
    }

    @Test
    fun `Laufende Transaktion weist den Sperrerwerb vor dem Lesen ab`() {
        val session = Session(initialAutoCommit = false)

        assertThrows<IllegalStateException> {
            withCounterSession(session) { session.read(Unit, leavesTransaction = true) }
        }

        assertEquals(listOf(AUTO_COMMIT), session.calls)
    }

    @Test
    fun `Fehlender Sperrerwerb verwirft die Verbindung und erhält den ursprünglichen Fehler`() {
        val acquireFailure = AssertionError("Sperre")
        val abortFailure = SQLException("Verbindungsabbruch")
        val session = Session(failures = mapOf(ACQUIRE to acquireFailure, DISCARD to abortFailure))

        val actual = assertThrows<AssertionError> {
            withCounterSession(session) { session.read(Unit, leavesTransaction = true) }
        }

        assertSame(acquireFailure, actual)
        assertEquals(listOf(abortFailure), actual.suppressed.toList())
        assertEquals(listOf(AUTO_COMMIT, ACQUIRE, DISCARD), session.calls)
    }

    @Test
    fun `Lesefehler bleibt nach erfolgreicher Freigabe erhalten`() {
        val readFailure = AssertionError("Lesestand")
        val session = Session(failures = mapOf(READ to readFailure))

        val actual = assertThrows<AssertionError> {
            withCounterSession(session) { session.read(Unit, leavesTransaction = true) }
        }

        assertSame(readFailure, actual)
        assertEquals(emptyList<Throwable>(), actual.suppressed.toList())
        assertEquals(listOf(AUTO_COMMIT, ACQUIRE, READ, AUTO_COMMIT, ROLLBACK, RESTORE, RELEASE), session.calls)
    }

    @Test
    fun `Lesefehler trägt den Freigabefehler und dieser den Abbruchfehler`() {
        val readFailure = AssertionError("Lesestand")
        val releaseFailure = SQLException("Freigabe")
        val abortFailure = SQLException("Verbindungsabbruch")
        val session = Session(failures = mapOf(READ to readFailure, RELEASE to releaseFailure, DISCARD to abortFailure))

        val actual = assertThrows<AssertionError> {
            withCounterSession(session) { session.read(Unit, leavesTransaction = true) }
        }

        assertSame(readFailure, actual)
        assertEquals(listOf(releaseFailure), actual.suppressed.toList())
        assertEquals(listOf(abortFailure), releaseFailure.suppressed.toList())
        assertEquals(
            listOf(AUTO_COMMIT, ACQUIRE, READ, AUTO_COMMIT, ROLLBACK, RESTORE, RELEASE, DISCARD), session.calls,
        )
    }

    @Test
    fun `Fehlende Rücknahme verwirft die Verbindung vor weiterer Freigabe`() {
        val rollbackFailure = SQLException("Rücknahme")
        val session = Session(failures = mapOf(ROLLBACK to rollbackFailure))

        val actual = assertThrows<SQLException> {
            withCounterSession(session) { session.read(Unit, leavesTransaction = true) }
        }

        assertSame(rollbackFailure, actual)
        assertEquals(listOf(AUTO_COMMIT, ACQUIRE, READ, AUTO_COMMIT, ROLLBACK, DISCARD), session.calls)
    }

    private enum class Call { AUTO_COMMIT, ACQUIRE, READ, ROLLBACK, RESTORE, RELEASE, DISCARD }

    private class Session(
        initialAutoCommit: Boolean = true,
        private val failures: Map<Call, Throwable> = emptyMap(),
    ) : CounterSession {
        val calls = mutableListOf<Call>()
        private var autoCommitEnabled = initialAutoCommit

        override val autoCommit: Boolean
            get() {
                record(AUTO_COMMIT)
                return autoCommitEnabled
            }

        override fun acquire() = record(ACQUIRE)

        override fun rollback() = record(ROLLBACK)

        override fun restoreAutoCommit() {
            record(RESTORE)
            autoCommitEnabled = true
        }

        override fun release() = record(RELEASE)

        override fun discard() = record(DISCARD)

        fun <T> read(result: T, leavesTransaction: Boolean): T {
            autoCommitEnabled = !leavesTransaction
            record(READ)
            return result
        }

        private fun record(call: Call) {
            calls += call
            failures[call]?.let { throw it }
        }
    }
}
