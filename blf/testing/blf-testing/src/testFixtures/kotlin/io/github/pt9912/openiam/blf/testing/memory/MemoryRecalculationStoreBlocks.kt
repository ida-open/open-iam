package io.github.pt9912.openiam.blf.testing.memory

import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationStoreBlocks
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID

private data class BlockKey(val objectId: UUID, val attributeId: String)

private fun PortableRecalculationBlock.blockKey() = BlockKey(key.objectId, key.attributeId)

private fun RecalculationBlock.portable() = PortableRecalculationBlock(
    RecalculationBlockKey(tenantId, objectId, attributeId), baseline, inputs, causes, jobs, since, version,
)

private val BLOCKS_PAGING =
    Paging(Defect.BLOCKS_IGNORES_AFTER, Defect.BLOCKS_AFTER_INCLUSIVE, Defect.BLOCKS_IGNORES_LIMIT)

private fun blockOrder(defect: Defect?) = Comparator<BlockKey> { left, right ->
    val byObject = keyId(defect, left.objectId, right.objectId)
    if (byObject != 0) byObject else keyText(defect, left.attributeId, right.attributeId)
}

/**
 * Vermerke des `RecalculationStore` im Speicher, beide Zugänge über dieselben Einträge (SPEC-441 Nr. 6 i)):
 * `putBlock` ohne `expectedVersion` legt den Vermerk an, wo keiner besteht, und ist sonst `false`; mit
 * `expectedVersion` ersetzt es ihn allein bei gleicher `version` (Nr. 6 d)). Der skalare Zugang liest einen Vermerk
 * mit einem Ausgangswert außerhalb von `TypedValue` nicht, er endet mit `IllegalStateException`.
 */
