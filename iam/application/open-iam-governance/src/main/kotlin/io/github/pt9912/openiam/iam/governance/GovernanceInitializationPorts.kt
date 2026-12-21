package io.github.pt9912.openiam.iam.governance

import io.github.pt9912.openiam.blf.api.InitializationObligation
import io.github.pt9912.openiam.blf.api.InitializationPort
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import io.github.pt9912.openiam.blf.api.UnavailableInitializationPort
import io.github.pt9912.openiam.iam.api.AssignmentRevision
import io.github.pt9912.openiam.iam.api.IdentityDirectory
import io.github.pt9912.openiam.blf.api.initializationObligations

/** Aktive Sollverpflichtungen der Governance nach SPEC-341 Nr. 1 i). */
class GovernanceInitializationPorts : TypedInitializationParticipant {
    override val obligations: List<InitializationObligation> = initializationObligations(listOf(
        IDENTITY_DIRECTORY, ASSIGNMENT_REVISION, ACCESS_GATE,
    ))

    companion object {
        val IDENTITY_DIRECTORY = InitializationPort("IdentityDirectory", IdentityDirectory::class.java)
        val ASSIGNMENT_REVISION = InitializationPort("AssignmentRevision", AssignmentRevision::class.java)
        val ACCESS_GATE = UnavailableInitializationPort("AccessGate")
    }
}
