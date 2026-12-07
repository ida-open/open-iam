package io.github.pt9912.openiam.blf.security

import io.github.pt9912.openiam.blf.api.AuditEvent
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditLog
import io.github.pt9912.openiam.blf.api.AuditRecord
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.model.AuditJson
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.Sha256

/**
 * `AuditWriter` mit Kette nach `AUDIT_CHAIN_HASH` (SPEC-249): `eventHash` ist SHA-256 über das kanonische JSON
 * (RFC 8785) des Ereignisses einschließlich `previousHash`; die Wurzel ist SHA-256 der Mandantenkennung. Den Kopf
 * sperrt [AuditLog]. Die Kodierung trägt die bisherige Mandantenform mit `governance` und `drift`.
 */
class ChainedAuditWriter(private val log: AuditLog, private val clock: Clock) : AuditWriter {
    override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
        require(scope is TransactionScope.Tenant) { "Der Schreiber kodiert die Kette eines Mandanten" }
        events.forEach { draft ->
            require(tenantForEncoding(draft) == scope.tenantId) {
                "Die Mandantenkennung des Ereignisses passt nicht zur Kette"
            }
        }
        events.forEach { draft ->
            log.append(tx, scope) { head ->
                val previousHash = head.eventHash ?: Sha256.hex(scope.tenantId.value)
                AuditRecord(AuditEvent(draft, previousHash, eventHash(draft, previousHash)), clock.now())
            }
        }
    }

    companion object {
        /**
         * Kanonischer Inhalt eines Ereignisses mit `previousHash`, ohne `eventHash` (SPEC-123 Manipulationserkennung a)
         * (1) bis (3)): ein Feld ohne Wert fehlt samt Schlüssel, `occurredAt` hat die Form nach SPEC-268, `governance`
         * und `drift` gehen ein, wo das Ereignis sie führt, `rulePackageId` und `rulePackageVersion` gemeinsam.
         */
        fun content(draft: AuditEventDraft, previousHash: String): Map<String, Any> = buildMap {
            put("tenantId", tenantForEncoding(draft).value)
            put("auditId", draft.auditId.toString())
            put("actor", mapOf("issuer" to draft.actor.issuer, "principalId" to draft.actor.principalId))
            put("action", draft.action)
            put("objectRef", objectRef(draft.objectRef))
            put("occurredAt", AuditJson.timestamp(draft.occurredAt))
            put("correlationId", draft.correlationId)
            put("outcome", draft.outcome)
            put("previousHash", previousHash)
            draft.reasonCode?.let { put("reasonCode", it) }
            draft.rulePackageId?.let {
                put("rulePackageId", it)
                put("rulePackageVersion", requireNotNull(draft.rulePackageVersion))
            }
            draft.governance?.let { put("governance", AuditJson.governance(it)) }
            draft.drift?.let { put("drift", AuditJson.drift(it)) }
        }

        private fun tenantForEncoding(draft: AuditEventDraft): TenantId {
            val tenant = requireNotNull(draft.tenantId) { "Der Schreiber kodiert die Kette eines Mandanten" }
            require(listOf(
                draft.lifecycle, draft.policyChange, draft.tenantChange,
                draft.evaluations, draft.decisionId, draft.allowlistChange, draft.ruleApproval,
                draft.archiveChange, draft.messagingChange, draft.chainMaintenance, draft.rejectionSummary,
                draft.confirmation, draft.organisation, draft.zoneChange, draft.principalLink, draft.principalOpening,
                draft.reidentification, draft.pseudonymizationRun, draft.rightsChange, draft.referenceRemoval,
                draft.source, draft.sourceRun, draft.inventory, draft.targetSetting, draft.targetChange,
                draft.bindingChange, draft.accountRelease,
            ).all { it == null }) { "Die Feldgruppe hat in diesem Schreiber keine kanonische Kodierung" }
            return tenant
        }

        private fun objectRef(ref: ObjectRef): Map<String, Any> = buildMap {
            put("kind", ref.kind)
            put("id", ref.id)
            ref.typeId?.let { put("typeId", it) }
            ref.version?.let { put("version", it) }
        }

        fun eventHash(draft: AuditEventDraft, previousHash: String): String =
            Sha256.hex(CanonicalJson.bytes(content(draft, previousHash)))
    }
}
