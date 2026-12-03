package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID

/**
 * Schreibt einen Auftrag per Compare-and-Set auf `leaseVersion` und `version` und erzeugt mit jedem Übergang in `VERIFIED`,
 * `QUARANTINED` oder `DISCARDED` in derselben Transaktion genau ein Audit-Ereignis (SPEC-123, „Ergebnis-Audit der
 * Provisionierung"): `PROVISIONING_RESULT` mit `VERIFIED`, `PERMANENT_FAILURE` oder `QUARANTINED`, bei einem überholten
 * Auftrag `PROVISIONING_DECISION` mit `DISCARDED`. Das Ergebnis folgt allein dem `reasonCode`: `RETRIES_EXHAUSTED`,
 * `VERIFICATION_MISMATCH` und `MATCH_AMBIGUOUS` sind `QUARANTINED`, jeder andere `PERMANENT_FAILURE`; ohne `reasonCode` des
 * Ziels steht `OPERATION_REJECTED` im Ereignis. Handelnder ist
 * `system` / `provisioning-worker` (SPEC-123 e1); das Ereignis trägt Kennungen und Codes, nie `lastErrorCode`, Zugangsdaten,
 * Attributwerte oder Zielantworttexte. Das Anfügen ist der letzte Schritt nach dem Schreiben des Auftrags und seiner
 * Begleitwirkung; scheitert der Compare-and-Set, entsteht kein Ereignis.
 */
internal class OrderWriter(
    private val records: RecordStore,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val ids: () -> UUID,
) {
    /**
     * Schreibt [next] für [current]; `false`, wenn der Compare-and-Set scheitert. [alongside] läuft nach dem Schreiben, vor
     * dem Ereignis. [correlationId] ist die der Ursache des Übergangs, ohne Angabe die des Auftrags.
     */
    fun write(
        tx: Transaction,
        tenantId: TenantId,
        current: ProvisioningOrder,
        next: ProvisioningOrder,
        correlationId: String = next.correlationId,
        alongside: () -> Unit = {},
    ): Boolean {
        val stored = records.update(
            tx,
            tenantId,
            ProvisioningRecords.ORDER_TABLE,
            ProvisioningRecords.orderKey(current.orderId),
            Record(
                mapOf(
                    "lease_version" to TypedValue.Integer(current.leaseVersion),
                    "version" to TypedValue.Integer(current.version),
                ),
            ),
            Record(ProvisioningRecords.mutable(next)),
        )
        if (!stored) return false
        alongside()
        if (current.state != next.state) event(tenantId, next, correlationId)?.let { audit.append(tx, TransactionScope.Tenant(tenantId), listOf(it)) }
        return true
    }

    private fun event(tenantId: TenantId, order: ProvisioningOrder, correlationId: String): AuditEventDraft? {
        val (action, outcome) = when (order.state) {
            OrderState.VERIFIED -> RESULT to "VERIFIED"
            OrderState.QUARANTINED -> RESULT to if (order.lastReasonCode in UNCLEAR) "QUARANTINED" else "PERMANENT_FAILURE"
            OrderState.DISCARDED -> DECISION to "DISCARDED"
            else -> return null
        }
        return AuditEventDraft(
            tenantId = tenantId,
            auditId = ids(),
            actor = Actor("system", "provisioning-worker"),
            action = action,
            objectRef = ObjectRef("PROVISIONING_ORDER", null, order.orderId.toString(), null),
            occurredAt = clock.now(),
            correlationId = correlationId,
            outcome = outcome,
            reasonCode = reasonCode(order),
        )
    }

    /** Eine Quarantäne ohne `reasonCode` des Ziels ist eine nicht klassifizierbare Antwort: `OPERATION_REJECTED` (SPEC-139). */
    private fun reasonCode(order: ProvisioningOrder): String? = when (order.state) {
        OrderState.VERIFIED -> null
        OrderState.QUARANTINED -> order.lastReasonCode ?: OPERATION_REJECTED
        else -> order.lastReasonCode
    }

    private companion object {
        const val OPERATION_REJECTED = "OPERATION_REJECTED"

        const val RESULT = "PROVISIONING_RESULT"
        const val DECISION = "PROVISIONING_DECISION"
        val UNCLEAR = setOf(OrderStateMachine.RETRIES_EXHAUSTED, OrderStateMachine.VERIFICATION_MISMATCH, OrderStateMachine.MATCH_AMBIGUOUS)
    }
}
