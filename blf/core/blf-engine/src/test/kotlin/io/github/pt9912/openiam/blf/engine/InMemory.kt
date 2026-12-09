package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandRecord
import io.github.pt9912.openiam.blf.api.CommandStore
import io.github.pt9912.openiam.blf.api.CounterKey
import io.github.pt9912.openiam.blf.api.CounterMode
import io.github.pt9912.openiam.blf.api.CounterStore
import io.github.pt9912.openiam.blf.api.CatalogView
import io.github.pt9912.openiam.blf.api.DeletionEntry
import io.github.pt9912.openiam.blf.api.EqualityForm
import io.github.pt9912.openiam.blf.api.ErrorCode
import io.github.pt9912.openiam.blf.api.LockMode
import io.github.pt9912.openiam.blf.api.MutationParticipant
import io.github.pt9912.openiam.blf.api.ObjectValue
import io.github.pt9912.openiam.blf.api.ObjectChange
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RecalculationBlock
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RecalculationStoreBlocks
import io.github.pt9912.openiam.blf.api.RecalculationStoreInputs
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.RelationInstance
import io.github.pt9912.openiam.blf.api.StoreViolation
import io.github.pt9912.openiam.blf.api.StoreViolationCode
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.model.RulePackageReader
import io.github.pt9912.openiam.blf.security.DefaultCommandLedger
import java.time.Instant
import java.util.UUID

/** Datenhaltung im Speicher: Schreibvorgänge einer Transaktion werden gemeinsam sichtbar oder gar nicht. */
class InMemoryState {
    val tenants = mutableSetOf<TenantId>()
    val objects = mutableMapOf<Triple<TenantId, String, UUID>, ObjectInstance>()
    val objectLocks = mutableListOf<Triple<TenantId, String, UUID>>()
    val relations = mutableMapOf<Pair<TenantId, UUID>, RelationInstance>()
    val deletions = mutableListOf<DeletionEntry>()
    val history = mutableListOf<Pair<TenantId, ObjectInstance>>()
    val outbox = mutableListOf<Pair<TenantId, OutboxEntry>>()
    val audit = mutableListOf<AuditEventDraft>()
    val participated = mutableListOf<Pair<TenantId, ObjectChange>>()
    val writes = mutableListOf<String>()
    val jobs = mutableMapOf<Pair<TenantId, UUID>, RecalculationJob>()
    val openCauses = mutableListOf<OpenInputCause>()
    val blocks = mutableListOf<RecalculationBlock>()
    val commands = mutableMapOf<CommandKey, CommandRecord>()

    fun snapshot(): Snapshot = Snapshot(
        objects.toMap(), history.toList(), outbox.toList(), audit.toList(), participated.toList(), writes.toList(), jobs.toMap(),
        commands.toMap(), relations.toMap(), deletions.toList(), openCauses.toList(), blocks.toList(),
    )

    fun restore(saved: Snapshot) {
        objects.clear()
        objects.putAll(saved.objects)
        history.clear()
        history.addAll(saved.history)
        outbox.clear()
        outbox.addAll(saved.outbox)
        audit.clear()
        audit.addAll(saved.audit)
        participated.clear()
        participated.addAll(saved.participated)
        writes.clear()
        writes.addAll(saved.writes)
        jobs.clear()
        jobs.putAll(saved.jobs)
        commands.clear()
        commands.putAll(saved.commands)
        relations.clear()
        relations.putAll(saved.relations)
        deletions.clear()
        deletions.addAll(saved.deletions)
        openCauses.clear()
        openCauses.addAll(saved.openCauses)
        blocks.clear()
        blocks.addAll(saved.blocks)
    }

    class Snapshot(
        val objects: Map<Triple<TenantId, String, UUID>, ObjectInstance>,
        val history: List<Pair<TenantId, ObjectInstance>>,
        val outbox: List<Pair<TenantId, OutboxEntry>>,
        val audit: List<AuditEventDraft>,
        val participated: List<Pair<TenantId, ObjectChange>>,
        val writes: List<String>,
        val jobs: Map<Pair<TenantId, UUID>, RecalculationJob>,
        val commands: Map<CommandKey, CommandRecord>,
        val relations: Map<Pair<TenantId, UUID>, RelationInstance>,
        val deletions: List<DeletionEntry>,
        val openCauses: List<OpenInputCause>,
        val blocks: List<RecalculationBlock>,
    )
}

