package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.EventDraft
import io.github.pt9912.openiam.blf.api.EventWriter
import io.github.pt9912.openiam.blf.api.Governance
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RemovalEffect
import io.github.pt9912.openiam.blf.api.RemovedRelation
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.iam.access.grant.EndedGrant
import io.github.pt9912.openiam.iam.access.grant.RecordAccessGrants
import io.github.pt9912.openiam.iam.api.AssignmentState
import java.util.UUID

/** Fachwirkungen des registrierten Access-Moduls aus dem gebundenen Archivstart. */
class AccessMutationParticipant(
    private val assignments: AssignmentGate,
    records: RecordStore,
    catalog: CatalogView,
    private val objects: ObjectStoreReads,
    private val stands: StandCauseStore,
    private val events: EventWriter,
    private val clock: Clock,
    private val ids: () -> UUID = UUID::randomUUID,
) : MutationParticipant {
    private val grants = RecordAccessGrants(records, catalog, stands)

    override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) = Unit

    override fun lockBeforeObjects(tx: Transaction, tenantId: TenantId, objects: List<MutationObjectReference>) {
        grants.lockTargets(tx, tenantId, objects) { identities ->
            assignments.lockReplayAssignments(tx, tenantId, objects, identities)
        }
    }

    override fun replayDeletion(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID,
        causes: CauseSet, correlationId: String,
    ): RemovalEffect {
        requireAccessScope(tx, tenantId)
        if (typeId == "access_offer") uniteOffer(tx, tenantId, objectId, causes)
        val assignmentEffects = assignments.replayAssignments(tx, tenantId, typeId, objectId, causes, correlationId)
        val ended = grants.endOfObject(tx, tenantId, typeId, objectId, causes)
        val audits = ended.map { grant -> grantEnded(tx, tenantId, grant, causes, correlationId) }
        val relations = ended.filter { it.before == AssignmentState.ACTIVE }.map { RemovedRelation(it.relation, true) }
        val relationsWithIdentity = relations.map { it.relation } + assignmentEffects.relations.map { it.relation }
        val onlyScheduled = ended.filter { grant -> grant.identityId != objectId &&
            relationsWithIdentity.none { it.sourceId == grant.identityId || it.targetId == grant.identityId } }
                .map { it.identityId }.distinct()
        assignments.advanceGrantRevisions(tx, tenantId, onlyScheduled)
        return assignmentEffects.copy(relations = assignmentEffects.relations + relations,
            auditEvents = assignmentEffects.auditEvents + audits)
    }

    /** Der Archivstart hält das Angebot bis zum Löschen gesperrt (SPEC-125 g), SPEC-423 Nr. 4 b)). */
    private fun uniteOffer(tx: Transaction, tenantId: TenantId, id: UUID, causes: CauseSet) {
        val offer = checkNotNull(objects.find(tx, tenantId, "access_offer", id, forUpdate = false))
        val relation = offer.properties.getValue("relationTypeId") as TypedValue.Text
        val responsible = offer.properties["responsibleRelationTypeId"] as TypedValue.Text?
        for (type in listOfNotNull(relation.value, responsible?.value).distinct().sorted()) {
            stands.unite(tx, tenantId, StandKey.Offers(type), causes)
        }
    }

    private fun grantEnded(tx: Transaction, tenantId: TenantId, grant: EndedGrant, causes: CauseSet,
        correlationId: String,
    ): AuditEventDraft {
        val now = clock.now()
        val payload = mapOf("grantId" to grant.grantId, "offerId" to grant.offerId,
            "identityId" to grant.identityId.toString(), "relationTypeId" to grant.relation.relationTypeId,
            "targetId" to grant.targetId.toString(), "state" to AssignmentState.ENDED.name,
            "validFrom" to AuditJson.timestamp(grant.validFrom)) +
            listOfNotNull(grant.validTo?.let { "validTo" to AuditJson.timestamp(it) }).toMap()
        events.append(tx, tenantId, EventDraft(eventId = ids(), type = "AccessGrantChanged.v1",
            aggregateId = UUID.fromString(grant.grantId), aggregateVersion = grant.version, occurredAt = now,
            correlationId = correlationId, key = grant.identityId.toString(), payload = payload, causes = causes))
        return AuditEventDraft(tenantId, ids(), Actor("system", "bootstrap"), "ACCESS_GRANT_CHANGE",
            ObjectRef("ACCESS_GRANT", null, grant.grantId, grant.version), now, correlationId, "EXECUTED",
            governance = Governance("END", identityId = grant.identityId.toString(), offerId = grant.offerId,
                targetId = grant.targetId.toString(), grantId = grant.grantId, endReason = grant.reason.name,
                fromState = grant.before.name, toState = AssignmentState.ENDED.name))
    }
}
