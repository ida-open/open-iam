package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditPseudonymizationRun
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import java.util.UUID

/** Die Ereignisse eines Laufs führen Fortschrittszahlen und die Laufkennung (SPEC-241 Nr. 2 c)). */
internal class RunEvents(private val audit: AuditWriter, private val clock: Clock) {
    fun worker(tx: Transaction, tenant: TenantId, row: Record, failure: String? = null) {
        val outcome = if (failure == null) "EXECUTED" else "QUARANTINED"
        val draft = event(tenant, row.runId(), Actor("system", "pseudonymization-run"), UUID.randomUUID().toString())
        audit.append(tx, TransactionScope.Tenant(tenant), listOf(draft.copy(
            outcome = outcome, reasonCode = failure, pseudonymizationRun = progress(row),
        )))
    }

    fun rejected(tenant: TenantId, id: UUID, actor: Actor, correlation: String) =
        event(tenant, id, actor, correlation).copy(outcome = "REJECTED", reasonCode = ErrorCode.ACCESS_DENIED.name)

    fun resume(tx: Transaction, tenant: TenantId, id: UUID, actor: Actor, correlation: String, row: Record) {
        val draft = event(tenant, id, actor, correlation).copy(outcome = "RESUMED", pseudonymizationRun = progress(row))
        audit.append(tx, TransactionScope.Tenant(tenant), listOf(draft))
    }

    private fun progress(row: Record) = AuditPseudonymizationRun(
        row.runId(), row.countOf("processed"), row.runView().total,
    )

    private fun event(tenant: TenantId, id: UUID, actor: Actor, correlation: String) = AuditEventDraft(
        tenantId = tenant, auditId = UUID.randomUUID(), actor = actor, action = "PSEUDONYMIZATION_RUN",
        objectRef = ObjectRef("PSEUDONYMIZATION_RUN", null, id.toString(), null),
        occurredAt = clock.now(), correlationId = correlation, outcome = "EXECUTED",
    )
}
