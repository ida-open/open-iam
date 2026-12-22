package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantState
import java.time.Instant
import java.util.UUID

/**
 * Aufbau der Fälle von `UnitOfWork`: Sie ist allein Klammer; als Schreiber dient [objects], für die Sperre des
 * Mandanten [tenants], und [faults] ist die Fehlerinjektion des Aufrufers für den Commit. Der Aufrufer hält die
 * Mandanten [ContractTenants.A] und [ContractTenants.B] ohne Mandantensatz; `ISO-07` legt ihre Sätze mit
 * `tenants.insert` an.
 */
class UnitOfWorkSubject(
    val unitOfWork: UnitOfWork,
    val objects: ObjectStore,
    val tenants: TenantRegistry,
    val faults: ContractFaults,
    val timing: ContractTiming = ContractTiming(),
)

/** Fälle des Ports `UnitOfWork` (`portId` [PORT_ID]) nach SPEC-441 Nr. 2 und Nr. 9 und SPEC-304 Nr. 1. */
object UnitOfWorkContract {
    const val PORT_ID = "unit-of-work"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> UnitOfWorkSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-03", ::failedCommitIsNeverSuccess),
        ContractCase("ISO-07", ::suspendWaitsForTheMutation),
        ContractCase("PERS-CT-27", ::workRunsInTheCallingThread),
    )

    private fun UnitOfWorkSubject.find(id: UUID) =
        unitOfWork.read(A) { tx -> objects.find(tx, A, OBJECT_TYPE, id, false) }

    /** Abbruch von `work` nach jedem Schreiben verwirft alles; der Fehler erreicht den Aufrufer unverändert. */
    private fun abortKeepsNothing(subject: UnitOfWorkSubject) = with(subject) {
        val id = contractId(40)
        val writes = listOf<(Transaction) -> Unit>(
            { tx -> objects.insertFixture(tx, A, contractObject(id, 1, "eins")) },
            { tx ->
                oracle(objects.updateFixture(tx, A, contractObject(id, 2, "zwei"), 1)) { "update mit gültiger Version" }
            },
        )
        abortAfterEachWrite(unitOfWork, TransactionScope.Tenant(A), writes, PORT_ID) { find(id) == null }
        val result = unitOfWork.execute(TransactionScope.Tenant(A)) { tx ->
            writes.forEach { it(tx) }
            "ergebnis"
        }
        oracle(result == "ergebnis") { "execute gibt das Ergebnis von work nicht zurück" }
        oracle(find(id) == contractObject(id, 2, "zwei")) { "festgeschriebene Schreibvorgänge sind nicht sichtbar" }
    }

    /** Ein Fehler beim Commit ist `UNAVAILABLE` bzw. `OUTCOME_UNKNOWN`, nie Erfolg; bei `UNAVAILABLE` bleibt nichts. */
    private fun failedCommitIsNeverSuccess(subject: UnitOfWorkSubject) = with(subject) {
        val kinds = listOf(TransactionFailed.Kind.UNAVAILABLE, TransactionFailed.Kind.OUTCOME_UNKNOWN)
        for ((number, kind) in kinds.withIndex()) {
            val id = contractId(41L + number)
            faults.failNextCommit(kind)
            val attempt = runCatching {
                unitOfWork.inTenant(A) { tx -> objects.insertFixture(tx, A, contractObject(id, 1, "eins")) }
            }
            val failure = attempt.exceptionOrNull()
            oracle(failure is TransactionFailed && failure.kind == kind) {
                "Fehler beim Commit ($kind): ${failure ?: "execute kehrte zurück"}"
            }
            oracle(kind != TransactionFailed.Kind.UNAVAILABLE || find(id) == null) {
                "UNAVAILABLE ließ einen Schreibvorgang zurück"
            }
        }
        val after = contractId(43)
        unitOfWork.inTenant(A) { tx -> objects.insertFixture(tx, A, contractObject(after, 1, "danach")) }
        oracle(find(after) == contractObject(after, 1, "danach")) {
            "nach dem Fehler beim Commit arbeitet der Adapter nicht regulär"
        }
    }

    /**
     * `execute` aus einem eigenen Faden des Falls führt `work` in genau diesem Faden aus, je einmal unter dem Mandanten
     * [ContractTenants.A] und unter der Installation (SPEC-441 Nr. 2 a) und Nr. 9).
     */
    private fun workRunsInTheCallingThread(subject: UnitOfWorkSubject) = with(subject) {
        for (scope in listOf(TransactionScope.Tenant(A), TransactionScope.Installation)) {
            val (caller, worker) = Background(timing) {
                val caller = Thread.currentThread()
                caller to unitOfWork.execute(scope) { Thread.currentThread() }
            }.outcome().getOrThrow()
            oracle(worker === caller) {
                "work unter $scope lief im Faden ${worker.name}, nicht im Aufrufer ${caller.name}"
            }
        }
    }

    private fun suspendWaitsForTheMutation(subject: UnitOfWorkSubject) = with(subject) {
        unitOfWork.execute(TransactionScope.Installation) { tx ->
            tenants.insert(tx, Tenant(A, TenantState.ACTIVE, 1, Instant.EPOCH))
            tenants.insert(tx, Tenant(B, TenantState.ACTIVE, 1, Instant.EPOCH))
        }
        suspendWaitsForRunningMutation(unitOfWork, tenants, timing)
    }
}
