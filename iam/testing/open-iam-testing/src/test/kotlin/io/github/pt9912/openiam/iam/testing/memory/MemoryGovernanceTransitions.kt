package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import io.github.pt9912.openiam.iam.testing.GovernanceChangeFixture
import io.github.pt9912.openiam.iam.testing.GovernanceFixture
import java.util.UUID

/** Auslöser des Nebenmoduls und eigener Einstieg für die Hintergrundarbeit des Speicherdoubles. */
internal class MemoryGovernanceTransitions(
    private val world: MemoryGovernanceWorld,
    private val deputies: MemoryDeputies,
    private val exceptions: MemorySodExceptions,
) : IamBackgroundWorkPort, GovernanceChangeFixture, GovernanceFixture by world {
    override fun runDue(work: IamBackgroundWork, scope: WorkScope): WorkResult {
        require(work == IamBackgroundWork.GOVERNANCE_DUE)
        val count = if (scope == WorkScope.Tenant(ContractTenants.A) || scope == WorkScope.AllTenants) {
            deputies.expireDue() + exceptions.expireDue()
        } else 0
        return WorkResult(count, false)
    }

    override fun deactivate(identityId: UUID, reason: DirectoryReason) {
        val before = world.access.identities.getValue(identityId)
        require(before.assignable)
        world.identity(before.copy(assignable = false))
        when (reason) {
            DirectoryReason.LEFT -> {
                deputies.departed(identityId)
                exceptions.departed(identityId)
            }
            DirectoryReason.SECURITY_HOLD -> deputies.securityHold(identityId)
            DirectoryReason.TEMPORARY_ABSENCE -> Unit
        }
    }

    override fun returnToActive(identityId: UUID) {
        val before = world.access.identities.getValue(identityId)
        require(!before.assignable)
        world.identity(before.copy(assignable = true))
    }

    override fun changeManager(identityId: UUID, managerId: UUID) {
        require(managerId in world.access.identities)
        world.manager(identityId, managerId)
        deputies.managerChanged(identityId, managerId)
    }
}
