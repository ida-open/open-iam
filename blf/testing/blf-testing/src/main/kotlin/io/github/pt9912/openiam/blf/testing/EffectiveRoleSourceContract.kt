package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.RoleAssignmentCandidate
import io.github.pt9912.openiam.blf.api.RoleGrant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Instant
import java.util.UUID

/** Rollen, Zuweisungen und offene Anfragen in der Datenhaltung des Aufrufers. */
interface RoleAssignments {
    fun addIdentity(tenantId: TenantId, identityId: UUID)

    /** Legt eine Rolle mit den Berechtigungen ihres Lesestands an. */
    fun defineRole(tenantId: TenantId, roleId: String, permissions: Set<String>)

    /** Stellt eine nicht beendete Zuweisung her. */
    fun assign(
        tenantId: TenantId,
        identityId: UUID,
        roleId: String,
        assignmentId: String,
        validFrom: Instant,
        validTo: Instant?,
    )

    /** Stellt eine beendete Zuweisung her, auch wenn ihr Intervall den Prüfzeitpunkt einschließt. */
    fun assignEnded(
        tenantId: TenantId,
        identityId: UUID,
        roleId: String,
        assignmentId: String,
        validFrom: Instant,
        validTo: Instant?,
    ): Unit = throw UnsupportedOperationException("RoleAssignments.assignEnded fehlt in der Fixture")

    /** Stellt eine offene ASSIGN-Anfrage her, beantragt oder bereits freigegeben. */
    fun requestAssign(
        tenantId: TenantId,
        identityId: UUID,
        roleId: String,
        requestId: String,
        validFrom: Instant?,
        validTo: Instant?,
        approved: Boolean,
    )
}

class EffectiveRoleSubject(
    val source: EffectiveRoleSource,
    val assignments: RoleAssignments,
    val unitOfWork: UnitOfWork,
    val accesses: ModuleContractAccess,
)

/** Fälle der EffectiveRoleSource aus SPEC-304 Nr. 1: `ISO-01` und `ERS-CT-01`, der Zustand der Zuweisung. */
object EffectiveRoleSourceContract {
    const val PORT_ID = "effective-role-source"
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val start = Instant.parse("2030-01-01T00:00:00Z")
    private val end = Instant.parse("2030-01-02T00:00:00Z")
    private val later = Instant.parse("2030-01-03T00:00:00Z")
    private val inBoth = contractId(1)
    private val onlyInB = contractId(2)
    private val unknown = contractId(9)
    private val SHARED = contractId(101).toString()
    private val EXTRA = contractId(102).toString()
    private val REQUESTED = contractId(103).toString()
    private const val ASSIGNMENT = "contract-assignment"
    private const val EXTRA_ASSIGNMENT = "contract-extra-assignment"
    private val inA = setOf("p-a")
    private val inB = setOf("p-b")
    private val extras = setOf("p-c")
    private val liveRole = contractId(111).toString()
    private val endedRole = contractId(112).toString()
    private const val LIVE = "contract-live"
    private const val ENDED_OPEN = "contract-ended-open"
    private const val ENDED_BOUNDED = "contract-ended-bounded"

    fun run(adapterId: String, factory: () -> EffectiveRoleSubject): ContractReport =
        runCases(
            PORT_ID, adapterId, factory,
            listOf(ContractCase("ISO-01", ::isolation), ContractCase("ERS-CT-01", ::assignmentState)),
        )

    private fun EffectiveRoleSubject.effective(tenantId: TenantId, identityId: UUID, at: Instant) =
        unitOfWork.read(tenantId) { tx -> source.effective(tx, tenantId, identityId, at) }

    private fun EffectiveRoleSubject.unended(tenantId: TenantId, identityId: UUID) =
        unitOfWork.read(tenantId) { tx -> source.unended(tx, tenantId, identityId) }

    private fun EffectiveRoleSubject.populate() {
        assignments.addIdentity(A, inBoth)
        assignments.addIdentity(B, inBoth)
        assignments.addIdentity(B, onlyInB)
        assignments.defineRole(A, SHARED, inA)
        assignments.defineRole(A, EXTRA, extras)
        assignments.defineRole(A, REQUESTED, inA)
        assignments.assign(A, inBoth, SHARED, ASSIGNMENT, start, end)
        assignments.assign(A, inBoth, EXTRA, EXTRA_ASSIGNMENT, later, null)
        assignments.requestAssign(A, inBoth, REQUESTED, "contract-request-a", null, null, approved = false)
        assignments.defineRole(B, SHARED, inB)
        assignments.defineRole(B, EXTRA, extras)
        assignments.defineRole(B, REQUESTED, inB)
        assignments.assign(B, inBoth, SHARED, ASSIGNMENT, start, null)
        assignments.assign(B, inBoth, EXTRA, EXTRA_ASSIGNMENT, start, later)
        assignments.assign(B, onlyInB, EXTRA, "contract-assignment-b", start, later)
        assignments.requestAssign(B, inBoth, REQUESTED, "contract-request-b", later, null, approved = true)
    }

