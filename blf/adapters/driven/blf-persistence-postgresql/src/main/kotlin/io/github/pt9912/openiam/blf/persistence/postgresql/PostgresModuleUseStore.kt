package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.ModuleUse
import io.github.pt9912.openiam.blf.api.ModuleUseStore
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TableIdentity
import io.github.pt9912.openiam.blf.api.TableState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.sql.Connection
import java.sql.SQLException

/**
 * Modulsperren nach SPEC-441 Nr. 2 i). [openSession] öffnet pro Aufruf eine frische physische Verbindung derselben
 * Datenbank im Autocommit außerhalb des Arbeitsvorrats, ohne Wiederverbindung oder Rückgabe an einen Pool.
 */
class PostgresModuleUseStore(private val openSession: () -> Connection) : ModuleUseStore {
    override fun bind(artifacts: Set<String>): ModuleUse {
        val keys = if (artifacts.isEmpty()) emptyList() else
            listOf(AdvisoryLockKeys.moduleSchema()) + artifacts.sorted().map(AdvisoryLockKeys::module)
        val session = if (keys.isEmpty()) null else openBinding(keys)
        return PostgresModuleUse(session, keys)
    }

    private fun openBinding(keys: List<Long>): Connection = try {
        val session = openSession()
        try {
            for (key in keys) {
                if (!session.tryLock("pg_try_advisory_lock_shared", key)) throw unavailable()
            }
            session
        } catch (failure: Throwable) {
            session.releaseBinding()
            throw failure
        }
    } catch (failure: SQLException) {
        throw unavailable(failure)
    }

    override fun tryExclude(tx: Transaction, artifact: String): Boolean {
        val installation = installation(tx)
        if (!tx.jdbc(null).tryLock("pg_try_advisory_xact_lock_shared", AdvisoryLockKeys.moduleSchema())) return false
        val key = AdvisoryLockKeys.module(artifact)
        val acquired = tx.jdbc(null).tryLock("pg_try_advisory_xact_lock", key)
        if (acquired) installation.excludedModules.add(artifact)
        return acquired
    }

    override fun provenEmpty(tx: Transaction, artifact: String): Boolean {
        check(artifact in installation(tx).excludedModules) { "Kein eigener Ausschluss für dieses Modul" }
        val database = JdbcRecordSql(tx.jdbc(null))
        val modules = try {
            PublicModuleTables.requireSame(tx.jdbc(null), PublicModuleTables.proof)
            if (!ModuleOriginProof.exists(database)) return false
            ModuleOriginProof.read(database)
        } catch (_: IllegalStateException) {
            return false
        } catch (_: IllegalArgumentException) {
            return false
        }
        val tables = modules?.tables(artifact) ?: return false
        val names = tables.mapTo(mutableSetOf(), ::TableIdentity)
        return tx.observeModuleTables(names).all { it.state == TableState.EMPTY }
    }

    private fun installation(tx: Transaction): JdbcTransaction {
        if (tx.scope != TransactionScope.Installation) throw ScopeViolation()
        return tx as JdbcTransaction
    }
}

internal fun Connection.tryLock(function: String, key: Long): Boolean =
    prepareStatement("SELECT $function(?)").use { statement ->
        statement.setLong(1, key)
        statement.executeQuery().use { rows ->
            check(rows.next())
            rows.getBoolean(1)
        }
    }

private fun unavailable(cause: Throwable? = null) = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE, cause)

private fun Connection.releaseBinding() {
    try {
        close()
    } catch (failure: SQLException) {
        throw unavailable(failure)
    }
}

/** Erst die Transaktionssperren, dann die Bestätigung auf der unveränderten eigenen Sitzung (SPEC-441 Nr. 2 i)). */
private class PostgresModuleUse(private val session: Connection?, private val keys: List<Long>) : ModuleUse {
    private var closed = false

    override fun protect(tx: Transaction) {
        val connection = tx.jdbc(null)
        for (key in keys) {
            if (!connection.tryLock("pg_try_advisory_xact_lock_shared", key)) throw tx.aborting(unavailable())
        }
        synchronized(this) {
            if (closed) throw tx.aborting(unavailable())
            try {
                if (session != null && !session.isValid(CHECK_SECONDS)) throw unavailable()
            } catch (failure: SQLException) {
                throw tx.aborting(invalidate(failure))
            } catch (failure: TransactionFailed) {
                throw tx.aborting(invalidate(failure))
            }
        }
    }

    private fun invalidate(failure: Exception): TransactionFailed {
        val error = unavailable(failure)
        try {
            close()
        } catch (release: TransactionFailed) {
            error.addSuppressed(release)
        }
        return error
    }

    override fun close() {
        synchronized(this) {
            if (closed) return
            closed = true
            session?.releaseBinding()
        }
    }

    private companion object {
        const val CHECK_SECONDS = 5
    }
}
