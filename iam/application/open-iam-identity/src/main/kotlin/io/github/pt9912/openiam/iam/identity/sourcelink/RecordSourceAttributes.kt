package io.github.pt9912.openiam.iam.identity.sourcelink

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.RecordQuery
import io.github.pt9912.openiam.blf.api.RecordStore
import io.github.pt9912.openiam.blf.api.RecordValue
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.JsonReader
import io.github.pt9912.openiam.iam.identity.text
import java.util.UUID

/** Führende Attribute aus wirksamer Quellkonfiguration und aktueller Verknüpfung (SPEC-356 Nr. 7). */
internal class RecordSourceAttributes(private val records: RecordStore) {
    fun led(tx: Transaction, tenantId: TenantId, identityId: UUID): Set<String> {
        val link = records.find(tx, tenantId, TABLE, RecordQuery(
            "iam_source_link_identity", listOf(RecordValue.Uuid(identityId)), limit = 1,
        )).records.singleOrNull() ?: return emptySet()
        val key = listOf(link.fields["source_id"] as? RecordValue.Uuid ?: unavailable())
        val source = records.get(tx, tenantId, "iam_source", key, LockMode.NONE) ?: unavailable()
        if (source.text("state") != "ACTIVE") unavailable()
        val version = source.fields["effective_version"] as? TypedValue.Integer ?: unavailable()
        val configuration = records.get(tx, tenantId, "iam_source_configuration", key + version, LockMode.NONE)
            ?: unavailable()
        val columns = (configuration.fields["columns"] as? RecordValue.Json)?.value ?: unavailable()
        val mapping = JsonReader.read(columns) as? List<*> ?: unavailable()
        return mapping.mapNotNull { item ->
            val column = item as? Map<*, *> ?: unavailable()
            val id = column["attributeId"] as? String ?: unavailable()
            val leads = column["led"] as? Boolean ?: unavailable()
            id.takeIf { leads }
        }.toSet()
    }

    private fun unavailable(): Nothing = throw BlfException(ErrorCode.PERSISTENCE_UNAVAILABLE)

    companion object {
        const val REVISION_TABLE = "iam_source_revision"
        private const val TABLE = "iam_source_link"
    }
}
