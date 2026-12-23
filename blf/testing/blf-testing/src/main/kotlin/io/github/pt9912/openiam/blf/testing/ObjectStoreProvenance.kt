package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import java.util.UUID

/**
 * Der Versionsvertrag von ObjectStore liest Altstände, eine vollständige leere und eine nichtleere Positionsmenge.
 * Der gescheiterte Schreibvorgang verwirft Version und Herkunft. Der andere Mandant sieht keine der Versionen.
 * Der Vertragsfall PERS-CT-20 bindet die Probe nach SPEC-441 Nr. 4 f) (5).
 */
internal fun ObjectStoreSubject.objectVersionProvenance() {
    val history = checkNotNull(versionProvenance) { "Versionsherkunft desselben Adapters fehlt" }
    val id = UUID(7, 37)
    val emptyId = UUID(7, 38)
    val first = contractObjectWith(id, 1, "eins")
    val old = contractObjectWith(id, 2, "zwei")
    val latest = contractObjectWith(id, 3, "drei")
    val empty = contractObjectWith(emptyId, 1, "").copy(typeId = OTHER_OBJECT_TYPE, properties = emptyMap())
    val causes = CauseSet.of(setOf(CauseOrigin.COMMAND), setOf(ActorRecord("probe", "vertrag")))
    val legacy = ObjectVersionProvenance(causes)
    val supplied = mutableSetOf("name")
    val known = legacy.copy(changedAttributeIds = setOf("name"))
    oracle(known.copy(causes = causes) == known) { "Kopie der Versionsherkunft verliert ihre Positionsmenge" }
    val noPositions = legacy.copy(changedAttributeIds = emptySet())
    unitOfWork.inTenant(A) { tx ->
        store.insertFixture(tx, A, first)
        check(store.updateFixture(tx, A, old, 1))
        history.record(tx, A, STORE_OBJECT_TYPE, id, 2, legacy)
        store.insertFixture(tx, A, empty)
        history.record(tx, A, OTHER_OBJECT_TYPE, emptyId, 1, noPositions)
    }
    val rollback = IllegalStateException("Probe-Rollback")
    val failure = runCatching { unitOfWork.inTenant(A) { tx ->
        check(store.updateFixture(tx, A, latest, 2))
        history.record(tx, A, STORE_OBJECT_TYPE, id, 3, known)
        throw rollback
    } }.exceptionOrNull()
    oracle(failure === rollback) { "Rollbackprobe erreichte den Schreibabschluss nicht" }
    val baseline = listOf(ObjectVersionWithProvenance(first, null), ObjectVersionWithProvenance(old, legacy))
    fun versions() = unitOfWork.read(A) { history.read(it, A, STORE_OBJECT_TYPE, id, 1, 4) }
    oracle(versions() == baseline) { "Rollback oder Altformen der Versionsherkunft abweichend" }
    unitOfWork.inTenant(A) { tx ->
        check(store.updateFixture(tx, A, latest, 2))
        history.record(tx, A, STORE_OBJECT_TYPE, id, 3, known.copy(changedAttributeIds = supplied))
    }
    supplied.clear()
    oracle(versions() == baseline + ObjectVersionWithProvenance(latest, known)) { "Geänderte Position nicht lesbar" }
    oracle(unitOfWork.read(A) { history.read(it, A, OTHER_OBJECT_TYPE, emptyId, 1, 1) } ==
        listOf(ObjectVersionWithProvenance(empty, noPositions))) { "Vollständige leere Menge fehlt" }
    oracle(unitOfWork.read(B) { history.read(it, B, STORE_OBJECT_TYPE, id, 1, 4) }.isEmpty()) {
        "Fremde Versionsherkunft lesbar"
    }
    unitOfWork.inTenant(A) { check(store.delete(it, A, STORE_OBJECT_TYPE, id, 3)) }
    oracle(versions().isEmpty()) { "Herkunft nach der Objektlöschung lesbar" }
}
