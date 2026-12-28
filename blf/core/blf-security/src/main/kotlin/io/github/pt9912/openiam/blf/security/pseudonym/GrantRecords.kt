package io.github.pt9912.openiam.blf.security.pseudonym

import io.github.pt9912.openiam.blf.api.ActorRecord
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.GrantObject
import io.github.pt9912.openiam.blf.api.GrantStatus
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.ReidentificationGrant
import io.github.pt9912.openiam.blf.api.ReidentificationPurpose
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.util.UUID

/** Die Freigabe enthält allein Kennungen und Verfahrensdaten. Die Zeilensperre trägt auch das Feststellen des Ablaufs. */
internal class GrantRecords(private val store: RecordStore) {
    fun insert(tx: Transaction, grant: ReidentificationGrant) {
        val fields = mapOf(
            "grant_id" to RecordValue.Uuid(grant.grantId),
            "type_id" to TypedValue.Text(grant.objectRef.typeId),
            "object_id" to RecordValue.Uuid(grant.objectRef.id),
            "attribute_ids" to TypedValue.Text(CanonicalJson.write(grant.attributeIds)),
            "purpose" to TypedValue.Text(grant.purpose.name),
            "requested_by" to actor(grant.requestedBy),
            "requested_at" to RecordValue.DateTime(grant.requestedAt),
        )
        store.insert(tx, grant.tenantId, TABLE, Record(fields + mutableColumns(grant).fields))
    }

    fun lock(tx: Transaction, tenant: TenantId, id: UUID): ReidentificationGrant? {
        val row = store.get(tx, tenant, TABLE, listOf(RecordValue.Uuid(id)), LockMode.EXCLUSIVE) ?: return null
        fun text(column: String) = (row.fields.getValue(column) as TypedValue.Text).value
        fun instant(column: String) = (row.fields[column] as RecordValue.DateTime?)?.value
        fun who(column: String) = CauseSetCodec.read(text(column)).actors.single()
        return ReidentificationGrant(
            tenant, id, GrantObject(text("type_id"), (row.fields["object_id"] as RecordValue.Uuid).value),
            (JsonReader.read(text("attribute_ids")) as List<*>).map { it as String },
            ReidentificationPurpose.valueOf(text("purpose")), who("requested_by"),
            row.fields["approved_by"]?.let { who("approved_by") }, GrantStatus.valueOf(text("status")),
            checkNotNull(instant("requested_at")), instant("approved_at"), instant("expires_at"), instant("used_at"),
        )
    }

    fun change(tx: Transaction, before: ReidentificationGrant, after: ReidentificationGrant) {
        val changed = store.update(
            tx, before.tenantId, TABLE, listOf(RecordValue.Uuid(before.grantId)),
            Record(mapOf("status" to TypedValue.Text(before.status.name))), mutableColumns(after),
        )
        if (!changed) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
    }

    private fun mutableColumns(grant: ReidentificationGrant) = Record(mapOf(
        "status" to TypedValue.Text(grant.status.name),
        "approved_by" to grant.approvedBy?.let(::actor),
        "approved_at" to grant.approvedAt?.let(RecordValue::DateTime),
        "expires_at" to grant.expiresAt?.let(RecordValue::DateTime),
        "used_at" to grant.usedAt?.let(RecordValue::DateTime),
    ))

    private fun actor(value: ActorRecord) =
        TypedValue.Text(CauseSetCodec.write(CauseSet.of(setOf(CauseOrigin.OPERATION), setOf(value))))

    private companion object {
        const val TABLE = "blf_reidentification_grant"
    }
}
