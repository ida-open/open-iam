package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationPort
import io.github.pt9912.openiam.blf.api.InitializationPortBinding
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import io.github.pt9912.openiam.blf.api.UnavailableInitializationPort
import io.github.pt9912.openiam.blf.engine.requireParticipantPorts
import io.github.pt9912.openiam.iam.access.AccessInitializationPorts
import io.github.pt9912.openiam.iam.governance.GovernanceInitializationPorts
import io.github.pt9912.openiam.iam.identity.IdentityInitializationPorts
import io.github.pt9912.openiam.iam.provisioning.ProvisioningInitializationPorts
import java.lang.reflect.Proxy
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** @spec SPEC-341 Nr. 1 i) Jede aktive Sollgruppe wird vor Instanzauflösung vollständig projiziert. */
class ParticipantPortsTest {
    @Test
    fun `Die vier Identitätsvarianten projizieren alle aktiven Sollgruppen`() {
        val always = setOf("MutationGuard", "PrincipalIdentity", "LookupKeyProvider")
        for (archive in listOf(false, true)) {
            for (account in listOf(false, true)) {
                val expected = always + (if (archive) setOf("DurableMarkArchive") else emptySet()) +
                    (if (account) setOf("DesiredStateParticipant") else emptySet())
                checkPorts(IdentityInitializationPorts(archive, account), expected)
            }
        }
    }

    @Test
    fun `Access ergänzt bei registriertem Konto die Zielverträge`() {
        val always = setOf("IdentityDirectory", "AssignmentRevision")
        checkPorts(AccessInitializationPorts(false), always)
        checkPorts(AccessInitializationPorts(true), always + setOf("MultiUserTargetPermissions", "DesiredStateParticipant"))
    }

    @Test
    fun `Governance verlangt Verzeichnis Revision und Zugriffsschranke`() {
        checkPorts(GovernanceInitializationPorts(), setOf("IdentityDirectory", "AssignmentRevision", "AccessGate"))
    }

    @Test
    fun `Die acht Provisionierungsvarianten enthalten alle zutreffenden Sollgruppen`() {
        val identity = setOf("DurableMarkLedger", "IdentityDirectory")
        val role = setOf("UnapprovedAssignments")
        val account = setOf("MutationGuard", "DerivedEffectGuard")
        for (withIdentity in listOf(false, true)) {
            for (withRole in listOf(false, true)) {
                for (withAccount in listOf(false, true)) {
                    val types = buildSet {
                        if (withIdentity) add("identity")
                        if (withRole) add("role")
                        if (withAccount) add("account")
                    }
                    val expected = (if (withIdentity) identity else emptySet()) +
                        (if (withRole) role else emptySet()) + (if (withAccount) account else emptySet())
                    checkPorts(ProvisioningInitializationPorts(types), expected)
                }
            }
        }
    }

    private fun checkPorts(participant: TypedInitializationParticipant, expected: Set<String>) {
        assertEquals(expected, participant.requiredPorts())
        val bindings = participant.obligations.filterIsInstance<InitializationPort<*>>().map { neutralBinding(it) }
        val unavailable = participant.obligations.firstOrNull { it is UnavailableInitializationPort }
        if (unavailable == null) {
            assertEquals(expected, requireParticipantPorts(participant, bindings).participant.requiredPorts())
        } else {
            val failure = assertThrows<InitializationFailed> { requireParticipantPorts(participant, bindings) }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
            assertEquals(unavailable.name, failure.port)
        }
        for (obligation in participant.obligations.takeWhile { it !== unavailable }) {
            val failure = assertThrows<InitializationFailed> {
                requireParticipantPorts(participant, bindings.filter { it.obligation !== obligation })
            }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
            assertEquals(obligation.name, failure.port)
        }
    }

    /** Typfixture der Bindungsprüfung; keine fachliche Portoperation wird aufgerufen. */
    private fun <T : Any> neutralBinding(port: InitializationPort<T>): InitializationPortBinding<T> {
        val proxy = Proxy.newProxyInstance(port.type.classLoader, arrayOf(port.type)) { _, _, _ ->
            error("Die Bindungsfixture führt keine fachliche Portoperation aus")
        }
        return port.bind(port.type.cast(proxy))
    }
}
