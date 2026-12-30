package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.ContractTenants.A
import io.github.pt9912.openiam.blf.testing.ContractTenants.B
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.MEMBER
import io.github.pt9912.openiam.blf.testing.StandCauseConfirmationFixture.Companion.TYPE

/** Nur die unverändert weitergegebene Ausnahme von [call] belegt dessen Abweisung (SPEC-441 Nr. 2 a)). */
internal fun UnitOfWork.rejectedStandCall(prepare: (Transaction) -> Unit = {}, call: (Transaction) -> Unit) {
    var rejection: Throwable? = null
    val propagated = observedFailure {
        inTenant(A) { tx ->
            prepare(tx)
            observedFailure { call(tx) }?.let {
                rejection = it
                throw it
            }
        }
    }
    oracle(propagated === rejection) {
        val found = propagated?.let { "${it::class.java.simpleName}: ${it.message}" } ?: "normale Rückkehr"
        "Abweisung des Speicheraufrufs fehlt oder wurde ersetzt: $found"
    }
    propagated?.let { throw it }
}

/** Vorzeitig beendete Arbeit meldet ihren eigenen Ausfall vor der Aussage über die Sperre. */
internal fun Background<*>.expectStandWait(what: String) {
    if (!stillWaiting()) {
        result()
        throw ContractViolation(what)
    }
}

internal fun StandCauseStoreSubject.installLegacy(tx: Transaction, instance: ObjectInstance) =
    fixtureCall { legacyObject(tx, instance) }

internal fun StandCauseStoreSubject.seedLegacy(tenantId: TenantId, id: Long = 1) =
    unitOfWork.inTenant(tenantId) { tx ->
        installLegacy(tx, ObjectInstance(tenantId, contractId(id), TYPE, "", 1,
            mapOf(MEMBER to TypedValue.Text("Bestand"))))
    }

internal fun StandCauseStoreSubject.setup(tenantId: TenantId) = unitOfWork.inTenant(tenantId) { tx ->
    store.recordSetup(tx, tenantId, TYPE, setOf(MEMBER, RELATION_MANY, "code"))
}

internal fun StandCauseStoreSubject.unite(tenantId: TenantId, stand: StandKey, causes: CauseSet) =
    unitOfWork.inTenant(tenantId) { tx -> store.unite(tx, tenantId, stand, causes) }

/** Schreibschritte für PERS-CT-29 mit getrennten Transaktionen je Aufruf von [StandCauseStoreSubject.unite]. */
internal class StandCauseConfirmationFixture(
    val subject: StandCauseStoreSubject,
    private val writer: CauseSet,
    private val approval: CauseSet,
    private val unknown: CauseSet,
) {
    companion object {
        const val TYPE = STORE_OBJECT_TYPE
        const val MEMBER = "name"
        const val ADDED = "later"
        val ID = contractId(1)
        val position = StandKey.Position(TYPE, ID, MEMBER)
        val anchor = StandKey.Position(TYPE, ID)
    }

    val neighbor = StandKey.Position(TYPE, ID, "code")
    val added = StandKey.Position(TYPE, ID, ADDED)
    val edge = StandKey.Edges(TYPE, ID, RELATION_MANY)

    /** [neighbor] behält die Ersatzmenge des Objekts. */
    fun writePositionsAndEdges() = with(subject) {
        unite(A, position, writer)
        unite(A, edge, writer)
        unite(A, added, approval)
    }

    val relation = RelationInstance(A, contractId(22), RELATION_MANY, contractId(20), contractId(21), 1)

    fun insertRelation() = with(subject) {
        seedLegacy(A, 20)
        seedLegacy(A, 21)
        setup(A)
        unitOfWork.inTenant(A) { tx -> relations.insert(tx, A, relation, writer) }
    }

    val assignment = StandKey.Assignments(contractId(10), contractId(11))
    val otherAssignment = StandKey.Assignments(assignment.identityId, contractId(12))

    fun setupAssignments() = with(subject) {
        for (tenantId in listOf(A, B)) {
            unitOfWork.inTenant(tenantId) { tx ->
                installLegacy(tx, ObjectInstance(tenantId, assignment.identityId, "identity", "", 1, emptyMap()))
                installLegacy(tx, ObjectInstance(tenantId, assignment.roleId, "role", "", 1, emptyMap()))
                installLegacy(tx, ObjectInstance(tenantId, otherAssignment.roleId, "role", "", 1, emptyMap()))
                store.recordSetup(tx, tenantId, "identity", emptySet())
                store.recordSetup(tx, tenantId, "role", emptySet())
            }
        }
    }

    fun writeAssignments() = with(subject) {
        unite(A, assignment, writer)
        unite(A, otherAssignment, approval)
        unite(B, assignment, approval)
    }

    val link = StandKey.Link(contractId(60))
    val laterLink = StandKey.Link(contractId(61))

    fun setupLinks() = with(subject) {
        for (tenantId in listOf(A, B)) {
            unitOfWork.inTenant(tenantId) { tx ->
                installLegacy(tx, ObjectInstance(tenantId, link.identityId, "identity", "", 1, emptyMap()))
            }
        }
        unitOfWork.inTenant(A) { tx -> store.recordSetup(tx, A, "identity", emptySet()) }
    }

    fun writeLinks() = with(subject) {
        unite(A, link, writer)
        unite(B, link, approval)
    }

    fun insertLaterIdentity(tx: Transaction) {
        subject.objects.insert(tx, A, ObjectInstance(A, laterLink.identityId, "identity", "", 1, emptyMap()),
            causes = mapOf("\$id" to writer))
    }

    val offers = StandKey.Offers(TYPE)
    val otherOffers = StandKey.Offers(OTHER_OBJECT_TYPE)

    fun writeOffers() = with(subject) {
        unite(A, offers, unknown)
        unite(A, otherOffers, approval)
        unite(B, offers, approval)
    }

    val nameProtection = StandKey.Protection(TYPE, MEMBER)
    val relationProtection = StandKey.Protection(TYPE, RELATION_MANY)
    val otherProtection = StandKey.Protection(OTHER_OBJECT_TYPE, MEMBER)

    fun writeProtection() = with(subject) {
        unite(A, nameProtection, writer)
        unite(A, relationProtection, approval)
        unite(A, otherProtection, unknown)
    }
}
