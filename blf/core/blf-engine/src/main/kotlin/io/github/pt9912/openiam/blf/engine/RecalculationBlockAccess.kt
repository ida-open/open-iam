package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import java.util.UUID

/**
 * Zugang zu den Vermerken in der Form des Ausgangswerts nach SPEC-386 Nr. 9 a): Bietet der Speicher
 * [PortableRecalculationBlocks], liest und schreibt er jeden bestimmten `ObjectValue` (SPEC-441 Nr. 6 i)). Ohne diese
 * Erweiterung führt er allein `TypedValue`; ein anderer Ausgangswert endet beim Schreiben mit `POLICY_UNAVAILABLE`,
 * und das Lesen kennt keinen solchen Vermerk.
 */
internal class RecalculationBlockAccess(private val jobs: RecalculationStore) {
    private val portable = jobs as? PortableRecalculationBlocks

    fun find(tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String): PortableRecalculationBlock? =
        if (portable != null) {
            portable.findPortableBlock(tx, tenantId, objectId, attributeId)
        } else {
            jobs.findBlock(tx, tenantId, objectId, attributeId)?.let(::portableOf)
        }

    fun of(tx: Transaction, tenantId: TenantId, objectId: UUID): List<PortableRecalculationBlock> =
        if (portable != null) {
            portable.portableBlocksOf(tx, tenantId, objectId)
        } else {
            jobs.blocksOf(tx, tenantId, objectId).map(::portableOf)
        }

    fun put(tx: Transaction, tenantId: TenantId, block: PortableRecalculationBlock, expectedVersion: Long?): Boolean =
        if (portable != null) {
            portable.putPortableBlock(tx, tenantId, block, expectedVersion)
        } else {
            jobs.putBlock(tx, tenantId, scalarOf(block), expectedVersion)
        }

    private fun portableOf(block: RecalculationBlock) = PortableRecalculationBlock(
        RecalculationBlockKey(block.tenantId, block.objectId, block.attributeId), block.baseline, block.inputs,
        block.causes, block.jobs, block.since, block.version,
    )

    private fun scalarOf(block: PortableRecalculationBlock): RecalculationBlock {
        val baseline = block.baseline?.let { it as? TypedValue ?: throw BlfException(ErrorCode.POLICY_UNAVAILABLE) }
        val (tenantId, objectId, attributeId) = block.key
        return RecalculationBlock(
            tenantId, objectId, attributeId, baseline, block.inputs, block.causes, block.jobs, block.since,
            block.version,
        )
    }
}
