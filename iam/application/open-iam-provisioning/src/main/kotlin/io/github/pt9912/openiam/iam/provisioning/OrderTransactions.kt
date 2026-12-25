package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.model.checkTransactionAttempts
import java.time.Instant

/**
 * Die Transaktionen der Auftragsbearbeitung. Eine ändernde ([changing]) sperrt als erste Anweisung den Rechtezähler
 * ihres Mandanten (SPEC-386 Nr. 6) und liest die Uhr danach, sodass eine Wartezeit an der Sperre in keiner Lease fehlt.
 * [retrying] wiederholt bei `CONFLICT` bis [attempts] Ausführungen (SPEC-441 Nr. 2 e)). Eine lesende ([reading]) ändert
 * nichts und sperrt den Zähler nicht.
 */
internal class OrderTransactions(
    private val unitOfWork: UnitOfWork,
    private val counters: CounterStore,
    private val clock: Clock,
    private val attempts: Int,
) {
    init {
        checkTransactionAttempts(attempts)
    }

    fun <T> reading(tenantId: TenantId, work: (Transaction) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenantId), work)

    /** Ändert unter geteiltem Rechtezähler; der Zeitpunkt ist der nach der Sperre. */
    fun <T> changing(tenantId: TenantId, work: (Transaction, Instant) -> T): T =
        retrying { once(tenantId, CounterMode.SHARED, work) }

    /** Eine einzelne Ausführung mit der Sperre [mode]; allein für einen Aufrufer innerhalb von [retrying]. */
    fun <T> once(tenantId: TenantId, mode: CounterMode, work: (Transaction, Instant) -> T): T =
        unitOfWork.execute(TransactionScope.Tenant(tenantId)) { tx ->
            counters.lock(tx, tenantId, CounterKey.Rights, mode)
            work(tx, clock.now())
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