class MemoryRecalculationStoreBlocks(private val defect: Defect?) :
    RecalculationStoreBlocks,
    PortableRecalculationBlocks {
    private fun blocks(tx: Transaction, tenantId: TenantId, ignoreTenant: Boolean) =
        tx.memory().entries("block").entries.filter { it.key.tenantMatches(tenantId, ignoreTenant) }
            .map { it.key to it.value as PortableRecalculationBlock }

    private fun ordered(blocks: List<PortableRecalculationBlock>) =
        blocks.sortedWith { left, right -> blockOrder(defect).compare(left.blockKey(), right.blockKey()) }

    private fun scalar(block: PortableRecalculationBlock): RecalculationBlock {
        val baseline = block.baseline
        if (defect == Defect.BLOCK_SCALAR_HIDES_FORM && baseline != null && baseline !is TypedValue) {
            return block.scalarWith(null)
        }
        check(baseline == null || baseline is TypedValue) { "Ausgangswert erfordert den portablen Vermerkspeicher" }
        return block.scalarWith(baseline as TypedValue?)
    }

    private fun PortableRecalculationBlock.scalarWith(baseline: TypedValue?) = RecalculationBlock(
        key.tenantId, key.objectId, key.attributeId, baseline, inputs, causes, jobs, since, version,
    )

    private fun stored(block: PortableRecalculationBlock): PortableRecalculationBlock {
        val form = block.baseline
        if (defect == Defect.BLOCK_DROPS_JOBS) return block.copy(jobs = emptyList())
        if (defect == Defect.BLOCK_SWAPS_JOB_CAUSES) {
            val causes = block.jobs.map { it.causes }.reversed()
            return block.copy(jobs = block.jobs.zip(causes) { job, other -> job.copy(causes = other) })
        }
        return if (defect == Defect.BLOCK_PORTABLE_DROPS_FORM && form != null && form !is TypedValue) {
            block.copy(baseline = null)
        } else {
            block
        }
    }

    override fun findBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
    ): RecalculationBlock? = findPortableBlock(tx, tenantId, objectId, attributeId)?.let(::scalar)

    override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID): List<RecalculationBlock> =
        portableBlocksOf(tx, tenantId, objectId).map(::scalar)

    override fun putBlock(
        tx: Transaction,
        tenantId: TenantId,
        block: RecalculationBlock,
        expectedVersion: Long?,
    ): Boolean = putPortableBlock(tx, tenantId, block.portable(), expectedVersion)

    override fun blocks(
        tx: Transaction,
        tenantId: TenantId,
        after: RecalculationBlock?,
        limit: Int,
    ): List<RecalculationBlock> = portableBlocks(tx, tenantId, after?.portable()?.key, limit).map(::scalar)

    override fun findPortableBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
    ): PortableRecalculationBlock? {
        tx.checkScope(defect, tenantId)
        val anyAttribute = defect == Defect.BLOCK_FIND_IGNORES_ATTRIBUTE
        val anyObject = defect == Defect.BLOCK_FIND_IGNORES_OBJECT
        return ordered(blocks(tx, tenantId, defect == Defect.IGNORES_TENANT_READ).map { it.second })
            .firstOrNull {
                (anyObject || it.key.objectId == objectId) && (anyAttribute || it.key.attributeId == attributeId)
            }
    }

    override fun portableBlocksOf(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
    ): List<PortableRecalculationBlock> {
        tx.checkScope(defect, tenantId)
        return ordered(
            blocks(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION).map { it.second }
                .filter { defect == Defect.BLOCKS_OF_IGNORES_OBJECT || it.key.objectId == objectId },
        )
    }

    override fun putPortableBlock(
        tx: Transaction,
        tenantId: TenantId,
        block: PortableRecalculationBlock,
        expectedVersion: Long?,
    ): Boolean {
        tx.checkScope(defect, tenantId)
        checkArgumentTenant(defect, tenantId, block.key.tenantId)
        val current = blocks(tx, tenantId, defect == Defect.IGNORES_TENANT_WRITE)
            .firstOrNull { it.second.blockKey() == block.blockKey() }
        val allowed = when {
            expectedVersion == null -> current == null || defect == Defect.BLOCK_PUT_NULL_OVERWRITES
            current == null -> defect == Defect.BLOCK_PUT_EXPECTED_CREATES
            else -> defect == Defect.BLOCK_PUT_STALE_ACCEPTED || current.second.version == expectedVersion
        }
        val written = if (defect == Defect.BLOCK_PUT_KEEPS_INPUTS && current != null) {
            block.copy(inputs = current.second.inputs)
        } else {
            block
        }
        if (allowed) {
            tx.memory().put(current?.first ?: Key("block", tenantId.value, block.blockKey()), stored(written))
        }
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
        val current = blocks(tx, tenantId, defect == Defect.IGNORES_TENANT_WRITE)
            .sortedWith { left, right -> blockOrder(defect).compare(left.second.blockKey(), right.second.blockKey()) }
            .firstOrNull {
                (anyObject || it.second.key.objectId == objectId) &&
                    (anyAttribute || it.second.key.attributeId == attributeId)
            } ?: return false
        if (current.second.version != expectedVersion && defect != Defect.BLOCK_REMOVE_STALE_ACCEPTED) return false
        tx.memory().remove(current.first)
        return true
    }

    override fun portableBlocks(
        tx: Transaction,
        tenantId: TenantId,
        after: RecalculationBlockKey?,
        limit: Int,
    ): List<PortableRecalculationBlock> {
        tx.checkScope(defect, tenantId)
        after?.let { checkArgumentTenant(defect, tenantId, it.tenantId) }
        val all = blocks(tx, tenantId, defect == Defect.IGNORES_TENANT_SELECTION).map { it.second }
        val position = after?.let { BlockKey(it.objectId, it.attributeId) }
        if (defect == Defect.BLOCKS_AFTER_NEEDS_ENTRY && position != null && all.none { it.blockKey() == position }) {
            return emptyList()
        }
        return all.pageAfter(PortableRecalculationBlock::blockKey, blockOrder(defect), position, limit, defect, BLOCKS_PAGING)
    }
}
