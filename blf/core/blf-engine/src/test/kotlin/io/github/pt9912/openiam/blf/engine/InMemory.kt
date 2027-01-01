package io.github.pt9912.openiam.blf.engine

import io.github.pt9912.openiam.blf.api.CauseSubject
import io.github.pt9912.openiam.blf.api.StandMember
import io.github.pt9912.openiam.blf.api.ConfirmedFrom
import io.github.pt9912.openiam.blf.model.storedObjectAfterWrite
import io.github.pt9912.openiam.blf.model.requireStoredObjectWrite
import io.github.pt9912.openiam.blf.api.StandCauses
import io.github.pt9912.openiam.blf.api.ObjectStoreWrites
import io.github.pt9912.openiam.blf.api.CauseOrigin
import io.github.pt9912.openiam.blf.api.CauseSet
import io.github.pt9912.openiam.blf.api.StandKey
import io.github.pt9912.openiam.blf.api.StandCauseStore
import io.github.pt9912.openiam.blf.api.AttributeContext
import io.github.pt9912.openiam.blf.api.AuditEventDraft
import io.github.pt9912.openiam.blf.api.AuditWriter
import io.github.pt9912.openiam.blf.api.AuthorizationStep
import io.github.pt9912.openiam.blf.api.BlfException
import io.github.pt9912.openiam.blf.api.Call
import io.github.pt9912.openiam.blf.api.Caller
import io.github.pt9912.openiam.blf.api.CommandCaller
import io.github.pt9912.openiam.blf.api.CommandDigest
import io.github.pt9912.openiam.blf.api.CommandKey
import io.github.pt9912.openiam.blf.api.CommandLedger
import io.github.pt9912.openiam.blf.api.CommandReplay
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
import io.github.pt9912.openiam.blf.api.ObjectEntry
import io.github.pt9912.openiam.blf.api.ObjectInstance
import io.github.pt9912.openiam.blf.api.ObjectStore
import io.github.pt9912.openiam.blf.api.OpenInputCause
import io.github.pt9912.openiam.blf.api.OutboxEntry
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenance
import io.github.pt9912.openiam.blf.api.ObjectVersionProvenanceStore
import io.github.pt9912.openiam.blf.api.ObjectVersionWithProvenance
import io.github.pt9912.openiam.blf.api.OutboxStore
import io.github.pt9912.openiam.blf.api.PolicyDecision
import io.github.pt9912.openiam.blf.api.Principal
import io.github.pt9912.openiam.blf.api.ProcessDeclarations
import io.github.pt9912.openiam.blf.api.Question
import io.github.pt9912.openiam.blf.api.RecalculationCause
import io.github.pt9912.openiam.blf.api.RecalculationJob
import io.github.pt9912.openiam.blf.api.RecalculationStatus
import io.github.pt9912.openiam.blf.api.RecalculationStore
import io.github.pt9912.openiam.blf.api.RecalculationStoreBlocks
import io.github.pt9912.openiam.blf.api.RecalculationStoreInputs
import io.github.pt9912.openiam.blf.api.RuleStand
import io.github.pt9912.openiam.blf.api.RuleStandContent
import io.github.pt9912.openiam.blf.api.RuleVersion
import io.github.pt9912.openiam.blf.api.ResourceKind
import io.github.pt9912.openiam.blf.api.ScopeViolation
import io.github.pt9912.openiam.blf.api.SchemaSnapshot
import io.github.pt9912.openiam.blf.api.SecurityContext
import io.github.pt9912.openiam.blf.api.Tenant
import io.github.pt9912.openiam.blf.api.ReplaySubject
import io.github.pt9912.openiam.blf.api.TenantId
import io.github.pt9912.openiam.blf.api.TenantLock
import io.github.pt9912.openiam.blf.api.TenantRegistry
import io.github.pt9912.openiam.blf.api.TenantState
import io.github.pt9912.openiam.blf.api.Transaction
import io.github.pt9912.openiam.blf.api.TransactionFailed
import io.github.pt9912.openiam.blf.api.TransactionScope
import io.github.pt9912.openiam.blf.api.TypedValue
import io.github.pt9912.openiam.blf.api.UnitOfWork
import io.github.pt9912.openiam.blf.api.ValueMatch
import io.github.pt9912.openiam.blf.model.RulePackageReader
import java.time.Instant
import java.util.UUID

