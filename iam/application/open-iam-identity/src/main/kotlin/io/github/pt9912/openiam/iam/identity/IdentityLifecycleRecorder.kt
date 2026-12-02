package io.github.pt9912.openiam.iam.identity

import io.github.pt9912.openiam.blf.api.Clock
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.domain.IdentityLifecycle

/**
 * Schreibt bei der Anlage einer Identität über die Objektports ihren Datensatz des Lebenszyklus in derselben
 * Transaktion (SPEC-224 Nr. 2, SPEC-338 Nr. 2). Andere Typen und Änderungen lässt er unberührt.
 */
class IdentityLifecycleRecorder(private val records: RecordStore, private val clock: Clock) : MutationParticipant {
    override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) {
        changes
            .filter { it.before == null && it.after.typeId == IdentityLifecycle.IDENTITY_TYPE_ID }
            .forEach { change ->
                val lifecycle = IdentityLifecycle.createdViaObjectPorts(change.after.objectId, clock.now())
                records.insert(tx, tenantId, TABLE, record(lifecycle))
            }
    }

    companion object {
        /** Tabelle des Datensatzes (Präfix `iam_`, SPEC-446 Nr. 2). */
        const val TABLE = "iam_identity_lifecycle"

        fun record(lifecycle: IdentityLifecycle): Record = Record(
            mapOf(
                "identity_id" to TypedValue.Text(lifecycle.identityId.toString()),
                "kind" to TypedValue.Text(lifecycle.kind.name),
                "state" to TypedValue.Text(lifecycle.state.name),
                "ever_active" to TypedValue.Bool(lifecycle.everActive),
                "reason" to lifecycle.reason?.let { TypedValue.Text(it.name) },
                "since" to TypedValue.Text(lifecycle.since.toString()),
                "version" to TypedValue.Integer(lifecycle.version),
            ),
        )
    }
}
