package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/**
 * Aufbau der Fälle von `TenantRegistry`: die `UnitOfWork` und der Speicher. Jeder Fall legt die Mandantensätze, die er
 * liest, mit `insert` im Geltungsraum der Installation an, auch die von [ContractTenants.A] und [ContractTenants.B],
 * und liest sie über `find` im Geltungsraum des Mandanten. Der Aufrufer hält diese Kennungen ohne Mandantensatz.
 */
class TenantRegistrySubject(
    val unitOfWork: UnitOfWork,
    val store: TenantRegistry,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `TenantRegistry` (`portId` [PORT_ID]) nach SPEC-441 Nr. 9 und SPEC-304 Nr. 1. */
object TenantRegistryContract {
    const val PORT_ID = "tenant-registry"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> TenantRegistrySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-11", ::recordsAndLocks),
        ContractCase("ISO-07", ::lockOfOneTenantLeavesTheOther),
    )

    /** Mandantensätze legt die Installation an; Lesen und Sperren laufen im Geltungsraum des Mandanten. */
    private fun TenantRegistrySubject.insert(vararg tenants: Tenant) =
        unitOfWork.execute(TransactionScope.Installation) { tx -> tenants.forEach { store.insert(tx, it) } }

    private fun TenantRegistrySubject.find(tenantId: TenantId, lock: LockMode = LockMode.NONE) =
        unitOfWork.read(tenantId) { tx -> store.find(tx, tenantId, lock) }

    /** Abbruch nach `insert` lässt keinen Mandantensatz; festgeschrieben ist er unverändert sichtbar. */
    private fun abortKeepsNothing(subject: TenantRegistrySubject) = with(subject) {
        val created = Tenant(A, TenantState.ACTIVE, 1)
        val write: (Transaction) -> Unit = { tx -> store.insert(tx, created) }
        abortAfterEachWrite(unitOfWork, TransactionScope.Installation, listOf(write), PORT_ID) { find(A) == null }
        insert(created)
        oracle(find(A) == created) { "der festgeschriebene Mandantensatz ist nicht unverändert sichtbar" }
    }

    private fun TenantRegistrySubject.lockSubject() = LockSubject(
        unitOfWork, A, timing, conflictAllowed = false, reentry = false,
        acquire = { tx, mode -> store.find(tx, A, mode) },
    )

    /**
     * Jeder Mandantensatz unverändert gelesen, Sperren halten einander an, Vorrang der wartenden ausschließlichen (Teil
     * von `PERS-CT-11`: ohne `update`, `version` und `locks`, die der Port nicht trägt).
     */
    private fun recordsAndLocks(subject: TenantRegistrySubject) = with(subject) {
        val stored = TenantState.entries.mapIndexed { index, state ->
            Tenant(TenantId("contract-state-${state.name.lowercase().replace('_', '-')}"), state, index + 1L)
        }
        insert(*stored.toTypedArray())
        for (tenant in stored) {
            for (mode in LockMode.entries) {
                oracle(find(tenant.tenantId, mode) == tenant) { "find mit $mode liest $tenant nicht unverändert" }
            }
        }
        insert(Tenant(A, TenantState.ACTIVE, 1))
        val locks = lockSubject()
        locks.sharedHoldsExclusive()
        locks.exclusiveHoldsShared()
        locks.exclusivePriority()
    }

    private fun lockOfOneTenantLeavesTheOther(subject: TenantRegistrySubject) = with(subject) {
        insert(Tenant(A, TenantState.ACTIVE, 1), Tenant(B, TenantState.ACTIVE, 1))
        suspendWaitsForRunningMutation(unitOfWork, store, timing)
    }
}

/**
 * `ISO-07` (SPEC-304 Nr. 1), soweit die Signaturen es tragen: Eine laufende Mutation unter A hält den
 * Mandantensatz geteilt;
 * die Sperre von A (ausschließlich) wartet auf sie, die von B nicht.
 */
internal fun suspendWaitsForRunningMutation(unitOfWork: UnitOfWork, store: TenantRegistry, timing: ContractTiming) {
    val running = Signal(timing)
    val commit = Signal(timing)
    val mutation = Background(timing) {
        unitOfWork.inTenant(A) { tx ->
            store.find(tx, A, LockMode.SHARED)
            running.release()
            commit.await()
        }
    }
    try {
        running.await()
        val suspendA = Background(timing) { unitOfWork.inTenant(A) { tx -> store.find(tx, A, LockMode.EXCLUSIVE) } }
        val suspendB = Background(timing) { unitOfWork.inTenant(B) { tx -> store.find(tx, B, LockMode.EXCLUSIVE) } }
        oracle(suspendB.outcome().isSuccess) { "die Sperre von B wartet auf die Mutation unter A" }
        oracle(suspendA.stillWaiting()) { "die Sperre von A wartet nicht auf die laufende Mutation unter A" }
        commit.release()
        mutation.result()
        suspendA.result()
    } finally {
        commit.release()
    }
}