/**
 * Ein Speicher nimmt allein den Mandanten seines Geltungsraums: `TENANT(t)` passt zu `t`, jeder andere Mandant ist
 * `ScopeViolation`, im Geltungsraum `INSTALLATION` schränkt er den Mandanten nicht ein (SPEC-441 Nr. 2 g)).
 */
internal fun requireOwnTenant(tx: Transaction, tenantId: TenantId) {
    val scope = tx.scope
    if (scope is TransactionScope.Tenant && scope.tenantId != tenantId) throw ScopeViolation()
}

/** Datenhaltung im Speicher: Schreibvorgänge einer Transaktion werden gemeinsam sichtbar oder gar nicht. */
class InMemoryState {
    val tenants = mutableSetOf<TenantId>()
    val objects = mutableMapOf<Triple<TenantId, String, UUID>, ObjectInstance>()
    val history = mutableListOf<Pair<TenantId, ObjectInstance>>()
    val versionProofs = mutableMapOf<ObjectInstance, ObjectVersionProvenance>()
    val outbox = mutableListOf<Pair<TenantId, OutboxEntry>>()
    val audit = mutableListOf<AuditEventDraft>()
    val participated = mutableListOf<Pair<TenantId, ObjectChange>>()
    val writes = mutableListOf<String>()
    val jobs = mutableMapOf<Pair<TenantId, UUID>, RecalculationJob>()
    val openCauses = mutableListOf<OpenInputCause>()
    val tokenReferences = mutableMapOf<Pair<AttributeContext, String>, Int>()
    val sequences = mutableMapOf<Triple<TenantId, UUID, String>, Map<String, Long>>()
    val commands = mutableMapOf<CommandKey, Pair<CommandDigest, CommandReplay>>()
    val standCauses = mutableMapOf<Pair<TenantId, StandKey>, CauseSet>()

    fun snapshot(): Snapshot = Snapshot(
        objects.toMap(), history.toList(), outbox.toList(), audit.toList(), participated.toList(), writes.toList(), jobs.toMap(),
        commands.toMap(), sequences.toMap(), openCauses.toList(), tokenReferences.toMap(), versionProofs.toMap(),
        standCauses.toMap(),
    )

    fun restore(saved: Snapshot) {
        objects.clear()
        objects.putAll(saved.objects)
        history.clear()
        history.addAll(saved.history)
        versionProofs.clear()
        versionProofs.putAll(saved.versionProofs)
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
        openCauses.clear()
        openCauses.addAll(saved.openCauses)
        tokenReferences.clear()
        tokenReferences.putAll(saved.tokenReferences)
        sequences.clear()
        sequences.putAll(saved.sequences)
        commands.clear()
        commands.putAll(saved.commands)
        standCauses.clear()
        standCauses.putAll(saved.standCauses)
    }

    class Snapshot(
        val objects: Map<Triple<TenantId, String, UUID>, ObjectInstance>,
        val history: List<Pair<TenantId, ObjectInstance>>,
        val outbox: List<Pair<TenantId, OutboxEntry>>,
        val audit: List<AuditEventDraft>,
        val participated: List<Pair<TenantId, ObjectChange>>,
        val writes: List<String>,
        val jobs: Map<Pair<TenantId, UUID>, RecalculationJob>,
        val commands: Map<CommandKey, Pair<CommandDigest, CommandReplay>>,
        val sequences: Map<Triple<TenantId, UUID, String>, Map<String, Long>>,
        val openCauses: List<OpenInputCause>,
        val tokenReferences: Map<Pair<AttributeContext, String>, Int>,
        val versionProofs: Map<ObjectInstance, ObjectVersionProvenance>,
        val standCauses: Map<Pair<TenantId, StandKey>, CauseSet>,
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

/** Menge der Position `$id` eines vorhandenen Objekts ohne Handelnde. */
internal val SETUP_CAUSES = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet())

/** Legt [instance] mit [causes] als Menge seiner Position `$id` ab. */
internal fun InMemoryState.seed(instance: ObjectInstance, causes: CauseSet = SETUP_CAUSES): ObjectInstance {
    objects[Triple(instance.tenantId, instance.typeId, instance.id)] = instance
    standCauses[instance.tenantId to StandKey.Position(instance.typeId, instance.id)] = causes
    return instance
}

/** Die Ursachenschreibung des Objekt- und Relationstests gehört zum Snapshot der Transaktion. */
internal class InMemoryStandCauses(private val state: InMemoryState) : StandCauseStore {
    override fun read(tx: Transaction, tenantId: TenantId, stand: StandKey, usedVersion: Long?): CauseSet {
        requireOwnTenant(tx, tenantId)
        val anchor = when (stand) {
            is StandKey.Position -> StandKey.Position(stand.typeId, stand.objectId)
            is StandKey.Edges -> StandKey.Position(stand.typeId, stand.sourceId)
            is StandKey.Assignments -> StandKey.Position("identity", stand.identityId)
            is StandKey.Offers, is StandKey.Protection -> return state.standCauses[tenantId to stand] ?: SETUP_CAUSES
            is StandKey.Link -> StandKey.Position("identity", stand.identityId)
        }
        return state.standCauses[tenantId to stand] ?: state.standCauses[tenantId to anchor]
            ?: CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet(), unknown = true)
    }

