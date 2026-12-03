package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.api.DirectoryLifecycle
import io.github.pt9912.openiam.iam.api.DirectoryReason
import io.github.pt9912.openiam.iam.api.DirectoryState
import io.github.pt9912.openiam.iam.api.IdentityDirectory
import io.github.pt9912.openiam.iam.domain.IdentityKind
import java.util.UUID

/**
 * Umsetzung von [IdentityDirectory] über den Datensatz des Lebenszyklus (SPEC-224 Nr. 1).
 * Die Person einer Identität der Art `PERSON` ist sie selbst, die einer Dienstidentität das Ziel von
 * `identity_responsible`, ohne diese Relation sie selbst (SPEC-348 Nr. 5); sie hängt nicht vom Prinzipal-Link ab.
 */
class RecordIdentityDirectory(
    private val records: RecordStore,
    private val relations: RelationStore,
) : IdentityDirectory {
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

    override fun personIds(tx: Transaction, tenantId: TenantId, identityId: UUID): List<String> {
        val kind = records.get(
            tx,
            tenantId,
            IdentityLifecycleRecorder.TABLE,
            listOf(TypedValue.Text(identityId.toString())),
            LockMode.NONE,
        )
            ?.fields?.get("kind")?.let { (it as TypedValue.Text).value }
        val responsible = if (kind == IdentityKind.SERVICE.name) {
            relations.bySource(tx, tenantId, IDENTITY_RESPONSIBLE, identityId, after = null, limit = 1)
                .firstOrNull()
                ?.targetId
        } else {
            null
        }
        return listOf((responsible ?: identityId).toString())
    }

    private companion object {
        const val IDENTITY_RESPONSIBLE = "identity_responsible"
    }
}
