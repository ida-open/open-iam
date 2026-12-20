package io.github.pt9912.openiam.iam.governance

import io.github.pt9912.openiam.blf.api.InitializationParticipant

/** Verlangte Verträge des gebundenen Moduls nach SPEC-341 Nr. 1 i). */
class GovernanceInitializationPorts : InitializationParticipant {
    override fun requiredPorts(): Set<String> = buildSet {
        addAll(listOf("IdentityDirectory", "AssignmentRevision", "AccessGate"))
    }
}
