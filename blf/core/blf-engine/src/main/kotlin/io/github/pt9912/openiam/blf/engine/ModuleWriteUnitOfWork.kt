package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ModuleUse
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork

/**
 * Schützt jede Transaktion vor der Facharbeit (SPEC-428 Nr. 8 a), SPEC-441 Nr. 2 i)).
 * Der Aufrufer hält [binding] aus derselben Installation und demselben Adapter wie [delegate].
 */
class ModuleWriteUnitOfWork(
    private val delegate: UnitOfWork,
    private val binding: ModuleUse,
) : UnitOfWork {
    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T =
        delegate.execute(scope) { tx ->
            binding.protect(tx)
            work(tx)
        }
}
