package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ModuleUse
import io.github.pt9912.openiam.blf.api.ModuleUseStore
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope

/** Geteilte Bindungen und Transaktionssperren nutzen denselben Vorrat wie [MemoryUnitOfWork]. */
class MemoryModuleUseStore(
    private val database: MemoryDatabase,
    private val empty: (Transaction, String) -> Boolean,
) : ModuleUseStore {
    override fun bind(artifacts: Set<String>): ModuleUse {
        val keys = artifacts.sorted().map(::key)
        val binding = Binding(keys)
        for (key in keys) {
            if (!database.locks.tryAcquireShared(binding, key)) {
                binding.close()
                throw TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)
            }
        }
        return binding
    }

    override fun tryExclude(tx: Transaction, artifact: String): Boolean {
        val memory = installation(tx)
        return database.defect == Defect.MODULE_USE_IGNORED || database.locks.tryAcquireExclusive(memory, key(artifact))
    }

    override fun provenEmpty(tx: Transaction, artifact: String): Boolean {
        check(database.locks.holdsExclusive(installation(tx), key(artifact)))
        return empty(tx, artifact)
    }

    private fun installation(tx: Transaction): MemoryTransaction {
        if (tx.scope != TransactionScope.Installation) throw ScopeViolation()
        return tx.memory().also { require(it.database === database) }
    }

    private fun key(artifact: String) = Key("module-use", null, artifact)

    private inner class Binding(private val keys: List<Key>) : ModuleUse {
        private var closed = false

        override fun protect(tx: Transaction) {
            val memory = tx.memory()
            require(memory.database === database)
            for (key in keys) {
                if (!database.locks.tryAcquireShared(memory, key)) throw memory.abort(unavailable())
            }
            synchronized(this) {
                if (closed) throw memory.abort(unavailable())
            }
        }

        private fun unavailable() = TransactionFailed(TransactionFailed.Kind.UNAVAILABLE)

        override fun close() {
            synchronized(this) {
                if (closed) return
                closed = true
                database.locks.releaseAll(this)
            }
        }
    }
}
