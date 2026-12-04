package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.UUID

/** Mittel des Aufrufers hinter dem Vertrag: vorgemerkte Zugriffe und offene Anfragen `ASSIGN` auf Zugriffe. */
interface PlannedAccess {
    /** Merkt für [identityId] einen Zugriff vor, der die Beziehung [relation] ergibt. */
    fun reserve(tenantId: TenantId, identityId: UUID, relation: RelationRef)

    /** Stellt für [identityId] eine offene Anfrage `ASSIGN` auf einen Zugriff, der die Beziehung [relation] ergibt. */
    fun request(tenantId: TenantId, identityId: UUID, relation: RelationRef)
}

/** Aufbau der Fälle von `PlannedRelationSource`: der Vertrag, die Quelle der Vormerkungen und die `UnitOfWork`. */
class PlannedRelationSubject(
    val source: PlannedRelationSource,
    val access: PlannedAccess,
    val unitOfWork: UnitOfWork,
)

/**
 * Fälle des Vertrags `PlannedRelationSource` (`portId` [PORT_ID]) nach SPEC-388 Nr. 1 und SPEC-304 Nr. 1 (`ISO-01`).
 * `ISO-03` gilt nicht: Der Vertrag liest allein.
 */
object PlannedRelationSourceContract {
    const val PORT_ID = "planned-relation-source"
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val inBoth = contractId(1)
    private val onlyInB = contractId(2)
    private val unknown = contractId(9)
    private const val ACCESS = "contract-access"
    private const val OTHER_ACCESS = "contract-other-access"
    private val both = RelationRef(ACCESS, contractId(10), contractId(11))
    private val onlyReservedInB = RelationRef(ACCESS, contractId(10), contractId(12))
    private val onlyRequestedInB = RelationRef(OTHER_ACCESS, contractId(13), contractId(14))
    private val requestedInA = RelationRef(ACCESS, contractId(15), contractId(11))

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> PlannedRelationSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(ContractCase("ISO-01", ::readsStayInTheTenant))

    private fun PlannedRelationSubject.planned(tenantId: TenantId, identityId: UUID) =
        unitOfWork.read(tenantId) { tx -> source.planned(tx, tenantId, identityId) }

    /**
     * `ISO-01`: dieselbe Vormerkung in A und B, eine weitere Vormerkung, eine offene Anfrage und eine Vormerkung einer
     * Identität allein in B, in A eine offene Anfrage. Unter A nennt `planned` allein die Beziehungen aus A, je einmal;
     * für die Identität allein in B gleicht die Antwort der für eine unbekannte (LH-QA-07: „gleicht der auf ein nicht
     * vorhandenes Objekt“). Die Form der Antwort ist eine Lesart von SPEC-388 Nr. 1.
     */
    private fun readsStayInTheTenant(subject: PlannedRelationSubject) = with(subject) {
        access.reserve(A, inBoth, both)
        access.request(A, inBoth, requestedInA)
        access.reserve(B, inBoth, both)
        access.reserve(B, inBoth, onlyReservedInB)
        access.request(B, inBoth, onlyRequestedInB)
        access.reserve(B, onlyInB, onlyReservedInB)
        sameEntries("planned unter A", planned(A, inBoth), setOf(both, requestedInA))
        sameEntries("planned unter B", planned(B, inBoth), setOf(both, onlyReservedInB, onlyRequestedInB))
        sameEntries("planned unter B für die Identität allein in B", planned(B, onlyInB), setOf(onlyReservedInB))
        sameEntries("planned unter A für eine Identität allein in B", planned(A, onlyInB), emptySet())
        sameEntries("planned unter A für eine unbekannte Identität", planned(A, unknown), emptySet())
    }
}
