package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/**
 * Aufbau der Fälle von `ObjectStore`: die `UnitOfWork`, die ihn umschließt, und der Speicher. Den Zustand stellt jeder
 * Fall über `insert` her und liest ihn über `find`; der Aufrufer legt die Mandanten [ContractTenants.A] und
 * [ContractTenants.B] an.
 */
class ObjectStoreSubject(val unitOfWork: UnitOfWork, val store: ObjectStore)

/** Fälle des Ports `ObjectStore` (`portId` [PORT_ID]) nach SPEC-441 Nr. 9 und SPEC-304 Nr. 1. */
object ObjectStoreContract {
    const val PORT_ID = "object-store"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> ObjectStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-04", ::staleVersionIsRefused).partial(
            "nur die veraltete expectedVersion; ohne @Unique, delete, UNIQUENESS_VIOLATED und OBJECT_REFERENCED " +
                "(nicht im Port)",
        ),
        ContractCase("ISO-01", ::readsStayInTheTenant),
        ContractCase("ISO-03", ::changesStayInTheTenant),
    )

    private fun ObjectStoreSubject.find(tenantId: TenantId, id: UUID) =
        unitOfWork.read(tenantId) { tx -> store.find(tx, tenantId, OBJECT_TYPE, id, false) }

    /** Abbruch nach jedem Schreiben lässt nichts zurück; dieselben Schreibvorgänge festgeschrieben bleiben sichtbar. */
    private fun abortKeepsNothing(subject: ObjectStoreSubject) = with(subject) {
        val id = contractId(1)
        val writes = listOf<(Transaction) -> Unit>(
            { tx -> store.insert(tx, A, contractObject(id, 1, "eins")) },
            { tx -> oracle(store.update(tx, A, contractObject(id, 2, "zwei"), 1)) { "update mit gültiger Version" } },
            { tx -> oracle(store.update(tx, A, contractObject(id, 3, "drei"), 2)) { "update mit gültiger Version" } },
        )
        abortAfterEachWrite(unitOfWork, TransactionScope.Tenant(A), writes, "ObjectStore") { find(A, id) == null }
        unitOfWork.inTenant(A) { tx -> writes.forEach { it(tx) } }
        oracle(find(A, id) == contractObject(id, 3, "drei")) { "festgeschriebene Schreibvorgänge sind nicht sichtbar" }
        val kept = contractId(2)
        unitOfWork.inTenant(A) { tx -> store.insert(tx, A, contractObject(kept, 1, "bleibt")) }
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            oracle(store.update(tx, A, contractObject(kept, 2, "geändert"), 1)) { "update mit gültiger Version" }
        }
        oracle(find(A, kept) == contractObject(kept, 1, "bleibt")) { "abgebrochenes update blieb sichtbar" }
    }

    /** Eine veraltete `expectedVersion` ergibt `false` ohne Wirkung (Teil von `PERS-CT-04`, Vermerk im Bericht). */
    private fun staleVersionIsRefused(subject: ObjectStoreSubject) = with(subject) {
        val id = contractId(3)
        unitOfWork.inTenant(A) { tx -> store.insert(tx, A, contractObject(id, 1, "eins")) }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.update(tx, A, contractObject(id, 2, "zwei"), 1)) { "update mit gültiger Version ist false" }
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.update(tx, A, contractObject(id, 3, "drei"), 1)) { "update mit veralteter Version ist true" }
        }
        oracle(find(A, id) == contractObject(id, 2, "zwei")) { "update mit veralteter Version änderte den Stand" }
    }

    /** Ein Datensatz nur in B, ein weiterer mit derselben Kennung in A und B; Lesen unter A. */
    private fun readsStayInTheTenant(subject: ObjectStoreSubject) = with(subject) {
        val shared = contractId(4)
        val onlyB = contractId(5)
        unitOfWork.inTenant(A) { tx -> store.insert(tx, A, contractObject(shared, 1, "aus A")) }
        unitOfWork.inTenant(B) { tx ->
            store.insert(tx, B, contractObject(shared, 7, "aus B"))
            store.insert(tx, B, contractObject(onlyB, 1, "nur B"))
        }
        oracle(find(A, shared) == contractObject(shared, 1, "aus A")) { "unter A erscheint nicht der Stand von A" }
        oracle(find(A, onlyB) == null) { "die Kennung nur in B ist unter A nicht wie nicht vorhanden" }
        val forUpdate = unitOfWork.read(A) { tx -> store.find(tx, A, OBJECT_TYPE, onlyB, true) }
        oracle(forUpdate == null) { "find mit forUpdate unter A liefert die Kennung nur in B" }
    }

    /** `update` unter A mit einer Kennung, die nur B trägt, ist `false`, und B bleibt unverändert. */
    private fun changesStayInTheTenant(subject: ObjectStoreSubject) = with(subject) {
        val onlyB = contractId(6)
        unitOfWork.inTenant(B) { tx -> store.insert(tx, B, contractObject(onlyB, 1, "nur B")) }
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.update(tx, A, contractObject(onlyB, 2, "von A"), 1)) {
                "update unter A änderte eine Kennung, die nur B trägt"
            }
        }
        oracle(find(B, onlyB) == contractObject(onlyB, 1, "nur B")) { "B ist nach dem update unter A verändert" }
        oracle(find(A, onlyB) == null) { "unter A entstand ein Objekt mit der Kennung aus B" }
    }
}
