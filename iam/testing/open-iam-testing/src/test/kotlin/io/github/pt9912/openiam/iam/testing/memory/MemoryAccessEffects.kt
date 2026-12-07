package io.github.pt9912.openiam.iam.testing.memory

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256
import io.github.pt9912.openiam.iam.api.AccessOfferDefinition
import io.github.pt9912.openiam.iam.api.ApprovalStage
import io.github.pt9912.openiam.iam.api.ChangeKind
import io.github.pt9912.openiam.iam.api.RoleDefinition
import io.github.pt9912.openiam.iam.testing.CatalogEvidence
import io.github.pt9912.openiam.iam.testing.ResourceRef
import java.time.Instant
import java.util.UUID

internal enum class AccessEvidenceDefect {
    AUDIT_MISSING, AUDIT_WRONG_OBJECT, OUTBOX_MISSING, OUTBOX_WRONG_TENANT, RELATION_EVENT_MISSING, OUTBOX_WRONG_CALL,
    CATALOG_AUDIT_OMITS_DEFINITION, CATALOG_AUDIT_WRONG_FIELD,
}

/** Beobachtbare Folgen der Zustandsänderungen, getrennt vom Fixture-Aufbau (SPEC-314 Nr. 4 und 5). */
internal class MemoryAccessEffects(private val tenant: TenantId) {
    val audit = ArrayList<AuditEventDraft>()
    val outbox = ArrayList<OutboxEntry>()
    var defect: AccessEvidenceDefect? = null
    private var sequence = 0L

    fun reset() {
        audit.clear()
        outbox.clear()
        sequence = 0
    }

    fun assignment(
        entry: AssignmentEntry,
        now: Instant,
        transition: String,
        context: SecurityContext? = null,
        previousRelation: Boolean = false,
    ) {
        val id = entry.id.toString()
        val roleId = entry.roleId.toString()
        val identityId = entry.identityId.toString()
        audit(now, context, "ROLE_ASSIGNMENT_CHANGE", ObjectRef("ROLE_ASSIGNMENT", null, id, entry.version),
            Governance(transition, toState = entry.state.name, identityId = identityId,
                roleId = roleId, assignmentId = id, validFrom = entry.validFrom, validTo = entry.validTo,
                endReason = entry.endReason?.name))
        val fields = validity(entry.state.name, entry.validFrom, entry.validTo) +
            mapOf("assignmentId" to id, "identityId" to identityId, "roleId" to roleId)
        event(now, context, "RoleAssignmentChanged.v1", entry.id, entry.identityId, entry.version, fields)
        if (previousRelation != entry.relationPresent) {
            relationEvent(now, context, entry.id, ResourceRef.Relation(entry.roleId, "role_assignment", entry.identityId),
                entry.relationPresent)
        }
    }

    fun grant(
        entry: GrantEntry,
        now: Instant,
        transition: String,
        context: SecurityContext? = null,
        previousRelation: Boolean = false,
    ) {
        val id = entry.id.toString()
        val targetId = entry.targetId.toString()
        val identityId = entry.identityId.toString()
        audit(now, context, "ACCESS_GRANT_CHANGE", ObjectRef("ACCESS_GRANT", null, id, entry.version),
            Governance(transition, toState = entry.state.name, identityId = identityId,
                targetId = targetId, offerId = entry.offerId?.toString(), grantId = id, validFrom = entry.validFrom,
                validTo = entry.validTo, endReason = entry.endReason))
        val fields = validity(entry.state.name, entry.validFrom, entry.validTo) +
            mapOf("grantId" to id, "identityId" to identityId, "targetId" to targetId, "relationTypeId" to entry.relationTypeId)
        val offer = entry.offerId?.let { mapOf("offerId" to it.toString()) }.orEmpty()
        event(now, context, "AccessGrantChanged.v1", entry.id, entry.identityId, entry.version, fields + offer)
        if (previousRelation != entry.relationPresent) {
            relationEvent(now, context, entry.id, ResourceRef.Relation(entry.identityId, entry.relationTypeId, entry.targetId),
                entry.relationPresent)
        }
    }

    private fun validity(state: String, from: Instant, to: Instant?): Map<String, String> = buildMap {
        put("state", state)
        put("validFrom", from.toString())
        to?.let { put("validTo", it.toString()) }
    }

    private fun relationEvent(
        now: Instant,
        context: SecurityContext?,
        recordId: UUID,
        relation: ResourceRef.Relation,
        created: Boolean,
    ) {
        if (defect == AccessEvidenceDefect.RELATION_EVENT_MISSING) return
        val id = UUID(recordId.mostSignificantBits xor 0x2000, recordId.leastSignificantBits)
        val fields = mapOf(
            "relationId" to id.toString(),
            "relationTypeId" to relation.relationTypeId,
            "sourceId" to relation.sourceId.toString(),
            "targetId" to relation.targetId.toString(),
            "change" to if (created) "CREATED" else "DELETED",
        )
        val version = if (created) 1L else 2L
        event(now, context, "RelationChanged.v2", id, relation.sourceId, version, fields + ("version" to version))
    }

