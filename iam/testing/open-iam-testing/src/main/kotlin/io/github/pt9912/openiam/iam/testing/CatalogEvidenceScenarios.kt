package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.CatalogChangeState

internal enum class CatalogEvidence(val action: String, val kind: String, val idField: String, val event: String) {
    ROLE("ROLE_CHANGE", "ROLE_CHANGE_REQUEST", "roleId", "RoleChanged.v1"),
    OFFER("ACCESS_OFFER_CHANGE", "ACCESS_OFFER_CHANGE_REQUEST", "offerId", "AccessOfferChanged.v1"),
}

/** Audit von Vorschlag und Abschluss, Outbox-Wirkung bei Freigabe und Wiederholung ohne weitere Wirkung. */
internal object CatalogEvidenceScenarios {
    fun check(ops: ChangeOps, cast: Cast, evidence: CatalogEvidence) {
        val proposer = cast.proposer.context(ops.proposePermission)
        val approver = cast.approver.context(ops.approvePermission)
        val fixture = cast.fixture

        val beforeCreate = AccessObservations(fixture)
        val create = ops.create(proposer, "evidence-create", "evidence-create")
        beforeCreate.checkAudit(evidence, create, cast.proposer.actor, CatalogChangeState.PENDING)
        oracle(beforeCreate.newOutbox().none { it.type == evidence.event }) { "Vorschlag mit Änderungsereignis" }

        val beforeApproval = AccessObservations(fixture)
        val approved = ops.decide(approver, create.changeId, ApprovalDecision.APPROVE, create.version, "evidence-apply")
        beforeApproval.checkAudit(evidence, approved, cast.approver.actor, CatalogChangeState.APPLIED)
        beforeApproval.newOutbox().checkAccessEvent(
            evidence.event, create.objectId, evidence.idField, create.objectId, 1,
        )
        val beforeReplay = AccessObservations(fixture)
        ops.decide(approver, create.changeId, ApprovalDecision.APPROVE, create.version, "evidence-apply")
        beforeReplay.unchanged()

        val rejected = ops.create(proposer, "evidence-reject", "evidence-reject")
        val beforeRejection = AccessObservations(fixture)
        val rejection = ops.decide(approver, rejected.changeId, ApprovalDecision.REJECT, rejected.version, "reject")
        beforeRejection.checkAudit(evidence, rejection, cast.approver.actor, CatalogChangeState.REJECTED)
        oracle(beforeRejection.newOutbox().none { it.type == evidence.event }) { "Ablehnung mit Änderungsereignis" }

        val withdrawn = ops.create(proposer, "evidence-withdraw", "evidence-withdraw")
        val beforeWithdrawal = AccessObservations(fixture)
        val withdrawal = ops.withdraw(proposer, withdrawn.changeId, withdrawn.version, "withdraw")
        beforeWithdrawal.checkAudit(evidence, withdrawal, cast.proposer.actor, CatalogChangeState.WITHDRAWN)
        oracle(beforeWithdrawal.newOutbox().none { it.type == evidence.event }) { "Rücknahme mit Änderungsereignis" }
    }

    private fun AccessObservations.checkAudit(
        evidence: CatalogEvidence,
        change: ChangeRecord,
        actor: Actor,
        expected: CatalogChangeState,
    ) {
        val audit = newAudit().singleOrNull { it.action == evidence.action }
        oracle(audit != null) { "Audit für ${evidence.action} fehlt oder ist doppelt" }
        requireNotNull(audit).checkAccessAudit(evidence.action, evidence.kind, change.changeId, actor)
        val governance = requireNotNull(audit.governance)
        val id = if (evidence == CatalogEvidence.ROLE) governance.roleId else governance.offerId
        oracle(governance.toState == expected.name && id == change.objectId.toString()) {
            "Audit trägt unpassenden Zustand oder Gegenstand"
        }
        val fields = listOfNotNull(governance.before, governance.after).flatMap { it.keys }
        oracle(fields.none { it in setOf("name", "description", "extensions") || it.startsWith("x_") }) {
            "Governance-Audit enthält Klartext aus der Definition"
        }
    }
}
