package io.github.pt9912.openiam.iam.testing

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.WorkResult
import io.github.pt9912.openiam.blf.api.WorkScope
import io.github.pt9912.openiam.blf.testing.ContractTenants
import io.github.pt9912.openiam.blf.testing.oracle
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.api.IamBackgroundWork
import io.github.pt9912.openiam.iam.api.IamBackgroundWorkPort
import java.time.Instant
import java.util.UUID

/** Sichtbare Übergänge der Zuweisung und des Zugriffs über ASSIGNMENT_DUE (SPEC-315 Nr. 4–7, SPEC-531). */
internal object AccessDueScenarios {
    private val scheduler = Actor("system", "governance-scheduler")
    private val beginning = FIXED_NOW.plusSeconds(10)
    private val expiry = FIXED_NOW.plusSeconds(20)
    private val scope = WorkScope.Tenant(ContractTenants.A)

    private data class Row(val state: AssignmentState, val reason: String?, val version: Long)
    private class SubjectRow(
        val id: UUID,
        val identity: UUID,
        val relation: ResourceRef.Relation,
        val from: Instant,
        val to: Instant,
        val offerId: UUID? = null,
        val record: () -> Row,
    )

    private data class EventType(val action: String, val kind: String, val event: String, val idField: String)

    fun assignment(subject: RoleAssignmentSubject) {
        val f = subject.fixture
        f.reset()
        val cast = Cast(f)
        val role = f.role(roleDefinition("due-role", listOf(cast.third.actor)).copy(approvalRequired = false))
        val context = cast.proposer.context("role.assign")
        fun seed(identity: UUID, startsAtExpiry: Boolean = false): SubjectRow {
            val from = if (startsAtExpiry) expiry else beginning
            val to = if (startsAtExpiry) expiry.plusSeconds(10) else expiry
            val result = subject.port.assign(context, identity, role.roleId, from, to, "due-$identity")
            val relation = ResourceRef.Relation(role.roleId, "role_assignment", identity)
            return SubjectRow(result.assignmentId, identity, relation, from, to) {
                val record = requireNotNull(f.assignmentRecord(result.assignmentId))
                Row(record.state, record.endReason?.name, record.version)
            }
        }
        val descriptor = EventType(
            "ROLE_ASSIGNMENT_CHANGE", "ROLE_ASSIGNMENT", "RoleAssignmentChanged.v1", "assignmentId",
        )
        val before = AccessObservations(f)
        val first = seed(cast.approver.identityId)
        checkEvidence(before, descriptor, first, cast.proposer.actor, "CREATE")
        val after = seed(cast.other.identityId, startsAtExpiry = true)
        val planned = plannedIdentity(f)
        val blocked = seed(planned, startsAtExpiry = true)
        observesBoundaries(f, subject.work, descriptor, first, after, blocked)
    }

    fun grant(subject: AccessGrantSubject) {
        val f = subject.fixture
        f.reset()
        val cast = Cast(f)
        val relationType = "rel.due"
        f.declareRelation(AccessRelation(relationType, "target-type"))
        val offerId = f.offer(offerDefinition("due-offer", relationType)).offerId
        fun seed(identity: UUID, startsAtExpiry: Boolean = false): SubjectRow {
            val from = if (startsAtExpiry) expiry else beginning
            val to = if (startsAtExpiry) expiry.plusSeconds(10) else expiry
            val relation = ResourceRef.Relation(identity, relationType, uuid(0x7000))
            val id = f.grant(identity, relationType, relation.targetId, from, to)
            return SubjectRow(id, identity, relation, from, to, offerId) {
                val record = requireNotNull(f.grantRecord(id))
                Row(record.state, record.endReason, record.version)
            }
        }
        val descriptor = EventType("ACCESS_GRANT_CHANGE", "ACCESS_GRANT", "AccessGrantChanged.v1", "grantId")
        val first = seed(cast.approver.identityId)
        val after = seed(cast.other.identityId, startsAtExpiry = true)
        val blocked = seed(plannedIdentity(f), startsAtExpiry = true)
        observesBoundaries(f, subject.work, descriptor, first, after, blocked)
        val before = AccessObservations(f)
        val actor = cast.proposer
        subject.port.revoke(actor.context("relation.delete"), after.id, after.record().version, "due-revoke")
        checkEvidence(before, descriptor, after, actor.actor, "END")
        before.newOutbox().checkRelationEvent(after.relation, "DELETED")
        checkRecord(f, after, AssignmentState.ENDED, "REVOKED", 3L)
    }

    private fun plannedIdentity(fixture: AccessFixture): UUID {
        val id = uuid(0x7300)
        fixture.identity(IdentitySeed(id, "planned-due", everActive = false))
        return id
    }