    override fun unite(tx: Transaction, tenantId: TenantId, stand: StandKey, causes: CauseSet) {
        val existing = read(tx, tenantId, stand, null)
        state.standCauses[tenantId to stand] = CauseSet.of(existing.origins + causes.origins,
            existing.actors + causes.actors, existing.unknown || causes.unknown)
    }

    override fun unknownSubjects(tx: Transaction, tenantId: TenantId, after: CauseSubject?, limit: Int) =
        error("keine Bestätigung im Test")
    override fun unknownStands(
        tx: Transaction, tenantId: TenantId, subject: CauseSubject, members: Set<StandMember>,
    ) = error("keine Bestätigung im Test")
    override fun lockForConfirm(tx: Transaction, tenantId: TenantId, keys: List<StandKey>) =
        error("keine Bestätigung im Test")
    override fun confirm(
        tx: Transaction, tenantId: TenantId, stand: StandKey, actors: CauseSet,
        confirmedFrom: ConfirmedFrom, expected: CauseSet,
    ) = error("keine Bestätigung im Test")
    override fun confirmers(tx: Transaction, tenantId: TenantId, keys: List<StandKey>) =
        error("keine Bestätigung im Test")

    override fun recordSetup(tx: Transaction, tenantId: TenantId, typeId: String, members: Set<String>) =
        error("kein Einrichtungsfall")

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("kein Tilgungsfall")
}

/** Objekte im Speicher; Löschen, Seiten, Formen und Löschprotokoll braucht kein Test dieses Moduls. */
class InMemoryObjects(private val state: InMemoryState) : ObjectStore, ObjectVersionProvenanceStore {
    override fun lockReplaySubject(tx: Transaction, tenantId: TenantId, objectId: UUID): ReplaySubject? =
        error("Bestandslesung außerhalb dieses Testaufbaus")

    override fun read(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, fromVersion: Long, throughVersion: Long,
    ): List<ObjectVersionWithProvenance> {
        requireOwnTenant(tx, tenantId)
        return state.history.map { it.second }.filter {
            it.tenantId == tenantId && it.typeId == typeId && it.id == objectId && it.version in fromVersion..throughVersion
        }.sortedBy { it.version }.map { ObjectVersionWithProvenance(it, state.versionProofs[it]) }
    }

    override fun record(
        tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, version: Long,
        provenance: ObjectVersionProvenance,
    ) {
        requireOwnTenant(tx, tenantId)
        val row = state.history.last { (tenant, instance) ->
            tenant == tenantId && instance.typeId == typeId && instance.id == objectId && instance.version == version
        }.second
        state.versionProofs[row] = provenance
    }

    override fun typeOf(tx: Transaction, tenantId: TenantId, objectId: UUID): String? =
        throw UnsupportedOperationException()

    override fun find(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, forUpdate: Boolean):
        ObjectInstance? {
        requireOwnTenant(tx, tenantId)
        return state.objects[Triple(tenantId, typeId, objectId)]
    }

