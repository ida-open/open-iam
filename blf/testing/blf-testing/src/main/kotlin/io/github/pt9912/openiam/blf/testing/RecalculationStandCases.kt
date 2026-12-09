package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/** PERS-CT-25: Der Berechnungsstand ist je Attribut monoton und nach Mandant, Objekt und Paket getrennt. */
internal object RecalculationStandCases {
    fun completedSequences(subject: RecalculationStoreSubject) = with(subject) {
        val objectId = recalcObject(81)
        val otherObject = recalcObject(82)
        val packageId = RECALC_RULES.packageId
        val otherPackage = "rule-other"
        fun stored(tenant: TenantId, id: UUID, rulePackage: String) =
            unitOfWork.read(tenant) { store.completedSequences(it, tenant, id, rulePackage) }
        val high = 4L
        val low = 2L
        unitOfWork.inTenant(A) {
            store.recordCompletedSequence(it, A, objectId, packageId, setOf("first", "second"), low)
            store.recordCompletedSequence(it, A, objectId, packageId, setOf("first"), high)
            store.recordCompletedSequence(it, A, objectId, packageId, setOf("first"), high)
            store.recordCompletedSequence(it, A, objectId, otherPackage, setOf("first"), low)
        }
        unitOfWork.inTenant(B) { store.recordCompletedSequence(it, B, objectId, packageId, setOf("first"), low) }
        val expected = mapOf("first" to high, "second" to low)
        oracle(stored(A, objectId, packageId) == expected) { "die Folge ist je Attribut getrennt" }
        oracle(stored(A, otherObject, packageId).isEmpty()) { "eine Folge stammt aus einem anderen Objekt" }
        oracle(stored(A, objectId, otherPackage) == mapOf("first" to low)) { "die Folge ist je Paket getrennt" }
        oracle(stored(B, objectId, packageId) == mapOf("first" to low)) { "die Folge ist je Mandant getrennt" }
        val failure = runCatching {
            unitOfWork.inTenant(A) {
                store.recordCompletedSequence(it, A, objectId, packageId, setOf("first", "third"), low)
            }
        }.exceptionOrNull()
        oracle(failure is TransactionFailed && failure.kind == TransactionFailed.Kind.CONFLICT) {
            "eine höhere gespeicherte Folge führt zum Konflikt"
        }
        oracle(stored(A, objectId, packageId) == expected) { "Fortschreibung blieb teilweise sichtbar" }
    }
}
