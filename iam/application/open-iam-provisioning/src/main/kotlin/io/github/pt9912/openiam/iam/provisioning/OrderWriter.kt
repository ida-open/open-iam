package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.Drift
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID

/**
 * Schreibt einen Auftrag per Compare-and-Set auf `leaseVersion` und `version` und erzeugt mit jedem Übergang in
 * `VERIFIED`, `QUARANTINED` oder `DISCARDED` in derselben Transaktion genau ein Audit-Ereignis (SPEC-123,
 * „Ergebnis-Audit der Provisionierung"): `PROVISIONING_RESULT` mit `VERIFIED`, `PERMANENT_FAILURE` oder `QUARANTINED`,
 * bei einem überholten Auftrag `PROVISIONING_DECISION` mit `DISCARDED`. Das Ergebnis folgt allein dem `reasonCode`:
 * `RETRIES_EXHAUSTED`, `VERIFICATION_MISMATCH` und `MATCH_AMBIGUOUS` sind `QUARANTINED`, jeder andere
 * `PERMANENT_FAILURE`; ohne `reasonCode` des Ziels oder mit einem außerhalb der Menge nach SPEC-139 steht
 * `OPERATION_REJECTED` im Ereignis. Handelnder ist `system` / `provisioning-worker` (SPEC-123 e1); das Ereignis trägt
 * Kennungen und Codes, nie `lastErrorCode`, Zugangsdaten, Attributwerte oder Zielantworttexte. Das Anfügen ist der
 * letzte Schritt nach dem Schreiben des Auftrags und seiner Begleitwirkung; scheitert der Compare-and-Set, entsteht
 * kein Ereignis. `DRIFT_REPORTED` (SPEC-123 g)) erfassen [accountReplaced] mit `finding` `ACCOUNT_REPLACED` und
 * [accountMissing] mit `ACCOUNT_MISSING`.
 */