    private fun isolation(subject: EffectiveRoleSubject) = with(subject) {
        populate()
        expectedActive()
        expectedCandidates()
        sameEntries(
            "effective unter B für die Identität allein in B", effective(B, onlyInB, start),
            setOf(RoleGrant(EXTRA, "contract-assignment-b", extras)),
        )
        sameEntries(
            "unended unter B für die Identität allein in B", unended(B, onlyInB),
            setOf(RoleAssignmentCandidate.Assignment("contract-assignment-b", EXTRA, extras, start, later)),
        )
        listOf(onlyInB, unknown).forEach {
            sameEntries("effective unter A ohne Identität", effective(A, it, start), emptySet())
            sameEntries("unended unter A ohne Identität", unended(A, it), emptySet())
        }
        unitOfWork.inTenant(A) { tx ->
            accesses.expectScopeRejection("effective mit abweichendem Mandanten", A, B, inBoth, SHARED) {
                source.effective(tx, B, inBoth, start)
            }
            accesses.expectScopeRejection("unended mit abweichendem Mandanten", A, B, inBoth, SHARED) {
                source.unended(tx, B, inBoth)
            }
        }
    }

    private fun EffectiveRoleSubject.expectedActive() {
        val grantA = RoleGrant(SHARED, ASSIGNMENT, inA)
        sameEntries("effective unter A vor Beginn", effective(A, inBoth, start.minusSeconds(1)), emptySet())
        sameEntries("effective unter A am Beginn", effective(A, inBoth, start), setOf(grantA))
        sameEntries(
            "effective unter B am Beginn", effective(B, inBoth, start),
            setOf(RoleGrant(SHARED, ASSIGNMENT, inB), RoleGrant(EXTRA, EXTRA_ASSIGNMENT, extras)),
        )
        sameEntries("effective unter A vor Ende", effective(A, inBoth, end.minusSeconds(1)), setOf(grantA))
        sameEntries("effective unter A am Ende", effective(A, inBoth, end), emptySet())
    }

    private fun EffectiveRoleSubject.expectedCandidates() {
        sameEntries(
            "unended unter A", unended(A, inBoth),
            setOf(
                RoleAssignmentCandidate.Assignment(ASSIGNMENT, SHARED, inA, start, end),
                RoleAssignmentCandidate.Assignment(EXTRA_ASSIGNMENT, EXTRA, extras, later, null),
                RoleAssignmentCandidate.OpenAssignRequest("contract-request-a", REQUESTED, inA, null, null),
            ),
        )
        sameEntries(
            "unended unter B", unended(B, inBoth),
            setOf(
                RoleAssignmentCandidate.Assignment(ASSIGNMENT, SHARED, inB, start, null),
                RoleAssignmentCandidate.Assignment(EXTRA_ASSIGNMENT, EXTRA, extras, start, later),
                RoleAssignmentCandidate.OpenAssignRequest("contract-request-b", REQUESTED, inB, later, null),
            ),
        )
    }

    /**
     * `ERS-CT-01`: Unter A führt die Identität die Zuweisung `live` und zwei beendete, deren Intervalle den
     * Prüfzeitpunkt einschließen; unter B ist die Zuweisung mit der Kennung einer beendeten aus A nicht
     * beendet. `effective` und `unended` liefern allein die nicht beendete Zuweisung des aufgerufenen Mandanten.
     */
    private fun assignmentState(subject: EffectiveRoleSubject) = with(subject) {
        assignments.addIdentity(A, inBoth)
        assignments.addIdentity(B, inBoth)
        assignments.defineRole(A, liveRole, setOf("p-live"))
        assignments.defineRole(A, endedRole, setOf("p-ended"))
        assignments.defineRole(B, liveRole, setOf("p-live-b"))
        assignments.defineRole(B, endedRole, setOf("p-ended-b"))
        assignments.assign(A, inBoth, liveRole, LIVE, start, end)
        assignments.assignEnded(A, inBoth, endedRole, ENDED_OPEN, start, null)
        assignments.assignEnded(A, inBoth, liveRole, ENDED_BOUNDED, start, end)
        assignments.assign(B, inBoth, endedRole, ENDED_OPEN, start, null)
        val liveGrant = RoleGrant(liveRole, LIVE, setOf("p-live"))
        sameEntries(
            "effective unter A bei Beginn ohne beendete Zuweisungen", effective(A, inBoth, start), setOf(liveGrant),
        )
        sameEntries(
            "effective unter A vor Ende ohne beendete Zuweisungen", effective(A, inBoth, end.minusSeconds(1)),
            setOf(liveGrant),
        )
        sameEntries(
            "unended unter A ohne beendete Zuweisungen", unended(A, inBoth),
            setOf(RoleAssignmentCandidate.Assignment(LIVE, liveRole, setOf("p-live"), start, end)),
        )
        sameEntries(
            "effective unter B mit der Kennung einer beendeten Zuweisung aus A", effective(B, inBoth, start),
            setOf(RoleGrant(endedRole, ENDED_OPEN, setOf("p-ended-b"))),
        )
        sameEntries(
            "unended unter B mit der Kennung einer beendeten Zuweisung aus A", unended(B, inBoth),
            setOf(RoleAssignmentCandidate.Assignment(ENDED_OPEN, endedRole, setOf("p-ended-b"), start, null)),
        )
    }
}
