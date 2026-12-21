package io.github.pt9912.openiam.blf.api

/** Transaktionsgebundene Paketautorität aus einem erfolgreichen CounterStore-Erwerb (SPEC-005 Nr. 7 f)). */
class PackageHold private constructor(
    val tx: Transaction,
    val tenantId: TenantId,
    val packageId: String,
    val mode: CounterMode,
) {
    companion object {
        internal fun acquire(
            counters: CounterStore, tx: Transaction, tenantId: TenantId, packageId: String, mode: CounterMode,
        ): PackageHold {
            require(mode == CounterMode.SHARED || mode == CounterMode.EXCLUSIVE)
            if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
            counters.lock(tx, tenantId, CounterKey.Package(packageId), mode)
            return PackageHold(tx, tenantId, packageId, mode)
        }
    }
}

/** Der Ereigniseingang bindet den bereits vom Aufrufer gehaltenen Rights-Schlüssel derselben Transaktion erneut. */
class EventRightsHold private constructor(val tx: Transaction, val tenantId: TenantId) {
    companion object {
        internal fun acquire(counters: CounterStore, tx: Transaction, tenantId: TenantId): EventRightsHold {
            if (tx.scope != TransactionScope.Tenant(tenantId)) throw ScopeViolation()
            counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
            return EventRightsHold(tx, tenantId)
        }
    }
}

/** Die internen Erwerbswege der Paketaktivierung, Schrittausführung und Ereignisaufnahme. */
object PackageLockAuthority {
    fun shared(counters: CounterStore, tx: Transaction, tenantId: TenantId, packageId: String): PackageHold =
        PackageHold.acquire(counters, tx, tenantId, packageId, CounterMode.SHARED)

    fun exclusive(counters: CounterStore, tx: Transaction, tenantId: TenantId, packageId: String): PackageHold =
        PackageHold.acquire(counters, tx, tenantId, packageId, CounterMode.EXCLUSIVE)

    fun eventRights(counters: CounterStore, tx: Transaction, tenantId: TenantId): EventRightsHold =
        EventRightsHold.acquire(counters, tx, tenantId)
}
