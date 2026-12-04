package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.OwnersOfRole
import io.github.pt9912.openiam.blf.api.Responsible
import io.github.pt9912.openiam.blf.api.ResponsibilitySource
import io.github.pt9912.openiam.blf.api.ResponsibleRole
import io.github.pt9912.openiam.blf.api.RolesOfIdentity
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.util.UUID

/** Mittel des Aufrufers hinter dem Vertrag: die Identitäten in den `owners` einer Rolle. */
interface Responsibilities {
    /** Nimmt [identityId] in die `owners` der Rolle auf; [dormant] heißt, die Beziehung ist ruhend. */
    fun addOwner(tenantId: TenantId, roleId: String, identityId: UUID, dormant: Boolean)
}

/** Aufbau der Fälle von `ResponsibilitySource`: der Vertrag, die Quelle der `owners` und die `UnitOfWork`. */
class ResponsibilitySubject(
    val source: ResponsibilitySource,
    val responsibilities: Responsibilities,
    val unitOfWork: UnitOfWork,
)

/**
 * Fälle des Vertrags `ResponsibilitySource` (`portId` [PORT_ID]) nach SPEC-388 Nr. 1 und SPEC-304 Nr. 1 (`ISO-01`).
 * `ISO-03` gilt nicht: Der Vertrag liest allein.
 */
object ResponsibilitySourceContract {
    const val PORT_ID = "responsibility-source"
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val first = contractId(1)
    private val second = contractId(2)
    private val third = contractId(3)
    private val unknown = contractId(9)
    private const val SHARED_ROLE = "role-shared"
    private const val ROLE_IN_B = "role-in-b"

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> ResponsibilitySubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(ContractCase("ISO-01", ::readsStayInTheTenant))

    private fun ResponsibilitySubject.owners(tenantId: TenantId, roleId: String) =
        unitOfWork.read(tenantId) { tx -> source.ownersOf(tx, tenantId, roleId) }

    private fun ResponsibilitySubject.roles(tenantId: TenantId, identityId: UUID) =
        unitOfWork.read(tenantId) { tx -> source.rolesOf(tx, tenantId, identityId) }

    private fun expectOwners(what: String, actual: OwnersOfRole, count: Long, owners: Set<Responsible>) {
        oracle(actual.count == count) { "$what nennt die Zahl ${actual.count}, erwartet $count" }
        sameEntries(what, actual.owners, owners)
    }

    private fun expectRoles(what: String, actual: RolesOfIdentity, count: Long, roles: Set<ResponsibleRole>) {
        oracle(actual.count == count) { "$what nennt die Zahl ${actual.count}, erwartet $count" }
        sameEntries(what, actual.roles, roles)
    }

    /**
     * `ISO-01`: dieselbe Rolle mit anderen Verantwortlichen und demselben Verantwortlichen einmal ruhend und einmal
     * nicht in A und B, eine Rolle allein in B. Unter A nennen `ownersOf` und `rolesOf` allein die Einträge von A, ihre
     * Zahl ebenso und das Kennzeichen ruhend das von A; für die Rolle allein in B und eine unbekannte Identität
     * gleicht die Antwort der für eine unbekannte Rolle bzw. Identität (LH-QA-07: „gleicht der auf ein nicht
     * vorhandenes Objekt“). Die Form der Antworten ist eine Lesart von SPEC-388 Nr. 1.
     */
    private fun readsStayInTheTenant(subject: ResponsibilitySubject) = with(subject) {
        responsibilities.addOwner(A, SHARED_ROLE, first, false)
        responsibilities.addOwner(A, SHARED_ROLE, second, true)
        responsibilities.addOwner(B, SHARED_ROLE, first, true)
        responsibilities.addOwner(B, SHARED_ROLE, third, false)
        responsibilities.addOwner(B, ROLE_IN_B, first, false)
        expectOwners(
            "ownersOf unter A", owners(A, SHARED_ROLE), 2, setOf(Responsible(first, false), Responsible(second, true)),
        )
        expectOwners(
            "ownersOf unter B", owners(B, SHARED_ROLE), 2, setOf(Responsible(first, true), Responsible(third, false)),
        )
        expectOwners("ownersOf unter A für eine Rolle allein in B", owners(A, ROLE_IN_B), 0, emptySet())
        expectOwners("ownersOf unter A für eine unbekannte Rolle", owners(A, "role-unknown"), 0, emptySet())
        expectRoles("rolesOf unter A", roles(A, first), 1, setOf(ResponsibleRole(SHARED_ROLE, false)))
        expectRoles(
            "rolesOf unter B", roles(B, first), 2,
            setOf(ResponsibleRole(SHARED_ROLE, true), ResponsibleRole(ROLE_IN_B, false)),
        )
        expectRoles("rolesOf unter A für die Identität allein in B", roles(A, third), 0, emptySet())
        expectRoles("rolesOf unter A für eine unbekannte Identität", roles(A, unknown), 0, emptySet())
    }
}
