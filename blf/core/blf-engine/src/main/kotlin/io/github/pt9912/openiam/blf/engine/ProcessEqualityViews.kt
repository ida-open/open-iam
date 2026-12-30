package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PolicyDataSource
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork

/**
 * Die Transaktion gilt im ausführenden Thread (SPEC-441 Nr. 2 b)). Ihre Sicht entsteht beim ersten stabilen
 * Vergleich. Sie hält die Transaktion und endet deshalb mit der Arbeit, auch beim Abbruch (SPEC-238 Nr. 1 a)).
 */
internal class ProcessEqualityViews(
    private val stands: RuleStands,
    private val source: PolicyDataSource?,
    private val forms: QueryForms? = null,
) {
    private class Work(val tx: Transaction, val tenantId: TenantId, val equality: ProtectedEquality)

    private val current = ThreadLocal<Work>()

    fun bind(delegate: UnitOfWork) = object : UnitOfWork {
        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T = delegate.execute(scope) { tx ->
            if (scope is TransactionScope.Tenant) within(tx, scope.tenantId, work) else work(tx)
        }
    }

    private fun <T> within(tx: Transaction, tenantId: TenantId, work: (Transaction) -> T): T {
        val previous = current.get()
        current.set(Work(tx, tenantId, create(tx, tenantId)))
        return try {
            work(tx)
        } finally {
            if (previous == null) current.remove() else current.set(previous)
        }
    }

    fun equality(tx: Transaction, tenantId: TenantId): ProtectedEquality =
        current.get()?.takeIf { it.tx === tx && it.tenantId == tenantId }?.equality ?: create(tx, tenantId)

    private fun create(tx: Transaction, tenantId: TenantId): ProtectedEquality {
        val view by lazy(LazyThreadSafetyMode.NONE) {
            val data = source ?: throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
            data.view(tx, TransactionScope.Tenant(tenantId), null)
        }
        return ProtectedEquality(stands, clearForms = { clear ->
            val lookup = forms ?: throw BlfException(ErrorCode.PSEUDONYMIZATION_UNAVAILABLE)
            lookup.forms(tx, clear.attribute, clear.mode, clear.text)
        }) { operand ->
            view.valueEqualityForms(operand.resource.typeId, operand.resource.id, operand.name, operand.value.form)
        }
    }
}
