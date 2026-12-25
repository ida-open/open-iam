package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.RecalculationBlockKey
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlocks
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.ActivationJob
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxPosition
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.OutboxTrace
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationStoreBlocks
import io.github.pt9912.openiam.blf.api.RecalculationStoreInputs
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.RelationStore
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import java.time.Instant
import java.util.UUID

/** Die Operationen von `OutboxStore`, die kein Test des Kerns braucht; jede wirft `UnsupportedOperationException`. */
object UnusedOutbox : OutboxStore {
    override fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) = throw UnsupportedOperationException()

    override fun unsent(tx: Transaction, tenantId: TenantId, after: OutboxPosition?, limit: Int): List<OutboxEntry> =
        throw UnsupportedOperationException()

    override fun unhandled(tx: Transaction, tenantId: TenantId, limit: Int): List<OutboxEntry> =
        throw UnsupportedOperationException()

    override fun markHandled(tx: Transaction, tenantId: TenantId, eventId: UUID, handledAt: Instant): Boolean =
        throw UnsupportedOperationException()

    override fun markSent(tx: Transaction, tenantId: TenantId, eventId: UUID, sentAt: Instant): Boolean =
        throw UnsupportedOperationException()

    override fun trace(tx: Transaction, tenantId: TenantId, eventId: UUID): OutboxTrace? =
        throw UnsupportedOperationException()

    override fun purgeSent(tx: Transaction, tenantId: TenantId, sentUntil: Instant, limit: Int): Int =
        throw UnsupportedOperationException()

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        throw UnsupportedOperationException()
}

/** Relationsoperationen, die ein Test für seinen konkreten Pfad überschreibt. */
object UnusedRelations : RelationStore {
    override fun find(tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID): RelationInstance? =
        throw UnsupportedOperationException()

    override fun between(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, targetId: UUID,
    ): RelationInstance? = throw UnsupportedOperationException()

    override fun insert(tx: Transaction, tenantId: TenantId, relation: RelationInstance, causes: CauseSet) =
        throw UnsupportedOperationException()

    override fun delete(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, relationId: UUID, expectedVersion: Long,
        causes: CauseSet,
    ): Boolean = throw UnsupportedOperationException()

    override fun bySource(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, sourceId: UUID, after: UUID?, limit: Int,
    ): List<RelationInstance> = throw UnsupportedOperationException()

    override fun byTarget(
        tx: Transaction, tenantId: TenantId, relationTypeId: String, targetId: UUID, after: UUID?, limit: Int,
    ): List<RelationInstance> = throw UnsupportedOperationException()

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        throw UnsupportedOperationException()
}

/** Testfälle überschreiben die verwendeten Operationen für Aktivierungsaufträge und offene Urheber. */
object UnusedRecalculationInputs : RecalculationStoreInputs {
    override fun insertActivation(tx: Transaction, tenantId: TenantId, activation: ActivationJob) =
        throw UnsupportedOperationException()

    override fun openActivations(tx: Transaction, tenantId: TenantId): List<ActivationJob> =
        throw UnsupportedOperationException()

    override fun updateActivation(
        tx: Transaction,
        tenantId: TenantId,
        activation: ActivationJob,
        expectedVersion: Long,
    ): Boolean = throw UnsupportedOperationException()

    override fun addOpenCause(tx: Transaction, tenantId: TenantId, cause: OpenInputCause) =
        throw UnsupportedOperationException()

    override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause> =
        throw UnsupportedOperationException()

    override fun removeOpenCauses(tx: Transaction, tenantId: TenantId, objectId: UUID) =
        throw UnsupportedOperationException()

    override fun attachJobs(tx: Transaction, tenantId: TenantId, changeId: UUID, jobIds: List<UUID>) =
        throw UnsupportedOperationException()

    override fun unattachedCauses(
        tx: Transaction,
        tenantId: TenantId,
        after: OpenInputCause?,
        limit: Int,
    ): List<OpenInputCause> = throw UnsupportedOperationException()

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        throw UnsupportedOperationException()
}

/** Die Vermerke braucht kein Test des Kerns. */
object UnusedRecalculationBlocks : RecalculationStoreBlocks {
    override fun findBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
    ): RecalculationBlock? = throw UnsupportedOperationException()

    override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID): List<RecalculationBlock> =
        throw UnsupportedOperationException()

    override fun putBlock(
        tx: Transaction,
        tenantId: TenantId,
        block: RecalculationBlock,
        expectedVersion: Long?,
    ): Boolean = throw UnsupportedOperationException()

    override fun removeBlock(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        attributeId: String,
        expectedVersion: Long,
    ): Boolean = throw UnsupportedOperationException()

    override fun blocks(tx: Transaction, tenantId: TenantId, after: RecalculationBlock?, limit: Int):
        List<RecalculationBlock> = throw UnsupportedOperationException()
}

/** Vermerke mit jedem bestimmten Wert, deren Operationen ein Test für seinen konkreten Pfad überschreibt. */
object UnusedPortableBlocks : PortableRecalculationBlocks {
    override fun findPortableBlock(
        tx: Transaction, tenantId: TenantId, objectId: UUID, attributeId: String,
    ): PortableRecalculationBlock? = throw UnsupportedOperationException()

    override fun portableBlocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID):
        List<PortableRecalculationBlock> = throw UnsupportedOperationException()

    override fun putPortableBlock(
        tx: Transaction, tenantId: TenantId, block: PortableRecalculationBlock, expectedVersion: Long?,
    ): Boolean = throw UnsupportedOperationException()

    override fun portableBlocks(
        tx: Transaction, tenantId: TenantId, after: RecalculationBlockKey?, limit: Int,
    ): List<PortableRecalculationBlock> = throw UnsupportedOperationException()
}
