package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

/** Der Vertragsspeicher bindet die Herkunft genau einmal an eine in derselben Transaktion geschriebene Version. */
internal object MemoryVersionProvenance : ObjectVersionProvenanceStore {
    override fun read(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long, throughVersion: Long,
    ): List<ObjectVersionWithProvenance> {
        tx.requireScope(tenantId)
        return tx.memory().entries("object-version").values.filterIsInstance<ObjectVersionWithProvenance>()
            .filter { row -> row.instance.let {
                it.tenantId == tenantId && it.typeId == typeId && it.id == objectId &&
                    it.version in fromVersion..throughVersion
            } }.sortedBy { it.instance.version }.map { it.copy(provenance = it.provenance?.snapshot()) }
    }

    private fun ObjectVersionProvenance.snapshot() = copy(
        changedAttributeIds = changedAttributeIds?.toSet(),
        processWrite = processWrite?.let { write -> write.copy(fields = write.fields.map {
            it.copy(reads = it.reads.toList(), decisions = it.decisions.toList(), branches = it.branches.toList())
        }) },
    )

    override fun record(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
        provenance: ObjectVersionProvenance,
    ) {
        tx.requireScope(tenantId)
        val key = Key("object-version", tenantId.value, VersionKey(typeId, objectId, version))
        val written = tx.memory().writes[key] as? ObjectVersionWithProvenance
        require(written != null && written.provenance == null) { "Version fehlt oder ist bereits belegt" }
        tx.memory().put(key, written.copy(provenance = provenance.snapshot()))
    }
}
