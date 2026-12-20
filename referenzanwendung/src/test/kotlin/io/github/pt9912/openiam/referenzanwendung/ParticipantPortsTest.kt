package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.InitializationFailed
import io.github.pt9912.openiam.blf.api.InitializationParticipant
import io.github.pt9912.openiam.blf.engine.requireParticipantPorts
import io.github.pt9912.openiam.iam.access.AccessInitializationPorts
import io.github.pt9912.openiam.iam.governance.GovernanceInitializationPorts
import io.github.pt9912.openiam.iam.identity.IdentityInitializationPorts
import io.github.pt9912.openiam.iam.provisioning.ProvisioningInitializationPorts
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/** @spec SPEC-341 Nr. 1 i) Der Teilnehmer bestimmt je Konfiguration die Pflicht und der Start nennt jeden fehlenden Vertrag. */
class ParticipantPortsTest {
    @Test
    fun `Die Identität verlangt Schutz und Suchschlüssel sowie die bedingten Teilnehmer`() {
        val always = setOf("MutationGuard", "PrincipalIdentity", "LookupKeyProvider")
        checkPorts(IdentityInitializationPorts(false, false), always)
        checkPorts(IdentityInitializationPorts(true, false), always + "DurableMarkArchive")
        checkPorts(IdentityInitializationPorts(false, true), always + "DesiredStateParticipant")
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
    fun `Provisionierung verlangt die Vereinigung der Verträge der registrierten Typen`() {
        val identity = setOf("DurableMarkLedger", "IdentityDirectory")
        val role = setOf("UnapprovedAssignments")
        val account = setOf("MutationGuard", "DerivedEffectGuard")
        checkPorts(ProvisioningInitializationPorts(emptySet()), emptySet())
        checkPorts(ProvisioningInitializationPorts(setOf("identity")), identity)
        checkPorts(ProvisioningInitializationPorts(setOf("role")), role)
        checkPorts(ProvisioningInitializationPorts(setOf("account")), account)
        checkPorts(ProvisioningInitializationPorts(setOf("identity", "role", "account")), identity + role + account)
    }

    private fun checkPorts(participant: InitializationParticipant, expected: Set<String>) {
        requireParticipantPorts(participant, expected)
        for (port in expected) {
            val failure = assertThrows<InitializationFailed> { requireParticipantPorts(participant, expected - port) }
            assertEquals(ErrorCode.PORT_NOT_CONFIGURED, failure.code)
            assertEquals(port, failure.port)
        }
    }
}
