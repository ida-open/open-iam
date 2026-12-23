package io.github.pt9912.openiam.iam.access.grant

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.iam.api.AssignmentState
import io.github.pt9912.openiam.iam.access.OpenAccessRequests
import io.github.pt9912.openiam.iam.access.accessRows
import io.github.pt9912.openiam.iam.access.accessText
import io.github.pt9912.openiam.iam.access.hasIdentity
import io.github.pt9912.openiam.iam.access.requireAccessScope
import java.util.UUID

/** Vorgemerkte Zugriffe im Lesestand des Aufrufers (SPEC-388 Nr. 1 e)). */
class RecordPlannedAccess(
    private val grants: RecordStore,
    private val objects: ObjectStoreReads,
    private val clock: Clock,
    private val requests: OpenAccessRequests? = null,
) : PlannedRelationSource {
    override fun planned(
        tx: Transaction, tenantId: TenantId, identityId: UUID, excludedRequestId: String?,
    ): List<RelationRef> {
        requireAccessScope(tx, tenantId)
        if (!objects.hasIdentity(tx, tenantId, identityId)) return emptyList()
        val at = clock.now()
        val entries = grants.accessRows(tx, tenantId, TABLE, IDENTITY_INDEX, identityId)
            .filter { AssignmentState.valueOf(it.accessText("state")) == AssignmentState.SCHEDULED }
            .filter { row -> (row.fields["valid_to"] as RecordValue.DateTime?)?.value?.let { at < it } ?: true }
            .map { row ->
                val target = UUID.fromString(row.accessText("target_id"))
                RelationRef(row.accessText("relation_type_id"), identityId, target)
            }
        val open = requests?.plannedAccess(tx, tenantId, identityId, excludedRequestId).orEmpty()
        return (entries + open).distinct().toList()
    }

    companion object {
        private const val TABLE = "iam_access_grant"
        private const val IDENTITY_INDEX = "iam_access_grant_identity_id"
    }
}
