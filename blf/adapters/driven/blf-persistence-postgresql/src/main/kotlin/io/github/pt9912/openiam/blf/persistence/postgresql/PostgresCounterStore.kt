package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.model.Sha256
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.SQLException

/** Rechte- und Paketzähler mit transaktionsgebundener Advisory-Sperre (SPEC-441 Nr. 3). */
class PostgresCounterStore : CounterStore {
    override fun lock(
        tx: Transaction,
        tenantId: TenantId,
        counter: CounterKey,
        mode: CounterMode,
        expected: Long?,
    ): Long {
        val connection = tx.jdbc(tenantId)
        val slot = when (counter) {
            CounterKey.Rights -> CounterSlot(tenantId, null)
            is CounterKey.Package -> CounterSlot(tenantId, counter.packageId)
        }
        val holdsSharedRights = counter == CounterKey.Rights && mode == CounterMode.SHARED &&
            (tx as? JdbcTransaction)?.prelockedRights == true
        if (mode != CounterMode.READ && !holdsSharedRights) slot.acquire(connection, mode)
        val current = slot.read(connection)
        if (expected != null && current != expected) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        if (mode != CounterMode.ADVANCE) return current
        val next = Math.incrementExact(current)
        slot.write(connection, next)
        return next
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val connection = tx.jdbc(tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val rights = connection.prepareStatement("DELETE FROM blf_policy_revision WHERE tenant_id = ?").use {
            it.setString(1, tenantId.value)
            it.executeUpdate()
        }
        if (rights == limit) return rights
        return rights + connection.prepareStatement(
            "DELETE FROM blf_package_counter WHERE tenant_id = ? AND package_id IN (" +
                "SELECT package_id FROM blf_package_counter WHERE tenant_id = ? ORDER BY package_id LIMIT ?)",
        ).use {
            it.setString(1, tenantId.value)
            it.setString(2, tenantId.value)
            it.setInt(3, limit - rights)
            it.executeUpdate()
        }
    }

    private class CounterSlot(private val tenantId: TenantId, private val packageId: String?) {
        private val sql = if (packageId == null) RIGHTS else PACKAGE
        private val key = (if (packageId == null) "rights" else "package").let { kind ->
            Sha256.hex("open-iam/counter/v1\u0000$kind\u0000${tenantId.value}\u0000${packageId.orEmpty()}")
                .take(16).toULong(16).toLong()
        }

        fun acquire(connection: Connection, mode: CounterMode) {
            val function = if (mode == CounterMode.SHARED) "pg_advisory_xact_lock_shared" else "pg_advisory_xact_lock"
            // MessendeVerbindungen erkennt die Rechtezähler-Anweisungen am Moduskommentar.
            val marker = if (packageId == null) " /* rights:$mode */" else ""
            connection.prepareStatement("SELECT $function(?)$marker").use { statement ->
                statement.setLong(1, key)
                if (packageId == null) {
                    messmarke(PostgresMarke.RIGHTS_LOCK, detail = mode.name) { statement.execute() }
                } else {
                    statement.execute()
                }
            }
        }

        fun takeSharedSessionLock(connection: Connection) {
            connection.prepareStatement("SELECT pg_advisory_lock_shared(?) /* rights:SHARED */").use { statement ->
                statement.setLong(1, key)
                messmarke(PostgresMarke.RIGHTS_LOCK, detail = CounterMode.SHARED.name) { statement.execute() }
            }
        }

        fun releaseSharedSessionLock(connection: Connection) {
            connection.prepareStatement("SELECT pg_advisory_unlock_shared(?)").use { statement ->
                statement.setLong(1, key)
                statement.executeQuery().use { rows ->
                    if (!rows.next() || !rows.getBoolean(1)) throw SQLException("geteilte Rechtesperre fehlt")
                }
            }
        }

        fun read(connection: Connection): Long = connection.prepareStatement(sql.read).use { statement ->
            bindKey(statement)
            statement.executeQuery().use { rows -> if (rows.next()) rows.getLong(1) else 0L }
        }

        fun write(connection: Connection, value: Long) {
            connection.prepareStatement(sql.write).use { statement ->
                val next = bindKey(statement)
                statement.setLong(next, value)
                if (packageId == null) {
                    messmarke(PostgresMarke.RIGHTS_WRITE, detail = CounterMode.ADVANCE.name) { statement.executeUpdate() }
                } else {
                    statement.executeUpdate()
                }
            }
        }

        private fun bindKey(statement: PreparedStatement): Int {
            statement.setString(1, tenantId.value)
            val id = packageId ?: return 2
            statement.setString(2, id)
            return 3
        }
    }

    private data class CounterSql(val read: String, val write: String)

    companion object {
        /** Die Sitzung hält den normalen Rechtesschlüssel schon vor Beginn des neuen Lesestands. */
        internal fun <T> withSharedRights(connection: Connection, tenantId: TenantId, work: () -> T): T {
            check(connection.autoCommit) { "die Rechtesperre beginnt vor der Lesetransaktion" }
            val slot = CounterSlot(tenantId, null)
            try {
                slot.takeSharedSessionLock(connection)
            } catch (failure: Throwable) {
                discardSession(connection, failure)
                throw failure
            }
            var original: Throwable? = null
            try {
                return work()
            } catch (failure: Throwable) {
                original = failure
                throw failure
            } finally {
                releaseSession(connection, slot, original)
            }
        }

        private fun releaseSession(connection: Connection, slot: CounterSlot, original: Throwable?) {
            try {
                if (!connection.autoCommit) connection.rollback()
                connection.autoCommit = true
                slot.releaseSharedSessionLock(connection)
            } catch (failure: Exception) {
                discardSession(connection, failure)
                if (original == null) throw failure
                original.addSuppressed(failure)
            }
        }

        private fun discardSession(connection: Connection, cause: Throwable) {
            try {
                connection.abort(Runnable::run)
            } catch (failure: Exception) {
                cause.addSuppressed(failure)
            }
        }

        private val RIGHTS = CounterSql(
            "SELECT revision FROM blf_policy_revision WHERE tenant_id = ?",
            "INSERT INTO blf_policy_revision (tenant_id, revision) VALUES (?, ?) " +
                "ON CONFLICT (tenant_id) DO UPDATE SET revision = EXCLUDED.revision",
        )
        private val PACKAGE = CounterSql(
            "SELECT counter_value FROM blf_package_counter WHERE tenant_id = ? AND package_id = ?",
            "INSERT INTO blf_package_counter (tenant_id, package_id, counter_value) VALUES (?, ?, ?) " +
                "ON CONFLICT (tenant_id, package_id) DO UPDATE SET counter_value = EXCLUDED.counter_value",
        )
    }
}
