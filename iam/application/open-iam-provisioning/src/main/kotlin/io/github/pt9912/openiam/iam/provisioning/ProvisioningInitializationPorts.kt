package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.InitializationParticipant

/** Verlangte Verträge des gebundenen Moduls nach SPEC-341 Nr. 1 i). */
class ProvisioningInitializationPorts(private val registeredTypes: Set<String>) : InitializationParticipant {
    override fun requiredPorts(): Set<String> = buildSet {
        if ("identity" in registeredTypes) addAll(listOf("DurableMarkLedger", "IdentityDirectory"))
        if ("role" in registeredTypes) add("UnapprovedAssignments")
        if ("account" in registeredTypes) addAll(listOf("MutationGuard", "DerivedEffectGuard"))
    }
}