    private fun observesBoundaries(
        fixture: AccessFixture,
        work: IamBackgroundWorkPort,
        type: EventType,
        first: SubjectRow,
        after: SubjectRow,
        blocked: SubjectRow,
    ) {
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "fremde IAM-Arbeit") {
            work.runDue(IamBackgroundWork.LIFECYCLE_DUE, scope)
        }
        expectCode(ErrorCode.SCHEMA_VALIDATION_FAILED, "Zeitsteuerung im Installations-Scope") {
            work.runDue(IamBackgroundWork.ASSIGNMENT_DUE, WorkScope.Installation)
        }
        fixture.setNow(beginning.minusSeconds(1))
        runWithoutChange(fixture, work)
        checkRecord(fixture, first, AssignmentState.SCHEDULED, null, 1L)
        fixture.setNow(beginning)
        val start = AccessObservations(fixture)
        runDue(work, 1)
        checkRecord(fixture, first, AssignmentState.ACTIVE, null, 2L)
        checkEvidence(start, type, first, scheduler, "START")
        val created = start.newOutbox().checkRelationEvent(first.relation, "CREATED")
        runWithoutChange(fixture, work)
        fixture.setNow(expiry.minusSeconds(1))
        runWithoutChange(fixture, work)
        fixture.setNow(expiry)
        checkRecord(fixture, first, AssignmentState.ACTIVE, null, 2L)
        checksTheEnd(fixture, work, type, first, after, blocked, created)
    }

    private fun checksTheEnd(
        fixture: AccessFixture,
        work: IamBackgroundWorkPort,
        type: EventType,
        first: SubjectRow,
        after: SubjectRow,
        blocked: SubjectRow,
        created: UUID,
    ) {
        val endAndStart = AccessObservations(fixture)
        runDue(work, 2)
        checkRecord(fixture, first, AssignmentState.ENDED, "EXPIRED", 3L)
        checkRecord(fixture, after, AssignmentState.ACTIVE, null, 2L)
        checkRecord(fixture, blocked, AssignmentState.SCHEDULED, null, 1L)
        val audit = endAndStart.newAudit().filter { it.action == type.action }
        oracle(audit.size == 2) { "bei gleichem Zeitpunkt fehlen Audit-Einträge oder sind doppelt" }
        checkAudit(audit[0], type, first, scheduler, "END")
        checkAudit(audit[1], type, after, scheduler, "START")
        val events = endAndStart.newOutbox()
        checkEvent(events, type, first)
        checkEvent(events, type, after)
        oracle(events.checkRelationEvent(first.relation, "DELETED") == created) {
            "der Ablauf löscht eine andere Relation"
        }
        events.checkRelationEvent(after.relation, "CREATED")
        runWithoutChange(fixture, work)
        fixture.setNow(expiry.plusSeconds(1))
        runWithoutChange(fixture, work)
    }

    private fun checkRecord(
        fixture: AccessFixture,
        row: SubjectRow,
        state: AssignmentState,
        reason: String?,
        version: Long,
    ) {
        val actual = row.record()
        oracle(actual == Row(state, reason, version)) { "Datensatz ${row.id}: $actual" }
        oracle(fixture.relationExists(row.relation) == (state == AssignmentState.ACTIVE)) {
            "physischer Stand der Relation passt nicht zu $state"
        }
    }

    private fun checkEvidence(
        start: AccessObservations,
        type: EventType,
        row: SubjectRow,
        actor: Actor,
        transition: String,
    ) {
        val audit = start.newAudit().filter { it.action == type.action }
        oracle(audit.size == 1) { "die Änderung erzeugt nicht genau ein Governance-Audit-Ereignis" }
        checkAudit(audit.single(), type, row, actor, transition)
        checkEvent(start.newOutbox(), type, row)
    }

    private fun checkAudit(audit: AuditEventDraft, type: EventType, row: SubjectRow, actor: Actor, transition: String) {
        audit.checkAccessAudit(type.action, type.kind, row.id, actor)
        val governance = requireNotNull(audit.governance)
        val actual = row.record()
        oracle(governance.toState == actual.state.name && governance.endReason == actual.reason) {
            "Audit nennt unpassenden Zustand oder Endgrund"
        }
        if (row.offerId == null) {
            oracle(governance.transition == transition) { "Audit nennt den falschen Zuweisungsübergang" }
        }
    }

    private fun checkEvent(events: List<OutboxEntry>, type: EventType, row: SubjectRow) {
        val actual = row.record()
        val details = mapOf(
            "identityId" to row.identity.toString(),
            "state" to actual.state.name,
            "validFrom" to row.from,
            "validTo" to row.to,
        )
        val references = if (row.offerId == null) {
            mapOf("roleId" to row.relation.sourceId.toString())
        } else {
            mapOf("offerId" to row.offerId.toString(), "relationTypeId" to row.relation.relationTypeId,
                "targetId" to row.relation.targetId.toString())
        }
        events.checkAccessEvent(type.event, row.identity, type.idField, row.id, actual.version, details + references)
    }

    private fun List<OutboxEntry>.checkRelationEvent(relation: ResourceRef.Relation, change: String): UUID {
        val fields = mapOf("relationTypeId" to relation.relationTypeId, "sourceId" to relation.sourceId.toString(),
            "targetId" to relation.targetId.toString(), "change" to change)
        val event = filter { it.type == "RelationChanged.v2" }.singleOrNull {
            val payload = it.readEnvelope()["payload"] as? Map<*, *>
            fields.all { (key, value) -> payload?.get(key) == value }
        }
        oracle(event != null) { "Relationsereignis fehlt oder ist doppelt: $change $relation" }
        val id = requireNotNull(event).aggregateId
        val version = if (change == "CREATED") 1L else 2L
        checkAccessEvent(
            "RelationChanged.v2", relation.sourceId, "relationId", id, version, fields + ("version" to version),
        )
        return id
    }

    private fun runWithoutChange(fixture: AccessFixture, work: IamBackgroundWorkPort) {
        val before = AccessObservations(fixture)
        runDue(work, 0)
        before.unchanged()
    }

    private fun runDue(work: IamBackgroundWorkPort, count: Int) {
        val actual = work.runDue(IamBackgroundWork.ASSIGNMENT_DUE, scope)
        oracle(actual == WorkResult(count, false)) { "ASSIGNMENT_DUE: $actual, erwartet $count bearbeitete Einheiten" }
    }
}
