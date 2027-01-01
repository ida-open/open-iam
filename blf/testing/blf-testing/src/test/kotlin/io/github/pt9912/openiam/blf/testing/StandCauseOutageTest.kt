package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionFailed.Kind
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.MemoryPersistence
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class StandCauseOutageTest {
    private enum class Point {
        OPEN, UNLOCKED, STALE, EDGE, READ, COMMIT, EARLY, COLLISION, INSERT, ERASE, SCOPE, BAD_INSERT, BAD_UPDATE,
    }

    /** @spec SPEC-087 Die Anzeigen der Transaktion erreichen den Bericht auch aus einem erwarteten Fehlerzweig. */
    @Test
    fun `Ausfall der Transaktion bleibt beim Prüfen der Bestätigung sichtbar`() {
        val differences = mutableListOf<String>()
        for (point in Point.entries) for (kind in listOf(Kind.UNAVAILABLE, Kind.OUTCOME_UNKNOWN)) {
            val result = observe(point, kind)
            if (result.verdict != Verdict.ERROR || result.detail != "TransactionFailed: $kind") {
                differences += "$point $kind: ${result.verdict} ${result.detail}"
            }
        }
        assertEquals(emptyList<String>(), differences)
    }

    /** @spec SPEC-441 Nr. 2 d) Ein unerwarteter Konflikt ist keine Ausfallanzeige. */
    @Test
    fun `ein Konflikt beim Öffnen bleibt eine Vertragsverletzung`() {
        assertEquals(Verdict.FAIL, observe(Point.OPEN, Kind.CONFLICT).verdict)
    }

    /** @spec SPEC-087 Die zweite Fabrik und das Einspielen des Altbestands sind Mittel des Aufrufers. */
    @Test
    fun `auch der zusätzliche Aufbau kann die Bestätigung unbeobachtbar machen`() {
        val results = listOf(true, false).map { factory ->
            var count = 0
            val report = StandCauseStoreContract.run("fixture") {
                val subject = memory()
                if (++count != 2) subject else {
                    if (factory) error("Aufbau")
                    StandCauseStoreSubject(subject.unitOfWork, subject.store, subject.objects, subject.relations,
                        subject.timing) { _, _ -> error("Altbestand") }
                }
            }
            report.cases.single { it.fixtureId == "PERS-CT-29" }.verdict
        }
        assertEquals(listOf(Verdict.ERROR, Verdict.ERROR), results)
    }

    private fun memory() = MemoryPersistence(timing = MemoryContracts.fastTiming.onManualClock()).standCauseStore()

    private fun observe(point: Point, kind: Kind): CaseResult {
        val id = if (point == Point.SCOPE) "PERS-CT-18" else "PERS-CT-29"
        return StandCauseStoreContract.run("fault") { Probe(memory(), point, kind).subject() }
            .cases.single { it.fixtureId == id }
    }

    private class Probe(
        private val actual: StandCauseStoreSubject, private val point: Point, private val kind: Kind,
    ) : UnitOfWork, StandCauseStore by actual.store {
        private val caller = Thread.currentThread()
        private var unlocked = false
        private fun fail(at: Point) {
            if (point == at) throw TransactionFailed(kind)
        }

        fun subject() = StandCauseStoreSubject(this, this, objects, actual.relations, actual.timing, actual.legacyObject)

        override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
            if (unlocked) fail(Point.OPEN)
            return try {
                actual.unitOfWork.execute(scope, work)
            } catch (failure: IllegalStateException) {
                if (unlocked && Thread.currentThread() !== caller) fail(Point.COMMIT)
                throw failure
            }
        }

        override fun confirm(
            tx: Transaction, tenantId: TenantId, stand: StandKey, actors: CauseSet,
            confirmedFrom: ConfirmedFrom, expected: CauseSet,
        ) {
            try {
                actual.store.confirm(tx, tenantId, stand, actors, confirmedFrom, expected)
            } catch (failure: IllegalStateException) {
                unlocked = true
                fail(Point.UNLOCKED)
                throw failure
            } catch (failure: TransactionFailed) {
                fail(Point.STALE)
                throw failure
            }
        }

        override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?): CauseSet {
            if (tx.scope == TransactionScope.Tenant(ContractTenants.A) && tenantId == ContractTenants.B) fail(Point.SCOPE)
            if (stand is StandKey.Edges && usedVersion != null) fail(Point.EDGE)
            return actual.store.read(tx, tenantId, stand, usedVersion)
        }

        override fun confirmers(tx: Transaction, tenantId: TenantId, keys: List<StandKey>): List<ActorRecord> =
            try {
                actual.store.confirmers(tx, tenantId, keys)
            } catch (failure: IllegalStateException) {
                fail(Point.READ)
                throw failure
            }

        override fun lockForConfirm(tx: Transaction, tenantId: TenantId, keys: List<StandKey>): Map<StandKey, CauseSet> {
            if (Thread.currentThread() !== caller) fail(Point.EARLY)
            return try {
                actual.store.lockForConfirm(tx, tenantId, keys)
            } catch (failure: TransactionFailed) {
                fail(Point.COLLISION)
                throw failure
            }
        }

        override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int {
            if (limit == 0) fail(Point.ERASE)
            return actual.store.eraseTenant(tx, tenantId, limit)
        }

        private val objects = object : ObjectStore by actual.objects {
            override fun insert(
                tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
                equalityForms: Map<String, List<EqualityForm>>, causes: StandCauses,
            ) {
                try {
                    actual.objects.insert(tx, tenantId, instance, equalityForms, causes)
                } catch (failure: TransactionFailed) {
                    fail(Point.INSERT)
                    throw failure
                } catch (failure: IllegalArgumentException) {
                    fail(Point.BAD_INSERT)
                    throw failure
                }
            }

            override fun update(
                tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
                equalityForms: Map<String, List<EqualityForm>>, writtenProperties: Map<String, ObjectValue?>,
                causes: StandCauses,
            ): Boolean = try {
                actual.objects.update(tx, tenantId, instance, expectedVersion, equalityForms, writtenProperties, causes)
            } catch (failure: IllegalArgumentException) {
                fail(Point.BAD_UPDATE)
                throw failure
            }
        }
    }
}
