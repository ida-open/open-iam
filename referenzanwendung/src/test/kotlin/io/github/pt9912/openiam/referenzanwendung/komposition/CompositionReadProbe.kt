package io.github.pt9912.openiam.referenzanwendung.komposition

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork

internal class CompositionReadProbe(private val tenants: List<Tenant>) : UnitOfWork, TenantRegistry {
    val transactions = mutableListOf<Transaction>()
    val lists = mutableListOf<Pair<Transaction, TenantState?>>()
    val finds = mutableListOf<Find>()

    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        val transaction = SnapshotTransaction(scope)
        transactions += transaction
        return work(transaction)
    }

    override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
        finds += Find(tx, tenantId, lock)
        return tenants.singleOrNull { it.tenantId == tenantId }
    }

    override fun list(tx: Transaction, state: TenantState?): List<Tenant> {
        lists += tx to state
        return if (state == null) tenants else tenants.filter { it.state == state }
    }

    override fun insert(tx: Transaction, tenant: Tenant) = throw AssertionError("Die Komposition liest den Mandantenstand")

    override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long) =
        throw AssertionError("Die Komposition liest den Mandantenstand")

    data class Find(val transaction: Transaction, val tenantId: TenantId, val lock: LockMode)

    private class SnapshotTransaction(override val scope: TransactionScope) : Transaction
}
