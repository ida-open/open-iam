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
class PostgresCounterStore internal constructor(
    private val openAccess: (Transaction, TenantId) -> CounterAccess,
) : CounterStore {
    constructor() : this({ tx, tenant ->
        JdbcCounterAccess(tx.jdbc(tenant), tenant, (tx as? JdbcTransaction)?.prelockedRights == true)
    })

    override fun lock(
        tx: Transaction,
        tenantId: TenantId,
        counter: CounterKey,
        mode: CounterMode,
        expected: Long?,
    ): Long {
        val access = openAccess(tx, tenantId)
        val slot = access.slot(counter)
        val holdsSharedRights = counter == CounterKey.Rights && mode == CounterMode.SHARED && access.prelockedRights
        if (mode != CounterMode.READ && !holdsSharedRights) slot.acquire(mode)
        val current = slot.read() ?: 0L
        if (expected != null && current != expected) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        if (mode != CounterMode.ADVANCE) return current
        val next = Math.incrementExact(current)
        slot.write(next)
        return next
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
        val access = openAccess(tx, tenantId)
        require(limit > 0) { "limit muss positiv sein" }
        val rights = access.eraseRights()
        if (rights == limit) return rights
        return rights + access.erasePackages(limit - rights)
    }

    private class JdbcCounterAccess(
        private val connection: Connection,
        private val tenantId: TenantId,
        override val prelockedRights: Boolean,
    ) : CounterAccess {
        private val erasure: CounterErasure = JdbcCounterErasure(connection, tenantId)

        override fun slot(counter: CounterKey): CounterSlotAccess = when (counter) {
            CounterKey.Rights -> CounterSlot(connection, tenantId, null)
            is CounterKey.Package -> CounterSlot(connection, tenantId, counter.packageId)
        }

        override fun eraseRights(): Int = erasure.eraseRights()

        override fun erasePackages(limit: Int): Int = erasure.erasePackages(limit)
    }

    private class JdbcCounterSession(
        private val connection: Connection,
        tenantId: TenantId,
    ) : CounterSession {
        private val slot by lazy(LazyThreadSafetyMode.NONE) { CounterSlot(connection, tenantId, null) }

        override val autoCommit: Boolean get() = connection.autoCommit

        override fun acquire() = slot.takeSharedSessionLock()

        override fun rollback() = connection.rollback()

        override fun restoreAutoCommit() {
            connection.autoCommit = true
        }

        override fun release() = slot.releaseSharedSessionLock()

        override fun discard() = connection.abort(Runnable::run)
    }

    private class CounterSlot(
        private val connection: Connection,
        private val tenantId: TenantId,
        private val packageId: String?,
    ) : CounterSlotAccess {
        private val sql = if (packageId == null) RIGHTS else PACKAGE
        private val key = (if (packageId == null) "rights" else "package").let { kind ->
            Sha256.hex("open-iam/counter/v1\u0000$kind\u0000${tenantId.value}\u0000${packageId.orEmpty()}")
                .take(16).toULong(16).toLong()
        }

        override fun acquire(mode: CounterMode) {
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

        fun takeSharedSessionLock() {
            connection.prepareStatement("SELECT pg_advisory_lock_shared(?) /* rights:SHARED */").use { statement ->
                statement.setLong(1, key)
                messmarke(PostgresMarke.RIGHTS_LOCK, detail = CounterMode.SHARED.name) { statement.execute() }
            }
        }

        fun releaseSharedSessionLock() {
            connection.prepareStatement("SELECT pg_advisory_unlock_shared(?)").use { statement ->
                statement.setLong(1, key)
                statement.executeQuery().use { rows ->
                    if (!rows.next() || !rows.getBoolean(1)) throw SQLException("geteilte Rechtesperre fehlt")
                }
            }
        }

        override fun read(): Long? = connection.prepareStatement(sql.read).use { statement ->
            bindKey(statement)
            statement.executeQuery().use { rows -> if (rows.next()) rows.getLong(1) else null }
        }

        override fun write(value: Long) {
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
        internal fun <T> withSharedRights(connection: Connection, tenantId: TenantId, work: () -> T): T =
            withCounterSession(JdbcCounterSession(connection, tenantId), work)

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

internal interface CounterAccess : CounterErasure {
    val prelockedRights: Boolean
    fun slot(counter: CounterKey): CounterSlotAccess
}

internal interface CounterErasure {
    fun eraseRights(): Int
    fun erasePackages(limit: Int): Int
}

internal interface CounterSlotAccess {
    fun acquire(mode: CounterMode)
    fun read(): Long?
    fun write(value: Long)
}

internal interface CounterSession {
    val autoCommit: Boolean
    fun acquire()
    fun rollback()
    fun restoreAutoCommit()
    fun release()
    fun discard()
}

internal fun <T> withCounterSession(session: CounterSession, work: () -> T): T {
    check(session.autoCommit) { "die Rechtesperre beginnt vor der Lesetransaktion" }
    try {
        session.acquire()
    } catch (failure: Throwable) {
        discardSession(session, failure)
        throw failure
    }
    var original: Throwable? = null
    try {
        return work()
    } catch (failure: Throwable) {
        original = failure
        throw failure
    } finally {
        releaseSession(session, original)
    }
}

private fun releaseSession(session: CounterSession, original: Throwable?) {
    try {
        if (!session.autoCommit) session.rollback()
        session.restoreAutoCommit()
        session.release()
    } catch (failure: Exception) {
        discardSession(session, failure)
        if (original == null) throw failure
        original.addSuppressed(failure)
    }
}

private fun discardSession(session: CounterSession, cause: Throwable) {
    try {
        session.discard()
    } catch (failure: Exception) {
        cause.addSuppressed(failure)
    }
}
