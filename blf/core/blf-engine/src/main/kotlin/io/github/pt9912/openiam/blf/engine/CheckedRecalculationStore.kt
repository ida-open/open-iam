package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RecalculationStoreBlocks
import io.github.pt9912.openiam.blf.api.RecalculationStoreInputs
import io.github.pt9912.openiam.blf.api.RecalculationStoreJobs
import io.github.pt9912.openiam.blf.api.RecalculationStoreStands
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.model.StoreAnswers
import java.time.Instant
import java.util.UUID

/**
 * Der Speicher, wie ihn die Neuberechnung liest: Aufträge, Aktivierungsaufträge, offene Urheber und Vermerke eines
 * anderen Mandanten sind verworfen (SPEC-300 Nr. 5). Bietet der Speicher [PortableRecalculationBlocks], bietet das
 * Ergebnis es ebenso (SPEC-441 Nr. 6 i)).
 *
 * Grenze: `countPending`, `countQuarantined` und die Berechnungsstände tragen keinen Mandanten; eine fremde Zeile
 * dahinter ist nicht erkennbar. Schreibende Operationen gehen ungeprüft durch.
 */
internal fun RecalculationStore.checked(): RecalculationStore = when (this) {
    is CheckedRecalculationStore, is CheckedPortableRecalculationStore -> this
    is PortableRecalculationBlocks -> CheckedPortableRecalculationStore(this, this)
    else -> CheckedRecalculationStore(this)
}

private class CheckedRecalculationStore(store: RecalculationStore) : RecalculationStore,
    RecalculationStoreJobs by CheckedJobs(store),
    RecalculationStoreInputs by CheckedInputs(store),
    RecalculationStoreBlocks by CheckedBlocks(store),
    RecalculationStoreStands by store

private class CheckedPortableRecalculationStore(store: RecalculationStore, portable: PortableRecalculationBlocks) :
    RecalculationStore,
    RecalculationStoreJobs by CheckedJobs(store),
    RecalculationStoreInputs by CheckedInputs(store),
    RecalculationStoreBlocks by CheckedBlocks(store),
    RecalculationStoreStands by store,
    PortableRecalculationBlocks by CheckedPortableBlocks(portable)

private class CheckedJobs(private val store: RecalculationStoreJobs) : RecalculationStoreJobs by store {
    override fun find(tx: Transaction, tenantId: TenantId, jobId: UUID, forUpdate: Boolean): RecalculationJob? =
        StoreAnswers.ownRow(tenantId, store.find(tx, tenantId, jobId, forUpdate), RecalculationJob::tenantId)

    override fun findByCause(
        tx: Transaction, tenantId: TenantId, objectId: UUID, ruleVersion: RuleVersion, causeId: UUID,
        causeVersion: Long, forUpdate: Boolean,
    ): RecalculationJob? = StoreAnswers.ownRow(
        tenantId, store.findByCause(tx, tenantId, objectId, ruleVersion, causeId, causeVersion, forUpdate),
        RecalculationJob::tenantId,
    )

    /**
     * `due` kennt keinen Cursor: Stehen in einer vollen Antwort zu wenige eigene Aufträge, verlangt die nächste Lesung
     * doppelt so viele. Kürzer als [limit] ist die Antwort damit allein, wenn der Speicher keine weiteren fälligen
     * führt.
     */
    override fun due(tx: Transaction, tenantId: TenantId, now: Instant, limit: Int): List<RecalculationJob> {
        var asked = limit
        while (true) {
            val rows = store.due(tx, tenantId, now, asked)
            StoreAnswers.require(rows.size <= asked)
            if (rows.size < asked || rows.count { it.tenantId == tenantId } >= limit) {
                return StoreAnswers.own(tenantId, rows, RecalculationJob::tenantId).take(limit)
            }
            asked *= 2
        }
    }

