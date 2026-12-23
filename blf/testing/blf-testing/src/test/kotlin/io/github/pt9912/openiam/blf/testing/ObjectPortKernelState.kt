package io.github.pt9912.openiam.blf.testing

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.PortableRecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.FormsKey
import io.github.pt9912.openiam.blf.testing.memory.Key
import io.github.pt9912.openiam.blf.testing.memory.MemoryDatabase
import io.github.pt9912.openiam.blf.testing.memory.MemoryUnitOfWork
import io.github.pt9912.openiam.blf.testing.memory.memory
import java.util.UUID

/** Leseansicht auf die festgeschriebenen Speicherwerte und die im Test beobachteten Sperren. */
internal class ObjectPortKernelState(private val database: MemoryDatabase, private val outboxRows: OutboxRows) {
    val objectLocks = mutableListOf<Triple<TenantId, String, UUID>>()
    val writes = mutableListOf<String>()
    val objects: Map<Triple<TenantId, String, UUID>, ObjectInstance>
        get() = committed<ObjectInstance>("object").associateBy { Triple(it.tenantId, it.typeId, it.id) }
    val commands: Map<CommandKey, CommandRecord>
        get() = committed<CommandRecord>("command").associateBy { it.key }
    val relations: Map<Pair<TenantId, UUID>, RelationInstance>
        get() = committed<RelationInstance>("relation").associateBy { it.tenantId to it.relationId }
    val jobs: Map<Pair<TenantId, UUID>, RecalculationJob>
        get() = committed<RecalculationJob>("job").associateBy { it.tenantId to it.jobId }
    val history: List<ObjectInstance>
        get() = committed<ObjectVersionWithProvenance>("object-version").map { it.instance }
    /** Die gespeicherten Gleichheitsformen von [attributeId] am Objekt [objectId], in der übergebenen Reihenfolge. */
    fun forms(tenantId: TenantId, objectId: UUID, attributeId: String): List<EqualityForm> =
        database.committedEntries("object-forms").filterKeys { key ->
            val own = key.id as FormsKey
            key.tenant == tenantId.value && own.objectId == objectId && own.attributeId == attributeId
        }.values.flatMap { row -> (row as List<*>).map { it as EqualityForm } }
    val audit: List<AuditEventDraft> get() = committed("audit")
    val deletions: List<DeletionEntry> get() = committed("deletion-log")
    val openCauses: List<OpenInputCause> get() = committed("opencause")
    val blocks: List<PortableRecalculationBlock> get() = committed("block")
    val outbox: List<ObservedEvent>
        get() = database.committedEntries("outbox").keys.mapNotNull { it.tenant }.distinct()
            .flatMap { tenant -> outboxRows.entries(TenantId(tenant)) }.map {
                ObservedEvent(it.eventId, it.aggregateId, it.key, it.type, it.body.decodeToString(), it.messageDigest, it.causes)
            }

    private inline fun <reified T> committed(kind: String): List<T> =
        database.committedEntries(kind).values.map { it as T }

    fun snapshot() = Snapshot(objects, commands, relations, jobs, audit, deletions, openCauses, blocks, outbox)

    data class Snapshot(
        val objects: Map<Triple<TenantId, String, UUID>, ObjectInstance>,
        val commands: Map<CommandKey, CommandRecord>,
        val relations: Map<Pair<TenantId, UUID>, RelationInstance>,
        val jobs: Map<Pair<TenantId, UUID>, RecalculationJob>,
        val audit: List<AuditEventDraft>,
        val deletions: List<DeletionEntry>,
        val openCauses: List<OpenInputCause>,
        val blocks: List<PortableRecalculationBlock>,
        val outbox: List<ObservedEvent>,
    )

    data class ObservedEvent(
        val eventId: UUID,
        val aggregateId: UUID,
        val key: String,
        val type: String,
        val body: String,
        val messageDigest: String,
        val causes: CauseSet,
    )
}

internal class ObjectPortKernelUnitOfWork(database: MemoryDatabase, private val writes: MutableList<String>) : UnitOfWork {
    private val delegate = MemoryUnitOfWork(database)
    var attempts = 0
        private set

    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        attempts++
        var effects = emptyList<String>()
        val result = delegate.execute(scope) { tx ->
            work(tx).also { effects = tx.memory().writes.keys.map { it.kind } }
        }
        writes += effects
        return result
    }
}

/** Audit-Grenze im Testaufbau. Entwürfe folgen derselben Transaktion wie alle anderen Speicherwerte. */
internal class ObjectPortKernelAudit : AuditWriter {
    var failWith: RuntimeException? = null

    override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
        failWith?.let { throw it }
        events.forEach { tx.memory().put(Key("audit", it.tenantId?.value, it.auditId), it) }
    }
}
