package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import java.util.UUID

internal fun IamBackgroundWorkPort.governanceDue(processed: Int) {
    val result = runDue(IamBackgroundWork.GOVERNANCE_DUE, WorkScope.Tenant(ContractTenants.A))
    oracle(result == WorkResult(processed, false)) { "GOVERNANCE_DUE meldet $result statt ($processed, false)" }
}

internal val GOVERNANCE_SCHEDULER = Actor("system", "governance-scheduler")

internal fun AuditEventDraft.checksSystemAudit(action: String, kind: String, id: UUID) =
    checkAccessAudit(action, kind, id, GOVERNANCE_SCHEDULER, outcome = "EXECUTED")

internal fun CauseSet.containsMember(member: Member): Boolean =
    actors.any {
        it.issuer == member.issuer && it.principalId == member.name &&
            it.identityId == member.identityId && it.personId == member.identityId
    }
