package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.OwnersOfRole
import io.github.pt9912.openiam.blf.api.Responsible
import io.github.pt9912.openiam.blf.api.ResponsibilitySource
import io.github.pt9912.openiam.blf.api.ResponsibleRole
import io.github.pt9912.openiam.blf.api.RolesOfIdentity
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.UUID

/** Stellungen der Owner-Principals einschließlich ihrer Zuordnung zu Identitäten. */
fun interface Responsibilities {
    /** Nimmt [principal] in die owners der Rolle auf und ordnet ihn [identityId] zu. */
    fun addOwner(tenantId: TenantId, roleId: String, principal: Actor, identityId: UUID, dormant: Boolean)
}

class ResponsibilitySubject(
    val source: ResponsibilitySource,
    val responsibilities: Responsibilities,
    val unitOfWork: UnitOfWork,
    val accesses: ModuleContractAccess,
)

/** Isolationsfall der ResponsibilitySource aus SPEC-304 Nr. 1. */
object ResponsibilitySourceContract {
    const val PORT_ID = "responsibility-source"
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val first = contractId(1)
    private val second = contractId(2)
    private val third = contractId(3)
    private val unknown = contractId(9)
    private val SHARED_ROLE = contractId(101).toString()
    private val ROLE_IN_B = contractId(102).toString()

    fun run(adapterId: String, factory: () -> ResponsibilitySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, listOf(ContractCase("ISO-01", ::isolation)))

    private fun ResponsibilitySubject.owners(tenantId: TenantId, roleId: String) =
        unitOfWork.read(tenantId) { tx -> source.ownersOf(tx, tenantId, roleId) }

    private fun ResponsibilitySubject.roles(tenantId: TenantId, identityId: UUID) =
        unitOfWork.read(tenantId) { tx -> source.rolesOf(tx, tenantId, identityId) }

    private fun expectOwners(what: String, actual: OwnersOfRole, owners: Set<Responsible>) {
        sameEntries(what, actual.owners, owners)
        oracle(actual.count == owners.size.toLong()) { "$what nennt die Zahl ${actual.count}, erwartet ${owners.size}" }
    }

    private fun expectRoles(what: String, actual: RolesOfIdentity, roles: Set<ResponsibleRole>) {
        sameEntries(what, actual.roles, roles)
        oracle(actual.count == roles.size.toLong()) { "$what nennt die Zahl ${actual.count}, erwartet ${roles.size}" }
    }

    private fun Responsibilities.owner(
        tenantId: TenantId,
        roleId: String,
        suffix: String,
        identity: UUID,
        dormant: Boolean,
    ) = addOwner(tenantId, roleId, Actor("contract-issuer", "contract-owner-$suffix"), identity, dormant)

    private fun isolation(subject: ResponsibilitySubject) = with(subject) {
        responsibilities.owner(A, SHARED_ROLE, "first", first, false)
        responsibilities.owner(A, SHARED_ROLE, "first-other", first, true)
        responsibilities.owner(A, SHARED_ROLE, "second", second, true)
        responsibilities.owner(B, SHARED_ROLE, "first", first, true)
        responsibilities.owner(B, SHARED_ROLE, "first-other", first, true)
        responsibilities.owner(B, SHARED_ROLE, "third", third, false)
        responsibilities.owner(B, ROLE_IN_B, "first", first, false)
        expectOwners(
            "ownersOf unter A", owners(A, SHARED_ROLE), setOf(Responsible(first, false), Responsible(second, true)),
        )
        expectOwners(
            "ownersOf unter B", owners(B, SHARED_ROLE), setOf(Responsible(first, true), Responsible(third, false)),
        )
        expectOwners(
            "ownersOf für die Rolle allein in B", owners(B, ROLE_IN_B), setOf(Responsible(first, false)),
        )
        expectOwners("ownersOf unter A für eine Rolle allein in B", owners(A, ROLE_IN_B), emptySet())
        expectOwners("ownersOf unter A für eine unbekannte Rolle", owners(A, contractId(109).toString()), emptySet())
        expectRoles("rolesOf unter A", roles(A, first), setOf(ResponsibleRole(SHARED_ROLE, false)))
        expectRoles(
            "rolesOf unter B", roles(B, first),
            setOf(ResponsibleRole(SHARED_ROLE, true), ResponsibleRole(ROLE_IN_B, false)),
        )
        expectRoles(
            "rolesOf für die Identität allein in B", roles(B, third), setOf(ResponsibleRole(SHARED_ROLE, false)),
        )
        expectRoles("rolesOf unter A für die Identität allein in B", roles(A, third), emptySet())
        expectRoles("rolesOf unter A für eine unbekannte Identität", roles(A, unknown), emptySet())
        unitOfWork.inTenant(A) { tx ->
            accesses.expectScopeRejection("ownersOf mit abweichendem Mandanten", A, B, SHARED_ROLE) {
                source.ownersOf(tx, B, SHARED_ROLE)
            }
            accesses.expectScopeRejection("rolesOf mit abweichendem Mandanten", A, B, first) {
                source.rolesOf(tx, B, first)
            }
        }
    }
}
