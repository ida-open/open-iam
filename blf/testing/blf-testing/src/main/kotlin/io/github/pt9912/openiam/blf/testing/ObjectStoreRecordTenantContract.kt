package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B

/**
 * Der Datensatz einer Schreiboperation von `ObjectStore` trägt den Mandanten des Arguments (SPEC-441 Nr. 2 g) (3));
 * Teil des Falls `PERS-CT-18` von [ObjectStoreContract].
 */
internal object ObjectStoreRecordTenantContract {
    /**
     * `insert` und `update` mit einem `ObjectInstance` des Mandanten B im Mandanten A sind eine `ScopeViolation` ohne
     * Kennung in der Meldung, in `TENANT(A)` und in der Installation; der Zustand von A und B bleibt.
     */
    fun refusesARecordOfAnotherTenant(subject: ObjectStoreSubject) = with(subject) {
        val own = contractId(70)
        val foreign = contractId(71)
        insert(A, own, "eigen")
        val recordOfB = contractObjectWith(foreign, 1, "fremd", tenantId = B)
        val updateOfB = contractObjectWith(own, 2, "fremd", tenantId = B)
        for (scope in listOf(TransactionScope.Tenant(A), TransactionScope.Installation)) {
            expectScopeViolation("insert mit dem Datensatz von B und tenantId A in $scope", listOf(B.value)) {
                unitOfWork.execute(scope) { tx -> store.insertFixture(tx, A, recordOfB) }
            }
            expectScopeViolation("update mit dem Datensatz von B und tenantId A in $scope", listOf(B.value)) {
                unitOfWork.execute(scope) { tx -> store.updateFixture(tx, A, updateOfB, 1) }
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
