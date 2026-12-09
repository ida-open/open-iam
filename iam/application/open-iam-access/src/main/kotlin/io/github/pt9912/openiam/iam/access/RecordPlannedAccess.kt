package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectStoreReads
import io.github.pt9912.openiam.blf.api.PlannedRelationSource
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.iam.api.AssignmentState
import java.time.Instant
import java.util.UUID

/** Vorgemerkte Rollenreferenz einer offenen ASSIGN-Anfrage. */
data class OpenRoleRequest(val requestId: String, val roleId: String, val validFrom: Instant?, val validTo: Instant?)

/** Beiträge offener Anträge, wenn die Komposition eine Antragsverwaltung bindet (SPEC-388 Nr. 1 e)). */
interface OpenAccessRequests {
    fun roleAssignments(tx: Transaction, tenantId: TenantId, identityId: UUID): List<OpenRoleRequest>

    fun plannedAccess(
        tx: Transaction, tenantId: TenantId, identityId: UUID, excludedRequestId: String?,
    ): List<RelationRef>
}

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
        const val TABLE = "iam_access_grant"
        private const val IDENTITY_INDEX = "iam_access_grant_identity_id"
    }
}