    override fun insert(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        equalityForms: Map<String, List<EqualityForm>>,
        causes: StandCauses,
    ) {
        requireOwnTenant(tx, tenantId)
        check(instance.tenantId == tenantId)
        require(causes.keys == instance.properties.keys + "\$id") { "Abweichende Anlageursachen" }
        state.objects[Triple(tenantId, instance.typeId, instance.id)] = instance
        state.history += tenantId to instance
        state.writes += "object"
        state.standCauses[tenantId to StandKey.Position(instance.typeId, instance.id)] = causes.getValue("\$id")
        instance.properties.keys.forEach { attribute ->
            state.standCauses[tenantId to StandKey.Position(instance.typeId, instance.id, attribute)] = causes.getValue(attribute)
        }
    }

    override fun update(
        tx: Transaction,
        tenantId: TenantId,
        instance: ObjectInstance,
        expectedVersion: Long,
        equalityForms: Map<String, List<EqualityForm>>,
        writtenProperties: Map<String, ObjectValue?>,
        causes: StandCauses,
    ): Boolean {
        requireOwnTenant(tx, tenantId)
        check(instance.tenantId == tenantId)
        val key = Triple(tenantId, instance.typeId, instance.id)
        requireStoredObjectWrite(instance, writtenProperties, causes)
        val stored = state.objects[key] ?: return false
        if (stored.version != expectedVersion) return false
        val next = storedObjectAfterWrite(stored, instance, writtenProperties)
        state.objects[key] = next
        state.history += tenantId to next
        state.writes += "object"
        for ((attribute, cause) in causes) {
            InMemoryStandCauses(state).unite(tx, tenantId, StandKey.Position(next.typeId, next.id, attribute), cause)
        }
        return true
    }

    override fun delete(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID, expectedVersion: Long) =
        throw UnsupportedOperationException()

    override fun versions(tx: Transaction, tenantId: TenantId, typeId: String, objectId: UUID) =
        throw UnsupportedOperationException()

    override fun page(tx: Transaction, tenantId: TenantId, typeId: String, after: UUID?, limit: Int) =
        throw UnsupportedOperationException()

    override fun pageByValue(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        match: ValueMatch,
        values: List<ObjectValue>,
        after: UUID?,
        limit: Int,
    ): List<ObjectEntry> {
        check(match == ValueMatch.COLUMN)
        return state.objects.values.filter {
            it.tenantId == tenantId && it.typeId == typeId && it.properties[attributeId] in values &&
                (after == null || it.id > after)
        }.sortedBy { it.id }.take(limit).map { ObjectEntry(it.id, it.version) }
    }

    override fun removeForms(
        tx: Transaction,
        tenantId: TenantId,
        typeId: String,
        attributeId: String,
        keyId: String,
        limit: Int,
    ) = throw UnsupportedOperationException()

    override fun recordDeletion(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) =
        throw UnsupportedOperationException()

    override fun pendingDeletions(tx: Transaction, tenantId: TenantId, limit: Int) =
        throw UnsupportedOperationException()

    override fun countPendingDeletions(tx: Transaction, tenantId: TenantId) =
        throw UnsupportedOperationException()

    override fun confirmArchived(tx: Transaction, tenantId: TenantId, entry: DeletionEntry) =
        throw UnsupportedOperationException()

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int) = throw UnsupportedOperationException()
}

class InMemoryOutbox(private val state: InMemoryState) : OutboxStore by UnusedOutbox {
    var failWith: RuntimeException? = null

    override fun append(tx: Transaction, tenantId: TenantId, entry: OutboxEntry) {
        requireOwnTenant(tx, tenantId)
        failWith?.let { throw it }
        state.outbox += tenantId to entry
        state.writes += "outbox"
    }
}

class InMemoryAudit(private val state: InMemoryState) : AuditWriter {
    var failWith: RuntimeException? = null

    /** Der Geltungsraum jedes Aufrufs von `append`, in der Reihenfolge der Aufrufe. */
    val scopes = mutableListOf<TransactionScope>()

    override fun append(tx: Transaction, scope: TransactionScope, events: List<AuditEventDraft>) {
        if (scope != tx.scope) throw ScopeViolation()
        failWith?.let { throw it }
        scopes += scope
        state.audit += events
        state.writes += "audit"
    }
}

