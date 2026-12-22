package io.github.pt9912.openiam.iam.access

import io.github.pt9912.openiam.blf.api.RelationRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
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
