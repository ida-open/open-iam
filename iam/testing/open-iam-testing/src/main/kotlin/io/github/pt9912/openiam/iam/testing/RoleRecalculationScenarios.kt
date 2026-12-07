package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.ApprovalStage
import io.github.pt9912.openiam.iam.api.ApprovalStageKind
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.CatalogChangeState
import io.github.pt9912.openiam.iam.api.ChangeKind
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IdentityKind
import io.github.pt9912.openiam.iam.api.RoleView
import java.util.UUID

/** Auftrag aus der Berechtigungsänderung, Lesesicht und Verarbeitung nach SPEC-308 Nr. 5 b) und SPEC-531. */
internal object RoleRecalculationScenarios {
    private val a = WorkScope.Tenant(ContractTenants.A)
    private val b = WorkScope.Tenant(ContractTenants.B)
    private val ownerStage = listOf(ApprovalStage(ApprovalStageKind.OWNERS, 1, null))

    fun check(subject: RoleCatalogSubject, cast: Cast) {
        val fixture = subject.fixture
        val role = fixture.role(roleDefinition("role-job", listOf(cast.third.actor)))
        val identity = cast.other.identityId
        val assignment = fixture.assignment(identity, role.roleId)
        val before = fixture.assignmentRecord(assignment)
        val relation = ResourceRef.Relation(role.roleId, "role_assignment", identity)
        oracle(before?.state == AssignmentState.ACTIVE &&
            fixture.relationExists(relation)) { "die Rolle braucht eine wirksame Zuweisung" }
        oracle(fixture.pendingRoleRecalculationJobs().isEmpty()) { "der Aufbau enthält einen Rollenauftrag" }

        val changed = approveUpdate(subject, cast, role, role.definition.name, "perm.b", "role-job-permissions")
        checkPending(fixture, cast, role.roleId, 1)
        val other = fixture.role(roleDefinition("role-job-control", listOf(cast.third.actor)))
        approveUpdate(subject, cast, other, "role-job-control-renamed", "perm.a", "role-job-metadata")
        checkPending(fixture, cast, role.roleId, 1)
        checksWorkerScope(subject, cast, role.roleId)
        oracle(fixture.assignmentRecord(assignment) == before && fixture.relationExists(relation)) {
            "die Neuberechnung verändert die unverändert wirksame Zuweisung"
        }

        val revised = approveUpdate(subject, cast, changed, changed.definition.name, "perm.a", "role-job-repeat-a")
        approveUpdate(subject, cast, revised, revised.definition.name, "perm.b", "role-job-repeat-b")
        checkEqualPending(fixture, cast, role.roleId)
        checkEqualPending(fixture, cast, role.roleId)
    }

    private fun checksWorkerScope(subject: RoleCatalogSubject, cast: Cast, roleId: UUID) {
        val fixture = subject.fixture
        val other = fixture.forTenant(ContractTenants.B.value)
        oracle(other.pendingRoleRecalculationJobs().isEmpty()) { "Mandant B liest den Rollenauftrag von A" }
        val foreign = subject.work.runDue(IamBackgroundWork.ROLE_RECALCULATION, b)
        oracle(foreign == WorkResult(0, false)) { "die Neuberechnung in B bearbeitet den Auftrag von A" }
        checkPending(fixture, cast, roleId, 1)

        val run = subject.work.runDue(IamBackgroundWork.ROLE_RECALCULATION, a)
        oracle(run == WorkResult(1, false)) { "Neuberechnung in A: $run" }
        oracle(fixture.pendingRoleRecalculationJobs().isEmpty()) { "der bearbeitete Rollenauftrag steht weiter aus" }
        val repeat = subject.work.runDue(IamBackgroundWork.ROLE_RECALCULATION, a)
        oracle(repeat == WorkResult(0, false) && fixture.pendingRoleRecalculationJobs().isEmpty()) {
            "die Wiederholung verarbeitet den Rollenauftrag erneut"
        }
    }

    private fun approveUpdate(
        subject: RoleCatalogSubject,
        cast: Cast,
        role: RoleView,
        name: String,
        permission: String,
        commandId: String,
    ): RoleView {
        val jobs = subject.fixture.pendingRoleRecalculationJobs().groupingBy { it }.eachCount()
        val proposer = cast.proposer.context("role.change.propose")
        val approver = cast.approver.context("role.change.approve")
        val input = roleInput(name, listOf(cast.third.actor), listOf(permission), ownerStage,
            listOf(IdentityKind.PERSON), approvalRequired = true)
        val proposed = subject.port.propose(proposer, role.roleId, ChangeKind.UPDATE, input, role.version, commandId)
        oracle(proposed.state == CatalogChangeState.PENDING &&
            subject.fixture.pendingRoleRecalculationJobs().groupingBy { it }.eachCount() == jobs) {
            "der Vorschlag schreibt schon einen Rollenauftrag"
        }
        val approved = subject.port.decide(
            approver, proposed.changeId, ApprovalDecision.APPROVE, proposed.version, "$commandId-approval",
        )
        oracle(approved.state == CatalogChangeState.APPLIED) { "die Rollenänderung wurde nicht freigegeben" }
        val actual = subject.port.get(cast.third.context("role.read"), role.roleId)
        oracle(actual.definition.permissions == listOf(permission) && actual.definition.name == name) {
            "die freigegebene Änderung ist nicht wirksam"
        }
        return actual
    }

    private fun checkEqualPending(fixture: FixtureReads, cast: Cast, roleId: UUID) {
        val jobs = checkPending(fixture, cast, roleId, 2)
        oracle(jobs[0] == jobs[1]) { "die beiden Freigaben hinterlassen keine gleichen Auftragssichten" }
    }

    private fun checkPending(
        fixture: FixtureReads,
        cast: Cast,
        roleId: UUID,
        count: Int,
    ): List<RoleRecalculationJobView> {
        val jobs = fixture.pendingRoleRecalculationJobs()
        oracle(jobs.size == count && jobs.all { it.roleId == roleId }) {
            "Rollenaufträge für $roleId in falscher Zahl oder zur falschen Rolle"
        }
        val expected = listOf(cast.proposer, cast.approver).map {
            Triple(it.actor.issuer, it.actor.principalId, it.identityId)
        }.toSet()
        jobs.forEach { job ->
            val causes = job.causes
            val actors = causes.actors.map { Triple(it.issuer, it.principalId, it.identityId) }
            oracle(causes.origins == setOf(CauseOrigin.APPROVAL) && !causes.unknown &&
                actors.size == expected.size && actors.toSet() == expected) {
                "der Rollenauftrag trägt nicht die Urheber seiner Freigabe"
            }
        }
        return jobs
    }
}
