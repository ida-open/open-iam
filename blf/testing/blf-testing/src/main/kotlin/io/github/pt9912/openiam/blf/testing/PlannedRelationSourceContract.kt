package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.UUID

/** Vormerkungen und offene ASSIGN-Anfragen auf Zugriffe einschließlich ihrer beteiligten Objekte und Identitäten. */
interface PlannedAccess {
    fun reserve(tenantId: TenantId, identityId: UUID, relation: RelationRef)

    fun request(tenantId: TenantId, identityId: UUID, requestId: String, relation: RelationRef)
}

class PlannedRelationSubject(
    val source: PlannedRelationSource,
    val access: PlannedAccess,
    val unitOfWork: UnitOfWork,
    val accesses: ModuleContractAccess,
)

/** Isolationsfall der PlannedRelationSource aus SPEC-304 Nr. 1. */
object PlannedRelationSourceContract {
    const val PORT_ID = "planned-relation-source"
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val inBoth = contractId(1)
    private val onlyInB = contractId(2)
    private val unknown = contractId(9)
    private const val ACCESS = "contract-access"
    private const val OTHER_ACCESS = "contract-other-access"
    private const val SHARED_REQUEST = "contract-shared-request"
    private const val REQUEST_IN_B = "contract-request-in-b"
    private val both = RelationRef(ACCESS, inBoth, contractId(11))
    private val onlyReservedInB = RelationRef(ACCESS, inBoth, contractId(12))
    private val onlyRequestedInB = RelationRef(OTHER_ACCESS, inBoth, contractId(14))
    private val requestedInA = RelationRef(ACCESS, inBoth, contractId(15))
    private val reservedForIdentityInB = RelationRef(ACCESS, onlyInB, contractId(12))

    fun run(adapterId: String, factory: () -> PlannedRelationSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, listOf(ContractCase("ISO-01", ::isolation)))

    private fun PlannedRelationSubject.planned(tenantId: TenantId, identityId: UUID, excluded: String? = null) =
        unitOfWork.read(tenantId) { tx -> source.planned(tx, tenantId, identityId, excluded) }

    private fun isolation(subject: PlannedRelationSubject) = with(subject) {
        access.reserve(A, inBoth, both)
        access.request(A, inBoth, SHARED_REQUEST, requestedInA)
        access.request(B, inBoth, REQUEST_IN_B, both)
        access.reserve(B, inBoth, both)
        access.reserve(B, inBoth, onlyReservedInB)
        access.request(B, inBoth, SHARED_REQUEST, onlyRequestedInB)
        access.reserve(B, onlyInB, reservedForIdentityInB)
        sameEntries("planned unter A", planned(A, inBoth), setOf(both, requestedInA))
        sameEntries("planned unter B", planned(B, inBoth), setOf(both, onlyReservedInB, onlyRequestedInB))
        sameEntries("planned ohne die gemeinsame Anfrage unter A", planned(A, inBoth, SHARED_REQUEST), setOf(both))
        sameEntries(
            "planned ohne die gemeinsame Anfrage unter B", planned(B, inBoth, SHARED_REQUEST),
            setOf(both, onlyReservedInB),
        )
        sameEntries("planned mit Ausschluss allein in B", planned(A, inBoth, REQUEST_IN_B), setOf(both, requestedInA))
        sameEntries(
            "planned unter B mit unabhängig vorgemerkt bleibendem Tripel",
            planned(B, inBoth, REQUEST_IN_B), setOf(both, onlyReservedInB, onlyRequestedInB),
        )
        sameEntries("planned unter B für die Identität allein in B", planned(B, onlyInB), setOf(reservedForIdentityInB))
        sameEntries("planned unter A für eine Identität allein in B", planned(A, onlyInB), emptySet())
        sameEntries("planned unter A für eine unbekannte Identität", planned(A, unknown), emptySet())
        unitOfWork.inTenant(A) { tx ->
            accesses.expectScopeRejection("planned mit abweichendem Mandanten", A, B, inBoth, SHARED_REQUEST, ACCESS) {
                source.planned(tx, B, inBoth, SHARED_REQUEST)
            }
        }
    }
}
