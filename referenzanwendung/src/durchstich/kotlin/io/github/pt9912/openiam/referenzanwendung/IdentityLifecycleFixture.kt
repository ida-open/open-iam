package io.github.pt9912.openiam.referenzanwendung

import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.persistence.postgresql.PostgresRecordStore
import java.time.Instant
import java.util.UUID

/** Aktive Identität der Art [kind], deren Objekt der Prüfaufbau am Objektport vorbei anlegt (SPEC-338 Nr. 2). */
internal fun insertActiveLifecycle(
    tx: Transaction, tenant: TenantId, id: UUID, since: Instant, kind: String = "PERSON",
) =
    PostgresRecordStore().insert(tx, tenant, "iam_identity_lifecycle", Record(mapOf(
        "identity_id" to TypedValue.Text(id.toString()), "kind" to TypedValue.Text(kind),
        "state" to TypedValue.Text("ACTIVE"), "ever_active" to TypedValue.Bool(true),
        "since" to TypedValue.Text(since.toString()), "version" to TypedValue.Integer(1),
    )))
