package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.RecalculationStoreStands
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import java.util.UUID

internal class MemoryRecalculationStands(private val defect: Defect?) : RecalculationStoreStands {
    private data class StandKey(val objectId: UUID, val packageId: String, val attributeId: String)

    override fun completedSequences(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        packageId: String,
    ): Map<String, Long> {
        tx.checkScope(defect, tenantId)
        return buildMap {
            for ((stored, sequence) in tx.memory().entries(KIND)) {
                val key = stored.id as StandKey
                if (stored.tenant == tenantId.value && key.objectId == objectId && key.packageId == packageId) {
                    put(key.attributeId, sequence as Long)
                }
            }
        }
    }

    override fun recordCompletedSequence(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        packageId: String,
        attributes: Set<String>,
        sequence: Long,
    ) {
        val prior = completedSequences(tx, tenantId, objectId, packageId)
        if (attributes.any { prior[it]?.let { previous -> previous > sequence } == true }) {
            throw tx.aborting(TransactionFailed(TransactionFailed.Kind.CONFLICT))
        }
        attributes.forEach { tx.memory().put(Key(KIND, tenantId.value, StandKey(objectId, packageId, it)), sequence) }
    }

    private companion object {
        const val KIND = "calculation-stand"
    }
}
