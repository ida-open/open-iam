package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.InitializationObligation
import io.github.pt9912.openiam.blf.api.InitializationPort
import io.github.pt9912.openiam.blf.api.InitializationPortGroup
import io.github.pt9912.openiam.blf.api.initializationObligations
import io.github.pt9912.openiam.blf.api.MutationGuard
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import io.github.pt9912.openiam.blf.api.UnavailableInitializationPort
import io.github.pt9912.openiam.iam.api.DurableMarkLedger
import io.github.pt9912.openiam.iam.api.IdentityDirectory
import io.github.pt9912.openiam.iam.api.UnapprovedAssignments

/** Aktive Sollverpflichtungen der registrierten Typen nach SPEC-341 Nr. 1 i). */
class ProvisioningInitializationPorts(registeredTypes: Set<String>) : TypedInitializationParticipant {
    override val obligations: List<InitializationObligation> = initializationObligations(
        emptyList(),
        InitializationPortGroup("identity" in registeredTypes, DURABLE_MARK_LEDGER, IDENTITY_DIRECTORY),
        InitializationPortGroup("role" in registeredTypes, UNAPPROVED_ASSIGNMENTS),
        InitializationPortGroup("account" in registeredTypes, MUTATION_GUARD, DERIVED_EFFECT_GUARD),
    )

    companion object {
        val DURABLE_MARK_LEDGER = InitializationPort("DurableMarkLedger", DurableMarkLedger::class.java)
        val IDENTITY_DIRECTORY = InitializationPort("IdentityDirectory", IdentityDirectory::class.java)
        val UNAPPROVED_ASSIGNMENTS = InitializationPort("UnapprovedAssignments", UnapprovedAssignments::class.java)
        val MUTATION_GUARD = InitializationPort("MutationGuard", MutationGuard::class.java)
        val DERIVED_EFFECT_GUARD = UnavailableInitializationPort("DerivedEffectGuard")
    }
}
