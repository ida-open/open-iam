package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/**
 * Aufbau der Fälle von `TenantRegistry`: die `UnitOfWork` und der Speicher. Jeder Fall legt die Mandantensätze, die er
 * liest, mit `insert` im Geltungsraum der Installation an, auch die von [ContractTenants.A] und [ContractTenants.B],
 * und liest sie über `find` im Geltungsraum des Mandanten (SPEC-441 Nr. 3 f)); weitere Kennungen der Fälle heißen
 * `contract-p`, `contract-q` und `contract-r`. Der Aufrufer hält alle diese Kennungen ohne Mandantensatz.
 */
class TenantRegistrySubject(
    val unitOfWork: UnitOfWork,
    val store: TenantRegistry,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `TenantRegistry` (`portId` [PORT_ID]) nach SPEC-441 Nr. 9 und SPEC-304 Nr. 1. */
object TenantRegistryContract {
    const val PORT_ID = "tenant-registry"
    private val P = TenantId("contract-p")
    private val Q = TenantId("contract-q")
    private val R = TenantId("contract-r")

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> TenantRegistrySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-11", ::recordsLocksAndScopes).partial(
            "ohne update, version und locks (nicht im Port)",
        ),
        ContractCase("ISO-07", ::lockOfOneTenantLeavesTheOther).partial(
            "ohne den Zustandswechsel SUSPEND (TenantRegistry.update ist nicht im Port)",
        ),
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

    private fun recordsLocksAndScopes(subject: TenantRegistrySubject) {
        recordsAndLocks(subject)
        scopesAndOrder(subject)
    }

    /** Die Operation endet mit einem Fehler nach SPEC-441 Nr. 2 g), der den Mandanten [foreign] nicht nennt. */
    private fun expectScopeError(what: String, foreign: TenantId, call: () -> Unit) {
        val failure = runCatching(call).exceptionOrNull()
        oracle(failure != null && failure !is TransactionFailed && failure !is ContractError) {
            "$what: " + (failure?.let { "Ausnahme ${it::class.java.simpleName} statt eines Fehlers des Geltungsraums" }
                ?: "kein Fehler des Geltungsraums")
        }
        oracle(!failure?.message.orEmpty().contains(foreign.value)) { "$what: die Meldung nennt den fremden Mandanten" }
    }

    /**
     * Geltungsraum nach SPEC-441 Nr. 3 f): `find` in der Installation für jeden Satz, im Mandanten für dessen Satz,
     * ebenso `insert` mit `tenant.tenantId`; `list` allein in der Installation, aufsteigend nach der UTF-8-Bytefolge.
     */
    private fun scopesAndOrder(subject: TenantRegistrySubject) = with(subject) {
        val own = Tenant(P, TenantState.ACTIVE, 1)
        val other = Tenant(Q, TenantState.SUSPENDED, 2)
        insert(own, other)
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            oracle(store.find(tx, P, LockMode.NONE) == own) { "find in der Installation liefert nicht den Satz von P" }
            oracle(store.find(tx, Q, LockMode.NONE) == other) {
                "find in der Installation liefert nicht den Satz von Q"
            }
        }
        oracle(find(P) == own) { "find im Mandanten P liefert nicht dessen Satz" }
        expectScopeError("find des Satzes von Q im Mandanten P", Q) {
            unitOfWork.read(P) { tx -> store.find(tx, Q, LockMode.NONE) }
        }
        val third = Tenant(R, TenantState.ACTIVE, 1)
        expectScopeError("insert des Satzes von R im Mandanten P", R) {
            unitOfWork.execute(TransactionScope.Tenant(P)) { tx -> store.insert(tx, third) }
        }
        oracle(find(R) == null) { "insert im falschen Geltungsraum legte einen Satz an" }
        unitOfWork.execute(TransactionScope.Tenant(R)) { tx -> store.insert(tx, third) }
        oracle(find(R) == third) { "insert des eigenen Satzes im Mandanten liefert ihn nicht" }
        expectScopeError("list im Mandanten P", Q) {
            unitOfWork.execute(TransactionScope.Tenant(P)) { tx -> store.list(tx, null) }
        }
        orderedList(subject)
    }

    private fun orderedList(subject: TenantRegistrySubject) = with(subject) {
        val ids = listOf("0num", "Zeta", "_under", "alpha", "-dash")
        insert(*ids.mapIndexed { index, id -> Tenant(TenantId(id), TenantState.entries[index % 4], 1) }.toTypedArray())
        val all = unitOfWork.execute(TransactionScope.Installation) { tx -> store.list(tx, null) }
        val mine = all.map { it.tenantId.value }.filter { it in ids }
        oracle(mine == listOf("-dash", "0num", "Zeta", "_under", "alpha")) {
            "list ordnet nicht nach der Bytefolge: $mine"
        }
        oracle(TenantState.DELETED in all.map { it.state }) { "list ohne state liefert die Sätze in DELETED nicht" }
        val suspended = unitOfWork.execute(TransactionScope.Installation) { tx ->
            store.list(tx, TenantState.SUSPENDED)
        }
        oracle(suspended.isNotEmpty() && suspended.all { it.state == TenantState.SUSPENDED }) {
            "list mit state liefert nicht allein die Sätze dieses Zustands"
        }
        val expectedSuspended = all.filter { it.state == TenantState.SUSPENDED }.map { it.tenantId.value }
        oracle(suspended.map { it.tenantId.value } == expectedSuspended) {
            "list mit state ordnet nicht wie list ohne"
        }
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
        val suspendA = Background(timing) { arrival ->
            unitOfWork.inTenant(A) { tx ->
                arrival.reached()
                store.find(tx, A, LockMode.EXCLUSIVE)
            }
        }
        val suspendB = Background(timing) { unitOfWork.inTenant(B) { tx -> store.find(tx, B, LockMode.EXCLUSIVE) } }
        oracle(suspendB.outcomeWhileHeld("die Sperre von B wartet auf die Mutation unter A").isSuccess) {
            "die Sperre von B endete mit einem Fehler"
        }
        oracle(suspendA.stillWaiting()) { "die Sperre von A wartet nicht auf die laufende Mutation unter A" }
        commit.release()
        mutation.result()
        suspendA.result()
    } finally {
        commit.release()
    }
}
