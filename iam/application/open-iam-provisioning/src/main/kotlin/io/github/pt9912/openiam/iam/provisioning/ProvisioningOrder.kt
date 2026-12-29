package io.github.pt9912.openiam.iam.provisioning

import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.PseudonymizedValue
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UndeterminedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.iam.api.TargetGrant
import io.github.pt9912.openiam.iam.api.TargetObject
import io.github.pt9912.openiam.iam.api.TargetObjectState
import java.time.Instant
import java.util.UUID

/** Zustände eines Provisionierungsauftrags (SPEC-119 Nr. 3), geschlossene Menge. */
enum class OrderState {
    PENDING,
    IN_PROGRESS,
    RETRYABLE,
    RECONCILING,
    VERIFIED,
    QUARANTINED,
    DISCARDED,
    ;

    val terminalForPair: Boolean get() = this == VERIFIED || this == DISCARDED || this == QUARANTINED
}

/**
 * Nachweis des Zielzustands (SPEC-451 Nr. 3), ohne Attributwerte; ohne `externalId`, wenn kein Zielobjekt verlangt ist.
 * `state` ist der gelesene Zustand des Zielobjekts, `stableId` seine stabile Kennung, wo das Ziel eine führt;
 * `assignments` führt allein gelesene Zuordnungen der Positivliste.
 */
data class Verification(
    val verifiedAt: Instant,
    val externalId: String?,
    val assignments: List<TargetGrant>,
    val state: TargetObjectState? = null,
    val stableId: String? = null,
)

/**
 * Provisionierungsauftrag (SPEC-451) in der Teilmenge des Wegs. `desired` ändert sich nach der Entstehung nicht und
 * entfällt mit dem Löschen des Quellobjekts (SPEC-125 e)); jeder nicht abgeschlossene Auftrag trägt es.
 * `externalId` ist die Kennung, die ein Versuch dieses Auftrags vom Ziel erhalten hat. `visibleUntil` ist das Ende des
 * Sichtbarkeitsfensters seines letzten schreibenden Aufrufs (SPEC-138 Nr. 5); ohne Fenster `null`.
 */
data class ProvisioningOrder(
    val tenantId: TenantId,
    val orderId: UUID,
    val commandId: String,
    val targetId: String,
    val bindingId: String,
    val subjectTypeId: String,
    val subjectId: UUID,
    val subjectPersonIds: List<String>,
    val desiredVersion: Long,
    val mappingVersion: Long,
    val desired: TargetObject?,
    val causes: CauseSet,
    val state: OrderState,
    val attempts: Int,
    val readRetries: Int,
    val nextRunAt: Instant,
    val leaseVersion: Long,
    val leaseUntil: Instant?,
    val outcomeUnknown: Boolean,
    val visibleUntil: Instant?,
    val externalId: String?,
    val lastErrorCode: String?,
    val lastReasonCode: String?,
    val verification: Verification?,
    val correlationId: String,
    val createdAt: Instant,
    val version: Long,
    val retryAfterSuspension: Boolean = false,
) {
    companion object {
        const val SUBJECT_TYPE_ID = "identity"

        /** Command-ID aus `(targetId, subjectId, desiredVersion)`, über alle Versuche gleich (SPEC-451 Nr. 2). */
        fun commandId(targetId: String, subjectId: UUID, desiredVersion: Long): String =
            "provisioning:$targetId:$subjectId:$desiredVersion"

        fun orderId(commandId: String): UUID = UUID.nameUUIDFromBytes(commandId.toByteArray(Charsets.UTF_8))
    }
}

/**
 * Paar aus Ziel und Subjekt (SPEC-451): Sollzustandsversion und Kennung des verwalteten Zielobjekts (`externalId`,
 * `stableId`); das Paar ist ihre Quelle, ein `account` spiegelt sie (SPEC-451 Nr. 4, SPEC-365 Nr. 3 d)). `everManaged`
 * wird wahr, wenn für das Paar ein `account` entsteht oder neu geschrieben wird. `activationPending` gilt bei Active
 * Directory ab der gemeldeten Anlage, bis `DISABLED` umgesetzt und verifiziert ist (SPEC-319 Nr. 6); an anderen Zielen
 * ist es falsch.
 */
data class TargetPair(
    val targetId: String,
    val subjectId: UUID,
    val targetType: String,
    val desiredVersion: Long,
    val externalId: String?,
    val version: Long,
    val everManaged: Boolean = false,
    val stableId: String? = null,
    val activationPending: Boolean = false,
)

/**
 * Tabellen und Datensätze des Moduls (SPEC-451 Nr. 7). Spalten tragen den Namen ihres Felds in `snake_case`;
 * Zeitspalten tragen UTC-Zeitpunkte. `subject_person_ids` trägt einen JSON-Wert. `causes`, `desired` und
 * `verification` halten die kanonischen Dokumente einschließlich maskierter Steuerzeichen.
 */