class RecordingParticipant(private val state: InMemoryState) : MutationParticipant {
    override fun apply(tx: Transaction, tenantId: TenantId, changes: List<ObjectChange>) {
        requireOwnTenant(tx, tenantId)
        changes.forEach { state.participated += tenantId to it }
        state.writes += "participant"
    }
}

/**
 * Erlaubt eine Aktion, wenn `permissions` sie nennt; ein unbekannter Mandant ist `TENANT_UNKNOWN`. Attribute
 * unterscheidet sie nicht: `attribute.read` folgt `object.read`, `attribute.write` dem Recht zum Ändern bzw. Anlegen.
 */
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
            if (permission(it) !in caller.call.permissions) throw BlfException(ErrorCode.ACCESS_DENIED)
            PolicyDecision(PolicyDecision.Outcome.ALLOW)
        }
    }

    private fun permission(question: Question) = when (question.action) {
        "attribute.read" -> "object.read"
        "attribute.write" -> if (question.resource.kind == ResourceKind.NEW) "object.create" else "object.update"
        else -> question.action
    }
}

/** Aufträge im Speicher; `due` nach `nextRunAt`, Sperren gibt es nicht. */
class InMemoryJobs(private val state: InMemoryState) :
    RecalculationStore,
    RecalculationStoreInputs by UnusedRecalculationInputs,
    RecalculationStoreBlocks by UnusedRecalculationBlocks {
    override fun find(tx: Transaction, tenantId: TenantId, jobId: UUID, forUpdate: Boolean): RecalculationJob? {
        requireOwnTenant(tx, tenantId)
        return state.jobs[tenantId to jobId]
    }

    override fun findByCause(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        ruleVersion: RuleVersion,
        causeId: UUID,
        causeVersion: Long,
        forUpdate: Boolean,
    ): RecalculationJob? {
        requireOwnTenant(tx, tenantId)
        return state.jobs.values.singleOrNull {
            it.tenantId == tenantId && it.objectId == objectId && it.ruleVersion == ruleVersion &&
                it.cause == RecalculationCause.Change(causeId) && it.causeVersion == causeVersion
        }
    }

    override fun insert(tx: Transaction, tenantId: TenantId, job: RecalculationJob) {
        requireOwnTenant(tx, tenantId)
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
        requireOwnTenant(tx, tenantId)
        val stored = state.jobs[tenantId to job.jobId] ?: return false
        if (stored.leaseVersion != expectedLeaseVersion) return false
        state.jobs[tenantId to job.jobId] = job
        return true
    }

    override fun due(tx: Transaction, tenantId: TenantId, now: Instant, limit: Int): List<RecalculationJob> {
        requireOwnTenant(tx, tenantId)
        return state.jobs.values
            .filter { it.tenantId == tenantId }
            .filter {
                (it.status == RecalculationStatus.PENDING && !it.nextRunAt.isAfter(now)) ||
                    (it.status == RecalculationStatus.IN_PROGRESS && !it.leaseUntil!!.isAfter(now))
            }
            .sortedBy { it.nextRunAt }
            .take(limit)
    }

    override fun countPending(tx: Transaction, tenantId: TenantId): Map<RuleVersion, Long> =
        throw UnsupportedOperationException()

    override fun countQuarantined(tx: Transaction, tenantId: TenantId): Map<RuleVersion, Long> =
        throw UnsupportedOperationException()

    override fun unfinished(tx: Transaction, tenantId: TenantId, objectIds: List<UUID>): List<RecalculationJob> =
        throw UnsupportedOperationException()

    override fun list(
        tx: Transaction,
        tenantId: TenantId,
        status: RecalculationStatus?,
        objectId: UUID?,
        after: UUID?,
        limit: Int,
    ): List<RecalculationJob> = throw UnsupportedOperationException()

    override fun completeJob(tx: Transaction, tenantId: TenantId, jobId: UUID) = requireOwnTenant(tx, tenantId)

    override fun completedSequences(
        tx: Transaction, tenantId: TenantId, objectId: UUID, packageId: String,
    ): Map<String, Long> {
        requireOwnTenant(tx, tenantId)
        return state.sequences[Triple(tenantId, objectId, packageId)].orEmpty()
    }

    override fun recordCompletedSequence(
        tx: Transaction,
        tenantId: TenantId,
        objectId: UUID,
        packageId: String,
        attributes: Set<String>,
        sequence: Long,
    ) {
        val existing = completedSequences(tx, tenantId, objectId, packageId)
        if (attributes.any { existing[it]?.let { previous -> previous > sequence } == true }) {
            throw TransactionFailed(TransactionFailed.Kind.CONFLICT)
        }
        state.sequences[Triple(tenantId, objectId, packageId)] = existing + attributes.associateWith { sequence }
    }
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

    fun activate(
        tenantId: TenantId, packageFile: String, declarations: ProcessDeclarations = ProcessDeclarations(emptyList()),
    ): RuleStand {
        val read = RulePackageReader.read(packageFile.toByteArray(), declarations)
        val stand = RuleStand(read.content.packageId, read.content.version, read.digest, (active[tenantId]?.size ?: 0) + 1L)
        active.getOrPut(tenantId) { mutableListOf() } += RuleStandContent(stand, read.canonical)
        return stand
    }

    override fun snapshot(typeId: String) = snapshots.singleOrNull { it.typeId == typeId }

    override fun activeStands(tx: Transaction, tenantId: TenantId): List<RuleStand> {
        requireOwnTenant(tx, tenantId)
        return active[tenantId].orEmpty().map { it.stand }
    }

    override fun standContent(tx: Transaction, tenantId: TenantId, packageId: String, version: String): RuleStandContent? {
        requireOwnTenant(tx, tenantId)
        return active[tenantId].orEmpty().singleOrNull { it.stand.packageId == packageId && it.stand.version == version }
    }
}

