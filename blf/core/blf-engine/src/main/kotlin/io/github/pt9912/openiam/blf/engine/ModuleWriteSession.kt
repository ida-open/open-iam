package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.ModuleUse
import io.github.pt9912.openiam.blf.api.ModuleUseStore
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork

/** Eine Freigabe je Start. Nur [ModuleRegistry] erhält vor dem Registrierungscommit den Schreibweg. */
class ModuleWriteSession(
    internal val source: UnitOfWork,
    internal val store: ModuleUseStore?,
) : UnitOfWork, AutoCloseable {
    private var binding: ModuleUse? = null

    @Volatile
    private var released: UnitOfWork? = null

    @Volatile
    var lost = false
        private set

    internal fun acquire(artifacts: Set<String>): UnitOfWork {
        check(released == null && binding == null && !lost)
        val port = store ?: throw InitializationFailed(ErrorCode.PORT_NOT_CONFIGURED, port = PORT)
        val acquired = try {
            port.bind(artifacts)
        } catch (failure: TransactionFailed) {
            throw unavailable(failure)
        }
        binding = acquired
        return ModuleWriteUnitOfWork(source, object : ModuleUse by acquired {
            override fun protect(tx: Transaction) {
                try {
                    acquired.protect(tx)
                } catch (failure: TransactionFailed) {
                    lost = true
                    if (released == null) throw unavailable(failure)
                    throw failure
                }
            }
        })
    }

    internal fun releaseWrites(protectedWork: UnitOfWork) {
        check(released == null && !lost)
        released = protectedWork
    }

    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        val active = released
        if (active == null || lost) throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
        return active.execute(scope, work)
    }

    override fun close() {
        released = null
        binding?.close()
        binding = null
    }

    private fun unavailable(failure: TransactionFailed) =
        InitializationFailed(ErrorCode.PORT_UNAVAILABLE, port = PORT).apply { initCause(failure) }

    private companion object {
        const val PORT = "ModuleUseStore"
    }
}
