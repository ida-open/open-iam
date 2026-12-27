package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.Sha256
import java.time.Instant
import java.util.UUID

/** Eine Kette: die eines Mandanten oder die der Installation mit deren Kennung (SPEC-123, SPEC-352 Nr. 1). */
internal class AuditChainId private constructor(val scope: TransactionScope, private val id: String, val root: String) {
    val tenantId: TenantId? get() = (scope as? TransactionScope.Tenant)?.tenantId

    fun includes(event: AuditEventDraft): Boolean = when (scope) {
        is TransactionScope.Tenant -> event.tenantId == scope.tenantId
        TransactionScope.Installation -> event.installationId == id
    }

    /** Ereignis über die Kette selbst; `version` ist die [sequence] des Prüfpunkts (SPEC-123 c)). */
    fun event(action: String, actor: Actor, sequence: Long, at: Instant, correlationId: String) = AuditEventDraft(
        tenantId = tenantId, auditId = UUID.randomUUID(), actor = actor, action = action,
        objectRef = ObjectRef("AUDIT_CHAIN", null, id, sequence), occurredAt = at, correlationId = correlationId,
        outcome = "EXECUTED", installationId = id.takeIf { tenantId == null },
    )

    companion object {
        fun tenant(tenantId: TenantId) =
            AuditChainId(TransactionScope.Tenant(tenantId), tenantId.value, Sha256.hex(tenantId.value))

        fun installation(installationId: String) =
            AuditChainId(TransactionScope.Installation, installationId, AuditJson.installationRoot(installationId))
    }
}