class InMemoryUnitOfWork(private val state: InMemoryState) : UnitOfWork {
    var conflictsBeforeSuccess = 0
    var attempts = 0

    override fun <T> execute(scope: TransactionScope, work: (Transaction) -> T): T {
        attempts++
        if (conflictsBeforeSuccess > 0) {
            conflictsBeforeSuccess--
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        val saved = state.snapshot()
        try {
            return work(object : Transaction {
                override val scope = scope
            })
        } catch (failure: Throwable) {
            state.restore(saved)
            throw failure
        }
    }
}

/** Objekte im Speicher; Formtabellen und Archivierung sind ungebunden. */
class InMemoryObjects(private val state: InMemoryState) : ObjectStore {
    override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? =
        state.objects.keys.firstOrNull { it.first == tenantId && it.third == objectId }?.second

    override fun find(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean,
    ): ObjectInstance? {
        val key = Triple(tenantId, typeId, objectId)
        if (forUpdate && key in state.objects) state.objectLocks += key
        return state.objects[key]
    }

    override fun insert(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>>,
    ) {
        state.objects[Triple(tenantId, instance.typeId, instance.id)] = instance
        state.history += tenantId to instance
        state.writes += "object"
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        expectedVersion: Long,
        equalityForms: Map<String, List<EqualityForm>>,
    ): Boolean {
        val key = Triple(tenantId, instance.typeId, instance.id)
        if (state.objects[key]?.version != expectedVersion) return false
        state.objects[key] = instance
        state.history += tenantId to instance
        state.writes += "object"
        return true
    }

    override fun delete(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long,
    ): Boolean {
        val key = Triple(tenantId, typeId, objectId)
        if (state.objects[key]?.version != expectedVersion) return false
        if (state.relations.values.any { it.tenantId == tenantId && objectId in listOf(it.sourceId, it.targetId) }) {
            throw StoreViolation(StoreViolationCode.OBJECT_REFERENCED, typeId)
        }
        state.objects.remove(key)
        state.history.removeAll { (tenant, item) -> tenant == tenantId && item.id == objectId && item.typeId == typeId }
        state.writes += "object"
        return true
    }

    override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) =
        state.history.filter { (tenant, item) -> tenant == tenantId && item.id == objectId && item.typeId == typeId }
            .map { it.second }.sortedBy { it.version }

    override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int) =
        state.objects.values.asSequence().filter { it.tenantId == tenantId && it.typeId == typeId }
            .filter { after == null || it.id.toString() > after.toString() }.sortedBy { it.id.toString() }
            .take(limit).map { ObjectEntry(it.id, it.version) }.toList()

    override fun pageByValue(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        match: ValueMatch,
        values: List<ObjectValue>,
        after: UUID?,
        limit: Int,
    ) = throw UnsupportedOperationException()

    override fun removeForms(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        keyId: String,
        limit: Int,
    ) = throw UnsupportedOperationException()

    override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) {
        if (state.deletions.none { it.tenantId == tenantId && it.objectId == entry.objectId }) state.deletions += entry
    }

    override fun pendingDeletions(tx: Transaction, tenantId: TenantId, limit: Int) =
        throw UnsupportedOperationException()

    override fun confirmArchived(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) =
        throw UnsupportedOperationException()

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = throw UnsupportedOperationException()
}

class InMemoryOutbox(private val state: InMemoryState) : OutboxStore by UnusedOutbox {
    var failWith: RuntimeException? = null

    override fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
        failWith?.let { throw it }
        state.outbox += tenantId to entry
        state.writes += "outbox"
    }
}

class InMemoryAudit(private val state: InMemoryState) : AuditWriter {
    var failWith: RuntimeException? = null

    override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
        failWith?.let { throw it }
        state.audit += events
        state.writes += "audit"
    }
}

class RecordingParticipant(private val state: InMemoryState) : MutationParticipant {
    override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) {
        changes.forEach { state.participated += tenantId to it }
        state.writes += "participant"
    }
}

/** Erlaubt eine Aktion, wenn `permissions` sie nennt; ein unbekannter Mandant ist `TENANT_UNKNOWN`. */
class PermissionAuthorization(private val state: InMemoryState) : AuthorizationStep {
    val questions = mutableListOf<Question>()