    fun <D> catalog(
        now: Instant,
        context: SecurityContext,
        evidence: CatalogEvidence,
        change: ChangeData<D>,
        previous: D?,
        transition: String,
    ) {
        val role = evidence == CatalogEvidence.ROLE
        val id = change.objectId.toString()
        val before = definition(previous).takeUnless { change.kind == ChangeKind.CREATE }
        val after = definition(change.proposed).takeUnless { change.kind == ChangeKind.DELETE }
        val includeDefinition = defect != AccessEvidenceDefect.CATALOG_AUDIT_OMITS_DEFINITION
        val auditAfter = if (defect == AccessEvidenceDefect.CATALOG_AUDIT_WRONG_FIELD) {
            after?.let { it + ("approvalRequired" to false) }
        } else after
        val governance = Governance(
            transition, toState = change.state.name,
            roleId = id.takeIf { role }, offerId = id.takeUnless { role },
            before = before.takeIf { includeDefinition }, after = auditAfter.takeIf { includeDefinition },
        )
        audit(now, context, evidence.action, ObjectRef(evidence.kind, null, change.changeId.toString(), change.version),
            governance)
    }

    fun <D> catalogEvent(
        now: Instant,
        context: SecurityContext,
        evidence: CatalogEvidence,
        change: ChangeData<D>,
        current: Stored<D>?,
    ) {
        val version = current?.version ?: ((change.baseVersion ?: 0L) + 1)
        event(now, context, evidence.event, change.objectId, change.objectId, version,
            mapOf(evidence.idField to change.objectId.toString()))
    }

    private fun definition(value: Any?): Map<String, Any>? = when (value) {
        is RoleDefinition -> buildMap {
            put("permissions", value.permissions)
            put("owners", value.owners.map(::actorFields))
            put("approvalRequired", value.approvalRequired)
            put("approvalStages", value.approvalStages.map(::stageFields))
            put("identityKinds", value.identityKinds.map { it.name })
            value.maxAssignmentDays?.let { put("maxAssignmentDays", it.toLong()) }
        }
        is AccessOfferDefinition -> buildMap {
            put("relationTypeId", value.relationTypeId)
            value.responsibleRelationTypeId?.let { put("responsibleRelationTypeId", it) }
            value.displayAttributeId?.let { put("displayAttributeId", it) }
            put("approvalRequired", value.approvalRequired)
            put("approvalStages", value.approvalStages.map(::stageFields))
            put("identityKinds", value.identityKinds.map { it.name })
            value.maxAccessDays?.let { put("maxAccessDays", it.toLong()) }
        }
        else -> null
    }

    private fun actorFields(actor: Actor) = mapOf("issuer" to actor.issuer, "principalId" to actor.principalId)

    private fun stageFields(stage: ApprovalStage): Map<String, Any> = buildMap {
        put("kind", stage.kind.name)
        put("approvals", stage.approvals.toLong())
        stage.approvers?.let { put("approvers", it.map(::actorFields)) }
    }

    fun audit(
        now: Instant,
        context: SecurityContext?,
        action: String,
        reference: ObjectRef,
        governance: Governance,
        auditActor: Actor = actor(context),
        outcome: String = "SUCCESS",
    ) {
        if (defect == AccessEvidenceDefect.AUDIT_MISSING) return
        val ref = if (defect == AccessEvidenceDefect.AUDIT_WRONG_OBJECT) reference.copy(id = "other") else reference
        audit += AuditEventDraft(tenant, nextId(), auditActor, action, ref, now,
            context?.correlationId ?: "governance-scheduler", outcome, governance = governance)
    }

    fun event(
        now: Instant,
        context: SecurityContext?,
        type: String,
        aggregate: UUID,
        key: UUID,
        version: Long,
        fields: Map<String, Any>,
        eventCauses: CauseSet? = null,
    ) {
        if (defect == AccessEvidenceDefect.OUTBOX_MISSING) return
        val bodyTenant = if (defect == AccessEvidenceDefect.OUTBOX_WRONG_TENANT) "other" else tenant.value
        val eventId = nextId()
        val correlationId = if (defect == AccessEvidenceDefect.OUTBOX_WRONG_CALL) "other-call"
        else context?.correlationId ?: "governance-scheduler"
        val body = CanonicalJson.bytes(mapOf(
            "tenantId" to bodyTenant,
            "eventId" to eventId.toString(),
            "type" to type,
            "aggregateId" to aggregate.toString(),
            "aggregateVersion" to version,
            "occurredAt" to AuditJson.timestamp(now),
            "correlationId" to correlationId,
            "payload" to fields,
        ))
        val actor = actor(context)
        val origin = if (context == null) CauseOrigin.SCHEDULE else CauseOrigin.COMMAND
        val causes = eventCauses ?: CauseSet.of(setOf(origin), setOf(ActorRecord(actor.issuer, actor.principalId)))
        outbox += OutboxEntry(eventId, aggregate, now, type, key.toString(), mapOf("tenantId" to tenant.value), null,
            body, Sha256.hex(body), causes)
    }

    private fun nextId() = UUID(0x7000, ++sequence)

    private fun actor(context: SecurityContext?) = context?.let { Actor(it.issuer, it.principalId) }
        ?: Actor("system", "governance-scheduler")
}
