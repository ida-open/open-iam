package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.Actor
import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.AuditAccountSearchValue
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditInventory
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.ObjectRef
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.iam.api.AccountExemptionView
import io.github.pt9912.openiam.iam.api.DurableMarkLedger
import io.github.pt9912.openiam.iam.api.ExemptionState
import java.time.Instant
import java.util.HexFormat
import java.util.UUID

/**
 * Der Datensatz trägt den tatsächlichen ursprünglichen Handelnden, soweit er im Speicher belegt ist.
 * [matchComparisonId] benennt die Vergleichsform, aus der [matchMac] entstand; ohne sie ist deren Herkunft unbekannt
 * (SPEC-364 Nr. 5).
 */
internal data class AccountExemption(
    val id: UUID, val targetId: String, val externalId: String?, val keyId: String, val accountMac: String, val matchMac: String?,
    val justification: String?, val until: Instant?, val state: ExemptionState, val exemptedBy: ActorRecord?,
    val causes: CauseSet, val version: Long, val matchComparisonId: String? = null,
) {
    init {
        require(targetId.isNotBlank() && keyId.isNotBlank())
        require(MAC.matches(accountMac) && (matchMac == null || MAC.matches(matchMac)))
        require(matchComparisonId == null || matchMac != null && MAC.matches(matchComparisonId))
    }

    fun view() = AccountExemptionView(id, targetId, externalId, justification, until, state, exemptedBy, causes, version)

    fun record() = Record(mapOf("exemption_id" to RecordValue.Uuid(id), "target_id" to TypedValue.Text(targetId),
        "external_id" to externalId?.let(TypedValue::Text), "key_id" to TypedValue.Text(keyId),
        "account_mac" to TypedValue.Text(accountMac), "match_mac" to matchMac?.let(TypedValue::Text),
        "match_comparison_id" to matchComparisonId?.let(TypedValue::Text),
        "justification" to justification?.let(TypedValue::Text), "until" to until?.let(RecordValue::DateTime),
        "state" to TypedValue.Text(state.name), "exempted_by" to exemptedBy?.let { actor -> RecordValue.Json(actorJson(actor)) },
        "causes" to TypedValue.Text(CauseSetCodec.write(causes)), "version" to TypedValue.Integer(version)))

    companion object {
        private val MAC = Regex("[0-9a-f]{64}")
        private val SET_FIELDS = setOf("targetId", "keyId", "accountMac", "matchMac", "matchComparisonId", "until")

        fun read(row: Record): AccountExemption {
            val f = row.fields
            fun text(name: String) = (f.getValue(name) as TypedValue.Text).value
            fun optional(name: String) = (f[name] as TypedValue.Text?)?.value
            return AccountExemption((f.getValue("exemption_id") as RecordValue.Uuid).value, text("target_id"),
                optional("external_id"), text("key_id"), text("account_mac"), optional("match_mac"), optional("justification"),
                (f["until"] as RecordValue.DateTime?)?.value, ExemptionState.valueOf(text("state")),
                (f["exempted_by"] as RecordValue.Json?)?.let { readActor(it.value) }, CauseSetCodec.read(text("causes")),
                (f.getValue("version") as TypedValue.Integer).value, optional("match_comparison_id"))
        }

        fun read(entry: MarkEntry, causes: CauseSet): AccountExemption {
            val payload = JsonReader.read(checkNotNull(entry.payload)) as Map<*, *>
            require(payload.keys.all { it in SET_FIELDS })
            val id = UUID.fromString(entry.markId).also { require(it.toString() == entry.markId) }
            return AccountExemption(id, payload["targetId"] as String, null, payload["keyId"] as String,
                payload["accountMac"] as String, payload["matchMac"] as String?, null,
                (payload["until"] as String?)?.let(Instant::parse), ExemptionState.ACTIVE, null, causes, 1,
                payload["matchComparisonId"] as String?)
        }

        /** Dieselbe kanonische Form eines Handelnden wie in den tatsächlichen Urhebern. */
        private fun actorJson(actor: ActorRecord): String {
            val value = JsonReader.read(CauseSetCodec.write(CauseSet.of(setOf(CauseOrigin.OPERATION), setOf(actor)))) as Map<*, *>
            return CanonicalJson.write((value["actors"] as List<*>).single())
        }

        private fun readActor(json: String): ActorRecord = CauseSetCodec.read(CanonicalJson.write(mapOf(
            "origins" to listOf(CauseOrigin.OPERATION.name), "actors" to listOf(JsonReader.read(json))))).actors.single()
    }
}

