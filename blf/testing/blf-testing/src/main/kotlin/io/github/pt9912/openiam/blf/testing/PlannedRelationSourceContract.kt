package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Instant
import java.util.UUID

/** Vormerkungen und offene ASSIGN-Anfragen auf Zugriffe einschließlich ihrer beteiligten Objekte und Identitäten. */
interface PlannedAccess {
    /** `contract-other-access` endet am 2029-01-02T00:00:00Z, `contract-access` eine Sekunde danach. */
    fun reserve(tenantId: TenantId, identityId: UUID, relation: RelationRef)

    fun request(tenantId: TenantId, identityId: UUID, requestId: String, relation: RelationRef)

    /** Stellt einen bestehenden Zugriff her, der nicht mehr vorgemerkt ist. */
    fun reserveExisting(tenantId: TenantId, identityId: UUID, relation: RelationRef): Unit =
        throw UnsupportedOperationException("PlannedAccess.reserveExisting fehlt in der Fixture")

    /** Stellt einen beendeten Zugriff her. */
    fun reserveEnded(tenantId: TenantId, identityId: UUID, relation: RelationRef): Unit =
        throw UnsupportedOperationException("PlannedAccess.reserveEnded fehlt in der Fixture")
}

class PlannedRelationSubject(
    val source: PlannedRelationSource,
    val access: PlannedAccess,
    val unitOfWork: UnitOfWork,
    val accesses: ModuleContractAccess,
)

/** Fälle der PlannedRelationSource aus SPEC-304 Nr. 1: `ISO-01` und `PRS-CT-01`, der Zustand des Zugriffs. */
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
    private val at = Instant.parse("2029-01-02T00:00:00Z")
    private val atEnd = RelationRef(OTHER_ACCESS, inBoth, contractId(24))
    private val scheduled = RelationRef(ACCESS, inBoth, contractId(21))
    private val existing = RelationRef(ACCESS, inBoth, contractId(22))
    private val ended = RelationRef(ACCESS, inBoth, contractId(23))

    fun run(adapterId: String, factory: () -> PlannedRelationSubject): ContractReport =
        runCases(
            PORT_ID, adapterId, factory,
            listOf(ContractCase("ISO-01", ::isolation), ContractCase("PRS-CT-01", ::accessState)),
        )

    private fun PlannedRelationSubject.planned(tenantId: TenantId, identityId: UUID, excluded: String? = null) =
        unitOfWork.read(tenantId) { tx -> source.planned(tx, tenantId, identityId, excluded, at) }

    private fun isolation(subject: PlannedRelationSubject) = with(subject) {
        fixtureCall {
            access.reserve(A, inBoth, both)
            access.request(A, inBoth, SHARED_REQUEST, requestedInA)
            access.request(B, inBoth, REQUEST_IN_B, both)
            access.reserve(B, inBoth, both)
            access.reserve(B, inBoth, onlyReservedInB)
            access.request(B, inBoth, SHARED_REQUEST, onlyRequestedInB)
            access.reserve(B, onlyInB, reservedForIdentityInB)
        }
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
                source.planned(tx, B, inBoth, SHARED_REQUEST, at)
            }
        }
    }

    /**
     * `PRS-CT-01`: Unter A ist `scheduled` vorgemerkt, `existing` besteht und `ended` ist beendet; unter B tragen
     * dieselben Zugriffe andere Zustände. `planned` liefert allein die vorgemerkten Zugriffe des aufgerufenen
     * Mandanten vor ihrem Ende.
     */
    private fun accessState(subject: PlannedRelationSubject) = with(subject) {
        fixtureCall {
            access.reserve(A, inBoth, scheduled)
            access.reserve(A, inBoth, atEnd)
            access.reserveExisting(A, inBoth, existing)
            access.reserveEnded(A, inBoth, ended)
            access.reserveExisting(B, inBoth, scheduled)
            access.reserve(B, inBoth, existing)
            access.reserve(B, inBoth, ended)
        }
        sameEntries("planned unter A ohne bestehende und beendete Zugriffe", planned(A, inBoth), setOf(scheduled))
        val beforeEnd = unitOfWork.read(A) { tx -> source.planned(tx, A, inBoth, null, at.minusSeconds(1)) }
        sameEntries("planned vor dem Ende", beforeEnd, setOf(scheduled, atEnd))
        sameEntries(
            "planned unter B mit den Zuständen aus A vertauscht", planned(B, inBoth), setOf(existing, ended),
        )
    }
}
