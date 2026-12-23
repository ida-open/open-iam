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
import io.github.pt9912.openiam.blf.model.MacText
import io.github.pt9912.openiam.iam.api.AccountExemptionView
import io.github.pt9912.openiam.iam.api.DurableMarkLedger
import io.github.pt9912.openiam.iam.api.ExemptionState
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

/**
 * Der Datensatz trägt den tatsächlichen ursprünglichen Handelnden, soweit er im Speicher belegt ist.
 * [matchComparisonId] benennt die Vergleichsform, aus der [matchMac] entstand; ohne sie ist deren Herkunft unbekannt
 * (SPEC-364 Nr. 5).
 */
internal data class AccountExemption(
    val id: UUID, val targetId: String, val externalId: String?, val keyId: String, val accountMac: String,
    val matchMac: String?,
    val justification: String?, val until: Instant?, val state: ExemptionState, val exemptedBy: ActorRecord?,
    val causes: CauseSet, val version: Long, val matchComparisonId: String? = null,
) {
    init {
        require(targetId.isNotBlank() && keyId.isNotBlank())
        require(MacText.isCanonical(accountMac) && (matchMac == null || MacText.isCanonical(matchMac)))
        require(matchComparisonId == null || matchMac != null && COMPARISON.matches(matchComparisonId))
    }

    fun view() =
        AccountExemptionView(id, targetId, externalId, justification, until, state, exemptedBy, causes, version)

    fun record() = Record(mapOf("exemption_id" to RecordValue.Uuid(id), "target_id" to TypedValue.Text(targetId),
        "external_id" to externalId?.let(TypedValue::Text), "key_id" to TypedValue.Text(keyId),
        "account_mac" to TypedValue.Text(accountMac), "match_mac" to matchMac?.let(TypedValue::Text),
        "match_comparison_id" to matchComparisonId?.let(TypedValue::Text),
        "justification" to justification?.let(TypedValue::Text), "until" to until?.let(RecordValue::DateTime),
        "state" to TypedValue.Text(state.name),
        "exempted_by" to exemptedBy?.let { actor -> RecordValue.Json(actorJson(actor)) },
        "causes" to TypedValue.Text(CauseSetCodec.write(causes)), "version" to TypedValue.Integer(version)))

    companion object {
        private val COMPARISON = Regex("[0-9a-f]{64}")
        private val SET_FIELDS = setOf("targetId", "keyId", "accountMac", "matchMac", "matchComparisonId", "until")

        fun read(row: Record): AccountExemption {
            val f = row.fields
            fun text(name: String) = (f.getValue(name) as TypedValue.Text).value
            fun optional(name: String) = (f[name] as TypedValue.Text?)?.value
            return AccountExemption((f.getValue("exemption_id") as RecordValue.Uuid).value, text("target_id"),
                optional("external_id"), text("key_id"), text("account_mac"), optional("match_mac"),
                optional("justification"),
                (f["until"] as RecordValue.DateTime?)?.value, ExemptionState.valueOf(text("state")),
                (f["exempted_by"] as RecordValue.Json?)?.let { readActor(it.value) },
                CauseSetCodec.read(text("causes")),
                (f.getValue("version") as TypedValue.Integer).value, optional("match_comparison_id"))
        }

        /** Die Frist steht wie im Speicher auf Mikrosekunden gekürzt (SPEC-364 Nr. 7 f)). */
        fun read(entry: MarkEntry, causes: CauseSet): AccountExemption {
            val payload = JsonReader.read(checkNotNull(entry.payload)) as Map<*, *>
            require(payload.keys.all { it in SET_FIELDS })
            val id = UUID.fromString(entry.markId).also { require(it.toString() == entry.markId) }
            return AccountExemption(id, payload["targetId"] as String, null, payload["keyId"] as String,
                payload["accountMac"] as String, payload["matchMac"] as String?, null,
                (payload["until"] as String?)?.let { Instant.parse(it).truncatedTo(ChronoUnit.MICROS) },
                ExemptionState.ACTIVE, null, causes, 1,
                payload["matchComparisonId"] as String?)
        }

        /** Dieselbe kanonische Form eines Handelnden wie in den tatsächlichen Urhebern. */
        private fun actorJson(actor: ActorRecord): String {
            val value = JsonReader.read(CauseSetCodec.write(CauseSet.of(setOf(CauseOrigin.OPERATION),
                setOf(actor)))) as Map<*, *>
            return CanonicalJson.write((value["actors"] as List<*>).single())
        }

        private fun readActor(json: String): ActorRecord = CauseSetCodec.read(CanonicalJson.write(mapOf(
            "origins" to listOf(CauseOrigin.OPERATION.name), "actors" to listOf(JsonReader.read(json)))))
            .actors.single()
    }
}

