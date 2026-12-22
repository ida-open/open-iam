package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.iam.identity.sourcelink.RecordSourceAttributes
import io.github.pt9912.openiam.iam.identity.sourcelink.RecordSourceLinks
import io.github.pt9912.openiam.blf.api.RemovalEffect
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditOrganisationChange
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationChange
import io.github.pt9912.openiam.blf.api.MutationObjectReference
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.MutationTargets
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RelationPortAccess
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.domain.IdentityLifecycle
import java.util.UUID

/** Fachlicher Mitschreiber des registrierten Identity-Typs (SPEC-341 Nr. 1 c)). */
class IdentityMutationParticipant(
    private val records: RecordStore,
    private val directory: RecordIdentityDirectory,
    private val dormancy: DormantRelationWriter,
    private val assignmentRevision: RecordAssignmentRevision,
    private val catalog: CatalogView,
    private val relationAccess: (String, String) -> RelationPortAccess?,
    private val clock: Clock,
    standCauses: StandCauseStore,
) : MutationParticipant {
    private val lifecycle = IdentityLifecycleRecorder(records, clock)
    private val archive = IdentityArchiveCleanup(records, directory,
        RecordSourceMarks(records, RecordSourceLinks(records, standCauses), RecordDurableMarkLedger(records)), clock)


    override fun lock(tx: Transaction, tenantId: TenantId, targets: MutationTargets) {
        requireIdentityScope(tx, tenantId)
        if (targets.objectTypeId == IDENTITY && targets.deletesObject) {
            advanceRevision(records, tx, tenantId, ORGANISATION_TABLE, emptyList())
            advancePrincipalRevision(tx, tenantId)
            advanceRevision(records, tx, tenantId, RecordSourceAttributes.REVISION_TABLE, emptyList())
            return
        }
        if (targets.objectTypeId == ORG_UNIT && targets.createsObject) {
            advanceRevision(records, tx, tenantId, ORGANISATION_TABLE, emptyList())
        } else if (targets.objectTypeId == ORG_UNIT || targets.relationTypeIds.any { it in ORGANISATION }) {
            records.get(tx, tenantId, ORGANISATION_TABLE, emptyList(), LockMode.EXCLUSIVE)
        }
        if (RESPONSIBLE in targets.relationTypeIds) {
            records.get(tx, tenantId, PrincipalRecords.REVISION_TABLE, emptyList(), LockMode.EXCLUSIVE)
        } else if (targets.objectTypeId == IDENTITY && !targets.createsObject) {
            records.get(tx, tenantId, PrincipalRecords.REVISION_TABLE, emptyList(), LockMode.SHARED)
        }
        if (targets.objectTypeId == IDENTITY && !targets.createsObject) {
            records.get(tx, tenantId, RecordSourceAttributes.REVISION_TABLE, emptyList(), LockMode.SHARED)
        }
    }

    override fun lockBeforeObjects(tx: Transaction, tenantId: TenantId, objects: List<MutationObjectReference>) {
        assignmentRevision.lock(tx, tenantId, objects.filter { it.typeId == IDENTITY }.map { it.objectId })
    }

    override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) =
        lifecycle.apply(tx, tenantId, changes)

    override fun applied(tx: Transaction, tenantId: TenantId, change: MutationChange, causes: CauseSet,
        correlationId: String) {
        super.applied(tx, tenantId, change, causes, correlationId)
        val relations = change.addedRelations + change.removedRelations
        val removedIdentities = change.objects.mapNotNull {
            it.before?.takeIf { old -> old.typeId == IDENTITY && it.after == null }?.id
        }
        if (removedIdentities.isEmpty()) advanceRelationRevisions(tx, tenantId, change, relations)
        assignmentRevision.advance(tx, tenantId, relations.flatMap(::identities) + removedIdentities)
        change.addedRelations.forEach { recordDormancy(tx, tenantId, it, causes) }
    }

    override fun replayDeletion(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID,
        causes: CauseSet, correlationId: String,
    ): RemovalEffect {
        requireIdentityScope(tx, tenantId)
        dormancy.removeArchivedObject(tx, tenantId, typeId, objectId, causes)
        return if (typeId == IDENTITY) RemovalEffect(auditEvents = archive.remove(tx, tenantId, objectId, causes,
            correlationId))
            else RemovalEffect()
    }

    /** Die drei Mandantenzähler einer Identitätslöschung sind bereits in `lock` erhöht. */
    private fun advanceRelationRevisions(
        tx: Transaction, tenantId: TenantId, change: MutationChange, relations: List<RelationRef>,
    ) {
        val unitDeleted = change.objects.any { it.after == null && it.before?.typeId == ORG_UNIT }
        if (unitDeleted || relations.any { it.relationTypeId in ORGANISATION }) {
            advanceRevision(records, tx, tenantId, ORGANISATION_TABLE, emptyList())
        }
        if (relations.any { it.relationTypeId == RESPONSIBLE }) advancePrincipalRevision(tx, tenantId)
    }

    private fun advancePrincipalRevision(tx: Transaction, tenantId: TenantId) =
        advanceRevision(records, tx, tenantId, PrincipalRecords.REVISION_TABLE, emptyList(),
            mapOf("had_person" to TypedValue.Bool(false)))

    override fun rejected(tx: Transaction, tenantId: TenantId, event: AuditEventDraft): AuditEventDraft {
        requireIdentityScope(tx, tenantId)
        val type = event.objectRef.typeId
        val action = when (type) {
            RESPONSIBLE -> "RESPONSIBLE_CHANGE"
            ORG_UNIT, in ORGANISATION -> "ORGANISATION_CHANGE"
            else -> return event
        }
        val organisation = AuditOrganisationChange("MANAGED_WRITE", relationTypeId = type.takeUnless { it == ORG_UNIT })
        return event.copy(action = action, organisation = organisation)
    }

    private fun recordDormancy(tx: Transaction, tenantId: TenantId, relation: RelationRef, causes: CauseSet) {
        if (relation.relationTypeId in SYSTEM_RELATIONS) return
        val registration = catalog.relation(relation.relationTypeId) ?: return
        val managed = relationAccess(registration.sourceTypeId, relation.relationTypeId)?.managed == true
        if (managed && relation.relationTypeId !in DORMANCY_RELATIONS) return
        val participants = identities(relation)
        val candidates = if (relation.relationTypeId == RESPONSIBLE) listOf(relation.targetId) else participants
        for (identityId in candidates) {
            val state = directory.lifecycle(tx, tenantId, identityId)
            if (state?.state == DirectoryState.DELETED ||
                state?.state == DirectoryState.DISABLED && state.reason == DirectoryReason.LEFT
            ) {
                val people = participants.flatMap { directory.personIds(tx, tenantId, it) }
                dormancy.record(tx, tenantId, DormantRelationEntry(identityId, relation, people, clock.now()), causes)
            }
        }
    }

    private fun identities(relation: RelationRef): List<UUID> {
        val registration = catalog.relation(relation.relationTypeId) ?: return emptyList()
        return listOfNotNull(
            relation.sourceId.takeIf { registration.sourceTypeId == IDENTITY },
            relation.targetId.takeIf { registration.definition.targetTypeId == IDENTITY },
        )
    }

    private companion object {
        const val IDENTITY = IdentityLifecycle.IDENTITY_TYPE_ID
        const val ORG_UNIT = "org_unit"
        const val RESPONSIBLE = "identity_responsible"
        const val ORGANISATION_TABLE = "iam_org_revision"
        val ORGANISATION = setOf("org_unit_parent", "identity_unit", "identity_manager")
        val SYSTEM_RELATIONS = setOf("role_assignment", "account_of")
        val DORMANCY_RELATIONS = setOf("identity_unit", "identity_manager", RESPONSIBLE)
    }
}
