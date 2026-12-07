package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.ApprovalDecision
import io.github.pt9912.openiam.iam.api.CatalogChangeState

internal enum class CatalogEvidence(val action: String, val kind: String, val idField: String, val event: String) {
    ROLE("ROLE_CHANGE", "ROLE_CHANGE_REQUEST", "roleId", "RoleChanged.v1"),
    OFFER("ACCESS_OFFER_CHANGE", "ACCESS_OFFER_CHANGE_REQUEST", "offerId", "AccessOfferChanged.v1"),
}

internal class CatalogAuditDefinitions(val before: Map<String, Any>, val after: Map<String, Any>)

/** Audit von Vorschlag und Abschluss, Outbox-Wirkung bei Freigabe und Wiederholung ohne weitere Wirkung. */
internal object CatalogEvidenceScenarios {
    fun check(
        ops: ChangeOps,
        cast: Cast,
        evidence: CatalogEvidence,
        definitions: CatalogAuditDefinitions,
        update: (SecurityContext, ObjectRecord) -> ChangeRecord,
    ) {
        val proposer = cast.proposer.context(ops.proposePermission).copy(correlationId = uuid(0x7311).toString())
        val approver = cast.approver.context(ops.approvePermission).copy(correlationId = uuid(0x7312).toString())
        val reader = cast.third.context(ops.readPermission)
        val fixture = cast.fixture
        val existing = ops.seed("evidence-update")
        val beforeProposal = AccessObservations(fixture)
        val pending = update(proposer, existing)
        beforeProposal.checkAudit(evidence, pending, cast.proposer.actor, CatalogChangeState.PENDING)
        oracle(ops.get(reader, existing.id) == existing) { "der Vorschlag schreibt das Objekt" }
        oracle(beforeProposal.newOutbox().none { it.type == evidence.event }) { "Vorschlag mit Änderungsereignis" }

        val beforeApproval = AccessObservations(fixture)
        val approved = ops.decide(
            approver, pending.changeId, ApprovalDecision.APPROVE, pending.version, "evidence-apply",
        )
        beforeApproval.checkAudit(evidence, approved, cast.approver.actor, CatalogChangeState.APPLIED, definitions)
        beforeApproval.newOutbox().checkAccessEvent(
            evidence.event, existing.id, evidence.idField, existing.id, existing.version + 1,
            correlationId = approver.correlationId,
        )
        oracle(ops.get(reader, existing.id).version == existing.version + 1) { "Freigabe schreibt keine neue Version" }
        val beforeReplay = AccessObservations(fixture)
        ops.decide(approver, pending.changeId, ApprovalDecision.APPROVE, pending.version, "evidence-apply")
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
        definitions: CatalogAuditDefinitions? = null,
    ) {
        val audit = newAudit().singleOrNull { it.action == evidence.action }
        oracle(audit != null) { "Audit für ${evidence.action} fehlt oder ist doppelt" }
        requireNotNull(audit).checkAccessAudit(evidence.action, evidence.kind, change.changeId, actor)
        val governance = requireNotNull(audit.governance)
        val id = if (evidence == CatalogEvidence.ROLE) governance.roleId else governance.offerId
        oracle(governance.toState == expected.name && id == change.objectId.toString()) {
            "Audit trägt unpassenden Zustand oder Gegenstand"
        }
        if (definitions != null) {
            oracle(governance.before == definitions.before && governance.after == definitions.after) {
                "Audit trägt unpassende Definitionen vor und nach der Freigabe"
            }
        }
        val fields = listOfNotNull(governance.before, governance.after).flatMap { it.keys }
        oracle(fields.none { it in setOf("name", "description", "extensions") || it.startsWith("x_") }) {
            "Governance-Audit enthält Klartext aus der Definition"
        }
    }
}
