package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationStoreBlocks
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.util.UUID

/** Vermerke mit Compare-and-Set und Keyset-Seiten nach SPEC-441 Nr. 6 d), e). */
internal class PostgresRecalculationBlocks : RecalculationStoreBlocks, PortableRecalculationBlocks {
    override fun findBlock(
        tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String,
    ): RecalculationBlock? = findPortableBlock(tx, tenantId, objectId, attributeId)?.let(::scalarBlock)

    override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID): List<RecalculationBlock> =
        portableBlocksOf(tx, tenantId, objectId).map(::scalarBlock)

    override fun putBlock(
        tx: Transaction, tenantId: TenantId, block: RecalculationBlock, expectedVersion: Long?,
    ): Boolean = putPortableBlock(tx, tenantId, PortableRecalculationBlock(
        block.key(), block.baseline, block.inputs, block.causes, block.since, block.version,
    ), expectedVersion)

    override fun blocks(
        tx: Transaction, tenantId: TenantId, after: RecalculationBlock?, limit: Int,
    ): List<RecalculationBlock> = portableBlocks(tx, tenantId, after?.key(), limit).map(::scalarBlock)

    override fun findPortableBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
    ): PortableRecalculationBlock? = tx.jdbc(tenantId).prepareStatement(
        "SELECT * FROM blf_recalculation_block WHERE tenant_id = ? AND object_id = ? AND attribute_id = ?",
    ).use {
        it.bindBlockKey(1, tenantId, objectId, attributeId)
        it.executeQuery().use { rows -> if (rows.next()) rows.block(tenantId) else null }
    }

    override fun portableBlocksOf(
        tx: Transaction, tenantId: TenantId, objectId: UUID,
    ): List<PortableRecalculationBlock> = tx.jdbc(tenantId).prepareStatement(
        "SELECT * FROM blf_recalculation_block WHERE tenant_id = ? AND object_id = ? ORDER BY $BLOCK_ORDER",
    ).use {
        it.setString(1, tenantId.value)
        it.setObject(2, objectId)
        it.readBlocks(tenantId)
    }

    override fun putPortableBlock(
        tx: Transaction,
        tenantId: TenantId,
        block: PortableRecalculationBlock,
        expectedVersion: Long?,
    ): Boolean {
        if (block.key.tenantId != tenantId) throw ScopeViolation()
        val connection = tx.jdbc(tenantId)
        if (expectedVersion == null) {
            return connection.prepareStatement(
                "INSERT INTO blf_recalculation_block (tenant_id, object_id, attribute_id, baseline, inputs, causes, " +
                    "since, since_submicro, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT (tenant_id, object_id, attribute_id) DO NOTHING",
            ).use {
                it.bindBlockKey(1, tenantId, block.key.objectId, block.key.attributeId)
                it.bindBlockFields(4, block)
                it.executeUpdate() == 1
            }
        }
        return connection.prepareStatement(
            "UPDATE blf_recalculation_block SET baseline = ?, inputs = ?, causes = ?, since = ?, since_submicro = ?, " +
                "version = ? WHERE tenant_id = ? AND object_id = ? AND attribute_id = ? AND version = ?",
        ).use {
            it.bindBlockFields(1, block)
            it.bindBlockKey(7, tenantId, block.key.objectId, block.key.attributeId)
            it.setLong(10, expectedVersion)
            it.executeUpdate() == 1
        }
    }

    override fun removeBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
        expectedVersion: Long,
    ): Boolean = tx.jdbc(tenantId).prepareStatement(
        "DELETE FROM blf_recalculation_block WHERE tenant_id = ? AND object_id = ? " +
            "AND attribute_id = ? AND version = ?",
    ).use {
        it.bindBlockKey(1, tenantId, objectId, attributeId)
        it.setLong(4, expectedVersion)
        it.executeUpdate() == 1
    }

    override fun portableBlocks(
        tx: Transaction,
        tenantId: TenantId,
        after: RecalculationBlockKey?,
        limit: Int,
    ): List<PortableRecalculationBlock> {
        if (after != null && after.tenantId != tenantId) throw ScopeViolation()
        val cursor = if (after == null) "" else " AND ROW($BLOCK_ORDER) > ROW(?, convert_to(?::text, 'UTF8'))"
        return tx.jdbc(tenantId).prepareStatement(
            "SELECT * FROM blf_recalculation_block WHERE tenant_id = ?$cursor ORDER BY $BLOCK_ORDER LIMIT ?",
        ).use {
            it.setString(1, tenantId.value)
            if (after == null) {
                it.setInt(2, limit)
            } else {
                it.setObject(2, after.objectId)
                it.setString(3, after.attributeId)
                it.setInt(4, limit)
            }
            it.readBlocks(tenantId)
        }
    }

    private fun PreparedStatement.bindBlockKey(first: Int, tenantId: TenantId, objectId: UUID, attributeId: String) {
        setString(first, tenantId.value)
        setObject(first + 1, objectId)
        setString(first + 2, attributeId)
    }

    private fun PreparedStatement.bindBlockFields(first: Int, block: PortableRecalculationBlock) {
        bindRecalculationJson(first, RecalculationBaselineJson.write(block.baseline))
        bindRecalculationJson(first + 1, CanonicalJson.write(block.inputs.map(::inputFields)))
        bindRecalculationJson(first + 2, CauseSetCodec.write(block.causes))
        bindRecalculationInstant(first + 3, first + 4, block.since)
        setLong(first + 5, block.version)
    }

    private fun PreparedStatement.readBlocks(tenantId: TenantId): List<PortableRecalculationBlock> =
        executeQuery().use { rows -> buildList { while (rows.next()) add(rows.block(tenantId)) } }

    private fun ResultSet.block(tenantId: TenantId): PortableRecalculationBlock = PortableRecalculationBlock(
        RecalculationBlockKey(tenantId, getObject("object_id", UUID::class.java), getString("attribute_id")),
        RecalculationBaselineJson.read(getString("baseline")), readInputs(getString("inputs")),
        recalculationCauses(), requireNotNull(recalculationInstant("since")), getLong("version"),
    )

    private fun RecalculationBlock.key() = RecalculationBlockKey(tenantId, objectId, attributeId)

    private fun scalarBlock(block: PortableRecalculationBlock): RecalculationBlock {
        val baseline = block.baseline?.let {
            check(it is TypedValue) { "Ausgangswert erfordert den portablen Vermerkspeicher" }
            it
        }
        val (tenantId, objectId, attributeId) = block.key
        return RecalculationBlock(
            tenantId, objectId, attributeId, baseline, block.inputs, block.causes, block.since, block.version,
        )
    }

    private fun inputFields(input: RecalculationBlockInput): Map<String, Any> = buildMap {
        put("objectId", input.objectId.toString())
        input.attributeId?.let { put("attributeId", it) }
        input.relationTypeId?.let { put("relationTypeId", it) }
        input.targetId?.let { put("targetId", it.toString()) }
        put("rewritten", input.rewritten)
    }

    private fun readInputs(text: String): List<RecalculationBlockInput> = (JsonReader.read(text) as List<*>).map {
        val fields = it as Map<*, *>
        RecalculationBlockInput(
            UUID.fromString(fields["objectId"] as String), fields["attributeId"] as String?,
            fields["relationTypeId"] as String?, (fields["targetId"] as String?)?.let(UUID::fromString),
            fields["rewritten"] as Boolean,
        )
    }

    private companion object {
        const val BLOCK_ORDER = "object_id, convert_to(attribute_id, 'UTF8')"
    }
}
