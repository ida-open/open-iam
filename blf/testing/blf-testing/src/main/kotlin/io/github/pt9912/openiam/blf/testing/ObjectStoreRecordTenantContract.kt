package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/**
 * Der Datensatz einer Schreiboperation von `ObjectStore` trägt den Mandanten des Arguments (SPEC-441 Nr. 2 g) (3));
 * `portId` [PORT_ID], Fixture-Kennung `OSR-CT-nn`. Eigene Datei neben [ObjectStoreContract], damit die Liste der
 * Kennungen von `object-store` bleibt.
 */
object ObjectStoreRecordTenantContract {
    const val PORT_ID = "object-store-record-tenant"

    /** Führt den Fall gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> ObjectStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, listOf(ContractCase("OSR-CT-01", ::refusesARecordOfAnotherTenant)))

    /**
     * `insert` und `update` mit einem `ObjectInstance` des Mandanten B im Mandanten A sind eine `ScopeViolation` ohne
     * Kennung in der Meldung, in `TENANT(A)` und in der Installation; der Zustand von A und B bleibt.
     */
    private fun refusesARecordOfAnotherTenant(subject: ObjectStoreSubject) = with(subject) {
        val own = contractId(70)
        val foreign = contractId(71)
        insert(A, own, "eigen")
        val recordOfB = contractObjectWith(foreign, 1, "fremd", tenantId = B)
        val updateOfB = contractObjectWith(own, 2, "fremd", tenantId = B)
        for (scope in listOf(TransactionScope.Tenant(A), TransactionScope.Installation)) {
            expectScopeViolation("insert mit dem Datensatz von B und tenantId A in $scope", listOf(B.value)) {
                unitOfWork.execute(scope) { tx -> store.insert(tx, A, recordOfB) }
            }
            expectScopeViolation("update mit dem Datensatz von B und tenantId A in $scope", listOf(B.value)) {
                unitOfWork.execute(scope) { tx -> store.update(tx, A, updateOfB, 1) }
            }
        }
        oracle(find(A, foreign) == null && find(B, foreign) == null) {
            "ein Datensatz mit fremdem Mandanten wurde gespeichert"
        }
        oracle(find(A, own) == contractObjectWith(own, 1, "eigen") && versions(A, own).size == 1) {
            "ein update mit fremdem Mandanten änderte das Objekt"
        }
    }
}