    override fun resolve(tx: Transaction, context: SecurityContext, lock: LockMode): Caller {
        val tenantId = TenantId(context.tenantId!!)
        if (tenantId !in state.tenants) throw BlfException(ErrorCode.TENANT_UNKNOWN)
        return Caller(
            tenantId,
            Principal(context.issuer, context.principalId, context.principalType),
            Call(Instant.EPOCH, context.permissions, context.correlationId),
        )
    }

    override fun authorize(tx: Transaction, caller: Caller, questions: List<Question>): List<PolicyDecision> {
        this.questions += questions
        return questions.map {
            if (it.action !in caller.call.permissions) throw BlfException(ErrorCode.ACCESS_DENIED)
            PolicyDecision(PolicyDecision.Outcome.ALLOW)
        }
    }
}

/** Aufträge im Speicher; `due` nach `nextRunAt`, Sperren gibt es nicht. */
class InMemoryJobs(private val state: InMemoryState) :
    RecalculationStore,
    RecalculationStoreInputs by UnusedRecalculationInputs,
    RecalculationStoreBlocks by UnusedRecalculationBlocks {
    override fun find(tx: Transaction, tenantId: TenantId, jobId: UUID, forUpdate: Boolean) = state.jobs[tenantId to jobId]

    override fun findByCause(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        ruleVersion: RuleVersion,
        causeId: UUID,
        causeVersion: Long,
        forUpdate: Boolean,
    ) = state.jobs.values.singleOrNull {
        it.tenantId == tenantId && it.objectId == objectId && it.ruleVersion == ruleVersion &&
            it.cause == RecalculationCause.Change(causeId) && it.causeVersion == causeVersion
    }

    override fun insert(tx: Transaction, tenantId: TenantId, job: RecalculationJob) {
        check(job.tenantId == tenantId)
        val jobKey = tenantId to job.jobId
        val existing = state.jobs[jobKey]
        if (existing != null && !sameCause(existing, job)) throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        if (state.jobs.values.any { sameCause(it, job) }) return
        state.jobs[jobKey] = job
        state.writes += "job"
    }

    private fun sameCause(existing: RecalculationJob, job: RecalculationJob): Boolean =
        existing.tenantId == job.tenantId && existing.objectId == job.objectId && existing.ruleVersion == job.ruleVersion &&
            existing.cause == job.cause && existing.causeVersion == job.causeVersion

    override fun update(tx: Transaction, tenantId: TenantId, job: RecalculationJob, expectedLeaseVersion: Long): Boolean {
        val stored = state.jobs[tenantId to job.jobId] ?: return false
        if (stored.leaseVersion != expectedLeaseVersion) return false
        state.jobs[tenantId to job.jobId] = job
        return true
    }

    override fun due(tx: Transaction, tenantId: TenantId, now: Instant, limit: Int) = state.jobs.values
        .filter { it.tenantId == tenantId }
        .filter {
            (it.status == RecalculationStatus.PENDING && !it.nextRunAt.isAfter(now)) ||
                (it.status == RecalculationStatus.IN_PROGRESS && !it.leaseUntil!!.isAfter(now))
        }
        .sortedBy { it.nextRunAt }
        .take(limit)

    override fun countPending(tx: Transaction, tenantId: TenantId): Map<RuleVersion, Long> =
        throw UnsupportedOperationException()

    override fun countQuarantined(tx: Transaction, tenantId: TenantId): Map<RuleVersion, Long> =
        throw UnsupportedOperationException()

    override fun unfinished(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<RecalculationJob> =
        state.jobs.values.filter {
            it.tenantId == tenantId && it.objectId in objectIds &&
                it.status in setOf(RecalculationStatus.PENDING, RecalculationStatus.IN_PROGRESS,
                    RecalculationStatus.QUARANTINED)
        }

    override fun openCauses(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<OpenInputCause> =
        state.openCauses.filter { it.tenantId == tenantId && it.objectId in objectIds }

    override fun blocksOf(tx: Transaction, tenantId: TenantId, objectId: UUID): List<RecalculationBlock> =
        state.blocks.filter { it.tenantId == tenantId && it.objectId == objectId }

    override fun list(
        tx: Transaction,
        tenantId: TenantId,
        status: RecalculationStatus?,
        objectId: UUID?,
        after: UUID?,
        limit: Int,
    ): List<RecalculationJob> = throw UnsupportedOperationException()

    override fun completeJob(tx: Transaction, tenantId: TenantId, jobId: UUID) = throw UnsupportedOperationException()
}

/** Mandanten mit ihrem Zustand; [beforeFind] läuft vor jedem Lesen eines Mandantensatzes. */
class InMemoryTenants(
    private val states: MutableMap<TenantId, TenantState>,
    private val beforeFind: (TenantId) -> Unit = {},
) : TenantRegistry {
    /** Die `state` jedes Aufrufs von `list`, in der Reihenfolge. */
    val listed = mutableListOf<TenantState?>()
    private val versions = mutableMapOf<TenantId, Long>()
    private val locks = mutableMapOf<TenantId, List<TenantLock>>()

    private fun versionOf(tenantId: TenantId) = versions[tenantId] ?: 1L

    override fun find(tx: Transaction, tenantId: TenantId, lock: LockMode): Tenant? {
        beforeFind(tenantId)
        return states[tenantId]?.let { Tenant(tenantId, it, versionOf(tenantId), Instant.EPOCH,
            locks[tenantId].orEmpty()) }
    }

    override fun insert(tx: Transaction, tenant: Tenant) {
        states[tenant.tenantId] = tenant.state
        versions[tenant.tenantId] = tenant.version
        locks[tenant.tenantId] = tenant.locks
    }

    /** Schreibt allein bei gespeicherter `version` gleich [expectedVersion] (SPEC-441 Nr. 3 d)). */
    override fun update(tx: Transaction, tenant: Tenant, expectedVersion: Long): Boolean {
        if (tenant.tenantId !in states || versionOf(tenant.tenantId) != expectedVersion) return false
        states[tenant.tenantId] = tenant.state
        versions[tenant.tenantId] = tenant.version
        locks[tenant.tenantId] = tenant.locks
        return true
    }

    override fun list(tx: Transaction, state: TenantState?): List<Tenant> {
        listed += state
        return states.entries.filter { state == null || it.value == state }.sortedBy { it.key.value }
            .map { Tenant(it.key, it.value, versionOf(it.key), Instant.EPOCH, locks[it.key].orEmpty()) }
    }
}

/** Katalog mit festen Snapshots und je Mandant aktiven Paketen in kanonischer Form. */
class StubCatalog(private val snapshots: List<SchemaSnapshot>) : CatalogView {
    val active = mutableMapOf<TenantId, MutableList<RuleStandContent>>()

    fun activate(tenantId: TenantId, packageFile: String): RuleStand {
        val read = RulePackageReader.read(packageFile.toByteArray(), ProcessDeclarations(emptyList()))
        val stand = RuleStand(read.content.packageId, read.content.version, read.digest, (active[tenantId]?.size ?: 0) + 1L)
        active.getOrPut(tenantId) { mutableListOf() } += RuleStandContent(stand, read.canonical)
        return stand
    }

    override fun snapshot(typeId: String) = snapshots.singleOrNull { it.typeId == typeId }

    override fun activeStands(tx: Transaction, tenantId: TenantId) = active[tenantId].orEmpty().map { it.stand }

    override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String) =
        active[tenantId].orEmpty().singleOrNull { it.stand.packageId == packageId && it.stand.version == version }
}

internal class InMemoryLedger(state: InMemoryState) :
    CommandLedger by DefaultCommandLedger(InMemoryCommandStore(state), { Instant.EPOCH })

private class InMemoryCommandStore(private val state: InMemoryState) : CommandStore {
    override fun lock(tx: Transaction, tenantId: TenantId, key: CommandKey): CommandRecord? = state.commands[key]

    override fun put(tx: Transaction, tenantId: TenantId, record: CommandRecord) {
        state.commands[record.key] = record
        state.writes += "ledger"
    }

    override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) {
        state.commands.replaceAll { key, record ->
            if (key.tenantId == tenantId && objectId in record.subjects) {
                record.copy(digest = null, macKeyId = null)
            } else record
        }
        state.writes += "drop-digests"
    }

    override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) = error("nicht gebraucht")

    override fun purge(tx: Transaction, tenantId: TenantId, createdUntil: Instant, limit: Int): Int =
        error("Der Aufbau fährt keine Ablaufbereinigung für Befehlskennungen")

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int =
        error("Der Aufbau löscht keine Mandanten")
}

internal object SharedCounter : CounterStore {
    override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
        check(counter == CounterKey.Rights && mode == CounterMode.SHARED)
        return 0
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
}
