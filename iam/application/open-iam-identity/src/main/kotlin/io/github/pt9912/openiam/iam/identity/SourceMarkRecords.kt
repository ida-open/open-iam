package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.MarkCategory
import io.github.pt9912.openiam.blf.api.MarkEntry
import io.github.pt9912.openiam.blf.api.MarkOp
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.blf.model.MacText
import io.github.pt9912.openiam.iam.api.SourceBlockKind
import io.github.pt9912.openiam.iam.identity.sourcelink.StoredSourceLink
import java.time.Instant
import java.util.UUID

/** Der Sperrvermerk enthält nur Kennungen und die schon vorhandene Suchform. */
internal data class SourceBlockRecord(
    val id: UUID, val kind: SourceBlockKind, val source: UUID, val identity: UUID,
    val keyId: String, val mac: String, val createdAt: Instant,
) {
    init {
        require(MacText.isCanonical(mac))
    }

    fun record() = Record(mapOf("block_id" to RecordValue.Uuid(id), "kind" to TypedValue.Text(kind.name),
        "source_id" to RecordValue.Uuid(source), "identity_id" to RecordValue.Uuid(identity),
        "key_id" to TypedValue.Text(keyId), "mac" to TypedValue.Text(mac),
        "created_at" to RecordValue.DateTime(createdAt)))

    /**
     * [other] ist derselbe Vermerk: gleiche Bezüge und unter demselben Schlüssel derselbe Suchwert. Suchwerte unter
     * verschiedenen Schlüsseln sind verschiedene Formen desselben Werts (SPEC-362 Nr. 2).
     */
    fun sameMark(other: SourceBlockRecord) = id == other.id && source == other.source && identity == other.identity &&
        (keyId != other.keyId || mac == other.mac)

    fun entry(tenantId: TenantId, at: Instant) =
        MarkEntry(tenantId, MarkCategory.SOURCE_BLOCK, id.toString(), MarkOp.SET,
        CanonicalJson.write(mapOf("kind" to kind.name, "sourceId" to source.toString(),
        "identityId" to identity.toString(),
            "keyId" to keyId, "mac" to mac)), at)

    companion object {
        fun deleted(link: StoredSourceLink, at: Instant) = SourceBlockRecord(link.linkId, SourceBlockKind.DELETED,
            link.sourceId, link.identityId, link.keyId, link.correlationMac, at)

        fun read(row: Record) = SourceBlockRecord(row.uuid("block_id"), SourceBlockKind.valueOf(row.text("kind")),
            row.uuid("source_id"), row.uuid("identity_id"), row.text("key_id"), row.text("mac"),
            row.instant("created_at"))

        fun read(entry: MarkEntry): SourceBlockRecord {
            val payload = markPayload(entry)
            check(payload.keys == setOf("kind", "sourceId", "identityId", "keyId", "mac"))
            return SourceBlockRecord(markUuid(entry.markId), SourceBlockKind.valueOf(payload.text("kind")),
                markUuid(payload.text("sourceId")), markUuid(payload.text("identityId")), payload.text("keyId"),
                payload.text("mac"), entry.recordedAt)
        }
    }
}

/** Der Zurückhaltungsvermerk speichert die fachliche Namenskennung und die Menge der begünstigten Personen. */
internal data class SourceHoldbackRecord(
    val id: UUID, val sourceId: UUID?, val objectId: UUID?, val keyId: String?, val correlationMac: String?,
    val name: String, val beneficiaries: Set<UUID>, val runId: UUID, val createdAt: Instant, val version: Long,
) {
    init {
        require(name.isNotEmpty() && beneficiaries.isNotEmpty())
        if (name == "create") require(objectId == null && sourceId != null && keyId != null && correlationMac != null)
        else require(objectId != null && sourceId == null && keyId == null && correlationMac == null)
        require(correlationMac == null || MacText.isCanonical(correlationMac))
    }

    /** [other] ist derselbe Vermerk nach denselben Regeln wie [SourceBlockRecord.sameMark]. */
    fun sameMark(other: SourceHoldbackRecord) = id == other.id && sourceId == other.sourceId &&
        objectId == other.objectId && name == other.name &&
        (keyId != other.keyId || correlationMac == other.correlationMac)

    fun record() = Record(mapOf("holdback_id" to RecordValue.Uuid(id), "source_id" to sourceId?.let(RecordValue::Uuid),
        "object_id" to objectId?.let(RecordValue::Uuid), "key_id" to keyId?.let(TypedValue::Text),
        "correlation_mac" to correlationMac?.let(TypedValue::Text), "name" to TypedValue.Text(name),
        "beneficiary_person_ids" to RecordValue.Json(CanonicalJson.write(beneficiaries.map(UUID::toString).sorted())),
        "run_id" to RecordValue.Uuid(runId), "created_at" to RecordValue.DateTime(createdAt),
        "version" to TypedValue.Integer(version)))

    companion object {
        fun read(row: Record) = SourceHoldbackRecord(row.uuid("holdback_id"), row.uuidOrNull("source_id"),
            row.uuidOrNull("object_id"), row.textOrNull("key_id"), row.textOrNull("correlation_mac"), row.text("name"),
            readBeneficiaries(JsonReader.read((row.fields.getValue("beneficiary_person_ids") as RecordValue.Json)
            .value)),
            row.uuid("run_id"), row.instant("created_at"), (row.fields.getValue("version") as TypedValue.Integer).value)

        fun read(entry: MarkEntry): SourceHoldbackRecord {
            val payload = markPayload(entry)
            check(payload.keys.all { it in FIELDS })
            return SourceHoldbackRecord(markUuid(entry.markId), payload.uuidOrNull("sourceId"),
                payload.uuidOrNull("objectId"),
                payload.textOrNull("keyId"), payload.textOrNull("correlationMac"), payload.text("name"),
                readBeneficiaries(payload["beneficiaryPersonIds"]), markUuid(payload.text("runId")), entry.recordedAt,
                1)
        }

        private val FIELDS =
            setOf("sourceId", "objectId", "keyId", "correlationMac", "name", "beneficiaryPersonIds", "runId")
        private fun readBeneficiaries(value: Any?): Set<UUID> = (value as List<*>).map { markUuid(it as String) }
            .toSet()
    }
}

private fun markPayload(entry: MarkEntry): Map<*, *> = JsonReader.read(checkNotNull(entry.payload)) as Map<*, *>
private fun markUuid(text: String): UUID = UUID.fromString(text).also { require(it.toString() == text) }
private fun Map<*, *>.text(key: String) = (get(key) as String).also { require(it.isNotEmpty()) }
private fun Map<*, *>.textOrNull(key: String) = get(key)?.let { it as String }
private fun Map<*, *>.uuidOrNull(key: String) = textOrNull(key)?.let(::markUuid)
private fun Record.uuidOrNull(key: String) = (fields[key] as RecordValue.Uuid?)?.value
private fun Record.textOrNull(key: String) = (fields[key] as TypedValue.Text?)?.value
private fun Record.instant(key: String) = (fields.getValue(key) as RecordValue.DateTime).value