/** Ein Eintrag der Ablage außerhalb seiner Form oder im Widerspruch zum Bestand (SPEC-362 Nr. 6 c)), ohne Wert. */
internal class InvalidArchivedExemption : IllegalStateException("ungültiger oder widersprechender Vermerk der Ablage")

/** Nachweis eines angewendeten Eintrags; [unknown] ist wahr, wenn er `unknown` in den Datensatz schreibt. */
internal data class ExemptionReplay(val events: List<AuditEventDraft>, val unknown: Boolean) {
    companion object {
        val NONE = ExemptionReplay(emptyList(), false)
    }
}

/** Fachspeicher des Provisionierungsmoduls für die gebundene Archivinitialisierung. */
internal class RecordAccountExemptions(
    private val records: RecordStore,
    private val ledger: DurableMarkLedger,
    private val clock: Clock,
    private val ids: () -> UUID = UUID::randomUUID,
) {
    /**
     * Wendet einen Eintrag nach der Tabelle in SPEC-364 Nr. 7 a) an. Mit [expiryRests] ruhen Fristen wie im gesperrten
     * Mandanten (Nr. 7 e)): Eine Ausnehmung mit abgelaufener Frist bleibt oder wird `ACTIVE`. Ein beendeter Vermerk
     * macht ein `SET` mit jeder Nutzlast wirkungslos, deshalb liest es erst danach (SPEC-362 Nr. 6 c)).
     */
    fun applyArchived(tx: Transaction, tenantId: TenantId, entry: MarkEntry, causes: CauseSet, correlationId: String,
        expiryRests: Boolean = false,
    ): ExemptionReplay {
        if (tx.scope != TransactionScope.Tenant(tenantId) || entry.tenantId != tenantId) throw ScopeViolation()
        require(entry.category == MarkCategory.ACCOUNT_EXEMPTION)
        val id = valid { markId(entry) }
        if (entry.op == MarkOp.CLEAR && entry.payload != null) throw InvalidArchivedExemption()
        val key = listOf(RecordValue.Uuid(id))
        val current = records.get(tx, tenantId, TABLE, key, LockMode.EXCLUSIVE)?.let(AccountExemption::read)
        val write = Write(tx, tenantId, correlationId)
        if (entry.op == MarkOp.CLEAR) return endRestored(write, current, causes)
        if (ledger.closed(tx, tenantId, entry.category, entry.markId)) return ExemptionReplay.NONE
        val archived = valid { AccountExemption.read(entry, causes) }
        return if (current == null) restored(write, archived, expiryRests)
        else compared(write, current, archived, expiryRests)
    }

    /** Ein `CLEAR` sagt nicht, wodurch die Ausnehmung endete; der Übergang behauptet keinen Anlass (Nr. 7 c)). */
    private fun endRestored(write: Write, current: AccountExemption?, causes: CauseSet): ExemptionReplay {
        if (current == null || current.state == ExemptionState.ENDED) return ExemptionReplay.NONE
        return ExemptionReplay(listOf(end(write, current, causes, BOOTSTRAP, "END_RESTORED")), unknown = true)
    }

    private fun restored(write: Write, archived: AccountExemption, expiryRests: Boolean): ExemptionReplay {
        records.insert(write.tx, write.tenantId, TABLE, archived.record())
        val events = mutableListOf(event(write, archived, BOOTSTRAP, "RESTORED"))
        if (!expiryRests && due(archived)) events += expire(write, archived)
        return ExemptionReplay(events, unknown = true)
    }

    /**
     * Der gespeicherte Datensatz bleibt; er endet mit seinen Urhebern, wenn seine Frist abgelaufen ist. Weicht eine
     * feststehende Angabe einer nicht beendeten Ausnehmung oder eine auf beiden Seiten belegte Vergleichskennung ab,
     * scheitert die Wiederanwendung (Nr. 7 f)).
     */
    private fun compared(write: Write, current: AccountExemption, archived: AccountExemption, expiryRests: Boolean,
    ): ExemptionReplay {
        if (current.state == ExemptionState.ENDED) return ExemptionReplay.NONE
        val same = current.targetId == archived.targetId && current.keyId == archived.keyId &&
            current.accountMac == archived.accountMac && current.matchMac == archived.matchMac &&
            current.until == archived.until
        val comparable = current.matchComparisonId == null || archived.matchComparisonId == null ||
            current.matchComparisonId == archived.matchComparisonId
        if (!same || !comparable) throw InvalidArchivedExemption()
        return when {
            !expiryRests && due(current) -> ExemptionReplay(listOf(expire(write, current)), unknown = false)
            current.matchComparisonId != null || archived.matchComparisonId == null -> ExemptionReplay.NONE
            else -> ExemptionReplay(listOf(supplement(write, current, archived)), unknown = false)
        }
    }

    /** Ergänzt allein die fehlende Vergleichskennung; Urheber, Frist und Suchwerte bleiben (Nr. 7 b)). */
    private fun supplement(write: Write, current: AccountExemption, archived: AccountExemption): AuditEventDraft {
        val next =
            current.copy(matchComparisonId = archived.matchComparisonId, version = Math.addExact(current.version, 1L))
        update(write, current, next, setOf("match_comparison_id", "version"))
        return event(write, next, BOOTSTRAP, "SUPPLEMENTED")
    }

    /** Das Ende durch Frist (Nr. 6): Die Urheber des Datensatzes bleiben, die Ablage erhält das `CLEAR`. */
    private fun expire(write: Write, current: AccountExemption): AuditEventDraft {
        val event = end(write, current, current.causes, SCHEDULER, "EXPIRED")
        ledger.record(write.tx, write.tenantId, MarkEntry(write.tenantId, MarkCategory.ACCOUNT_EXEMPTION,
            current.id.toString(), MarkOp.CLEAR, null, clock.now()))
        return event
    }

    private fun end(write: Write, current: AccountExemption, causes: CauseSet, actor: Actor, transition: String,
    ): AuditEventDraft {
        val next = current.copy(justification = null, state = ExemptionState.ENDED, causes = causes,
            version = Math.addExact(current.version, 1L))
        update(write, current, next, setOf("justification", "state", "causes", "version"))
        return event(write, next, actor, transition)
    }

    private fun update(write: Write, current: AccountExemption, next: AccountExemption, columns: Set<String>) {
        val changes = next.record().fields.filterKeys { it in columns }
        if (!records.update(write.tx, write.tenantId, TABLE, listOf(RecordValue.Uuid(current.id)),
                Record(mapOf("version" to TypedValue.Integer(current.version))), Record(changes))) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
    }

    private fun due(exemption: AccountExemption): Boolean = exemption.until?.let { !it.isAfter(clock.now()) } == true

    private fun event(write: Write, exemption: AccountExemption, actor: Actor, transition: String): AuditEventDraft =
        AuditEventDraft(write.tenantId, ids(), actor, "INVENTORY_ACTION",
            ObjectRef("ACCOUNT_EXEMPTION", null, exemption.id.toString(), exemption.version), clock.now(),
            write.correlationId, "EXECUTED",
            inventory = AuditInventory(transition, exemption.targetId, exemptionId = exemption.id,
                accountRef = AuditAccountSearchValue(MacText.bytes(exemption.accountMac))))

    /** Transaktion und Nachweis eines Eintrags. */
    private class Write(val tx: Transaction, val tenantId: TenantId, val correlationId: String)

    companion object {
        const val TABLE = "iam_account_exemption"
        private val BOOTSTRAP = Actor("system", "bootstrap")
        private val SCHEDULER = Actor("system", "exemption-scheduler")

        private fun markId(entry: MarkEntry): UUID =
            UUID.fromString(entry.markId).also { require(it.toString() == entry.markId) }

        /** Der Fehler der Form trägt keine Ursache, deren Text einen Wert nennen kann. */
        private fun <T> valid(read: () -> T): T = try {
            read()
        } catch (_: RuntimeException) {
            throw InvalidArchivedExemption()
        }
    }
}
