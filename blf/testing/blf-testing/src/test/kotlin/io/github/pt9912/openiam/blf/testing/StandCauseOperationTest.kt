package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.position
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class StandCauseOperationTest {
    private enum class Fault { OPEN_CONFIRM, OPEN_COMPARE, LOCK, OPEN_UPDATE, VALID_UNION, REPLACED, LATE }

    /**
     * @spec SPEC-087 Ein Fehler am zulässigen Aufruf bleibt ein Vertragsbruch.
     * @spec SPEC-441 Nr. 2 a) Die Abweisung muss vom geprüften Aufruf stammen und unverändert zurückkommen.
     */
    @Test
    fun `die erwartete Ausnahme am falschen Aufruf verletzt den Vertrag`() {
        val differences = mutableListOf<String>()
        for (fault in Fault.entries) {
            val report = StandCauseStoreContract.run("wrong-operation") {
                val subject = MemoryPersistence(timing = MemoryContracts.fastTiming.onManualClock()).standCauseStore()
                Probe(subject, fault).subject()
            }
            val id = if (fault == Fault.VALID_UNION) "PERS-CT-18" else "PERS-CT-29"
            val result = report.cases.single { it.fixtureId == id }
            if (result.verdict != Verdict.FAIL) differences += "$fault: ${result.verdict} ${result.detail}"
        }
        assertEquals(emptyList<String>(), differences)
    }

    private class Probe(
        private val actual: StandCauseStoreSubject, private val fault: Fault,
    ) : UnitOfWork, StandCauseStore by actual.store {
        private var next = false
        private var applied = false
        private var unlocked = false

        fun subject() = StandCauseStoreSubject(this, this, actual.objects, actual.relations, actual.timing,
            actual.legacyObject)

        private fun inject(at: Fault) {
            if (fault != at || applied) return
            applied = true
            if (fault == Fault.VALID_UNION) throw ScopeViolation()
            error(fault.name)
        }

        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            if (next) inject(fault)
            return try {
                actual.unitOfWork.execute(scope, work).also {
                    if (unlocked) inject(Fault.LATE)
                }
            } catch (failure: IllegalStateException) {
                if (unlocked) inject(Fault.REPLACED)
                throw failure
            }
        }

        override fun lockForConfirm(tx: Transaction, tenantId: TenantId, keys: List<StandKey>): Map<StandKey, CauseSet> {
            if (unlocked) inject(Fault.LOCK)
            val result = actual.store.lockForConfirm(tx, tenantId, keys)
            if (fault == Fault.OPEN_CONFIRM && keys == listOf(position)) next = true
            return result
        }

        override fun confirm(
            tx: Transaction, tenantId: TenantId, stand: StandKey, actors: CauseSet,
            confirmedFrom: ConfirmedFrom, expected: CauseSet,
        ) {
            try {
                actual.store.confirm(tx, tenantId, stand, actors, confirmedFrom, expected)
            } catch (failure: IllegalStateException) {
                unlocked = true
                if (fault == Fault.OPEN_COMPARE) next = true
                if (fault != Fault.LATE) throw failure
            }
        }

        override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?): CauseSet {
            val result = actual.store.read(tx, tenantId, stand, usedVersion)
            if (fault == Fault.OPEN_UPDATE && stand is StandKey.Position && stand.attributeId == "email") next = true
            return result
        }

        override fun unite(tx: Transaction, tenantId: TenantId, stand: StandKey, causes: CauseSet) {
            if (tenantId == ContractTenants.A && stand == position) inject(Fault.VALID_UNION)
            actual.store.unite(tx, tenantId, stand, causes)
        }
    }
}
