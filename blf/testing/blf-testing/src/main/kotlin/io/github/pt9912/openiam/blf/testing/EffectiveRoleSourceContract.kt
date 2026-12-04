package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.EffectiveRole
import io.github.pt9912.openiam.blf.api.EffectiveRoleSource
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.UnendedAssignment
import io.github.pt9912.openiam.blf.api.UnitOfWork
import java.time.Instant
import java.util.UUID

/** Mittel des Aufrufers hinter dem Vertrag: die Rollen, Zuweisungen und offenen Anfragen eines Mandanten. */
interface RoleAssignments {
    /** Legt die Rolle [roleId] mit den freigegebenen [permissions] im Mandanten an. */
    fun defineRole(tenantId: TenantId, roleId: String, permissions: Set<String>)

    /** Weist [identityId] die Rolle zu; [assignmentId] nennt die Zuweisung, [validUntil] `null` ist unbefristet. */
    fun assign(
        tenantId: TenantId,
        identityId: UUID,
        roleId: String,
        assignmentId: String,
        validFrom: Instant,
        validUntil: Instant?,
    )

    /** Stellt für [identityId] eine offene Anfrage der Art `ASSIGN` auf die Rolle. */
    fun requestAssign(tenantId: TenantId, identityId: UUID, roleId: String, validFrom: Instant, validUntil: Instant?)
}

/** Aufbau der Fälle von `EffectiveRoleSource`: der Vertrag, die Quelle der Zuweisungen und die `UnitOfWork`. */
class EffectiveRoleSubject(
    val source: EffectiveRoleSource,
    val assignments: RoleAssignments,
    val unitOfWork: UnitOfWork,
)

/**
 * Fälle des Vertrags `EffectiveRoleSource` (`portId` [PORT_ID]) nach SPEC-388 Nr. 1 und SPEC-304 Nr. 1 (`ISO-01`).
 * `ISO-03` gilt nicht: Der Vertrag liest allein.
 */
object EffectiveRoleSourceContract {
    const val PORT_ID = "effective-role-source"
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private val start = Instant.parse("2030-01-01T00:00:00Z")
    private val at = Instant.parse("2030-01-02T00:00:00Z")
    private val inBoth = contractId(1)
    private val onlyInB = contractId(2)
    private val unknown = contractId(9)

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> EffectiveRoleSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(ContractCase("ISO-01", ::readsStayInTheTenant))

    private fun EffectiveRoleSubject.effective(tenantId: TenantId, identityId: UUID) =
        unitOfWork.read(tenantId) { tx -> source.effective(tx, tenantId, identityId, at) }

    private fun EffectiveRoleSubject.unended(tenantId: TenantId, identityId: UUID) =
        unitOfWork.read(tenantId) { tx -> source.unended(tx, tenantId, identityId) }

    private fun assignment(roleId: String, assignmentId: String?, permission: String, openRequest: Boolean) =
        UnendedAssignment(roleId, assignmentId, setOf(permission), start, null, openRequest)

    /**
     * `ISO-01`: dieselbe Rolle `r1` mit anderer Berechtigung und dieselbe Zuweisung `as-1` in A und B, eine zweite
     * Rolle, eine Zuweisung zu einer Identität und eine offene Anfrage allein in B. Unter A nennen `effective` und
     * `unended` allein die Einträge von A mit den Berechtigungen von A; für die Identität allein in B gleichen beide
     * der Antwort für eine unbekannte (LH-QA-07: „gleicht der auf ein nicht vorhandenes Objekt“). Die Form der
     * Einträge ist eine Lesart von SPEC-388 Nr. 1.
     */
    private fun readsStayInTheTenant(subject: EffectiveRoleSubject) = with(subject) {
        assignments.defineRole(A, "r1", setOf("p-a"))
        assignments.assign(A, inBoth, "r1", "as-1", start, null)
        assignments.defineRole(B, "r1", setOf("p-b"))
        assignments.defineRole(B, "r2", setOf("p-c"))
        assignments.assign(B, inBoth, "r1", "as-1", start, null)
        assignments.assign(B, inBoth, "r2", "as-2", start, null)
        assignments.assign(B, onlyInB, "r2", "as-3", start, null)
        assignments.requestAssign(B, inBoth, "r2", start, null)
        sameEntries("effective unter A", effective(A, inBoth), setOf(EffectiveRole("r1", "as-1", setOf("p-a"))))
        sameEntries(
            "effective unter B", effective(B, inBoth),
            setOf(EffectiveRole("r1", "as-1", setOf("p-b")), EffectiveRole("r2", "as-2", setOf("p-c"))),
        )
        sameEntries("effective unter A für eine Identität allein in B", effective(A, onlyInB), emptySet())
        sameEntries("effective unter A für eine unbekannte Identität", effective(A, unknown), emptySet())
        sameEntries("unended unter A", unended(A, inBoth), setOf(assignment("r1", "as-1", "p-a", false)))
        sameEntries(
            "unended unter B", unended(B, inBoth),
            setOf(
                assignment("r1", "as-1", "p-b", false), assignment("r2", "as-2", "p-c", false),
                assignment("r2", null, "p-c", true),
            ),
        )
        sameEntries("unended unter A für eine Identität allein in B", unended(A, onlyInB), emptySet())
        sameEntries("unended unter A für eine unbekannte Identität", unended(A, unknown), emptySet())
    }
}
