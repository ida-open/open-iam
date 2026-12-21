package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.InitializationObligation
import io.github.pt9912.openiam.blf.api.InitializationPort
import io.github.pt9912.openiam.blf.api.InitializationPortGroup
import io.github.pt9912.openiam.blf.api.initializationObligations
import io.github.pt9912.openiam.blf.api.TypedInitializationParticipant
import io.github.pt9912.openiam.iam.api.AssignmentRevision
import io.github.pt9912.openiam.iam.api.DesiredStateParticipant
import io.github.pt9912.openiam.iam.api.IdentityDirectory
import io.github.pt9912.openiam.iam.api.MultiUserTargetPermissions

/** Aktive Sollverpflichtungen der gebundenen Access-Konfiguration nach SPEC-341 Nr. 1 i). */
class AccessInitializationPorts(accountRegistered: Boolean) : TypedInitializationParticipant {
    override val obligations: List<InitializationObligation> = initializationObligations(
        listOf(IDENTITY_DIRECTORY, ASSIGNMENT_REVISION),
        InitializationPortGroup(accountRegistered, MULTI_USER_TARGET_PERMISSIONS, DESIRED_STATE_PARTICIPANT),
    )

    companion object {
        val IDENTITY_DIRECTORY = InitializationPort("IdentityDirectory", IdentityDirectory::class.java)
        val ASSIGNMENT_REVISION = InitializationPort("AssignmentRevision", AssignmentRevision::class.java)
        val MULTI_USER_TARGET_PERMISSIONS = InitializationPort("MultiUserTargetPermissions", MultiUserTargetPermissions::class.java)
        val DESIRED_STATE_PARTICIPANT = InitializationPort("DesiredStateParticipant", DesiredStateParticipant::class.java)
    }
}
