package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.Pseudonymization
import io.github.pt9912.openiam.blf.api.PseudonymizationRunKind
import io.github.pt9912.openiam.blf.api.PseudonymizationRunStatus
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID

/**
 * Anlage der Läufe der Pseudonymisierung in `blf_pseudonymization_run` (SPEC-241 Nr. 2). Ein Lauf entsteht in
 * `PENDING`, sofort fällig, mit `processed`, `attempts` und `leaseVersion` 0; `total`, `unreadable` und `cursor` fehlen
 * bei der Anlage. [types] sind die registrierten Typen mit ihren Attributen.
 */
internal class PseudonymizationRunRecords(
    private val records: RecordStore,
    private val types: List<SchemaSnapshot>,
    private val clock: Clock,
) {
    /** Je `TOKENIZED`-Attribut ein Lauf; [sealKeyId] ist der Schlüssel der Siegelzeile und fehlt ohne Zeile. */
    fun rekeyVault(tx: Transaction, tenantId: TenantId, sealKeyId: String?) =
        create(tx, tenantId, PseudonymizationRunKind.REKEY_VAULT, Pseudonymization.TOKENIZED, "seal_key_id", sealKeyId)

    /** Je `DETERMINISTIC`-Attribut ein Lauf, der die Formen des vernichteten Schlüssels entfernt. */
    fun purgeKeyForms(tx: Transaction, tenantId: TenantId, destroyedKeyId: String) = create(
        tx, tenantId, PseudonymizationRunKind.PURGE_KEY_FORMS, Pseudonymization.DETERMINISTIC, "destroyed_key_id",
        destroyedKeyId,
    )

    private fun create(
        tx: Transaction, tenantId: TenantId, kind: PseudonymizationRunKind, mode: Pseudonymization, keyColumn: String,
        keyId: String?,
    ) {
        requireKeyScope(tx, tenantId)
        val now = RecordValue.DateTime(clock.now())
        for (type in types) {
            for (attribute in type.propertyDefinitions.filter { it.pseudonymization == mode }) {
                records.insert(tx, tenantId, RUN_TABLE, Record(mapOf(
                    "run_id" to RecordValue.Uuid(UUID.randomUUID()),
                    "kind" to TypedValue.Text(kind.name),
                    "type_id" to TypedValue.Text(type.typeId),
                    "attribute_id" to TypedValue.Text(attribute.attributeId),
                    keyColumn to keyId?.let(TypedValue::Text),
                    "status" to TypedValue.Text(PseudonymizationRunStatus.PENDING.name),
                    "processed" to TypedValue.Integer(0),
                    "started_at" to now,
                    "causes" to TypedValue.Text(CAUSES),
                    "attempts" to TypedValue.Integer(0),
                    "next_run_at" to now,
                    "lease_version" to TypedValue.Integer(0),
                )))
            }
        }
    }

    private companion object {
        const val RUN_TABLE = "blf_pseudonymization_run"

        /** Der Schlüsselwechsel nennt dem Framework keinen handelnden Principal (SPEC-402, `OPERATION`). */
        val CAUSES: String = CauseSetCodec.write(CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()))
    }
}
