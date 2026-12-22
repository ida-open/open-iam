package io.github.pt9912.openiam.iam.identity.sourcelink

import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.Record
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.iam.identity.requireIdentityScope
import io.github.pt9912.openiam.iam.identity.text
import java.util.UUID

/** Der Verknüpfungsdatensatz enthält die Suchform, die der zugehörige Sperrvermerk übernimmt. */
internal data class StoredSourceLink(
    val sourceId: UUID,
    val identityId: UUID,
    val linkId: UUID,
    val keyId: String,
    val correlationMac: String,
    val version: Long,
)

/** Einzelschreiber der Verknüpfungen mit Herkunftsfortschreibung in derselben Transaktion (SPEC-362 Nr. 4 e)). */
internal class RecordSourceLinks(private val records: RecordStore, private val stands: StandCauseStore) {
    fun lock(tx: Transaction, tenantId: TenantId, identityId: UUID): StoredSourceLink? {
        requireIdentityScope(tx, tenantId)
        val row = records.find(tx, tenantId, TABLE, RecordQuery(
            index = IDENTITY_INDEX, equals = listOf(RecordValue.Uuid(identityId)), limit = 1, lock = LockMode.EXCLUSIVE,
        )).records.singleOrNull() ?: return null
        return StoredSourceLink((row.fields.getValue("source_id") as RecordValue.Uuid).value,
            (row.fields.getValue("identity_id") as RecordValue.Uuid).value,
            (row.fields.getValue("link_id") as RecordValue.Uuid).value,
            row.text("key_id"), row.text("correlation_mac"),
            (row.fields.getValue("version") as TypedValue.Integer).value)
            .also { check(it.identityId == identityId) }
    }

    /** Entfernt genau die gelesene Verknüpfung und vereinigt die Urheber in ihrer Identitätslage. */
    fun remove(tx: Transaction, tenantId: TenantId, link: StoredSourceLink, causes: CauseSet) {
        requireIdentityScope(tx, tenantId)
        val expected = Record(mapOf("identity_id" to RecordValue.Uuid(link.identityId),
            "version" to TypedValue.Integer(link.version)))
        if (!records.delete(tx, tenantId, TABLE, listOf(RecordValue.Uuid(link.linkId)), expected)) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        stands.unite(tx, tenantId, StandKey.Link(link.identityId), causes)
    }

    private companion object {
        const val TABLE = "iam_source_link"
        const val IDENTITY_INDEX = "iam_source_link_identity"
    }
}
