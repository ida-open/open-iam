package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/**
 * Aufbau der Fälle von `RelationStore`: die `UnitOfWork` und der Speicher. Den Zustand stellt jeder Fall über `insert`
 * her und liest ihn über `bySource` und `byTarget`; der Aufrufer legt die Mandanten [ContractTenants.A] und
 * [ContractTenants.B] an.
 */
class RelationStoreSubject(val unitOfWork: UnitOfWork, val store: RelationStore)

/** Fälle des Ports `RelationStore` (`portId` [PORT_ID]) nach SPEC-441 Nr. 9 und SPEC-304 Nr. 1. */
object RelationStoreContract {
    const val PORT_ID = "relation-store"
    private const val TYPE = "contract-relation"
    private const val LIMIT = 100

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> RelationStoreSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("PERS-CT-01", ::abortKeepsNothing),
        ContractCase("PERS-CT-04", ::staleVersionIsRefused).partial(
            "nur die veraltete expectedVersion; ohne max und RELATION_INVALID für fehlendes Ziel (nicht im Port)",
        ),
        ContractCase("ISO-01", ::readsStayInTheTenant),
        ContractCase("ISO-03", ::deletesStayInTheTenant),
    )

    private fun relation(tenantId: TenantId, id: Long, source: Long, target: Long, version: Long = 1) =
        RelationInstance(tenantId, contractId(id), TYPE, contractId(source), contractId(target), version)

    private fun RelationStoreSubject.bySource(tenantId: TenantId, source: UUID) =
        unitOfWork.read(tenantId) { tx -> store.bySource(tx, tenantId, TYPE, source, null, LIMIT) }

    private fun RelationStoreSubject.byTarget(tenantId: TenantId, target: UUID) =
        unitOfWork.read(tenantId) { tx -> store.byTarget(tx, tenantId, TYPE, target, LIMIT) }

    /** Abbruch nach `insert` und nach `delete` lässt den Zustand vor der Transaktion; festgeschrieben ist sichtbar. */
    private fun abortKeepsNothing(subject: RelationStoreSubject) = with(subject) {
        val created = relation(A, 1, 10, 20)
        val insert: (Transaction) -> Unit = { tx -> store.insert(tx, A, created) }
        abortAfterEachWrite(unitOfWork, TransactionScope.Tenant(A), listOf(insert), "RelationStore") {
            bySource(A, created.sourceId).isEmpty() && byTarget(A, created.targetId).isEmpty()
        }
        unitOfWork.inTenant(A) { tx -> insert(tx) }
        oracle(bySource(A, created.sourceId) == listOf(created)) {
            "festgeschriebene Relation ist über bySource nicht sichtbar"
        }
        oracle(byTarget(A, created.targetId) == listOf(created)) {
            "festgeschriebene Relation ist über byTarget nicht sichtbar"
        }
        unitOfWork.abortAfter(TransactionScope.Tenant(A)) { tx ->
            oracle(store.delete(tx, A, TYPE, created.relationId, 1)) { "delete mit gültiger Version ist false" }
        }
        oracle(bySource(A, created.sourceId) == listOf(created)) { "abgebrochenes delete entfernte die Relation" }
    }

    /** Eine veraltete `expectedVersion` ergibt `false` ohne Wirkung (Teil von `PERS-CT-04`, Vermerk im Bericht). */
    private fun staleVersionIsRefused(subject: RelationStoreSubject) = with(subject) {
        val created = relation(A, 2, 11, 21, version = 2)
        unitOfWork.inTenant(A) { tx -> store.insert(tx, A, created) }
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.delete(tx, A, TYPE, created.relationId, 1)) { "delete mit veralteter Version ist true" }
        }
        oracle(bySource(A, created.sourceId) == listOf(created)) {
            "delete mit veralteter Version entfernte die Relation"
        }
        unitOfWork.inTenant(A) { tx ->
            oracle(store.delete(tx, A, TYPE, created.relationId, 2)) { "delete mit gültiger Version ist false" }
        }
        oracle(bySource(A, created.sourceId).isEmpty()) { "delete mit gültiger Version ließ die Relation stehen" }
    }

    /** Dieselbe Kennung und dieselben Enden in A und B, eine Relation nur in B; Lesen unter A. */
    private fun readsStayInTheTenant(subject: RelationStoreSubject) = with(subject) {
        val inA = relation(A, 3, 12, 22)
        val inB = relation(B, 3, 12, 22, version = 5)
        val onlyB = relation(B, 4, 13, 23)
        unitOfWork.inTenant(A) { tx -> store.insert(tx, A, inA) }
        unitOfWork.inTenant(B) { tx ->
            store.insert(tx, B, inB)
            store.insert(tx, B, onlyB)
        }
        oracle(bySource(A, inA.sourceId) == listOf(inA)) { "bySource unter A nennt nicht allein die Relation von A" }
        oracle(byTarget(A, inA.targetId) == listOf(inA)) { "byTarget unter A nennt nicht allein die Relation von A" }
        oracle(bySource(A, onlyB.sourceId).isEmpty()) { "bySource unter A nennt eine Relation, die nur B trägt" }
        oracle(byTarget(A, onlyB.targetId).isEmpty()) { "byTarget unter A nennt eine Relation, die nur B trägt" }
        oracle(bySource(B, inB.sourceId) == listOf(inB)) { "B ist nach dem Lesen unter A verändert" }
    }

    /** `delete` unter A mit einer Kennung, die nur B trägt, ist `false`, und B bleibt unverändert. */
    private fun deletesStayInTheTenant(subject: RelationStoreSubject) = with(subject) {
        val onlyB = relation(B, 5, 14, 24)
        unitOfWork.inTenant(B) { tx -> store.insert(tx, B, onlyB) }
        unitOfWork.inTenant(A) { tx ->
            oracle(!store.delete(tx, A, TYPE, onlyB.relationId, onlyB.version)) {
                "delete unter A entfernte eine Relation aus B"
            }
        }
        oracle(bySource(B, onlyB.sourceId) == listOf(onlyB)) { "B ist nach dem delete unter A verändert" }
    }
}
