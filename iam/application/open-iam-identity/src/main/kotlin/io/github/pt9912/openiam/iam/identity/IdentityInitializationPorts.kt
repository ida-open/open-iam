package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.InitializationParticipant

/** Verlangte Verträge des gebundenen Moduls nach SPEC-341 Nr. 1 i). */
class IdentityInitializationPorts(
    private val archiveEnabled: Boolean,
    private val accountRegistered: Boolean,
) : InitializationParticipant {
    override fun requiredPorts(): Set<String> = buildSet {
        addAll(listOf("MutationGuard", "PrincipalIdentity", "LookupKeyProvider"))
        if (archiveEnabled) add("DurableMarkArchive")
        if (accountRegistered) add("DesiredStateParticipant")
    }
}
