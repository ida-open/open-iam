package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationPort
import io.github.pt9912.openiam.blf.api.InitializationPortBinding
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import io.github.pt9912.openiam.blf.api.UnavailableInitializationPort
import io.github.pt9912.openiam.blf.catalog.types.TypeRegistry
import io.github.pt9912.openiam.blf.engine.EngineInitializationPorts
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

    /**
     * Die Engine verlangt die Quelle der Gleichheitsformen, sobald irgendein registrierter Typ ein stabil
     * pseudonymisiertes Attribut führt oder die ausgelieferte Policy gebunden ist. Fehlt sie dann, nennt der Fehler den
     * Port. Ein rückführbares Pseudonym allein verlangt sie nicht.
     *
     * @spec SPEC-388 Nr. 1 Pflicht von `PolicyDataSource`
     * @spec SPEC-235 Nr. 1 `DETERMINISTIC` ohne `PolicyDataSource`
     * @spec SPEC-101 Name des fehlenden Ports
     */
    @Test
    fun `Die Engine verlangt die Quelle der Gleichheitsformen bei stabilem Attribut oder ausgelieferter Policy`() {
        val source = setOf("PolicyDataSource")
        val stable = TypeRegistry.register("referenzanwendung", listOf(PolicyDatenTestTypes)).snapshots
        val reversible = TypeRegistry.register("referenzanwendung", listOf(RueckfuehrbarTestTypes)).snapshots
        val plain = TypeRegistry.register("referenzanwendung", listOf(SchemaAbleitungTestTypes)).snapshots

        checkPorts(EngineInitializationPorts(stable, modelPolicyBound = false), source)
        checkPorts(EngineInitializationPorts(stable, modelPolicyBound = true), source)
        for (snapshots in listOf(reversible, plain)) {
            checkPorts(EngineInitializationPorts(snapshots, modelPolicyBound = false), emptySet())
            checkPorts(EngineInitializationPorts(snapshots, modelPolicyBound = true), source)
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