/** Fachspeicher des Provisionierungsmoduls für die gebundene Archivinitialisierung. */
internal class RecordAccountExemptions(
    private val records: RecordStore,
    private val ledger: DurableMarkLedger,
    private val clock: Clock,
    private val ids: () -> UUID = UUID::randomUUID,
) {
    fun applyArchived(tx: Transaction, tenantId: TenantId, entry: MarkEntry, causes: CauseSet,
        correlationId: String,
    ): List<AuditEventDraft> {
        if (tx.scope != TransactionScope.Tenant(tenantId) || entry.tenantId != tenantId) throw ScopeViolation()
        require(entry.category == MarkCategory.ACCOUNT_EXEMPTION)
        val id = UUID.fromString(entry.markId).also { require(it.toString() == entry.markId) }
        val key = listOf(RecordValue.Uuid(id))
        val current = records.get(tx, tenantId, TABLE, key, LockMode.EXCLUSIVE)?.let(AccountExemption::read)
        if (entry.op == MarkOp.CLEAR) {
            require(entry.payload == null)
            if (current == null || current.state == ExemptionState.ENDED) return emptyList()
            return listOf(end(tx, tenantId, current, causes, correlationId, "LIFTED"))
        }
        if (ledger.closed(tx, tenantId, entry.category, entry.markId)) return emptyList()
        val archived = AccountExemption.read(entry, causes)
        if (current != null) return expired(tx, tenantId, current, archived, causes, correlationId)
        val restored = if (due(archived)) archived.copy(state = ExemptionState.ENDED) else archived
        records.insert(tx, tenantId, TABLE, restored.record())
        if (restored.state == ExemptionState.ENDED) ledger.record(tx, tenantId, clear(tenantId, restored.id))
        return listOf(event(tenantId, restored, correlationId, if (restored.state == ExemptionState.ENDED) "EXPIRED" else "EXEMPTED"))
    }

    /**
     * Der gespeicherte Datensatz bleibt; er endet, wenn seine Frist abgelaufen ist. Eine bislang fehlende
     * Vergleichskennung ergänzt er aus dem [archived] derselben Suchwerte; widersprechen sich zwei bekannte, scheitert
     * die Wiederanwendung (SPEC-364 Nr. 7).
     */
    private fun expired(tx: Transaction, tenantId: TenantId, current: AccountExemption, archived: AccountExemption,
        causes: CauseSet, correlationId: String,
    ): List<AuditEventDraft> {
        check(current.targetId == archived.targetId && current.keyId == archived.keyId &&
            current.accountMac == archived.accountMac && current.matchMac == archived.matchMac && current.until == archived.until)
        check(current.matchComparisonId == null || archived.matchComparisonId == null ||
            current.matchComparisonId == archived.matchComparisonId) { "widersprechende Vergleichskennungen" }
        if (current.state == ExemptionState.ENDED) return emptyList()
        if (!due(current)) return completed(tx, tenantId, current, archived, correlationId)
        val event = end(tx, tenantId, current, causes, correlationId, "EXPIRED")
        ledger.record(tx, tenantId, clear(tenantId, current.id))
        return listOf(event)
    }

    /** Ergänzt allein die fehlende Vergleichskennung; Urheber, Frist und Suchwerte bleiben. */
    private fun completed(tx: Transaction, tenantId: TenantId, current: AccountExemption, archived: AccountExemption,
        correlationId: String,
    ): List<AuditEventDraft> {
        if (current.matchComparisonId != null || archived.matchComparisonId == null) return emptyList()
        val next = current.copy(matchComparisonId = archived.matchComparisonId, version = Math.addExact(current.version, 1L))
        write(tx, tenantId, current, next, setOf("match_comparison_id", "version"))
        return listOf(event(tenantId, next, correlationId, "EXEMPTED"))
    }

    private fun end(tx: Transaction, tenantId: TenantId, current: AccountExemption, causes: CauseSet,
        correlationId: String, transition: String,
    ): AuditEventDraft {
        val next = current.copy(justification = null, state = ExemptionState.ENDED, causes = causes,
            version = Math.addExact(current.version, 1L))
        write(tx, tenantId, current, next, setOf("justification", "state", "causes", "version"))
        return event(tenantId, next, correlationId, transition)
    }

    private fun write(tx: Transaction, tenantId: TenantId, current: AccountExemption, next: AccountExemption,
        columns: Set<String>,
    ) {
        val changes = next.record().fields.filterKeys { it in columns }
        if (!records.update(tx, tenantId, TABLE, listOf(RecordValue.Uuid(current.id)),
                Record(mapOf("version" to TypedValue.Integer(current.version))), Record(changes))) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
    }

    private fun due(exemption: AccountExemption): Boolean = exemption.until?.let { !it.isAfter(clock.now()) } == true

    private fun clear(tenantId: TenantId, id: UUID) = MarkEntry(tenantId, MarkCategory.ACCOUNT_EXEMPTION,
        id.toString(), MarkOp.CLEAR, null, clock.now())

    private fun event(tenantId: TenantId, exemption: AccountExemption, correlationId: String,
        transition: String,
    ): AuditEventDraft = AuditEventDraft(tenantId, ids(), Actor("system", "bootstrap"), "INVENTORY_ACTION",
        ObjectRef("ACCOUNT_EXEMPTION", null, exemption.id.toString(), exemption.version), clock.now(), correlationId, "EXECUTED",
        inventory = AuditInventory(transition, exemption.targetId, exemptionId = exemption.id,
            accountRef = AuditAccountSearchValue(HexFormat.of().parseHex(exemption.accountMac))))

    companion object {
        const val TABLE = "iam_account_exemption"
    }
}