internal class InMemoryLedger(private val state: InMemoryState) : CommandLedger {
    override fun lookup(tx: Transaction, key: CommandKey, digest: ((String?) -> String)?): CommandReplay? =
        state.commands[key].also { requireOwnTenant(tx, key.tenantId) }?.let { (content, replay) ->
            if (content.digest != checkNotNull(digest)(content.macKeyId)) {
                throw BlfException(ErrorCode.COMMAND_ID_CONFLICT)
            }
            replay
        }

    override fun record(
        tx: Transaction, key: CommandKey, content: CommandDigest?, replay: CommandReplay, subjects: List<UUID>,
    ) {
        requireOwnTenant(tx, key.tenantId)
        state.commands[key] = checkNotNull(content) to replay
        state.writes += "ledger"
    }

    override fun dropDigests(tx: Transaction, tenantId: TenantId, objectId: UUID) =
        error("Der Ledger-Port des Writer-Tests löscht keine Objekte")

    override fun removeByCaller(tx: Transaction, tenantId: TenantId, caller: CommandCaller) = error("nicht gebraucht")
}

internal object SharedCounter : CounterStore {
    override fun lock(tx: Transaction, tenantId: TenantId, counter: CounterKey, mode: CounterMode, expected: Long?): Long {
        requireOwnTenant(tx, tenantId)
        check(counter == CounterKey.Rights && mode == CounterMode.SHARED)
        return 0
    }

    override fun eraseTenant(tx: Transaction, tenantId: TenantId, limit: Int): Int = error("nicht gebraucht")
}

/** Fachobjekt des Prüfaufbaus mit einer angegebenen Anlageursache. */
internal fun ObjectStoreWrites.insertFixture(
    tx: Transaction, tenantId: TenantId, instance: ObjectInstance,
    equalityForms: Map<String, List<EqualityForm>> = emptyMap(),
    causeSet: CauseSet = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()),
) = insert(tx, tenantId, instance, equalityForms,
    (instance.properties.keys + "\$id").associateWith { causeSet })

/** Der Prüfaufbau benennt die geschriebenen Werte und ausdrückliche Entfernungen. */
internal fun ObjectStoreWrites.updateFixture(
    tx: Transaction, tenantId: TenantId, instance: ObjectInstance, expectedVersion: Long,
    equalityForms: Map<String, List<EqualityForm>> = emptyMap(),
    causeSet: CauseSet = CauseSet.of(setOf(CauseOrigin.OPERATION), emptySet()),
    removedProperties: Set<String> = emptySet(),
): Boolean {
    val written = (instance.properties.keys + removedProperties).associateWith { instance.properties[it] }
    return update(tx, tenantId, instance, expectedVersion, equalityForms, written,
        written.keys.associateWith { causeSet })
}
