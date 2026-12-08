package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationStoreBlocks
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.util.UUID

private data class BlockKey(val objectId: UUID, val attributeId: String)

private fun RecalculationBlock.key() = BlockKey(objectId, attributeId)

private val BLOCKS_PAGING =
    Paging(Defect.BLOCKS_IGNORES_AFTER, Defect.BLOCKS_AFTER_INCLUSIVE, Defect.BLOCKS_IGNORES_LIMIT)

private fun blockOrder(defect: Defect?) = Comparator<BlockKey> { left, right ->
    val byObject = keyId(defect, left.objectId, right.objectId)
    if (byObject != 0) byObject else keyText(defect, left.attributeId, right.attributeId)
}

/**
 * Vermerke des `RecalculationStore` im Speicher. `putBlock` ohne `expectedVersion` legt den Vermerk an, wo keiner
 * besteht, und ist sonst `false`; mit `expectedVersion` ersetzt es ihn allein bei gleicher `version` (SPEC-441
 * Nr. 6 d)).
 */
class MemoryRecalculationStoreBlocks(private val defect: Defect?) : RecalculationStoreBlocks {
    private fun blocks(tx: Transaction, tenantId: TenantId, ignoreTenant: Boolean) =
        tx.memory().entries("block").entries.filter { it.key.tenantMatches(tenantId, ignoreTenant) }
            .map { it.key to it.value as RecalculationBlock }

    private fun ordered(blocks: List<RecalculationBlock>) =
        blocks.sortedWith { left, right -> blockOrder(defect).compare(left.key(), right.key()) }

    override fun findBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
    ): RecalculationBlock? {
        tx.checkScope(defect, tenantId)
        val anyAttribute = defect == Defect.BLOCK_FIND_IGNORES_ATTRIBUTE
        val anyObject = defect == Defect.BLOCK_FIND_IGNORES_OBJECT
        return ordered(blocks(tx, tenantId, defect == Defect.IGNORES_TENANT_READ).map { it.second })
            .firstOrNull { (anyObject || it.objectId == objectId) && (anyAttribute || it.attributeId == attributeId) }
    }

    override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID): List<RecalculationBlock> {
        tx.checkScope(defect, tenantId)
        return ordered(
            blocks(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION).map { it.second }
                .filter { defect == Defect.BLOCKS_OF_IGNORES_OBJECT || it.objectId == objectId },
        )
    }

    override fun putBlock(
        tx: Transaction,
        tenantId: TenantId,
        block: RecalculationBlock,
        expectedVersion: Long?,
    ): Boolean {
        tx.checkScope(defect, tenantId)
        checkArgumentTenant(defect, tenantId, block.tenantId)
        val stored = blocks(tx, tenantId, defect == Defect.IGNORES_TENANT_WRITE)
            .firstOrNull { it.second.key() == block.key() }
        val allowed = when {
            expectedVersion == null -> stored == null || defect == Defect.BLOCK_PUT_NULL_OVERWRITES
            stored == null -> defect == Defect.BLOCK_PUT_EXPECTED_CREATES
            else -> defect == Defect.BLOCK_PUT_STALE_ACCEPTED || stored.second.version == expectedVersion
        }
        val written = if (defect == Defect.BLOCK_PUT_KEEPS_INPUTS && stored != null) {
            block.copy(inputs = stored.second.inputs)
        } else {
            block
        }
        if (allowed) tx.memory().put(stored?.first ?: Key("block", tenantId.value, block.key()), written)
        return allowed
    }

    override fun removeBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
        expectedVersion: Long,
    ): Boolean {
        tx.checkScope(defect, tenantId)
        val anyAttribute = defect == Defect.BLOCK_REMOVE_IGNORES_ATTRIBUTE
        val anyObject = defect == Defect.BLOCK_REMOVE_IGNORES_OBJECT
        val stored = blocks(tx, tenantId, defect == Defect.IGNORES_TENANT_WRITE)
            .sortedWith { left, right -> blockOrder(defect).compare(left.second.key(), right.second.key()) }
            .firstOrNull {
                (anyObject || it.second.objectId == objectId) && (anyAttribute || it.second.attributeId == attributeId)
            } ?: return false
        if (stored.second.version != expectedVersion && defect != Defect.BLOCK_REMOVE_STALE_ACCEPTED) return false
        tx.memory().remove(stored.first)
        return true
    }

    override fun blocks(
        tx: Transaction,
        tenantId: TenantId,
        after: RecalculationBlock?,
        limit: Int,
    ): List<RecalculationBlock> {
        tx.checkScope(defect, tenantId)
        after?.let { checkArgumentTenant(defect, tenantId, it.tenantId) }
        val all = blocks(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION).map { it.second }
        if (defect == Defect.BLOCKS_AFTER_NEEDS_ENTRY && after != null && all.none { it.key() == after.key() }) {
            return emptyList()
        }
        return all.pageAfter(RecalculationBlock::key, blockOrder(defect), after?.key(), limit, defect, BLOCKS_PAGING)
    }
}
