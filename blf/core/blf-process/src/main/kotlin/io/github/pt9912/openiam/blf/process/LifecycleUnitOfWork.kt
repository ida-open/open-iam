package io.github.pt9912.openiam.blf.process

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LifecycleState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork

/**
 * Transaktionen des Prozesskerns bis zum Ende des Frameworks: Ist [state] `CLOSED`, beginnt keine, und eine laufende
 * endet statt mit ihrem Commit mit `NOT_INITIALIZED` und rollt zurück (SPEC-428 Nr. 7).
 *
 * Grenze: Die letzte Prüfung liegt vor dem Commit; einer, der bei der Prüfung schon bevorsteht, tritt noch ein.
 */
internal class LifecycleUnitOfWork(
    private val transactions: UnitOfWork, private val state: () -> LifecycleState,
) : UnitOfWork {
    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        requireOpen()
        return transactions.execute(scope) { tx -> work(tx).also { requireOpen() } }
    }

    /** Weist außer im Zustand `READY` mit `NOT_INITIALIZED` ab (SPEC-428 Nr. 2). */
    fun requireReady() {
        if (state() != LifecycleState.READY) throw BlfException(ErrorCode.NOT_INITIALIZED)
    }

    private fun requireOpen() {
        if (state() == LifecycleState.CLOSED) throw BlfException(ErrorCode.NOT_INITIALIZED)
    }
}