object ProvisioningRecords {
    const val ORDER_TABLE = "iam_provisioning_order"
    const val PAIR_TABLE = "iam_target_pair"

    /** Nachweis der Anlage je Paar (SPEC-365 Nr. 3, `AccountCreation`). */
    const val CREATION_TABLE = "iam_account_creation"

    /** Index `(state, next_run_at)` der Aufträge (SPEC-451 Nr. 7). */
    const val DUE_INDEX = "iam_provisioning_order_state_next_run_at"

    fun orderKey(orderId: UUID): List<TypedValue> = listOf(TypedValue.Text(orderId.toString()))

    fun pairKey(targetId: String, subjectId: UUID): List<TypedValue> =
        listOf(TypedValue.Text(targetId), TypedValue.Text(subjectId.toString()))

    fun record(order: ProvisioningOrder): Record = Record(
        linkedMapOf(
            "order_id" to text(order.orderId.toString()),
            "command_id" to text(order.commandId),
            "target_id" to text(order.targetId),
            "binding_id" to text(order.bindingId),
            "subject_type_id" to text(order.subjectTypeId),
            "subject_id" to text(order.subjectId.toString()),
            "subject_person_ids" to RecordValue.Json(CanonicalJson.write(order.subjectPersonIds)),
            "desired_version" to TypedValue.Integer(order.desiredVersion),
            "mapping_version" to TypedValue.Integer(order.mappingVersion),
            "desired" to order.desired?.let { text(TargetObjectJson.write(it)) },
            "causes" to text(CauseSetCodec.write(order.causes)),
        ) + mutable(order),
    )

    /** Die Spalten, die sich nach der Entstehung ändern. */
    fun mutable(order: ProvisioningOrder): Map<String, RecordValue?> = linkedMapOf(
        "state" to text(order.state.name),
        "attempts" to TypedValue.Integer(order.attempts.toLong()),
        "read_retries" to TypedValue.Integer(order.readRetries.toLong()),
        "retry_after_suspension" to TypedValue.Bool(order.retryAfterSuspension),
        "next_run_at" to RecordValue.DateTime(order.nextRunAt),
        "lease_version" to TypedValue.Integer(order.leaseVersion),
        "lease_until" to order.leaseUntil?.let { RecordValue.DateTime(it) },
        "outcome_unknown" to TypedValue.Bool(order.outcomeUnknown),
        "visible_until" to order.visibleUntil?.let { RecordValue.DateTime(it) },
        "external_id" to order.externalId?.let(::text),
        "last_error_code" to order.lastErrorCode?.let(::text),
        "last_reason_code" to order.lastReasonCode?.let(::text),
        "verification" to order.verification?.let { text(verificationJson(it)) },
        "correlation_id" to text(order.correlationId),
        "created_at" to RecordValue.DateTime(order.createdAt),
        "version" to TypedValue.Integer(order.version),
    )

    fun order(tenantId: TenantId, record: Record): ProvisioningOrder {
        val f = record.fields
        return ProvisioningOrder(
            tenantId = tenantId,
            orderId = UUID.fromString(f.text("order_id")),
            commandId = f.text("command_id"),
            targetId = f.text("target_id"),
            bindingId = f.text("binding_id"),
            subjectTypeId = f.text("subject_type_id"),
            subjectId = UUID.fromString(f.text("subject_id")),
            subjectPersonIds = (JsonReader.read((f["subject_person_ids"] as RecordValue.Json).value) as List<*>)
                .map { it as String },
            desiredVersion = f.long("desired_version"),
            mappingVersion = f.long("mapping_version"),
            desired = f.textOrNull("desired")?.let(TargetObjectJson::read),
            causes = CauseSetCodec.read(f.text("causes")),
            state = OrderState.valueOf(f.text("state")),
            attempts = Math.toIntExact(f.long("attempts")),
            readRetries = f.long("read_retries").toInt(),
            retryAfterSuspension = (f["retry_after_suspension"] as TypedValue.Bool?)?.value == true,
            nextRunAt = f.instant("next_run_at"),
            leaseVersion = f.long("lease_version"),
            leaseUntil = f.instantOrNull("lease_until"),
            outcomeUnknown = (f["outcome_unknown"] as TypedValue.Bool).value,
            visibleUntil = f.instantOrNull("visible_until"),
            externalId = f.textOrNull("external_id"),
            lastErrorCode = f.textOrNull("last_error_code"),
            lastReasonCode = f.textOrNull("last_reason_code"),
            verification = f.textOrNull("verification")?.let(::verification),
            correlationId = f.text("correlation_id"),
            createdAt = f.instant("created_at"),
            version = f.long("version"),
        )
    }

