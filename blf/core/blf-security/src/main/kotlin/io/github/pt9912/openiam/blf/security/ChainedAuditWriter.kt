package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256

/**
 * `AuditWriter` mit Kette nach `AUDIT_CHAIN_HASH` (SPEC-249): `eventHash` ist SHA-256 über das kanonische JSON des
 * Ereignisses einschließlich `previousHash`; die Wurzel ist SHA-256 der Mandantenkennung. Den Kopf sperrt [AuditLog].
 */
class ChainedAuditWriter(private val log: AuditLog, private val clock: Clock) : AuditWriter {
    override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
        events.forEach { draft ->
            log.append(tx, scope) { head ->
                val previousHash = head.eventHash ?: Sha256.hex(draft.tenantId.value)
                AuditRecord(AuditEvent(draft, previousHash, eventHash(draft, previousHash)), clock.now())
            }
        }
    }

    companion object {
        /**
         * Kanonischer Inhalt eines Ereignisses mit `previousHash`, ohne `eventHash`; `rulePackageId` und
         * `rulePackageVersion` gehen ein, wo das Ereignis sie führt (SPEC-123 a)), `governance` und `drift`, wo sie
         * nicht leer sind.
         */
        fun content(draft: AuditEventDraft, previousHash: String): Map<String, Any?> = rulePackage(draft) +
            governance(draft) +
            drift(draft) +
            mapOf(
                "tenantId" to draft.tenantId.value,
                "auditId" to draft.auditId.toString(),
                "actor" to mapOf("issuer" to draft.actor.issuer, "principalId" to draft.actor.principalId),
                "action" to draft.action,
                "objectRef" to mapOf(
                    "kind" to draft.objectRef.kind,
                    "typeId" to draft.objectRef.typeId,
                    "id" to draft.objectRef.id,
                    "version" to draft.objectRef.version,
                ),
                "occurredAt" to draft.occurredAt.toString(),
                "correlationId" to draft.correlationId,
                "outcome" to draft.outcome,
                "reasonCode" to draft.reasonCode,
                "previousHash" to previousHash,
            )

        private fun rulePackage(draft: AuditEventDraft): Map<String, Any?> =
            if (draft.rulePackageId == null) {
                emptyMap()
            } else {
                mapOf("rulePackageId" to draft.rulePackageId, "rulePackageVersion" to draft.rulePackageVersion)
            }

        private fun governance(draft: AuditEventDraft): Map<String, Any?> =
            if (draft.governance.isEmpty()) emptyMap() else mapOf("governance" to draft.governance)

        private fun drift(draft: AuditEventDraft): Map<String, Any?> =
            if (draft.drift.isEmpty()) emptyMap() else mapOf("drift" to draft.drift)

        fun eventHash(draft: AuditEventDraft, previousHash: String): String =
            Sha256.hex(CanonicalJson.bytes(content(draft, previousHash)))
    }
}
