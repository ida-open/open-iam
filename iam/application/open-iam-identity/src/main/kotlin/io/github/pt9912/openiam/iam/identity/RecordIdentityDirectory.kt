package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.DirectoryLifecycle
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.IdentityDirectory
import java.util.UUID

/**
 * Umsetzung von [IdentityDirectory] über den Datensatz des Lebenszyklus (SPEC-224 Nr. 1).
 * Grenze: Der Prinzipal-Link (SPEC-349) ist nicht gebaut; [personIds] liefert deshalb für jede Identität keine Person.
 */
class RecordIdentityDirectory(private val records: RecordStore) : IdentityDirectory {
    override fun lifecycle(tx: Transaction, tenantId: TenantId, identityId: UUID): DirectoryLifecycle? {
        val record = records.get(
            tx,
            tenantId,
            IdentityLifecycleRecorder.TABLE,
            listOf(TypedValue.Text(identityId.toString())),
            LockMode.NONE,
        ) ?: return null
        val state = DirectoryState.valueOf((record.fields.getValue("state") as TypedValue.Text).value)
        val reason = (record.fields["reason"] as TypedValue.Text?)?.value?.let(DirectoryReason::valueOf)
        return DirectoryLifecycle(state, reason)
    }

    override fun personIds(tx: Transaction, tenantId: TenantId, identityId: UUID): List<String> = emptyList()
}
