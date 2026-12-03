package io.github.pt9912.openiam.blf.api

import java.time.Instant
import java.util.UUID

data class Actor(val issuer: String, val principalId: String)

data class ObjectRef(val kind: String, val typeId: String?, val id: String, val version: Long?)

/**
 * Audit-Ereignis ohne Kettenwerte, wie es der Anwendungsfall übergibt (SPEC-123). `rulePackageId` und
 * `rulePackageVersion` nennen den Stand, dessen Regel die erfasste Änderung bewirkt hat (SPEC-123 a)), sonst fehlen
 * beide; einzeln lässt sich keines der beiden bilden. `governance` trägt die Kennungen eines Ereignisses der Governance
 * (SPEC-314 Nr. 4 b)), sonst ist es leer. `drift` trägt die Felder eines `DRIFT_REPORTED` (SPEC-123 g)), sonst ist es
 * leer.
 */
data class AuditEventDraft(
    val tenantId: TenantId,
    val auditId: UUID,
    val actor: Actor,
    val action: String,
    val objectRef: ObjectRef,
    val occurredAt: Instant,
    val correlationId: String,
    val outcome: String,
    val reasonCode: String? = null,
    val rulePackageId: String? = null,
    val rulePackageVersion: String? = null,
    val governance: Map<String, String> = emptyMap(),
    val drift: Map<String, String> = emptyMap(),
) {
    init {
        require((rulePackageId == null) == (rulePackageVersion == null)) {
            "rulePackageId und rulePackageVersion stehen nur gemeinsam (SPEC-123 a))"
        }
    }
}

/** Audit-Ereignis mit seinen Kettenwerten (SPEC-123, SPEC-249). */
data class AuditEvent(val draft: AuditEventDraft, val previousHash: String, val eventHash: String)

data class AuditHead(val auditId: UUID?, val eventHash: String?)

data class AuditRecord(val event: AuditEvent, val appendedAt: Instant)

/** Kette des Audits (SPEC-441 Nr. 7): `append` sperrt den Kopf bis zum Ende der Transaktion; den Hash bildet `seal`. */
interface AuditLog {
    fun append(tx: Transaction, scope: TransactionScope, seal: (AuditHead) -> AuditRecord): AuditRecord
}

/** Schreiber des Audits für alle Anwendungsfälle (SPEC-440 Nr. 6, Umsetzung `blf-security`). */
interface AuditWriter {
    fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>)
}
