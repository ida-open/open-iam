package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.InitializationParticipant

/** Verlangte Verträge des gebundenen Moduls nach SPEC-341 Nr. 1 i). */
class AccessInitializationPorts(private val accountRegistered: Boolean) : InitializationParticipant {
    override fun requiredPorts(): Set<String> = buildSet {
        addAll(listOf("IdentityDirectory", "AssignmentRevision"))
        if (accountRegistered) addAll(listOf("MultiUserTargetPermissions", "DesiredStateParticipant"))
    }
}
