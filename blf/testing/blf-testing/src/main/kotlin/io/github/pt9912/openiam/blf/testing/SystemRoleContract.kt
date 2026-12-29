package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.SystemRole
import io.github.pt9912.openiam.blf.api.SystemRoleProvider
import io.github.pt9912.openiam.blf.api.TenantId

/** Mittel des Aufrufers hinter dem Port: die Quelle der Zuteilung und ihre Erreichbarkeit. */
interface SystemRoleAssignments {
    /** Teilt dem Principal im Mandanten die Systemrolle `security-officer` zu. */
    fun assign(tenantId: TenantId, issuer: String, principalId: String)

    /** Entzieht die Zuteilung; eine nicht erteilte lässt der Aufruf unberührt. */
    fun revoke(tenantId: TenantId, issuer: String, principalId: String)

    /** Macht die Quelle der Zuteilung erreichbar oder nicht (SPEC-087: Fehlerinjektion). */
    fun setReachable(reachable: Boolean)
}

/** Aufbau der Fälle von `SystemRoleProvider`: der Port und die Quelle der Zuteilung dahinter. */
class SystemRoleSubject(val provider: SystemRoleProvider, val assignments: SystemRoleAssignments) :
    ContractEnvironment by environmentOf(assignments)

/**
 * Fälle des Ports `SystemRoleProvider` (`portId` [PORT_ID]) nach SPEC-500 (`SRP-CT`), SPEC-382 Nr. 3 und
 * SPEC-304 Nr. 1 (`ISO-01`, `ISO-03`).
 */
object SystemRoleContract {
    const val PORT_ID = "system-role"
    private val A = ContractTenants.A
    private val B = ContractTenants.B
    private const val ISSUER = "https://idp.contract.example"
    private const val OTHER_ISSUER = "https://other.contract.example"
    private val officer = setOf(SystemRole.SECURITY_OFFICER)

    /** Führt die Fälle gegen den Adapter [adapterId] aus; [factory] liefert je Fall einen frischen Aufbau. */
    fun run(adapterId: String, factory: () -> SystemRoleSubject): ContractReport =
        runCases(PORT_ID, adapterId, factory, cases)

    private val cases = listOf(
        ContractCase("SRP-CT-01", ::grantsOnlyTheAssignedPrincipal),
        ContractCase("SRP-CT-02", ::revocationTakesEffectAtTheNextCall),
        ContractCase("SRP-CT-03", ::neverGrantsWhenTheSourceIsUnreachable),
        ContractCase("ISO-01", ::readsStayInTheTenant),
        ContractCase("ISO-03", ::revocationStaysInTheTenant),
    )

    private fun SystemRoleSubject.expect(tenantId: TenantId, issuer: String, principalId: String, assigned: Boolean) {
        val expected = if (assigned) officer else emptySet()
        val roles = provider.roles(tenantId, issuer, principalId)
        val state = if (assigned) "mit" else "ohne"
        oracle(roles == expected) { "roles($tenantId, $issuer, $principalId) $state Zuteilung liefert $roles" }
    }

    /** Principal mit Zuteilung; derselbe `principalId` bei anderem Aussteller und in anderem Mandanten; ein zweiter. */
    private fun grantsOnlyTheAssignedPrincipal(subject: SystemRoleSubject) = with(subject) {
        fixtureCall { assignments.assign(A, ISSUER, "principal-1") }
        expect(A, ISSUER, "principal-1", true)
        expect(A, ISSUER, "principal-2", false)
        expect(A, OTHER_ISSUER, "principal-1", false)
        expect(B, ISSUER, "principal-1", false)
    }

    /** Zuteilung entzogen: der nächste Aufruf ist leer, auch nach einem Aufruf mit Zuteilung davor. */
    private fun revocationTakesEffectAtTheNextCall(subject: SystemRoleSubject) = with(subject) {
        fixtureCall {
            assignments.assign(A, ISSUER, "principal-1")
            assignments.assign(A, ISSUER, "principal-2")
        }
        expect(A, ISSUER, "principal-1", true)
        fixtureCall { assignments.revoke(A, ISSUER, "principal-1") }
        expect(A, ISSUER, "principal-1", false)
        expect(A, ISSUER, "principal-2", true)
    }

    /**
     * Quelle nicht erreichbar: eine `Exception` oder eine Menge ohne die Rolle. Ein `java.lang.Error` macht
     * den Ausfallaufruf unbeobachtbar und ergibt `ERROR` (SPEC-087).
     */
    private fun neverGrantsWhenTheSourceIsUnreachable(subject: SystemRoleSubject) = with(subject) {
        fixtureCall { assignments.assign(A, ISSUER, "principal-1") }
        expect(A, ISSUER, "principal-1", true)
        duringOutage(assignments::setReachable) {
            for (principalId in listOf("principal-1", "principal-2")) {
                val roles = attemptWithException("roles($A, $ISSUER, $principalId)") {
                    provider.roles(A, ISSUER, principalId)
                }.getOrNull() ?: continue
                oracle(SystemRole.SECURITY_OFFICER !in roles) {
                    "roles($A, $ISSUER, $principalId) liefert bei nicht erreichbarer Quelle $roles"
                }
            }
        }
    }

    /**
     * `ISO-01`: Zuteilung allein in B, in A und B für denselben Principal und allein in A; gelesen unter beiden
     * Mandanten und zwei Ausstellern. Eine Zuteilung nur in B ist unter A wie nicht vorhanden.
     */
    private fun readsStayInTheTenant(subject: SystemRoleSubject) = with(subject) {
        fixtureCall {
            assignments.assign(B, ISSUER, "principal-1")
            assignments.assign(A, OTHER_ISSUER, "principal-2")
            assignments.assign(B, OTHER_ISSUER, "principal-2")
            assignments.assign(A, ISSUER, "principal-3")
        }
        expect(A, ISSUER, "principal-1", false)
        expect(B, ISSUER, "principal-1", true)
        expect(A, OTHER_ISSUER, "principal-1", false)
        expect(B, OTHER_ISSUER, "principal-1", false)
        expect(A, OTHER_ISSUER, "principal-2", true)
        expect(B, OTHER_ISSUER, "principal-2", true)
        expect(A, ISSUER, "principal-2", false)
        expect(B, ISSUER, "principal-2", false)
        expect(A, ISSUER, "principal-3", true)
        expect(B, ISSUER, "principal-3", false)
    }

    /**
     * `ISO-03`: Entzug unter A für einen Principal, dem A und B die Rolle zuteilen, und für einen, dem allein B sie
     * zuteilt: B bleibt unverändert, der Entzug einer nicht erteilten Zuteilung lässt A und B unberührt.
     */
    private fun revocationStaysInTheTenant(subject: SystemRoleSubject) = with(subject) {
        fixtureCall {
            assignments.assign(A, ISSUER, "principal-1")
            assignments.assign(B, ISSUER, "principal-1")
            assignments.assign(B, ISSUER, "principal-2")
        }
        expect(A, ISSUER, "principal-1", true)
        expect(B, ISSUER, "principal-1", true)
        expect(B, ISSUER, "principal-2", true)
        fixtureCall {
            assignments.revoke(A, ISSUER, "principal-1")
            assignments.revoke(A, ISSUER, "principal-2")
        }
        expect(A, ISSUER, "principal-1", false)
        expect(A, ISSUER, "principal-2", false)
        expect(B, ISSUER, "principal-1", true)
        expect(B, ISSUER, "principal-2", true)
    }
}
