package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.concurrent.atomic.AtomicReference

/**
 * `UnitOfWork` eines gleichzeitigen Aufrufers: Jedes `execute` läuft in einem eigenen Faden, auf dessen Ende der
 * aufrufende Faden wartet. Eine Gegenwirkung aus dem `work` einer offenen Transaktion läuft darüber; über
 * [MemoryUnitOfWork] ist dieselbe Verschachtelung ein Programmfehler (SPEC-441 Nr. 2 b)).
 */
class PeerUnitOfWork(private val delegate: UnitOfWork) : UnitOfWork {
    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T =
        inPeer { delegate.execute(scope, work) }
}

/** Führt [action] als gleichzeitiger Aufrufer in einem eigenen Faden aus und wartet auf sein Ende. */
fun <T> inPeer(action: () -> T): T {
    val result = AtomicReference<Result<T>?>()
    Thread({ result.set(runCatching(action)) }, "peer").apply {
        start()
        join()
    }
    return checkNotNull(result.get()).getOrThrow()
}