    fun record(pair: TargetPair): Record = Record(
        linkedMapOf(
            "target_id" to text(pair.targetId),
            "subject_id" to text(pair.subjectId.toString()),
            "target_type" to text(pair.targetType),
            "subject_type_id" to text(ProvisioningOrder.SUBJECT_TYPE_ID),
            "desired_version" to TypedValue.Integer(pair.desiredVersion),
            "external_id" to pair.externalId?.let(::text),
            "stable_id" to pair.stableId?.let(::text),
            "ever_managed" to TypedValue.Bool(pair.everManaged),
            "activation_pending" to TypedValue.Bool(pair.activationPending),
            "version" to TypedValue.Integer(pair.version),
        ),
    )

    fun pair(record: Record): TargetPair {
        val f = record.fields
        return TargetPair(
            targetId = f.text("target_id"),
            subjectId = UUID.fromString(f.text("subject_id")),
            targetType = f.text("target_type"),
            desiredVersion = f.long("desired_version"),
            externalId = f.textOrNull("external_id"),
            version = f.long("version"),
            everManaged = (f["ever_managed"] as TypedValue.Bool).value,
            stableId = f.textOrNull("stable_id"),
            activationPending = (f["activation_pending"] as TypedValue.Bool?)?.value == true,
        )
    }

    private fun verificationJson(v: Verification): String = CanonicalJson.write(
        mapOf(
            "verifiedAt" to v.verifiedAt.toEpochMilli(),
            "externalId" to v.externalId,
            "state" to v.state?.name,
            "stableId" to v.stableId,
            "assignments" to v.assignments.map(TargetObjectJson::grant),
        ),
    )

    private fun verification(text: String): Verification {
        val m = JsonReader.read(text) as Map<*, *>
        return Verification(
            Instant.ofEpochMilli(m["verifiedAt"] as Long),
            m["externalId"] as String?,
            (m["assignments"] as List<*>).map { TargetObjectJson.grant(it as Map<*, *>) },
            (m["state"] as String?)?.let(TargetObjectState::valueOf),
            m["stableId"] as String?,
        )
    }

    private fun text(value: String) = TypedValue.Text(value)


    private fun Map<String, RecordValue?>.text(name: String) = (this[name] as TypedValue.Text).value

    private fun Map<String, RecordValue?>.textOrNull(name: String) = (this[name] as TypedValue.Text?)?.value

    private fun Map<String, RecordValue?>.long(name: String) = (this[name] as TypedValue.Integer).value

    private fun Map<String, RecordValue?>.instant(name: String) = (this[name] as RecordValue.DateTime).value

    private fun Map<String, RecordValue?>.instantOrNull(name: String) = (this[name] as? RecordValue.DateTime)?.value
}

/** Zielvorgabe als kanonisches JSON; dieselbe Vorgabe ergibt denselben Text. */
object TargetObjectJson {
    fun write(obj: TargetObject): String = CanonicalJson.write(
        mapOf(
            "subjectId" to obj.subjectId.toString(),
            "objectClass" to obj.objectClass,
            "matchValue" to obj.matchValue?.let(::value),
            "externalId" to obj.externalId,
            "state" to obj.state?.name,
            "assignments" to obj.assignments?.map(::grant),
        ),
    )

    fun read(text: String): TargetObject {
        val m = JsonReader.read(text) as Map<*, *>
        return TargetObject(
            subjectId = UUID.fromString(m["subjectId"] as String),
            objectClass = m["objectClass"] as String,
            matchValue = (m["matchValue"] as Map<*, *>?)?.let(::value),
            externalId = m["externalId"] as String?,
            state = (m["state"] as String?)?.let(TargetObjectState::valueOf),
            assignments = (m["assignments"] as List<*>?)?.map { grant(it as Map<*, *>) },
        )
    }

    fun grant(grant: TargetGrant): Map<String, Any?> =
        mapOf("kind" to grant.kind, "name" to grant.name, "qualifier" to grant.qualifier)

    fun grant(m: Map<*, *>): TargetGrant =
        TargetGrant(m["kind"] as String, m["name"] as String, m["qualifier"] as String?)

    private fun value(value: TypedValue): Map<String, Any?> = when (value) {
        is TypedValue.Text -> mapOf("text" to value.value)
        is TypedValue.Bool -> mapOf("bool" to value.value)
        is TypedValue.Integer -> mapOf("integer" to value.value)
        is UndeterminedValue, is PseudonymizedValue ->
            throw IllegalArgumentException("${value::class.simpleName} ist kein Vergleichswert eines Auftrags")
    }

    private fun value(m: Map<*, *>): TypedValue = when {
        "text" in m -> TypedValue.Text(m["text"] as String)
        "bool" in m -> TypedValue.Bool(m["bool"] as Boolean)
        "integer" in m -> TypedValue.Integer(m["integer"] as Long)
        else -> throw IllegalArgumentException("Wert ohne Art")
    }
}
