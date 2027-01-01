package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.IntakeResult
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.checked

/** Calculation-Rolle des verifizierten Nachrichteneingangs. Die Quittung folgt dem Commit der Auftragsanlage. */
class CalculationBrokerRole(
    private val counters: CounterStore,
    private val tenants: TenantRegistry,
    objects: ObjectStoreReads,
    private val scheduler: RecalculationScheduler,
) : BrokerRoleHandler {
    private val objects = objects.checked()

    override fun beforeTrace(tx: Transaction, tenantId: TenantId) {
        counters.lock(tx, tenantId, CounterKey.Rights, CounterMode.SHARED)
    }

    override fun receive(tx: Transaction, event: VerifiedBrokerEvent): IntakeResult {
        val tenant = tenants.find(tx, event.tenantId, LockMode.SHARED)
        if (tenant?.state != TenantState.ACTIVE) return IntakeResult.RETRY
        scheduler.receive(tx, event, objects)
        return IntakeResult.ACKNOWLEDGE
    }
}
