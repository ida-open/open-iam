package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class StandCauseProgramErrorTest {
    private class AdapterError : RuntimeException()

    /** @spec SPEC-299 Nr. 2 c) PERS-CT-29 akzeptiert die eigene Ausnahme des Adapters ohne Fehlercode. */
    @Test
    fun `der Adapter bestimmt die Klasse seines Programmfehlers`() {
        run { throw AdapterError() }.assertPassed()
    }

    /** @spec SPEC-441 Nr. 2 a) Eine Lesung nach einem Konflikt scheitert mit einem Programmfehler. */
    @Test
    fun `die Ausnahme beim Abschluss verdeckt weder eine gelungene Lesung noch einen Fehlercode`() {
        for (report in listOf(run { emptyList() }, run { throw TransactionFailed(TransactionFailed.Kind.CONFLICT) })) {
            assertEquals(Verdict.FAIL, report.cases.single { it.fixtureId == "PERS-CT-29" }.verdict)
        }
    }

    /** @spec SPEC-299 Nr. 2 c) Die fehlende Beobachtbarkeit eines Aufrufs bleibt im Bericht sichtbar. */
    @Test
    fun `ein Ausfall bei der Lesung ist kein Programmfehler`() {
        val report = run { throw ContractError("Lesung nicht beobachtbar") }
        assertEquals(Verdict.ERROR, report.cases.single { it.fixtureId == "PERS-CT-29" }.verdict)
    }

    private fun run(afterAbort: () -> List<ActorRecord>) = StandCauseStoreContract.run("adapter") {
        val subject = MemoryPersistence(timing = MemoryContracts.fastTiming.onManualClock()).standCauseStore()
        val work = object : UnitOfWork {
            override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T = try {
                subject.unitOfWork.execute(scope, work)
            } catch (_: IllegalStateException) {
                throw AdapterError()
            }
        }
        val store = object : StandCauseStore by subject.store {
            override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?): CauseSet =
                try {
                    subject.store.read(tx, tenantId, stand, usedVersion)
                } catch (failure: IllegalArgumentException) {
                    if (usedVersion == null || stand is StandKey.Position) throw failure
                    throw AdapterError()
                }

            override fun confirm(
                tx: Transaction, tenantId: TenantId, stand: StandKey, actors: CauseSet,
                confirmedFrom: ConfirmedFrom, expected: CauseSet,
            ) {
                try {
                    subject.store.confirm(tx, tenantId, stand, actors, confirmedFrom, expected)
                } catch (_: IllegalStateException) {
                    throw AdapterError()
                }
            }

            override fun confirmers(tx: Transaction, tenantId: TenantId, keys: List<StandKey>): List<ActorRecord> =
                try {
                    subject.store.confirmers(tx, tenantId, keys)
                } catch (_: IllegalStateException) {
                    afterAbort()
                }
        }
        StandCauseStoreSubject(work, store, subject.objects, subject.relations, subject.timing, subject.legacyObject)
    }
}
