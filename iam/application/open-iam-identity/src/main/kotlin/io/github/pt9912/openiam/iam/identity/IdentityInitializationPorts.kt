package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.DurableMarkArchive
import io.github.pt9912.openiam.blf.api.InitializationObligation
import io.github.pt9912.openiam.blf.api.InitializationPort
import io.github.pt9912.openiam.blf.api.InitializationPortGroup
import io.github.pt9912.openiam.blf.api.initializationObligations
import io.github.pt9912.openiam.blf.api.LookupKeyProvider
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.PrincipalIdentity
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant

/** Aktive Sollverpflichtungen der gebundenen Identity-Konfiguration nach SPEC-341 Nr. 1 i). */
class IdentityInitializationPorts(archiveEnabled: Boolean, accountRegistered: Boolean) : TypedInitializationParticipant {
    override val obligations: List<InitializationObligation> = initializationObligations(
        listOf(MUTATION_GUARD, PRINCIPAL_IDENTITY, LOOKUP_KEY_PROVIDER),
        InitializationPortGroup(archiveEnabled, DURABLE_MARK_ARCHIVE),
        InitializationPortGroup(accountRegistered, DESIRED_STATE_PARTICIPANT),
    )

    companion object {
        val MUTATION_GUARD = InitializationPort("MutationGuard", MutationGuard::class.java)
        val PRINCIPAL_IDENTITY = InitializationPort("PrincipalIdentity", PrincipalIdentity::class.java)
        val LOOKUP_KEY_PROVIDER = InitializationPort("LookupKeyProvider", LookupKeyProvider::class.java)
        val DURABLE_MARK_ARCHIVE = InitializationPort("DurableMarkArchive", DurableMarkArchive::class.java)
        val DESIRED_STATE_PARTICIPANT = InitializationPort("DesiredStateParticipant", DesiredStateParticipant::class.java)
    }
}
