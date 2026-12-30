package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import java.time.Instant
import java.util.UUID

/**
 * Satz eines Provisionierungsauftrags in `iam_provisioning_order` (SPEC-451 Nr. 7) als Testtyp der Integration: Ziel
 * und Bindung `ziel`, Subjekttyp `identity` ohne Personen, `mappingVersion` 1, ohne Lease, Fenster, Kennung und
 * Fehlercodes; die Zielvorgabe `desired` nennt die Objektklasse `user`, den Vergleichswert `ada` als Text, den Zustand
 * `ACTIVE` und [zuordnungen]; `nextRunAt` und `createdAt` sind [zeitpunkt]. Die Textfelder `desired`, `causes` und
 * `verification` sind kanonisches JSON.
 *
 * Kopplung: `ProvisionierungsauftragKopplungTest` der Referenzanwendung hält [satz] und [veraenderlich] gegen
 * `ProvisioningRecords.record` und `ProvisioningRecords.mutable` des Moduls `open-iam-provisioning`.
 */
data class Provisionierungsauftrag(
    val subjectId: UUID,
    val desiredVersion: Long,
    val correlationId: String,
    val zeitpunkt: Instant,
    val causes: CauseSet,
    val zuordnungen: List<Zuordnung> = emptyList(),
    val state: String = "PENDING",
    val nachweis: Nachweis? = null,
    val version: Long = 1,
) {
    /** Zuordnung `TargetGrant` der Zielvorgabe und des Nachweises. */
    data class Zuordnung(val kind: String, val name: String, val qualifier: String?)

    /** Nachweis `Verification` mit gelesenem Zustand und ohne stabile Kennung. */
    data class Nachweis(val verifiedAt: Instant, val externalId: String?, val zuordnungen: List<Zuordnung>,
        val state: String?)

    val commandId: String get() = "provisioning:ziel:$subjectId:$desiredVersion"

    val orderId: UUID get() = UUID.nameUUIDFromBytes(commandId.toByteArray(Charsets.UTF_8))

    val schluessel: List<TypedValue> get() = listOf(TypedValue.Text(orderId.toString()))

    fun satz(): Record = Record(
        linkedMapOf(
            "order_id" to text(orderId.toString()),
            "command_id" to text(commandId),
            "target_id" to text("ziel"),
            "binding_id" to text("ziel"),
            "subject_type_id" to text("identity"),
            "subject_id" to text(subjectId.toString()),
            "subject_person_ids" to RecordValue.Json(CanonicalJson.write(emptyList<String>())),
            "desired_version" to TypedValue.Integer(desiredVersion),
            "mapping_version" to TypedValue.Integer(1),
            "desired" to text(desired()),
            "causes" to text(CauseSetCodec.write(causes)),
        ) + veraenderlich(),
    )

    /** Die Spalten, die sich nach der Entstehung ändern. */
    fun veraenderlich(): Map<String, RecordValue?> = linkedMapOf(
        "state" to text(state),
        "attempts" to TypedValue.Integer(0),
        "read_retries" to TypedValue.Integer(0),
        "retry_after_suspension" to TypedValue.Bool(false),
        "next_run_at" to RecordValue.DateTime(zeitpunkt),
        "lease_version" to TypedValue.Integer(0),
        "lease_until" to null,
        "outcome_unknown" to TypedValue.Bool(false),
        "visible_until" to null,
        "external_id" to null,
        "last_error_code" to null,
        "last_reason_code" to null,
        "verification" to nachweis?.let { text(nachweis(it)) },
        "correlation_id" to text(correlationId),
        "created_at" to RecordValue.DateTime(zeitpunkt),
        "version" to TypedValue.Integer(version),
    )

    /** Der Text der Zielvorgabe in `desired`. */
    fun desired(): String = CanonicalJson.write(
        mapOf(
            "subjectId" to subjectId.toString(),
            "objectClass" to "user",
            "matchValue" to mapOf("text" to "ada"),
            "externalId" to null,
            "state" to "ACTIVE",
            "assignments" to zuordnungen.map(::zuordnung),
        ),
    )

    private fun nachweis(nachweis: Nachweis): String = CanonicalJson.write(
        mapOf(
            "verifiedAt" to nachweis.verifiedAt.toEpochMilli(),
            "externalId" to nachweis.externalId,
            "state" to nachweis.state,
            "stableId" to null,
            "assignments" to nachweis.zuordnungen.map(::zuordnung),
        ),
    )

    private fun zuordnung(zuordnung: Zuordnung): Map<String, Any?> =
        mapOf("kind" to zuordnung.kind, "name" to zuordnung.name, "qualifier" to zuordnung.qualifier)

    private fun text(value: String) = TypedValue.Text(value)

    companion object {
        const val TABELLE = "iam_provisioning_order"

        /** Index `(state, next_run_at)` der Aufträge. */
        const val FAELLIGKEIT = "iam_provisioning_order_state_next_run_at"
    }
}
