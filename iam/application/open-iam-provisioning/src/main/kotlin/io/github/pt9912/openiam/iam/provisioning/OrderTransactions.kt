package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.checkTransactionAttempts
import java.time.Instant

/**
 * Die Transaktionen der Auftragsbearbeitung. Eine ändernde ([changing]) sperrt als erste Anweisung den Rechtezähler
 * ihres Mandanten (SPEC-386 Nr. 6) und dann den Mandantensatz (SPEC-301 Nr. 6 a)). Die Uhr liest sie danach.
 * [retrying] wiederholt bei `CONFLICT` bis [attempts] Ausführungen (SPEC-441 Nr. 2 e)). Eine lesende ([reading]) ändert
 * nichts und sperrt den Zähler nicht.
 */
internal class OrderTransactions(
    private val unitOfWork: UnitOfWork,
    private val counters: CounterStore,
    private val tenants: TenantRegistry,
    private val clock: Clock,
    private val attempts: Int,
) {
    init {
        checkTransactionAttempts(attempts)
    }

    fun <T> reading(tenantId: TenantId, work: (Transaction) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenantId), work)

    /** Unmittelbar vor dem Lesen am Ziel, die Transaktion endet vor dem Aufruf. */
    fun permitsRead(tenantId: TenantId): Boolean =
        reading(tenantId) { tx -> tenants.find(tx, tenantId, LockMode.SHARED)?.state == TenantState.ACTIVE }

    /** Ändert unter geteiltem Rechtezähler, ohne aktiven Mandanten entfällt die Änderung. */
    fun <T> changing(tenantId: TenantId, work: (Transaction, Instant, Tenant) -> T): T? =
        retrying { once(tenantId, CounterMode.SHARED, null, work) }

    /** Einziger Schreibweg während der Sperre, für die Kennung und das ausstehende Aktivieren. */
    fun delivered(tenantId: TenantId, proof: (Transaction) -> Unit): Boolean = retrying {
        locked(tenantId, CounterMode.SHARED) { tx, tenant ->
            if (tenant != null && tenant.state != TenantState.DELETED) proof(tx)
            tenant?.state == TenantState.ACTIVE
        }
    }

    /** Bei inaktivem Mandanten rollt auch die Erhöhung des Rechtezählers zurück. */
    fun <T> once(
        tenantId: TenantId, mode: CounterMode, inactive: T, work: (Transaction, Instant, Tenant) -> T,
    ): T = try {
        locked(tenantId, mode) { tx, tenant ->
            if (tenant?.state != TenantState.ACTIVE) throw InactiveTenant()
            work(tx, clock.now(), tenant)
        }
    } catch (failure: InactiveTenant) {
        inactive
    }

    private class InactiveTenant : RuntimeException()

    private fun <T> locked(tenantId: TenantId, mode: CounterMode, work: (Transaction, Tenant?) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, mode)
            work(tx, tenants.find(tx, tenantId, LockMode.SHARED))
        }

    fun <T> retrying(execution: () -> T): T {
        var attempt = 1
        while (true) {
            try {
                return execution()
            } catch (failure: TransactionFailed) {
                if (failure.kind != TransactionFailed.Kind.CONFLICT || attempt >= attempts) throw failure
                attempt++
            }
        }
    }
}
