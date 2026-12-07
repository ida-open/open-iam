package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ModuleContractAccess

/** Beobachtet die Datenzugriffe der Doubles ab Eintritt in die geprüfte Operation. */
internal class ModuleMemoryAccess(private val fault: ModuleScopeFault?) : ModuleContractAccess {
    private var count = 0L

    override fun accessCount(): Long = count

    fun touch() {
        count++
    }

    fun requireScope(operation: String, tx: Transaction, expected: TransactionScope) {
        if (tx.scope != expected) rejectScope(operation)
    }

    fun rejectScope(operation: String) {
        if (fault == ModuleScopeFault(operation, ModuleScopeViolation.IGNORED)) return
        if (fault == ModuleScopeFault(operation, ModuleScopeViolation.EARLY_ACCESS)) touch()
        throw ScopeViolation()
    }
}

internal enum class ModuleScopeViolation { IGNORED, EARLY_ACCESS }

internal data class ModuleScopeFault(val operation: String, val violation: ModuleScopeViolation)
