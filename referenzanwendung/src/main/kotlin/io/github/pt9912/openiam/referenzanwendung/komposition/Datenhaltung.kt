package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.AuditChainStore
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.engine.ModuleWriteSession
import io.github.pt9912.openiam.blf.persistence.postgresql.PersistenceSettings
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditChainStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresAuditLog
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresConnectionPool
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresCounterStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresModuleUseStore
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresTenantRegistry
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresUnitOfWork
import io.github.pt9912.openiam.blf.security.ChainedAuditWriter
import io.github.pt9912.openiam.referenzanwendung.startFailure
import java.sql.Connection
import java.util.concurrent.atomic.AtomicReference

/**
 * Datenhaltung eines Replikats: Verbindungsvorrat, Arbeitstransaktion, Lesestände, Mandanten, Audit, Zähler und der
 * Zustand der Bereitschaft. Der Bau öffnet den Vorrat in der Einstellung [PersistenceSettings] und schreibt nichts.
 * Kopplung: Die Komposition prüft alle Angaben, die keine Verbindung brauchen, vor dem Bau. Sie bestimmt auch die
 * Reihenfolge, in der ihre Teile enden: [shutDown], [ended], danach das Modulverzeichnis über [writes] und zuletzt
 * [close].
 */
internal class Datenhaltung(
    connections: () -> Connection,
    persistence: PersistenceSettings,
    lease: (() -> Connection) -> () -> Connection,
    val installationId: String,
    val clock: Clock,
) : AutoCloseable {
    private val lifecycle = AtomicReference(LifecycleState.CREATED)
    private val pool = PostgresConnectionPool(connections, persistence)
    private val database = PostgresUnitOfWork(lease(pool))

    /** Die Arbeitstransaktion; das Modulverzeichnis gibt sie nach der Eintragung frei. */
    val writes = ModuleWriteSession(database, PostgresModuleUseStore(connections))

    /** Ein Lesestand je lesendem Aufruf bei jeder Umsetzung der Policy (SPEC-382 Nr. 10). */
    val rightsReads: UnitOfWork = database.rightsSnapshot()

    /** Schreibfreies Lesebild für die Prüfung der Audit-Ketten. */
    val readOnlyReads: UnitOfWork = database.readOnlySnapshot()
    val tenants: TenantRegistry = PostgresTenantRegistry()
    val counters: CounterStore = PostgresCounterStore()
    val auditChain: AuditChainStore = PostgresAuditChainStore(installationId)
    val audit: AuditWriter = ChainedAuditWriter(PostgresAuditLog(installationId), installationId, clock)

    /** Nach `READY` mit verlorener Bindung ist der Zustand `SHUTTING_DOWN`. */
    val state: LifecycleState
        get() {
            val current = lifecycle.get()
            return if (current == LifecycleState.READY && writes.lost) LifecycleState.SHUTTING_DOWN else current
        }

    /** Wahr mit `READY` und bestehender Bindung. */
    val initialized: () -> Boolean = { state == LifecycleState.READY }

    /** Gibt die Bereitschaft frei. */
    fun release() = lifecycle.set(LifecycleState.READY)

    /** Ein Fehler des Starts; ging die Bindung vor der Freigabe verloren, ist er `PORT_UNAVAILABLE`. */
    fun startFailure(failure: RuntimeException): RuntimeException =
        writes.startFailure(failure, lifecycle.get() == LifecycleState.READY)

    /** Nimmt die Bereitschaft zurück; wahr allein beim ersten Aufruf. */
    fun shutDown(): Boolean {
        val before = lifecycle.getAndUpdate { if (it == LifecycleState.CLOSED) it else LifecycleState.SHUTTING_DOWN }
        return before != LifecycleState.SHUTTING_DOWN && before != LifecycleState.CLOSED
    }

    /** Meldet das Ende der Arbeit nach [shutDown]. */
    fun ended() = lifecycle.set(LifecycleState.CLOSED)

    /** Schließt den Vorrat der Verbindungen. */
    override fun close() = pool.close()
}