internal class OrderWriter(
    private val records: RecordStore,
    private val audit: AuditWriter,
    private val clock: Clock,
    private val ids: () -> UUID,
) {
    /**
     * Schreibt [next] für [current]; `false`, wenn der Compare-and-Set scheitert. [alongside] läuft nach dem Schreiben,
     * vor dem Ereignis.
     */
    fun write(
        tx: Transaction,
        tenantId: TenantId,
        current: ProvisioningOrder,
        next: ProvisioningOrder,
        alongside: () -> Unit = {},
    ): Boolean {
        if (!replace(tx, tenantId, current, next)) return false
        alongside()
        if (current.state != next.state) event(tenantId, next, next.correlationId, WORKER)
            ?.let { audit.append(tx, TransactionScope.Tenant(tenantId), listOf(it)) }
        return true
    }

    /**
     * Verwirft den überholten [current], den der Aufrufer gesperrt hat, und liefert das Ereignis mit der
     * [correlationId] der Ursache und [actor]. Der Aufrufer hängt es nach seiner letzten Sperre an: Der Kettenkopf des
     * Audits steht zuletzt (SPEC-386 Nr. 6).
     */
    fun supersede(tx: Transaction, current: ProvisioningOrder, correlationId: String, actor: Actor): AuditEventDraft {
        val next = OrderStateMachine.discard(current)
        check(replace(tx, current.tenantId, current, next)) { "Auftrag änderte sich trotz Sperre des Paars" }
        return checkNotNull(event(current.tenantId, next, correlationId, actor))
    }

    private fun replace(
        tx: Transaction, tenantId: TenantId, current: ProvisioningOrder, next: ProvisioningOrder,
    ): Boolean = records.update(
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

    /**
     * Bereinigt [current], dessen Quellobjekt gelöscht wird (SPEC-125 e)): Zielvorgabe, externe Kennungen und gelesene
     * Zuordnungen entfallen. Ein nicht abgeschlossener Auftrag geht in `DISCARDED`, vereinigt [causes] der Löschung in
     * seine Urheber und behält seine `correlationId`; der Rückgabewert ist sein Ereignis mit der [correlationId] der
     * Löschung. Ein abgeschlossener behält Urheber und Zustand, ohne Ereignis. Jede Änderung erhöht `leaseVersion`,
     * sodass kein Worker den Auftrag weiterführt.
     */
    fun eraseSource(tx: Transaction, current: ProvisioningOrder, causes: CauseSet,
        correlationId: String): AuditEventDraft? {
        val erased = current.copy(desired = null, externalId = null, retryAfterSuspension = false,
            verification = current.verification?.copy(externalId = null, assignments = emptyList(), stableId = null))
        val closed = current.state == OrderState.VERIFIED || current.state == OrderState.DISCARDED
        if (closed && erased == current) return null
        val next = (if (closed) erased else erased.copy(state = OrderState.DISCARDED,
            causes = CauseSet.of(current.causes.origins + causes.origins, current.causes.actors + causes.actors,
                current.causes.unknown || causes.unknown),
            leaseUntil = null, lastReasonCode = "SOURCE_OBJECT_DELETED"))
            .copy(leaseVersion = Math.addExact(current.leaseVersion, 1L), version = Math.addExact(current.version, 1L))
        val changes = ProvisioningRecords.mutable(next) +
            mapOf("desired" to null, "causes" to TypedValue.Text(CauseSetCodec.write(next.causes)))
        val expected = Record(mapOf("version" to TypedValue.Integer(current.version),
            "lease_version" to TypedValue.Integer(current.leaseVersion)))
        if (!records.update(tx, current.tenantId, ProvisioningRecords.ORDER_TABLE,
            ProvisioningRecords.orderKey(current.orderId),
                expected, Record(changes))) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        return if (closed) null else checkNotNull(event(current.tenantId, next, correlationId, BOOTSTRAP))
    }

    /**
     * Der gespeicherte Auftrag unter Sperre, wenn er noch die `leaseVersion` von [order] trägt (SPEC-119 Nr. 3,
     * Fencing), sonst `null`.
     */
    fun leased(tx: Transaction, order: ProvisioningOrder): ProvisioningOrder? =
        records.get(tx, order.tenantId, ProvisioningRecords.ORDER_TABLE, ProvisioningRecords.orderKey(order.orderId),
            LockMode.EXCLUSIVE)
            ?.let { ProvisioningRecords.order(order.tenantId, it) }
            ?.takeIf { it.leaseVersion == order.leaseVersion }

    /**
     * Ein `account`, das nicht geltend war, ist neu geschrieben (SPEC-253 Nr. 10 c)): `DRIFT_REPORTED` mit der
     * abgeglichenen Abbildung des Auftrags als `MAPPING` und `drift` aus Ziel, Befund, Identität und [accountRef], dem
     * Suchwert der `externalId` des Paars (SPEC-123 g)).
     */
    fun accountReplaced(tx: Transaction, order: ProvisioningOrder, accountRef: String?) =
        drift(tx, order,
            Drift(order.targetId, ACCOUNT_REPLACED, identityId = identityOf(order), accountRef = accountRef))

    /** Das verwaltete Konto des Auftrags besteht nicht mehr (SPEC-450 Nr. 2 g) (1)). */
    fun accountMissing(tx: Transaction, order: ProvisioningOrder, missing: MissingAccount) =
        drift(tx, order, Drift(order.targetId, ACCOUNT_MISSING, identityId = identityOf(order),
            accountRef = missing.accountRef, found = missing.found, foundAccountRef = missing.foundAccountRef))

    /** Die Identität des Kontos; sie fehlt bei einem Quellobjekt anderen Typs. */
    private fun identityOf(order: ProvisioningOrder): String? =
        order.subjectId.toString().takeIf { order.subjectTypeId == DesiredStateRecorder.IDENTITY_TYPE_ID }

    private fun drift(tx: Transaction, order: ProvisioningOrder, drift: Drift) {
        val event = AuditEventDraft(
            tenantId = order.tenantId,
            auditId = ids(),
            actor = Actor("system", "provisioning-worker"),
            action = DRIFT_REPORTED,
            objectRef = ObjectRef("MAPPING", null, order.targetId, order.mappingVersion),
            occurredAt = clock.now(),
            correlationId = order.correlationId,
            outcome = EXECUTED,
            drift = drift,
        )
        audit.append(tx, TransactionScope.Tenant(order.tenantId), listOf(event))
    }

    private fun event(tenantId: TenantId, order: ProvisioningOrder, correlationId: String,
        actor: Actor): AuditEventDraft? {
        val reasonCode = reasonCode(order)
        val (action, outcome) = when (order.state) {
            OrderState.VERIFIED -> RESULT to "VERIFIED"
            OrderState.QUARANTINED -> RESULT to if (reasonCode in UNCLEAR) "QUARANTINED" else "PERMANENT_FAILURE"
            OrderState.DISCARDED -> DECISION to "DISCARDED"
            else -> return null
        }
        return AuditEventDraft(
            tenantId = tenantId,
            auditId = ids(),
            actor = actor,
            action = action,
            objectRef = ObjectRef("PROVISIONING_ORDER", null, order.orderId.toString(), null),
            occurredAt = clock.now(),
            correlationId = correlationId,
            outcome = outcome,
            reasonCode = reasonCode,
        )
    }

    /**
     * Der `reasonCode` des Ereignisses: bei `VERIFIED` keiner, bei einer Quarantäne ein Wert der geschlossenen Menge
     * (SPEC-139); fehlt er oder liegt er außerhalb, ist es eine nicht klassifizierbare Antwort: `OPERATION_REJECTED`.
     */
    private fun reasonCode(order: ProvisioningOrder): String? = when (order.state) {
        OrderState.VERIFIED -> null
        OrderState.QUARANTINED ->
            order.lastReasonCode?.takeIf { it in UNCLEAR || it in PERMANENT } ?: OPERATION_REJECTED
        else -> order.lastReasonCode
    }

    private companion object {
        val WORKER = Actor("system", "provisioning-worker")
        val BOOTSTRAP = Actor("system", "bootstrap")
        const val OPERATION_REJECTED = "OPERATION_REJECTED"

        const val DRIFT_REPORTED = "DRIFT_REPORTED"
        const val ACCOUNT_REPLACED = "ACCOUNT_REPLACED"
        const val ACCOUNT_MISSING = "ACCOUNT_MISSING"
        const val EXECUTED = "EXECUTED"
        const val RESULT = "PROVISIONING_RESULT"
        const val DECISION = "PROVISIONING_DECISION"
        val PERMANENT = setOf(
            "CREDENTIALS_INVALID", "INSUFFICIENT_RIGHTS", OPERATION_REJECTED, "OPERATION_UNSUPPORTED",
            "TARGET_DEFINITION_MISSING",
            OrderStateMachine.PRIVILEGE_EXCEEDED, "TRANSPORT_NOT_SECURED", OrderStateMachine.MAPPING_VIOLATION,
            OrderStateMachine.MATCH_VALUE_UNDETERMINED, OrderStateMachine.SCOPE_VIOLATION, "BINDING_VIOLATION",
        )
        val UNCLEAR = setOf(
            OrderStateMachine.RETRIES_EXHAUSTED,
            OrderStateMachine.VERIFICATION_MISMATCH,
            OrderStateMachine.MATCH_AMBIGUOUS,
        )
    }
}
