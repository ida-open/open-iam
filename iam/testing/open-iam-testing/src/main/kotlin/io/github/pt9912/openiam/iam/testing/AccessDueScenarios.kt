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
        val context = cast.proposer.context("role.assign").copy(correlationId = uuid(0x7301).toString())
        fun seed(identity: UUID, from: Instant, to: Instant): SubjectRow {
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
        val first = seed(cast.approver.identityId, beginning, expiry)
        checkEvidence(before, descriptor, first, cast.proposer.actor, "CREATE", context.correlationId)
        val after = seed(cast.other.identityId, expiry, expiry.plusSeconds(10))
        val blocked = seed(plannedIdentity(f), expiry, expiry.plusSeconds(10))
        observesBoundaries(f, subject.work, descriptor, first, after, blocked)
        val late = seed(cast.member("late-assignment", "person-late").identityId, expiry.plusSeconds(2),
            expiry.plusSeconds(4))
        observesCatchUp(f, subject.work, descriptor, late)
    }

    fun grant(subject: AccessGrantSubject) {
        val f = subject.fixture
        f.reset()
        val cast = Cast(f)
        val relationType = "rel.due"
        f.declareRelation(AccessRelation(relationType, "target-type"))
        val offerId = f.offer(offerDefinition("due-offer", relationType)).offerId
        fun seed(identity: UUID, from: Instant, to: Instant): SubjectRow {
            val relation = ResourceRef.Relation(identity, relationType, uuid(0x7000))
            val id = f.grant(identity, relationType, relation.targetId, from, to)
            return SubjectRow(id, identity, relation, from, to, offerId) {
                val record = requireNotNull(f.grantRecord(id))
                Row(record.state, record.endReason, record.version)
            }
        }
        val descriptor = EventType("ACCESS_GRANT_CHANGE", "ACCESS_GRANT", "AccessGrantChanged.v1", "grantId")
        val first = seed(cast.approver.identityId, beginning, expiry)
        val after = seed(cast.other.identityId, expiry, expiry.plusSeconds(10))
        val blocked = seed(plannedIdentity(f), expiry, expiry.plusSeconds(10))
        observesBoundaries(f, subject.work, descriptor, first, after, blocked)
        val late = seed(cast.member("late-grant", "person-late").identityId, expiry.plusSeconds(2),
            expiry.plusSeconds(4))
        observesCatchUp(f, subject.work, descriptor, late)
        val before = AccessObservations(f)
        val actor = cast.proposer
        val context = actor.context("relation.delete").copy(correlationId = uuid(0x7302).toString())
        subject.port.revoke(context, after.id, after.record().version, "due-revoke")
        checkEvidence(before, descriptor, after, actor.actor, "END", context.correlationId)
        before.newOutbox().checkRelationEvent(after.relation, "DELETED", context.correlationId)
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

    private fun observesCatchUp(fixture: AccessFixture, work: IamBackgroundWorkPort, type: EventType, row: SubjectRow) {
        fixture.setNow(row.from.plusSeconds(1))
        val start = AccessObservations(fixture)
        runDue(work, 1)
        checkRecord(fixture, row, AssignmentState.ACTIVE, null, 2L)
        checkEvidence(start, type, row, scheduler, "START")
        start.newOutbox().checkRelationEvent(row.relation, "CREATED")

        fixture.setNow(row.to.plusSeconds(1))
        val end = AccessObservations(fixture)
        runDue(work, 1)
        checkRecord(fixture, row, AssignmentState.ENDED, "EXPIRED", 3L)
        checkEvidence(end, type, row, scheduler, "END")
        end.newOutbox().checkRelationEvent(row.relation, "DELETED")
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
        correlationId: String? = null,
    ) {
        val audit = start.newAudit().filter { it.action == type.action }
        oracle(audit.size == 1) { "die Änderung erzeugt nicht genau ein Governance-Audit-Ereignis" }
        checkAudit(audit.single(), type, row, actor, transition)
        checkEvent(start.newOutbox(), type, row, correlationId)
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

    private fun checkEvent(
        events: List<OutboxEntry>,
        type: EventType,
        row: SubjectRow,
        correlationId: String? = null,
    ) {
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
        events.checkAccessEvent(
            type.event, row.identity, type.idField, row.id, actual.version, details + references, correlationId,
        )
    }

    private fun List<OutboxEntry>.checkRelationEvent(
        relation: ResourceRef.Relation,
        change: String,
        correlationId: String? = null,
    ): UUID {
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
            "RelationChanged.v2", relation.sourceId, "relationId", id, version,
            fields + ("version" to version), correlationId,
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
