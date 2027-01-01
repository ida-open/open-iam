package io.github.pt9912.openiam.blf.persistence.postgresql

import io.github.pt9912.openiam.blf.api.CauseSetCodec
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockInput
import io.github.pt9912.openiam.blf.api.RecalculationBlockJob
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationStoreBlocks
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.model.CanonicalJson
import io.github.pt9912.openiam.blf.model.JsonReader
import java.util.UUID

/** Vermerke mit Compare-and-Set und Keyset-Seiten nach SPEC-441 Nr. 6 d), e). */
internal class PostgresRecalculationBlocks(
    private val openAccess: (Transaction, TenantId) -> RecalculationAccess,
) : RecalculationStoreBlocks, PortableRecalculationBlocks {
    override fun findBlock(
        tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String,
    ): RecalculationBlock? = findPortableBlock(tx, tenantId, objectId, attributeId)?.let(::scalarBlock)

    override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID): List<RecalculationBlock> =
        portableBlocksOf(tx, tenantId, objectId).map(::scalarBlock)

    override fun putBlock(
        tx: Transaction, tenantId: TenantId, block: RecalculationBlock, expectedVersion: Long?,
    ): Boolean = putPortableBlock(tx, tenantId, PortableRecalculationBlock(
        block.key(), block.baseline, block.inputs, block.causes, block.jobs, block.since, block.version,
    ), expectedVersion)

    override fun blocks(
        tx: Transaction, tenantId: TenantId, after: RecalculationBlock?, limit: Int,
    ): List<RecalculationBlock> = portableBlocks(tx, tenantId, after?.key(), limit).map(::scalarBlock)

    override fun findPortableBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
    ): PortableRecalculationBlock? = tx.reading {
        openAccess(tx, tenantId).sql.query(
            "SELECT * FROM blf_recalculation_block WHERE tenant_id = ? AND object_id = ? AND attribute_id = ?",
            listOf(tenantId.value, objectId, attributeId),
        ) { rows -> if (rows.next()) block(tenantId, rows) else null }
    }

    override fun portableBlocksOf(
        tx: Transaction, tenantId: TenantId, objectId: UUID,
    ): List<PortableRecalculationBlock> = tx.reading {
        openAccess(tx, tenantId).sql.query(
            "SELECT * FROM blf_recalculation_block WHERE tenant_id = ? AND object_id = ? ORDER BY $BLOCK_ORDER",
            listOf(tenantId.value, objectId),
        ) { rows -> readBlocks(tenantId, rows) }
    }

    override fun putPortableBlock(
        tx: Transaction,
        tenantId: TenantId,
        block: PortableRecalculationBlock,
        expectedVersion: Long?,
    ): Boolean {
        if (block.key.tenantId != tenantId) throw ScopeViolation()
        val database = openAccess(tx, tenantId).sql
        val key = listOf(tenantId.value, block.key.objectId, block.key.attributeId)
        val fields = blockFields(block)
        if (expectedVersion == null) {
            return database.update(
                "INSERT INTO blf_recalculation_block (tenant_id, object_id, attribute_id, baseline, inputs, causes, " +
                    "jobs, since, since_submicro, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT (tenant_id, object_id, attribute_id) DO NOTHING",
                key + fields,
            ) == 1
        }
        return database.update(
            "UPDATE blf_recalculation_block SET baseline = ?, inputs = ?, causes = ?, jobs = ?, since = ?, " +
                "since_submicro = ?, version = ? WHERE tenant_id = ? AND object_id = ? AND attribute_id = ? " +
                "AND version = ?",
            fields + key + expectedVersion,
        ) == 1
    }

    override fun removeBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
        expectedVersion: Long,
    ): Boolean = openAccess(tx, tenantId).sql.update(
        "DELETE FROM blf_recalculation_block WHERE tenant_id = ? AND object_id = ? " +
            "AND attribute_id = ? AND version = ?",
        listOf(tenantId.value, objectId, attributeId, expectedVersion),
    ) == 1

    override fun portableBlocks(
        tx: Transaction,
        tenantId: TenantId,
        after: RecalculationBlockKey?,
        limit: Int,
    ): List<PortableRecalculationBlock> {
        if (after != null && after.tenantId != tenantId) throw ScopeViolation()
        val cursor = if (after == null) "" else " AND ROW($BLOCK_ORDER) > ROW(?, convert_to(?::text, 'UTF8'))"
        val arguments = if (after == null) listOf(tenantId.value, limit)
            else listOf(tenantId.value, after.objectId, after.attributeId, limit)
        return openAccess(tx, tenantId).sql.query(
            "SELECT * FROM blf_recalculation_block WHERE tenant_id = ?$cursor ORDER BY $BLOCK_ORDER LIMIT ?",
            arguments,
        ) { rows -> readBlocks(tenantId, rows) }
    }

    private fun blockFields(block: PortableRecalculationBlock): List<Any?> = listOf(
        RecalculationBaselineJson.write(block.baseline)?.let(::RecordJsonParameter),
        RecordJsonParameter(CanonicalJson.write(block.inputs.map(::inputFields))),
        RecordJsonParameter(CauseSetCodec.write(block.causes)),
        RecordJsonParameter(writeJobs(block.jobs)),
        recalculationTimestamp(block.since), recalculationRemainder(block.since), block.version,
    )

    private fun readBlocks(tenantId: TenantId, rows: RecordRows): List<PortableRecalculationBlock> =
        buildList { while (rows.next()) add(block(tenantId, rows)) }

    private fun block(tenantId: TenantId, rows: RecordRows) = PortableRecalculationBlock(
        RecalculationBlockKey(tenantId, checkNotNull(rows.recalculationUuid("object_id")),
            rows.recalculationText("attribute_id")),
        RecalculationBaselineJson.read(rows.text(rows.index("baseline"))), readInputs(rows.recalculationText("inputs")),
        rows.recalculationCauses(), readJobs(rows.text(rows.index("jobs"))),
        requireNotNull(rows.recalculationInstant("since")),
        rows.recalculationLong("version"),
    )


    private fun RecalculationBlock.key() = RecalculationBlockKey(tenantId, objectId, attributeId)

    private fun scalarBlock(block: PortableRecalculationBlock): RecalculationBlock {
        val baseline = block.baseline?.let {
            check(it is TypedValue) { "Ausgangswert erfordert den portablen Vermerkspeicher" }
            it
        }
        val (tenantId, objectId, attributeId) = block.key
        return RecalculationBlock(
            tenantId, objectId, attributeId, baseline, block.inputs, block.causes, block.jobs, block.since,
            block.version,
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

    private fun writeJobs(jobs: List<RecalculationBlockJob>): String = CanonicalJson.write(jobs.map { job ->
        mapOf("jobId" to job.jobId.toString(), "causes" to CauseSetCodec.write(job.causes))
    })

    /** Ein Vermerk aus einem Bestand ohne die Angabe führt keinen Auftrag. */
    private fun readJobs(text: String?): List<RecalculationBlockJob> =
        if (text == null) emptyList() else (JsonReader.read(text) as List<*>).map {
            val fields = it as Map<*, *>
            RecalculationBlockJob(
                UUID.fromString(fields["jobId"] as String),
                CauseSetCodec.read(fields["causes"] as String),
            )
        }

    private companion object {
        const val BLOCK_ORDER = "object_id, convert_to(attribute_id, 'UTF8')"
    }
}
