package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/**
 * Aufbau der Fälle von `CounterStore`: die `UnitOfWork` und der Speicher. Der Aufrufer legt die Mandanten
 * [ContractTenants.A] und [ContractTenants.B] in seiner Datenhaltung an und hält jeden Zähler auf 0.
 */
class CounterStoreSubject(
    val unitOfWork: UnitOfWork,
    val store: CounterStore,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `CounterStore` (`portId` [PORT_ID]) nach SPEC-441 Nr. 3 und Nr. 9 und SPEC-304 Nr. 1. */
object CounterStoreContract {
    const val PORT_ID = "counter-store"
    private val RIGHTS = CounterKey.Rights
    private val PACKAGE = CounterKey.Package("contract-package")
    private val ONLY_B = CounterKey.Package("contract-only-b")
    private val HELD = CounterKey.Package("contract-held")

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> CounterStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-02", ::advanceLocksAndComparesExpected),
        ContractCase("ISO-01", ::readsNeverCrossTenants),
        ContractCase("ISO-03", ::changesNeverCrossTenants),
    )

    private fun CounterStoreSubject.stand(tenantId: TenantId, counter: CounterKey): Long =
        unitOfWork.read(tenantId) { tx -> store.lock(tx, tenantId, counter, CounterMode.READ) }

    private fun CounterStoreSubject.advance(tenantId: TenantId, counter: CounterKey, times: Int) =
        unitOfWork.inTenant(tenantId) { tx -> repeat(times) { store.lock(tx, tenantId, counter, CounterMode.ADVANCE) } }

    /** Abbruch nach jedem `ADVANCE` lässt jeden Zähler auf 0; festgeschrieben ist der Stand sichtbar. */
    private fun abortKeepsNothing(subject: CounterStoreSubject) = with(subject) {
        val writes = listOf<(Transaction) -> Unit>(
            { tx -> store.lock(tx, A, RIGHTS, CounterMode.ADVANCE) },
            { tx -> store.lock(tx, A, PACKAGE, CounterMode.ADVANCE) },
        )
        abortAfterEachWrite(unitOfWork, TransactionScope.Tenant(A), writes, PORT_ID) {
            stand(A, RIGHTS) == 0L && stand(A, PACKAGE) == 0L
        }
        oracle(stand(A, CounterKey.Package("contract-never")) == 0L) { "ein nie erhöhter Zähler steht nicht auf 0" }
        unitOfWork.inTenant(A) { tx -> writes.forEach { it(tx) } }
        oracle(stand(A, RIGHTS) == 1L && stand(A, PACKAGE) == 1L) {
            "festgeschriebene Erhöhungen sind nicht sichtbar: ${stand(A, RIGHTS)}, ${stand(A, PACKAGE)}"
        }
    }

    /**
     * `PERS-CT-02`: Ein abweichendes `expected` ist `CONFLICT` ohne Wirkung, ein passendes erhöht; die zweite
     * Transaktion auf denselben Zähler liest nach dem Commit der ersten den neuen Stand oder ist `CONFLICT`; die
     * Sperren halten einander an, und eine wartende `ADVANCE` hat Vorrang vor später angefordertem `SHARED`.
     */
    private fun advanceLocksAndComparesExpected(subject: CounterStoreSubject) = with(subject) {
        expectedCompare()
        secondReadsNewStand()
        val locks = LockSubject(
            unitOfWork, A, timing, conflictAllowed = true, reentry = false,
            acquire = { tx, mode -> store.lock(tx, A, PACKAGE, counterMode(mode)) },
        )
        locks.sharedHoldsExclusive()
        locks.exclusiveHoldsShared()
        locks.exclusivePriority()
    }

    private fun counterMode(mode: LockMode) = when (mode) {
        LockMode.EXCLUSIVE -> CounterMode.ADVANCE
        LockMode.SHARED -> CounterMode.SHARED
        LockMode.NONE -> CounterMode.READ
    }

    private fun CounterStoreSubject.expectedCompare() {
        advance(A, RIGHTS, 1)
        for (mode in listOf(CounterMode.ADVANCE, CounterMode.SHARED, CounterMode.READ)) {
            for (expected in listOf(0L, 2L)) {
                val mismatch = runCatching {
                    unitOfWork.inTenant(A) { tx -> store.lock(tx, A, RIGHTS, mode, expected = expected) }
                }.exceptionOrNull()
                oracle(mismatch is TransactionFailed && mismatch.kind == TransactionFailed.Kind.CONFLICT) {
                    "$mode mit expected $expected bei Stand 1: ${mismatch ?: "kein Fehler"}"
                }
            }
        }
        oracle(stand(A, RIGHTS) == 1L) { "ein abgewiesenes expected änderte den Zähler auf ${stand(A, RIGHTS)}" }
        unitOfWork.inTenant(A) { tx -> store.lock(tx, A, RIGHTS, CounterMode.ADVANCE, expected = 1) }
        oracle(stand(A, RIGHTS) == 2L) { "ADVANCE mit passendem expected erhöhte nicht auf 2: ${stand(A, RIGHTS)}" }
    }

    private fun CounterStoreSubject.secondReadsNewStand() {
        val advanced = Signal(timing)
        val commit = Signal(timing)
        val first = Background(timing) {
            unitOfWork.inTenant(A) { tx ->
                store.lock(tx, A, HELD, CounterMode.ADVANCE)
                advanced.release()
                commit.await()
            }
        }
        try {
            advanced.await()
            val second = Background(timing) { arrival ->
                unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
                    arrival.reached()
                    store.lock(tx, A, HELD, CounterMode.SHARED)
                }
            }
            val waits = second.stillWaiting()
            oracle(waits || second.isConflict()) { "SHARED erhielt den Zähler, den ein ADVANCE noch hält" }
            commit.release()
            first.result()
            if (waits) {
                oracle(second.result() == 1L) { "die zweite Transaktion las nach dem Commit nicht den neuen Stand" }
            }
        } finally {
            commit.release()
        }
    }

    /** `ISO-01`: Zähler mit gleichem Schlüssel in A und B, einer nur in B; Lesen unter A. */
    private fun readsNeverCrossTenants(subject: CounterStoreSubject) = with(subject) {
        advance(A, PACKAGE, 2)
        advance(B, PACKAGE, 1)
        advance(B, ONLY_B, 3)
        oracle(stand(A, PACKAGE) == 2L) { "unter A steht der Zähler nicht auf dem Stand von A: ${stand(A, PACKAGE)}" }
        oracle(stand(B, PACKAGE) == 1L) { "unter B steht der Zähler nicht auf dem Stand von B: ${stand(B, PACKAGE)}" }
        oracle(stand(A, ONLY_B) == 0L) { "ein Zähler, den nur B trägt, steht unter A nicht auf 0: ${stand(A, ONLY_B)}" }
    }

    /**
     * `ISO-03`: Ändern und Löschen unter A mit Schlüsseln, die auch B trägt; B bleibt unverändert. `eraseTenant`
     * entfernt höchstens `limit` Zähler und nennt ihre Zahl.
     */
    private fun changesNeverCrossTenants(subject: CounterStoreSubject) = with(subject) {
        advance(B, ONLY_B, 5)
        advance(B, PACKAGE, 1)
        val mismatch = runCatching {
            unitOfWork.inTenant(A) { tx -> store.lock(tx, A, ONLY_B, CounterMode.ADVANCE, expected = 5) }
        }.exceptionOrNull()
        oracle(mismatch is TransactionFailed && mismatch.kind == TransactionFailed.Kind.CONFLICT) {
            "expected mit dem Stand von B unter A: ${mismatch ?: "kein Fehler"}"
        }
        advance(A, RIGHTS, 1)
        advance(A, PACKAGE, 1)
        advance(A, ONLY_B, 1)
        val erased = (0..3).map {
            unitOfWork.execute(TransactionScope.Tenant(A)) { tx -> store.eraseTenant(tx, A, 2) }
        }
        oracle(erased == listOf(2, 1, 0, 0)) { "eraseTenant mit limit 2 nannte $erased statt [2, 1, 0, 0]" }
        oracle(listOf(RIGHTS, PACKAGE, ONLY_B).all { stand(A, it) == 0L }) {
            "eraseTenant ließ einen Zähler von A stehen"
        }
        oracle(stand(B, ONLY_B) == 5L && stand(B, PACKAGE) == 1L) { "eraseTenant unter A änderte Zähler von B" }
    }
}