    override fun unfinished(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<RecalculationJob> =
        StoreAnswers.own(tenantId, store.unfinished(tx, tenantId, objectIds), RecalculationJob::tenantId)

    override fun list(
        tx: Transaction, tenantId: TenantId, status: RecalculationStatus?, objectId: UUID?, after: UUID?, limit: Int,
    ): List<RecalculationJob> = StoreAnswers.ownPage(
        tenantId, after, limit, RecalculationJob::tenantId, RecalculationJob::jobId,
    ) { cursor, size -> store.list(tx, tenantId, status, objectId, cursor, size) }
}

private class CheckedInputs(private val store: RecalculationStoreInputs) : RecalculationStoreInputs by store {
    override fun openActivations(tx: Transaction, tenantId: TenantId): List<ActivationJob> =
        StoreAnswers.own(tenantId, store.openActivations(tx, tenantId), ActivationJob::tenantId)

    override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause> =
        StoreAnswers.own(tenantId, store.openCauses(tx, tenantId, objectIds), OpenInputCause::tenantId)

    /** Der Cursor hinter einer fremden Zeile trägt ihren Schlüssel und den eigenen Mandanten (SPEC-441 Nr. 6 e)). */
    override fun unattachedCauses(
        tx: Transaction, tenantId: TenantId, after: OpenInputCause?, limit: Int,
    ): List<OpenInputCause> = StoreAnswers.ownPage(
        tenantId, after, limit, OpenInputCause::tenantId, { it.copy(tenantId = tenantId) },
    ) { cursor, size -> store.unattachedCauses(tx, tenantId, cursor, size) }
}

private class CheckedBlocks(private val store: RecalculationStoreBlocks) : RecalculationStoreBlocks by store {
    override fun findBlock(
        tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String,
    ): RecalculationBlock? = StoreAnswers.ownRow(
        tenantId, store.findBlock(tx, tenantId, objectId, attributeId), RecalculationBlock::tenantId,
    )

    override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID): List<RecalculationBlock> =
        StoreAnswers.own(tenantId, store.blocksOf(tx, tenantId, objectId), RecalculationBlock::tenantId)

    /** Der Cursor hinter einer fremden Zeile trägt ihren Schlüssel und den eigenen Mandanten (SPEC-441 Nr. 6 e)). */
    override fun blocks(
        tx: Transaction, tenantId: TenantId, after: RecalculationBlock?, limit: Int,
    ): List<RecalculationBlock> = StoreAnswers.ownPage(
        tenantId, after, limit, RecalculationBlock::tenantId, { it.copy(tenantId = tenantId) },
    ) { cursor, size -> store.blocks(tx, tenantId, cursor, size) }
}

private class CheckedPortableBlocks(private val store: PortableRecalculationBlocks) :
    PortableRecalculationBlocks by store {
    override fun findPortableBlock(
        tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String,
    ): PortableRecalculationBlock? = StoreAnswers.ownRow(
        tenantId, store.findPortableBlock(tx, tenantId, objectId, attributeId), ::tenantOf,
    )

    override fun portableBlocksOf(
        tx: Transaction, tenantId: TenantId, objectId: UUID,
    ): List<PortableRecalculationBlock> =
        StoreAnswers.own(tenantId, store.portableBlocksOf(tx, tenantId, objectId), ::tenantOf)

    /** Der Cursor hinter einer fremden Zeile trägt ihren Schlüssel und den eigenen Mandanten (SPEC-441 Nr. 6 e)). */
    override fun portableBlocks(
        tx: Transaction, tenantId: TenantId, after: RecalculationBlockKey?, limit: Int,
    ): List<PortableRecalculationBlock> = StoreAnswers.ownPage(
        tenantId, after, limit, ::tenantOf, { it.key.copy(tenantId = tenantId) },
    ) { cursor, size -> store.portableBlocks(tx, tenantId, cursor, size) }

    private fun tenantOf(block: PortableRecalculationBlock): TenantId = block.key.tenantId
}
